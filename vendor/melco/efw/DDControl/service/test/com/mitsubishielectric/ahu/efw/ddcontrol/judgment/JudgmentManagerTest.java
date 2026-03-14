/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.ddcontrol.judgment;

import static com.mitsubishielectric.ahu.efw.ddcontrol.Const.DEFAULT_JUDGMENT_STATE_VALUE;
import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.logger.IJudgmentDecisionLogger;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.logger.IJudgmentInputStorer;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.type.JudgmentProcessorInterface;
import com.mitsubishielectric.ahu.efw.ddcontrol.periodictaskexecutor.CurrentThreadExecutor;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class JudgmentManagerTest {
    @Mock private JudgmentProcessorInterface mProcessorMock1;

    @Mock private JudgmentProcessorInterface mProcessorMock2;

    @Mock private JudgmentSubscription mSubscriptionMock;

    @Mock private IJudgmentInputStorer mIJudgmentInputStorerMock;

    @Mock private IJudgmentDecisionLogger mIJudgmentDecisionLogger;

    private List<JudgmentProcessorInterface> mProcessorList;

    private ExecutorService mExecutorService;

    private JudgmentManager uut;

    public static final long FIRST_TIME_STAMP = 100L;
    public static final long SECOND_TIME_STAMP = FIRST_TIME_STAMP + 3001L;
    // one minute in millis
    public static final long THIRD_TIME_STAMP = 60000L;

    @Before
    public void setUp() {
        mockStatic(MLog.class);

        mProcessorList = new ArrayList<>();
        mProcessorList.add(mProcessorMock1);
        mProcessorList.add(mProcessorMock2);

        when(mProcessorMock1.getJudgmentType()).thenReturn(EJudgmentType.Type1);
        when(mProcessorMock2.getJudgmentType()).thenReturn(EJudgmentType.Type2);

        mExecutorService = new CurrentThreadExecutor();
        uut =
                new JudgmentManager(
                        mProcessorList,
                        mSubscriptionMock,
                        mIJudgmentInputStorerMock,
                        mIJudgmentDecisionLogger,
                        mExecutorService);

        initMocks();
    }

    private void initMocks() {
        when(mProcessorMock1.processParkingStateChange(EParkingState.PARKING_STATE_OFF))
                .thenReturn(ERestrictionState.RESTRICTED);
        when(mProcessorMock1.processParkingStateChange(EParkingState.PARKING_STATE_ON))
                .thenReturn(ERestrictionState.NOT_RESTRICTED);
        when(mProcessorMock2.processParkingStateChange(EParkingState.PARKING_STATE_OFF))
                .thenReturn(ERestrictionState.RESTRICTED);
        when(mProcessorMock2.processParkingStateChange(EParkingState.PARKING_STATE_ON))
                .thenReturn(ERestrictionState.NOT_RESTRICTED);

        when(mProcessorMock1.processSpeedChange(0)).thenReturn(ERestrictionState.NOT_RESTRICTED);
        when(mProcessorMock1.processSpeedChange(1)).thenReturn(ERestrictionState.RESTRICTED);
        when(mProcessorMock2.processSpeedChange(0)).thenReturn(ERestrictionState.NOT_RESTRICTED);
        when(mProcessorMock2.processSpeedChange(1)).thenReturn(ERestrictionState.RESTRICTED);

        when(mProcessorMock1.processTimerTickChange(anyLong()))
                .thenReturn(ERestrictionState.NOT_RESTRICTED);
        when(mProcessorMock2.processTimerTickChange(anyLong()))
                .thenReturn(ERestrictionState.NOT_RESTRICTED);

        when(mProcessorMock1.processParkingStateChange(EParkingState.PARKING_STATE_ON))
                .thenReturn(ERestrictionState.NOT_RESTRICTED);
        when(mProcessorMock2.processParkingStateChange(EParkingState.PARKING_STATE_ON))
                .thenReturn(ERestrictionState.NOT_RESTRICTED);
    }

    private void resetMocks() {
        Mockito.reset(
                mProcessorMock1,
                mProcessorMock2,
                mSubscriptionMock,
                mIJudgmentInputStorerMock,
                mIJudgmentDecisionLogger);

        initMocks();
    }

    @Test(expected = NullPointerException.class)
    public void JudgmentManager_nullArg1() {
        new JudgmentManager(
                null,
                mSubscriptionMock,
                mIJudgmentInputStorerMock,
                mIJudgmentDecisionLogger,
                mExecutorService);
    }

    @Test(expected = NullPointerException.class)
    public void JudgmentManager_nullArg2() {
        new JudgmentManager(
                mProcessorList,
                null,
                mIJudgmentInputStorerMock,
                mIJudgmentDecisionLogger,
                mExecutorService);
    }

    @Test(expected = NullPointerException.class)
    public void JudgmentManager_nullArg3() {
        new JudgmentManager(
                mProcessorList,
                mSubscriptionMock,
                null,
                mIJudgmentDecisionLogger,
                mExecutorService);
    }

    @Test(expected = NullPointerException.class)
    public void JudgmentManager_nullArg4() {
        new JudgmentManager(
                mProcessorList,
                mSubscriptionMock,
                mIJudgmentInputStorerMock,
                null,
                mExecutorService);
    }

    @Test(expected = NullPointerException.class)
    public void JudgmentManager_nullArg5() {
        new JudgmentManager(
                mProcessorList,
                mSubscriptionMock,
                mIJudgmentInputStorerMock,
                mIJudgmentDecisionLogger,
                null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void JudgmentManager_judgmentProcessorListContainsNull() {
        mProcessorList.add(null);

        // when/then
        new JudgmentManager(
                mProcessorList,
                mSubscriptionMock,
                mIJudgmentInputStorerMock,
                mIJudgmentDecisionLogger,
                mExecutorService);
    }

    @Test
    public void processParkingStateChange() {
        // when
        uut.onParkingStateChanged(EParkingState.PARKING_STATE_OFF);
        uut.onParkingStateChanged(EParkingState.PARKING_STATE_OFF);

        // then
        verify(mSubscriptionMock).onStateChanged(EJudgmentType.Type1, ERestrictionState.RESTRICTED);
        resetMocks();

        // when
        uut.onParkingStateChanged(EParkingState.PARKING_STATE_ON);
        uut.onParkingStateChanged(EParkingState.PARKING_STATE_ON);

        // then
        verify(mSubscriptionMock)
                .onStateChanged(EJudgmentType.Type1, ERestrictionState.NOT_RESTRICTED);
        resetMocks();

        // when
        uut.onParkingStateChanged(EParkingState.PARKING_STATE_OFF);

        // then
        verify(mSubscriptionMock).onStateChanged(EJudgmentType.Type1, ERestrictionState.RESTRICTED);
        resetMocks();

        // when
        uut.onParkingStateChanged(EParkingState.PARKING_STATE_ON);

        // then
        verify(mSubscriptionMock)
                .onStateChanged(EJudgmentType.Type1, ERestrictionState.NOT_RESTRICTED);
    }

    @Test
    public void onSpeedChanged() {
        // when
        uut.onSpeedChanged(0);
        uut.onSpeedChanged(0);

        // then state -> NOT_RESTRICTED, no notification (default state)
        verifyZeroInteractions(mSubscriptionMock);
        resetMocks();

        // when
        uut.onSpeedChanged(1);

        // then
        verify(mSubscriptionMock).onStateChanged(EJudgmentType.Type1, ERestrictionState.RESTRICTED);
        resetMocks();

        // when
        uut.onSpeedChanged(0);

        // then
        verify(mSubscriptionMock)
                .onStateChanged(EJudgmentType.Type1, ERestrictionState.NOT_RESTRICTED);
        resetMocks();

        // when
        uut.onSpeedChanged(1);
        uut.onSpeedChanged(1);

        // then
        verify(mSubscriptionMock).onStateChanged(EJudgmentType.Type1, ERestrictionState.RESTRICTED);
        resetMocks();

        // when
        uut.onSpeedChanged(0);

        // then
        verify(mSubscriptionMock)
                .onStateChanged(EJudgmentType.Type1, ERestrictionState.NOT_RESTRICTED);
    }

    @Test
    public void toggleDisable() {
        // init with restricted
        uut.onSpeedChanged(1);

        // when
        uut.toggleDisable(true);
        // then state -> NOT_RESTRICTED, with notification
        verify(mSubscriptionMock)
                .onStateChanged(EJudgmentType.Type1, ERestrictionState.NOT_RESTRICTED);
        resetMocks();

        // when
        uut.onSpeedChanged(1);
        uut.onSpeedChanged(0);
        uut.onSpeedChanged(0);
        uut.onSpeedChanged(1);

        // then state -> RESTRICTED, no notification
        verifyZeroInteractions(mSubscriptionMock);
        resetMocks();

        // when
        uut.toggleDisable(false);

        // then state -> RESTRICTED, with notification
        verify(mSubscriptionMock).onStateChanged(EJudgmentType.Type1, ERestrictionState.RESTRICTED);
    }

    @Test
    public void onTimerTick_restrictionAfterThreeSecondsWithoutCpuCommUpdates() {
        // when
        uut.onTimerTick(FIRST_TIME_STAMP);
        uut.onParkingStateChanged(EParkingState.PARKING_STATE_ON);

        // then
        verifyZeroInteractions(mSubscriptionMock);
        resetMocks();

        // when
        uut.onTimerTick(SECOND_TIME_STAMP);
        uut.onParkingStateChanged(EParkingState.PARKING_STATE_ON);

        // then
        verify(mSubscriptionMock).onStateChanged(EJudgmentType.Type1, ERestrictionState.RESTRICTED);
        verify(mSubscriptionMock).onStateChanged(EJudgmentType.Type1, ERestrictionState.RESTRICTED);
        resetMocks();

        // when
        uut.onTimerTick(THIRD_TIME_STAMP);
        uut.onParkingStateChanged(EParkingState.PARKING_STATE_ON);

        // then
        verify(mSubscriptionMock)
                .onStateChanged(EJudgmentType.Type1, ERestrictionState.NOT_RESTRICTED);
        verify(mSubscriptionMock)
                .onStateChanged(EJudgmentType.Type1, ERestrictionState.NOT_RESTRICTED);
    }

    @Test
    public void onTimerTick_restrictionAfterThreeSecondsWithoutInitialCpuCommMassage() {
        // when
        uut.onTimerTick(FIRST_TIME_STAMP);

        // then
        verifyZeroInteractions(mSubscriptionMock);
        resetMocks();

        // when
        uut.onTimerTick(SECOND_TIME_STAMP);

        // then
        verify(mSubscriptionMock).onStateChanged(EJudgmentType.Type1, ERestrictionState.RESTRICTED);
        verify(mSubscriptionMock).onStateChanged(EJudgmentType.Type1, ERestrictionState.RESTRICTED);
        resetMocks();

        // when
        uut.onTimerTick(THIRD_TIME_STAMP);
        uut.onParkingStateChanged(EParkingState.PARKING_STATE_ON);

        // then
        verify(mSubscriptionMock)
                .onStateChanged(EJudgmentType.Type1, ERestrictionState.NOT_RESTRICTED);
        verify(mSubscriptionMock)
                .onStateChanged(EJudgmentType.Type1, ERestrictionState.NOT_RESTRICTED);
    }

    @Test
    public void onTimerTick_logMessageAfterThreeSecondsWithoutCpuCommUpdates() {
        // when
        uut.onTimerTick(FIRST_TIME_STAMP);

        // then
        verifyZeroInteractions(mIJudgmentInputStorerMock);
        resetMocks();

        // when
        uut.onTimerTick(SECOND_TIME_STAMP);

        // then
        verify(mIJudgmentInputStorerMock)
                .onCpuComTimeoutStartExpired(SECOND_TIME_STAMP, SECOND_TIME_STAMP);
        resetMocks();

        // when
        uut.onTimerTick(THIRD_TIME_STAMP);

        // then
        verify(mIJudgmentInputStorerMock).onCpuComTimeoutStillExpired(THIRD_TIME_STAMP);
        resetMocks();

        // when
        uut.onTimerTick(FIRST_TIME_STAMP);
        uut.onParkingStateChanged(EParkingState.PARKING_STATE_ON);

        // then
        verify(mIJudgmentInputStorerMock).onCpuComTimeoutFinishExpired(FIRST_TIME_STAMP);
    }

    @Test
    public void testGetState() {
        assertEquals(ERestrictionState.NOT_RESTRICTED, uut.getState(EJudgmentType.Type1));
        assertEquals(ERestrictionState.NOT_RESTRICTED, uut.getState(EJudgmentType.Type2));

        uut.onParkingStateChanged(EParkingState.PARKING_STATE_OFF);

        assertEquals(ERestrictionState.RESTRICTED, uut.getState(EJudgmentType.Type1));
        assertEquals(ERestrictionState.RESTRICTED, uut.getState(EJudgmentType.Type2));

        // test default state of uninitialized judgment
        assertEquals(DEFAULT_JUDGMENT_STATE_VALUE, uut.getState(EJudgmentType.Type3));
        assertEquals(DEFAULT_JUDGMENT_STATE_VALUE, uut.getState(EJudgmentType.Type3));
    }
}
