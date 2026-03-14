/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.requests;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.system.OsConstants;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.utillib.UtilLibraryLog;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.ECanArchi;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.VehicleConfigManagerAdapter;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.requests.CanArchiRequest;

import org.junit.Before;
import org.junit.runner.RunWith;
import org.junit.Test;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MLog.class, CompletableFuture.class, CompletableResponse.class,
        VehicleConfigManager.class, CanArchiRequest.class, VehicleConfigManagerAdapter.class})
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
        "android.system.OsConstants"})
public class CompletableResponseTest {

    // some tests should be completed after a timeout due to asynchronous behavior of VCMA
    private static int TEST_COMPLETE_TIMEOUT_MS = 2000;

    private final String COMPLETABLE_FEATURE_FIELD_NAME = "mFuture";
    private final String CONDITION_FIELD_NAME = "mInitCv";
    private final String INIT_STATE_ATOMIC_BOOL_FIELD_NAME = "mIsAdapterInitialized";
    private final String REENTRANT_LOCK_FIELD_NAME = "mInitLock";

    private CompletableFuture mCompletableFutureMock = mock(CompletableFuture.class);
    private VehicleConfigManager mVehicleConfigManagerMock = mock(VehicleConfigManager.class);
    private Condition mConditionMock = mock(Condition.class);
    private ReentrantLock mReentrantLockMock = mock(ReentrantLock.class);

    @Spy private CanArchiRequest mCanArchiRequestSpy = new CanArchiRequest(true);

    private CompletableResponse<ECanArchi> mResponse;
    private ECanArchi DEFAULT_VALUE = ECanArchi.UNSUPPORTED;
    private VehicleConfigManagerAdapter mVcmAdapterInstance;

    private boolean mIsReceiveCalled = false;

    private final CompletableResponse.IPostponedResult<ECanArchi> mCanArchiPostponedCb =
            new CompletableResponse.IPostponedResult<ECanArchi>() {
        @Override
        public void receive(ECanArchi value) {
            // only for check that receive was called
            mIsReceiveCalled = true;
        }
    };

    @Before
    public void before() throws Exception {

        MockitoAnnotations.openMocks(this);

        mockStatic(MLog.class);

        whenNew(CompletableFuture.class).withNoArguments().thenReturn(mCompletableFutureMock);
        whenNew(CanArchiRequest.class).withArguments(true).thenReturn(mCanArchiRequestSpy);

        mResponse = new CompletableResponse(DEFAULT_VALUE);
        mVcmAdapterInstance = VehicleConfigManagerAdapter.getInstance();
    }

    @Test
    public void REF_28855_UT_001_isDone_true() {
        when(mCompletableFutureMock.isDone()).thenReturn(true);

        assertTrue(mResponse.isDone());
    }

    @Test
    public void REF_28855_UT_002_isDone_false() {
        when(mCompletableFutureMock.isDone()).thenReturn(false);

        assertFalse(mResponse.isDone());
    }

    @Test
    public void REF_28855_UT_003_getDefaultValue() {
        assertEquals(DEFAULT_VALUE, mResponse.getDefaultValue());
    }

    @Test
    public void REF_28855_UT_004_getNow_null() {
        when(mCompletableFutureMock.getNow(null)).thenReturn(null);

        assertNull(mResponse.getNow());
    }

    @Test
    public void REF_28855_UT_005_getNow() {
        when(mCompletableFutureMock.getNow(null)).thenReturn(ECanArchi.ATL_H);

        assertEquals(ECanArchi.ATL_H, mResponse.getNow());
    }

    @Test
    public void REF_28855_UT_006_complete() {
        ECanArchi value = ECanArchi.ATL_H;

        mResponse.complete(value);

        verify(mCompletableFutureMock, times(1)).complete(value);
    }

