/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.appmanagerinstaller.installer;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.content.Context;
import android.content.Intent;
import android.content.IntentSender;
import android.content.pm.PackageInfo;
import android.content.pm.PackageInstaller;
import android.content.pm.PackageManager;

import com.fca.uconnect.appmanager.AppManager;
import com.fca.uconnectservice.AppManagerService;
import com.fca.uconnectservice.Utils;
import com.fca.uconnectservice.appmanagerinstaller.AnsweringMachine;
import com.fca.uconnectservice.appmanagerinstaller.LocalIntentReceiver;
import com.fca.uconnectservice.manifestreceiverdeclaration.ManifestReceiverApi;
import com.fca.uconnectservice.packagemanagerapi.PackageManagerApi;
import com.fca.uconnectservice.saver.InstallerSaver;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

@PrepareForTest(fullyQualifiedNames = {"android.content.pm.PackageInstaller*"},
        value = {Installer.class, MLog.class, PackageManagerApi.class, InstallerApi.class,
                AnsweringMachine.class, AppManagerService.class, InstallerSaver.class, Utils.class})
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
        "android.content.pm.PackageInstaller",
        "android.content.pm.PackageInstaller$SessionParams"})
@RunWith(PowerMockRunner.class)
public class InstallerTest {

    private final static String PERMISSION = "permission";
    private final static String PACKAGE_NAME = "name";

    private final static int SESSION_ID = 1;
    private final static int DEFAULT_SESSION_ID = 0;
    private final static int NUMBER_OF_BYTES = 10;
    private final static int BYTES_READED = 100;
    private final static int END_OF_STREAM_CODE = -1;

    private final static double FILE_READING_WORK = 0.85d;
    private final static double FSYNC_WORK = 0.9d;

    @Mock private Context mContextMock;
    @Mock private PackageManager mPackageManagerMock;
    @Mock private PackageInstaller mPackageInstallerMock;
    @Mock private PackageInstaller.SessionParams mSessionParamsMock;
    @Mock private PackageInstaller.Session mSessionMock;
    @Mock private PackageManagerApi mPackageManagerApiMock;
    @Mock private PackageInfo mPackageInfoMock;
    @Mock private InstallerApi mInstallerApiMock;
    @Mock private AnsweringMachine mAnsweringMachineMock;
    @Mock private File mFileMock;
    @Mock private OutputStream mOutputStreamMock;
    @Mock private FileInputStream mFileInputStreamMock;
    @Mock private MessageDigest mMessageDigestMock;
    @Mock private LocalIntentReceiver mLocalIntentReceiverMock;
    @Mock private Intent mIntentMock;
    @Mock private IntentSender mIntentSenderMock;
    @Mock private InstallerSaver mInstallerSaverMock;
    @Mock private ManifestReceiverApi mManifestReceiverApiMock;
    @Mock private Thread mThreadMock;

    @Before
    public void setup() throws Exception {
        mockStatic(MLog.class);

        setupContextGetting();
        setupPackageInstallerGetting();

        whenNew(PackageInstaller.SessionParams.class).withAnyArguments().
                thenReturn(mSessionParamsMock);
        whenNew(InstallerApi.class).withAnyArguments().thenReturn(mInstallerApiMock);

        when(mPackageInstallerMock.createSession(any())).thenReturn(SESSION_ID);
    }

    @Test
    public void REF_29302_UT_001_installApp_success() throws Exception {
        mPackageInfoMock.requestedPermissions = new String[] {PERMISSION};
        setupPackageInfoGetting(mPackageInfoMock);
        setupCheckPreInstallConditions(true, true);
        setupPreparingToInstall();
        setupMessageDigestInstance();
        setupLocalIntentReceiver();
        setupSavingPackageName();

        when(mFileInputStreamMock.available()).thenReturn(NUMBER_OF_BYTES);
        when(mFileInputStreamMock.read(any())).
                thenReturn(BYTES_READED).thenReturn(END_OF_STREAM_CODE);

        when(mIntentMock.getIntExtra(PackageInstaller.EXTRA_STATUS,
                PackageInstaller.STATUS_FAILURE)).thenReturn(PackageInstaller.STATUS_SUCCESS);

        whenNew(ManifestReceiverApi.class).withAnyArguments().thenReturn(mManifestReceiverApiMock);

        assertTrue(new Installer().installApp(mFileMock, PACKAGE_NAME, mAnsweringMachineMock));
        verifyAnsweringMachineInteraction((BYTES_READED / (NUMBER_OF_BYTES / FILE_READING_WORK)),
                AppManager.STATE_INSTALL_FINISHED, PackageInstaller.STATUS_SUCCESS);
        verifyPermissionsWasSet();
        verifyAppWasSaved();
    }

