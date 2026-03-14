/*
 *  COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 *  ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.sm.tbm;

import android.annotation.NonNull;
import android.os.Message;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EFotaUpdateState;
import com.mitsubishielectric.ahu.appservice.ota.common.Error;
import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.common.UpdateStatus;
import com.mitsubishielectric.ahu.appservice.ota.common.arbitration.ELockFile;
import com.mitsubishielectric.ahu.appservice.ota.common.hmi.IHMINotifier;
import com.mitsubishielectric.ahu.appservice.ota.common.hmi.RegularUpdateHMINotifier;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.PackageInfoHelper;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.PackageVersionInfo;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.EEcuType;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.vcpu.VCPUUpdater;
import com.mitsubishielectric.ahu.appservice.ota.common.util.LogToFilesystem;
import com.mitsubishielectric.ahu.appservice.ota.rb.engmode.EVCPUBus;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.AbstractState;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.FOTAStateMachine;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.OuterFacade;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.SMMessage;

import static com.mitsubishielectric.ahu.appservice.ota.common.persist.InstallRetryCounter.INSTALL_RETRY_INITIAL_VALUE;
import static com.mitsubishielectric.ahu.appservice.ota.common.persist.InstallRetryCounter.INSTALL_RETRY_MAX_VALUE;
import static com.mitsubishielectric.ahu.appservice.ota.rb.persist.PowerLossResumeCounter.POWER_LOSS_RESUME_MAX_VALUE;

public class InstallingVCPUFWState extends AbstractState {

    public InstallingVCPUFWState(@NonNull FOTAStateMachine stateMachine, @NonNull OuterFacade outerFacade) {
        super(stateMachine, outerFacade);
    }

    @Override
    public void enter() {
        super.enter();
        getFacade().getUpdateSyncLock().lockUpdateSync();
        // Reset retry counter before update
        getFacade().getInstallRetryCounter().resetCount();
        // Disable V-CPU recovery, in case of power loss
        ELockFile.VCPU_RECOVERY_LOCK.lock();
        getStateMachine().sendSMMessageDelayed(SMMessage.SM_MESSAGE_VCPU_INSTALLATION_STATE_STUCKED,
                FOTAStateMachine.INSTALL_STATE_STUCK_TIMEOUT_MSEC);
    }

    @Override
    public void exit() {
        super.exit();
        getFacade().getUpdateSyncLock().unlockUpdateSync();
        ELockFile.VCPU_RECOVERY_LOCK.release();
        getStateMachine().removeSMMessages(SMMessage.SM_MESSAGE_VCPU_INSTALLATION_STATE_STUCKED);
    }

    @Override
    public boolean processMessage(Message message) {
        if (super.processMessage(message)) {
            return HANDLED;
        }
        boolean useLDT;
        switch (SMMessage.from(message.what)) {
        case SM_MESSAGE_HMI_EVENT_USER_INACTIVITY_TIMER_EXPIRED:
        case SM_MESSAGE_SYSTEM_STATE_TRANSITION_BLOCKED:
            getFacade().getIsmAdapter().fotaUpdateStateChanged(EFotaUpdateState.AVAILABLE_USER_OFF);
            return HANDLED;
        case SM_MESSAGE_B2D_ECU_INSTALL_COMP_REQUEST:
            LogToFilesystem.init();
            getFacade().getBootControl().printBootControlInfo();
            logState("VCPU version: " + getFacade().getVcpuInFoManager().getVcpuVersion().getDisplayableString());
            // ArbiterService->installationRequest()->AVAILABLE to ISM
            getFacade().getArbitrationController().installationRequest();
            return HANDLED;
        case SM_MESSAGE_OTA_SYSTEM_INSTALLATION_ALLOWED:
        case SM_MESSAGE_OTA_SYSTEM_INSTALLATION_GRANTED:
            if (getFacade().getPowerLossResumeCounter().getCount() < POWER_LOSS_RESUME_MAX_VALUE) {
                getFacade().getPowerLossResumeCounter().addCount();
                PackageVersionInfo packageInfo = getFacade().getPackageInfoHelper().restorePackageVersionInfo();
                getFacade().getPackageInfoHelper().setPackageInfo(packageInfo);
                useLDT = MelcoPL.getVcpuUpdateCommunicationMethod() != EVCPUBus.UART;
                // Setup ProgressNormilizer
                IHMINotifier hmiNotifier = getFacade().getHMINotifier();
                if (hmiNotifier instanceof RegularUpdateHMINotifier) {
                    ((RegularUpdateHMINotifier) hmiNotifier).setUpProgressNormilizer(getFacade().getPackageInfoHelper());
                }
                getFacade().getVCPUUpdater().startUpdate(getFacade().getPackageInfoHelper().getPackageInfo().getVcpuSoftware_PN_VCPU(), useLDT);
            } else {
                if (getFacade().getFOTAErrorStore().get() == Error.ERROR_OK) {
                    // The HU waiting 30s in RollBackVCPUState before reboot, in case if error was
                    // not initialized before "Error code: 0" displayed during this 30s timeout
                    getFacade().getFOTAErrorStore().save(Error.ERROR_MULTIPLE_POWER_LOSS);
                }
                rollBackStart();
            }
            return HANDLED;
        case SM_MESSAGE_ECU_UPDATE_START:
            useLDT = MelcoPL.getVcpuUpdateCommunicationMethod() != EVCPUBus.UART;
            getFacade().getVCPUUpdater().startUpdate(getFacade().getPackageInfoHelper().getPackageInfo().getVcpuSoftware_PN_VCPU(), useLDT);
            return HANDLED;
        case SM_MESSAGE_ECU_UPDATE_PROGRESS:
            if (message.arg1 == EEcuType.VCPU.ordinal()) {
                getStateMachine().progressMessageToHMI(message.arg2, EEcuType.VCPU.ordinal());
            }
            return HANDLED;
        case SM_MESSAGE_ECU_UPDATE_ERROR:
            if (message.arg1 == EEcuType.VCPU.ordinal()) {
                if (getFacade().getInstallRetryCounter().getCount() < INSTALL_RETRY_MAX_VALUE) {
                    // Save Error on first time, to avoid lost error code further
                    if (getFacade().getInstallRetryCounter().getCount() == INSTALL_RETRY_INITIAL_VALUE) {
                        getFacade().getFOTAErrorStore().save(message.arg2);
                    }
                    getFacade().getInstallRetryCounter().addCount();
                    // Start V-CPU update One more time, value of useLDT should be set
                    getFacade().getVCPUUpdater().startUnattendedUpdate(
                            getFacade().getPackageInfoHelper().getPackageInfo().getVcpuSoftware_PN_VCPU());
                } else {
                    rollBackStart();
                }
                return HANDLED;
            } else {
                logStateWarning("Received unexpected ECU type:" + message.arg1);
            }
            return HANDLED;
        case SM_MESSAGE_ECU_UPDATE_COMPLETED:
            if (message.arg1 == EEcuType.VCPU.ordinal()
                && message.arg2 == VCPUUpdater.UPDATE_COMPLETE_PHASE_1) {
                if (!getFacade().getUpdateStateManager().isSlotsSwapped()) {
                    logState("V-CPU update phase 1 completed, swap slots");
                    getFacade().getBootControl().swapSlots();
                    getFacade().getUpdateStateManager().setSlotsSwapped();
                } else {
                    logState("Slots were swapped in previous update install session. " +
                            "Power loss resumeCounter = " + getFacade().getPowerLossResumeCounter().getCount());
                }
            } else if (message.arg1 == EEcuType.VCPU.ordinal()
                && message.arg2 == VCPUUpdater.UPDATE_COMPLETE_PHASE_2) {
            } else if (message.arg1 == EEcuType.VCPU.ordinal()
                && message.arg2 == VCPUUpdater.UPDATE_COMPLETE_PHASE_3) {
            } else if (message.arg1 == EEcuType.VCPU.ordinal()
                && message.arg2 == VCPUUpdater.UPDATE_COMPLETE_PHASE_FINAL) {
                getFacade().getPackageInfoHelper().updateSWVersions(EEcuType.VCPU);
                getStateMachine().progressMessageToHMI(100, EEcuType.VCPU.ordinal());
                getFacade().getPackageInfoHelper().updatePackageVersion();
                // Reset retry counter
                getFacade().getInstallRetryCounter().resetCount();
                getFacade().getPowerLossResumeCounter().resetCount();
                // Reset to Initial value of BrickCounter
                getFacade().getBrickCounter().resetCount();
                getFacade().getUpdateSyncRetryCounter().resetCount();
                getFacade().getPrefsPersister().reset();
                getFacade().getUpdateStateManager().setUpdateSuccessful(true);
                getStateMachine().printAfterUpdateInfo();
                MelcoPL.setUpdateStatus(UpdateStatus.SUCCESSFUL);
                if (MelcoPL.getAutoLogAfterUpdateSuccess()) {
                    getFacade().getLogdogAdapter().doSnapshot("SYS_SWDL_SUCCESS");
                }
                getStateMachine().transitionToPersistable(ConsistencyCheckState.class);
                getStateMachine().completionRebootRequest(VCPUUpdater.VCPU_UPDATE_REBOOT_TIMEOUT_MSEC);
            } else {
                return NOT_HANDLED;
            }
            return HANDLED;
        case SM_MESSAGE_ISM_CONNECTED:
            // Enters here if power loss happened during VCPU update
            // Will wait for the B2D_ECU_INSTALL_COMP_REQUEST until it reached
            // or Non Idle watchdog triggers
            return HANDLED;
        case SM_MESSAGE_VCPU_INSTALLATION_STATE_STUCKED:
            getStateMachine().sendUpdateResultToSMM(FOTAStateMachine.DMA_VAR_SCOMO_INSTALL_COMP_RESULT_FAIL);
            getStateMachine().transitionToPersistable(ResettingStateMachine.class);
            return HANDLED;
        case SM_MESSAGE_ISM_RESUMED:
            // Notify SMM about HU boot up (power loss during VCPU installation happened case)
            getFacade().getSmmAdapter().sendEventToSmm("D2B_CLIENT_STARTED");
            return HANDLED;
        default:
            return NOT_HANDLED;
        }
    }

    private void rollBackStart() {
        boolean isEthernetEndpointUpdatePresent = MelcoPL.isVehicleModelSupportsEndpointUpdate() &&
                getFacade().getPackageInfoHelper().getPackageInfo().isEthernetEndpointUpdatePresent;
        boolean isSlotsSwapped = getFacade().getUpdateStateManager().isSlotsSwapped();

        logState("V-CPU rollBackStart: isSlotsSwapped: " + isSlotsSwapped +
                " isEthernetEndpointUpdatePresent: " + isEthernetEndpointUpdatePresent);

        if (isEthernetEndpointUpdatePresent && !isSlotsSwapped) {
            // Since the slot change has not been completed, the rollback of Ether Endpoint
            // is required.

            // start rollback Ethernet Endpoint
            getStateMachine().deferCurrentSMMessage(SMMessage.SM_MESSAGE_ROLL_BACK_START);
            getStateMachine().transitionToPersistable(RollBackEthernetEndpointState.class);
        } else {
            // start rollback V-CPU
            getStateMachine().deferCurrentSMMessage(SMMessage.SM_MESSAGE_ROLL_BACK_START);
            getStateMachine().transitionToPersistable(RollBackVCPUState.class);
        }
    }
}
