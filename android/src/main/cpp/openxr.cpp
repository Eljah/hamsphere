// Platform bridge only. Game rules, pose mapping, and all drawing live in the Java core.
#define XR_USE_PLATFORM_ANDROID
#define XR_USE_GRAPHICS_API_OPENGL_ES
#include <jni.h>
#include <EGL/egl.h>
#include <GLES3/gl3.h>
#include <openxr/openxr.h>
#include <openxr/openxr_platform.h>
#include <android/log.h>

#include <algorithm>
#include <array>
#include <cmath>
#include <cstdio>
#include <cstring>
#include <memory>
#include <stdexcept>
#include <vector>

namespace {
constexpr auto stereo = XR_VIEW_CONFIGURATION_TYPE_PRIMARY_STEREO;
constexpr XrPosef identity{{0, 0, 0, 1}, {0, 0, 0}};
constexpr auto validPose = XR_SPACE_LOCATION_POSITION_VALID_BIT | XR_SPACE_LOCATION_ORIENTATION_VALID_BIT;
constexpr auto validView = XR_VIEW_STATE_POSITION_VALID_BIT | XR_VIEW_STATE_ORIENTATION_VALID_BIT;

void check(XrResult result, const char* operation) {
    if (XR_FAILED(result)) {
        char message[240];
        std::snprintf(message, sizeof(message), "%s (XR %d)", operation, result);
        throw std::runtime_error(message);
    }
}
#define XR(call) check((call), #call)

template<typename T> T procedure(XrInstance instance, const char* name) {
    PFN_xrVoidFunction p = nullptr;
    check(xrGetInstanceProcAddr(instance, name, &p), name);
    if (!p) throw std::runtime_error(name);
    return reinterpret_cast<T>(p);
}

void pose(JNIEnv* env, jfloatArray dst, const XrPosef& p, bool valid = true) {
    const float data[] = {p.position.x, p.position.y, p.position.z,
        p.orientation.x, p.orientation.y, p.orientation.z, p.orientation.w, valid ? 1.f : 0.f};
    env->SetFloatArrayRegion(dst, 0, 8, data);
}

// OpenGL clip depth [-1,1]. Each eye has its own asymmetric frustum.
void project(JNIEnv* env, jfloatArray dst, const XrFovf& f) {
    const float l = std::tan(f.angleLeft), r = std::tan(f.angleRight);
    const float d = std::tan(f.angleDown), u = std::tan(f.angleUp);
    constexpr float n = .003f, z = 60.f;
    const float m[] = {
        2/(r-l), 0, 0, 0,
        0, 2/(u-d), 0, 0,
        (r+l)/(r-l), (u+d)/(u-d), -(z+n)/(z-n), -1,
        0, 0, -2*z*n/(z-n), 0
    };
    env->SetFloatArrayRegion(dst, 0, 16, m);
}

struct Eye {
    XrSwapchain chain{};
    std::vector<XrSwapchainImageOpenGLESKHR> images;
    GLuint fbo = 0, depth = 0;
    XrExtent2Di extent{};

    void create(XrSession session, const XrViewConfigurationView& spec, int64_t format) {
        // Keep the pixel budget modest for the Quest 2 mobile GPU.
        extent.width = int(spec.recommendedImageRectWidth * .85f) & ~3;
        extent.height = int(spec.recommendedImageRectHeight * .85f) & ~3;
        XrSwapchainCreateInfo ci{XR_TYPE_SWAPCHAIN_CREATE_INFO};
        ci.format = format;
        ci.width = extent.width;
        ci.height = extent.height;
        ci.faceCount = ci.arraySize = ci.mipCount = ci.sampleCount = 1;
        ci.usageFlags = XR_SWAPCHAIN_USAGE_COLOR_ATTACHMENT_BIT | XR_SWAPCHAIN_USAGE_SAMPLED_BIT;
        XR(xrCreateSwapchain(session, &ci, &chain));
        uint32_t count;
        XR(xrEnumerateSwapchainImages(chain, 0, &count, nullptr));
        images.resize(count, {XR_TYPE_SWAPCHAIN_IMAGE_OPENGL_ES_KHR});
        XR(xrEnumerateSwapchainImages(chain, count, &count,
            reinterpret_cast<XrSwapchainImageBaseHeader*>(images.data())));
        glGenFramebuffers(1, &fbo);
        glGenRenderbuffers(1, &depth);
        glBindRenderbuffer(GL_RENDERBUFFER, depth);
        glRenderbufferStorage(GL_RENDERBUFFER, GL_DEPTH_COMPONENT24, extent.width, extent.height);
        glBindRenderbuffer(GL_RENDERBUFFER, 0);
        glBindFramebuffer(GL_FRAMEBUFFER, fbo);
        glFramebufferRenderbuffer(GL_FRAMEBUFFER, GL_DEPTH_ATTACHMENT, GL_RENDERBUFFER, depth);
        glBindFramebuffer(GL_FRAMEBUFFER, 0);
    }

