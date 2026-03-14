/**
 * @file      SiriusxmInfotainmentStateManager.java
 * @brief     Manager class for InfotainmentStateManager service
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Rahul H
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EPhoneCallState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAvailabilityChangeListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;

import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief This will manage communication with InfotainmentStateManager service.
 */
public class SiriusxmInfotainmentStateManager {

    /**
     * Member variable for keeping the instance of SiriusxmInfotainmentStateManager.
     */
    private static SiriusxmInfotainmentStateManager sSiriusxmInfotainmentStateManager;

    /**
     * Variable to store object of IInfotainmentStateManagerService.
     */
    private IInfotainmentStateManagerService mInfotainmentStateManagerService;

    /**
     * Variable to store object of IAvailabilityChangeListener.
     */
    private IAvailabilityChangeListener mAvailabilityChangeListener;

    /**
     * Variable to store object of ISiriusInfotainmentStateManagerListener.
     */
    private ISiriusxmInfotainmentStateManagerListener mSiriusInfotainmentStateManagerListener;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Member variable for keeping the instance of PhoneCallStateListener.
     */
    private PhoneCallStateListener mPhoneCallStateListener;

    /**
     * Member variable for keeping the instance of SystemStateListener.
     */
    private SystemStateListener mSystemStateListener;

