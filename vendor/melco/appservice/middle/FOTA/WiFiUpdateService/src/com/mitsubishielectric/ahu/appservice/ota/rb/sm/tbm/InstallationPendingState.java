/*
 *  COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 *  ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.sm.tbm;

import android.annotation.NonNull;
import android.content.Intent;
import android.os.Message;

import com.mitsubishielectric.ahu.appservice.ota.common.Const;
import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.common.UpdateStatus;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.PostponeCounter;
import com.mitsubishielectric.ahu.appservice.ota.rb.scheduler.InteractiveClock;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.AbstractState;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.FOTAStateMachine;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.OuterFacade;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.SMMessage;

import java.util.GregorianCalendar;

public class InstallationPendingState extends AbstractState {

    public InstallationPendingState(@NonNull FOTAStateMachine stateMachine, @NonNull OuterFacade outerFacade) {
        super(stateMachine, outerFacade);
    }

    @Override
    public void enter() {
        super.enter();
        getFacade().getArbitrationController().startFotaSystemUpdate();
    }

    @Override
    public void exit() {
        super.exit();
    }

    @Override
    public boolean processMessage(Message message) {
        if (super.processMessage(message)) {
            return HANDLED;
        }
        switch (SMMessage.from(message.what)) {
        case SM_MESSAGE_HMI_EVENT_WIFI_INSTALLATION_ACCEPTED:
            getFacade().getSmmAdapter().sendEventToSmm("D2B_SCOMO_ACCEPT");
            getFacade().getPostponeCounter().resetCount();
            getStateMachine().transitionToPersistable(UnpackingState.class);
            return HANDLED;
        case SM_MESSAGE_HMI_EVENT_WIFI_INSTALLATION_CANCELED:
            getFacade().getSmmAdapter().sendEventToSmm("D2B_SCOMO_CANCEL");
            MelcoPL.setUpdateStatus(UpdateStatus.FAILED);
            getStateMachine().transitionTo(IdleState.class);
            return HANDLED;
        case SM_MESSAGE_HMI_EVENT_WIFI_INSTALLATION_RESCHEDULED:
            getFacade().getArbitrationController().finishFotaSystemUpdate();
            GregorianCalendar hmiScheduledValue =
                    (GregorianCalendar) message.getData().getSerializable(Const.EXTRA_OTA_UPDATE_SCHEDULED_DATE);
            InteractiveClock interactiveClock = getFacade().getInteractiveClockManager().getCurrentTime(hmiScheduledValue);
            logState("Scheduled time from HMI: " + MelcoPL.convertToString(hmiScheduledValue));
            getFacade().getPersistUpdateScheduler().setScheduledDiff(hmiScheduledValue);
            getFacade().getPersistUpdateScheduler().scheduleUpdate(interactiveClock);
            getFacade().getOutsideRTCListener().subscribeOutsideRTCSetResponse();
            getFacade().getPostponeCounter().resetCount();
            getStateMachine().deferCurrentSMMessage(SMMessage.SM_MESSAGE_OTA_SYSTEM_INSTALLATION_FINISHED);
            getStateMachine().transitionToPersistable(InstallationRescheduledState.class);
            return HANDLED;
        case SM_MESSAGE_HMI_EVENT_USER_INACTIVITY_TIMER_EXPIRED:
        case SM_MESSAGE_SYSTEM_STATE_TRANSITION_BLOCKED:
        case SM_MESSAGE_DRIVER_DOOR_OPEN:
        case SM_MESSAGE_TIMED_FAILSAFE_TIMEOUT_PASSED:
        case SM_MESSAGE_STANDBY_FAILSAFE_TIMEOUT_PASSED:
            // Installation suspend is not initiated by user
            suspendInstallation(false);
            return HANDLED;
        case SM_MESSAGE_HMI_EVENT_WIFI_OPERATION_SUSPENDED:
            // Installation suspend is initiated by user
            logState("OPERATION_SUSPENDED came - user clicks outside the screen. Go to STR");
            suspendInstallation(true);
            return HANDLED;
        case SM_MESSAGE_SYSTEM_STATE_TIMED_EXIT:
            getFacade().getPostponeCounter().addPostpone();
            if (getFacade().getPostponeCounter().getCount() < PostponeCounter.POSTPONE_MAX_VALUE) {
                getFacade().getArbitrationController().finishFotaSystemUpdate();
                getFacade().getHMINotifier().sendEventToHMI(new Intent(Const.ACTION_OTA_UPDATE_HAS_INTERRUPTED));
                getStateMachine().transitionTo(PostponedState.class);
            } else {
                getFacade().getHMINotifier().sendEventToHMI(new Intent(Const.ACTION_OTA_FORCED_UPDATE_REQUEST));
                getStateMachine().transitionTo(ForcedInstallState.class);
            }
            return HANDLED;
        case SM_MESSAGE_B2D_DL_INST_ERROR_UI:
            getFacade().getHMINotifier().sendEventToHMI(new Intent(Const.ACTION_OTA_UPDATE_HAS_INTERRUPTED));
            getStateMachine().transitionToPersistable(ResettingStateMachine.class);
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
            getFacade().getSmmAdapter().sendEventToSmm("D2B_SCOMO_CANCEL");
            getStateMachine().transitionToPersistable(ResettingStateMachine.class);
            return HANDLED;
        default:
            return NOT_HANDLED;
        }
    }

    private void suspendInstallation(boolean isUserInitiated) {
        getFacade().getArbitrationController().finishFotaSystemUpdate();
        getFacade().getPostponeCounter().addPostpone();
        if (!isUserInitiated) {
            getFacade().getHMINotifier().sendEventToHMI(new Intent(Const.ACTION_OTA_UPDATE_HAS_INTERRUPTED));
        }
        getStateMachine().deferCurrentSMMessage(SMMessage.SM_MESSAGE_OTA_SYSTEM_INSTALLATION_FINISHED);
        getStateMachine().transitionToPersistable(DPDownloadedState.class);
    }
}
