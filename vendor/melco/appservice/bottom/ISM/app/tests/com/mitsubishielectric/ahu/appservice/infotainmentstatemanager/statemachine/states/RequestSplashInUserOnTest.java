/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.states;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;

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
public class RequestSplashInUserOnTest {
    @Mock private IIsmStateMachine mIIsmStateMachineMock;

    @Mock private ISystemUiWindowsControlInterface mHmiDisplayModeControllerMock;

    @Mock private IIgnitionCounter mIgnitionCounterMock;

    @Mock private IHmiModeCommandSender mHmiModeCommandSenderMock;

    @Mock private IIsmFsmContext mIIsmFsmContextMock;

    @InjectMocks private RequestSplashInUserOn mRequestSplashInUserOn;

    @Test
    public void onEnterDisclaimerNeeded() {
        PowerMockito.when(mIIsmStateMachineMock.getContext()).thenReturn(mIIsmFsmContextMock);
        PowerMockito.when(mIIsmFsmContextMock.getDisclaimerShown()).thenReturn(false);
        PowerMockito.when(mIgnitionCounterMock.isDisclaimerEligible()).thenReturn(true);

        mRequestSplashInUserOn.onEnter();

        verify(mHmiDisplayModeControllerMock).showFullHmi(false, true, true);
    }

    @Test
    public void onEnterDisclaimerNotNeeded() {
        PowerMockito.when(mIIsmStateMachineMock.getContext()).thenReturn(mIIsmFsmContextMock);
        PowerMockito.when(mIIsmFsmContextMock.getDisclaimerShown()).thenReturn(true);

        mRequestSplashInUserOn.onEnter();

        verify(mHmiDisplayModeControllerMock).showFullHmi(false, true, false);
    }

    @Test
    public void onEnterDisclaimerNeededButNotEligible() {
        PowerMockito.when(mIIsmStateMachineMock.getContext()).thenReturn(mIIsmFsmContextMock);
        PowerMockito.when(mIIsmFsmContextMock.getDisclaimerShown()).thenReturn(false);
        PowerMockito.when(mIgnitionCounterMock.isDisclaimerEligible()).thenReturn(false);

        mRequestSplashInUserOn.onEnter();

        verify(mHmiDisplayModeControllerMock).showFullHmi(false, true, false);
    }

    @Test
    public void onFullHmiDisplayed() {
        mRequestSplashInUserOn.onFullHmiDisplayed();

        verify(mHmiModeCommandSenderMock).sendBlackScreenCommand(false);
        verify(mIIsmStateMachineMock).transitionTo(DisplayFullHmi.class);
    }

    @Test
    public void onSplashScreenDisplayEnd() {
        PowerMockito.when(mIIsmStateMachineMock.getContext()).thenReturn(mIIsmFsmContextMock);

        mRequestSplashInUserOn.onSplashScreenDisplayEnd();

        verify(mIIsmStateMachineMock).transitionTo(RequestFullHmi.class);
    }

    @Test
    public void onBlackScreenHidden() {
        mRequestSplashInUserOn.onHideBlackScreen(false);
        verify(mHmiModeCommandSenderMock).sendSplashScreenCommand();
    }

    @Test
    public void onBlackScreenRemoved() {
        mRequestSplashInUserOn.onRemoveBlackScreen(false);
        verify(mHmiModeCommandSenderMock).sendSplashScreenCommand();
    }

    @Test
    public void onBlackScreenRequestedScreenOffActive() {
        mRequestSplashInUserOn.onShowBlackScreen(true);
        verifyZeroInteractions(mHmiModeCommandSenderMock);
        verifyZeroInteractions(mIIsmStateMachineMock);
    }

    @Test
    public void onBlackScreenRequestedScreenOffNotActive() {
        mRequestSplashInUserOn.onShowBlackScreen(false);
        verify(mIIsmStateMachineMock).transitionTo(HideSplashRequestedInUserOn.class);
    }
}
