/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.os;

/**
 * Mock of RemoteCallbackList class from android.os SDK
 */
public class RemoteCallbackList<E extends IInterface> {

    private E m_callback;

    public boolean register(E callback) {
        m_callback = callback;
        return true;
    }

    public boolean unregister(E callback) {
        return true;
    }

    public int beginBroadcast() {
        return 1;
    }

    public E getBroadcastItem(int index) {
        return m_callback;
    }

    public void finishBroadcast() {
    }

}
