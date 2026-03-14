/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.google.sm;

import android.annotation.NonNull;
import android.os.Message;

import com.mitsubishielectric.ahu.appservice.ota.common.Error;
import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.mcpu.UAHelper;
import com.mitsubishielectric.ahu.appservice.ota.google.OtaUsbUpdateLog;
import com.mitsubishielectric.ahu.appservice.ota.google.UsbOtaLog;
import com.mitsubishielectric.ahu.appservice.ota.google.status.UPDATE_STATUS;
import com.mitsubishielectric.ahu.appservice.ota.google.usb.UpdateSettings;

class UpdateFileCopyState extends AbstractState {

    public UpdateFileCopyState(@NonNull USBAbstractSM stateMachine, @NonNull OuterFacade outerFacade) {
        super(stateMachine, outerFacade);
    }

    @Override
    public void enter() {
        super.enter();
        logState("Notify WiFi service about USB update started");
        getFacade().getUpdateStatusSetter().setStatus(UPDATE_STATUS.UPDATE_ONGOING);
        getFacade().getArbitrationController().startUsbSystemUpdate();
        getFacade().getHMINotifier().startUpdateProgress();
        copyUpdateFile();
    }

    @Override
    public void exit() {
        super.exit();
        getFacade().getUsbCopyServiceAdapter().disconnect();
    }

    @Override
    public boolean processMessage(Message message) {
        super.processMessage(message);
        switch (SMMessage.from(message.what)) {
        case SM_MESSAGE_AUTO_UPDATE_ENABLED_PROGRESS_DELAYED:
            getFacade().getHMINotifier().startUpdateProgress();
            return HANDLED;
        case SM_MESSAGE_USB_SERVICE_ON_MEDIA_MOUNTED:
            if (getFacade().getArbitrationController().isOtaSystemUpdateInProgress()) {
                logState("OTA update in progress, skip USB update package");
                MelcoPL.deleteTempSWDLArtifacts();
                getStateMachine().transitionTo(IdleState.class);
            } else {
                logState("Notify WiFi service about USB update started");
                getFacade().getArbitrationController().startUsbSystemUpdate();
                // If USB media was unmounted during copying of update file
                // installation process should start automatically for nex media mounted
                UpdateSettings.setupUSBMountPath(message.obj.toString());
                getStateMachine().setPathToUSBUpdateFile(UpdateSettings.getFullPathToUSBUpdateFile());
                getFacade().getHMINotifier().startUpdateProgress();
                copyUpdateFile();
            }
            return HANDLED;
        case SM_MESSAGE_USB_SERVICE_ON_MEDIA_UNMOUNTED:
            logState("Notify WiFi service about USB update finished");
            getFacade().getUpdateStatusSetter().setStatus(UPDATE_STATUS.UPDATE_FAILED_DURING_INSTALL);
            getFacade().getArbitrationController().finishUsbSystemUpdate();
            // USB detached when PU0298 screen is shown (during package copying)
            getStateMachine().errorMessageToHMI(Error.ERROR_USB_DETACHED);
            getStateMachine().setPathToUSBUpdateFile(null);
            return HANDLED;
        case SM_MESSAGE_OTA_UPDATE_STARTED:
        case SM_MESSAGE_HMI_EVENT_USB_INSTALLATION_CANCELED:
            getStateMachine().setPathToUSBUpdateFile(null);
            MelcoPL.deleteTempSWDLArtifacts();
            getStateMachine().transitionTo(IdleState.class);
            return HANDLED;
        case SM_MESSAGE_UPDATE_FILE_COPY_SUCCESS:
            if (getStateMachine().getPathToUSBUpdateFile() == null) {
                logState("Path to an update package == null," +
                        "probably SM_MESSAGE_USB_SERVICE_ON_MEDIA_UNMOUNTED received before");
            } else {
                getStateMachine().transitionTo(UnpackingState.class);
            }
            return HANDLED;
        case SM_MESSAGE_UPDATE_FILE_COPY_FAILED:
            getFacade().getConditionChecker().isMediaMounted();
            return HANDLED;
        case SM_MESSAGE_USB_MEDIA_IS_MOUNTED:
            logState("Notify WiFi service about USB update finished");
            getFacade().getUpdateStatusSetter().setStatus(UPDATE_STATUS.UPDATE_FAILED_DURING_INSTALL);
            getFacade().getArbitrationController().finishUsbSystemUpdate();
            getStateMachine().errorMessageToHMI(Error.ERROR_USB_COPY);
            getStateMachine().transitionTo(IdleState.class);
            return HANDLED;
        default:
            return NOT_HANDLED;
        }
    }

    private void copyUpdateFile() {
        String dst = UAHelper.getPathToTemporaryDwlFile();
        UsbOtaLog.d(OtaUsbUpdateLog.LogID.UpdateFileCopyingStarted, getStateMachine().getPathToUSBUpdateFile() + " -> " + dst);

        if (getFacade().getUsbCopyServiceAdapter().copy(getStateMachine().getPathToUSBUpdateFile(), dst) == Error.ERROR_OK) {
            UsbOtaLog.d(OtaUsbUpdateLog.LogID.UpdateFileCopyingFinished, dst);
            getStateMachine().sendSMMessage(SMMessage.SM_MESSAGE_UPDATE_FILE_COPY_SUCCESS);
        } else {
            getStateMachine().sendSMMessage(SMMessage.SM_MESSAGE_UPDATE_FILE_COPY_FAILED);
        }
    }
}