    /**
     * Member variable for IPhoneCallStateListener.
     */
    private PhoneCallStateListener.IPhoneCallStateListener mIPhoneCallStateListener = ePhoneCallState -> {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "ePhoneCallState: " + ePhoneCallState);
        if (ePhoneCallState == EPhoneCallState.ACTIVE) {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "callStatus set to true");
            SiriusxmCommonInfo.getInstance().setCallStatus(true);
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "callStatus set to false");
            SiriusxmCommonInfo.getInstance().setCallStatus(false);
        }
        TraceLog.exitLog();
    };

    /**
     * Member variable for ISystemStateListener.
     */
    private SystemStateListener.ISystemStateListener mISystemStateListener = new
            SystemStateListener.ISystemStateListener() {

        @Override
        public void onSystemStateChange(ESystemState eSystemState) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "eSystemState: " + eSystemState.toString());
            mLogUtility.info(SiriusServiceLogIds.SXM_ISM_SYSTEM_STATE, eSystemState.toString());
            SiriusxmCommonInfo.getInstance().setSystemState(eSystemState);
            if (eSystemState == ESystemState.SLEEP) {
                SiriusxmCommonInfo.getInstance().setReplayToggleState(false);
            } else if (eSystemState == ESystemState.FULL) {
                if (SiriusxmCommonInfo.getInstance().getIsCurrentSource()) {
                    // For passing information to IPC
                    IpcSiriusxmServiceManager.getInstance().notifyAudioInfoToIpc();
                } else {
                    mLogUtility.info(SiriusServiceLogIds.SXM_INFOTAINMENT_NOT_SXM_SOURCE);
                }
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "eSystemState is null");
            }
            TraceLog.exitLog();
        }
    };

    /**
     * @brief Member variable for the instance of infotainment service connection.
     */
    private ServiceConnection mIsmConnection = new ServiceConnection() {

        /**
         * @brief This method is called when the the infotainment service is connected.
         * @param componentName : Component name.
         * @param service : Binder service.
         */
        @Override
        public void onServiceConnected(ComponentName componentName, IBinder service) {
            TraceLog.entryLog();
            mInfotainmentStateManagerService = IInfotainmentStateManagerService.Stub.asInterface(service);
            if (mInfotainmentStateManagerService != null) {
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Infotainment service Connected");
                mSiriusInfotainmentStateManagerListener.onConnected();
                try {
                    mInfotainmentStateManagerService.subscribePhoneCallState(mPhoneCallStateListener);
                    mInfotainmentStateManagerService.subscribeSystemState(mSystemStateListener);
                } catch (RemoteException e) {
                    TraceLog.exceptionLog("REMOTE_EXCEPTION.onServiceDisconnected", e);
                }
            } else {
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "IInfotainmentStateManagerService is null");
            }
            TraceLog.exitLog();
        }

        /**
         * @brief This method is called when the infotainment service is disconnected.
         * @param componentName : Component name.
         */
        @Override
        public void onServiceDisconnected(ComponentName componentName) {
            TraceLog.entryLog();
            if (mInfotainmentStateManagerService != null) {
                try {
                    if (mAvailabilityChangeListener != null) {
                        mInfotainmentStateManagerService.unsubscribeAvailability(mAvailabilityChangeListener);
                        TraceLog.log(Log.DEBUG, SiriusxmConstants.TAG, "Infotainment service "
                                + "Disconnected");
                    }
                    if (mPhoneCallStateListener != null) {
                        mInfotainmentStateManagerService.unsubscribePhoneCallState(mPhoneCallStateListener);
                    }

                } catch (RemoteException e) {
                    TraceLog.exceptionLog("REMOTE_EXCEPTION.onServiceConnected", e);
                }
            } else {
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "onServiceDisconnected : IInfotainmentStateManagerService is null");
            }
            TraceLog.exitLog();
        }
    };

    /**
     * @brief  This method is called for getting the RadioInfotainmentStateManager instance.
     * @return RadioInfotainmentStateManager : Return the RadioInfotainmentStateManager instance.
     */
    public static synchronized SiriusxmInfotainmentStateManager getInstance() {
        TraceLog.entryLog();
        if (sSiriusxmInfotainmentStateManager == null) {
            synchronized (SiriusxmInfotainmentStateManager.class) {
                if (sSiriusxmInfotainmentStateManager == null) {
                    sSiriusxmInfotainmentStateManager = new SiriusxmInfotainmentStateManager();
                }
            }
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "SiriusxmInfotainmentStateManager instance is not null");
        }
        TraceLog.exitLog();
        return sSiriusxmInfotainmentStateManager;
    }

    /**
     * @brief Method to initialise RadioInfotainmentStateManager class.
     * @param context : Context of service.
     */
    public void init(Context context, ISiriusxmInfotainmentStateManagerListener listener) {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
        mSiriusInfotainmentStateManagerListener = listener;
        if (mPhoneCallStateListener == null) {
            mPhoneCallStateListener = new PhoneCallStateListener();
            mPhoneCallStateListener.register(mIPhoneCallStateListener);
        }
        if (mSystemStateListener == null) {
            mSystemStateListener = new SystemStateListener();
            mSystemStateListener.register(mISystemStateListener);
        }
        Intent intentInfoService = new Intent(SiriusxmConstants.ISM_PACKAGE_NAME);
        intentInfoService.setClassName(SiriusxmConstants.ISM_PACKAGE_NAME, SiriusxmConstants.ISM_SERVICE_NAME);
        if (context.bindService(intentInfoService, mIsmConnection, Context.BIND_AUTO_CREATE)) {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Infotainment service binding success");
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "Infotainment service binding failed");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to subscribe IAvailabilityChangeListener.
     * @param availabilityChangeListener : Instance of IAvailabilityChangeListener.
     */
    public void subscribeAvailability(IAvailabilityChangeListener availabilityChangeListener) {
        TraceLog.entryLog();
        if (availabilityChangeListener != null) {
            mAvailabilityChangeListener = availabilityChangeListener;
            try {
                mInfotainmentStateManagerService.subscribeAvailability(mAvailabilityChangeListener);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("subscribeAvailability() : ", e);
            }
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "subscribeAvailability : availabilityChangeListener is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Interface for SiriusxmInfotainmentStateManager callback methods.
     */
    public interface ISiriusxmInfotainmentStateManagerListener {
        /**
         * @brief Service connected callback.
         */
        void onConnected();
    }
}
