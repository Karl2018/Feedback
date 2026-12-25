package queens.feedback;

import android.os.Handler;
import android.os.Looper;

/** Runs an action when nobody has touched the screen for a while, so the next customer starts fresh. */
class IdleTimer {

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final long delayMillis;
    private final Runnable action;

    IdleTimer(long delayMillis, Runnable action) {
        this.delayMillis = delayMillis;
        this.action = action;
    }

    void restart() {
        stop();
        handler.postDelayed(action, delayMillis);
    }

    void stop() {
        handler.removeCallbacks(action);
    }
}
