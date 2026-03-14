/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcafrontcameraservice;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.eq;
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
import android.os.RemoteException;
import android.os.RemoteCallbackList;

import com.fca.uconnectservice.AppManagerConstants;
import com.mitsubishielectric.ahu.appservice.fcafrontcameraservice.FcaFrontCameraServiceLog.MLog;
import com.mitsubishielectric.ahu.appservice.fcafrontcameraserviceinterface.IFcaFrontCameraService;
import com.mitsubishielectric.ahu.appservice.fcafrontcameraserviceinterface.IFcaIFrontCameraFailCallback;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.IFrontCameraListenerAidl;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.IFrontCameraManagerAidl;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.IRvcAppServiceCameraInterface;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.NormalRvcServiceInterface;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.NormalRvcServiceInterface.IServiceConnectionCallback;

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
@PrepareForTest({MLog.class, Binder.class, ContextWrapper.class, FcaFrontCameraService.class,
        ComponentName.class})
@SuppressStaticInitializationFor("com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog")
public class FcaFrontCameraServiceTest {

    private final String SAM_STATUS_RECEIVED_FIELD_NAME = "mSamStatusReceived";
    private final String CONTEXT_FIELD_NAME = "mContext";
    private final String CAMERA_LISTENER_REGISTERED_FIELD_NAME = "mCameraListenerRegistered";
    private final String SAM_STATUS_FIELD_NAME = "mSamStatus";

    @Mock private Intent mIntentMock;
    @Mock private IBinder mIBinderMock;
    @Mock private Context mContextMock;
    @Mock private IntentFilter mIntentFilterMock;
    @Mock private ComponentName mComponentNameMock;
    @Mock private NormalRvcServiceInterface mNormalRvcServiceInterfaceMock;
    @Mock private IRvcAppServiceCameraInterface mIRvcAppServiceCameraInterfaceMock;
    @Mock private IFrontCameraManagerAidl mIFrontCameraManagerAidlMock;
    @Mock private RemoteCallbackList mRemoteCallbackListMock;
    @Mock private IFcaIFrontCameraFailCallback mIFcaIFrontCameraFailCallbackMock;

    @Captor private ArgumentCaptor<IServiceConnectionCallback> mIServiceConnectionCallbackCaptor;
    @Captor private ArgumentCaptor<IFrontCameraListenerAidl> mIFrontCameraListenerAidlCaptor;
    @Captor private ArgumentCaptor<BroadcastReceiver> mBroadcastReceiverCaptor;

    private FcaFrontCameraService mFcaFrontCameraService;
    private FcaFrontCameraService mFcaFrontCameraServiceSpy;

    @Before
    public void setup() throws Exception {
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(Binder.class));
        PowerMockito.suppress(MemberMatcher.methodsDeclaredIn(ContextWrapper.class));

        mockStatic(MLog.class);

        whenNew(Intent.class).withAnyArguments().thenReturn(mIntentMock);
        whenNew(IntentFilter.class).withAnyArguments().thenReturn(mIntentFilterMock);
        whenNew(RemoteCallbackList.class).withAnyArguments().thenReturn(mRemoteCallbackListMock);
        whenNew(NormalRvcServiceInterface.class).withAnyArguments().
                thenReturn(mNormalRvcServiceInterfaceMock);

