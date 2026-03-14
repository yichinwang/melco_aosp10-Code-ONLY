/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmimodecontrol.processor.ISystemUiWindowsControlInterface;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.states.WaitAppResume;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Answers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class IsmAbstractStateTest {
    @Mock(answer = Answers.CALLS_REAL_METHODS)
    private IsmAbstractState mIsmAbstractClassMock;

    @Mock private IIsmStateMachine mIIsmStateMachineMock;

    @Mock ISystemUiWindowsControlInterface mHmiDisplayModeControllerMock;

    @Mock private IIsmFsmContext mIIsmFsmContextMock;

    private static final class IsmConcreteState extends IsmAbstractState {
        IsmConcreteState(
                IIsmStateMachine stateMachine,
                ISystemUiWindowsControlInterface hmiDisplayModeController) {
            super(stateMachine, hmiDisplayModeController);
        }
    }

    @InjectMocks private IsmConcreteState mIsmConcreteState;

    @Test
    public void transitionTo() {
        doNothing().when(mIIsmStateMachineMock).transitionTo(IsmConcreteState.class);
        mIsmConcreteState.transitionTo(IsmConcreteState.class);
        verify(mIIsmStateMachineMock, times(1)).transitionTo(IsmConcreteState.class);
    }

    @Test
    public void getContext() {
        doReturn(mIIsmFsmContextMock).when(mIIsmStateMachineMock).getContext();
        assertEquals(mIIsmFsmContextMock, mIsmConcreteState.getContext());
    }

    @Test
    public void onEnter() {
        mIsmConcreteState.onEnter();
        verify(mIsmAbstractClassMock, times(0)).onEnter();
    }

    @Test
    public void onExit() {
        mIsmConcreteState.onExit();
        verify(mIsmAbstractClassMock, times(0)).onExit();
    }

    @Test
    public void stateName() {
        doReturn("IsmAbstractState").when(mIsmAbstractClassMock).stateName();
        mIsmConcreteState.stateName();
        assertEquals("IsmAbstractState", mIsmAbstractClassMock.stateName());
    }

    @Test
    public void onAppStart() {
        mIsmConcreteState.onAppStart();
        verify(mIsmAbstractClassMock, times(0)).onAppStart();
    }

    @Test
    public void onAntitheftOrUserOn() {
        mIsmConcreteState.onAntitheftOrUserOn();
        verify(mIsmAbstractClassMock, times(0)).onAntitheftOrUserOn();
    }

    @Test
    public void onSystemStateIdle() {
        mIsmConcreteState.onSystemStateIdle();
        verify(mIsmAbstractClassMock, times(0)).onSystemStateIdle();
    }

    @Test
    public void onPblMode() {
        mIsmConcreteState.onPblMode();
        verify(mIsmAbstractClassMock, times(0)).onPblMode();
    }

    @Test
    public void onFullHmiDisplayed() {
        mIsmConcreteState.onFullHmiDisplayed();
        verify(mIsmAbstractClassMock, times(0)).onFullHmiDisplayed();
    }

    @Test
    public void onSplashScreenDisplayEnd() {
        mIsmConcreteState.onSplashScreenDisplayEnd();
        verify(mIsmAbstractClassMock, times(0)).onSplashScreenDisplayEnd();
    }

    @Test
    public void onStartupAnimationDisplayed() {
        mIsmConcreteState.onStartupAnimationDisplayed();
        verify(mIsmAbstractClassMock, times(0)).onStartupAnimationDisplayed();
    }

    @Test
    public void onAppRestart() {
        mIsmConcreteState.onAppRestart();
        verify(mIsmAbstractClassMock, times(0)).onAppRestart();
    }

    @Test
    public void appResume() {
        mIsmConcreteState.onAppResume();
        verify(mIsmAbstractClassMock, times(0)).onAppResume();
    }

    @Test
    public void appStop() {
        doNothing().when(mIIsmStateMachineMock).transitionTo(WaitAppResume.class);

        mIsmConcreteState.onAppStop();
        verify(mIIsmStateMachineMock, times(1)).transitionTo(WaitAppResume.class);
    }

    @Test
    public void onShowBlackScreen() {
        mIsmConcreteState.onShowBlackScreen(true);
        verify(mHmiDisplayModeControllerMock).showBlackScreen(true);
        verify(mIsmAbstractClassMock, times(0)).onShowBlackScreen(anyBoolean());
    }

    @Test
    public void onHideBlackScreen() {
        mIsmConcreteState.onHideBlackScreen(true);
        verify(mHmiDisplayModeControllerMock).hideBlackScreen(true);
        verify(mIsmAbstractClassMock, times(0)).onHideBlackScreen(anyBoolean());
    }

    @Test
    public void onRemoveBlackScreen() {
        mIsmConcreteState.onRemoveBlackScreen(true);
        verify(mHmiDisplayModeControllerMock).hideBlackScreen(true);
        verify(mIsmAbstractClassMock, times(0)).onHideBlackScreen(anyBoolean());
    }

    @Test
    public void onReadyToDisplayFullHmi() {
        mIsmConcreteState.onReadyToDisplayFullHmi();
        verify(mIsmAbstractClassMock, times(0)).onReadyToDisplayFullHmi();
    }

    @Test
    public void onBlackScreenIsDisplayed() {
        mIsmConcreteState.onBlackScreenIsDisplayed();
        verify(mIsmAbstractClassMock, times(0)).onBlackScreenIsDisplayed();
    }

    @Test
    public void onBlackScreenDateAndTimeDisplayed() {
        mIsmConcreteState.onBlackScreenDateAndTimeDisplayed();
        verify(mIsmAbstractClassMock, times(0)).onBlackScreenDateAndTimeDisplayed();
    }

    @Test
    public void onShutdownScreenDisplayEnd() {
        mIsmConcreteState.onShutdownScreenDisplayEnd();
        verify(mIsmAbstractClassMock, times(0)).onShutdownScreenDisplayEnd();
    }

    @Test
    public void onDriverDoorClosed() {
        mIsmConcreteState.onDriverDoorClosed();
        verify(mIsmAbstractClassMock, times(0)).onDriverDoorClosed();
    }

    @Test
    public void onLkFinish() {
        mIsmConcreteState.onLkFinish();
        verify(mIsmAbstractClassMock, times(0)).onLkFinish();
    }
}
