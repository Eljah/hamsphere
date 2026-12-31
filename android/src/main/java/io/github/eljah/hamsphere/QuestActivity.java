package io.github.eljah.hamsphere;

import android.app.Activity;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.backends.android.AndroidApplication;
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration;

/** libGDX owns the EGL context. OpenXR borrows it on the same render thread. */
public final class QuestActivity extends AndroidApplication {
    static {
        System.loadLibrary("openxr_loader");
        System.loadLibrary("hamsphere");
    }

    private static native long open(Activity activity);
    private static native int begin(long xr, float[] head, float[] left, float[] right, float[] input);
    private static native void bindEye(long xr, int index, float[] pose, float[] projection, int[] size);
    private static native void releaseEye(long xr, int index);
    private static native void submit(long xr);
    private static native void close(long xr);

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AndroidApplicationConfiguration config = new AndroidApplicationConfiguration();
        config.useGL30 = true;
        config.useAccelerometer = config.useCompass = false;
        config.useWakelock = true;
        config.depth = 16;
        initialize(new StereoLoop(), config);
    }

    private final class StereoLoop extends ApplicationAdapter {
        private final HamGame game = new HamGame();
        private final float[] head = new float[8], left = new float[8], right = new float[8];
        private final float[] eye = new float[8], projection = new float[16], input = new float[9];
        private final int[] size = new int[2];
        private final boolean[] down = new boolean[5];
        private long xr;
        private boolean stopped;

        @Override public void create() { game.create(); }

        /** Release threshold is lower so a single pull never counts as repeated steps. */
        private boolean pressed(int i) {
            boolean wasDown = down[i];
            down[i] = input[i] > (wasDown ? .30f : .60f);
            return !wasDown && down[i];
        }

        @Override public void render() {
            if (stopped) return;
            try {
                if (xr == 0) xr = open(QuestActivity.this);
                int state = begin(xr, head, left, right, input);
                if (state < 0) { stop(null); return; }
                if (state == 0) return;
                // input: left/right trigger, A, B, X, turn, predicted frame delta, squeeze, stick click.
                if (pressed(4)) game.toggleRoll();
                float turn = Math.abs(input[5]) < .18f ? 0 : input[5];
                game.setGrip(input[7] > .55f);
                game.setBrake(input[8] > .5f);
                game.vrFrame(input[6], head, left, right,
                    pressed(0), pressed(1), turn, pressed(2), pressed(3));
                for (int i = 0; i < 2; i++) {
                    bindEye(xr, i, eye, projection, size);
                    try {
                        game.vrEye(eye, projection, size[0], size[1]);
                    } finally {
                        releaseEye(xr, i);
                    }
                }
                submit(xr);
            } catch (IllegalStateException failure) {
                Log.e("HamSphere", "OpenXR frame failed", failure);
                stop(failure.getMessage());
            }
        }

        private void stop(final String message) {
            stopped = true;
            release();
            runOnUiThread(() -> {
                if (message != null) {
                    Toast.makeText(QuestActivity.this, "OpenXR · " + message, Toast.LENGTH_LONG).show();
                }
                finish();
            });
        }

        private void release() {
            if (xr != 0) {
                close(xr);
                xr = 0;
            }
        }

        @Override public void pause() { release(); game.pause(); }
        @Override public void resume() { game.resume(); }
        @Override public void dispose() { release(); game.dispose(); }
    }
}
