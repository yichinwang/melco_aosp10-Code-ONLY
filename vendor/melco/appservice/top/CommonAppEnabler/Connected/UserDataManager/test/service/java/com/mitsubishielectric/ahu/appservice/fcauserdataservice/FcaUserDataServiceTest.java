/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.fcauserdataservice;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.doAnswer;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.spy;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;
import static org.powermock.api.support.membermodification.MemberMatcher.everythingDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import android.app.ActivityManager;
import android.app.IActivityManager;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.ComponentName;
import android.content.Intent;
import android.os.Binder;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.os.Looper;
import android.os.RemoteCallbackList;
import android.os.RemoteException;

import com.fca.uconnectservice.AppManagerConstants;
import com.mitsubishielectric.ahu.appservice.fcauserdataservice.FcaUserDataServiceLog.MLog;
import com.mitsubishielectric.ahu.appservice.fcauserdataserviceinterface.IFCAIUserDataCallback;
import com.mitsubishielectric.ahu.appservice.fcauserdataserviceinterface.IFcaUserDataService;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionmanager.DeviceMirrorManager;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementService;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerService;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.IPhoneService;
import com.mitsubishielectric.ahu.lib.utillib.connections.ESMServiceConnector;
import com.mitsubishielectric.ahu.lib.utillib.connections.ServiceConnector;

import org.junit.Before;
import org.junit.runner.RunWith;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.HashMap;
import java.util.Map;

@RunWith(PowerMockRunner.class)
@PrepareForTest({com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.class,
        FcaUserDataServiceLog.class, FcaUserDataService.class, ActivityManagerAdapter.class,
        DeviceManagerAdapter.class, CmsManagerAdapter.class, PhoneManagerAdapter.class,
        SmartProjectionAdapter.class, Binder.class, Service.class,
        ESMServiceConnector.class, ServiceConnector.class, Handler.class, ActivityManager.class,
        HandlerThread.class, Looper.class, ComponentName.class, DeviceMirrorManager.class})
@SuppressStaticInitializationFor({"android.os.Binder",
        "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
        "com.mitsubishielectric.ahu.appservice.fcauserdataservice.PhoneManagerAdapter",
        "com.mitsubishielectric.ahu.appservice.fcauserdataservice.ActivityManagerAdapter",
        "com.mitsubishielectric.ahu.appservice.fcauserdataservice.CmsManagerAdapter",
        "com.mitsubishielectric.ahu.appservice.fcauserdataservice.DeviceManagerAdapter",
        "com.mitsubishielectric.ahu.appservice.fcauserdataservice.SmartProjectionAdapter"})
public class FcaUserDataServiceTest {

    private IFcaUserDataService.Stub mBinder = null;
    private FcaUserDataService mService;

    private String mDmServiceName;
    private String mPsServiceName;
    private String mDeviceMirroringServiceName;

    @Mock private static ActivityManagerAdapter mAMAdapterMock;
    @Mock private static DeviceManagerAdapter mDMAdapterMock;
    @Mock private static CmsManagerAdapter mCMSAdapterMock;
    @Mock private static PhoneManagerAdapter mPMAdapterMock;
    @Mock private static SmartProjectionAdapter mSPAdapterMock;
    @Mock private IActivityManager mIActivityManagerMock;
    @Mock private IFCAIUserDataCallback mFcaUserDataCallbackMock;
    @Mock private ESMServiceConnector mEsmConnectorCMSMock;
    @Mock private ServiceConnector mServiceConnectorDMSMock;
    @Mock private ServiceConnector mServiceConnectorPSMock;
    @Mock private ServiceConnector mServiceConnectorDMMMock;
    @Mock private HandlerThread mHandlerThreadMock;
    @Mock private Looper mLooperMock;
    @Mock private RemoteCallbackList mRemoteCallbackListMock;
    @Mock private IBinder mIBinderMock;

    // mocks that should be created with PowerMockito
    private Handler mHandlerMock = mock(Handler.class);
    private ComponentName mComponentNameMock = mock(ComponentName.class);

