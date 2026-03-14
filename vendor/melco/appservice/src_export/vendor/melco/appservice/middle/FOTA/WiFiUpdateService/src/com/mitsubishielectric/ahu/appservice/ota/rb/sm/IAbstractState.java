/*
 * COPYRIGHT (C) 2018, 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.sm;

import android.annotation.NonNull;
import android.os.Message;
import android.os.RemoteException;

import com.android.internal.util.State;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EFotaUpdateState;
import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaLog;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaWifiRBUpdateLog;
import com.mitsubishielectric.ahu.appservice.ota.rb.WifiUpdateService;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.tbm.IdleState;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.tbm.ResettingStateMachine;

import static com.mitsubishielectric.ahu.appservice.ota.common.Error.ERROR_NON_IDLE_MONITOR_RESET;

/**
 * Abstract parent class of all states of the FOTA state machine
 */
public abstract class IAbstractState extends State {
    private String mStateName = getClass().getSimpleName();
    private OuterFacade mOuterFacade;
    private FOTAStateMachine mStateMachine;

    private long mSystemStateRetryCounter = 0;
    private static final long SYSTEM_STATE_RETRY_TIME_1 = 1000;
    private static final long SYSTEM_STATE_RETRY_TIME_2 = 2000;
    private static final long SYSTEM_STATE_RETRY_TIME_3 = 4000;

    // Defines delay before WiFiUpdateService stop

    // Delay is required to provide time for snapshot taking (async operation, without notification about finishing)
    // We assume 20 seconds should be enough for successful snapshot taking
    private static final long DELAY_TO_STOP_WIFI_SERVICE_ON_NON_IDLE_MONITOR_RESET = 20000L; // 20 secs
    private static final String SKIP_RESET_SM_DURING_VCPU_UPDATE = "Resetting state machine and service stop are skipped during VCPU ";

    protected IAbstractState(@NonNull FOTAStateMachine stateMachine, @NonNull OuterFacade outerFacade) {
        mStateMachine = stateMachine;
        mOuterFacade = outerFacade;
    }

    protected OuterFacade getFacade() {
        return mOuterFacade;
    }

    protected FOTAStateMachine getStateMachine() {
        return mStateMachine;
    }

    @Override
    public void enter() {
        logState("Enter");
    }

    @Override
    public void exit() {
        logState("Exit");
    }

    private void subscribeForSystemStateChangeEvents(WifiIsmAdapter wifiIsmAdapter) {
        // Subscribe for system state change events
        if (wifiIsmAdapter.getSystemState() == null) {
            mSystemStateRetryCounter = 0;
            subscribeSystemState(wifiIsmAdapter);
            getStateMachine().sendSMMessageDelayed(SMMessage.SM_MESSAGE_SUBSCRIBE_SYSTEM_STATE_RETRY,
                    SYSTEM_STATE_RETRY_TIME_1);
        }
    }

