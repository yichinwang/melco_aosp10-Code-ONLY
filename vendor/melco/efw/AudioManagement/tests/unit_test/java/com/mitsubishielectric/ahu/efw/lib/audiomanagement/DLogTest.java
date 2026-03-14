/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.audiomanagement;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyBoolean;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Matchers.anyLong;
import static org.mockito.Matchers.anyString;
import static org.mockito.Matchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.doReturn;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.spy;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import com.mitsubishielectric.ahu.efw.audiomanagement.AudioModeService;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.DLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FixedLogdogCyclic;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogConstants;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.ArrayList;
import java.util.EmptyStackException;

@RunWith(PowerMockRunner.class)
@PrepareForTest({DLog.class, FixedLogdogCyclic.class})

public class DLogTest {
    private static final int EXCEPTION_LOG_LENGTH = 100;
    private final int TEST_DLOG_ID = 1;
    private final int FUNC_ID_AUD_MODE_MGR = 1065;
    private final int AMM_STARTED = 2;
    @Mock
    FixedLogdogCyclic mMockCyclic;
    @Mock
    LogdogCyclicData mMockData;
    private DLog mDLog;

    @Before
    public void init() throws Exception {
        mockStatic(FixedLogdogCyclic.class);
        when(FixedLogdogCyclic.getInstance(FUNC_ID_AUD_MODE_MGR)).thenReturn(mMockCyclic);
        whenNew(LogdogCyclicData.class).withAnyArguments().thenReturn(mMockData);
        mDLog = DLog.getInstanceForAudModeMgr();
    }

    @Test
    public void test_2547_getInstanceForSigProcMgr() {
        DLog DLog = com.mitsubishielectric.ahu.efw.lib.audiomanagement.DLog.getInstanceForSigProcSrv();
        assertNotNull(DLog);
        assertEquals(DLog, DLog.getInstanceForSigProcSrv());
    }

    @Test
    public void MRL_5645_UT_01_logdogMsg() {
        mDLog.d(TEST_DLOG_ID, (Object) null);
        verify(mMockCyclic).write(any(LogdogCyclicData.class), eq(LogdogConstants.LOG_LEVEL_DEBUG));
        verify(mMockData).put(anyInt(), anyString());
        verify(mMockData, never()).put(anyInt());
        verify(mMockData, never()).put(anyLong());
        verify(mMockData, never()).put(anyBoolean());
    }

    @Test
    public void MRL_5645_UT_02_logdogMsg() {
        mDLog.d(TEST_DLOG_ID, null);
        verify(mMockCyclic).write(any(LogdogCyclicData.class), eq(LogdogConstants.LOG_LEVEL_DEBUG));
        verify(mMockData, never()).put(anyInt(), anyString());
        verify(mMockData, never()).put(anyInt());
        verify(mMockData, never()).put(anyLong());
        verify(mMockData, never()).put(anyBoolean());
    }

    @Test
    public void MRL_5645_UT_03_logdogMsg() {
        mDLog.d(TEST_DLOG_ID, AMM_STARTED);

        verify(mMockCyclic).write(any(LogdogCyclicData.class), eq(LogdogConstants.LOG_LEVEL_DEBUG));
        verify(mMockData, never()).put(anyInt(), anyString());
        verify(mMockData, times(1)).put(anyInt());
        verify(mMockData, never()).put(anyLong());
        verify(mMockData, never()).put(anyBoolean());
    }

    @Test
    public void MRL_5645_UT_04_logdogMsg() {
        mDLog.d(TEST_DLOG_ID, new ArrayList<>());

        verify(mMockCyclic).write(any(LogdogCyclicData.class), eq(LogdogConstants.LOG_LEVEL_DEBUG));
        verify(mMockData, never()).put(anyInt(), anyString());
        verify(mMockData, never()).put(anyInt());
        verify(mMockData, never()).put(anyLong());
        verify(mMockData, never()).put(anyBoolean());
    }