    @Test
    public void REF_28855_UT_007_getPostponed_success() throws Exception {
        mVcmAdapterInstance.initializeConnection(mVehicleConfigManagerMock);

        doReturn(false).doReturn(true).when(mCanArchiRequestSpy).execute(any());
        when(mCompletableFutureMock.getNow(null)).thenReturn(null, ECanArchi.ATL_H);

        CompletableResponse<ECanArchi> feature = mVcmAdapterInstance.getCanArchi();
        Whitebox.setInternalState(feature, COMPLETABLE_FEATURE_FIELD_NAME, mCompletableFutureMock);
        feature.getPostponed(mCanArchiPostponedCb);

        Thread.sleep(TEST_COMPLETE_TIMEOUT_MS);
        verifyStatic(MLog.class, never());
        MLog.i(eq(UtilLibraryLog.FUNC_ID),
                eq(UtilLibraryLog.LOG_ID_VCM_ADAPTER_REQUEST_REPEATED), anyInt());
        verify(mCanArchiRequestSpy, times(2)).execute(any());

        // check whether mWECanArchiPostponedCb.receive() has been called in getPostponedAsync
        assertTrue(mIsReceiveCalled);
        mIsReceiveCalled = false;
    }

    @Test
    public void REF_28855_UT_008_getPostponed_alreadyDetermined() throws Exception {
        mVcmAdapterInstance.initializeConnection(mVehicleConfigManagerMock);

        doReturn(false).when(mCanArchiRequestSpy).execute(any());
        when(mCompletableFutureMock.getNow(null)).thenReturn(ECanArchi.ATL_H);

        CompletableResponse<ECanArchi> feature = mVcmAdapterInstance.getCanArchi();
        Whitebox.setInternalState(feature, COMPLETABLE_FEATURE_FIELD_NAME, mCompletableFutureMock);
        feature.getPostponed(mCanArchiPostponedCb);

        Thread.sleep(TEST_COMPLETE_TIMEOUT_MS);
        verifyStatic(MLog.class, never());
        MLog.i(eq(UtilLibraryLog.FUNC_ID),
                eq(UtilLibraryLog.LOG_ID_VCM_ADAPTER_REQUEST_REPEATED), anyInt());
        verify(mCanArchiRequestSpy, times(1)).execute(any());

        // check whether mWECanArchiPostponedCb.receive() has been called in getPostponedAsync
        assertTrue(mIsReceiveCalled);
        mIsReceiveCalled = false;
    }

    @Test
    public void REF_28855_UT_009_getPostponed_interruptedException_and_receiveInvalidResult()
            throws Exception {
        mVcmAdapterInstance.initializeConnection(mVehicleConfigManagerMock);
        Whitebox.setInternalState(mVcmAdapterInstance, CONDITION_FIELD_NAME, mConditionMock);
        AtomicBoolean isAdapterInitMock = mock(AtomicBoolean.class);
        Whitebox.setInternalState(mVcmAdapterInstance,
                INIT_STATE_ATOMIC_BOOL_FIELD_NAME, isAdapterInitMock);
        when(isAdapterInitMock.get()).thenReturn(false, false, false, true);

        doReturn(true).doReturn(true).when(mCanArchiRequestSpy).execute(any());
        when(mCompletableFutureMock.getNow(null)).thenReturn(null);
        doThrow(InterruptedException.class).when(mConditionMock).await();

        CompletableResponse<ECanArchi> feature = mVcmAdapterInstance.getCanArchi();
        Whitebox.setInternalState(feature, COMPLETABLE_FEATURE_FIELD_NAME, mCompletableFutureMock);
        feature.getPostponed(mCanArchiPostponedCb);

        Thread.sleep(TEST_COMPLETE_TIMEOUT_MS);
        verifyStatic(MLog.class);
        MLog.i(UtilLibraryLog.FUNC_ID, UtilLibraryLog. LOG_ID_VCM_ADAPTER_REQUEST_REPEATED,
                mCanArchiRequestSpy.hashCode());
        verifyStatic(MLog.class);
        MLog.w(eq(UtilLibraryLog.FUNC_ID), eq(UtilLibraryLog.
                LOG_ID_VCM_ADAPTER_REPEATING_TASK_FINISHED_WITH_INVALID_RESULT), anyString());
        verify(mCanArchiRequestSpy).execute(any());

        assertFalse(mIsReceiveCalled);
    }

