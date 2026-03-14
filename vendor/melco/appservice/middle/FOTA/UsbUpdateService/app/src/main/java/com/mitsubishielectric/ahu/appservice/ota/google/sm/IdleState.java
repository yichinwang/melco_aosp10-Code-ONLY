/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.google.sm;

import android.annotation.NonNull;
import android.os.Message;

import com.mitsubishielectric.ahu.appservice.ota.google.usb.UpdateSettings;

class IdleState extends AbstractState {
    public IdleState(@NonNull USBAbstractSM stateMachine, @NonNull OuterFacade outerFacade) {
        super(stateMachine, outerFacade);
    }

    @Override
    public boolean processMessage(Message message) {
        super.processMessage(message);
        switch (SMMessage.from(message.what)) {
        case SM_MESSAGE_USB_SERVICE_ON_MEDIA_MOUNTED:
            if (getFacade().getArbitrationController().isOtaSystemUpdateInProgress()) {
                logState("OTA update in progress, skip USB update package");
            } else {
                UpdateSettings.setupUSBMountPath(message.obj.toString());
                getStateMachine().setPathToUSBUpdateFile(UpdateSettings.getFullPathToUSBUpdateFile());
                getFacade().getConditionChecker().preconditionCheck();
            }
            return HANDLED;
        case SM_MESSAGE_USB_SERVICE_ON_MEDIA_UNMOUNTED:
            getStateMachine().setPathToUSBUpdateFile(null);
            return HANDLED;
        case SM_MESSAGE_PRECONDITION_CHECK_UPDATE_ALLOWED:
            getStateMachine().transitionTo(UserInteractionState.class);
            return HANDLED;
        default:
            return NOT_HANDLED;
        }
    }
}