    @Before
    public void before() throws Exception {
        suppress(everythingDeclaredIn(Binder.class));
        suppress(everythingDeclaredIn(Service.class));
        suppress(everythingDeclaredIn(com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.class));

        MockitoAnnotations.openMocks(this);

        mockStatic(ActivityManagerAdapter.class);
        mockStatic(DeviceManagerAdapter.class);
        mockStatic(CmsManagerAdapter.class);
        mockStatic(PhoneManagerAdapter.class);
        mockStatic(SmartProjectionAdapter.class);
        when(ActivityManagerAdapter.getInstance()).thenReturn(mAMAdapterMock);
        when(DeviceManagerAdapter.getInstance()).thenReturn(mDMAdapterMock);
        when(CmsManagerAdapter.getInstance()).thenReturn(mCMSAdapterMock);
        when(PhoneManagerAdapter.getInstance()).thenReturn(mPMAdapterMock);
        when(SmartProjectionAdapter.getInstance()).thenReturn(mSPAdapterMock);
        mockStatic(ActivityManager.class);
        when(ActivityManager.getService()).thenReturn(mIActivityManagerMock);
        mockStatic(DeviceMirrorManager.class);
        mockStatic(MLog.class);
        whenNew(HandlerThread.class).withAnyArguments().thenReturn(mHandlerThreadMock);
        whenNew(Handler.class).withAnyArguments().thenReturn(mHandlerMock);

        // create instances for units under test
        mService = new FcaUserDataService();
        mBinder = (IFcaUserDataService.Stub) mService.onBind(new Intent());

        // set internal state of service connectors
        Whitebox.setInternalState(mService, "mServiceConnectorDMS", mServiceConnectorDMSMock);
        Whitebox.setInternalState(mService, "mEsmConnectorCMS", mEsmConnectorCMSMock);
        Whitebox.setInternalState(mService, "mServiceConnectorPS", mServiceConnectorPSMock);
        Whitebox.setInternalState(mService, "mServiceConnectorDMM", mServiceConnectorDMMMock);
        Whitebox.setInternalState(mService, "mAidlUserDataCallbacks", mRemoteCallbackListMock);

        // get package names of the services
        mDmServiceName = Whitebox.getInternalState(FcaUserDataService.class, "DMS_SERVICE");
        mPsServiceName = Whitebox.getInternalState(FcaUserDataService.class, "PHONE_SERVICE_CLASS_NAME");
        mDeviceMirroringServiceName = Whitebox.getInternalState(FcaUserDataService.class, "DEVICE_MIRROR_SERVICE_NAME");
    }

    private void mockSpyServiceToCallOnReceive(Service spyService, Context context, Intent intent) {
        doAnswer(invocation -> {
                BroadcastReceiver b = (BroadcastReceiver) invocation.getArgument(0);
                b.onReceive(context, intent);
                return null;
            }).when(spyService).registerReceiver(any(), any(), any(), eq(null));
    }

    @Test
    public void REF_19464_UT_001_FcaUserDataService_onCreate() {
        mService.onCreate();

        verifyStatic(MLog.class);
        MLog.i(FcaUserDataServiceLog.FUNC_ID,
                FcaUserDataServiceLog.LOG_ID_ON_CREATE);
        verifyStatic(MLog.class);
        MLog.initialize(FcaUserDataServiceLog.FUNC_ID, FcaUserDataServiceLog.logMessageFormats);

        verify(mAMAdapterMock)
                .initializeCallback(mHandlerMock, mRemoteCallbackListMock);
        verify(mAMAdapterMock)
                .initializeConnection(any(IActivityManager.class));
        verify(mDMAdapterMock)
                .initializeCallback(mHandlerMock, mRemoteCallbackListMock);
        verify(mCMSAdapterMock)
                .initializeCallback(mHandlerMock, mRemoteCallbackListMock);
        verify(mPMAdapterMock)
                .initializeCallback(mHandlerMock, mRemoteCallbackListMock);
        verify(mSPAdapterMock)
                .initializeCallback(mHandlerMock, mRemoteCallbackListMock);

        verify(mServiceConnectorDMSMock).connectToService();
        verify(mEsmConnectorCMSMock).connectToService();
        verify(mServiceConnectorPSMock).connectToService();
        verify(mServiceConnectorDMMMock).connectToService();

        verify(mHandlerThreadMock).start();
    }

