/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.states;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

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
public class HideSplashRequestedInIdleTest {
    @Mock private IIsmStateMachine mIIsmStateMachineMock;

    @Mock private ISystemUiWindowsControlInterface mHmiDisplayModeControllerMock;

    @Mock private IHmiModeCommandSender mHmiModeCommandSenderMock;

    @Mock private IIsmFsmContext mIIsmFsmContextMock;

    @Mock ISplashBlackScreenDisabler mSplashBlackScreenDisablerMock;

    @InjectMocks private HideSplashRequestedInIdle HideSplashRequestedInIdle;

    @Test
    public void onEnter() {
        HideSplashRequestedInIdle.onEnter();

        verify(mHmiDisplayModeControllerMock).hideFullHmi();
    }

    @Test
    public void onSystemStateIdle() {
        HideSplashRequestedInIdle.onSystemStateIdle();

        verify(mHmiModeCommandSenderMock).sendSplashScreenCommand();
        verify(mSplashBlackScreenDisablerMock).splashScreenStatusChanged(true);
        verify(mIIsmStateMachineMock).transitionTo(RequestSplashInIdle.class);
    }

    @Test
    public void onAntitheftOrUserOn() {
        HideSplashRequestedInIdle.onAntitheftOrUserOn();

        verify(mHmiModeCommandSenderMock).sendSplashScreenCommand();
        verify(mIIsmStateMachineMock).transitionTo(RequestSplashInUserOn.class);
    }

    @Test
    public void onSplashScreenDisplayEnd() {
        PowerMockito.when(mIIsmStateMachineMock.getContext()).thenReturn(mIIsmFsmContextMock);
        HideSplashRequestedInIdle.onSplashScreenDisplayEnd();

        verify(mIIsmStateMachineMock).transitionTo(ReadyToDisplayFullHmi.class);
    }

    @Test
    public void onRemoveBlackScreen() {
        HideSplashRequestedInIdle.onRemoveBlackScreen(false);

        verify(mHmiModeCommandSenderMock).sendSplashScreenCommand();
        verify(mIIsmStateMachineMock).transitionTo(RequestSplashInUserOn.class);
    }

    @Test
    public void onHideBlackScreenSystemStateIdle() {
        PowerMockito.when(mIIsmStateMachineMock.getContext()).thenReturn(mIIsmFsmContextMock);
        PowerMockito.when(mIIsmFsmContextMock.getSystemStateIdle()).thenReturn(true);
        HideSplashRequestedInIdle.onHideBlackScreen(false);

        verify(mHmiModeCommandSenderMock).sendSplashScreenCommand();
        verify(mSplashBlackScreenDisablerMock).splashScreenStatusChanged(true);
        verify(mIIsmStateMachineMock).transitionTo(RequestSplashInIdle.class);
    }

    @Test
    public void onHideBlackScreenUserOn() {
        PowerMockito.when(mIIsmStateMachineMock.getContext()).thenReturn(mIIsmFsmContextMock);
        PowerMockito.when(mIIsmFsmContextMock.getUserStatus()).thenReturn(true);
        HideSplashRequestedInIdle.onHideBlackScreen(false);

        verify(mHmiModeCommandSenderMock).sendSplashScreenCommand();
        verify(mIIsmStateMachineMock).transitionTo(RequestSplashInUserOn.class);
    }

    @Test
    public void onHideBlackScreenUserOffSystemStateNotIdle() {
        PowerMockito.when(mIIsmStateMachineMock.getContext()).thenReturn(mIIsmFsmContextMock);
        PowerMockito.when(mIIsmFsmContextMock.getSystemStateIdle()).thenReturn(false);
        PowerMockito.when(mIIsmFsmContextMock.getUserStatus()).thenReturn(false);

        HideSplashRequestedInIdle.onHideBlackScreen(false);

        verifyNoInteractions(mHmiModeCommandSenderMock);
        verify(mIIsmStateMachineMock, times(0)).transitionTo(any());
    }
}
