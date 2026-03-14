package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.ismmanager;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EACallStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EECallStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IACallStatusListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IECallStatusListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISStateChangeListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateListener;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.IClusterStatus;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

public class IpcIsmManager extends ISStateChangeListener.Stub implements ServiceConnection {
    /**
     * Member variable for keeping the instance of MediaAudioManager
     */
    private static IpcIsmManager sIpcIsmManager = new IpcIsmManager();

    /**
     * Instance of logdog initialization.
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store object of IInfotainmentStateManagerService.
     */
    private IInfotainmentStateManagerService mInfotainmentStateManagerService;

    /**
     * Variable to store active status of Hu locked state.
     */
    private boolean mIsActive;

    /**
     * Variable to store active status of Audio off state.
     */
    private boolean mIsAudioOff;

    /**
     * Variable to store EA Call state.
     */
    private boolean mIsEaCall;

    /**
     * Variable to store object of IClusterStatus.
     */
    private IClusterStatus mClusterStatus;

    /**
     * Variable to store object of Context.
     */
    private Context mContext;


    /**
     * @brief Method callback for ISystemStateListener.
     * @param mISystemStateListener ISystemState Listener.
     */
    private ISystemStateListener mISystemStateListener = new ISystemStateListener.Stub() {
        @Override
        public void onSystemStateChange(ESystemState eSystemState) throws RemoteException {
            entryLog();
            mLogUtility.debug(IpcServiceManagerConstants.SYSTEM_STATE_NOTIFICATION,
                    "ESystemState Audio Music Off status : " + eSystemState);
            if (Util.getInstance().isAudioOffSupport()) {
                mIsAudioOff = eSystemState == ESystemState.IDLE;
                if (mIsAudioOff) {
                    if (mClusterStatus != null) {
                        mLogUtility.debug(IpcServiceManagerConstants.NOTIFY_AUDIO_OFF_IDLE_STATUS,
                                " Music Off mIsAudioOff received : " + eSystemState);
                        mClusterStatus.notifyBlockedState(IpcServiceManagerConstants
                                .ClusterStatus.AUDIO_OFF);
                    }
                } else {
                    if (mClusterStatus != null) {
                        mLogUtility.debug(IpcServiceManagerConstants.NOTIFY_AUDIO_OFF_RECOVERED_STATUS,
                                "Audio Music Off received : " + eSystemState);
                        mClusterStatus.notifyUnBlockedState(IpcServiceManagerConstants
                                .ClusterStatus.AUDIO_OFF);
                    }
                }
            }
            exitLog();
        }
    };

    /**
     * @brief Method callback for EACallStatusListener.
     * @param mEaCallStatusListener EA Call Status Listener.
     */
    IACallStatusListener mEaCallStatusListener = new IACallStatusListener.Stub() {
        @Override
        public void onACallStatusChanged(EACallStatus eaCallStatus) throws RemoteException {
            mLogUtility.debug(IpcServiceManagerConstants.IPC_ISM_EA_STATE_CHANGE_RECEIVED,
                    "EA Call status : " + eaCallStatus);
            if (Util.getInstance().isEcallSupport()) {
                mIsEaCall = eaCallStatus == EACallStatus.ON;
                notifyEaCallStatus();
            }
            mLogUtility.debug(IpcServiceManagerConstants.IPC_ISM_EA_STATE_CHANGE_RECEIVED,
                    "EA Call status boolean value : " + mIsEaCall);
        }
    };

    /**
     * @brief Method callback for ECallStatusListener.
     * @param mECallStatusListener EA Call Status Listener.
     */
    IECallStatusListener mECallStatusListener = new IECallStatusListener.Stub() {
        @Override
        public void onECallStatusChanged(EECallStatus eeCallStatus) throws RemoteException {
            mLogUtility.debug(IpcServiceManagerConstants.IPC_ISM_EA_STATE_CHANGE_RECEIVED,
                    "EE Call status : " + eeCallStatus);
            if (Util.getInstance().isEcallSupport()) {
                if (eeCallStatus == EECallStatus.LEGISLATIVE_ON
                        || eeCallStatus == EECallStatus.PRIVATE_ON) {
                    mIsEaCall = true;
                } else {
                    mIsEaCall = false;
                }
                notifyEaCallStatus();
            }
            mLogUtility.debug(IpcServiceManagerConstants.IPC_ISM_EA_STATE_CHANGE_RECEIVED,
                    "EA Call status boolean value : " + mIsEaCall);
        }
    };