    @Test
    public void REF_28855_UT_010_getPostponed_otherException() throws Exception {
        mVcmAdapterInstance.initializeConnection(mVehicleConfigManagerMock);
        Whitebox.setInternalState(mVcmAdapterInstance, CONDITION_FIELD_NAME, mConditionMock);
        Whitebox.setInternalState(mVcmAdapterInstance,
                REENTRANT_LOCK_FIELD_NAME, mReentrantLockMock);
        AtomicBoolean isAdapterInitMock = mock(AtomicBoolean.class);
        Whitebox.setInternalState(mVcmAdapterInstance,
                INIT_STATE_ATOMIC_BOOL_FIELD_NAME, isAdapterInitMock);
        when(isAdapterInitMock.get()).
                thenReturn(false, false, false, false, false, false, false, true);

        doReturn(true).doReturn(true).when(mCanArchiRequestSpy).execute(any());
        when(mCompletableFutureMock.getNow(null)).thenReturn(null);
        doThrow(IllegalMonitorStateException.class).doNothing().when(mReentrantLockMock).unlock();
        doNothing().when(mConditionMock).await();

        CompletableResponse<ECanArchi> feature = mVcmAdapterInstance.getCanArchi();
        Whitebox.setInternalState(feature, COMPLETABLE_FEATURE_FIELD_NAME, mCompletableFutureMock);
        feature.getPostponed(mCanArchiPostponedCb);

        Thread.sleep(TEST_COMPLETE_TIMEOUT_MS * 4); // since more one iteration
        verifyStatic(MLog.class, times(2));
        MLog.i(UtilLibraryLog.FUNC_ID, UtilLibraryLog. LOG_ID_VCM_ADAPTER_REQUEST_REPEATED,
                mCanArchiRequestSpy.hashCode());
        verifyStatic(MLog.class);
        MLog.w(eq(UtilLibraryLog.FUNC_ID),
                eq(UtilLibraryLog.LOG_ID_VCM_ADAPTER_EXCEPTION), anyString());

        assertFalse(mIsReceiveCalled);
    }

    @Test
    public void REF_28855_UT_011_getPostponed_postponedTaskIsNull() throws Exception {
        when(mCompletableFutureMock.getNow(null)).thenReturn(null);

        CompletableResponse<ECanArchi> feature = new CompletableResponse(ECanArchi.ATL_H);
        feature.getPostponed(mCanArchiPostponedCb);

        Thread.sleep(TEST_COMPLETE_TIMEOUT_MS);
        verifyStatic(MLog.class);
        MLog.w(UtilLibraryLog.FUNC_ID,
                UtilLibraryLog.LOG_ID_VCM_ADAPTER_REPEATING_TASK_IS_NOT_SET);

        assertFalse(mIsReceiveCalled);
    }

    @Test
    public void REF_28855_UT_012_submitDeferredRepeatingTask_whenAlreadySubmited()
            throws Exception {
        mVcmAdapterInstance.initializeConnection(mVehicleConfigManagerMock);

        doReturn(false).when(mCanArchiRequestSpy).execute(any());

        mVcmAdapterInstance.getCanArchi();
        mVcmAdapterInstance.getCanArchi();

        verifyStatic(MLog.class);
        MLog.w(UtilLibraryLog.FUNC_ID, UtilLibraryLog.
                LOG_ID_VCM_ADAPTER_TASK_SENT_TO_COMPLETABLE_RESPONSE_MORE_THAN_ONCE);
    }

    @Test
    public void REF_28855_UT_013_getPostponed_withCustomTimeout_success() throws Exception {
        final long customTimeout = 1000;
        mVcmAdapterInstance.initializeConnection(mVehicleConfigManagerMock);

        doReturn(false).doReturn(false).doReturn(true).when(mCanArchiRequestSpy).execute(any());
        when(mCompletableFutureMock.getNow(null)).thenReturn(null, ECanArchi.ATL_H);

        CompletableResponse<ECanArchi> feature = mVcmAdapterInstance.getCanArchi();
        Whitebox.setInternalState(feature, COMPLETABLE_FEATURE_FIELD_NAME, mCompletableFutureMock);
        feature.getPostponed(mCanArchiPostponedCb, (customTimeout / 2));

        Thread.sleep(customTimeout);
        verify(mCanArchiRequestSpy, times(3)).execute(any());

        assertTrue(mIsReceiveCalled);
        mIsReceiveCalled = false;
    }
}
