/*
 *  COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 *  ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.sm.tbm;

import android.annotation.NonNull;
import android.os.Message;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EFotaUpdateState;
import com.mitsubishielectric.ahu.appservice.ota.rb.scheduler.ConfirmScheduleUpdate;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.AbstractState;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.FOTAStateMachine;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.OuterFacade;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.SMMessage;

import java.util.GregorianCalendar;

import static com.mitsubishielectric.ahu.appservice.ota.rb.scheduler.ConfirmScheduleUpdate.TIME_HAS_NOT_SCHEDULED;
import static com.mitsubishielectric.ahu.appservice.ota.rb.scheduler.ConfirmScheduleUpdate.TIME_HAS_PASSED;

public class InstallationRescheduledState extends AbstractState {
    private boolean mPostponeInstallation;
    private boolean mExecuteScheduleUpdateReceived;

    public InstallationRescheduledState(@NonNull FOTAStateMachine stateMachine, @NonNull OuterFacade outerFacade) {
        super(stateMachine, outerFacade);
    }

    @Override
    public void enter() {
        super.enter();
        getFacade().getUpdateScheduler().subscribeForExecuteScheduleUpdate();
    }

    @Override
    public void exit() {
        super.exit();
        getFacade().getUpdateScheduler().unSubscribeFromExecuteScheduleUpdate();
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
            proceedConfirmScheduleUpdate(getFacade().getUpdateScheduler().confirmScheduleUpdate(), true);
            return HANDLED;
        case SM_MESSAGE_INSTALLATION_RESCHEDULED_TIME_PASSED_VCPU:
            mExecuteScheduleUpdateReceived = true;
            return HANDLED;
        case SM_MESSAGE_VPS_EVENT_APP_RESUME:
            // Check is scheduled time passed
            proceedConfirmScheduleUpdate(getFacade().getUpdateScheduler().confirmScheduleUpdate(), false);
            return HANDLED;
        case SM_MESSAGE_OUTSIDE_RTC_RESPONSE:
            logState("FOTA service got [0xa2,0x82], reschedule update");
            getFacade().getUpdateScheduler().scheduleUpdate(getFacade().getPersistUpdateScheduler().readTime());
            return HANDLED;
        case SM_MESSAGE_SYSTEM_STATE_TIMED_ENTER:
            // Scheduled time reached during IGN_ON with INSTALLATION_RESCHEDULED_TIME_PASSED_VCPU
            // but installation starts only in timed state
            mPostponeInstallation = false;
            moveToUnpackingStateIfAllowed();
            return HANDLED;
        case SM_MESSAGE_OTA_SYSTEM_INSTALLATION_ALLOWED:
        case SM_MESSAGE_OTA_SYSTEM_INSTALLATION_GRANTED:
            moveToUnpackingStateIfAllowed();
            return HANDLED;
        case SM_MESSAGE_OTA_SYSTEM_INSTALLATION_FINISHED:
            // ArbiterService->installationFinished()->NOT_AVAILABLE to ISM
            getFacade().getArbitrationController().installationFinished();
            return HANDLED;
        case SM_MESSAGE_USB_SYSTEM_UPDATE_STARTED:
            logState("USB update started, cancel InstallationRescheduled session");
            getFacade().getSmmAdapter().sendEventToSmm("D2B_SCOMO_CANCEL");
            getStateMachine().transitionToPersistable(ResettingStateMachine.class);
            return HANDLED;
        case SM_MESSAGE_B2D_DL_INST_ERROR_UI:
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

    private void moveToUnpackingStateIfAllowed() {
        if (!mPostponeInstallation) {
            ConfirmScheduleUpdate confirmScheduleUpdate = getFacade().getUpdateScheduler().confirmScheduleUpdate();
            boolean isConditionMet = getFacade().getConditionChecker().isCurrentIgnCycleMetBatteryConditions()
                    || getFacade().getConditionChecker().isPreviousIgnCycleMetBatteryConditions();
            if (mExecuteScheduleUpdateReceived) {
                logState("Scheduled time passed in system state FULL, check ignition duration based on current ignition cycle");
                isConditionMet = getFacade().getConditionChecker().isCurrentIgnCycleMetBatteryConditions();
            }
            if ((isConditionMet && confirmScheduleUpdate == TIME_HAS_PASSED)
                    || (isConditionMet && mExecuteScheduleUpdateReceived)
                    || (isConditionMet && getFacade().getPersistUpdateScheduler().isTimePassed())
                    || (isConditionMet && getFacade().getPersistUpdateScheduler().isSavedTimeNotAcceptable())) {
                getStateMachine().sendSMMessage(SMMessage.SM_MESSAGE_INSTALLATION_RESCHEDULED_TIME_PASSED_CUSTOM);
                getFacade().getPersistUpdateScheduler().reset();
                getFacade().getSmmAdapter().sendEventToSmm("D2B_SCOMO_ACCEPT");
                getStateMachine().transitionTo(UnpackingState.class);
            } else {
                if (confirmScheduleUpdate == TIME_HAS_NOT_SCHEDULED) {
                    // Schedule update second time, V-CPU forgot scheduled value
                    getFacade().getUpdateScheduler().scheduleUpdate(getFacade().getPersistUpdateScheduler().readTime());
                }
                // ArbiterService->installationFinished()->NOT_AVAILABLE to ISM condition were not met,
                // stay in InstallationRescheduledState till next timed state and met condition
                getFacade().getArbitrationController().installationFinished();
            }
        } else {
            logState("Installation should be postponed");
        }
    }

    private void proceedConfirmScheduleUpdate(ConfirmScheduleUpdate value, boolean postponeInstallation) {
        mPostponeInstallation = true;
        if (value == TIME_HAS_PASSED) {
            // Scheduled time reached during IGN_OFF (VPS_EVENT_APP_RESUME), start installation immediately
            // Scheduled time reached during IGN_OFF (SM_MESSAGE_ISM_RESUMED), installation in timed state
            mPostponeInstallation = postponeInstallation;
        }
        getFacade().getArbitrationController().installationRequest();
    }
}
