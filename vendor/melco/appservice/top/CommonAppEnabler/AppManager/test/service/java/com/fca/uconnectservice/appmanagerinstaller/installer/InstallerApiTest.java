/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.appmanagerinstaller.installer;

import static com.fca.uconnect.appmanager.AppManager.ERROR_APK_NOT_FOUND;
import static com.fca.uconnect.appmanager.AppManager.ERROR_INTENT_FAILURE;
import static com.fca.uconnect.appmanager.AppManager.ERROR_IO;
import static com.fca.uconnect.appmanager.AppManager.ERROR_NO_APPS_LISTED;
import static com.fca.uconnect.appmanager.AppManager.STATE_INSTALL_FAILED;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.content.ContentResolver;
import android.content.Context;
import android.content.ContextWrapper;
import android.net.Uri;

import com.fca.uconnectservice.AppManagerSAM;
import com.fca.uconnectservice.AppManagerService;
import com.fca.uconnectservice.applicationmanager.ApplicationManager;
import com.fca.uconnectservice.appmanagerinstaller.AnsweringMachine;
import com.fca.uconnectservice.certprovider.AppManagerCertVerifier;
import com.fca.uconnectservice.installconditions.InstallConditions;
import com.fca.uconnectservice.launcher.Launcher;
import com.fca.uconnectservice.packagemanagerapi.PackageManagerApi;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

@PrepareForTest({
        AnsweringMachine.class,
        ApplicationManager.class,
        AppManagerCertVerifier.class,
        AppManagerService.class,
        InstallerApi.class,
        Installer.class,
        MLog.class,
        PackageManagerApi.class})
@SuppressStaticInitializationFor({
        "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
        "android.content.ContentResolver",
        "com.fca.uconnectservice.AppManagerSAM",
        "com.fca.uconnectservice.launcher.Launcher"})
@RunWith(PowerMockRunner.class)
public final class InstallerApiTest {

    private interface ThrowingRunnable {
        void run() throws Exception;
    }

    private static final File DATA_DIR = new File("DATA_DIR");

    private static final String BACKUP_FILE_PATH = DATA_DIR + File.separator + "apkFile";

    private static final String PACKAGE_NAME = "PACKAGE_NAME";

    private static final int BUFFER_SIZE = 65535;

    private static final int NOTHING_TO_READ = -1;

    private static final int ID_FOR_FAIL_ANSWER = 0;

    private static final String PACKAGE_FOR_FAIL_ANSWER = "null";

    @Mock private Uri mUriMock;

    @Mock private ContextWrapper mContextWrapperMock;

    @Mock private Context mContextMock;

    @Mock private AnsweringMachine mAnsweringMachineMock;

    @Mock private PackageManagerApi mPackageManagerApiMock;

    @Mock private Launcher mLauncherMock;

    @Mock private InstallConditions mInstallConditionsMock;

    @Mock private ApplicationManager mApplicationManagerMock;

    @Mock private AppManagerSAM mAppManagerSamMock;

    @Mock private AppManagerCertVerifier mAppManagerCertVerifierMock;

    @Mock private File mFileMock;

    @Mock private FileOutputStream mFileOutputStreamMock;

    @Mock private InputStream mInputStreamMock;

    @Mock private Installer mInstallerMock;

    @Mock private ContentResolver mContentResolverMock;

    private InstallerApi mApi;

    @Before
    public void before() throws Exception {
        mockStatic(MLog.class);
        mockStatic(AppManagerService.class);
        mockStatic(ApplicationManager.class);
        mockStatic(AppManagerSAM.class);

        when(AppManagerService.getContext()).thenReturn(mContextMock);
        whenNew(ContextWrapper.class).withArguments(mContextMock).thenReturn(mContextWrapperMock);
        when(mContextWrapperMock.getDataDir()).thenReturn(DATA_DIR);
        whenNew(File.class).withArguments(BACKUP_FILE_PATH).thenReturn(mFileMock);
        when(mContextMock.getContentResolver()).thenReturn(mContentResolverMock);
        when(mContentResolverMock.openInputStream(mUriMock)).thenReturn(mInputStreamMock);
        whenNew(FileOutputStream.class).withArguments(mFileMock).thenReturn(mFileOutputStreamMock);
        when(mFileMock.createNewFile()).thenReturn(true);
        when(mInputStreamMock.read(any(byte[].class))).thenReturn(BUFFER_SIZE, NOTHING_TO_READ);
        whenNew(PackageManagerApi.class).withNoArguments().thenReturn(mPackageManagerApiMock);
        when(mPackageManagerApiMock.getPackageName(mFileMock)).thenReturn(PACKAGE_NAME);
        when(ApplicationManager.getInstance()).thenReturn(mApplicationManagerMock);
        whenNew(Installer.class).withNoArguments().thenReturn(mInstallerMock);
        whenNew(Launcher.class).withNoArguments().thenReturn(mLauncherMock);
        when(AppManagerSAM.getInstance()).thenReturn(mAppManagerSamMock);
        whenNew(AppManagerCertVerifier.class).withNoArguments()
                .thenReturn(mAppManagerCertVerifierMock);
        whenNew(InstallConditions.class).withNoArguments().thenReturn(mInstallConditionsMock);

        mApi = new InstallerApi();
    }