    @Test
    public void REF_29302_UT_002_installApp_success_answeringMachineNull() throws Exception {
        mPackageInfoMock.requestedPermissions = new String[] {PERMISSION};
        setupPackageInfoGetting(mPackageInfoMock);
        setupCheckPreInstallConditions(true, true);
        setupPreparingToInstall();
        setupMessageDigestInstance();
        setupLocalIntentReceiver();
        setupSavingPackageName();

        when(mFileInputStreamMock.available()).thenReturn(NUMBER_OF_BYTES);
        when(mFileInputStreamMock.read(any())).
                thenReturn(BYTES_READED).thenReturn(END_OF_STREAM_CODE);

        when(mIntentMock.getIntExtra(PackageInstaller.EXTRA_STATUS,
                PackageInstaller.STATUS_FAILURE)).thenReturn(PackageInstaller.STATUS_SUCCESS);

        whenNew(ManifestReceiverApi.class).withAnyArguments().thenReturn(mManifestReceiverApiMock);

        assertTrue(new Installer().installApp(mFileMock, PACKAGE_NAME, null));
        verifyAnsweringMachineNeverInteraction();
        verifyPermissionsWasSet();
        verifyAppWasSaved();
    }

    @Test
    public void REF_29302_UT_003_installApp_ioException() throws Exception {
        mPackageInfoMock.requestedPermissions = new String[] {PERMISSION};
        setupPackageInfoGetting(mPackageInfoMock);

        doThrow(IOException.class).when(mPackageInstallerMock).createSession(any());

        assertFalse(new Installer().installApp(mFileMock, PACKAGE_NAME, mAnsweringMachineMock));
        verify(mAnsweringMachineMock).onSessionComplete(DEFAULT_SESSION_ID,
                AppManager.STATE_INSTALL_FAILED, AppManager.ERROR_IO);
        verifyPermissionsWasSet();
        verifyAppWasNeverSaved();
    }

    @Test
    public void REF_29302_UT_004_installApp_ioException_answeringMachineNull() throws Exception {
        mPackageInfoMock.requestedPermissions = new String[] {PERMISSION};
        setupPackageInfoGetting(mPackageInfoMock);

        doThrow(IOException.class).when(mPackageInstallerMock).createSession(any());

        assertFalse(new Installer().installApp(mFileMock, PACKAGE_NAME, null));
        verify(mAnsweringMachineMock, never()).onSessionComplete(anyInt(), anyInt(), anyInt());
        verifyPermissionsWasSet();
        verifyAppWasNeverSaved();
    }

    @Test
    public void REF_29302_UT_005_installApp_failure() throws Exception {
        mPackageInfoMock.requestedPermissions = new String[] {PERMISSION};
        setupPackageInfoGetting(mPackageInfoMock);
        setupCheckPreInstallConditions(true, true);
        setupPreparingToInstall();
        setupMessageDigestInstance();
        setupLocalIntentReceiver();
        setupSavingPackageName();

        when(mFileInputStreamMock.available()).thenReturn(NUMBER_OF_BYTES);
        when(mFileInputStreamMock.read(any())).
                thenReturn(BYTES_READED).thenReturn(END_OF_STREAM_CODE);

        when(mIntentMock.getIntExtra(PackageInstaller.EXTRA_STATUS,
                PackageInstaller.STATUS_FAILURE)).thenReturn(PackageInstaller.STATUS_FAILURE);

        whenNew(ManifestReceiverApi.class).withAnyArguments().thenReturn(mManifestReceiverApiMock);

        assertFalse(new Installer().installApp(mFileMock, PACKAGE_NAME, mAnsweringMachineMock));
        verifyAnsweringMachineInteraction((BYTES_READED / (NUMBER_OF_BYTES / FILE_READING_WORK)),
                AppManager.STATE_INSTALL_FAILED, PackageInstaller.STATUS_FAILURE);
        verifyPermissionsWasSet();
        verifyAppWasNeverSaved();
    }

