/**
 * @file ScreenManager.java
 * @brief ScreenManager to get the top activity of the task/process
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *     ALL RIGHTS RESERVED
 * @author Jeevanantham Nagarathinam
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice;

import android.app.ActivityManager;
import android.app.IActivityManager;
import android.app.IProcessObserver;
import android.app.TaskStackListener;
import android.content.Context;
import android.os.RemoteException;
import android.text.TextUtils;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortSeatServiceLogId;
import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortSeatServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.popup.PopupControlManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant.HvacServiceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

public class ScreenManager {

    /**
     * Instance of ScreenManager.
     */
    private static ScreenManager sInstance;

    /**
     * Variable for getting Top Activity Name.
     */
    private String mTopActivityName;

    /**
     * Variable for getting last Activity Name.
     */
    private String mLastActivityName;

    /**
     * Instance of Util.
     */
    private Util mUtil = new Util();

    /**
     * Variable for IActivityManager object.
     */
    private IActivityManager mIActivityManager;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * The TaskStackListener object definition.
     */
    private TaskStackListener mTaskStackListener = new TaskStackListener() {
        @Override
        public void onTaskStackChanged() throws RemoteException {
            TraceLog.entryLog();
            String packageName = getTopActivityName();
            if (!TextUtils.isEmpty(packageName)) {
                TraceLog.log(Log.WARN, HvacServiceConstants.TAG, "onTaskStackChanged topActivityName = "
                    + packageName);
                updateForegroundActivity(packageName);
            }
            TraceLog.exitLog();
        }
    };

    /**
     * Implementation of new IProcessObserver.Stub() to listen task stack changes from
     * ActivityManagerService.
     */
    private IProcessObserver mProcessObserver = new IProcessObserver.Stub() {

        @Override
        public void onForegroundActivitiesChanged(int pid, int uid, boolean foregroundActivities) {
            TraceLog.entryLog();
            String packageName = getTopActivityName();
            if (!TextUtils.isEmpty(packageName)) {
                TraceLog.log(Log.WARN, HvacServiceConstants.TAG, "topActivityName = "
                    + packageName);
                updateForegroundActivity(packageName);
            } else {
                TraceLog.log(Log.WARN, HvacServiceConstants.TAG, " IProcessObserver packageName is null");
            }
            TraceLog.exitLog();
        }


        @Override
        public void onProcessDied(int pid, int uid) throws RemoteException {
            TraceLog.log(Log.WARN, HvacServiceConstants.TAG, "onProcessDied");
        }

        @Override
        public void onForegroundServicesChanged(int pid, int uid, int serviceTypes) {
            TraceLog.log(Log.WARN, HvacServiceConstants.TAG, "onForegroundServicesChanged");
        }
    };

    /**
     * @brief Constructor of ScreenManager.
     */
    private ScreenManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
    }

    /**
     * @brief Get instance of screen manager
     * @return MediaScreenManager: Instance of MediaScreenManager
     */
    public static ScreenManager getInstance() {
        TraceLog.entryLog();
        if (sInstance == null) {
            sInstance = new ScreenManager();
        }
        TraceLog.exitLog();
        return sInstance;
    }

    /**
     * @brief Initialization of screen manager
     * @param context : context
     */
    public void init(Context context) {
        TraceLog.entryLog();
        mIActivityManager = ActivityManager.getService();
        // Register mTaskStackListener to IActivityManager.
        try {
            mIActivityManager.registerTaskStackListener(mTaskStackListener);
            mIActivityManager.registerProcessObserver(mProcessObserver);
        } catch (RemoteException exception) {
            TraceLog.log(Log.WARN, HvacServiceConstants.TAG, "Failed to call registerTaskStackListener"
                + exception);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the top activityName.
     */
    public String getTopActivityName() {
        TraceLog.entryLog();
        String activityName = "";
        if (mIActivityManager != null) {
            try {
                List<ActivityManager.StackInfo> allStackInfo = mIActivityManager.getAllStackInfos();
                if (allStackInfo != null && allStackInfo.size() > 0 && allStackInfo.get(0).topActivity != null) {
                    activityName = allStackInfo.get(0).topActivity.getPackageName();
                    TraceLog.log(HvacServiceConstants.TAG, "getTopActivityName topActivityName = " + activityName);
                }
            } catch (RemoteException ex) {
                TraceLog.exceptionLog("getTopActivityName RemoteException", ex);
            }
        } else {
            TraceLog.log(Log.WARN, HvacServiceConstants.TAG, "IActivityManager instance is null!");
        }
        TraceLog.exitLog();
        return activityName;
    }

    /**
     * @brief Unregister Listeners
     */
    public void unregisterListeners() {
        TraceLog.entryLog();
        if (mIActivityManager != null) {
            // Register mTaskStackListener to IActivityManager.
            try {
                mIActivityManager.unregisterProcessObserver(mProcessObserver);
                mIActivityManager.unregisterTaskStackListener(mTaskStackListener);
            } catch (RemoteException exception) {
                TraceLog.log(Log.WARN, HvacServiceConstants.TAG, "Failed to call unregisterTaskStackListener"
                    + exception);
            }
        } else {
            TraceLog.log(Log.WARN, HvacServiceConstants.TAG, "mIActivityManager instance is NULL");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the package name by process Id
     * @param topActivity : top activity
     */
    private void updateForegroundActivity(String topActivity) {
        TraceLog.entryLog();

        TraceLog.log(Log.WARN, HvacServiceConstants.TAG, "updateForegroundActivity "
            + "mLastActivityName: " + mLastActivityName + " mTopActivityName : "
            + mTopActivityName + " new topActivity " + topActivity);
        if (mTopActivityName != null && mLastActivityName != null
            && !mTopActivityName.equals(topActivity)) {
            mLastActivityName = mTopActivityName;
        } else if (mLastActivityName == null) {
            mLastActivityName = topActivity;
        }

        updateComfortVisibility(topActivity);
        updateControlDdShortcutPopup(topActivity);

        mTopActivityName = topActivity;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to dismiss dd popup on switching from Launcher
     * @param topActivity : top activity
     */
    private void updateControlDdShortcutPopup(String topActivity) {
        if (mLastActivityName != null) {
            if (mLastActivityName.equals(HvacServiceConstants.LAUNCHER_PACKAGE_NAME)
                    && !topActivity.equals(HvacServiceConstants.LAUNCHER_PACKAGE_NAME)
                    && mUtil.getmShortcutDdPopup()) {
                PopupControlManager.getInstance().dismissDdPopupInShortcut();
            }
        }
    }

    /**
     * @brief Method to reset the widget/hmi visibility boolean on switching from Launcher
     * @param topActivity : top activity
     */
    private void updateComfortVisibility(String topActivity) {
        TraceLog.log(Log.INFO, HvacServiceConstants.TAG, "updateComfortVisibility mLastActivityName: "
                     + mLastActivityName + " topActivity : " + topActivity);
        mLogUtility.info(ComfortSeatServiceLogId.SM_UPDATE_COMFORT_VISIBILITY, "mLastActivityName: "
                + mLastActivityName + " topActivity : " + topActivity);
        if (mLastActivityName != null) {
            if (mLastActivityName.equals(HvacServiceConstants.LAUNCHER_PACKAGE_NAME)
                && !topActivity.equals(HvacServiceConstants.LAUNCHER_PACKAGE_NAME)) {
                HvacServiceManager.getInstance().updateClimateWidgetVisibility(false);
                ComfortSeatServiceManager.getInstance().updateWidgetVisibility(false);
            }
            if (mLastActivityName.equals(HvacServiceConstants.CLIMATE_PACKAGE_NAME)
                    && !topActivity.equals(HvacServiceConstants.CLIMATE_PACKAGE_NAME)) {
                TraceLog.log(Log.INFO, HvacServiceConstants.TAG,
                        "Visibility flag reset for Comfort and Shortcut screen");
                HvacServiceManager.getInstance().setComfortScreenAvailability(false);
                HvacServiceManager.getInstance().setRearScreenVisibility(false);
                ComfortSeatServiceManager.getInstance().setShortcutScreenVisible(false);
            }
        }
    }
}