/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.os;

public class HandlerThread extends Thread {

    public HandlerThread(String name) {

    }

    public boolean quit() {
        return false;
    }

    public Looper getLooper() {
        return null;
    }
}