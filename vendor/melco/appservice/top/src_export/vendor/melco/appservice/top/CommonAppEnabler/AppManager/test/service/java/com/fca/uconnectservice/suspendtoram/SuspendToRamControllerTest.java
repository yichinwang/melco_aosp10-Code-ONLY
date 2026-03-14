/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.suspendtoram;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.content.Context;
import android.os.AsyncTask;

import com.fca.uconnectservice.AppManagerService;
import com.fca.uconnectservice.connections.ism.InfortaimentStateManager;
import com.fca.uconnectservice.rtn.RtnExecutor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

@PrepareForTest({MLog.class, SuspendToRamController.class, RtnExecutor.class,
        AppManagerService.class, InfortaimentStateManager.class, StrSystemStateListener.class,
        StrAppRestoreResumeTask.class})
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
@RunWith(PowerMockRunner.class)
public class SuspendToRamControllerTest {

    @Mock private StrSystemStateListener mStrSystemStateListener;
    @Mock private RtnExecutor mRtnExecutorMock;
    @Mock private Context mContextMock;
    @Mock private InfortaimentStateManager mInfortaimentStateManagerMock;
    @Mock private StrAppRestoreResumeTask mStrAppRestoreResumeTaskMock;

    private SuspendToRamController mSuspendToRamController;

    @Before
    public void setup() throws Exception {
        mockStatic(MLog.class);

        whenNew(StrSystemStateListener.class).withNoArguments().thenReturn(mStrSystemStateListener);

        mSuspendToRamController = SuspendToRamController.getInstance();
    }

    @After
    public void resetInternalState() {
        Whitebox.setInternalState(mSuspendToRamController, "mCurrentSystemState",
                new AtomicReference<>(ESystemState.UNKNOWN));
        Whitebox.setInternalState(mSuspendToRamController, "mPreviousSystemState",
                new AtomicReference<>(ESystemState.UNKNOWN));
        Whitebox.setInternalState(mSuspendToRamController, "mRestoreMustBeInterrupted",
                new AtomicBoolean());
        Whitebox.setInternalState(mSuspendToRamController, "mRestoreResumeScheduled",
                new AtomicBoolean());
        Whitebox.setInternalState(mSuspendToRamController, "mRestoreIsInProgress",
                new AtomicBoolean());
        Whitebox.setInternalState(mSuspendToRamController, "mIsSuspended",
                new AtomicBoolean());
    }

    @Test
    public void REF_19152_UT_001_isRestoreMustBeInterrupted_false() {
        assertFalse(mSuspendToRamController.isRestoreMustBeInterrupted());
    }

    @Test
    public void REF_19152_UT_002_isRestoreMustBeInterrupted_true() {
        updateSystemStateToSuspend();
        assertTrue(mSuspendToRamController.isRestoreMustBeInterrupted());
    }

    @Test
    public void REF_19152_UT_003_updateCurrentSystemState_enteredSuspend_prevUnknown() {
        updateSystemStateToSuspend();

        verifyUpdateCurrentSystemStateToSuspend();
    }

    @Test
    public void REF_19152_UT_004_updateCurrentSystemState_enteredSuspend_prevBench() {
        mSuspendToRamController.updateCurrentSystemState(ESystemState.BENCH);
        updateSystemStateToSuspend();

        verifyUpdateCurrentSystemStateToSuspendButNoActions();
    }

    @Test
    public void REF_19152_UT_005_updateCurrentSystemState_enteredSuspend_prevSleep() {
        mSuspendToRamController.updateCurrentSystemState(ESystemState.SLEEP);
        updateSystemStateToSuspend();

        verifyUpdateCurrentSystemStateToSuspendButNoActions();
    }

    @Test
    public void REF_19152_UT_006_updateCurrentSystemState_enteredSuspend_prevStandby() {
        updateSystemStateToSuspend();
        updateSystemStateToSuspend();

        verifyUpdateCurrentSystemStateToSuspend();
    }

    @Test
    public void REF_19152_UT_007_updateCurrentSystemState_exitedFromSuspend_toFull()
            throws Exception {
        setupSendShutDownRequestOn();
        updateSystemStateToSuspend();

        mSuspendToRamController.updateCurrentSystemState(ESystemState.FULL);

        verifySendSdtrOn();
    }

    @Test
    public void REF_19152_UT_008_updateCurrentSystemState_exitedFromSuspend_waitForRestoreInter()
            throws Exception {
        setupSendShutDownRequestOn();
        updateSystemStateToSuspend();

        mSuspendToRamController.setRestoreStarted();
        mSuspendToRamController.updateCurrentSystemState(ESystemState.IDLE);
        verifyNeverSendSdtrOn();
    }

    @Test
    public void REF_19152_UT_009_updateCurrentSystemState_exitedFromSuspend_runResumeTask()
            throws Exception {
        setupSendShutDownRequestOn();
        whenNew(StrAppRestoreResumeTask.class).withNoArguments().
                thenReturn(mStrAppRestoreResumeTaskMock);

        updateSystemStateToSuspend();

        mSuspendToRamController.setRestoreWasInterrupted();

        mSuspendToRamController.updateCurrentSystemState(ESystemState.IDLE);

        mSuspendToRamController.updateCurrentSystemState(ESystemState.STANDBY);

        verifyStartRestoreResume();
    }

