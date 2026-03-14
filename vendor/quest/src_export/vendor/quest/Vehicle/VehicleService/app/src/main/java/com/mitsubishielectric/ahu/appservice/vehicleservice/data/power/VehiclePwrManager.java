/**
 * @file VehiclePwrManager.java
 * @brief VehiclePwrManager class interacts with VehiclePowerServiceManager.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *     ALL RIGHTS RESERVED
 * @author Jayadev Sirurmath
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.data.power;

import static com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants.TAG;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceLogId;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;

/**
 * @brief VehiclePwrManager class interacts with VehiclePowerServiceManager.
 */
public class VehiclePwrManager implements IVehiclePwrManager {
    /**
     * Member variable to hold the static instance of VehiclePwrManager.
     */
    private static VehiclePwrManager sVehiclePwrManager;

    /**
     * Member to hold the listeners of IVehiclePwrServiceListener.
     */
    private ArrayList<IVehiclePwrServiceListener> mVehiclePwrServiceListener = new ArrayList<>();

    /**
     * Variable contains reference of LogUtility.
     */
    private LogUtility mLoggerInstance;

    /**
     * Member variable to hold the status of onAppStop received
     */
    private boolean mOnAppStopReceived = false;

    /**
     * Member variable to hold the instance of Power Service
     */
    private IVehiclePowerServiceListener mVehiclePowerServiceListener = new
        IVehiclePowerServiceListener.Stub() {
            /**
             * Receive APP_START_COLDBOOT notification
             */
            @Override
            public void onAppStart() {
                entryLog();
                mOnAppStopReceived = false;
                TraceLog.log(Log.WARN, TAG, "VehiclePwrManager notifyAppStart received in VehiclePowerServiceListener");
                mLoggerInstance.info(VehicleServiceLogId.POWER_MNGR_ON_APP_START_NOTIFIED);
                notifyVehiclePwrServiceListener(VehicleServiceConstants.VehiclePwrNotifyConstants.APP_START);
                exitLog();
            }

            /**
             * Receive APP_RESTART notification
             */
            @Override
            public void onAppRestart() {
                entryLog();
                mOnAppStopReceived = false;
                mLoggerInstance.info(VehicleServiceLogId.POWER_MNGR_ON_APP_RESTART_NOTIFIED);
                try {
                    VehiclePowerServiceManager.getInstance().restartCompleteApp(VehicleServiceConstants.CLASS_NAME);
                } catch (RemoteException remoteException) {
                    TraceLog.exceptionLog(VehicleServiceConstants.TAG, remoteException);
                }
                notifyVehiclePwrServiceListener(VehicleServiceConstants.VehiclePwrNotifyConstants.APP_RESTART);
                exitLog();
            }

            /**
             * Receive APP_STOP notification
             */
            @Override
            public void onAppStop() {
                entryLog();
                mOnAppStopReceived = true;
                mLoggerInstance.info(VehicleServiceLogId.POWER_MNGR_ON_APP_STOP_NOTIFIED);
                notifyVehiclePwrServiceListener(VehicleServiceConstants.VehiclePwrNotifyConstants.APP_STOP);
                exitLog();
            }

            /**
             * Receive APP_RESUME notification
             */
            @Override
            public void onAppResume() {
                entryLog();
                mOnAppStopReceived = false;
                mLoggerInstance.info(VehicleServiceLogId.POWER_MNGR_ON_APP_RESUME_NOTIFIED);
                try {
                    VehiclePowerServiceManager.getInstance().resumeCompleteApp(VehicleServiceConstants.CLASS_NAME);
                } catch (RemoteException remoteException) {
                    TraceLog.exceptionLog(VehicleServiceConstants.TAG, remoteException);
                }
                notifyVehiclePwrServiceListener(VehicleServiceConstants.VehiclePwrNotifyConstants.APP_RESUME);
                exitLog();
            }
        };

