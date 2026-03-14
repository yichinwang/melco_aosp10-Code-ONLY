/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.states;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmimodecontrol.processor.IHmiModeCommandSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmimodecontrol.processor.ISystemUiWindowsControlInterface;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.IIsmStateMachine;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.IsmAbstractState;

public class DisplayFullHmi extends IsmAbstractState {
    private final ISystemUiWindowsControlInterface mHmiDisplayModeController;
    private final IHmiModeCommandSender mHmiModeCommandSender;

    public DisplayFullHmi(
            IIsmStateMachine stateMachine,
            ISystemUiWindowsControlInterface hmiDisplayModeController,
            IHmiModeCommandSender hmiModeCommandSender) {
        super(stateMachine, hmiDisplayModeController);
        mHmiDisplayModeController = hmiDisplayModeController;
        mHmiModeCommandSender = hmiModeCommandSender;
    }

    @Override
    public void onEnter() {
        mHmiDisplayModeController.showFullHmi(false, false, false);
    }

    @Override
    public void onFullHmiDisplayed() {
        mHmiModeCommandSender.sendBlackScreenCommand(false);
    }
}
