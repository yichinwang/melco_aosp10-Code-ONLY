/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmimodecontrol.processor.ISystemUiWindowsControlInterface;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.states.WaitAppResume;

/**
 * IsmAbstractState - class which implements methods common for all states and provides stubs for
 * methods to be overriden.
 */
public abstract class IsmAbstractState implements IIsmFsmState {
    private final IIsmStateMachine mStateMachine;
    private final ISystemUiWindowsControlInterface mHmiDisplayModeController;

    public IsmAbstractState(
            IIsmStateMachine stateMachine,
            ISystemUiWindowsControlInterface hmiDisplayModeController) {
        mStateMachine = stateMachine;
        mHmiDisplayModeController = hmiDisplayModeController;
    }

    protected void transitionTo(Class<? extends IIsmFsmState> targetStateClass) {
        mStateMachine.transitionTo(targetStateClass);
    }

    protected IIsmFsmContext getContext() {
        return mStateMachine.getContext();
    }

    @Override
    public void onEnter() {}

    @Override
    public void onExit() {}

    @Override
    public String stateName() {
        return this.getClass().getSimpleName();
    }

    @Override
    public void onPblMode() {}

    @Override
    public void onAntitheftOrUserOn() {}

    @Override
    public void onSystemStateIdle() {}

    @Override
    public void onFullHmiDisplayed() {}

    @Override
    public void onSplashScreenDisplayEnd() {}

    @Override
    public void onStartupAnimationDisplayed() {}

    @Override
    public void onAppStart() {}

    @Override
    public void onAppStop() {
        transitionTo(WaitAppResume.class);
    }

    @Override
    public void onAppRestart() {}

    @Override
    public void onAppResume() {}

    @Override
    public void onShowBlackScreen(boolean status) {
        mHmiDisplayModeController.showBlackScreen(status);
    }

    @Override
    public void onHideBlackScreen(boolean screenOffStatus) {
        mHmiDisplayModeController.hideBlackScreen(screenOffStatus);
    }

    @Override
    public void onRemoveBlackScreen(boolean screenOffStatus) {
        mHmiDisplayModeController.hideBlackScreen(screenOffStatus);
    }

    @Override
    public void onReadyToDisplayFullHmi() {}

    @Override
    public void onBlackScreenIsDisplayed() {}

    @Override
    public void onBlackScreenDateAndTimeDisplayed() {}

    @Override
    public void onShutdownScreenDisplayEnd() {}

    @Override
    public void onDriverDoorClosed() {}

    @Override
    public void onLkFinish() {}
}
