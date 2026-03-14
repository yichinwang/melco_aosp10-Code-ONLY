/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.model;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.RemoteException;
import android.os.SystemClock;
import android.util.Log;

import com.mitsubishielectric.ahu.hmi.common.platformservices.PlatformServicesManager;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.presentation.view.pageslist.Launcher;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IHmiLastModeReadyListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.lang.ref.WeakReference;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.concurrent.atomic.AtomicBoolean;

import static com.mitsubishielectric.ahu.hmi.support.systemui.StatusBarSupport.EXTRA_TOP_TASK_PACKAGE;
import static com.mitsubishielectric.ahu.hmi.support.systemui.StatusBarSupport.TOP_TASK_CHANGED_ACTION;

public class LauncherStartedWithoutSurfaceFlingerLayerChecker {
    private static final String LOG_TAG =
            LauncherStartedWithoutSurfaceFlingerLayerChecker.class.getSimpleName();
    private static final int DELAY_MS = 1000;
    private static final int EXPECTED_DEVICES_COUNT = 3; // StatusBar, NavBar, Launcher (or other)
    private Handler mBH; //background handler
    private HandlerThread mBHT; //background handler thread
    private String mForegroundAppPackage;
    private Context mContext;
    private final Object mToken = new Object();
    @SuppressWarnings("FieldCanBeLocal")
    private PlatformServicesManager mPlatformServicesManager;
    private IInfotainmentStateManagerService mIsmService;
    private final AtomicBoolean mLastModeReady = new AtomicBoolean(false);
    private final AtomicBoolean mShouldPerformCheck = new AtomicBoolean(false);
    private final ISMListener mISMListener = new ISMListener(this);
    private PlatformServicesManager.ServiceStateChangedCallback mISMCallback;
    private FinishApplicationCallback mFinishApplicationCallback;
    private BroadcastReceiver mForegroundAppPackageBroadcastReceiver;

    public LauncherStartedWithoutSurfaceFlingerLayerChecker() {
    }

