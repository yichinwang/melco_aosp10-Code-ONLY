/*
 *  COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 *  ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.sm.tbm;

import android.annotation.NonNull;
import android.os.Message;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EFotaUpdateState;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.AbstractState;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.FOTAStateMachine;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.OuterFacade;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.SMMessage;

public class PostponedState extends AbstractState {

    public PostponedState(@NonNull FOTAStateMachine stateMachine, @NonNull OuterFacade outerFacade) {
        super(stateMachine, outerFacade);
    }

    @Override
    public boolean processMessage(Message message) {
        if (super.processMessage(message)) {
            return HANDLED;
        }
        switch (SMMessage.from(message.what)) {
        case SM_MESSAGE_SYSTEM_STATE_TIMED_ENTER:
            if (getFacade().getConditionChecker().isCurrentIgnCycleMetBatteryConditions()
                    && !getFacade().getDoorStateHandler().isDoorOpen()) {
                if (getFacade().getUpdateStateManager().isSilentUpdate()) {
                    getFacade().setSilentUpdateEnabled(true);
                    getFacade().getIsmAdapter().fotaUpdateStateChanged(EFotaUpdateState.AVAILABLE_USER_OFF);
                    getFacade().getSmmAdapter().sendEventToSmm("D2B_SCOMO_ACCEPT");
                    getStateMachine().transitionToPersistable(UnpackingState.class);
                } else {
                    getFacade().getHMINotifier().updateRequestToHMI();
                    getStateMachine().transitionTo(InstallationPendingState.class);
                }
            } else {
                // In DPDownloadedState ArbiterService->installationFinished()->NOT_AVAILABLE to ISM
                // till the next boot up
                getStateMachine().deferCurrentSMMessage(SMMessage.SM_MESSAGE_OTA_SYSTEM_INSTALLATION_FINISHED);
                getStateMachine().transitionToPersistable(DPDownloadedState.class);
            }
            return HANDLED;
        case SM_MESSAGE_TIMED_FAILSAFE_TIMEOUT_PASSED:
        case SM_MESSAGE_STANDBY_FAILSAFE_TIMEOUT_PASSED:
            getStateMachine().deferCurrentSMMessage(SMMessage.SM_MESSAGE_OTA_SYSTEM_INSTALLATION_FINISHED);
            getStateMachine().transitionToPersistable(DPDownloadedState.class);
            return HANDLED;
        case SM_MESSAGE_USB_SYSTEM_UPDATE_STARTED:
            logState("USB update started, cancel Postponed session");
            getFacade().getSmmAdapter().sendEventToSmm("D2B_SCOMO_CANCEL");
            getStateMachine().transitionToPersistable(ResettingStateMachine.class);
            return HANDLED;
        case SM_MESSAGE_B2D_DL_INST_ERROR_UI:
        // Unexpected messages for this state
        case SM_MESSAGE_B2D_ECU_READY_TO_SYNC:
            getStateMachine().transitionToPersistable(ResettingStateMachine.class);
            return HANDLED;
        case SM_MESSAGE_B2D_DM_STARTED_UI:
            ResettingStateMachine.setNextState(DMStartedState.class);
            getStateMachine().transitionToPersistable(ResettingStateMachine.class);
            return HANDLED;
        case SM_MESSAGE_B2D_SCOMO_DL_CONFIRM_UI:
        case SM_MESSAGE_B2D_DL_STARTED:
            getFacade().getSmmAdapter().sendEventToSmm("D2B_SCOMO_CANCEL");
            getStateMachine().transitionToPersistable(ResettingStateMachine.class);
            return HANDLED;
        case SM_MESSAGE_B2D_ECU_INSTALL_COMP_REQUEST:
            getStateMachine().sendUpdateResultToSMM(FOTAStateMachine.DMA_VAR_SCOMO_INSTALL_COMP_RESULT_FAIL);
            getStateMachine().transitionToPersistable(ResettingStateMachine.class);
            return HANDLED;
        default:
            return NOT_HANDLED;
        }
    }
}
