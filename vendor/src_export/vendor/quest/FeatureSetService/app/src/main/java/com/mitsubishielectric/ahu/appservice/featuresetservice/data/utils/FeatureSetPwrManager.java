/**
 * @file       FeatureSetPwrManager.java
 * @brief      FeatureSetPwrManager class interacts with VehiclePowerServiceManager.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Unnikrishnan SR
 */

package com.mitsubishielectric.ahu.appservice.featuresetservice.data.utils;

import static com.mitsubishielectric.ahu.appservice.featuresetservice.constants.Constants.TAG;

import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.featuresetservice.constants.Constants;
import com.mitsubishielectric.ahu.appservice.featuresetservice.constants.FeatureSetServiceLogIds;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief FeatureSetPwrManager class interacts with VehiclePowerServiceManager.
 */
public class FeatureSetPwrManager {

    /**
     * Member variable to hold the static instance of FeatureSetPwrManager.
     */
    private static FeatureSetPwrManager sInstance;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Member variable to keep the object of VehiclePowerServiceManager
     */
    private VehiclePowerServiceManager mVehiclePowerServiceManager;


    /**
     * @brief Default constructor
     */
    private FeatureSetPwrManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FEATURE_SET_SRV_FUNCTION_ID);
    }

    /**
     * @brief Method to get static instance of FeatureSetPwrManager.
     * @return FeatureSetPwrManager : Instance of FeatureSetPwrManager.
     */
    public static synchronized FeatureSetPwrManager getInstance() {
        TraceLog.entryLog();
        if (sInstance == null) {
            sInstance = new FeatureSetPwrManager();
        }
        TraceLog.exitLog();
        return sInstance;
    }

    /**
     * @brief Method to initialize Media Power Manager
     */
    public void init() {
        try {
            TraceLog.entryLog();
            ExtSrvManager extSrvManager = ExtSrvManager.getInstance();
            if (extSrvManager != null) {
                IBinder vehiclePowerServiceManager = extSrvManager.getService(Const.VEHICLE_POWER_SERVICE);
                initialize(vehiclePowerServiceManager);
            }
            TraceLog.exitLog();
        } catch (RuntimeException remoteException) {
            TraceLog.exceptionLog(TAG, remoteException);
        }
    }

    /**
     * @brief Method to initialize Power Service Manager
     * @param vehiclePowerServiceManager : instance of IBinder
     */
    private void initialize(IBinder vehiclePowerServiceManager) {
        if (vehiclePowerServiceManager != null) {
            VehiclePowerServiceManager.setBinder(vehiclePowerServiceManager);
            mVehiclePowerServiceManager = VehiclePowerServiceManager.getInstance();
            mLogUtility.info(FeatureSetServiceLogIds
                    .FSS_POW_MANAGER_INITIALIZED);
        } else {
            mLogUtility.error(LogUtility.OBJECT_REFERENCE_IS_NULL, "vehiclePowerServiceManager");
        }
    }

    /**
     * @brief Method to subscribe vehicle power service listener
     * @param vehiclePowerServiceListener : callback listener for vehicle power service callbacks
     */
    public void subscribe(IVehiclePowerServiceListener vehiclePowerServiceListener) {
        TraceLog.entryLog();
        if (mVehiclePowerServiceManager != null && vehiclePowerServiceListener != null) {
            try {
                mVehiclePowerServiceManager.subscribeApp(
                        vehiclePowerServiceListener, Constants.CLASS_NAME);
                mLogUtility.info(FeatureSetServiceLogIds.FSS_POW_MANAGER_SUBSCRIBE_APP_SUCCESS);
            } catch (RemoteException e) {
                TraceLog.exceptionLog(TAG, e);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify stop processing completion
     */
    public void stopProcessingComplete() {
        TraceLog.entryLog();
        if (mVehiclePowerServiceManager != null) {
            try {
                mVehiclePowerServiceManager.stopCompleteApp(Constants.CLASS_NAME);
                mLogUtility.info(FeatureSetServiceLogIds.FSS_POW_MANAGER_STOP_PROCESSING_COMPLETE);
            } catch (RemoteException e) {
                TraceLog.exceptionLog(TAG, e);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify service start completion
     */
    public void notifyStartComplete() {
        TraceLog.entryLog();
        if (mVehiclePowerServiceManager != null) {
            try {
                mVehiclePowerServiceManager.startComplete(Constants.CLASS_NAME);
                mLogUtility.info(FeatureSetServiceLogIds.FSS_POW_MANAGER_NOTIFY_START_COMPLETE);
            } catch (RemoteException e) {
                TraceLog.exceptionLog(TAG, e);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify service restart completion
     */
    public void notifyAppRestartComplete() {
        TraceLog.entryLog();
        if (mVehiclePowerServiceManager != null) {
            try {
                mVehiclePowerServiceManager.restartCompleteApp(Constants.CLASS_NAME);
            } catch (RemoteException e) {
                TraceLog.exceptionLog(TAG, e);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify service resume completion
     */
    public void notifyAppResumeComplete() {
        TraceLog.entryLog();
        if (mVehiclePowerServiceManager != null) {
            try {
                mVehiclePowerServiceManager.resumeCompleteApp(Constants.CLASS_NAME);
            } catch (RemoteException e) {
                TraceLog.exceptionLog(TAG, e);
            }
        }
        TraceLog.exitLog();
    }
}
