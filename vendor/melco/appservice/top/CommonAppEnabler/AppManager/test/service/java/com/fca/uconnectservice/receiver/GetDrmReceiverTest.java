/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.receiver;

import static com.fca.uconnect.appmanager.AppManager.ACTION_GET_DRM;
import static com.fca.uconnect.appmanager.AppManager.EXTRA_CALLBACK;
import static com.fca.uconnect.appmanager.AppManager.EXTRA_PACKAGE_NAME;
import static com.fca.uconnect.appmanager.AppManager.EXTRA_REQUEST_CODE;
import static com.fca.uconnect.appmanager.AppManager.Permission.GET_DRM;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.verifyNew;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.AsyncTask;
import android.os.Messenger;

import com.fca.uconnect.appmanager.AppManager;
import com.fca.uconnectservice.appmanagerdrm.GetDrmAsyncTask;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@PrepareForTest({
        GetDrmAsyncTask.class,
        GetDrmReceiver.class,
        Messenger.class})
@RunWith(PowerMockRunner.class)
public class GetDrmReceiverTest {

    private static final int REQUEST_CODE = 42;

    private static final int REQUEST_CODE_ZERO = 0;

    private static final int REQUEST_CODE_NEGATIVE = -123;

    private static final int REQUEST_CODE_DEFAULT = -1;

    private static final String PACKAGE_NAME = "packageName";

    private static final String OTHER_PACKAGE_NAME = "otherPackageName";

    @Mock private Context mContextMock;

    @Mock private IntentFilter mIntentFilterMock;

    @Mock private Intent mIntentMock;

    @Mock private Messenger mMessengerMock;

    @Mock private GetDrmAsyncTask mGetDrmAsyncTaskMock;

    private GetDrmReceiver mReceiver;

    @Before
    public void before() throws Exception {
        whenNew(IntentFilter.class).withArguments(ACTION_GET_DRM).thenReturn(mIntentFilterMock);
        whenNew(GetDrmAsyncTask.class).withAnyArguments().thenReturn(mGetDrmAsyncTaskMock);

        when(mIntentMock.getIntExtra(EXTRA_REQUEST_CODE, REQUEST_CODE_DEFAULT))
                .thenReturn(REQUEST_CODE);
        when(mIntentMock.getParcelableExtra(EXTRA_CALLBACK)).thenReturn(mMessengerMock);
        when(mIntentMock.getStringExtra(EXTRA_PACKAGE_NAME)).thenReturn(PACKAGE_NAME);

        mReceiver = new GetDrmReceiver();
    }

    @Test
    public void REF_30214_UT_001_initDebugReceivers() {
        mReceiver.initDebugReceivers(mContextMock);

        verify(mContextMock).registerReceiver(mReceiver, mIntentFilterMock);
    }

    @Test
    public void REF_30214_UT_002_initReceivers() {
        mReceiver.initReceivers(mContextMock);

        verify(mContextMock).registerReceiver(mReceiver, mIntentFilterMock, GET_DRM, null);
    }

    @Test
    public void REF_30214_UT_003_termReceivers() {
        mReceiver.termReceivers(mContextMock);

        verify(mContextMock).unregisterReceiver(mReceiver);
    }

    @Test
    public void REF_30214_UT_004_onReceive_nulled_intent() throws Exception {
        // NOTE: This case is not valid for real application, and exists only for coverage.
        mReceiver.onReceive(mContextMock, null);

        verifyNew(GetDrmAsyncTask.class, never()).withArguments(any(), any(), any());
    }

    @Test
    public void REF_30214_UT_005_onReceive_negative_requestCode() throws Exception {
        when(mIntentMock.getIntExtra(EXTRA_REQUEST_CODE, REQUEST_CODE_DEFAULT))
                .thenReturn(REQUEST_CODE_NEGATIVE);

        mReceiver.onReceive(mContextMock, mIntentMock);

        verifyTaskLaunch(REQUEST_CODE_NEGATIVE, mMessengerMock, PACKAGE_NAME);
    }

