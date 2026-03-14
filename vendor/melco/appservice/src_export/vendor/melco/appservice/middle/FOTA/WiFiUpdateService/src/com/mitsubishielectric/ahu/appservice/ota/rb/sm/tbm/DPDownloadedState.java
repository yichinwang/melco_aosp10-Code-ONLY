/*
 *  COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 *  ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.sm.tbm;

import android.annotation.NonNull;
import android.content.Intent;
import android.os.Message;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EOtaLockState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.ota.common.Const;
import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.common.UpdateStatus;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.PostponeCounter;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.AbstractState;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.FOTAStateMachine;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.OuterFacade;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.SMMessage;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.WifiIsmAdapter;

public class DPDownloadedState extends AbstractState {

    public DPDownloadedState(@NonNull FOTAStateMachine stateMachine, @NonNull OuterFacade outerFacade) {
        super(stateMachine, outerFacade);
    }

    @Override
    public void enter() {
        super.enter();
        MelcoPL.setUpdateStatus(UpdateStatus.RUNNING);
    }

    @Override
    public boolean processMessage(Message message) {
        if (super.processMessage(message)) {
            return HANDLED;
        }
        switch (SMMessage.from(message.what)) {
        // Entering DPDownloadedState immediately after DP download completed
        case SM_MESSAGE_DOWNLOAD_VIA_TBM_COMPLETED:
        // Entering DPDownloadedState on HU Boot up after ISM resumed event
            if (((WifiIsmAdapter)getFacade().getIsmAdapter()).getSystemState() == ESystemState.FULL) {
                getFacade().getArbitrationController().installationRequest();
            }
            return HANDLED;
        case SM_MESSAGE_ISM_RESUMED:
        case SM_MESSAGE_SYSTEM_STATE_IDLE_ENTER:
            // Notify SMM about HU boot up
            getFacade().getSmmAdapter().sendEventToSmm("D2B_CLIENT_STARTED");
            // ArbiterService->installationRequest()->AVAILABLE to ISM
            getFacade().getArbitrationController().installationRequest();
            return HANDLED;
        case SM_MESSAGE_SYSTEM_STATE_TIMED_ENTER:
            // CACDF-161366: for RadioOffDelay > 0 and sending NOT_AVAILABLE to ISM the service may
            // not reach system state STANDBY, therefore service may stuck in DPDownloaded state,
            // because SM_MESSAGE_ISM_RESUMED is never sent.
            // CAN Tool conditions:
            //  1. Set CAN signal CBC_CFG1.ACC_DLY_ACT = 0x1
            //  2. Set CAN signal CBC_CFG1. ACC_DLY_TIME = 0x14h
            //  3. Set CAN signal CBC_I4.CmdIgnSts = 0x0 [IGN_LK]
            // So, here we handle:
            //   FULL->TIMED->(Update Available popup)->(Timer expire)->FULL->TIMED case.
            // The sending AVAILABLE to ISM is necessary here to prevent HU from sleep during
            // installation.

            // ArbiterService->installationRequest()->AVAILABLE to ISM
            getFacade().getArbitrationController().installationRequest();
            return HANDLED;
        case SM_MESSAGE_OTA_SYSTEM_INSTALLATION_ALLOWED:
        case SM_MESSAGE_OTA_SYSTEM_INSTALLATION_GRANTED:
            // CACDF-98091: handling system state transition: null --> TIMED, logcat message:
            // StateMachine: log: SystemStateProxy: current state null, new state TIMED\n
            ESystemState systemState = ((WifiIsmAdapter)getFacade().getIsmAdapter()).getSystemState();

            // PostponeCounter may be increased in InstallationPendingState in 2 cases:
            // 1) SM_MESSAGE_DRIVER_DOOR_OPEN (after this message HU wake up in DPDownloadedState)
            // 2) SM_MESSAGE_SYSTEM_STATE_TIMED_EXIT (HU wake up in InstallationPendingState)
            // 3) User dismissed screen PU304 (e.g., click outside the screen area -> HU wakes up in DPDownloadedState again)
            if (getFacade().getPostponeCounter().getCount() < PostponeCounter.POSTPONE_MAX_VALUE
                    || systemState == ESystemState.TIMED) { // to prevent falling into ForcedInstallState in system Timed state
                if (systemState == ESystemState.TIMED) {
                    getStateMachine().deferCurrentSMMessage(SMMessage.SM_MESSAGE_SYSTEM_STATE_TIMED_ENTER);
                }
                // Wait for next ISM TIMED (IGN OFF, Door closed, USER ON) state,
                // before showing 'Update Available' popup
                getStateMachine().transitionTo(PostponedState.class);
            } else {
                getFacade().getArbitrationController().startFotaSystemUpdate();
                getFacade().getHMINotifier().sendEventToHMI(new Intent(Const.ACTION_OTA_FORCED_UPDATE_REQUEST));
                getStateMachine().transitionTo(ForcedInstallState.class);
            }
            return HANDLED;
        case SM_MESSAGE_OTA_SYSTEM_INSTALLATION_FINISHED:
            //ArbiterService->installationFinished()->NOT_AVAILABLE to ISM
            getFacade().getArbitrationController().installationFinished();
            return HANDLED;
        case SM_MESSAGE_USB_SYSTEM_UPDATE_STARTED:
            logState("USB update started, cancel DPDownloaded session");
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
        case SM_MESSAGE_B2D_ECU_INSTALL_COMP_REQUEST:
            getStateMachine().sendUpdateResultToSMM(FOTAStateMachine.DMA_VAR_SCOMO_INSTALL_COMP_RESULT_FAIL);
            getStateMachine().transitionToPersistable(ResettingStateMachine.class);
            return HANDLED;
        default:
            return NOT_HANDLED;
        }
    }
}