    @Test
    public void REF_19464_UT_002_FcaUserDataService_onDestroy() {
        when(mHandlerMock.getLooper()).thenReturn(mLooperMock);

        mService.onCreate();
        mService.onDestroy();

        verifyStatic(MLog.class);
        MLog.i(FcaUserDataServiceLog.FUNC_ID,
                FcaUserDataServiceLog.LOG_ID_ON_DESTROY);
        verifyStatic(MLog.class);
        MLog.terminate(FcaUserDataServiceLog.FUNC_ID);

        verify(mAMAdapterMock).terminateConnection();
        verify(mDMAdapterMock).terminateConnection();
        verify(mCMSAdapterMock).terminateConnection();
        verify(mPMAdapterMock).terminateConnection();
        verify(mSPAdapterMock).terminateConnection();

        verify(mServiceConnectorDMSMock).disconnectFromService();
        verify(mEsmConnectorCMSMock).disconnectFromService();
        verify(mServiceConnectorPSMock).disconnectFromService();
        verify(mServiceConnectorDMMMock).disconnectFromService();

        verify(mLooperMock).quit();
    }

    @Test
    public void REF_19464_UT_003_FcaUserDataService_onStartCommand() {
        Intent intent = new Intent();
        int flags = 1;
        int startId = 2;

        FcaUserDataService spyService = spy(mService);
        spyService.onCreate();
        spyService.onStartCommand(intent, flags, startId);

        verify((Service)spyService).onStartCommand(intent, flags, startId);
        verifyStatic(MLog.class);
        MLog.i(FcaUserDataServiceLog.FUNC_ID,
                FcaUserDataServiceLog.LOG_ID_ON_START_COMMAND, flags);
    }

    @Test
    public void REF_19464_UT_004_FcaUserDataService_initManager_wrong_ComponentName() {
        String className = "Non-existing ClassName";
        when(mComponentNameMock.getClassName()).thenReturn(className);

        mService.initManager(mComponentNameMock, mIBinderMock);

        verifyStatic(MLog.class);
        MLog.i(FcaUserDataServiceLog.FUNC_ID,
                FcaUserDataServiceLog.LOG_ID_INIT_MANAGER, className);

        verifyStatic(MLog.class);
        MLog.w(FcaUserDataServiceLog.FUNC_ID,
                FcaUserDataServiceLog.LOG_ID_UPDATE_BINDER_UNKNOWN_CLASS_NAME, className);
    }

    @Test
    public void REF_19464_UT_005_FcaUserDataService_initManager_CMS() {
        IConnectionManagementService.Stub stub = mock(IConnectionManagementService.Stub.class);
        IConnectionManagementService binder = mock(IConnectionManagementService.class);
        when(stub.asInterface(mIBinderMock)).thenReturn(binder);
        when(mComponentNameMock.getClassName()).thenReturn(Const.CMS_SERVICE);

        mService.initManager(mComponentNameMock, mIBinderMock);

        verifyStatic(MLog.class);
        MLog.i(FcaUserDataServiceLog.FUNC_ID,
                FcaUserDataServiceLog.LOG_ID_INIT_MANAGER, Const.CMS_SERVICE);

        verify(mCMSAdapterMock).initializeConnection(binder);
    }

    @Test
    public void REF_19464_UT_006_FcaUserDataService_initManager_DM() {
        IDeviceManagerService.Stub stub = mock(IDeviceManagerService.Stub.class);
        IDeviceManagerService binder = mock(IDeviceManagerService.class);
        when(stub.asInterface(mIBinderMock)).thenReturn(binder);
        when(mComponentNameMock.getClassName()).thenReturn(mDmServiceName);

        mService.initManager(mComponentNameMock, mIBinderMock);

        verifyStatic(MLog.class);
        MLog.i(FcaUserDataServiceLog.FUNC_ID,
                FcaUserDataServiceLog.LOG_ID_INIT_MANAGER, mDmServiceName);

        verify(mDMAdapterMock).initializeConnection(binder);
    }

