/**
 * @file        DeviceInfotainmentStateManager.java
 * @brief       Handles connection to {@link IInfotainmentStateManagerService} to get system state change updates.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Joshua Gomez
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Handler;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.ConnectionPolicyManager;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceManagerServiceLogIds;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceServiceConstants;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.LastModeTimer;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EACallStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EECallStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IACallStatusListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IECallStatusListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateListener;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * Handles connection to {@link IInfotainmentStateManagerService} to get system state change updates.
 */
public class DeviceInfotainmentStateManager {

    /**
     * Static instance of {@link DeviceInfotainmentStateManager}
     */
    private static DeviceInfotainmentStateManager sInstance = null;

    /**
     * Static instance of {@link LogUtility}
     */
    private static LogUtility sLoggerInstance;

    /**
     * Instance of {@link ConnectionPolicyManager}
     */
    private ConnectionPolicyManager mConnectionPolicyManager;

    /**
     * Instance of {@link ESystemState} to keep current state of System
     */
    private ESystemState mSystemState = ESystemState.UNKNOWN;

    /**
     * Instance of {@link Context}
     */
    private Context mContext;

    /**
     * Instance of {@link IInfotainmentStateManagerService}
     */
    private IInfotainmentStateManagerService mInfotainmentStateManagerService;

    /**
     * Instance of DeviceInfotainmentServiceConnection
     */
    private DeviceInfotainmentServiceConnection mServiceConnection;

    /**
     * Instance of DeviceInfotainmentServiceConnection
     */
    private SystemStateListener mSystemStateListener;

    /**
     * Instance of ECallStatusListener
     */
    private ECallStatusListener mECallStatusListener;

    /**
     * Instance of ACallStatusListener
     */
    private ACallStatusListener mACallStatusListener;

    /**
     * Variable to E call status.
     */
    private EECallStatus mECallStatus = EECallStatus.OFF;

    /**
     * Runnable instance for 5 second timer after system comes to FULL state.
     */
    private Runnable mStateTimerRunnable;

    /**
     * Handler system full state timer
     */
    private Handler mStateTimerHandler = new Handler();

    /**
     * Object declaration to handle last mode timer related functions
     */
    private LastModeTimer mLastModeTimer;

