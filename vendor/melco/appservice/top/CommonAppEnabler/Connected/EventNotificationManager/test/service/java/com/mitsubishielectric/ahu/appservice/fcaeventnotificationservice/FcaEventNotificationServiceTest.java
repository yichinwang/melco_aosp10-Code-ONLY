/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.ComponentName;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Binder;
import android.os.IBinder;

import com.fca.uconnect.managers.IEventNotificationManager;
import com.fca.uconnectservice.AppManagerConstants;
import com.fca.uconnectservice.IManifestReceiverManager;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.FcaEventNotificationService;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.FcaEventNotificationServiceLog;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.adapters.AospAdapter;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.adapters.AppManagerAdapter;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.adapters.FeatureSetAdapter;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.adapters.PersonalAccountAdapter;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.handlers.KeyEventsHandler;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.handlers.ScreenChangeEventsHandler;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.handlers.TouchEventsHandler;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationserviceinterface.IFcaEventNotificationService;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.IFeatureSetService;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListenerService;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants;
import com.mitsubishielectric.ahu.lib.utillib.connections.ESMServiceConnector;
import com.mitsubishielectric.ahu.lib.utillib.connections.ServiceConnector;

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
import org.powermock.reflect.Whitebox;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.concurrent.atomic.AtomicBoolean;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MLog.class, FcaEventNotificationService.class, Binder.class, ContextWrapper.class,
        TouchEventsHandler.class, AospAdapter.class, EventsDispatcher.class, KeyEventsHandler.class,
        PersonalAccountAdapter.class, AppManagerAdapter.class, FeatureSetAdapter.class,
        ScreenChangeEventsHandler.class, ComponentName.class, PopupManager.class,
        VehicleConfigManager.class, IPersonalAccountListenerService.Stub.class,
        IManifestReceiverManager.Stub.class, IFeatureSetService.Stub.class})
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
        "com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.handlers.TouchEventsHandler",
        "com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.adapters.AospAdapter",
        "com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.adapters.PersonalAccountAdapter",
        "com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.adapters.AppManagerAdapter",
        "com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.handlers.KeyEventsHandler",
        "com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.handlers.ScreenChangeEventsHandler"})
public class FcaEventNotificationServiceTest {

    private final String SAM_STATUS_RECEIVED_FIELD_NAME = "mSamStatusReceived";
    private final String SAM_STATUS_FIELD_NAME = "mSamStatus";
    private final String SOME_CLASS_NAME = "MyClass";
    private final String FEATURE_SET_SERVICE =
            "com.mitsubishielectric.ahu.appservice.featuresetservice.FeatureSetService";

    @Mock private Intent mIntentMock;
    @Mock private ESMServiceConnector mESMServiceConnectorMock;
    @Mock private ServiceConnector mServiceConnectorMock;
    @Mock private TouchEventsHandler mTouchEventsHandlerMock;
    @Mock private AospAdapter mAospAdapterMock;
    @Mock private EventsDispatcher mEventsDispatcherMock;
    @Mock private IntentFilter mIntentFilterMock;
    @Mock private PersonalAccountAdapter mPersonalAccountAdapterMock;
    @Mock private AppManagerAdapter mAppManagerAdapterMock;
    @Mock private FeatureSetAdapter mFeatureSetAdapterMock;
    @Mock private KeyEventsHandler mKeyEventsHandlerMock;
    @Mock private ScreenChangeEventsHandler mScreenChangeEventsHandlerMock;
    @Mock private ComponentName mComponentNameMock;
    @Mock private IBinder mIBinderMock;
    @Mock private IPersonalAccountListenerService mIPersonalAccountListenerServiceMock;
    @Mock private Context mContextMock;

    @Captor ArgumentCaptor<BroadcastReceiver> mBroadcastReceiverCaptor;

    private FcaEventNotificationService mFcaEventNotificationService;

    @Before
    public void setup() throws Exception {
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(Binder.class));
        PowerMockito.suppress(MemberMatcher.methodsDeclaredIn(ContextWrapper.class));