    @Test
    public void REF_19464_UT_007_FcaUserDataService_initManager_PS() {
        IPhoneService.Stub stub = mock(IPhoneService.Stub.class);
        IPhoneService binder = mock(IPhoneService.class);
        when(stub.asInterface(mIBinderMock)).thenReturn(binder);
        when(mComponentNameMock.getClassName()).thenReturn(mPsServiceName);

        mService.initManager(mComponentNameMock, mIBinderMock);

        verifyStatic(MLog.class);
        MLog.i(FcaUserDataServiceLog.FUNC_ID,
                FcaUserDataServiceLog.LOG_ID_INIT_MANAGER, mPsServiceName);

        verify(mPMAdapterMock).initializeConnection(binder);
    }

    @Test
    public void REF_19464_UT_008_FcaUserDataService_initManager_DEVICE_MIRRORING() {
        DeviceMirrorManager binder = mock(DeviceMirrorManager.class);
        when(DeviceMirrorManager.getInstance()).thenReturn(binder);
        when(mComponentNameMock.getClassName()).thenReturn(mDeviceMirroringServiceName);

        mService.initManager(mComponentNameMock, mIBinderMock);

        verifyStatic(MLog.class);
        MLog.i(FcaUserDataServiceLog.FUNC_ID,
                FcaUserDataServiceLog.LOG_ID_INIT_MANAGER, mDeviceMirroringServiceName);

        verifyStatic(DeviceMirrorManager.class);
        DeviceMirrorManager.setBinder(mIBinderMock);

        verify(mSPAdapterMock).initializeConnection(binder);
    }

    @Test
    public void REF_19464_UT_009_FcaUserDataService_uninitManager_CMS() {
        when(mComponentNameMock.getClassName()).thenReturn(Const.CMS_SERVICE);

        mService.uninitManager(mComponentNameMock);

        verifyStatic(MLog.class);
        MLog.i(FcaUserDataServiceLog.FUNC_ID,
                FcaUserDataServiceLog.LOG_ID_UNINIT_MANAGER, Const.CMS_SERVICE);

        verify(mCMSAdapterMock).terminateConnection();
    }

    @Test
    public void REF_19464_UT_010_FcaUserDataService_uninitManager_DM() {
        when(mComponentNameMock.getClassName()).thenReturn(mDmServiceName);

        mService.uninitManager(mComponentNameMock);

        verifyStatic(MLog.class);
        MLog.i(FcaUserDataServiceLog.FUNC_ID,
                FcaUserDataServiceLog.LOG_ID_UNINIT_MANAGER, mDmServiceName);

        verify(mDMAdapterMock).terminateConnection();
    }

    @Test
    public void REF_19464_UT_011_FcaUserDataService_uninitManager_PS() {
        when(mComponentNameMock.getClassName()).thenReturn(mPsServiceName);

        mService.uninitManager(mComponentNameMock);

        verifyStatic(MLog.class);
        MLog.i(FcaUserDataServiceLog.FUNC_ID,
                FcaUserDataServiceLog.LOG_ID_UNINIT_MANAGER, mPsServiceName);

        verify(mPMAdapterMock).terminateConnection();
    }

    @Test
    public void REF_19464_UT_012_FcaUserDataService_uninitManager_DEVICE_MIRRORING() {
        when(mComponentNameMock.getClassName()).thenReturn(mDeviceMirroringServiceName);

        mService.uninitManager(mComponentNameMock);

        verifyStatic(MLog.class);
        MLog.i(FcaUserDataServiceLog.FUNC_ID,
                FcaUserDataServiceLog.LOG_ID_UNINIT_MANAGER, mDeviceMirroringServiceName);

        verify(mSPAdapterMock).terminateConnection();
    }

