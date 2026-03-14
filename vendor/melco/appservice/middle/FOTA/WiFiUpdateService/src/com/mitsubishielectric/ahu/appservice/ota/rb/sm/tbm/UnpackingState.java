/*
 *  COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 *  ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.sm.tbm;

import android.os.Message;
import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EFotaUpdateState;
import com.mitsubishielectric.ahu.appservice.ota.common.Error;
import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.common.hmi.IHMINotifier;
import com.mitsubishielectric.ahu.appservice.ota.common.hmi.RegularUpdateHMINotifier;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.PackageVersionInfo;
import com.mitsubishielectric.ahu.appservice.ota.common.util.LogToFilesystem;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.AbstractState;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.FOTAStateMachine;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.OuterFacade;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.SMMessage;

import static com.mitsubishielectric.ahu.appservice.ota.common.Error.ERROR_CAN_ARCH_MISMATCH;
import static com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL.SW_PN_EXTENTION;
import static com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL.SW_PN_PREFIX_REGEX;
import static com.mitsubishielectric.ahu.appservice.ota.rb.persist.PowerLossResumeCounter.POWER_LOSS_RESUME_MAX_VALUE;

public class UnpackingState extends AbstractState {

    public UnpackingState(@NonNull FOTAStateMachine stateMachine, @NonNull OuterFacade outerFacade) {
        super(stateMachine, outerFacade);
    }

    @Override
    public void enter() {
        super.enter();
        LogToFilesystem.init();
        getFacade().getBootControl().printBootControlInfo();
        logState("VCPU version: " + getFacade().getVcpuInFoManager().getVcpuVersion().getDisplayableString());
        getStateMachine().setInstallationTime(getFacade().getUpdateStateManager().getInstallationTime());
        // Reset postpone counter here because installation finally started
        getFacade().getPostponeCounter().resetCount();
        getStateMachine().progressMessageToHMI(0, 0);
        logState("Disable USB update during WiFi installation");
        getFacade().getUpdateArbiter().lockFOTAUpdate();
        getFacade().getArbitrationController().startFotaSystemUpdate();
        getStateMachine().sendSMMessageDelayed(SMMessage.SM_MESSAGE_UNPACK_STATE_STUCKED,
                FOTAStateMachine.UNPACK_STATE_STUCK_TIMEOUT_MSEC);
    }

    @Override
    public void exit() {
        super.exit();
        getStateMachine().removeSMMessages(SMMessage.SM_MESSAGE_UNPACK_STATE_STUCKED);
    }

    @Override
    public boolean processMessage(Message message) {
        if (super.processMessage(message)) {
            return HANDLED;
        }
        switch (SMMessage.from(message.what)) {
        case SM_MESSAGE_HMI_EVENT_USER_INACTIVITY_TIMER_EXPIRED:
        case SM_MESSAGE_SYSTEM_STATE_TRANSITION_BLOCKED:
            getFacade().getIsmAdapter().fotaUpdateStateChanged(EFotaUpdateState.AVAILABLE_USER_OFF);
            return HANDLED;
        case SM_MESSAGE_B2D_ECU_INSTALL_COMP_REQUEST:
           startUnpackingIfAllowed();
            return HANDLED;
        case SM_MESSAGE_UNPACK_STARTED:
            return HANDLED;
        case SM_MESSAGE_UNPACK_ERROR:
            getFacade().getFOTAErrorStore().save(message.arg1);
            rollBackStart();
            return HANDLED;
        case SM_MESSAGE_UNPACK_SUCCESS:
            PackageVersionInfo packageInfo
                = (PackageVersionInfo) message.getData().getSerializable("packageInfo");
            getFacade().getPackageInfoHelper().setPackageInfo(packageInfo);
            getFacade().getPackageInfoHelper().persistPackageInfo(packageInfo);
            getFacade().getVersionStore().saveSWVersion(packageInfo.getMcpuSoftware_PN_MCPU());
            getFacade().getVersionStore().saveSWVersion(packageInfo.getVcpuSoftware_PN_VCPU());
            getFacade().getVersionStore().savePackageVersion(packageInfo.getMcpuPackageVersion());
            // Setup ProgressNormilizer
            IHMINotifier hmiNotifier = getFacade().getHMINotifier();
            if (hmiNotifier instanceof RegularUpdateHMINotifier) {
                ((RegularUpdateHMINotifier) hmiNotifier).setUpProgressNormilizer(getFacade().getPackageInfoHelper());
            }
            if (getFacade().getPackageInfoHelper().isMCPUunpacked()) {
                // Start MCPU update
                getStateMachine().deferCurrentSMMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_START);
                getStateMachine().transitionToPersistable(InstallingMCPUFWState.class);
            } else {
                getFacade().getFOTAErrorStore().save(getFacade().getPackageInfoHelper().getPackageInfo().packageError);
                rollBackStart();
            }
            return HANDLED;
        case SM_MESSAGE_ISM_RESUMED:
            // Notify SMM about HU boot up
            getFacade().getSmmAdapter().sendEventToSmm("D2B_CLIENT_STARTED");
            return HANDLED;
        case SM_MESSAGE_ISM_CONNECTED:
            // Enters here if power loss happened during unpacking process
            // Will wait for the B2D_ECU_INSTALL_COMP_REQUEST until it reached
            // or Non Idle watchdog triggers
            getFacade().getPowerLossResumeCounter().addCount();
            return HANDLED;
        case SM_MESSAGE_UNPACK_STATE_STUCKED:
            getStateMachine().sendUpdateResultToSMM(FOTAStateMachine.DMA_VAR_SCOMO_INSTALL_COMP_RESULT_FAIL);
            getStateMachine().transitionToPersistable(ResettingStateMachine.class);
            return HANDLED;
        case SM_MESSAGE_B2D_SCOMO_INSTALL_DONE:
            // End of Unpacking due to RB error
            getFacade().getFOTAErrorStore().save(Error.ERROR_GENERAL);
            logState(message.obj.toString());
            rollBackStart();
            return HANDLED;
        default:
            return NOT_HANDLED;
        }
    }

    private void rollBackStart() {
        getStateMachine().deferCurrentSMMessage(SMMessage.SM_MESSAGE_ROLL_BACK_START);
        getStateMachine().transitionToPersistable(RollBackUnpackState.class);
    }

    private void startUnpackingIfAllowed() {
        String regExpr = SW_PN_PREFIX_REGEX + "_" + MelcoPL.getCANArchitecture() + "_.*." + SW_PN_EXTENTION;
        String packageName = getFacade().getUpdateStateManager().getUpdatePackageName();
        logState("Package name: " + packageName);
        if (packageName.matches(regExpr)) {
            logState("Package name matches with: " + regExpr);
            if (getFacade().getPowerLossResumeCounter().getCount() < POWER_LOSS_RESUME_MAX_VALUE) {
                // Start update
                getFacade().getUnpacker().unpack();
            } else {
                getFacade().getFOTAErrorStore().save(Error.ERROR_MULTIPLE_POWER_LOSS);
                rollBackStart();
            }
        } else {
            logState("Package name does not matches with: " + regExpr);
            getFacade().getFOTAErrorStore().save(ERROR_CAN_ARCH_MISMATCH);
            rollBackStart();
        }
    }
}
