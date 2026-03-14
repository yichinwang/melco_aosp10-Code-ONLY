/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.states;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmiblackscreencontrol.ISplashBlackScreenDisabler;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmimodecontrol.processor.IHmiModeCommandSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmimodecontrol.processor.ISystemUiWindowsControlInterface;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.IIsmFsmContext;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.IIsmStateMachine;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;

@RunWith(MockitoJUnitRunner.class)
public class RequestSplashInIdleTest {
    @Mock private IIsmStateMachine mIIsmStateMachineMock;

    @Mock private ISystemUiWindowsControlInterface mHmiDisplayModeControllerMock;

    @Mock private IHmiModeCommandSender mHmiModeCommandSenderMock;

    @Mock private IIsmFsmContext mIIsmFsmContextMock;

    @Mock private ISplashBlackScreenDisabler mSplashBlackScreenDisablerMock;

    @InjectMocks private RequestSplashInIdle mRequestSplashInIdle;

    @Test
    public void onEnter() {
        mRequestSplashInIdle.onEnter();

        verify(mHmiDisplayModeControllerMock).showAnimation(false, true);
    }

    @Test
    public void onAntitheftOrUserOn() {
        mRequestSplashInIdle.onAntitheftOrUserOn();

        verify(mSplashBlackScreenDisablerMock).splashScreenStatusChanged(false);
        verify(mIIsmStateMachineMock).transitionTo(RequestSplashInUserOn.class);
    }

    @Test
    public void onSystemStateIdle() {
        mRequestSplashInIdle.onSystemStateIdle();

        verify(mHmiModeCommandSenderMock).sendSplashScreenCommand();
    }

    @Test
    public void onSplashScreenDisplayEnd() {
        PowerMockito.when(mIIsmStateMachineMock.getContext()).thenReturn(mIIsmFsmContextMock);

        mRequestSplashInIdle.onSplashScreenDisplayEnd();

        verify(mSplashBlackScreenDisablerMock).splashScreenStatusChanged(false);
        verify(mHmiModeCommandSenderMock).sendBlackScreenCommand(true);
        verify(mIIsmStateMachineMock).transitionTo(ReadyToDisplayFullHmi.class);
    }

    @Test
    public void onBlackScreenHidden() {
        mRequestSplashInIdle.onHideBlackScreen(false);
        verify(mHmiModeCommandSenderMock).sendSplashScreenCommand();
    }

    @Test
    public void onBlackScreenRemoved() {
        mRequestSplashInIdle.onRemoveBlackScreen(false);
        verify(mHmiModeCommandSenderMock).sendSplashScreenCommand();
    }

    @Test
    public void onBlackScreenRequestedScreenOffActive() {
        mRequestSplashInIdle.onShowBlackScreen(true);
        verifyZeroInteractions(mHmiModeCommandSenderMock);
        verifyZeroInteractions(mIIsmStateMachineMock);
    }

    @Test
    public void onBlackScreenRequestedScreenOffNotActive() {
        mRequestSplashInIdle.onShowBlackScreen(false);
        verify(mSplashBlackScreenDisablerMock).splashScreenStatusChanged(false);
        verify(mIIsmStateMachineMock).transitionTo(HideSplashRequestedInIdle.class);
    }
}
