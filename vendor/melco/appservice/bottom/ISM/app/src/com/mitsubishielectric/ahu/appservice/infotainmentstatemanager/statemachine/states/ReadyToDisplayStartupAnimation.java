/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.states;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmiblackscreencontrol.ILkFinishedNotificationListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmimodecontrol.processor.ISystemUiWindowsControlInterface;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.IIsmStateMachine;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.IsmAbstractState;

public class ReadyToDisplayStartupAnimation extends IsmAbstractState {
    private final ILkFinishedNotificationListener mLkFinishHandler;

    public ReadyToDisplayStartupAnimation(
            IIsmStateMachine stateMachine,
            ILkFinishedNotificationListener lkFinishHandler,
            ISystemUiWindowsControlInterface hmiDisplayModeController) {
        super(stateMachine, hmiDisplayModeController);
        mLkFinishHandler = lkFinishHandler;
    }

    @Override
    public void onEnter() {
        checkAndProcessLkFinish();
    }

    @Override
    public void onAntitheftOrUserOn() {
        transitionTo(RequestStartupAnimationInUserOn.class);
    }

    @Override
    public void onSystemStateIdle() {
        transitionTo(RequestStartupAnimationInIdle.class);
    }

    @Override
    public void onPblMode() {
        transitionTo(RequestFullHmi.class);
    }

    private void checkAndProcessLkFinish() {
        if (!getContext().getLkFinishProcessed()) {
            mLkFinishHandler.onLkFinished();
            getContext().setLkFinishProcessed();
        }
    }
}
