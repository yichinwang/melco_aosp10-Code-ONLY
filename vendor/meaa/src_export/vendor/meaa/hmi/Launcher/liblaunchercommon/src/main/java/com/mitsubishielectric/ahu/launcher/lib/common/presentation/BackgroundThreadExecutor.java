/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.presentation;

import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import androidx.annotation.NonNull;

import java.util.concurrent.Executor;

/**
 * Created by Tymofii Ostafiev (tymofii.ostafiev@globallogic.com)
 */
public final class BackgroundThreadExecutor implements Executor {
    private final Handler mBackgroundHandler;

    public BackgroundThreadExecutor() {
        HandlerThread backgroundHandlerThread = new HandlerThread("BackgroundHandlerThread");
        backgroundHandlerThread.start();
        mBackgroundHandler = new Handler(backgroundHandlerThread.getLooper());
    }

    @Override
    public void execute(@NonNull Runnable command) {
        mBackgroundHandler.post(command);
    }

    public void executeAtTime(@NonNull Runnable command, Object token, long uptimeMillis) {
        mBackgroundHandler.postAtTime(command, token, uptimeMillis);
    }

    public void removeCallbacksAndMessages(Object token) {
        mBackgroundHandler.removeCallbacksAndMessages(token);
    }
}