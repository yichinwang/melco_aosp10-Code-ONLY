/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice;

import android.annotation.NonNull;
import android.os.RemoteCallbackList;
import android.os.RemoteException;

import com.fca.uconnectservice.log.AppManagerServiceLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.util.Objects;

/**
 * Created by Maryna Chernysh on 15-JUL-2020
 */
public class RemoteCallbacks {

    private RemoteCallbackList<ISecondAppStsCallback> mStsCallbackList = new RemoteCallbackList<>();

    /** An eraly-loading singleton. */
    private static RemoteCallbacks INSTANCE = new RemoteCallbacks();

    /**
     * @brief Default Constructor.
     */
    private RemoteCallbacks() {
    }

    /**
     * @brief Get instance of RemoteCallbacks
     * @return instance of RemoteCallbacks
     */
    public static RemoteCallbacks getInstance() {
        return INSTANCE;
    }

    public synchronized void sendAppStatuses(SecondAppSts[] list) {
        for (int i = mStsCallbackList.beginBroadcast() - 1; i >= 0; --i) {
            try {
                mStsCallbackList.getBroadcastItem(i).onSecondAppStsChange(list);
            } catch (SecurityException | RemoteException e) {
                MLog.w(AppManagerServiceLog.FUNC_ID,
                        AppManagerServiceLog.LOG_ID_APPSTS_SEND_STS_EXCEPTION,
                        Objects.toString(e.getMessage()));
            }
        }
        mStsCallbackList.finishBroadcast();
    }

    public void registerCallback(@NonNull ISecondAppStsCallback callback) {
        mStsCallbackList.register(callback);
    }

    public void unregisterCallback(@NonNull ISecondAppStsCallback callback) {
        mStsCallbackList.unregister(callback);
    }
}
