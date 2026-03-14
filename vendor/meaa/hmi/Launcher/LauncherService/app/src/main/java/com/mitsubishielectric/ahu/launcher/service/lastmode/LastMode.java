/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.service.lastmode;

import android.content.ActivityNotFoundException;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.RemoteException;
import android.preference.PreferenceManager;
import android.text.TextUtils;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.common.platformservices.PlatformServicesManager;

import com.mitsubishielectric.ahu.launcher.service.R;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IHmiLastModeReadyListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import com.mitsubishielectric.ahu.launcher.service.account.AccountChangeNotifier;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSet;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.IFeatureSetService;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import static com.mitsubishielectric.ahu.hmi.support.systemui.StatusBarSupport.EXTRA_TOP_TASK_PACKAGE;
import static com.mitsubishielectric.ahu.hmi.support.systemui.StatusBarSupport.TOP_TASK_CHANGED_ACTION;
import static com.mitsubishielectric.ahu.hmi.support.systemui.MenuBarSupport.MENU_BAR_APPLICATION_CHANGED_BY_USER_ACTION;
import static com.mitsubishielectric.ahu.hmi.support.systemui.MenuBarSupport.EXTRA_ACTIVE_MENU_BAR_APPLICATION_PACKAGE;

/**
 * Created by artur.menchenko@globallogic.com on 02/04/20.
 */
public final class LastMode {
    private static final String TAG = LastMode.class.getSimpleName();
    private static final String VPS_TAG = LastMode.class.getCanonicalName();
    public static final String LAST_RUNNING_TASK_KEY = "last_running_task";
    private static final String RESTORE_ON_RESUME_KEY = "restore_on_resume_key";

    private final AccountChangeNotifier mAccountChangeNotifier;
    private final Handler mH = new Handler();
    private final Handler mBackgroundHandler;
    private IFeatureSetService mFeatureSetService;
    private String mForegroundAppPackage;
    private String mLastModeSkippedPackage;
    private final SharedPreferences mSharedPreferences;
    @SuppressWarnings("FieldCanBeLocal")
    private final PlatformServicesManager mPlatformServicesManager;
    private boolean mLastModeReady = false;
    private boolean mRestoreOnResume;
    private IInfotainmentStateManagerService mIsmService;
    private final Context mContext;

    private final List<String> mLastModeSkipPackages;
    private final List<String> mLastModeRestorePackages;
    private final List<String> mLastModeSkipOnSavePackages;

    public LastMode(Context context, AccountChangeNotifier accountChangeNotifier) {
        String logString = String.format(Locale.US, "init(%s); this = %s", context, this);
        GLog.d(TAG, logString);
        mContext = context;
        mAccountChangeNotifier = accountChangeNotifier;
        mPlatformServicesManager = new PlatformServicesManager(context);

        mForegroundAppPackage = context.getResources().getString(R.string.launcher_package_name);
        mSharedPreferences = PreferenceManager.getDefaultSharedPreferences(context);

        context.registerReceiver(
                mForegroundAppPackageBroadcastReceiver, new IntentFilter(TOP_TASK_CHANGED_ACTION));
        context.registerReceiver(
                mMenuBarChosenByUserAppPackageBroadcastReceiver,
                new IntentFilter(MENU_BAR_APPLICATION_CHANGED_BY_USER_ACTION));

        mLastModeSkipPackages = Arrays.asList(
                context.getResources().getStringArray(R.array.last_mode_skip_packages));
        mLastModeRestorePackages = Arrays.asList(
                context.getResources().getStringArray(R.array.last_mode_restore_packages));
        mLastModeSkipOnSavePackages = Arrays.asList(
                context.getResources().getStringArray(R.array.last_mode_skip_on_save_packages));

        HandlerThread handlerThread = new HandlerThread("LastMode_HandlerThread");
        handlerThread.start();
        mBackgroundHandler = new Handler(handlerThread.getLooper());

        mPlatformServicesManager.subscribeVPMService(binder -> {
            if (binder != null) {
                VehiclePowerServiceManager.setBinder(binder);
                VehiclePowerServiceManager vpsm = VehiclePowerServiceManager.getInstance();
                try {
                    vpsm.subscribeApp(mVehiclePowerServiceListener, VPS_TAG);
                } catch (RemoteException e) {
                    GLog.d(TAG, "failed to subscribe mVehiclePowerServiceListener");
                }
            }
        });
        mPlatformServicesManager.subscribeISMService(binder -> {
            if (binder != null) {
                mIsmService = IInfotainmentStateManagerService.Stub.asInterface(binder);
                GLog.d(TAG, "ISM Service connected");
                try {
                    mIsmService.subscribeHmiLastModeReady(new IHmiLastModeReadyListener.Stub() {
                        @Override
                        public void notifyLastModeReady() {
                            GLog.d(TAG, "STARTING LAST MODE");
                            mLastModeReady = true;
                            tryRestoreLastRunningTask(false);
                        }
                    });
                } catch (RemoteException e) {
                    GLog.d(TAG, "Request to ISM failed");
                }
            }
        });

        mPlatformServicesManager.subscribeFeatureSetService(binder -> {
            GLog.d(TAG, "subscribeFSS(): binder = " + binder);
            if (binder == null) {
                return;
            }
            mFeatureSetService = IFeatureSetService.Stub.asInterface(binder);
            GLog.d(TAG, "subscribeFSS() setFeatureSetService " + mFeatureSetService);
            tryRestoreLastRunningTask(false);
        });
    }

