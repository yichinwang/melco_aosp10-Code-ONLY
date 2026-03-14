/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.states;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmiblackscreencontrol.ISplashBlackScreenDisabler;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmimodecontrol.processor.IHmiModeCommandSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmimodecontrol.processor.ISystemUiWindowsControlInterface;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.IIsmStateMachine;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.IsmAbstractState;

public final class HideSplashRequestedInIdle extends IsmAbstractState {
    private final ISystemUiWindowsControlInterface mHmiDisplayModeController;
    private final IHmiModeCommandSender mHmiModeCommandSender;
    private final ISplashBlackScreenDisabler mSplashBlackScreenDisabler;

    public HideSplashRequestedInIdle(
            IIsmStateMachine stateMachine,
            ISystemUiWindowsControlInterface hmiDisplayModeController,
            IHmiModeCommandSender hmiModeCommandSender,
            ISplashBlackScreenDisabler splashBlackScreenDisabler) {
        super(stateMachine, hmiDisplayModeController);
        mHmiDisplayModeController = hmiDisplayModeController;
        mHmiModeCommandSender = hmiModeCommandSender;
        mSplashBlackScreenDisabler = splashBlackScreenDisabler;
    }

    @Override
    public void onEnter() {
        mHmiDisplayModeController.hideFullHmi();
    }

    @Override
    public void onHideBlackScreen(boolean screenOffStatus) {
        super.onHideBlackScreen(screenOffStatus);
        if (getContext().getSystemStateIdle()) {
            mHmiModeCommandSender.sendSplashScreenCommand();
            mSplashBlackScreenDisabler.splashScreenStatusChanged(true);
            transitionTo(RequestSplashInIdle.class);
        } else if (getContext().getUserStatus()) {
            mHmiModeCommandSender.sendSplashScreenCommand();
            transitionTo(RequestSplashInUserOn.class);
        }
    }

    @Override
    public void onSystemStateIdle() {
        mHmiModeCommandSender.sendSplashScreenCommand();
        mSplashBlackScreenDisabler.splashScreenStatusChanged(true);
        transitionTo(RequestSplashInIdle.class);
    }

    @Override
    public void onAntitheftOrUserOn() {
        mHmiModeCommandSender.sendSplashScreenCommand();
        transitionTo(RequestSplashInUserOn.class);
    }

    @Override
    public void onRemoveBlackScreen(boolean screenOffStatus) {
        super.onRemoveBlackScreen(screenOffStatus);
        mHmiModeCommandSender.sendSplashScreenCommand();
        transitionTo(RequestSplashInUserOn.class);
    }

    @Override
    public void onSplashScreenDisplayEnd() {
        getContext().setSplashScreenDisplayEndNotificationReceived(true);
        transitionTo(ReadyToDisplayFullHmi.class);
    }
}
