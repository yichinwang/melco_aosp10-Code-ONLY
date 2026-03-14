/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.cpucom;

import com.mitsubishielectric.ahu.appservice.ota.common.updater.vcpu.CpuNotificationTask;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import static org.junit.Assert.assertEquals;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@PrepareForTest(CpuComHelper.class)
public class CpuComHelperTest {
    @Mock private CpuNotificationTask mockCpuNotificationTask;
    @Mock private CpuNotificationTask mockTaskOrigin;
    @Mock private CpuCommand mockCpuCommand;
    private CpuComHelper mCpuComHelper;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        mCpuComHelper = new CpuComHelper();
    }

    @Test
    public void createCpuCommand() {
        int command = 0;
        int subCommand = 1;

        CpuCommand cpuCommand = mCpuComHelper.createCpuCommand(command, subCommand);
        assertEquals(command, cpuCommand.cmd);
        assertEquals(subCommand, cpuCommand.subCmd);
    }

    @Test
    public void doWithRetry() throws Exception {
        String taskName = "test_task";
        int retryCount = 2;
        long retryDelay = 2L;
        int operationTimeoutSecs = 60;

        when(mockTaskOrigin.getResponseCommand()).thenReturn(mockCpuCommand);
        when(mockTaskOrigin.get(anyInt(), any(TimeUnit.class))).thenReturn(true);
        assertEquals(mockCpuCommand, mCpuComHelper.doWithRetry(mockTaskOrigin, taskName, retryCount, retryDelay));

        verify(mockTaskOrigin).getResponseCommand();
        verify(mockTaskOrigin).get(operationTimeoutSecs, TimeUnit.SECONDS);
    }

    @Test(expected = CpuComException.class)
    public void doWithRetryTrowsCpuComException() throws Exception {
        String taskName = "test_task";
        String expectedExceptionMessage = "Failed to execute command " + taskName;
        int retryCount = 2;
        long retryDelay = 2L;

        when(mockTaskOrigin.getResponseCommand()).thenReturn(mockCpuCommand);
        when(mockTaskOrigin.get(anyInt(), any(TimeUnit.class))).thenReturn(false);
        PowerMockito.whenNew(CpuNotificationTask.class).withArguments(mockTaskOrigin).thenReturn(mockCpuNotificationTask);

        mCpuComHelper.doWithRetry(mockTaskOrigin, taskName, retryCount, retryDelay);
    }

    @Test(expected = CpuComException.class)
    public void doWithRetryTrowsInterruptedException() throws Exception {
        String taskName = "test_task";
        int retryCount = 2;
        long retryDelay = 2L;

        when(mockTaskOrigin.getResponseCommand()).thenReturn(mockCpuCommand);
        when(mockTaskOrigin.get(anyInt(), any(TimeUnit.class))).thenThrow(InterruptedException.class);

        mCpuComHelper.doWithRetry(mockTaskOrigin, taskName, retryCount, retryDelay);
    }

    @Test(expected = CpuComException.class)
    public void doWithRetryTrowsTimeoutException() throws Exception {
        String taskName = "test_task";
        int retryCount = 2;
        long retryDelay = 2L;

        when(mockTaskOrigin.getResponseCommand()).thenReturn(mockCpuCommand);
        when(mockTaskOrigin.get(anyInt(), any(TimeUnit.class))).thenThrow(TimeoutException.class);

        mCpuComHelper.doWithRetry(mockTaskOrigin, taskName, retryCount, retryDelay);
    }
}

