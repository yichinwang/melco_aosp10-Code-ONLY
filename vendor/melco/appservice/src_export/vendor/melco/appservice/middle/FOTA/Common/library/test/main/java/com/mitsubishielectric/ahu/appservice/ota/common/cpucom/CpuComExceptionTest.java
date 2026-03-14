/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.cpucom;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class CpuComExceptionTest {
    @Test
    public void CpuComExceptionStringArgumnet() {
        final String INPUT_STRING = "testException";

        CpuComException exc = new CpuComException(INPUT_STRING);
        String stringMsg = exc.getMessage();
        assertEquals(INPUT_STRING, stringMsg);
    }

    @Test
    public void CpuComExceptionTwoArgumnets() {
        final String INPUT_STRING = "testException";
        final int INPUT_ERROR_CODE = 10;

        CpuComException exc = new CpuComException(INPUT_STRING, INPUT_ERROR_CODE);
        assertEquals(INPUT_STRING, exc.getMessage());
        assertEquals(INPUT_ERROR_CODE, exc.getErrorCode());
    }
}