    /**
     * getErrorLineFromExceptionTest
     */
    @Test
    public void MRL_5646_UT_01_getErrorLineFromExceptionTest_NullException() {
        RuntimeException e = null;
        assertEquals(String.format("%-" + EXCEPTION_LOG_LENGTH + "s",
                "Error. Exception is null"), DLog.getErrorLineFromException(e));
    }

    @Test
    public void MRL_5646_UT_02_getErrorLineFromExceptionTest() {
        Exception e = new RuntimeException();
        assertTrue(DLog.getErrorLineFromException(e).contains("DLogTest.java:"));
    }

    @Test
    public void MRL_5646_UT_03_getErrorLineFromExceptionTest_EmptyStackTrace() {
        try {
            throw new IllegalArgumentException();
        } catch (RuntimeException e) {
            e.setStackTrace(new StackTraceElement[]{});
            assertEquals(String.format("%-" + EXCEPTION_LOG_LENGTH + "s",
                    "Error. StackTrace is null or empty"), DLog.getErrorLineFromException(e));
        }
    }

    @Test
    public void MRL_5646_UT_04_getErrorLineFromExceptionTest_NullStackTrace() {
        Exception e = spy(new IllegalArgumentException());
        doReturn(null).when(e).getStackTrace();
        assertEquals(String.format("%-" + EXCEPTION_LOG_LENGTH + "s",
                "Error. StackTrace is null or empty"), DLog.getErrorLineFromException(e));
    }

    /**
     * getErrorClassFromExceptionTest
     */
    @Test
    public void MRL_5647_UT_01_getErrorClassFromExceptionTest_NullException() {
        RuntimeException e = null;
        assertEquals(String.format("%-" + EXCEPTION_LOG_LENGTH + "s",
                "Error. Exception is null"), DLog.getErrorClassFromException(e));
    }

    @Test
    public void MRL_5647_UT_02_getErrorClassFromExceptionTest() {
        Exception e = new ArrayStoreException();
        assertEquals(String.format("%-" + EXCEPTION_LOG_LENGTH + "s",
                "DLogTest.MRL_5647_UT_02_getErrorClassFromExceptionTest"),
                DLog.getErrorClassFromException(e));
    }

    @Test
    public void MRL_5647_UT_03_getErrorClassFromExceptionTest_EmptyStackTrace() {
        Exception e = new EmptyStackException();
        e.setStackTrace(new StackTraceElement[]{});
        assertEquals(String.format("%-" + EXCEPTION_LOG_LENGTH + "s",
                "Error. StackTrace is null or empty"), DLog.getErrorClassFromException(e));
    }

    @Test
    public void MRL_5647_UT_04_getErrorClassFromExceptionTest_NullStackTrace() {
        Exception e = spy(new EmptyStackException());
        doReturn(null).when(e).getStackTrace();
        assertEquals(String.format("%-" + EXCEPTION_LOG_LENGTH + "s",
                "Error. StackTrace is null or empty"), DLog.getErrorClassFromException(e));
    }

    @Test
    public void MRL_5647_UT_05_getErrorClassFromExceptionTest_BranchCover() {
        Exception e = spy(new EmptyStackException());
        StackTraceElement[] testStackTrace = new StackTraceElement[]{new StackTraceElement(
                "This is Test", "", "", 0)};
        doReturn(testStackTrace).when(e).getStackTrace();
        assertEquals(String.format("%-" + EXCEPTION_LOG_LENGTH + "s",
                "This is Test.(:0)"), DLog.getErrorClassFromException(e));
    }

    /**
     * getErrorPackageFromExceptionTest
     */
    @Test
    public void MRL_5648_UT_01_getErrorPackageFromExceptionTest_NullException() {
        RuntimeException e = null;
        assertEquals(String.format("%-" + EXCEPTION_LOG_LENGTH + "s",
                "Error. Exception is null"), DLog.getErrorPackageFromException(e));
    }

