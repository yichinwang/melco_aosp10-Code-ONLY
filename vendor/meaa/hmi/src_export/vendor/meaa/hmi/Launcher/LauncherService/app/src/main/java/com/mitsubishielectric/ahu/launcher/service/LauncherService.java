/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.service;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
/*
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class LauncherService extends Service {
    public static final String TAG = LauncherService.class.getSimpleName();
    private LauncherServiceInterface mLauncherServiceInterface;

    @Override
    public void onCreate() {
        GLog.d(TAG, "onCreate()");
        super.onCreate();
        LauncherServiceApplication application = ((LauncherServiceApplication) getApplication());
        mLauncherServiceInterface = application.getLauncherServiceInterface();
    }

    @Override
    public IBinder onBind(Intent intent) {
        GLog.d(TAG, "onBind()");
        return mLauncherServiceInterface.createBinder(intent);
    }
}