/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.lib.commonappdrawer;

import android.annotation.SuppressLint;
import android.content.Context;

import com.mitsubishielectric.ahu.hmi.common.platformservices.PlatformServicesManager;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

/**
 * Created by stepan.tarasenko@globallogic.com on 08/04/21.
 */
public class PlatformServicesManagerProvider {
    private static final String TAG = PlatformServicesManagerProvider.class.getSimpleName();

    private PlatformServicesManager mPlatformServicesManager;
    private boolean isInitialized = false;

    private PlatformServicesManagerProvider() {
    }

    public static PlatformServicesManagerProvider getInstance() {
        return InstanceHolder.sInstance;
    }

    public void init(Context context) {
        mPlatformServicesManager = new PlatformServicesManager(context);
        isInitialized = true;
    }

    public PlatformServicesManager getPlatformServicesManager() {
        if (!isInitialized) {
            GLog.d(TAG, "PlatformServicesManager isInitialized=" + isInitialized);
            throw new IllegalStateException("PlatformServicesManager isn't initialized");
        }
        return mPlatformServicesManager;
    }

    private static class InstanceHolder {
        @SuppressLint("StaticFieldLeak")
        static final PlatformServicesManagerProvider sInstance = new PlatformServicesManagerProvider();
    }
}