        mFcaFrontCameraService = new FcaFrontCameraService();
        mFcaFrontCameraServiceSpy = spy(mFcaFrontCameraService);
    }

    private void verifyOnBind(int numInvokeSendBroadcast) {
        verifyStatic(MLog.class);
        MLog.i(FcaFrontCameraServiceLog.FUNC_ID,
                FcaFrontCameraServiceLog.LOG_ID_ON_BIND);
        verify(mFcaFrontCameraServiceSpy, times(numInvokeSendBroadcast)).sendBroadcast(mIntentMock);
    }

    private IServiceConnectionCallback captureServiceConnectionCallback() {
        mFcaFrontCameraService.onCreate();
        verify(mNormalRvcServiceInterfaceMock).
                setServiceConnectionCallback(mIServiceConnectionCallbackCaptor.capture());
        return mIServiceConnectionCallbackCaptor.getValue();
    }

    private IFrontCameraListenerAidl captureIFrontCameraListenerAidl() throws Exception {
        registerCameraListener();

        verify(mIFrontCameraManagerAidlMock).
                subscribeCameraStatus(mIFrontCameraListenerAidlCaptor.capture());

        return mIFrontCameraListenerAidlCaptor.getValue();
    }

    private void setupCallbackBroadcasting() {
        when(mRemoteCallbackListMock.beginBroadcast()).thenReturn(1);
        when(mRemoteCallbackListMock.getBroadcastItem(anyInt())).thenReturn(
                mIFcaIFrontCameraFailCallbackMock);
    }

    private void verifySamStatusLogging(int samEnable, int samDisable) {
        verifyStatic(MLog.class, times(samEnable));
        MLog.i(FcaFrontCameraServiceLog.FUNC_ID, FcaFrontCameraServiceLog.LOG_ID_SAM_ENABLED);
        verifyStatic(MLog.class, times(samDisable));
        MLog.i(FcaFrontCameraServiceLog.FUNC_ID, FcaFrontCameraServiceLog.LOG_ID_SAM_DISABLED);
    }

    private BroadcastReceiver captureOfBroadcastReceiver() {
        FcaFrontCameraService serviceSpy = spy(mFcaFrontCameraService);
        serviceSpy.onCreate();
        verify(serviceSpy).registerReceiver(mBroadcastReceiverCaptor.capture(),
                eq(mIntentFilterMock), eq(AppManagerConstants.PERMISSION_SAM_STATUS), eq(null));
        return mBroadcastReceiverCaptor.getValue();
    }

    private void registerCameraListener() throws Exception {
        IServiceConnectionCallback callback = captureServiceConnectionCallback();

        when(mNormalRvcServiceInterfaceMock.getCameraInterface()).
                thenReturn(mIRvcAppServiceCameraInterfaceMock);
        when(mIRvcAppServiceCameraInterfaceMock.getFrontCameraManager()).
                thenReturn(mIFrontCameraManagerAidlMock);
        when(mIFrontCameraManagerAidlMock.subscribeCameraStatus(any())).thenReturn(true);

        callback.onServiceConnected(mComponentNameMock, mIBinderMock);
    }

    private void verifyActivateFrontCameraFailed() throws Exception {
        verifyStatic(MLog.class);
        MLog.w(FcaFrontCameraServiceLog.FUNC_ID,
                FcaFrontCameraServiceLog.LOG_ID_ACTIVATE_FRONT_CAMERA_FAILED);
        verify(mIFcaIFrontCameraFailCallbackMock).onActivateFrontCameraFailed();
    }

    private void verifyRegisterCameraChange(int numLogReg, int numLogNotReg) {
        verifyStatic(MLog.class, times(numLogReg));
        MLog.i(FcaFrontCameraServiceLog.FUNC_ID,
                FcaFrontCameraServiceLog.LOG_ID_FCA_CALLBACK_REGISTERED);
        verifyStatic(MLog.class, times(numLogNotReg));
        MLog.e(FcaFrontCameraServiceLog.FUNC_ID,
                FcaFrontCameraServiceLog.LOG_ID_FCA_CALLBACK_NOT_REGISTERED);
    }

    private void verifyUnregisterCameraChange(int numLogUnreg, int numLogNotUnreg) {
        verifyStatic(MLog.class, times(numLogUnreg));
        MLog.i(FcaFrontCameraServiceLog.FUNC_ID,
                FcaFrontCameraServiceLog.LOG_ID_FCA_CALLBACK_UNREGISTERED);
        verifyStatic(MLog.class, times(numLogNotUnreg));
        MLog.w(FcaFrontCameraServiceLog.FUNC_ID,
                FcaFrontCameraServiceLog.LOG_ID_FCA_CALLBACK_NOT_UNREGISTERED);
    }

    @Test
    public void REF_8465_UT_001_onBind_samStatusNotReceived_contextNonNull() {
        Whitebox.setInternalState(mFcaFrontCameraServiceSpy, CONTEXT_FIELD_NAME, mContextMock);

        assertNotNull(mFcaFrontCameraServiceSpy.onBind(mIntentMock));

        verifyOnBind(1);
    }

    @Test
    public void REF_8465_UT_002_onBind_samStatusNotReceived_contextNull() {
        Whitebox.setInternalState(mFcaFrontCameraServiceSpy, CONTEXT_FIELD_NAME, (Context)null);

        assertNotNull(mFcaFrontCameraServiceSpy.onBind(mIntentMock));

        verifyOnBind(0);
    }

    @Test
    public void REF_8465_UT_003_onBind_samStatusReceived() {
        Whitebox.setInternalState(mFcaFrontCameraServiceSpy, SAM_STATUS_RECEIVED_FIELD_NAME, true);

        assertNotNull(mFcaFrontCameraServiceSpy.onBind(mIntentMock));

        verifyOnBind(0);
    }

    @Test
    public void REF_8465_UT_004_onStartCommand() {
        assertEquals(mFcaFrontCameraService.onStartCommand(mIntentMock, Service.START_STICKY, 0),
                Service.START_STICKY);

        verifyStatic(MLog.class);
        MLog.i(FcaFrontCameraServiceLog.FUNC_ID,
                FcaFrontCameraServiceLog.LOG_ID_ON_START_COMMAND, Service.START_STICKY);
    }

    @Test
    public void REF_8465_UT_005_onCreate() {
        mFcaFrontCameraService.onCreate();

        verifyStatic(MLog.class);
        MLog.initialize(FcaFrontCameraServiceLog.FUNC_ID,
                FcaFrontCameraServiceLog.logMessageFormats);
        verifyStatic(MLog.class);
        MLog.i(FcaFrontCameraServiceLog.FUNC_ID, FcaFrontCameraServiceLog.LOG_ID_ON_CREATE);

        verify(mNormalRvcServiceInterfaceMock).bindRvcAppService();
    }

    @Test
    public void REF_8465_UT_006_onDestroy_normalFrontCameraManagerAidlNotInit() {
        mFcaFrontCameraService.onCreate();

        mFcaFrontCameraService.onDestroy();

        verifyStatic(MLog.class);
        MLog.i(FcaFrontCameraServiceLog.FUNC_ID, FcaFrontCameraServiceLog.LOG_ID_ON_DESTROY);
        verifyStatic(MLog.class);
        MLog.terminate(FcaFrontCameraServiceLog.FUNC_ID);

        verify(mNormalRvcServiceInterfaceMock).unbindRvcAppService();
    }

    @Test
    public void REF_8465_UT_007_onServiceConnected_success() throws Exception {
        registerCameraListener();

        verifyStatic(MLog.class);
        MLog.i(FcaFrontCameraServiceLog.FUNC_ID,
                FcaFrontCameraServiceLog.LOG_ID_NC_LISTENER_REGISTERED);
    }

    @Test
    public void REF_8465_UT_008_onServiceConnected_subscribeCameraStatusThrowRemoteException()
            throws Exception {
        IServiceConnectionCallback callback = captureServiceConnectionCallback();

        when(mNormalRvcServiceInterfaceMock.getCameraInterface()).
                thenReturn(mIRvcAppServiceCameraInterfaceMock);
        when(mIRvcAppServiceCameraInterfaceMock.getFrontCameraManager()).
                thenReturn(mIFrontCameraManagerAidlMock);
        doThrow(RemoteException.class).when(mIFrontCameraManagerAidlMock).
                subscribeCameraStatus(any());

        callback.onServiceConnected(mComponentNameMock, mIBinderMock);

        verifyStatic(MLog.class);
        MLog.e(FcaFrontCameraServiceLog.FUNC_ID,
                FcaFrontCameraServiceLog.LOG_ID_NC_REGISTER_LISTENER_REMOTE_EXCEPTION);
        verifyStatic(MLog.class);
        MLog.i(FcaFrontCameraServiceLog.FUNC_ID,
                FcaFrontCameraServiceLog.LOG_ID_NC_LISTENER_NOT_REGISTERED);
    }

    @Test
    public void REF_8465_UT_009_onServiceConnected_listenerAlreadyRegistered() throws Exception {
        IServiceConnectionCallback callback = captureServiceConnectionCallback();

        Whitebox.setInternalState(
            mFcaFrontCameraService, CAMERA_LISTENER_REGISTERED_FIELD_NAME, true);

        when(mNormalRvcServiceInterfaceMock.getCameraInterface()).
                thenReturn(mIRvcAppServiceCameraInterfaceMock);
        when(mIRvcAppServiceCameraInterfaceMock.getFrontCameraManager()).
                thenReturn(mIFrontCameraManagerAidlMock);

        callback.onServiceConnected(mComponentNameMock, mIBinderMock);

        verifyStatic(MLog.class);
        MLog.i(FcaFrontCameraServiceLog.FUNC_ID,
                FcaFrontCameraServiceLog.LOG_ID_NC_LISTENER_ALREADY_REGISTERED);
        verifyStatic(MLog.class);
        MLog.i(FcaFrontCameraServiceLog.FUNC_ID,
                FcaFrontCameraServiceLog.LOG_ID_NC_LISTENER_REGISTERED);
    }

    @Test
    public void REF_8465_UT_010_onServiceConnected_getFrontCameraManagerThrowRemoteException()
            throws Exception {
        IServiceConnectionCallback callback = captureServiceConnectionCallback();

        when(mNormalRvcServiceInterfaceMock.getCameraInterface()).
                thenReturn(mIRvcAppServiceCameraInterfaceMock);
        doThrow(RemoteException.class).when(mIRvcAppServiceCameraInterfaceMock).
                getFrontCameraManager();

        callback.onServiceConnected(mComponentNameMock, mIBinderMock);

        verifyStatic(MLog.class);
        MLog.e(FcaFrontCameraServiceLog.FUNC_ID,
                FcaFrontCameraServiceLog.LOG_ID_NC_MANAGER_NOT_OBTAINED_REM_EXCEPTION);
    }

    @Test
    public void REF_8465_UT_011_onServiceConnected_frontCameraManagerIsNull() throws Exception {
        IServiceConnectionCallback callback = captureServiceConnectionCallback();

        when(mNormalRvcServiceInterfaceMock.getCameraInterface()).
                thenReturn(mIRvcAppServiceCameraInterfaceMock);
        when(mIRvcAppServiceCameraInterfaceMock.getFrontCameraManager()).thenReturn(null);

        callback.onServiceConnected(mComponentNameMock, mIBinderMock);

        verifyStatic(MLog.class);
        MLog.w(FcaFrontCameraServiceLog.FUNC_ID,
                FcaFrontCameraServiceLog.LOG_ID_NC_MANAGER_IS_NULL);
        verifyStatic(MLog.class);
        MLog.i(FcaFrontCameraServiceLog.FUNC_ID,
                FcaFrontCameraServiceLog.LOG_ID_NC_LISTENER_NOT_REGISTERED);
    }

    @Test
    public void REF_8465_UT_012_onServiceConnected_cameraInterfaceNull() throws Exception {
        IServiceConnectionCallback callback = captureServiceConnectionCallback();

        when(mNormalRvcServiceInterfaceMock.getCameraInterface()).thenReturn(null);

        callback.onServiceConnected(mComponentNameMock, mIBinderMock);

        verifyStatic(MLog.class);
        MLog.e(FcaFrontCameraServiceLog.FUNC_ID, FcaFrontCameraServiceLog.LOG_ID_NC_INTERFACE_NULL);
    }

    @Test
    public void REF_8465_UT_013_onServiceDisconnected() throws Exception {
        IServiceConnectionCallback callback = captureServiceConnectionCallback();

        callback.onServiceDisconnected(mComponentNameMock);

        verifyStatic(MLog.class);
        MLog.w(FcaFrontCameraServiceLog.FUNC_ID,
                FcaFrontCameraServiceLog.LOG_ID_NC_SERVICE_DISCONNECTED);
    }

    @Test
    public void REF_8465_UT_014_onCameraStatusChanged() throws Exception {
        IFrontCameraListenerAidl callback = captureIFrontCameraListenerAidl();

        setupCallbackBroadcasting();

        callback.onCameraStatusChanged(false);

        verify(mIFcaIFrontCameraFailCallbackMock).onActivateFrontCameraFailed();
    }

    @Test
    public void REF_8465_UT_015_onCameraStatusChanged_onActivateFrontCameraFailedThrowException()
            throws Exception {
        IFrontCameraListenerAidl callback = captureIFrontCameraListenerAidl();

        setupCallbackBroadcasting();
        doThrow(RemoteException.class).when(mIFcaIFrontCameraFailCallbackMock).
                onActivateFrontCameraFailed();

        callback.onCameraStatusChanged(false);

        verifyStatic(MLog.class);
        MLog.i(FcaFrontCameraServiceLog.FUNC_ID,
                FcaFrontCameraServiceLog.LOG_ID_NOTIFY_CAMERA_FAILED_REMOTE_EXCEPTION);
    }

    @Test
    public void REF_8465_UT_016_onCameraStatusChanged_statusTrue() throws Exception {
        IFrontCameraListenerAidl callback = captureIFrontCameraListenerAidl();

        callback.onCameraStatusChanged(true);

        verifyStatic(MLog.class, never());
        MLog.i(eq(FcaFrontCameraServiceLog.FUNC_ID),
                eq(FcaFrontCameraServiceLog.LOG_ID_NOTIFY_CAMERA_FAILED), anyInt());
    }

    @Test
    public void REF_8465_UT_017_unregisterCameraListener_true() throws Exception {
        registerCameraListener();

        when(mIFrontCameraManagerAidlMock.unsubscribeCameraStatus(any())).thenReturn(true);

        mFcaFrontCameraService.onDestroy();

        assertEquals(Whitebox.getInternalState(mFcaFrontCameraService,
                CAMERA_LISTENER_REGISTERED_FIELD_NAME), false);
    }

    @Test
    public void REF_8465_UT_018_unregisterCameraListener_false() throws Exception {
        registerCameraListener();

        when(mIFrontCameraManagerAidlMock.unsubscribeCameraStatus(any())).thenReturn(false);

        mFcaFrontCameraService.onDestroy();

        assertEquals(Whitebox.getInternalState(mFcaFrontCameraService,
                CAMERA_LISTENER_REGISTERED_FIELD_NAME), true);
    }

    @Test
    public void REF_8465_UT_019_unregisterCameraListener_throwRemoteException() throws Exception {
        registerCameraListener();

        doThrow(RemoteException.class).when(mIFrontCameraManagerAidlMock).
                unsubscribeCameraStatus(any());

        mFcaFrontCameraService.onDestroy();

        assertEquals(Whitebox.getInternalState(mFcaFrontCameraService,
                CAMERA_LISTENER_REGISTERED_FIELD_NAME), true);

        verifyStatic(MLog.class);
        MLog.e(FcaFrontCameraServiceLog.FUNC_ID,
                FcaFrontCameraServiceLog.LOG_ID_NC_UNREGISTER_LISTENER_REMOTE_EXCEPTION);
    }

    @Test
    public void REF_8465_UT_020_unregisterCameraListener_alreadyUnregistered() throws Exception {
        IServiceConnectionCallback callback = captureServiceConnectionCallback();
        when(mNormalRvcServiceInterfaceMock.getCameraInterface()).
                thenReturn(mIRvcAppServiceCameraInterfaceMock);
        when(mIRvcAppServiceCameraInterfaceMock.getFrontCameraManager()).
                thenReturn(mIFrontCameraManagerAidlMock);
        when(mIFrontCameraManagerAidlMock.subscribeCameraStatus(any())).thenReturn(false);
        callback.onServiceConnected(mComponentNameMock, mIBinderMock);

        mFcaFrontCameraService.onDestroy();

        verifyStatic(MLog.class);
        MLog.i(FcaFrontCameraServiceLog.FUNC_ID,
                FcaFrontCameraServiceLog.LOG_ID_NC_LISTENER_ALREADY_UNREGISTERED);
    }


    @Test
    public void REF_8465_UT_021_onReceive_hasExtra_samEnabled() throws Exception {
        BroadcastReceiver receiver = captureOfBroadcastReceiver();

        when(mIntentMock.hasExtra(AppManagerConstants.EXTRA_SAM)).thenReturn(true);
        when(mIntentMock.getBooleanExtra(AppManagerConstants.EXTRA_SAM, false)).thenReturn(true);

        receiver.onReceive(mContextMock, mIntentMock);

        verifySamStatusLogging(1, 0);
    }

    @Test
    public void REF_8465_UT_022_onReceive_hasExtra_samDisabled() throws Exception {
        BroadcastReceiver receiver = captureOfBroadcastReceiver();

        when(mIntentMock.hasExtra(AppManagerConstants.EXTRA_SAM)).thenReturn(true);
        when(mIntentMock.getBooleanExtra(AppManagerConstants.EXTRA_SAM, false)).thenReturn(false);

        receiver.onReceive(mContextMock, mIntentMock);

        verifySamStatusLogging(0, 1);
    }

    @Test
    public void REF_8465_UT_023_onReceive_hasNotExtra() throws Exception {
        BroadcastReceiver receiver = captureOfBroadcastReceiver();

        when(mIntentMock.hasExtra(AppManagerConstants.EXTRA_SAM)).thenReturn(false);

        receiver.onReceive(mContextMock, mIntentMock);

        verifySamStatusLogging(0, 0);
    }

    @Test
    public void REF_8465_UT_024_onReceive_intentNull() throws Exception {
        BroadcastReceiver receiver = captureOfBroadcastReceiver();

        receiver.onReceive(null, null);

        verifySamStatusLogging(0, 0);
    }

    @Test
    public void REF_8465_UT_025_activateFrontCamera_success() throws Exception {
        registerCameraListener();

        when(mIFrontCameraManagerAidlMock.activateFrontCamera()).thenReturn(true);

        IFcaFrontCameraService.Stub binder =
                (IFcaFrontCameraService.Stub)mFcaFrontCameraService.onBind(mIntentMock);

        assertTrue(binder.activateFrontCamera());

        verifyStatic(MLog.class);
        MLog.i(FcaFrontCameraServiceLog.FUNC_ID,
                FcaFrontCameraServiceLog.LOG_ID_ACTIVATE_FRONT_CAMERA_SUCCEED);
    }

    @Test
    public void REF_8465_UT_026_activateFrontCamera_failed() throws Exception {
        registerCameraListener();

        when(mIFrontCameraManagerAidlMock.activateFrontCamera()).thenReturn(false);
        setupCallbackBroadcasting();

        IFcaFrontCameraService.Stub binder =
                (IFcaFrontCameraService.Stub)mFcaFrontCameraService.onBind(mIntentMock);

        assertFalse(binder.activateFrontCamera());

        verifyActivateFrontCameraFailed();
    }

    @Test
    public void REF_8465_UT_027_activateFrontCamera_throwRemoteException() throws Exception {
        registerCameraListener();

        doThrow(RemoteException.class).when(mIFrontCameraManagerAidlMock).activateFrontCamera();
        setupCallbackBroadcasting();

        IFcaFrontCameraService.Stub binder =
                (IFcaFrontCameraService.Stub)mFcaFrontCameraService.onBind(mIntentMock);

        assertFalse(binder.activateFrontCamera());

        verifyActivateFrontCameraFailed();

        verifyStatic(MLog.class);
        MLog.e(FcaFrontCameraServiceLog.FUNC_ID,
                FcaFrontCameraServiceLog.LOG_ID_ACTIVATE_FRONT_CAMERA_REMOTE_EXCEPTION);
    }

    @Test
    public void REF_8465_UT_028_activateFrontCamera_frontCameraManagerNotInit() throws Exception {
        setupCallbackBroadcasting();

        IFcaFrontCameraService.Stub binder =
                (IFcaFrontCameraService.Stub)mFcaFrontCameraService.onBind(mIntentMock);

        assertFalse(binder.activateFrontCamera());

        verifyActivateFrontCameraFailed();

        verifyStatic(MLog.class);
        MLog.w(FcaFrontCameraServiceLog.FUNC_ID,
                FcaFrontCameraServiceLog.LOG_ID_NC_MANAGER_IS_NULL);
    }

    @Test
    public void REF_8465_UT_029_registerCameraChange_registered() throws Exception {
        registerCameraListener();

        when(mRemoteCallbackListMock.register(any())).thenReturn(true);

        IFcaFrontCameraService.Stub binder =
                (IFcaFrontCameraService.Stub)mFcaFrontCameraService.onBind(mIntentMock);

        assertTrue(binder.registerCameraChange(mIFcaIFrontCameraFailCallbackMock));

        verifyRegisterCameraChange(1, 0);
    }

    @Test
    public void REF_8465_UT_030_registerCameraChange_NotRegistered() throws Exception {
        registerCameraListener();

        when(mRemoteCallbackListMock.register(any())).thenReturn(false);

        IFcaFrontCameraService.Stub binder =
                (IFcaFrontCameraService.Stub)mFcaFrontCameraService.onBind(mIntentMock);

        assertFalse(binder.registerCameraChange(mIFcaIFrontCameraFailCallbackMock));

        verifyRegisterCameraChange(0, 1);
    }

    @Test
    public void REF_8465_UT_031_registerCameraChange_cameraListenerNotRegistered()
            throws Exception {
        IFcaFrontCameraService.Stub binder =
                (IFcaFrontCameraService.Stub)mFcaFrontCameraService.onBind(mIntentMock);

        assertFalse(binder.registerCameraChange(mIFcaIFrontCameraFailCallbackMock));

        verifyRegisterCameraChange(0, 0);
    }

    @Test
    public void REF_8465_UT_032_unregisterCameraChange() throws Exception {
        registerCameraListener();

        when(mRemoteCallbackListMock.unregister(any())).thenReturn(true);

        IFcaFrontCameraService.Stub binder =
                (IFcaFrontCameraService.Stub)mFcaFrontCameraService.onBind(mIntentMock);

        assertTrue(binder.unregisterCameraChange(mIFcaIFrontCameraFailCallbackMock));

        verifyUnregisterCameraChange(1, 0);
    }

    @Test
    public void REF_8465_UT_033_unregisterCameraChange_notUnregistered() throws Exception {
        Whitebox.setInternalState(mFcaFrontCameraService, SAM_STATUS_FIELD_NAME, true);
        registerCameraListener();

        when(mRemoteCallbackListMock.unregister(any())).thenReturn(false);

        IFcaFrontCameraService.Stub binder =
                (IFcaFrontCameraService.Stub)mFcaFrontCameraService.onBind(mIntentMock);

        assertFalse(binder.unregisterCameraChange(mIFcaIFrontCameraFailCallbackMock));

        verifyUnregisterCameraChange(0, 1);
    }
}
