package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.doorstatus.EDriverDoorStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmimodecontrol.processor.ISystemUiWindowsControlInterface;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuactivationtype.EVcpuActivationType;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.EScreenProgress;
import java.util.concurrent.Executor;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public final class IsmStateMachineTest {
    private static class DummyExecutor implements Executor {
        @Override
        public void execute(Runnable command) {
            command.run();
        }
    }

    private static class DummyState1 extends IsmAbstractState {
        public DummyState1(
                IIsmStateMachine stateMachine,
                ISystemUiWindowsControlInterface hmiDisplayModeController) {
            super(stateMachine, hmiDisplayModeController);
        }
    }

    private static class DummyState2 extends IsmAbstractState {
        public DummyState2(
                IIsmStateMachine stateMachine,
                ISystemUiWindowsControlInterface hmiDisplayModeController) {
            super(stateMachine, hmiDisplayModeController);
        }
    }

    @Mock private DummyState1 mDummyState1;

    @Mock private DummyState2 mDummyState2;

    @Mock private DummyExecutor mDummyExecutor;

    @Mock private IIsmStateFactory mIsmStateFactory;

    @Mock private IIsmFsmContext mIsmFsmContext;

    @InjectMocks private IsmStateMachine mIssStateMachine;

    @Before
    public void setUp() {
        mockStatic(MLog.class);

        when(mIsmStateFactory.getState(DummyState1.class, mIssStateMachine))
                .thenReturn(mDummyState1);
        when(mIsmStateFactory.getState(DummyState2.class, mIssStateMachine))
                .thenReturn(mDummyState2);

        when(mDummyState1.stateName()).thenReturn(DummyState1.class.getSimpleName());
        when(mDummyState2.stateName()).thenReturn(DummyState2.class.getSimpleName());

        mIssStateMachine.transitionTo(DummyState1.class);
    }

    @Test
    public void transitionTo() {
        mIssStateMachine.transitionTo(DummyState2.class);

        verify(mDummyState1, times(1)).onExit();
        verify(mDummyState2, times(1)).onEnter();
    }

    @Test
    public void getContext() {
        assertEquals(mIssStateMachine.getContext(), mIsmFsmContext);
    }

    @Test
    public void readyToDisplayFullHmi() {
        mIssStateMachine.readyToDisplayFullHmi();

        verify(mDummyExecutor, atLeastOnce()).execute(any(Runnable.class));
    }

    @Test
    public void shutdownScreenDisplayEnd() {
        mIssStateMachine.shutdownScreenDisplayEnd();

        verify(mDummyExecutor, atLeastOnce()).execute(any(Runnable.class));
    }

    @Test
    public void splashScreenDisplayEnd() {
        mIssStateMachine.splashScreenDisplayEnd();

        verify(mDummyExecutor, atLeastOnce()).execute(any(Runnable.class));
    }

    @Test
    public void startupAnimationDisplayEnd() {
        mIssStateMachine.startupAnimationDisplayEnd();

        verify(mDummyExecutor, atLeastOnce()).execute(any(Runnable.class));
    }

    @Test
    public void fullHmiIsDisplayed() {
        mIssStateMachine.fullHmiIsDisplayed();

        verify(mDummyExecutor, atLeastOnce()).execute(any(Runnable.class));
    }

    @Test
    public void blackScreenIsDisplayed() {
        mIssStateMachine.blackScreenIsDisplayed();

        verify(mDummyExecutor, atLeastOnce()).execute(any(Runnable.class));
    }

    @Test
    public void blackScreenDateAndTimeDisplayed() {
        mIssStateMachine.blackScreenDateAndTimeDisplayed();

        verify(mDummyExecutor, atLeastOnce()).execute(any(Runnable.class));
    }

    @Test
    public void onAppStart() {
        mIssStateMachine.onAppStart();

        verify(mDummyExecutor, atLeastOnce()).execute(any(Runnable.class));
    }

    @Test
    public void onAppRestart() {
        mIssStateMachine.onAppRestart();

        verify(mDummyExecutor, atLeastOnce()).execute(any(Runnable.class));
    }

    @Test
    public void onAppStop() {
        mIssStateMachine.onAppStop();

        verify(mDummyExecutor, atLeastOnce()).execute(any(Runnable.class));
    }

    @Test
    public void onAppResume() {
        mIssStateMachine.onAppResume();

        verify(mDummyExecutor, atLeastOnce()).execute(any(Runnable.class));
    }

    @Test
    public void onAntitheftUserOnStateChanged() {
        mIssStateMachine.onAntitheftUserOnStateChanged(true, true);

        verify(mDummyExecutor, atLeastOnce()).execute(any(Runnable.class));
    }

    @Test
    public void onAntitheftUserOnStateChangedWithFalseAntitheftState() {
        mIssStateMachine.onAntitheftUserOnStateChanged(false, true);

        verify(mDummyState1, atLeastOnce()).stateName();
    }

    @Test
    public void onAntitheftUserOnStateChangedWithFalseUserState() {
        mIssStateMachine.onAntitheftUserOnStateChanged(true, false);

        verify(mDummyState1, atLeastOnce()).stateName();
    }

    @Test
    public void onAntitheftUserOnStateChangedWithFalseAntitheftStateAndUserState() {
        mIssStateMachine.onAntitheftUserOnStateChanged(false, false);

        verify(mDummyState1, atLeastOnce()).stateName();
    }

    @Test
    public void onStateChanged() {
        mIssStateMachine.onStateChanged(ESystemState.IDLE);
        verify(mDummyExecutor, atLeastOnce()).execute(any(Runnable.class));
    }

    @Test
    public void onStateChangedWithNotIdleState() {
        mIssStateMachine.onStateChanged(ESystemState.FULL);
        verify(mDummyState1, atLeastOnce()).stateName();
    }

    @Test
    public void onVcpuActivationTypePbl() {
        mIssStateMachine.onVcpuActivationTypeChanged(EVcpuActivationType.PBL);
        verify(mDummyExecutor, atLeastOnce()).execute(any(Runnable.class));
    }

    @Test
    public void onVcpuActivationTypeOfficialSw() {
        mIssStateMachine.onVcpuActivationTypeChanged(EVcpuActivationType.OFFICIAL_SW);
        verify(mDummyState1, atLeastOnce()).stateName();
        verifyNoInteractions(mDummyExecutor);
    }

    @Test
    public void bootDaemonFinishedDisclaimer() {
        mIssStateMachine.bootDaemonFinished(EScreenProgress.DISCLAIMER);

        verify(mIsmFsmContext, times(1)).setStartupAnimationShown(anyBoolean());
        verify(mIsmFsmContext, times(1)).setDisclaimerShown(anyBoolean());
        verify(mDummyExecutor, atLeastOnce()).execute(any(Runnable.class));
    }

    @Test
    public void bootDaemonFinishedStartupAnimation() {
        mIssStateMachine.bootDaemonFinished(EScreenProgress.STARTUP_ANIMATION);

        verify(mIsmFsmContext, times(1)).setStartupAnimationShown(anyBoolean());
        verify(mIsmFsmContext, times(1)).setDisclaimerShown(anyBoolean());
        verify(mDummyExecutor, atLeastOnce()).execute(any(Runnable.class));
    }

    @Test
    public void bootDaemonFinishedUnknown() {
        mIssStateMachine.bootDaemonFinished(EScreenProgress.UNKNOWN);

        verify(mIsmFsmContext, times(1)).setStartupAnimationShown(anyBoolean());
        verify(mIsmFsmContext, times(1)).setDisclaimerShown(anyBoolean());
        verify(mDummyExecutor, atLeastOnce()).execute(any(Runnable.class));
    }

    @Test
    public void onDoorStatusChanged() {
        mIssStateMachine.onDoorStatusChanged(EDriverDoorStatus.CLOSED);
        verify(mDummyExecutor, atLeastOnce()).execute(any(Runnable.class));
    }

    @Test
    public void onDoorStatusChangedWithNotClosedStatus() {
        mIssStateMachine.onDoorStatusChanged(EDriverDoorStatus.OPEN);

        verify(mDummyState1, atLeastOnce()).stateName();
    }

    @Test
    public void onBlackScreenRequested() {
        mIssStateMachine.showBlackScreen(true);

        verify(mDummyExecutor, atLeastOnce()).execute(any(Runnable.class));
    }

    @Test
    public void onBlackScreenCanceled() {
        mIssStateMachine.hideBlackScreen(false);

        verify(mDummyExecutor, atLeastOnce()).execute(any(Runnable.class));
    }

    @Test
    public void onBlackScreenRemoved() {
        mIssStateMachine.removeBlackScreen(false);

        verify(mDummyExecutor, atLeastOnce()).execute(any(Runnable.class));
    }

    @Test
    public void disclaimerDisplayed() {
        mIssStateMachine.disclaimerDisplayed();

        verifyZeroInteractions(mDummyExecutor);
    }

    @Test
    public void screenOffDisplayed() {
        mIssStateMachine.screenOffDisplayed();

        verifyZeroInteractions(mDummyExecutor);
    }
}
