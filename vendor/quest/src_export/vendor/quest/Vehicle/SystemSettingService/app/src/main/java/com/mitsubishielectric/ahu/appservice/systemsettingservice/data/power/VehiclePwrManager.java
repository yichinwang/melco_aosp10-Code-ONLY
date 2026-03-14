/**
 * @file       VehiclePwrManager.java
 * @brief      VehiclePwrManager class interacts with VehiclePowerServiceManager.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Jayadev Sirurmath
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.power;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceConstant;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceLogId;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.ArrayList;


/**
 * @brief VehiclePwrManager class interacts with VehiclePowerServiceManager.
 */
public class VehiclePwrManager implements IVehiclePwrManager {

    /**
     * Member variable to hold the static instance of VehiclePwrManager.
     */
    private static final VehiclePwrManager VEHICLE_PWR_MANAGER = new VehiclePwrManager();

    /**
     * Variable contains reference of LogUtility.
     */
    private LogUtility mLoggerInstance;

    /**
     * Member to hold the listeners of ICpuComBinderReceiver.
     */
    private ArrayList<IVehiclePwrBinderReceiver> mVehiclePwrBinderListener = new ArrayList<>();

    /**
     * Default constructor
     */
    private VehiclePwrManager() {
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);

    }

    /**
     * @brief Method to get static instance of VehiclePwrManager.
     * @return VehiclePwrManager : Instance of VehiclePwrManager.
     */
    public static VehiclePwrManager getInstance() {
        entryLog();
        exitLog();
        return VEHICLE_PWR_MANAGER;
    }

    /**
     * @brief This interface is used to notify listeners that VehiclePwrManager Binder is received.
     * @param vehiclePwrBinderReceiver : Instance of IVehiclePwrBinderReceiver.
     */
    @Override
    public void registerVehiclePwrBinderListener(IVehiclePwrBinderReceiver vehiclePwrBinderReceiver) {
        entryLog();
        mVehiclePwrBinderListener.add(vehiclePwrBinderReceiver);
        exitLog();
    }

    /**
     * @brief Method to set binder of VehiclePowerService.
     * @param binder : VehiclePowerService binder
     */
    @Override
    public void setVehiclePowerServiceBinder(IBinder binder) {
        entryLog();
        if (binder != null) {
            VehiclePowerServiceManager.setBinder(binder);
            notifyVehiclePwrBinderReceived();
        } else {
            mLoggerInstance.warn(SystemSettingServiceLogId.POWER_MNGR_NULL_BINDER_RECEIVED);
        }
        exitLog();
    }

    /**
     * @brief Method to subscribe for Vehicle Power Service Listener
     * @param vehiclePowerServiceListener : Instance of IVehiclePowerServiceListener.
     */
    @Override
    public void subscribeService(IVehiclePowerServiceListener vehiclePowerServiceListener) {
        entryLog();
        if (vehiclePowerServiceListener != null) {
            try {
                if (VehiclePowerServiceManager.getInstance() != null) {
                    VehiclePowerServiceManager.getInstance().subscribeApp(vehiclePowerServiceListener,
                            SystemSettingServiceConstant.CLASS_NAME);
                } else {
                    mLoggerInstance.warn(SystemSettingServiceLogId.POWER_MNGR_INSTANCE_NULL);
                }
            } catch (RemoteException remoteException) {
                mLoggerInstance.warn(SystemSettingServiceLogId.POWER_MNGR_SUBSCRIBE_EXCEPTION);
            }
        } else {
            mLoggerInstance.warn(SystemSettingServiceLogId.POWER_MNGR_SUBSCRIBE_NULL);
        }
        exitLog();
    }

    /**
     * @brief Method to notify app process completion.
     */
    @Override
    public void stopProcessingComplete() {
        entryLog();
        try {
            if (VehiclePowerServiceManager.getInstance() != null) {
                VehiclePowerServiceManager.getInstance().stopCompleteApp(SystemSettingServiceConstant.CLASS_NAME);
            } else {
                mLoggerInstance.warn(SystemSettingServiceLogId.POWER_MNGR_STOP_PROCESSING_INSTANCE_NULL);
            }
        } catch (RemoteException remoteException) {
            mLoggerInstance.warn(SystemSettingServiceLogId.POWER_MNGR_STOP_PROCESSING_EXCEPTION);

        }
        exitLog();
    }

    /**
     * @brief Method to notify all listeners that the VehiclePowerServiceManager binder is set.
     */
    private void notifyVehiclePwrBinderReceived() {
        entryLog();
        mLoggerInstance.info(SystemSettingServiceLogId.POWER_MNGR_LISTENER_SIZE, mVehiclePwrBinderListener.size());

        for (int index = 0; index < mVehiclePwrBinderListener.size(); index++) {
            mVehiclePwrBinderListener.get(index).onVehiclePwrManagerBinderReceived();
        }
        exitLog();
    }

    /**
     * @brief Method to notify service start completion
     */
    public void notifyStartComplete() {
        entryLog();
        if (VehiclePowerServiceManager.getInstance() != null) {
            try {
                VehiclePowerServiceManager.getInstance().startComplete(SystemSettingServiceConstant
                        .CLASS_NAME);
                mLoggerInstance.info(SystemSettingServiceLogId.POWER_MNGR_NOTIFY_START_COMPLETE);

            } catch (RemoteException exception) {
                mLoggerInstance.warn(SystemSettingServiceLogId.POWER_MNGR_NOTIFY_START_COMPLETE_EXCEPTION);

            }
        }
        exitLog();
    }

    /**
     * @brief Method to notify service restart completion
     */
    public void notifyRestartComplete() {
        entryLog();
        if (VehiclePowerServiceManager.getInstance() != null) {
            try {
                VehiclePowerServiceManager.getInstance()
                        .restartCompleteApp(SystemSettingServiceConstant.CLASS_NAME);
                Log.d("VehiclePwrManager",
                        "notifyRestart :VehiclePowerServiceManager not null");
            } catch (RemoteException remoteException) {
                mLoggerInstance.warn(SystemSettingServiceLogId.SYS_BIND_STATUS_REMOTE_EXCEPTION);
            }
        } else {
            mLoggerInstance.warn(SystemSettingServiceLogId.POWER_MNGR_INSTANCE_NULL);
        }
        exitLog();
    }

    /**
     * @brief Method to notify service Resume completion
     */
    public void notifyResumeComplete() {
        entryLog();
        if (VehiclePowerServiceManager.getInstance() != null) {
            try {
                VehiclePowerServiceManager.getInstance()
                        .resumeCompleteApp(SystemSettingServiceConstant.CLASS_NAME);
                Log.d("VehiclePwrManager",
                        "notifyResume :VehiclePowerServiceManager not null");
            } catch (RemoteException remoteException) {
                mLoggerInstance.warn(SystemSettingServiceLogId.SYS_BIND_STATUS_REMOTE_EXCEPTION);
            }
        } else {
            mLoggerInstance.warn(SystemSettingServiceLogId.POWER_MNGR_INSTANCE_NULL);
        }
        exitLog();
    }
}
