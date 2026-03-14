/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.appmanagerinstaller.installer;

import static com.fca.uconnect.appmanager.AppManager.ERROR_NO_APPS_LISTED;
import static com.fca.uconnect.appmanager.AppManager.EXTRA_CALLBACK;
import static com.fca.uconnect.appmanager.AppManager.EXTRA_CONTINUE_ON_FAIL;
import static com.fca.uconnect.appmanager.AppManager.EXTRA_REQUEST_CODE;
import static com.fca.uconnect.appmanager.AppManager.STATE_INSTALL_FAILED;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.mockito.internal.verification.VerificationModeFactory.times;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.content.ClipData;
import android.content.ClipData.Item;
import android.content.Intent;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Messenger;

import com.fca.uconnectservice.Utils;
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
        InstallApkFromClipDataAsyncTask.class,
        InstallerApi.class,
        Item.class,
        Messenger.class,
        MLog.class,
        Utils.class})
@SuppressStaticInitializationFor("com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog")
@RunWith(PowerMockRunner.class)
public final class InstallApkFromClipDataAsyncTaskTest {

    private static final int REQUEST_CODE = 42;

    private static final int REQUEST_CODE_DEFAULT = -1;

    private static final int REQUEST_CODE_DEFAULT_SECOND = 0;

    private static final int REQUEST_CODE_NEGATIVE = -42;

    private static final int APPS_COUNT = 3;

    private static final int APPS_COUNT_ZERO = 0;

    @Mock private ClipData mClipDataMock;

    @Mock private Item mItemMock;

    @Mock private Intent mIntentMock;

    @Mock private Uri mUriMock;

    @Mock private Messenger mMessengerMock;

    @Mock private InstallerApi mInstallerApiMock;

    @Mock private AnsweringMachine mAnsweringMachineMock;

    private InstallApkFromClipDataAsyncTask mTask;

    @Before
    public void before() throws Exception {
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(AsyncTask.class));

        mockStatic(MLog.class);
        mockStatic(Utils.class);

        // the following is a setup for a successfull installation of APPS_COUNT apps
        when(mIntentMock.getIntExtra(EXTRA_REQUEST_CODE, REQUEST_CODE_DEFAULT))
                .thenReturn(REQUEST_CODE);
        when(mIntentMock.getIntExtra(EXTRA_REQUEST_CODE, REQUEST_CODE_DEFAULT_SECOND))
                .thenReturn(REQUEST_CODE);
        when(mIntentMock.getClipData()).thenReturn(mClipDataMock);
        when(mIntentMock.getParcelableExtra(EXTRA_CALLBACK)).thenReturn(mMessengerMock);
        when(mIntentMock.getBooleanExtra(EXTRA_CONTINUE_ON_FAIL, false)).thenReturn(true);
        when(mClipDataMock.getItemCount()).thenReturn(APPS_COUNT);
        when(mClipDataMock.getItemAt(anyInt())).thenReturn(mItemMock);
        when(mItemMock.getUri()).thenReturn(mUriMock);
        when(mInstallerApiMock.installApp(mUriMock, mAnsweringMachineMock)).thenReturn(true);
        whenNew(InstallerApi.class).withNoArguments().thenReturn(mInstallerApiMock);
        whenNew(AnsweringMachine.class).withArguments(mMessengerMock, REQUEST_CODE, APPS_COUNT)
                .thenReturn(mAnsweringMachineMock);
        whenNew(AnsweringMachine.class).withArguments(mMessengerMock, REQUEST_CODE, APPS_COUNT_ZERO)
                .thenReturn(mAnsweringMachineMock);

        mTask = new InstallApkFromClipDataAsyncTask();
    }

    @Test
    public void REF_29741_UT_001_no_messenger_no_clipData() {
        when(mIntentMock.getClipData()).thenReturn(null);
        when(Utils.isClipDataEmpty(null)).thenReturn(true);
        when(mIntentMock.getParcelableExtra(EXTRA_CALLBACK)).thenReturn(null);

        mTask.doInBackground(mIntentMock);

        verifyNoInteractions(mInstallerApiMock, mAnsweringMachineMock);
    }

    @Test
    public void REF_29741_UT_002_no_messenger() {
        when(mIntentMock.getParcelableExtra(EXTRA_CALLBACK)).thenReturn(null);

        mTask.doInBackground(mIntentMock);

        verifyNoInteractions(mInstallerApiMock, mAnsweringMachineMock);
    }

    @Test
    public void REF_29741_UT_003_no_clipData() {
        when(mIntentMock.getClipData()).thenReturn(null);
        when(Utils.isClipDataEmpty(null)).thenReturn(true);

        mTask.doInBackground(mIntentMock);

        verifyNoAppsListed();
    }

    @Test
    public void REF_29741_UT_004_no_apps_listed() {
        when(Utils.isClipDataEmpty(mClipDataMock)).thenReturn(true);

        mTask.doInBackground(mIntentMock);

        verifyNoAppsListed();
    }

    @Test
    public void REF_29741_UT_005_failed_install_no_continue_on_fail() {
        when(mIntentMock.getBooleanExtra(EXTRA_CONTINUE_ON_FAIL, false)).thenReturn(false);
        when(mInstallerApiMock.installApp(mUriMock, mAnsweringMachineMock)).thenReturn(false);

        mTask.doInBackground(mIntentMock);

        verify(mInstallerApiMock, times(1)).installApp(mUriMock, mAnsweringMachineMock);
    }

    @Test
    public void REF_29741_UT_006_failed_install_with_continue_on_fail() {
        when(mInstallerApiMock.installApp(mUriMock, mAnsweringMachineMock)).thenReturn(false);

        mTask.doInBackground(mIntentMock);

        verify(mInstallerApiMock, times(APPS_COUNT)).installApp(mUriMock, mAnsweringMachineMock);
    }

    @Test
    public void REF_29741_UT_007_successfull() {
        mTask.doInBackground(mIntentMock);

        verify(mInstallerApiMock, times(APPS_COUNT)).installApp(mUriMock, mAnsweringMachineMock);
    }

    @Test
    public void REF_29741_UT_008_requestCode_is_less_than_zero() throws Exception {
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
        verify(mInstallerApiMock, times(APPS_COUNT)).installApp(mUriMock, mAnsweringMachineMock);
    }

    private void verifyNoAppsListed() {
        verifyNoInteractions(mInstallerApiMock);
        verify(mAnsweringMachineMock).addSession(-1, "EmptyClipData");
        verify(mAnsweringMachineMock)
                .onSessionComplete(0, STATE_INSTALL_FAILED, ERROR_NO_APPS_LISTED);
    }

}
