/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.antitheftControl.IHmiIntentListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuComSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuCommandFactory;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmiblackscreencontrol.IBlackScreenHideNotificationListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmiblackscreencontrol.ILkFinishedNotificationListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmiblackscreencontrol.IResumeSplashBlackScreenDisabler;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmiblackscreencontrol.ISplashBlackScreenDisabler;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmimodecontrol.processor.IHmiModeCommandSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmimodecontrol.processor.ISystemUiWindowsControlInterface;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ignition.IIgnitionCounter;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.states.DisplayFullHmi;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.states.HideSplashRequestedInIdle;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.states.HideSplashRequestedInUserOn;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.states.ReadyToDisplayFullHmi;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.states.ReadyToDisplaySplash;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.states.ReadyToDisplayStartupAnimation;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.states.RequestDoorStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.states.RequestFullHmi;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.states.RequestSplashInIdle;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.states.RequestSplashInUserOn;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.states.RequestStartupAnimationInIdle;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.states.RequestStartupAnimationInUserOff;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.states.RequestStartupAnimationInUserOn;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.states.WaitAppResume;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.states.WaitLkFinish;

public class IsmStateFactoryConfig {
    private final IsmStateFactory mIsmStateFactory;

    private ISystemUiWindowsControlInterface mHmiDisplayModeController;
    private IBlackScreenHideNotificationListener mHmiBlackScreenController;
    private IHmiModeCommandSender mHmiModeCommandSender;
    private IIgnitionCounter mIgnitionCounter;
    private IHmiIntentListener mAntitheftControlProcessor;
    private ISplashBlackScreenDisabler mSplashBlackScreenDisabler;
    private IResumeSplashBlackScreenDisabler mResumeSplashBlackScreenDisabler;
    private ICpuComSender mCpuComSender;
    private ICpuCommandFactory mCpuCommandFactory;
    private ILkFinishedNotificationListener mLkFinishHandler;

    public IsmStateFactoryConfig(IsmStateFactory ismStateFactory) {
        mIsmStateFactory = ismStateFactory;
    }

    private boolean checkConfigState() {
        return mHmiDisplayModeController == null
                || mHmiBlackScreenController == null
                || mHmiModeCommandSender == null
                || mIgnitionCounter == null
                || mAntitheftControlProcessor == null
                || mSplashBlackScreenDisabler == null
                || mResumeSplashBlackScreenDisabler == null
                || mCpuComSender == null
                || mCpuCommandFactory == null
                || mLkFinishHandler == null;
    }

    public IsmStateFactoryConfig use(ISystemUiWindowsControlInterface hmiDisplayModeController) {
        mHmiDisplayModeController = hmiDisplayModeController;
        return this;
    }

    public IsmStateFactoryConfig use(
            IBlackScreenHideNotificationListener hmiBlackScreenController) {
        mHmiBlackScreenController = hmiBlackScreenController;
        return this;
    }

    public IsmStateFactoryConfig use(IHmiModeCommandSender hmiModeCommandSender) {
        mHmiModeCommandSender = hmiModeCommandSender;
        return this;
    }

    public IsmStateFactoryConfig use(IIgnitionCounter ignitionCounter) {
        mIgnitionCounter = ignitionCounter;
        return this;
    }

    public IsmStateFactoryConfig use(IHmiIntentListener antitheftControlProcessor) {
        mAntitheftControlProcessor = antitheftControlProcessor;
        return this;
    }

    public IsmStateFactoryConfig use(ISplashBlackScreenDisabler splashBlackScreenDisabler) {
        mSplashBlackScreenDisabler = splashBlackScreenDisabler;
        return this;
    }

    public IsmStateFactoryConfig use(
            IResumeSplashBlackScreenDisabler resumeSplashBlackScreenDisabler) {
        mResumeSplashBlackScreenDisabler = resumeSplashBlackScreenDisabler;
        return this;
    }

    public IsmStateFactoryConfig use(ICpuComSender cpuComSender) {
        mCpuComSender = cpuComSender;
        return this;
    }

    public IsmStateFactoryConfig use(ICpuCommandFactory cpuCommandFactory) {
        mCpuCommandFactory = cpuCommandFactory;
        return this;
    }

    public IsmStateFactoryConfig use(ILkFinishedNotificationListener lkFinishHandler) {
        mLkFinishHandler = lkFinishHandler;
        return this;
    }

