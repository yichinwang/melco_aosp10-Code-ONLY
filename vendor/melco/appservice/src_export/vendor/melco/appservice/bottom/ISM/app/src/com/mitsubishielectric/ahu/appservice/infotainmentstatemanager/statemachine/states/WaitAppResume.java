/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.states;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmiblackscreencontrol.ILkFinishedNotificationListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmimodecontrol.processor.ISystemUiWindowsControlInterface;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.IIsmStateMachine;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.IsmAbstractState;

public class WaitAppResume extends IsmAbstractState {
    private final ISystemUiWindowsControlInterface mHmiDisplayModeController;
    private final ILkFinishedNotificationListener mLkFinishHandler;

    public WaitAppResume(
            IIsmStateMachine stateMachine,
            ISystemUiWindowsControlInterface hmiDisplayModeController,
            ILkFinishedNotificationListener lkFinishHandler) {
        super(stateMachine, hmiDisplayModeController);
        mHmiDisplayModeController = hmiDisplayModeController;
        mLkFinishHandler = lkFinishHandler;
    }

    @Override
    public void onEnter() {
        mHmiDisplayModeController.resetHmiMode();
        getContext().setDisclaimerShown(false);
        checkAndProcessLkFinish();
    }

    @Override
    public void onAppResume() {
        getContext().setSplashScreenDisplayEndNotificationReceived(false);
        transitionTo(RequestDoorStatus.class);
    }

    @Override
    public void onAppRestart() {
        if (getContext().getSplashScreenDisplayEndNotificationReceived()) {
            getContext().setDisclaimerShown(true);
            transitionTo(ReadyToDisplayFullHmi.class);
        } else {
            transitionTo(ReadyToDisplaySplash.class);
        }
    }

    private void checkAndProcessLkFinish() {
        if (!getContext().getLkFinishProcessed()) {
            mLkFinishHandler.onLkFinished();
            getContext().setLkFinishProcessed();
        }
    }
}
