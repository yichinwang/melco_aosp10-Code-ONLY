/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.android.systemui.service.statusbar.data.group;

import android.os.Handler;
import android.os.Looper;
import androidx.annotation.NonNull;

import com.android.systemui.service.statusbar.utils.Utils;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Created by Sergii Muzychuk (sergii.muzychuk@globallogic.com) on 22.05.19.
 */
public class NotifyProvider {

    private static final String TAG = NotifyProvider.class.getSimpleName();

    private final Handler mHandlerMainThread;
    private final Runnable mUIRunnableNotifier;
    private ScheduledExecutorService mNotifyScheduler;

    public NotifyProvider(long initialDelay, long delay, @NonNull final NotifyListener listener) {
        GLog.d(TAG, "NotifyProvider: initialDelay: " + initialDelay + ";" + Utils.convertedTime(initialDelay) + "; delay:" + delay);
        mHandlerMainThread = new Handler(Looper.getMainLooper());
        mUIRunnableNotifier = createUINotifier(listener);
        setupNotify(initialDelay, delay);
    }

    private void setupNotify(long initialDelay, long sleepTime) {
        mNotifyScheduler = Executors.newSingleThreadScheduledExecutor();
        mNotifyScheduler.scheduleWithFixedDelay(
                createRunnableWork(),
                initialDelay,
                sleepTime,
                TimeUnit.MILLISECONDS);
    }

    private Runnable createUINotifier(@NonNull final NotifyListener listener) {
        return new Runnable() {
            @Override
            public void run() {
                GLog.d(TAG, "run: " + Thread.currentThread());
                listener.onUpdate();
            }
        };
    }

    private Runnable createRunnableWork() {
        return new Runnable() {
            @Override
            public void run() {
                GLog.d(TAG, "run: " + Thread.currentThread());
                mHandlerMainThread.post(mUIRunnableNotifier);
            }
        };
    }

    public void stop() {
        mNotifyScheduler.shutdown();
    }

    public interface NotifyListener {
        void onUpdate();
    }
}
