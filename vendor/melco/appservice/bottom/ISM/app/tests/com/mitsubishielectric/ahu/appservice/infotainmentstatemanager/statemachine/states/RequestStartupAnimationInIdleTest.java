/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.states;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmiblackscreencontrol.ILkFinishedNotificationListener;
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
public class RequestStartupAnimationInIdleTest {
    @Mock private IIsmStateMachine mIIsmStateMachineMock;

    @Mock private ISystemUiWindowsControlInterface mHmiDisplayModeControllerMock;

    @Mock private IHmiModeCommandSender mHmiModeCommandSenderMock;

    @Mock private IIsmFsmContext mIIsmFsmContextMock;

    @Mock private ISplashBlackScreenDisabler mSplashBlackScreenDisablerMock;

    @Mock private ILkFinishedNotificationListener mLkFinishHandlerMock;

    @InjectMocks private RequestStartupAnimationInIdle mRequestStartupAnimationInIdle;

    @Test
    public void onEnterLkFinishNotProcessed() {
        PowerMockito.when(mIIsmStateMachineMock.getContext()).thenReturn(mIIsmFsmContextMock);
        PowerMockito.when(mIIsmFsmContextMock.getLkFinishProcessed()).thenReturn(false);
        mRequestStartupAnimationInIdle.onEnter();

        verify(mSplashBlackScreenDisablerMock).splashScreenStatusChanged(true);
        verify(mHmiDisplayModeControllerMock).showAnimation(true, true);
        verify(mHmiModeCommandSenderMock).sendSplashScreenCommand();

        verify(mIIsmFsmContextMock).getLkFinishProcessed();
        verify(mLkFinishHandlerMock).onLkFinished();
        verify(mIIsmFsmContextMock).setLkFinishProcessed();
    }

    @Test
    public void onEnterLkFinishProcessed() {
        PowerMockito.when(mIIsmStateMachineMock.getContext()).thenReturn(mIIsmFsmContextMock);
        PowerMockito.when(mIIsmFsmContextMock.getLkFinishProcessed()).thenReturn(true);
        mRequestStartupAnimationInIdle.onEnter();

        verify(mSplashBlackScreenDisablerMock).splashScreenStatusChanged(true);
        verify(mHmiDisplayModeControllerMock).showAnimation(true, true);
        verify(mHmiModeCommandSenderMock).sendSplashScreenCommand();

        verify(mIIsmFsmContextMock).getLkFinishProcessed();
        verifyZeroInteractions(mLkFinishHandlerMock);
    }

    @Test
    public void onSplashScreenDisplayEnd() {
        PowerMockito.when(mIIsmStateMachineMock.getContext()).thenReturn(mIIsmFsmContextMock);

        mRequestStartupAnimationInIdle.onSplashScreenDisplayEnd();

        verify(mSplashBlackScreenDisablerMock).splashScreenStatusChanged(false);
        verify(mHmiModeCommandSenderMock).sendBlackScreenCommand(true);
        verify(mIIsmStateMachineMock).transitionTo(ReadyToDisplayFullHmi.class);
    }

    @Test
    public void onAntitheftOrUserOn() {
        mRequestStartupAnimationInIdle.onAntitheftOrUserOn();

        verify(mSplashBlackScreenDisablerMock).splashScreenStatusChanged(false);
        verify(mIIsmStateMachineMock).transitionTo(RequestStartupAnimationInUserOn.class);
    }

    @Test
    public void onSystemStateIdle() {
        mRequestStartupAnimationInIdle.onSystemStateIdle();

        verify(mHmiModeCommandSenderMock).sendSplashScreenCommand();
    }

    @Test
    public void onStartupAnimationDisplayed() {
        mRequestStartupAnimationInIdle.onStartupAnimationDisplayed();

        verify(mIIsmStateMachineMock).transitionTo(RequestSplashInIdle.class);
    }

    @Test
    public void onShowBlackScreenScreenOffNotActive() {
        mRequestStartupAnimationInIdle.onShowBlackScreen(false);

        verify(mIIsmStateMachineMock).transitionTo(HideSplashRequestedInIdle.class);
    }

    @Test
    public void onShowBlackScreenScreenOffActive() {
        mRequestStartupAnimationInIdle.onShowBlackScreen(true);

        verifyZeroInteractions(mIIsmStateMachineMock);
    }

    @Test
    public void onHideBlackScreen() {
        mRequestStartupAnimationInIdle.onHideBlackScreen(false);

        verify(mHmiModeCommandSenderMock).sendSplashScreenCommand();
    }

    @Test
    public void onRemoveBlackScreen() {
        mRequestStartupAnimationInIdle.onRemoveBlackScreen(false);

        verify(mHmiModeCommandSenderMock).sendSplashScreenCommand();
    }
}
