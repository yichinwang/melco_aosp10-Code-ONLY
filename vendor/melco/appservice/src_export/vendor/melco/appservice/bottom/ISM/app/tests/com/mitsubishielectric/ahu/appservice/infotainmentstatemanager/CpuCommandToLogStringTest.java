/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager;

import static org.junit.Assert.*;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import org.junit.Before;
import org.junit.Test;

public class CpuCommandToLogStringTest {
    private CpuCommandToLogString mCpuCommandToLogString;

    @Before
    public void setUp() {
        mCpuCommandToLogString = new CpuCommandToLogString();
    }

    @Test
    public void toLogString() {
        final String standardString = "[80:06] 14:{01,02,03,04,05,06,07,08,09,0a,0b,0c,0d,0f}";

        final CpuCommand givenCpuCommand =
                new CpuCommand(
                        0x80,
                        0x6,
                        new byte[] {
                            0x1, 0x2, 0x3, 0x4, 0x5, 0x6, 0x7, 0x8, 0x9, 0xA, 0xB, 0xC, 0xD, 0xF
                        });

        assertEquals(standardString, CpuCommandToLogString.toLogString(givenCpuCommand));
    }

    @Test
    public void toLogString_nullData() {
        final String standardString = "[80:06] 0:{NULL}";

        final CpuCommand givenCpuCommand = new CpuCommand(0x80, 0x6, null);

        assertEquals(standardString, CpuCommandToLogString.toLogString(givenCpuCommand));
    }

    @Test
    public void toLogString_nullArg() {
        final String standardString = "[CpuCommand NULL]";

        assertEquals(standardString, CpuCommandToLogString.toLogString(null));
    }
}
