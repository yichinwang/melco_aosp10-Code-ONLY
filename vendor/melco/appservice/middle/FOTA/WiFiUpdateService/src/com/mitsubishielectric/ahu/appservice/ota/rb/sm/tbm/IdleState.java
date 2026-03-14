/*
 *  COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 *  ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.sm.tbm;

import android.annotation.NonNull;
import android.content.Intent;
import android.os.Message;

import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.AbstractState;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.FOTAStateMachine;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.OuterFacade;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.SMMessage;
import com.mitsubishielectric.ahu.appservice.ota.rb.smm.InsConfirmUi;
import com.mitsubishielectric.ahu.appservice.ota.rb.util.FotaRegConfReader;
import com.mitsubishielectric.ahu.appservice.ota.rb.treexml.TreeXmlReplaceEvent;
import com.redbend.app.Event;

import java.util.GregorianCalendar;

public class IdleState extends AbstractState {

    public IdleState(@NonNull FOTAStateMachine stateMachine, @NonNull OuterFacade outerFacade) {
        super(stateMachine, outerFacade);
    }

    @Override
    public void enter() {
        super.enter();
        getFacade().getNetworkSelectionManager().selectTBMConnection();
    }

    @Override
    public boolean processMessage(Message message) {
        super.processMessage(message);
        switch (SMMessage.from(message.what)) {
        case SM_MESSAGE_ISM_RESUMED:
            // Notify SMM about HU boot up
            getFacade().getSmmAdapter().sendEventToSmm("D2B_CLIENT_STARTED");
            recalculatePollingTimerIfRequired();
            return HANDLED;
        case SM_MESSAGE_B2D_DM_STARTED_UI:
            logState("DeInit DM session forcibly");
            getStateMachine().deInitDmSessionForcibly();
            getStateMachine().transitionTo(DMStartedState.class);
            return HANDLED;
        case SM_MESSAGE_B2D_DM_ERROR_UI:
            logStateWarning("DM session start error " + message.arg1);
            return HANDLED;
        case SM_MESSAGE_B2D_ECU_READY_TO_SYNC:
            getStateMachine().transitionTo(EcuHWSyncState.class);
            return HANDLED;
        case SM_MESSAGE_SERVER_INITIATED_UPDATE:
            getFacade().getSmmAdapter().sendEventToSmm(new Event("D2B_SESS_INITIATOR_USER_SCOMO"));
            getStateMachine().transitionTo(DMStartedState.class);
            return HANDLED;
        // Unexpected messages for this state
        case SM_MESSAGE_B2D_SCOMO_INS_CONFIRM_UI:
            InsConfirmUi insConfirmUi = (InsConfirmUi)message.obj;
            logState(insConfirmUi.toString());
            if (insConfirmUi.mIsCritical) {
                logState("Update type is critical accept the installation");
                getFacade().getSmmAdapter().sendEventToSmm("D2B_SCOMO_ACCEPT");
            } else {
                alignRBandFOTAState();
            }
            getStateMachine().transitionToPersistable(ResettingStateMachine.class);
            return HANDLED;
        case SM_MESSAGE_B2D_SCOMO_DL_CONFIRM_UI:
            alignRBandFOTAState();
            getStateMachine().transitionToPersistable(ResettingStateMachine.class);
            return HANDLED;
        case SM_MESSAGE_B2D_DL_STARTED:
            getFacade().getSmmAdapter().sendEventToSmm("D2B_SCOMO_CANCEL");
            getStateMachine().transitionToPersistable(ResettingStateMachine.class);
            return HANDLED;
        case SM_MESSAGE_B2D_ECU_INSTALL_COMP_REQUEST:
            getStateMachine().sendUpdateResultToSMM(FOTAStateMachine.DMA_VAR_SCOMO_INSTALL_COMP_RESULT_FAIL);
            getStateMachine().transitionToPersistable(ResettingStateMachine.class);
            return HANDLED;
        default:
            return NOT_HANDLED;
        }
    }

    private void alignRBandFOTAState() {
        if (getFacade().getOutOfSyncMessageCounter().isAcceptable()) {
            getFacade().getOutOfSyncMessageCounter().addCount();
            getFacade().getSmmAdapter().sendEventToSmm("D2B_SCOMO_CANCEL");
        } else {
            getFacade().getOutOfSyncMessageCounter().resetCount();
            getFacade().getSmmAdapter().sendEventToSmm("D2B_SCOMO_ACCEPT");
        }
    }

    private void recalculatePollingTimerIfRequired() {
        long ACCEPTABLE_TIME_DIFF_MSEC = 90_000_000L; // 25 hours

        FotaRegConfReader regConfReader = new FotaRegConfReader();
        long waitTimeOutL = regConfReader.getLongValue(regConfReader.SCOMO_DEVINIT_WIAT_TIMEOUT);

        if (waitTimeOutL == 0) {
            logState(regConfReader.SCOMO_DEVINIT_WIAT_TIMEOUT + " not initialized");
        } else {
            GregorianCalendar currentTime = (GregorianCalendar) GregorianCalendar.getInstance();
            GregorianCalendar waitTimeOut = (GregorianCalendar) GregorianCalendar.getInstance();
            waitTimeOutL *= 1000L; // Convert seconds to milliseconds;
            waitTimeOut.setTimeInMillis(waitTimeOutL);

            logState("Current time: " + MelcoPL.convertToString(currentTime));
            logState("Wait timeout: " + MelcoPL.convertToString(waitTimeOut));

            if (Math.abs(waitTimeOutL - currentTime.getTimeInMillis()) >  ACCEPTABLE_TIME_DIFF_MSEC) {
                logState("Initiate DM session forcibly");
                getStateMachine().initDmSessionForcibly();
            } else {
                logState("Polling timeout is acceptable");
            }
        }
    }
}
