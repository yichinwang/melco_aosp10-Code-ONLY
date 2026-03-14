/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.google.sm;

import android.annotation.NonNull;
import android.os.Message;

import com.mitsubishielectric.ahu.appservice.ota.google.status.UPDATE_STATUS;

class WhatsNewState extends AbstractState {

    public WhatsNewState(@NonNull USBAbstractSM stateMachine, @NonNull OuterFacade outerFacade) {
        super(stateMachine, outerFacade);
    }

    @Override
    public void enter() {
        super.enter();
        getFacade().getUpdateStatusSetter().setStatus(UPDATE_STATUS.UPDATE_FINISHED);
        getStateMachine().showWhatsNew(getFacade().getWhatsNew().read());
    }

    @Override
    public boolean processMessage(Message message) {
        super.processMessage(message);
        switch (SMMessage.from(message.what)) {
        case SM_MESSAGE_HMI_EVENT_UPDATE_COMPLETE_RESPONSE:
            getStateMachine().transitionTo(IdleState.class);
            return HANDLED;
        default:
            return NOT_HANDLED;
        }
    }
}
