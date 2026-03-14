/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaprofileservice;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.content.Intent;
import android.os.Binder;
import android.os.Handler;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.net.Uri;

import com.fca.uconnect.managers.IProfilesManager;
import com.mitsubishielectric.ahu.appservice.fcaprofileserviceinterface.IFcaFailCallback;
import com.mitsubishielectric.ahu.appservice.fcaprofileserviceinterface.IFcaProfileChangeCallback;
import com.mitsubishielectric.ahu.appservice.fcaprofileserviceinterface.IFcaSyncTypeCallback;
import com.mitsubishielectric.ahu.appservice.fcaprofileserviceinterface.ParselFCAProfile;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.FCAProfile;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountCloudInterface;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountCloudListener;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountServiceCallback;
import com.mitsubishielectric.ahu.lib.utillib.log.json.JSONLoggerWithErrorStatusCheck;

import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.InterruptedException;
import java.lang.reflect.Method;

import java.net.URI;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.locks.Condition;

@RunWith(PowerMockRunner.class)
@PrepareForTest(value = {
        MLog.class, Binder.class, Handler.class, ParselFCAProfile.class},
        fullyQualifiedNames = {
        "com.mitsubishielectric.ahu.appservice.fcaprofileservice.PersonalAccountAdapter*",
        "com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountCloudListener*"})