    void bind() {
        uint32_t i;
        XrSwapchainImageAcquireInfo acquire{XR_TYPE_SWAPCHAIN_IMAGE_ACQUIRE_INFO};
        XR(xrAcquireSwapchainImage(chain, &acquire, &i));
        XrSwapchainImageWaitInfo wait{XR_TYPE_SWAPCHAIN_IMAGE_WAIT_INFO};
        wait.timeout = XR_INFINITE_DURATION;
        XR(xrWaitSwapchainImage(chain, &wait));
        glBindFramebuffer(GL_FRAMEBUFFER, fbo);
        glFramebufferTexture2D(GL_FRAMEBUFFER, GL_COLOR_ATTACHMENT0, GL_TEXTURE_2D, images.at(i).image, 0);
        if (glCheckFramebufferStatus(GL_FRAMEBUFFER) != GL_FRAMEBUFFER_COMPLETE)
            throw std::runtime_error("Incomplete eye framebuffer");
        glViewport(0, 0, extent.width, extent.height);
    }

    void release() {
        const GLenum discard = GL_DEPTH_ATTACHMENT;
        glBindFramebuffer(GL_FRAMEBUFFER, fbo);
        glInvalidateFramebuffer(GL_FRAMEBUFFER, 1, &discard);
        glBindFramebuffer(GL_FRAMEBUFFER, 0);
        glFlush();
        XrSwapchainImageReleaseInfo info{XR_TYPE_SWAPCHAIN_IMAGE_RELEASE_INFO};
        XR(xrReleaseSwapchainImage(chain, &info));
    }

    void destroy() {
        if (fbo) glDeleteFramebuffers(1, &fbo);
        if (depth) glDeleteRenderbuffers(1, &depth);
        if (chain) xrDestroySwapchain(chain);
    }
};

struct Runtime {
    JNIEnv* env; // Exclusively used and destroyed on the libGDX GL thread.
    jobject activity;
    XrInstance instance{};
    XrSession session{};
    XrSpace local{}, head{}, hand[2]{};
    XrActionSet actions{};
    XrAction trigger[2]{}, grip[2]{}, use{}, reset{}, comfort{}, turn{}, squeeze{}, brake{};
    XrSessionState state = XR_SESSION_STATE_UNKNOWN;
    bool running = false;
    XrTime time = 0, previous = 0;
    Eye eyes[2];
    XrCompositionLayerProjectionView layers[2]{};

    Runtime(JNIEnv* e, jobject a) : env(e), activity(e->NewGlobalRef(a)) {}
    ~Runtime() {
        for (auto& eye : eyes) eye.destroy();
        for (auto h : hand) if (h) xrDestroySpace(h);
        if (head) xrDestroySpace(head);
        if (local) xrDestroySpace(local);
        if (session) xrDestroySession(session);
        if (actions) xrDestroyActionSet(actions);
        if (instance) xrDestroyInstance(instance);
        env->DeleteGlobalRef(activity);
    }

    XrSpace reference(XrReferenceSpaceType type) {
        XrSpace result;
        XrReferenceSpaceCreateInfo ci{XR_TYPE_REFERENCE_SPACE_CREATE_INFO};
        ci.referenceSpaceType = type;
        ci.poseInReferenceSpace = identity;
        XR(xrCreateReferenceSpace(session, &ci, &result));
        return result;
    }

