/*
 *  COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 *  ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.sm.tbm;

import android.content.Intent;
import android.os.Message;
import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EFotaUpdateState;
import com.mitsubishielectric.ahu.appservice.ota.common.Const;
import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.AbstractState;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.FOTAStateMachine;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.OuterFacade;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.SMMessage;
import com.mitsubishielectric.ahu.appservice.ota.rb.smm.DLNDFailure;

public class WiFiConnectionPendingState extends AbstractState {

    private boolean isWiFiNetworkAvailable = false;

    public WiFiConnectionPendingState(@NonNull FOTAStateMachine stateMachine, @NonNull OuterFacade outerFacade) {
        super(stateMachine, outerFacade);
    }

    @Override
    public void enter() {
        super.enter();
        getFacade().getNetworkSelectionManager().selectWiFiConnection();
    }

    @Override
    public void exit() {
        super.exit();
        isWiFiNetworkAvailable = false;
        getStateMachine().removeSMMessages(SMMessage.SM_MESSAGE_ESTIMATED_WIFI_CONNECTION_TIME_PASSED);
        getStateMachine().removeSMMessages(SMMessage.SM_MESSAGE_ESTIMATED_WIFI_CONNECTION_BY_USER_TIME_PASSED);
    }

    @Override
    public boolean processMessage(Message message) {
        if (super.processMessage(message)) {
            return HANDLED;
        }
        switch (SMMessage.from(message.what)) {
        case SM_MESSAGE_SYSTEM_STATE_STANDBY_EXIT:
        case SM_MESSAGE_SYSTEM_STATE_TIMED_EXIT:
            finishWifiSession(false);
            return HANDLED;
        case SM_MESSAGE_ESTIMATED_WIFI_CONNECTION_BY_USER_TIME_PASSED:
        case SM_MESSAGE_ESTIMATED_WIFI_CONNECTION_TIME_PASSED:
            getFacade().getConnectionCounter().addCount();
            finishWifiSession(true);
            return HANDLED;
        case SM_MESSAGE_HMI_EVENT_USER_INACTIVITY_TIMER_EXPIRED:
        case SM_MESSAGE_SYSTEM_STATE_TRANSITION_BLOCKED:
        case SM_MESSAGE_HMI_EVENT_WIFI_UPDATE_CONFIG_CANCELLED:
        case SM_MESSAGE_TIMED_FAILSAFE_TIMEOUT_PASSED:
        case SM_MESSAGE_STANDBY_FAILSAFE_TIMEOUT_PASSED:
            finishWifiSession(true);
            return HANDLED;
        case SM_MESSAGE_DRIVER_DOOR_OPEN:
            // Check if WiFi configuration popup displayed
            if (getStateMachine().hasSMMessages(SMMessage.SM_MESSAGE_ESTIMATED_WIFI_CONNECTION_BY_USER_TIME_PASSED)) {
                if (isWiFiNetworkAvailable) {
                    logState("Wait for SM_MESSAGE_WIFI_CONNECTION_ESTABLISHED to start DP session");
                    getStateMachine().setIsmFotaUpdateState(EFotaUpdateState.AVAILABLE_USER_OFF);
                } else {
                    finishWifiSession(true);
                }
            } else {
                logState("Ignore door open event as WiFi configuration popup not displayed");
            }
            return HANDLED;
        case SM_MESSAGE_WIFI_NETWORK_AVAILABLE:
            isWiFiNetworkAvailable = true;
            return HANDLED;
        case SM_MESSAGE_WIFI_CONNECTION_LOST:
            isWiFiNetworkAvailable = false;
            return HANDLED;
        case SM_MESSAGE_WIFI_CONNECTION_ESTABLISHED:
            if (getFacade().getUpdateStateManager().isDownloadPaused()) {
                getFacade().getSmmAdapter().sendEventToSmm("D2B_SCOMO_RESUME");
            } else {
                getFacade().getSmmAdapter().sendEventToSmm("D2B_SCOMO_ACCEPT");
            }
            getStateMachine().transitionTo(DPDownloadingViaWifiState.class);
            return HANDLED;
        case SM_MESSAGE_B2D_SCOMO_DL_CANCELED_UI:
            MelcoPL.updateDownloadHistory("Failed");
            getStateMachine().transitionToPersistable(ResettingStateMachine.class);
            return HANDLED;
        case SM_MESSAGE_B2D_DNLD_FAILURE:
            DLNDFailure b2dDnldFailure = (DLNDFailure)message.obj;
            logState("WiFi connection error\n" + b2dDnldFailure.toString());
            if (b2dDnldFailure.mWillRetry == 0) {
                MelcoPL.updateDownloadHistory("Failed");
                getStateMachine().transitionToPersistable(ResettingStateMachine.class);
            }
            return HANDLED;
        case SM_MESSAGE_B2D_DL_INST_ERROR_UI:
            logStateError("WiFi connection error B2D_DL_INST_ERROR_UI: " + message.arg1);
            MelcoPL.updateDownloadHistory("Failed");
            getStateMachine().transitionToPersistable(ResettingStateMachine.class);
            return HANDLED;
        // Unexpected messages for this state
        case SM_MESSAGE_B2D_ECU_READY_TO_SYNC:
            getStateMachine().transitionToPersistable(ResettingStateMachine.class);
            return HANDLED;
        case SM_MESSAGE_B2D_DM_STARTED_UI:
            ResettingStateMachine.setNextState(DMStartedState.class);
            MelcoPL.updateDownloadHistory("Failed");
            getStateMachine().transitionToPersistable(ResettingStateMachine.class);
            return HANDLED;
        case SM_MESSAGE_B2D_SCOMO_DL_CONFIRM_UI:
        case SM_MESSAGE_B2D_DL_STARTED:
        case SM_MESSAGE_B2D_SCOMO_INS_CONFIRM_UI:
            getFacade().getSmmAdapter().sendEventToSmm("D2B_SCOMO_CANCEL");
            MelcoPL.updateDownloadHistory("Failed");
            getStateMachine().transitionToPersistable(ResettingStateMachine.class);
            return HANDLED;
        case SM_MESSAGE_B2D_ECU_INSTALL_COMP_REQUEST:
            getStateMachine().sendUpdateResultToSMM(FOTAStateMachine.DMA_VAR_SCOMO_INSTALL_COMP_RESULT_FAIL);
            MelcoPL.updateDownloadHistory("Failed");
            getStateMachine().transitionToPersistable(ResettingStateMachine.class);
            return HANDLED;
        default:
            return NOT_HANDLED;
        }
    }

    private void finishWifiSession(boolean isShutdownRequired) {
        getFacade().getHMINotifier().sendEventToHMI(new Intent(Const.ACTION_OTA_UPDATE_HAS_INTERRUPTED));
        getFacade().getWiFiClientManager().switchWifiToHostMode();
        getStateMachine().transitionTo(DDStartedViaWifiState.class);
        if (isShutdownRequired) {
            getStateMachine().setIsmFotaUpdateState(EFotaUpdateState.NOT_AVAILABLE);
        } else {
            getStateMachine().setIsmFotaUpdateState(EFotaUpdateState.AVAILABLE);
        }
    }
}