    public void setLastModeSkippedPackage(@Nullable String packageName) {
        mLastModeSkippedPackage = packageName;
    }

    private void tryRestoreLastRunningTask(boolean onResume) {
        if (mFeatureSetService == null || !mLastModeReady) {
            GLog.d(TAG, "tryRestoreLastRunningTask() SKIP, mLastModeReady=" + mLastModeReady);
            return;
        }
        mH.post(() -> restoreLastRunningTask(onResume));
    }

    private void restoreLastRunningTask(boolean onResume) {
        GLog.d(TAG, "restoreLastRunningTask(): onResume = " + onResume);
        String lastRunningAppPackage =
                mSharedPreferences.getString(LAST_RUNNING_TASK_KEY, "");
        boolean restoreOnResume = mSharedPreferences.getBoolean(RESTORE_ON_RESUME_KEY, false);
        GLog.d(TAG, "Last running task: " + lastRunningAppPackage +
                ", restoreOnResume: " + restoreOnResume);
        boolean lastRunningAppVisible = TextUtils.equals(lastRunningAppPackage, mForegroundAppPackage);
        GLog.d(TAG, "Foreground app: " + mForegroundAppPackage +
                ", lastRunningAppVisible: " + lastRunningAppVisible);
        if (mContext == null) {
            GLog.d(TAG, "restoreLastRunningTask: mContext = null");
            return;
        }
        if (!lastRunningAppPackage.isEmpty()) {
            //Last running task should be launched only once, thus invalidate
            invalidateLastRunningTask();
            if (isSkip(lastRunningAppPackage, restoreOnResume)) {
                return;
            }

            Intent intent = null;
            if (!mLastModeRestorePackages.contains(lastRunningAppPackage)) {
                final String appDrawerPackageName =
                        mContext.getResources().getString(R.string.app_drawer_package_name);
                intent = mContext.getPackageManager().getLaunchIntentForPackage(appDrawerPackageName);
            } else if (!onResume || restoreOnResume || !lastRunningAppVisible) {
                intent = mContext.getPackageManager().getLaunchIntentForPackage(lastRunningAppPackage);
            }

            if (intent != null) {
                try {
                    GLog.d(TAG, "Launching: " + intent.toString());
                    mContext.startActivity(intent);
                } catch (SecurityException | ActivityNotFoundException e) {
                    GLog.d(TAG, e.getLocalizedMessage(), e);
                }
            } else {
                GLog.d(TAG, "Unable to retrieve launch intent for package: " +
                        lastRunningAppPackage + " or it is already running");
            }
        }
    }

    private boolean isSkip(String lastRunningAppPackage, boolean restoreOnResume) {
        return mLastModeSkipPackages.contains(lastRunningAppPackage)
                || isComfortSkip(lastRunningAppPackage)
                || isLauncherSkip(lastRunningAppPackage, restoreOnResume);
    }