    @Test
    public void REF_29302_UT_006_installApp_failure_answeringMachineNull() throws Exception {
        mPackageInfoMock.requestedPermissions = new String[] {PERMISSION};
        setupPackageInfoGetting(mPackageInfoMock);
        setupCheckPreInstallConditions(true, true);
        setupPreparingToInstall();
        setupMessageDigestInstance();
        setupLocalIntentReceiver();
        setupSavingPackageName();

        when(mFileInputStreamMock.available()).thenReturn(NUMBER_OF_BYTES);
        when(mFileInputStreamMock.read(any())).
                thenReturn(BYTES_READED).thenReturn(END_OF_STREAM_CODE);

        when(mIntentMock.getIntExtra(PackageInstaller.EXTRA_STATUS,
                PackageInstaller.STATUS_FAILURE)).thenReturn(PackageInstaller.STATUS_FAILURE);

        whenNew(ManifestReceiverApi.class).withAnyArguments().thenReturn(mManifestReceiverApiMock);

        assertFalse(new Installer().installApp(mFileMock, PACKAGE_NAME, null));
        verifyAnsweringMachineNeverInteraction();
        verifyPermissionsWasSet();
        verifyAppWasNeverSaved();
    }

    @Test
    public void REF_29302_UT_007_installApp_securityException() throws Exception {
        mPackageInfoMock.requestedPermissions = new String[] {PERMISSION};
        setupPackageInfoGetting(mPackageInfoMock);

        doThrow(SecurityException.class).when(mPackageInstallerMock).createSession(any());

        assertFalse(new Installer().installApp(mFileMock, PACKAGE_NAME, mAnsweringMachineMock));
        verify(mAnsweringMachineMock).onSessionComplete(DEFAULT_SESSION_ID,
                AppManager.STATE_INSTALL_FAILED, AppManager.ERROR_IO);
        verifyPermissionsWasSet();
        verifyAppWasNeverSaved();
    }

    @Test
    public void REF_29302_UT_008_installApp_securityException_answeringMachineNull()
            throws Exception {
        mPackageInfoMock.requestedPermissions = new String[] {PERMISSION};
        setupPackageInfoGetting(mPackageInfoMock);

        doThrow(SecurityException.class).when(mPackageInstallerMock).createSession(any());

        assertFalse(new Installer().installApp(mFileMock, PACKAGE_NAME, null));
        verify(mAnsweringMachineMock, never()).onSessionComplete(anyInt(), anyInt(), anyInt());
        verifyPermissionsWasSet();
        verifyAppWasNeverSaved();
    }

    @Test
    public void REF_29302_UT_009_installApp_illegalArgumentException() throws Exception {
        mPackageInfoMock.requestedPermissions = new String[] {PERMISSION};
        setupPackageInfoGetting(mPackageInfoMock);

        doThrow(IllegalArgumentException.class).when(mPackageInstallerMock).createSession(any());

        assertFalse(new Installer().installApp(mFileMock, PACKAGE_NAME, mAnsweringMachineMock));
        verify(mAnsweringMachineMock).onSessionComplete(DEFAULT_SESSION_ID,
                AppManager.STATE_INSTALL_FAILED, AppManager.ERROR_IO);
        verifyPermissionsWasSet();
        verifyAppWasNeverSaved();
    }