    @Test
    public void REF_29771_UT_001_getApkFilePath() {
        assertEquals(BACKUP_FILE_PATH, mApi.getApkFilePath());
    }

    @Test
    public void REF_29771_UT_002_installApp_uri_nulled_uri() {
        assertFalse(mApi.installApp(null, mAnsweringMachineMock));

        verifyAnswerForEmptyUri();
    }

    @Test
    public void REF_29771_UT_003_installApp_uri_empty_uri() {
        assertFalse(mApi.installApp(Uri.EMPTY, mAnsweringMachineMock));

        verifyAnswerForEmptyUri();
    }

    @Test
    public void REF_29771_UT_004_installApp_uri_nulled_uri_no_machine() {
        assertFalse(mApi.installApp((Uri) null, (AnsweringMachine) null));
    }

    @Test
    public void REF_29771_UT_005_installApp_uri_empty_uri_no_machine() {
        assertFalse(mApi.installApp(Uri.EMPTY, null));
    }

    @Test
    public void REF_29771_UT_006_installApp_uri_inputStream_fileNotFoundException()
            throws FileNotFoundException {
        doThrow(FileNotFoundException.class).when(mContentResolverMock).openInputStream(mUriMock);

        assertFalse(mApi.installApp(mUriMock, mAnsweringMachineMock));

        verifyAnswerForFileNotFound();
    }

    @Test
    public void REF_29771_UT_007_installApp_uri_inputStream_fileNotFoundException_no_machine()
            throws FileNotFoundException {
        doThrow(FileNotFoundException.class).when(mContentResolverMock).openInputStream(mUriMock);

        assertFalse(mApi.installApp(mUriMock, mAnsweringMachineMock));
    }

    @Test
    public void REF_29771_UT_008_installApp_uri_outputStream_fileNotFoundException()
            throws Exception {
        whenNew(FileOutputStream.class).withArguments(mFileMock)
                .thenThrow(FileNotFoundException.class);

        assertFalse(mApi.installApp(mUriMock, mAnsweringMachineMock));

        verifyAnswerForFileNotFound();
    }

    @Test
    public void REF_29771_UT_009_installApp_uri_outputStream_fileNotFoundException_no_machine()
            throws Exception {
        whenNew(FileOutputStream.class).withArguments(mFileMock)
                .thenThrow(FileNotFoundException.class);

        assertFalse(mApi.installApp(mUriMock, null));
    }

    @Test
    public void REF_29771_UT_010_installApp_uri_ioExceptions() throws Exception {
        ThrowingRunnable[] setups = {
            () -> doThrow(IOException.class).when(mFileMock).createNewFile(),
            () -> doThrow(IOException.class).when(mInputStreamMock).read(any(byte[].class)),
            () -> doThrow(IOException.class).when(mFileOutputStreamMock)
                    .write(any(byte[].class), eq(0), eq(BUFFER_SIZE)),
            () -> doThrow(IOException.class).when(mFileOutputStreamMock).flush(),
            () -> doThrow(IOException.class).when(mFileOutputStreamMock).close(),
        };

        for (ThrowingRunnable setup : setups) {
            // check IOException handling for call with AnsweringMachine
            setup.run();

            assertFalse(mApi.installApp(mUriMock, mAnsweringMachineMock));

            verifyAnswerForIoException();

            reinitMocksForExceptionTesting();
            // check IOException handling for call without AnsweringMachine
            setup.run();

            assertFalse(mApi.installApp(mUriMock, null));

            reinitMocksForExceptionTesting();
        }
    }

