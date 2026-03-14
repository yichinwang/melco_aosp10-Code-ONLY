/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.google.sm;

import android.annotation.NonNull;
import android.os.Message;

class UpdateFinishedState extends AbstractState {

    public UpdateFinishedState(@NonNull USBAbstractSM stateMachine, @NonNull OuterFacade outerFacade) {
        super(stateMachine, outerFacade);
    }

    @Override
    public boolean processMessage(Message message) {
        super.processMessage(message);
        switch (SMMessage.from(message.what)) {
        case SM_MESSAGE_REAR_CAMERA_NOT_DISPLAYED:
            getFacade().getRearCameraStateTracker().unsubscribeRearCameraDisplayState();
            getStateMachine().selfReboot(message.arg1);
            return HANDLED;
        default:
            return NOT_HANDLED;
        }
    }
}
