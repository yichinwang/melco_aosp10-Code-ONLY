/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.ddcontrol.judgment;

import static com.mitsubishielectric.ahu.efw.ddcontrol.Const.SPEED_UNKNOWN_VALUE;
import static org.junit.Assert.assertEquals;

import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.type.JudgmentProcessorType1;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

public class JudgmentProcessorType1Test {

    private JudgmentProcessorType1 uut;

    @Before
    public void setUp() {
        uut = new JudgmentProcessorType1();
    }

    @Test
    public void getJudgmentType() {
        assertEquals(EJudgmentType.Type1, uut.getJudgmentType());
    }

    @Test
    public void processSpeedChangeDefault() {
        // processSpeedChange should return previous Restriction State for this processor.
        // We haven't provided any inputs for Processor yet so it should return default state
        // which is NOT_RESTRICTED
        assertEquals(uut.processSpeedChange(100), ERestrictionState.NOT_RESTRICTED);
        assertEquals(uut.processSpeedChange(0), ERestrictionState.NOT_RESTRICTED);
        assertEquals(uut.processSpeedChange(Integer.MAX_VALUE), ERestrictionState.NOT_RESTRICTED);
        assertEquals(uut.processSpeedChange(SPEED_UNKNOWN_VALUE), ERestrictionState.NOT_RESTRICTED);
    }

    @Test
    public void processSpeedChangeCheckAllStatesReachable() {
        // processSpeedChange should return previous Restriction State for this processor.

        // this should switch processor to Restricted state
        uut.processParkingStateChange(EParkingState.PARKING_STATE_OFF);

        assertEquals(uut.processSpeedChange(100), ERestrictionState.RESTRICTED);
        assertEquals(uut.processSpeedChange(0), ERestrictionState.RESTRICTED);
        assertEquals(uut.processSpeedChange(Integer.MAX_VALUE), ERestrictionState.RESTRICTED);

        uut.processParkingStateChange(EParkingState.PARKING_STATE_ON);

        assertEquals(uut.processSpeedChange(100), ERestrictionState.NOT_RESTRICTED);
        assertEquals(uut.processSpeedChange(0), ERestrictionState.NOT_RESTRICTED);
        assertEquals(uut.processSpeedChange(Integer.MAX_VALUE), ERestrictionState.NOT_RESTRICTED);
    }

    @Test
    public void processParkingStateChange() {
        // JudgmentProcessorType1 should return RESTRICTED for PARKING_STATE_ON
        // and NOT_RESTRICTED for PARKING_STATE_OFF

        assertEquals(
                uut.processParkingStateChange(EParkingState.PARKING_STATE_OFF),
                ERestrictionState.RESTRICTED);
        assertEquals(
                uut.processParkingStateChange(EParkingState.PARKING_STATE_ON),
                ERestrictionState.NOT_RESTRICTED);
        assertEquals(
                uut.processParkingStateChange(EParkingState.PARKING_STATE_OFF),
                ERestrictionState.RESTRICTED);
    }

    @Test
    public void processTimerTickChange() {
        assertEquals(uut.processTimerTickChange(0), ERestrictionState.NOT_RESTRICTED);

        uut.processParkingStateChange(EParkingState.PARKING_STATE_OFF);

        assertEquals(uut.processTimerTickChange(Long.MAX_VALUE), ERestrictionState.RESTRICTED);

        uut.processParkingStateChange(EParkingState.PARKING_STATE_ON);

        assertEquals(
                uut.processTimerTickChange(Long.MAX_VALUE / 2), ERestrictionState.NOT_RESTRICTED);
    }

    @Test
    public void processParkingStateCheckGetLastRestrictionStateWhenNullInputTest() {
        final ERestrictionState state =
                uut.processParkingStateChange(EParkingState.PARKING_STATE_OFF);
        final ERestrictionState state_null = uut.processParkingStateChange(null);
        Assert.assertEquals(state, state_null);
    }
}
