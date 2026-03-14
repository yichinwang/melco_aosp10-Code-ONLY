/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.ddcontrol.judgment;

import static com.mitsubishielectric.ahu.efw.ddcontrol.Const.SPEED_UNKNOWN_VALUE;
import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.verify;

import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.config.JudgmentType4to6Config;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.type.AbstractJudgmentProcessor;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.type.JudgmentProcessorType4to6;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
    JudgmentType4to6Config.class,
})
public class JudgmentProcessorType4to6Test {
    @Mock private JudgmentType4to6Config mJudgmentType4to6ConfigMock;

    private JudgmentProcessorType4to6 uut;

    private static final int MAX_SPEED = 100;
    private static final int CANCEL_SPEED = 10;
    private static final int ZERO_SPEED = 0;

    @Before
    public void setUp() {
        JudgmentType4to6Config config = new JudgmentType4to6Config(CANCEL_SPEED, MAX_SPEED);
        uut = new JudgmentProcessorType4to6(EJudgmentType.Type4, config);
    }

    @Test(expected = NullPointerException.class)
    public void JudgmentProcessorType4to6_nullArg1() {
        new JudgmentProcessorType4to6(null, mJudgmentType4to6ConfigMock);
    }

    @Test(expected = NullPointerException.class)
    public void JudgmentProcessorType4to6_nullArg2() {
        new JudgmentProcessorType4to6(EJudgmentType.Type4, null);
    }

    @Test
    public void JudgmentProcessorType4to6() {
        for (EJudgmentType judgmentType : EJudgmentType.values()) {
            // when
            AbstractJudgmentProcessor local_uut =
                    new JudgmentProcessorType4to6(judgmentType, mJudgmentType4to6ConfigMock);

            // then
            EJudgmentType actual = local_uut.getJudgmentType();
            assertEquals(actual, judgmentType);

            verify(mJudgmentType4to6ConfigMock).getRestrictionCancellationSpeed();
            verify(mJudgmentType4to6ConfigMock).getRestrictionMaxSpeed();

            Mockito.reset(mJudgmentType4to6ConfigMock);
        }
    }

    @Test
    public void processSpeedChange() {
        unRestrictedSpeed();
        reachedRestrictedSpeed();
        lowerThanRestrictedSpeed();
        reachedCancelSpeed();
    }

    private void unRestrictedSpeed() {
        // we haven't reached restricted speed
        assertEquals(ERestrictionState.NOT_RESTRICTED, uut.processSpeedChange(ZERO_SPEED));
        assertEquals(ERestrictionState.NOT_RESTRICTED, uut.processSpeedChange(MAX_SPEED));
    }

    private void reachedRestrictedSpeed() {
        assertEquals(ERestrictionState.RESTRICTED, uut.processSpeedChange(MAX_SPEED + 1));
        assertEquals(ERestrictionState.RESTRICTED, uut.processSpeedChange(Integer.MAX_VALUE));
    }

    private void lowerThanRestrictedSpeed() {
        assertEquals(
                ERestrictionState.RESTRICTED,
                uut.processSpeedChange((CANCEL_SPEED + MAX_SPEED) / 2));
        assertEquals(ERestrictionState.RESTRICTED, uut.processSpeedChange(CANCEL_SPEED + 1));
    }

    private void reachedCancelSpeed() {
        assertEquals(ERestrictionState.NOT_RESTRICTED, uut.processSpeedChange(CANCEL_SPEED));
        assertEquals(ERestrictionState.NOT_RESTRICTED, uut.processSpeedChange(ZERO_SPEED));
        assertEquals(ERestrictionState.NOT_RESTRICTED, uut.processSpeedChange(MAX_SPEED));
    }

    @Test
    public void processParkingStateChange() {
        // Parking state should not be processed in judgment
        for (EParkingState parkingState : EParkingState.values()) {
            // default restriction state
            assertEquals(
                    ERestrictionState.NOT_RESTRICTED, uut.processParkingStateChange(parkingState));

            reachedRestrictedSpeed();
            assertEquals(
                    ERestrictionState.RESTRICTED,
                    uut.processParkingStateChange(EParkingState.PARKING_STATE_OFF));

            reachedCancelSpeed();
            assertEquals(
                    ERestrictionState.NOT_RESTRICTED,
                    uut.processParkingStateChange(EParkingState.PARKING_STATE_ON));
        }
    }

    @Test
    public void processTimerTickChange() {
        // TimerTick should not be processed in judgment

        assertEquals(ERestrictionState.NOT_RESTRICTED, uut.processTimerTickChange(0));
        // changing previous Restriction type
        reachedRestrictedSpeed();
        assertEquals(ERestrictionState.RESTRICTED, uut.processTimerTickChange(Long.MAX_VALUE));
        // changing again
        reachedCancelSpeed();
        assertEquals(
                ERestrictionState.NOT_RESTRICTED, uut.processTimerTickChange(Long.MAX_VALUE / 2));
    }

    @Test
    public void unknownSpeedTest() {
        assertEquals(ERestrictionState.NOT_RESTRICTED, uut.processSpeedChange(SPEED_UNKNOWN_VALUE));
    }
}
