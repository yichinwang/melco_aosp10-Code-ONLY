/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.ahu.lib.fcaprofileslib;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.os.Binder;
import android.os.RemoteException;

import com.fca.uconnect.ProfileDataNotAvailableException;
import com.fca.uconnect.PropertyNotSupported;
import com.fca.uconnect.managers.IProfilesManager;
import com.fca.uconnect.managers.IProfilesManager.FcaFailCallback;
import com.fca.uconnect.managers.IProfilesManager.FcaProfileChangeCallback;
import com.fca.uconnect.managers.IProfilesManager.FcaSyncTypeCallback;
import com.mitsubishielectric.ahu.appservice.fcaprofileserviceinterface.IFcaFailCallback;
import com.mitsubishielectric.ahu.appservice.fcaprofileserviceinterface.IFcaProfileChangeCallback;
import com.mitsubishielectric.ahu.appservice.fcaprofileserviceinterface.IFcaProfileService;
import com.mitsubishielectric.ahu.appservice.fcaprofileserviceinterface.IFcaSyncTypeCallback;
import com.mitsubishielectric.ahu.appservice.fcaprofileserviceinterface.ParselFCAProfile;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.HashMap;
import java.util.Map;

@RunWith(PowerMockRunner.class)
@PrepareForTest({Binder.class, ParselFCAProfile.class})
public class ProfilesManagerTest {

    private static final int VALUE_INVALID = -1;

    private static final String SOME_KEY_NAME = "someKey";
    private static final String SOME_VALUE_NAME = "someValue";

    @Mock private IFcaProfileService mIFcaProfileServiceMock;
    @Mock private FcaFailCallback mFcaFailCallbackMock;
    @Mock private FcaProfileChangeCallback mFcaProfileChangeCallbackMock;
    @Mock private FcaSyncTypeCallback mFcaSyncTypeCallbackMock;
    @Mock private ParselFCAProfile mParselFCAProfileMock;

    @Captor private ArgumentCaptor<IFcaFailCallback> mIFcaFailCallbackCaptor;
    @Captor private ArgumentCaptor<IFcaProfileChangeCallback> mIFcaProfileChangeCallbackCaptor;
    @Captor private ArgumentCaptor<IFcaSyncTypeCallback> mIFcaSyncTypeCallbackCaptor;

    private ProfilesManager mProfilesManager;

    @Before
    public void setup() {
        PowerMockito.suppress(MemberMatcher.constructorsDeclaredIn(Binder.class));

        mProfilesManager = new ProfilesManager(mIFcaProfileServiceMock);
    }

    private void registerSyncTypeChangeCallback() throws Exception {
        mProfilesManager.registerSyncTypeChange(mFcaSyncTypeCallbackMock);
    }

    private void registerProfileChangeCallback() throws Exception {
        mProfilesManager.registerProfileChange(mFcaProfileChangeCallbackMock);
    }

    private void registerFailCallback() throws Exception {
        mProfilesManager.registerFailCallback(mFcaFailCallbackMock);
    }

    private IFcaProfileChangeCallback captureIFcaProfileChangeCallback() throws Exception {
        mProfilesManager.registerProfileChange(mFcaProfileChangeCallbackMock);

        verify(mIFcaProfileServiceMock).
                registerProfileChange(mIFcaProfileChangeCallbackCaptor.capture());
        return mIFcaProfileChangeCallbackCaptor.getValue();
    }

    private IFcaSyncTypeCallback captureIFcaSyncTypeCallback() throws Exception {
        mProfilesManager.registerSyncTypeChange(mFcaSyncTypeCallbackMock);

        verify(mIFcaProfileServiceMock).
                registerSyncTypeChange(mIFcaSyncTypeCallbackCaptor.capture());
        return mIFcaSyncTypeCallbackCaptor.getValue();
    }

    private IFcaFailCallback captureIFcaFailCallback() throws Exception {
        mProfilesManager.registerFailCallback(mFcaFailCallbackMock);

        verify(mIFcaProfileServiceMock).
                registerFailCallback(mIFcaFailCallbackCaptor.capture());
        return mIFcaFailCallbackCaptor.getValue();
    }

    @Test
    public void REF_9011_UT_001_constructorTest() {
        assertNotNull(new ProfilesManager(mIFcaProfileServiceMock));
    }

    @Test
    public void REF_9011_UT_002_getManagerVersionTest() {
        assertEquals(mProfilesManager.getManagerVersion(), IProfilesManager.version);
    }

