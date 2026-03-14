package android.os;

public final class SystemClock {
    private static long timer = 1800;
    private static boolean isStart = false;

    public static void resetElapsedRealtimeStub() {
        timer = 1800;
        isStart = false;
    }

    public static void setTimer(long time) {
        timer = time;
    }

    public static long elapsedRealtime() {
        if (!isStart) {
            isStart = true;
            return timer;
        }
        timer += 10;
        return timer;
    }

}
