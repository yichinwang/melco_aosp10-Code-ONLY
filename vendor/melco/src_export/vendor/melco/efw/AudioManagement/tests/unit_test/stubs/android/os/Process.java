package android.os;

public class Process {

    private static final int MY_PID = 1313;
    public static final int THREAD_PRIORITY_URGENT_AUDIO = -19;
    public static final int THREAD_PRIORITY_AUDIO = -16;

    public static final int myPid() {
        return MY_PID;
    }

    public static final void setThreadPriority(int priority)
            throws IllegalArgumentException, SecurityException{}
}
