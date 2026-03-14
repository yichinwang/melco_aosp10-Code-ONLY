package android.os;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class RemoteCallbackList<E extends IInterface> {
    List<E> mCallbackList = new ArrayList<>();
    List<Object> mObjectList = new ArrayList<>();

    public boolean register(E callback, Object cookie) {
        mCallbackList.add(callback);
        mObjectList.add(cookie);
        return true;
    }

    public boolean register(E callback) {
        return register(callback, null);
    }

    public boolean unregister(E callback) {
        int callbackIndex = mCallbackList.indexOf(callback);
        if (callbackIndex != -1) {
            mCallbackList.remove(callbackIndex);
            mObjectList.remove(callbackIndex);
        }
        return callbackIndex != -1;
    }

    public void kill() {
        mObjectList.clear();
        mCallbackList.clear();
    }

    public void broadcast(Consumer<E> action) {
        int itemCount = beginBroadcast();
        try {
            for (int i = 0; i < itemCount; i++) {
                action.accept(getBroadcastItem(i));
            }
        } finally {
            finishBroadcast();
        }
    }

    public int getRegisteredCallbackCount() {
        return mObjectList.size();
    }

    public int beginBroadcast() {
        return mObjectList.size();
    }

    public E getBroadcastItem(int index) {
        return mCallbackList.get(index);
    }

    public void finishBroadcast() {}
}
