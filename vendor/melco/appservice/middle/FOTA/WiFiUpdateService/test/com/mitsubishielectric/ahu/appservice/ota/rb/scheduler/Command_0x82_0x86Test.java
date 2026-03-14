package com.mitsubishielectric.ahu.appservice.ota.rb.scheduler;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.Mockito.mock;

public class Command_0x82_0x86Test {
    private Command_0x82_0x86 mInstance;
    private CpuCommand mResp;

    @Test
    public void ConstructorWithEmptyArguments() {
        mResp = mock(CpuCommand.class);
        mInstance = new Command_0x82_0x86(mResp);
        assertFalse(mInstance.isSuitable);
        assertEquals(0, mInstance.mConfirmScheduleUpdate);
    }

    @Test
    public void ConstructorInitializeScheduleResult() {
        byte expectedResult = 0x0;
        mResp = mock(CpuCommand.class);
        mResp.cmd = 0x82; // for isSuitable
        mResp.subCmd = 0x86; // for isSuitable
        mResp.data = new byte[]{expectedResult}; // expected scheduleResult
        mInstance = new Command_0x82_0x86(mResp);
        assertTrue(mInstance.isSuitable);
        assertEquals(expectedResult, mInstance.mConfirmScheduleUpdate);
    }
}