    @Override
    public boolean processMessage(Message msg) {
        logProcessingMessage(msg);
        WifiIsmAdapter wifiIsmAdapter = (WifiIsmAdapter)mOuterFacade.getIsmAdapter();
        switch (SMMessage.from(msg.what)) {
        case SM_MESSAGE_ISM_CONNECTED:
            subscribeForSystemStateChangeEvents(wifiIsmAdapter);
            return NOT_HANDLED;
        case SM_MESSAGE_VPS_EVENT_APP_RESUME:
        case SM_MESSAGE_VPS_EVENT_APP_RESTART:
        case SM_MESSAGE_VPS_EVENT_APP_START:
            if (wifiIsmAdapter.isReady()) {
                subscribeForSystemStateChangeEvents(wifiIsmAdapter);
            }
            // *********************************************************************
            // Return NOT_HANDLED status to child states in order to get them chance
            // to be notified about VPS AppResume,AppRestart,AppStart events
            // ********************************************************************
            return NOT_HANDLED;
        case SM_MESSAGE_SYSTEM_STATE_TIMED_ENTER:
            // Save current battery state so it can be used to check battery condition on scheduled update
            mOuterFacade.getBatteryHelper().resetSavedBatteryState();
            return NOT_HANDLED;
        case SM_MESSAGE_VPS_EVENT_APP_STOP:
            // Ignore, currently nothing to do in parent state with VPS AppStop event
            return NOT_HANDLED;
        case SM_MESSAGE_SUBSCRIBE_SYSTEM_STATE_RETRY:
            logState("mSystemStateRetryCounter: " + mSystemStateRetryCounter);
            if (((WifiIsmAdapter)mOuterFacade.getIsmAdapter()).getSystemState() == null) {
                subscribeSystemState((WifiIsmAdapter)mOuterFacade.getIsmAdapter());
                if (mSystemStateRetryCounter == 0) {
                    getStateMachine().sendSMMessageDelayed(SMMessage.from(msg.what), SYSTEM_STATE_RETRY_TIME_2);
                } else if (mSystemStateRetryCounter == 1) {
                    getStateMachine().sendSMMessageDelayed(SMMessage.from(msg.what), SYSTEM_STATE_RETRY_TIME_3);
                } else {
                    logState("Stop retrying to subscribe for system state");
                }
                mSystemStateRetryCounter += 1;
            } else {
                logState("Service already subscribed for system state change");
            }
            // *********************************************************************
            // Return HANDLED status to child states in order to prevent processing this event in
            // child states because this is ISM workaround which going to be removed in future
            // ********************************************************************
            return HANDLED;
        case SM_MESSAGE_HMI_EVENT_WIFI_UPDATE_CONFIG_DISABLE:
            /*  User may get WiFi configuration popap manyally and change WiFi settings independent
                of current WiFiUpdateService state using Vehicle->System settings->Software updates
                As these messages need to be handled from the all states
                decided to add them only to parent state to avoid source code duplication
            */
            getFacade().getWifiConfig().setConfigPopup(true);
            return NOT_HANDLED;
        case SM_MESSAGE_HMI_EVENT_WIFI_UPDATE_CONFIG_ENABLE:
            /*  User may get WiFi configuration popap manyally and change WiFi settings independent
                of current WiFiUpdateService state using Vehicle->System settings->Software updates
                As these messages need to be handled from the all states
                decided to add them only to parent state to avoid source code duplication
            */
            getFacade().getWifiConfig().setConfigPopup(false);
            return NOT_HANDLED;
        /*  SM_MESSAGE_NON_IDLE_MONITOR_RESET can be sent form RB side at any moment,
            while our state machine is in any state, so the best way is to hand it there.
         */
        case SM_MESSAGE_NON_IDLE_MONITOR_RESET:
            switch (getStateName()) {
            case "IdleState":
                getStateMachine().sendSMMessageDelayed(SMMessage.SM_MESSAGE_PREVENT_LOG_SNAPSHOT_TRIGGER, 0);
                resetAndStopWiFiUpdateService();
                break;
            case "DDStartedViaWifiState":
            case "DPDownloadingViaWifiState":
            case "WiFiConnectionPendingState":
                MelcoPL.updateDownloadHistory("Failed");
                resetAndStopWiFiUpdateService();
                getStateMachine().setIsmFotaUpdateState(EFotaUpdateState.NOT_AVAILABLE);
                break;
            case "UnpackingState":
            case "InstallingMCPUFWState":
            case "InstallingSXMState":
                getStateMachine().errorMessageToHMI(String.valueOf(ERROR_NON_IDLE_MONITOR_RESET), ERROR_NON_IDLE_MONITOR_RESET);
                resetAndStopWiFiUpdateService();
                break;
            case "InstallingVCPUFWState":
                logState(SKIP_RESET_SM_DURING_VCPU_UPDATE + "install");
                break;
            case "RollBackVCPUState":
                logState(SKIP_RESET_SM_DURING_VCPU_UPDATE + "rollback");
                break;
            default:
                resetAndStopWiFiUpdateService();
                break;
            }
            return NOT_HANDLED;
        case SM_MESSAGE_DELAYED_STOP_WIFI_SERVICE_ON_NON_IDLE_MONITOR_RESET:
            delayedStopWiFiUpdateService();
            return HANDLED;
        case SM_MESSAGE_STOP_WIFI_SERVICE:
            stopWiFiUpdateService();
            return HANDLED;
        case SM_MESSAGE_HMI_EVENT_WIFI_DO_NOT_SHOW_AGAIN:
            getFacade().getWifiConfig().setDoNotShowAgain(true);
            return NOT_HANDLED;
        case SM_MESSAGE_HMI_EVENT_WIFI_CONNECTION_ESTABLISHED:
            logState("Reset DoNotShowAgain flag to default value as far as WiFi connection initiated by user");
            getFacade().getWifiConfig().setDoNotShowAgain(false);
            logState("Reset WiFi fails connection counter as far as WiFi connection setup initiated by user");
            getFacade().getConnectionCounter().resetCount();
            return NOT_HANDLED;
        case SM_MESSAGE_TIMED_FAILSAFE_TIMEOUT_PASSED:
        case SM_MESSAGE_STANDBY_FAILSAFE_TIMEOUT_PASSED:
            switch (getStateName()) {
            case "WiFiConnectionPendingState":
            case "DPDownloadingViaWifiState":
            case "InstallationPendingState":
            case "PostponedState":
            case "ForcedInstallState":
                logState("Ignore handling in IAbstractState, handle message in corresponding state");
                break;
            default:
                if (getFacade().getIsmAdapter().getFotaUpdateState() != EFotaUpdateState.NOT_AVAILABLE) {
                    logState("Failsafe FOTA timeout during IGN OFF triggered, send NOT_AVAILABLE to ISM");
                    // If no installation request called before Arbiter service will ignore this request
                    getFacade().getArbitrationController().installationFinished();
                    // Even in case if Arbiter service will send NOT_AVAILABLE second call
                    // of NOT_AVAILABLE will be ignored by ISM service
                    getFacade().getIsmAdapter().fotaUpdateStateChanged(EFotaUpdateState.NOT_AVAILABLE);
                }
            }
            return NOT_HANDLED;
        default:
            return super.processMessage(msg);
        }
    }

