/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.states;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.antitheftControl.IHmiIntentListener;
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
public class RequestFullHmiTest {
    @Mock private IIsmStateMachine mIIsmStateMachineMock;

    @Mock private ISystemUiWindowsControlInterface mHmiDisplayModeControllerMock;

    @Mock private IIgnitionCounter mIgnitionCounterMock;

    @Mock private IHmiModeCommandSender mHmiModeCommandSenderMock;

    @Mock private IHmiIntentListener mFullHmiRequestListenerMock;

    @Mock private IIsmFsmContext mIIsmFsmContextMock;

    @Mock private ILkFinishedNotificationListener mLkFinishHandlerMock;

    @InjectMocks private RequestFullHmi mRequestFullHmi;

    @Test
    public void onEnterDeclaimerNeeded() {
        PowerMockito.when(mIIsmStateMachineMock.getContext()).thenReturn(mIIsmFsmContextMock);
        PowerMockito.when(mIIsmFsmContextMock.getDisclaimerShown()).thenReturn(false);
        PowerMockito.when(mIgnitionCounterMock.isDisclaimerEligible()).thenReturn(true);

        mRequestFullHmi.onEnter();

        verify(mHmiDisplayModeControllerMock).showFullHmi(false, false, true);
        verify(mFullHmiRequestListenerMock).onFullHmiRequest();
    }

    @Test
    public void onEnterDisclaimerNeededButNotEligible() {
        PowerMockito.when(mIIsmStateMachineMock.getContext()).thenReturn(mIIsmFsmContextMock);
        PowerMockito.when(mIIsmFsmContextMock.getDisclaimerShown()).thenReturn(false);
        PowerMockito.when(mIgnitionCounterMock.isDisclaimerEligible()).thenReturn(false);

        mRequestFullHmi.onEnter();

        verify(mHmiDisplayModeControllerMock).showFullHmi(false, false, false);
        verify(mFullHmiRequestListenerMock).onFullHmiRequest();
    }

    @Test
    public void onEnterLkFinishNotProcessed() {
        PowerMockito.when(mIIsmStateMachineMock.getContext()).thenReturn(mIIsmFsmContextMock);
        PowerMockito.when(mIIsmFsmContextMock.getLkFinishProcessed()).thenReturn(false);

        mRequestFullHmi.onEnter();

        verify(mIIsmFsmContextMock).getLkFinishProcessed();
        verify(mLkFinishHandlerMock).onLkFinished();
        verify(mIIsmFsmContextMock).setLkFinishProcessed();
    }

    @Test
    public void onEnterLkFinishProcessed() {
        PowerMockito.when(mIIsmStateMachineMock.getContext()).thenReturn(mIIsmFsmContextMock);
        PowerMockito.when(mIIsmFsmContextMock.getLkFinishProcessed()).thenReturn(true);

        mRequestFullHmi.onEnter();

        verify(mIIsmFsmContextMock).getLkFinishProcessed();
        verifyZeroInteractions(mLkFinishHandlerMock);
    }

    @Test
    public void onEnterDeclaimerNotNeeded() {
        PowerMockito.when(mIIsmStateMachineMock.getContext()).thenReturn(mIIsmFsmContextMock);
        PowerMockito.when(mIIsmFsmContextMock.getDisclaimerShown()).thenReturn(true);

        mRequestFullHmi.onEnter();

        verify(mHmiDisplayModeControllerMock).showFullHmi(false, false, false);
        verify(mFullHmiRequestListenerMock).onFullHmiRequest();
    }

    @Test
    public void onFullHmiDisplayed() {
        mRequestFullHmi.onFullHmiDisplayed();

        verify(mHmiModeCommandSenderMock).sendBlackScreenCommand(false);
        verify(mIIsmStateMachineMock).transitionTo(DisplayFullHmi.class);
    }

    @Test
    public void onBlackScreenHidden() {
        mRequestFullHmi.onHideBlackScreen(false);
        verify(mHmiModeCommandSenderMock).sendSplashScreenCommand();
    }

    @Test
    public void onBlackScreenRemoved() {
        mRequestFullHmi.onRemoveBlackScreen(false);
        verify(mHmiModeCommandSenderMock).sendSplashScreenCommand();
    }
}
