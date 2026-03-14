/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice;

import static com.fca.uconnectservice.AppManagerConstants.ACTION_CHECK_SAM;
import static com.fca.uconnectservice.AppManagerConstants.ACTION_SEND_SAM;
import static com.fca.uconnectservice.AppManagerConstants.EXTRA_SAM;
import static com.fca.uconnectservice.AppManagerConstants.PERMISSION_SAM_STATUS;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;

import com.fca.uconnect.appmanager.AppManager;
import com.mitsubishielectric.ahu.efw.lib.dauth.SecurityNotificationReceiver;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.util.ArrayList;

@PrepareForTest({
        AppManagerSAM.class,
        AppManagerService.class,
        Intent.class,
        MLog.class,
        SecurityNotificationReceiver.class})
@SuppressStaticInitializationFor({
        "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
        "com.mitsubishielectric.ahu.efw.lib.dauth.SecurityNotificationReceiver"})
@RunWith(PowerMockRunner.class)
public class AppManagerSAMTest {

    /** A copy of AppManagerSAM#CLIENTS_LIST */
    private static final ArrayList<String> CLIENTS_LIST = new ArrayList<String>() {{
            add("com.mitsubishielectric.ahu.appservice.fcacarservice");
            add("com.mitsubishielectric.ahu.appservice.fcatbmcontrolservice");
            add("com.mitsubishielectric.ahu.appservice.fcacarserviceconnected");
            add("com.android.systemui");
    }};

    @Mock private SecurityNotificationReceiver mSnReceiverMock;

    @Mock private AppManagerService mAppManagerServiceMock;

    @Mock private Context mContextMock;

    @Mock private IntentFilter mIntentFilterMock;

    @Mock private Intent mIntentMock;

    private AutoCloseable mOpenedMocks;

    private AppManagerSAM mAppManagerSam;

    private AppManagerSAM.SecurityNotificationCallback mSncallback;

    private BroadcastReceiver mCheckSamReceiver;

    @Before
    public void createInstance() throws Exception {
        mOpenedMocks = MockitoAnnotations.openMocks(this);

        mockStatic(AppManagerService.class);
        mockStatic(MLog.class);

        when(AppManagerService.getContext()).thenReturn(mContextMock);
        when(mContextMock.registerReceiver(
                any(), eq(mIntentFilterMock), eq(PERMISSION_SAM_STATUS), eq(null)))
                        .then(inv -> {
                                mCheckSamReceiver = inv.getArgument(0, BroadcastReceiver.class);
                                return mock(Intent.class);
        });

        whenNew(Intent.class).withArguments(ACTION_SEND_SAM).thenReturn(mIntentMock);
        whenNew(IntentFilter.class).withArguments(ACTION_CHECK_SAM)
                .thenReturn(mIntentFilterMock);
        whenNew(SecurityNotificationReceiver.class).withAnyArguments().then(inv -> {
                mSncallback = inv.getArgument(0, AppManagerSAM.SecurityNotificationCallback.class);
                return mSnReceiverMock;
        });

        mAppManagerSam = AppManagerSAM.getInstance();

        mAppManagerSam.init(mAppManagerServiceMock);
    }

    @After
    public void cleanUp() throws Exception {
        resetInstance();
        mOpenedMocks.close();
    }

    @Test
    public void REF_30787_UT_001_getInstance_not_created() {
        assertNotNull(AppManagerSAM.getInstance());
    }

    @Test
    public void REF_30787_UT_002_already_created() {
        AppManagerSAM.getInstance();

        assertNotNull(AppManagerSAM.getInstance());
    }

    @Test
    public void REF_30787_UT_003_init() {
        // init is called in the method annotated with Before

        assertNotNull(mSncallback);
        verify(mSnReceiverMock).start();
        assertNotNull(mCheckSamReceiver);
    }

    @Test
    public void REF_30787_UT_004_security_notification_seqId_is_less_than_prev_one() {
        mSncallback.onNotify(false, Long.MIN_VALUE);

        verifyNoReactionOnSecurityNotification();
    }

    @Test
    public void REF_30787_UT_005_security_notification_false_seqId_is_more_than_prev_one() {
        mSncallback.onNotify(false, Long.MAX_VALUE);

        verifySecurityNotificationFalse(1);
    }

    @Test
    public void REF_30787_UT_006_notification_false_seqId_is_eq_to_prev_one() {
        mSncallback.onNotify(false, Long.MAX_VALUE);
        mSncallback.onNotify(false, Long.MAX_VALUE);

        verifySecurityNotificationFalse(2);
    }

    @Test
    public void REF_30787_UT_007_security_notification_true_seqId_is_more_than_prev_one() {
        mSncallback.onNotify(true, Long.MAX_VALUE);

        verifySecurityNotificationTrue(1);
    }

