/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.states;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmiblackscreencontrol.IBlackScreenHideNotificationListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmiblackscreencontrol.ILkFinishedNotificationListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmimodecontrol.processor.ISystemUiWindowsControlInterface;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.IIsmStateMachine;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.IsmAbstractState;

public class ReadyToDisplayFullHmi extends IsmAbstractState {
    private final ISystemUiWindowsControlInterface mHmiDisplayModeController;
    private final IBlackScreenHideNotificationListener mHmiBlackScreenController;
    private final ILkFinishedNotificationListener mLkFinishHandler;

    public ReadyToDisplayFullHmi(
            IIsmStateMachine stateMachine,
            ISystemUiWindowsControlInterface hmiDisplayModeController,
            IBlackScreenHideNotificationListener hmiBlackScreenController,
            ILkFinishedNotificationListener lkFinishHandler) {
        super(stateMachine, hmiDisplayModeController);
        mHmiDisplayModeController = hmiDisplayModeController;
        mHmiBlackScreenController = hmiBlackScreenController;
        mLkFinishHandler = lkFinishHandler;
    }

    @Override
    public void onEnter() {
        mHmiDisplayModeController.hideFullHmi();
        mHmiBlackScreenController.onBlackScreenHidingConditionChanged();
        checkAndProcessLkFinish();
    }

    @Override
    public void onAntitheftOrUserOn() {
        transitionTo(RequestFullHmi.class);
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