    @Test
    public void REF_29771_UT_011_installApp_uri_createCacheFile_false() throws IOException {
        when(mInstallerMock.installApp(mFileMock, PACKAGE_NAME, mAnsweringMachineMock))
                .thenReturn(true);
        when(mFileMock.createNewFile()).thenReturn(false);

        assertTrue(mApi.installApp(mUriMock, mAnsweringMachineMock));

        verifyInstallAppUri();
    }

    @Test
    public void REF_29771_UT_012_installApp_uri_createCacheFile_true() throws IOException {
        when(mInstallerMock.installApp(mFileMock, PACKAGE_NAME, mAnsweringMachineMock))
                .thenReturn(true);
        when(mFileMock.createNewFile()).thenReturn(true);

        assertTrue(mApi.installApp(mUriMock, mAnsweringMachineMock));

        verifyInstallAppUri();
    }

    @Test
    public void REF_29771_UT_013_installApp_uri_createCacheFile_false_no_machine()
            throws IOException {
        when(mInstallerMock.installApp(mFileMock, PACKAGE_NAME, null))
                .thenReturn(true);
        when(mFileMock.createNewFile()).thenReturn(false);

        assertTrue(mApi.installApp(mUriMock, null));

        verifyInstallAppUri();
    }

    @Test
    public void REF_29771_UT_014_installApp_uri_createCacheFile_true_no_machine()
            throws IOException {
        when(mInstallerMock.installApp(mFileMock, PACKAGE_NAME, null))
                .thenReturn(true);
        when(mFileMock.createNewFile()).thenReturn(true);

        assertTrue(mApi.installApp(mUriMock, null));

        verifyInstallAppUri();
    }

    @Test
    public void REF_29771_UT_015_installApp_uri_deleteCacheFile_true() {
        when(mInstallerMock.installApp(mFileMock, PACKAGE_NAME, mAnsweringMachineMock))
                .thenReturn(true);
        when(mFileMock.delete()).thenReturn(true);

        assertTrue(mApi.installApp(mUriMock, mAnsweringMachineMock));

        verifyInstallAppUri();
    }

    @Test
    public void REF_29771_UT_016_installApp_uri_deleteCacheFile_false() {
        when(mInstallerMock.installApp(mFileMock, PACKAGE_NAME, mAnsweringMachineMock))
                .thenReturn(true);
        when(mFileMock.delete()).thenReturn(false);

        assertTrue(mApi.installApp(mUriMock, mAnsweringMachineMock));

        verifyInstallAppUri();
    }

    @Test
    public void REF_29771_UT_017_installApp_uri_deleteCacheFile_true_no_machine() {
        when(mInstallerMock.installApp(mFileMock, PACKAGE_NAME, null))
                .thenReturn(true);
        when(mFileMock.delete()).thenReturn(true);

        assertTrue(mApi.installApp(mUriMock, null));

        verifyInstallAppUri();
    }

    @Test
    public void REF_29771_UT_018_installApp_uri_deleteCacheFile_false_no_machine() {
        when(mInstallerMock.installApp(mFileMock, PACKAGE_NAME, null))
                .thenReturn(true);
        when(mFileMock.delete()).thenReturn(false);

        assertTrue(mApi.installApp(mUriMock, null));

        verifyInstallAppUri();
    }

    @Test
    public void REF_29771_UT_019_installApp_uri_nulled_package() {
        when(mPackageManagerApiMock.getPackageName(mFileMock)).thenReturn(null);

        assertFalse(mApi.installApp(mUriMock, mAnsweringMachineMock));

        verifyAnswerForNulledPackage();
    }

    @Test
    public void REF_29771_UT_020_installApp_uri_nulled_package_no_machine() {
        when(mPackageManagerApiMock.getPackageName(mFileMock)).thenReturn(null);

        assertFalse(mApi.installApp(mUriMock, null));
    }

    @Test
    public void REF_29771_UT_021_installApp_uri_installer_returns_false_no_machine() {
        when(mInstallerMock.installApp(mFileMock, PACKAGE_NAME, null))
                .thenReturn(false);

        assertFalse(mApi.installApp(mUriMock, null));

        verifyLauncherCall(0);
        verifyAppStatusSetting();
    }

    @Test
    public void REF_29771_UT_022_installApp_uri_installer_returns_false() {
        when(mInstallerMock.installApp(mFileMock, PACKAGE_NAME, mAnsweringMachineMock))
                .thenReturn(false);

        assertFalse(mApi.installApp(mUriMock, mAnsweringMachineMock));

        verifyLauncherCall(0);
        verifyAppStatusSetting();
    }

