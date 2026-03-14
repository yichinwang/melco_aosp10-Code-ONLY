/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import static org.junit.Assert.*;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import org.junit.Test;

public class ShutdownAnimationStateCommandTest {

    private static final int CMD = 0x85;
    private static final int SUB_CMD = 0x8F;

    private CpuCommand mShutdownAnimationStateCommandShow = new ShutdownAnimationStateCommand(true);
    private CpuCommand mShutdownAnimationStateCommandHide =
            new ShutdownAnimationStateCommand(false);

    @Test
    public void ShutdownAnimationStateCommandShow() {
        assertEquals(mShutdownAnimationStateCommandShow.cmd, CMD);
        assertEquals(mShutdownAnimationStateCommandShow.subCmd, SUB_CMD);

        byte[] expectedData = {13, 0, 1};
        assertArrayEquals(mShutdownAnimationStateCommandShow.data, expectedData);
    }

    @Test
    public void ShutdownAnimationStateCommandHide() {
        assertEquals(mShutdownAnimationStateCommandHide.cmd, CMD);
        assertEquals(mShutdownAnimationStateCommandHide.subCmd, SUB_CMD);

        byte[] expectedData = {13, 0, 0};
        assertArrayEquals(mShutdownAnimationStateCommandHide.data, expectedData);
    }
}