    @Test
    public void REF_9011_UT_003_getCurrentProfileTest() throws Exception {
        when(mIFcaProfileServiceMock.getCurrentProfile()).thenReturn(
                mParselFCAProfileMock);

        assertNotNull(mProfilesManager.getCurrentProfile());
    }

    @Test
    public void REF_9011_UT_004_getCurrentProfileTest_null() throws Exception {
        when(mIFcaProfileServiceMock.getCurrentProfile()).thenReturn(null);

        assertNull(mProfilesManager.getCurrentProfile());
    }

    @Test
    public void REF_9011_UT_005_getCurrentProfileTest_throwRemoteException() throws Exception {
        doThrow(RemoteException.class).when(mIFcaProfileServiceMock).getCurrentProfile();

        assertNull(mProfilesManager.getCurrentProfile());
    }

    @Test(expected = ProfileDataNotAvailableException.class)
    public void REF_9011_UT_006_getCurrentProfileTest_throwProfileDataNotAvailableException()
            throws Exception {
        doThrow(IllegalStateException.class).when(mIFcaProfileServiceMock).getCurrentProfile();

        mProfilesManager.getCurrentProfile();
    }

    @Test
    public void REF_9011_UT_007_getProfileListTest() throws Exception {
        ParselFCAProfile[] parselFCAProfileList = {mParselFCAProfileMock};
        when(mIFcaProfileServiceMock.getProfileList()).thenReturn(
                parselFCAProfileList);

        assertEquals(parselFCAProfileList, mProfilesManager.getProfileList());
    }

    @Test
    public void REF_9011_UT_008_getProfileListTest_null() throws Exception {
        when(mIFcaProfileServiceMock.getProfileList()).thenReturn(null);

        assertNull(mProfilesManager.getProfileList());
    }

    @Test
    public void REF_9011_UT_009_getProfileListTest_throwRemoteException() throws Exception {
        doThrow(RemoteException.class).when(mIFcaProfileServiceMock).getProfileList();

        assertNull(mProfilesManager.getProfileList());
    }

    @Test(expected = ProfileDataNotAvailableException.class)
    public void REF_9011_UT_010_getProfileListTest_throwProfileDataNotAvailableException()
            throws Exception {
        doThrow(IllegalStateException.class).when(mIFcaProfileServiceMock).getProfileList();

        mProfilesManager.getProfileList();
    }

    @Test
    public void REF_9011_UT_011_getConnectedProfileDataTest() throws Exception {
        Map<String, String> logicalProfileData = new HashMap<>();
        logicalProfileData.put(SOME_KEY_NAME, SOME_VALUE_NAME);

        when(mIFcaProfileServiceMock.getConnectedProfileData(anyInt())).thenReturn(
                logicalProfileData);

        assertEquals(logicalProfileData,
                mProfilesManager.getConnectedProfileData(IProfilesManager.VALUE_TYPE_FULL));
        assertEquals(logicalProfileData,
                mProfilesManager.getConnectedProfileData(IProfilesManager.VALUE_TYPE_DIFF));
        assertEquals(logicalProfileData,
                mProfilesManager.getConnectedProfileData(VALUE_INVALID));
    }

    @Test
    public void REF_9011_UT_012_getConnectedProfileDataTest_throwRemoteException()
            throws Exception {
        doThrow(RemoteException.class).
                when(mIFcaProfileServiceMock).getConnectedProfileData(anyInt());

        assertNull(mProfilesManager.getConnectedProfileData(IProfilesManager.VALUE_TYPE_FULL));
        assertNull(mProfilesManager.getConnectedProfileData(IProfilesManager.VALUE_TYPE_DIFF));
        assertNull(mProfilesManager.getConnectedProfileData(VALUE_INVALID));
    }

    @Test(expected = ProfileDataNotAvailableException.class)
    public void REF_9011_UT_013_getConnectedProfileDataTest_throwProfileDataNotAvailableException()
            throws Exception {
        doThrow(IllegalStateException.class).
                when(mIFcaProfileServiceMock).getConnectedProfileData(anyInt());

        mProfilesManager.getConnectedProfileData(IProfilesManager.VALUE_TYPE_FULL);
    }