    XrPath path(const char* text) {
        XrPath result;
        XR(xrStringToPath(instance, text, &result));
        return result;
    }

    void inputSetup() {
        XrActionSetCreateInfo set{XR_TYPE_ACTION_SET_CREATE_INFO};
        std::strcpy(set.actionSetName, "hamster");
        std::strcpy(set.localizedActionSetName, "HamSphere");
        XR(xrCreateActionSet(instance, &set, &actions));
        std::vector<XrActionSuggestedBinding> bindings;
        auto bind = [&](const char* name, XrActionType type, const char* location) {
            XrAction result;
            XrActionCreateInfo info{XR_TYPE_ACTION_CREATE_INFO};
            std::strcpy(info.actionName, name);
            std::strcpy(info.localizedActionName, name);
            info.actionType = type;
            XR(xrCreateAction(actions, &info, &result));
            bindings.push_back({result, path(location)});
            return result;
        };
        grip[0] = bind("left-paw", XR_ACTION_TYPE_POSE_INPUT, "/user/hand/left/input/grip/pose");
        grip[1] = bind("right-paw", XR_ACTION_TYPE_POSE_INPUT, "/user/hand/right/input/grip/pose");
        trigger[0] = bind("left-step", XR_ACTION_TYPE_FLOAT_INPUT, "/user/hand/left/input/trigger/value");
        trigger[1] = bind("right-step", XR_ACTION_TYPE_FLOAT_INPUT, "/user/hand/right/input/trigger/value");
        squeeze = bind("squeeze", XR_ACTION_TYPE_FLOAT_INPUT, "/user/hand/left/input/squeeze/value");
        bindings.push_back({squeeze, path("/user/hand/right/input/squeeze/value")});
        brake = bind("brake", XR_ACTION_TYPE_BOOLEAN_INPUT, "/user/hand/left/input/thumbstick/click");
        bindings.push_back({brake, path("/user/hand/right/input/thumbstick/click")});
        turn = bind("turn", XR_ACTION_TYPE_FLOAT_INPUT, "/user/hand/right/input/thumbstick/x");
        use = bind("use", XR_ACTION_TYPE_BOOLEAN_INPUT, "/user/hand/right/input/a/click");
        reset = bind("reset", XR_ACTION_TYPE_BOOLEAN_INPUT, "/user/hand/right/input/b/click");
        comfort = bind("roll", XR_ACTION_TYPE_BOOLEAN_INPUT, "/user/hand/left/input/x/click");
        XrInteractionProfileSuggestedBinding profile{XR_TYPE_INTERACTION_PROFILE_SUGGESTED_BINDING};
        profile.interactionProfile = path("/interaction_profiles/oculus/touch_controller");
        profile.suggestedBindings = bindings.data();
        profile.countSuggestedBindings = bindings.size();
        XR(xrSuggestInteractionProfileBindings(instance, &profile));
        XrSessionActionSetsAttachInfo attach{XR_TYPE_SESSION_ACTION_SETS_ATTACH_INFO};
        attach.countActionSets = 1;
        attach.actionSets = &actions;
        XR(xrAttachSessionActionSets(session, &attach));
        for (int i=0; i<2; i++) {
            XrActionSpaceCreateInfo space{XR_TYPE_ACTION_SPACE_CREATE_INFO};
            space.action = grip[i];
            space.poseInActionSpace = identity;
            XR(xrCreateActionSpace(session, &space, &hand[i]));
        }
    }

