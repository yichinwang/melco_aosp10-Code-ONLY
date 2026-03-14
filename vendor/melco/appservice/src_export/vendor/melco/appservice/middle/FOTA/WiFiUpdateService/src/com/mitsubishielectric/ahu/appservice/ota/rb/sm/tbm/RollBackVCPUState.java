/*
 *  COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 *  ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.sm.tbm;

import android.os.Message;
import androidx.annotation.NonNull;

import com.android.internal.content.NativeLibraryHelper;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EFotaUpdateState;
import com.mitsubishielectric.ahu.appservice.ota.common.Error;
import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.common.UpdateStatus;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.vcpu.VCPUUpdater;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.AbstractState;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.FOTAStateMachine;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.OuterFacade;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.SMMessage;
import com.redbend.app.Event;

public class RollBackVCPUState extends AbstractState {

    public RollBackVCPUState(@NonNull FOTAStateMachine stateMachine, @NonNull OuterFacade outerFacade) {
        super(stateMachine, outerFacade);
    }

    @Override
    public void enter() {
        super.enter();
        getStateMachine().sendSMMessageDelayed(SMMessage.SM_MESSAGE_VCPU_ROLLBACK_STATE_STUCKED,
                FOTAStateMachine.ROLLBACK_STATE_STUCK_TIMEOUT_MSEC);
    }

    @Override
    public void exit() {
        super.exit();
        getStateMachine().removeSMMessages(SMMessage.SM_MESSAGE_VCPU_ROLLBACK_STATE_STUCKED);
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
        case SM_MESSAGE_ROLL_BACK_START:
            getStateMachine().fakeRollbackProgressToHmiWithResult(SMMessage.SM_MESSAGE_ROLL_BACK_FAILED);
            getStateMachine().sendUpdateResultToSMM(FOTAStateMachine.DMA_VAR_SCOMO_INSTALL_COMP_RESULT_FAIL);
            MelcoPL.setUpdateStatus(UpdateStatus.FAILED);
            getFacade().getLogdogAdapter().doSnapshot("SYS_SWDL_FAILURE");
            getFacade().getInstallRetryCounter().resetCount();
            getFacade().getPowerLossResumeCounter().resetCount();
            getFacade().getUpdateArbiter().unlockFOTAUpdate();
            getFacade().getPackageInfoHelper().resetPackageInfo();
            getFacade().getUpdateStateManager().reset();
            getFacade().getWiFiClientManager().switchWifiToHostMode();
            // Need to count VCPU update failures
            getFacade().getBrickCounter().addBrick();
            return HANDLED;
        case SM_MESSAGE_ROLL_BACK_COMPLETED:
            // V-CPU rollback currently is not possible
            // Remove update files after successful rollback, otherwise V-CPU recovery will remove
            // update files
            MelcoPL.deleteTempFOTAArtifacts(UpdateStatus.FAILED);
            return HANDLED;
        case SM_MESSAGE_ROLL_BACK_FAILED:
            getStateMachine().errorMessageToHMI(String.valueOf(getFacade().getFOTAErrorStore().get()), Error.ERROR_UPDATE_BRICKED_VCPU);
            getStateMachine().selfReboot(VCPUUpdater.VCPU_UPDATE_FAIL_REBOOT_TIMEOUT_MSEC);
            return HANDLED;
        case SM_MESSAGE_ISM_RESUMED:
            // Notify SMM about HU boot up
            getFacade().getSmmAdapter().sendEventToSmm("D2B_CLIENT_STARTED");
            return HANDLED;
        case SM_MESSAGE_ISM_CONNECTED: // TODO: Fixme
            final int code = getFacade().getFOTAErrorStore().get();
            if (getFacade().getFOTAErrorStore().isErrorStored()) {
                // Don't show HMI here, because UsbUpdateService enters in PBL mode after reboot,
                // and show Bricked popup
                getFacade().getFOTAErrorStore().clear();
            }
            getStateMachine().transitionToPersistable(IdleState.class);
            return HANDLED;
        case SM_MESSAGE_B2D_ECU_GET_ATTR_REQUEST:
            Event event = getStateMachine().configureECUEvent(message.arg1);
            getFacade().getSmmAdapter().sendEventToSmm(event);
            return HANDLED;
        case SM_MESSAGE_VCPU_ROLLBACK_STATE_STUCKED:
            getStateMachine().sendUpdateResultToSMM(FOTAStateMachine.DMA_VAR_SCOMO_INSTALL_COMP_RESULT_FAIL);
            getStateMachine().transitionToPersistable(ResettingStateMachine.class);
            return HANDLED;
        default:
            return NOT_HANDLED;
        }
    }
}