    /**
     * Default instance
     */
    private VehiclePwrManager() {
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);

    }

    /**
     * @brief Method to get static instance of VehiclePwrManager.
     * @return VehiclePwrManager : Instance of VehiclePwrManager.
     */
    public static VehiclePwrManager getInstance() {
        TraceLog.entryLog();
        if (sVehiclePwrManager == null) {
            synchronized (VehiclePwrManager.class) {
                sVehiclePwrManager = new VehiclePwrManager();
            }
        }
        TraceLog.exitLog();
        return sVehiclePwrManager;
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
            subscribeService(mVehiclePowerServiceListener);
            mLoggerInstance.info(VehicleServiceLogId.POWER_MNGR_BINDER_SET);
        } else {
            TraceLog.log(Log.WARN, VehicleServiceConstants.TAG,
                "Null binder received for VehiclePowerService");
            mLoggerInstance.warn(VehicleServiceLogId.POWER_MNGR_NULL_BINDER_RECEIVED);
        }
        exitLog();
    }

    /**
     * @brief Method to subscribe for Vehicle Power Service Listener
     * @param vehiclePowerServiceListener : Instance of IVehiclePowerServiceListener.
     */
    private void subscribeService(IVehiclePowerServiceListener vehiclePowerServiceListener) {
        entryLog();
        if (vehiclePowerServiceListener != null) {
            try {
                if (VehiclePowerServiceManager.getInstance() != null) {
                    VehiclePowerServiceManager.getInstance()
                        .subscribeApp(vehiclePowerServiceListener, VehicleServiceConstants
                            .CLASS_NAME);
                    mLoggerInstance.info(VehicleServiceLogId.POWER_MNGR_LISTENER_SUBSCRIBED);
                } else {
                    TraceLog.log(Log.WARN, VehicleServiceConstants.TAG,
                        "VehiclePowerServiceManager getInstance is null");
                    mLoggerInstance.warn(VehicleServiceLogId.POWER_MNGR_INSTANCE_NULL);
                }
            } catch (RemoteException remoteException) {
                TraceLog.exceptionLog(VehicleServiceConstants.TAG, remoteException);
                mLoggerInstance.warn(VehicleServiceLogId.POWER_MNGR_SUBSCRIBE_EXCEPTION,
                    remoteException.getMessage());
            }
        } else {
            TraceLog.log(Log.WARN, VehicleServiceConstants.TAG,
                "Null vehiclePowerServiceListener received while subscribeService");
            mLoggerInstance.warn(VehicleServiceLogId.POWER_MNGR_SUBSCRIBE_NULL);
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
                VehiclePowerServiceManager.getInstance().stopCompleteApp(VehicleServiceConstants
                    .CLASS_NAME);
                mLoggerInstance.info(VehicleServiceLogId.POWER_MNGR_STOP_PROCESSING_COMPLETE);
            } else {
                TraceLog.log(Log.WARN, VehicleServiceConstants.TAG,
                    "VehiclePowerServiceManager.getInstance is null");
                mLoggerInstance.warn(VehicleServiceLogId.POWER_MNGR_STOP_PROCESSING_INSTANCE_NULL);
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog(VehicleServiceConstants.TAG, remoteException);
            mLoggerInstance.warn(VehicleServiceLogId.POWER_MNGR_STOP_PROCESSING_EXCEPTION);

        }
        exitLog();
    }

    /**
     * @brief Method to subscribe for the notification related to VehiclePwrManager.
     * @param vehiclePwrServiceListener : Instance of IVehiclePwrServiceListener.
     */
    @Override
    public void subscribeVehiclePwrManager(IVehiclePwrServiceListener vehiclePwrServiceListener) {
        entryLog();
        if (vehiclePwrServiceListener != null) {
            mVehiclePwrServiceListener.add(vehiclePwrServiceListener);
            mLoggerInstance.info(VehicleServiceLogId.POWER_MNGR_LOCAL_LISTENER_SUBSCRIBED);
        } else {
            mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SERVICE_NULL_SUBSCRIBE_PWR_SRV_LISTENER);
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
                VehiclePowerServiceManager.getInstance().startComplete(VehicleServiceConstants
                    .CLASS_NAME);
                mLoggerInstance.info(VehicleServiceLogId.POWER_MNGR_NOTIFY_START_COMPLETE);

            } catch (RemoteException e) {
                TraceLog.exceptionLog(VehicleServiceConstants.TAG, e);
                mLoggerInstance.warn(VehicleServiceLogId
                    .POWER_MNGR_NOTIFY_START_COMPLETE_EXCEPTION, e.getMessage());
            }
        }
        exitLog();
    }

    private void notifyVehiclePwrServiceListener(int notifyConstant) {
        entryLog();
        if (mVehiclePwrServiceListener != null) {
            mLoggerInstance.info(VehicleServiceLogId.POWER_MNGR_LOCAL_NOTIFY_STARTED, notifyConstant);
            switch (notifyConstant) {
                case VehicleServiceConstants.VehiclePwrNotifyConstants.APP_START:
                    for (int index = VehicleServiceConstants.DEFAULT_INT_VALUE;
                         index < mVehiclePwrServiceListener.size(); index++) {
                        mVehiclePwrServiceListener.get(index).notifyAppStart();
                    }
                    break;
                case VehicleServiceConstants.VehiclePwrNotifyConstants.APP_RESTART:
                    for (int index = VehicleServiceConstants.DEFAULT_INT_VALUE;
                         index < mVehiclePwrServiceListener.size(); index++) {
                        mVehiclePwrServiceListener.get(index).notifyAppRestart();
                    }
                    break;
                case VehicleServiceConstants.VehiclePwrNotifyConstants.APP_STOP:
                    for (int index = VehicleServiceConstants.DEFAULT_INT_VALUE;
                         index < mVehiclePwrServiceListener.size(); index++) {
                        mVehiclePwrServiceListener.get(index).notifyAppStop();
                    }
                    break;
                case VehicleServiceConstants.VehiclePwrNotifyConstants.APP_RESUME:
                    for (int index = VehicleServiceConstants.DEFAULT_INT_VALUE;
                         index < mVehiclePwrServiceListener.size(); index++) {
                        mVehiclePwrServiceListener.get(index).notifyAppResume();
                    }
                    break;
                default:
                    mLoggerInstance.debug(VehicleServiceLogId.VEHICLE_SERVICE_NOTIFY_VEHICLE_PWR_LISTENER);
                    break;
            }
        } else {
            mLoggerInstance.debug(VehicleServiceLogId.VEHICLE_SERVICE_NULL_POWER_SERVICE_NOTIFIER);
        }
        exitLog();
    }

    /**
     * @brief Method to know app stop is received
     * @return boolean : App stop reception status
     */
    @Override
    public boolean onAppStopReceived() {
        return mOnAppStopReceived;
    }
}
