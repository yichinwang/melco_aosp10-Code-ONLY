/*
 *  COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 *  ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.sm.tbm;

import android.annotation.NonNull;
import android.os.Message;

import com.mitsubishielectric.ahu.appservice.ota.rb.sm.AbstractState;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.FOTAStateMachine;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.OuterFacade;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.SMMessage;
import com.redbend.app.Event;

public class DMStartedState extends AbstractState {

    public DMStartedState(@NonNull FOTAStateMachine stateMachine, @NonNull OuterFacade outerFacade) {
        super(stateMachine, outerFacade);
    }

    @Override
    public void enter() {
        super.enter();
        getFacade().getOutOfSyncMessageCounter().resetCount();
    }

    @Override
    public boolean processMessage(Message message) {
        if (super.processMessage(message)){
            return HANDLED;
        }
        switch (SMMessage.from(message.what)) {
        case SM_MESSAGE_B2D_DM_ERROR_UI:
            logStateWarning("DM session error " + message.arg1);
            // Moving back to Idle state
            getStateMachine().transitionTo(IdleState.class);
            return HANDLED;
        case SM_MESSAGE_B2D_DM_ABORTED_UI:
            logStateWarning("DM session aborted");
            // Moving back to Idle state
            getStateMachine().transitionTo(IdleState.class);
            return HANDLED;
        case SM_MESSAGE_B2D_DM_COMPLETED_UI:
            // Still waiting for the B2D_SCOMO_FLOW_END_UI message or error
            return HANDLED;
        case SM_MESSAGE_B2D_SCOMO_FLOW_END_UI:
            // No new updates are available. Moving back to Idle state
            getStateMachine().transitionTo(IdleState.class);
            return HANDLED;
        case SM_MESSAGE_B2D_ECU_GET_NEXT_COMP_REQUEST: {
            Event event = getStateMachine().configureECUHasNextEvent();
            getFacade().getSmmAdapter().sendEventToSmm(event);
            return HANDLED;
        }
        case SM_MESSAGE_B2D_ECU_GET_ATTR_REQUEST: {
            Event event = getStateMachine().configureECUEvent(message.arg1);
            getFacade().getSmmAdapter().sendEventToSmm(event);
            return HANDLED;
        }
        case SM_MESSAGE_B2D_SCOMO_DL_INIT:
            getStateMachine().transitionToPersistable(DDStartedViaTBMState.class);
            return HANDLED;
        // Unexpected messages for this state
        case SM_MESSAGE_B2D_ECU_READY_TO_SYNC:
            getStateMachine().deferMessage(message);
            getStateMachine().sendSMMessageDelayed(SMMessage.SM_MESSAGE_PREVENT_LOG_SNAPSHOT_TRIGGER, 0);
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
