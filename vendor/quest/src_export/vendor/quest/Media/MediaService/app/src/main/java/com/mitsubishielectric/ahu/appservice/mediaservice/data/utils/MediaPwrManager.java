/**
 * @file       MediaPwrManager.java
 * @brief      MediaPwrManager class interacts with VehiclePowerServiceManager.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Syamlal
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.utils;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;

import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.mediaservice.MediaServiceLogIds;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief MediaPwrManager class interacts with VehiclePowerServiceManager.
 */
public class MediaPwrManager {

    /**
     * Member variable to hold the static instance of MediaPwrManager.
     */
    private static MediaPwrManager sInstance;

    /**
     * Member variable to keep the object of VehiclePowerServiceManager
     */
    private VehiclePowerServiceManager mVehiclePowerServiceManager;

    /**
     * Member variable to keep the object of VehiclePowerServiceListener
     */
    private VehiclePowerServiceListener mVehiclePowerServiceListener;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Member variable to store vehicle power status.
     */
    private int mVpsEventStatus = -1;

    /**
     * @brief Default constructor
     */
    private MediaPwrManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
    }

    /**
     * @brief Method to get static instance of MediaPwrManager.
     * @return MediaPwrManager : Instance of MediaPwrManager.
     */
    public static synchronized MediaPwrManager getInstance() {
        TraceLog.entryLog();
        if (sInstance == null) {
            sInstance = new MediaPwrManager();
        }
        TraceLog.exitLog();
        return sInstance;
    }

    /**
     * @brief Method to initialize Media Power Manager
     */
    public void init(VehiclePowerServiceListener.IVehiclePowerServiceListener vehiclePowerServiceListener) {
        TraceLog.entryLog();
        ExtSrvManager extSrvManager = ExtSrvManager.getInstance();
        if (extSrvManager != null) {
            IBinder vehiclePowerServiceManager
                    = extSrvManager.getService(Const.VEHICLE_POWER_SERVICE);
            if (vehiclePowerServiceManager != null) {
                VehiclePowerServiceManager.setBinder(vehiclePowerServiceManager);
                mVehiclePowerServiceManager = VehiclePowerServiceManager.getInstance();

                //Create and VPS callback listener once
                if (mVehiclePowerServiceListener == null) {
                    mVehiclePowerServiceListener = new VehiclePowerServiceListener();
                    mVehiclePowerServiceListener.registerVpsCallbackListener(vehiclePowerServiceListener);
                }
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaPwrManager init vehiclePowerServiceManager");
            }
            TraceLog.log(Log.INFO, TAG, "VehiclePowerServiceManager initialized...");
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PWR_MGR_INIT);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "MediaPwrManager init extSrvManager");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to subscribe vehicle power service listener
     */
    public void subscribe() {
        TraceLog.entryLog();
        if (mVehiclePowerServiceManager != null) {
            try {
                mVehiclePowerServiceManager.subscribeApp(mVehiclePowerServiceListener, Constants.CLASS_NAME);
                TraceLog.log(Log.INFO, TAG, "subscribeApp success");
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PWR_MGR_SUBSCRIBE_SUCCESS);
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
                TraceLog.log(Log.INFO, TAG, "stopProcessingComplete done");
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PWR_MGR_STP_PROCESS_CMPLTE);
            } catch (RemoteException e) {
                TraceLog.exceptionLog(TAG, e);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update set vps event value.
     * @param vpsEventStatus : vps event status.
     */
    public void setVpsEventStatus(int vpsEventStatus) {
        mVpsEventStatus = vpsEventStatus;
    }

    /**
     * @brief Method to notify service start completion
     */
    public void notifyStartComplete() {
        TraceLog.entryLog();
        if (mVehiclePowerServiceManager != null) {
            try {
                if (mVpsEventStatus == Constants.VehiclePowerStatus.START) {
                    mVehiclePowerServiceManager.startComplete(Constants.CLASS_NAME);
                } else if (mVpsEventStatus == Constants.VehiclePowerStatus.RESUME) {
                    mVehiclePowerServiceManager.resumeCompleteApp(Constants.CLASS_NAME);
                } else if (mVpsEventStatus == Constants.VehiclePowerStatus.RESTART) {
                    mVehiclePowerServiceManager.restartCompleteApp(Constants.CLASS_NAME);
                } else {
                    TraceLog.log(Log.WARN, TAG, "notifyStartComplete: Event not handled");
                }
                TraceLog.log(Log.INFO, TAG, "notifyStartComplete done");
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PWR_MGR_NOTIFY_START_CMPLTE);
            } catch (RemoteException e) {
                TraceLog.exceptionLog(TAG, e);
            }
        }
        TraceLog.exitLog();
    }
}