    @Test
    public void REF_19152_UT_010_setRestoreWasInterrupted_stateOperational() throws Exception {
        whenNew(StrAppRestoreResumeTask.class).withNoArguments().
                thenReturn(mStrAppRestoreResumeTaskMock);

        mSuspendToRamController.updateCurrentSystemState(ESystemState.IDLE);

        mSuspendToRamController.setRestoreWasInterrupted();

        verifyStartRestoreResume();
    }

    @Test
    public void REF_19152_UT_011_setRestoreWasInterrupted_stateStandby() throws Exception {
        updateSystemStateToSuspend();

        mSuspendToRamController.setRestoreWasInterrupted();

        verifyNeverStartRestoreResume();
    }

    @Test
    public void REF_19152_UT_012_getSystemStateListener() throws Exception {
        assertNotNull(mSuspendToRamController.getSystemStateListener());
    }

    @Test
    public void REF_19152_UT_013_setRestoreWasInterrupted_stateUnknown() throws Exception {
        mSuspendToRamController.setRestoreWasInterrupted();

        verifyNeverStartRestoreResume();
    }

    @Test
    public void REF_19152_UT_014_setRestoreStarted() throws Exception {
        setupSendShutDownRequestOn();
        updateSystemStateToSuspend();

        mSuspendToRamController.setRestoreStarted();

        mSuspendToRamController.updateCurrentSystemState(ESystemState.IDLE);
        verifyNeverSendSdtrOn();
    }

    @Test
    public void REF_19152_UT_015_setRestoreEnded() throws Exception {
        setupSendShutDownRequestOn();
        updateSystemStateToSuspend();

        mSuspendToRamController.setRestoreEnded();

        mSuspendToRamController.updateCurrentSystemState(ESystemState.IDLE);
        verifySendSdtrOn();
    }

    @Test
    public void REF_19152_UT_016_resetRestoreMustBeInterrupted() throws Exception {
        mSuspendToRamController.resetRestoreMustBeInterrupted();

        assertFalse(mSuspendToRamController.isRestoreMustBeInterrupted());
    }

    @Test
    public void REF_19152_UT_017_sendShutDownRequestOn() throws Exception {
        setupSendShutDownRequestOn();

        mSuspendToRamController.sendShutDownRequestOn();

        verifySendSdtrOn();
    }

    @Test
    public void REF_19152_UT_018_updateCurrentSystemState_toNull() {
        mSuspendToRamController.updateCurrentSystemState(null);

        assertFalse(mSuspendToRamController.isRestoreMustBeInterrupted());
        verify(mRtnExecutorMock, never()).cancelAllRtns();
        verify(mInfortaimentStateManagerMock, never()).sendShutDownRequestOn(mContextMock);
        verifyNeverStartRestoreResume();
    }

    private void updateSystemStateToSuspend() {
        mockRtnExecutorInstance();
        mSuspendToRamController.updateCurrentSystemState(ESystemState.STANDBY);
    }

    private void mockRtnExecutorInstance() {
        mockStatic(RtnExecutor.class);
        when(RtnExecutor.getInstance()).thenReturn(mRtnExecutorMock);
    }

    private void setupSendShutDownRequestOn() throws Exception {
        mockStatic(AppManagerService.class);
        when(AppManagerService.getContext()).thenReturn(mContextMock);

        whenNew(InfortaimentStateManager.class).withAnyArguments().
                thenReturn(mInfortaimentStateManagerMock);
    }

    private void verifyUpdateCurrentSystemStateToSuspend() {
        verify(mRtnExecutorMock).cancelAllRtns();
        assertTrue(mSuspendToRamController.isRestoreMustBeInterrupted());
    }

    private void verifyUpdateCurrentSystemStateToSuspendButNoActions() {
        verify(mRtnExecutorMock, never()).cancelAllRtns();
        assertFalse(mSuspendToRamController.isRestoreMustBeInterrupted());
    }

    private void verifySendSdtrOn() {
        verify(mInfortaimentStateManagerMock).sendShutDownRequestOn(mContextMock);
        assertFalse(mSuspendToRamController.isRestoreMustBeInterrupted());
    }

    private void verifyNeverSendSdtrOn() {
        verify(mInfortaimentStateManagerMock, never()).sendShutDownRequestOn(mContextMock);
        assertTrue(mSuspendToRamController.isRestoreMustBeInterrupted());
    }

    private void verifyStartRestoreResume() {
        verify(mStrAppRestoreResumeTaskMock).executeOnExecutor(AsyncTask.SERIAL_EXECUTOR);
    }

    private void verifyNeverStartRestoreResume() {
        verify(mStrAppRestoreResumeTaskMock, never()).executeOnExecutor(AsyncTask.SERIAL_EXECUTOR);
    }
}
