/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.google.sm;

import android.annotation.NonNull;
import android.os.Message;

import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.common.UpdateStatus;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.PackageInfoHelper;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.EEcuType;
import com.mitsubishielectric.ahu.appservice.ota.google.status.UPDATE_STATUS;

class InstallationSXMState extends AbstractState {
        public InstallationSXMState(@NonNull USBAbstractSM stateMachine, @NonNull OuterFacade outerFacade) {
            super(stateMachine, outerFacade);
        }

        @Override
        public void enter() {
            super.enter();
            getFacade().getUpdateStatusSetter().setStatus(UPDATE_STATUS.UPDATE_ONGOING);
            getFacade().getSiriusXMUpdater().startUpdate(null);
        }

        @Override
        public void exit() {
            super.exit();
        }

        @Override
        public boolean processMessage(Message message) {
            super.processMessage(message);
            switch (SMMessage.from(message.what)) {
            case SM_MESSAGE_ECU_UPDATE_SXM_PROGRESS:
                getFacade().getHMINotifier().progressMessageToHMI(message.arg2, EEcuType.SXM.ordinal(), 0);
                return HANDLED;
            case SM_MESSAGE_ECU_UPDATE_SXM_ERROR:
                getFacade().getUpdateStatusSetter().setStatus(UPDATE_STATUS.UPDATE_FAILED_DURING_INSTALL);
                getStateMachine().errorMessageToHMI(message.arg2);
                // Arbiter change status to: 'Finished'
                getFacade().getArbitrationController().installationFinished();
                MelcoPL.setUpdateStatus(UpdateStatus.FAILED);
                getFacade().getLogdogAdapter().doSnapshot("SYS_SWDL_FAILURE");
                getFacade().getVersionStore().clear();
                getStateMachine().transitionTo(UpdateFinishedState.class);
                MelcoPL.deleteTempSWDLArtifacts();
                return HANDLED;
            case SM_MESSAGE_ECU_UPDATE_SXM_COMPLETED:
                getFacade().getConditionChecker().isEthernetEndpointUpdateRequired();
                return HANDLED;
            case SM_MESSAGE_ETHERNET_ENDPOINT_UPDATE_REQUIRED:
                getStateMachine().transitionTo(InstallationEthernetEndpointState.class);
                return HANDLED;
            case SM_MESSAGE_ETHERNET_ENDPOINT_UPDATE_NOT_REQUIRED:
                getFacade().getConditionChecker().isVCPUunpacked();
                return HANDLED;
            case SM_MESSAGE_VCPU_IS_UNPACKED:
                getStateMachine().mIsRevertBootOnError = true;
                getStateMachine().transitionTo(InstallationVCPUState.class);
                return HANDLED;
            case SM_MESSAGE_VCPU_IS_NOT_UNPACKED:
                final int MCPU_UPDATE_REBOOT_TIMEOUT_MSEC = 10000;
                getStateMachine().progressMessageToHMI(100, EEcuType.SXM.ordinal());
                getFacade().getWhatsNew().write(getFacade().getPackageInfoHelper().getPackageInfo().whatsNewInformation);
                getFacade().getPackageInfoHelper().updatePackageVersion();
                getFacade().getPackageInfoHelper().printDataVersion(PackageInfoHelper.PRINT_DATA_AFTER_UPDATE);
                getStateMachine().completionRebootRequest(MCPU_UPDATE_REBOOT_TIMEOUT_MSEC, UpdateStatus.FAILED);
                getStateMachine().transitionTo(UpdateFinishedState.class);
                return HANDLED;
            default:
                return NOT_HANDLED;
        }
    }
}
