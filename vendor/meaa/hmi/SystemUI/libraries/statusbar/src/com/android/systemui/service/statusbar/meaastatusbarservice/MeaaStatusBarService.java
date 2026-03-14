/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar.meaastatusbarservice;

import android.app.Service;
import android.content.Intent;
import android.content.res.Configuration;
import android.os.IBinder;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.common.utils.Logger;

/**
 * Created by artur.menchenko@globallogic.com on 9/19/19.
 */
public final class MeaaStatusBarService extends Service {
    private static final String LOG_TAG = MeaaStatusBarService.class.getSimpleName();

    private MeaaStatusBarServiceImpl mMeaaStatusBarServiceImpl;

    @Override
    public void onCreate() {
        GLog.initLogdog(Logger.MEAA_SYSTEM_UI_FUNCTION_ID);
        GLog.d(LOG_TAG, "onCreate()");
        mMeaaStatusBarServiceImpl = new MeaaStatusBarServiceImpl(getApplicationContext());
        super.onCreate();
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        GLog.d(LOG_TAG, "onConfigurationChanged() " + newConfig.toString());
        mMeaaStatusBarServiceImpl.onConfigChanged(newConfig);
        super.onConfigurationChanged(newConfig);
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return mMeaaStatusBarServiceImpl.asBinder();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        mMeaaStatusBarServiceImpl.onDestroy();
    }
}
