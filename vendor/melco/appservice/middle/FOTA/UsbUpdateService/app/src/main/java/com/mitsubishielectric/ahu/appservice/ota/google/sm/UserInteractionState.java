/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.google.sm;

import android.annotation.NonNull;
import android.content.Intent;
import android.os.Message;

import com.mitsubishielectric.ahu.appservice.ota.common.Const;
import com.mitsubishielectric.ahu.appservice.ota.common.Error;
import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.google.status.UPDATE_STATUS;

class UserInteractionState extends AbstractState {

    public UserInteractionState(@NonNull USBAbstractSM stateMachine, @NonNull OuterFacade outerFacade) {
        super(stateMachine, outerFacade);
    }

    @Override
    public void enter() {
        super.enter();
        getFacade().getConditionChecker().isAutoUpdateEnabled();
    }

    @Override
    public boolean processMessage(Message message) {
        super.processMessage(message);
        switch (SMMessage.from(message.what)) {
        case SM_MESSAGE_AUTO_UPDATE_IS_NOT_ENABLED:
            getFacade().getHMINotifier().updateRequestToHMI();
            return HANDLED;
        case SM_MESSAGE_HMI_EVENT_USB_INSTALLATION_CANCELED:
            getStateMachine().setPathToUSBUpdateFile(null);
            MelcoPL.deleteTempSWDLArtifacts();
            getStateMachine().transitionTo(IdleState.class);
            return HANDLED;
        case SM_MESSAGE_USB_SERVICE_ON_MEDIA_UNMOUNTED:
            getFacade().getHMINotifier().sendEventToHMI(new Intent().setAction(Const.ACTION_OTA_UPDATE_HAS_INTERRUPTED));
            getStateMachine().setPathToUSBUpdateFile(null);
            getStateMachine().transitionTo(IdleState.class);
            return HANDLED;
        case SM_MESSAGE_AUTO_UPDATE_IS_ENABLED:
            getFacade().getUpdateStatusSetter().setStatus(UPDATE_STATUS.UPDATE_ONGOING);
            getFacade().getConditionChecker().isEnoughFreeSpace(getStateMachine().getPathToUSBUpdateFile());
            // hack: show update progress second time to display busy indicator in case of auto update
            getStateMachine().sendSMMessageDelayed(SMMessage.SM_MESSAGE_AUTO_UPDATE_ENABLED_PROGRESS_DELAYED,1000);
            return HANDLED;
        case SM_MESSAGE_HMI_EVENT_USB_INSTALLATION_ACCEPTED:
            getFacade().getUpdateStatusSetter().setStatus(UPDATE_STATUS.UPDATE_ONGOING);
            getFacade().getConditionChecker().isEnoughFreeSpace(getStateMachine().getPathToUSBUpdateFile());
            return HANDLED;
        case SM_MESSAGE_ENOUGH_FREE_SPACE_AVAILABLE:
            getFacade().getUsbCopyServiceAdapter().connect();
            return HANDLED;
        case SM_MESSAGE_NOT_ENOUGH_FREE_SPACE_AVAILABLE:
            getFacade().getUpdateStatusSetter().setStatus(UPDATE_STATUS.UPDATE_FAILED_DURING_INSTALL);
            getStateMachine().errorMessageToHMI(Error.ERROR_USB_SPACE_TOO_LOW);
            getStateMachine().transitionTo(IdleState.class);
            return HANDLED;
        case SM_MESSAGE_USB_COPY_SERVICE_CONNECTED:
            if (getStateMachine().hasSMMessages(SMMessage.SM_MESSAGE_TIMEOUT_FOR_AB_SYNC_START_PASSED)) {
                getStateMachine().removeSMMessage(SMMessage.SM_MESSAGE_TIMEOUT_FOR_AB_SYNC_START_PASSED);
                logState("USB update started, cancel A/B sync");
            }
            getStateMachine().transitionTo(UpdateFileCopyState.class);
            return HANDLED;
        default:
            return NOT_HANDLED;
        }
    }
}
