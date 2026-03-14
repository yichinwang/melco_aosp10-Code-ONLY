/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.availabilitycheck;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.content.Context;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Messenger;

import com.fca.uconnect.appmanager.AppManager;
import com.fca.uconnectservice.AppManagerConstants;
import com.fca.uconnectservice.appmanagerdrm.AppManagerDRM;
import com.fca.uconnectservice.AppManagerSAM;
import com.fca.uconnectservice.AppManagerService;
import com.fca.uconnectservice.applicationmanager.ApplicationManager;
import com.fca.uconnectservice.Utils;
import com.fca.uconnectservice.certprovider.AppManagerCertVerifier;
import com.fca.uconnectservice.saver.InstallerSaver;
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

@PrepareForTest({MLog.class, CheckAvailabilityAsyncTask.class, AppManagerSAM.class, Utils.class,
        Messenger.class, AppManagerDRM.class, ApplicationManager.class, Bundle.class,
        AppManagerCertVerifier.class, InstallerSaver.class, AppManagerService.class})
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
        "android.os.Bundle"})
@RunWith(PowerMockRunner.class)
public class CheckAvailabilityAsyncTaskTest {

    private final static String SOME_PACKAGE_NAME = "package name";
    private final static String SAVED_HASH = "hash";

    private final static int REQUEST_CODE = 1;
    private final static int NEGATIVE_REQUEST_CODE = -1;

    @Mock private Intent mIntentMock;
    @Mock private Messenger mMessengerMock;
    @Mock private AppManagerSAM mAppManagerSamMock;
    @Mock private Context mAppManagerServiceMock;
    @Mock private AppManagerDRM mAppManagerDrmMock;
    @Mock private ApplicationManager mApplicationManagerMock;
    @Mock private AppManagerCertVerifier mAppManagerCertVerifierMock;
    @Mock private InstallerSaver mInstallerSaverMock;

    private CheckAvailabilityAsyncTask mTask;

    @Before
    public void setup() throws Exception {
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(AsyncTask.class));

        mockStatic(MLog.class);
        mockStatic(AppManagerSAM.class);
        mockStatic(Utils.class);
        mockStatic(AppManagerService.class);

        whenNew(AppManagerDRM.class).withAnyArguments().thenReturn(mAppManagerDrmMock);

        when(AppManagerSAM.getInstance()).thenReturn(mAppManagerSamMock);
        when(AppManagerService.getContext()).thenReturn(mAppManagerServiceMock);