    @Test
    public void REF_30214_UT_006_onReceive_zero_requestCode() throws Exception {
        when(mIntentMock.getIntExtra(EXTRA_REQUEST_CODE, REQUEST_CODE_DEFAULT))
                .thenReturn(REQUEST_CODE_ZERO);

        mReceiver.onReceive(mContextMock, mIntentMock);

        verifyTaskLaunch(REQUEST_CODE_ZERO, mMessengerMock, PACKAGE_NAME);
    }

    @Test
    public void REF_30214_UT_007_onReceive_nulled_callback() throws Exception {
        when(mIntentMock.getParcelableExtra(EXTRA_CALLBACK)).thenReturn(null);

        mReceiver.onReceive(mContextMock, mIntentMock);

        verifyTaskLaunch(REQUEST_CODE, null, PACKAGE_NAME);
    }

    @Test
    public void REF_30214_UT_008_onReceive_nulled_appManager_extra_package_name() throws Exception {
        when(mIntentMock.getStringExtra(AppManager.EXTRA_PACKAGE_NAME)).thenReturn(null);
        when(mIntentMock.getStringExtra(Intent.EXTRA_PACKAGE_NAME)).thenReturn(OTHER_PACKAGE_NAME);

        mReceiver.onReceive(mContextMock, mIntentMock);

        verifyTaskLaunch(REQUEST_CODE, mMessengerMock, OTHER_PACKAGE_NAME);
    }

    @Test
    public void REF_30214_UT_009_onReceive_nulled_intent_extra_package_name() throws Exception {
        when(mIntentMock.getStringExtra(AppManager.EXTRA_PACKAGE_NAME)).thenReturn(PACKAGE_NAME);
        when(mIntentMock.getStringExtra(Intent.EXTRA_PACKAGE_NAME)).thenReturn(null);

        mReceiver.onReceive(mContextMock, mIntentMock);

        verifyTaskLaunch(REQUEST_CODE, mMessengerMock, PACKAGE_NAME);
    }


    @Test
    public void REF_30214_UT_010_onReceive_both_package_names_nulled() throws Exception {
        when(mIntentMock.getStringExtra(AppManager.EXTRA_PACKAGE_NAME)).thenReturn(null);
        when(mIntentMock.getStringExtra(Intent.EXTRA_PACKAGE_NAME)).thenReturn(null);

        mReceiver.onReceive(mContextMock, mIntentMock);

        verifyTaskLaunch(REQUEST_CODE, mMessengerMock, null);
    }

    @Test
    public void REF_30214_UT_011_onReceive_package_names_same() throws Exception {
        when(mIntentMock.getStringExtra(AppManager.EXTRA_PACKAGE_NAME)).thenReturn(PACKAGE_NAME);
        when(mIntentMock.getStringExtra(Intent.EXTRA_PACKAGE_NAME)).thenReturn(PACKAGE_NAME);

        mReceiver.onReceive(mContextMock, mIntentMock);

        verifyTaskLaunch(REQUEST_CODE, mMessengerMock, PACKAGE_NAME);
    }

    @Test
    public void REF_30214_UT_012_onReceive_package_names_differ() throws Exception {
        when(mIntentMock.getStringExtra(AppManager.EXTRA_PACKAGE_NAME))
                .thenReturn(OTHER_PACKAGE_NAME);
        when(mIntentMock.getStringExtra(Intent.EXTRA_PACKAGE_NAME)).thenReturn(PACKAGE_NAME);

        mReceiver.onReceive(mContextMock, mIntentMock);

        verifyTaskLaunch(REQUEST_CODE, mMessengerMock, OTHER_PACKAGE_NAME);
    }

    @Test
    public void REF_30214_UT_013_onReceive() throws Exception {
        mReceiver.onReceive(mContextMock, mIntentMock);

        verifyTaskLaunch(REQUEST_CODE, mMessengerMock, PACKAGE_NAME);
    }

    private void verifyTaskLaunch(int requestCode, Messenger callback, String packageName)
            throws Exception {
        verifyNew(GetDrmAsyncTask.class).withArguments(requestCode, callback, packageName);
        verify(mGetDrmAsyncTaskMock).executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);
    }

}