    void init() {
        JavaVM* vm;
        env->GetJavaVM(&vm);
        auto initialize = procedure<PFN_xrInitializeLoaderKHR>(XR_NULL_HANDLE, "xrInitializeLoaderKHR");
        XrLoaderInitInfoAndroidKHR loader{XR_TYPE_LOADER_INIT_INFO_ANDROID_KHR};
        loader.applicationVM = vm;
        loader.applicationContext = activity;
        XR(initialize(reinterpret_cast<const XrLoaderInitInfoBaseHeaderKHR*>(&loader)));

        XrInstanceCreateInfoAndroidKHR android{XR_TYPE_INSTANCE_CREATE_INFO_ANDROID_KHR};
        android.applicationVM = vm;
        android.applicationActivity = activity;
        const char* extensions[] = { XR_KHR_ANDROID_CREATE_INSTANCE_EXTENSION_NAME,
            XR_KHR_OPENGL_ES_ENABLE_EXTENSION_NAME };
        XrInstanceCreateInfo ci{XR_TYPE_INSTANCE_CREATE_INFO};
        ci.next = &android;
        std::strcpy(ci.applicationInfo.applicationName, "HamSphere");
        std::strcpy(ci.applicationInfo.engineName, "libGDX");
        ci.applicationInfo.applicationVersion = 1;
        ci.applicationInfo.apiVersion = XR_MAKE_VERSION(1,0,0);
        ci.enabledExtensionCount = 2;
        ci.enabledExtensionNames = extensions;
        XR(xrCreateInstance(&ci, &instance));
        XrSystemGetInfo wanted{XR_TYPE_SYSTEM_GET_INFO};
        wanted.formFactor = XR_FORM_FACTOR_HEAD_MOUNTED_DISPLAY;
        XrSystemId system;
        XR(xrGetSystem(instance, &wanted, &system));
        auto graphics = procedure<PFN_xrGetOpenGLESGraphicsRequirementsKHR>(instance,
            "xrGetOpenGLESGraphicsRequirementsKHR");
        XrGraphicsRequirementsOpenGLESKHR req{XR_TYPE_GRAPHICS_REQUIREMENTS_OPENGL_ES_KHR};
        XR(graphics(instance, system, &req));
        GLint major = 0, minor = 0;
        glGetIntegerv(GL_MAJOR_VERSION, &major);
        glGetIntegerv(GL_MINOR_VERSION, &minor);
        if (major < 3 || XR_MAKE_VERSION(major,minor,0) < req.minApiVersionSupported)
            throw std::runtime_error("Unsupported OpenGL ES version");

        XrGraphicsBindingOpenGLESAndroidKHR gl{XR_TYPE_GRAPHICS_BINDING_OPENGL_ES_ANDROID_KHR};
        gl.display = eglGetCurrentDisplay();
        gl.context = eglGetCurrentContext();
        EGLint id, found;
        if (!eglQueryContext(gl.display, gl.context, EGL_CONFIG_ID, &id))
            throw std::runtime_error("No current EGL context");
        const EGLint attrs[] = {EGL_CONFIG_ID, id, EGL_NONE};
        if (!eglChooseConfig(gl.display, attrs, &gl.config, 1, &found) || found != 1)
            throw std::runtime_error("No matching EGL config");
        eglSwapInterval(gl.display, 0); // xrWaitFrame drives the clock.
        XrSessionCreateInfo sessionInfo{XR_TYPE_SESSION_CREATE_INFO};
        sessionInfo.next = &gl;
        sessionInfo.systemId = system;
        XR(xrCreateSession(instance, &sessionInfo, &session));
        local = reference(XR_REFERENCE_SPACE_TYPE_LOCAL);
        head = reference(XR_REFERENCE_SPACE_TYPE_VIEW);
        inputSetup();

        uint32_t count;
        XrViewConfigurationView specs[2]{{XR_TYPE_VIEW_CONFIGURATION_VIEW}, {XR_TYPE_VIEW_CONFIGURATION_VIEW}};
        XR(xrEnumerateViewConfigurationViews(instance, system, stereo, 2, &count, specs));
        if (count != 2) throw std::runtime_error("Stereo views unavailable");
        XR(xrEnumerateSwapchainFormats(session, 0, &count, nullptr));
        std::vector<int64_t> formats(count);
        XR(xrEnumerateSwapchainFormats(session, count, &count, formats.data()));
        int64_t format = 0;
        for (auto candidate : { GL_RGBA8, GL_SRGB8_ALPHA8 }) {
            if (std::find(formats.begin(), formats.end(), candidate) != formats.end()) {
                format = candidate;
                break;
            }
        }
        if (!format) throw std::runtime_error("No RGBA8 swapchain format");
        for (int i=0; i<2; i++) {
            eyes[i].create(session, specs[i], format);
            layers[i].type = XR_TYPE_COMPOSITION_LAYER_PROJECTION_VIEW;
            layers[i].subImage.swapchain = eyes[i].chain;
            layers[i].subImage.imageRect.extent = eyes[i].extent;
        }
    }