    @Test
    public void REF_19464_UT_013_FcaUserDataService_sam_nullIntent() {
        FcaUserDataService spyService = spy(mService);
        mockSpyServiceToCallOnReceive(spyService, null, null);

        spyService.onCreate();

        verifyStatic(MLog.class);
        MLog.i(FcaUserDataServiceLog.FUNC_ID,
                FcaUserDataServiceLog.LOG_ID_ON_SAM_STATUS_RECEIVED);
        verifyStatic(MLog.class, never());
        MLog.i(eq(FcaUserDataServiceLog.FUNC_ID),
                eq(FcaUserDataServiceLog.LOG_ID_SAM_CURRENT_SAM_STATUS), any());
    }

    @Test
    public void REF_19464_UT_014_FcaUserDataService_sam_intentNoExtra() {
        FcaUserDataService spyService = spy(mService);
        mockSpyServiceToCallOnReceive(spyService, null, new Intent());

        spyService.onCreate();

        verifyStatic(MLog.class);
        MLog.i(FcaUserDataServiceLog.FUNC_ID,
                FcaUserDataServiceLog.LOG_ID_ON_SAM_STATUS_RECEIVED);
        verifyStatic(MLog.class, never());
        MLog.i(eq(FcaUserDataServiceLog.FUNC_ID),
                eq(FcaUserDataServiceLog.LOG_ID_SAM_CURRENT_SAM_STATUS), any());
    }

    @Test
    public void REF_19464_UT_015_FcaUserDataService_sam_intent_setTrue() {
        Intent intentMock = mock(Intent.class);
        when(intentMock.hasExtra(AppManagerConstants.EXTRA_SAM))
                .thenReturn(true);
        when(intentMock.getBooleanExtra(AppManagerConstants.EXTRA_SAM, false))
                .thenReturn(true);

        FcaUserDataService spyService = spy(mService);
        mockSpyServiceToCallOnReceive(spyService, null, intentMock);

        spyService.onCreate();

        verifyStatic(MLog.class);
        MLog.i(FcaUserDataServiceLog.FUNC_ID,
                FcaUserDataServiceLog.LOG_ID_ON_SAM_STATUS_RECEIVED);
        verifyStatic(MLog.class);
        MLog.i(eq(FcaUserDataServiceLog.FUNC_ID),
                eq(FcaUserDataServiceLog.LOG_ID_SAM_CURRENT_SAM_STATUS), eq(1));
    }

    @Test
    public void REF_19464_UT_016_FcaUserDataService_sam_intent_setFalse() {
        Intent intentMock = mock(Intent.class);
        when(intentMock.hasExtra(AppManagerConstants.EXTRA_SAM))
                .thenReturn(true);
        when(intentMock.getBooleanExtra(AppManagerConstants.EXTRA_SAM, false))
                .thenReturn(false);

        FcaUserDataService spyService = spy(mService);
        mockSpyServiceToCallOnReceive(spyService, null, intentMock);

        spyService.onCreate();

        verifyStatic(MLog.class);
        MLog.i(FcaUserDataServiceLog.FUNC_ID,
                FcaUserDataServiceLog.LOG_ID_ON_SAM_STATUS_RECEIVED);
        verifyStatic(MLog.class);
        MLog.i(eq(FcaUserDataServiceLog.FUNC_ID),
                eq(FcaUserDataServiceLog.LOG_ID_SAM_CURRENT_SAM_STATUS), eq(0));
    }

    @Test
    public void REF_19464_UT_017_FcaUserDataService_sam_changedToTrue() throws RemoteException {
        Intent intentMock = mock(Intent.class);
        when(intentMock.hasExtra(AppManagerConstants.EXTRA_SAM))
                .thenReturn(true);
        when(intentMock.getBooleanExtra(AppManagerConstants.EXTRA_SAM, false))
                .thenReturn(true);

        FcaUserDataService spyService = spy(mService);
        mockSpyServiceToCallOnReceive(spyService, null, intentMock);

        spyService.onCreate();
        mService.onCreate();
        mBinder = (IFcaUserDataService.Stub) spyService.onBind(new Intent());
        mBinder.getProjectionStatus();

        verifyStatic(MLog.class);
        MLog.i(FcaUserDataServiceLog.FUNC_ID,
                FcaUserDataServiceLog.LOG_ID_SAM_STATUS_REQUEST_SENT);
        verifyStatic(MLog.class, never());
        MLog.i(FcaUserDataServiceLog.FUNC_ID,
                FcaUserDataServiceLog.LOG_ID_SAM_DISABLED_CHECK_PERMISSION);
    }

