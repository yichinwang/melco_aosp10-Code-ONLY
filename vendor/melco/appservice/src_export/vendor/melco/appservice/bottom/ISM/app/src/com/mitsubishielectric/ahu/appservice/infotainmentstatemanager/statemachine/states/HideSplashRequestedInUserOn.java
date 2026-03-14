/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.states;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmimodecontrol.processor.IHmiModeCommandSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmimodecontrol.processor.ISystemUiWindowsControlInterface;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ignition.IIgnitionCounter;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.IIsmStateMachine;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.IsmAbstractState;

public final class HideSplashRequestedInUserOn extends IsmAbstractState {
    private final ISystemUiWindowsControlInterface mHmiDisplayModeController;
    private final IHmiModeCommandSender mHmiModeCommandSender;
    private final IIgnitionCounter mIgnitionCounter;

    public HideSplashRequestedInUserOn(
            IIsmStateMachine stateMachine,
            ISystemUiWindowsControlInterface hmiDisplayModeController,
            IHmiModeCommandSender hmiModeCommandSender,
            IIgnitionCounter ignitionCounter) {
        super(stateMachine, hmiDisplayModeController);
        mHmiDisplayModeController = hmiDisplayModeController;
        mHmiModeCommandSender = hmiModeCommandSender;
        mIgnitionCounter = ignitionCounter;
    }

    @Override
    public void onEnter() {
        mHmiDisplayModeController.showFullHmi(false, false, false);
    }

    @Override
    public void onRemoveBlackScreen(boolean screenOffStatus) {
        final boolean isSplashNeeded =
                !getContext().getSplashScreenDisplayEndNotificationReceived();
        final boolean isDisclaimerNeeded =
                !getContext().getDisclaimerShown() && mIgnitionCounter.isDisclaimerEligible();
        mHmiDisplayModeController.hideBlackScreenAndRestoreSplash(
                screenOffStatus, isSplashNeeded, isDisclaimerNeeded);

        if (isSplashNeeded) {
            mHmiModeCommandSender.sendSplashScreenCommand();
            transitionTo(RequestSplashInUserOn.class);
        } else {
            transitionTo(RequestFullHmi.class);
        }
    }

    @Override
    public void onAntitheftOrUserOn() {
        final boolean isSplashNeeded =
                !getContext().getSplashScreenDisplayEndNotificationReceived();
        if (isSplashNeeded) {
            mHmiModeCommandSender.sendSplashScreenCommand();
            transitionTo(RequestSplashInUserOn.class);
        } else {
            transitionTo(RequestFullHmi.class);
        }
    }

    @Override
    public void onSplashScreenDisplayEnd() {
        getContext().setSplashScreenDisplayEndNotificationReceived(true);
    }
}
