/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.android;

import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.CmsUsbPortChangeCallbackListEnum.BROADCAST;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.CMS_USB_PORT_CHANGE_CALLBACK_LIST;

import android.os.Handler;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.support.annotation.NonNull;
import com.mitsubishielectric.ahu.efw.cms.IUsbPortChangeCallbackList;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import com.mitsubishielectric.ahu.efw.lib.cms.IUsbPortChangeCallback;
import java.util.Objects;

public class CmsUsbPortChangeCallbackList implements IUsbPortChangeCallbackList {

    private static final LogdogCMS mLogdog = new LogdogCMSImpl(CMS_USB_PORT_CHANGE_CALLBACK_LIST);

    private final Handler mHandler;

    public CmsUsbPortChangeCallbackList(@NonNull Handler handler) {
        mHandler = Objects.requireNonNull(handler);
    }

    /** List of listeners */
    private final RemoteCallbackList<IUsbPortChangeCallback> mListeners =
            new RemoteCallbackList<>();

    @Override
    public boolean registerUsbPortChangeCallback(@NonNull IUsbPortChangeCallback callback) {
        mLogdog.m(
                LogDogEnums.CmsUsbPortChangeCallbackListEnum.REGISTER_USB_PORT_CHANGE_CALLBACK,
                callback);
        return mListeners.register(callback);
    }

    @Override
    public boolean unregisterUsbPortChangeCallback(@NonNull IUsbPortChangeCallback callback) {
        mLogdog.m(
                LogDogEnums.CmsUsbPortChangeCallbackListEnum.UNREGISTER_USB_PORT_CHANGE_CALLBACK,
                callback);
        return mListeners.unregister(callback);
    }

    @Override
    public void broadcast(@NonNull Consumer c) {
        mHandler.post(
                () ->
                        mListeners.broadcast(
                                l -> {
                                    try {
                                        c.accept(l);
                                    } catch (RemoteException e) {
                                        mLogdog.w(BROADCAST, e.getMessage());
                                    }
                                }));
    }
}
