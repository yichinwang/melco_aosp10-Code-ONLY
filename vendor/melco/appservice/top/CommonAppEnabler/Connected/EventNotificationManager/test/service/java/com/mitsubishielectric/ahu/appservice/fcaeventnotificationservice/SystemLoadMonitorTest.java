/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.SystemLoadMonitor;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.lang.InterruptedException;
import java.nio.file.Path;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MLog.class, SystemLoadMonitor.class, Thread.class})
@SuppressStaticInitializationFor("com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog")
public class SystemLoadMonitorTest {

    private final String PATH_TO_PROC_STAT_FOLDER = "EventNotificationManager/test/service/java" +
            "/com/mitsubishielectric/ahu/appservice/fcaeventnotificationservice/ProcStatData/";

    private final File PROC_STAT_DATA_FIRST_SNAPSHOT =
            new File(PATH_TO_PROC_STAT_FOLDER + "proc_stat1.txt");
    private final File PROC_STAT_DATA_SECOND_SNAPSHOT =
            new File(PATH_TO_PROC_STAT_FOLDER + "proc_stat2.txt");
    private final File PROC_STAT_DATA_SECOND_SNAPSHOT_CPU_HIGH =
            new File(PATH_TO_PROC_STAT_FOLDER + "proc_stat2_high_cpu_load.txt");
    private final File PROC_STAT_DATA_WITH_ZERO_VALUES =
            new File(PATH_TO_PROC_STAT_FOLDER + "proc_stat_all_values_are_zero.txt");
    private final File PROC_STAT_DATA_WITH_INVALID_CPU_ARRAY_LENGTH =
            new File(PATH_TO_PROC_STAT_FOLDER + "proc_stat_invalid_cpu_array_length.txt");

    private final int CURRENT_CPU_LOAD = 25;
    private final int INVALID_CPU_LOAD = -1;
    private final int HIGH_CPU_LOAD = 100;
    private final int INITIAL_MONITORING_PERIOD = 100;
    private final long MONITORING_PERIOD = 1000;

    @Mock private Path mPathMock;
    @Mock private ScheduledExecutorService mScheduledExecutorServiceMock;
    @Mock private BufferedReader mBufferedReaderMock;

    @Captor private ArgumentCaptor<Runnable> mRunnableCaptor;

    private SystemLoadMonitor mSystemLoadMonitorInstance;

    @Before
    public void setup() {
        mockStatic(MLog.class);
        mockStatic(Executors.class);
        mockStatic(Thread.class);

        when(Executors.newSingleThreadScheduledExecutor()).thenReturn(
                mScheduledExecutorServiceMock);

        mSystemLoadMonitorInstance = SystemLoadMonitor.getInstance();

        Whitebox.setInternalState(mSystemLoadMonitorInstance, "mProcStatPath", mPathMock);
        mSystemLoadMonitorInstance.cancelMonitoringSystemState();
    }

    @Test
    public void REF_28641_UT_001_getInstance() {
        assertNotNull(SystemLoadMonitor.getInstance());
    }

    @Test
    public void REF_28641_UT_002_startMonitoringSystemState() {
        when(mPathMock.toFile()).thenReturn(PROC_STAT_DATA_FIRST_SNAPSHOT,
                PROC_STAT_DATA_SECOND_SNAPSHOT);

        mSystemLoadMonitorInstance.startMonitoringSystemState();
        // for coverage of case when monitoring already active
        mSystemLoadMonitorInstance.startMonitoringSystemState();
        verifyStatic(MLog.class);
        MLog.d(FcaEventNotificationServiceLog.FUNC_ID,
                FcaEventNotificationServiceLog.LOG_ID_CURRENT_SYSTEM_LOAD, CURRENT_CPU_LOAD);

        // coverage the runNextIterationOfMonitoring
        verify(mScheduledExecutorServiceMock).scheduleAtFixedRate(mRunnableCaptor.capture(),
                eq(MONITORING_PERIOD), eq(MONITORING_PERIOD), eq(TimeUnit.MILLISECONDS));
        mRunnableCaptor.getValue().run();
    }

    @Test
    public void REF_28641_UT_003_isSystemLoadHigh_false() {
        when(mPathMock.toFile()).thenReturn(PROC_STAT_DATA_FIRST_SNAPSHOT,
                PROC_STAT_DATA_SECOND_SNAPSHOT);

        mSystemLoadMonitorInstance.startMonitoringSystemState();
        assertFalse(mSystemLoadMonitorInstance.isSystemLoadHigh());
        verifyStatic(MLog.class);
        MLog.d(FcaEventNotificationServiceLog.FUNC_ID,
                FcaEventNotificationServiceLog.LOG_ID_CURRENT_SYSTEM_LOAD, CURRENT_CPU_LOAD);
    }

    @Test
    public void REF_28641_UT_004_startMonitoringSystemState_firstCpuTotalValueLessThenSecond() {
        when(mPathMock.toFile()).thenReturn(PROC_STAT_DATA_SECOND_SNAPSHOT,
                PROC_STAT_DATA_FIRST_SNAPSHOT);

        mSystemLoadMonitorInstance.startMonitoringSystemState();
        verifyStatic(MLog.class);
        MLog.d(FcaEventNotificationServiceLog.FUNC_ID,
                FcaEventNotificationServiceLog.LOG_ID_CURRENT_SYSTEM_LOAD, INVALID_CPU_LOAD);
    }

