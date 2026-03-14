/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.appmanagerinstaller.installer;

import static com.fca.uconnect.appmanager.AppManager.ERROR_NO_APPS_LISTED;
import static com.fca.uconnect.appmanager.AppManager.EXTRA_CALLBACK;
import static com.fca.uconnect.appmanager.AppManager.EXTRA_REQUEST_CODE;
import static com.fca.uconnect.appmanager.AppManager.STATE_INSTALL_FAILED;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.content.Intent;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Messenger;

import com.fca.uconnectservice.appmanagerinstaller.AnsweringMachine;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@PrepareForTest({
        AnsweringMachine.class,
        InstallApkFromUriAsyncTask.class,
        InstallerApi.class,
        Messenger.class,
        MLog.class})
@SuppressStaticInitializationFor("com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog")
@RunWith(PowerMockRunner.class)
public final class InstallApkFromUriAsyncTaskTest {

    private static final int REQUEST_CODE = 42;

    private static final int REQUEST_CODE_NEGATIVE = -42;

    private static final int REQUEST_CODE_DEFAULT = -1;

    private static final int REQUEST_CODE_DEFAULT_SECOND = 0;

    private static final int APPS_COUNT_ONE = 1;

    private static final int APPS_COUNT_ZERO = 0;

    @Mock Intent mIntentMock;

    @Mock Uri mUriMock;

    @Mock Messenger mMessengerMock;

    @Mock AnsweringMachine mAnsweringMachineMock;

    @Mock InstallerApi mInstallerApiMock;

    private InstallApkFromUriAsyncTask mTask;

    @Before
    public void before() throws Exception {
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(AsyncTask.class));

        mockStatic(MLog.class);

        // the following is a setup for a successfull installation of one app
        when(mIntentMock.getIntExtra(EXTRA_REQUEST_CODE, REQUEST_CODE_DEFAULT))
                .thenReturn(REQUEST_CODE);
        when(mIntentMock.getIntExtra(EXTRA_REQUEST_CODE, REQUEST_CODE_DEFAULT_SECOND))
                .thenReturn(REQUEST_CODE);
        when(mIntentMock.getData()).thenReturn(mUriMock);
        when(mIntentMock.getParcelableExtra(EXTRA_CALLBACK)).thenReturn(mMessengerMock);
        whenNew(AnsweringMachine.class).withArguments(mMessengerMock, REQUEST_CODE, APPS_COUNT_ONE)
                .thenReturn(mAnsweringMachineMock);
        whenNew(AnsweringMachine.class).withArguments(mMessengerMock, REQUEST_CODE, APPS_COUNT_ZERO)
                .thenReturn(mAnsweringMachineMock);
        whenNew(InstallerApi.class).withNoArguments().thenReturn(mInstallerApiMock);

        mTask = new InstallApkFromUriAsyncTask();
    }

    @Test
    public void REF_29766_UT_001_no_messenger_no_uri() {
        when(mIntentMock.getData()).thenReturn(null);
        when(mIntentMock.getParcelableExtra(EXTRA_CALLBACK)).thenReturn(null);

        mTask.doInBackground(mIntentMock);

        verifyNoInteractions(mInstallerApiMock, mAnsweringMachineMock);
    }

    @Test
    public void REF_29766_UT_002_no_messenger() {
        when(mIntentMock.getParcelableExtra(EXTRA_CALLBACK)).thenReturn(null);

        mTask.doInBackground(mIntentMock);

        verifyNoInteractions(mInstallerApiMock, mAnsweringMachineMock);
    }

    @Test
    public void REF_29766_UT_003_no_uri() {
        when(mIntentMock.getData()).thenReturn(null);

        mTask.doInBackground(mIntentMock);

        verifyNoInteractions(mInstallerApiMock);
        verify(mAnsweringMachineMock).addSession(-1, "EmptyClipData");
        verify(mAnsweringMachineMock)
                .onSessionComplete(0, STATE_INSTALL_FAILED, ERROR_NO_APPS_LISTED);
    }

    @Test
    public void REF_29766_UT_004_valid_conditions() {
        mTask.doInBackground(mIntentMock);

        verify(mInstallerApiMock).installApp(mUriMock, mAnsweringMachineMock);
    }

    @Test
    public void REF_29766_UT_005_negative_request_code() throws Exception {
        when(mIntentMock.getIntExtra(EXTRA_REQUEST_CODE, REQUEST_CODE_DEFAULT))
                .thenReturn(REQUEST_CODE_NEGATIVE);
        when(mIntentMock.getIntExtra(EXTRA_REQUEST_CODE, REQUEST_CODE_DEFAULT_SECOND))
                .thenReturn(REQUEST_CODE_NEGATIVE);
        whenNew(AnsweringMachine.class).withAnyArguments().thenReturn(mAnsweringMachineMock);

        mTask.doInBackground(mIntentMock);

        /**
         * Expected behavior is to install an app and notify a client despite the
         * exact request code value (https://velocity.globallogic.com/jira/browse/REF-8181).
         */
        verify(mInstallerApiMock).installApp(mUriMock, mAnsweringMachineMock);
    }

}
