/**
 * @file        DevicePowerManager.java
 * @brief       Class handles the connection binding to the vehicle service manager
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Nikhil Raj
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager;

import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceManagerServiceLogIds;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceServiceConstants;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Class used to handle vehicle power states
 */
public class DevicePowerManager {
    /**
     * DevicePowerManger instance for singleton
     */
    private static DevicePowerManager sInstance = null;
    /**
     * Instance of LogUtility
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.DEV_MGR_SRV_FUNCTION_ID);
    /**
     * String constant holding DeviceMirrorManager package name
     */
    private static final String DEVICE_MIRROR_SERVICE_NAME = "com.ts.smartprojection.projectionservice.LinkService";
    /**
     * Vehicle power service manager member variable declaration
     */
    private VehiclePowerServiceManager mVehiclePowerServiceManager;

    /**
     * @brief Empty private constructor to make this class a singleton
     */
    private DevicePowerManager() {

    }

    /**
     * @brief Method to get instance of DevicePowerManager class
     * @return instance of DevicePowerManager
     */
    public static synchronized DevicePowerManager getInstance() {
        TraceLog.entryLog();
        if (sInstance == null) {
            sInstance = new DevicePowerManager();
        }
        TraceLog.exitLog();
        return sInstance;
    }

    /**
     * @brief Method to initialise DevicePowerManager
     */
    public void init() {
        TraceLog.entryLog();
        ExtSrvManager extSrvManager = ExtSrvManager.getInstance();
        IBinder vehiclePowerServiceBinder
                = extSrvManager.getService(Const.VEHICLE_POWER_SERVICE);
        setVehicleBinder(vehiclePowerServiceBinder);
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "VehiclePowerServiceManager initialized...");
        sLogUtility.info(DeviceManagerServiceLogIds
                        .DEV_MGR_SRV_DEVICE_POWER_MANAGER_VEHICLE_POWER_INITIALIZED,
                "VehiclePowerServiceManager");
        TraceLog.exitLog();
    }

    /**
     * @brief : Method used to set binder for vehicle power service manager
     * @param binder : IBinder object
     */
    public void setVehicleBinder(IBinder binder) {
        if (binder != null) {
            VehiclePowerServiceManager.setBinder(binder);
            mVehiclePowerServiceManager = VehiclePowerServiceManager.getInstance();
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "VehiclePowerServiceManager object is null");
            sLogUtility.warn(DeviceManagerServiceLogIds.DEV_MGR_SRV_DEVICE_POWER_MANAGER_EHICLE_POWER_OBJECT_NULL);
        }
    }

    /**
     * @brief Method to subscribe to vehicle power manager callbacks
     * @param vehiclePowerServiceListener callback listener for vehicle power service callbacks
     */
    public void subscribe(IVehiclePowerServiceListener vehiclePowerServiceListener) {
        TraceLog.entryLog();
        if (mVehiclePowerServiceManager != null && vehiclePowerServiceListener != null) {
            try {
                mVehiclePowerServiceManager.subscribeApp(vehiclePowerServiceListener,
                        DeviceServiceConstants.DEVICE_MANAGER_SERVICE_CLASS);
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mVehiclePowerServiceManager subscribed");
                sLogUtility.info(DeviceManagerServiceLogIds
                                .DEV_MGR_SRV_DEVICE_POWER_MANAGER_VEHICLE_POWER_SUBSCRIBED,
                        "VehiclePowerServiceManager subscribed");
            } catch (RemoteException remoteException) {
                TraceLog.exceptionLog("Vehicle power service subscribe exception ", remoteException);
                sLogUtility.warn(DeviceManagerServiceLogIds
                                .DEV_MGR_SRV_DEVICE_POWER_MANAGER_VEHICLE_POWER_SUBSCRIBE_EXCEPTION,
                        remoteException.getMessage());
            }
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "mVehiclePowerServiceManager == null "
                            + String.valueOf(mVehiclePowerServiceManager == null)
                            + ",vehiclePowerServiceListener == null "
                            + String.valueOf(vehiclePowerServiceListener == null));
            sLogUtility.warn(DeviceManagerServiceLogIds
                    .DEV_MGR_SRV_DEVICE_POWER_MANAGER_VEHICLE_POWER_SERVICE_MGR_OR_LISTENER_NULL);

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
                mVehiclePowerServiceManager.stopCompleteApp(DeviceServiceConstants.DEVICE_MANAGER_SERVICE_CLASS);
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "stopProcessingComplete done");
                sLogUtility.info(DeviceManagerServiceLogIds
                        .DEV_MGR_SRV_DEVICE_POWER_MANAGER_STOP_PROCESS_COMPLETED, "stopProcessingComplete");
            } catch (RemoteException remoteException) {
                TraceLog.exceptionLog(DeviceServiceConstants.TAG, remoteException);
                sLogUtility.warn(DeviceManagerServiceLogIds
                                .DEV_MGR_SRV_DEVICE_POWER_MANAGER_STOP_PROCESS_EXCEPTION,
                        remoteException.getMessage());
            }
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_DEVICE_POWER_MANAGER_STOP_PROCESS_COMPLETED_VECHICLE_SERVICE_MGR_NULL);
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
                mVehiclePowerServiceManager.startComplete(DeviceServiceConstants.DEVICE_MANAGER_SERVICE_CLASS);
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "notifyStartComplete done");
                sLogUtility.info(DeviceManagerServiceLogIds
                                .DEV_MGR_SRV_DEVICE_POWER_MANAGER_NOTIFY_START_COMPLETED, "notifyStartComplete");
            } catch (RemoteException remoteException) {
                TraceLog.exceptionLog(DeviceServiceConstants.TAG, remoteException);
                sLogUtility.warn(DeviceManagerServiceLogIds
                                .DEV_MGR_SRV_DEVICE_POWER_MANAGER_NOTIFY_START_COMPLETE_EXCEPTION,
                        remoteException.getMessage());
            }
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds
                    .DEV_MGR_SRV_DEVICE_POWER_MANAGER_NOTIFY_START_COMPLETED_VECHICLE_SERVICE_MGR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify app resume complete.
     * @param className : Class name.
     */
    public void resumeCompleteApp(String className) {
        TraceLog.entryLog();
        if (mVehiclePowerServiceManager != null) {
            try {
                mVehiclePowerServiceManager.resumeCompleteApp(className);
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "resumeCompleteApp done");
            } catch (RemoteException remoteException) {
                TraceLog.exceptionLog(DeviceServiceConstants.TAG, remoteException);
            }
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "resumeCompleteApp "
                    + "mVehiclePowerServiceManager null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify app restart complete.
     * @param className : Class name.
     */
    public void restartCompleteApp(String className) {
        TraceLog.entryLog();
        if (mVehiclePowerServiceManager != null) {
            try {
                mVehiclePowerServiceManager.restartCompleteApp(className);
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "restartCompleteApp done");
            } catch (RemoteException remoteException) {
                TraceLog.exceptionLog(DeviceServiceConstants.TAG, remoteException);
            }
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "restartCompleteApp "
                    + "mVehiclePowerServiceManager null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Get DMM service start state.
     * @return boolean:true,If DMM service started
     */
    public boolean isDmmServiceStarted() {
        TraceLog.entryLog();
        boolean started = false;
        if (mVehiclePowerServiceManager != null) {
            try {
                started = mVehiclePowerServiceManager.isServiceStarted(DEVICE_MIRROR_SERVICE_NAME);
            } catch (RemoteException remoteException) {
                TraceLog.exceptionLog(DeviceServiceConstants.TAG, remoteException);
                sLogUtility.warn(DeviceManagerServiceLogIds
                                .DEV_MGR_SRV_DPM_IS_DMM_SERVICE_STARTED_EXCEPTION,
                        remoteException.getMessage());
            }
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds
                    .DEV_MGR_SRV_DPM_IS_DMM_SERVICE_STARTED_VECHICLE_SERVICE_MGR_NULL);
        }
        sLogUtility.info(DeviceManagerServiceLogIds
                .DEV_MGR_SRV_DPM_IS_DMM_SERVICE_STARTED, started);
        TraceLog.exitLog();
        return started;
    }
}