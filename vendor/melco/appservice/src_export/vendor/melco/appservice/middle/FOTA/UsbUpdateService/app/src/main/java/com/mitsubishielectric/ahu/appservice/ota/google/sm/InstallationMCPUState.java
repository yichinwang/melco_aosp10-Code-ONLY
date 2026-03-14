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

class InstallationMCPUState extends AbstractState {

    public InstallationMCPUState(@NonNull USBAbstractSM stateMachine, @NonNull OuterFacade outerFacade) {
        super(stateMachine, outerFacade);
    }

    @Override
    public void enter() {
        super.enter();
        getFacade().getUpdateStatusSetter().setStatus(UPDATE_STATUS.UPDATE_ONGOING);
        getFacade().getPackageInfoHelper().updateSWVersions(EEcuType.MCPU);
        MelcoPL.setUpdateStatus(UpdateStatus.RUNNING);
        getFacade().getInitializer().initISMAdapter();
        getFacade().getBootControl().setActiveBootSlot(getFacade().getBootControl().getCurrentSlot());
        getFacade().getMCPUUpdater().startUpdate(null);
    }

    @Override
    public boolean processMessage(Message message) {
        super.processMessage(message);
        switch (SMMessage.from(message.what)) {
        case SM_MESSAGE_ECU_UPDATE_MCPU_PROGRESS:
            getFacade().getHMINotifier().progressMessageToHMI(message.arg2, EEcuType.MCPU.ordinal(), 0);
            return HANDLED;
        case SM_MESSAGE_ECU_UPDATE_MCPU_ERROR:
            getFacade().getUpdateStatusSetter().setStatus(UPDATE_STATUS.UPDATE_FAILED_DURING_INSTALL);
            getStateMachine().errorMessageToHMI(message.arg2);
            // Arbiter change status to: 'Finished'
            getFacade().getArbitrationController().installationFinished();
            MelcoPL.setUpdateStatus(UpdateStatus.FAILED);
            getFacade().getLogdogAdapter().doSnapshot("SYS_SWDL_FAILURE");
            getFacade().getVersionStore().clear();
            getStateMachine().transitionTo(UpdateFinishedState.class);
            return HANDLED;
        case SM_MESSAGE_ECU_UPDATE_MCPU_COMPLETED:
            getFacade().getPrevMCPUUpdateResolver().setPrevMCPUUpdatedByUSB();
            getFacade().getConditionChecker().isSXMUpdateRequired();
            return HANDLED;
        case SM_MESSAGE_SXM_UPDATE_REQUIRED:
            getStateMachine().transitionTo(InstallationSXMState.class);
            return HANDLED;
        case SM_MESSAGE_SXM_UPDATE_NOT_REQUIRED:
            getFacade().getConditionChecker().isEthernetEndpointUpdateRequired();
            return HANDLED;
        case SM_MESSAGE_ETHERNET_ENDPOINT_UPDATE_REQUIRED:
            getStateMachine().transitionTo(InstallationEthernetEndpointState.class);
            return HANDLED;
        case SM_MESSAGE_ETHERNET_ENDPOINT_UPDATE_NOT_REQUIRED:
            getFacade().getConditionChecker().isVCPUunpacked();
            return HANDLED;
        case SM_MESSAGE_MCPU_UPDATE_AB_SYNC_FINISHED:
            return HANDLED;
        case SM_MESSAGE_VCPU_IS_UNPACKED:
            getStateMachine().mIsRevertBootOnError = true;
            getStateMachine().transitionTo(InstallationVCPUState.class);
            return HANDLED;
        case SM_MESSAGE_VCPU_IS_NOT_UNPACKED:
            final int MCPU_UPDATE_REBOOT_TIMEOUT_MSEC = 10000;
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
