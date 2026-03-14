/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.ddcontrol.judgment;

import static com.mitsubishielectric.ahu.efw.ddcontrol.Const.SPEED_UNKNOWN_VALUE;
import static org.junit.Assert.assertEquals;

import com.mitsubishielectric.ahu.efw.ddcontrol.Const;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.config.JudgmentType2Config;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.type.JudgmentProcessorInterface;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.type.JudgmentProcessorType2;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import org.junit.Before;
import org.junit.Test;

public class JudgmentProcessorType2Test {
    private static final int MAX_SPEED = 50;
    private static final int TIME_INTERVAL = 10;

    private JudgmentProcessorType2 uut;

    @Before
    public void setUp() {
        uut = new JudgmentProcessorType2(new JudgmentType2Config(MAX_SPEED, TIME_INTERVAL));
    }

    @Test(expected = NullPointerException.class)
    public void JudgmentProcessorType2_nullArg() {
        new JudgmentProcessorType2(null);
    }

    @Test
    public void getJudgmentType() {
        assertEquals(uut.getJudgmentType(), EJudgmentType.Type2);
    }

    @Test
    public void speedLesserThanMax() {
        assertEquals(uut.processSpeedChange(0), ERestrictionState.NOT_RESTRICTED);

        assertEquals(uut.processSpeedChange(MAX_SPEED - 1), ERestrictionState.NOT_RESTRICTED);

        assertEquals(uut.processSpeedChange(MAX_SPEED / 2), ERestrictionState.NOT_RESTRICTED);
    }

    @Test
    public void speedReachedMoreThanAllowedAndReturning() {
        assertEquals(uut.processSpeedChange(MAX_SPEED + 1), ERestrictionState.RESTRICTED);

        assertEquals(uut.processSpeedChange(Integer.MAX_VALUE / 2), ERestrictionState.RESTRICTED);

        assertEquals(uut.processSpeedChange(Integer.MAX_VALUE), ERestrictionState.RESTRICTED);

        // Speed just lowered after being more than max Should be restricted
        assertEquals(uut.processSpeedChange(MAX_SPEED - 1), ERestrictionState.RESTRICTED);
        assertEquals(uut.processTimerTickChange(0), ERestrictionState.RESTRICTED);
        //  timeInterval seconds passed. Now getting the same speed we need to cancel restriction
        assertEquals(
                uut.processTimerTickChange((long) (TIME_INTERVAL * 1000) + 1),
                ERestrictionState.NOT_RESTRICTED);
    }

    @Test
    public void processParkingStateChange() {
        assertEquals(
                uut.processParkingStateChange(EParkingState.PARKING_STATE_ON),
                ERestrictionState.NOT_RESTRICTED);

        assertEquals(
                uut.processParkingStateChange(EParkingState.PARKING_STATE_OFF),
                ERestrictionState.RESTRICTED);
    }

    @Test
    public void processTimerTickChange() {
        // Nothing changed so should return default value
        assertEquals(uut.processTimerTickChange(100), ERestrictionState.NOT_RESTRICTED);

        uut.processSpeedChange(MAX_SPEED + 10);

        assertEquals(
                uut.processTimerTickChange((long) (TIME_INTERVAL + 1) * 1000),
                ERestrictionState.RESTRICTED);
    }

    @Test
    public void speedGoingBackAndForth() {
        long timePassed = checkBasicSpeedPattern(uut);

        assertEquals(uut.processSpeedChange(MAX_SPEED + 10), ERestrictionState.RESTRICTED);
        timePassed += 1;
        assertEquals(uut.processTimerTickChange((timePassed) * 1000), ERestrictionState.RESTRICTED);
        // lowering the speed
        assertEquals(uut.processSpeedChange(MAX_SPEED - 10), ERestrictionState.RESTRICTED);
        timePassed += 1;
        assertEquals(uut.processTimerTickChange((timePassed) * 1000), ERestrictionState.RESTRICTED);
        // now actually moving at higher speed. Check whether timer

        assertEquals(uut.processSpeedChange(MAX_SPEED + 10), ERestrictionState.RESTRICTED);
        timePassed += TIME_INTERVAL;
        assertEquals(uut.processTimerTickChange(timePassed * 1000), ERestrictionState.RESTRICTED);
    }

