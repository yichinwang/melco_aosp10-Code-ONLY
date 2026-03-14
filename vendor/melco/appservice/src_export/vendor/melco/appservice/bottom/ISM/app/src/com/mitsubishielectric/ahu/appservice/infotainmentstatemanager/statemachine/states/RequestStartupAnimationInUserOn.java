/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.states;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmiblackscreencontrol.ILkFinishedNotificationListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmimodecontrol.processor.IHmiModeCommandSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmimodecontrol.processor.ISystemUiWindowsControlInterface;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ignition.IIgnitionCounter;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.IIsmStateMachine;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.IsmAbstractState;

public class RequestStartupAnimationInUserOn extends IsmAbstractState {
    private final ISystemUiWindowsControlInterface mHmiDisplayModeController;
    private final IIgnitionCounter mIgnitionCounter;
    private final IHmiModeCommandSender mHmiModeCommandSender;
    private final ILkFinishedNotificationListener mLkFinishHandler;

    public RequestStartupAnimationInUserOn(
            IIsmStateMachine stateMachine,
            ISystemUiWindowsControlInterface hmiDisplayModeController,
            IIgnitionCounter ignitionCounter,
            IHmiModeCommandSender hmiModeCommandSender,
            ILkFinishedNotificationListener lkFinishHandler) {
        super(stateMachine, hmiDisplayModeController);
        mHmiDisplayModeController = hmiDisplayModeController;
        mIgnitionCounter = ignitionCounter;
        mHmiModeCommandSender = hmiModeCommandSender;
        mLkFinishHandler = lkFinishHandler;
    }

    @Override
    public void onEnter() {
        final boolean isDisclaimerNeeded =
                !getContext().getDisclaimerShown() && mIgnitionCounter.isDisclaimerEligible();
        mHmiDisplayModeController.showFullHmi(true, true, isDisclaimerNeeded);
        mHmiModeCommandSender.sendSplashScreenCommand();
        checkAndProcessLkFinish();
    }

    @Override
    public void onStartupAnimationDisplayed() {
        transitionTo(RequestSplashInUserOn.class);
    }

    @Override
    public void onSplashScreenDisplayEnd() {
        getContext().setSplashScreenDisplayEndNotificationReceived(true);
        transitionTo(RequestFullHmi.class);
    }

    @Override
    public void onFullHmiDisplayed() {
        mHmiModeCommandSender.sendBlackScreenCommand(false);
        transitionTo(DisplayFullHmi.class);
    }

    @Override
    public void onShowBlackScreen(boolean screenOffStatus) {
        super.onShowBlackScreen(screenOffStatus);
        if (!screenOffStatus) {
            transitionTo(HideSplashRequestedInUserOn.class);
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
