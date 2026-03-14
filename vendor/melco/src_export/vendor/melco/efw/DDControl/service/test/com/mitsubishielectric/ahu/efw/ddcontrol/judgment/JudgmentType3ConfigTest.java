/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.ddcontrol.judgment;

import static org.junit.Assert.*;

import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.config.JudgmentType3Config;
import java.util.Random;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PowerMockIgnore({
    "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
})
@PrepareForTest({JudgmentType3Config.class})
public class JudgmentType3ConfigTest {

    private JudgmentType3Config uut;

    private final int GIVEN_MIN_TIME_THRESHOLD = new Random().nextInt();

    @Before
    public void setUp() throws Exception {
        uut = new JudgmentType3Config(GIVEN_MIN_TIME_THRESHOLD);
    }

    @Test
    public void getMinTimeThreshold() {
        // when
        int actual = uut.getMinTimeThreshold();

        // then
        assertEquals(GIVEN_MIN_TIME_THRESHOLD, actual);
    }
}
