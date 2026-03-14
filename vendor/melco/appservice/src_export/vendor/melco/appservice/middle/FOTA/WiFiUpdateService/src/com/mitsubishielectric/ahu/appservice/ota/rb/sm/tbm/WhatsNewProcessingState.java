/*
 *  COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 *  ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.sm.tbm;

import android.os.Message;
import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.appservice.ota.rb.sm.AbstractState;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.FOTAStateMachine;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.OuterFacade;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.SMMessage;

public class WhatsNewProcessingState extends AbstractState {

    public WhatsNewProcessingState(@NonNull FOTAStateMachine stateMachine, @NonNull OuterFacade outerFacade) {
        super(stateMachine, outerFacade);
    }

    @Override
    public boolean processMessage(Message message) {
        if (super.processMessage(message)) {
            return HANDLED;
        }
        switch (SMMessage.from(message.what)) {
        case SM_MESSAGE_ISM_RESUMED:
            // Notify SMM about HU boot up
            getFacade().getSmmAdapter().sendEventToSmm("D2B_CLIENT_STARTED");
            return HANDLED;
        case SM_MESSAGE_ISM_CONNECTED:
            getStateMachine().showWhatsNew(getFacade().getWhatsNew().read());
            return HANDLED;
        case SM_MESSAGE_HMI_EVENT_UPDATE_COMPLETE_RESPONSE:
            getFacade().getWhatsNew().remove();
            getStateMachine().transitionToPersistable(IdleState.class);
            return HANDLED;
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
        case SM_MESSAGE_B2D_SCOMO_INS_CONFIRM_UI:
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
