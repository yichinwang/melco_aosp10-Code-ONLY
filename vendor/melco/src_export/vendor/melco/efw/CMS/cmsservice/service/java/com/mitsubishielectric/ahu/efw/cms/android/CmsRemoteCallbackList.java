/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.android;

import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.CALLBACK_MANAGER;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.LogCatTags.TAG_CMSPUBLIC;

import android.os.Handler;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.support.annotation.NonNull;
import com.mitsubishielectric.ahu.efw.cms.CallbackManager;
import com.mitsubishielectric.ahu.efw.cms.IRemoteCallbackList;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import com.mitsubishielectric.ahu.efw.lib.cms.*;
import com.mitsubishielectric.ahu.efw.lib.cms.LogCMS;

public class CmsRemoteCallbackList implements IRemoteCallbackList {

    private static final LogCMS mLog =
            new LogCMS(CallbackManager.class.getSimpleName(), TAG_CMSPUBLIC);
    private static final LogdogCMS mLogdog = new LogdogCMSImpl(CALLBACK_MANAGER);

    /** List of listeners */
    private final RemoteCallbackList<IConnectionManagementServiceListener> mListeners =
            new RemoteCallbackList<>();

    private final Handler mHandler;

    public CmsRemoteCallbackList(@NonNull Handler handler) {
        mHandler = handler;
    }

    @Override
    public void registerListener(@NonNull IConnectionManagementServiceListener listener) {
        mLog.d("call registerListener(listener=" + listener + ")");
        mLogdog.m(LogDogEnums.CallbackManagerEnum.REGISTER_LISTENER, listener);
        mListeners.register(listener);
    }

    @Override
    public void unregisterListener(@NonNull IConnectionManagementServiceListener listener) {
        mLog.d("call unregisterListener(listener=" + listener + ")");
        mLogdog.m(LogDogEnums.CallbackManagerEnum.UNREGISTER_LISTENER, listener);
        mListeners.unregister(listener);
    }

    @Override
    @SuppressWarnings("squid:S1166")
    public void broadcast(@NonNull Consumer c) {
        mHandler.post(
                () ->
                        mListeners.broadcast(
                                l -> {
                                    try {
                                        c.accept(l);
                                    } catch (RemoteException e) {
                                        mLogdog.w(
                                                LogDogEnums.CallbackManagerEnum.BROADCAST.ordinal(),
                                                "RemoteExp during notification " + e.getMessage());
                                        mLog.e(
                                                "RemoteException during notificating Connection Management Serivce "
                                                        + "Listener ",
                                                e);
                                    }
                                }));
    }

    @Override
    public int getRegisteredCallbackCount() {
        int registeredCallbackCount = mListeners.getRegisteredCallbackCount();
        mLog.d("call getRegisteredCallbackCount() = " + registeredCallbackCount);
        return registeredCallbackCount;
    }

    @Override
    public void kill() {
        mLog.d("call kill");
        mListeners.kill();
    }
}