    @Test
    public void REF_19464_UT_018_FcaUserDataService_binder_getProjectionStatus_true()
            throws RemoteException {
        mService.onCreate();
        when(mAMAdapterMock.getProjectionStatus()).thenReturn(true);

        assertEquals(true, mBinder.getProjectionStatus());
        verifyStatic(MLog.class);
        MLog.i(FcaUserDataServiceLog.FUNC_ID,
                FcaUserDataServiceLog.LOG_ID_GET_PROJECTION_STATUS, 1);
    }

    @Test
    public void REF_19464_UT_019_FcaUserDataService_binder_getUSBPowerLoadStatus()
            throws RemoteException {
        mService.onCreate();
        HashMap<String, Float> expectedVal = new HashMap<>();
        when(mCMSAdapterMock.getUSBPowerLoadStatus()).thenReturn(expectedVal);

        assertEquals(expectedVal, mBinder.getUSBPowerLoadStatus());
        verifyStatic(MLog.class);
        MLog.i(FcaUserDataServiceLog.FUNC_ID,
                FcaUserDataServiceLog.LOG_ID_GET_USB_POWER_LOAD_STATUS);
    }

    @Test
    public void REF_19464_UT_020_FcaUserDataService_binder_getUSBPortUsage()
            throws RemoteException {
        mService.onCreate();
        HashMap<String, Integer> expectedVal = new HashMap<>();
        when(mCMSAdapterMock.getUSBPortUsage()).thenReturn(expectedVal);

        assertEquals(expectedVal, mBinder.getUSBPortUsage());
        verifyStatic(MLog.class);
        MLog.i(FcaUserDataServiceLog.FUNC_ID,
                FcaUserDataServiceLog.LOG_ID_GET_USB_PORT_USAGE);
    }

    @Test
    public void REF_19464_UT_021_FcaUserDataService_binder_getConnectedDevices()
            throws RemoteException {
        mService.onCreate();
        HashMap<String, Integer> expectedVal = new HashMap<>();
        when(mDMAdapterMock.getConnectedDevices()).thenReturn(expectedVal);

        assertEquals(expectedVal, mBinder.getConnectedDevices());
        verifyStatic(MLog.class);
        MLog.i(FcaUserDataServiceLog.FUNC_ID,
                FcaUserDataServiceLog.LOG_ID_GET_CONNECTED_DEVICES);
    }

    @Test
    public void REF_19464_UT_022_FcaUserDataService_binder_getDevicePhoneCallStatus_HFP()
            throws RemoteException {
        mService.onCreate();
        HashMap<String, Integer> expectedVal = new HashMap<>();
        HashMap<String, Integer> notexpectedVal = new HashMap<>();
        when(mPMAdapterMock.getDevicePhoneCallStatus()).thenReturn(expectedVal);
        when(mSPAdapterMock.getDevicePhoneCallStatus()).thenReturn(notexpectedVal);
        when(mDMAdapterMock.getTypeOfCurrentConnectedDevice())
                .thenReturn(DeviceManagerAdapter.ConnectionType.HFP_PROTOCOL_CONNECTION);

        assertEquals(expectedVal, mBinder.getDevicePhoneCallStatus());
        verifyStatic(MLog.class);
        MLog.i(FcaUserDataServiceLog.FUNC_ID,
                FcaUserDataServiceLog.LOG_ID_GET_DEVICE_PHONE_CALL_STATUS);
    }