    @Test
    public void REF_29302_UT_010_installApp_illegalArgumentException_answeringMachineNull()
            throws Exception {
        mPackageInfoMock.requestedPermissions = new String[] {PERMISSION};
        setupPackageInfoGetting(mPackageInfoMock);

        doThrow(IllegalArgumentException.class).when(mPackageInstallerMock).createSession(any());

        assertFalse(new Installer().installApp(mFileMock, PACKAGE_NAME, null));
        verify(mAnsweringMachineMock, never()).onSessionComplete(anyInt(), anyInt(), anyInt());
        verifyPermissionsWasSet();
        verifyAppWasNeverSaved();
    }

    @Test
    public void REF_29302_UT_011_installApp_noSuchAlgorithmException() throws Exception {
        mPackageInfoMock.requestedPermissions = new String[] {PERMISSION};
        setupPackageInfoGetting(mPackageInfoMock);
        setupCheckPreInstallConditions(true, true);
        setupPreparingToInstall();

        setupMessageDigestThrowException();

        assertFalse(new Installer().installApp(mFileMock, PACKAGE_NAME, mAnsweringMachineMock));
        verify(mAnsweringMachineMock).onSessionComplete(SESSION_ID,
                AppManager.STATE_INSTALL_FAILED, AppManager.ERROR_IO);
        verifyPermissionsWasSet();
        verifyAppWasNeverSaved();
    }

    @Test
    public void REF_29302_UT_012_installApp_noSuchAlgorithmException_streamClosingThrowException()
            throws Exception {
        mPackageInfoMock.requestedPermissions = new String[] {PERMISSION};
        setupPackageInfoGetting(mPackageInfoMock);
        setupCheckPreInstallConditions(true, true);
        setupPreparingToInstall();

        setupMessageDigestThrowException();
        doThrow(IOException.class).when(mFileInputStreamMock).close();
        doThrow(IOException.class).when(mOutputStreamMock).close();

        assertFalse(new Installer().installApp(mFileMock, PACKAGE_NAME, mAnsweringMachineMock));
        verify(mAnsweringMachineMock).onSessionComplete(SESSION_ID,
                AppManager.STATE_INSTALL_FAILED, AppManager.ERROR_IO);
        verifyPermissionsWasSet();
        verifyAppWasNeverSaved();
    }

    @Test
    public void REF_29302_UT_013_installApp_noSuchAlgorithmException_answeringMachineNull()
            throws Exception {
        mPackageInfoMock.requestedPermissions = new String[] {PERMISSION};
        setupPackageInfoGetting(mPackageInfoMock);
        setupCheckPreInstallConditions(true, true);
        setupPreparingToInstall();

        setupMessageDigestThrowException();

        assertFalse(new Installer().installApp(mFileMock, PACKAGE_NAME, null));
        verify(mAnsweringMachineMock, never()).onSessionComplete(anyInt(), anyInt(), anyInt());
        verifyPermissionsWasSet();
        verifyAppWasNeverSaved();
    }

    @Test
    public void REF_29302_UT_014_installApp_interruptedException() throws Exception {
        mPackageInfoMock.requestedPermissions = new String[] {PERMISSION};
        setupPackageInfoGetting(mPackageInfoMock);
        setupCheckPreInstallConditions(true, true);
        setupPreparingToInstall();
        setupMessageDigestInstance();
        mockThread();

        when(mFileInputStreamMock.available()).thenReturn(NUMBER_OF_BYTES);
        when(mFileInputStreamMock.read(any())).
                thenReturn(BYTES_READED).thenReturn(END_OF_STREAM_CODE);

        whenNew(LocalIntentReceiver.class).withAnyArguments().thenReturn(mLocalIntentReceiverMock);
        doThrow(InterruptedException.class).when(mLocalIntentReceiverMock).getResult();

        assertFalse(new Installer().installApp(mFileMock, PACKAGE_NAME, mAnsweringMachineMock));
        verifyAnsweringMachineInteraction((BYTES_READED / (NUMBER_OF_BYTES / FILE_READING_WORK)),
                AppManager.STATE_INSTALL_FAILED, PackageInstaller.STATUS_FAILURE);
        verifyPermissionsWasSet();
        verifyAppWasNeverSaved();
        verifyThreadIsInterrupted();
    }

