/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.os;

public class Handler {
    private Callback mCallback;

    public Handler(Callback callback) {
        mCallback = callback;
    }

    public void sendEmptyMessage(int msg) {
        if (mCallback != null) {
            Message message = new Message();
            message.what = msg;
            mCallback.handleMessage(message);
        }
    }

    public interface Callback {
        public boolean handleMessage(Message msg);
    }

    public final boolean postDelayed(Runnable r, long delayMillis) {
        return true;
    }

    public final void removeCallbacks(Runnable r) {

    }

    public final boolean post(Runnable r) {
        return true;
    }
}
