package com.mitsubishielectric.ahu.appservice.ota.common.updater.vcpu;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Test;

import java.nio.ByteBuffer;

import static org.junit.Assert.*;
import static org.mockito.Mockito.mock;

public class Command_0x82_0x8DTest {
    private Command_0x82_0x8D mInstance;
    private CpuCommand mResp;

    @Test
    public void ConstructorWithEmptyArguments() {
        mResp = mock(CpuCommand.class);
        mInstance = new Command_0x82_0x8D(mResp);
        assertFalse(mInstance.isSuitable);
        assertEquals(0, mInstance.mSWDLResult);
        assertEquals(0, mInstance.mSWDLResultCode);
        assertNull(mInstance.mSWDLResultMsg);
    }

    @Test
    public void ConstructorInitializeSwdlResult() {
        byte expectedResult = -1;
        mResp = mock(CpuCommand.class);
        mResp.cmd = 0x82; // for isSuitable
        mResp.subCmd = 0x8D; // for isSuitable
        mResp.data = new byte[]{expectedResult}; // expected mSWDLResult
        mInstance = new Command_0x82_0x8D(mResp);
        assertTrue(mInstance.isSuitable);
        assertEquals(expectedResult, mInstance.mSWDLResult);
        assertEquals(0, mInstance.mSWDLResultCode);
        assertNull(mInstance.mSWDLResultMsg);
    }

    @Test
    public void ConstructorInitiallizeSwdlResultCode() {
        byte expectedResult = -1;
        int expectedResultCode = 123;
        byte[] resCode = ByteBuffer.allocate(4).putInt(expectedResultCode).array();
        mResp = mock(CpuCommand.class);
        mResp.cmd = 0x82; // for isSuitable
        mResp.subCmd = 0x8D; // for isSuitable
        mResp.data = new byte[]{expectedResult, resCode[0], resCode[1], resCode[2], resCode[3]}; // explicitly put inside
        mInstance = new Command_0x82_0x8D(mResp);
        assertTrue(mInstance.isSuitable);
        assertEquals(expectedResult, mInstance.mSWDLResult);

        assertEquals(expectedResultCode, mInstance.mSWDLResultCode);
        assertNull(mInstance.mSWDLResultMsg);
    }

    @Test
    public void ConstructorInitiallizeSwdlReultMsg() {
        byte expectedResult = -1;
        byte msgSize = 3;
        String msg = "msg";
        mResp = mock(CpuCommand.class);
        mResp.cmd = 0x82; // for isSuitable
        mResp.subCmd = 0x8D; // for isSuitable
        mResp.data = new byte[]{expectedResult, 0, 0, 0, 0, msgSize, 'm', 's', 'g'}; // expected mSWDLResult
        mInstance = new Command_0x82_0x8D(mResp);
        assertTrue(mInstance.isSuitable);
        assertEquals(expectedResult, mInstance.mSWDLResult);
        assertEquals(0, mInstance.mSWDLResultCode);
        assertEquals(msg, mInstance.mSWDLResultMsg);
    }

    @Test
    public void ConstructorInitiallizeSwdlReultMsgAsNull() {
        byte expectedResult = -1;
        byte msgSize = 0;
        mResp = mock(CpuCommand.class);
        mResp.cmd = 0x82; // for isSuitable
        mResp.subCmd = 0x8D; // for isSuitable
        mResp.data = new byte[]{expectedResult, 0, 0, 0, 0, msgSize, 'm', 's', 'g'}; // expected mSWDLResult
        mInstance = new Command_0x82_0x8D(mResp);
        assertTrue(mInstance.isSuitable);
        assertEquals(expectedResult, mInstance.mSWDLResult);
        assertEquals(0, mInstance.mSWDLResultCode);
        assertNull(mInstance.mSWDLResultMsg);
    }

    @Test
    public void getFullErrorMsgNoMsg() {
        byte expectedResult = 1; // no msg
        mResp = mock(CpuCommand.class);
        mResp.cmd = 0x82; // for isSuitable
        mResp.subCmd = 0x8D; // for isSuitable
        mResp.data = new byte[]{expectedResult}; // expected mSWDLResult
        mInstance = new Command_0x82_0x8D(mResp);
        assertEquals("", mInstance.getFullErrorMsg());
    }

    @Test
    public void getFullErrorMsgWithResultCode() {
        byte expectedResult = 0; // with result
        int expectedResultCode = 0xafaf;
        byte[] resCode = ByteBuffer.allocate(4).putInt(expectedResultCode).array();
        mResp = mock(CpuCommand.class);
        mResp.cmd = 0x82; // for isSuitable
        mResp.subCmd = 0x8D; // for isSuitable
        mResp.data = new byte[]{expectedResult, resCode[0], resCode[1], resCode[2], resCode[3]}; // explicitly put inside
        mInstance = new Command_0x82_0x8D(mResp);
        assertEquals("  0xafaf.", mInstance.getFullErrorMsg());
    }

    @Test
    public void getFullErrorMsgWithResultMsg() {
        byte expectedResult = 0; // with result
        byte msgSize = 3;
        mResp = mock(CpuCommand.class);
        mResp.cmd = 0x82; // for isSuitable
        mResp.subCmd = 0x8D; // for isSuitable
        mResp.data = new byte[]{expectedResult, 0, 0, 0, 0, msgSize, 'm', 's', 'g'}; // expected mSWDLResult
        mInstance = new Command_0x82_0x8D(mResp);
        assertEquals("  msg", mInstance.getFullErrorMsg());
    }

    @Test
    public void getFullErrorMsgWithResultCodeAndMsg() {
        byte expectedResult = 0; // with result
        byte msgSize = 3;
        int expectedResultCode = 0xafaf;
        byte[] resCode = ByteBuffer.allocate(4).putInt(expectedResultCode).array();
        mResp = mock(CpuCommand.class);
        mResp.cmd = 0x82; // for isSuitable
        mResp.subCmd = 0x8D; // for isSuitable
        mResp.data = new byte[]{expectedResult, resCode[0], resCode[1], resCode[2], resCode[3], msgSize, 'm', 's', 'g'}; // explicitly put inside
        mInstance = new Command_0x82_0x8D(mResp);
        assertEquals("  0xafaf.  msg", mInstance.getFullErrorMsg());
    }

    @Test
    public void toStringTest() {
        try {
            byte expectedResult = 0; // with result
            byte msgSize = 3;
            int expectedResultCode = 0xafaf;
            byte[] resCode = ByteBuffer.allocate(4).putInt(expectedResultCode).array();
            mResp = mock(CpuCommand.class);
            mResp.cmd = 0x82; // for isSuitable
            mResp.subCmd = 0x8D; // for isSuitable
            mResp.data = new byte[]{expectedResult, resCode[0], resCode[1], resCode[2], resCode[3], msgSize, 'm', 's', 'g'}; // explicitly put inside
            mInstance = new Command_0x82_0x8D(mResp);
            assertNotNull(mInstance.getFullErrorMsg());
        } catch (Exception e) {
            fail();
        }
    }
}