    @Test
    public void REF_29302_UT_015_installApp_interruptedException_answeringMachineNull()
            throws Exception {
        mPackageInfoMock.requestedPermissions = new String[] {PERMISSION};
        setupPackageInfoGetting(mPackageInfoMock);
        setupCheckPreInstallConditions(true, true);
        setupPreparingToInstall();
        setupMessageDigestInstance();
        mockThread();

        when(mFileInputStreamMock.available()).thenReturn(NUMBER_OF_BYTES);
        when(mFileInputStreamMock.read(any())).
                thenReturn(BYTES_READED).thenReturn(END_OF_STREAM_CODE);

        whenNew(LocalIntentReceiver.class).withAnyArguments().thenReturn(mLocalIntentReceiverMock);
        doThrow(InterruptedException.class).when(mLocalIntentReceiverMock).getResult();

        assertFalse(new Installer().installApp(mFileMock, PACKAGE_NAME, null));
        verifyAnsweringMachineNeverInteraction();
        verifyPermissionsWasSet();
        verifyAppWasNeverSaved();
        verifyThreadIsInterrupted();
    }

    @Test
    public void REF_29302_UT_016_installApp_securityException_whenAbandonSession()
            throws Exception {
        mPackageInfoMock.requestedPermissions = new String[] {PERMISSION};
        setupPackageInfoGetting(mPackageInfoMock);
        setupCheckPreInstallConditions(true, true);
        setupPreparingToInstall();
        setupMessageDigestInstance();
        setupLocalIntentReceiver();
        setupSavingPackageName();

        when(mFileInputStreamMock.available()).thenReturn(NUMBER_OF_BYTES);
        when(mFileInputStreamMock.read(any())).
                thenReturn(BYTES_READED).thenReturn(END_OF_STREAM_CODE);

        when(mIntentMock.getIntExtra(PackageInstaller.EXTRA_STATUS,
                PackageInstaller.STATUS_FAILURE)).thenReturn(PackageInstaller.STATUS_SUCCESS);

        whenNew(ManifestReceiverApi.class).withAnyArguments().thenReturn(mManifestReceiverApiMock);

        doThrow(SecurityException.class).when(mPackageInstallerMock).abandonSession(SESSION_ID);

        assertTrue(new Installer().installApp(mFileMock, PACKAGE_NAME, mAnsweringMachineMock));
        verifyAnsweringMachineInteraction((BYTES_READED / (NUMBER_OF_BYTES / FILE_READING_WORK)),
                AppManager.STATE_INSTALL_FINISHED, PackageInstaller.STATUS_SUCCESS);
        verifyPermissionsWasSet();
        verifyAppWasSaved();
    }

    @Test
    public void REF_29302_UT_017_installApp_noPermissionsOfApkFile() throws Exception {
        mPackageInfoMock.requestedPermissions = null;
        setupPackageInfoGetting(mPackageInfoMock);
        setupCheckPreInstallConditions(true, true);
        setupPreparingToInstall();
        setupMessageDigestInstance();
        setupLocalIntentReceiver();
        setupSavingPackageName();

        when(mFileInputStreamMock.available()).thenReturn(NUMBER_OF_BYTES);
        when(mFileInputStreamMock.read(any())).
                thenReturn(BYTES_READED).thenReturn(END_OF_STREAM_CODE);

        when(mIntentMock.getIntExtra(PackageInstaller.EXTRA_STATUS,
                PackageInstaller.STATUS_FAILURE)).thenReturn(PackageInstaller.STATUS_SUCCESS);

        whenNew(ManifestReceiverApi.class).withAnyArguments().thenReturn(mManifestReceiverApiMock);

        doThrow(SecurityException.class).when(mPackageInstallerMock).abandonSession(SESSION_ID);

        assertTrue(new Installer().installApp(mFileMock, PACKAGE_NAME, mAnsweringMachineMock));
        verifyAnsweringMachineInteraction((BYTES_READED / (NUMBER_OF_BYTES / FILE_READING_WORK)),
                AppManager.STATE_INSTALL_FINISHED, PackageInstaller.STATUS_SUCCESS);
        verifyPermissionsWasNeverSet();
        verifyAppWasSaved();
    }

