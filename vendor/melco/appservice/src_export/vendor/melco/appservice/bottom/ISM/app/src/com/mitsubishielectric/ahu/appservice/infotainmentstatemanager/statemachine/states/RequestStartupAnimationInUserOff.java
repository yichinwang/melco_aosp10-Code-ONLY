/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.states;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmiblackscreencontrol.IResumeSplashBlackScreenDisabler;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmimodecontrol.processor.IHmiModeCommandSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmimodecontrol.processor.ISystemUiWindowsControlInterface;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.IIsmStateMachine;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.IsmAbstractState;

public class RequestStartupAnimationInUserOff extends IsmAbstractState {
    private final ISystemUiWindowsControlInterface mHmiDisplayModeController;
    private final IHmiModeCommandSender mHmiModeCommandSender;
    private final IResumeSplashBlackScreenDisabler mSplashBlackScreenDisabler;

    public RequestStartupAnimationInUserOff(
            IIsmStateMachine stateMachine,
            ISystemUiWindowsControlInterface hmiDisplayModeController,
            IHmiModeCommandSender hmiModeCommandSender,
            IResumeSplashBlackScreenDisabler splashBlackScreenDisabler) {
        super(stateMachine, hmiDisplayModeController);
        mHmiDisplayModeController = hmiDisplayModeController;
        mHmiModeCommandSender = hmiModeCommandSender;
        mSplashBlackScreenDisabler = splashBlackScreenDisabler;
    }

    @Override
    public void onEnter() {
        mSplashBlackScreenDisabler.splashScreenStatusChanged(true);
        mHmiDisplayModeController.showAnimation(true, false);
        mHmiModeCommandSender.sendSplashScreenCommand();
    }

    @Override
    public void onStartupAnimationDisplayed() {
        mSplashBlackScreenDisabler.splashScreenStatusChanged(false);
        mHmiModeCommandSender.sendBlackScreenCommand(true);
        transitionTo(ReadyToDisplaySplash.class);
    }

    @Override
    public void onAntitheftOrUserOn() {
        mSplashBlackScreenDisabler.splashScreenStatusChanged(false);
        mHmiModeCommandSender.sendSplashScreenCommand();
        transitionTo(RequestSplashInUserOn.class);
    }

    @Override
    public void onSystemStateIdle() {
        mHmiModeCommandSender.sendSplashScreenCommand();
        transitionTo(RequestSplashInIdle.class);
    }
}