        mockStatic(MLog.class);
        mockStatic(TouchEventsHandler.class);
        mockStatic(AospAdapter.class);
        mockStatic(EventsDispatcher.class);
        mockStatic(PersonalAccountAdapter.class);
        mockStatic(AppManagerAdapter.class);
        mockStatic(FeatureSetAdapter.class);
        mockStatic(KeyEventsHandler.class);
        mockStatic(ScreenChangeEventsHandler.class);

        whenNew(ESMServiceConnector.class).withAnyArguments().thenReturn(mESMServiceConnectorMock);
        whenNew(ServiceConnector.class).withAnyArguments().thenReturn(mServiceConnectorMock);
        whenNew(IntentFilter.class).withAnyArguments().thenReturn(mIntentFilterMock);

        when(TouchEventsHandler.getInstance()).thenReturn(mTouchEventsHandlerMock);
        when(AospAdapter.getInstance()).thenReturn(mAospAdapterMock);
        when(EventsDispatcher.getInstance()).thenReturn(mEventsDispatcherMock);
        when(PersonalAccountAdapter.getInstance()).thenReturn(mPersonalAccountAdapterMock);
        when(AppManagerAdapter.getInstance()).thenReturn(mAppManagerAdapterMock);
        when(FeatureSetAdapter.getInstance()).thenReturn(mFeatureSetAdapterMock);
        when(KeyEventsHandler.getInstance()).thenReturn(mKeyEventsHandlerMock);
        when(ScreenChangeEventsHandler.getInstance()).thenReturn(mScreenChangeEventsHandlerMock);

