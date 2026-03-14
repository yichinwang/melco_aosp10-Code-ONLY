/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.states;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmiblackscreencontrol.IBlackScreenHideNotificationListener;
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
public class ReadyToDisplayFullHmiTest {
    @Mock private IIsmStateMachine mIIsmStateMachineMock;

    @Mock private ISystemUiWindowsControlInterface mHmiDisplayModeControllerMock;

    @Mock private IBlackScreenHideNotificationListener mHmiBlackScreenControllerMock;

    @Mock private ILkFinishedNotificationListener mLkFinishHandlerMock;

    @Mock private IIsmFsmContext mIIsmFsmContextMock;

    @InjectMocks private ReadyToDisplayFullHmi mReadyToDisplayFullHmi;

    @Test
    public void onEnterLkFinishNotProcessed() {
        PowerMockito.when(mIIsmStateMachineMock.getContext()).thenReturn(mIIsmFsmContextMock);
        PowerMockito.when(mIIsmFsmContextMock.getLkFinishProcessed()).thenReturn(false);
        mReadyToDisplayFullHmi.onEnter();

        verify(mHmiDisplayModeControllerMock).hideFullHmi();
        verify(mHmiBlackScreenControllerMock).onBlackScreenHidingConditionChanged();

        verify(mIIsmFsmContextMock).getLkFinishProcessed();
        verify(mLkFinishHandlerMock).onLkFinished();
        verify(mIIsmFsmContextMock).setLkFinishProcessed();
    }

    @Test
    public void onEnterLkFinishProcessed() {
        PowerMockito.when(mIIsmStateMachineMock.getContext()).thenReturn(mIIsmFsmContextMock);
        PowerMockito.when(mIIsmFsmContextMock.getLkFinishProcessed()).thenReturn(true);
        mReadyToDisplayFullHmi.onEnter();

        verify(mHmiDisplayModeControllerMock).hideFullHmi();
        verify(mHmiBlackScreenControllerMock).onBlackScreenHidingConditionChanged();

        verify(mIIsmFsmContextMock).getLkFinishProcessed();
        verifyNoInteractions(mLkFinishHandlerMock);
    }

    @Test
    public void onAntitheftOrUserOn() {
        mReadyToDisplayFullHmi.onAntitheftOrUserOn();

        verify(mIIsmStateMachineMock).transitionTo(RequestFullHmi.class);
    }

    @Test
    public void onPblMode() {
        mReadyToDisplayFullHmi.onPblMode();

        verify(mIIsmStateMachineMock).transitionTo(RequestFullHmi.class);
    }
}
