/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.navigationbar.utils;

import android.app.ActivityManager;
import android.app.ActivityManager.StackInfo;
import android.app.IActivityManager;
import android.app.IProcessObserver;
import android.app.TaskStackListener;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.RemoteException;
import android.view.Display;
import android.view.WindowManager;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.android.systemui.service.statusbar.Starter;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import static com.mitsubishielectric.ahu.hmi.support.systemui.MenuBarSupport.EXTRA_TOP_TASK_PACKAGE;
import static com.mitsubishielectric.ahu.hmi.support.systemui.MenuBarSupport.TOP_TASK_CHANGED_ACTION;

/**
 * Created by artur.menchenko@globallogic.com on 19.10.18.
 */
public final class TaskNotificationProvider {

    private static String TAG = TaskNotificationProvider.class.getSimpleName();
    private final Handler mUIHandler = new Handler(Looper.getMainLooper());
    private Handler mBackgroundHandler;

    private final Context mContext;
    private String mTopPackageName;
    private String mTopActivityName;

    private final Set<WeakReference<TopPackageChangeListener>> mTopPackageChangeListeners =
            Collections.synchronizedSet(new HashSet<>());
    private final WindowManager mWm;

    public TaskNotificationProvider(Context ctx) {
        registerProcessAndTaskListeners();
        mContext = ctx.getApplicationContext();
        mWm = mContext.getSystemService(WindowManager.class);
        HandlerThread ht = new HandlerThread("TaskNotificationProvider_HandlerThread");
        ht.start();
        mBackgroundHandler = new Handler(ht.getLooper());
        // in order to retrieve initial mTopPackageName
        requestUpdatingTask();
    }

    public void getTopPackageName(TopPackageFetchCompleteCallback callback) {
        if (mTopPackageName == null || mTopActivityName == null) {
            mBackgroundHandler.post(new ProcessTopTaskRunnable(callback));
        } else {
            callback.onComplete(mTopPackageName, mTopActivityName);
        }
    }

    public void subscribeTopPackageChange(TopPackageChangeListener listener) {
        if (listener == null) {
            return;
        }
        synchronized (mTopPackageChangeListeners) {
            mTopPackageChangeListeners.add(new WeakReference<>(listener));
        }
        if (mTopPackageName != null && mTopActivityName != null) {
            listener.onChange(mTopPackageName, mTopActivityName);
        }
    }

    private void registerProcessAndTaskListeners() {
        final IActivityManager activityManager = ActivityManager.getService();
        try {
            activityManager.registerProcessObserver(new ProcessObserver());
            activityManager.registerTaskStackListener(new TaskListener());
        } catch (RemoteException e) {
            GLog.w(TAG, "cannot register activity monitor");
        }
    }

    private class ProcessObserver extends IProcessObserver.Stub {

        @Override
        public void onForegroundActivitiesChanged(int pid, int uid, boolean foregroundActivities) {
            final String log = String.format(Locale.US, "onForegroundActivitiesChanged uid %d " +
                            "pid %d fg %b", uid, pid, foregroundActivities);
            GLog.d(TAG, log);
            requestUpdatingTask();
        }
        @Override
        public void onForegroundServicesChanged(int pid, int uid, int serviceTypes) {
            final String log = String.format(Locale.US, "onForegroundServicesChanged uid %d " +
                    "pid %d serviceTypes %d", uid, pid, serviceTypes);
            GLog.d(TAG, log);
        }

        @Override
        public void onProcessDied(int pid, int uid) {
            GLog.d(TAG, "onProcessDied: " + pid);
        }
    }

    private class TaskListener extends TaskStackListener {
        @Override
        public void onTaskStackChanged() {
            GLog.d(TAG, "onTaskStackChanged");
            requestUpdatingTask();
        }
    }

    private void requestUpdatingTask() {
        mBackgroundHandler.removeCallbacksAndMessages(TAG);
        mBackgroundHandler.postAtTime(new ProcessTopTaskRunnable(null), TAG, 0);
    }

    private class ProcessTopTaskRunnable implements Runnable {
        @Nullable
        private TopPackageFetchCompleteCallback completeCallback;

        ProcessTopTaskRunnable(@Nullable TopPackageFetchCompleteCallback c) {
            completeCallback = c;
        }

        @Override
        public void run() {
            IActivityManager mAm = ActivityManager.getService();
            try {
                List<StackInfo> stackInfos = mAm.getAllStackInfos();
                final Display defaultDisplay = mWm.getDefaultDisplay();
                final int displayId = defaultDisplay.getDisplayId();
                if (stackInfos != null && !stackInfos.isEmpty()) {
                    for (StackInfo stackInfo : stackInfos) {
                        if (stackInfo.displayId == displayId) {
                            ComponentName componentName = stackInfo.topActivity;
                            if (componentName != null) {
                                setTopPackageName(componentName.getPackageName(),
                                        componentName.getClassName());
                            }
                            return;
                        }
                    }
                }
            } catch (RemoteException e) {
                GLog.w("ActivityManager", "cannot getTasks");
            }
        }

        private void setTopPackageName(String topPackageName, String topActivityName) {
            mUIHandler.post(() -> {
                GLog.d(TAG, "setTopPackageName: " + topPackageName);
                if (topPackageName != null && topActivityName != null) {
                    if (completeCallback != null) {
                        //someone exclusively requested to fetch top task
                        completeCallback.onComplete(topPackageName, topActivityName);
                    } else {
                        //general top task update
                        if (!topPackageName.equals(mTopPackageName) &&
                                !(topActivityName.equals(mTopActivityName))) {
                            mTopPackageName = topPackageName;
                            mTopActivityName= topActivityName;
                            notifyTopPackageChanged(mTopPackageName);
                            notifyTopPackageChangedListeners(mTopPackageName, mTopActivityName);
                        }
                    }
                }
            });
        }

        private void notifyTopPackageChanged(String packageName) {
            Intent i = new Intent(TOP_TASK_CHANGED_ACTION);
            i.putExtra(EXTRA_TOP_TASK_PACKAGE, packageName);
            Starter.getInstance().sendBroadCast(mContext, i);
        }

        private void notifyTopPackageChangedListeners(String packageName, String activityName) {
            synchronized (mTopPackageChangeListeners) {
                List<WeakReference<TopPackageChangeListener>> expiredListeners = new ArrayList<>();
                for (WeakReference<TopPackageChangeListener> w: mTopPackageChangeListeners) {
                    if (w != null) {
                        TopPackageChangeListener l = w.get();
                        if (l != null) {
                            l.onChange(packageName, activityName);
                        } else {
                            expiredListeners.add(w);
                        }
                    }
                }
                for (WeakReference<TopPackageChangeListener> expiredReference : expiredListeners) {
                    mTopPackageChangeListeners.remove(expiredReference);
                }
            }
        }
    }

    public interface TopPackageFetchCompleteCallback {
        void onComplete(@NonNull String topPackage, @NonNull String topActivity);
    }

    public interface TopPackageChangeListener {
        void onChange(@NonNull String topPackage, @NonNull String topActivity);
    }
}