    @Test
    public void REF_29771_UT_023_installApp_file_nulled_file_true() {
        when(mInstallerMock.installApp(null, PACKAGE_NAME, null)).thenReturn(true);

        assertTrue(mApi.installApp(null, PACKAGE_NAME));

        verifyAppStatusSettingInitApp(PACKAGE_NAME);
    }

    @Test
    public void REF_29771_UT_024_installApp_file_nulled_file_false() {
        when(mInstallerMock.installApp(null, PACKAGE_NAME, null)).thenReturn(false);

        assertFalse(mApi.installApp(null, PACKAGE_NAME));

        verifyAppStatusSettingInitApp(PACKAGE_NAME);
    }

    @Test
    public void REF_29771_UT_025_installApp_file_nulled_package_true() {
        when(mInstallerMock.installApp(mFileMock, null, null)).thenReturn(true);

        assertTrue(mApi.installApp(mFileMock, null));

        verifyAppStatusSettingInitApp(null);
    }

    @Test
    public void REF_29771_UT_026_installApp_file_nulled_package_false() {
        when(mInstallerMock.installApp(mFileMock, null, null)).thenReturn(false);

        assertFalse(mApi.installApp(mFileMock, null));

        verifyAppStatusSettingInitApp(null);
    }

    @Test
    public void REF_29771_UT_027_installApp_file_both_args_nulled_true() {
        when(mInstallerMock.installApp(null, null, null)).thenReturn(true);

        assertTrue(mApi.installApp((File) null, (String) null));

        verifyAppStatusSettingInitApp(null);
    }

    @Test
    public void REF_29771_UT_028_installApp_file_both_args_nulled_false() {
        when(mInstallerMock.installApp(null, null, null)).thenReturn(false);

        assertFalse(mApi.installApp((File) null, (String) null));

        verifyAppStatusSettingInitApp(null);
    }

    @Test
    public void REF_29771_UT_029_installApp_file_false() {
        when(mInstallerMock.installApp(mFileMock, PACKAGE_NAME, null)).thenReturn(false);

        assertFalse(mApi.installApp(mFileMock, PACKAGE_NAME));

        verifyAppStatusSettingInitApp(PACKAGE_NAME);
    }

    @Test
    public void REF_29771_UT_030_installApp_file_true() {
        when(mInstallerMock.installApp(mFileMock, PACKAGE_NAME, null)).thenReturn(true);

        assertTrue(mApi.installApp(mFileMock, PACKAGE_NAME));

        verifyAppStatusSettingInitApp(PACKAGE_NAME);
    }

    @Test
    public void REF_29771_UT_031_isFcaApplication_sam_certified() {
        when(mAppManagerSamMock.getSamState()).thenReturn(true);
        when(mAppManagerCertVerifierMock.isCertificateValid(mFileMock)).thenReturn(true);

        assertTrue(mApi.isFcaApplication(mFileMock));
    }

    @Test
    public void REF_29771_UT_032_isFcaApplication_certified() {
        when(mAppManagerSamMock.getSamState()).thenReturn(false);
        when(mAppManagerCertVerifierMock.isCertificateValid(mFileMock)).thenReturn(true);

        assertTrue(mApi.isFcaApplication(mFileMock));
    }

    @Test
    public void REF_29771_UT_033_isFcaApplication_sam() {
        when(mAppManagerSamMock.getSamState()).thenReturn(true);
        when(mAppManagerCertVerifierMock.isCertificateValid(mFileMock)).thenReturn(false);

        assertTrue(mApi.isFcaApplication(mFileMock));
    }

    @Test
    public void REF_29771_UT_034_isFcaApplication_no_sam_no_certified() {
        when(mAppManagerSamMock.getSamState()).thenReturn(false);
        when(mAppManagerCertVerifierMock.isCertificateValid(mFileMock)).thenReturn(false);

        assertFalse(mApi.isFcaApplication(mFileMock));
    }

    @Test
    public void REF_29771_UT_035_isFcaApplication_sam_certified_nulled_file() {
        when(mAppManagerSamMock.getSamState()).thenReturn(true);
        when(mAppManagerCertVerifierMock.isCertificateValid(null)).thenReturn(true);

        assertTrue(mApi.isFcaApplication(null));
    }

    @Test
    public void REF_29771_UT_036_isFcaApplication_certified_nulled_file() {
        when(mAppManagerSamMock.getSamState()).thenReturn(false);
        when(mAppManagerCertVerifierMock.isCertificateValid(null)).thenReturn(true);

        assertTrue(mApi.isFcaApplication(null));
    }

