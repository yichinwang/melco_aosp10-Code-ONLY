/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.states;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmimodecontrol.processor.ISystemUiWindowsControlInterface;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.IIsmStateMachine;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.IsmAbstractState;

public class WaitLkFinish extends IsmAbstractState {
    private boolean mAppStartReceived;
    private boolean mLkFinishReceived;
    private boolean mAppStopPhase;

    public WaitLkFinish(
            IIsmStateMachine stateMachine,
            ISystemUiWindowsControlInterface hmiDisplayModeController) {
        super(stateMachine, hmiDisplayModeController);
    }

    @Override
    public void onAppStart() {
        mAppStopPhase = false;
        mAppStartReceived = true;
        transitionToNextState();
    }

    @Override
    public void onAppStop() {
        mAppStopPhase = true;
    }

    @Override
    public void onAppRestart() {
        mAppStopPhase = false;
    }

    @Override
    public void onAppResume() {
        mAppStopPhase = false;
    }

    @Override
    public void onLkFinish() {
        mLkFinishReceived = true;
        transitionToNextState();
    }

    private void transitionToNextState() {
        if (mAppStopPhase) {
            transitionTo(WaitAppResume.class);
            return;
        }
        if (mLkFinishReceived && mAppStartReceived) {
            if (getContext().getStartupAnimationShown()) {
                handleAnimationDisplayed();
            } else {
                handleAnimationNotDisplayed();
            }
        }
    }

    private void handleAnimationDisplayed() {
        if (getContext().getUserStatus() || getContext().getAntitheftStatus()) {
            transitionTo(RequestFullHmi.class);
        } else {
            transitionTo(ReadyToDisplayFullHmi.class);
        }
    }

    private void handleAnimationNotDisplayed() {
        if (getContext().getSystemStateIdle()) {
            transitionTo(RequestStartupAnimationInIdle.class);
        } else if (getContext().getUserStatus() || getContext().getAntitheftStatus()) {
            transitionTo(RequestStartupAnimationInUserOn.class);
        } else {
            transitionTo(ReadyToDisplayStartupAnimation.class);
        }
    }
}
