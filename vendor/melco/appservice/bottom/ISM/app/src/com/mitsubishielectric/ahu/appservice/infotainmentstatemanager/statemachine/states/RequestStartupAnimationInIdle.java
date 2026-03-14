/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.states;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmiblackscreencontrol.ILkFinishedNotificationListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmiblackscreencontrol.ISplashBlackScreenDisabler;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmimodecontrol.processor.IHmiModeCommandSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmimodecontrol.processor.ISystemUiWindowsControlInterface;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.IIsmStateMachine;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.IsmAbstractState;

public class RequestStartupAnimationInIdle extends IsmAbstractState {
    private final ISystemUiWindowsControlInterface mHmiDisplayModeController;
    private final IHmiModeCommandSender mHmiModeCommandSender;
    private final ISplashBlackScreenDisabler mSplashBlackScreenDisabler;
    private final ILkFinishedNotificationListener mLkFinishHandler;

    public RequestStartupAnimationInIdle(
            IIsmStateMachine stateMachine,
            ISystemUiWindowsControlInterface hmiDisplayModeController,
            IHmiModeCommandSender hmiModeCommandSender,
            ISplashBlackScreenDisabler splashBlackScreenDisabler,
            ILkFinishedNotificationListener lkFinishHandler) {
        super(stateMachine, hmiDisplayModeController);
        mHmiDisplayModeController = hmiDisplayModeController;
        mHmiModeCommandSender = hmiModeCommandSender;
        mSplashBlackScreenDisabler = splashBlackScreenDisabler;
        mLkFinishHandler = lkFinishHandler;
    }

    @Override
    public void onEnter() {
        mSplashBlackScreenDisabler.splashScreenStatusChanged(true);
        mHmiDisplayModeController.showAnimation(true, true);
        mHmiModeCommandSender.sendSplashScreenCommand();
        checkAndProcessLkFinish();
    }

    @Override
    public void onSplashScreenDisplayEnd() {
        getContext().setSplashScreenDisplayEndNotificationReceived(true);
        mSplashBlackScreenDisabler.splashScreenStatusChanged(false);
        mHmiModeCommandSender.sendBlackScreenCommand(true);
        transitionTo(ReadyToDisplayFullHmi.class);
    }

    @Override
    public void onAntitheftOrUserOn() {
        mSplashBlackScreenDisabler.splashScreenStatusChanged(false);
        transitionTo(RequestStartupAnimationInUserOn.class);
    }

    @Override
    public void onSystemStateIdle() {
        mHmiModeCommandSender.sendSplashScreenCommand();
    }

    @Override
    public void onStartupAnimationDisplayed() {
        transitionTo(RequestSplashInIdle.class);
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

    private void checkAndProcessLkFinish() {
        if (!getContext().getLkFinishProcessed()) {
            mLkFinishHandler.onLkFinished();
            getContext().setLkFinishProcessed();
        }
    }
}
