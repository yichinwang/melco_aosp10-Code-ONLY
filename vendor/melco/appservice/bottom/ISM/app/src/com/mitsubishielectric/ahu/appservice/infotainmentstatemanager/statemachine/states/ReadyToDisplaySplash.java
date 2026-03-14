/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.states;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmimodecontrol.processor.IHmiModeCommandSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmimodecontrol.processor.ISystemUiWindowsControlInterface;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.IIsmStateMachine;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.IsmAbstractState;

public class ReadyToDisplaySplash extends IsmAbstractState {
    private final ISystemUiWindowsControlInterface mHmiDisplayModeController;
    private final IHmiModeCommandSender mHmiModeCommandSender;

    public ReadyToDisplaySplash(
            IIsmStateMachine stateMachine,
            ISystemUiWindowsControlInterface hmiDisplayModeController,
            IHmiModeCommandSender hmiModeCommandSender) {
        super(stateMachine, hmiDisplayModeController);
        mHmiDisplayModeController = hmiDisplayModeController;
        mHmiModeCommandSender = hmiModeCommandSender;
    }

    @Override
    public void onEnter() {
        mHmiModeCommandSender.sendBlackScreenCommand(true);
        mHmiDisplayModeController.hideFullHmi();
    }

    @Override
    public void onAntitheftOrUserOn() {
        mHmiModeCommandSender.sendSplashScreenCommand();
        transitionTo(RequestSplashInUserOn.class);
    }

    @Override
    public void onSystemStateIdle() {
        mHmiModeCommandSender.sendSplashScreenCommand();
        transitionTo(RequestSplashInIdle.class);
    }
}
