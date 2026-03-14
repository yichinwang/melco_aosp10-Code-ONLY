/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.common;

import android.os.SystemClock;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.BackgroundThreadExecutor;

/**
 * Created by Tamara Sivtsova <tamara.sivtsova@globallogic.com>
 */
public class ShortcutUpdatesTimeoutController {
    private static final String TAG = ShortcutUpdatesTimeoutController.class.getSimpleName();
    private static final long RESPONSE_TIMEOUT_MS = 20000;
    private final BackgroundThreadExecutor mBackgroundExecutor;
    private final Object mScheduleCheckToken = new Object();
    private final Object mBackgroundHandlerLock = new Object();

    private ShortcutsUpdatesTimeoutListener mListener;

    public ShortcutUpdatesTimeoutController(BackgroundThreadExecutor backgroundThreadExecutor) {
        mBackgroundExecutor = backgroundThreadExecutor;
    }

    public void setTimeoutListener(ShortcutsUpdatesTimeoutListener listener) {
        GLog.d(TAG, "setTimeoutCallback(); listener = " + listener);
        mListener = listener;
    }

    public void destroy() {
        GLog.d(TAG, "destroy(); listener = " + mListener);
        synchronized (mBackgroundHandlerLock) {
            mListener = null;
            mBackgroundExecutor.removeCallbacksAndMessages(mScheduleCheckToken);
        }
    }

    public void startCountingUpdateTimeout() {
        GLog.d(TAG, "startCountingUpdateTimeout()");
        synchronized (mBackgroundHandlerLock) {
            mBackgroundExecutor.removeCallbacksAndMessages(mScheduleCheckToken);
            mBackgroundExecutor.executeAtTime(this::onTimerEnded, mScheduleCheckToken,
                    SystemClock.uptimeMillis() + RESPONSE_TIMEOUT_MS);
        }
    }

    private void onTimerEnded() {
        if (mListener != null) {
            GLog.d(TAG, "onTimerEnded; notify listener: " + mListener);
            mListener.notifyUpdateTimeExpired();
        }
    }

    public interface ShortcutsUpdatesTimeoutListener {
        void notifyUpdateTimeExpired();
    }
}
