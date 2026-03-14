/*
 *  COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 *  ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.sm.tbm;

import android.os.Message;
import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EOtaLockState;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.AbstractState;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.FOTAStateMachine;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.OuterFacade;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.SMMessage;
import com.redbend.app.Event;

public class UpdateFinishedState extends AbstractState {

    private boolean b2DEcuInstallCompRequestReceived = false;
    private boolean smMessageIsmResumedReceived = false;
    public UpdateFinishedState(@NonNull FOTAStateMachine stateMachine, @NonNull OuterFacade outerFacade) {
        super(stateMachine, outerFacade);
    }

    @Override
    public void enter() {
        super.enter();
        getFacade().getNetworkSelectionManager().selectTBMConnection();
        b2DEcuInstallCompRequestReceived = false;
        smMessageIsmResumedReceived = false;
    }

    @Override
    public boolean processMessage(Message message) {
        if (super.processMessage(message)) {
            return HANDLED;
        }
        switch (SMMessage.from(message.what)) {
        case SM_MESSAGE_ISM_RESUMED:
            // Notify SMM about HU boot up
            getFacade().getSmmAdapter().sendEventToSmm("D2B_CLIENT_STARTED");
            getStateMachine().setIsmOtaLockState(EOtaLockState.OFF);
            smMessageIsmResumedReceived = true;
            processWhatsNewState();
            return HANDLED;
        case SM_MESSAGE_HMI_EVENT_WIFI_REBOOT_RESPONSE:
            getStateMachine().selfReboot(0);
            return HANDLED;
        case SM_MESSAGE_HMI_EVENT_UPDATE_COMPLETE_RESPONSE:
            getFacade().getWhatsNew().remove();
            return HANDLED;
        case SM_MESSAGE_B2D_SCOMO_INSTALL_DONE:
            // End of Install phase
            logState(message.obj.toString());
            return HANDLED;
        case SM_MESSAGE_B2D_ECU_INSTALL_COMP_REQUEST:
            b2DEcuInstallCompRequestReceived = true;
            processWhatsNewState();
            logState("Update successfully passed");
            return HANDLED;
        case SM_MESSAGE_B2D_ECU_GET_ATTR_REQUEST:
            Event event = getStateMachine().configureECUEvent(message.arg1);
            getFacade().getSmmAdapter().sendEventToSmm(event);
            return HANDLED;
        case SM_MESSAGE_B2D_FINAL_DP_RESULT_UI:
            // End of Update session
            if (getFacade().getUpdateStateManager().isSilentUpdate() && getFacade().getWhatsNew().read() != null) {
                getStateMachine().sendSMMessage(SMMessage.SM_MESSAGE_SILENT_UPDATE_WHATS_NEW_IS_NOT_PROCESSED_BY_USER);
            } else {
                getStateMachine().transitionToPersistable(IdleState.class);
            }
            getFacade().getUpdateStateManager().reset();
            getFacade().getPackageInfoHelper().resetPackageInfo();
            return HANDLED;
        case SM_MESSAGE_SILENT_UPDATE_WHATS_NEW_IS_NOT_PROCESSED_BY_USER:
            getStateMachine().transitionToPersistable(WhatsNewProcessingState.class);
            return HANDLED;
        // Unexpected messages for this state
        case SM_MESSAGE_B2D_ECU_READY_TO_SYNC:
            getStateMachine().transitionToPersistable(ResettingStateMachine.class);
            return HANDLED;
        case SM_MESSAGE_B2D_DM_STARTED_UI:
            ResettingStateMachine.setNextState(DMStartedState.class);
            getStateMachine().transitionToPersistable(ResettingStateMachine.class);
            return HANDLED;
        case SM_MESSAGE_B2D_SCOMO_DL_CONFIRM_UI:
        case SM_MESSAGE_B2D_DL_STARTED:
        case SM_MESSAGE_B2D_SCOMO_INS_CONFIRM_UI:
            getFacade().getSmmAdapter().sendEventToSmm("D2B_SCOMO_CANCEL");
            getStateMachine().transitionToPersistable(ResettingStateMachine.class);
            return HANDLED;
        default:
            return NOT_HANDLED;
        }
    }

    private void processWhatsNewState() {
        if (b2DEcuInstallCompRequestReceived && smMessageIsmResumedReceived) {
            // Notify SMM about HU boot up
            getFacade().getSmmAdapter().sendEventToSmm("D2B_CLIENT_STARTED");
            getStateMachine().sendUpdateResultToSMM(FOTAStateMachine.DMA_VAR_SCOMO_INSTALL_COMP_RESULT_SUCCESS);
            getStateMachine().showWhatsNew(getFacade().getWhatsNew().read());
        } else {
            logState("b2DEcuInstallCompRequestReceived: " + b2DEcuInstallCompRequestReceived);
            logState("smMessageIsmResumedReceived: " + smMessageIsmResumedReceived);
        }
    }
}