    bool poll() {
        while (true) {
            XrEventDataBuffer buffer{XR_TYPE_EVENT_DATA_BUFFER};
            XrResult result = xrPollEvent(instance, &buffer);
            if (result == XR_EVENT_UNAVAILABLE) return true;
            check(result, "xrPollEvent");
            if (buffer.type == XR_TYPE_EVENT_DATA_INSTANCE_LOSS_PENDING) return false;
            if (buffer.type != XR_TYPE_EVENT_DATA_SESSION_STATE_CHANGED) continue;
            auto& event = reinterpret_cast<const XrEventDataSessionStateChanged&>(buffer);
            if (event.session != session) continue;
            state = event.state;
            __android_log_print(ANDROID_LOG_INFO, "HamSphere", "XR session state %d", state);
            if (state == XR_SESSION_STATE_READY && !running) {
                XrSessionBeginInfo begin{XR_TYPE_SESSION_BEGIN_INFO};
                begin.primaryViewConfigurationType = stereo;
                XR(xrBeginSession(session, &begin));
                running = true;
            } else if (state == XR_SESSION_STATE_STOPPING && running) {
                XR(xrEndSession(session));
                running = false;
                previous = 0;
            } else if (state == XR_SESSION_STATE_EXITING || state == XR_SESSION_STATE_LOSS_PENDING) {
                return false;
            }
        }
    }

    bool locate(XrSpace space, jfloatArray dst) {
        XrSpaceLocation location{XR_TYPE_SPACE_LOCATION};
        XR(xrLocateSpace(space, local, time, &location));
        bool valid = (location.locationFlags & validPose) == validPose;
        pose(env, dst, valid ? location.pose : identity, valid);
        return valid;
    }

    float axis(XrAction action) {
        XrActionStateGetInfo get{XR_TYPE_ACTION_STATE_GET_INFO};
        get.action = action;
        XrActionStateFloat value{XR_TYPE_ACTION_STATE_FLOAT};
        XR(xrGetActionStateFloat(session, &get, &value));
        return value.isActive ? value.currentState : 0.f;
    }

    float button(XrAction action) {
        XrActionStateGetInfo get{XR_TYPE_ACTION_STATE_GET_INFO};
        get.action = action;
        XrActionStateBoolean value{XR_TYPE_ACTION_STATE_BOOLEAN};
        XR(xrGetActionStateBoolean(session, &get, &value));
        return value.isActive && value.currentState ? 1.f : 0.f;
    }

    void end(bool draw) {
        XrCompositionLayerProjection layer{XR_TYPE_COMPOSITION_LAYER_PROJECTION};
        layer.space = local;
        layer.viewCount = 2;
        layer.views = layers;
        auto* projection = reinterpret_cast<const XrCompositionLayerBaseHeader*>(&layer);
        XrFrameEndInfo info{XR_TYPE_FRAME_END_INFO};
        info.displayTime = time;
        info.environmentBlendMode = XR_ENVIRONMENT_BLEND_MODE_OPAQUE;
        info.layerCount = draw ? 1 : 0;
        info.layers = draw ? &projection : nullptr;
        XR(xrEndFrame(session, &info));
    }

