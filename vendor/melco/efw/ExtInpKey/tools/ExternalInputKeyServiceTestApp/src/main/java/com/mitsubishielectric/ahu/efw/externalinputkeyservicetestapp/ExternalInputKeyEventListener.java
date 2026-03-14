package com.mitsubishielectric.ahu.efw.externalinputkeyservicetestapp;

import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.os.RemoteException;
import android.util.Log;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;

public class ExternalInputKeyEventListener {
    private static final String LOG_TAG = "ExternalInputKeyEventListener";
    public final Handler mExtInputKeyHandler;

    public static final int KEY_PRESS_CB = 0;
    public static final int KEY_LONG_PRESS_CB = 1;
    public static final int KEY_SHORT_PRESS_CB = 2;

    public int getListenerId() {
        return mExternalInputKeyServiceListener.asBinder().hashCode();
    }

    IExternalInputKeyServiceListener mExternalInputKeyServiceListener =
            new IExternalInputKeyServiceListener.Stub() {
                public int getId() {
                    return this.asBinder().hashCode();
                }

                @Override
                public void onKeyCB(int key, int value, int priority) throws RemoteException {
                    Log.d(
                            LOG_TAG,
                            "onKeyCB[ID:"
                                    + getId()
                                    + "](), key: "
                                    + key
                                    + ", value: "
                                    + value
                                    + ", priority: "
                                    + priority);
                    if (mExtInputKeyHandler != null) {
                        Message message = new Message();
                        message.what = KEY_PRESS_CB;
                        Bundle bundle = new Bundle();
                        bundle.putInt("key", key);
                        bundle.putInt("value", value);
                        bundle.putInt("priority", priority);
                        bundle.putInt("listenerId", getListenerId());
                        message.setData(bundle);
                        mExtInputKeyHandler.sendMessage(message);
                    } else {
                    }
                }

                @Override
                public void onKeyLongPressCB(int key) throws RemoteException {
                    Log.d(LOG_TAG, "onKeyLongPressCB[ID:\" + getId() + \"](), key: " + key);
                    if (mExtInputKeyHandler != null) {
                        Message message = new Message();
                        message.what = KEY_LONG_PRESS_CB;
                        Bundle bundle = new Bundle();
                        bundle.putInt("key", key);
                        bundle.putInt("listenerId", getListenerId());
                        message.setData(bundle);
                        mExtInputKeyHandler.sendMessage(message);
                    } else {
                    }
                }

                @Override
                public void onKeyShortPressCB(int key) throws RemoteException {
                    Log.d(LOG_TAG, "onKeyShortPressCB[ID:\" + getId() + \"](), key: " + key);
                    if (mExtInputKeyHandler != null) {
                        Message message = new Message();
                        message.what = KEY_SHORT_PRESS_CB;
                        Bundle bundle = new Bundle();
                        bundle.putInt("key", key);
                        bundle.putInt("listenerId", getListenerId());
                        message.setData(bundle);
                        mExtInputKeyHandler.sendMessage(message);
                    } else {
                    }
                }
            };

    public ExternalInputKeyEventListener(Handler externalInputKeyHandler) {
        this.mExtInputKeyHandler = externalInputKeyHandler;
    }

    public IExternalInputKeyServiceListener getExternalInputKeyServiceListener() {
        return mExternalInputKeyServiceListener;
    }
}
