/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.states;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmiblackscreencontrol.ILkFinishedNotificationListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmimodecontrol.processor.IHmiModeCommandSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmimodecontrol.processor.ISystemUiWindowsControlInterface;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ignition.IIgnitionCounter;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.IIsmFsmContext;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.IIsmStateMachine;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;

@RunWith(MockitoJUnitRunner.class)
public class RequestStartupAnimationInUserOnTest {
    @Mock private IIsmStateMachine mIIsmStateMachineMock;

    @Mock private ISystemUiWindowsControlInterface mHmiDisplayModeControllerMock;

    @Mock private IIgnitionCounter mIgnitionCounterMock;

    @Mock private IHmiModeCommandSender mHmiModeCommandSenderMock;

    @Mock private IIsmFsmContext mIIsmFsmContextMock;

    @Mock private ILkFinishedNotificationListener mLkFinishHandlerMock;

    @InjectMocks private RequestStartupAnimationInUserOn mRequestStartupAnimationInUserOn;

    @Test
    public void onEnterDisclaimerNeeded() {
        PowerMockito.when(mIIsmStateMachineMock.getContext()).thenReturn(mIIsmFsmContextMock);
        PowerMockito.when(mIIsmFsmContextMock.getDisclaimerShown()).thenReturn(false);
        PowerMockito.when(mIgnitionCounterMock.isDisclaimerEligible()).thenReturn(true);

        mRequestStartupAnimationInUserOn.onEnter();

        verify(mHmiDisplayModeControllerMock).showFullHmi(true, true, true);
        verify(mHmiModeCommandSenderMock).sendSplashScreenCommand();
    }

    @Test
    public void onEnterDisclaimerNotNeeded() {
        PowerMockito.when(mIIsmStateMachineMock.getContext()).thenReturn(mIIsmFsmContextMock);
        PowerMockito.when(mIIsmFsmContextMock.getDisclaimerShown()).thenReturn(true);

        mRequestStartupAnimationInUserOn.onEnter();

        verify(mHmiDisplayModeControllerMock).showFullHmi(true, true, false);
        verify(mHmiModeCommandSenderMock).sendSplashScreenCommand();
    }

    @Test
    public void onEnterDisclaimerNeededButNotEligible() {
        PowerMockito.when(mIIsmStateMachineMock.getContext()).thenReturn(mIIsmFsmContextMock);
        PowerMockito.when(mIIsmFsmContextMock.getDisclaimerShown()).thenReturn(false);
        PowerMockito.when(mIgnitionCounterMock.isDisclaimerEligible()).thenReturn(false);

        mRequestStartupAnimationInUserOn.onEnter();

        verify(mHmiDisplayModeControllerMock).showFullHmi(true, true, false);
        verify(mHmiModeCommandSenderMock).sendSplashScreenCommand();
    }

    @Test
    public void onEnterLkFinishNotProcessed() {
        PowerMockito.when(mIIsmStateMachineMock.getContext()).thenReturn(mIIsmFsmContextMock);
        PowerMockito.when(mIIsmFsmContextMock.getLkFinishProcessed()).thenReturn(false);
        mRequestStartupAnimationInUserOn.onEnter();

        verify(mIIsmFsmContextMock).getLkFinishProcessed();
        verify(mLkFinishHandlerMock).onLkFinished();
        verify(mIIsmFsmContextMock).setLkFinishProcessed();
    }

    @Test
    public void onEnterLkFinishProcessed() {
        PowerMockito.when(mIIsmStateMachineMock.getContext()).thenReturn(mIIsmFsmContextMock);
        PowerMockito.when(mIIsmFsmContextMock.getLkFinishProcessed()).thenReturn(true);
        mRequestStartupAnimationInUserOn.onEnter();

        verify(mIIsmFsmContextMock).getLkFinishProcessed();
        verifyZeroInteractions(mLkFinishHandlerMock);
    }

    @Test
    public void onStartupAnimationDisplayed() {
        mRequestStartupAnimationInUserOn.onStartupAnimationDisplayed();

        verify(mIIsmStateMachineMock).transitionTo(RequestSplashInUserOn.class);
    }

    @Test
    public void onSplashScreenDisplayEnd() {
        PowerMockito.when(mIIsmStateMachineMock.getContext()).thenReturn(mIIsmFsmContextMock);

        mRequestStartupAnimationInUserOn.onSplashScreenDisplayEnd();

        verify(mIIsmStateMachineMock).transitionTo(RequestFullHmi.class);
    }

    @Test
    public void onFullHmiDisplayed() {
        mRequestStartupAnimationInUserOn.onFullHmiDisplayed();

        mHmiModeCommandSenderMock.sendBlackScreenCommand(false);
        verify(mIIsmStateMachineMock).transitionTo(DisplayFullHmi.class);
    }

    @Test
    public void onShowBlackScreenScreenOffNotActive() {
        mRequestStartupAnimationInUserOn.onShowBlackScreen(false);

        verify(mIIsmStateMachineMock).transitionTo(HideSplashRequestedInUserOn.class);
    }

    @Test
    public void onShowBlackScreenScreenOffActive() {
        mRequestStartupAnimationInUserOn.onShowBlackScreen(true);

        verifyZeroInteractions(mIIsmStateMachineMock);
    }

    @Test
    public void onHideBlackScreen() {
        mRequestStartupAnimationInUserOn.onHideBlackScreen(false);

        verify(mHmiModeCommandSenderMock).sendSplashScreenCommand();
    }

    @Test
    public void onRemoveBlackScreen() {
        mRequestStartupAnimationInUserOn.onRemoveBlackScreen(false);

        verify(mHmiModeCommandSenderMock).sendSplashScreenCommand();
    }
}
