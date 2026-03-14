/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.appmanagerinstaller.uninstaller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.verifyNew;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.content.ClipData;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Messenger;

import com.fca.uconnect.appmanager.AppManager;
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
        MLog.class,
        Messenger.class,
        Utils.class,
        Uninstaller.class,
        UninstallerAsyncTask.class})
@SuppressStaticInitializationFor("com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog")
@RunWith(PowerMockRunner.class)
public class UninstallerAsyncTaskTest {

    private static final String CLIP_DATA_PACKAGE = "clip.data.package";

    private static final String EXTRAS_PACKAGE = "extras.package";

    private static final String EXTRAS_PACKAGE_OTHER = "extras.package.other";

    private static final int CLIP_DATA_APPS_COUNT = 5;

    private static final int NOT_CLIP_DATA_APPS_COUNT = 1;

    private static final int ZERO_APPS_COUNT = 0;

    private static final int GET_INT_EXTRA_DEFAULT = -1;

    private static final int NO_APPS_LISTED_SESSION_ID = -1;

    private static final int NO_APPS_LISTED_SESSION_COMPLETE_ID = 0;

    private static final String NO_APPS_LISTED_PACKAGE = "EmptyClipData";

    private static final int REQUEST_CODE = 123;

    private static final int REQUEST_CODE_ZERO = 0;

    private static final int REQUEST_CODE_NEGATIVE = -321;

    @Mock private Intent mIntentMock;

    @Mock private ClipData mClipDataMock;

    @Mock private ClipData.Item mClipItemMock;

    @Mock private Messenger mMessengerMock;

    @Mock private Uninstaller mUninstallerMock;

    @Mock private AnsweringMachine mAnsweringMachineMock;

    private UninstallerAsyncTask mUninstallerAsyncTask;

