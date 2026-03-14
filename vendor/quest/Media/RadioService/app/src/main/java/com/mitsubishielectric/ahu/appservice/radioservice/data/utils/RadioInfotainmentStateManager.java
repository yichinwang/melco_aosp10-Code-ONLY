/**
 * @file      RadioInfotainmentStateManager.java
 * @brief     Manager class for InfotainmentStateManager service
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Vivek Mampilly
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data.utils;

import static com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants.REMOTE_EXCEPTION;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EPhoneCallState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EVcpuUpdateState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAvailabilityChangeListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IPhoneCallStateListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IVcpuUpdateStateListener;
import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceLogIds;
import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.diagengmode.DiagEngModeManager;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief This will manage communication with InfotainmentStateManager service.
 */
public class RadioInfotainmentStateManager {

    /**
     * Member variable for keeping the instance of RadioInfotainmentStateManager.
     */
    private static RadioInfotainmentStateManager sRadioInfotainmentStateManager;

    /**
     * Variable to store object of IInfotainmentStateManagerService.
     */
    private IInfotainmentStateManagerService mInfotainmentStateManagerService;

    /**
     * Variable to store object of IAvailabilityChangeListener.
     */
    private IAvailabilityChangeListener mAvailabilityChangeListener;

    /**
     * Variable to store object of IRadioInfotainmentStateManagerListener.
     */
    private IRadioInfotainmentStateManagerListener mRadioInfotainmentStateManagerListener;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Member variable for keeping the instance of SourceNotifications
     */
    private SourceNotifications mSourceNotifications;

