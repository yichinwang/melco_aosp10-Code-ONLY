/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.ddcontrol.judgment;

import static com.mitsubishielectric.ahu.efw.ddcontrol.Const.DEFAULT_TYPE7_RESTRICTION_CANCELLATION_SPEED;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Const.DEFAULT_TYPE7_RESTRICTION_MAX_SPEED;
import static org.junit.Assert.*;

import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.config.JudgmentType7Config;
import org.junit.Before;
import org.junit.Test;

public class JudgmentType7ConfigTest {
    private JudgmentType7Config uut;

    @Before
    public void setUp() {
        uut =
                new JudgmentType7Config(
                        DEFAULT_TYPE7_RESTRICTION_CANCELLATION_SPEED,
                        DEFAULT_TYPE7_RESTRICTION_MAX_SPEED);
    }

    @Test
    public void getRestrictionCancellationSpeed() {
        // when
        int actual = uut.getRestrictionCancellationSpeed();

        // then
        assertEquals(DEFAULT_TYPE7_RESTRICTION_CANCELLATION_SPEED, actual);
    }

    @Test
    public void getRestrictionMaxSpeed() {
        // when
        int actual = uut.getRestrictionMaxSpeed();

        // then
        assertEquals(DEFAULT_TYPE7_RESTRICTION_MAX_SPEED, actual);
    }
}