    @Test
    public void REF_29302_UT_018_installApp_packageInfoNull() throws Exception {
        setupPackageInfoGetting(null);
        setupCheckPreInstallConditions(true, true);
        setupPreparingToInstall();
        setupMessageDigestInstance();
        setupLocalIntentReceiver();
        setupSavingPackageName();

        when(mFileInputStreamMock.available()).thenReturn(NUMBER_OF_BYTES);
        when(mFileInputStreamMock.read(any())).
                thenReturn(BYTES_READED).thenReturn(END_OF_STREAM_CODE);

        when(mIntentMock.getIntExtra(PackageInstaller.EXTRA_STATUS,
                PackageInstaller.STATUS_FAILURE)).thenReturn(PackageInstaller.STATUS_SUCCESS);

        whenNew(ManifestReceiverApi.class).withAnyArguments().thenReturn(mManifestReceiverApiMock);

        assertTrue(new Installer().installApp(mFileMock, PACKAGE_NAME, mAnsweringMachineMock));
        verifyAnsweringMachineInteraction((BYTES_READED / (NUMBER_OF_BYTES / FILE_READING_WORK)),
                AppManager.STATE_INSTALL_FINISHED, PackageInstaller.STATUS_SUCCESS);
        verifyPermissionsWasNeverSet();
        verifyAppWasSaved();
    }

    @Test
    public void REF_29302_UT_019_installApp_installConditionsIsNotApplied() throws Exception {
        setupPackageInfoGetting(null);
        setupCheckPreInstallConditions(false, true);

        assertFalse(new Installer().installApp(mFileMock, PACKAGE_NAME, mAnsweringMachineMock));
        verify(mAnsweringMachineMock).onSessionComplete(SESSION_ID,
                AppManager.STATE_INSTALL_FAILED, AppManager.ERROR_INSTALL_CONDITION);
        verifyPermissionsWasNeverSet();
        verifyAppWasNeverSaved();
    }

    @Test
    public void REF_29302_UT_020_installApp_notFcaApplication() throws Exception {
        setupPackageInfoGetting(null);
        setupCheckPreInstallConditions(true, false);

        assertFalse(new Installer().installApp(mFileMock, PACKAGE_NAME, mAnsweringMachineMock));
        verify(mAnsweringMachineMock).onSessionComplete(SESSION_ID,
                AppManager.STATE_INSTALL_FAILED, AppManager.ERROR_APK_NOT_SIGNED);
        verifyPermissionsWasNeverSet();
        verifyAppWasNeverSaved();
    }

    @Test
    public void REF_29302_UT_021_installApp_installConditionsIsNotApplied_answeringMachineNull()
            throws Exception {
        setupPackageInfoGetting(null);
        setupCheckPreInstallConditions(false, true);

        assertFalse(new Installer().installApp(mFileMock, PACKAGE_NAME, null));
        verifyAnsweringMachineNeverInteraction();
        verifyPermissionsWasNeverSet();
        verifyAppWasNeverSaved();
    }

    @Test
    public void REF_29302_UT_022_installApp_notFcaApplication_answeringMachineNull()
            throws Exception {
        setupPackageInfoGetting(null);
        setupCheckPreInstallConditions(true, false);

        assertFalse(new Installer().installApp(mFileMock, PACKAGE_NAME, null));
        verifyAnsweringMachineNeverInteraction();
        verifyPermissionsWasNeverSet();
        verifyAppWasNeverSaved();
    }

    private void setupContextGetting() {
        mockStatic(AppManagerService.class);

        when(AppManagerService.getContext()).thenReturn(mContextMock);
    }

    private void setupPackageInstallerGetting() {
        when(mContextMock.getPackageManager()).thenReturn(mPackageManagerMock);
        when(mPackageManagerMock.getPackageInstaller()).thenReturn(mPackageInstallerMock);
    }

    private void setupPackageInfoGetting(PackageInfo info) throws Exception {
        whenNew(PackageManagerApi.class).withAnyArguments().thenReturn(mPackageManagerApiMock);
        when(mPackageManagerApiMock.getPermissionOfApkFile(any())).thenReturn(info);
    }

