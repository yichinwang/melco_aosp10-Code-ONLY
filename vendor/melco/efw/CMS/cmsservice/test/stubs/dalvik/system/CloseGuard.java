package dalvik.system;

public class CloseGuard {
    public static CloseGuard get() {
        return new CloseGuard();
    }

    public void open(String s) {}
}
