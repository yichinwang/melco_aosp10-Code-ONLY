/*
 *  COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 *  ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.sm.tbm;

import android.annotation.NonNull;
import android.content.Intent;
import android.os.Message;

import com.mitsubishielectric.ahu.appservice.ota.rb.sm.AbstractState;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.FOTAStateMachine;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.OuterFacade;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.SMMessage;
import com.mitsubishielectric.ahu.appservice.ota.rb.treexml.TreeXmlReplaceEvent;
import com.redbend.app.Event;

public class EcuHWSyncState extends AbstractState {

    public EcuHWSyncState(@NonNull FOTAStateMachine stateMachine, @NonNull OuterFacade outerFacade) {
        super(stateMachine, outerFacade);
    }

    @Override
    public void enter() {
        super.enter();
        getFacade().getSmmAdapter().sendEventToSmm("D2B_ECU_STARTED");
    }

    @Override
    public boolean processMessage(Message message) {
        if (super.processMessage(message)) {
            return HANDLED;
        }
        switch (SMMessage.from(message.what)) {
        case SM_MESSAGE_B2D_SYNC_ECU_HW_REQUEST:
            Event ev = getStateMachine().configureECUHW();
            getFacade().getSmmAdapter().sendEventToSmm(ev);
            return HANDLED;
        case SM_MESSAGE_B2D_HW_SYNC_INV_DONE:
            logState("Initiate DM session forcibly");
            getStateMachine().initDmSessionForcibly();
            getStateMachine().transitionTo(IdleState.class);
            return HANDLED;
        // Unexpected messages for this state
        case SM_MESSAGE_B2D_ECU_READY_TO_SYNC:
            getStateMachine().transitionToPersistable(ResettingStateMachine.class);
            return HANDLED;
        case SM_MESSAGE_B2D_DM_STARTED_UI:
            ResettingStateMachine.setNextState(DMStartedState.class);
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
