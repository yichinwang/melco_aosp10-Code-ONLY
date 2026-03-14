/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.fcaprofileservice;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.InterruptedException;
import java.lang.reflect.Method;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.locks.Condition;

@RunWith(PowerMockRunner.class)
@PrepareForTest(value = {
        MLog.class, PersonalAccountAdapter.class},
        fullyQualifiedNames = {
        "com.mitsubishielectric.ahu.appservice.fcaprofileservice.ProfilePropertyChangeMonitor*"})
@SuppressStaticInitializationFor({
    "com.mitsubishielectric.ahu.appservice.fcaprofileservice.PersonalAccountAdapter",
    "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class ProfilePropertyChangeMonitorTest {

    private final String CURRENT_MONITOR_TASK_FUTURE_FIELD = "mCurrentMonitorTaskFuture";
    private final String EMPTY_STRING = "";
    private final String INITIAL_MODULE_COUNT_FIELD = "mInitialModuleCount";
    private final String IS_MONITOR_CANCELLED_FIELD = "mIsMonitorCancelled";
    private final String MODULE_COUNT_DOWN_LATCH_FIELD = "mModuleCountDownLatch";
    private final String MONITORING_STARTED_CV_FIELD = "mMonitoringStartedCv";
    private final String RESULT_OF_MONITORING_FIELD = "mResultOfMonitoring";
    private final String PROCESS_MONITOR_ASYNC_METHOD = "processMonitorAsync";

    private final int ANY_NON_PAS_PROPERTY_UPDATED_SUCCESSFULLY = 0;
    private final int PAS_PROPERTY_UPDATED_SUCCESSFULLY = 2;

    private ProfilePropertyChangeMonitor mProfilePropertyChangeMonitorInstance;

    @Mock private Condition mConditionMock;
    @Mock private CountDownLatch mCountDownLatchMock;
    @Mock private ExecutionException mExecutionExceptionMock;
    @Mock private ExecutorService mThreadPoolMock;
    @Mock private Future mFutureMock;
    @Mock private InterruptedException mInterruptedExceptionMock;
    @Mock private PersonalAccountAdapter mPersonalAccountAdapterMock;
    @Mock private TimeoutException mTimeoutExceptionMock;

    @Before
    public void setup() throws Exception {
        mockStatic(Executors.class);
        mockStatic(MLog.class);
        mockStatic(PersonalAccountAdapter.class);

        when(Executors.newSingleThreadExecutor()).thenReturn(mThreadPoolMock);
        when(PersonalAccountAdapter.getInstance()).thenReturn(mPersonalAccountAdapterMock);

        mProfilePropertyChangeMonitorInstance = ProfilePropertyChangeMonitor.getInstance();

        setupInternalState();
    }

    @After
    public void resetMocks() throws Exception {
        AtomicBoolean resetValue = new AtomicBoolean(false);
        Whitebox.setInternalState(mProfilePropertyChangeMonitorInstance,
                RESULT_OF_MONITORING_FIELD, resetValue);
    }

    private void setupProcessMonitorAsyncStates(boolean downLatchCount, boolean monitorCancelled,
            boolean resultOfMonitoring) throws Exception {
        AtomicBoolean mIsMonitorCancelled = new AtomicBoolean(monitorCancelled);
        Whitebox.setInternalState(mProfilePropertyChangeMonitorInstance,
                IS_MONITOR_CANCELLED_FIELD, mIsMonitorCancelled);

        AtomicBoolean mResultOfMonitoring = new AtomicBoolean(resultOfMonitoring);
        Whitebox.setInternalState(mProfilePropertyChangeMonitorInstance,
                RESULT_OF_MONITORING_FIELD, mResultOfMonitoring);

        when(mCountDownLatchMock.await(any(long.class), any())).thenReturn(downLatchCount);
    }

    private void setupThreadPool() throws Exception {
        /* This trick is needed to pass the mocked environment to the lambda's context.
         * Mocked environment cannot be passed if lambda is invoked in a background thread
         * (that is created as a result of real code execution of ExecutorService.
         */
        // for submit() method
        doAnswer(new Answer<Void>() {
            @Override
            public Void answer(InvocationOnMock invocation) throws Exception {
                Runnable executeRunnable = invocation.getArgument(0, Runnable.class);
                executeRunnable.run();
                return null;
            }
        }).when(mThreadPoolMock).submit(any(Runnable.class), any());
    }

    private void setupInternalState() {
        Whitebox.setInternalState(mProfilePropertyChangeMonitorInstance,
                MODULE_COUNT_DOWN_LATCH_FIELD, mCountDownLatchMock);
        Whitebox.setInternalState(mProfilePropertyChangeMonitorInstance,
                CURRENT_MONITOR_TASK_FUTURE_FIELD, mFutureMock);
        Whitebox.setInternalState(mProfilePropertyChangeMonitorInstance,
                MONITORING_STARTED_CV_FIELD, mConditionMock);
    }

    private void verifyCancelActiveMonitor() {
        AtomicBoolean expectedResultOfMonitoringStatus = Whitebox.getInternalState(
                mProfilePropertyChangeMonitorInstance, RESULT_OF_MONITORING_FIELD);
        AtomicBoolean expectedMonitorCancelled = Whitebox.getInternalState(
                mProfilePropertyChangeMonitorInstance, IS_MONITOR_CANCELLED_FIELD);

        assertFalse(expectedResultOfMonitoringStatus.get());
        assertFalse(expectedMonitorCancelled.get());
    }

    @Test
    public void REF_29589_UT_001_isMonitoringActive_true() {
        int moduleCount = 1;
        mProfilePropertyChangeMonitorInstance.start(moduleCount);

        assertTrue(mProfilePropertyChangeMonitorInstance.isMonitoringActive());
    }

    @Test
    public void REF_29589_UT_002_isMonitoringActive_false() {
        int moduleCount = 0;
        mProfilePropertyChangeMonitorInstance.start(moduleCount);

        assertFalse(mProfilePropertyChangeMonitorInstance.isMonitoringActive());
    }

    @Test
    public void REF_29589_UT_003_isMonitoringActive_invalid() {
        int moduleCount = -1;
        mProfilePropertyChangeMonitorInstance.start(moduleCount);

        assertFalse(mProfilePropertyChangeMonitorInstance.isMonitoringActive());
    }

    @Test
    public void REF_29589_UT_004_start_moduleCountGreaterThanZero() throws Exception {
        whenNew(CountDownLatch.class).withAnyArguments().thenReturn(mCountDownLatchMock);
        when(mCountDownLatchMock.await(any(long.class), any())).thenReturn(true);
        setupThreadPool();

        int moduleCount = 1;
        mProfilePropertyChangeMonitorInstance.start(moduleCount);

        verify(mThreadPoolMock).submit(any(Runnable.class), any());
    }

    @Test
    public void REF_29589_UT_005_start_moduleCountEqualsZero() throws Exception {
        whenNew(CountDownLatch.class).withAnyArguments().thenReturn(mCountDownLatchMock);
        when(mCountDownLatchMock.await(any(long.class), any())).thenReturn(true);
        setupThreadPool();

        int moduleCount = 0;
        mProfilePropertyChangeMonitorInstance.start(moduleCount);

        verify(mThreadPoolMock, never()).submit(any(Runnable.class), any());
    }

    @Test
    public void REF_29589_UT_006_receiveProfileChange_pasPropertyUpdatedSuccessfully()
            throws Exception {
        mProfilePropertyChangeMonitorInstance.receiveProfileChange(
                PAS_PROPERTY_UPDATED_SUCCESSFULLY);
        AtomicBoolean expectedResultOfMonitoringStatus = Whitebox.getInternalState(
                mProfilePropertyChangeMonitorInstance, RESULT_OF_MONITORING_FIELD);

        assertTrue(expectedResultOfMonitoringStatus.get());
    }

    @Test
    public void REF_29589_UT_007_receiveProfileChange_pasPropertyUpdatedUnsuccessfully()
            throws Exception {
        mProfilePropertyChangeMonitorInstance.receiveProfileChange(
                ANY_NON_PAS_PROPERTY_UPDATED_SUCCESSFULLY);
        AtomicBoolean expectedResultOfMonitoringStatus = Whitebox.getInternalState(
                mProfilePropertyChangeMonitorInstance, RESULT_OF_MONITORING_FIELD);

        assertFalse(expectedResultOfMonitoringStatus.get());
    }

    @Test
    public void REF_29589_UT_008_receiveProfileChange_twice()
            throws Exception {
        AtomicBoolean expectedResultOfMonitoringStatus;

        int moduleCount = 2;
        mProfilePropertyChangeMonitorInstance.start(moduleCount);

        mProfilePropertyChangeMonitorInstance.receiveProfileChange(
                PAS_PROPERTY_UPDATED_SUCCESSFULLY);
        expectedResultOfMonitoringStatus = Whitebox.getInternalState(
                mProfilePropertyChangeMonitorInstance, RESULT_OF_MONITORING_FIELD);

        assertTrue(expectedResultOfMonitoringStatus.get());

        mProfilePropertyChangeMonitorInstance.receiveProfileChange(
                ANY_NON_PAS_PROPERTY_UPDATED_SUCCESSFULLY);
        expectedResultOfMonitoringStatus = Whitebox.getInternalState(
                mProfilePropertyChangeMonitorInstance, RESULT_OF_MONITORING_FIELD);

        assertTrue(expectedResultOfMonitoringStatus.get());
    }

    @Test
    public void REF_29589_UT_009_waitForStartAndGetModuleCount() throws Exception {
        Whitebox.setInternalState(mProfilePropertyChangeMonitorInstance,
                MONITORING_STARTED_CV_FIELD, mConditionMock);
        when(mConditionMock.await(any(long.class), any())).thenReturn(true);

        int moduleCount = 1;
        mProfilePropertyChangeMonitorInstance.start(moduleCount);

        assertEquals(moduleCount,
                mProfilePropertyChangeMonitorInstance.waitForStartAndGetModuleCount());
    }

    @Test
    public void REF_29589_UT_010_waitForStartAndGetModuleCount_invalid() throws Exception {
        Whitebox.setInternalState(mProfilePropertyChangeMonitorInstance,
                MONITORING_STARTED_CV_FIELD, mConditionMock);
        when(mConditionMock.await(any(long.class), any())).thenReturn(false);

        int moduleCount = 1;
        int expectedModuleCount = -1;
        mProfilePropertyChangeMonitorInstance.start(moduleCount);

        assertEquals(expectedModuleCount,
                mProfilePropertyChangeMonitorInstance.waitForStartAndGetModuleCount());
    }

    @Test
    public void REF_29589_UT_011_waitForStartAndGetModuleCount_throwInterruptedException()
            throws Exception {
        Whitebox.setInternalState(mProfilePropertyChangeMonitorInstance,
                MONITORING_STARTED_CV_FIELD, mConditionMock);
        doThrow(InterruptedException.class).when(mConditionMock).await(any(long.class), any());

        int moduleCount = 1;
        int expectedModuleCount = -1;
        mProfilePropertyChangeMonitorInstance.start(moduleCount);

        assertEquals(expectedModuleCount,
                mProfilePropertyChangeMonitorInstance.waitForStartAndGetModuleCount());
    }

    @Test
    public void REF_29589_UT_012_receiveProfileChangeError() throws Exception {
        whenNew(CountDownLatch.class).withAnyArguments().thenReturn(mCountDownLatchMock);
        setupThreadPool();

        int moduleCount = 1;
        int expectedModuleCount = -1;
        mProfilePropertyChangeMonitorInstance.start(moduleCount);

        mProfilePropertyChangeMonitorInstance.receiveProfileChangeError();

        assertEquals(expectedModuleCount, (int)Whitebox.getInternalState(
                mProfilePropertyChangeMonitorInstance, INITIAL_MODULE_COUNT_FIELD));
    }

    @Test
    public void REF_29589_UT_013_cancelActiveMonitor_counterGreaterThanZero()
            throws Exception {
        long count = 1;
        when(mCountDownLatchMock.getCount()).thenReturn(count);

        // for testing cancelActiveMonitor(), used is receiveProfileChangeError() method
        mProfilePropertyChangeMonitorInstance.receiveProfileChangeError();

        verifyCancelActiveMonitor();
    }

    @Test
    public void REF_29589_UT_014_cancelActiveMonitor_counterLessThanZero() throws Exception {
        long count = 0;
        when(mCountDownLatchMock.getCount()).thenReturn(count);

        // for testing cancelActiveMonitor(), used is receiveProfileChangeError() method
        mProfilePropertyChangeMonitorInstance.receiveProfileChangeError();

        verifyCancelActiveMonitor();
    }

    @Test
    public void REF_29589_UT_015_cancelActiveMonitor_throwInterruptedException_logMsgNull()
            throws Exception {
        long count = 1;
        when(mCountDownLatchMock.getCount()).thenReturn(count);
        when(mFutureMock.get(any(long.class), any())).thenThrow(mInterruptedExceptionMock);
        when(mInterruptedExceptionMock.getMessage()).thenReturn(null);

        // for testing cancelActiveMonitor(), used is receiveProfileChangeError() method
        mProfilePropertyChangeMonitorInstance.receiveProfileChangeError();

        verifyCancelActiveMonitor();
    }

    @Test
    public void REF_29589_UT_016_cancelActiveMonitor_throwInterruptedException()
            throws Exception {
        long count = 1;
        when(mCountDownLatchMock.getCount()).thenReturn(count);
        when(mFutureMock.get(any(long.class), any())).thenThrow(mInterruptedExceptionMock);
        when(mInterruptedExceptionMock.getMessage()).thenReturn(EMPTY_STRING);

        // for testing cancelActiveMonitor(), used is receiveProfileChangeError() method
        mProfilePropertyChangeMonitorInstance.receiveProfileChangeError();

        verifyCancelActiveMonitor();
    }

    @Test
    public void REF_29589_UT_017_cancelActiveMonitor_throwExecutionException_logMsgNull()
            throws Exception {
        long count = 1;
        when(mCountDownLatchMock.getCount()).thenReturn(count);
        when(mFutureMock.get(any(long.class), any())).thenThrow(mExecutionExceptionMock);
        when(mExecutionExceptionMock.getMessage()).thenReturn(null);

        // for testing cancelActiveMonitor(), used is receiveProfileChangeError() method
        mProfilePropertyChangeMonitorInstance.receiveProfileChangeError();

        verifyCancelActiveMonitor();
    }

    @Test
    public void REF_29589_UT_018_cancelActiveMonitor_throwExecutionException()
            throws Exception {
        long count = 1;
        when(mCountDownLatchMock.getCount()).thenReturn(count);
        when(mFutureMock.get(any(long.class), any())).thenThrow(mExecutionExceptionMock);
        when(mExecutionExceptionMock.getMessage()).thenReturn(EMPTY_STRING);

        // for testing cancelActiveMonitor(), used is receiveProfileChangeError() method
        mProfilePropertyChangeMonitorInstance.receiveProfileChangeError();

        verifyCancelActiveMonitor();
    }

    @Test
    public void REF_29589_UT_019_cancelActiveMonitor_throwTimeoutException_logMsgNull()
            throws Exception {
        long count = 1;
        when(mCountDownLatchMock.getCount()).thenReturn(count);
        when(mFutureMock.get(any(long.class), any())).thenThrow(mTimeoutExceptionMock);
        when(mTimeoutExceptionMock.getMessage()).thenReturn(null);

        // for testing cancelActiveMonitor(), used is receiveProfileChangeError() method
        mProfilePropertyChangeMonitorInstance.receiveProfileChangeError();

        verifyCancelActiveMonitor();
    }

    @Test
    public void REF_29589_UT_020_cancelActiveMonitor_throwTimeoutException() throws Exception {
        long count = 1;
        when(mCountDownLatchMock.getCount()).thenReturn(count);
        when(mFutureMock.get(any(long.class), any())).thenThrow(mTimeoutExceptionMock);
        when(mTimeoutExceptionMock.getMessage()).thenReturn(EMPTY_STRING);

        // for testing cancelActiveMonitor(), used is receiveProfileChangeError() method
        mProfilePropertyChangeMonitorInstance.receiveProfileChangeError();

        verifyCancelActiveMonitor();
    }

    @Test
    public void REF_29589_UT_021_processMonitorAsync() throws Exception {
        Method method = Whitebox.getMethod(ProfilePropertyChangeMonitor.class,
                PROCESS_MONITOR_ASYNC_METHOD);
        setupProcessMonitorAsyncStates(true, false, true);

        method.invoke(mProfilePropertyChangeMonitorInstance);

        verify(mPersonalAccountAdapterMock).notifyProfileDataChange();
    }

    @Test
    public void REF_29589_UT_022_processMonitorAsync_profileDataChangeRejected()
            throws Exception {
        Method method = Whitebox.getMethod(ProfilePropertyChangeMonitor.class,
                PROCESS_MONITOR_ASYNC_METHOD);

        setupProcessMonitorAsyncStates(false, false, false);
        method.invoke(mProfilePropertyChangeMonitorInstance);
        setupProcessMonitorAsyncStates(true, false, false);
        method.invoke(mProfilePropertyChangeMonitorInstance);
        setupProcessMonitorAsyncStates(true, true, false);
        method.invoke(mProfilePropertyChangeMonitorInstance);
        setupProcessMonitorAsyncStates(false, true, false);
        method.invoke(mProfilePropertyChangeMonitorInstance);
        setupProcessMonitorAsyncStates(false, true, true);
        method.invoke(mProfilePropertyChangeMonitorInstance);
        setupProcessMonitorAsyncStates(false, false, true);
        method.invoke(mProfilePropertyChangeMonitorInstance);
        setupProcessMonitorAsyncStates(true, true, true);
        method.invoke(mProfilePropertyChangeMonitorInstance);

        verify(mPersonalAccountAdapterMock, never()).notifyProfileDataChange();
    }

    @Test
    public void REF_29589_UT_023_processMonitorAsync_throwInterruptedException()
            throws Exception {
        Method method = Whitebox.getMethod(ProfilePropertyChangeMonitor.class,
                PROCESS_MONITOR_ASYNC_METHOD);
        when(mCountDownLatchMock.await(any(long.class), any())).thenThrow(
                mInterruptedExceptionMock);

        method.invoke(mProfilePropertyChangeMonitorInstance);

        verify(mPersonalAccountAdapterMock, never()).notifyProfileDataChange();
    }
}