    /**
     * @brief Initialises state listeners and binds to ISM service
     * @param context : Instance of context
     * @param connectionPolicyManager : Instance of {@link ConnectionPolicyManager}
     */
    public DeviceInfotainmentStateManager(Context context, ConnectionPolicyManager connectionPolicyManager) {
        TraceLog.entryLog();
        if (context != null) {
            mContext = context;
            mConnectionPolicyManager = connectionPolicyManager;
            sLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.DEV_MGR_SRV_FUNCTION_ID);
            mSystemStateListener = new SystemStateListener();
            mACallStatusListener = new ACallStatusListener();
            mECallStatusListener = new ECallStatusListener();
            mLastModeTimer = LastModeTimer.getInstance();
            bindInfotainmentService();
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "context is null");
            sLoggerInstance.warn(DeviceManagerServiceLogIds.DISM_CONSTRUCTOR_CONTEXT_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Checks current state of system
     * @return true if current system state is SLEEP/STANDBY
     */
    public boolean isSystemSleepOrStandby() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mSystemState = [" + mSystemState + "]");
        if (mSystemState != null) {
            sLoggerInstance.info(DeviceManagerServiceLogIds.DMS_ISM_CURRENT_SYSTEM_STATE, "" + mSystemState);
        }
        boolean isSystemSleepOrStandby = (mSystemState == ESystemState.SLEEP)
                || (mSystemState == ESystemState.STANDBY);
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "isSystemSleepOrStandby = ["
                + isSystemSleepOrStandby + "]");
        sLoggerInstance.info(DeviceManagerServiceLogIds.DMS_ISM_IS_SYSTEM_SLEEP_STANDBY, isSystemSleepOrStandby);
        TraceLog.exitLog();
        return isSystemSleepOrStandby;
    }

    /**
     * @brief Binds DeviceManagerService to ISM
     */
    private void bindInfotainmentService() {
        TraceLog.entryLog();
        mServiceConnection = new DeviceInfotainmentServiceConnection();
        Intent intent = new Intent(DeviceServiceConstants.ISM_PACKAGE_NAME);
        intent.setClassName(DeviceServiceConstants.ISM_PACKAGE_NAME, DeviceServiceConstants.ISM_SERVICE_NAME);
        if (mContext != null) {
            if (mContext.bindService(intent, mServiceConnection, Context.BIND_AUTO_CREATE)) {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "DeviceInfotainmentStateManager binding success");
                sLoggerInstance.info(DeviceManagerServiceLogIds.DMS_ISM_BIND_SERVICE_SUCCESS);
            } else {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "DeviceInfotainmentStateManager binding failed");
                sLoggerInstance.info(DeviceManagerServiceLogIds.DMS_ISM_BIND_SERVICE_FAILED);
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "context is null");
            sLoggerInstance.warn(DeviceManagerServiceLogIds.DISM_BIS_CONTEXT_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Subscribes to system state events from ISM
     * @param systemStateListener : System State listener
     */
    private void subscribeToSystemStateListener(ISystemStateListener systemStateListener) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,  "systemStateListener = [" + systemStateListener + "]");
        if (mInfotainmentStateManagerService != null && systemStateListener != null) {
            try {
                mSystemState = mInfotainmentStateManagerService.getSystemState();
                sLoggerInstance.info(DeviceManagerServiceLogIds.DMS_ISM_INITIAL_SYSTEM_STATE, "" + mSystemState);
                mInfotainmentStateManagerService.subscribeSystemState(systemStateListener);
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "subscribed to systemStateListener");
            } catch (RemoteException remoteException) {
                TraceLog.exceptionLog("Remoteexception", remoteException);
                sLoggerInstance.warn(DeviceManagerServiceLogIds.DMS_ISM_REMOTE_EXCEPTION,
                        "subscribeToSystemState: " + remoteException);
            }
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mInfotainmentStateManagerService = ["
                    + mInfotainmentStateManagerService + "], systemStateListener = [" + systemStateListener + "]");
            sLoggerInstance.warn(DeviceManagerServiceLogIds
                    .DISM_STSSL_MINFTNMNT_STATE_MNGR_SRVC_OR_SYSTM_STATE_LISTNR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Unsubscribe from System state events from ISM
     * @param systemStateListener : System state listener
     */
    private void unSubscribeToSystemStateListener(ISystemStateListener systemStateListener) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,  "systemStateListener = [" + systemStateListener + "]");
        if (mInfotainmentStateManagerService != null && systemStateListener != null) {
            try {
                mInfotainmentStateManagerService.unsubscribeSystemState(systemStateListener);
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "unsubscribed from systemStateListener");
            } catch (RemoteException remoteException) {
                TraceLog.exceptionLog("remoteexception", remoteException);
                sLoggerInstance.warn(DeviceManagerServiceLogIds.DMS_ISM_REMOTE_EXCEPTION,
                        "unSubscribeToSystemStateListener: " + remoteException);
            }
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mInfotainmentStateManagerService = ["
                    + mInfotainmentStateManagerService + "], systemStateListener = [" + systemStateListener + "]");
            sLoggerInstance.warn(DeviceManagerServiceLogIds
                    .DISM_USTSSL_MINFTNMNT_STATE_MNGR_SRVC_OR_SYSTM_STATE_LISTNR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * Listens to service connection changes from ISM
     */
    private class DeviceInfotainmentServiceConnection implements ServiceConnection {

        /**
         * @brief Invoked when ISM service connects to DMS. Subscribe listeners to system state changes.
         * @param name : Component name
         * @param service : Binder instance of service
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,  "name = [" + name + "], service = [" + service + "]");
            sLoggerInstance.info(DeviceManagerServiceLogIds.DMS_ISM_SERVICE_CONNECTED);
            if (service != null) {
                mInfotainmentStateManagerService = IInfotainmentStateManagerService.Stub.asInterface(service);
                if (mInfotainmentStateManagerService != null) {
                    if (mSystemStateListener != null) {
                        subscribeToSystemStateListener(mSystemStateListener);
                    } else {
                        TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "mSystemStateListener is null");
                        sLoggerInstance.warn(DeviceManagerServiceLogIds.DISM_OSC_MSYSTEM_STATE_LISTNR_NULL);
                    }
                    // E Call and A call listener should be subscribed when connection is
                    // established.
                    try {
                        if (mACallStatusListener != null) {
                            mInfotainmentStateManagerService.subscribeACallStatus(mACallStatusListener);
                        }
                        if (mECallStatusListener != null) {
                            mInfotainmentStateManagerService.subscribeECallStatus(mECallStatusListener);
                        }
                    } catch (RemoteException exception) {
                        sLoggerInstance.warn(DeviceManagerServiceLogIds
                                .DM_ISM_SUBSCRIBE_CALL_LISTENER_EXCEPTION, exception.toString());
                        TraceLog.exceptionLog("Remote exept", exception);
                    }
                } else {
                    TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "mInfotainmentStateManagerService is null");
                    sLoggerInstance.warn(DeviceManagerServiceLogIds.DISM_OSC_MINFOTAINMENT_STATE_MNGR_SRVC_NULL);
                }
            } else {
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "service is null");
                sLoggerInstance.warn(DeviceManagerServiceLogIds.DISM_OSC_SERVICE_NULL);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Invoked when ISM service disconnects from DMS. Unsubscribe listeners from system state changes.
         * @param name : Component name
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,  "name = [" + name + "]");
            sLoggerInstance.info(DeviceManagerServiceLogIds.DMS_ISM_SERVICE_DISCONNECTED);
            if (mSystemStateListener != null) {
                unSubscribeToSystemStateListener(mSystemStateListener);
            }
            TraceLog.exitLog();
        }
    }

    /**
     * Listens to system change events from ISM
     */
    private class SystemStateListener extends ISystemStateListener.Stub {

        /**
         * @brief Constructor
         */
        public SystemStateListener() {
            //Empty Constructor.
        }

        /**
         * @brief Invoked when current system state changes. Sets current system state to class variable
         * @param eSystemState : Current system state
         * @throws RemoteException : throws Remote exception
         */
        @Override
        public void onSystemStateChange(ESystemState eSystemState) throws RemoteException {
            TraceLog.entryLog();
            boolean shouldStartLastMode = false;
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,  "previousState = [" + mSystemState
                    + "], currentState = [" + eSystemState + "]");
            sLoggerInstance.info(DeviceManagerServiceLogIds.DISM_PREVIOUS_STATE, "" + mSystemState);
            sLoggerInstance.info(DeviceManagerServiceLogIds.DISM_ON_SYSTEM_STATE_CHANGE, "" + eSystemState);
            boolean lastModeAlreadyTriggered = mLastModeTimer.isIsLastModeAlreadyTriggered();
            boolean lastModeDeviceCapReceived = mLastModeTimer.isIsLastModeDeviceCapReceived();
            sLoggerInstance.info(DeviceManagerServiceLogIds.DISM_IS_LAST_MODE_ALREADY_TRIGGERED,
                    "" + lastModeAlreadyTriggered);
            sLoggerInstance.info(DeviceManagerServiceLogIds.DISM_IS_LAST_MODE_DEV_CAP_RECEIVED,
                    "" + lastModeDeviceCapReceived);
            if (eSystemState != ESystemState.SLEEP && eSystemState != ESystemState.STANDBY
                    && !lastModeAlreadyTriggered) {
                // If current state is not SLEEP/STANDBY and LastMode is not already triggered, start last mode
                shouldStartLastMode = true;
            }
            sLoggerInstance.info(DeviceManagerServiceLogIds.DISM_SHOULD_START_LAST_MODE, "" + shouldStartLastMode);
            //CACDF-150061 : Fetch ECU serial number when ISM full state notified.
            if (eSystemState == ESystemState.FULL) {
                mConnectionPolicyManager.fetchEcuSerialNumberIfEmpty();
            }
            mSystemState = eSystemState;
            if (mConnectionPolicyManager != null && shouldStartLastMode) {
                // If device capability received or last mode timer expired before system
                // reached full state,start last mode
                if (lastModeDeviceCapReceived || mLastModeTimer.isLastModeTimerExpired()) {
                    sLoggerInstance.info(DeviceManagerServiceLogIds.DISM_CHECK_USB_CONNECTION);
                    mLastModeTimer.cancelTimer();
                    mConnectionPolicyManager.checkUsbConnectionStatusProjection();
                } else if (mLastModeTimer.getLastModeTimerHandler() == null
                        && !mLastModeTimer.isLastModeTimerExpired()) {
                    // CACDF-67368 : Fix for Full State Timer executed multiple times
                    // CACDF-137044 :Fix for not to start new timer if timer already expired
                    sLoggerInstance.info(DeviceManagerServiceLogIds.DISM_START_LAST_MODE_TIMER);
                    // Removes all pending post runnables and messages, if any.
                    mStateTimerHandler.removeCallbacksAndMessages(null);
                    mStateTimerRunnable = new SystemFullStateTimerRunnable();
                    mLastModeTimer.setLastModeTimerHandler(mStateTimerHandler);
                    mStateTimerHandler.postDelayed(mStateTimerRunnable, DeviceServiceConstants.FIVE_SECOND_DELAY);
                } else {
                    sLoggerInstance.info(DeviceManagerServiceLogIds.DISM_LMT_NOT_NEEDED);
                }
            } else {
                sLoggerInstance.info(DeviceManagerServiceLogIds.DISM_CONNECTION_POLICY_MANAGER_NULL);
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "mConnectionPolicyManager is null");
            }
            if ((mSystemState == ESystemState.SLEEP || mSystemState == ESystemState.STANDBY)
                    && mConnectionPolicyManager != null) {
                mConnectionPolicyManager.notifyOnAppStop();
                mConnectionPolicyManager.setGlobalDndStatus(false);
                //CACDF-120670 : reset flag of timer to execute lastmode in next system state
                mLastModeTimer.resetLastModeStatusVariables();
                mConnectionPolicyManager.clearPendingWiredDeviceInfoList();
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Send onAppStop status to HMI");
                sLoggerInstance.info(DeviceManagerServiceLogIds.DMS_ISM_ON_SEND_ON_APP_STOP_STATUS,
                        "Send onAppStop Status ");
            }
            TraceLog.exitLog();
        }

    }

    /**
     * @brief Method to get the TBM E call status
     * @return Integer : Returns ECall started or terminated status.
     */
    public int getECallStatus() {
        TraceLog.entryLog();
        int eCallStatus = DeviceConstants.EPhoneCallType.NO_CALL;
        if (mInfotainmentStateManagerService != null) {
            try {
                EECallStatus eCallData = mInfotainmentStateManagerService.getECallStatus();
                // if E Call status is in OFF state, need to check the whether Assist call is in
                // progress
                if (eCallData != null && eCallData.equals(EECallStatus.OFF)) {
                    EACallStatus eaCallStatus = mInfotainmentStateManagerService.getACallStatus();
                    // if A Call status is ON , then DMS will consider both as Assist call
                    // & IVA-Call as Assist Call
                    if (eaCallStatus == EACallStatus.ON) {
                        eCallStatus = DeviceConstants.EPhoneCallType.ASSIST_CALL;
                    }
                } else {
                    //if E call or Legislative E call , then DMS will consider both as E call
                    if (eCallData != null && (eCallData == EECallStatus.PRIVATE_ON
                            || eCallData == EECallStatus.LEGISLATIVE_ON))  {
                        eCallStatus = DeviceConstants.EPhoneCallType.E_CALL;
                    }
                }
            } catch (RemoteException exception) {
                sLoggerInstance.warn(DeviceManagerServiceLogIds
                        .DM_ISM_SUBSCRIBE_CALL_LISTENER_EXCEPTION, exception.toString());
                TraceLog.exceptionLog("Remote exept", exception);
            }
        } else {
            sLoggerInstance.warn(DeviceManagerServiceLogIds.DISM_GECS_MSERVICE_CNNCTN_OR_MCONTEXT_NULL);
        }
        sLoggerInstance.info(DeviceManagerServiceLogIds.DM_ISM_GET_E_CALL_STATUS, eCallStatus);
        return eCallStatus;
    }

    /**
     * @brief Listener class for notifying aidl broadcast from infotainment service.
     *        This will notify Emergency Call status changes.
     */
    private class ECallStatusListener extends IECallStatusListener.Stub {

        /**
         * @brief Notification the call state changed.
         * @param callStatus : represents the call status.
         */
        @Override
        public void onECallStatusChanged(EECallStatus callStatus) throws RemoteException {
            sLoggerInstance.info(DeviceManagerServiceLogIds.DM_ISM_E_CALL_STATUS_CHANGED, callStatus
                    .toString());
            if (mConnectionPolicyManager != null) {
                switch (callStatus) {
                    case OFF:
                        if (mECallStatus.equals(EECallStatus.LEGISLATIVE_ON)) {
                            mConnectionPolicyManager.handleTbmCallStatusChanged(DeviceConstants.EPhoneCallType
                                    .NO_CALL, DeviceConstants.EPhoneCallStatus.TERMINATED);
                        }
                        break;
                    case PRIVATE_ON:
                        break;
                    case LEGISLATIVE_ON:
                        mConnectionPolicyManager.handleTbmCallStatusChanged(DeviceConstants.EPhoneCallType
                                        .LEGISLATIVE_ON, DeviceConstants.EPhoneCallStatus.STARTED);
                        break;
                    default:
                        //Add logs
                        break;
                }
                mECallStatus = callStatus;
            }
        }
    }

    /**
     * @brief Listener class for notifying aidl broadcast from infotainment service.
     *        This will notify Assist Call status changes.
     */
    private class ACallStatusListener  extends IACallStatusListener.Stub {

        /**
         * @brief Notification the call state changed.
         * @param callStatus : represents the Call status
         */
        @Override
        public void onACallStatusChanged(EACallStatus callStatus) throws RemoteException {
            sLoggerInstance.info(DeviceManagerServiceLogIds.DM_ISM_A_CALL_STATUS_CHANGED, callStatus
                    .toString());
            //do nothing
        }
    }

    /**
     * Runnable class for executing 5 seconds timer after system comes to FULL state
     */
    private class SystemFullStateTimerRunnable implements Runnable {

        /**
         * @brief Constructor for {@link SystemFullStateTimerRunnable}
         */
        public SystemFullStateTimerRunnable() {
            TraceLog.entryLog();
            sLoggerInstance.info(DeviceManagerServiceLogIds.DISM_SYSTEM_FULL_STATE_TIMER_RUNNABLE);
            TraceLog.exitLog();
        }

        /**
         * @brief Sets the mFullStateTimerExpired to true showing that 5 seconds has lapsed after HU came to FULL state
         */
        @Override
        public void run() {
            TraceLog.entryLog();
            sLoggerInstance.info(DeviceManagerServiceLogIds.DISM_SYSTEM_FULL_STATE_TIMER_EXPIRED);
            mLastModeTimer.cancelTimer();
            //start last mode connection when system not in sleep/standby and timer expired
            if (mConnectionPolicyManager != null && !isSystemSleepOrStandby()) {
                mConnectionPolicyManager.checkUsbConnectionStatusProjection();
            } else {
                TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "mConnectionPolicyManager is null");
            }
            TraceLog.exitLog();
        }
    }
}
