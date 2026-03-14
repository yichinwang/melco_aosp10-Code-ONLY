/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.os;

public class Handler {

    public final boolean postDelayed(Runnable r, long delayMillis) {
        return true;
    }

    public final void post(Runnable r) {
        r.run();
    }
}
