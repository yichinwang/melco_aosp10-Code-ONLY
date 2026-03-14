/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ecuonlineservice;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
public class DelayUnitTests {
    private Delay delay;

    @Before
    public void init() {
        delay = new Delay();
    }

    @Test
    public void waitTest() throws InterruptedException {
        delay.wait(1);
    }
}
