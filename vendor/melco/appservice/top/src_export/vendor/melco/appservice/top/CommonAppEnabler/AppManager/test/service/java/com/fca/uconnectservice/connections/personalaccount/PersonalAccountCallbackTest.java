/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.connections.personalaccount;

import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import android.net.Uri;
import android.os.Binder;
import android.os.RemoteException;

import com.fca.uconnectservice.applicationmanager.ApplicationManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.FCAProfile;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountCloudListener;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.ArrayList;

@PrepareForTest({
        MLog.class,
        ApplicationManager.class,
        FCAProfile.class,
        IPersonalAccountCloudListener.class,
        IPersonalAccountCloudListener.Default.class,
        IPersonalAccountCloudListener.Stub.class,
        PersonalAccountCallback.class,
        Binder.class,
        Uri.class})
@SuppressStaticInitializationFor("com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog")
@RunWith(PowerMockRunner.class)
public class PersonalAccountCallbackTest {

    private static final String VALUE_PROFILE_ID_VALET_MODE = "FCAValetModeProfile";

    private static final String VALET_MODE_ID = "6";

    private static final int SOME_INTEGER = 42;

    private IPersonalAccountCloudListener mCallback;

    @Mock private ApplicationManager mAppManagerMock;

    @Mock private Uri mUriMock;

    @Before
    public void createInstance() {
        mockStatic(ApplicationManager.class);
        mockStatic(MLog.class);

        when(ApplicationManager.getInstance()).thenReturn(mAppManagerMock);

        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(Binder.class));

        mCallback = PersonalAccountCallback.getCallback();
    }

    @Test
    public void REF_30793_UT_001_getCallback() {
        assertNotNull(PersonalAccountCallback.getCallback());
    }

    @Test
    public void REF_30793_UT_002_determineCurrentValetMode_VALUE_PROFILE_ID_VALET_MODE() {
        PersonalAccountCallback.determineCurrentValetMode(VALUE_PROFILE_ID_VALET_MODE);

        verifyValetOn();
    }

    @Test
    public void REF_30793_UT_003_determineCurrentValetMode_VALET_MODE_ID() {
        PersonalAccountCallback.determineCurrentValetMode(VALET_MODE_ID);

        verifyValetOn();
    }

    @Test
    public void REF_30793_UT_004_determineCurrentValetMode_empty_string() {
        PersonalAccountCallback.determineCurrentValetMode("");

        verifyValetOff();
    }

    @Test
    public void REF_30793_UT_005_determineCurrentValetMode_null() {
        PersonalAccountCallback.determineCurrentValetMode(null);

        verifyValetOff();
    }

    @Test
    public void REF_30793_UT_006_determineCurrentValetMode_not_relevent_string() {
        PersonalAccountCallback.determineCurrentValetMode("not_relevent_string");

        verifyValetOff();
    }

    @Test
    public void REF_30793_UT_007_notifyProfileChange_VALUE_PROFILE_ID_VALET_MODE()
            throws RemoteException {
        mCallback.notifyProfileChange(VALUE_PROFILE_ID_VALET_MODE, null, null);

        verifyValetOn();
    }

    @Test
    public void REF_30793_UT_008_notifyProfileChange_VALET_MODE_ID() throws RemoteException {
        mCallback.notifyProfileChange(VALET_MODE_ID, null, null);

        verifyValetOn();
    }

    @Test
    public void REF_30793_UT_009_notifyProfileChange_empty_string() throws RemoteException {
        mCallback.notifyProfileChange("", null, null);

        verifyValetOff();
    }

    @Test
    public void REF_30793_UT_010_notifyProfileChange_null() throws RemoteException {
        mCallback.notifyProfileChange(null, null, null);

        verifyValetOff();
    }

    @Test
    public void REF_30793_UT_011_notifyProfileChange_not_relevent_string() throws RemoteException {
        mCallback.notifyProfileChange("not_relevent_string", null, null);

        verifyValetOff();
    }

    @Test
    public void REF_30793_UT_012_notifyProfileChange_other_args_have_no_effect_valet_off()
            throws RemoteException {
        mCallback.notifyProfileChange(null, "", null);
        mCallback.notifyProfileChange(null, null, mUriMock);
        mCallback.notifyProfileChange(null, "", mUriMock);
        mCallback.notifyProfileChange(null, null, null);

        verifyValetOff(4);
    }

    @Test
    public void REF_30793_UT_013_notifyProfileChange_other_args_have_no_effect_valet_on()
            throws RemoteException {
        mCallback.notifyProfileChange(VALET_MODE_ID, "", null);
        mCallback.notifyProfileChange(VALET_MODE_ID, null, mUriMock);
        mCallback.notifyProfileChange(VALET_MODE_ID, "", mUriMock);
        mCallback.notifyProfileChange(VALET_MODE_ID, null, null);

        verifyValetOn(4);
    }

    @Test
    public void REF_30793_UT_014_constructor() {
        assertNotNull(new PersonalAccountCallback());
    }

    /** This test case is designed primarily for coverage purpose. */
    @Test
    public void REF_30793_UT_015_personalAccountCallback_empty_methods() throws RemoteException {
        mCallback.notifySettingsChange();
        mCallback.notifyErrorStatus(SOME_INTEGER);
        mCallback.notifyProfileList(new ArrayList<FCAProfile>());
        mCallback.onUploadSyncTypeChange(SOME_INTEGER);
        mCallback.onDownloadSyncTypeChange(SOME_INTEGER);
        mCallback.notifyProfilePropertyChangeNotificationCount(SOME_INTEGER);
        mCallback.notifyProfilePropertyChangeToCloud(SOME_INTEGER, SOME_INTEGER);
    }

    private void verifyValetOn(int wantedNuberOfInvocations) {
        verify(mAppManagerMock, never()).setValetMode(false);
        verify(mAppManagerMock, times(wantedNuberOfInvocations)).setValetMode(true);
    }

    private void verifyValetOn() {
        verifyValetOn(1);
    }

    private void verifyValetOff(int wantedNuberOfInvocations) {
        verify(mAppManagerMock, never()).setValetMode(true);
        verify(mAppManagerMock, times(wantedNuberOfInvocations)).setValetMode(false);
    }

    private void verifyValetOff() {
        verifyValetOff(1);
    }

}
