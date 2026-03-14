/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.states;

import static org.mockito.Mockito.verify;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmiblackscreencontrol.IResumeSplashBlackScreenDisabler;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmimodecontrol.processor.IHmiModeCommandSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmimodecontrol.processor.ISystemUiWindowsControlInterface;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.IIsmStateMachine;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class RequestStartupAnimationInUserOffTest {
    @Mock private IIsmStateMachine mIIsmStateMachineMock;

    @Mock private ISystemUiWindowsControlInterface mHmiDisplayModeControllerMock;

    @Mock private IHmiModeCommandSender mHmiModeCommandSenderMock;

    @Mock private IResumeSplashBlackScreenDisabler mSplashBlackScreenDisablerMock;

    @InjectMocks private RequestStartupAnimationInUserOff mRequestStartupAnimationInUserOff;

    @Test
    public void onEnter() {
        mRequestStartupAnimationInUserOff.onEnter();

        verify(mSplashBlackScreenDisablerMock).splashScreenStatusChanged(true);
        verify(mHmiDisplayModeControllerMock).showAnimation(true, false);
        verify(mHmiModeCommandSenderMock).sendSplashScreenCommand();
    }

    @Test
    public void onStartupAnimationDisplayed() {
        mRequestStartupAnimationInUserOff.onStartupAnimationDisplayed();

        verify(mSplashBlackScreenDisablerMock).splashScreenStatusChanged(false);
        verify(mHmiModeCommandSenderMock).sendBlackScreenCommand(true);
        verify(mIIsmStateMachineMock).transitionTo(ReadyToDisplaySplash.class);
    }

    @Test
    public void onAntitheftOrUserOn() {
        mRequestStartupAnimationInUserOff.onAntitheftOrUserOn();

        verify(mSplashBlackScreenDisablerMock).splashScreenStatusChanged(false);
        verify(mHmiModeCommandSenderMock).sendSplashScreenCommand();
        verify(mIIsmStateMachineMock).transitionTo(RequestSplashInUserOn.class);
    }

    @Test
    public void onSystemStateIdle() {
        mRequestStartupAnimationInUserOff.onSystemStateIdle();

        verify(mHmiModeCommandSenderMock).sendSplashScreenCommand();
        verify(mIIsmStateMachineMock).transitionTo(RequestSplashInIdle.class);
    }
}
