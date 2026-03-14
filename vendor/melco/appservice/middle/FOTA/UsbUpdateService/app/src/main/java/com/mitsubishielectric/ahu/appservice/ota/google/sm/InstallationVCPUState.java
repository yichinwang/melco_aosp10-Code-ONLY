/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.google.sm;

import android.annotation.NonNull;
import android.os.Message;

import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.common.UpdateStatus;
import com.mitsubishielectric.ahu.appservice.ota.common.bootcontrol.BootControl;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.PackageInfoHelper;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.EEcuType;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.vcpu.VCPUUpdater;
import com.mitsubishielectric.ahu.appservice.ota.google.status.UPDATE_STATUS;
import com.mitsubishielectric.ahu.appservice.ota.google.usb.UpdateSettings;

class InstallationVCPUState extends AbstractState {

    public InstallationVCPUState(@NonNull USBAbstractSM stateMachine, @NonNull OuterFacade outerFacade) {
        super(stateMachine, outerFacade);
    }

    @Override
    public void enter() {
        super.enter();
        getFacade().getUpdateStatusSetter().setStatus(UPDATE_STATUS.UPDATE_ONGOING);
        getStateMachine().progressMessageToHMI(0, EEcuType.VCPU.ordinal());
        getFacade().getVCPUUpdater().startUpdate(
                getFacade().getPackageInfoHelper().getPackageInfo().getVcpuSoftware_PN_VCPU(),
                UpdateSettings.getUseLDT());
    }

    @Override
    public boolean processMessage(Message message) {
        super.processMessage(message);
        switch (SMMessage.from(message.what)) {
        case SM_MESSAGE_ECU_UPDATE_VCPU_PROGRESS:
            getStateMachine().progressMessageToHMI(message.arg2, EEcuType.VCPU.ordinal());
            return HANDLED;
        case SM_MESSAGE_ECU_UPDATE_VCPU_ERROR:
            getFacade().getUpdateStatusSetter().setStatus(UPDATE_STATUS.UPDATE_FAILED_DURING_INSTALL);
            // When DlVC_UC1 is written completely, V-CPU load the new software after next start up,
            // So M-CPU should change the active slot(new software).[Feature Implementation System
            // Design, rev. G, section 4.1. Overview(SWDL)].
            // The Google updater, on successful update changes slots, here we bring them back.
            if (getStateMachine().mIsRevertBootOnError) {
                getFacade().getBootControl().setActiveBootSlot(getFacade().getBootControl().getCurrentSlot());
            }

            getStateMachine().errorMessageToHMI(message.arg2);
            // Arbiter change status to: 'Finished'
            getFacade().getArbitrationController().installationFinished();
            // Need to count VCPU update failures
            getFacade().getBrickCounter().addBrick();
            MelcoPL.setUpdateStatus(UpdateStatus.FAILED);
            getFacade().getLogdogAdapter().doSnapshot("SYS_SWDL_FAILURE");
            getFacade().getVersionStore().clear();
            MelcoPL.deleteTempSWDLArtifacts();
            getStateMachine().transitionTo(UpdateFinishedState.class);
            return HANDLED;
        case SM_MESSAGE_ECU_UPDATE_VCPU_COMPLETED:
            switch(message.arg2) {
            case VCPUUpdater.UPDATE_COMPLETE_PHASE_1:
                getStateMachine().mIsRevertBootOnError = false;
                return HANDLED;
            case VCPUUpdater.UPDATE_COMPLETE_PHASE_FINAL:
                getFacade().getPackageInfoHelper().updateSWVersions(EEcuType.VCPU);
                getStateMachine().progressMessageToHMI(100, EEcuType.VCPU.ordinal());
                getFacade().getPackageInfoHelper().updatePackageVersion();
                // Reset to Initial value of BrickCounter
                getFacade().getBrickCounter().resetCount();
                getFacade().getUpdateSyncRetryCounter().resetCount();
                getStateMachine().printAfterUpdateInfo();
                getFacade().getWhatsNew().write(getFacade().getPackageInfoHelper().getPackageInfo().whatsNewInformation);
                MelcoPL.setUpdateStatus(UpdateStatus.SUCCESSFUL);
                if (UpdateSettings.getAutoLogAfterUpdateSuccess()) {
                    getFacade().getLogdogAdapter().doSnapshot("SYS_SWDL_SUCCESS");
                }
                getStateMachine().completionRebootRequest(VCPUUpdater.VCPU_UPDATE_REBOOT_TIMEOUT_MSEC, UpdateStatus.SUCCESSFUL);
                getStateMachine().transitionTo(UpdateFinishedState.class);
                return HANDLED;
            case VCPUUpdater.UPDATE_COMPLETE_PHASE_2:
            case VCPUUpdater.UPDATE_COMPLETE_PHASE_3:
            default:
                return NOT_HANDLED;
            }
        default:
            return NOT_HANDLED;
        }
    }
}