    public void init(Context c, FinishApplicationCallback finishApplicationCallback) {
        mContext = c;
        mBHT = new HandlerThread("background");
        mBHT.start();
        mBH = new Handler(mBHT.getLooper());
        mForegroundAppPackageBroadcastReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                if (intent != null && intent.getExtras() != null) {
                    mForegroundAppPackage = intent.getStringExtra(EXTRA_TOP_TASK_PACKAGE);
                }
            }
        };
        mContext.registerReceiver(
                mForegroundAppPackageBroadcastReceiver, new IntentFilter(TOP_TASK_CHANGED_ACTION));
        mPlatformServicesManager = new PlatformServicesManager(mContext);
        mISMCallback = binder -> {
            if (binder != null) {
                mIsmService = IInfotainmentStateManagerService.Stub.asInterface(binder);
                try {
                    mIsmService.subscribeHmiLastModeReady(mISMListener);
                } catch (RemoteException ignored) {
                }
            }
        };
        mPlatformServicesManager.subscribeISMService(mISMCallback);
        mFinishApplicationCallback = finishApplicationCallback;
    }

    public void destroy() {
        if (mIsmService != null) {
            try {
                mIsmService.unsubscribeHmiLastModeReady(mISMListener);
            } catch (RemoteException ignored) {
            }
        }
        if (mISMCallback != null) {
            mPlatformServicesManager.unsubscribe(mISMCallback);
        }
        synchronized (mToken) {
            mBHT.quit();
            mBH = null;
            mBHT = null;
        }
        try {
            mContext.unregisterReceiver(mForegroundAppPackageBroadcastReceiver);
        } catch (Exception ignored) {}
        mContext = null;
        mFinishApplicationCallback = null;
        mForegroundAppPackageBroadcastReceiver = null;
    }

    public void startCheck() {
        mShouldPerformCheck.set(true);
        if (mBH != null) {
            GLog.d(LOG_TAG, "mBH != null");
            mBH.removeCallbacksAndMessages(mToken);
            mBH.postAtTime(this::checkIfLauncherLayerMissing, mToken,
                    SystemClock.uptimeMillis() + DELAY_MS);
        } else {
            GLog.d(LOG_TAG, "mBH == null");
        }
    }

    public void stopCheck() {
        mShouldPerformCheck.set(false);
        if (mBH != null) {
            GLog.d(LOG_TAG, "mBH != null");
            mBH.removeCallbacksAndMessages(mToken);
        } else  {
            GLog.d(LOG_TAG, "mBH == null");
        }
    }

    private void checkIfLauncherLayerMissing() {
        GLog.d(LOG_TAG, "checkIfLauncherLayerMissing() mLastModeReady = "
                + mLastModeReady.get() + " mShouldPerformCheck " + mShouldPerformCheck.get());
        if (mContext == null) {
            GLog.d(LOG_TAG, "mContext == null");
            return;
        }
        String packageName = mContext.getPackageName();
        if (!mLastModeReady.get()) {
            return;
        }
        if (!mShouldPerformCheck.get()) {
            return;
        }
        try {
            Process p = Runtime.getRuntime().exec("dumpsys SurfaceFlinger");
            try (BufferedReader bf = new BufferedReader(new InputStreamReader(p.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                boolean shouldCheck = false;
                boolean isLauncherLayerPresent = false;
                boolean isStatusBarLayerPresent = false;
                int devicesCount = 0;
                ArrayList<String> sfDevicesInfo = new ArrayList<>();
                line = bf.readLine();
                if (line == null) {
                    GLog.d(LOG_TAG, "dumpsys of SurfaceFlinger is empty, skipping check");
                    p.waitFor();
                    return;
                }
                while (line != null) {
                    if (line.contains("HWC layers:")) {
                        shouldCheck = true;
                    }

                    if (line.contains("h/w composer state:")) {
                        break;
                    }
                    if (shouldCheck) {
                        sfDevicesInfo.add(line);
                        if (line.contains(packageName)) {
                            isLauncherLayerPresent = true;
                        }
                        if (line.contains("StatusBar#0")) {
                            isStatusBarLayerPresent = true;
                        }
                        if (line.contains("DEVICE")) {
                            devicesCount++;
                        }
                    }
                    line = bf.readLine();
                }
                p.waitFor();
                if (isStatusBarLayerPresent && !isLauncherLayerPresent &&
                        (devicesCount < EXPECTED_DEVICES_COUNT)) {
                    GLog.d(LOG_TAG, "scheduleSelfLaunchAndDie: devicesCount = " + devicesCount);
                    sfDevicesInfo.forEach((dumpsysDeviceInfo) ->
                            GLog.d(LOG_TAG, "scheduleSelfLaunchAndDie: " + dumpsysDeviceInfo));
                    scheduleSelfLaunchAndDie();
                } else if (isStatusBarLayerPresent && isLauncherLayerPresent) {
                    GLog.d(LOG_TAG, "checkIfLauncherLayerMissing() - OK");
                } else {
                    synchronized (mToken) {
                        if (mBH != null) {
                            GLog.d(LOG_TAG, "rescheduling because bars are not present yet or another " +
                                    "layer (instead of launcher) is still displayed. devicesCount = " +
                                    devicesCount);
                            mBH.removeCallbacksAndMessages(mToken);
                            mBH.postAtTime(this::checkIfLauncherLayerMissing, mToken,
                                    SystemClock.uptimeMillis() + DELAY_MS);
                        } else {
                            GLog.d(LOG_TAG, "mBH == null");
                        }
                    }
                }
            }
        } catch (IOException ignored) {
            //ignore
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void scheduleSelfLaunchAndDie() {
        GLog.d(LOG_TAG, "scheduleSelfLaunchAndDie()");
        if (mContext == null) {
           return;
        }
        if (mContext.getPackageName().equals(mForegroundAppPackage)) {
            GLog.d(LOG_TAG, "Launcher is foreground, scheduling self launch");
            Log.d(LOG_TAG, "Launcher is foreground, scheduling self launch");
            //Schedule launcher activity restart
            Intent selfLaunchIntent = new Intent(mContext, Launcher.class);
            PendingIntent pendingIntent =
                    PendingIntent.getActivity(mContext, 0, selfLaunchIntent, 0);

            AlarmManager alarmManager = (AlarmManager)
                    mContext.getSystemService(Context.ALARM_SERVICE);
            if (alarmManager != null) {
                alarmManager.set(AlarmManager.ELAPSED_REALTIME_WAKEUP,
                        100, pendingIntent);
            }
        }
        //and finish application
        GLog.d(LOG_TAG, "Finish Launcher task due to SurfaceFlinger' failure");
        Log.d(LOG_TAG, "Finish Launcher task due to SurfaceFlinger' failure");
        if (mFinishApplicationCallback != null) {
            mFinishApplicationCallback.finishApplication();
        } else {
            android.os.Process.killProcess(android.os.Process.myPid());
        }
    }

    private static class ISMListener extends IHmiLastModeReadyListener.Stub {
        private final WeakReference<LauncherStartedWithoutSurfaceFlingerLayerChecker> mRef;

        public ISMListener(LauncherStartedWithoutSurfaceFlingerLayerChecker l) {
            mRef = new WeakReference<>(l);
        }

        @Override
        public void notifyLastModeReady() {
            LauncherStartedWithoutSurfaceFlingerLayerChecker instance = mRef.get();
            if (instance != null) {
                instance.mLastModeReady.set(true);
                synchronized (instance.mToken) {
                    if (instance.mBH != null) {
                        instance.mBH.removeCallbacksAndMessages(instance.mToken);
                        instance.mBH.postAtTime(instance::checkIfLauncherLayerMissing,
                                instance.mToken, SystemClock.uptimeMillis() + DELAY_MS);
                    } else {
                        GLog.d(LOG_TAG, "mBH == null");
                    }
                }
            }
        }
    }

    public static interface FinishApplicationCallback {
        void finishApplication();
    }
}
