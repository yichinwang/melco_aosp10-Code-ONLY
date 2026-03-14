/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ddcontrol.judgment;

import static com.mitsubishielectric.ahu.efw.ddcontrol.Const.SPEED_UNKNOWN_VALUE;
import static org.junit.Assert.assertEquals;

import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.config.JudgmentType7Config;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.type.JudgmentProcessorType7;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import java.util.Random;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;

public class JudgmentProcessorType7Test {
    private final int RESTRI_SPEED = 10;
    private final int MIDDLE_SPEED = 7;
    private final int CANCEL_SPEED = 5;

    @Mock
    private JudgmentType7Config mJudgmentType7Config =
            new JudgmentType7Config(CANCEL_SPEED + 1, RESTRI_SPEED);

    private JudgmentProcessorType7 uut;

    private Random mRandom = new Random();

    @Before
    public void setUp() {
        uut = new JudgmentProcessorType7(mJudgmentType7Config);

        uut.processParkingStateChange(EParkingState.PARKING_STATE_OFF);
    }

    @Test(expected = NullPointerException.class)
    public void JudgmentProcessorType7_nullArg() {
        new JudgmentProcessorType7(null);
    }

    @Test
    public void processSpeedChange_changeSpeedFromCancelToMiddle() {
        // when
        ERestrictionState actualForCancelSpeed = uut.processSpeedChange(CANCEL_SPEED);
        ERestrictionState actualForMiddleSpeed = uut.processSpeedChange(MIDDLE_SPEED);

        // then
        assertEquals(ERestrictionState.NOT_RESTRICTED, actualForCancelSpeed);
        assertEquals(ERestrictionState.NOT_RESTRICTED, actualForMiddleSpeed);
    }

    @Test
    public void processSpeedChange_changeSpeedFromMiddleToRestriction() {
        // when
        ERestrictionState actualForMiddleSpeed = uut.processSpeedChange(MIDDLE_SPEED);
        ERestrictionState actualForRestriSpeed = uut.processSpeedChange(RESTRI_SPEED);

        // then
        assertEquals(ERestrictionState.NOT_RESTRICTED, actualForMiddleSpeed);
        assertEquals(ERestrictionState.RESTRICTED, actualForRestriSpeed);
    }

    @Test
    public void processSpeedChange_changeSpeedFromRestrictionToMiddle() {
        // when
        ERestrictionState actualForRestriSpeed = uut.processSpeedChange(RESTRI_SPEED);
        ERestrictionState actualForMiddleSpeed = uut.processSpeedChange(MIDDLE_SPEED);

        // then
        assertEquals(ERestrictionState.RESTRICTED, actualForRestriSpeed);
        assertEquals(ERestrictionState.RESTRICTED, actualForMiddleSpeed);
    }

    @Test
    public void processSpeedChange_changeSpeedFromRestrictionToMiddleAndToCancel() {
        // when
        processSpeedChange_changeSpeedFromRestrictionToMiddle();
        ERestrictionState actualForCancelSpeed = uut.processSpeedChange(CANCEL_SPEED);

        // then
        assertEquals(ERestrictionState.NOT_RESTRICTED, actualForCancelSpeed);
    }

    @Test
    public void processParkingStateChange_changeSpeedFromCancelToMiddle() {
        // given
        uut.processParkingStateChange(EParkingState.PARKING_STATE_ON);

        // when
        ERestrictionState actualForCancelSpeed = uut.processSpeedChange(CANCEL_SPEED);
        ERestrictionState actualForMiddleSpeed = uut.processSpeedChange(MIDDLE_SPEED);

        // then
        assertEquals(ERestrictionState.NOT_RESTRICTED, actualForCancelSpeed);
        assertEquals(ERestrictionState.NOT_RESTRICTED, actualForMiddleSpeed);
    }

    @Test
    public void processParkingStateChange_changeSpeedFromMiddleToRestriction() {
        // given
        uut.processParkingStateChange(EParkingState.PARKING_STATE_ON);

        // when
        ERestrictionState actualForMiddleSpeed = uut.processSpeedChange(MIDDLE_SPEED);
        ERestrictionState actualForRestriSpeed = uut.processSpeedChange(RESTRI_SPEED);

        // then
        assertEquals(ERestrictionState.NOT_RESTRICTED, actualForMiddleSpeed);
        assertEquals(ERestrictionState.NOT_RESTRICTED, actualForRestriSpeed);
    }

    @Test
    public void processParkingStateChange_changeSpeedFromRestrictionToMiddle() {
        // given
        uut.processParkingStateChange(EParkingState.PARKING_STATE_ON);

        // when
        ERestrictionState actualForRestriSpeed = uut.processSpeedChange(RESTRI_SPEED);
        ERestrictionState actualForMiddleSpeed = uut.processSpeedChange(MIDDLE_SPEED);

        // then
        assertEquals(ERestrictionState.NOT_RESTRICTED, actualForRestriSpeed);
        assertEquals(ERestrictionState.NOT_RESTRICTED, actualForMiddleSpeed);
    }

    @Test
    public void processParkingStateChange_changeSpeedFromRestrictionToMiddleAndToCancel() {
        // given
        uut.processParkingStateChange(EParkingState.PARKING_STATE_ON);

        // when
        processParkingStateChange_changeSpeedFromRestrictionToMiddle();
        ERestrictionState actualForCancelSpeed = uut.processSpeedChange(CANCEL_SPEED);

        // then
        assertEquals(ERestrictionState.NOT_RESTRICTED, actualForCancelSpeed);
    }

    // should return last restriction state
    @Test
    public void processTimerTickChange_lastStateRestricted() {
        // given
        uut.processSpeedChange(RESTRI_SPEED);

        // when
        ERestrictionState actual = uut.processTimerTickChange(mRandom.nextLong());

        // then
        assertEquals(ERestrictionState.RESTRICTED, actual);
    }

    // should return last restriction state
    @Test
    public void processTimerTickChange_lastStateNonRestricted() {
        // given
        uut.processSpeedChange(CANCEL_SPEED);

        // when
        ERestrictionState actual = uut.processTimerTickChange(mRandom.nextLong());

        // then
        assertEquals(ERestrictionState.NOT_RESTRICTED, actual);
    }

    @Test
    public void processSpeedChange_speedUnknownValue_parkingStateOff() {
        // when
        ERestrictionState actual = uut.processSpeedChange(SPEED_UNKNOWN_VALUE);

        // then
        assertEquals(ERestrictionState.NOT_RESTRICTED, actual);
    }

    @Test
    public void processSpeedChange_speedUnknownValue_parkingStateOn() {
        // given
        uut.processParkingStateChange(EParkingState.PARKING_STATE_ON);

        // when
        ERestrictionState actual = uut.processSpeedChange(SPEED_UNKNOWN_VALUE);

        // then
        assertEquals(ERestrictionState.NOT_RESTRICTED, actual);
    }

    @Test
    public void judgeByParkingStateCheckWhenNullState() {
        final ERestrictionState normal =
                uut.processParkingStateChange(EParkingState.PARKING_STATE_ON);
        final ERestrictionState whenNull = uut.processParkingStateChange(null);
        Assert.assertEquals(normal, whenNull);
    }
}