    private long checkBasicSpeedPattern(JudgmentProcessorType2 unitUnderTest) {
        long timePassed = 1;
        assertEquals(unitUnderTest.processSpeedChange(0), ERestrictionState.NOT_RESTRICTED);
        assertEquals(
                unitUnderTest.processTimerTickChange(timePassed), ERestrictionState.NOT_RESTRICTED);
        assertEquals(
                unitUnderTest.processSpeedChange(JudgmentProcessorType2Test.MAX_SPEED + 10),
                ERestrictionState.RESTRICTED);
        // We're in restricted zone lowering the speed
        assertEquals(
                unitUnderTest.processSpeedChange(JudgmentProcessorType2Test.MAX_SPEED - 10),
                ERestrictionState.RESTRICTED);
        // waiting on the same speed to cancel restriction
        timePassed += JudgmentProcessorType2Test.TIME_INTERVAL + 5;
        assertEquals(
                unitUnderTest.processTimerTickChange((timePassed) * 1000),
                ERestrictionState.NOT_RESTRICTED);
        // now back to restricted speed
        assertEquals(
                unitUnderTest.processSpeedChange(JudgmentProcessorType2Test.MAX_SPEED + 10),
                ERestrictionState.RESTRICTED);
        // again lowering speed
        assertEquals(
                unitUnderTest.processSpeedChange(JudgmentProcessorType2Test.MAX_SPEED - 10),
                ERestrictionState.RESTRICTED);
        // still don't reached needed timing
        timePassed += 5;
        assertEquals(
                unitUnderTest.processTimerTickChange((timePassed) * 1000),
                ERestrictionState.RESTRICTED);
        // reached needed timing
        timePassed += 15;
        assertEquals(
                unitUnderTest.processTimerTickChange((timePassed) * 1000),
                ERestrictionState.NOT_RESTRICTED);

        return timePassed;
    }

    @Test
    public void speedAndParkingStateDependencyTest() {
        long timePassed = checkBasicSpeedPattern(uut);

        assertEquals(uut.processSpeedChange(0), ERestrictionState.NOT_RESTRICTED);

        assertEquals(
                uut.processParkingStateChange(EParkingState.PARKING_STATE_OFF),
                ERestrictionState.RESTRICTED);

        assertEquals(
                uut.processParkingStateChange(EParkingState.PARKING_STATE_ON),
                ERestrictionState.NOT_RESTRICTED);

        assertEquals(uut.processSpeedChange(MAX_SPEED + 1), ERestrictionState.RESTRICTED);

        timePassed += TIME_INTERVAL + 1;
        assertEquals(uut.processTimerTickChange((timePassed) * 1000), ERestrictionState.RESTRICTED);

        assertEquals(uut.processSpeedChange(MAX_SPEED - 1), ERestrictionState.RESTRICTED);

        timePassed += TIME_INTERVAL + 1;
        assertEquals(
                ERestrictionState.NOT_RESTRICTED, uut.processTimerTickChange((timePassed) * 1000));

        assertEquals(
                ERestrictionState.RESTRICTED,
                uut.processParkingStateChange(EParkingState.PARKING_STATE_OFF));
    }

    @Test
    public void speedIsUnknownTest() {
        assertEquals(ERestrictionState.NOT_RESTRICTED, uut.processSpeedChange(SPEED_UNKNOWN_VALUE));
        assertEquals(ERestrictionState.NOT_RESTRICTED, uut.processTimerTickChange(10));
        assertEquals(
                ERestrictionState.NOT_RESTRICTED,
                uut.processParkingStateChange(EParkingState.PARKING_STATE_ON));
    }

    @Test
    public void testDefaultConfigs() {
        int maxSpeed = Const.DEFAULT_TYPE2_MAX_SPEED_THRESHOLD;
        int timeInterval = Const.DEFAULT_TYPE2_MIN_TIME_THRESHOLD;
        JudgmentProcessorInterface unitUnderTest =
                new JudgmentProcessorType2(new JudgmentType2Config(maxSpeed, timeInterval));
        assertEquals(
                ERestrictionState.NOT_RESTRICTED,
                unitUnderTest.processParkingStateChange(EParkingState.PARKING_STATE_ON));

        assertEquals(ERestrictionState.NOT_RESTRICTED, unitUnderTest.processSpeedChange(0));
        assertEquals(ERestrictionState.NOT_RESTRICTED, unitUnderTest.processTimerTickChange(0));
        assertEquals(ERestrictionState.NOT_RESTRICTED, unitUnderTest.processTimerTickChange(1));
        assertEquals(ERestrictionState.RESTRICTED, unitUnderTest.processSpeedChange(1));
    }
}
