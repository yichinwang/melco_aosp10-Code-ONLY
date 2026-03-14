/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.ddcontrol.judgment;

import static com.mitsubishielectric.ahu.efw.ddcontrol.Const.SPEED_UNKNOWN_VALUE;
import static org.junit.Assert.assertEquals;

import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.config.JudgmentType3Config;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.type.JudgmentProcessorType3;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

public class JudgmentProcessorType3Test {
    private final int RESTRICTED_SPEED = 1;
    private final int ZERO_SPEED = 0;

    private final int THRESHOLD_IN_SECONDS = 1;
    private final int THRESHOLD_IN_MILLISECONDS = THRESHOLD_IN_SECONDS * 1000;

    private JudgmentType3Config mJudgmentType3ConfigMock =
            new JudgmentType3Config(THRESHOLD_IN_SECONDS);

    private JudgmentProcessorType3 uut;

    @Before
    public void setUp() {
        uut = new JudgmentProcessorType3(mJudgmentType3ConfigMock);
    }

    @Test(expected = NullPointerException.class)
    public void JudgmentProcessorType3_nullArg() {
        new JudgmentProcessorType3(null);
    }

    @Test
    public void processSpeedChange_changeSpeedFromZeroToRestricted() {
        // when
        ERestrictionState actualZeroSpeed = uut.processSpeedChange(ZERO_SPEED);
        ERestrictionState actualRestrictedSpeed = uut.processSpeedChange(RESTRICTED_SPEED);

        // then
        assertEquals(ERestrictionState.NOT_RESTRICTED, actualZeroSpeed);
        assertEquals(ERestrictionState.RESTRICTED, actualRestrictedSpeed);
    }

    @Test
    public void processSpeedChange_changeSpeedFromRestrictedToZero() {
        // when
        ERestrictionState actualRestrictedSpeed = uut.processSpeedChange(RESTRICTED_SPEED);
        ERestrictionState actualZeroSpeed = uut.processSpeedChange(ZERO_SPEED);

        // then
        assertEquals(ERestrictionState.RESTRICTED, actualRestrictedSpeed);
        assertEquals(ERestrictionState.RESTRICTED, actualZeroSpeed);
    }

    @Test
    public void processSpeedChange_changeSpeedFromZeroToUnknownSpeed() {
        // when
        ERestrictionState actualZeroSpeed = uut.processSpeedChange(ZERO_SPEED);
        ERestrictionState actualUnknownSpeed = uut.processSpeedChange(SPEED_UNKNOWN_VALUE);

        // then
        assertEquals(ERestrictionState.NOT_RESTRICTED, actualZeroSpeed);
        assertEquals(ERestrictionState.NOT_RESTRICTED, actualUnknownSpeed);
    }

    @Test
    public void processSpeedChange_changeSpeedFromRestrictedToUnknownSpeed() {
        // when
        ERestrictionState actualRestrictedSpeed = uut.processSpeedChange(RESTRICTED_SPEED);
        ERestrictionState actualUnknownSpeed = uut.processSpeedChange(SPEED_UNKNOWN_VALUE);

        // then
        assertEquals(ERestrictionState.RESTRICTED, actualRestrictedSpeed);
        assertEquals(ERestrictionState.NOT_RESTRICTED, actualUnknownSpeed);
    }

    @Test
    public void processTimerTickChange_onRestrictedSpeed() {
        // given
        processSpeedChange_changeSpeedFromZeroToRestricted();

        // when
        ERestrictionState actual = uut.processTimerTickChange(THRESHOLD_IN_MILLISECONDS);

        // then
        assertEquals(ERestrictionState.RESTRICTED, actual);
    }

    @Test
    public void processTimerTickChange_onZeroSpeed() {
        // given
        processSpeedChange_changeSpeedFromRestrictedToZero();

        // when
        ERestrictionState actual = uut.processTimerTickChange(THRESHOLD_IN_MILLISECONDS);

        // then
        assertEquals(ERestrictionState.NOT_RESTRICTED, actual);
    }

    @Test
    public void processTimerTickChange_fromZeroToUnknownSpeed() {
        // given
        processSpeedChange_changeSpeedFromZeroToUnknownSpeed();

        // when
        ERestrictionState actual = uut.processTimerTickChange(THRESHOLD_IN_MILLISECONDS);

        // then
        assertEquals(ERestrictionState.NOT_RESTRICTED, actual);
    }

    @Test
    public void processTimerTickChange_fromRestrictedToUnknownSpeed() {
        // given
        processSpeedChange_changeSpeedFromRestrictedToUnknownSpeed();

        // when
        ERestrictionState actual = uut.processTimerTickChange(THRESHOLD_IN_MILLISECONDS);

        // then
        assertEquals(ERestrictionState.NOT_RESTRICTED, actual);
    }

    // must return last restriction state
    @Test
    public void processParkingStateChange_lastStateRestricted() {
        // given
        uut.processSpeedChange(RESTRICTED_SPEED);

        for (EParkingState state : EParkingState.values()) {
            // when
            ERestrictionState actual = uut.processParkingStateChange(state);

            // then
            assertEquals(ERestrictionState.RESTRICTED, actual);
        }
    }

    // must return last restriction state
    @Test
    public void processParkingStateChange_lastStateNotRestricted() {
        // given
        uut.processSpeedChange(ZERO_SPEED);

        for (EParkingState state : EParkingState.values()) {
            // when
            ERestrictionState actual = uut.processParkingStateChange(state);

            // then
            assertEquals(ERestrictionState.NOT_RESTRICTED, actual);
        }
    }

    @Test
    public void processTimerTickChangeIntervalInSecondsMoreThanMinTimeThresholdSecondsTest() {
        final ERestrictionState before = uut.processSpeedChange(0);
        final ERestrictionState after = uut.processTimerTickChange(1);

        Assert.assertEquals(before, after);
    }
}