    @Test
    public void MRL_5648_UT_02_getErrorPackageFromExceptionTest() {
        Exception e = new IllegalMonitorStateException();
        assertEquals(String.format("%-" + EXCEPTION_LOG_LENGTH + "s",
                "com.mitsubishielectric.ahu.efw.lib.audiomanagement"),
                DLog.getErrorPackageFromException(e));
    }

    @Test
    public void MRL_5648_UT_03_getErrorPackageFromExceptionTest_EmptyStackTrace() {
        Exception e = new UnsupportedOperationException();
        e.setStackTrace(new StackTraceElement[]{});
        assertEquals(String.format("%-" + EXCEPTION_LOG_LENGTH + "s",
                "Error. StackTrace is null or empty"), DLog.getErrorPackageFromException(e));
    }

    @Test
    public void MRL_5648_UT_04_getErrorPackageFromExceptionTest_NullStackTrace() {
        Exception e = spy(new UnsupportedOperationException());
        doReturn(null).when(e).getStackTrace();
        assertEquals(String.format("%-" + EXCEPTION_LOG_LENGTH + "s",
                "Error. StackTrace is null or empty"), DLog.getErrorPackageFromException(e));
    }

    @Test
    public void MRL_5647_UT_05_getErrorPackageFromExceptionTest_BranchCover() {
        Exception e = spy(new EmptyStackException());
        StackTraceElement[] testStackTrace = new StackTraceElement[]{new StackTraceElement(
                "This is Test", "", "", 0)};
        doReturn(testStackTrace).when(e).getStackTrace();
        assertEquals(String.format("%-" + EXCEPTION_LOG_LENGTH + "s",
                "This is Test.(:0)"), DLog.getErrorPackageFromException(e));
    }

    /**
     * getErrorPackageFromExceptionTest
     */
    @Test
    public void MRL_5649_UT_01_getErrorTypeFromExceptionTest_NullException() {
        RuntimeException e = null;
        assertEquals(String.format("%-" + EXCEPTION_LOG_LENGTH + "s",
                "Error. Exception is null"), DLog.getErrorTypeFromException(e));
    }

    @Test
    public void MRL_5649_UT_02_getErrorTypeFromExceptionTest() {
        Exception e = new IllegalMonitorStateException("Test msg");
        assertEquals(DLog.getErrorTypeFromException(e),
                String.format("%-" + EXCEPTION_LOG_LENGTH + "s",
                        "java.lang.IllegalMonitorStateException: Test msg"));
    }

    @Test
    public void MRL_5650_UT_01_logdogMsg_put_nothing() {
        Exception e = new Exception("Test");
        mDLog.w(TEST_DLOG_ID, e);
        verify(mMockCyclic).write(any(LogdogCyclicData.class), eq(LogdogConstants.LOG_LEVEL_WARN));
    }

    @Test
    public void MRL_5650_UT_03_logdogMsg_put_long() throws Exception {
        long l = 10;
        mDLog.d(TEST_DLOG_ID, l);
        verify(mMockCyclic).write(any(LogdogCyclicData.class), eq(LogdogConstants.LOG_LEVEL_DEBUG));
        verify(mMockData).put(anyLong());
        verify(mMockData).put(l);

    }

    @Test
    public void MRL_5650_UT_02_exceptionSizeMsg() {
        Exception e = new IllegalMonitorStateException("Test msg");
        assertEquals(EXCEPTION_LOG_LENGTH, DLog.getErrorTypeFromException(e).length());
        assertEquals(EXCEPTION_LOG_LENGTH, DLog.getErrorLineFromException(e).length());
        assertEquals(EXCEPTION_LOG_LENGTH, DLog.getErrorClassFromException(e).length());
        assertEquals(EXCEPTION_LOG_LENGTH, DLog.getErrorPackageFromException(e).length());
    }
}
