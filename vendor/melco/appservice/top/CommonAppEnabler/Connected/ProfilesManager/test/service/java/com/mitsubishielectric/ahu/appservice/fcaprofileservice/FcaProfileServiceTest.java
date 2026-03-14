/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaprofileservice;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;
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
import android.content.pm.PackageManager;
import android.os.Binder;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.RemoteCallbackList;

import com.fca.uconnectservice.AppManagerConstants;
import com.mitsubishielectric.ahu.appservice.fcaprofileserviceinterface.IFcaFailCallback;
import com.mitsubishielectric.ahu.appservice.fcaprofileserviceinterface.IFcaProfileChangeCallback;
import com.mitsubishielectric.ahu.appservice.fcaprofileserviceinterface.IFcaProfileService;
import com.mitsubishielectric.ahu.appservice.fcaprofileserviceinterface.IFcaSyncTypeCallback;
import com.mitsubishielectric.ahu.appservice.fcaprofileserviceinterface.ParselFCAProfile;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.IFeatureSetService;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountServiceCallback;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.VehicleConfigManagerAdapter;
import com.mitsubishielectric.ahu.lib.utillib.genresolver.GenResolverFactory;
import com.mitsubishielectric.ahu.lib.utillib.genresolver.EGeneration;
import com.mitsubishielectric.ahu.lib.utillib.connections.ESMServiceConnector;
import com.mitsubishielectric.ahu.lib.utillib.genresolver.IGenResolver;
import com.mitsubishielectric.ahu.lib.utillib.genresolver.IGenResolver.IGenSwitchCallback;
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
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.SecurityException;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

@RunWith(PowerMockRunner.class)
@PrepareForTest(value = {Binder.class, ComponentName.class, ContextWrapper.class,
        FcaProfileService.class, FeatureSetAdapter.class, GenResolverFactory.class, Handler.class,
        IFeatureSetService.Stub.class, IPersonalAccountServiceCallback.Stub.class,  Looper.class,
        MLog.class, PackageManager.class, ParselFCAProfile.class, PersonalAccountAdapter.class,
        VehicleConfigManager.class},
        fullyQualifiedNames = {
                "com.mitsubishielectric.ahu.appservice.fcaprofileservice.FcaProfileService*"})
@SuppressStaticInitializationFor({
        "com.mitsubishielectric.ahu.appservice.fcaprofileservice.PersonalAccountAdapter",
        "com.mitsubishielectric.ahu.appservice.fcaprofileservice.ProfileDataConverter",
        "com.mitsubishielectric.ahu.appservice.fcaprofileservice.ProfilesDataStorageManager",
        "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
        "com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.VehicleConfigManagerAdapter"})
public class FcaProfileServiceTest {

    private final String AIDL_FCA_SYNC_TYPE_CALLBACK_FIELD = "mIFcaSyncTypeCallback";
    private final String AIDL_FCA_PROFILE_CHANGE_CALLBACK_FIELD = "mIFcaProfileChangeCallback";
    private final String EMPTY_STRING = "";
    private final String FCA_DETERMINE_CALLING_PACKAGE_MANE_METHOD = "determineCallingPackageName";
    private final String FCA_PACKAGE_NAME_BASE = "com.fca.uconnect.";
    private final String FEATURE_SET_SERVICE =
            "com.mitsubishielectric.ahu.appservice.featuresetservice.FeatureSetService";
    private final String SAM_STATUS_FIELD_NAME = "mSamStatus";
    private final String SAM_STATUS_RECEIVED_FIELD_NAME = "mSamStatusReceived";
    private final String SOME_CLASS_NAME = "MyClass";
    private final String SOME_KEY_NAME = "someKey";
    private final String SOME_VALUE_NAME = "someValue";

    private final int VALUE_INVALID = -1;

    private final int VALUE_TYPE_FULL = 0;
    private final int VALUE_TYPE_DIFF = 1;

    private final int VALUE_DOWNLOAD_SYNC_TYPE_AUTO = 0;
    private final int VALUE_DOWNLOAD_SYNC_TYPE_MANUAL = 1;
    private final int VALUE_UPLOAD_SYNC_TYPE_AUTO = 0;
    private final int VALUE_UPLOAD_SYNC_TYPE_MANUAL = 1;

    @Mock private Binder mBinderMock;
    @Mock private ComponentName mComponentNameMock;
    @Mock private Context mContextMock;
    @Mock private ESMServiceConnector mESMServiceConnectorMock;
    @Mock private FeatureSetAdapter mFeatureSetAdapterMock;
    @Mock private GenResolverFactory mGenResolverFactoryMock;
    @Mock private IBinder mIBinderMock;
    @Mock private IFcaFailCallback mIFcaFailCallbackMock;
    @Mock private IFcaProfileChangeCallback mIFcaProfileChangeCallbackMock;
    @Mock private IFcaSyncTypeCallback mIFcaSyncTypeCallbackMock;
    @Mock private IGenResolver mIGenResolverMock;
    @Mock private Intent mIntentMock;
    @Mock private IntentFilter mIntentFilterMock;
    @Mock private Looper mLooperMock;
    @Mock private PackageManager mPackageManagerMock;
    @Mock private ParselFCAProfile mParselFCAProfileMock;
    @Mock private PersonalAccountAdapter mPersonalAccountAdapterMock;
    @Mock private ProfilesDataStorageManager mProfilesDataStorageManagerMock;
    @Mock private RemoteCallbackList mRemoteCallbackListMock;
    @Mock private ServiceConnector mFeatureSetConnector;
    @Mock private ServiceConnector mPersonalAccoutConnector;
    @Mock private VehicleConfigManager mVehicleConfigManagerMock;
    @Mock private VehicleConfigManagerAdapter mVehicleConfigManagerAdapterMock;

    @Captor private ArgumentCaptor<BroadcastReceiver> mBroadcastReceiverCaptor;

    // PowerMockito mocks
    private Handler mHandlerMock = mock(Handler.class);

    private FcaProfileService mFcaProfileService;
    private FcaProfileService mServiceClassSpy;
    private IFcaProfileService.Stub mBinder;