    @Test
    public void REF_9011_UT_014_setConnectedProfileDataTest_success() throws Exception {
        when(mIFcaProfileServiceMock.setConnectedProfileData(any(),anyInt())).thenReturn(true);

        assertTrue(mProfilesManager.setConnectedProfileData(new HashMap<>(),
                IProfilesManager.VALUE_TYPE_FULL));
        assertTrue(mProfilesManager.setConnectedProfileData(new HashMap<>(),
                IProfilesManager.VALUE_TYPE_DIFF));
        assertTrue(mProfilesManager.setConnectedProfileData(new HashMap<>(),
                VALUE_INVALID));
    }

    @Test
    public void REF_9011_UT_015_setConnectedProfileDataTest_failed() throws Exception {
        when(mIFcaProfileServiceMock.setConnectedProfileData(any(),anyInt())).thenReturn(false);

        assertFalse(mProfilesManager.setConnectedProfileData(new HashMap<>(),
                IProfilesManager.VALUE_TYPE_FULL));
        assertFalse(mProfilesManager.setConnectedProfileData(new HashMap<>(),
                IProfilesManager.VALUE_TYPE_DIFF));
        assertFalse(mProfilesManager.setConnectedProfileData(new HashMap<>(),
                VALUE_INVALID));
    }

    @Test
    public void REF_9011_UT_016_setConnectedProfileDataTest_null() throws Exception {
        assertFalse(mProfilesManager.setConnectedProfileData(null,
                IProfilesManager.VALUE_TYPE_FULL));
        assertFalse(mProfilesManager.setConnectedProfileData(null,
                IProfilesManager.VALUE_TYPE_DIFF));
        assertFalse(mProfilesManager.setConnectedProfileData(null,
                VALUE_INVALID));
    }

    @Test
    public void REF_9011_UT_017_setConnectedProfileDataTest_throwRemoteException()
            throws Exception {
        doThrow(RemoteException.class).
                when(mIFcaProfileServiceMock).setConnectedProfileData(any(),anyInt());

        assertFalse(mProfilesManager.setConnectedProfileData(new HashMap<>(),
                IProfilesManager.VALUE_TYPE_FULL));
        assertFalse(mProfilesManager.setConnectedProfileData(new HashMap<>(),
                IProfilesManager.VALUE_TYPE_DIFF));
        assertFalse(mProfilesManager.setConnectedProfileData(new HashMap<>(),
                VALUE_INVALID));
    }

    @Test(expected = ProfileDataNotAvailableException.class)
    public void REF_9011_UT_018_setConnectedProfileDataTest_throwRemoteException()
            throws Exception {
        doThrow(IllegalStateException.class).
                when(mIFcaProfileServiceMock).setConnectedProfileData(any(),anyInt());

        mProfilesManager.setConnectedProfileData(new HashMap<>(),
                IProfilesManager.VALUE_TYPE_FULL);
    }

    @Test
    public void REF_9011_UT_019_getUploadSyncTypeTest_auto() throws Exception {
        when(mIFcaProfileServiceMock.getUploadSyncType()).thenReturn(
                IProfilesManager.VALUE_UPLOAD_SYNC_TYPE_AUTO);

        assertEquals(IProfilesManager.VALUE_UPLOAD_SYNC_TYPE_AUTO,
                mProfilesManager.getUploadSyncType());
    }

    @Test
    public void REF_9011_UT_020_getUploadSyncTypeTest_manual() throws Exception {
        when(mIFcaProfileServiceMock.getUploadSyncType()).thenReturn(
                IProfilesManager.VALUE_UPLOAD_SYNC_TYPE_MANUAL);

        assertEquals(IProfilesManager.VALUE_UPLOAD_SYNC_TYPE_MANUAL,
                mProfilesManager.getUploadSyncType());
    }

    @Test
    public void REF_9011_UT_021_getUploadSyncTypeTest_invalidValue() throws Exception {
        when(mIFcaProfileServiceMock.getUploadSyncType()).thenReturn(VALUE_INVALID);

        assertEquals(VALUE_INVALID, mProfilesManager.getUploadSyncType());
    }

    @Test
    public void REF_9011_UT_022_getUploadSyncTypeTest_throwRemoteException() throws Exception {
        doThrow(RemoteException.class).when(mIFcaProfileServiceMock).getUploadSyncType();

        assertEquals(IProfilesManager.VALUE_UPLOAD_SYNC_TYPE_AUTO,
                mProfilesManager.getUploadSyncType());
    }

    @Test
    public void REF_9011_UT_023_setUploadSyncTypeTest_auto_success() throws Exception {
        when(mIFcaProfileServiceMock.setUploadSyncType(anyInt())).thenReturn(true);

        assertTrue(mProfilesManager.setUploadSyncType(
                IProfilesManager.VALUE_UPLOAD_SYNC_TYPE_AUTO));
    }

