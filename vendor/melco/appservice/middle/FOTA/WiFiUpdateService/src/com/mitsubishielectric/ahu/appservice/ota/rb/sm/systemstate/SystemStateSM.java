/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.sm.systemstate;

import android.os.Handler;
import android.os.Message;

import com.android.internal.util.StateMachine;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EFotaUpdateState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.ota.common.ism.ISMAdapter;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.FOTAStateMachine;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.SMMessage;

import static com.mitsubishielectric.ahu.appservice.ota.rb.sm.FOTAStateMachine.TIMED_AVAILABLE_USER_OFF_FAILSAFE_TIMEOUT_MSEC;

public class SystemStateSM extends StateMachine {
    private static final String TAG = "SystemStateAbstractSM";

    private final FOTAStateMachine mFotaStateMachine;
    private final ISMAdapter mIsmAdapter;
    private AbstractState mInitialState;
    private AbstractState mStandbyState;
    private AbstractState mTimedState;
    private AbstractState mFullState;

    public SystemStateSM(String machineName, FOTAStateMachine stateMachine, ISMAdapter ismAdapter) {
        super(machineName);

        mFotaStateMachine = stateMachine;
        mIsmAdapter = ismAdapter;
        mInitialState = new InitialState("InitialState");
        mStandbyState = new StandbyState("StandbyState");
        mTimedState = new TimedState("TimedState");
        mFullState = new FullState("FullState");
        addState(mInitialState);
        addState(mStandbyState);
        addState(mTimedState);
        addState(mFullState);
        setInitialState(mInitialState);
    }

    public void sendSMMessage(ESystemState what) {
        Handler h = getHandler();
        h.sendMessage(h.obtainMessage(0, what));
    }

    class InitialState extends AbstractState {
        public InitialState(String name) {
            super(name);
        }

        @Override
        public boolean processMessage(Message message) {
            super.processMessage(message);
            ESystemState state = (ESystemState) message.obj;
            switch (state) {
            case FULL:
                mFotaStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_ISM_RESUMED);
                transitionTo(mFullState);
                return HANDLED;
            case TIMED:
                // CACDF-98091: we have to receive SM_MESSAGE_ISM_RESUMED in DPDownloadedState
                // to trigger installation request
                mFotaStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_ISM_RESUMED);
                transitionTo(mTimedState);
                return HANDLED;
            case STANDBY:
                transitionTo(mStandbyState);
                return HANDLED;
            case IDLE:
                mFotaStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_SYSTEM_STATE_IDLE_ENTER);
                return HANDLED;
            default:
                return NOT_HANDLED;
            }
        }
    }

    class StandbyState extends AbstractState {
        public StandbyState(String name) {
            super(name);
        }

        @Override
        public void enter() {
            super.enter();
            mFotaStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_SYSTEM_STATE_STANDBY_ENTER);
            if (mIsmAdapter.getFotaUpdateState() == EFotaUpdateState.AVAILABLE_USER_OFF) {
                mFotaStateMachine.sendSMMessageDelayed(SMMessage.SM_MESSAGE_STANDBY_FAILSAFE_TIMEOUT_PASSED,
                        TIMED_AVAILABLE_USER_OFF_FAILSAFE_TIMEOUT_MSEC);
            }
        }

        @Override
        public boolean processMessage(Message message) {
            super.processMessage(message);
            ESystemState state = (ESystemState) message.obj;
            switch (state) {
            case FULL:
                mFotaStateMachine.removeSMMessages(SMMessage.SM_MESSAGE_STANDBY_FAILSAFE_TIMEOUT_PASSED);
                if (mIsmAdapter.getFotaUpdateState() == EFotaUpdateState.AVAILABLE_USER_OFF) {
                    mFotaStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_SYSTEM_STATE_STANDBY_EXIT);
                } else {
                    mFotaStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_ISM_RESUMED);
                }
                transitionTo(mFullState);
                return HANDLED;
            case TIMED:
                mFotaStateMachine.removeSMMessages(SMMessage.SM_MESSAGE_STANDBY_FAILSAFE_TIMEOUT_PASSED);
                transitionTo(mTimedState);
                return HANDLED;
            case IDLE:
                mFotaStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_SYSTEM_STATE_IDLE_ENTER);
                return HANDLED;
            default:
                return NOT_HANDLED;
            }
        }
    }

    class TimedState extends AbstractState {
        public TimedState(String name) {
            super(name);
        }

        @Override
        public void enter() {
            super.enter();
            mFotaStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_SYSTEM_STATE_TIMED_ENTER);
            mFotaStateMachine.sendSMMessageDelayed(SMMessage.SM_MESSAGE_TIMED_FAILSAFE_TIMEOUT_PASSED,
                    TIMED_AVAILABLE_USER_OFF_FAILSAFE_TIMEOUT_MSEC);
        }

        @Override
        public void exit() {
            super.exit();
            mFotaStateMachine.removeSMMessages(SMMessage.SM_MESSAGE_TIMED_FAILSAFE_TIMEOUT_PASSED);
        }

        @Override
        public boolean processMessage(Message message) {
            super.processMessage(message);
            ESystemState state = (ESystemState) message.obj;
            switch (state) {
            case FULL:
                mFotaStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_SYSTEM_STATE_TIMED_EXIT);
                transitionTo(mFullState);
                return HANDLED;
            case STANDBY:
                transitionTo(mStandbyState);
                return HANDLED;
            default:
                return NOT_HANDLED;
            }
        }
    }

    class FullState extends AbstractState {
        public FullState(String name) {
            super(name);
        }

        @Override
        public boolean processMessage(Message message) {
            super.processMessage(message);
            ESystemState state = (ESystemState) message.obj;
            switch (state) {
            case TIMED:
                transitionTo(mTimedState);
                return HANDLED;
            case STANDBY:
                transitionTo(mStandbyState);
                return HANDLED;
            default:
                return NOT_HANDLED;
            }
        }
    }
}