    @Before
    public void setup() throws Exception {
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(Binder.class));
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(ContextWrapper.class));

        mockStatic(FeatureSetAdapter.class);
        mockStatic(GenResolverFactory.class);
        mockStatic(IFeatureSetService.Stub.class);
        mockStatic(IPersonalAccountServiceCallback.Stub.class);
        mockStatic(MLog.class);
        mockStatic(PersonalAccountAdapter.class);
        mockStatic(ProfileDataConverter.class);
        mockStatic(ProfilesDataStorageManager.class);
        mockStatic(VehicleConfigManager.class);
        mockStatic(VehicleConfigManagerAdapter.class);

        when(PersonalAccountAdapter.getInstance()).thenReturn(mPersonalAccountAdapterMock);
        when(FeatureSetAdapter.getInstance()).thenReturn(mFeatureSetAdapterMock);
        when(ProfilesDataStorageManager.getInstance()).thenReturn(mProfilesDataStorageManagerMock);
        when(mPersonalAccountAdapterMock.setCallbacksHandler(any())).thenReturn(
                mPersonalAccountAdapterMock);
        when(mPersonalAccountAdapterMock.setFailCallbacks(any())).thenReturn(
                mPersonalAccountAdapterMock);
        when(mPersonalAccountAdapterMock.setProfileChangeCallbacks(any())).thenReturn(
                mPersonalAccountAdapterMock);
        when(mPersonalAccountAdapterMock.setSyncTypeCallbacks(any())).thenReturn(
                mPersonalAccountAdapterMock);
        when(VehicleConfigManagerAdapter.getInstance()).thenReturn(
                mVehicleConfigManagerAdapterMock);

        whenNew(ESMServiceConnector.class).withAnyArguments().thenReturn(mESMServiceConnectorMock);
        whenNew(Handler.class).withAnyArguments().thenReturn(mHandlerMock);
        whenNew(Intent.class).withAnyArguments().thenReturn(mIntentMock);
        whenNew(IntentFilter.class).withAnyArguments().thenReturn(mIntentFilterMock);
        whenNew(RemoteCallbackList.class).withNoArguments().thenReturn(mRemoteCallbackListMock);
        whenNew(ServiceConnector.class).withAnyArguments().thenReturn(mPersonalAccoutConnector,
                mFeatureSetConnector);

        mFcaProfileService = new FcaProfileService();

        mServiceClassSpy = spy(FcaProfileService.class);
        mBinder = (IFcaProfileService.Stub)mServiceClassSpy.onBind(mIntentMock);
    }

    private void verifyOnReceive(boolean samStatus, boolean samStatusReceived) {
        AtomicBoolean expectedSamStatus = Whitebox.getInternalState(mFcaProfileService,
                SAM_STATUS_FIELD_NAME);
        AtomicBoolean expectedSamStatusReceived = Whitebox.getInternalState(mFcaProfileService,
                SAM_STATUS_RECEIVED_FIELD_NAME);

        assertEquals(expectedSamStatus.get(), samStatus);
        assertEquals(expectedSamStatusReceived.get(), samStatusReceived);
    }

    private BroadcastReceiver captureOfSamBroadcastReceiver() {
        FcaProfileService serviceObjectSpy = spy(mFcaProfileService);
        serviceObjectSpy.onCreate();
        verify(serviceObjectSpy).registerReceiver(mBroadcastReceiverCaptor.capture(),
                eq(mIntentFilterMock), eq(AppManagerConstants.PERMISSION_SAM_STATUS), eq(null));
        return mBroadcastReceiverCaptor.getValue();
    }

    private BroadcastReceiver captureOfRtnBroadcastReceiver() {
        FcaProfileService serviceObjectSpy = spy(mFcaProfileService);
        serviceObjectSpy.onCreate();
        verify(serviceObjectSpy).registerReceiver(mBroadcastReceiverCaptor.capture(),
                eq(mIntentFilterMock), eq(AppManagerConstants.PERMISSION_RTN_EVENT), eq(null));
        return mBroadcastReceiverCaptor.getValue();
    }

    @Test
    public void REF_9012_UT_001_onBind() throws Exception {
        whenNew(Intent.class).withAnyArguments().thenReturn(mIntentMock);
        assertNotNull(mFcaProfileService.onBind(mIntentMock));
    }

    @Test
    public void REF_9012_UT_002_onStartCommand() {
        assertEquals(Service.START_STICKY,
                mFcaProfileService.onStartCommand(mIntentMock, Service.START_FLAG_RETRY, 0));
    }

    @Test
    public void REF_9012_UT_003_onCreate() throws Exception {
        FcaProfileService serviceObjectSpy = spy(mFcaProfileService);

        serviceObjectSpy.onCreate();

        verifyStatic(MLog.class);
        MLog.initialize(FcaProfileServiceLog.FUNC_ID, FcaProfileServiceLog.logMessageFormats);
        verifyStatic(MLog.class);
        MLog.initialize(FcaProfileServiceLog.FUNC_ID_CAE_PROFILE_DATA,
                FcaProfileServiceLog.caeProfileData);

        verify(serviceObjectSpy).registerReceiver(mBroadcastReceiverCaptor.capture(),
                eq(mIntentFilterMock), eq(AppManagerConstants.PERMISSION_SAM_STATUS), eq(null));
        verify(serviceObjectSpy).registerReceiver(mBroadcastReceiverCaptor.capture(),
                eq(mIntentFilterMock), eq(AppManagerConstants.PERMISSION_RTN_EVENT), eq(null));

        verify(mPersonalAccountAdapterMock).setCallbacksHandler(any());
        verify(mPersonalAccountAdapterMock).setFailCallbacks(any());
        verify(mPersonalAccountAdapterMock).setProfileChangeCallbacks(any());
        verify(mPersonalAccountAdapterMock).setSyncTypeCallbacks(any());

        verify(mPersonalAccoutConnector).connectToService();
        verify(mFeatureSetConnector).connectToService();
        verify(mESMServiceConnectorMock).connectToService();
    }

    @Test
    public void REF_9012_UT_004_onDestroy() {
        FcaProfileService serviceObjectSpy = spy(mFcaProfileService);

        when(mHandlerMock.getLooper()).thenReturn(mLooperMock);

        serviceObjectSpy.onCreate();
        serviceObjectSpy.onDestroy();

        verify(mFeatureSetAdapterMock).terminateConnection();
        verify(mPersonalAccountAdapterMock).terminateConnection();
        verify(mVehicleConfigManagerAdapterMock).terminateConnection();

        verify(mFeatureSetConnector).disconnectFromService();
        verify(mPersonalAccoutConnector).disconnectFromService();
        verify(mESMServiceConnectorMock).disconnectFromService();

        verify(mHandlerMock).getLooper();
        verify(mLooperMock).quit();

        BroadcastReceiver mSamStatusReceiver = captureOfSamBroadcastReceiver();
        BroadcastReceiver mRtnEventReceiver = captureOfRtnBroadcastReceiver();

        verify(serviceObjectSpy).unregisterReceiver(mSamStatusReceiver);
        verify(serviceObjectSpy).unregisterReceiver(mRtnEventReceiver);

        verifyStatic(MLog.class);
        MLog.terminate(FcaProfileServiceLog.FUNC_ID_CAE_PROFILE_DATA);
        verifyStatic(MLog.class);
        MLog.terminate(FcaProfileServiceLog.FUNC_ID);
    }

   @Test
   public void REF_9012_UT_005_initManagerFeatureSetService_true() {
        when(mComponentNameMock.getClassName()).thenReturn(FEATURE_SET_SERVICE);
        when(mFeatureSetAdapterMock.initializeConnection(any())).thenReturn(true);

        assertTrue(mFcaProfileService.initManager(mComponentNameMock, mIBinderMock));
        verify(mFeatureSetAdapterMock).initializeConnection(any());
    }

    @Test
    public void REF_9012_UT_006_initManagerFeatureSetService_false() {
        when(mComponentNameMock.getClassName()).thenReturn(FEATURE_SET_SERVICE);
        when(mFeatureSetAdapterMock.initializeConnection(any())).thenReturn(false);

        assertFalse(mFcaProfileService.initManager(mComponentNameMock, mIBinderMock));
        verify(mFeatureSetAdapterMock).initializeConnection(any());
    }

    @Test
    public void REF_9012_UT_007_initManagerPersonalAccountService_true() {
        when(mComponentNameMock.getClassName()).thenReturn(
                PersonalAccountListenerConstants.PROFILE_SERVICE_PACKAGE_NAME
                + PersonalAccountListenerConstants.PROFILE_SERVICE_CLASS_NAME);
        when(mPersonalAccountAdapterMock.initializeConnection(any())).thenReturn(true);

        assertTrue(mFcaProfileService.initManager(mComponentNameMock, mIBinderMock));
        verify(mPersonalAccountAdapterMock).initializeConnection(any());
    }

    @Test
    public void REF_9012_UT_008_initManagerPersonalAccountService_false() {
        when(mComponentNameMock.getClassName()).thenReturn(
                PersonalAccountListenerConstants.PROFILE_SERVICE_PACKAGE_NAME
                + PersonalAccountListenerConstants.PROFILE_SERVICE_CLASS_NAME);
        when(mPersonalAccountAdapterMock.initializeConnection(any())).thenReturn(false);

        assertFalse(mFcaProfileService.initManager(mComponentNameMock, mIBinderMock));
        verify(mPersonalAccountAdapterMock).initializeConnection(any());
    }

    @Test
    public void REF_9012_UT_009_initManagerVehicleConfigManager_true() {
        when(mComponentNameMock.getClassName()).thenReturn(Const.VEHICLE_CONFIG_READER_SERVICE);
        when(mGenResolverFactoryMock.createDynamicResolver(any(), any())).thenReturn(
                mIGenResolverMock);
        when(mIGenResolverMock.getGeneration()).thenReturn(EGeneration.GEN5);
        when(mVehicleConfigManagerAdapterMock.initializeConnection(any())).thenReturn(true);
        when(VehicleConfigManager.getInstance()).thenReturn(mVehicleConfigManagerMock);

        assertTrue(mFcaProfileService.initManager(mComponentNameMock, mIBinderMock));

        verifyStatic(ProfileDataConverter.class);
        ProfileDataConverter.resolveGenDependentKeys(any());

        verifyStatic(VehicleConfigManager.class);
        VehicleConfigManager.setReaderBinder(mIBinderMock);
        verify(mVehicleConfigManagerAdapterMock).initializeConnection(any());
    }

    @Test
    public void REF_9012_UT_010_initManagerVehicleConfigManager_false() {
        when(mComponentNameMock.getClassName()).thenReturn(Const.VEHICLE_CONFIG_READER_SERVICE);
        when(mGenResolverFactoryMock.createDynamicResolver(any(), any())).thenReturn(
                mIGenResolverMock);
        when(mIGenResolverMock.getGeneration()).thenReturn(EGeneration.GEN5);
        when(mVehicleConfigManagerAdapterMock.initializeConnection(any())).thenReturn(false);
        when(VehicleConfigManager.getInstance()).thenReturn(mVehicleConfigManagerMock);

        assertFalse(mFcaProfileService.initManager(mComponentNameMock, mIBinderMock));

        verifyStatic(ProfileDataConverter.class);
        ProfileDataConverter.resolveGenDependentKeys(any());

        verifyStatic(VehicleConfigManager.class);
        VehicleConfigManager.setReaderBinder(mIBinderMock);
        verify(mVehicleConfigManagerAdapterMock).initializeConnection(any());
    }

    @Test
    public void REF_9012_UT_011_uninitManagerFeatureSetService() {
        when(mComponentNameMock.getClassName()).thenReturn(FEATURE_SET_SERVICE);
        when(mFeatureSetAdapterMock.terminateConnection()).thenReturn(true);

        assertTrue(mFcaProfileService.uninitManager(mComponentNameMock));

        verify(mFeatureSetAdapterMock).terminateConnection();
    }

    @Test
    public void REF_9012_UT_012_uninitManagerPersonalAccountService() {
        when(mComponentNameMock.getClassName()).thenReturn(
                PersonalAccountListenerConstants.PROFILE_SERVICE_PACKAGE_NAME
                + PersonalAccountListenerConstants.PROFILE_SERVICE_CLASS_NAME);
        when(mPersonalAccountAdapterMock.terminateConnection()).thenReturn(true);

        assertTrue(mFcaProfileService.uninitManager(mComponentNameMock));

        verify(mPersonalAccountAdapterMock).terminateConnection();
    }

    @Test
    public void REF_9012_UT_013_uninitManagerVehicleConfigManager() {
        when(mComponentNameMock.getClassName()).thenReturn(Const.VEHICLE_CONFIG_READER_SERVICE);
        when(mVehicleConfigManagerAdapterMock.terminateConnection()).thenReturn(true);

        assertTrue(mFcaProfileService.uninitManager(mComponentNameMock));
        verify(mVehicleConfigManagerAdapterMock).terminateConnection();
    }

    @Test
    public void REF_9012_UT_014_initManagerOther() {
        when(mComponentNameMock.getClassName()).thenReturn(SOME_CLASS_NAME);
        assertFalse(mFcaProfileService.initManager(mComponentNameMock, mBinderMock));
    }

    @Test
    public void REF_9012_UT_015_uninitManagerOther() {
        when(mComponentNameMock.getClassName()).thenReturn(SOME_CLASS_NAME);
        assertFalse(mFcaProfileService.uninitManager(mComponentNameMock));
    }

    @Test
    public void REF_9012_UT_016_onReceive_hasExtra_samEnabled_SAM() throws Exception {
        BroadcastReceiver receiver = captureOfSamBroadcastReceiver();

        when(mIntentMock.hasExtra(AppManagerConstants.EXTRA_SAM)).thenReturn(true);
        when(mIntentMock.getBooleanExtra(AppManagerConstants.EXTRA_SAM, false)).thenReturn(true);

        receiver.onReceive(mContextMock, mIntentMock);

        verifyOnReceive(true, true);
    }

    @Test
    public void REF_9012_UT_017_onReceive_hasExtra_samDisabled_SAM() throws Exception {
        BroadcastReceiver receiver = captureOfSamBroadcastReceiver();

        when(mIntentMock.hasExtra(AppManagerConstants.EXTRA_SAM)).thenReturn(true);
        when(mIntentMock.getBooleanExtra(AppManagerConstants.EXTRA_SAM, false)).thenReturn(false);

        receiver.onReceive(mContextMock, mIntentMock);

        verifyOnReceive(false, true);
    }

    @Test
    public void REF_9012_UT_018_onReceive_hasNotExtra_SAM() throws Exception {
        BroadcastReceiver receiver = captureOfSamBroadcastReceiver();

        when(mIntentMock.hasExtra(AppManagerConstants.EXTRA_SAM)).thenReturn(false);

        receiver.onReceive(mContextMock, mIntentMock);

        verifyOnReceive(false, false);
    }

    @Test
    public void REF_9012_UT_019_onReceive_intentNull_SAM() throws Exception {
        BroadcastReceiver receiver = captureOfSamBroadcastReceiver();

        receiver.onReceive(mContextMock, null);

        verifyOnReceive(false, false);
    }

    @Test
    public void REF_9012_UT_020_getCurrentProfileTest() throws Exception {
        when(mPersonalAccountAdapterMock.getCurrentProfile()).thenReturn(mParselFCAProfileMock);

        assertEquals(mParselFCAProfileMock, mBinder.getCurrentProfile());
        verify(mServiceClassSpy).enforceCallingPermission(any(), any());
    }

    @Test(expected = SecurityException.class)
    public void REF_9012_UT_021_getCurrentProfileTest_throwSecurityException() throws Exception {
        doThrow(SecurityException.class).when(mServiceClassSpy).enforceCallingPermission(
                any(), any());
        mBinder.getCurrentProfile();
    }

    @Test
    public void REF_9012_UT_022_getProfileListTest() throws Exception {
        ParselFCAProfile[] profileList = {mParselFCAProfileMock};
        when(mPersonalAccountAdapterMock.getProfileList()).thenReturn(profileList);

        assertArrayEquals(profileList, mBinder.getProfileList());
        verify(mServiceClassSpy).enforceCallingPermission(any(), any());
    }

    @Test(expected = SecurityException.class)
    public void REF_9012_UT_023_getProfileListTest_throwSecurityException() throws Exception {
        doThrow(SecurityException.class).when(mServiceClassSpy).enforceCallingPermission(
                any(), any());
        mBinder.getProfileList();
    }

    @Test
    public void REF_9012_UT_024_getConnectedProfileDataTest() throws Exception {
        Map<String, String> expected = new HashMap<>();
        expected.put(SOME_KEY_NAME, SOME_VALUE_NAME);
        when(mPersonalAccountAdapterMock.getConnectedProfileData(anyInt())).thenReturn(expected);

        assertEquals(expected, mBinder.getConnectedProfileData(VALUE_TYPE_FULL));
        assertEquals(expected, mBinder.getConnectedProfileData(VALUE_TYPE_DIFF));
        assertEquals(expected, mBinder.getConnectedProfileData(VALUE_INVALID));

        verify(mServiceClassSpy, times(3)).enforceCallingPermission(any(), any());
    }

    @Test(expected = SecurityException.class)
    public void REF_9012_UT_025_getConnectedProfileDataTest_throwSecurityException()
            throws Exception {
        doThrow(SecurityException.class).when(mServiceClassSpy).enforceCallingPermission(
                any(), any());

        mBinder.getConnectedProfileData(VALUE_TYPE_FULL);
        mBinder.getConnectedProfileData(VALUE_TYPE_DIFF);
        mBinder.getConnectedProfileData(VALUE_INVALID);
    }

    @Test
    public void REF_9012_UT_026_setConnectedProfileDataTest_true() throws Exception {
        String[] packages = {FCA_PACKAGE_NAME_BASE};

        Map<String, String> input = new HashMap<>();
        input.put(SOME_KEY_NAME, SOME_VALUE_NAME);

        when(mPersonalAccountAdapterMock.setConnectedProfileData(
                any(), anyInt(), anyString())).thenReturn(true);
        when(mServiceClassSpy.getPackageManager()).thenReturn(mPackageManagerMock);
        when(mPackageManagerMock.getPackagesForUid(anyInt())).thenReturn(packages);

        assertTrue(mBinder.setConnectedProfileData(input, VALUE_TYPE_FULL));
        assertTrue(mBinder.setConnectedProfileData(input, VALUE_TYPE_DIFF));
        assertTrue(mBinder.setConnectedProfileData(input, VALUE_INVALID));

        verify(mServiceClassSpy, times(3)).enforceCallingPermission(any(), any());
    }

    @Test
    public void REF_9012_UT_027_setConnectedProfileDataTest_false() throws Exception {
        String[] packages = {EMPTY_STRING};

        Map<String, String> input = new HashMap<>();
        input.put(SOME_KEY_NAME, SOME_VALUE_NAME);

        when(mPersonalAccountAdapterMock.setConnectedProfileData(
                any(), anyInt(), anyString())).thenReturn(true);
        when(mServiceClassSpy.getPackageManager()).thenReturn(mPackageManagerMock);
        when(mPackageManagerMock.getPackagesForUid(anyInt())).thenReturn(packages);

        assertFalse(mBinder.setConnectedProfileData(input, VALUE_TYPE_FULL));
        assertFalse(mBinder.setConnectedProfileData(input, VALUE_TYPE_DIFF));
        assertFalse(mBinder.setConnectedProfileData(input, VALUE_INVALID));

        verify(mServiceClassSpy, times(3)).enforceCallingPermission(any(), any());
    }

    @Test(expected = SecurityException.class)
    public void REF_9012_UT_028_setConnectedProfileDataTest_throwSecurityException()
            throws Exception {
        Map<String, String> input = new HashMap<>();
        input.put(SOME_KEY_NAME, SOME_VALUE_NAME);

        doThrow(SecurityException.class).when(mServiceClassSpy).enforceCallingPermission(
                any(), any());

        mBinder.setConnectedProfileData(input, VALUE_TYPE_FULL);
        mBinder.setConnectedProfileData(input, VALUE_TYPE_DIFF);
        mBinder.setConnectedProfileData(input, VALUE_INVALID);
    }

    @Test
    public void REF_9012_UT_029_getUploadSyncTypeTest() throws Exception {
        when(mPersonalAccountAdapterMock.getUploadSyncType()).thenReturn(
                VALUE_UPLOAD_SYNC_TYPE_AUTO);
        assertEquals(VALUE_UPLOAD_SYNC_TYPE_AUTO, mBinder.getUploadSyncType());

        when(mPersonalAccountAdapterMock.getUploadSyncType()).thenReturn(
                VALUE_UPLOAD_SYNC_TYPE_MANUAL);
        assertEquals(VALUE_UPLOAD_SYNC_TYPE_MANUAL, mBinder.getUploadSyncType());

        when(mPersonalAccountAdapterMock.getUploadSyncType()).thenReturn(
                VALUE_INVALID);
        assertEquals(VALUE_INVALID, mBinder.getUploadSyncType());

        verify(mServiceClassSpy, times(3)).enforceCallingPermission(any(), any());
    }

    @Test(expected = SecurityException.class)
    public void REF_9012_UT_030_getUploadSyncTypeTest_throwSecurityException() throws Exception {
        doThrow(SecurityException.class).when(mServiceClassSpy).enforceCallingPermission(
                any(), any());
        mBinder.getUploadSyncType();
    }

    @Test
    public void REF_9012_UT_031_setUploadSyncTypeTest() throws Exception {
        when(mPersonalAccountAdapterMock.setUploadSyncType(anyInt())).thenReturn(true);

        assertTrue(mBinder.setUploadSyncType(VALUE_UPLOAD_SYNC_TYPE_AUTO));
        assertTrue(mBinder.setUploadSyncType(VALUE_UPLOAD_SYNC_TYPE_MANUAL));
        assertTrue(mBinder.setUploadSyncType(VALUE_INVALID));

        verify(mServiceClassSpy, times(3)).enforceCallingPermission(any(), any());
    }

    @Test(expected = SecurityException.class)
    public void REF_9012_UT_032_setUploadSyncTypeTest_throwSecurityException() throws Exception {
        doThrow(SecurityException.class).when(mServiceClassSpy).enforceCallingPermission(
                any(), any());

        mBinder.setUploadSyncType(VALUE_UPLOAD_SYNC_TYPE_AUTO);
        mBinder.setUploadSyncType(VALUE_UPLOAD_SYNC_TYPE_MANUAL);
        mBinder.setUploadSyncType(VALUE_INVALID);
    }

    @Test
    public void REF_9012_UT_033_getDownloadSyncTypeTest() throws Exception {
        when(mPersonalAccountAdapterMock.getDownloadSyncType()).thenReturn(
                VALUE_DOWNLOAD_SYNC_TYPE_AUTO);
        assertEquals(VALUE_DOWNLOAD_SYNC_TYPE_AUTO, mBinder.getDownloadSyncType());

        when(mPersonalAccountAdapterMock.getDownloadSyncType()).thenReturn(
                VALUE_DOWNLOAD_SYNC_TYPE_MANUAL);
        assertEquals(VALUE_DOWNLOAD_SYNC_TYPE_MANUAL, mBinder.getDownloadSyncType());

        when(mPersonalAccountAdapterMock.getDownloadSyncType()).thenReturn(
                VALUE_INVALID);
        assertEquals(VALUE_INVALID, mBinder.getDownloadSyncType());

        verify(mServiceClassSpy, times(3)).enforceCallingPermission(any(), any());
    }

    @Test(expected = SecurityException.class)
    public void REF_9012_UT_034_getDownloadSyncTypeTest_throwSecurityException() throws Exception {
        doThrow(SecurityException.class).when(mServiceClassSpy).enforceCallingPermission(
                any(), any());

        mBinder.getDownloadSyncType();
    }

    @Test
    public void REF_9012_UT_035_setDownloadSyncTypeTest() throws Exception {
        when(mPersonalAccountAdapterMock.setDownloadSyncType(anyInt())).thenReturn(true);

        assertTrue(mBinder.setDownloadSyncType(VALUE_DOWNLOAD_SYNC_TYPE_AUTO));
        assertTrue(mBinder.setDownloadSyncType(VALUE_DOWNLOAD_SYNC_TYPE_MANUAL));
        assertTrue(mBinder.setDownloadSyncType(VALUE_INVALID));

        verify(mServiceClassSpy, times(3)).enforceCallingPermission(any(), any());
    }

    @Test(expected = SecurityException.class)
    public void REF_9012_UT_036_setDownloadSyncTypeTest_throwSecurityException() throws Exception {
        doThrow(SecurityException.class).when(mServiceClassSpy).enforceCallingPermission(
                any(), any());

        mBinder.setDownloadSyncType(VALUE_DOWNLOAD_SYNC_TYPE_AUTO);
        mBinder.setDownloadSyncType(VALUE_DOWNLOAD_SYNC_TYPE_MANUAL);
        mBinder.setDownloadSyncType(VALUE_INVALID);
    }

    @Test
    public void REF_9012_UT_037_registerSyncTypeChangeCallback_true() throws Exception {
        Whitebox.setInternalState(
                mFcaProfileService, AIDL_FCA_SYNC_TYPE_CALLBACK_FIELD, mRemoteCallbackListMock);
        when(mRemoteCallbackListMock.register(any())).thenReturn(true);

        assertTrue(mBinder.registerSyncTypeChange(mIFcaSyncTypeCallbackMock));
        assertTrue(mBinder.registerSyncTypeChange(null));

        verify(mRemoteCallbackListMock).register(mIFcaSyncTypeCallbackMock);
        verify(mRemoteCallbackListMock).register(null);
        verify(mServiceClassSpy, times(2)).enforceCallingPermission(any(), any());
    }

    @Test
    public void REF_9012_UT_038_registerSyncTypeChangeCallback_false() throws Exception {
        Whitebox.setInternalState(
                mFcaProfileService, AIDL_FCA_SYNC_TYPE_CALLBACK_FIELD, mRemoteCallbackListMock);
        when(mRemoteCallbackListMock.register(any())).thenReturn(false);

        assertFalse(mBinder.registerSyncTypeChange(mIFcaSyncTypeCallbackMock));
        assertFalse(mBinder.registerSyncTypeChange(null));

        verify(mRemoteCallbackListMock).register(mIFcaSyncTypeCallbackMock);
        verify(mRemoteCallbackListMock).register(null);
        verify(mServiceClassSpy, times(2)).enforceCallingPermission(any(), any());
    }

    @Test(expected = SecurityException.class)
    public void REF_9012_UT_039_registerSyncTypeChangeCallback_throwSecurityException()
            throws Exception {
        doThrow(SecurityException.class).when(mServiceClassSpy).enforceCallingPermission(
                any(), any());

        mBinder.registerSyncTypeChange(mIFcaSyncTypeCallbackMock);
        mBinder.registerSyncTypeChange(null);
    }

    @Test
    public void REF_9012_UT_040_unregisterSyncTypeChangeCallback_true() throws Exception {
        Whitebox.setInternalState(
                mFcaProfileService, AIDL_FCA_SYNC_TYPE_CALLBACK_FIELD, mRemoteCallbackListMock);
        when(mRemoteCallbackListMock.unregister(any())).thenReturn(true);

        assertTrue(mBinder.unregisterSyncTypeChange(mIFcaSyncTypeCallbackMock));
        assertTrue(mBinder.unregisterSyncTypeChange(null));

        verify(mRemoteCallbackListMock).unregister(mIFcaSyncTypeCallbackMock);
        verify(mRemoteCallbackListMock).unregister(null);
        verify(mServiceClassSpy, times(2)).enforceCallingPermission(any(), any());
    }

    @Test
    public void REF_9012_UT_041_unregisterSyncTypeChangeCallback_false() throws Exception {
        Whitebox.setInternalState(
                mFcaProfileService, AIDL_FCA_SYNC_TYPE_CALLBACK_FIELD, mRemoteCallbackListMock);
        when(mRemoteCallbackListMock.unregister(any())).thenReturn(false);

        assertFalse(mBinder.unregisterSyncTypeChange(mIFcaSyncTypeCallbackMock));
        assertFalse(mBinder.unregisterSyncTypeChange(null));

        verify(mRemoteCallbackListMock).unregister(mIFcaSyncTypeCallbackMock);
        verify(mRemoteCallbackListMock).unregister(null);
        verify(mServiceClassSpy, times(2)).enforceCallingPermission(any(), any());
    }

    @Test(expected = SecurityException.class)
    public void REF_9012_UT_042_unregisterSyncTypeChangeCallback_throwSecurityException()
            throws Exception {
        doThrow(SecurityException.class).when(mServiceClassSpy).enforceCallingPermission(
                any(), any());

        mBinder.unregisterSyncTypeChange(mIFcaSyncTypeCallbackMock);
        mBinder.unregisterSyncTypeChange(null);
    }

    @Test
    public void REF_9012_UT_043_registerProfileChangeCallback_true() throws Exception {
        Whitebox.setInternalState(mFcaProfileService, AIDL_FCA_PROFILE_CHANGE_CALLBACK_FIELD,
                mRemoteCallbackListMock);
        when(mRemoteCallbackListMock.register(any())).thenReturn(true);

        assertTrue(mBinder.registerProfileChange(mIFcaProfileChangeCallbackMock));
        assertTrue(mBinder.registerProfileChange(null));

        verify(mRemoteCallbackListMock).register(mIFcaProfileChangeCallbackMock);
        verify(mRemoteCallbackListMock).register(null);
        verify(mServiceClassSpy, times(2)).enforceCallingPermission(any(), any());
    }

    @Test
    public void REF_9012_UT_044_registerProfileChangeCallback_false() throws Exception {
        Whitebox.setInternalState(mFcaProfileService, AIDL_FCA_PROFILE_CHANGE_CALLBACK_FIELD,
                mRemoteCallbackListMock);
        when(mRemoteCallbackListMock.register(any())).thenReturn(false);

        assertFalse(mBinder.registerProfileChange(mIFcaProfileChangeCallbackMock));
        assertFalse(mBinder.registerProfileChange(null));

        verify(mRemoteCallbackListMock).register(mIFcaProfileChangeCallbackMock);
        verify(mRemoteCallbackListMock).register(null);
        verify(mServiceClassSpy, times(2)).enforceCallingPermission(any(), any());
    }

    @Test(expected = SecurityException.class)
    public void REF_9012_UT_045_registerProfileChangeCallback_throwSecurityException()
            throws Exception {
        doThrow(SecurityException.class).when(mServiceClassSpy).enforceCallingPermission(
                any(), any());

        mBinder.registerProfileChange(mIFcaProfileChangeCallbackMock);
        mBinder.registerProfileChange(null);
    }

    @Test
    public void REF_9012_UT_046_unregisterProfileChangeCallback_true() throws Exception {
        Whitebox.setInternalState(mFcaProfileService, AIDL_FCA_PROFILE_CHANGE_CALLBACK_FIELD,
                mRemoteCallbackListMock);
        when(mRemoteCallbackListMock.unregister(any())).thenReturn(true);

        assertTrue(mBinder.unregisterProfileChange(mIFcaProfileChangeCallbackMock));
        assertTrue(mBinder.unregisterProfileChange(null));

        verify(mRemoteCallbackListMock).unregister(mIFcaProfileChangeCallbackMock);
        verify(mRemoteCallbackListMock).unregister(null);
        verify(mServiceClassSpy, times(2)).enforceCallingPermission(any(), any());
    }

    @Test
    public void REF_9012_UT_047_unregisterProfileChangeCallback_false() throws Exception {
        Whitebox.setInternalState(mFcaProfileService, AIDL_FCA_PROFILE_CHANGE_CALLBACK_FIELD,
                mRemoteCallbackListMock);
        when(mRemoteCallbackListMock.unregister(any())).thenReturn(false);

        assertFalse(mBinder.unregisterProfileChange(mIFcaProfileChangeCallbackMock));
        assertFalse(mBinder.unregisterProfileChange(null));

        verify(mRemoteCallbackListMock).unregister(mIFcaProfileChangeCallbackMock);
        verify(mRemoteCallbackListMock).unregister(null);
        verify(mServiceClassSpy, times(2)).enforceCallingPermission(any(), any());
    }

    @Test(expected = SecurityException.class)
    public void REF_9012_UT_048_unregisterProfileChangeCallback_throwSecurityException()
            throws Exception {
        doThrow(SecurityException.class).when(mServiceClassSpy).enforceCallingPermission(
                any(), any());

        mBinder.unregisterProfileChange(mIFcaProfileChangeCallbackMock);
        mBinder.unregisterProfileChange(null);
    }

    @Test
    public void REF_9012_UT_049_registerFailCallback_true_packagesFCA_notEmpty()
            throws Exception {
        String[] packagesFCA = {FCA_PACKAGE_NAME_BASE};

        when(mRemoteCallbackListMock.register(any())).thenReturn(true);
        when(mServiceClassSpy.getPackageManager()).thenReturn(mPackageManagerMock);
        when(mPackageManagerMock.getPackagesForUid(anyInt())).thenReturn(packagesFCA);

        assertTrue(mBinder.registerFailCallback(mIFcaFailCallbackMock));
        assertTrue(mBinder.registerFailCallback(null));

        verify(mRemoteCallbackListMock).register(mIFcaFailCallbackMock);
        verify(mRemoteCallbackListMock).register(null);
        verify(mServiceClassSpy, times(2)).enforceCallingPermission(any(), any());
    }

    @Test
    public void REF_9012_UT_050_registerFailCallback_false_packagesFCA_empty()
            throws Exception {
        String[] packagesEmpty = {EMPTY_STRING};

        when(mRemoteCallbackListMock.register(any())).thenReturn(true);
        when(mServiceClassSpy.getPackageManager()).thenReturn(mPackageManagerMock);
        when(mPackageManagerMock.getPackagesForUid(anyInt())).thenReturn(packagesEmpty);

        assertFalse(mBinder.registerFailCallback(mIFcaFailCallbackMock));
        assertFalse(mBinder.registerFailCallback(null));

        verify(mRemoteCallbackListMock, never()).register(mIFcaFailCallbackMock);
        verify(mRemoteCallbackListMock, never()).register(null);
        verify(mServiceClassSpy, times(2)).enforceCallingPermission(any(), any());
    }

    @Test(expected = SecurityException.class)
    public void REF_9012_UT_051_registerFailCallback_throwSecurityException()
            throws Exception {
        doThrow(SecurityException.class).when(mServiceClassSpy).enforceCallingPermission(
                any(), any());

        mBinder.registerFailCallback(mIFcaFailCallbackMock);
        mBinder.registerFailCallback(null);
    }

    @Test
    public void REF_9012_UT_052_unregisterFailCallback_true() throws Exception {
        String[] packagesFCA = {FCA_PACKAGE_NAME_BASE};

        when(mRemoteCallbackListMock.unregister(any())).thenReturn(true);
        when(mServiceClassSpy.getPackageManager()).thenReturn(mPackageManagerMock);
        when(mPackageManagerMock.getPackagesForUid(anyInt())).thenReturn(packagesFCA);

        mBinder.registerFailCallback(mIFcaFailCallbackMock);
        assertTrue(mBinder.unregisterFailCallback(null));
        assertTrue(mBinder.unregisterFailCallback(mIFcaFailCallbackMock));

        verify(mRemoteCallbackListMock).unregister(mIFcaFailCallbackMock);
        verify(mRemoteCallbackListMock).unregister(null);
        verify(mServiceClassSpy, times(3)).enforceCallingPermission(any(), any());
    }

    @Test
    public void REF_9012_UT_053_unregisterFailCallback_false() throws Exception {
        String[] packagesFCA = {FCA_PACKAGE_NAME_BASE};

        when(mRemoteCallbackListMock.unregister(any())).thenReturn(false);
        when(mServiceClassSpy.getPackageManager()).thenReturn(mPackageManagerMock);
        when(mPackageManagerMock.getPackagesForUid(anyInt())).thenReturn(packagesFCA);

        mBinder.registerFailCallback(mIFcaFailCallbackMock);
        assertFalse(mBinder.unregisterFailCallback(mIFcaFailCallbackMock));
        assertFalse(mBinder.unregisterFailCallback(null));

        verify(mRemoteCallbackListMock).unregister(mIFcaFailCallbackMock);
        verify(mRemoteCallbackListMock).unregister(null);
        verify(mServiceClassSpy, times(3)).enforceCallingPermission(any(), any());
    }

    @Test
    public void REF_9012_UT_054_unregisterFailCallback_packagesFCA_notContainsKey()
                throws Exception {
        String[] packagesFCA = {FCA_PACKAGE_NAME_BASE};

        when(mServiceClassSpy.getPackageManager()).thenReturn(mPackageManagerMock);
        when(mPackageManagerMock.getPackagesForUid(anyInt())).thenReturn(packagesFCA);

        assertFalse(mBinder.unregisterFailCallback(mIFcaFailCallbackMock));
        assertFalse(mBinder.unregisterFailCallback(null));

        verify(mServiceClassSpy, times(2)).enforceCallingPermission(any(), any());
    }

    @Test(expected = SecurityException.class)
    public void REF_9012_UT_055_unregisterFailCallback_throwSecurityException()
                throws Exception {
        doThrow(SecurityException.class).when(mServiceClassSpy).enforceCallingPermission(
                any(), any());

        mBinder.unregisterFailCallback(mIFcaFailCallbackMock);
        mBinder.unregisterFailCallback(null);
    }

    @Test
    public void REF_9012_UT_056_onReceive_getAction_equals_action_RTN() throws Exception {
        BroadcastReceiver receiver = captureOfRtnBroadcastReceiver();
        when(mIntentMock.getAction()).thenReturn(AppManagerConstants.ACTION_RTN_EVENT);

        receiver.onReceive(mContextMock, mIntentMock);
        verify(mProfilesDataStorageManagerMock).removeAllCachedData();
    }

    @Test
    public void REF_9012_UT_057_onReceive_getAction_notEquals_action_RTN() throws Exception {
        BroadcastReceiver receiver = captureOfRtnBroadcastReceiver();
        when(mIntentMock.getAction()).thenReturn(EMPTY_STRING);

        receiver.onReceive(mContextMock, mIntentMock);
        verify(mProfilesDataStorageManagerMock, never()).removeAllCachedData();
    }

    @Test
    public void REF_9012_UT_058_onReceive_intentNull_RTN() throws Exception {
        BroadcastReceiver receiver = captureOfRtnBroadcastReceiver();

        receiver.onReceive(mContextMock, null);
        verify(mProfilesDataStorageManagerMock, never()).removeAllCachedData();
    }

    @Test
    public void REF_9012_UT_059_determineCallingPackageNameTest_fcaPackage_true()
                throws Exception {
        Method method = Whitebox.getMethod(FcaProfileService.class,
                FCA_DETERMINE_CALLING_PACKAGE_MANE_METHOD);
        String[] packages = {FCA_PACKAGE_NAME_BASE};

        when(mServiceClassSpy.getPackageManager()).thenReturn(mPackageManagerMock);
        when(mPackageManagerMock.getPackagesForUid(anyInt())).thenReturn(packages);

        assertEquals(FCA_PACKAGE_NAME_BASE, method.invoke(mServiceClassSpy));
    }

    @Test
    public void REF_9012_UT_060_determineCallingPackageNameTest_emptyPackege() throws Exception {
        Method method = Whitebox.getMethod(FcaProfileService.class,
                FCA_DETERMINE_CALLING_PACKAGE_MANE_METHOD);
        String[] packages = {EMPTY_STRING};

        when(mServiceClassSpy.getPackageManager()).thenReturn(mPackageManagerMock);
        when(mPackageManagerMock.getPackagesForUid(anyInt())).thenReturn(packages);

        assertEquals(EMPTY_STRING, method.invoke(mServiceClassSpy));
    }

    @Test
    public void REF_9012_UT_061_determineCallingPackageNameTest_nullPackege() throws Exception {
        Method method = Whitebox.getMethod(FcaProfileService.class,
                FCA_DETERMINE_CALLING_PACKAGE_MANE_METHOD);
        String[] packages = null;

        when(mServiceClassSpy.getPackageManager()).thenReturn(mPackageManagerMock);
        when(mPackageManagerMock.getPackagesForUid(anyInt())).thenReturn(packages);

        assertEquals(EMPTY_STRING, method.invoke(mServiceClassSpy));
    }

    @Test
    public void REF_9012_UT_062_determineCallingPackageNameTest_illegalStateException()
                throws Exception {
        Method method = Whitebox.getMethod(FcaProfileService.class,
                FCA_DETERMINE_CALLING_PACKAGE_MANE_METHOD);
        String[] packages = null;

        doThrow(IllegalStateException.class).when(mServiceClassSpy).getPackageManager();

        assertEquals(EMPTY_STRING, method.invoke(mServiceClassSpy));
    }

    @Test
    public void REF_9012_UT_063_onGenSwitchTest() throws Exception {
        IGenSwitchCallback sIGenSwitchCallback = Whitebox.getInternalState(
                FcaProfileService.class, "sGenSwitchCallback");

        sIGenSwitchCallback.onGenSwitch(any());

        verifyStatic(ProfileDataConverter.class);
        ProfileDataConverter.resolveGenDependentKeys(any());
    }

    @Test
    public void REF_9012_UT_064_requestSamStatusTest_mSamStatusReceived_true() throws Exception {
        FcaProfileService serviceClassSpyForCheckSAM = spy(FcaProfileService.class);
        AtomicBoolean samStatusReceived = new AtomicBoolean(true);

        Whitebox.setInternalState(
                serviceClassSpyForCheckSAM, SAM_STATUS_RECEIVED_FIELD_NAME, samStatusReceived);
        whenNew(Intent.class).withAnyArguments().thenReturn(mIntentMock);

        assertNotNull(serviceClassSpyForCheckSAM.onBind(mIntentMock));

        verify(serviceClassSpyForCheckSAM, never()).sendBroadcast(mIntentMock);
    }

    @Test
    public void REF_9012_UT_065_requestSamStatusTest_mSamStatusReceived_false() throws Exception {
        FcaProfileService serviceClassSpyForCheckSAM = spy(FcaProfileService.class);
        AtomicBoolean samStatusReceived = new AtomicBoolean(false);

        Whitebox.setInternalState(
                serviceClassSpyForCheckSAM, SAM_STATUS_RECEIVED_FIELD_NAME, samStatusReceived);
        whenNew(Intent.class).withAnyArguments().thenReturn(mIntentMock);

        assertNotNull(serviceClassSpyForCheckSAM.onBind(mIntentMock));

        verify(serviceClassSpyForCheckSAM).sendBroadcast(mIntentMock);
    }

    @Test
    public void REF_9012_UT_066_checkPermissionTest_samStatusTest_true() throws Exception {
        // samStatusTest(false) used in all other tests as the default value
        AtomicBoolean samStatus = new AtomicBoolean(true);
        Whitebox.setInternalState(mServiceClassSpy, SAM_STATUS_FIELD_NAME, samStatus);

        Map<String, String> input = new HashMap<>();
        input.put(SOME_KEY_NAME, SOME_VALUE_NAME);

        when(mServiceClassSpy.getPackageManager()).thenReturn(mPackageManagerMock);
        when(mPackageManagerMock.getPackagesForUid(anyInt())).thenReturn(null);

        mBinder.getCurrentProfile();
        mBinder.getProfileList();
        mBinder.getConnectedProfileData(VALUE_TYPE_FULL);
        mBinder.setConnectedProfileData(input, VALUE_TYPE_FULL);
        mBinder.getUploadSyncType();
        mBinder.setUploadSyncType(VALUE_UPLOAD_SYNC_TYPE_AUTO);
        mBinder.getDownloadSyncType();
        mBinder.setDownloadSyncType(VALUE_DOWNLOAD_SYNC_TYPE_AUTO);
        mBinder.registerSyncTypeChange(mIFcaSyncTypeCallbackMock);
        mBinder.unregisterSyncTypeChange(mIFcaSyncTypeCallbackMock);
        mBinder.registerProfileChange(mIFcaProfileChangeCallbackMock);
        mBinder.unregisterProfileChange(mIFcaProfileChangeCallbackMock);
        mBinder.registerFailCallback(mIFcaFailCallbackMock);
        mBinder.unregisterFailCallback(mIFcaFailCallbackMock);

        verify(mServiceClassSpy, never()).enforceCallingPermission(any(), any());
    }
}