    @Test
    public void REF_9011_UT_024_setUploadSyncTypeTest_auto_failed() throws Exception {
        when(mIFcaProfileServiceMock.setUploadSyncType(anyInt())).thenReturn(false);

        assertFalse(mProfilesManager.setUploadSyncType(
                IProfilesManager.VALUE_UPLOAD_SYNC_TYPE_AUTO));
    }

    @Test
    public void REF_9011_UT_025_setUploadSyncTypeTest_manual_success() throws Exception {
        when(mIFcaProfileServiceMock.setUploadSyncType(anyInt())).thenReturn(true);

        assertTrue(mProfilesManager.setUploadSyncType(
                IProfilesManager.VALUE_UPLOAD_SYNC_TYPE_MANUAL));
    }

    @Test
    public void REF_9011_UT_026_setUploadSyncTypeTest_manual_failed() throws Exception {
        when(mIFcaProfileServiceMock.setUploadSyncType(anyInt())).thenReturn(false);

        assertFalse(mProfilesManager.setUploadSyncType(
                IProfilesManager.VALUE_UPLOAD_SYNC_TYPE_MANUAL));
    }

    @Test
    public void REF_9011_UT_027_setUploadSyncTypeTest_invalidValue_success() throws Exception {
        when(mIFcaProfileServiceMock.setUploadSyncType(anyInt())).thenReturn(true);

        assertTrue(mProfilesManager.setUploadSyncType(VALUE_INVALID));
    }

    @Test
    public void REF_9011_UT_028_setUploadSyncTypeTest_invalidValue_failed() throws Exception {
        when(mIFcaProfileServiceMock.setUploadSyncType(anyInt())).thenReturn(false);

        assertFalse(mProfilesManager.setUploadSyncType(VALUE_INVALID));
    }

    @Test
    public void REF_9011_UT_029_setUploadSyncTypeTest_throwRemoteException() throws Exception {
        doThrow(RemoteException.class).when(mIFcaProfileServiceMock).setUploadSyncType(anyInt());

        assertFalse(mProfilesManager.setUploadSyncType(
                IProfilesManager.VALUE_UPLOAD_SYNC_TYPE_AUTO));
    }

    @Test
    public void REF_9011_UT_030_getDownloadSyncTypeTest_auto() throws Exception {
        when(mIFcaProfileServiceMock.getDownloadSyncType()).thenReturn(
                IProfilesManager.VALUE_DOWNLOAD_SYNC_TYPE_AUTO);

        assertEquals(IProfilesManager.VALUE_DOWNLOAD_SYNC_TYPE_AUTO,
                mProfilesManager.getDownloadSyncType());
    }

    @Test
    public void REF_9011_UT_031_getDownloadSyncTypeTest_manual() throws Exception {
        when(mIFcaProfileServiceMock.getDownloadSyncType()).thenReturn(
                IProfilesManager.VALUE_DOWNLOAD_SYNC_TYPE_MANUAL);

        assertEquals(IProfilesManager.VALUE_DOWNLOAD_SYNC_TYPE_MANUAL,
                mProfilesManager.getDownloadSyncType());
    }

    @Test
    public void REF_9011_UT_032_getDownloadSyncTypeTest_invalidValue() throws Exception {
        when(mIFcaProfileServiceMock.getDownloadSyncType()).thenReturn(VALUE_INVALID);

        assertEquals(VALUE_INVALID, mProfilesManager.getDownloadSyncType());
    }

    @Test
    public void REF_9011_UT_033_getDownloadSyncTypeTest_throwRemoteException() throws Exception {
        doThrow(RemoteException.class).when(mIFcaProfileServiceMock).getDownloadSyncType();

        assertEquals(IProfilesManager.VALUE_DOWNLOAD_SYNC_TYPE_AUTO,
                mProfilesManager.getDownloadSyncType());
    }

    @Test
    public void REF_9011_UT_034_setDownloadSyncTypeTest_auto_success() throws Exception {
        when(mIFcaProfileServiceMock.setDownloadSyncType(anyInt())).thenReturn(true);

        assertTrue(mProfilesManager.setDownloadSyncType(
                IProfilesManager.VALUE_DOWNLOAD_SYNC_TYPE_AUTO));
    }