    @Test
    public void REF_30787_UT_008_notification_true_seqId_is_eq_to_prev_one() {
        mSncallback.onNotify(true, Long.MAX_VALUE);
        mSncallback.onNotify(true, Long.MAX_VALUE);

        verifySecurityNotificationTrue(2);
    }

    @Test
    public void REF_30787_UT_009_getSamState_false_by_default() {
        assertFalse(mAppManagerSam.getSamState());
    }

    @Test
    public void REF_30787_UT_010_getSamState_false() {
        mSncallback.onNotify(false, Long.MAX_VALUE);

        assertFalse(mAppManagerSam.getSamState());
    }

    @Test
    public void REF_30787_UT_011_getSamState_true() {
        mSncallback.onNotify(true, Long.MAX_VALUE);

        assertTrue(mAppManagerSam.getSamState());
    }

    @Test
    public void REF_30787_UT_012_onReceive_check_sam_serviceName_null() {
        when(mIntentMock.getStringExtra(AppManager.EXTRA_PACKAGE_NAME)).thenReturn(null);

        mCheckSamReceiver.onReceive(mContextMock, mIntentMock);

        verifyNoSamStatusBroadcast();
    }

    @Test
    public void REF_30787_UT_013_onReceive_check_sam_serviceName_is_not_allowed() {
        String notAllowedName = "a.name.of.not.allowed.service";
        when(mIntentMock.getStringExtra(AppManager.EXTRA_PACKAGE_NAME)).thenReturn(notAllowedName);

        mCheckSamReceiver.onReceive(mContextMock, mIntentMock);

        verifyNoSamStatusBroadcast();
    }

    @Test
    public void REF_30787_UT_014_onReceive_check_sam_serviceName_is_allowed() {
        String allowedName = CLIENTS_LIST.get(0);
        when(mIntentMock.getStringExtra(AppManager.EXTRA_PACKAGE_NAME)).thenReturn(allowedName);

        mCheckSamReceiver.onReceive(mContextMock, mIntentMock);

        verify(mIntentMock).setPackage(allowedName);
        verify(mIntentMock).putExtra(EXTRA_SAM, false);
        verify(mContextMock).sendBroadcast(mIntentMock, PERMISSION_SAM_STATUS);
    }

    @Test
    public void REF_30787_UT_015_sendSamStatus() {
        mAppManagerSam.sendSamStatus();

        verifySamStatusSentToAllAllowedClients(false, 1);
    }

    private void verifyNoReactionOnSecurityNotification() {
        verify(mAppManagerServiceMock, never()).resetMode();
        verify(mAppManagerServiceMock, never()).setDebugMode();
        verify(mAppManagerServiceMock, never()).setSecureMode();
        verifyNoSamStatusBroadcast();
    }

    private void verifySecurityNotificationFalse(int invocationCount) {
        verify(mAppManagerServiceMock, times(invocationCount)).resetMode();
        verify(mAppManagerServiceMock, never()).setDebugMode();
        verify(mAppManagerServiceMock, times(invocationCount)).setSecureMode();
        verifySamStatusSentToAllAllowedClients(false, invocationCount);
    }

    private void verifySecurityNotificationTrue(int invocationCount) {
        verify(mAppManagerServiceMock, times(invocationCount)).resetMode();
        verify(mAppManagerServiceMock, times(invocationCount)).setDebugMode();
        verify(mAppManagerServiceMock, never()).setSecureMode();
        verifySamStatusSentToAllAllowedClients(true, invocationCount);
    }

    private void verifySamStatusSentToAllAllowedClients(boolean samStatus, int invocationCount) {
        for (String pkg : CLIENTS_LIST) {
            verify(mIntentMock, times(invocationCount)).setPackage(pkg);
        }
        verify(mIntentMock, times(invocationCount * CLIENTS_LIST.size()))
                .putExtra(EXTRA_SAM, samStatus);
        verify(mContextMock, times(invocationCount * CLIENTS_LIST.size()))
                .sendBroadcast(mIntentMock, PERMISSION_SAM_STATUS);
    }

    private void verifyNoSamStatusBroadcast() {
        verify(mContextMock, never()).sendBroadcast(any(), anyString());
    }

    private void resetInstance() {
        AppManagerSAM instance = AppManagerSAM.getInstance();
        Whitebox.setInternalState(instance, "mSamEnabled", false, AppManagerSAM.class);
        Whitebox.setInternalState(instance, "mLatestSeqId", -1, AppManagerSAM.class);
        Whitebox.setInternalState(instance, "mContext", null, AppManagerSAM.class);
        Whitebox.setInternalState(instance, "mService", null, AppManagerSAM.class);
    }

}