    @Test
    public void REF_29771_UT_037_isFcaApplication_sam_nulled_file() {
        when(mAppManagerSamMock.getSamState()).thenReturn(true);
        when(mAppManagerCertVerifierMock.isCertificateValid(null)).thenReturn(false);

        assertTrue(mApi.isFcaApplication(null));
    }

    @Test
    public void REF_29771_UT_038_isFcaApplication_no_sam_no_certified_nulled_filr() {
        when(mAppManagerSamMock.getSamState()).thenReturn(false);
        when(mAppManagerCertVerifierMock.isCertificateValid(null)).thenReturn(false);

        assertFalse(mApi.isFcaApplication(null));
    }

    @Test
    public void REF_29771_UT_039_isInstallConditionsApplied_true() {
        when(mInstallConditionsMock.check(mFileMock)).thenReturn(true);

        assertTrue(mApi.isInstallConditionsApplied(mFileMock));
    }

    @Test
    public void REF_29771_UT_040_isInstallConditionsApplied_false() {
        when(mInstallConditionsMock.check(mFileMock)).thenReturn(false);

        assertFalse(mApi.isInstallConditionsApplied(mFileMock));
    }

    @Test
    public void REF_29771_UT_041_isInstallConditionsApplied_true_nulled_file() {
        when(mInstallConditionsMock.check(null)).thenReturn(true);

        assertTrue(mApi.isInstallConditionsApplied(null));
    }

    @Test
    public void REF_29771_UT_042_isInstallConditionsApplied_false_nulled_file() {
        when(mInstallConditionsMock.check(null)).thenReturn(false);

        assertFalse(mApi.isInstallConditionsApplied(null));
    }

    private void verifyAnswerForEmptyUri() {
        verify(mAnsweringMachineMock).addSession(ID_FOR_FAIL_ANSWER, PACKAGE_FOR_FAIL_ANSWER);
        verify(mAnsweringMachineMock)
                .onSessionComplete(ID_FOR_FAIL_ANSWER, STATE_INSTALL_FAILED, ERROR_NO_APPS_LISTED);
    }

    private void verifyAnswerForFileNotFound() {
        verify(mAnsweringMachineMock).addSession(ID_FOR_FAIL_ANSWER, PACKAGE_FOR_FAIL_ANSWER);
        verify(mAnsweringMachineMock)
                .onSessionComplete(ID_FOR_FAIL_ANSWER, STATE_INSTALL_FAILED, ERROR_APK_NOT_FOUND);
    }

    private void verifyAnswerForIoException() {
        verify(mAnsweringMachineMock).addSession(ID_FOR_FAIL_ANSWER, PACKAGE_FOR_FAIL_ANSWER);
        verify(mAnsweringMachineMock)
                .onSessionComplete(ID_FOR_FAIL_ANSWER, STATE_INSTALL_FAILED, ERROR_IO);
    }

    private void verifyAnswerForNulledPackage() {
        verify(mAnsweringMachineMock).addSession(ID_FOR_FAIL_ANSWER, PACKAGE_FOR_FAIL_ANSWER);
        verify(mAnsweringMachineMock)
                .onSessionComplete(ID_FOR_FAIL_ANSWER, STATE_INSTALL_FAILED, ERROR_INTENT_FAILURE);
    }

    private void verifyAppStatusSetting() {
        verify(mApplicationManagerMock).setAOTA_UPDATE(PACKAGE_NAME);
        verify(mApplicationManagerMock).addApplication(PACKAGE_NAME);
    }

    private void verifyAppStatusSettingInitApp(String packageName) {
        verify(mApplicationManagerMock).setAOTA_UPDATE(packageName);
        verify(mApplicationManagerMock).addInitApplication(packageName);
    }

    private void verifyLauncherCall(int count) {
        verify(mLauncherMock, times(count)).launchApp(PACKAGE_NAME, false);
    }

    private void verifyInstallAppUri() {
        verifyAppStatusSetting();
        verifyLauncherCall(1);
    }

    private void reinitMocksForExceptionTesting() throws IOException {
        mFileMock = mock(File.class);
        mInputStreamMock = mock(InputStream.class);
        mFileOutputStreamMock = mock(FileOutputStream.class);
        mAnsweringMachineMock = mock(AnsweringMachine.class);

        when(mInputStreamMock.read(any(byte[].class))).thenReturn(BUFFER_SIZE, NOTHING_TO_READ);
    }

}