    @Test
    public void REF_9011_UT_035_setDownloadSyncTypeTest_auto_failed() throws Exception {
        when(mIFcaProfileServiceMock.setDownloadSyncType(anyInt())).thenReturn(false);

        assertFalse(mProfilesManager.setDownloadSyncType(
                IProfilesManager.VALUE_DOWNLOAD_SYNC_TYPE_AUTO));
    }

    @Test
    public void REF_9011_UT_036_setDownloadSyncTypeTest_manual_success() throws Exception {
        when(mIFcaProfileServiceMock.setDownloadSyncType(anyInt())).thenReturn(true);

        assertTrue(mProfilesManager.setDownloadSyncType(
                IProfilesManager.VALUE_DOWNLOAD_SYNC_TYPE_MANUAL));
    }

    @Test
    public void REF_9011_UT_037_setDownloadSyncTypeTest_manual_failed() throws Exception {
        when(mIFcaProfileServiceMock.setDownloadSyncType(anyInt())).thenReturn(false);

        assertFalse(mProfilesManager.setDownloadSyncType(
                IProfilesManager.VALUE_DOWNLOAD_SYNC_TYPE_MANUAL));
    }

    @Test
    public void REF_9011_UT_038_setDownloadSyncTypeTest_invalidValue_success() throws Exception {
        when(mIFcaProfileServiceMock.setDownloadSyncType(anyInt())).thenReturn(true);

        assertTrue(mProfilesManager.setDownloadSyncType(VALUE_INVALID));
    }

    @Test
    public void REF_9011_UT_039_setDownloadSyncTypeTest_invalidValue_failed() throws Exception {
        when(mIFcaProfileServiceMock.setDownloadSyncType(anyInt())).thenReturn(false);

        assertFalse(mProfilesManager.setDownloadSyncType(VALUE_INVALID));
    }

    @Test
    public void REF_9011_UT_040_setDownloadSyncTypeTest_throwRemoteException() throws Exception {
        doThrow(RemoteException.class).when(mIFcaProfileServiceMock).setDownloadSyncType(anyInt());

        assertFalse(mProfilesManager.setDownloadSyncType(
                IProfilesManager.VALUE_DOWNLOAD_SYNC_TYPE_AUTO));
    }

    @Test
    public void REF_9011_UT_041_registerSyncTypeChangeTest_success() throws Exception {
        when(mIFcaProfileServiceMock.registerSyncTypeChange(any())).thenReturn(true);

        assertTrue(mProfilesManager.registerSyncTypeChange(mFcaSyncTypeCallbackMock));
    }

    @Test
    public void REF_9011_UT_042_registerSyncTypeChangeTest_failed() throws Exception {
        when(mIFcaProfileServiceMock.registerSyncTypeChange(any())).thenReturn(false);

        assertFalse(mProfilesManager.registerSyncTypeChange(mFcaSyncTypeCallbackMock));
    }

    @Test
    public void REF_9011_UT_043_registerSyncTypeChangeTest_alreadyRegistered() throws Exception {
        when(mIFcaProfileServiceMock.registerSyncTypeChange(any())).thenReturn(true);

        assertTrue(mProfilesManager.registerSyncTypeChange(mFcaSyncTypeCallbackMock));
        assertFalse(mProfilesManager.registerSyncTypeChange(mFcaSyncTypeCallbackMock));
    }

    @Test
    public void REF_9011_UT_044_registerSyncTypeChangeTest_throwRemoteException()
            throws Exception {
        doThrow(RemoteException.class).when(mIFcaProfileServiceMock).registerSyncTypeChange(any());

        assertFalse(mProfilesManager.registerSyncTypeChange(mFcaSyncTypeCallbackMock));
    }

    @Test
    public void REF_9011_UT_045_registerSyncTypeChangeTest_callbackIsNull() throws Exception {
        assertFalse(mProfilesManager.registerSyncTypeChange(null));
    }

    @Test
    public void REF_9011_UT_046_unregisterSyncTypeChangeTest_success() throws Exception {
        registerSyncTypeChangeCallback();
        when(mIFcaProfileServiceMock.unregisterSyncTypeChange(any())).thenReturn(true);

        assertTrue(mProfilesManager.unregisterSyncTypeChange(mFcaSyncTypeCallbackMock));
    }

    @Test
    public void REF_9011_UT_047_unregisterSyncTypeChangeTest_listNotEmptyAfterRemove()
            throws Exception {
        registerSyncTypeChangeCallback();

        mProfilesManager.registerSyncTypeChange(mock(FcaSyncTypeCallback.class));

        assertFalse(mProfilesManager.unregisterSyncTypeChange(mFcaSyncTypeCallbackMock));
    }

