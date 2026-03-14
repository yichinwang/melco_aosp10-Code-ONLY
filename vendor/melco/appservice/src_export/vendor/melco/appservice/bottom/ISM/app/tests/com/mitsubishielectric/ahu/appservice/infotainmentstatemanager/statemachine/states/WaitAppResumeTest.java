/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.states;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmiblackscreencontrol.ILkFinishedNotificationListener;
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
public class WaitAppResumeTest {
    @Mock private IIsmStateMachine mIIsmStateMachineMock;

    @Mock private IIsmFsmContext mIIsmFsmContextMock;

    @Mock private ISystemUiWindowsControlInterface mHmiDisplayModeControllerMock;

    @Mock private ILkFinishedNotificationListener mLkFinishHandlerMock;

    @InjectMocks private WaitAppResume mWaitAppResume;

    @Test
    public void onEnterLkFinishNotProcessed() {
        PowerMockito.when(mIIsmStateMachineMock.getContext()).thenReturn(mIIsmFsmContextMock);
        PowerMockito.when(mIIsmFsmContextMock.getLkFinishProcessed()).thenReturn(false);

        mWaitAppResume.onEnter();

        verify(mHmiDisplayModeControllerMock).resetHmiMode();
        verify(mIIsmFsmContextMock).getLkFinishProcessed();
        verify(mLkFinishHandlerMock).onLkFinished();
        verify(mIIsmFsmContextMock).setLkFinishProcessed();
    }

    @Test
    public void onEnterLkFinishProcessed() {
        PowerMockito.when(mIIsmStateMachineMock.getContext()).thenReturn(mIIsmFsmContextMock);
        PowerMockito.when(mIIsmFsmContextMock.getLkFinishProcessed()).thenReturn(true);

        mWaitAppResume.onEnter();

        verify(mHmiDisplayModeControllerMock).resetHmiMode();
        verify(mIIsmFsmContextMock).getLkFinishProcessed();
        verifyZeroInteractions(mLkFinishHandlerMock);
    }

    @Test
    public void onAppResume() {
        PowerMockito.when(mIIsmStateMachineMock.getContext()).thenReturn(mIIsmFsmContextMock);

        mWaitAppResume.onAppResume();

        verify(mIIsmStateMachineMock).transitionTo(RequestDoorStatus.class);
    }

    @Test
    public void onAppRestartReadyToDisplayFullHmi() {
        PowerMockito.when(mIIsmStateMachineMock.getContext()).thenReturn(mIIsmFsmContextMock);
        PowerMockito.when(mIIsmFsmContextMock.getSplashScreenDisplayEndNotificationReceived())
                .thenReturn(true);

        mWaitAppResume.onAppRestart();

        verify(mIIsmStateMachineMock).transitionTo(ReadyToDisplayFullHmi.class);
    }

    @Test
    public void onAppRestartReadyToDisplaySplash() {
        PowerMockito.when(mIIsmStateMachineMock.getContext()).thenReturn(mIIsmFsmContextMock);
        PowerMockito.when(mIIsmFsmContextMock.getSplashScreenDisplayEndNotificationReceived())
                .thenReturn(false);

        mWaitAppResume.onAppRestart();

        verify(mIIsmStateMachineMock).transitionTo(ReadyToDisplaySplash.class);
    }
}
