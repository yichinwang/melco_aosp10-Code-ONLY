/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcalockoutservice;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.eq;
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
import android.content.Context;
import android.content.ContextWrapper;
import android.content.ComponentName;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Binder;
import android.os.IBinder;
import android.os.RemoteException;
import android.os.RemoteCallbackList;

import com.fca.uconnectservice.AppManagerConstants;
import com.mitsubishielectric.ahu.appservice.fcalockoutserviceinterface.IFcaLockoutCallback;
import com.mitsubishielectric.ahu.appservice.fcalockoutserviceinterface.IFcaLockoutService;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.DdControlServiceManager;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.IJudgmentListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.lib.utillib.connections.ESMServiceConnector;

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

@RunWith(PowerMockRunner.class)
@PrepareForTest({MLog.class, Binder.class, ContextWrapper.class, FcaLockoutService.class,
        ComponentName.class, DdControlServiceManager.class})
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class FcaLockoutServiceTest {

    private final String CONTEXT_FIELD_NAME = "mContext";
    private final String SAM_STATUS_FIELD_NAME = "mSamStatus";
    private final String SAM_STATUS_RECEIVED_FIELD_NAME = "mSamStatusReceived";

    private final String EMPTY_STRING = "";

    @Mock private Context mContextMock;
    @Mock private Intent mIntentMock;
    @Mock private IBinder mIBinderMock;
    @Mock private ESMServiceConnector mESMServiceConnectorMock;
    @Mock private DdControlServiceManager mDdControlServiceManagerMock;
    @Mock private ComponentName mComponentNameMock;
    @Mock private IntentFilter mIntentFilterMock;
    @Mock private IFcaLockoutCallback mIFcaLockoutCallbackMock;
    @Mock private RemoteCallbackList mRemoteCallbackListMock;

    @Captor private ArgumentCaptor<BroadcastReceiver> mBroadcastReceiverCaptor;
    @Captor private ArgumentCaptor<IJudgmentListener> mIJudgmentListenerCaptor;

    private FcaLockoutService mFcaLockoutService;

    @Before
    public void setup() throws Exception {
        PowerMockito.suppress(MemberMatcher.constructorsDeclaredIn(Binder.class));
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(ContextWrapper.class));

        mockStatic(MLog.class);
        mockStatic(DdControlServiceManager.class);

        when(DdControlServiceManager.getInstance()).thenReturn(mDdControlServiceManagerMock);

        whenNew(Intent.class).withAnyArguments().thenReturn(mIntentMock);
        whenNew(IntentFilter.class).withAnyArguments().thenReturn(mIntentFilterMock);
        whenNew(ESMServiceConnector.class).withAnyArguments().thenReturn(mESMServiceConnectorMock);
        whenNew(RemoteCallbackList.class).withAnyArguments().thenReturn(mRemoteCallbackListMock);

        mFcaLockoutService = new FcaLockoutService();
    }

    private void verifyOnBind(int samRequestSent) {
        verifyStatic(MLog.class);
        MLog.i(FcaLockoutServiceLog.FUNC_ID, FcaLockoutServiceLog.LOG_ID_ON_BIND);
        verifyStatic(MLog.class, times(samRequestSent));
        MLog.i(FcaLockoutServiceLog.FUNC_ID, FcaLockoutServiceLog.LOG_ID_SAM_REQUEST_SENT);
    }

    private void verifyOnDestroy() {
        verifyStatic(MLog.class);
        MLog.i(FcaLockoutServiceLog.FUNC_ID, FcaLockoutServiceLog.LOG_ID_ON_DESTROY);
        verifyStatic(MLog.class);
        MLog.terminate(FcaLockoutServiceLog.FUNC_ID);

        verify(mESMServiceConnectorMock).disconnectFromService();
    }

    private void verifySamStatusLogging(int samEnable, int samDisable) {
        verifyStatic(MLog.class, times(samEnable));
        MLog.i(FcaLockoutServiceLog.FUNC_ID, FcaLockoutServiceLog.LOG_ID_SAM_ENABLED);
        verifyStatic(MLog.class, times(samDisable));
        MLog.i(FcaLockoutServiceLog.FUNC_ID, FcaLockoutServiceLog.LOG_ID_SAM_DISABLED);
    }

    private BroadcastReceiver captureOfBroadcastReceiver() {
        FcaLockoutService serviceSpy = spy(mFcaLockoutService);
        serviceSpy.onCreate();
        verify(serviceSpy).registerReceiver(mBroadcastReceiverCaptor.capture(),
                eq(mIntentFilterMock), eq(AppManagerConstants.PERMISSION_SAM_STATUS), eq(null));
        return mBroadcastReceiverCaptor.getValue();
    }

    private IJudgmentListener captureOfIJudgmentListener() throws Exception {
        when(mComponentNameMock .getClassName()).
                thenReturn(Const.DRIVER_DISTRACTION_CONTROL_SERVICE);
        mFcaLockoutService.initManager(mComponentNameMock, mIBinderMock);

        verify(mDdControlServiceManagerMock).subscribe(any(), mIJudgmentListenerCaptor.capture());
        return mIJudgmentListenerCaptor.getValue();
    }

    private void setupCallbackBroadcasting() {
        when(mRemoteCallbackListMock.beginBroadcast()).thenReturn(1);
        when(mRemoteCallbackListMock.getBroadcastItem(anyInt())).
                thenReturn(mIFcaLockoutCallbackMock);
    }

    private IFcaLockoutService.Stub getBinder() {
        Whitebox.setInternalState(mFcaLockoutService, SAM_STATUS_RECEIVED_FIELD_NAME, true);
        return (IFcaLockoutService.Stub)mFcaLockoutService.onBind(mIntentMock);
    }

    @Test
    public void REF_8426_UT_001_onBind() {
        Whitebox.setInternalState(mFcaLockoutService, CONTEXT_FIELD_NAME, mContextMock);

        assertNotNull(mFcaLockoutService.onBind(mIntentMock));

        verifyOnBind(1);
    }

    @Test
    public void REF_8426_UT_002_onBind_samStatusReceived() {
        Whitebox.setInternalState(mFcaLockoutService, SAM_STATUS_RECEIVED_FIELD_NAME, true);

        assertNotNull(mFcaLockoutService.onBind(mIntentMock));

        verifyOnBind(0);
    }

    @Test
    public void REF_8426_UT_003_onBind_contextIsNull() {
        assertNotNull(mFcaLockoutService.onBind(mIntentMock));

        verifyOnBind(0);
    }

    @Test
    public void REF_8426_UT_004_onStartCommand() {
        assertEquals(mFcaLockoutService.onStartCommand(mIntentMock, Service.START_FLAG_RETRY, 0),
                Service.START_STICKY);

        verifyStatic(MLog.class);
        MLog.i(FcaLockoutServiceLog.FUNC_ID,
                FcaLockoutServiceLog.LOG_ID_ON_START_COMMAND, Service.START_FLAG_RETRY);
    }

    @Test
    public void REF_8426_UT_005_onCreate() {
        mFcaLockoutService.onCreate();

        verifyStatic(MLog.class);
        MLog.initialize(FcaLockoutServiceLog.FUNC_ID, FcaLockoutServiceLog.logMessageFormats);
        verifyStatic(MLog.class);
        MLog.i(FcaLockoutServiceLog.FUNC_ID, FcaLockoutServiceLog.LOG_ID_ON_CREATE);

        verify(mESMServiceConnectorMock).connectToService();
    }

    @Test
    public void REF_8426_UT_006_onDestroy_sucessUnsubscribe() throws Exception {
        when(mESMServiceConnectorMock.isConnectionValid()).thenReturn(true);

        mFcaLockoutService.onDestroy();

        verifyOnDestroy();
        verify(mDdControlServiceManagerMock).unsubscribe(any(), any());
    }

    @Test
    public void REF_8426_UT_007_onDestroy_invalidConnection() throws Exception {
        when(mESMServiceConnectorMock.isConnectionValid()).thenReturn(false);

        mFcaLockoutService.onDestroy();

        verifyOnDestroy();
        verifyStatic(MLog.class);
        MLog.w(FcaLockoutServiceLog.FUNC_ID,
                FcaLockoutServiceLog.LOG_ID_DB_CONTROL_IS_NOT_INITIALIZED);
    }

    @Test
    public void REF_8426_UT_008_onDestroy_unsubscribeThrowRemoteException() throws Exception {
        when(mESMServiceConnectorMock.isConnectionValid()).thenReturn(true);
        doThrow(RemoteException.class).when(mDdControlServiceManagerMock).unsubscribe(any(), any());

        mFcaLockoutService.onDestroy();

        verifyOnDestroy();
        verifyStatic(MLog.class);
        MLog.w(FcaLockoutServiceLog.FUNC_ID, FcaLockoutServiceLog.LOG_ID_ON_REMOTE_EXCEPTION);
    }

    @Test
    public void REF_8426_UT_009_initManager_success() throws Exception {
        when(mComponentNameMock .getClassName()).
                thenReturn(Const.DRIVER_DISTRACTION_CONTROL_SERVICE);

        assertTrue(mFcaLockoutService.initManager(mComponentNameMock, mIBinderMock));
    }

    @Test
    public void REF_8426_UT_010_initManager_throwIllegalStateException() throws Exception {
        when(mComponentNameMock .getClassName()).
                thenReturn(Const.DRIVER_DISTRACTION_CONTROL_SERVICE);
        doThrow(IllegalStateException.class).when(mDdControlServiceManagerMock).
                subscribe(any(), any());

        assertFalse(mFcaLockoutService.initManager(mComponentNameMock, mIBinderMock));

        verifyStatic(MLog.class);
        MLog.e(FcaLockoutServiceLog.FUNC_ID, FcaLockoutServiceLog.LOG_ID_ESM_GET_SERVICE_FAIL);
    }

    @Test
    public void REF_8426_UT_011_initManager_throwRemoteException() throws Exception {
        when(mComponentNameMock .getClassName()).
                thenReturn(Const.DRIVER_DISTRACTION_CONTROL_SERVICE);
        doThrow(RemoteException.class).when(mDdControlServiceManagerMock).subscribe(any(), any());

        assertFalse(mFcaLockoutService.initManager(mComponentNameMock, mIBinderMock));

        verifyStatic(MLog.class);
        MLog.e(FcaLockoutServiceLog.FUNC_ID, FcaLockoutServiceLog.LOG_ID_ON_REMOTE_EXCEPTION);
    }

    @Test
    public void REF_8426_UT_012_initManager_unknownClassName() throws Exception {
        when(mComponentNameMock .getClassName()).thenReturn(EMPTY_STRING);

        assertFalse(mFcaLockoutService.initManager(mComponentNameMock, mIBinderMock));

        verifyStatic(MLog.class);
        MLog.w(FcaLockoutServiceLog.FUNC_ID,
                FcaLockoutServiceLog.LOG_ID_UPDATE_BINDER_UNKNOWN_CLASS_NAME, EMPTY_STRING);
    }

    @Test
    public void REF_8426_UT_013_uninitManager() throws Exception {
        when(mComponentNameMock .getClassName()).
                thenReturn(Const.DRIVER_DISTRACTION_CONTROL_SERVICE);

        assertTrue(mFcaLockoutService.uninitManager(mComponentNameMock));
    }

    @Test
    public void REF_8426_UT_014_onReceive_hasExtra_samEnabled() throws Exception {
        BroadcastReceiver receiver = captureOfBroadcastReceiver();

        when(mIntentMock.hasExtra(AppManagerConstants.EXTRA_SAM)).thenReturn(true);
        when(mIntentMock.getBooleanExtra(AppManagerConstants.EXTRA_SAM, false)).thenReturn(true);

        receiver.onReceive(mContextMock, mIntentMock);

        verifySamStatusLogging(1, 0);
    }

    @Test
    public void REF_8426_UT_015_onReceive_hasExtra_samDisabled() throws Exception {
        BroadcastReceiver receiver = captureOfBroadcastReceiver();

        when(mIntentMock.hasExtra(AppManagerConstants.EXTRA_SAM)).thenReturn(true);
        when(mIntentMock.getBooleanExtra(AppManagerConstants.EXTRA_SAM, false)).thenReturn(false);

        receiver.onReceive(mContextMock, mIntentMock);

        verifySamStatusLogging(0, 1);
    }

    @Test
    public void REF_8426_UT_016_onReceive_hasNotExtra() throws Exception {
        BroadcastReceiver receiver = captureOfBroadcastReceiver();

        when(mIntentMock.hasExtra(AppManagerConstants.EXTRA_SAM)).thenReturn(false);

        receiver.onReceive(mContextMock, mIntentMock);

        verifySamStatusLogging(0, 0);
    }

    @Test
    public void REF_8426_UT_017_onReceive_intentNull() throws Exception {
        BroadcastReceiver receiver = captureOfBroadcastReceiver();

        receiver.onReceive(null, null);

        verifySamStatusLogging(0, 0);
    }

    @Test
    public void REF_8426_UT_018_onStateChanged_type4_stateNotRestricted() throws Exception {
        IJudgmentListener callback = captureOfIJudgmentListener();

        setupCallbackBroadcasting();

        callback.onStateChanged(EJudgmentType.Type4, ERestrictionState.NOT_RESTRICTED);

        verify(mIFcaLockoutCallbackMock).onLockoutStateChange(false);
    }

    @Test
    public void REF_8426_UT_019_onStateChanged_type4_stateRestricted() throws Exception {
        IJudgmentListener callback = captureOfIJudgmentListener();

        setupCallbackBroadcasting();

        callback.onStateChanged(EJudgmentType.Type4, ERestrictionState.RESTRICTED);

        verify(mIFcaLockoutCallbackMock).onLockoutStateChange(true);
    }

    @Test
    public void REF_8426_UT_020_onStateChanged_throwRemoteException() throws Exception {
        IJudgmentListener callback = captureOfIJudgmentListener();

        setupCallbackBroadcasting();
        doThrow(RemoteException.class).when(mIFcaLockoutCallbackMock).onLockoutStateChange(true);

        callback.onStateChanged(EJudgmentType.Type4, ERestrictionState.RESTRICTED);

        verifyStatic(MLog.class);
        MLog.w(FcaLockoutServiceLog.FUNC_ID, FcaLockoutServiceLog.LOG_ID_ON_REMOTE_EXCEPTION);
    }

    @Test
    public void REF_8426_UT_021_onStateChanged_type7_stateRestricted() throws Exception {
        IJudgmentListener callback = captureOfIJudgmentListener();

        setupCallbackBroadcasting();

        callback.onStateChanged(EJudgmentType.Type7, ERestrictionState.RESTRICTED);

        verify(mIFcaLockoutCallbackMock, never()).onLockoutStateChange(true);
        verify(mIFcaLockoutCallbackMock, never()).onLockoutStateChange(false);
    }

    @Test
    public void REF_8426_UT_022_getLockoutState_stateNotRestricted() throws Exception {
        IFcaLockoutService.Stub binder = getBinder();

        when(mESMServiceConnectorMock.isConnectionValid()).thenReturn(true);
        when(mDdControlServiceManagerMock.getJudgmentState(EJudgmentType.Type4)).
                thenReturn(ERestrictionState.NOT_RESTRICTED);

        assertFalse(binder.getLockoutState());
    }

    @Test
    public void REF_8426_UT_023_getLockoutState_stateRestricted() throws Exception {
        IFcaLockoutService.Stub binder = getBinder();

        when(mESMServiceConnectorMock.isConnectionValid()).thenReturn(true);
        when(mDdControlServiceManagerMock.getJudgmentState(EJudgmentType.Type4)).
                thenReturn(ERestrictionState.RESTRICTED);

        assertTrue(binder.getLockoutState());
    }

    @Test
    public void REF_8426_UT_024_getLockoutState_throwRemoteException() throws Exception {
        IFcaLockoutService.Stub binder = getBinder();

        when(mESMServiceConnectorMock.isConnectionValid()).thenReturn(true);
        doThrow(RemoteException.class).when(mDdControlServiceManagerMock).
                getJudgmentState(EJudgmentType.Type4);

        assertFalse(binder.getLockoutState());

        verifyStatic(MLog.class);
        MLog.w(FcaLockoutServiceLog.FUNC_ID, FcaLockoutServiceLog.LOG_ID_ON_REMOTE_EXCEPTION);
    }

    @Test
    public void REF_8426_UT_025_getLockoutState_invalidConnection() throws Exception {
        IFcaLockoutService.Stub binder = getBinder();

        when(mESMServiceConnectorMock.isConnectionValid()).thenReturn(false);

        assertFalse(binder.getLockoutState());

        verifyStatic(MLog.class);
        MLog.w(FcaLockoutServiceLog.FUNC_ID,
                FcaLockoutServiceLog.LOG_ID_DB_CONTROL_IS_NOT_INITIALIZED);
    }

    @Test
    public void REF_8426_UT_026_registerLockoutListener_validConnection() throws Exception {
        IFcaLockoutService.Stub binder = getBinder();

        when(mESMServiceConnectorMock.isConnectionValid()).thenReturn(true);

        binder.registerLockoutListener(mIFcaLockoutCallbackMock);

        verify(mRemoteCallbackListMock).register(mIFcaLockoutCallbackMock);
    }

    @Test
    public void REF_8426_UT_027_registerLockoutListener_invalidConnection() throws Exception {
        IFcaLockoutService.Stub binder = getBinder();

        when(mESMServiceConnectorMock.isConnectionValid()).thenReturn(false);

        binder.registerLockoutListener(mIFcaLockoutCallbackMock);

        verify(mRemoteCallbackListMock, never()).register(mIFcaLockoutCallbackMock);
    }

    @Test
    public void REF_8426_UT_028_unregisterLockoutListener() throws Exception {
        Whitebox.setInternalState(mFcaLockoutService, SAM_STATUS_FIELD_NAME, true);
        IFcaLockoutService.Stub binder = getBinder();

        binder.unregisterLockoutListener(mIFcaLockoutCallbackMock);

        verify(mRemoteCallbackListMock).unregister(mIFcaLockoutCallbackMock);
    }
}
