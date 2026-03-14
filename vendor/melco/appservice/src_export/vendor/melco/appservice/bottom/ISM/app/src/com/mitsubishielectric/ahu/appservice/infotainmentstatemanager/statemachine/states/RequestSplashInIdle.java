/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.states;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmiblackscreencontrol.ISplashBlackScreenDisabler;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmimodecontrol.processor.IHmiModeCommandSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmimodecontrol.processor.ISystemUiWindowsControlInterface;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.IIsmStateMachine;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.IsmAbstractState;

public class RequestSplashInIdle extends IsmAbstractState {
    private final ISystemUiWindowsControlInterface mHmiDisplayModeController;
    private final IHmiModeCommandSender mHmiModeCommandSender;
    private final ISplashBlackScreenDisabler mSplashBlackScreenDisabler;

    public RequestSplashInIdle(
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
        mHmiDisplayModeController.showAnimation(false, true);
    }

    @Override
    public void onAntitheftOrUserOn() {
        mSplashBlackScreenDisabler.splashScreenStatusChanged(false);
        transitionTo(RequestSplashInUserOn.class);
    }

    @Override
    public void onSystemStateIdle() {
        mHmiModeCommandSender.sendSplashScreenCommand();
    }

    @Override
    public void onSplashScreenDisplayEnd() {
        mSplashBlackScreenDisabler.splashScreenStatusChanged(false);
        mHmiModeCommandSender.sendBlackScreenCommand(true);
        getContext().setSplashScreenDisplayEndNotificationReceived(true);
        transitionTo(ReadyToDisplayFullHmi.class);
    }

    @Override
    public void onShowBlackScreen(boolean screenOffStatus) {
        super.onShowBlackScreen(screenOffStatus);
        if (!screenOffStatus) {
            mSplashBlackScreenDisabler.splashScreenStatusChanged(false);
            transitionTo(HideSplashRequestedInIdle.class);
        }
    }

    @Override
    public void onHideBlackScreen(boolean status) {
        super.onHideBlackScreen(status);
        mHmiModeCommandSender.sendSplashScreenCommand();
    }

    @Override
    public void onRemoveBlackScreen(boolean status) {
        super.onRemoveBlackScreen(status);
        mHmiModeCommandSender.sendSplashScreenCommand();
    }
}