    @Test
    public void REF_28641_UT_005_isSystemLoadHigh_cpuLoadIsHigh() {
        when(mPathMock.toFile()).thenReturn(PROC_STAT_DATA_FIRST_SNAPSHOT,
                PROC_STAT_DATA_SECOND_SNAPSHOT_CPU_HIGH);

        mSystemLoadMonitorInstance.startMonitoringSystemState();
        assertTrue(mSystemLoadMonitorInstance.isSystemLoadHigh());
        verifyStatic(MLog.class);
        MLog.d(FcaEventNotificationServiceLog.FUNC_ID,
                FcaEventNotificationServiceLog.LOG_ID_CURRENT_SYSTEM_LOAD, HIGH_CPU_LOAD);
    }

    @Test
    public void REF_28641_UT_006_isSystemLoadHigh_invalidValuesInProcStat() {
        when(mPathMock.toFile()).thenReturn(PROC_STAT_DATA_WITH_ZERO_VALUES,
                PROC_STAT_DATA_WITH_ZERO_VALUES);

        assertFalse(mSystemLoadMonitorInstance.isSystemLoadHigh());
        verifyStatic(MLog.class);
        MLog.d(FcaEventNotificationServiceLog.FUNC_ID,
                FcaEventNotificationServiceLog.LOG_ID_CURRENT_SYSTEM_LOAD, INVALID_CPU_LOAD);
    }

    @Test
    public void REF_28641_UT_007_isSystemLoadHigh_invalidValueProcStatInCurrentValue() {
        when(mPathMock.toFile()).thenReturn(PROC_STAT_DATA_FIRST_SNAPSHOT,
                PROC_STAT_DATA_WITH_ZERO_VALUES);

        assertFalse(mSystemLoadMonitorInstance.isSystemLoadHigh());
        verifyStatic(MLog.class);
        MLog.d(FcaEventNotificationServiceLog.FUNC_ID,
                FcaEventNotificationServiceLog.LOG_ID_CURRENT_SYSTEM_LOAD, INVALID_CPU_LOAD);
    }

    @Test
    public void REF_28641_UT_008_startMonitoringSystemState_invalidCurrentCpuLoadArrayLength() {
        when(mPathMock.toFile()).thenReturn(PROC_STAT_DATA_FIRST_SNAPSHOT,
                PROC_STAT_DATA_WITH_INVALID_CPU_ARRAY_LENGTH);

        mSystemLoadMonitorInstance.startMonitoringSystemState();
        verifyStatic(MLog.class);
        MLog.w(FcaEventNotificationServiceLog.FUNC_ID,
                FcaEventNotificationServiceLog.LOG_ID_DETERMINE_CPU_LOAD_ERROR);
    }

    @Test
    public void REF_28641_UT_009_startMonitoringSystemState_bothCpuLoadArraysLength() {
        when(mPathMock.toFile()).thenReturn(PROC_STAT_DATA_WITH_INVALID_CPU_ARRAY_LENGTH,
                PROC_STAT_DATA_WITH_INVALID_CPU_ARRAY_LENGTH);

        mSystemLoadMonitorInstance.startMonitoringSystemState();
        verifyStatic(MLog.class);
        MLog.w(FcaEventNotificationServiceLog.FUNC_ID,
                FcaEventNotificationServiceLog.LOG_ID_DETERMINE_CPU_LOAD_ERROR);
    }

    @Test
    public void REF_28641_UT_010_startMonitoringSystemState_IOExceptionOccurred() throws Exception {
        whenNew(BufferedReader.class).withAnyArguments().thenReturn(mBufferedReaderMock);
        doThrow(IOException.class).when(mBufferedReaderMock).readLine();

        when(mPathMock.toFile()).thenReturn(PROC_STAT_DATA_WITH_INVALID_CPU_ARRAY_LENGTH,
                PROC_STAT_DATA_WITH_INVALID_CPU_ARRAY_LENGTH);

        mSystemLoadMonitorInstance.startMonitoringSystemState();

        verifyStatic(MLog.class, times(2));
        MLog.w(FcaEventNotificationServiceLog.FUNC_ID,
                FcaEventNotificationServiceLog.LOG_ID_IOEXCEPTION);
        verifyStatic(MLog.class);
        MLog.w(FcaEventNotificationServiceLog.FUNC_ID,
                FcaEventNotificationServiceLog.LOG_ID_DETERMINE_CPU_LOAD_ERROR);
    }

    @Test
    public void REF_28641_UT_011_startMonitoringSystemState_interruptedExceptionWhenSleep()
            throws Exception {
        PowerMockito.doThrow(new InterruptedException()).when(Thread.class);
        Thread.sleep(INITIAL_MONITORING_PERIOD);

        when(mPathMock.toFile()).thenReturn(PROC_STAT_DATA_WITH_INVALID_CPU_ARRAY_LENGTH,
                PROC_STAT_DATA_WITH_INVALID_CPU_ARRAY_LENGTH);

        mSystemLoadMonitorInstance.startMonitoringSystemState();

        verifyStatic(MLog.class);
        MLog.w(FcaEventNotificationServiceLog.FUNC_ID,
                    FcaEventNotificationServiceLog.LOG_ID_INTERRUPTED_EXCEPTION);
    }
}
