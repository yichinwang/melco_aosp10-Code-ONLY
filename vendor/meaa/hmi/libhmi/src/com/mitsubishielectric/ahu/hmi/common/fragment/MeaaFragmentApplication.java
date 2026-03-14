/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.common.fragment;

import android.app.Application;
import android.content.Context;
import android.content.res.AssetManager;
import android.util.Log;

public class MeaaFragmentApplication extends Application implements Thread.UncaughtExceptionHandler {
    private final static String TAG = MeaaFragmentApplication.class.getSimpleName();

    private static Application sApplication;
    private static Object sLocalBroadcastManager;

    private final Thread.UncaughtExceptionHandler mDefaultExceptionHandler;

    public MeaaFragmentApplication() {
        if (!(Thread.getDefaultUncaughtExceptionHandler() instanceof MeaaFragmentApplication)) {
            mDefaultExceptionHandler = Thread.getDefaultUncaughtExceptionHandler();
        } else {
            mDefaultExceptionHandler = Thread.currentThread().getThreadGroup();
        }
        Thread.setDefaultUncaughtExceptionHandler(this);//NOSONAR
    }

    @Override
    public boolean isDeviceProtectedStorage() {
        return false;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        sApplication = this;
    }

    public static Application getApplication() {
        return sApplication;
    }

    public static void setApplication(Object application) {
        if (sApplication == null) {
            sApplication = (Application) application;
        }
    }

    public static Object getLocalBroadcastManager() {
        return sLocalBroadcastManager;
    }

    public static final void setLocalBroadcastManager(Object localBroadcastManager) {
        sLocalBroadcastManager = localBroadcastManager;
    }

    @Override
    public void uncaughtException(Thread thread, Throwable ex) {
        onFatalException();
        mDefaultExceptionHandler.uncaughtException(thread, ex);
    }

    protected void onFatalException() {
        Log.d(TAG, "onFatalException");
    }

    public AssetManager getAssetsInt() {
        return getBaseContext().getAssets();
    }

    @Override
    public AssetManager getAssets() {
        Log.w(TAG, "Calling of getAssets() on " + this +
                        " detected, please use getContext().getAssets() from MeaaFragment",
                new Exception());
        return getAssetsInt();
    }

    @Override
    public ClassLoader getClassLoader() {
        ClassLoader cl = MeaaClassLoader.getClassLoader();
        if (cl == null) {
            MeaaClassLoader.initialize(super.getBaseContext());
            cl = MeaaClassLoader.getClassLoader();
        }
        if (cl == null) {
            cl = super.getClassLoader();
        }
        return cl;
    }
}
