/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.states;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuComSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuCommandFactory;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmiblackscreencontrol.ISplashBlackScreenDisabler;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmimodecontrol.processor.IHmiModeCommandSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmimodecontrol.processor.ISystemUiWindowsControlInterface;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.IIsmStateMachine;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.IsmAbstractState;

public class RequestDoorStatus extends IsmAbstractState {
    private final ICpuComSender mCpuComSender;
    private final ICpuCommandFactory mCpuCommandFactory;
    private final IHmiModeCommandSender mHmiModeCommandSender;
    private final ISplashBlackScreenDisabler mSplashBlackScreenDisabler;

    public RequestDoorStatus(
            IIsmStateMachine stateMachine,
            ICpuComSender cpuComSender,
            ICpuCommandFactory cpuCommandFactory,
            IHmiModeCommandSender hmiModeCommandSender,
            ISplashBlackScreenDisabler splashBlackScreenDisabler,
            ISystemUiWindowsControlInterface hmiDisplayModeController) {
        super(stateMachine, hmiDisplayModeController);
        mCpuComSender = cpuComSender;
        mCpuCommandFactory = cpuCommandFactory;
        mHmiModeCommandSender = hmiModeCommandSender;
        mSplashBlackScreenDisabler = splashBlackScreenDisabler;
    }

    @Override
    public void onEnter() {
        mCpuComSender.sendCommand(mCpuCommandFactory.createDoorStatusGetRequestCommand());
    }

    @Override
    public void onDriverDoorClosed() {
        transitionTo(RequestStartupAnimationInUserOff.class);
    }

    @Override
    public void onAntitheftOrUserOn() {
        mHmiModeCommandSender.sendSplashScreenCommand();
        transitionTo(RequestSplashInUserOn.class);
    }

    @Override
    public void onSystemStateIdle() {
        mHmiModeCommandSender.sendSplashScreenCommand();
        mSplashBlackScreenDisabler.splashScreenStatusChanged(true);
        transitionTo(RequestSplashInIdle.class);
    }
}
