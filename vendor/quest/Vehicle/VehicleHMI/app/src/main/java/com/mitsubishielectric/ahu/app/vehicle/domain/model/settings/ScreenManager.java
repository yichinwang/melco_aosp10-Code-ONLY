/**
 * @file ScreenManager.java
 * @brief ScreenManager to get the top activity of the task/process
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Jeevanantham Nagarathinam
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.settings;

import android.app.ActivityManager;
import android.app.IActivityManager;
import android.app.IProcessObserver;
import android.app.TaskStackListener;
import android.content.Context;
import android.os.RemoteException;
import android.text.TextUtils;
import android.util.Log;

import com.mitsubishielectric.ahu.app.vehicle.common.components.Data;
import com.mitsubishielectric.ahu.app.vehicle.common.components.VehicleTripProperty;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.ExternalInputKeyServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.VehicleTripPropertyPool;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

public class ScreenManager {
    /**
     * Instance of ScreenManager.
     */
    private static ScreenManager sInstance;

    /**
     * Instance of ExternalInputKeyServiceInterfaceManager
     */
    private ExternalInputKeyServiceInterfaceManager mExternalInputKeyServiceInterfaceManager
            = ExternalInputKeyServiceInterfaceManager.getInstance();

    /**
     * Variable for getting Top Activity Name.
     */
    private String mTopActivityName;
    /**
     * Variable for getting last Activity Name.
     */
    private String mLastActivityName;
    /**
     * Variable for IActivityManager object.
     */
    private IActivityManager mIActivityManager = ActivityManager.getService();
    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;
    /**
     * Instance of Data
     */
    private Data mData = Data.getInstance();

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility
            .VF_HMI_FUNCTION_ID);

    /**
     * Instance of VehicleTripPropertyPool.
     */
    private VehicleTripProperty mScreenSize;
    /**
     * The TaskStackListener object definition.
     */
    private TaskStackListener mTaskStackListener = new TaskStackListener() {
        @Override
        public void onTaskStackChanged() throws RemoteException {
            TraceLog.entryLog();
            String packageName = getTopActivityName();
            if (!TextUtils.isEmpty(packageName)) {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "onTaskStackChanged topActivityName = "
                        + packageName);
                updateForegroundActivity(packageName);
            } else {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "onTaskStackChanged Textutils is empty");
            }
            TraceLog.exitLog();
        }
    };

    /**
     * Implementation of new IProcessObserver.Stub() to listen task stack changes from
     * ActivityManagerService.
     *
     */
    private IProcessObserver mProcessObserver = new IProcessObserver.Stub() {
        @Override
        public void onForegroundActivitiesChanged(int pid, int uid, boolean foregroundActivities) {
            TraceLog.entryLog();
            String packageName = getTopActivityName();
            if (!TextUtils.isEmpty(packageName)) {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "topActivityName = "
                        + packageName);
                updateForegroundActivity(packageName);
            } else {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "onForegroundActivitiesChanged- Textutils is empty");
            }
            TraceLog.exitLog();
        }

        @Override
        public void onProcessDied(int pid, int uid) throws RemoteException {
        }

        @Override
        public void onForegroundServicesChanged(int pid, int uid, int serviceTypes) {
        }
    };

    /**
     * @brief Constructor of ScreenManager.
     */
    private ScreenManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        mScreenSize = VehicleTripPropertyPool.getInstance().getObservable(
                VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE);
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
        try {
            if (mIActivityManager != null) {
                mIActivityManager.unregisterTaskStackListener(mTaskStackListener);
                mIActivityManager.unregisterProcessObserver(mProcessObserver);
            } else {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "SM init mIActivityManager is null");
            }
        } catch (RemoteException exception) {
            TraceLog.exceptionLog("ScreenManager Failed to call unregisterTaskStackListener", exception);
        }

        // Register mTaskStackListener to IActivityManager.
        try {
            if (mIActivityManager != null) {
                mIActivityManager.registerTaskStackListener(mTaskStackListener);
                mIActivityManager.registerProcessObserver(mProcessObserver);
            }
        } catch (RemoteException exception) {
            TraceLog.exceptionLog("ScreenManager Failed to call registerTaskStackListener", exception);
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
                    TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                            "getTopActivityName topActivityName = " + activityName);
                }
            } catch (RemoteException ex) {
                TraceLog.exceptionLog("getTopActivityName RemoteException", ex);
            }
        } else {
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "IActivityManager instance is null!");
        }
        TraceLog.exitLog();
        return activityName;
    }

    /**
     * @brief Method to get the package name by process Id
     * @param topActivity : top activity
     */
    private void updateForegroundActivity(String topActivity) {
        TraceLog.entryLog();
        if (mTopActivityName != null && mLastActivityName != null
                && !mTopActivityName.equals(topActivity)) {
            mLastActivityName = mTopActivityName;
        } else if (mLastActivityName == null) {
            mLastActivityName = topActivity;
        } else {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_ACTIVITY_NAME,
                    "mTopActivityName - " + mTopActivityName + " mLastActivityName - "
                            + mLastActivityName);
        }
        if (!topActivity.equals(VehicleHmiConstants.VEHICLE_PACKAGE_NAME)) {
            mExternalInputKeyServiceInterfaceManager.unSubscribeExternalKeyPress();
            mData.setmLoadTripSettingExtraValu(VehicleHmiConstants.CONSTANT_EXTRA_TRIP_SETTING_DEFAULT);
        }

        //To reset the camera status whenever the top activity change from Camera app.
        //Since HMI receive only camera enable status alone when change IGN status.
        if (!topActivity.equals(VehicleHmiConstants.REAR_VIEW_CAMERA_PACKAGE_NAME)
                && !topActivity.equals(VehicleHmiConstants.VEHICLE_PACKAGE_NAME)) {
            mData.clearmPickedPositions();
        }
        if (mLastActivityName.equals(VehicleHmiConstants.REAR_VIEW_CAMERA_PACKAGE_NAME)) {
            mData.setmIsRearCameraOpened(VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE);
        }


        mTopActivityName = topActivity;
        mData.setLastActivityName(mLastActivityName);
        mData.setTopActivityName(mTopActivityName);
        mData.setCurrentTopActivityName(mTopActivityName);
        TraceLog.exitLog();
    }
}