        mFcaEventNotificationService = new FcaEventNotificationService();
    }

    private void verifySamStatusLoging(int samEnable, int samDisable) {
        verifyStatic(MLog.class, times(samDisable));
        MLog.i(FcaEventNotificationServiceLog.FUNC_ID,
                FcaEventNotificationServiceLog.LOG_ID_SAM_DISABLED);
        verifyStatic(MLog.class, times(samEnable));
        MLog.i(FcaEventNotificationServiceLog.FUNC_ID,
                FcaEventNotificationServiceLog.LOG_ID_SAM_ENABLED);
    }

    private BroadcastReceiver captureOfBroadcastReceiver() {
        FcaEventNotificationService serviceSpy = spy(mFcaEventNotificationService);
        serviceSpy.onCreate();
        verify(serviceSpy).registerReceiver(mBroadcastReceiverCaptor.capture(),
                eq(mIntentFilterMock), eq(AppManagerConstants.PERMISSION_SAM_STATUS), eq(null));
        return mBroadcastReceiverCaptor.getValue();
    }

    @Test
    public void REF_13813_UT_001_FcaEventNotificationService_onBind() throws Exception {
        AtomicBoolean samStatus = new AtomicBoolean(false);
        Whitebox.setInternalState(
                mFcaEventNotificationService, SAM_STATUS_RECEIVED_FIELD_NAME, samStatus);

        whenNew(Intent.class).withArguments(AppManagerConstants.ACTION_CHECK_SAM).
                thenReturn(mIntentMock);

        assertNotNull(mFcaEventNotificationService.onBind(mIntentMock));
        verifyStatic(MLog.class);
        MLog.i(FcaEventNotificationServiceLog.FUNC_ID,
                FcaEventNotificationServiceLog.LOG_ID_ON_BIND);
        verifyStatic(MLog.class);
        MLog.i(FcaEventNotificationServiceLog.FUNC_ID,
                FcaEventNotificationServiceLog.LOG_ID_SAM_REQUEST_SENT);
    }

    @Test
    public void REF_13813_UT_002_FcaEventNotificationService_onStartCommand() {
        assertEquals(mFcaEventNotificationService.onStartCommand(mIntentMock,
                Service.START_FLAG_REDELIVERY, 0), Service.START_STICKY);

        verifyStatic(MLog.class);
        MLog.i(FcaEventNotificationServiceLog.FUNC_ID,
                FcaEventNotificationServiceLog.LOG_ID_ON_START_COMMAND,
                Service.START_FLAG_REDELIVERY);
    }

    @Test
    public void REF_13813_UT_003_FcaEventNotificationService_onCreate() {
        mFcaEventNotificationService.onCreate();

        verifyStatic(MLog.class);
        MLog.initialize(FcaEventNotificationServiceLog.FUNC_ID,
                FcaEventNotificationServiceLog.logMessageFormats);
        verifyStatic(MLog.class);
        MLog.initialize(EventNotificationLog.FUNC_ID,
                EventNotificationLog.logMessageFormats);
        verifyStatic(MLog.class);
        MLog.i(FcaEventNotificationServiceLog.FUNC_ID,
                FcaEventNotificationServiceLog.LOG_ID_ON_CREATE);

        verify(mESMServiceConnectorMock, times(2)).connectToService();
        verify(mServiceConnectorMock, times(3)).connectToService();
        verify(mTouchEventsHandlerMock).initialize();
        verify(mAospAdapterMock).initializeConnection(any());
        verify(mEventsDispatcherMock).initialize(any());
    }

    @Test
    public void REF_13813_UT_004_FcaEventNotificationService_onDestroy() {
        mFcaEventNotificationService.onDestroy();

        verifyStatic(MLog.class);
        MLog.i(FcaEventNotificationServiceLog.FUNC_ID,
                FcaEventNotificationServiceLog.LOG_ID_ON_DESTROY);
        verifyStatic(MLog.class);
        MLog.terminate(FcaEventNotificationServiceLog.FUNC_ID);
        verifyStatic(MLog.class);
        MLog.terminate(EventNotificationLog.FUNC_ID);

        verify(mESMServiceConnectorMock, times(2)).disconnectFromService();
        verify(mServiceConnectorMock, times(3)).disconnectFromService();
        verify(mTouchEventsHandlerMock).terminate();
        verify(mEventsDispatcherMock).terminate();
        verify(mKeyEventsHandlerMock).terminate();
        verify(mScreenChangeEventsHandlerMock).terminate();
        verify(mAospAdapterMock).terminateConnection();
        verify(mFeatureSetAdapterMock).terminateConnection();
        verify(mAppManagerAdapterMock).terminateConnection();
        verify(mPersonalAccountAdapterMock).terminateConnection();
    }

    @Test
    public void REF_13813_UT_005_FcaEventNotificationService_initManager_popupService() {
        when(mComponentNameMock.getClassName()).thenReturn(Const.POPUP_SERVICE);

        mockStatic(PopupManager.class);

        assertTrue(mFcaEventNotificationService.initManager(mComponentNameMock, mIBinderMock));
        verifyStatic(PopupManager.class);
        PopupManager.setBinder(mIBinderMock);
        verify(mScreenChangeEventsHandlerMock).initialize(any());
    }

    @Test
    public void REF_13813_UT_006_FcaEventNotificationService_initManager_vehicleConfigManager() {
        when(mComponentNameMock.getClassName()).thenReturn(Const.VEHICLE_CONFIG_READER_SERVICE);

        mockStatic(VehicleConfigManager.class);

        assertTrue(mFcaEventNotificationService.initManager(mComponentNameMock, mIBinderMock));
        verifyStatic(VehicleConfigManager.class);
        VehicleConfigManager.setReaderBinder(mIBinderMock);
        verify(mKeyEventsHandlerMock).initialize(any());
    }

    @Test
    public void REF_13813_UT_007_FcaEventNotificationService_initManager_profileService() {
        when(mComponentNameMock.getClassName()).thenReturn(
                PersonalAccountListenerConstants.PROFILE_SERVICE_PACKAGE_NAME
                + PersonalAccountListenerConstants.PROFILE_SERVICE_CLASS_NAME);

        mockStatic(IPersonalAccountListenerService.Stub.class);

        when(mPersonalAccountAdapterMock.initializeConnection(any())).thenReturn(true);

        assertTrue(mFcaEventNotificationService.initManager(mComponentNameMock, mIBinderMock));
        verifyStatic(IPersonalAccountListenerService.Stub.class);
        IPersonalAccountListenerService.Stub.asInterface(mIBinderMock);
        verify(mPersonalAccountAdapterMock).initializeConnection(any());
    }

    @Test
    public void REF_13813_UT_008_FcaEventNotificationService_initManager_appManagerService() {
        when(mComponentNameMock.getClassName()).thenReturn(AppManagerConstants.CLASS_APP_MANAGER);

        mockStatic(IManifestReceiverManager.Stub.class);

        when(mAppManagerAdapterMock.initializeConnection(any())).thenReturn(true);

        assertTrue(mFcaEventNotificationService.initManager(mComponentNameMock, mIBinderMock));
        verifyStatic(IManifestReceiverManager.Stub.class);
        IManifestReceiverManager.Stub.asInterface(mIBinderMock);
        verify(mAppManagerAdapterMock).initializeConnection(any());
    }

    @Test
    public void REF_13813_UT_009_FcaEventNotificationService_initManager_featureSetService() {
        when(mComponentNameMock.getClassName()).thenReturn(FEATURE_SET_SERVICE);

        mockStatic(IFeatureSetService.Stub.class);

        when(mFeatureSetAdapterMock.initializeConnection(any())).thenReturn(true);

        assertTrue(mFcaEventNotificationService.initManager(mComponentNameMock, mIBinderMock));
        verifyStatic(IFeatureSetService.Stub.class);
        IFeatureSetService.Stub.asInterface(mIBinderMock);
        verify(mFeatureSetAdapterMock).initializeConnection(any());
    }

    @Test
    public void REF_13813_UT_010_FcaEventNotificationService_initManager_otherClassName() {
        when(mComponentNameMock.getClassName()).thenReturn(SOME_CLASS_NAME);

        assertFalse(mFcaEventNotificationService.initManager(mComponentNameMock, mIBinderMock));
        verifyStatic(MLog.class);
        MLog.i(FcaEventNotificationServiceLog.FUNC_ID,
                FcaEventNotificationServiceLog.LOG_ID_UPDATE_BINDER_UNKNOWN_CLASS_NAME);
    }

    @Test
    public void REF_13813_UT_011_FcaEventNotificationService_uninitManager_popupService() {
        when(mComponentNameMock.getClassName()).thenReturn(Const.POPUP_SERVICE);

        mockStatic(PopupManager.class);

        assertTrue(mFcaEventNotificationService.uninitManager(mComponentNameMock));
        verifyStatic(PopupManager.class, never());
        PopupManager.setBinder(mIBinderMock);
        verify(mScreenChangeEventsHandlerMock, never()).initialize(any());
    }

    @Test
    public void REF_13813_UT_012_FcaEventNotificationService_uninitManager_vehicleConfigManager() {
        when(mComponentNameMock.getClassName()).thenReturn(Const.VEHICLE_CONFIG_READER_SERVICE);

        mockStatic(VehicleConfigManager.class);

        assertTrue(mFcaEventNotificationService.uninitManager(mComponentNameMock));
        verifyStatic(VehicleConfigManager.class, never());
        VehicleConfigManager.setReaderBinder(mIBinderMock);
        verify(mKeyEventsHandlerMock, never()).initialize(any());
    }

    @Test
    public void REF_13813_UT_013_FcaEventNotificationService_uninitManager_profileService() {
        when(mComponentNameMock.getClassName()).thenReturn(
                PersonalAccountListenerConstants.PROFILE_SERVICE_PACKAGE_NAME
                + PersonalAccountListenerConstants.PROFILE_SERVICE_CLASS_NAME);

        mockStatic(IPersonalAccountListenerService.Stub.class);

        when(mPersonalAccountAdapterMock.terminateConnection()).thenReturn(true);

        assertTrue(mFcaEventNotificationService.uninitManager(mComponentNameMock));
        verifyStatic(IPersonalAccountListenerService.Stub.class, never());
        IPersonalAccountListenerService.Stub.asInterface(mIBinderMock);
        verify(mPersonalAccountAdapterMock, never()).initializeConnection(any());
        verify(mPersonalAccountAdapterMock).terminateConnection();
    }

    @Test
    public void REF_13813_UT_014_FcaEventNotificationService_uninitManager_appManagerService() {
        when(mComponentNameMock.getClassName()).thenReturn(AppManagerConstants.CLASS_APP_MANAGER);

        mockStatic(IManifestReceiverManager.Stub.class);

        when(mAppManagerAdapterMock.terminateConnection()).thenReturn(true);

        assertTrue(mFcaEventNotificationService.uninitManager(mComponentNameMock));
        verifyStatic(IManifestReceiverManager.Stub.class, never());
        IManifestReceiverManager.Stub.asInterface(mIBinderMock);
        verify(mAppManagerAdapterMock, never()).initializeConnection(any());
        verify(mAppManagerAdapterMock).terminateConnection();
    }

    @Test
    public void REF_13813_UT_015_FcaEventNotificationService_uninitManager_featureSetService() {
        when(mComponentNameMock.getClassName()).thenReturn(FEATURE_SET_SERVICE);

        mockStatic(IFeatureSetService.Stub.class);

        when(mFeatureSetAdapterMock.terminateConnection()).thenReturn(true);

        assertTrue(mFcaEventNotificationService.uninitManager(mComponentNameMock));
        verifyStatic(IFeatureSetService.Stub.class, never());
        IFeatureSetService.Stub.asInterface(mIBinderMock);
        verify(mFeatureSetAdapterMock, never()).initializeConnection(any());
        verify(mFeatureSetAdapterMock).terminateConnection();
    }

    @Test
    public void REF_13813_UT_016_FcaEventNotificationService_setEventTest() throws Exception {
        AtomicBoolean samStatusReceived = new AtomicBoolean(true);
        AtomicBoolean samStatus = new AtomicBoolean(false);
        Whitebox.setInternalState(
                mFcaEventNotificationService, SAM_STATUS_RECEIVED_FIELD_NAME, samStatusReceived);
        Whitebox.setInternalState(mFcaEventNotificationService, SAM_STATUS_FIELD_NAME, samStatus);

        IFcaEventNotificationService.Stub binder =
                (IFcaEventNotificationService.Stub)mFcaEventNotificationService.onBind(mIntentMock);

        when(mPersonalAccountAdapterMock.set(anyInt())).thenReturn(true);

        assertTrue(binder.set(IEventNotificationManager.EVENT_CPA_CONNECTED));
        verifyStatic(MLog.class);
        MLog.i(FcaEventNotificationServiceLog.FUNC_ID,
                FcaEventNotificationServiceLog.LOG_ID_SAM_DISABLED_CHECK_PERMISSION);
        verifyStatic(MLog.class);
        MLog.i(FcaEventNotificationServiceLog.FUNC_ID,
                FcaEventNotificationServiceLog.LOG_ID_ON_SET_EVENT,
                IEventNotificationManager.EVENT_CPA_CONNECTED);
    }

    @Test
    public void REF_13813_UT_017_FcaEventNotificationService_removeEventTest() throws Exception {
        AtomicBoolean samStatusReceived = new AtomicBoolean(true);
        AtomicBoolean samStatus = new AtomicBoolean(true);
        Whitebox.setInternalState(
                mFcaEventNotificationService, SAM_STATUS_RECEIVED_FIELD_NAME, samStatusReceived);
        Whitebox.setInternalState(mFcaEventNotificationService, SAM_STATUS_FIELD_NAME, samStatus);

        IFcaEventNotificationService.Stub binder =
                (IFcaEventNotificationService.Stub)mFcaEventNotificationService.onBind(mIntentMock);

        when(mPersonalAccountAdapterMock.remove(anyInt())).thenReturn(true);

        assertTrue(binder.remove(IEventNotificationManager.EVENT_TUTORIALS_COMPLETE));
        verifyStatic(MLog.class, never());
        MLog.i(FcaEventNotificationServiceLog.FUNC_ID,
                FcaEventNotificationServiceLog.LOG_ID_SAM_DISABLED_CHECK_PERMISSION);
        verifyStatic(MLog.class);
        MLog.i(FcaEventNotificationServiceLog.FUNC_ID,
                FcaEventNotificationServiceLog.LOG_ID_ON_REMOVE_EVENT,
                IEventNotificationManager.EVENT_TUTORIALS_COMPLETE);
    }

    @Test
    public void REF_13813_UT_018_FcaEventNotificationService_getEventsTest() throws Exception {
        AtomicBoolean samStatusReceived = new AtomicBoolean(true);
        AtomicBoolean samStatus = new AtomicBoolean(true);
        Whitebox.setInternalState(
                mFcaEventNotificationService, SAM_STATUS_RECEIVED_FIELD_NAME, samStatusReceived);
        Whitebox.setInternalState(mFcaEventNotificationService, SAM_STATUS_FIELD_NAME, samStatus);

        IFcaEventNotificationService.Stub binder =
                (IFcaEventNotificationService.Stub)mFcaEventNotificationService.onBind(mIntentMock);

        int[] arrayEvents = {IEventNotificationManager.EVENT_TUTORIALS_COMPLETE,
                IEventNotificationManager.EVENT_CPA_CONNECTED};

        when(mPersonalAccountAdapterMock.getEvents()).thenReturn(arrayEvents);

        assertArrayEquals(binder.getEvents(), arrayEvents);
        verifyStatic(MLog.class);
        MLog.i(FcaEventNotificationServiceLog.FUNC_ID,
                FcaEventNotificationServiceLog.LOG_ID_ON_GET_EVENTS);
    }

    @Test
    public void REF_13813_UT_019_FcaEventNotificationService_onReceive_hasExtra_samEnabled()
            throws Exception {
        BroadcastReceiver receiver = captureOfBroadcastReceiver();

        when(mIntentMock.hasExtra(AppManagerConstants.EXTRA_SAM)).thenReturn(true);
        when(mIntentMock.getBooleanExtra(AppManagerConstants.EXTRA_SAM, false)).thenReturn(true);

        receiver.onReceive(mContextMock, mIntentMock);

        verifySamStatusLoging(1, 0);
    }

    @Test
    public void REF_13813_UT_020_FcaEventNotificationService_onReceive_hasExtra_samDisabled()
            throws Exception {
        BroadcastReceiver receiver = captureOfBroadcastReceiver();

        when(mIntentMock.hasExtra(AppManagerConstants.EXTRA_SAM)).thenReturn(true);
        when(mIntentMock.getBooleanExtra(AppManagerConstants.EXTRA_SAM, false)).thenReturn(false);

        receiver.onReceive(mContextMock, mIntentMock);

        verifySamStatusLoging(0, 1);
    }

    @Test
    public void REF_13813_UT_021_FcaEventNotificationService_onReceive_hasNotExtra()
            throws Exception {
        BroadcastReceiver receiver = captureOfBroadcastReceiver();

        when(mIntentMock.hasExtra(AppManagerConstants.EXTRA_SAM)).thenReturn(false);

        receiver.onReceive(mContextMock, mIntentMock);

        verifySamStatusLoging(0, 0);
    }

    @Test
    public void REF_13813_UT_022_FcaEventNotificationService_onReceive_intentNull()
            throws Exception {
        BroadcastReceiver receiver = captureOfBroadcastReceiver();

        receiver.onReceive(mContextMock, null);

        verifySamStatusLoging(0, 0);
    }
}
