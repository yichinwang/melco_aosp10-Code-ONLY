/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.os;

import java.util.ArrayList;
import java.util.List;

public class RemoteCallbackList<E> {

    private List<E> callbacks = new ArrayList<>();

    public void register(E callback) {
        callbacks.add(callback);

    }

    public int beginBroadcast() {
        return callbacks.size();
    }

    public E getBroadcastItem(int index) {
        return callbacks.get(index);
    }

    public void finishBroadcast() {
    }

    public void unregister(E callback) {
        callbacks.remove(callback);
    }

    public int getRegisteredCallbackCount() {
        return callbacks.size();
    }
}