    private void resetAndStopWiFiUpdateService() {
        logState("Do snapshot on SM_MESSAGE_NON_IDLE_MONITOR_RESET");
        getFacade().getLogdogAdapter().doSnapshot("SYS_FOTA_FAILURE");
        logState("Sent request to stop service (delay " + DELAY_TO_STOP_WIFI_SERVICE_ON_NON_IDLE_MONITOR_RESET + " ms) ...");
        getStateMachine().sendSMMessageDelayed(SMMessage.SM_MESSAGE_DELAYED_STOP_WIFI_SERVICE_ON_NON_IDLE_MONITOR_RESET,
                DELAY_TO_STOP_WIFI_SERVICE_ON_NON_IDLE_MONITOR_RESET);
    }

    private void delayedStopWiFiUpdateService() {
        switch (getStateName()) {
        case "InstallingVCPUFWState":
            logState(SKIP_RESET_SM_DURING_VCPU_UPDATE + "install");
            break;
        case "RollBackVCPUState":
            logState(SKIP_RESET_SM_DURING_VCPU_UPDATE + "rollback");
            break;
        default:
            // snapshot has been already taken on SM_MESSAGE_NON_IDLE_MONITOR_RESET,
            // so no need to do one more in the ResettingStateMachine enter
            getStateMachine().sendSMMessageDelayed(SMMessage.SM_MESSAGE_PREVENT_LOG_SNAPSHOT_TRIGGER, 0);
            logState("Resetting state machine ...");
            ResettingStateMachine.setNextState(IdleState.class);
            mStateMachine.transitionToPersistable(ResettingStateMachine.class);
            // we cannot stop WifiUpdateService synchronously here because we should allow to work out
            // transition to ResettingStateMachine (callback ResettingStateMachine.Enter) firstly
            getStateMachine().sendSMMessage(SMMessage.SM_MESSAGE_STOP_WIFI_SERVICE);
            break;
        }
    }

    private void stopWiFiUpdateService() {
        ((WifiIsmAdapter)getFacade().getIsmAdapter()).sendFotaUpdateStateChanging(EFotaUpdateState.NOT_AVAILABLE);
        logState("WiFiUpdateService stopping (kill service process) ...");
        ((WifiUpdateService)getStateMachine().getContext()).stopWifiUpdateService();
    }

    public void subscribeSystemState (WifiIsmAdapter wifiIsmAdapter) {
        try {
            wifiIsmAdapter.subscribeSystemState();
            logState("Subscription request for ISM System state changes sent!");
        } catch (RemoteException | NullPointerException e) {
            logStateError("Subscription request for ISM System state change failed! ISM not connected. Exception: " + e.toString());
        }
    }

    public void logProcessingMessage(Message msg) {
        OtaLog.d(OtaWifiRBUpdateLog.LogID.SmLog, formatLogMessage("Processing message: " + SMMessage.from(msg.what)));
    }

    public void logState(String s) {
        OtaLog.d(OtaWifiRBUpdateLog.LogID.SmLog, formatLogMessage(s));
    }

    public void logStateWarning(String s) {
        OtaLog.w(OtaWifiRBUpdateLog.LogID.SmError, formatLogMessage(s));
    }

    public void logStateError(String s) {
        OtaLog.e(OtaWifiRBUpdateLog.LogID.SmError, formatLogMessage(s));
    }

    @Override
    public String getName() {
        String name = mStateName;
        if (mStateName == null) {
            name = super.getName();
        }
        return name;
    }

    public String getStateName() {
        return getName();
    }


    protected void logUnexpectedMessage(int msg) {
        logStateError("Got unexpected message " + SMMessage.from(msg) + " for state " + getStateName());
    }

    private String formatLogMessage(String msg) {
        return getStateName() + ". " + msg;
    }
}