@SuppressStaticInitializationFor({
    "com.mitsubishielectric.ahu.appservice.fcaprofileservice.ProfileDataConverter",
    "com.mitsubishielectric.ahu.appservice.fcaprofileservice.ProfilePropertyChangeMonitor",
    "com.mitsubishielectric.ahu.appservice.fcaprofileservice.ProfilesDataStorageManager",
    "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class PersonalAccountAdapterTest {

    private final int INVALID_VALUE = -1;
    private final int SET_DOWNLOAD_SYNC_ERROR = 1;
    private final int SET_UPLOAD_SYNC_ERROR = 2;
    private final int SET_PROFILE_DATA_ERROR = 3;
    private final int SET_PROFILE_LOCKED = 4;
    private final int SET_PROFILE_UNLOCKED = 5;

    private final String EMTY_STRING = "";
    private final String FCA_PACKAGE_NAME_BASE = "com.fca.uconnect.";
    private final String JSON_OBJECT = "{\"someTestKey\":\"someTestValue\"}";
    private final String SOME_KEY_NAME = "someKey";
    private final String SOME_VALUE_NAME = "someValue";
    private final String PAS_LOCK_STATE_CV_FIELD_NAME = "mPASLockStateCv";
    private final String PAS_LOCK_STATE_FIELD_NAME = "mPASLockState";
    private final String PROFILE_ID = "profileID";
    private final String USER_NAME = "userName";

    @Mock private Condition mConditionMock;
    @Mock private ExecutionException mExecutionExceptionMock;
    @Mock private ExecutorService mThreadPoolMock;
    @Mock private FCAProfile mFCAProfileMock;
    @Mock private Future mFutureMock;
    @Mock private IFcaFailCallback mIFcaFailCallbackMock;
    @Mock private IFcaSyncTypeCallback mIFcaSyncTypeCallbackMock;
    @Mock private IFcaProfileChangeCallback mIFcaProfileChangeCallbackMock;
    @Mock private Intent mIntentMock;
    @Mock private InterruptedException mInterruptedExceptionMock;
    @Mock private IPersonalAccountCloudInterface mIPersonalAccountCloudInterfaceMock;
    @Mock private IPersonalAccountServiceCallback mIPersonalAccountServiceCallbackMock;
    @Mock private ParselFCAProfile mParselFCAProfileMock;
    @Mock private ProfileDataConverter mProfileDataConverterMock;
    @Mock private ProfilePropertyChangeMonitor mProfilePropertyChangeMonitorMock;
    @Mock private ProfilesDataStorageManager mProfilesDataStorageManagerMock;
    @Mock private RemoteCallbackList mRemoteCallbackListMock;
    @Mock private Uri mUriMock;

    // PowerMockito mocks
    private Handler mHandlerMock = mock(Handler.class);

    private IPersonalAccountCloudListener mIPersonalAccountCloudListenerMock;
    private PersonalAccountAdapter mPersonalAccountAdapterInstance;

    @Before
    public void setup() throws Exception {
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(Binder.class));
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(
                JSONLoggerWithErrorStatusCheck.class));

        mockStatic(Executors.class);
        mockStatic(ProfilePropertyChangeMonitor.class);
        mockStatic(ProfileDataConverter.class);
        mockStatic(ProfilesDataStorageManager.class);
        mockStatic(MLog.class);
        mockStatic(URI.class);

        when(Executors.newSingleThreadExecutor()).thenReturn(mThreadPoolMock);
        when(mFutureMock.get()).thenReturn(1);
        when(mFCAProfileMock.getAvatarUri()).thenReturn(mUriMock);
        when(mFCAProfileMock.getProfileId()).thenReturn(PROFILE_ID);
        when(mFCAProfileMock.getUserName()).thenReturn(USER_NAME);
        when(mIPersonalAccountCloudInterfaceMock.getCurrentProfile()).thenReturn(
                mFCAProfileMock);
        when(mIPersonalAccountServiceCallbackMock.registerCloudInterfaces()).thenReturn(
                mIPersonalAccountCloudInterfaceMock);
        when(ProfilePropertyChangeMonitor.getInstance()).thenReturn(
                mProfilePropertyChangeMonitorMock);
        when(ProfilesDataStorageManager.getInstance()).thenReturn(mProfilesDataStorageManagerMock);

        whenNew(Handler.class).withAnyArguments().thenReturn(mHandlerMock);
        whenNew(Intent.class).withAnyArguments().thenReturn(mIntentMock);

        mPersonalAccountAdapterInstance = PersonalAccountAdapter.getInstance();

        // Adapter initialization
        initializeConnectionTest();
    }

    @After
    public void resetMocks() throws Exception {
        // reset PASLockState variable to default value: false
        AtomicBoolean mPASLockState = new AtomicBoolean(false);
        Whitebox.setInternalState(mPersonalAccountAdapterInstance, PAS_LOCK_STATE_FIELD_NAME,
                mPASLockState);

        // Adapter uninitialization
        mPersonalAccountAdapterInstance.terminateConnection();
    }

    private void initializeConnectionTest() throws Exception {
        mIPersonalAccountCloudListenerMock = Whitebox.getInternalState(
                mPersonalAccountAdapterInstance, "mPersonalAccountCloudListener");
        mPersonalAccountAdapterInstance.setProfileChangeCallbacks(mRemoteCallbackListMock);
        mPersonalAccountAdapterInstance.setSyncTypeCallbacks(mRemoteCallbackListMock);

        mPersonalAccountAdapterInstance.setCallbacksHandler(mHandlerMock);
        mPersonalAccountAdapterInstance.initializeConnection(mIPersonalAccountServiceCallbackMock);
    }

    private void setupThreadPool() {
        /* This trick is needed to pass the mocked environment to the lambda's context.
         * Mocked environment cannot be passed if lambda is invoked in a background thread
         *(that is created as a result of real code execution of ExecutorService.
         */
        // for execute() method
        doAnswer(new Answer<Void>() {
            @Override
            public Void answer(InvocationOnMock invocation) {
                Runnable executeRunnable = invocation.getArgument(0, Runnable.class);
                executeRunnable.run();
                return null;
            }
        }).when(mThreadPoolMock).execute(any());

        // for submit() method
        doAnswer(new Answer<Future<Integer>>() {
            @Override
            public Future<Integer> answer(InvocationOnMock invocation) throws Exception {
                Callable<Integer> executeCallable = invocation.getArgument(0, Callable.class);
                executeCallable.call();
                return mFutureMock;
            }
        }).when(mThreadPoolMock).submit(any(Callable.class));
    }

    private void setupAdapterInitialized(Object mPACoud, Object mPASBinder, Object EventsHandler) {
        Whitebox.setInternalState(mPersonalAccountAdapterInstance,
                "mPersonalAccountCloudInterface", (Object) mPACoud);
        Whitebox.setInternalState(mPersonalAccountAdapterInstance,
                "mPASBinder", (Object) mPASBinder);
        Whitebox.setInternalState(mPersonalAccountAdapterInstance,
                "mAidlPersonalAccountCallbacksEventsHandler", (Object) EventsHandler);
    }

    private void setupNotifySettingsChangeStates(boolean lockState, boolean settingsChangeReceived)
            throws Exception {
        AtomicBoolean mPASLockState = new AtomicBoolean(lockState);
        AtomicBoolean mIsSettingsChangeReceivedOnLockedState = new AtomicBoolean(
                settingsChangeReceived);

        Whitebox.setInternalState(mPersonalAccountAdapterInstance, PAS_LOCK_STATE_FIELD_NAME,
                mPASLockState);
        Whitebox.setInternalState(mPersonalAccountAdapterInstance,
                "mIsSettingsChangeReceivedOnLockedState", mIsSettingsChangeReceivedOnLockedState);
    }

    private void setupIFcaFailCallback() throws Exception {
        Map<String, RemoteCallbackList<IFcaFailCallback>> mFailCallbacks = new HashMap<>();
        mFailCallbacks.put(FCA_PACKAGE_NAME_BASE, mRemoteCallbackListMock);
        mPersonalAccountAdapterInstance.setFailCallbacks(mFailCallbacks);
    }

    private void setupAsyncPost() {
        doAnswer(inv -> {
                Runnable r = (Runnable) inv.getArgument(0, Runnable.class);
                r.run();
                return null;
        }).when(mHandlerMock).post(any(Runnable.class));
    }

    private void setupProfileChangeCallbackBroadcasting(boolean exception) throws Exception {
        when(mRemoteCallbackListMock.beginBroadcast()).thenReturn(1);
        when(mRemoteCallbackListMock.getBroadcastItem(anyInt())).thenReturn(
                mIFcaProfileChangeCallbackMock);
        if (exception) {
            doThrow(RemoteException.class).when(mIFcaProfileChangeCallbackMock)
                    .onProfileDataChange();
            doThrow(RemoteException.class).when(mIFcaProfileChangeCallbackMock)
                    .onCurrentProfileChange(any());
            doThrow(RemoteException.class).when(mIFcaProfileChangeCallbackMock)
                    .onProfileListChange(any());
        }
    }

    private void setupSyncTypeCallbackBroadcasting(boolean exception) throws Exception {
        when(mRemoteCallbackListMock.beginBroadcast()).thenReturn(1);
        when(mRemoteCallbackListMock.getBroadcastItem(anyInt())).thenReturn(
                mIFcaSyncTypeCallbackMock);
        if (exception) {
            doThrow(RemoteException.class).when(mIFcaSyncTypeCallbackMock)
                    .onUploadSyncTypeChange(anyInt());
            doThrow(RemoteException.class).when(mIFcaSyncTypeCallbackMock)
                     .onDownloadSyncTypeChange(anyInt());
        }
    }

    private void setupFailCallbackBroadcasting(boolean exception) throws Exception {
        when(mRemoteCallbackListMock.beginBroadcast()).thenReturn(1);
        when(mRemoteCallbackListMock.getBroadcastItem(anyInt())).thenReturn(
                mIFcaFailCallbackMock);
        if (exception) {
            doThrow(RemoteException.class).when(mIFcaFailCallbackMock).onDownloadSyncTypeFail();
            doThrow(RemoteException.class).when(mIFcaFailCallbackMock).onUploadSyncTypeFailed();
            doThrow(RemoteException.class).when(mIFcaFailCallbackMock)
                    .onSetConnectedProfileDataFailed();
        }
    }

    @Test
    public void REF_29589_UT_001_getInstance() {
        assertNotNull(PersonalAccountAdapter.getInstance());
    }

    @Test
    public void REF_29589_UT_002_initializeConnection() throws Exception {
        // coverage when adapter already init in the initializeConnectionTest() method
        reset(mIPersonalAccountServiceCallbackMock);
        assertTrue(mPersonalAccountAdapterInstance.initializeConnection(
                mIPersonalAccountServiceCallbackMock));

        verify(mIPersonalAccountServiceCallbackMock).registerCloudInterfaces();
        verify(mIPersonalAccountServiceCallbackMock).registerProfileManagerCallBack(any());
    }

    @Test
    public void REF_29589_UT_003_initializeConnection_throwRemoteException() throws Exception {
        doThrow(RemoteException.class).when(
                mIPersonalAccountServiceCallbackMock).registerCloudInterfaces();

        assertFalse(mPersonalAccountAdapterInstance.initializeConnection(
                mIPersonalAccountServiceCallbackMock));
    }

    @Test
    public void REF_29589_UT_004_terminateConnection() throws Exception {
        // taking into account the call of the initializeConnectionTest() method
        assertTrue(mPersonalAccountAdapterInstance.terminateConnection());
        verify(mIPersonalAccountServiceCallbackMock).unregisterProfileManagerCallBack(any());
    }

    @Test
    public void REF_29589_UT_005_terminateConnection_uninit() throws Exception {
        mPersonalAccountAdapterInstance.terminateConnection();
        // coverage when adapter uninit in the resetMocks() method
        reset(mIPersonalAccountServiceCallbackMock);
        assertTrue(mPersonalAccountAdapterInstance.terminateConnection());

        verify(mIPersonalAccountServiceCallbackMock, never())
                .unregisterProfileManagerCallBack(any());
    }

    @Test
    public void REF_29589_UT_006_terminateConnection_throwRemoteException() throws Exception {
        doThrow(RemoteException.class).when(mIPersonalAccountServiceCallbackMock).
                unregisterProfileManagerCallBack(any());

        assertTrue(mPersonalAccountAdapterInstance.terminateConnection());
    }

    @Test
    public void REF_29589_UT_007_getCurrentProfileTest() throws Exception {
        whenNew(ParselFCAProfile.class).withAnyArguments().thenReturn(mParselFCAProfileMock);
        assertEquals(mParselFCAProfileMock, mPersonalAccountAdapterInstance.getCurrentProfile());
    }

    @Test
    public void REF_29589_UT_008_getCurrentProfileTest_uninit() throws Exception {
        // coverage when adapter uninit
        mPersonalAccountAdapterInstance.terminateConnection();
        assertNull(mPersonalAccountAdapterInstance.getCurrentProfile());
    }

    @Test
    public void REF_29589_UT_009_getCurrentProfileTest_null() throws Exception {
        when(mIPersonalAccountCloudInterfaceMock.getCurrentProfile()).thenReturn(null);

        assertNull(mPersonalAccountAdapterInstance.getCurrentProfile());
    }

    @Test
    public void REF_29589_UT_010_getCurrentProfileTest_throwRemoteException() throws Exception {
        doThrow(RemoteException.class).when(mIPersonalAccountCloudInterfaceMock).
                getCurrentProfile();

        assertNull(mPersonalAccountAdapterInstance.getCurrentProfile());
    }

    @Test(expected = IllegalStateException.class)
    public void REF_29589_UT_011_getCurrentProfileTest_throwIllegalStateException()
                throws Exception {
        AtomicBoolean mPASLockState = new AtomicBoolean(true);
        Whitebox.setInternalState(mPersonalAccountAdapterInstance, PAS_LOCK_STATE_FIELD_NAME,
                mPASLockState);

        mPersonalAccountAdapterInstance.getCurrentProfile();
    }

    @Test
    public void REF_29589_UT_012_getProfileListTest() throws Exception {
        ParselFCAProfile[] parselFCAProfile = {mParselFCAProfileMock};
        List<FCAProfile> mFCAProfileList = new ArrayList<FCAProfile>();
        mFCAProfileList.add(mFCAProfileMock);

        whenNew(ParselFCAProfile.class).withAnyArguments().thenReturn(mParselFCAProfileMock);
        when(mIPersonalAccountCloudInterfaceMock.getProfileList()).thenReturn(mFCAProfileList);

        assertArrayEquals(parselFCAProfile, mPersonalAccountAdapterInstance.getProfileList());
    }

    @Test
    public void REF_29589_UT_013_getProfileListTest_uninit() throws Exception {
        List<FCAProfile> mFCAProfileList = new ArrayList<FCAProfile>();
        mFCAProfileList.add(mFCAProfileMock);

        when(mIPersonalAccountCloudInterfaceMock.getProfileList()).thenReturn(mFCAProfileList);

        // coverage when adapter uninit
        mPersonalAccountAdapterInstance.terminateConnection();
        assertNull(mPersonalAccountAdapterInstance.getProfileList());
    }

    @Test
    public void REF_29589_UT_014_getProfileListTest_null() throws Exception {
        when(mIPersonalAccountCloudInterfaceMock.getProfileList()).thenReturn(null);

        assertNull(mPersonalAccountAdapterInstance.getProfileList());
    }

    @Test
    public void REF_29589_UT_015_getProfileListTest_throwRemoteException() throws Exception {
        doThrow(RemoteException.class).when(
                mIPersonalAccountCloudInterfaceMock).getProfileList();

        assertNull(mPersonalAccountAdapterInstance.getProfileList());
    }

    @Test(expected = IllegalStateException.class)
    public void REF_29589_UT_016_getProfileListTest_throwIllegalStateException() throws Exception {
        AtomicBoolean mPASLockState = new AtomicBoolean(true);
        Whitebox.setInternalState(mPersonalAccountAdapterInstance, PAS_LOCK_STATE_FIELD_NAME,
                mPASLockState);

        mPersonalAccountAdapterInstance.getProfileList();
    }

    @Test
    public void REF_29589_UT_017_getConnectedProfileDataTest_FULL() throws Exception {
        Map<String, String> logicalProfileData = new HashMap<>();
        logicalProfileData.put(SOME_KEY_NAME, SOME_VALUE_NAME);

        when(mIPersonalAccountCloudInterfaceMock.getAllProfileData()).thenReturn(JSON_OBJECT);
        when(mProfileDataConverterMock.convertPhysicalDataToLogical(any())).thenReturn(
                logicalProfileData);

        // Test for all profile data
        assertEquals(logicalProfileData,mPersonalAccountAdapterInstance.getConnectedProfileData(
                IProfilesManager.VALUE_TYPE_FULL));
        verify(mProfilesDataStorageManagerMock).writeCachedProfileData(anyString(), any());
    }

    @Test
    public void REF_29589_UT_018_getConnectedProfileDataTest_uninit() throws Exception {
        Map<String, String> logicalProfileData = new HashMap<>();
        // coverage when adapter uninit
        mPersonalAccountAdapterInstance.terminateConnection();
        assertEquals(logicalProfileData, mPersonalAccountAdapterInstance.getConnectedProfileData(
                IProfilesManager.VALUE_TYPE_FULL));
        assertEquals(logicalProfileData, mPersonalAccountAdapterInstance.getConnectedProfileData(
                IProfilesManager.VALUE_TYPE_DIFF));
        assertEquals(logicalProfileData,
                mPersonalAccountAdapterInstance.getConnectedProfileData(INVALID_VALUE));
    }

    @Test
    public void REF_29589_UT_019_getConnectedProfileDataTest_DIFF() throws Exception {
        Map<String, String> logicalProfileData = new HashMap<>();
        logicalProfileData.put(SOME_KEY_NAME, SOME_VALUE_NAME);

        when(mIPersonalAccountCloudInterfaceMock.getAllProfileData()).thenReturn(JSON_OBJECT);
        when(mProfileDataConverterMock.convertPhysicalDataToLogical(any())).thenReturn(
                logicalProfileData);
        // This mock for check when the ParselFCAProfile is not null
        when(mIPersonalAccountCloudInterfaceMock.getCurrentProfile()).thenReturn(null);

        assertEquals(logicalProfileData, mPersonalAccountAdapterInstance.getConnectedProfileData(
                IProfilesManager.VALUE_TYPE_DIFF));
        verify(mProfilesDataStorageManagerMock).writeCachedProfileData(anyString(), any());
        verify(mProfilesDataStorageManagerMock).readCachedProfileData(any());
    }

    @Test
    public void REF_29589_UT_020_getConnectedProfileDataTest_Empy() throws Exception {
        Map<String, String> logicalProfileData = new HashMap<>();
        String EMPTY_JSON_OBJECT = "{}";

        when(mIPersonalAccountCloudInterfaceMock.getAllProfileData()).thenReturn(
                EMPTY_JSON_OBJECT);
        when(mProfileDataConverterMock.convertPhysicalDataToLogical(any())).thenReturn(
                logicalProfileData);

        assertEquals(logicalProfileData,
                mPersonalAccountAdapterInstance.getConnectedProfileData(INVALID_VALUE));
        verify(mProfilesDataStorageManagerMock).writeCachedProfileData(anyString(), any());
    }

    @Test
    public void REF_29589_UT_021_getConnectedProfileDataTest_null() throws Exception {
        Map<String, String> logicalProfileData = new HashMap<>();

        when(mIPersonalAccountCloudInterfaceMock.getAllProfileData()).thenReturn(null);
        when(mProfileDataConverterMock.convertPhysicalDataToLogical(any())).thenReturn(
                logicalProfileData);

        assertEquals(logicalProfileData,
                mPersonalAccountAdapterInstance.getConnectedProfileData(INVALID_VALUE));
        verify(mProfilesDataStorageManagerMock).writeCachedProfileData(anyString(), any());
    }

    @Test(expected = IllegalStateException.class)
    public void REF_29589_UT_022_getConnectedProfileDataTest_throwIllegalStateException()
                throws Exception {
        AtomicBoolean mPASLockState = new AtomicBoolean(true);
        Whitebox.setInternalState(mPersonalAccountAdapterInstance, PAS_LOCK_STATE_FIELD_NAME,
                mPASLockState);

        mPersonalAccountAdapterInstance.getConnectedProfileData(IProfilesManager.VALUE_TYPE_FULL);
    }

    @Test
    public void REF_29589_UT_023_getAllProfileDataTest_throwRemoteException()
            throws Exception {
        Map<String, String> logicalProfileData = new HashMap<>();
        doThrow(RemoteException.class).when(mIPersonalAccountCloudInterfaceMock).
                getAllProfileData();

        assertEquals(logicalProfileData,
                mPersonalAccountAdapterInstance.getConnectedProfileData(INVALID_VALUE));
        verify(mProfilesDataStorageManagerMock).writeCachedProfileData(anyString(), any());
    }

    @Test
    public void REF_29589_UT_024_getAllProfileDataTest_throwJsonException() throws Exception {
        Map<String, String> logicalProfileData = new HashMap<>();

        when(mIPersonalAccountCloudInterfaceMock.getAllProfileData()).thenReturn(EMTY_STRING);
        when(mProfileDataConverterMock.convertPhysicalDataToLogical(any())).thenReturn(
                logicalProfileData);

        assertEquals(logicalProfileData,
                mPersonalAccountAdapterInstance.getConnectedProfileData(INVALID_VALUE));
        verify(mProfilesDataStorageManagerMock).writeCachedProfileData(anyString(), any());
    }

    @Test
    public void REF_29589_UT_025_setConnectedProfileDataTest() throws Exception {
        Map<String, String> pofileData = new HashMap<>();
        pofileData.put(SOME_KEY_NAME, SOME_VALUE_NAME);

        JSONObject jsonObjOfProfileData = new JSONObject(pofileData);

        when(mProfileDataConverterMock.convertLogicalDataToPhysical(any())).thenReturn(pofileData);
        when(mProfileDataConverterMock.convertStringMapToJsonObject(any())).thenReturn(
                jsonObjOfProfileData);

        setupThreadPool();

        // Test for all profile data
        assertTrue(mPersonalAccountAdapterInstance.setConnectedProfileData(pofileData,
                IProfilesManager.VALUE_TYPE_FULL, FCA_PACKAGE_NAME_BASE));
        verify(mProfilesDataStorageManagerMock).writeCachedProfileData(anyString(), any());
    }

    @Test
    public void REF_29589_UT_026_setConnectedProfileDataTest_uninit() throws Exception {
        Map<String, String> pofileData = new HashMap<>();
        pofileData.put(SOME_KEY_NAME, SOME_VALUE_NAME);

        // coverage when adapter uninit
        mPersonalAccountAdapterInstance.terminateConnection();
        assertFalse(mPersonalAccountAdapterInstance.setConnectedProfileData(pofileData,
                IProfilesManager.VALUE_TYPE_FULL, FCA_PACKAGE_NAME_BASE));
    }

    @Test
    public void REF_29589_UT_027_setConnectedProfileDataTest_ModuleCount() throws Exception {
        Map<String, String> pofileData = new HashMap<>();
        pofileData.put(SOME_KEY_NAME, SOME_VALUE_NAME);

        JSONObject jsonObjOfProfileData = new JSONObject(pofileData);

        when(mProfileDataConverterMock.convertLogicalDataToPhysical(any())).thenReturn(pofileData);
        when(mProfileDataConverterMock.convertStringMapToJsonObject(any())).thenReturn(
                jsonObjOfProfileData);

        setupThreadPool();

        // Test for all profile data
        assertTrue(mPersonalAccountAdapterInstance.setConnectedProfileData(pofileData,
                IProfilesManager.VALUE_TYPE_FULL, FCA_PACKAGE_NAME_BASE));
        verify(mProfilesDataStorageManagerMock).writeCachedProfileData(anyString(), any());

        // coverage when adapter uninit ModuleCount <= 0
        when(mFutureMock.get()).thenReturn(0);
        assertFalse(mPersonalAccountAdapterInstance.setConnectedProfileData(pofileData,
                IProfilesManager.VALUE_TYPE_FULL, FCA_PACKAGE_NAME_BASE));
    }

    @Test
    public void REF_29589_UT_028_setConnectedProfileDataTest_profileIdIsNull() throws Exception {
        Map<String, String> pofileData = new HashMap<>();
        pofileData.put(SOME_KEY_NAME, SOME_VALUE_NAME);

        JSONObject jsonObjOfProfileData = new JSONObject(pofileData);

        when(mProfileDataConverterMock.convertLogicalDataToPhysical(any())).thenReturn(pofileData);
        when(mProfileDataConverterMock.convertStringMapToJsonObject(any())).thenReturn(
                jsonObjOfProfileData);
        // This mock for check when the ParselFCAProfile is not null
        when(mIPersonalAccountCloudInterfaceMock.getCurrentProfile()).thenReturn(null);

        setupThreadPool();

        // Test for diff profile data
        assertTrue(mPersonalAccountAdapterInstance.setConnectedProfileData(pofileData,
                IProfilesManager.VALUE_TYPE_DIFF, FCA_PACKAGE_NAME_BASE));
        verify(mProfilesDataStorageManagerMock).writeCachedProfileData(anyString(), any());
    }

    @Test
    public void REF_29589_UT_029_setConnectedProfileDataTest_profileDataIsEmpty() throws Exception {
        Map<String, String> pofileData = new HashMap<>();

        when(mProfileDataConverterMock.convertLogicalDataToPhysical(any())).thenReturn(pofileData);

        setupThreadPool();

        // Test for invalid profile data
        assertFalse(mPersonalAccountAdapterInstance.setConnectedProfileData(pofileData,
                INVALID_VALUE, EMTY_STRING));
        verify(mProfilePropertyChangeMonitorMock).waitForStartAndGetModuleCount();
        verify(mProfilePropertyChangeMonitorMock).receiveProfileChangeError();

        verifyStatic(ProfileDataConverter.class);
        ProfileDataConverter.convertLogicalDataToPhysical(any());
        verifyStatic(ProfileDataConverter.class, never());
        ProfileDataConverter.convertStringMapToJsonObject(any());
    }

    @Test
    public void REF_29589_UT_030_setConnectedProfileDataTest_throwJsonException() throws Exception {
        Map<String, String> pofileData = new HashMap<>();
        pofileData.put(SOME_KEY_NAME, SOME_VALUE_NAME);

        JSONObject jsonObjOfProfileData = new JSONObject(pofileData);

        when(mProfileDataConverterMock.convertLogicalDataToPhysical(any())).thenReturn(pofileData);
        when(mProfileDataConverterMock.convertStringMapToJsonObject(any())).thenReturn(
                jsonObjOfProfileData);
        doThrow(RemoteException.class).when(mIPersonalAccountCloudInterfaceMock).setAllProfileData(
                anyString());

        setupThreadPool();

        // Test for invalid profile data
        assertFalse(mPersonalAccountAdapterInstance.setConnectedProfileData(pofileData,
                IProfilesManager.VALUE_TYPE_FULL, FCA_PACKAGE_NAME_BASE));
    }

    @Test
    public void REF_29589_UT_031_setConnectedProfileDataTest_throwInterruptedException()
            throws Exception {
        Map<String, String> pofileData = new HashMap<>();
        pofileData.put(SOME_KEY_NAME, SOME_VALUE_NAME);

        JSONObject jsonObjOfProfileData = new JSONObject(pofileData);

        when(mFutureMock.get()).thenThrow(mInterruptedExceptionMock);
        when(mInterruptedExceptionMock.getMessage()).thenReturn(EMTY_STRING);
        when(mProfileDataConverterMock.convertLogicalDataToPhysical(any())).thenReturn(pofileData);
        when(mProfileDataConverterMock.convertStringMapToJsonObject(any())).thenReturn(
                jsonObjOfProfileData);

        setupThreadPool();

        // Test for all profile data
        assertFalse(mPersonalAccountAdapterInstance.setConnectedProfileData(pofileData,
                IProfilesManager.VALUE_TYPE_FULL, FCA_PACKAGE_NAME_BASE));
        verify(mProfilesDataStorageManagerMock).writeCachedProfileData(anyString(), any());
    }

    @Test
    public void REF_29589_UT_032_setConnectedProfileDataTest_throwInterruptedException_logMsgNull()
            throws Exception {
        Map<String, String> pofileData = new HashMap<>();
        pofileData.put(SOME_KEY_NAME, SOME_VALUE_NAME);

        JSONObject jsonObjOfProfileData = new JSONObject(pofileData);

        when(mFutureMock.get()).thenThrow(mInterruptedExceptionMock);
        when(mInterruptedExceptionMock.getMessage()).thenReturn(null);
        when(mProfileDataConverterMock.convertLogicalDataToPhysical(any())).thenReturn(pofileData);
        when(mProfileDataConverterMock.convertStringMapToJsonObject(any())).thenReturn(
                jsonObjOfProfileData);

        setupThreadPool();

        // Test for all profile data
        assertFalse(mPersonalAccountAdapterInstance.setConnectedProfileData(pofileData,
                IProfilesManager.VALUE_TYPE_FULL, FCA_PACKAGE_NAME_BASE));
        verify(mProfilesDataStorageManagerMock).writeCachedProfileData(anyString(), any());
    }

    @Test
    public void REF_29589_UT_033_setConnectedProfileDataTest_throwExecutionException()
            throws Exception {
        Map<String, String> pofileData = new HashMap<>();
        pofileData.put(SOME_KEY_NAME, SOME_VALUE_NAME);

        JSONObject jsonObjOfProfileData = new JSONObject(pofileData);

        when(mExecutionExceptionMock.getMessage()).thenReturn(EMTY_STRING);
        when(mFutureMock.get()).thenThrow(mExecutionExceptionMock);
        when(mProfileDataConverterMock.convertLogicalDataToPhysical(any())).thenReturn(pofileData);
        when(mProfileDataConverterMock.convertStringMapToJsonObject(any())).thenReturn(
                jsonObjOfProfileData);

        setupThreadPool();

        // Test for all profile data
        assertFalse(mPersonalAccountAdapterInstance.setConnectedProfileData(pofileData,
                IProfilesManager.VALUE_TYPE_FULL, FCA_PACKAGE_NAME_BASE));
        verify(mProfilesDataStorageManagerMock).writeCachedProfileData(anyString(), any());
    }

    @Test
    public void REF_29589_UT_034_setConnectedProfileDataTest_throwExecutionException_logMsgNull()
            throws Exception {
        Map<String, String> pofileData = new HashMap<>();
        pofileData.put(SOME_KEY_NAME, SOME_VALUE_NAME);

        JSONObject jsonObjOfProfileData = new JSONObject(pofileData);

        when(mExecutionExceptionMock.getMessage()).thenReturn(null);
        when(mFutureMock.get()).thenThrow(mExecutionExceptionMock);
        when(mProfileDataConverterMock.convertLogicalDataToPhysical(any())).thenReturn(pofileData);
        when(mProfileDataConverterMock.convertStringMapToJsonObject(any())).thenReturn(
                jsonObjOfProfileData);

        setupThreadPool();

        // Test for all profile data
        assertFalse(mPersonalAccountAdapterInstance.setConnectedProfileData(pofileData,
                IProfilesManager.VALUE_TYPE_FULL, FCA_PACKAGE_NAME_BASE));
        verify(mProfilesDataStorageManagerMock).writeCachedProfileData(anyString(), any());
    }

    @Test(expected = IllegalStateException.class)
    public void REF_29589_UT_035_setConnectedProfileDataTest_throwIllegalStateException()
                throws Exception {
        AtomicBoolean mPASLockState = new AtomicBoolean(true);
        Whitebox.setInternalState(mPersonalAccountAdapterInstance, PAS_LOCK_STATE_FIELD_NAME,
                mPASLockState);
        Map<String, String> pofileData = new HashMap<>();

        mPersonalAccountAdapterInstance.setConnectedProfileData(pofileData,
                IProfilesManager.VALUE_TYPE_FULL, FCA_PACKAGE_NAME_BASE);
    }

    @Test
    public void REF_29589_UT_036_getUploadSyncTypeTest_manual() throws Exception {
        when(mIPersonalAccountCloudInterfaceMock.getUploadSyncType()).thenReturn(
                IProfilesManager.VALUE_UPLOAD_SYNC_TYPE_MANUAL);
        assertEquals(IProfilesManager.VALUE_UPLOAD_SYNC_TYPE_MANUAL,
                mPersonalAccountAdapterInstance.getUploadSyncType());
    }

    @Test
    public void REF_29589_UT_037_getUploadSyncTypeTest_auto() throws Exception {
        when(mIPersonalAccountCloudInterfaceMock.getUploadSyncType()).thenReturn(
                IProfilesManager.VALUE_UPLOAD_SYNC_TYPE_AUTO);
        assertEquals(IProfilesManager.VALUE_UPLOAD_SYNC_TYPE_AUTO,
                mPersonalAccountAdapterInstance.getUploadSyncType());
    }

    @Test
    public void REF_29589_UT_038_getUploadSyncTypeTest_invalidValue() throws Exception {
        when(mIPersonalAccountCloudInterfaceMock.getUploadSyncType()).thenReturn(INVALID_VALUE);
        assertEquals(IProfilesManager.VALUE_UPLOAD_SYNC_TYPE_MANUAL,
                mPersonalAccountAdapterInstance.getUploadSyncType());
    }

    @Test
    public void REF_29589_UT_039_getUploadSyncTypeTest_uninit() throws Exception {
        // coverage when adapter uninit
        mPersonalAccountAdapterInstance.terminateConnection();
        assertEquals(IProfilesManager.VALUE_UPLOAD_SYNC_TYPE_MANUAL,
                mPersonalAccountAdapterInstance.getUploadSyncType());
    }

    @Test
    public void REF_29589_UT_040_getUploadSyncTypeTest_throwJsonException() throws Exception {
        doThrow(RemoteException.class).when(mIPersonalAccountCloudInterfaceMock)
                .getUploadSyncType();

        assertEquals(IProfilesManager.VALUE_UPLOAD_SYNC_TYPE_MANUAL,
                mPersonalAccountAdapterInstance.getUploadSyncType());
    }

    @Test
    public void REF_29589_UT_041_setUploadSyncTypeTest_true() throws Exception {
        when(mIPersonalAccountCloudInterfaceMock.setUploadSyncType(anyInt())).thenReturn(true);

        assertTrue(mPersonalAccountAdapterInstance.setUploadSyncType(
                IProfilesManager.VALUE_UPLOAD_SYNC_TYPE_MANUAL));
        assertTrue(mPersonalAccountAdapterInstance.setUploadSyncType(
                IProfilesManager.VALUE_UPLOAD_SYNC_TYPE_AUTO));
        assertTrue(mPersonalAccountAdapterInstance.setUploadSyncType(INVALID_VALUE));
    }

    @Test
    public void REF_29589_UT_042_setUploadSyncTypeTest_false() throws Exception {
        when(mIPersonalAccountCloudInterfaceMock.setUploadSyncType(anyInt())).thenReturn(false);

        assertFalse(mPersonalAccountAdapterInstance.setUploadSyncType(
                IProfilesManager.VALUE_UPLOAD_SYNC_TYPE_MANUAL));
        assertFalse(mPersonalAccountAdapterInstance.setUploadSyncType(
                IProfilesManager.VALUE_UPLOAD_SYNC_TYPE_AUTO));
        assertFalse(mPersonalAccountAdapterInstance.setUploadSyncType(INVALID_VALUE));
    }

    @Test
    public void REF_29589_UT_043_setUploadSyncTypeTest_uninit() throws Exception {
        // coverage when adapter uninit
        mPersonalAccountAdapterInstance.terminateConnection();
        assertFalse(mPersonalAccountAdapterInstance.setUploadSyncType(
                IProfilesManager.VALUE_UPLOAD_SYNC_TYPE_MANUAL));
    }

    @Test
    public void REF_29589_UT_044_setUploadSyncTypeTest_throwJsonException() throws Exception {
        doThrow(RemoteException.class).when(mIPersonalAccountCloudInterfaceMock)
                .setUploadSyncType(anyInt());

        assertFalse(mPersonalAccountAdapterInstance.setUploadSyncType(
                IProfilesManager.VALUE_UPLOAD_SYNC_TYPE_MANUAL));
    }

    @Test
    public void REF_29589_UT_045_getDownloadSyncTypeTest_manual() throws Exception {
        when(mIPersonalAccountCloudInterfaceMock.getDownloadSyncType()).thenReturn(
                IProfilesManager.VALUE_DOWNLOAD_SYNC_TYPE_MANUAL);
        assertEquals(IProfilesManager.VALUE_DOWNLOAD_SYNC_TYPE_MANUAL,
                mPersonalAccountAdapterInstance.getDownloadSyncType());
    }

    @Test
    public void REF_29589_UT_046_getDownloadSyncTypeTest_auto() throws Exception {
        when(mIPersonalAccountCloudInterfaceMock.getDownloadSyncType()).thenReturn(
                IProfilesManager.VALUE_DOWNLOAD_SYNC_TYPE_AUTO);
        assertEquals(IProfilesManager.VALUE_DOWNLOAD_SYNC_TYPE_AUTO,
                mPersonalAccountAdapterInstance.getDownloadSyncType());
    }

    @Test
    public void REF_29589_UT_047_getDownloadSyncTypeTest_invalidValue() throws Exception {
        when(mIPersonalAccountCloudInterfaceMock.getDownloadSyncType()).thenReturn(INVALID_VALUE);
        assertEquals(IProfilesManager.VALUE_DOWNLOAD_SYNC_TYPE_MANUAL,
                mPersonalAccountAdapterInstance.getDownloadSyncType());
    }

    @Test
    public void REF_29589_UT_048_getDownloadSyncTypeTest_uninit() throws Exception {
        // coverage when adapter uninit
        mPersonalAccountAdapterInstance.terminateConnection();
        assertEquals(IProfilesManager.VALUE_DOWNLOAD_SYNC_TYPE_MANUAL,
                mPersonalAccountAdapterInstance.getDownloadSyncType());
    }

    @Test
    public void REF_29589_UT_049_getDownloadSyncTypeTest_throwJsonException() throws Exception {
        doThrow(RemoteException.class).when(mIPersonalAccountCloudInterfaceMock)
                .getDownloadSyncType();

        assertEquals(IProfilesManager.VALUE_DOWNLOAD_SYNC_TYPE_MANUAL,
                mPersonalAccountAdapterInstance.getDownloadSyncType());
    }

    @Test
    public void REF_29589_UT_050_setDownloadSyncTypeTest_true() throws Exception {
        when(mIPersonalAccountCloudInterfaceMock.setDownloadSyncType(anyInt())).thenReturn(true);

        assertTrue(mPersonalAccountAdapterInstance.setDownloadSyncType(
                IProfilesManager.VALUE_DOWNLOAD_SYNC_TYPE_MANUAL));
        assertTrue(mPersonalAccountAdapterInstance.setDownloadSyncType(
                IProfilesManager.VALUE_DOWNLOAD_SYNC_TYPE_AUTO));
        assertTrue(mPersonalAccountAdapterInstance.setDownloadSyncType(INVALID_VALUE));
    }

    @Test
    public void REF_29589_UT_051_setDownloadSyncTypeTest_false() throws Exception {
        when(mIPersonalAccountCloudInterfaceMock.setDownloadSyncType(anyInt())).thenReturn(false);

        assertFalse(mPersonalAccountAdapterInstance.setDownloadSyncType(
                IProfilesManager.VALUE_DOWNLOAD_SYNC_TYPE_MANUAL));
        assertFalse(mPersonalAccountAdapterInstance.setDownloadSyncType(
                IProfilesManager.VALUE_DOWNLOAD_SYNC_TYPE_AUTO));
        assertFalse(mPersonalAccountAdapterInstance.setDownloadSyncType(INVALID_VALUE));
    }

    @Test
    public void REF_29589_UT_052_setDownloadSyncTypeTest_uninit() throws Exception {
        // coverage when adapter uninit
        mPersonalAccountAdapterInstance.terminateConnection();
        assertFalse(mPersonalAccountAdapterInstance.setDownloadSyncType(
                IProfilesManager.VALUE_DOWNLOAD_SYNC_TYPE_MANUAL));
    }

    @Test
    public void REF_29589_UT_053_setDownloadSyncTypeeTest_throwJsonException() throws Exception {
        doThrow(RemoteException.class).when(mIPersonalAccountCloudInterfaceMock)
                .setDownloadSyncType(anyInt());

        assertFalse(mPersonalAccountAdapterInstance.setDownloadSyncType(
                IProfilesManager.VALUE_DOWNLOAD_SYNC_TYPE_MANUAL));
    }

    @Test
    public void REF_29589_UT_054_isAdapterInitializedTest() throws Exception {
        setupAdapterInitialized(null, null, null);
        assertFalse(mPersonalAccountAdapterInstance.isAdapterInitialized());

        setupAdapterInitialized(mIPersonalAccountCloudInterfaceMock, null, null);
        assertFalse(mPersonalAccountAdapterInstance.isAdapterInitialized());

        setupAdapterInitialized(mIPersonalAccountCloudInterfaceMock,
                mIPersonalAccountServiceCallbackMock, null);
        assertFalse(mPersonalAccountAdapterInstance.isAdapterInitialized());

        setupAdapterInitialized(null, mIPersonalAccountServiceCallbackMock, null);
        assertFalse(mPersonalAccountAdapterInstance.isAdapterInitialized());

        setupAdapterInitialized(null, mIPersonalAccountServiceCallbackMock, mHandlerMock);
        assertFalse(mPersonalAccountAdapterInstance.isAdapterInitialized());

        setupAdapterInitialized(null, null, mHandlerMock);
        assertFalse(mPersonalAccountAdapterInstance.isAdapterInitialized());

        setupAdapterInitialized(mIPersonalAccountCloudInterfaceMock,
                mIPersonalAccountServiceCallbackMock, mHandlerMock);
        assertTrue(mPersonalAccountAdapterInstance.isAdapterInitialized());

        setupAdapterInitialized(mIPersonalAccountCloudInterfaceMock, null, mHandlerMock);
        assertFalse(mPersonalAccountAdapterInstance.isAdapterInitialized());
    }

    @Test
    public void REF_29589_UT_055_profileIdValetModeConvertTest() throws Exception {
        assertNotNull(mPersonalAccountAdapterInstance.getCurrentProfile());

        when(mFCAProfileMock.getProfileId()).thenReturn(
                PersonalAccountAdapter.PAS_VALET_ACCOUT_ID);
        assertNotNull(mPersonalAccountAdapterInstance.getCurrentProfile());
    }

    @Test
    public void REF_29589_UT_056_notifySettingsChangeTest() throws Exception {
        when(mConditionMock.await(any(long.class), any())).thenReturn(false);

        setupAsyncPost();
        setupProfileChangeCallbackBroadcasting(false);

        setupNotifySettingsChangeStates(true, true);
        mIPersonalAccountCloudListenerMock.notifySettingsChange();

        setupNotifySettingsChangeStates(true, false);
        mIPersonalAccountCloudListenerMock.notifySettingsChange();

        setupNotifySettingsChangeStates(false, true);
        mIPersonalAccountCloudListenerMock.notifySettingsChange();

        setupNotifySettingsChangeStates(false, false);
        mIPersonalAccountCloudListenerMock.notifySettingsChange();

        verify(mProfilePropertyChangeMonitorMock, times(4)).isMonitoringActive();
        verify(mIFcaProfileChangeCallbackMock, times(3)).onProfileDataChange();
    }

    @Test
    public void REF_29589_UT_057_notifySettingsChangeTest_isMonitoringActive() throws Exception {
        when(mProfilePropertyChangeMonitorMock.isMonitoringActive()).thenReturn(true);

        mIPersonalAccountCloudListenerMock.notifySettingsChange();
        verify(mProfilePropertyChangeMonitorMock).isMonitoringActive();
    }

    @Test
    public void REF_29589_UT_058_notifySettingsChangeTest_throwsRemoteException() throws Exception {
        Whitebox.setInternalState(mPersonalAccountAdapterInstance, PAS_LOCK_STATE_CV_FIELD_NAME,
                mConditionMock);

        when(mConditionMock.await(any(long.class), any())).thenReturn(false);

        setupAsyncPost();
        setupProfileChangeCallbackBroadcasting(true);
        setupNotifySettingsChangeStates(true, true);

        mPersonalAccountAdapterInstance.notifyProfileDataChange();
        verify(mIFcaProfileChangeCallbackMock).onProfileDataChange();

        verifyStatic(MLog.class);
        MLog.w(FcaProfileServiceLog.FUNC_ID,
                FcaProfileServiceLog.LOG_ID_REMOTE_EXCEPTION);
    }

    @Test
    public void REF_29589_UT_059_notifyProfileChangeTest() throws Exception {
        setupAsyncPost();
        setupProfileChangeCallbackBroadcasting(false);

        mIPersonalAccountCloudListenerMock.notifyProfileChange(PROFILE_ID, USER_NAME, mUriMock);
        verify(mIFcaProfileChangeCallbackMock).onCurrentProfileChange(any());
    }

    @Test
    public void REF_29589_UT_060_notifyProfileChangeTest_throwsRemoteException() throws Exception {
        setupAsyncPost();
        setupProfileChangeCallbackBroadcasting(true);

        mIPersonalAccountCloudListenerMock.notifyProfileChange(PROFILE_ID, USER_NAME, mUriMock);
        verify(mIFcaProfileChangeCallbackMock).onCurrentProfileChange(any());

        verifyStatic(MLog.class);
        MLog.w(FcaProfileServiceLog.FUNC_ID,
                FcaProfileServiceLog.LOG_ID_REMOTE_EXCEPTION);
    }

    @Test
    public void REF_29589_UT_061_notifyProfileListTest() throws Exception {
        List<FCAProfile> mFCAProfileList = new ArrayList<FCAProfile>();
        mFCAProfileList.add(mFCAProfileMock);

        when(mIPersonalAccountCloudInterfaceMock.getProfileList()).thenReturn(
                mFCAProfileList);

        setupAsyncPost();
        setupProfileChangeCallbackBroadcasting(false);

        mIPersonalAccountCloudListenerMock.notifyProfileList(mFCAProfileList);
        verify(mIFcaProfileChangeCallbackMock).onProfileListChange(any());
    }

    @Test
    public void REF_29589_UT_062_notifyProfileListTest_throwsRemoteException() throws Exception {
        List<FCAProfile> mFCAProfileList = new ArrayList<FCAProfile>();
        mFCAProfileList.add(mFCAProfileMock);

        when(mIPersonalAccountCloudInterfaceMock.getProfileList()).thenReturn(
                mFCAProfileList);

        setupAsyncPost();
        setupProfileChangeCallbackBroadcasting(true);

        mIPersonalAccountCloudListenerMock.notifyProfileList(mFCAProfileList);

        verify(mIFcaProfileChangeCallbackMock).onProfileListChange(any());
        verifyStatic(MLog.class);
        MLog.w(FcaProfileServiceLog.FUNC_ID,
                FcaProfileServiceLog.LOG_ID_REMOTE_EXCEPTION);
    }

    @Test
    public void REF_29589_UT_063_onUploadSyncTypeChangeTest_manual() throws Exception {
        setupAsyncPost();
        setupSyncTypeCallbackBroadcasting(false);

        mIPersonalAccountCloudListenerMock.onUploadSyncTypeChange(
                IProfilesManager.VALUE_UPLOAD_SYNC_TYPE_MANUAL);
        verify(mIFcaSyncTypeCallbackMock).onUploadSyncTypeChange(
                IProfilesManager.VALUE_UPLOAD_SYNC_TYPE_MANUAL);
    }

     @Test
    public void REF_29589_UT_064_onUploadSyncTypeChangeTest_auto() throws Exception {
        setupAsyncPost();
        setupSyncTypeCallbackBroadcasting(false);

        mIPersonalAccountCloudListenerMock.onUploadSyncTypeChange(
                IProfilesManager.VALUE_UPLOAD_SYNC_TYPE_AUTO);
        verify(mIFcaSyncTypeCallbackMock).onUploadSyncTypeChange(
                IProfilesManager.VALUE_UPLOAD_SYNC_TYPE_AUTO);
    }

     @Test
    public void REF_29589_UT_065_onUploadSyncTypeChangeTest_invalidValue() throws Exception {
        setupAsyncPost();
        setupSyncTypeCallbackBroadcasting(false);

        mIPersonalAccountCloudListenerMock.onUploadSyncTypeChange(INVALID_VALUE);
        verify(mIFcaSyncTypeCallbackMock).onUploadSyncTypeChange(INVALID_VALUE);
    }

    @Test
    public void REF_29589_UT_066_onUploadSyncTypeChangeTest_throwsRemoteException()
            throws Exception {
        setupAsyncPost();
        setupSyncTypeCallbackBroadcasting(true);

        mIPersonalAccountCloudListenerMock.onUploadSyncTypeChange(
                IProfilesManager.VALUE_UPLOAD_SYNC_TYPE_MANUAL);
        verify(mIFcaSyncTypeCallbackMock).onUploadSyncTypeChange(
                IProfilesManager.VALUE_UPLOAD_SYNC_TYPE_MANUAL);

        verifyStatic(MLog.class);
        MLog.w(FcaProfileServiceLog.FUNC_ID,
                FcaProfileServiceLog.LOG_ID_REMOTE_EXCEPTION);
    }

    @Test
    public void REF_29589_UT_067_onDownloadSyncTypeChangeTest_manual() throws Exception {
        setupAsyncPost();
        setupSyncTypeCallbackBroadcasting(false);

        mIPersonalAccountCloudListenerMock.onDownloadSyncTypeChange(
                IProfilesManager.VALUE_DOWNLOAD_SYNC_TYPE_MANUAL);
        verify(mIFcaSyncTypeCallbackMock).onDownloadSyncTypeChange(
                IProfilesManager.VALUE_DOWNLOAD_SYNC_TYPE_MANUAL);
    }

    @Test
    public void REF_29589_UT_068_onDownloadSyncTypeChangeTest_auto() throws Exception {
        setupAsyncPost();
        setupSyncTypeCallbackBroadcasting(false);

        mIPersonalAccountCloudListenerMock.onDownloadSyncTypeChange(
                IProfilesManager.VALUE_DOWNLOAD_SYNC_TYPE_AUTO);
        verify(mIFcaSyncTypeCallbackMock).onDownloadSyncTypeChange(
                IProfilesManager.VALUE_DOWNLOAD_SYNC_TYPE_AUTO);
    }

    @Test
    public void REF_29589_UT_069_onDownloadSyncTypeChangeTest_invalidValue() throws Exception {
        setupAsyncPost();
        setupSyncTypeCallbackBroadcasting(false);

        mIPersonalAccountCloudListenerMock.onDownloadSyncTypeChange(INVALID_VALUE);
        verify(mIFcaSyncTypeCallbackMock).onDownloadSyncTypeChange(INVALID_VALUE);
    }

    @Test
    public void REF_29589_UT_070_onUploadSyncTypeChangeTest_throwsRemoteException()
            throws Exception {
        setupAsyncPost();
        setupSyncTypeCallbackBroadcasting(true);

        mIPersonalAccountCloudListenerMock.onDownloadSyncTypeChange(
                IProfilesManager.VALUE_DOWNLOAD_SYNC_TYPE_MANUAL);
        verify(mIFcaSyncTypeCallbackMock).onDownloadSyncTypeChange(
                IProfilesManager.VALUE_DOWNLOAD_SYNC_TYPE_MANUAL);

        verifyStatic(MLog.class);
        MLog.w(FcaProfileServiceLog.FUNC_ID,
                FcaProfileServiceLog.LOG_ID_REMOTE_EXCEPTION);
    }

    @Test
    public void REF_29589_UT_071_notifyErrorStatusTest_profileLocked_false() throws Exception {
        setupThreadPool();

        mIPersonalAccountCloudListenerMock.notifyErrorStatus(SET_PROFILE_LOCKED);

        verifyStatic(MLog.class);
        MLog.i(FcaProfileServiceLog.FUNC_ID,
                FcaProfileServiceLog.LOG_ID_PROFILE_DATA_IS_LOCKED);
    }

    @Test
    public void REF_29589_UT_072_notifyErrorStatusTest_profileLocked_true() throws Exception {
        AtomicBoolean mPASLockState = new AtomicBoolean(true);
        Whitebox.setInternalState(mPersonalAccountAdapterInstance, PAS_LOCK_STATE_FIELD_NAME,
                mPASLockState);
        setupThreadPool();

        mIPersonalAccountCloudListenerMock.notifyErrorStatus(SET_PROFILE_LOCKED);

        verifyStatic(MLog.class, never());
        MLog.i(FcaProfileServiceLog.FUNC_ID,
                FcaProfileServiceLog.LOG_ID_PROFILE_DATA_IS_LOCKED);
    }

    @Test
    public void REF_29589_UT_073_notifyErrorStatusTest_profileUnlocked_true() throws Exception {
        AtomicBoolean mPASLockState = new AtomicBoolean(true);
        Whitebox.setInternalState(mPersonalAccountAdapterInstance, PAS_LOCK_STATE_FIELD_NAME,
                mPASLockState);
        setupThreadPool();

        mIPersonalAccountCloudListenerMock.notifyErrorStatus(SET_PROFILE_UNLOCKED);

        verifyStatic(MLog.class);
        MLog.i(FcaProfileServiceLog.FUNC_ID,
                FcaProfileServiceLog.LOG_ID_PROFILE_DATA_IS_NOT_LOCKED);
    }

    @Test
    public void REF_29589_UT_074_notifyErrorStatusTest_profileUnlocked_false() throws Exception {
        setupThreadPool();

        mIPersonalAccountCloudListenerMock.notifyErrorStatus(SET_PROFILE_UNLOCKED);

        verifyStatic(MLog.class, never());
        MLog.i(FcaProfileServiceLog.FUNC_ID,
                FcaProfileServiceLog.LOG_ID_PROFILE_DATA_IS_NOT_LOCKED);
    }

    @Test
    public void REF_29589_UT_075_notifyErrorStatusTest_profileDataError() throws Exception {
        AtomicReference<String> mProfileDataSetCallingPackageName = new AtomicReference<>(
                FCA_PACKAGE_NAME_BASE);
        Whitebox.setInternalState(mPersonalAccountAdapterInstance,
                "mProfileDataSetCallingPackageName", mProfileDataSetCallingPackageName);

        setupAsyncPost();
        setupIFcaFailCallback();
        setupFailCallbackBroadcasting(false);

        mIPersonalAccountCloudListenerMock.notifyErrorStatus(SET_PROFILE_DATA_ERROR);
        verify(mProfilePropertyChangeMonitorMock).receiveProfileChangeError();
        verify(mIFcaFailCallbackMock).onSetConnectedProfileDataFailed();
    }

    @Test
    public void REF_29589_UT_076_notifyErrorStatusTest_profileDataError_invalidPackageName()
            throws Exception {
        setupAsyncPost();
        setupIFcaFailCallback();
        setupFailCallbackBroadcasting(false);

        mIPersonalAccountCloudListenerMock.notifyErrorStatus(SET_PROFILE_DATA_ERROR);
        verify(mProfilePropertyChangeMonitorMock).receiveProfileChangeError();
    }

    @Test
    public void REF_29589_UT_077_notifyErrorStatusTest_profileDataError_throwsRemoteException()
            throws Exception {
        AtomicReference<String> mProfileDataSetCallingPackageName = new AtomicReference<>(
                FCA_PACKAGE_NAME_BASE);
        Whitebox.setInternalState(mPersonalAccountAdapterInstance,
                "mProfileDataSetCallingPackageName", mProfileDataSetCallingPackageName);

        setupAsyncPost();
        setupIFcaFailCallback();
        setupFailCallbackBroadcasting(true);

        mIPersonalAccountCloudListenerMock.notifyErrorStatus(SET_PROFILE_DATA_ERROR);
        verify(mProfilePropertyChangeMonitorMock).receiveProfileChangeError();

        verifyStatic(MLog.class);
        MLog.w(FcaProfileServiceLog.FUNC_ID,
                FcaProfileServiceLog.LOG_ID_REMOTE_EXCEPTION);
    }

    @Test
    public void REF_29589_UT_078_notifyErrorStatusTest_downloadSyncError() throws Exception {
        setupAsyncPost();
        setupIFcaFailCallback();
        setupFailCallbackBroadcasting(false);

        mIPersonalAccountCloudListenerMock.notifyErrorStatus(SET_DOWNLOAD_SYNC_ERROR);
        verify(mIFcaFailCallbackMock).onDownloadSyncTypeFail();
    }

    @Test
    public void REF_29589_UT_079_notifyErrorStatusTest_downloadSyncError_throwsRemoteException()
            throws Exception {
        setupAsyncPost();
        setupIFcaFailCallback();
        setupFailCallbackBroadcasting(true);

        mIPersonalAccountCloudListenerMock.notifyErrorStatus(SET_DOWNLOAD_SYNC_ERROR);

        verifyStatic(MLog.class);
        MLog.w(FcaProfileServiceLog.FUNC_ID,
                FcaProfileServiceLog.LOG_ID_REMOTE_EXCEPTION);
    }

    @Test
    public void REF_29589_UT_080_notifyErrorStatusTest_uploadSyncError() throws Exception {
        setupAsyncPost();
        setupIFcaFailCallback();
        setupFailCallbackBroadcasting(false);

        mIPersonalAccountCloudListenerMock.notifyErrorStatus(SET_UPLOAD_SYNC_ERROR);
        verify(mIFcaFailCallbackMock).onUploadSyncTypeFailed();
    }

    @Test
    public void REF_29589_UT_081_notifyErrorStatusTest_uploadSyncError_throwsRemoteException()
            throws Exception {
        setupAsyncPost();
        setupIFcaFailCallback();
        setupFailCallbackBroadcasting(true);

        mIPersonalAccountCloudListenerMock.notifyErrorStatus(SET_UPLOAD_SYNC_ERROR);

        verifyStatic(MLog.class);
        MLog.w(FcaProfileServiceLog.FUNC_ID,
                FcaProfileServiceLog.LOG_ID_REMOTE_EXCEPTION);
    }

    @Test
    public void REF_29589_UT_082_notifyProfilePropertyChangeNotificationCountTest()
            throws Exception {
        int countTest = 0;

        mIPersonalAccountCloudListenerMock.notifyProfilePropertyChangeNotificationCount(countTest);
        verify(mProfilePropertyChangeMonitorMock).start(anyInt());

        verifyStatic(MLog.class);
        MLog.i(eq(FcaProfileServiceLog.FUNC_ID),
                eq(FcaProfileServiceLog.LOG_ID_NOTIFY_PROFILE_PROPERTY_CHANGE_NOTIFICATION_COUNT),
                anyInt());
    }

    @Test
    public void REF_29589_UT_083_notifyProfilePropertyChangeToCloudTest() throws Exception {
        int moduleIdTest = 0;
        int statusTest = 0;

        mIPersonalAccountCloudListenerMock.notifyProfilePropertyChangeToCloud(moduleIdTest,
                statusTest);

        verify(mProfilePropertyChangeMonitorMock).receiveProfileChange(anyInt());
        verifyStatic(MLog.class);
        MLog.i(eq(FcaProfileServiceLog.FUNC_ID),
                eq(FcaProfileServiceLog.LOG_ID_NOTIFY_PROFILE_PROPERTY_CHANGE_TO_CLOUD),
                anyInt(), anyInt());
    }

    @Test
    public void REF_29589_UT_084_notifyErrorStatusTest_invalidValue() throws Exception {
        setupAsyncPost();

        mIPersonalAccountCloudListenerMock.notifyErrorStatus(INVALID_VALUE);

        verifyStatic(MLog.class);
        MLog.i(eq(FcaProfileServiceLog.FUNC_ID),
                eq(FcaProfileServiceLog.LOG_ID_NOTIFY_ERROR_STATUS), anyInt());
    }

    @Test
    public void REF_29589_UT_085_processLockStateChangeAsyncTest() throws Exception {
        Method method = Whitebox.getMethod(PersonalAccountAdapter.class,
                "processLockStateChangeAsync", int.class);

        // for coverage of unit tests
        method.invoke(mPersonalAccountAdapterInstance, INVALID_VALUE);
    }

    @Test
    public void REF_29589_UT_086_broadcastSetSyncErrorTest() throws Exception {
        Method method = Whitebox.getMethod(PersonalAccountAdapter.class,
                "broadcastSetSyncError", int.class);
        setupIFcaFailCallback();
        setupFailCallbackBroadcasting(true);

        // for coverage of unit tests
        method.invoke(mPersonalAccountAdapterInstance, INVALID_VALUE);
    }

    @Test
    public void REF_29589_UT_087_notifyProfileDataChangeTest() throws Exception {
        AtomicBoolean mPASLockState = mock(AtomicBoolean.class);
        Whitebox.setInternalState(mPersonalAccountAdapterInstance, PAS_LOCK_STATE_FIELD_NAME,
                mPASLockState);
        Whitebox.setInternalState(mPersonalAccountAdapterInstance, PAS_LOCK_STATE_CV_FIELD_NAME,
                mConditionMock);

        setupAsyncPost();

        when(mPASLockState.get()).thenReturn(false);
        mPersonalAccountAdapterInstance.notifyProfileDataChange();

        when(mPASLockState.get()).thenReturn(true, false);
        mPersonalAccountAdapterInstance.notifyProfileDataChange();

        when(mPASLockState.get()).thenReturn(true, true, true);
        when(mConditionMock.await(any(long.class), any())).thenReturn(false);
        mPersonalAccountAdapterInstance.notifyProfileDataChange();

        when(mPASLockState.get()).thenReturn(true, true, false);
        when(mConditionMock.await(any(long.class), any())).thenReturn(true);
        mPersonalAccountAdapterInstance.notifyProfileDataChange();

        when(mPASLockState.get()).thenReturn(true, true, false);
        when(mConditionMock.await(any(long.class), any())).thenReturn(false);
        mPersonalAccountAdapterInstance.notifyProfileDataChange();

        verify(mPASLockState, times(10)).get();
        verify(mConditionMock, times(3)).await(any(long.class), any());
        verifyStatic(MLog.class, times(2));
        MLog.w(FcaProfileServiceLog.FUNC_ID,
                FcaProfileServiceLog.LOG_ID_TIMEOUT_IS_OVER);
    }

    @Test
    public void REF_29589_UT_088_notifyProfileDataChangeTest_throwInterruptedException()
            throws Exception {
        AtomicBoolean mPASLockState = mock(AtomicBoolean.class);
        Whitebox.setInternalState(mPersonalAccountAdapterInstance, PAS_LOCK_STATE_FIELD_NAME,
                mPASLockState);
        Whitebox.setInternalState(mPersonalAccountAdapterInstance, PAS_LOCK_STATE_CV_FIELD_NAME,
                mConditionMock);
        when(mPASLockState.get()).thenReturn(true, true, false);
        doThrow(InterruptedException.class).when(mConditionMock).await(any(long.class),
                any());

        setupAsyncPost();

        mPersonalAccountAdapterInstance.notifyProfileDataChange();

        verify(mPASLockState, times(2)).get();
        verify(mConditionMock).await(any(long.class), any());
        verifyStatic(MLog.class, never());
        MLog.w(FcaProfileServiceLog.FUNC_ID,
                FcaProfileServiceLog.LOG_ID_TIMEOUT_IS_OVER);
    }
}