        mTask = new CheckAvailabilityAsyncTask();
    }

    @Test
    public void REF_30550_UT_001_doInBackground_noneError_samEnabled_packageIsAvailable() {
        setupIntentExtraVars(REQUEST_CODE, mMessengerMock, SOME_PACKAGE_NAME);
        setupApplicationManagerInstance(mApplicationManagerMock);

        when(mAppManagerSamMock.getSamState()).thenReturn(true);
        when(mAppManagerDrmMock.isPackageListedInDRM(SOME_PACKAGE_NAME)).
                thenReturn(AppManager.ERROR_NONE);
        when(mApplicationManagerMock.getStatusForApp(SOME_PACKAGE_NAME)).
                thenReturn(AppManagerConstants.AVAILABLE);

        mTask.doInBackground(mIntentMock);

        verifyMessageSent(REQUEST_CODE, AppManager.ERROR_NONE, AppManagerConstants.AVAILABLE);
    }

    @Test
    public void REF_30550_UT_002_doInBackground_noneError_samEnabled_packageOtherError() {
        setupIntentExtraVars(REQUEST_CODE, mMessengerMock, SOME_PACKAGE_NAME);
        setupApplicationManagerInstance(null);

        when(mAppManagerSamMock.getSamState()).thenReturn(true);
        when(mAppManagerDrmMock.isPackageListedInDRM(SOME_PACKAGE_NAME)).
                thenReturn(AppManager.ERROR_NONE);

        mTask.doInBackground(mIntentMock);

        verifyMessageSent(REQUEST_CODE, AppManager.ERROR_NONE, AppManagerConstants.OTHER_ERROR);
    }

    @Test
    public void REF_30550_UT_003_doInBackground_noneError_samDisabled_packageIsAvailable()
            throws Exception {
        setupIntentExtraVars(REQUEST_CODE, mMessengerMock, SOME_PACKAGE_NAME);
        setupApplicationManagerInstance(mApplicationManagerMock);
        setupInstallerSaverMock();
        setupAppManagerCertVerifierMock(true);

        when(mAppManagerSamMock.getSamState()).thenReturn(false);
        when(Utils.apkHashMatch(SOME_PACKAGE_NAME, SAVED_HASH)).thenReturn(true);
        when(mAppManagerDrmMock.isPackageListedInDRM(SOME_PACKAGE_NAME)).
                thenReturn(AppManager.ERROR_NONE);
        when(mApplicationManagerMock.getStatusForApp(SOME_PACKAGE_NAME)).
                thenReturn(AppManagerConstants.AVAILABLE);

        mTask.doInBackground(mIntentMock);

        verifyMessageSent(REQUEST_CODE, AppManager.ERROR_NONE, AppManagerConstants.AVAILABLE);
        verifyApplicationManagerErrorSet(false, false);
    }

    @Test
    public void REF_30550_UT_004_doInBackground_noneError_samDisabled_packageApkHashError()
            throws Exception {
        setupIntentExtraVars(REQUEST_CODE, mMessengerMock, SOME_PACKAGE_NAME);
        setupApplicationManagerInstance(mApplicationManagerMock);
        setupInstallerSaverMock();
        setupAppManagerCertVerifierMock(true);

        when(mAppManagerSamMock.getSamState()).thenReturn(false);
        when(Utils.apkHashMatch(SOME_PACKAGE_NAME, SAVED_HASH)).thenReturn(false);
        when(mAppManagerDrmMock.isPackageListedInDRM(SOME_PACKAGE_NAME)).
                thenReturn(AppManager.ERROR_NONE);
        when(mApplicationManagerMock.getStatusForApp(SOME_PACKAGE_NAME)).
                thenReturn(AppManagerConstants.AVAILABLE);

        mTask.doInBackground(mIntentMock);

        verifyMessageSent(REQUEST_CODE, AppManager.ERROR_NONE, AppManagerConstants.APKHASH_ERR);
        verifyApplicationManagerErrorSet(true, false);
    }

    @Test
    public void REF_30550_UT_005_doInBackground_noneError_samDisabled_packageSignError()
            throws Exception {
        setupIntentExtraVars(REQUEST_CODE, mMessengerMock, SOME_PACKAGE_NAME);
        setupApplicationManagerInstance(mApplicationManagerMock);
        setupInstallerSaverMock();
        setupAppManagerCertVerifierMock(false);

        when(mAppManagerSamMock.getSamState()).thenReturn(false);
        when(Utils.apkHashMatch(SOME_PACKAGE_NAME, SAVED_HASH)).thenReturn(true);
        when(mAppManagerDrmMock.isPackageListedInDRM(SOME_PACKAGE_NAME)).
                thenReturn(AppManager.ERROR_NONE);
        when(mApplicationManagerMock.getStatusForApp(SOME_PACKAGE_NAME)).
                thenReturn(AppManagerConstants.AVAILABLE);

        mTask.doInBackground(mIntentMock);

        verifyMessageSent(REQUEST_CODE, AppManager.ERROR_NONE, AppManagerConstants.SIGNATURE_ERR);
        verifyApplicationManagerErrorSet(false, true);
    }

    @Test
    public void REF_30550_UT_006_doInBackground_errorDrmGrantList() {
        setupIntentExtraVars(REQUEST_CODE, mMessengerMock, SOME_PACKAGE_NAME);

        when(mAppManagerDrmMock.isPackageListedInDRM(SOME_PACKAGE_NAME)).
                thenReturn(AppManager.ERROR_DRM_GRANTLIST);

        mTask.doInBackground(mIntentMock);

        verifyMessageSent(REQUEST_CODE, AppManager.ERROR_NONE, AppManagerConstants.AVAILABLE);
    }

    @Test
    public void REF_30550_UT_007_doInBackground_otherError() {
        setupIntentExtraVars(REQUEST_CODE, mMessengerMock, SOME_PACKAGE_NAME);

        when(mAppManagerDrmMock.isPackageListedInDRM(SOME_PACKAGE_NAME)).
                thenReturn(AppManager.ERROR_NO_APPS_LISTED);

        mTask.doInBackground(mIntentMock);

        verifyMessageSent(REQUEST_CODE, AppManager.ERROR_NONE, AppManagerConstants.OTHER_ERROR);
    }

    @Test
    public void REF_30550_UT_008_doInBackground_callbackNull() {
        setupIntentExtraVars(REQUEST_CODE, null, SOME_PACKAGE_NAME);

        mTask.doInBackground(mIntentMock);

        verifyMessageNotSent();
    }

    @Test
    public void REF_30550_UT_009_doInBackground_packageNameNull() {
        setupIntentExtraVars(REQUEST_CODE, mMessengerMock, null);

        mTask.doInBackground(mIntentMock);

        verifyMessageSent(REQUEST_CODE, AppManager.RESULT_NOK, AppManager.ERROR_APK_NOT_FOUND);
    }

    @Test
    public void REF_30550_UT_010_doInBackground_negativeRequestCode() {
        setupIntentExtraVars(NEGATIVE_REQUEST_CODE, mMessengerMock, SOME_PACKAGE_NAME);
        setupApplicationManagerInstance(mApplicationManagerMock);

        when(mAppManagerSamMock.getSamState()).thenReturn(true);
        when(mAppManagerDrmMock.isPackageListedInDRM(SOME_PACKAGE_NAME)).
                thenReturn(AppManager.ERROR_NONE);
        when(mApplicationManagerMock.getStatusForApp(SOME_PACKAGE_NAME)).
                thenReturn(AppManagerConstants.AVAILABLE);

        mTask.doInBackground(mIntentMock);

        verifyMessageSent(NEGATIVE_REQUEST_CODE, AppManager.ERROR_NONE,
                AppManagerConstants.AVAILABLE);
    }

    private void setupApplicationManagerInstance(ApplicationManager instance) {
        mockStatic(ApplicationManager.class);

        when(ApplicationManager.getInstance()).thenReturn(instance);
    }

    private void setupIntentExtraVars(int reqCode, Messenger callback, String packageName) {
        when(mIntentMock.getIntExtra(AppManager.EXTRA_REQUEST_CODE, -1)).thenReturn(reqCode);
        when(mIntentMock.getParcelableExtra(AppManager.EXTRA_CALLBACK)).thenReturn(callback);
        when(mIntentMock.getStringExtra(AppManager.EXTRA_PACKAGE_NAME)).thenReturn(packageName);
    }

    private void setupInstallerSaverMock() throws Exception {
        whenNew(InstallerSaver.class).withAnyArguments().thenReturn(mInstallerSaverMock);
        when(mInstallerSaverMock.getApplicationHash(anyString())).thenReturn(SAVED_HASH);
    }

    private void setupAppManagerCertVerifierMock(boolean isApkCertified) throws Exception {
        whenNew(AppManagerCertVerifier.class).withAnyArguments().
                thenReturn(mAppManagerCertVerifierMock);
        when(mAppManagerCertVerifierMock.isApkCertified(anyString())).thenReturn(isApkCertified);
    }

    private void verifyMessageSent(int requestCode, int error, int result) {
        verifyStatic(Utils.class);
        Utils.sendMessage(mMessengerMock, null, requestCode, error, result, Utils.CREATE_MESSAGE);
    }

    private void verifyMessageNotSent() {
        verifyStatic(Utils.class, never());
        Utils.sendMessage(any(), any(), anyInt(), anyInt(), anyInt(), anyInt());
    }

    private void verifyApplicationManagerErrorSet(boolean apkHashError, boolean signError) {
        verify(mApplicationManagerMock).setAPKHASH_ERR(anyString(), eq(apkHashError));
        verify(mApplicationManagerMock).setSIGNATURE_ERR(anyString(), eq(signError));
    }
}