    @Test
    public void REF_19464_UT_023_FcaUserDataService_binder_getDevicePhoneCallStatus_PROJ()
            throws RemoteException {
        mService.onCreate();
        HashMap<String, Integer> expectedVal = new HashMap<>();
        HashMap<String, Integer> notexpectedVal = new HashMap<>();
        when(mPMAdapterMock.getDevicePhoneCallStatus()).thenReturn(notexpectedVal);
        when(mSPAdapterMock.getDevicePhoneCallStatus()).thenReturn(expectedVal);
        when(mDMAdapterMock.getTypeOfCurrentConnectedDevice())
                .thenReturn(DeviceManagerAdapter.ConnectionType.PROJECTION_CONNECTION);

        assertEquals(expectedVal, mBinder.getDevicePhoneCallStatus());
        verifyStatic(MLog.class);
        MLog.i(FcaUserDataServiceLog.FUNC_ID,
                FcaUserDataServiceLog.LOG_ID_GET_DEVICE_PHONE_CALL_STATUS);
    }

    @Test
    public void REF_19464_UT_024_FcaUserDataService_binder_getDevicePhoneCallStatus_NOCONNECTIONS()
            throws RemoteException {
        mService.onCreate();
        HashMap<String, Integer> expectedVal = new HashMap<>();
        HashMap<String, Integer> notexpectedVal = new HashMap<>();
        when(mPMAdapterMock.getDevicePhoneCallStatus()).thenReturn(notexpectedVal);
        when(mSPAdapterMock.getDevicePhoneCallStatus()).thenReturn(notexpectedVal);
        when(mDMAdapterMock.getTypeOfCurrentConnectedDevice())
                .thenReturn(DeviceManagerAdapter.ConnectionType.NO_CONNECTIONS);

        assertEquals(expectedVal, mBinder.getDevicePhoneCallStatus());
        verifyStatic(MLog.class);
        MLog.i(FcaUserDataServiceLog.FUNC_ID,
                FcaUserDataServiceLog.LOG_ID_GET_DEVICE_PHONE_CALL_STATUS);
    }
    @Test
    public void REF_19464_UT_025_FcaUserDataService_binder_registerUserDataCallback_null_callback()
            throws RemoteException {
        boolean status = mBinder.registerUserDataCallback(null);

        verifyStatic(MLog.class);
        MLog.i(FcaUserDataServiceLog.FUNC_ID, FcaUserDataServiceLog.LOG_ID_REGISTER_USER_DATA_CALLBACK);
        assertEquals("The operation should be cancelled if null callback has been passed, so false should be returned",
                false, status);
    }

    @Test
    public void REF_19464_UT_026_FcaUserDataService_binder_registerUserDataCallback_valid_callback()
            throws RemoteException {
        when(mRemoteCallbackListMock.register(any())).thenReturn(true);

        boolean status = mBinder.registerUserDataCallback(mFcaUserDataCallbackMock);

        verifyStatic(MLog.class);
        MLog.i(FcaUserDataServiceLog.FUNC_ID, FcaUserDataServiceLog.LOG_ID_REGISTER_USER_DATA_CALLBACK);
        assertEquals("The operation should be successfull if valid callback has been passed, so true should be returned",
                true, status);
    }

    @Test
    public void REF_19464_UT_027_FcaUserDataService_binder_unregisterUserDataCallback_nullCallback()
            throws RemoteException {
        boolean status = mBinder.unregisterUserDataCallback(null);

        verifyStatic(MLog.class);
        MLog.i(FcaUserDataServiceLog.FUNC_ID, FcaUserDataServiceLog.LOG_ID_UNREGISTER_USER_DATA_CALLBACK);
        assertEquals("The operation should be cancelled if null callback has been passed, so false should be returned",
                false, status);
    }

    @Test
    public void REF_19464_UT_028_FcaUserDataService_binder_unregisterUserDataCallback_validCallb()
            throws RemoteException {
        when(mRemoteCallbackListMock.unregister(any())).thenReturn(true);

        boolean status = mBinder.unregisterUserDataCallback(mFcaUserDataCallbackMock);

        verifyStatic(MLog.class);
        MLog.i(FcaUserDataServiceLog.FUNC_ID, FcaUserDataServiceLog.LOG_ID_UNREGISTER_USER_DATA_CALLBACK);
        assertEquals("The operation should be successfull if valid callback has been passed, so true should be returned",
                true, status);
    }
}
