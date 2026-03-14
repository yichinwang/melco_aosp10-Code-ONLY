/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appdrawer.utils;

import android.annotation.SuppressLint;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Process;

/**
 * Created by Tymofii Ostafiev (tymofii.ostafiev@globallogic.com)
 */
public final class BackgroundHandler {
    private Handler mBackgroundHandler;
    private HandlerThread mHandlerThread;

    private BackgroundHandler() {

    }

    public static BackgroundHandler getInstance() {
        return InstanceHolder.sInstance;
    }

    public void init() {
        if (mHandlerThread == null) {
            mHandlerThread = new HandlerThread("BackgroundHandler_Thread",
                    Process.THREAD_PRIORITY_BACKGROUND);
            mHandlerThread.start();
            mBackgroundHandler = new Handler(mHandlerThread.getLooper());
        }
    }

    public void post(Runnable runnable) {
        mBackgroundHandler.post(runnable);
    }

    private static class InstanceHolder {
        @SuppressLint("StaticFieldLeak")
        static final BackgroundHandler sInstance = new BackgroundHandler();
    }
}
