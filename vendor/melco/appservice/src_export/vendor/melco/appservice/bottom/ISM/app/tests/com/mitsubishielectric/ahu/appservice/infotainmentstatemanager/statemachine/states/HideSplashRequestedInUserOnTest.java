/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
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
public class HideSplashRequestedInUserOnTest {
    @Mock private IIsmStateMachine mIIsmStateMachineMock;

    @Mock private ISystemUiWindowsControlInterface mHmiDisplayModeControllerMock;

    @Mock private IHmiModeCommandSender mHmiModeCommandSenderMock;

    @Mock private IIsmFsmContext mIIsmFsmContextMock;

    @Mock private IIgnitionCounter mIgnitionCounterMock;

    @InjectMocks private HideSplashRequestedInUserOn HideSplashRequestedInUserOn;

    @Test
    public void onEnter() {
        HideSplashRequestedInUserOn.onEnter();

        verify(mHmiDisplayModeControllerMock).showFullHmi(false, false, false);
    }

    @Test
    public void onAntitheftOrUserOnSplashDisplayed() {
        PowerMockito.when(mIIsmStateMachineMock.getContext()).thenReturn(mIIsmFsmContextMock);
        PowerMockito.when(mIIsmFsmContextMock.getSplashScreenDisplayEndNotificationReceived())
                .thenReturn(true);
        HideSplashRequestedInUserOn.onAntitheftOrUserOn();

        verify(mIIsmStateMachineMock).transitionTo(RequestFullHmi.class);
    }

    @Test
    public void onAntitheftOrUserOnSplashNotDisplayed() {
        PowerMockito.when(mIIsmStateMachineMock.getContext()).thenReturn(mIIsmFsmContextMock);
        PowerMockito.when(mIIsmFsmContextMock.getSplashScreenDisplayEndNotificationReceived())
                .thenReturn(false);
        HideSplashRequestedInUserOn.onAntitheftOrUserOn();

        verify(mHmiModeCommandSenderMock).sendSplashScreenCommand();
        verify(mIIsmStateMachineMock).transitionTo(RequestSplashInUserOn.class);
    }

    @Test
    public void onSplashScreenDisplayEnd() {
        PowerMockito.when(mIIsmStateMachineMock.getContext()).thenReturn(mIIsmFsmContextMock);
        HideSplashRequestedInUserOn.onSplashScreenDisplayEnd();
        verify(mIIsmFsmContextMock).setSplashScreenDisplayEndNotificationReceived(true);
    }

    @Test
    public void onRemoveBlackScreenSplashNotDisplayed() {
        PowerMockito.when(mIIsmStateMachineMock.getContext()).thenReturn(mIIsmFsmContextMock);
        PowerMockito.when(mIIsmFsmContextMock.getSplashScreenDisplayEndNotificationReceived())
                .thenReturn(false);
        PowerMockito.when(mIIsmFsmContextMock.getDisclaimerShown()).thenReturn(false);
        PowerMockito.when(mIgnitionCounterMock.isDisclaimerEligible()).thenReturn(false);

        HideSplashRequestedInUserOn.onRemoveBlackScreen(false);

        verify(mHmiDisplayModeControllerMock).hideBlackScreenAndRestoreSplash(false, true, false);
        verify(mHmiModeCommandSenderMock).sendSplashScreenCommand();
        verify(mIIsmStateMachineMock).transitionTo(RequestSplashInUserOn.class);
    }

    @Test
    public void onRemoveBlackScreenSplashDisplayed() {
        PowerMockito.when(mIIsmStateMachineMock.getContext()).thenReturn(mIIsmFsmContextMock);
        PowerMockito.when(mIIsmFsmContextMock.getSplashScreenDisplayEndNotificationReceived())
                .thenReturn(true);
        PowerMockito.when(mIIsmFsmContextMock.getDisclaimerShown()).thenReturn(false);
        PowerMockito.when(mIgnitionCounterMock.isDisclaimerEligible()).thenReturn(false);

        HideSplashRequestedInUserOn.onRemoveBlackScreen(false);

        verify(mHmiDisplayModeControllerMock).hideBlackScreenAndRestoreSplash(false, false, false);
        verifyZeroInteractions(mHmiModeCommandSenderMock);
        verify(mIIsmStateMachineMock).transitionTo(RequestFullHmi.class);
    }

    @Test
    public void onRemoveBlackScreenDisclaimerNotDisplayed() {
        PowerMockito.when(mIIsmStateMachineMock.getContext()).thenReturn(mIIsmFsmContextMock);
        PowerMockito.when(mIIsmFsmContextMock.getSplashScreenDisplayEndNotificationReceived())
                .thenReturn(true);
        PowerMockito.when(mIIsmFsmContextMock.getDisclaimerShown()).thenReturn(false);
        PowerMockito.when(mIgnitionCounterMock.isDisclaimerEligible()).thenReturn(true);

        HideSplashRequestedInUserOn.onRemoveBlackScreen(false);

        verify(mHmiDisplayModeControllerMock).hideBlackScreenAndRestoreSplash(false, false, true);
        verifyZeroInteractions(mHmiModeCommandSenderMock);
        verify(mIIsmStateMachineMock).transitionTo(RequestFullHmi.class);
    }

    @Test
    public void onRemoveBlackScreenDisclaimerDisplayed() {
        PowerMockito.when(mIIsmStateMachineMock.getContext()).thenReturn(mIIsmFsmContextMock);
        PowerMockito.when(mIIsmFsmContextMock.getSplashScreenDisplayEndNotificationReceived())
                .thenReturn(true);
        PowerMockito.when(mIIsmFsmContextMock.getDisclaimerShown()).thenReturn(true);

        HideSplashRequestedInUserOn.onRemoveBlackScreen(false);

        verify(mHmiDisplayModeControllerMock).hideBlackScreenAndRestoreSplash(false, false, false);
        verifyZeroInteractions(mHmiModeCommandSenderMock);
        verify(mIIsmStateMachineMock).transitionTo(RequestFullHmi.class);
    }
}