    /**
     * Member variable for IVcpuUpdateStateListener.
     */
    private IVcpuUpdateStateListener mVcpuUpdateStateListener = new IVcpuUpdateStateListener.Stub() {
        /**
         * @brief     Method gets notified when firmware update for V-CPU is stated.
         * @param     eVcpuUpdateState : Instance of EVcpuUpdateState.
         * @exception RemoteException : Throws when binder remote-invocation fails.
         */
        @Override
        public void onVcpuUpdateStateChanged(EVcpuUpdateState eVcpuUpdateState) throws RemoteException {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, RadioConstants.TAG, "eVcpuUpdateState: " + eVcpuUpdateState);
            if (eVcpuUpdateState == EVcpuUpdateState.ON) {
                mLogUtility.info(RadioServiceLogIds.RADIO_ISM_VCPU_UPDATE_STATE_CHANGE_ON);
                DiagEngModeManager.getInstance()
                        .startDiagEngineeringMode(RadioConstants.DiagMode.DIAG_MODE_FIRMWAREUPDATE);
            } else {
                mLogUtility.info(RadioServiceLogIds.RADIO_ISM_VCPU_UPDATE_STATE_CHANGE_OFF);
            }
            TraceLog.exitLog();
        }
    };

    /**
     * Member variable for IPhoneCallStateListener.
     */
    private IPhoneCallStateListener mPhoneCallStateListener = new IPhoneCallStateListener.Stub() {
        @Override
        public void onPhoneCallStateChanged(EPhoneCallState ePhoneCallState) throws RemoteException {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, RadioConstants.TAG, "PhoneCallState: " + ePhoneCallState);
            mLogUtility.info(RadioServiceLogIds.RADIO_ISM_INFO_PHONE_CALL_STATE, "PhoneCallState: " + ePhoneCallState);
            if (mSourceNotifications != null) {
                mSourceNotifications.onPhoneCallStateChanged(ePhoneCallState == EPhoneCallState.ACTIVE ? true : false);
            }
            RadioCommonInfo.getInstance().setPhoneCallActiveState(ePhoneCallState);
            if (ePhoneCallState == EPhoneCallState.ACTIVE) {
                if (RadioCommonInfo.getInstance().getSeekProgress()) {
                    RadioServiceManager.getRadioServiceManagerInstance().cancelSeek();
                }
                if (RadioCommonInfo.getInstance().getFastSeekProgress()) {
                    RadioServiceManager.getRadioServiceManagerInstance().cancelTuneScan();
                }
                RadioServiceManager.getRadioServiceManagerInstance().cancelRequestScanStationList();
                RadioCommonInfo.getInstance().setCallStatus(true);
            } else {
                RadioCommonInfo.getInstance().setCallStatus(false);
            }
            TraceLog.exitLog();
        }
    };

    /**
     * Member variable for ISystemStateListener.
     */
    private ISystemStateListener mSystemStateListener = new ISystemStateListener.Stub() {
        @Override
        public void onSystemStateChange(ESystemState eSystemState) throws RemoteException {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, RadioConstants.TAG, "eSystemState: " + eSystemState);
            mLogUtility.info(RadioServiceLogIds.RADIO_ISM_INFO_SYSTEM_STATE, "eSystemState: " + eSystemState);
            RadioCommonInfo.getInstance().setSystemState(eSystemState);
            if (eSystemState == ESystemState.STANDBY || eSystemState == ESystemState.IDLE) {
                if (RadioCommonInfo.getInstance().getSeekProgress()) {
                    RadioServiceManager.getRadioServiceManagerInstance().cancelSeek();
                }
                if (RadioCommonInfo.getInstance().getFastSeekProgress()) {
                    RadioServiceManager.getRadioServiceManagerInstance().cancelTuneScan();
                }
                RadioServiceManager.getRadioServiceManagerInstance().cancelRequestScanStationList();
            } else if (eSystemState == ESystemState.FULL) {
                if (RadioCommonInfo.getInstance().isRadioSource()) {
                    // For passing information to IPC
                    IpcRadioServiceManager.getInstance()
                            .notifyStationInfoStatus(RadioCommonInfo.getInstance().getCurrentStationInfo(), false);
                } else {
                    mLogUtility.info(RadioServiceLogIds.RADIO_ISM_INFO_SYSTEM_STATE_NOT_RADIO_SOURCE);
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
         * @param name : component name.
         * @param service : binder service.
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            TraceLog.entryLog();
            mInfotainmentStateManagerService = IInfotainmentStateManagerService.Stub.asInterface(service);
            if (mInfotainmentStateManagerService != null) {
                TraceLog.log(Log.INFO, RadioConstants.TAG, "Infotainment service Connected");
                mLogUtility.info(RadioServiceLogIds.RADIO_ISM_INFO_ISM_SERVICE_CONNECTED,
                        "Infotainment service Connected");
                mRadioInfotainmentStateManagerListener.onConnected();
                try {
                    if (mVcpuUpdateStateListener != null) {
                        mInfotainmentStateManagerService.subscribeVcpuUpdateState(mVcpuUpdateStateListener);
                    } else {
                        mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "mVcpuUpdateStateListener");
                    }
                } catch (RemoteException e) {
                    TraceLog.exceptionLog(REMOTE_EXCEPTION, e);
                    mLogUtility.error(RadioServiceLogIds.RADIO_SRV_ERROR_LOG, e.getMessage());
                    mLogUtility.warn(RadioServiceLogIds.RADIO_ISM_SUBSCRIBE_STATE_ERROR,
                            "VcpuUpdateStateListener subscription error");
                }
                try {
                    if (mPhoneCallStateListener != null) {
                        mInfotainmentStateManagerService.subscribePhoneCallState(mPhoneCallStateListener);
                    } else {
                        mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "mPhoneCallStateListener");
                    }
                } catch (RemoteException e) {
                    TraceLog.exceptionLog(REMOTE_EXCEPTION, e);
                    mLogUtility.error(RadioServiceLogIds.RADIO_SRV_ERROR_LOG, e.getMessage());
                    mLogUtility.warn(RadioServiceLogIds.RADIO_ISM_SUBSCRIBE_STATE_ERROR,
                            "PhoneCallStateListener subscription error");
                }
                try {
                    if (mSystemStateListener != null) {
                        mInfotainmentStateManagerService.subscribeSystemState(mSystemStateListener);
                    } else {
                        mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "mSystemStateListener");
                    }
                } catch (RemoteException e) {
                    TraceLog.exceptionLog(REMOTE_EXCEPTION, e);
                    mLogUtility.error(RadioServiceLogIds.RADIO_SRV_ERROR_LOG, e.getMessage());
                    mLogUtility.warn(RadioServiceLogIds.RADIO_ISM_SUBSCRIBE_STATE_ERROR,
                            "SystemStateListener subscription error");
                }
            } else {
                mLogUtility.error(RadioServiceLogIds.RADIO_SRV_ERROR_LOG,
                        "IInfotainmentStateManagerService instance is null");
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "IInfotainmentStateManagerService is null");
            }
            TraceLog.exitLog();
        }

        /**
         * @brief This method is called when the infotainment service is disconnected.
         * @param name : component name.
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            TraceLog.entryLog();
            if (mInfotainmentStateManagerService != null) {
                try {
                    if (mVcpuUpdateStateListener != null) {
                        mInfotainmentStateManagerService.unsubscribeVcpuUpdateState(mVcpuUpdateStateListener);
                    }
                    if (mAvailabilityChangeListener != null) {
                        mInfotainmentStateManagerService.unsubscribeAvailability(mAvailabilityChangeListener);
                    }
                    if (mPhoneCallStateListener != null) {
                        mInfotainmentStateManagerService.unsubscribePhoneCallState(mPhoneCallStateListener);
                    }
                } catch (RemoteException e) {
                    TraceLog.exceptionLog(REMOTE_EXCEPTION, e);
                    mLogUtility.error(RadioServiceLogIds.RADIO_SRV_ERROR_LOG, e.getMessage());
                }
                TraceLog.log(Log.INFO, RadioConstants.TAG, "Infotainment service Disconnected");
                mLogUtility.info(RadioServiceLogIds.RADIO_ISM_INFO_ISM_SERVICE_DIS_CONNECTED,
                        "Infotainment service Disconnected");
            } else {
                mLogUtility.error(RadioServiceLogIds.RADIO_SRV_ERROR_LOG,
                        "IInfotainmentStateManagerService instance is null");
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "IInfotainmentStateManagerService is null");
            }
            TraceLog.exitLog();
        }
    };

    /**
     * @brief  This method is called for getting the RadioInfotainmentStateManager instance.
     * @return RadioInfotainmentStateManager : return the RadioInfotainmentStateManager instance.
     */
    public static synchronized RadioInfotainmentStateManager getInstance() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, RadioConstants.TAG, "RadioInfotainmentStateManager getInstance()");
        if (sRadioInfotainmentStateManager == null) {
            synchronized (RadioInfotainmentStateManager.class) {
                if (sRadioInfotainmentStateManager == null) {
                    sRadioInfotainmentStateManager = new RadioInfotainmentStateManager();
                }
            }
        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG, "RadioInfotainmentStateManager instance is not null");
        }
        TraceLog.exitLog();
        return sRadioInfotainmentStateManager;
    }

    /**
     * @brief Method to initialise RadioInfotainmentStateManager class.
     * @param context : Context of service.
     * @param listener : Instance of IRadioInfotainmentStateManagerListener.
     */
    public void init(Context context, IRadioInfotainmentStateManagerListener listener) {
        TraceLog.entryLog();
        mRadioInfotainmentStateManagerListener = listener;
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID);
        TraceLog.log(Log.INFO, RadioConstants.TAG, "init");
        Intent intentInfoService = new Intent(RadioConstants.ISM_PACKAGE_NAME);
        intentInfoService.setClassName(RadioConstants.ISM_PACKAGE_NAME, RadioConstants.ISM_SERVICE_NAME);
        if (context.bindService(intentInfoService, mIsmConnection, Context.BIND_AUTO_CREATE)) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, "Infotainment service binding success");
        } else {
            mLogUtility.error(RadioServiceLogIds.RADIO_SRV_ERROR_LOG, "Infotainment service binding failed");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to subscribe IAvailabilityChangeListener
     * @param availabilityChangeListener : Instance of IAvailabilityChangeListener.
     */
    public void subscribeAvailability(IAvailabilityChangeListener availabilityChangeListener) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, RadioConstants.TAG, "subscribeAvailability");
        mLogUtility.info(RadioServiceLogIds.RADIO_SERVICE_SUBSCRIBE_AVAILABILITY);
        if (availabilityChangeListener != null) {
            mAvailabilityChangeListener = availabilityChangeListener;
            try {
                mInfotainmentStateManagerService.subscribeAvailability(mAvailabilityChangeListener);
            } catch (RemoteException e) {
                TraceLog.exceptionLog(REMOTE_EXCEPTION, e);
                mLogUtility.error(RadioServiceLogIds.RADIO_SRV_ERROR_LOG, e.getMessage());
                mLogUtility.warn(RadioServiceLogIds.RADIO_ISM_INFO_SUBSCRIBE_AVAILABILITY_ERROR,
                        "Radio info subscribe availability error");
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "availabilityChangeListener");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called to set sourceNotifications
     * @param  sourceNotifications : instance of SourceNotifications
     */
    public void setSourceNotifications(SourceNotifications sourceNotifications) {
        mSourceNotifications = sourceNotifications;
    }

    /**
     * @brief Interface for RadioInfotainmentStateManager callback methods.
     */
    public interface IRadioInfotainmentStateManagerListener {
        /**
         * @brief Service connected callback.
         */
        void onConnected();
    }
}