    @Test
    public void REF_9011_UT_048_unregisterSyncTypeChangeTest_noneRegisteredCallbacks()
            throws Exception {
        assertFalse(mProfilesManager.unregisterSyncTypeChange(mFcaSyncTypeCallbackMock));
    }

    @Test
    public void REF_9011_UT_049_unregisterSyncTypeChangeTest_throwRemoteException()
            throws Exception {
        registerSyncTypeChangeCallback();
        doThrow(RemoteException.class).when(mIFcaProfileServiceMock).
                unregisterSyncTypeChange(any());

        assertFalse(mProfilesManager.unregisterSyncTypeChange(mFcaSyncTypeCallbackMock));
    }

    @Test
    public void REF_9011_UT_050_unregisterSyncTypeChangeTest_nullCallback() throws Exception {
        assertFalse(mProfilesManager.unregisterSyncTypeChange(null));
    }

    @Test
    public void REF_9011_UT_051_registerProfileChangeTest_success() throws Exception {
        when(mIFcaProfileServiceMock.registerProfileChange(any())).thenReturn(true);

        assertTrue(mProfilesManager.registerProfileChange(mFcaProfileChangeCallbackMock));
    }

    @Test
    public void REF_9011_UT_052_registerProfileChangeTest_failed() throws Exception {
        when(mIFcaProfileServiceMock.registerProfileChange(any())).thenReturn(false);

        assertFalse(mProfilesManager.registerProfileChange(mFcaProfileChangeCallbackMock));
    }

    @Test
    public void REF_9011_UT_053_registerProfileChangeTest_alreadyRegistered() throws Exception {
        when(mIFcaProfileServiceMock.registerProfileChange(any())).thenReturn(true);

        assertTrue(mProfilesManager.registerProfileChange(mFcaProfileChangeCallbackMock));
        assertFalse(mProfilesManager.registerProfileChange(mFcaProfileChangeCallbackMock));
    }

    @Test
    public void REF_9011_UT_054_registerProfileChangeTest_throwRemoteException()
            throws Exception {
        doThrow(RemoteException.class).when(mIFcaProfileServiceMock).registerProfileChange(any());

        assertFalse(mProfilesManager.registerProfileChange(mFcaProfileChangeCallbackMock));
    }

    @Test
    public void REF_9011_UT_055_registerProfileChangeTest_callbackIsNull() throws Exception {
        assertFalse(mProfilesManager.registerProfileChange(null));
    }

    @Test
    public void REF_9011_UT_056_unregisterProfileChangeTest_success() throws Exception {
        registerProfileChangeCallback();
        when(mIFcaProfileServiceMock.unregisterProfileChange(any())).thenReturn(true);

        assertTrue(mProfilesManager.unregisterProfileChange(mFcaProfileChangeCallbackMock));
    }

    @Test
    public void REF_9011_UT_057_unregisterProfileChangeTest_listNotEmptyAfterRemove()
            throws Exception {
        registerProfileChangeCallback();

        mProfilesManager.registerProfileChange(mock(FcaProfileChangeCallback.class));

        assertFalse(mProfilesManager.unregisterProfileChange(mFcaProfileChangeCallbackMock));
    }

    @Test
    public void REF_9011_UT_058_unregisterProfileChangeTest_noneRegisteredCallbacks()
            throws Exception {
        assertFalse(mProfilesManager.unregisterProfileChange(mFcaProfileChangeCallbackMock));
    }

    @Test
    public void REF_9011_UT_059_unregisterProfileChangeTest_throwRemoteException()
            throws Exception {
        registerProfileChangeCallback();
        doThrow(RemoteException.class).when(mIFcaProfileServiceMock).
                unregisterProfileChange(any());

        assertFalse(mProfilesManager.unregisterProfileChange(mFcaProfileChangeCallbackMock));
    }

    @Test
    public void REF_9011_UT_060_unregisterProfileChangeTest_nullCallback() throws Exception {
        assertFalse(mProfilesManager.unregisterProfileChange(null));
    }

    @Test
    public void REF_9011_UT_061_registerFailCallbackTest_success() throws Exception {
        when(mIFcaProfileServiceMock.registerFailCallback(any())).thenReturn(true);

        assertTrue(mProfilesManager.registerFailCallback(mFcaFailCallbackMock));
    }

