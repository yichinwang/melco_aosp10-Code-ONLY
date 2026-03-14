/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.os;

import android.annotation.NonNull;

public class Handler {

    public Handler() {

    }

    public Handler(Looper looper) {

    }

    public interface Callback {
        boolean handleMessage(@NonNull Message msg);
    }

    public final boolean postDelayed(Runnable r, long delayMillis) {
        return false;
    }

    public final void removeCallbacks(Runnable r) {

    }

    public final boolean post(@NonNull Runnable r) {
        try {
            Thread t = new Thread(r);
            t.start();
            Thread.sleep(500);
            t.interrupt();
        } catch (Exception e) {

        }
        return true;
    }
}