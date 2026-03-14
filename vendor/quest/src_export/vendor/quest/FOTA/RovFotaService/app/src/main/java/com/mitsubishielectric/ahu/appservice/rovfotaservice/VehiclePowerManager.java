/**
 * @file VehiclePowerManager.java
 * @brief This file contains the vehicle power method implementation
 * @copyright COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Ebin Joy
 */

package com.mitsubishielectric.ahu.appservice.rovfotaservice;

import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.rovfotaservice.constants.RovFotaServiceConstants;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief VehiclePowerManager.java:
 *        VehiclePowerManager contains functionality to get services of VPS.
 */
public class VehiclePowerManager {

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * @brief Default constructor
     */
    public VehiclePowerManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FOTA_ROV_SRV_FUNCTION_ID);
        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE, "VehiclePowerManager ");
    }

    /**
     * @brief Method to initialize Vehicle Power Manager
     */
    public void init() {
        TraceLog.entryLog();
        ExtSrvManager extSrvManager = ExtSrvManager.getInstance();
        if (extSrvManager != null) {

            IBinder vehiclePowerServiceBinder = extSrvManager.getService(Const.VEHICLE_POWER_SERVICE);

            if (vehiclePowerServiceBinder != null) {
                VehiclePowerServiceManager.setBinder(vehiclePowerServiceBinder);
            } else {
                TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                        "vehiclePowerServiceManager object is null");
                mLogUtility.error(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "vehiclePowerServiceManager object is null");
            }
            TraceLog.log(Log.INFO, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    "VehiclePowerServiceManager initialized...");
        } else {
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE, "extSrvManager object is null");
            mLogUtility.error(LogUtility.OBJECT_REFERENCE_IS_NULL, "VehiclePowerServiceManager init"
                    + " extSrvManager");
        }
        TraceLog.exitLog();
    }

    /**
     * @param vehiclePowerServiceListener : callback listener for vehicle power service callbacks
     * @brief Method to subscribe vehicle power service listener
     */
    public void subscribe(IVehiclePowerServiceListener vehiclePowerServiceListener) {
        TraceLog.entryLog();
        if (vehiclePowerServiceListener != null) {
            try {
                VehiclePowerServiceManager.getInstance().subscribeApp(vehiclePowerServiceListener,
                        RovFotaServiceConstants.SERVICE_CLASS_NAME);
                TraceLog.log(Log.INFO, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE, "subscribeApp success");
            } catch (RemoteException e) {
                TraceLog.exceptionLog(RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE, e);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify stop processing completion
     */
    public void stopProcessingComplete() {
        TraceLog.entryLog();
        try {
            VehiclePowerServiceManager.getInstance().stopCompleteApp(RovFotaServiceConstants.SERVICE_CLASS_NAME);
            TraceLog.log(Log.INFO, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE, "stopProcessingComplete done");
        } catch (RemoteException e) {
            TraceLog.exceptionLog(RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE, e);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify service start completion
     */
    public void notifyStartComplete() {
        TraceLog.entryLog();
        try {
            VehiclePowerServiceManager.getInstance().startComplete(RovFotaServiceConstants.SERVICE_CLASS_NAME);
            TraceLog.log(Log.INFO, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE, "notifyStartComplete done");
        } catch (RemoteException e) {
            TraceLog.exceptionLog(RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE, e);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify resume completion
     */
    public void notifyResumeComplete() {
        TraceLog.entryLog();
        try {
            VehiclePowerServiceManager.getInstance().resumeCompleteApp(RovFotaServiceConstants.SERVICE_CLASS_NAME);
            TraceLog.log(Log.INFO, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE, "notifyResumeComplete done");
        } catch (RemoteException e) {
            TraceLog.exceptionLog(RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE, e);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify restart completion
     */
    public void notifyRestartComplete() {
        TraceLog.entryLog();
        try {
            VehiclePowerServiceManager.getInstance().restartCompleteApp(RovFotaServiceConstants.SERVICE_CLASS_NAME);
            TraceLog.log(Log.INFO, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE, "notifyRestartComplete done");
        } catch (RemoteException e) {
            TraceLog.exceptionLog(RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE, e);
        }
        TraceLog.exitLog();
    }
}
