/**
 * @file       IIsmServiceListener.java
 * @brief      IIsmServiceListener notifies the values received from FOTAHMI
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Roney Joseph
 */

package com.mitsubishielectric.ahu.app.media.common.utilities;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.Message;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceEventHandler;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAvailabilityType;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAvailabilityChangeListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

public class IsmManager {

    /**
     * Member variable to hold the static instance of IsmManager.
     */
    private static IsmManager sIsmManager;

    /**
     * Member variable to hold instance of LogDog
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store value of ISM manager connection status.
     */
    private boolean mIsmServiceIsConnected = false;

    /**
     * Variable to store object of IInfotainmentStateManagerService.
     */
    private IInfotainmentStateManagerService mInfotainmentStateManagerService;

    /**
     * Contains the screen on status
     */
    private boolean mIsScreenOnStatus = true;

    /**
     * Instance of service event handler
     */
    private ServiceEventHandler mServiceEventHandler;


    private final ServiceConnection mIsmConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName componentName, IBinder service) {
            TraceLog.entryLog();
            mInfotainmentStateManagerService = IInfotainmentStateManagerService.Stub.asInterface(service);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_ISM_SERVICE_CONNECTED);
            if (mInfotainmentStateManagerService != null) {
                try {
                    mIsmServiceIsConnected = true;
                    TraceLog.log(Log.INFO, MediaConstants.TAG,
                            "mInfotainmentStateManagerService is subscribed " + mIsmServiceIsConnected);

                    if (mIAvailabilityChangeListener != null) {
                        mInfotainmentStateManagerService.subscribeAvailability(mIAvailabilityChangeListener);
                        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SCREEN_OFF_SUBSCRIBED);
                        TraceLog.log(Log.INFO, MediaConstants.TAG,
                                "mIAvailabilityChangeListener is subscribed ");
                    } else {
                        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SCREEN_OFF_INSTANCE_IS_NULL);
                    }
                } catch (RemoteException exception) {
                    TraceLog.log(Log.ERROR, MediaConstants.TAG, exception.getMessage());
                }
            } else {
                TraceLog.log(Log.WARN, MediaConstants.TAG,
                        "mInfotainmentStateManagerService is null");
            }
            TraceLog.exitLog();
        }

        @Override
        public void onServiceDisconnected(ComponentName componentName) {
            mInfotainmentStateManagerService = null;
            mIsmServiceIsConnected = false;
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_ISM_SERVICE_DISCONNECTED);
        }
    };

    /**
     * Variable to store object of IAvailabilityChangeListener.
     */
    private IAvailabilityChangeListener mIAvailabilityChangeListener = new IAvailabilityChangeListener.Stub() {
        @Override
        public void onAvailabilityChange(EAvailabilityType eAvailabilityType, boolean action) throws RemoteException {
            TraceLog.entryLog();
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SCREEN_OFF_STATUS, action);
            TraceLog.log(Log.INFO, MediaConstants.TAG, "action handle : "
                    + action + "eAvailabilityType : " + eAvailabilityType);
            if (eAvailabilityType == EAvailabilityType.ScreenOnOff) {
                mIsScreenOnStatus = action;
                manageScreenOff(mIsScreenOnStatus);
            } else {
                TraceLog.log(Log.WARN, MediaConstants.TAG,
                        "Unhandled eAvailabilityType : " + eAvailabilityType);
            }
            TraceLog.exitLog();
        }
    };


    /**
     * @brief private constructor for IsmManager
     */
    private IsmManager() {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
    }

    /**
     * @brief Method to get static instance of IsmManager.
     * @return sIsmManager : Instance of IsmManager.
     */
    public static IsmManager getInstance() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, MediaConstants.TAG,
                " getInstance of ISM Manager Called");
        if (sIsmManager == null) {
            synchronized (IsmManager.class) {
                sIsmManager = new IsmManager();
                TraceLog.log(Log.INFO, MediaConstants.TAG,
                        " ISM Manager set to sIsmManager");
            }
        } else {
            TraceLog.log(Log.WARN, MediaConstants.TAG,
                    "IsmManager instance is not null");
        }
        TraceLog.exitLog();
        return sIsmManager;
    }


    /**
     * @brief Method of bind Ism Service.
     */
    public void bindService(Context context) {
        TraceLog.entryLog();
        Intent intentInfoService = new Intent(MediaConstants.ISM_PACKAGE_NAME);
        intentInfoService.setClassName(MediaConstants.ISM_PACKAGE_NAME,
                MediaConstants.ISM_SERVICE_NAME);
        if (context.bindService(intentInfoService, mIsmConnection, Context.BIND_AUTO_CREATE)) {
            TraceLog.log(Log.INFO, MediaConstants.TAG,
                    "Infotainment service binding success");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_ISM_BIND_SUCCESSFUL);
        } else {
            TraceLog.log(Log.WARN, MediaConstants.TAG,
                    "Infotainment service binding failed");
        }
        TraceLog.exitLog();
    }


    /**
     * @brief This method is called when the extended service connected.
     * @param serviceEventHandler : passing the instance of ExtSrvManager.
     */
    public void setServiceEventHandler(ServiceEventHandler serviceEventHandler) {
        this.mServiceEventHandler = serviceEventHandler;
    }


    /**
     * @brief Method to handle back button event for DS vehicle
     * @param mIsScreenOnStatus : instance for ScreenOnStatus
     */
    private void manageScreenOff(boolean mIsScreenOnStatus) {
        TraceLog.entryLog();
        if (mServiceEventHandler != null) {
            Message msg = mServiceEventHandler.obtainMessage(
                    MediaConstants.ServiceEvent.AIDL_NOTIFY_SCREEN_OFF, mIsScreenOnStatus);
            mServiceEventHandler.sendMessage(msg);
        }
        TraceLog.exitLog();
    }

}
