/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.os;

import java.util.ArrayList;

public class RemoteCallbackList<E> {
    private final ArrayList<E> mList = new ArrayList<E>();
    private boolean reg = true;

    public boolean register(E callback, Object cookie) {
        if (!reg) {
            return false;
        }
        return mList.add(callback);
    }

    public boolean register(E callback, int value) {
        if (!reg) {
            return false;
        }
        return mList.add(callback);
    }

    public boolean register(E callback, float value) {
        if (!reg) {
            return false;
        }
        return mList.add(callback);
    }

    public boolean register(E callback) {
        if (!reg) {
            return false;
        }
        return mList.add(callback);
    }

    public boolean unregister(E callback) {
        return mList.remove(callback);
    }

    public int getRegisteredCallbackCount() {
        return mList.size();
    }

    public void kill() {
        reg = false;
        mList.clear();
    }

    public void finishBroadcast() {
    }

    public int beginBroadcast() {
        return mList.size();
    }

    public E getBroadcastItem(int index) {
        return mList.get(index);
    }

    public Object getBroadcastCookie(int index) {
        return null;
    }
}
