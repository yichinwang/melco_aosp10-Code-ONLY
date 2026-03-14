/**
 * @file       VehiclePwrManager.java
 * @brief      VehiclePwrManager class interacts with VehiclePowerServiceManager.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Jayadev Sirurmath
 */

package com.mitsubishielectric.ahu.appservice.compassservice.data.power;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exceptionLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.compassservice.data.constants.CompassServiceConstants;
import com.mitsubishielectric.ahu.appservice.compassservice.data.constants.CompassServiceLogIds;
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
     * Member to hold the listeners of ICpuComBinderReceiver.
     */
    private ArrayList<IVehiclePwrBinderReceiver> mVehiclePwrBinderListener = new ArrayList<>();

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Default instance
     */
    private VehiclePwrManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.COMPASS_SRV_FUNCTION_ID);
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
            mLogUtility.info(CompassServiceLogIds
                            .COMPASS_SRV_VEHICLE_POWER_MANAGER_SETVEHICLEPWR_SERVICEBINDER,
                    "Null binder received for VehiclePowerService");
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
                    VehiclePowerServiceManager.getInstance()
                            .subscribeApp(vehiclePowerServiceListener, CompassServiceConstants.CLASS_NAME);
                } else {
                    mLogUtility.info(CompassServiceLogIds
                                    .COMPASS_SRV_VEHICLE_POWER_MANAGER_SUBSCRIBE_SERVICE,
                            "Null binder received for VehiclePowerService");
                }
            } catch (RemoteException remoteException) {
                exceptionLog("Remote Exception while subscribing to VehiclePowerService",
                        remoteException);
                mLogUtility.error(CompassServiceLogIds
                                .COMPASS_SRV_VEHICLE_POWER_MANAGER_SUBSCRIBE_SERVICE_EXCEPTION,
                        "Remote Exception while subscribing to VehiclePowerService");
            }
        } else {
            mLogUtility.info(CompassServiceLogIds
                            .COMPASS_SRV_VEHICLE_POWER_MANAGER_SUBSCRIBE_SERVICE_NULL_LISTENER,
                    "Null vehiclePowerServiceListener received while subscribeService");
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
                VehiclePowerServiceManager.getInstance().stopCompleteApp(CompassServiceConstants.CLASS_NAME);
            } else {
                mLogUtility.info(CompassServiceLogIds
                                .COMPASS_SRV_VEHICLE_POWER_MANAGER_STOPPROCESSINGCOMPLETE_NULL_INSTANCE,
                        "VehiclePowerServiceManager.getInstance() is null");
            }
        } catch (RemoteException remoteException) {
            exceptionLog("Remote Exception while sending to stopProcessingComplete",
                    remoteException);
            mLogUtility.error(CompassServiceLogIds
                            .COMPASS_SRV_VEHICLE_POWER_MANAGER_STOPPROCESSINGCOMPLETE_EXCEPTION,
                    "Remote Exception while sending to stopProcessingComplete");
        }
        exitLog();
    }

    /**
     * @brief Method to notify all listeners that the VehiclePowerServiceManager binder is set.
     */
    private void notifyVehiclePwrBinderReceived() {
        entryLog();
        mLogUtility.debug(CompassServiceLogIds.COMPASS_SRV_VEHICLE_POWER_MANAGER_BINDER_RECEIVED,
                "VehiclePwr listener size " + mVehiclePwrBinderListener.size());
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
                VehiclePowerServiceManager.getInstance().startComplete(CompassServiceConstants
                        .CLASS_NAME);
                mLogUtility.debug(CompassServiceLogIds
                                .COMPASS_SRV_VEHICLE_POWER_MANAGER_NOTIFYSTART_COMPLETE,
                        "notifyStartComplete done");
            } catch (RemoteException e) {
                exceptionLog("Remote Exception while sending to notifyStartComplete", e);
                mLogUtility.error(CompassServiceLogIds
                                .COMPASS_SRV_VEHICLE_POWER_MANAGER_NOTIFYSTARTCOMPLETE_EXCEPTION,
                        "Remote Exception while sending to notifyStartComplete");
            }
        }
        exitLog();
    }
}
