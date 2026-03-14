/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.os;

import java.util.List;
import java.util.ArrayList;

public class RemoteCallbackList<E extends IInterface> {

    List<E> popupStack = new ArrayList();

    public int beginBroadcast() {
        return popupStack.size();
    }

    public E getBroadcastItem(int index) {
        return (E)popupStack.get(index);
    }

    public void finishBroadcast() {

    }

    public boolean register(E callback) {
        popupStack.add(callback);
        return true;
    }

    public boolean unregister(E callback) {
        popupStack.remove(callback);
        return true;
    }
}