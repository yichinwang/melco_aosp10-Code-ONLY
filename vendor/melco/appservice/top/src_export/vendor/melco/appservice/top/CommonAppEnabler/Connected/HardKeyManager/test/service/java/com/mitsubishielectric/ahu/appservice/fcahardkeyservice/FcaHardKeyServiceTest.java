/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcahardkeyservice;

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

import com.fca.uconnect.managers.IHardKeyManager;
import com.fca.uconnectservice.AppManagerConstants;
import com.mitsubishielectric.ahu.appservice.fcahardkeyserviceinterface.IFCAIHardKeyCallback;
import com.mitsubishielectric.ahu.appservice.fcahardkeyserviceinterface.IFCAIScrollKnobCallback;
import com.mitsubishielectric.ahu.appservice.fcahardkeyserviceinterface.IFcaHardKeyService;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyAction;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.KeyPriorityPair;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.VehicleConfigManagerAdapter;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.requests.CompletableResponse;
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
@PrepareForTest({MLog.class, Binder.class, ContextWrapper.class, FcaHardKeyService.class,
        ComponentName.class, ExternalInputKeyManager.class, VehicleConfigManagerAdapter.class,
        VehicleConfigManager.class})
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
        "com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.VehicleConfigManagerAdapter"})
public class FcaHardKeyServiceTest {

    private final String CONTEXT_FIELD_NAME = "mContext";
    private final String SAM_STATUS_RECEIVED_FIELD_NAME = "mSamStatusReceived";
    private final String SCROLL_NOT_SUPPORTED_FIELD_NAME = "mScrollNotSupported";
    private final String SAM_STATUS_FIELD_NAME = "mSamStatus";

    private final String EMPTY_STRING = "";
    private final String BEV_VEH_MODEL = "500BEV";

    @Mock private Intent mIntentMock;
    @Mock private Context mContextMock;
    @Mock private IntentFilter mIntentFilterMock;
    @Mock private ESMServiceConnector mESMServiceConnectorMock;
    @Mock private RemoteCallbackList mRemoteCallbackListMock;
    @Mock private ComponentName mComponentNameMock;
    @Mock private IBinder mIBinderMock;
    @Mock private VehicleConfigManagerAdapter mVehicleConfigManagerAdapterMock;
    @Mock private CompletableResponse<String> mCompletableResponseStringMock;
    @Mock private KeyPriorityPair mKeyPriorityPairMock;
    @Mock private ExternalInputKeyManager mExternalInputKeyManagerMock;
    @Mock private IFCAIHardKeyCallback mIFCAIHardKeyCallbackMock;
    @Mock private IFCAIScrollKnobCallback mIFCAIScrollKnobCallbackMock;

    @Captor private ArgumentCaptor<BroadcastReceiver> mBroadcastReceiverCaptor;
    @Captor private ArgumentCaptor<IExternalInputKeyServiceListener> mIExternalInputKeyServiceListenerCaptor;

    private FcaHardKeyService mFcaHardKeyService;

    @Before
    public void setup() throws Exception {
        PowerMockito.suppress(MemberMatcher.constructorsDeclaredIn(Binder.class));
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(ContextWrapper.class));

        mockStatic(MLog.class);
        mockStatic(ExternalInputKeyManager.class);
        mockStatic(VehicleConfigManager.class);
        mockStatic(VehicleConfigManagerAdapter.class);

        whenNew(Intent.class).withAnyArguments().thenReturn(mIntentMock);
        whenNew(IntentFilter.class).withAnyArguments().thenReturn(mIntentFilterMock);
        whenNew(ESMServiceConnector.class).withAnyArguments().thenReturn(mESMServiceConnectorMock);
        whenNew(RemoteCallbackList.class).withAnyArguments().thenReturn(mRemoteCallbackListMock);