    private void setupCheckPreInstallConditions(boolean isApplied, boolean isFcaApp) {
        when(mInstallerApiMock.isInstallConditionsApplied(any())).thenReturn(isApplied);
        when(mInstallerApiMock.isFcaApplication(any())).thenReturn(isFcaApp);
    }

    private void setupPreparingToInstall() throws Exception {
        when(mPackageInstallerMock.openSession(anyInt())).thenReturn(mSessionMock);
        when(mSessionMock.openWrite(anyString(), anyLong(), anyLong())).
                thenReturn(mOutputStreamMock);

        whenNew(FileInputStream.class).withAnyArguments().thenReturn(mFileInputStreamMock);
    }

    private void setupMessageDigestInstance() throws Exception {
        mockStatic(MessageDigest.class);
        when(MessageDigest.getInstance(anyString())).thenReturn(mMessageDigestMock);
    }

    private void setupMessageDigestThrowException() throws Exception {
        mockStatic(MessageDigest.class);

        PowerMockito.doThrow(new NoSuchAlgorithmException()).when(MessageDigest.class);
        MessageDigest.getInstance("SHA-256");
    }

    private void setupLocalIntentReceiver() throws Exception {
        whenNew(LocalIntentReceiver.class).withAnyArguments().thenReturn(mLocalIntentReceiverMock);

        when(mLocalIntentReceiverMock.getIntentSender()).thenReturn(mIntentSenderMock);
        when(mLocalIntentReceiverMock.getResult()).thenReturn(mIntentMock);
    }

    private void setupSavingPackageName() throws Exception {
        whenNew(InstallerSaver.class).withAnyArguments().thenReturn(mInstallerSaverMock);

        mockStatic(Utils.class);
    }

    private void mockThread() {
        mockStatic(Thread.class);
        when(Thread.currentThread()).thenReturn(mThreadMock);
    }

    private void verifyThreadIsInterrupted() {
        verify(mThreadMock).interrupt();
    }

    private void verifyAnsweringMachineInteraction(double copyProgress,
            int complateState, int complateStatus) {
        InOrder orderVerifier = inOrder(mAnsweringMachineMock);

        orderVerifier.verify(mAnsweringMachineMock).addSession(SESSION_ID, PACKAGE_NAME);
        orderVerifier.verify(mAnsweringMachineMock).onProgressChanged(SESSION_ID,
                AppManager.STATE_INSTALL_STARTED, copyProgress);
        orderVerifier.verify(mAnsweringMachineMock).onProgressChanged(SESSION_ID,
                AppManager.STATE_INSTALL_STARTED, FSYNC_WORK);
        orderVerifier.verify(mAnsweringMachineMock).onSessionComplete(SESSION_ID,
                complateState, complateStatus);
    }

    private void verifyAnsweringMachineNeverInteraction() {
        verify(mAnsweringMachineMock, never()).addSession(anyInt(), anyString());
        verify(mAnsweringMachineMock, never()).
                onProgressChanged(eq(SESSION_ID), anyInt(), anyDouble());
        verify(mAnsweringMachineMock, never()).
                onSessionComplete(eq(SESSION_ID), anyInt(), anyInt());
    }

    private void verifyPermissionsWasSet() {
        verify(mSessionParamsMock).setGrantedRuntimePermissions(any());
    }

    private void verifyPermissionsWasNeverSet() {
        verify(mSessionParamsMock, never()).setGrantedRuntimePermissions(any());
    }

    private void verifyAppWasSaved() {
        verify(mInstallerSaverMock).saveApplication(eq(PACKAGE_NAME), any());
        verify(mManifestReceiverApiMock).addFromManifest(mFileMock, PACKAGE_NAME);
    }

    private void verifyAppWasNeverSaved() {
        verify(mInstallerSaverMock, never()).saveApplication(eq(PACKAGE_NAME), any());
        verify(mManifestReceiverApiMock, never()).addFromManifest(mFileMock, PACKAGE_NAME);
    }
}
