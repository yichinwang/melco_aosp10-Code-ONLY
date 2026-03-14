/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.states;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.IIsmFsmContext;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.IIsmStateMachine;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;

@RunWith(MockitoJUnitRunner.class)
public class WaitLkFinishTest {
    @Mock private IIsmStateMachine mIIsmStateMachineMock;

    @Mock private IIsmFsmContext mIIsmFsmContextMock;

    @InjectMocks private WaitLkFinish mWaitLkFinish;

    @Test
    public void onLkFinishAndOnAppStartReadyToDisplayFullHmi() {
        PowerMockito.when(mIIsmStateMachineMock.getContext()).thenReturn(mIIsmFsmContextMock);
        PowerMockito.when(mIIsmFsmContextMock.getStartupAnimationShown()).thenReturn(true);

        mWaitLkFinish.onLkFinish();
        mWaitLkFinish.onAppStart();

        verify(mIIsmStateMachineMock).transitionTo(ReadyToDisplayFullHmi.class);
    }

    @Test
    public void onLkFinishAndOnAppStartRequestFullHmi() {
        PowerMockito.when(mIIsmStateMachineMock.getContext()).thenReturn(mIIsmFsmContextMock);
        PowerMockito.when(mIIsmFsmContextMock.getStartupAnimationShown()).thenReturn(true);
        PowerMockito.when(mIIsmFsmContextMock.getUserStatus()).thenReturn(true);

        mWaitLkFinish.onLkFinish();
        mWaitLkFinish.onAppStart();

        verify(mIIsmStateMachineMock).transitionTo(RequestFullHmi.class);
    }

    @Test
    public void onLkFinishReadyToDisplayFullHmi() {
        PowerMockito.when(mIIsmStateMachineMock.getContext()).thenReturn(mIIsmFsmContextMock);
        PowerMockito.when(mIIsmFsmContextMock.getStartupAnimationShown()).thenReturn(true);
        PowerMockito.when(mIIsmFsmContextMock.getAntitheftStatus()).thenReturn(true);

        mWaitLkFinish.onLkFinish();
        mWaitLkFinish.onAppStart();

        verify(mIIsmStateMachineMock).transitionTo(RequestFullHmi.class);
    }

    @Test
    public void onLkFinishReadyToDisplayStartupAnimation() {
        PowerMockito.when(mIIsmStateMachineMock.getContext()).thenReturn(mIIsmFsmContextMock);
        PowerMockito.when(mIIsmFsmContextMock.getStartupAnimationShown()).thenReturn(false);

        mWaitLkFinish.onLkFinish();
        mWaitLkFinish.onAppStart();

        verify(mIIsmStateMachineMock).transitionTo(ReadyToDisplayStartupAnimation.class);
    }

    @Test
    public void onLkFinishRequestStartupAnimationInUserOn() {
        PowerMockito.when(mIIsmStateMachineMock.getContext()).thenReturn(mIIsmFsmContextMock);
        PowerMockito.when(mIIsmFsmContextMock.getStartupAnimationShown()).thenReturn(false);
        PowerMockito.when(mIIsmFsmContextMock.getUserStatus()).thenReturn(true);

        mWaitLkFinish.onLkFinish();
        mWaitLkFinish.onAppStart();

        verify(mIIsmStateMachineMock).transitionTo(RequestStartupAnimationInUserOn.class);
    }

    @Test
    public void onLkFinishRequestStartupAnimationInAntitheft() {
        PowerMockito.when(mIIsmStateMachineMock.getContext()).thenReturn(mIIsmFsmContextMock);
        PowerMockito.when(mIIsmFsmContextMock.getStartupAnimationShown()).thenReturn(false);
        PowerMockito.when(mIIsmFsmContextMock.getAntitheftStatus()).thenReturn(true);

        mWaitLkFinish.onLkFinish();
        mWaitLkFinish.onAppStart();

        verify(mIIsmStateMachineMock).transitionTo(RequestStartupAnimationInUserOn.class);
    }

    @Test
    public void onLkFinishRequestStartupAnimationInIdle() {
        PowerMockito.when(mIIsmStateMachineMock.getContext()).thenReturn(mIIsmFsmContextMock);
        PowerMockito.when(mIIsmFsmContextMock.getStartupAnimationShown()).thenReturn(false);
        PowerMockito.when(mIIsmFsmContextMock.getSystemStateIdle()).thenReturn(true);

        mWaitLkFinish.onLkFinish();
        mWaitLkFinish.onAppStart();

        verify(mIIsmStateMachineMock).transitionTo(RequestStartupAnimationInIdle.class);
    }

    @Test
    public void onLkFinishWithoutOnAppStart() {
        mWaitLkFinish.onLkFinish();

        verifyZeroInteractions(mIIsmStateMachineMock);
        verifyZeroInteractions(mIIsmFsmContextMock);
    }

    @Test
    public void onAppStartWithoutOnLkFinish() {
        mWaitLkFinish.onAppStart();

        verifyZeroInteractions(mIIsmStateMachineMock);
        verifyZeroInteractions(mIIsmFsmContextMock);
    }

    @Test
    public void onLkFinishWaitAppResume() {
        mWaitLkFinish.onAppStop();
        mWaitLkFinish.onLkFinish();

        verify(mIIsmStateMachineMock).transitionTo(WaitAppResume.class);
    }

    @Test
    public void onAppStopWithoutOnLkFinish() {
        mWaitLkFinish.onAppStop();

        verifyZeroInteractions(mIIsmStateMachineMock);
        verifyZeroInteractions(mIIsmFsmContextMock);
    }

    @Test
    public void onLkFinishInAppResume() {
        PowerMockito.when(mIIsmStateMachineMock.getContext()).thenReturn(mIIsmFsmContextMock);
        PowerMockito.when(mIIsmFsmContextMock.getStartupAnimationShown()).thenReturn(false);

        mWaitLkFinish.onAppStart();
        mWaitLkFinish.onAppStop();
        mWaitLkFinish.onAppResume();
        mWaitLkFinish.onLkFinish();

        verify(mIIsmStateMachineMock).transitionTo(ReadyToDisplayStartupAnimation.class);
    }

    @Test
    public void onLkFinishInAppRestart() {
        PowerMockito.when(mIIsmStateMachineMock.getContext()).thenReturn(mIIsmFsmContextMock);
        PowerMockito.when(mIIsmFsmContextMock.getStartupAnimationShown()).thenReturn(false);

        mWaitLkFinish.onAppStart();
        mWaitLkFinish.onAppStop();
        mWaitLkFinish.onAppRestart();
        mWaitLkFinish.onLkFinish();

        verify(mIIsmStateMachineMock).transitionTo(ReadyToDisplayStartupAnimation.class);
    }
}