    private boolean isComfortSkip(String lastRunningAppPackage) {
        boolean isSkip = false;
        final String comfortPackageName =
                mContext.getResources().getString(R.string.comfort_package_name);
        if (comfortPackageName.equals(lastRunningAppPackage)) {
            try {
                isSkip = !mFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_COMFORT.getFeatureId());
            } catch (RemoteException ignored) {
                //ignore
            }

        }
        GLog.d(TAG, "isAutoComfortAvailable available=" + isSkip);
        return isSkip;
    }

    private boolean isLauncherSkip(String lastRunningAppPackage, boolean restoreOnResume) {
        final String launcherPackageName =
                mContext.getResources().getString(R.string.launcher_package_name);
        return TextUtils.equals(lastRunningAppPackage, launcherPackageName) && !restoreOnResume;
    }

    private void saveLastRunningTask() {
        GLog.d(TAG, "saveLastRunningTask()");
        if (mForegroundAppPackage != null && !mForegroundAppPackage.isEmpty()) {
            mSharedPreferences.edit()
                    .putString(LAST_RUNNING_TASK_KEY, mForegroundAppPackage)
                    .putBoolean(RESTORE_ON_RESUME_KEY, mRestoreOnResume)
                    .apply();
            GLog.d(TAG, "Saved last activity: " + mForegroundAppPackage +
                    ", mRestoreOnResume: " + mRestoreOnResume);
        } else {
            GLog.d(TAG, "No running tasks found");
        }
    }

    private void invalidateLastRunningTask() {
        GLog.d(TAG, "invalidateLastRunningTask()");
        mSharedPreferences.edit()
                .putString(LAST_RUNNING_TASK_KEY, "")
                .putBoolean(RESTORE_ON_RESUME_KEY, false)
                .apply();
    }

    private final BroadcastReceiver mForegroundAppPackageBroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent != null && intent.getExtras() != null) {
                String newForegroundAppPackage = intent.getStringExtra(EXTRA_TOP_TASK_PACKAGE);
                handleTopApplicationChange(newForegroundAppPackage);
            }
        }
    };

    private final BroadcastReceiver mMenuBarChosenByUserAppPackageBroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent != null && intent.getExtras() != null) {
                String newForegroundAppPackage = intent.getStringExtra(EXTRA_ACTIVE_MENU_BAR_APPLICATION_PACKAGE);
                if (!mForegroundAppPackage.equals(newForegroundAppPackage)) {
                    GLog.d(TAG, "New menubar clicked item: " + newForegroundAppPackage);
                    handleTopApplicationChange(newForegroundAppPackage);
                }
            }
        }
    };

    private void handleTopApplicationChange(String newForegroundAppPackage) {
        mRestoreOnResume = false;
        boolean isForceSkip =
                TextUtils.equals(newForegroundAppPackage, mLastModeSkippedPackage);
        if (mLastModeSkipOnSavePackages.contains(newForegroundAppPackage) || isForceSkip) {
            // Skipping this packages to return to previous saved package
            mRestoreOnResume = isForceSkip;
            GLog.d(TAG, "Foreground app: " + newForegroundAppPackage +
                    ", isForceSkip: " + isForceSkip + ", skipping");
        } else {
            GLog.d(TAG, "Foreground app: " + newForegroundAppPackage);
            mForegroundAppPackage = newForegroundAppPackage;
        }
        mLastModeSkippedPackage = null;
    }

    /**
     * Receives notifications from vehicle power service.
     * Called on a background thread.
     */
    private final IVehiclePowerServiceListener mVehiclePowerServiceListener =
            new IVehiclePowerServiceListener.Stub() {
                @Override
                public void onAppStart() {
                    GLog.d(TAG, "onAppStart()");
                    try {
                        VehiclePowerServiceManager.getInstance()
                                .startComplete(VPS_TAG);
                    } catch (RemoteException e) {
                        GLog.w(TAG, "startComplete() failed");
                    }
                }

                @Override
                public void onAppRestart() {
                    GLog.d(TAG, "onAppRestart()");
                    mBackgroundHandler.post(() -> {
                        invalidateLastRunningTask();
                        mAccountChangeNotifier.notifyLastModeOnResume(true);
                    });
                    try {
                        VehiclePowerServiceManager.getInstance().restartCompleteApp(VPS_TAG);
                        GLog.d(TAG, "restartCompleteApp()");
                    } catch (RemoteException ignored) {
                        GLog.d(TAG, "restartCompleteApp() failed");
                    }
                }

                @Override
                public void onAppStop() {
                    GLog.d(TAG, "onAppStop()");
                    mBackgroundHandler.post(() -> {
                        try {
                            //all code in onAppStop() should be in this try{} block
                            saveLastRunningTask();
                            mAccountChangeNotifier.notifyLastModeOnResume(false);
                        } finally {
                            try {
                                VehiclePowerServiceManager.getInstance().stopCompleteApp(VPS_TAG);
                                GLog.d(TAG, "stopProcessingComplete()");
                            } catch (RemoteException ignored) {
                                GLog.d(TAG, "stopProcessingComplete() failed");
                            }
                        }
                    });
                }

                @Override
                public void onAppResume() {
                    GLog.d(TAG, "onAppResume()");
                    tryRestoreLastRunningTask(true);
                    mBackgroundHandler.post(() -> {
                        mAccountChangeNotifier.notifyLastModeOnResume(true);
                    });
                    try {
                        VehiclePowerServiceManager.getInstance().resumeCompleteApp(VPS_TAG);
                        GLog.d(TAG, "resumeCompleteApp()");
                    } catch (RemoteException ignored) {
                        GLog.d(TAG, "resumeCompleteApp() failed");
                    }
                }
            };
}