    public void doConfig() {
        if (checkConfigState()) {
            throw new IllegalStateException(
                    "ISM. IsmStateFactory config is not properly initialized!");
        }

        mIsmStateFactory.addCreator(
                DisplayFullHmi.class,
                (IIsmStateMachine sm) ->
                        new DisplayFullHmi(sm, mHmiDisplayModeController, mHmiModeCommandSender));
        mIsmStateFactory.addCreator(
                WaitAppResume.class,
                (IIsmStateMachine sm) ->
                        new WaitAppResume(sm, mHmiDisplayModeController, mLkFinishHandler));
        mIsmStateFactory.addCreator(
                WaitLkFinish.class,
                (IIsmStateMachine sm) -> new WaitLkFinish(sm, mHmiDisplayModeController));
        mIsmStateFactory.addCreator(
                ReadyToDisplayFullHmi.class,
                (IIsmStateMachine sm) ->
                        new ReadyToDisplayFullHmi(
                                sm,
                                mHmiDisplayModeController,
                                mHmiBlackScreenController,
                                mLkFinishHandler));
        mIsmStateFactory.addCreator(
                ReadyToDisplayStartupAnimation.class,
                (IIsmStateMachine sm) ->
                        new ReadyToDisplayStartupAnimation(
                                sm, mLkFinishHandler, mHmiDisplayModeController));
        mIsmStateFactory.addCreator(
                RequestFullHmi.class,
                (IIsmStateMachine sm) ->
                        new RequestFullHmi(
                                sm,
                                mHmiDisplayModeController,
                                mIgnitionCounter,
                                mHmiModeCommandSender,
                                mAntitheftControlProcessor,
                                mLkFinishHandler));
        mIsmStateFactory.addCreator(
                RequestStartupAnimationInUserOn.class,
                (IIsmStateMachine sm) ->
                        new RequestStartupAnimationInUserOn(
                                sm,
                                mHmiDisplayModeController,
                                mIgnitionCounter,
                                mHmiModeCommandSender,
                                mLkFinishHandler));
        mIsmStateFactory.addCreator(
                RequestSplashInUserOn.class,
                (IIsmStateMachine sm) ->
                        new RequestSplashInUserOn(
                                sm,
                                mHmiDisplayModeController,
                                mIgnitionCounter,
                                mHmiModeCommandSender));
        mIsmStateFactory.addCreator(
                HideSplashRequestedInUserOn.class,
                (IIsmStateMachine sm) ->
                        new HideSplashRequestedInUserOn(
                                sm,
                                mHmiDisplayModeController,
                                mHmiModeCommandSender,
                                mIgnitionCounter));
        mIsmStateFactory.addCreator(
                HideSplashRequestedInIdle.class,
                (IIsmStateMachine sm) ->
                        new HideSplashRequestedInIdle(
                                sm,
                                mHmiDisplayModeController,
                                mHmiModeCommandSender,
                                mSplashBlackScreenDisabler));
        mIsmStateFactory.addCreator(
                RequestStartupAnimationInIdle.class,
                (IIsmStateMachine sm) ->
                        new RequestStartupAnimationInIdle(
                                sm,
                                mHmiDisplayModeController,
                                mHmiModeCommandSender,
                                mSplashBlackScreenDisabler,
                                mLkFinishHandler));
        mIsmStateFactory.addCreator(
                RequestSplashInIdle.class,
                (IIsmStateMachine sm) ->
                        new RequestSplashInIdle(
                                sm,
                                mHmiDisplayModeController,
                                mHmiModeCommandSender,
                                mSplashBlackScreenDisabler));
        mIsmStateFactory.addCreator(
                RequestDoorStatus.class,
                (IIsmStateMachine sm) ->
                        new RequestDoorStatus(
                                sm,
                                mCpuComSender,
                                mCpuCommandFactory,
                                mHmiModeCommandSender,
                                mSplashBlackScreenDisabler,
                                mHmiDisplayModeController));
        mIsmStateFactory.addCreator(
                RequestStartupAnimationInUserOff.class,
                (IIsmStateMachine sm) ->
                        new RequestStartupAnimationInUserOff(
                                sm,
                                mHmiDisplayModeController,
                                mHmiModeCommandSender,
                                mResumeSplashBlackScreenDisabler));
        mIsmStateFactory.addCreator(
                ReadyToDisplaySplash.class,
                (IIsmStateMachine sm) ->
                        new ReadyToDisplaySplash(
                                sm, mHmiDisplayModeController, mHmiModeCommandSender));
    }
}
