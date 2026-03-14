/*
 *  COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 *  ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.sm.tbm;

import android.os.Message;

import androidx.annotation.NonNull;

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

public class RollBackEthernetEndpointState extends AbstractState {

    public RollBackEthernetEndpointState(@NonNull FOTAStateMachine stateMachine, @NonNull OuterFacade outerFacade) {
        super(stateMachine, outerFacade);
    }

    @Override
    public void enter() {
        super.enter();
        getStateMachine().sendSMMessageDelayed(SMMessage.SM_MESSAGE_ENDPOINT_ROLLBACK_STATE_STUCKED,
                FOTAStateMachine.ROLLBACK_STATE_STUCK_TIMEOUT_MSEC);
    }

    @Override
    public void exit() {
        super.exit();
        getStateMachine().removeSMMessages(SMMessage.SM_MESSAGE_ENDPOINT_ROLLBACK_STATE_STUCKED);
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
            getStateMachine().fakeRollbackProgressToHmiWithResult(null);
            getStateMachine().sendUpdateResultToSMM(FOTAStateMachine.DMA_VAR_SCOMO_INSTALL_COMP_RESULT_FAIL);
            MelcoPL.setUpdateStatus(UpdateStatus.FAILED);
            getFacade().getLogdogAdapter().doSnapshot("SYS_SWDL_FAILURE");
            getFacade().getInstallRetryCounter().resetCount();
            getFacade().getPowerLossResumeCounter().resetCount();
            getFacade().getUpdateArbiter().unlockFOTAUpdate();
            getFacade().getPackageInfoHelper().resetPackageInfo();
            getFacade().getUpdateStateManager().reset();
            getFacade().getWiFiClientManager().switchWifiToHostMode();
            MelcoPL.deleteTempFOTAArtifacts(UpdateStatus.FAILED);
            // Finally do rollback of EthernetEndpoint
            getFacade().getEthernetEndpointUpdater().rollbackUpdate();
            return HANDLED;
        case SM_MESSAGE_ROLL_BACK_COMPLETED:
            // Cancel fake progress notifications
            getStateMachine().getHandler().removeCallbacksAndMessages(SMMessage.SM_MESSAGE_ROLL_BACK_PROGRESS);
            getStateMachine().selfReboot(VCPUUpdater.VCPU_UPDATE_REBOOT_TIMEOUT_MSEC);
            return HANDLED;
        case SM_MESSAGE_ROLL_BACK_FAILED:
            // Cancel fake progress notifications
            getStateMachine().getHandler().removeCallbacksAndMessages(SMMessage.SM_MESSAGE_ROLL_BACK_PROGRESS);
            getStateMachine().errorMessageToHMI(String.valueOf(getFacade().getFOTAErrorStore().get()), Error.ERROR_UPDATE_BRICKED_VCPU);
            getStateMachine().selfReboot(VCPUUpdater.VCPU_UPDATE_FAIL_REBOOT_TIMEOUT_MSEC);
            return HANDLED;
        case SM_MESSAGE_ISM_CONNECTED:
            getStateMachine().errorMessageToHMI(String.valueOf(getFacade().getFOTAErrorStore().get()), Error.ERROR_UPDATE_VCPU_IN_PBL_MODE);
            getStateMachine().transitionToPersistable(IdleState.class);
            return HANDLED;
        case SM_MESSAGE_B2D_ECU_GET_ATTR_REQUEST:
            Event event = getStateMachine().configureECUEvent(message.arg1);
            getFacade().getSmmAdapter().sendEventToSmm(event);
            return HANDLED;
            case SM_MESSAGE_ENDPOINT_ROLLBACK_STATE_STUCKED:
            getStateMachine().sendUpdateResultToSMM(FOTAStateMachine.DMA_VAR_SCOMO_INSTALL_COMP_RESULT_FAIL);
            getStateMachine().transitionToPersistable(ResettingStateMachine.class);
            return HANDLED;
        case SM_MESSAGE_ISM_RESUMED:
            // Notify SMM about HU boot up
            getFacade().getSmmAdapter().sendEventToSmm("D2B_CLIENT_STARTED");
            return HANDLED;
        default:
            return NOT_HANDLED;
        }
    }
}
