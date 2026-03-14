package com.mitsubishielectric.ahu.appservice.ota.rb.sm.tbm;
/*
 *  COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 *  ALL RIGHTS RESERVED
 */

import android.os.Message;
import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EOtaLockState;
import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.common.arbitration.ELockFile;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.AbstractState;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.FOTAStateMachine;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.OuterFacade;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.SMMessage;

import static com.mitsubishielectric.ahu.appservice.ota.common.UpdateStatus.FAILED;

public class ResettingStateMachine extends AbstractState {

    private static Class<? extends AbstractState> mNextState = IdleState.class;
    public ResettingStateMachine(@NonNull FOTAStateMachine stateMachine, @NonNull OuterFacade outerFacade) {
        super(stateMachine, outerFacade);
    }

    /* Adds an ability to choose which state should be entered after reset.
    *  This is needed to implement unexpected message handling.
    *  In all cases except of B2D_DM_STARTED_UI we must pass to Idle state,
    *  in B2D_DM_STARTED_UI we must go to DMStartedState.
    *  The default next state is still Idle.
    */
    public static void setNextState(Class<? extends AbstractState> nextState) {
        mNextState = nextState;
    }

    @Override
    public void enter() {
        super.enter();
        getLogdogSnapshotIfNeeded();
        getFacade().getUpdateArbiter().unlockFOTAUpdate();
        getStateMachine().setIsmOtaLockState(EOtaLockState.OFF);
        if (ELockFile.VCPU_RECOVERY_LOCK.isLocked()) {
            ELockFile.VCPU_RECOVERY_LOCK.release();
        }
        MelcoPL.deleteTempFOTAArtifacts(FAILED);
        getFacade().getPostponeCounter().resetCount();
        getFacade().getUpdateStateManager().reset();
        getFacade().getArbitrationController().installationFinished();
        getFacade().getInstallRetryCounter().resetCount();
        getFacade().getPowerLossResumeCounter().resetCount();
        getStateMachine().transitionToPersistable(mNextState);
        mNextState = IdleState.class;

        // when message SM_MESSAGE_PREVENT_LOG_SNAPSHOT_TRIGGER is in the message queue,
        // it prevents taking of snapshot in the following methods:
        //   1) getLogdogSnapshotIfNeeded
        //   2) getFacade().getArbitrationController().installationFinished();
        getStateMachine().removeSMMessages(SMMessage.SM_MESSAGE_PREVENT_LOG_SNAPSHOT_TRIGGER);
    }

    @Override
    public boolean processMessage(Message message) {
        return HANDLED;
    }

    private void getLogdogSnapshotIfNeeded() {
        if (getStateMachine().hasSMMessages(SMMessage.SM_MESSAGE_PREVENT_LOG_SNAPSHOT_TRIGGER)) {
            logState("Skip doSnapshot, SM_MESSAGE_PREVENT_LOG_SNAPSHOT_TRIGGER is present");
        } else {
            if (getFacade().getLogSnapshotCounter().isAcceptable()) {
                getFacade().getLogSnapshotCounter().addCount();
                logState("Do snapshot, enter into ResettingStateMachine");
                getFacade().getLogdogAdapter().doSnapshot("SYS_FOTA_FAILURE");
            } else {
                logState("Skip doSnapshot, LogSnapshotMaxCounter reached max value");
            }
        }
    }
}
