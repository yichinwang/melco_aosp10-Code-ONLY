/**
 * @file        PhonePowerManager.java
 * @brief       Class handles the connection binding to the vehicle power service
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Nikhil Raj
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data;

import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceLogIds;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

public class PhonePowerManager {

    /**
     * instance of Cyclic Log
     */
    private static LogUtility sLogerInstance
            = LogUtility.getLogUtilityInstance(LogUtility.PHONE_SRV_FUNCTION_ID);

    /**
     * PhonePowerManager instance for singleton
     */
    private static PhonePowerManager sInstance = null;

    /**
     * Vehicle power service manager member variable declaration
     */
    private VehiclePowerServiceManager mVehiclePowerServiceManager;

    /**
     * @brief Default constructor of PhoneServiceManager.
     */
    private PhonePowerManager() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "PhonePowerManager : constructor");
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get instance of PhonePowerManager class
     * @return instance of PhonePowerManager
     */
    public static synchronized PhonePowerManager getInstance() {
        TraceLog.entryLog();
        if (sInstance == null) {
            sInstance = new PhonePowerManager();
        }
        TraceLog.exitLog();
        return sInstance;
    }

    /**
     * @brief Method to initialise PhonePowerManager
     */
    public void init() {
        TraceLog.entryLog();
        ExtSrvManager extSrvManager = ExtSrvManager.getInstance();
        IBinder vehiclePowerServiceBinder
                = extSrvManager.getService(Const.VEHICLE_POWER_SERVICE);
        if (vehiclePowerServiceBinder != null) {
            VehiclePowerServiceManager.setBinder(vehiclePowerServiceBinder);
            mVehiclePowerServiceManager = VehiclePowerServiceManager.getInstance();
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_EXT_SRV_MANAGER_OBJECT_IS_NULL);
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "extSrvManager object is null");
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "VehiclePowerServiceManager initialized...");
        TraceLog.exitLog();
    }

    /**
     * @brief Method to subscribe to vehicle power manager callbacks
     * @param vehiclePowerServiceListener callback listener for vehicle power service callbacks
     */
    public void subscribe(IVehiclePowerServiceListener vehiclePowerServiceListener) {
        TraceLog.entryLog();
        if (mVehiclePowerServiceManager != null && vehiclePowerServiceListener != null) {
            try {
                mVehiclePowerServiceManager
                        .subscribeApp(vehiclePowerServiceListener, PhoneServiceConstants.PHONE_SERVICE_CLASS);
                sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_VEHICLE_POWER_SERVICE_MANAGER_SUBSCRIBED);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "mVehiclePowerServiceManager subscribed");
            } catch (RemoteException remoteException) {
                TraceLog.exceptionLog("Vehicle power service subscribe exception ", remoteException);
                sLogerInstance.warn(PhoneServiceLogIds.PS_PPM_SUBSCRIBE_REMOTE_EXCEPTION,
                        remoteException.getMessage(),
                        "PhonePowerManager subscribe Vehicle power service subscribe exception "
                                + remoteException);
            }
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_VEHICLE_POWER_SERVICE_MANAGER_OBJECT_IS_NULL);
            sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_VEHICLE_POWER_SERVICE_LISTENER_OBJECT_IS_NULL);
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                    "mVehiclePowerServiceManager == null "
                            + String.valueOf(mVehiclePowerServiceManager == null)
                            + ",vehiclePowerServiceListener == null "
                            + String.valueOf(vehiclePowerServiceListener == null));
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify stop processing completion
     */
    public void handleNotifyStopComplete() {
        TraceLog.entryLog();
        if (mVehiclePowerServiceManager != null) {
            try {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "stopProcessingComplete is called");
                sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_STOP_PROCESSING_COMPLETE_CALLED,
                        "PhonePowerMananger stopProcessingComplete called");
                mVehiclePowerServiceManager.stopCompleteApp(PhoneServiceConstants.PHONE_SERVICE_CLASS);
                sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_STOP_PROCESSING_COMPLETE_DONE);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "stopProcessingComplete done");
            } catch (RemoteException remoteException) {
                TraceLog.exceptionLog(PhoneServiceConstants.TAG, remoteException);
                sLogerInstance.warn(PhoneServiceLogIds.PS_PPM_STOP_PROCESSING_COMPLETE_REMOTE_EXCEPTION,
                        remoteException.getMessage(), "stopProcessingComplete " + remoteException);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "mVehiclePowerServiceManager is null");
            sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_VEHICLE_POWER_SERVICE_MANAGER_IS_NULL,
                    "mVehiclePowerServiceManager is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify service start completion
     */
    public void handleNotifyStartComplete() {
        TraceLog.entryLog();
        if (mVehiclePowerServiceManager != null) {
            try {
                mVehiclePowerServiceManager.startComplete(PhoneServiceConstants.PHONE_SERVICE_CLASS);
                sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_NOTIFY_START_COMPLETE_DONE);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "notifyStartComplete done");
            } catch (RemoteException remoteException) {
                TraceLog.exceptionLog(PhoneServiceConstants.TAG, remoteException);
                sLogerInstance.warn(PhoneServiceLogIds.PS_PPM_NOTIFY_START_COMPLETE_REMOTE_EXCEPTION,
                        remoteException.getMessage(), "notifyStartComplete" + remoteException);
            }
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
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "resumeCompleteApp done");
            } catch (RemoteException remoteException) {
                TraceLog.exceptionLog(PhoneServiceConstants.TAG, remoteException);
            }
        } else {
            TraceLog.log(Log.WARN, PhoneServiceConstants.TAG, "resumeCompleteApp "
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
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "restartCompleteApp done");
            } catch (RemoteException remoteException) {
                TraceLog.exceptionLog(PhoneServiceConstants.TAG, remoteException);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "restartCompleteApp "
                    + "mVehiclePowerServiceManager null");
        }
        TraceLog.exitLog();
    }

}