    @Before
    public void createInstance() throws Exception {
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(AsyncTask.class));
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(AnsweringMachine.class));

        mockStatic(MLog.class);
        mockStatic(Utils.class);

        whenNew(Uninstaller.class).withAnyArguments().thenReturn(mUninstallerMock);
        whenNew(AnsweringMachine.class).withAnyArguments().thenReturn(mAnsweringMachineMock);

        mUninstallerAsyncTask = new UninstallerAsyncTask();
    }

    @Test
    public void REF_30206_UT_001_clipData_valid() throws Exception {
        setRequestCode(REQUEST_CODE);
        setupClipData();
        setupCallback();
        setupUninstallResult();

        mUninstallerAsyncTask.doInBackground(mIntentMock);

        verifyUninstallForClipData(REQUEST_CODE, CLIP_DATA_APPS_COUNT);
    }

    @Test
    public void REF_30206_UT_002_clipData_valid_zero_requestCode() {
        setRequestCode(REQUEST_CODE_ZERO);
        setupClipData();
        setupCallback();
        setupUninstallResult();

        mUninstallerAsyncTask.doInBackground(mIntentMock);

        verifyUninstallForClipData(REQUEST_CODE_ZERO, CLIP_DATA_APPS_COUNT);
    }

    @Test
    public void REF_30206_UT_003_clipData_valid_zero_requestCode() {
        setRequestCode(REQUEST_CODE_NEGATIVE);
        setupClipData();
        setupCallback();
        setupUninstallResult();

        mUninstallerAsyncTask.doInBackground(mIntentMock);

        verifyUninstallForClipData(REQUEST_CODE_NEGATIVE, CLIP_DATA_APPS_COUNT);
    }

    @Test
    public void REF_30206_UT_004_clipData_no_callback() throws Exception {
        setRequestCode(REQUEST_CODE);
        setupClipData();

        mUninstallerAsyncTask.doInBackground(mIntentMock);

        verifyNothingDone();
    }

    @Test
    public void REF_30206_UT_005_continueOnFail_true() {
        setRequestCode(REQUEST_CODE);
        setupClipData();
        setupCallback();
        setupContinueOnFail();

        mUninstallerAsyncTask.doInBackground(mIntentMock);

        verifyUninstallForClipData(REQUEST_CODE, CLIP_DATA_APPS_COUNT);
    }

    @Test
    public void REF_30206_UT_006_continueOnFail_false() throws Exception {
        setRequestCode(REQUEST_CODE);
        setupClipData();
        setupCallback();

        mUninstallerAsyncTask.doInBackground(mIntentMock);

        verifyOneFailedUninstall();
    }

    @Test
    public void REF_30206_UT_007_nulled_clipData_nulled_packageFromExtras() throws Exception {
        setRequestCode(REQUEST_CODE);
        setupCallback();
        setupNulledClipData();

        mUninstallerAsyncTask.doInBackground(mIntentMock);

        verifyNoAppsListed();
    }

    @Test
    public void REF_30206_UT_008_nulled_empty_clipData_nulled_packageFromExtras() throws Exception {
        setRequestCode(REQUEST_CODE);
        setupCallback();
        setupEmptyClipData();

        mUninstallerAsyncTask.doInBackground(mIntentMock);

        verifyNoAppsListed();
    }

    @Test
    public void REF_30206_UT_009_no_args_for_uninstall_at_all() throws Exception {
        setupEmptyClipData();

        mUninstallerAsyncTask.doInBackground(mIntentMock);

        verifyNothingDone();
    }

    @Test
    public void REF_30206_UT_010_packageFromExtras_appManager_constant() {
        setRequestCode(REQUEST_CODE);
        setupEmptyClipData();
        setupPackageFromExtrasForAppManagerConstant();
        setupCallback();

        mUninstallerAsyncTask.doInBackground(mIntentMock);

        verifyUninstallForPackageFromExtras(REQUEST_CODE, EXTRAS_PACKAGE);
    }

    @Test
    public void REF_30206_UT_011_packageFromExtras_intent_constant() {
        setRequestCode(REQUEST_CODE);
        setupEmptyClipData();
        setupPackageFromExtrasForIntentConstant();
        setupCallback();

        mUninstallerAsyncTask.doInBackground(mIntentMock);

        verifyUninstallForPackageFromExtras(REQUEST_CODE, EXTRAS_PACKAGE_OTHER);
    }

    @Test
    public void REF_30206_UT_012_packageFromExtras_both_constants() {
        setRequestCode(REQUEST_CODE);
        setupEmptyClipData();
        setupPackageFromExtrasForAppManagerConstant();
        setupPackageFromExtrasForIntentConstant();
        setupCallback();

        mUninstallerAsyncTask.doInBackground(mIntentMock);

        verifyUninstallForPackageFromExtras(REQUEST_CODE, EXTRAS_PACKAGE);
    }

    @Test
    public void REF_30206_UT_013_packageFromExtras_no_callback() throws Exception {
        setRequestCode(REQUEST_CODE);
        setupNulledClipData();
        setupPackageFromExtrasForAppManagerConstant();
        setupPackageFromExtrasForIntentConstant();

        mUninstallerAsyncTask.doInBackground(mIntentMock);

        verifyNothingDone();
    }

    @Test
    public void REF_30206_UT_014_only_callback_is_given() throws Exception {
        setRequestCode(REQUEST_CODE);
        setupCallback();
        setupNulledClipData();

        mUninstallerAsyncTask.doInBackground(mIntentMock);

        verifyNoAppsListed();
    }

    private void setupClipData() {
        when(mIntentMock.getClipData()).thenReturn(mClipDataMock);
        when(mClipDataMock.getItemCount()).thenReturn(CLIP_DATA_APPS_COUNT);
        for (int i = 0; i < CLIP_DATA_APPS_COUNT; ++i) {
            when(mClipDataMock.getItemAt(i)).thenReturn(mClipItemMock);
        }
        when(mClipItemMock.getText()).thenReturn(CLIP_DATA_PACKAGE);
    }

    private void setupEmptyClipData() {
        when(mIntentMock.getClipData()).thenReturn(mClipDataMock);
        when(Utils.isClipDataEmpty(mClipDataMock)).thenReturn(true);
    }

    private void setupNulledClipData() {
        when(Utils.isClipDataEmpty(null)).thenReturn(true);
    }

    private void setRequestCode(int value) {
        when(mIntentMock.getIntExtra(AppManager.EXTRA_REQUEST_CODE, GET_INT_EXTRA_DEFAULT))
                .thenReturn(value);
    }

    private void setupCallback() {
        when(mIntentMock.getParcelableExtra(AppManager.EXTRA_CALLBACK)).thenReturn(mMessengerMock);
    }

    private void setupUninstallResult() {
        when(mUninstallerMock.uninstallApp(CLIP_DATA_PACKAGE, mAnsweringMachineMock))
                .thenReturn(true);
    }

    private void setupContinueOnFail() {
        when(mIntentMock.getBooleanExtra(AppManager.EXTRA_CONTINUE_ON_FAIL, false))
                .thenReturn(true);
    }

    private void setupPackageFromExtrasForAppManagerConstant() {
        when(mIntentMock.getStringExtra(AppManager.EXTRA_PACKAGE_NAME))
                .thenReturn(EXTRAS_PACKAGE);
    }

    private void setupPackageFromExtrasForIntentConstant() {
        when(mIntentMock.getStringExtra(Intent.EXTRA_PACKAGE_NAME))
                .thenReturn(EXTRAS_PACKAGE_OTHER);
    }

    private void verifyUninstallForClipData(int requestCode, int appsCount) {
        try {
            verifyNew(AnsweringMachine.class)
                    .withArguments(mMessengerMock, requestCode, appsCount);
            verify(mUninstallerMock, times(appsCount))
                    .uninstallApp(CLIP_DATA_PACKAGE, mAnsweringMachineMock);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private void verifyOneFailedUninstall() throws Exception {
        verifyNew(AnsweringMachine.class)
                .withArguments(mMessengerMock, REQUEST_CODE, CLIP_DATA_APPS_COUNT);
        verify(mUninstallerMock).uninstallApp(CLIP_DATA_PACKAGE, mAnsweringMachineMock);
    }

    private void verifyUninstallForPackageFromExtras(int requestCode, String packageName) {
        try {
            verifyNew(AnsweringMachine.class)
                    .withArguments(mMessengerMock, requestCode, NOT_CLIP_DATA_APPS_COUNT);
            verify(mUninstallerMock).uninstallApp(packageName, mAnsweringMachineMock);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private void verifyNothingDone() throws Exception {
        verifyNew(AnsweringMachine.class, never()).withArguments(any(), any(), any());
        verify(mUninstallerMock, never()).uninstallApp(any(), any());
    }

    private void verifyNoAppsListed() throws Exception {
        verifyNew(AnsweringMachine.class).withArguments(mMessengerMock, REQUEST_CODE,
                ZERO_APPS_COUNT);
        verify(mAnsweringMachineMock).addSession(NO_APPS_LISTED_SESSION_ID, NO_APPS_LISTED_PACKAGE);
        verify(mAnsweringMachineMock).onSessionComplete(NO_APPS_LISTED_SESSION_COMPLETE_ID,
                AppManager.STATE_UNINSTALL_FAILED, AppManager.ERROR_NO_APPS_LISTED);
        verify(mUninstallerMock, never()).uninstallApp(any(), any());
    }

}
