/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.receiver;

import static com.fca.uconnect.appmanager.AppManager.ACTION_PROCESS_NEW_DRM;
import static com.fca.uconnect.appmanager.AppManager.EXTRA_CALLBACK;
import static com.fca.uconnect.appmanager.AppManager.EXTRA_REQUEST_CODE;
import static com.fca.uconnect.appmanager.AppManager.Permission.PROCESS_NEW_DRM;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.verifyNew;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Messenger;

import com.fca.uconnectservice.appmanagerdrm.NewDrmAsyncTask;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@PrepareForTest({
        NewDrmAsyncTask.class,
        NewDrmReceiver.class,
        Messenger.class,
        IntentFilter.class})
@RunWith(PowerMockRunner.class)
public class NewDrmReceiverTest {

    private static final int REQUEST_CODE = 42;

    private static final int REQUEST_CODE_ZERO = 0;

    private static final int REQUEST_CODE_NEGATIVE = -123;

    private static final int REQUEST_CODE_DEFAULT = -1;

    private static final String MIME_TYPE = "*/*";

    @Mock private Uri mUriMock;

    @Mock private Context mContextMock;

    @Mock private IntentFilter mIntentFilterMock;

    @Mock private Intent mIntentMock;

    @Mock private Messenger mMessengerMock;

    @Mock private NewDrmAsyncTask mNewDrmAsyncTaskMock;

    private NewDrmReceiver mReceiver;

    @Before
    public void before() throws Exception {
        mockStatic(IntentFilter.class);

        whenNew(NewDrmAsyncTask.class).withAnyArguments().thenReturn(mNewDrmAsyncTaskMock);

        when(IntentFilter.create(ACTION_PROCESS_NEW_DRM, MIME_TYPE)).thenReturn(mIntentFilterMock);
        when(mIntentMock.getIntExtra(EXTRA_REQUEST_CODE, REQUEST_CODE_DEFAULT))
                .thenReturn(REQUEST_CODE);
        when(mIntentMock.getParcelableExtra(EXTRA_CALLBACK)).thenReturn(mMessengerMock);
        when(mIntentMock.getData()).thenReturn(mUriMock);

        mReceiver = new NewDrmReceiver();
    }

    @Test
    public void REF_31215_UT_001_initDebugReceivers() {
        mReceiver.initDebugReceivers(mContextMock);

        verify(mContextMock).registerReceiver(mReceiver, mIntentFilterMock);
    }

    @Test
    public void REF_31215_UT_002_initReceivers() {
        mReceiver.initReceivers(mContextMock);

        verify(mContextMock).registerReceiver(mReceiver, mIntentFilterMock, PROCESS_NEW_DRM, null);
    }

    @Test
    public void REF_31215_UT_003_termReceivers() {
        mReceiver.termReceivers(mContextMock);

        verify(mContextMock).unregisterReceiver(mReceiver);
    }

    @Test
    public void REF_31215_UT_004_onReceive_nulled_intent() throws Exception {
        // NOTE: This case is not valid for real application, and exists only for coverage.
        mReceiver.onReceive(mContextMock, null);

        verifyNew(NewDrmAsyncTask.class, never()).withArguments(any(), any(), any());
    }

    @Test
    public void REF_31215_UT_005_onReceive_negative_requestCode() throws Exception {
        when(mIntentMock.getIntExtra(EXTRA_REQUEST_CODE, REQUEST_CODE_DEFAULT))
                .thenReturn(REQUEST_CODE_NEGATIVE);

        mReceiver.onReceive(mContextMock, mIntentMock);

        verifyTaskLaunch(REQUEST_CODE_NEGATIVE, mMessengerMock, mUriMock);
    }

    @Test
    public void REF_31215_UT_006_onReceive_zero_requestCode() throws Exception {
        when(mIntentMock.getIntExtra(EXTRA_REQUEST_CODE, REQUEST_CODE_DEFAULT))
                .thenReturn(REQUEST_CODE_ZERO);

        mReceiver.onReceive(mContextMock, mIntentMock);

        verifyTaskLaunch(REQUEST_CODE_ZERO, mMessengerMock, mUriMock);
    }

    @Test
    public void REF_31215_UT_007_onReceive_nulled_callback() throws Exception {
        when(mIntentMock.getParcelableExtra(EXTRA_CALLBACK)).thenReturn(null);

        mReceiver.onReceive(mContextMock, mIntentMock);

        verifyTaskLaunch(REQUEST_CODE, null, mUriMock);
    }

    @Test
    public void REF_31215_UT_008_onReceive_nulled_uri() throws Exception {
        when(mIntentMock.getData()).thenReturn(null);

        mReceiver.onReceive(mContextMock, mIntentMock);

        verifyTaskLaunch(REQUEST_CODE, mMessengerMock, null);
    }

    @Test
    public void REF_31215_UT_009_onReceive() throws Exception {
        mReceiver.onReceive(mContextMock, mIntentMock);

        verifyTaskLaunch(REQUEST_CODE, mMessengerMock, mUriMock);
    }

    private void verifyTaskLaunch(int requestCode, Messenger callback, Uri uri) throws Exception {
        verifyNew(NewDrmAsyncTask.class).withArguments(requestCode, callback, uri);
        verify(mNewDrmAsyncTaskMock).executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);
    }

}
