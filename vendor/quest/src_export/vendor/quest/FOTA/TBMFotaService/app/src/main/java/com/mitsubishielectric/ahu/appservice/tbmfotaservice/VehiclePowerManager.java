/**
 * @file       VehiclePowerManager.java
 * @brief      This file contains the vehicle power method implementation
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Nidheesh
 */

package com.mitsubishielectric.ahu.appservice.tbmfotaservice;

import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.tbmfotaservice.constants.TbmFotaServiceConstants;
import com.mitsubishielectric.ahu.appservice.tbmfotaservice.constants.TbmFotaServiceLogId;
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
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FOTA_TBM_SRV_FUNCTION_ID);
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
                mLogUtility.error(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "vehiclePowerServiceManager object is null");
            }
            mLogUtility.info(TbmFotaServiceLogId.TBM_FOTA_SERVICE_VEHICLE_POWER_MANAGER_INITIALISED);
        } else {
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
                VehiclePowerServiceManager.getInstance()
                        .subscribeApp(vehiclePowerServiceListener, TbmFotaServiceConstants.SERVICE_CLASS_NAME);
                mLogUtility.info(TbmFotaServiceLogId.TBM_FOTA_SERVICE_VEHICLE_POWER_MANAGER_SUBSCRIBE_APP);
            } catch (RemoteException e) {
                mLogUtility.error(TbmFotaServiceLogId.TBM_FOTA_SERVICE_VEHICLE_POWER_MANAGER_SUBSCRIBE_EXCEPTION,
                        e.getMessage());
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
            VehiclePowerServiceManager.getInstance().stopCompleteApp(TbmFotaServiceConstants.SERVICE_CLASS_NAME);
            mLogUtility.info(TbmFotaServiceLogId.TBM_FOTA_SERVICE_VEHICLE_POWER_MANAGER_STOP_PROCESSING_COMPLETE);
        } catch (RemoteException e) {
            mLogUtility.error(TbmFotaServiceLogId
                    .TBM_FOTA_SERVICE_VEHICLE_POWER_MANAGER_STOP_PROCESSING_COMPLETE_EXCEPTION, e.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify service start completion
     */
    public void notifyStartComplete() {
        TraceLog.entryLog();
        try {
            VehiclePowerServiceManager.getInstance().startComplete(TbmFotaServiceConstants.SERVICE_CLASS_NAME);
            mLogUtility.info(TbmFotaServiceLogId.TBM_FOTA_SERVICE_VEHICLE_POWER_MANAGER_NOTIFY_START_COMPLETE);
        } catch (RemoteException e) {
            mLogUtility.error(TbmFotaServiceLogId
                    .TBM_FOTA_SERVICE_VEHICLE_POWER_MANAGER_NOTIFY_START_COMPLETE_EXCEPTION, e.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify resume completion
     */
    public void notifyResumeComplete() {
        TraceLog.entryLog();
        try {
            VehiclePowerServiceManager.getInstance().resumeCompleteApp(TbmFotaServiceConstants.SERVICE_CLASS_NAME);
            mLogUtility.info(TbmFotaServiceLogId.TBM_FOTA_SERVICE_VEHICLE_POWER_MANAGER_NOTIFY_RESUME_COMPLETE);
        } catch (RemoteException e) {
            mLogUtility.error(TbmFotaServiceLogId
                    .TBM_FOTA_SERVICE_VEHICLE_POWER_MANAGER_NOTIFY_RESUME_COMPLETE_EXCEPTION, e.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify restart completion
     */
    public void notifyRestartComplete() {
        TraceLog.entryLog();
        try {
            VehiclePowerServiceManager.getInstance().restartCompleteApp(TbmFotaServiceConstants.SERVICE_CLASS_NAME);
            mLogUtility.info(TbmFotaServiceLogId.TBM_FOTA_SERVICE_VEHICLE_POWER_MANAGER_NOTIFY_RESTART_COMPLETE);
        } catch (RemoteException e) {
            mLogUtility.error(TbmFotaServiceLogId
                    .TBM_FOTA_SERVICE_VEHICLE_POWER_MANAGER_NOTIFY_RESTART_COMPLETE_EXCEPTION, e.getMessage());
        }
        TraceLog.exitLog();
    }
}