    @Test
    public void REF_9011_UT_062_registerFailCallbackTest_failed() throws Exception {
        when(mIFcaProfileServiceMock.registerFailCallback(any())).thenReturn(false);

        assertFalse(mProfilesManager.registerFailCallback(mFcaFailCallbackMock));
    }

    @Test
    public void REF_9011_UT_063_registerFailCallbackTest_alreadyRegistered() throws Exception {
        when(mIFcaProfileServiceMock.registerFailCallback(any())).thenReturn(true);

        assertTrue(mProfilesManager.registerFailCallback(mFcaFailCallbackMock));
        assertFalse(mProfilesManager.registerFailCallback(mFcaFailCallbackMock));
    }

    @Test
    public void REF_9011_UT_064_registerFailCallbackTest_throwRemoteException()
            throws Exception {
        doThrow(RemoteException.class).when(mIFcaProfileServiceMock).registerFailCallback(any());

        assertFalse(mProfilesManager.registerFailCallback(mFcaFailCallbackMock));
    }

    @Test
    public void REF_9011_UT_065_registerFailCallbackTest_callbackIsNull() throws Exception {
        assertFalse(mProfilesManager.registerFailCallback(null));
    }

    @Test
    public void REF_9011_UT_066_unregisterFailCallbackTest_success() throws Exception {
        registerFailCallback();
        when(mIFcaProfileServiceMock.unregisterFailCallback(any())).thenReturn(true);

        assertTrue(mProfilesManager.unregisterFailCallback(mFcaFailCallbackMock));
    }

    @Test
    public void REF_9011_UT_067_unregisterFailCallbackTest_listNotEmptyAfterRemove()
            throws Exception {
        registerFailCallback();

        mProfilesManager.registerFailCallback(mock(FcaFailCallback.class));

        assertFalse(mProfilesManager.unregisterFailCallback(mFcaFailCallbackMock));
    }

    @Test
    public void REF_9011_UT_068_unregisterFailCallbackTest_noneRegisteredCallbacks()
            throws Exception {
        assertFalse(mProfilesManager.unregisterFailCallback(mFcaFailCallbackMock));
    }

    @Test
    public void REF_9011_UT_069_unregisterFailCallbackTest_throwRemoteException()
            throws Exception {
        registerFailCallback();
        doThrow(RemoteException.class).when(mIFcaProfileServiceMock).
                unregisterFailCallback(any());

        assertFalse(mProfilesManager.unregisterFailCallback(mFcaFailCallbackMock));
    }