    /**
     * @brief Default constructor.
     */
    private IpcIsmManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.IPC_MGR_SRV_FUNCTION_ID);
    }

    /**
     * @brief Method to notify E/A Call status.
     */
    private void notifyEaCallStatus() {
        if (mIsEaCall) {
            if (mClusterStatus != null) {
                mLogUtility.debug(IpcServiceManagerConstants.IPC_NOTIFY_EA_CALL_STATE,
                        "E/A Call is active state received : " + mIsEaCall);
                mClusterStatus.notifyEaCallState();
            }
        } else {
            if (mClusterStatus != null) {
                mLogUtility.debug(IpcServiceManagerConstants.IPC_NOTIFY_NON_EA_CALL_STATE,
                        "Non E/A Call state received: " + mIsEaCall);
                mClusterStatus.notifyNonEaCallState(IpcServiceManagerConstants
                        .ClusterStatus.EA_CALL);
            }
        }
    }

    /**
     * @brief Method callback for ISStateChangeListener.
     * @param eisState ISStateChange Listener.
     */
    @Override
    public void onISStateChange(EISState eisState) throws RemoteException {
        entryLog();
        mLogUtility.debug(IpcServiceManagerConstants.SYSTEM_STATE_ANTITHEFT_CALLBACK,
                "Hu Locked received. ANTITHEFT state : " + eisState);
        if (Util.getInstance().isAudioOffSupport()) {
            mIsActive = eisState == EISState.AntiTheft;
            if (mIsActive) {
                if (mClusterStatus != null) {
                    mLogUtility.debug(IpcServiceManagerConstants.NOTIFY_HU_LOCKED_STATUS,
                            "current ANTITHEFT state : " + eisState);
                    mClusterStatus.notifyBlockedState(IpcServiceManagerConstants
                            .ClusterStatus.HU_LOCKED);
                }
            } else {
                if (mClusterStatus != null) {
                    mLogUtility.debug(IpcServiceManagerConstants.NOTIFY_HU_LOCKED_RECOVERED_STATUS,
                            "Hu Locked recovered received. ANTITHEFT state : " + eisState);
                    mClusterStatus.notifyUnBlockedState(IpcServiceManagerConstants
                            .ClusterStatus.HU_LOCKED);
                }
            }
        }
        exitLog();
    }

    /**
     * @brief Method To get the Instance of IpcIsmManager.
     * @return Instance of IpcIsmManager.
     */
    public static IpcIsmManager getInstance() {
        synchronized (IpcIsmManager.class) {
            if (sIpcIsmManager == null) {
                sIpcIsmManager = new IpcIsmManager();
            }
        }
        return sIpcIsmManager;
    }

    /**
     * @brief Method to set Cluster Status Listener.
     * @param listener of type IClusterStatus
     */
    public void setListener(IClusterStatus listener) {
        mClusterStatus  = listener;
    }

    /**
     * @brief Method to set audio binder to MediaAudioManager.
     * @param ismManager ISM mode binder.
     */
    private void setIsmManagerBinder(IBinder ismManager) {
        entryLog();
        mLogUtility.debug(IpcServiceManagerConstants.SET_ISM_MANAGER_BINDER,
                "ISM BINDER : " + ismManager);
        mInfotainmentStateManagerService =
                IInfotainmentStateManagerService.Stub.asInterface(ismManager);
        mLogUtility.debug(IpcServiceManagerConstants.SET_ISM_MANAGER_BINDER_SUCCESSFUL,
                "ISM Service : " + mInfotainmentStateManagerService);
        addSystemStateListenerAudioOff();
        addSysStateListenerHuLocked();
        addEaCallStateListener();
        exitLog();
    }

    /**
     * @brief Method to add the EA call State listener to get the status of EA Call.
     */
    private void addEaCallStateListener() {
        entryLog();
        if (mInfotainmentStateManagerService != null) {
            try {
                mInfotainmentStateManagerService.subscribeACallStatus(mEaCallStatusListener);
                mInfotainmentStateManagerService.subscribeECallStatus(mECallStatusListener);
                mLogUtility.info(IpcServiceManagerConstants.IPC_ISM_EA_STATE_CHANGE_SUBSCRIBE_SUCCESS,
                        "EA call State Change Listener");
            } catch (RemoteException e) {
                TraceLog.exceptionLog(IpcServiceManagerConstants.TAG
                        + "Exception on EA call State Change Listener Subscription", e);
                mLogUtility.error(IpcServiceManagerConstants.IPC_ISM_EA_STATE_CHANGE_SUBSCRIBE_FAIL,
                        "Exception on EA Call State Change Listener Subscription" + e.getMessage());
            }
        } else {
            mLogUtility.warn(IpcServiceManagerConstants.IPC_ISM_SSTATE_CHANGE_ISM_NULL,
                    "EA State Change Listener Subscription failed");
        }
        exitLog();
    }

    /**
     * @brief Method to add the System State listener to get the status of Hu Locked.
     */
    private void addSysStateListenerHuLocked() {
        entryLog();
        if (mInfotainmentStateManagerService != null) {
            try {
                mInfotainmentStateManagerService.subscribeSMState(this);
                mLogUtility.info(IpcServiceManagerConstants.IPC_ISM_SSTATE_CHANGE_SUBSCRIBE_SUCCESS,
                        "SState Change Listener");
            } catch (RemoteException e) {
                TraceLog.exceptionLog(IpcServiceManagerConstants.TAG
                        + "Exception on SState Change Listener Subscription", e);
                mLogUtility.error(IpcServiceManagerConstants.IPC_ISM_SSTATE_CHANGE_SUBSCRIBE_FAILED,
                        "Exception on SState Change Listener Subscription" + e.getMessage());
            }
        } else {
            mLogUtility.warn(IpcServiceManagerConstants.IPC_ISM_SSTATE_CHANGE_ISM_NULL,
                    "SState Change Listener Subscription failed");
        }
        exitLog();
    }

    /**
     * @brief Method to Subscribe the AudioMode listener for Audio off.
     */
    private void addSystemStateListenerAudioOff() {
        entryLog();

        if (mInfotainmentStateManagerService != null) {
            try {
                mInfotainmentStateManagerService.subscribeSystemState(mISystemStateListener);
                mLogUtility.info(IpcServiceManagerConstants.IPC_ISM_SYSTEM_STATE_SUBSCRIBE_SUCCESS,
                        "System State Subscribed");
            } catch (RemoteException e) {
                TraceLog.exceptionLog(IpcServiceManagerConstants.TAG
                        + "Exception on AudioMode Subscription", e);
                mLogUtility.error(IpcServiceManagerConstants.IPC_ISM_SYSTEM_STATE_SUBSCRIBE_FAILED,
                        "Exception on AudioMode Subscription" + e.getMessage());
            }
        } else {
            mLogUtility.warn(IpcServiceManagerConstants.IPC_ISM_AUDIO_MODE_SUBSCRIBE_FAILED,
                    "System State Subscription failed");
        }
        exitLog();
    }

    /**
     * @brief UnSubscribing the AudioMode listener for Audio off.
     */
    private void unsubscribeSystemStateListenerAudioMode() {
        entryLog();
        if (mInfotainmentStateManagerService != null) {
            try {
                mInfotainmentStateManagerService.unsubscribeSystemState(mISystemStateListener);
                mLogUtility.info(IpcServiceManagerConstants.IPC_ISM_SYSTEM_STATE_UNSUBSCRIBE_SUCCESS,
                        "System State UnSubscribed.");
            } catch (RemoteException e) {
                TraceLog.exceptionLog(IpcServiceManagerConstants.TAG
                        + "Exception on System State UnSubscription", e);
                mLogUtility.error(IpcServiceManagerConstants.IPC_ISM_SYSTEM_STATE_UNSUBSCRIBE_FAILED,
                        "Exception on System State UnSubscription" + e.getMessage());
            }
        } else {
            mLogUtility.warn(IpcServiceManagerConstants.IPC_ISM_AUDIO_MODE_UNSUBSCRIBE_FAILED,
                    "System State UnSubscription failed.");
        }
        exitLog();
    }

    /**
     * @brief UnSubscribing the System State listener for Hu Locked.
     */
    private void unsubscribeSStateListenerHuLocked() {
        entryLog();
        if (mInfotainmentStateManagerService != null) {
            try {
                mInfotainmentStateManagerService.unsubscribeSMState(this);
                mLogUtility.info(IpcServiceManagerConstants.IPC_ISM_SSTATE_CHANGE_UNSUBSCRIBE_SUCCESS,
                        "SState Change Listener UnSubscribed.");
            } catch (RemoteException e) {
                TraceLog.exceptionLog(IpcServiceManagerConstants.TAG
                        + "Exception on SState Change Listener UnSubscription", e);
                mLogUtility.error(IpcServiceManagerConstants.IPC_ISM_SSTATE_CHANGE_UNSUBSCRIBE_FAILED,
                        "Exception on SState Change Listener UnSubscription" + e.getMessage());
            }
        } else {
            mLogUtility.warn(IpcServiceManagerConstants.IPC_ISM_SSTATE_CHANGE_UNSUBSCRIBE_ISM_NULL,
                    "SState Change Listener UnSubscription failed.");
        }
        exitLog();
    }

    /**
     * @brief UnSubscribing the EA Call state listener.
     */
    private void unsubscribeEaCallStateListenerAudioMode() {
        entryLog();
        if (mInfotainmentStateManagerService != null) {
            try {
                mInfotainmentStateManagerService.unsubscribeACallStatus(mEaCallStatusListener);
                mInfotainmentStateManagerService.unsubscribeECallStatus(mECallStatusListener);

                mLogUtility.info(IpcServiceManagerConstants.IPC_ISM_EA_STATE_CHANGE_UNSUBSCRIBE_SUCCESS,
                        "EA Call State UnSubscribed.");
            } catch (RemoteException e) {
                TraceLog.exceptionLog(IpcServiceManagerConstants.TAG
                        + "Exception on EA Call State UnSubscription", e);
                mLogUtility.error(IpcServiceManagerConstants.IPC_ISM_EA_STATE_CHANGE_UNSUBSCRIBE_FAIL,
                        "Exception on EA Call State UnSubscription" + e.getMessage());
            }
        } else {
            mLogUtility.warn(IpcServiceManagerConstants.IPC_ISM_EA_STATE_CHANGE_UNSUBSCRIBE_FAIL,
                    "EA Call State UnSubscription failed.");
        }
        exitLog();
    }

    /**
     * @brief Method to bind ism service.
     * @param context Active context object.
     */
    public void bindIsmService(Context context) {
        entryLog();
        if (context != null) {

            mContext = context;
            Intent intentInfoService
                    = new Intent(IpcServiceManagerConstants.IsmServiceInfo.PACKAGE_NAME);
            intentInfoService.setClassName(IpcServiceManagerConstants.IsmServiceInfo.PACKAGE_NAME,
                    IpcServiceManagerConstants.IsmServiceInfo.SERVICE_NAME);
            if (context.getApplicationContext().bindService(intentInfoService,
                    this, Context.BIND_AUTO_CREATE)) {
                mLogUtility.info(IpcServiceManagerConstants.IPC_ISM_SERVICE_CONNECTION_SUCCESS,
                        "Infotainment service binding success");
            } else {
                mLogUtility.warn(IpcServiceManagerConstants.IPC_ISM_SERVICE_CONNECTION_FAILED,
                        "Infotainment service binding failed");
            }
        } else {
            TraceLog.log(Log.INFO,
                    IpcServiceManagerConstants.TAG, "Binding failed due to null context");
        }
        exitLog();
    }

    /**
     * @brief Method gets called on Service connected.
     * @param name Connected component name.
     * @param service Binder service.
     */
    @Override
    public void onServiceConnected(ComponentName name, IBinder service) {
        mLogUtility.debug(IpcServiceManagerConstants.IPC_ISM_MANAGER_ONSERVICE_CONNECTED,
                "ISM Service : " + service);
        mLogUtility.debug(IpcServiceManagerConstants.IPC_ISM_MANAGER_ONSERVICE_CONNECTED,
                "ISM Component Name : " + name);
        setIsmManagerBinder(service);
    }

    /**
     * @brief Method gets called on Service disconnected.
     * @param name Component name.
     */
    @Override
    public void onServiceDisconnected(ComponentName name) {
        mLogUtility.debug(IpcServiceManagerConstants.IPC_ISM_MANAGER_ONSERVICE_DISCONNECTED,
                "ISM Component Name : " + name);
        unsubscribeSystemStateListenerAudioMode();
        unsubscribeSStateListenerHuLocked();
        unsubscribeEaCallStateListenerAudioMode();
        bindIsmService(mContext);
    }

    /**
     * @brief Method to return Hu Locked status.
     * @return boolean variable for Hu locked status.
     */
    public boolean isHuLockActive() {
        return mIsActive;
    }

    /**
     * @brief Method to return Audio off status.
     * @return boolean variable for Audio off status.
     */
    public boolean isAudioOff() {
        return mIsAudioOff;
    }

    /**
     * @brief Method to return Audio off status.
     * @return boolean variable for Audio off status.
     */
    public boolean isEaCall() {
        return mIsEaCall;
    }
}
