#!/usr/bin/env bash
# Invoked by Maven after resolving the Java, native and Android library dependencies.
set -euo pipefail
cd "$(dirname "$0")"
sdk=${ANDROID_HOME:-${ANDROID_SDK_ROOT:?Set ANDROID_HOME to your Android SDK}}
tools="$sdk/build-tools/35.0.0"
platform="$sdk/platforms/android-35/android.jar"
ndk="$sdk/ndk/27.2.12479018"
clang="$ndk/toolchains/llvm/prebuilt/linux-x86_64/bin/aarch64-linux-android29-clang++"
out="$PWD/target/apk"
deps="$PWD/target/deps"
rm -rf "$out"
mkdir -p "$out"/{lib/arm64-v8a,gen,classes,dex}
unzip -q "$deps"/openxr_loader_for_android-*.aar 'prefab/modules/headers/include/*' 'jni/arm64-v8a/*' 'META-INF/LICENSE' -d "$out/openxr"
unzip -q "$deps"/gdx-backend-android-*.aar 'res/*' classes.jar -d "$out/backend"
unzip -q "$deps"/core-*.aar 'res/*' classes.jar -d "$out/androidx"
lib="$out/lib/arm64-v8a"
cp "$out/openxr/jni/arm64-v8a/libopenxr_loader.so" "$lib/"
unzip -q -j "$deps"/gdx-platform-*-natives-arm64-v8a.jar 'libgdx.so' -d "$lib/"
"$clang" -std=c++17 -O2 -fPIC -fvisibility=hidden -shared -static-libstdc++ -Wall -Wextra \
    -Wno-missing-field-initializers -Wl,--no-undefined -Wl,-z,max-page-size=16384 -Wl,-soname,libhamsphere.so -s \
    -I"$out/openxr/prefab/modules/headers/include" src/main/cpp/openxr.cpp -L"$lib" \
    -lopenxr_loader -llog -lEGL -lGLESv3 -o "$lib/libhamsphere.so"

"$tools/aapt2" compile --dir src/main/res -o "$out/res.zip"
for name in backend androidx; do
    "$tools/aapt2" compile --dir "$out/$name/res" -o "$out/$name.zip"
done
"$tools/aapt2" link -o "$out/base.apk" --manifest src/main/AndroidManifest.xml \
    -I "$platform" -A ../assets --java "$out/gen" --extra-packages androidx.core:com.badlogic.gdx.backends.android \
    "$out/res.zip" "$out/backend.zip" "$out/androidx.zip"

jars=("$deps"/gdx-[0-9]*.jar "$deps"/gdx-jnigen-loader-*.jar "$deps"/collection-*.jar "$deps"/annotation-*.jar
      "$out/backend/classes.jar" "$out/androidx/classes.jar")
mapfile -t java_files < <(find src/main/java ../core/src/main/java "$out/gen" -name '*.java' | sort)
javac -encoding UTF-8 --release 8 -cp "$platform:$(IFS=:; echo "${jars[*]}")" \
    -d "$out/classes" "${java_files[@]}"
jar cf "$out/game.jar" -C "$out/classes" .
"$tools/d8" --min-api 29 --lib "$platform" --release --output "$out/dex" "$out/game.jar" "${jars[@]}"
(
  cd "$out"
  zip -q base.apk lib/arm64-v8a/*.so
  unzip -q "$deps"/gdx-[0-9]*.jar "com/badlogic/gdx/utils/lsans-15.*" "*.glsl"
  zip -qr base.apk com/
  zip -qj base.apk dex/classes*.dex
  mkdir -p assets/licenses
  cp openxr/META-INF/LICENSE assets/licenses/OpenXR.txt
  zip -q base.apk assets/licenses/*.txt
)
"$tools/zipalign" -f 4 "$out/base.apk" "$out/aligned.apk"
if [[ -n "${HAMSPHERE_KEYSTORE:-}" ]]; then
    signing=(--ks "$HAMSPHERE_KEYSTORE" --ks-key-alias "${HAMSPHERE_ALIAS:?}" --ks-pass env:HAMSPHERE_PASSWORD)
else
    # Development builds only. No key is ever copied to the APK or the public site.
    key="$PWD/target/development.jks"
    if [[ ! -f "$key" ]]; then
        keytool -genkeypair -keystore "$key" -storepass android -keypass android -alias androiddebugkey \
            -keyalg RSA -keysize 2048 -validity 10000 -dname 'CN=HamSphere Development' -noprompt
    fi
    signing=(--ks "$key" --ks-key-alias androiddebugkey --ks-pass pass:android)
fi
"$tools/apksigner" sign "${signing[@]}" --v2-signing-enabled true --out target/HamSphere.apk "$out/aligned.apk"
"$tools/apksigner" verify --min-sdk-version 24 --verbose target/HamSphere.apk
"$tools/aapt2" dump badging target/HamSphere.apk | grep -E '^(package:|launchable-activity:|native-code:|uses-feature:)'
# Detect a change of package, missing classes, missing assets or a flat launcher in CI.
"$tools/aapt2" dump xmltree target/HamSphere.apk --file AndroidManifest.xml > "$out/manifest.txt"
grep -Fq 'com.oculus.intent.category.VR' "$out/manifest.txt"
"$tools/dexdump" -l plain target/HamSphere.apk > "$out/dex.txt"
for name in QuestActivity HamGame Quest; do
    grep -Fq "Lio/github/eljah/hamsphere/$name;" "$out/dex.txt"
done
for file in lib/arm64-v8a/{libgdx,libopenxr_loader,libhamsphere}.so assets/fx{1..7}.wav assets/vr.{fnt,png} assets/{scene.vert,scene.frag,depth.frag,shell.vert,shell.frag} assets/{silver,hamster,globe}.{vert,frag} assets/hamster.{bin,jpg}; do
    unzip -tq target/HamSphere.apk "$file" >/dev/null
done
