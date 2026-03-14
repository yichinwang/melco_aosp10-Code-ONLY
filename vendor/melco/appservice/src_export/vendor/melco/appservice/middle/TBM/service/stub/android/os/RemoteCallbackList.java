package android.os;

import java.util.ArrayList;
import java.util.List;

public class RemoteCallbackList<E extends IInterface> {

    private List<E> mInterfaces = new ArrayList<>();

    public boolean register(E callback) {
        return mInterfaces.add(callback);
    }

    public boolean unregister(E callback) {
        return mInterfaces.remove(callback);
    }

    public int getRegisteredCallbackCount() {
        return mInterfaces.size();
    }

    public int beginBroadcast() {
        return getRegisteredCallbackCount();
    }

    public void finishBroadcast() {
        // NOP
    }

    public E getBroadcastItem(int index) {
        return mInterfaces.get(index);
    }
}
