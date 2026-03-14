/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.google.sm;

import android.os.Message;
import android.support.annotation.NonNull;

import com.mitsubishielectric.ahu.appservice.ota.common.Error;
import com.mitsubishielectric.ahu.appservice.ota.google.status.UPDATE_STATUS;
import com.mitsubishielectric.ahu.appservice.ota.google.usb.UpdateSettings;


public class ConsistencyCheckFailedState extends AbstractState {

    public ConsistencyCheckFailedState(@NonNull USBAbstractSM stateMachine, @NonNull OuterFacade outerFacade) {
        super(stateMachine, outerFacade);
    }

    @Override
    public void enter() {
        super.enter();
        getFacade().getUpdateStatusSetter().setStatus(UPDATE_STATUS.UPDATE_FAILED_CONSISTENCY_CHECK_FAILED);
        getStateMachine().errorMessageToHMI(String.valueOf(Error.ERROR_SW_CONSISTENCY_CHECK), Error.ERROR_UPDATE_VCPU_IN_PBL_MODE);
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