    int begin(jfloatArray center, jfloatArray left, jfloatArray right, jfloatArray input) {
        if (!poll()) return -1;
        if (!running) return 0;
        XrFrameWaitInfo wait{XR_TYPE_FRAME_WAIT_INFO};
        XrFrameState frame{XR_TYPE_FRAME_STATE};
        XR(xrWaitFrame(session, &wait, &frame));
        XrFrameBeginInfo start{XR_TYPE_FRAME_BEGIN_INFO};
        XR(xrBeginFrame(session, &start));
        time = frame.predictedDisplayTime;
        if (!frame.shouldRender) {
            previous = 0;
            end(false);
            return 0;
        }

        XrViewLocateInfo locateInfo{XR_TYPE_VIEW_LOCATE_INFO};
        locateInfo.viewConfigurationType = stereo;
        locateInfo.displayTime = time;
        locateInfo.space = local;
        XrView views[2]{{XR_TYPE_VIEW}, {XR_TYPE_VIEW}};
        XrViewState viewState{XR_TYPE_VIEW_STATE};
        uint32_t n;
        XR(xrLocateViews(session, &locateInfo, &viewState, 2, &n, views));
        if (n != 2 || (viewState.viewStateFlags & validView) != validView || !locate(head, center)) {
            previous = 0;
            end(false);
            return 0;
        }
        for (int i=0; i<2; i++) {
            layers[i].pose = views[i].pose;
            layers[i].fov = views[i].fov;
        }

        XrActiveActionSet set{actions, XR_NULL_PATH};
        XrActionsSyncInfo sync{XR_TYPE_ACTIONS_SYNC_INFO};
        sync.countActiveActionSets = 1;
        sync.activeActionSets = &set;
        XrResult result = xrSyncActions(session, &sync);
        check(result, "xrSyncActions");
        std::array<float, 9> controls{};
        if (state == XR_SESSION_STATE_FOCUSED && result == XR_SUCCESS) {
            locate(hand[0], left);
            locate(hand[1], right);
            float dt = previous ? std::clamp((time - previous)*1.e-9f, 0.f, .05f) : 0.f;
            controls = {axis(trigger[0]), axis(trigger[1]), button(use),
                button(reset), button(comfort), axis(turn), dt, axis(squeeze), button(brake)};
            previous = time;
        } else {
            // Overlay visible. Keep head tracking active and freeze the simulation.
            pose(env, left, identity, false);
            pose(env, right, identity, false);
            previous = 0;
        }
        env->SetFloatArrayRegion(input, 0, controls.size(), controls.data());
        return 1;
    }
};

void fail(JNIEnv* env, const std::exception& problem) {
    env->ThrowNew(env->FindClass("java/lang/IllegalStateException"), problem.what());
}
Runtime& get(jlong xr) {
    return *reinterpret_cast<Runtime*>(xr);
}
} // namespace

#define METHOD(TYPE, NAME) extern "C" JNIEXPORT TYPE JNICALL Java_io_github_eljah_hamsphere_QuestActivity_##NAME

METHOD(jlong, open)(JNIEnv* env, jclass, jobject activity) {
    try {
        auto xr = std::make_unique<Runtime>(env, activity);
        xr->init();
        return reinterpret_cast<jlong>(xr.release());
    } catch (const std::exception& e) { fail(env, e); return 0; }
}

METHOD(jint, begin)(JNIEnv* env, jclass, jlong xr, jfloatArray head, jfloatArray left,
                    jfloatArray right, jfloatArray input) {
    try {
        return get(xr).begin(head, left, right, input);
    } catch (const std::exception& e) { fail(env, e); return -1; }
}

METHOD(void, bindEye)(JNIEnv* env, jclass, jlong xr, jint i, jfloatArray position,
                      jfloatArray projection, jintArray size) {
    try {
        auto& eye = get(xr).eyes[i];
        auto& layer = get(xr).layers[i];
        eye.bind();
        pose(env, position, layer.pose);
        project(env, projection, layer.fov);
        const jint bounds[] = {eye.extent.width, eye.extent.height};
        env->SetIntArrayRegion(size, 0, 2, bounds);
    } catch (const std::exception& e) { fail(env, e); }
}

METHOD(void, releaseEye)(JNIEnv* env, jclass, jlong xr, jint i) {
    try { get(xr).eyes[i].release(); }
    catch (const std::exception& e) { fail(env, e); }
}

METHOD(void, submit)(JNIEnv* env, jclass, jlong xr) {
    try { get(xr).end(true); }
    catch (const std::exception& e) { fail(env, e); }
}

METHOD(void, close)(JNIEnv*, jclass, jlong xr) {
    delete &get(xr);
}
