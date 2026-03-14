/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.Configuration;
import android.os.Build;
import android.os.StrictMode;

import com.mitsubishielectric.ahu.hmi.common.fragment.MeaaFragmentApplication;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.common.utils.Logger;
import com.mitsubishielectric.ahu.launcher.presentation.di.DependencyProvider;
import com.mitsubishielectric.ahu.launcher.presentation.model.DependencyInitializer;

/**
 * Created by artur.menchenko@globallogic.com on 03.09.18.
 */

public class LauncherApp extends MeaaFragmentApplication {
    private static final String TAG = LauncherApp.class.getSimpleName();
    private static final String USER_DEBUG = "userdebug";
    @SuppressLint("StaticFieldLeak")
    private static Context mContext;
    private DependencyProvider mDependencyProvider;

    // todo do not use this method, use dependency provider instead
    public static Context getContext() {
        return mContext;
    }

    @Override
    public void onCreate() {
        GLog.initLogdog(Logger.MEAA_HOME_FUNCTION_ID);
        GLog.d(TAG, "onCreate(); this = " + this);
        initStrictMode();
        super.onCreate();
        mDependencyProvider = initDependencyProvider();

        mContext = getApplicationContext();

        launchComponentsInitialization(mDependencyProvider);
    }

    public DependencyProvider getDependencyProvider() {
        return mDependencyProvider;
    }

    private void initStrictMode() {
        GLog.d(TAG, "initStrictMode(); this = " + this);
        if (Build.TYPE.equals(USER_DEBUG)) {
            StrictMode.setThreadPolicy(new StrictMode.ThreadPolicy.Builder()
                    .detectAll()
                    .penaltyLog()
                    .build());
            StrictMode.setVmPolicy(new StrictMode.VmPolicy.Builder()
                    .detectAll()
                    .penaltyLog()
                    .build());
        }
    }

    private DependencyProvider initDependencyProvider() {
        GLog.d(TAG, "initDependencyProvider(); this = " + this);
        return new DependencyProvider(this);
    }

    private void launchComponentsInitialization(DependencyProvider dependencyProvider) {
        GLog.d(TAG, "launchComponentsInitialization(); this = " + this);
        DependencyInitializer dependencyInitializer = dependencyProvider
                .getDependencyInitializerProvider().get();
        dependencyInitializer.initComponents();
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        GLog.d(TAG, "onConfigurationChanged");
        mDependencyProvider.getLastPageHelperProvider().get().saveLastPageIndex();
    }
}
