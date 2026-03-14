/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.hmi.ddpopup;

import android.annotation.SuppressLint;
import android.content.Context;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

/**
 * Created by Taras Butkevych (taras.butkevych@globallogic.com)
 */

public class DriverDistractionPopupProvider {
    private static final String TAG = DriverDistractionPopupProvider.class.getSimpleName();

    private DriverDistractionLockPopup mDriverDistractionLockPopup;
    private boolean isInitialized = false;

    private DriverDistractionPopupProvider() {
    }

    public static DriverDistractionPopupProvider getInstance() {
        return DriverDistractionPopupProvider.InstanceHolder.sInstance;
    }

    public void init(Context context) {
        mDriverDistractionLockPopup = new DriverDistractionLockPopup(context);
        isInitialized = true;
    }

    public DriverDistractionLockPopup getDriverDistractionLockPopup() {
        if (!isInitialized) {
            GLog.d(TAG, "PlatformServicesManager isInitialized=" + isInitialized);
            throw new IllegalStateException("PlatformServicesManager isn't initialized");
        }
        return mDriverDistractionLockPopup;
    }

    private static class InstanceHolder {
        @SuppressLint("StaticFieldLeak")
        static final DriverDistractionPopupProvider sInstance = new DriverDistractionPopupProvider();
    }
}
