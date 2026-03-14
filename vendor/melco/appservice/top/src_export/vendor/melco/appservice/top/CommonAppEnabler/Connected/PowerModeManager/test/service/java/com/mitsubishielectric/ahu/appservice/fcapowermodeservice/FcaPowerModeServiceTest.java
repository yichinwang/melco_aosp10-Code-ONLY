/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcapowermodeservice;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.anyLong;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.os.Binder;
import android.os.IBinder;
import android.os.RemoteCallbackList;
import android.os.RemoteException;

import com.fca.uconnect.managers.IPowerModeManager;
import com.fca.uconnectservice.AppManagerConstants;
import com.mitsubishielectric.ahu.appservice.fcapowermodeserviceinterface.IFCAPopupStateCallback;
import com.mitsubishielectric.ahu.appservice.fcapowermodeserviceinterface.IFcaPowerModeService;
import com.mitsubishielectric.ahu.appservice.fcapowermodeserviceinterface.IFCAPowerStateCallback;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESecondAppPopupStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateTransitionSecondAppPopupRequestListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.ScheduledFuture;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MLog.class, Binder.class, ContextWrapper.class, FcaPowerModeService.class,
                ComponentName.class})
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class FcaPowerModeServiceTest {

    private static final int USE_ANY_INT = -5;
    private static final int EXECUTED = 1;
    private static final int NOT_EXECUTED = 0;

    private static final int POPUP_TYPE_ID = 0;
    private static final int DEFAULT_POWER_STATE = -1;
    private static final int INVALID_POPUP_STATE = -1;
    private static final int NUMBER_OF_LISTENERS = 1;

    private static final String CONTEXT_FIELD_NAME = "mContext";
    private static final String SAM_STATUS_FIELD_NAME = "mSamStatus";
    private static final String SAM_STATUS_RECEIVED_FIELD_NAME = "mSamStatusReceived";
    private static final String POPUP_HANDLER_FIELD_NAME = "mTimerTaskPopupHandler";
    private static final String IS_TIMER_POPUP_COUNTS_FIELD_NAME = "sIsTimerPopupCounts";
    private static final String THREAD_POOL_FIELD_NAME = "mThreadPool";
    private static final String LAST_POWER_STATE_FIELD_NAME = "mLastPowerState";
    private static final String LAST_POPUP_STATE_FIELD_NAME = "mLastPopupState";
    private static final String IS_SUSPENDED_FIELD_NAME = "sIsSuspended";
    private static final String IS_TIMER_EXPIRED_FIELD_NAME = "sIsTimerExpired";
    private static final String LAST_SYSTEM_STATE_FIELD_NAME = "mLastSystemState";
    private static final String LAST_POPUP_TYPE_ID_FIELD_NAME = "mLastPopupTypeID";
    private static final String POWER_STATE_CALLBACK_LIST_FIELD_NAME = "mFCAPowerStateCallbackList";
    private static final String POPUP_STATE_CALLBACK_LIST_FIELD_NAME = "mFCAPopupStateCallbackList";
    private static final String UNPROCESSED_CALLBACKS_COUNT_FIELD_NAME =
            "mUnprocessedCallbacksCount";

    @Mock private Context mContextMock;
    @Mock private Intent mIntentMock;
    @Mock private IntentFilter mIntentFilterMock;
    @Mock private IBinder mIBinderMock;
    @Mock private ScheduledExecutorService mScheduledExecutorServiceMock;
    @Mock private ScheduledFuture mScheduledFutureMock;
    @Mock private IInfotainmentStateManagerService mIInfotainmentStateManagerServiceMock;
    @Mock private ComponentName mComponentNameMock;
    @Mock private RemoteCallbackList<IFCAPowerStateCallback> mFcaPowerStateCallbackListMock;
    @Mock private RemoteCallbackList<IFCAPopupStateCallback> mFcaPopupStateCallbackListMock;
    @Mock private IFCAPopupStateCallback mIFcaPopupStateCallbackMock;
    @Mock private IFCAPowerStateCallback mIFcaPowerStateCallbackMock;
    @Mock private ScheduledThreadPoolExecutor mScheduledThreadPoolExecutorMock;;

    @Captor private ArgumentCaptor<BroadcastReceiver> mBroadcastReceiverCaptor;
    @Captor private ArgumentCaptor<ISystemStateListener> mISystemStateListenerCaptor;
    @Captor private ArgumentCaptor<ServiceConnection> mServiceConnectionCaptor;
    @Captor private ArgumentCaptor<ISystemStateTransitionSecondAppPopupRequestListener>
            mISystemStateTransitionSecondAppPopupRequestListenerCaptore;

    private FcaPowerModeService mFcaPowerModeServiceSpy;

    @Before
    public void setup() throws Exception {
        PowerMockito.suppress(MemberMatcher.constructorsDeclaredIn(Binder.class));
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(ContextWrapper.class));

        mockStatic(MLog.class);

        whenNew(Intent.class).withAnyArguments().thenReturn(mIntentMock);
        whenNew(IntentFilter.class).withAnyArguments().thenReturn(mIntentFilterMock);
        whenNew(ScheduledThreadPoolExecutor.class).withAnyArguments().
                thenReturn(mScheduledThreadPoolExecutorMock);

        mFcaPowerModeServiceSpy = spy(FcaPowerModeService.class);

        /*
         * reflection since, the two operators new used are absolutely identical,
         * so it is impossible to simulate this behavior through whenNew,
         * and the objects for the tests must be different
         */
        Whitebox.setInternalState(mFcaPowerModeServiceSpy,
                POWER_STATE_CALLBACK_LIST_FIELD_NAME, mFcaPowerStateCallbackListMock);
        Whitebox.setInternalState(mFcaPowerModeServiceSpy,
                POPUP_STATE_CALLBACK_LIST_FIELD_NAME, mFcaPopupStateCallbackListMock);
    }

    @After
    public void resetStaticFields() {
        Whitebox.setInternalState(FcaPowerModeService.class, IS_TIMER_EXPIRED_FIELD_NAME, false);
        Whitebox.setInternalState(FcaPowerModeService.class, IS_SUSPENDED_FIELD_NAME, false);
        Whitebox.setInternalState(FcaPowerModeService.class,
                THREAD_POOL_FIELD_NAME, (ScheduledExecutorService)null);
        Whitebox.setInternalState(FcaPowerModeService.class,
                IS_TIMER_POPUP_COUNTS_FIELD_NAME, false);
    }

    @Test
    public void REF_8420_UT_001_onBind() {
        Whitebox.setInternalState(mFcaPowerModeServiceSpy, CONTEXT_FIELD_NAME, mContextMock);

        assertNotNull(mFcaPowerModeServiceSpy.onBind(mIntentMock));

        verifyRequestSamStatus(EXECUTED);
    }

    @Test
    public void REF_8420_UT_002_onBind_samStatusReceived() {
        Whitebox.setInternalState(mFcaPowerModeServiceSpy, SAM_STATUS_RECEIVED_FIELD_NAME, true);

        assertNotNull(mFcaPowerModeServiceSpy.onBind(mIntentMock));

        verifyRequestSamStatus(NOT_EXECUTED);
    }

    @Test
    public void REF_8420_UT_003_onStartCommand() {
        assertEquals(mFcaPowerModeServiceSpy.onStartCommand(mIntentMock,
                Service.START_FLAG_RETRY, 0), Service.START_STICKY);
    }

    @Test
    public void REF_8420_UT_004_onCreate() {
        mFcaPowerModeServiceSpy.onCreate();

        verifyOnCreate();
    }

    @Test
    public void REF_8420_UT_005_onDestroy_timerPopupNotCounts_and_threadPullNull() {
        setupOnDestroy(mScheduledFutureMock, false, null);

        mFcaPowerModeServiceSpy.onDestroy();

        verifyOnDestroy();
    }

    @Test
    public void REF_8420_UT_006_onDestroy_timerPopupCounts_and_threadPullNonNull() {
        setupOnDestroy(mScheduledFutureMock, true, mScheduledExecutorServiceMock);

        mFcaPowerModeServiceSpy.onDestroy();

        verifyOnDestroy();
    }

    @Test
    public void REF_8420_UT_007_onReceive_hasExtra_samEnabled() throws Exception {
        BroadcastReceiver receiver = captureOfBroadcastReceiver();
        setupOnReceive(true, true);

        receiver.onReceive(mContextMock, mIntentMock);

        verifyOnReceive(true, true);
    }

    @Test
    public void REF_8420_UT_008_onReceive_hasExtra_samDisabled() throws Exception {
        BroadcastReceiver receiver = captureOfBroadcastReceiver();
        setupOnReceive(true, false);

        receiver.onReceive(mContextMock, mIntentMock);

        verifyOnReceive(false, true);
    }

    @Test
    public void REF_8420_UT_009_onReceive_hasNotExtra() throws Exception {
        BroadcastReceiver receiver = captureOfBroadcastReceiver();
        setupOnReceive(false, false);

        receiver.onReceive(mContextMock, mIntentMock);

        verifyOnReceive(false, false);
    }

    @Test
    public void REF_8420_UT_010_onReceive_intentNull() throws Exception {
        BroadcastReceiver receiver = captureOfBroadcastReceiver();

        receiver.onReceive(null, null);

        verifyOnReceive(false, false);
    }

    @Test
    public void REF_8420_UT_011_setPopupState_statePending_cancelTimer() throws Exception {
        bindToIsmService();

        IFcaPowerModeService.Stub binder = getBinder();

        setInternalStateForTimerVars(mScheduledFutureMock, true);
        setupPopupStateBroadcasting();

        assertTrue(binder.setPopupState(POPUP_TYPE_ID, IPowerModeManager.POPUP_STATE_INACTIVE));
        verifySetPopupState(EXECUTED, IPowerModeManager.POPUP_STATE_INACTIVE,
                EXECUTED, ESecondAppPopupStatus.INACTIVE, EXECUTED);
    }

    @Test
    public void REF_8420_UT_012_setPopupState_statePending_notCancelTimer_listenerThrowException()
            throws Exception {
        bindToIsmService();

        IFcaPowerModeService.Stub binder = getBinder();

        setInternalStateForTimerVars(null, false);
        setupPopupStateBroadcasting();
        doThrow(RemoteException.class).when(mIFcaPopupStateCallbackMock).
                onPopupStateChange(anyInt(), anyInt());

        assertTrue(binder.setPopupState(POPUP_TYPE_ID, IPowerModeManager.POPUP_STATE_INACTIVE));
        verifySetPopupState(EXECUTED, IPowerModeManager.POPUP_STATE_INACTIVE,
                EXECUTED, ESecondAppPopupStatus.INACTIVE, NOT_EXECUTED);
    }

    @Test
    public void REF_8420_UT_013_setPopupState_invalidState() throws Exception {
        bindToIsmService();

        IFcaPowerModeService.Stub binder = getBinder();

        setupPopupStateBroadcasting();

        assertTrue(binder.setPopupState(POPUP_TYPE_ID, INVALID_POPUP_STATE));
        verifySetPopupState(NOT_EXECUTED, IPowerModeManager.POPUP_STATE_INACTIVE,
                EXECUTED, null, NOT_EXECUTED);
    }

    @Test
    public void REF_8420_UT_014_setPopupState_ismServiceThrowRemoteException() throws Exception {
        bindToIsmService();

        IFcaPowerModeService.Stub binder = getBinder();

        doThrow(RemoteException.class).when(mIInfotainmentStateManagerServiceMock).
                secondAppPopupStatusChanged(any());

        assertFalse(binder.setPopupState(POPUP_TYPE_ID, IPowerModeManager.STATE_RESUME));
        verifySetPopupState(NOT_EXECUTED, IPowerModeManager.STATE_RESUME,
                EXECUTED, null, NOT_EXECUTED);
    }

    @Test
    public void REF_8420_UT_015_setPopupState_ismServiceNotInit() throws Exception {
        IFcaPowerModeService.Stub binder = getBinder();

        assertFalse(binder.setPopupState(POPUP_TYPE_ID, IPowerModeManager.STATE_RESUME));
        verifySetPopupState(NOT_EXECUTED, IPowerModeManager.STATE_RESUME,
                NOT_EXECUTED, null, NOT_EXECUTED);
    }

    @Test
    public void REF_8420_UT_016_registerPowerStateChange_lastPowerStateSuspend() throws Exception {
        IFcaPowerModeService.Stub binder = getBinder();

        setupRegisterPowerStateChange(IPowerModeManager.STATE_PREPARE_SUSPEND, true);

        assertTrue(binder.registerPowerStateChange(mIFcaPowerStateCallbackMock));
        verify(mIFcaPowerStateCallbackMock).onStateChange(IPowerModeManager.STATE_PREPARE_SUSPEND);
    }

    @Test
    public void REF_8420_UT_017_registerPowerStateChange_listenerThrowRemoteException()
            throws Exception {
        IFcaPowerModeService.Stub binder = getBinder();

        setupRegisterPowerStateChange(IPowerModeManager.STATE_PREPARE_SUSPEND, true);
        doThrow(RemoteException.class).when(mIFcaPowerStateCallbackMock).
                onStateChange(IPowerModeManager.STATE_PREPARE_SUSPEND);

        assertTrue(binder.registerPowerStateChange(mIFcaPowerStateCallbackMock));
    }

    @Test
    public void REF_8420_UT_018_registerPowerStateChange_defaultPowerState() throws Exception {
        IFcaPowerModeService.Stub binder = getBinder();

        setupRegisterPowerStateChange(DEFAULT_POWER_STATE, true);

        assertTrue(binder.registerPowerStateChange(mIFcaPowerStateCallbackMock));
        verify(mIFcaPowerStateCallbackMock, never()).onStateChange(anyInt());
    }

    @Test
    public void REF_8420_UT_019_registerPowerStateChange_failedRegister() throws Exception {
        IFcaPowerModeService.Stub binder = getBinder();

        setupRegisterPowerStateChange(DEFAULT_POWER_STATE, false);

        assertFalse(binder.registerPowerStateChange(mIFcaPowerStateCallbackMock));
        verify(mIFcaPowerStateCallbackMock, never()).onStateChange(anyInt());
    }

    @Test
    public void REF_8420_UT_020_registerPowerStateChange_callbackNull() throws Exception {
        IFcaPowerModeService.Stub binder = getBinder();

        assertFalse(binder.registerPowerStateChange(null));
    }

    @Test
    public void REF_8420_UT_021_unregisterPowerStateChange_success() throws Exception {
        IFcaPowerModeService.Stub binder = getBinder();

        when(mFcaPowerStateCallbackListMock.unregister(mIFcaPowerStateCallbackMock)).
                thenReturn(true);

        assertTrue(binder.unregisterPowerStateChange(mIFcaPowerStateCallbackMock));
    }

    @Test
    public void REF_8420_UT_022_cancelTimer() throws Exception {
        IFcaPowerModeService.Stub binder = getBinder();

        final int unprocessedCallbacksCount = 1;
        setupCancelTimer(true, unprocessedCallbacksCount, false, mScheduledExecutorServiceMock);

        binder.cancelTimer();
        verifyCancelTimer(EXECUTED, EXECUTED);
    }

    @Test
    public void REF_8420_UT_023_cancelTimer_waiting() throws Exception {
        IFcaPowerModeService.Stub binder = getBinder();

        final int unprocessedCallbacksCount = 0;
        setupCancelTimer(true, unprocessedCallbacksCount, false, null);

        binder.cancelTimer();
        verifyCancelTimer(NOT_EXECUTED, NOT_EXECUTED);
    }

    @Test
    public void REF_8420_UT_024_cancelTimer_noActions() throws Exception {
        IFcaPowerModeService.Stub binder = getBinder();

        final int unprocessedCallbacksCount = 0;
        setupCancelTimer(false, unprocessedCallbacksCount, false, null);

        binder.cancelTimer();
        verifyCancelTimer(NOT_EXECUTED, NOT_EXECUTED);
    }

    @Test
    public void REF_8420_UT_025_cancelTimer_notSendSDTROff() throws Exception {
        IFcaPowerModeService.Stub binder = getBinder();

        final int unprocessedCallbacksCount = 1;
        setupCancelTimer(true, unprocessedCallbacksCount, true, null);

        binder.cancelTimer();
        verifyCancelTimer(NOT_EXECUTED, NOT_EXECUTED);
    }

    @Test
    public void REF_8420_UT_026_registerPopupStateChange() throws Exception {
        IFcaPowerModeService.Stub binder = getBinder();

        setupRegisterPopupStateChange(IPowerModeManager.POPUP_STATE_PENDING, POPUP_TYPE_ID, true);

        assertTrue(binder.registerPopupStateChange(mIFcaPopupStateCallbackMock));
        verify(mIFcaPopupStateCallbackMock).onPopupStateChange(POPUP_TYPE_ID,
                IPowerModeManager.POPUP_STATE_PENDING);
    }

    @Test
    public void REF_8420_UT_027_registerPopupStateChange_failedRegister() throws Exception {
        IFcaPowerModeService.Stub binder = getBinder();

        setupRegisterPopupStateChange(INVALID_POPUP_STATE, POPUP_TYPE_ID, false);

        assertFalse(binder.registerPopupStateChange(mIFcaPopupStateCallbackMock));
        verify(mIFcaPopupStateCallbackMock, never()).onPopupStateChange(anyInt(), anyInt());
    }

    @Test
    public void REF_8420_UT_028_registerPopupStateChange_callbackNull() throws Exception {
        IFcaPowerModeService.Stub binder = getBinder();

        assertFalse(binder.registerPopupStateChange(null));
        verify(mIFcaPopupStateCallbackMock, never()).onPopupStateChange(anyInt(), anyInt());
    }

    @Test
    public void REF_8420_UT_029_unregisterPopupStateChange() throws Exception {
        IFcaPowerModeService.Stub binder = getBinder();

        when(mFcaPopupStateCallbackListMock.unregister(mIFcaPopupStateCallbackMock)).
                thenReturn(true);

        assertTrue(binder.unregisterPopupStateChange(mIFcaPopupStateCallbackMock));
    }

    @Test
    public void REF_8420_UT_030_onSystemStateChange_inSuspend() throws Exception {
        ISystemStateListener listener = captureOfSystemStateListener();

        setInternalStateForOnSystemStateChangeTest(ESystemState.FULL,
                IPowerModeManager.POPUP_STATE_DISPLAYED, POPUP_TYPE_ID, false, false);
        setupPowerStateBroadcasting();
        setupPopupStateBroadcasting();
        setupStartTimer();
        setupStartTimerPopup();

        listener.onSystemStateChange(ESystemState.STANDBY);

        verifyProcessPowerState(EXECUTED, EXECUTED,
                IPowerModeManager.STATE_PREPARE_SUSPEND, NOT_EXECUTED);
        verifyProcessPopupState(EXECUTED, EXECUTED, NOT_EXECUTED);
    }

    @Test
    public void REF_8420_UT_031_onSystemStateChange_inSuspend_withoutListeners() throws Exception {
        ISystemStateListener listener = captureOfSystemStateListener();

        setInternalStateForOnSystemStateChangeTest(ESystemState.FULL,
                IPowerModeManager.POPUP_STATE_DISPLAYED, POPUP_TYPE_ID, false, true);
        setupStartTimer();
        setupStartTimerPopup();

        listener.onSystemStateChange(ESystemState.STANDBY);

        verifyProcessPowerState(EXECUTED, NOT_EXECUTED, USE_ANY_INT, NOT_EXECUTED);
        verifyProcessPopupState(NOT_EXECUTED, NOT_EXECUTED, NOT_EXECUTED);
    }

    @Test
    public void REF_8420_UT_032_onSystemStateChange_inTimedFromSuspend() throws Exception {
        ISystemStateListener listener = captureOfSystemStateListener();

        setInternalStateForOnSystemStateChangeTest(ESystemState.STANDBY,
                IPowerModeManager.POPUP_STATE_PENDING, POPUP_TYPE_ID, true, false);
        setupPowerStateBroadcasting();
        setupPopupStateBroadcasting();
        setupStartTimer();
        setupStartTimerPopup();

        listener.onSystemStateChange(ESystemState.TIMED);

        verifyProcessPowerState(NOT_EXECUTED, EXECUTED,
                IPowerModeManager.STATE_RESUME, NOT_EXECUTED);
        verifyProcessPopupState(EXECUTED, EXECUTED, NOT_EXECUTED);
    }

    @Test
    public void REF_8420_UT_033_onSystemStateChange_inFullFromSuspend_withUnprocessedCallbacks()
            throws Exception {
        ISystemStateListener listener = captureOfSystemStateListener();

        final int numUnprocessedCallbacks = 1;
        Whitebox.setInternalState(mFcaPowerModeServiceSpy,
                UNPROCESSED_CALLBACKS_COUNT_FIELD_NAME, numUnprocessedCallbacks);
        setInternalStateForOnSystemStateChangeTest(ESystemState.STANDBY,
                IPowerModeManager.POPUP_STATE_PENDING, POPUP_TYPE_ID, true, true);
        setupPowerStateBroadcasting();
        setupPopupStateBroadcasting();
        setupStartTimer();
        setupStartTimerPopup();

        listener.onSystemStateChange(ESystemState.FULL);

        verifyProcessPowerState(NOT_EXECUTED, EXECUTED,
                IPowerModeManager.STATE_SHUTDOWN_CANCELED, NOT_EXECUTED);
        verifyProcessPopupState(NOT_EXECUTED, NOT_EXECUTED, EXECUTED);
    }

    @Test
    public void REF_8420_UT_034_onSystemStateChange_inSuspend_callbacksThrowRemoteExceptions()
            throws Exception {
        ISystemStateListener listener = captureOfSystemStateListener();

        setInternalStateForOnSystemStateChangeTest(ESystemState.FULL,
                IPowerModeManager.POPUP_STATE_DISPLAYED, POPUP_TYPE_ID, false, false);
        setupPowerStateBroadcasting();
        setupPopupStateBroadcasting();
        setupStartTimer();
        setupStartTimerPopup();

        doThrow(RemoteException.class).when(mIInfotainmentStateManagerServiceMock).
                secondAppPopupStatusChanged(ESecondAppPopupStatus.INACTIVE);
        doThrow(RemoteException.class).when(mIFcaPowerStateCallbackMock).
                onStateChange(IPowerModeManager.STATE_PREPARE_SUSPEND);

        listener.onSystemStateChange(ESystemState.STANDBY);

        verifyProcessPowerState(EXECUTED, EXECUTED,
                IPowerModeManager.STATE_PREPARE_SUSPEND, NOT_EXECUTED);
        verifyProcessPopupState(EXECUTED, NOT_EXECUTED, NOT_EXECUTED);
    }

    @Test
    public void REF_8420_UT_035_onSystemStateChange_inIdleFromFull() throws Exception {
        ISystemStateListener listener = captureOfSystemStateListener();

        setInternalStateForOnSystemStateChangeTest(ESystemState.FULL,
                IPowerModeManager.POPUP_STATE_DISPLAYED, POPUP_TYPE_ID, false, false);
        setupPowerStateBroadcasting();
        setupPopupStateBroadcasting();
        setupStartTimer();
        setupStartTimerPopup();

        listener.onSystemStateChange(ESystemState.IDLE);

        verifyProcessPowerState(NOT_EXECUTED, NOT_EXECUTED, USE_ANY_INT, NOT_EXECUTED);
        verifyProcessPopupState(NOT_EXECUTED, NOT_EXECUTED, NOT_EXECUTED);
    }

    @Test
    public void REF_8420_UT_036_onSystemStateChange_inPartialFromIdle() throws Exception {
        ISystemStateListener listener = captureOfSystemStateListener();

        setInternalStateForOnSystemStateChangeTest(ESystemState.IDLE,
                IPowerModeManager.POPUP_STATE_DISPLAYED, POPUP_TYPE_ID, false, false);
        setupPowerStateBroadcasting();
        setupPopupStateBroadcasting();
        setupStartTimer();
        setupStartTimerPopup();

        listener.onSystemStateChange(ESystemState.PARTIAL);

        verifyProcessPowerState(NOT_EXECUTED, NOT_EXECUTED, USE_ANY_INT, NOT_EXECUTED);
        verifyProcessPopupState(NOT_EXECUTED, NOT_EXECUTED, NOT_EXECUTED);
    }

    @Test
    public void REF_8420_UT_037_onSystemStateChange_inBenchFromSuspened() throws Exception {
        ISystemStateListener listener = captureOfSystemStateListener();

        setInternalStateForOnSystemStateChangeTest(ESystemState.STANDBY,
                IPowerModeManager.POPUP_STATE_DISPLAYED, POPUP_TYPE_ID, true, false);
        setupPowerStateBroadcasting();
        setupPopupStateBroadcasting();
        setupStartTimer();
        setupStartTimerPopup();

        listener.onSystemStateChange(ESystemState.BENCH);

        verifyProcessPowerState(NOT_EXECUTED, NOT_EXECUTED, USE_ANY_INT, NOT_EXECUTED);
        verifyProcessPopupState(NOT_EXECUTED, NOT_EXECUTED, NOT_EXECUTED);
    }

    @Test
    public void REF_8420_UT_038_onSystemStateChange_inSuspendedFromSleep() throws Exception {
        ISystemStateListener listener = captureOfSystemStateListener();

        setInternalStateForOnSystemStateChangeTest(ESystemState.SLEEP,
                IPowerModeManager.POPUP_STATE_INACTIVE, POPUP_TYPE_ID, false, false);
        setupPowerStateBroadcasting();
        setupPopupStateBroadcasting();
        setupStartTimer();
        setupStartTimerPopup();

        listener.onSystemStateChange(ESystemState.STANDBY);

        verifyProcessPowerState(NOT_EXECUTED, NOT_EXECUTED, USE_ANY_INT, NOT_EXECUTED);
        verifyProcessPopupState(NOT_EXECUTED, NOT_EXECUTED, NOT_EXECUTED);
    }

    @Test
    public void REF_8420_UT_039_onSystemStateChange_inSuspendedFromBench() throws Exception {
        ISystemStateListener listener = captureOfSystemStateListener();

        setInternalStateForOnSystemStateChangeTest(ESystemState.BENCH,
                IPowerModeManager.POPUP_STATE_INACTIVE, POPUP_TYPE_ID, false, false);
        setupPowerStateBroadcasting();
        setupPopupStateBroadcasting();
        setupStartTimer();
        setupStartTimerPopup();

        listener.onSystemStateChange(ESystemState.STANDBY);

        verifyProcessPowerState(NOT_EXECUTED, NOT_EXECUTED, USE_ANY_INT, NOT_EXECUTED);
        verifyProcessPopupState(NOT_EXECUTED, NOT_EXECUTED, NOT_EXECUTED);
    }

    @Test
    public void REF_8420_UT_040_checkPermission_samDisabled_unregisterPowerStateChange()
            throws Exception {
        Whitebox.setInternalState(mFcaPowerModeServiceSpy, SAM_STATUS_FIELD_NAME, false);
        IFcaPowerModeService.Stub binder = getBinder();

        binder.unregisterPowerStateChange(mIFcaPowerStateCallbackMock);

        verifyCheckPermissionSamDisabled(
                "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_POWERMODE_READ_LOW",
                "unregisterPowerStateChange()");
    }

    @Test
    public void REF_8420_UT_041_checkPermission_samEnabled_unregisterPowerStateChange()
            throws Exception {
        Whitebox.setInternalState(mFcaPowerModeServiceSpy, SAM_STATUS_FIELD_NAME, true);
        IFcaPowerModeService.Stub binder = getBinder();

        binder.unregisterPowerStateChange(mIFcaPowerStateCallbackMock);

        verifyCheckPermissionSamEnabled();
    }

    @Test
    public void REF_8420_UT_042_checkPermission_samDisabled_setPopupState() throws Exception {
        Whitebox.setInternalState(mFcaPowerModeServiceSpy, SAM_STATUS_FIELD_NAME, false);
        IFcaPowerModeService.Stub binder = getBinder();

        binder.setPopupState(POPUP_TYPE_ID, IPowerModeManager.STATE_RESUME);

        verifyCheckPermissionSamDisabled(
                "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_POWERMODE_WRITE_LOW",
                "setPopupState()");
    }

    @Test
    public void REF_8420_UT_043_checkPermission_samEnabled_setPopupState() throws Exception {
        Whitebox.setInternalState(mFcaPowerModeServiceSpy, SAM_STATUS_FIELD_NAME, true);
        IFcaPowerModeService.Stub binder = getBinder();

        binder.setPopupState(POPUP_TYPE_ID, IPowerModeManager.STATE_RESUME);

        verifyCheckPermissionSamEnabled();
    }

    @Test
    public void REF_8420_UT_044_checkPermission_samDisabled_registerPowerStateChange()
            throws Exception {
        Whitebox.setInternalState(mFcaPowerModeServiceSpy, SAM_STATUS_FIELD_NAME, false);
        IFcaPowerModeService.Stub binder = getBinder();

        binder.registerPowerStateChange(null);

        verifyCheckPermissionSamDisabled(
                "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_POWERMODE_READ_LOW",
                "registerPowerStateChange()");
    }

    @Test
    public void REF_8420_UT_045_checkPermission_samEnabled_registerPowerStateChange()
            throws Exception {
        Whitebox.setInternalState(mFcaPowerModeServiceSpy, SAM_STATUS_FIELD_NAME, true);
        IFcaPowerModeService.Stub binder = getBinder();

        binder.registerPowerStateChange(null);

        verifyCheckPermissionSamEnabled();
    }

    @Test
    public void REF_8420_UT_046_notifyPowerButtonPressedOrDoorOpenedInTimed_cancelTimer()
            throws Exception {
        ISystemStateTransitionSecondAppPopupRequestListener listener =
                capture2ndAppPopupRequestListener();

        setInternalStateForTimerVars(mScheduledFutureMock, true);

        listener.notifyPowerButtonPressedOrDoorOpenedInTimed();

        verifyNotifyPowerButtonPressedOrDoorOpenedInTimed(EXECUTED);
    }

    @Test
    public void REF_8420_UT_047_notifyPowerButtonPressedOrDoorOpenedInTimed_notCancelTimer()
            throws Exception {
        ISystemStateTransitionSecondAppPopupRequestListener listener =
                capture2ndAppPopupRequestListener();

        setInternalStateForTimerVars(mScheduledFutureMock, false);

        listener.notifyPowerButtonPressedOrDoorOpenedInTimed();

        verifyNotifyPowerButtonPressedOrDoorOpenedInTimed(NOT_EXECUTED);
    }

    @Test
    public void REF_8420_UT_048_notifyPowerButtonPressedOrDoorOpenedInTimed_ThrowRemoteException()
            throws Exception {
        ISystemStateTransitionSecondAppPopupRequestListener listener =
                capture2ndAppPopupRequestListener();

        setInternalStateForTimerVars(mScheduledFutureMock, false);
        doThrow(RemoteException.class).when(mIInfotainmentStateManagerServiceMock).
                secondAppPopupStatusChanged(any());

        listener.notifyPowerButtonPressedOrDoorOpenedInTimed();

        verifyNotifyPowerButtonPressedOrDoorOpenedInTimed(NOT_EXECUTED);
    }

    @Test
    public void REF_8420_UT_049_onServiceConnected_success() throws Exception {
        bindToIsmService();

        verifyServiceConnected(EXECUTED, EXECUTED);
    }

    @Test
    public void REF_8420_UT_050_onServiceConnected_throwsRemoteException() throws Exception {
        ServiceConnection service = captureOfServiceConnection();
        setupIsmAsInterface();

        doThrow(RemoteException.class).when(mIInfotainmentStateManagerServiceMock).
                subscribeSystemState(any());
        doThrow(RemoteException.class).when(mIInfotainmentStateManagerServiceMock).
                subscribeSystemStateTransitionSecondAppPopupRequest(any());

        service.onServiceConnected(mComponentNameMock, mIBinderMock);
        verifyServiceConnected(EXECUTED, EXECUTED);
    }

    @Test
    public void REF_8420_UT_051_onServiceConnected_binderIsNull() throws Exception {
        ServiceConnection service = captureOfServiceConnection();

        service.onServiceConnected(mComponentNameMock, null);
        verifyServiceConnected(NOT_EXECUTED, NOT_EXECUTED);
    }

    @Test
    public void REF_8420_UT_052_onServiceDisconnected_success() throws Exception {
        ServiceConnection service = captureOfServiceConnection();
        setupIsmAsInterface();
        service.onServiceConnected(mComponentNameMock, mIBinderMock);

        service.onServiceDisconnected(mComponentNameMock);
        verifyServiceDisconnected(EXECUTED);
    }

    @Test
    public void REF_8420_UT_053_onServiceDisconnected_throwRemoteException() throws Exception {
        ServiceConnection service = captureOfServiceConnection();
        setupIsmAsInterface();
        service.onServiceConnected(mComponentNameMock, mIBinderMock);

        doThrow(RemoteException.class).when(mIInfotainmentStateManagerServiceMock).
                unsubscribeSystemStateTransitionSecondAppPopupRequest(any());

        service.onServiceDisconnected(mComponentNameMock);
        verifyServiceDisconnected(EXECUTED);
    }

    @Test
    public void REF_8420_UT_054_onServiceDisconnected_alreadyDisconnected() throws Exception {
        ServiceConnection service = captureOfServiceConnection();

        service.onServiceDisconnected(mComponentNameMock);
        verifyServiceDisconnected(NOT_EXECUTED);
    }

    /************************************ configurators ******************************************/

    private void setupIsmAsInterface() {
        mockStatic(IInfotainmentStateManagerService.Stub.class);
        when(IInfotainmentStateManagerService.Stub.asInterface(mIBinderMock)).
                thenReturn(mIInfotainmentStateManagerServiceMock);
    }

    private void bindToIsmService() {
        setupIsmAsInterface();

        ServiceConnection service = captureOfServiceConnection();
        service.onServiceConnected(mComponentNameMock, mIBinderMock);
    }

    private BroadcastReceiver captureOfBroadcastReceiver() {
        mFcaPowerModeServiceSpy.onCreate();
        verify(mFcaPowerModeServiceSpy).registerReceiver(mBroadcastReceiverCaptor.capture(),
                eq(mIntentFilterMock), eq(AppManagerConstants.PERMISSION_SAM_STATUS), eq(null));
        return mBroadcastReceiverCaptor.getValue();
    }

    private ServiceConnection captureOfServiceConnection() {
        mFcaPowerModeServiceSpy.onCreate();
        verify(mFcaPowerModeServiceSpy).bindService(any(),
                mServiceConnectionCaptor.capture(), eq(Context.BIND_AUTO_CREATE));
        return mServiceConnectionCaptor.getValue();
    }

    private ISystemStateListener captureOfSystemStateListener() throws Exception {
        bindToIsmService();

        verify(mIInfotainmentStateManagerServiceMock).subscribeSystemState(
                mISystemStateListenerCaptor.capture());
        return mISystemStateListenerCaptor.getValue();
    }

    private ISystemStateTransitionSecondAppPopupRequestListener capture2ndAppPopupRequestListener()
            throws Exception {
        bindToIsmService();

        verify(mIInfotainmentStateManagerServiceMock).
                subscribeSystemStateTransitionSecondAppPopupRequest(
                mISystemStateTransitionSecondAppPopupRequestListenerCaptore.capture());
        return mISystemStateTransitionSecondAppPopupRequestListenerCaptore.getValue();
    }

    private void setInternalStateForOnSystemStateChangeTest(ESystemState lastSystemState,
            int lastPopupState, int lastPopupTypeID, boolean isSuspended,
            boolean isTimerPopupCounts) {
        Whitebox.setInternalState(mFcaPowerModeServiceSpy,
                LAST_SYSTEM_STATE_FIELD_NAME, lastSystemState);
        Whitebox.setInternalState(mFcaPowerModeServiceSpy,
                LAST_POPUP_STATE_FIELD_NAME, lastPopupState);
        Whitebox.setInternalState(
                mFcaPowerModeServiceSpy, LAST_POPUP_TYPE_ID_FIELD_NAME, lastPopupTypeID);
        Whitebox.setInternalState(FcaPowerModeService.class, IS_SUSPENDED_FIELD_NAME, isSuspended);

        setInternalStateForTimerVars(mScheduledFutureMock, isTimerPopupCounts);
    }

    private void setInternalStateForTimerVars(ScheduledFuture popupHandler,
            boolean isTimerPopupCounts) {
        Whitebox.setInternalState(mFcaPowerModeServiceSpy, POPUP_HANDLER_FIELD_NAME, popupHandler);
        Whitebox.setInternalState(FcaPowerModeService.class,
                IS_TIMER_POPUP_COUNTS_FIELD_NAME, isTimerPopupCounts);
    }

    private void setupOnDestroy(ScheduledFuture popupHandler, boolean isTimerPopupCounts,
            ScheduledExecutorService threadPool) {
        setInternalStateForTimerVars(popupHandler, isTimerPopupCounts);
        Whitebox.setInternalState(FcaPowerModeService.class, THREAD_POOL_FIELD_NAME, threadPool);
    }

    private void setupOnReceive(boolean hasExtraReturn, boolean getBooleanExtraReturn) {
        when(mIntentMock.hasExtra(AppManagerConstants.EXTRA_SAM)).thenReturn(hasExtraReturn);
        when(mIntentMock.getBooleanExtra(AppManagerConstants.EXTRA_SAM, false)).
                thenReturn(getBooleanExtraReturn);
    }

    private void setupRegisterPowerStateChange(int lastPowerState, boolean registerReturn) {
        Whitebox.setInternalState(
                mFcaPowerModeServiceSpy, LAST_POWER_STATE_FIELD_NAME, lastPowerState);

        when(mFcaPowerStateCallbackListMock.register(any())).thenReturn(registerReturn);
    }

    private void setupRegisterPopupStateChange(int lastPopupState, int lastPopupTypeID,
            boolean registerReturn) {
        Whitebox.setInternalState(
                mFcaPowerModeServiceSpy, LAST_POPUP_STATE_FIELD_NAME, lastPopupState);
        Whitebox.setInternalState(
                mFcaPowerModeServiceSpy, LAST_POPUP_TYPE_ID_FIELD_NAME, lastPopupTypeID);

        when(mFcaPopupStateCallbackListMock.register(any())).thenReturn(registerReturn);
    }

    private void setupStartTimer() {
        mockStatic(Executors.class);
        PowerMockito.when(Executors.newSingleThreadScheduledExecutor()).
                thenReturn(mScheduledExecutorServiceMock);
        doAnswer(inv -> {
            Runnable r = (Runnable) inv.getArgument(0);
            r.run();
            return null;
        }).when(mScheduledExecutorServiceMock).schedule(any(Runnable.class), anyLong(), any());
    }

    private void setupStartTimerPopup() {
        doAnswer(inv -> {
            Runnable r = (Runnable)inv.getArgument(0);
            r.run();
            return null;
        }).when(mScheduledThreadPoolExecutorMock).schedule(any(Runnable.class), anyLong(), any());
    }

    private void setupCancelTimer(boolean isSuspended, int unprocessedCallbacksCount,
            boolean isTimerExpired, ScheduledExecutorService threadPool) {
        Whitebox.setInternalState(FcaPowerModeService.class, IS_SUSPENDED_FIELD_NAME, isSuspended);
        Whitebox.setInternalState(mFcaPowerModeServiceSpy,
                UNPROCESSED_CALLBACKS_COUNT_FIELD_NAME, unprocessedCallbacksCount);
        Whitebox.setInternalState(FcaPowerModeService.class,
                IS_TIMER_EXPIRED_FIELD_NAME, isTimerExpired);
        Whitebox.setInternalState(FcaPowerModeService.class, THREAD_POOL_FIELD_NAME, threadPool);
    }

    private void setupPopupStateBroadcasting() {
        when(mFcaPopupStateCallbackListMock.getRegisteredCallbackCount()).
                thenReturn(NUMBER_OF_LISTENERS);
        when(mFcaPopupStateCallbackListMock.getBroadcastItem(anyInt())).
                thenReturn(mIFcaPopupStateCallbackMock);
    }

    private void setupPowerStateBroadcasting() {
        when(mFcaPowerStateCallbackListMock.beginBroadcast()).thenReturn(NUMBER_OF_LISTENERS);
        when(mFcaPowerStateCallbackListMock.getRegisteredCallbackCount()).
                thenReturn(NUMBER_OF_LISTENERS);
        when(mFcaPowerStateCallbackListMock.getBroadcastItem(anyInt())).
                thenReturn(mIFcaPowerStateCallbackMock);
    }

    private IFcaPowerModeService.Stub getBinder() {
        Whitebox.setInternalState(mFcaPowerModeServiceSpy, SAM_STATUS_RECEIVED_FIELD_NAME, true);

        return (IFcaPowerModeService.Stub)mFcaPowerModeServiceSpy.onBind(mIntentMock);
    }

    /********************************** verifiers ************************************************/

    private void verifySetPopupState(int numInvokeOnPopupStateChange, int state,
            int numInvoke2ndAppPopupStatusChanged, ESecondAppPopupStatus status,
            int numInvokeCancelTimer) throws Exception {
        verify(mIFcaPopupStateCallbackMock, times(numInvokeOnPopupStateChange)).
                onPopupStateChange(POPUP_TYPE_ID, state);
        verify(mIInfotainmentStateManagerServiceMock, times(numInvoke2ndAppPopupStatusChanged)).
                secondAppPopupStatusChanged(status);
        verify(mScheduledFutureMock, times(numInvokeCancelTimer)).cancel(true);
    }

    private void verifyRequestSamStatus(int samRequestSent) {
        verify(mFcaPowerModeServiceSpy, times(samRequestSent)).sendBroadcast(mIntentMock);
    }

    private void verifyOnDestroy() {
        verifyStatic(MLog.class);
        MLog.terminate(FcaPowerModeServiceLog.FUNC_ID);

        verify(mFcaPowerModeServiceSpy).unregisterReceiver(any(BroadcastReceiver.class));
    }

    private void verifyOnReceive(boolean samStatus, boolean samStatusReceived) {
        assertEquals(Whitebox.getInternalState(mFcaPowerModeServiceSpy,
                SAM_STATUS_FIELD_NAME), samStatus);
        assertEquals(Whitebox.getInternalState(mFcaPowerModeServiceSpy,
                SAM_STATUS_RECEIVED_FIELD_NAME), samStatusReceived);
    }

    private void verifyServiceConnected(int numInvokeSubscribe, int numInvokeBlockTrans)
            throws Exception {
        verify(mIInfotainmentStateManagerServiceMock, times(numInvokeSubscribe)).
                subscribeSystemState(any());
        verify(mIInfotainmentStateManagerServiceMock, times(numInvokeBlockTrans)).
                subscribeSystemStateTransitionSecondAppPopupRequest(any());
    }

    private void verifyServiceDisconnected(int numInvokeUnsubscribe) throws Exception {
        verify(mIInfotainmentStateManagerServiceMock, times(numInvokeUnsubscribe)).
                unsubscribeSystemStateTransitionSecondAppPopupRequest(any());
    }

    private void verifyOnCreate() {
        verifyStatic(MLog.class);
        MLog.initialize(FcaPowerModeServiceLog.FUNC_ID, FcaPowerModeServiceLog.logMessageFormats);

        verify(mFcaPowerModeServiceSpy).bindService(
                eq(mIntentMock), any(ServiceConnection.class), eq(Context.BIND_AUTO_CREATE));
        verify(mFcaPowerModeServiceSpy).registerReceiver(any(BroadcastReceiver.class),
                eq(mIntentFilterMock), eq(AppManagerConstants.PERMISSION_SAM_STATUS), eq(null));
    }

    private void verifyCancelTimer(int numInvokeSendBroadcast, int numInvokeShutdownNow) {
        verify(mFcaPowerModeServiceSpy, times(numInvokeSendBroadcast)).sendBroadcast(mIntentMock);
        verify(mScheduledExecutorServiceMock, times(numInvokeShutdownNow)).shutdownNow();
    }

    private void verifyProcessPowerState(int numSendBroadcast, int numChangeState, int changeState,
            int numShutdownTreadPool) throws Exception {
        verify(mFcaPowerModeServiceSpy, times(numSendBroadcast)).sendBroadcast(mIntentMock);
        verify(mIFcaPowerStateCallbackMock, times(numChangeState)).
                onStateChange(changeState == USE_ANY_INT ? anyInt() : changeState);

        verify(mScheduledExecutorServiceMock, times(numShutdownTreadPool)).shutdownNow();
    }

    private void verifyProcessPopupState(int numIsmNotify, int numListenersNotify,
            int numCancelTimerPopup) throws Exception {
        verify(mIInfotainmentStateManagerServiceMock, times(numIsmNotify)).
                secondAppPopupStatusChanged(ESecondAppPopupStatus.INACTIVE);
        verify(mIFcaPopupStateCallbackMock, times(numListenersNotify)).
                onPopupStateChange(POPUP_TYPE_ID, IPowerModeManager.POPUP_STATE_INACTIVE);

        verify(mScheduledFutureMock, times(numCancelTimerPopup)).cancel(true);
    }

    private void verifyNotifyPowerButtonPressedOrDoorOpenedInTimed(int numCancelTimerPopup)
            throws Exception{
        verify(mIInfotainmentStateManagerServiceMock).
                secondAppPopupStatusChanged(ESecondAppPopupStatus.INACTIVE);

        verify(mScheduledFutureMock, times(numCancelTimerPopup)).cancel(true);
    }

    private void verifyCheckPermissionSamDisabled(String permission, String method) {
        verify(mFcaPowerModeServiceSpy).enforceCallingPermission(permission, method);
    }

    private void verifyCheckPermissionSamEnabled() {
        verify(mFcaPowerModeServiceSpy, never()).enforceCallingPermission(anyString(), anyString());
    }
}