    @Test
    public void REF_9011_UT_070_unregisterFailCallbackTest_nullCallback() throws Exception {
        assertFalse(mProfilesManager.unregisterFailCallback(null));
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_9011_UT_071_registerProfileListChangeTest() throws Exception {
        mProfilesManager.registerProfileListChange(mFcaProfileChangeCallbackMock);
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_9011_UT_072_registerProfileListChangeTest_callbackIsNull() throws Exception {
        mProfilesManager.registerProfileListChange(null);
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_9011_UT_073_unregisterProfileListChangeTest() throws Exception {
        mProfilesManager.unregisterProfileListChange(mFcaProfileChangeCallbackMock);
    }

    @Test(expected = PropertyNotSupported.class)
    public void REF_9011_UT_074_unregisterProfileListChangeTest_nullCallback() throws Exception {
        mProfilesManager.unregisterProfileListChange(null);
    }

    @Test
    public void REF_9011_UT_075_onCurrentProfileChangeTest() throws Exception {
        IFcaProfileChangeCallback callback = captureIFcaProfileChangeCallback();

        callback.onCurrentProfileChange(mParselFCAProfileMock);

        verify(mFcaProfileChangeCallbackMock).onCurrentProfileChange(mParselFCAProfileMock);
    }

    @Test
    public void REF_9011_UT_076_onCurrentProfileChangeTest_null() throws Exception {
        IFcaProfileChangeCallback callback = captureIFcaProfileChangeCallback();

        callback.onCurrentProfileChange(null);

        verify(mFcaProfileChangeCallbackMock).onCurrentProfileChange(null);
    }

    @Test
    public void REF_9011_UT_077_onProfileListChangeTest() throws Exception {
        IFcaProfileChangeCallback callback = captureIFcaProfileChangeCallback();
        ParselFCAProfile[] parselFCAProfileList = {mParselFCAProfileMock};

        callback.onProfileListChange(parselFCAProfileList);

        verify(mFcaProfileChangeCallbackMock).onProfileListChange(parselFCAProfileList);
    }

    @Test
    public void REF_9011_UT_078_onProfileListChangeTest_null() throws Exception {
        IFcaProfileChangeCallback callback = captureIFcaProfileChangeCallback();

        callback.onProfileListChange(null);

        verify(mFcaProfileChangeCallbackMock).onProfileListChange(null);
    }

    @Test
    public void REF_9011_UT_079_onProfileDataChangeTest() throws Exception {
        IFcaProfileChangeCallback callback = captureIFcaProfileChangeCallback();

        callback.onProfileDataChange();

        verify(mFcaProfileChangeCallbackMock).onProfileDataChange();
    }

    @Test
    public void REF_9011_UT_080_onUploadSyncTypeChangeTest_auto() throws Exception {
        IFcaSyncTypeCallback callback = captureIFcaSyncTypeCallback();

        callback.onUploadSyncTypeChange(IProfilesManager.VALUE_UPLOAD_SYNC_TYPE_AUTO);

        verify(mFcaSyncTypeCallbackMock).onUploadSyncTypeChange(
                IProfilesManager.VALUE_UPLOAD_SYNC_TYPE_AUTO);
    }

    @Test
    public void REF_9011_UT_081_onUploadSyncTypeChangeTest_manual() throws Exception {
        IFcaSyncTypeCallback callback = captureIFcaSyncTypeCallback();

        callback.onUploadSyncTypeChange(IProfilesManager.VALUE_UPLOAD_SYNC_TYPE_MANUAL);

        verify(mFcaSyncTypeCallbackMock).onUploadSyncTypeChange(
                IProfilesManager.VALUE_UPLOAD_SYNC_TYPE_MANUAL);
    }

    @Test
    public void REF_9011_UT_082_onUploadSyncTypeChangeTest_invalidValue() throws Exception {
        IFcaSyncTypeCallback callback = captureIFcaSyncTypeCallback();

        callback.onUploadSyncTypeChange(VALUE_INVALID);

        verify(mFcaSyncTypeCallbackMock).onUploadSyncTypeChange(VALUE_INVALID);
    }

    @Test
    public void REF_9011_UT_083_onDownloadSyncTypeChangeTest_auto() throws Exception {
        IFcaSyncTypeCallback callback = captureIFcaSyncTypeCallback();

        callback.onDownloadSyncTypeChange(IProfilesManager.VALUE_DOWNLOAD_SYNC_TYPE_AUTO);

        verify(mFcaSyncTypeCallbackMock).onDownloadSyncTypeChange(
                IProfilesManager.VALUE_UPLOAD_SYNC_TYPE_AUTO);
    }

    @Test
    public void REF_9011_UT_084_onUploadSyncTypeChangeTest_manual() throws Exception {
        IFcaSyncTypeCallback callback = captureIFcaSyncTypeCallback();

        callback.onDownloadSyncTypeChange(IProfilesManager.VALUE_DOWNLOAD_SYNC_TYPE_MANUAL);

        verify(mFcaSyncTypeCallbackMock).onDownloadSyncTypeChange(
                IProfilesManager.VALUE_UPLOAD_SYNC_TYPE_MANUAL);
    }

    @Test
    public void REF_9011_UT_085_onUploadSyncTypeChangeTest_invalidValue() throws Exception {
        IFcaSyncTypeCallback callback = captureIFcaSyncTypeCallback();

        callback.onDownloadSyncTypeChange(VALUE_INVALID);

        verify(mFcaSyncTypeCallbackMock).onDownloadSyncTypeChange(VALUE_INVALID);
    }

    @Test
    public void REF_9011_UT_086_onUploadSyncTypeFailedTest() throws Exception {
        IFcaFailCallback callback = captureIFcaFailCallback();

        callback.onUploadSyncTypeFailed();

        verify(mFcaFailCallbackMock).onUploadSyncTypeFailed();
    }

    @Test
    public void REF_9011_UT_087_onDownloadSyncTypeFailTest() throws Exception {
        IFcaFailCallback callback = captureIFcaFailCallback();

        callback.onDownloadSyncTypeFail();

        verify(mFcaFailCallbackMock).onDownloadSyncTypeFail();
    }

    @Test
    public void REF_9011_UT_088_onUploadSyncTypeFailedTest() throws Exception {
        IFcaFailCallback callback = captureIFcaFailCallback();

        callback.onSetConnectedProfileDataFailed();

        verify(mFcaFailCallbackMock).onSetConnectedProfileDataFailed();
    }
}
