package android.os;

public class Handler {
    public boolean post(Runnable o) {
        o.run();
        return false;
    }

    public boolean postDelayed(Runnable runnable) {
        runnable.run();
        return false;
    }

    public boolean postDelayed(Runnable runnable, long timeout) {
        runnable.run();
        return false;
    }

    public void removeCallbacks(Runnable r) {}

    public void removeCallbacksAndMessages(Message o) {}

    public Message obtainMessage(int what, int arg1, int arg2, Object obj) {
        Message obtain = Message.obtain();
        obtain.what = what;
        obtain.arg1 = arg1;
        obtain.arg2 = arg2;
        obtain.obj = obj;
        return obtain;
    }
}
