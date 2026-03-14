package android.os;

public class Handler {
    public void post(Runnable o) {
        o.run();
    }

    public void postDelayed(Runnable runnable, long integer) {}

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
