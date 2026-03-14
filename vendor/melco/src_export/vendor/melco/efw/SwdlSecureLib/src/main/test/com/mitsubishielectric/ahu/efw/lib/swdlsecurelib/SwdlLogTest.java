/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.swdlsecurelib;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
public class SwdlLogTest {
    private SwdlLog swdlLog;

    /*
    This test does not test for behavior.
    The test is needed to increase coverage.
    */
    @Test
    public void initializeNormalFlow() {
        SwdlLog.initialize();
    }

    /*
    This test does not test for behavior.
    The test is needed to increase coverage.
    */
    @Test
    public void terminateNormalFlow() {
        SwdlLog.terminate();
    }
}
