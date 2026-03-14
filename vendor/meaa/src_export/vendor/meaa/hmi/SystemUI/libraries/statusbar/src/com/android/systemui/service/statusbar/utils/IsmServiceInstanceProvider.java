/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.android.systemui.service.statusbar.utils;

import android.annotation.SuppressLint;

import com.mitsubishielectric.ahu.hmi.common.platformservices.PlatformServicesManager;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Created by Vladyslav Naminas (vladyslav.naminas@globallogic.com)
 */
public class IsmServiceInstanceProvider {
    private static final String TAG = IsmServiceInstanceProvider.class.getSimpleName();
    private final Object mLock = new Object();
    private IInfotainmentStateManagerService mIsmService;
    private PlatformServicesManager mPlatformServicesManager;
    private PlatformServicesManager.ServiceStateChangedCallback mISMCallback;
    private List<ISMServiceStatusListener> mISMServiceListeners =
            Collections.synchronizedList(new ArrayList<>());

    private IsmServiceInstanceProvider() {
    }

    public static IsmServiceInstanceProvider getInstance() {
        return IsmServiceInstanceProvider.LazyHolder.INSTANCE;
    }

    public void init(PlatformServicesManager platformServicesManager) {
        if (platformServicesManager == null) {
            GLog.d(TAG, "platformServicesManager is null");
            return;
        }
        mPlatformServicesManager = platformServicesManager;
        mPlatformServicesManager.subscribeISMService(mISMCallback = binder -> {
            synchronized (mLock) {
                if (binder != null) {
                    mIsmService = IInfotainmentStateManagerService.Stub.asInterface(binder);
                    GLog.d(TAG, "ISM Service connected");
                } else {
                    mIsmService = null;
                    GLog.d(TAG, "ISM Service disconnected");
                }
                mISMServiceListeners.forEach(listener -> listener.onServiceStateChanged(mIsmService));
            }
        });
    }

    public void subscribeISMServiceListener(ISMServiceStatusListener listener) {
        synchronized (mLock) {
            mISMServiceListeners.add(listener);
            listener.onServiceStateChanged(mIsmService);
        }
    }

    public void unsubscribeISMServiceListener(ISMServiceStatusListener listener) {
        mISMServiceListeners.remove(listener);
    }

    public IInfotainmentStateManagerService getIsmService() {
        return mIsmService;
    }

    public void destroy() {
        if (mPlatformServicesManager != null) {
            mPlatformServicesManager.unsubscribe(mISMCallback);
            mPlatformServicesManager = null;
        }
    }

    public interface ISMServiceStatusListener {
        void onServiceStateChanged(IInfotainmentStateManagerService ismService);
    }

    private static class LazyHolder {
        @SuppressLint("StaticFieldLeak")
        static final IsmServiceInstanceProvider INSTANCE = new IsmServiceInstanceProvider();
    }
}