        mFcaHardKeyService = new FcaHardKeyService();
    }

    private void verifyOnBind(int samRequestSent) {
        verifyStatic(MLog.class);
        MLog.i(FcaHardKeyServiceLog.FUNC_ID, FcaHardKeyServiceLog.LOG_ID_ON_BIND);
        verifyStatic(MLog.class, times(samRequestSent));
        MLog.i(FcaHardKeyServiceLog.FUNC_ID, FcaHardKeyServiceLog.LOG_ID_SAM_REQUEST_SENT);
    }

    private void verifySamStatusLogging(int samEnable, int samDisable) {
        verifyStatic(MLog.class, times(samEnable));
        MLog.i(FcaHardKeyServiceLog.FUNC_ID, FcaHardKeyServiceLog.LOG_ID_SAM_ENABLED);
        verifyStatic(MLog.class, times(samDisable));
        MLog.i(FcaHardKeyServiceLog.FUNC_ID, FcaHardKeyServiceLog.LOG_ID_SAM_DISABLED);
    }

    private BroadcastReceiver captureOfBroadcastReceiver() {
        FcaHardKeyService serviceSpy = spy(mFcaHardKeyService);
        serviceSpy.onCreate();
        verify(serviceSpy).registerReceiver(mBroadcastReceiverCaptor.capture(),
                eq(mIntentFilterMock), eq(AppManagerConstants.PERMISSION_SAM_STATUS), eq(null));
        return mBroadcastReceiverCaptor.getValue();
    }

    private void setupGetVehicleModel(String vehModel) {
        when(VehicleConfigManagerAdapter.getInstance()).
                thenReturn(mVehicleConfigManagerAdapterMock);
        when(mVehicleConfigManagerAdapterMock.getVehicleModel()).
                thenReturn(mCompletableResponseStringMock);
        when(mCompletableResponseStringMock.getNow()).thenReturn(vehModel);
    }

    private void verifyInitVehicleConfigManagerManager(boolean scrollNotSupported) {
        verifyStatic(VehicleConfigManager.class);
        VehicleConfigManager.setReaderBinder(mIBinderMock);

        assertEquals(Whitebox.getInternalState(
                FcaHardKeyService.class, SCROLL_NOT_SUPPORTED_FIELD_NAME), scrollNotSupported);
    }

    private IFcaHardKeyService.Stub getBinder() {
        Whitebox.setInternalState(mFcaHardKeyService, SAM_STATUS_RECEIVED_FIELD_NAME, true);
        return (IFcaHardKeyService.Stub)mFcaHardKeyService.onBind(mIntentMock);
    }

    private void setupRegisterMethods(boolean isConnectionValid) throws Exception {
        whenNew(KeyPriorityPair.class).withAnyArguments().thenReturn(mKeyPriorityPairMock);
        when(ExternalInputKeyManager.getInstance()).thenReturn(mExternalInputKeyManagerMock);
        when(mRemoteCallbackListMock.register(any())).thenReturn(true);
        when(mESMServiceConnectorMock.isConnectionValid()).thenReturn(isConnectionValid);
    }

    private void setupUnregisterMethods(boolean isConnectionValid) throws Exception {
        when(ExternalInputKeyManager.getInstance()).thenReturn(mExternalInputKeyManagerMock);
        when(mRemoteCallbackListMock.unregister(any())).thenReturn(true);
        when(mESMServiceConnectorMock.isConnectionValid()).thenReturn(isConnectionValid);
    }

    private IExternalInputKeyServiceListener captureIExternalInputKeyServiceListener()
            throws Exception {
        Whitebox.setInternalState(mFcaHardKeyService, SAM_STATUS_FIELD_NAME, true);
        IFcaHardKeyService.Stub binder = getBinder();
        setupRegisterMethods(true);

        binder.registerKeyChange(EKey.TUNE_SCROLL, mIFCAIHardKeyCallbackMock);

        verify(mExternalInputKeyManagerMock).
                subscribeKeyPress(any(), mIExternalInputKeyServiceListenerCaptor.capture());
        return mIExternalInputKeyServiceListenerCaptor.getValue();
    }


    private void setupCallbackBroadcasting(Object broadcastItem) {
        when(mRemoteCallbackListMock.beginBroadcast()).thenReturn(1);

        if (broadcastItem instanceof IFCAIHardKeyCallback) {
            when(mRemoteCallbackListMock.getBroadcastItem(anyInt())).
                    thenReturn((IFCAIHardKeyCallback)broadcastItem);
        } else if (broadcastItem instanceof IFCAIScrollKnobCallback) {
            when(mRemoteCallbackListMock.getBroadcastItem(anyInt())).
                    thenReturn((IFCAIScrollKnobCallback)broadcastItem);
        }
    }

    @Test
    public void REF_8416_UT_001_onBind_samStatusNotReceived() {
        Whitebox.setInternalState(mFcaHardKeyService, CONTEXT_FIELD_NAME, mContextMock);

        assertNotNull(mFcaHardKeyService.onBind(mIntentMock));

        verifyOnBind(1);
    }

    @Test
    public void REF_8416_UT_002_onBind_samStatusReceived() {
        Whitebox.setInternalState(mFcaHardKeyService, SAM_STATUS_RECEIVED_FIELD_NAME, true);

        assertNotNull(mFcaHardKeyService.onBind(mIntentMock));

        verifyOnBind(0);
    }

    @Test
    public void REF_8416_UT_003_onStartCommand() {
        assertEquals(mFcaHardKeyService.
                onStartCommand(mIntentMock, Service.START_FLAG_RETRY, 0), Service.START_STICKY);

        verifyStatic(MLog.class);
        MLog.i(FcaHardKeyServiceLog.FUNC_ID,
                FcaHardKeyServiceLog.LOG_ID_ON_START_COMMAND, Service.START_FLAG_RETRY);
    }

    @Test
    public void REF_8416_UT_004_onCreate() {
        mFcaHardKeyService.onCreate();

        verifyStatic(MLog.class);
        MLog.initialize(FcaHardKeyServiceLog.FUNC_ID, FcaHardKeyServiceLog.logMessageFormats);
        verifyStatic(MLog.class);
        MLog.i(FcaHardKeyServiceLog.FUNC_ID, FcaHardKeyServiceLog.LOG_ID_ON_CREATE);
    }

    @Test
    public void REF_8416_UT_005_onDestroy() {
        mFcaHardKeyService.onDestroy();

        verifyStatic(MLog.class);
        MLog.i(FcaHardKeyServiceLog.FUNC_ID, FcaHardKeyServiceLog.LOG_ID_ON_DESTROY);
        verifyStatic(MLog.class);
        MLog.terminate(FcaHardKeyServiceLog.FUNC_ID);
    }

    @Test
    public void REF_8416_UT_006_onReceive_hasExtra_samEnabled() throws Exception {
        BroadcastReceiver receiver = captureOfBroadcastReceiver();

        when(mIntentMock.hasExtra(AppManagerConstants.EXTRA_SAM)).thenReturn(true);
        when(mIntentMock.getBooleanExtra(AppManagerConstants.EXTRA_SAM, false)).thenReturn(true);

        receiver.onReceive(mContextMock, mIntentMock);

        verifySamStatusLogging(1, 0);
    }

    @Test
    public void REF_8416_UT_007_onReceive_hasExtra_samDisabled() throws Exception {
        BroadcastReceiver receiver = captureOfBroadcastReceiver();

        when(mIntentMock.hasExtra(AppManagerConstants.EXTRA_SAM)).thenReturn(true);
        when(mIntentMock.getBooleanExtra(AppManagerConstants.EXTRA_SAM, false)).thenReturn(false);

        receiver.onReceive(mContextMock, mIntentMock);

        verifySamStatusLogging(0, 1);
    }

    @Test
    public void REF_8416_UT_008_onReceive_hasNotExtra() throws Exception {
        BroadcastReceiver receiver = captureOfBroadcastReceiver();

        when(mIntentMock.hasExtra(AppManagerConstants.EXTRA_SAM)).thenReturn(false);

        receiver.onReceive(mContextMock, mIntentMock);

        verifySamStatusLogging(0, 0);
    }

    @Test
    public void REF_8416_UT_009_onReceive_intentNull() throws Exception {
        BroadcastReceiver receiver = captureOfBroadcastReceiver();

        receiver.onReceive(null, null);

        verifySamStatusLogging(0, 0);
    }

    @Test
    public void REF_8416_UT_010_initManager_externalInputKeyService() {
        when(mComponentNameMock.getClassName()).thenReturn(Const.EXTERNAL_INPUT_KEY_SERVICE);

        assertTrue(mFcaHardKeyService.initManager(mComponentNameMock, mIBinderMock));

        verifyStatic(ExternalInputKeyManager.class);
        ExternalInputKeyManager.setBinder(mIBinderMock);
    }

    @Test
    public void REF_8416_UT_011_uninitManager_externalInputKeyService() {
        when(mComponentNameMock.getClassName()).thenReturn(Const.EXTERNAL_INPUT_KEY_SERVICE);

        assertTrue(mFcaHardKeyService.uninitManager(mComponentNameMock));

        verifyStatic(ExternalInputKeyManager.class, never());
        ExternalInputKeyManager.setBinder(mIBinderMock);
    }

    @Test
    public void REF_8416_UT_012_initManager_vehicleConfigManager_scrollNotSupported() {
        when(mComponentNameMock.getClassName()).thenReturn(Const.VEHICLE_CONFIG_READER_SERVICE);
        setupGetVehicleModel(BEV_VEH_MODEL);

        assertTrue(mFcaHardKeyService.initManager(mComponentNameMock, mIBinderMock));

        verifyInitVehicleConfigManagerManager(true);
    }

    @Test
    public void REF_8416_UT_013_initManager_vehicleConfigManager_scrollSupported() {
        when(mComponentNameMock.getClassName()).thenReturn(Const.VEHICLE_CONFIG_READER_SERVICE);
        setupGetVehicleModel(EMPTY_STRING);

        assertTrue(mFcaHardKeyService.initManager(mComponentNameMock, mIBinderMock));

        verifyInitVehicleConfigManagerManager(false);
    }

    @Test
    public void REF_8416_UT_014_initManager_vehicleConfigManager_getNowReturnNull() {
        when(mComponentNameMock.getClassName()).thenReturn(Const.VEHICLE_CONFIG_READER_SERVICE);
        setupGetVehicleModel(null);

        assertTrue(mFcaHardKeyService.initManager(mComponentNameMock, mIBinderMock));

        verifyInitVehicleConfigManagerManager(false);
    }

    @Test
    public void REF_8416_UT_015_uninitManager_vehicleConfigManager() {
        when(VehicleConfigManagerAdapter.getInstance()).
                thenReturn(mVehicleConfigManagerAdapterMock);
        when(mComponentNameMock.getClassName()).thenReturn(Const.VEHICLE_CONFIG_READER_SERVICE);

        assertTrue(mFcaHardKeyService.uninitManager(mComponentNameMock));

        verify(mVehicleConfigManagerAdapterMock).terminateConnection();
    }

    @Test
    public void REF_8416_UT_016_initManager_unknownManager() {
        when(mComponentNameMock.getClassName()).thenReturn(EMPTY_STRING);

        assertFalse(mFcaHardKeyService.uninitManager(mComponentNameMock));

        verifyStatic(MLog.class);
        MLog.w(FcaHardKeyServiceLog.FUNC_ID,
                FcaHardKeyServiceLog.LOG_ID_UPDATE_BINDER_UNKNOWN_CLASS_NAME, EMPTY_STRING);
    }

    @Test
    public void REF_8416_UT_017_registerKeyChange_true() throws Exception {
        IFcaHardKeyService.Stub binder = getBinder();

        setupRegisterMethods(true);

        assertTrue(binder.registerKeyChange(EKey.TUNE_SCROLL, mIFCAIHardKeyCallbackMock));
        verify(mExternalInputKeyManagerMock).subscribeKeyPress(any(), any());
    }

    @Test
    public void REF_8416_UT_018_registerKeyChange_invalidConnection() throws Exception {
        IFcaHardKeyService.Stub binder = getBinder();

        setupRegisterMethods(false);

        assertFalse(binder.registerKeyChange(EKey.TUNE_SCROLL, mIFCAIHardKeyCallbackMock));
        verify(mExternalInputKeyManagerMock, never()).subscribeKeyPress(any(), any());
    }

    @Test
    public void REF_8416_UT_019_unregisterKeyChange_true() throws Exception {
        IFcaHardKeyService.Stub binder = getBinder();

        setupUnregisterMethods(true);

        assertTrue(binder.unregisterKeyChange(EKey.TUNE_SCROLL, mIFCAIHardKeyCallbackMock));
        verify(mExternalInputKeyManagerMock).unsubscribeKeyPress(anyInt(), any());
    }

    @Test
    public void REF_8416_UT_020_unregisterKeyChange_invalidConnection() throws Exception {
        IFcaHardKeyService.Stub binder = getBinder();

        setupUnregisterMethods(false);

        assertFalse(binder.unregisterKeyChange(EKey.TUNE_SCROLL, mIFCAIHardKeyCallbackMock));
        verify(mExternalInputKeyManagerMock, never()).unsubscribeKeyPress(anyInt(), any());
    }

    @Test
    public void REF_8416_UT_021_registerScrollKnobChange_true() throws Exception {
        Whitebox.setInternalState(FcaHardKeyService.class, SCROLL_NOT_SUPPORTED_FIELD_NAME, false);
        IFcaHardKeyService.Stub binder = getBinder();

        setupRegisterMethods(true);

        assertTrue(binder.registerScrollKnobChange(EKey.TUNE_SCROLL, mIFCAIScrollKnobCallbackMock));
        verify(mExternalInputKeyManagerMock).subscribeKeyPress(any(), any());
    }

    @Test
    public void REF_8416_UT_022_registerScrollKnobChange_connectionInvalid() throws Exception {
        Whitebox.setInternalState(FcaHardKeyService.class, SCROLL_NOT_SUPPORTED_FIELD_NAME, false);
        IFcaHardKeyService.Stub binder = getBinder();

        setupRegisterMethods(false);

        assertFalse(binder.registerScrollKnobChange(EKey.TUNE_SCROLL, mIFCAIScrollKnobCallbackMock));
        verify(mExternalInputKeyManagerMock, never()).subscribeKeyPress(any(), any());
    }

    @Test
    public void REF_8416_UT_023_registerScrollKnobChange_scrollNotSupported() throws Exception {
        Whitebox.setInternalState(FcaHardKeyService.class, SCROLL_NOT_SUPPORTED_FIELD_NAME, true);
        IFcaHardKeyService.Stub binder = getBinder();

        assertFalse(binder.registerScrollKnobChange(EKey.TUNE_SCROLL, mIFCAIScrollKnobCallbackMock));
        verify(mExternalInputKeyManagerMock, never()).subscribeKeyPress(any(), any());
    }

    @Test
    public void REF_8416_UT_024_unregisterScrollKnobChange_true() throws Exception {
        Whitebox.setInternalState(FcaHardKeyService.class, SCROLL_NOT_SUPPORTED_FIELD_NAME, false);
        IFcaHardKeyService.Stub binder = getBinder();

        setupUnregisterMethods(true);

        assertTrue(binder.unregisterScrollKnobChange(
                EKey.TUNE_SCROLL, mIFCAIScrollKnobCallbackMock));
        verify(mExternalInputKeyManagerMock).unsubscribeKeyPress(anyInt(), any());
    }

    @Test
    public void REF_8416_UT_025_unregisterScrollKnobChange_connectionInvalid() throws Exception {
        Whitebox.setInternalState(FcaHardKeyService.class, SCROLL_NOT_SUPPORTED_FIELD_NAME, false);
        IFcaHardKeyService.Stub binder = getBinder();

        setupUnregisterMethods(false);

        assertFalse(binder.unregisterScrollKnobChange(
                EKey.TUNE_SCROLL, mIFCAIScrollKnobCallbackMock));
        verify(mExternalInputKeyManagerMock, never()).unsubscribeKeyPress(anyInt(), any());
    }

    @Test
    public void REF_8416_UT_026_unregisterScrollKnobChange_scrollNotSupported() throws Exception {
        Whitebox.setInternalState(FcaHardKeyService.class, SCROLL_NOT_SUPPORTED_FIELD_NAME, true);
        IFcaHardKeyService.Stub binder = getBinder();

        assertFalse(binder.unregisterScrollKnobChange(
                EKey.TUNE_SCROLL, mIFCAIScrollKnobCallbackMock));
        verify(mExternalInputKeyManagerMock, never()).unsubscribeKeyPress(anyInt(), any());
    }

    @Test
    public void REF_8416_UT_027_onKeyCB_browsEnterPress() throws Exception {
        IExternalInputKeyServiceListener callback = captureIExternalInputKeyServiceListener();

        setupCallbackBroadcasting(mIFCAIHardKeyCallbackMock);

        callback.onKeyCB(EKey.BROWSE_ENTER, EKeyAction.PRESS, 0);

        verify(mIFCAIHardKeyCallbackMock).
                onKeyPress(IHardKeyManager.KEYCODE_TUNER_SCROLL_KNOB_PRESS);
    }

    @Test
    public void REF_8416_UT_028_onKeyCB_browsEnterRelease() throws Exception {
        IExternalInputKeyServiceListener callback = captureIExternalInputKeyServiceListener();

        setupCallbackBroadcasting(mIFCAIHardKeyCallbackMock);

        callback.onKeyCB(EKey.BROWSE_ENTER, EKeyAction.RELEASE, 0);

        verify(mIFCAIHardKeyCallbackMock).onKeyUp(IHardKeyManager.KEYCODE_TUNER_SCROLL_KNOB_PRESS);
    }

    @Test
    public void REF_8416_UT_029_onKeyCB_browsEnterLongPress() throws Exception {
        IExternalInputKeyServiceListener callback = captureIExternalInputKeyServiceListener();

        setupCallbackBroadcasting(mIFCAIHardKeyCallbackMock);

        callback.onKeyCB(EKey.BROWSE_ENTER, EKeyAction.LONG_PRESS, 0);

        verify(mRemoteCallbackListMock, never()).getBroadcastItem(anyInt());
    }

    @Test
    public void REF_8416_UT_030_onKeyCB_browsEnterPress_throwRemoteException() throws Exception {
        IExternalInputKeyServiceListener callback = captureIExternalInputKeyServiceListener();

        setupCallbackBroadcasting(mIFCAIHardKeyCallbackMock);

        callback.onKeyCB(EKey.BROWSE_ENTER, EKeyAction.PRESS, 0);
        doThrow(RemoteException.class).when(mIFCAIHardKeyCallbackMock).onKeyPress(anyInt());

        callback.onKeyCB(EKey.BROWSE_ENTER, EKeyAction.PRESS, 0);
    }

    @Test
    public void REF_8416_UT_031_onKeyCB_tuneScroll() throws Exception {
        IExternalInputKeyServiceListener callback = captureIExternalInputKeyServiceListener();

        setupCallbackBroadcasting(mIFCAIScrollKnobCallbackMock);

        callback.onKeyCB(EKey.TUNE_SCROLL, EKeyAction.PRESS, 0);

        verify(mIFCAIScrollKnobCallbackMock).
                onSteps(IHardKeyManager.KEYCODE_TUNER_SCROLL_KNOB, EKeyAction.PRESS);
    }

    @Test
    public void REF_8416_UT_032_onKeyCB_tuneScroll_throwRemoteException() throws Exception {
        IExternalInputKeyServiceListener callback = captureIExternalInputKeyServiceListener();

        setupCallbackBroadcasting(mIFCAIScrollKnobCallbackMock);
        doThrow(RemoteException.class).when(mIFCAIScrollKnobCallbackMock).
                onSteps(anyInt(), anyInt());

        callback.onKeyCB(EKey.TUNE_SCROLL, EKeyAction.PRESS, 0);
    }

    @Test
    public void REF_8416_UT_033_onKeyCB_power() throws Exception {
        IExternalInputKeyServiceListener callback = captureIExternalInputKeyServiceListener();

        callback.onKeyCB(EKey.POWER, EKeyAction.PRESS, 0);

        verify(mRemoteCallbackListMock, never()).getBroadcastItem(anyInt());
    }

    @Test
    public void REF_8416_UT_034_onKeyLongPressCB() throws Exception {
        IExternalInputKeyServiceListener callback = captureIExternalInputKeyServiceListener();

        // only coverage since the method body is empty
        callback.onKeyLongPressCB(EKey.POWER);
    }

    @Test
    public void REF_8416_UT_035_onKeyShortPressCB() throws Exception {
        IExternalInputKeyServiceListener callback = captureIExternalInputKeyServiceListener();

        // only coverage since the method body is empty
        callback.onKeyShortPressCB(EKey.POWER);
    }
}
