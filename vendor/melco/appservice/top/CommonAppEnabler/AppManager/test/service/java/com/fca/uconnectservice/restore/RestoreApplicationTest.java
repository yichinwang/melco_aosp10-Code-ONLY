/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.restore;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.content.Context;

import com.fca.uconnectservice.AppManagerSAM;
import com.fca.uconnectservice.AppManagerService;
import com.fca.uconnectservice.RestoreStatus;
import com.fca.uconnectservice.applicationmanager.ApplicationManager;
import com.fca.uconnectservice.appmanagerdrm.AppManagerDRM;
import com.fca.uconnectservice.appmanagerdrm.DRMProperties;
import com.fca.uconnectservice.appmanagerinstaller.installer.InstallerApi;
import com.fca.uconnectservice.appmanagerinstaller.uninstaller.Uninstaller;
import com.fca.uconnectservice.connections.AppManagerConnector;
import com.fca.uconnectservice.connections.fcacarservice.FcaCarServiceManager;
import com.fca.uconnectservice.launcher.Launcher;
import com.fca.uconnectservice.manifestreceiverdeclaration.ManifestReceiverApi;
import com.fca.uconnectservice.packagemanagerapi.PackageManagerApi;
import com.fca.uconnectservice.restore.RestoreApplication.ERestoreCause;
import com.fca.uconnectservice.saver.ConfigurationSaver;
import com.fca.uconnectservice.saver.FirstBootSaver;
import com.fca.uconnectservice.saver.InstallerSaver;
import com.fca.uconnectservice.saver.RestoreApplicationSaver;
import com.fca.uconnectservice.suspendtoram.SuspendToRamController;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.ECanArchi;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.VehicleConfigManagerAdapter;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.requests.CompletableResponse;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

import java.io.File;
import java.util.ArrayList;

@PrepareForTest(fullyQualifiedNames = {
        "android.content.Context",
        "com.fca.uconnectservice*",
        "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
@SuppressStaticInitializationFor({
        "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
        "com.fca.uconnectservice.suspendtoram.SuspendToRamController",
        "com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.VehicleConfigManagerAdapter"})
@RunWith(PowerMockRunner.class)
public class RestoreApplicationTest {

    private RestoreApplication mRestoreApplication = null;
    private ArrayList<File> mAppToInstall = null;
    private String packageName = "packageName";

    @Mock private Context mContextMock = null;
    @Mock private AppManagerConnector mAppManagerConnectorMock = null;
    @Mock private ApplicationManager mApplicationManagerMock = null;
    @Mock private VehicleConfigManagerAdapter mVcmAdapterMock = null;
    @Mock private AppManagerSAM mAppManagerSAMMock = null;
    @Mock private Launcher mLauncherMock = null;
    @Mock private FirstBootSaver mFirstBootSaverMock = null;
    @Mock private ConfigurationSaver mConfigSaverMock = null;
    @Mock private InstallerApi mInstallerApiMock = null;
    @Mock private FcaCarServiceManager mFcaCarServiceManagerMock = null;
    @Mock private DRMProperties mDRMPropertiesMock = null;
    @Mock private AppManagerDRM mAppManagerDRMMock = null;
    @Mock private PackageManagerApi mPackageManagerApiMock = null;
    @Mock private Uninstaller mUninstallerMock = null;
    @Mock private ManifestReceiverApi mManifestReceiverApiMock = null;
    @Mock private DRMProperties.GrantInfo mGrantInfoMock = null;
    @Mock private File mFileMock = null;
    @Mock private RestoreApplicationSaver mRestoreApplicationSaverMock;
    @Mock private SuspendToRamController mStrControllerMock;
    @Mock private RestoreStatus mRestoreStatusMock;
    @Mock private CompletableResponse<ECanArchi> mCompletableArchiMock;
    @Mock private InstallerSaver mInstallerSaverMock;

    @Before
    public void createInstance() throws Exception {
        mockStatic(MLog.class);
        mockStatic(AppManagerService.class);
        mockStatic(AppManagerConnector.class);
        mockStatic(ApplicationManager.class);
        mockStatic(RestoreUtils.class);
        mockStatic(AppManagerSAM.class);
        mockStatic(SuspendToRamController.class);
        mockStatic(VehicleConfigManagerAdapter.class);

        when(AppManagerService.getContext()).thenReturn(mContextMock);
        when(AppManagerConnector.getInstance()).thenReturn(mAppManagerConnectorMock);
        when(ApplicationManager.getInstance()).thenReturn(mApplicationManagerMock);
        when(AppManagerSAM.getInstance()).thenReturn(mAppManagerSAMMock);
        when(SuspendToRamController.getInstance()).thenReturn(mStrControllerMock);
        when(VehicleConfigManagerAdapter.getInstance()).thenReturn(mVcmAdapterMock);
        when(mVcmAdapterMock.getCanArchi()).thenReturn(mCompletableArchiMock);

        whenNew(Launcher.class).withNoArguments().thenReturn(mLauncherMock);
        whenNew(ConfigurationSaver.class).withArguments(mContextMock).thenReturn(mConfigSaverMock);
        whenNew(FirstBootSaver.class).withArguments(mContextMock).thenReturn(mFirstBootSaverMock);
        whenNew(InstallerApi.class).withNoArguments().thenReturn(mInstallerApiMock);
        whenNew(FcaCarServiceManager.class).withNoArguments()
                .thenReturn(mFcaCarServiceManagerMock);
        whenNew(AppManagerDRM.class).withArguments(mContextMock).thenReturn(mAppManagerDRMMock);
        whenNew(PackageManagerApi.class).withNoArguments().thenReturn(mPackageManagerApiMock);
        whenNew(Uninstaller.class).withNoArguments().thenReturn(mUninstallerMock);
        whenNew(ManifestReceiverApi.class).withNoArguments().thenReturn(mManifestReceiverApiMock);
        whenNew(RestoreApplicationSaver.class).withAnyArguments()
                .thenReturn(mRestoreApplicationSaverMock);
        whenNew(File.class).withAnyArguments().thenReturn(mFileMock);
        whenNew(RestoreStatus.class).withNoArguments().thenReturn(mRestoreStatusMock);
        whenNew(InstallerSaver.class).withAnyArguments().thenReturn(mInstallerSaverMock);

        // default setup
        mAppToInstall = new ArrayList<File>();
        mAppToInstall.add(mFileMock);
        when(mConfigSaverMock.getAllCachedLidNames()).thenReturn(new String[]{});
        when(RestoreUtils.getApkFromRepository()).thenReturn(mAppToInstall);
        when(mAppManagerDRMMock.getDRMProperties()).thenReturn(mDRMPropertiesMock);
        when(mPackageManagerApiMock.getPackageName(mFileMock)).thenReturn(packageName);
        when(mDRMPropertiesMock.appsDRMGrantInfo(packageName)).thenReturn(mGrantInfoMock);
        when(mCompletableArchiMock.isDone()).thenReturn(true);
        when(mCompletableArchiMock.getNow()).thenReturn(ECanArchi.PNET);
        when(mFcaCarServiceManagerMock.getCanArchi()).thenReturn(ECanArchi.PNET);

        mRestoreApplication = new RestoreApplication(RestoreApplication.ERestoreCause.NONE);
    }

    @Test
    public void REF_30819_UT_001_constructor() {
        assertNotNull(mRestoreApplication);
    }

    @Test
    public void REF_30819_UT_002_ERestoreCause() {
        assertEquals(ERestoreCause.COLDBOOT.toValue(), 0);
        assertEquals(ERestoreCause.RTN.toValue(), 1);
        assertEquals(ERestoreCause.NONE.toValue(), 2);

        assertEquals(ERestoreCause.fromValue(0), ERestoreCause.COLDBOOT);
        assertEquals(ERestoreCause.fromValue(1), ERestoreCause.RTN);
        assertEquals(ERestoreCause.fromValue(2), ERestoreCause.NONE);
        assertEquals(ERestoreCause.fromValue(-1), ERestoreCause.NONE);  // must be default value
    }

    @Test
    public void REF_30819_UT_004_prevSession_apkCorrupted() {
        when(mFileMock.exists()).thenReturn(true);
        when(mPackageManagerApiMock.getPackageName(mFileMock)).thenReturn(null);

        mRestoreApplication.restore();

        verify(mFileMock).delete();
    }

    @Test
    public void REF_30819_UT_005_prevSession_installed() {
        when(mFileMock.exists()).thenReturn(true);

        when(mInstallerApiMock.installApp(mFileMock, packageName)).thenReturn(true);

        mRestoreApplication.restore();

        verify(mFileMock).delete();
    }

    @Test
    public void REF_30819_UT_006_prevSession_notInstalled() {
        when(mFileMock.exists()).thenReturn(true);

        when(mInstallerApiMock.installApp(mFileMock, packageName)).thenReturn(false);

        mRestoreApplication.restore();

        verify(mFileMock).delete();
    }

    @Test
    public void REF_30819_UT_007_firstBoot_new_Install() {
        when(mPackageManagerApiMock.isPackageExist(packageName)).thenReturn(false);
        when(mInstallerSaverMock.isAppInstalled(packageName)).thenReturn(false);
        when(mFirstBootSaverMock.isFirstBoot()).thenReturn(true);
        when(mConfigSaverMock.detectConfigurationUpdate()).thenReturn(false);
        when(RestoreUtils.isDrmUpdated()).thenReturn(false);

        mRestoreApplication.restore();

        verifyInstall(packageName);
    }

    @Test
    public void REF_30819_UT_008_RTN_new_Install() {
        when(mPackageManagerApiMock.isPackageExist(packageName)).thenReturn(false);
        when(mInstallerSaverMock.isAppInstalled(packageName)).thenReturn(false);
        when(mFirstBootSaverMock.isFirstBoot()).thenReturn(false);
        when(mConfigSaverMock.detectConfigurationUpdate()).thenReturn(false);
        when(RestoreUtils.isDrmUpdated()).thenReturn(false);
        mRestoreApplication = new RestoreApplication(ERestoreCause.RTN);

        mRestoreApplication.restore();

        verifyInstall(packageName);
    }

    @Test
    public void REF_30819_UT_009_DRMUpdated_new_Install() {
        when(mPackageManagerApiMock.isPackageExist(packageName)).thenReturn(false);
        when(mInstallerSaverMock.isAppInstalled(packageName)).thenReturn(false);
        when(mFirstBootSaverMock.isFirstBoot()).thenReturn(false);
        when(mConfigSaverMock.detectConfigurationUpdate()).thenReturn(false);
        when(RestoreUtils.isDrmUpdated()).thenReturn(true);

        mRestoreApplication.restore();

        verifyInstall(packageName);
    }

    @Test
    public void REF_30819_UT_010_ProxiUpdated_new_Install() {
        when(mPackageManagerApiMock.isPackageExist(packageName)).thenReturn(false);
        when(mInstallerSaverMock.isAppInstalled(packageName)).thenReturn(false);
        when(mFirstBootSaverMock.isFirstBoot()).thenReturn(false);
        when(mConfigSaverMock.detectConfigurationUpdate()).thenReturn(true);
        when(RestoreUtils.isDrmUpdated()).thenReturn(false);

        mRestoreApplication.restore();

        verifyInstall(packageName);
    }

    @Test
    public void REF_30819_UT_011_canArchi_via_VCMA_is_not_done_uninstall() {
        when(mCompletableArchiMock.isDone()).thenReturn(false);
        when(mCompletableArchiMock.getNow()).thenReturn(null);

        mRestoreApplication.restore();

        verify(mUninstallerMock).uninstallAll(false);
    }

    @Test
    public void REF_30819_UT_012_DRMnull_Uninstall() {
        when(mPackageManagerApiMock.isPackageExist(packageName)).thenReturn(true);
        when(mInstallerSaverMock.isAppInstalled(packageName)).thenReturn(true);
        when(mAppManagerDRMMock.getDRMProperties()).thenReturn(null);

        mRestoreApplication.restore();

        verifyUninstall(packageName);
    }

    @Test
    public void REF_30819_UT_013_DRMnull_Skip() {
        when(mPackageManagerApiMock.isPackageExist(packageName)).thenReturn(false);
        when(mInstallerSaverMock.isAppInstalled(packageName)).thenReturn(false);
        when(mAppManagerDRMMock.getDRMProperties()).thenReturn(null);

        mRestoreApplication.restore();

        verifySkip(packageName);
    }

    @Test
    public void REF_30819_UT_014_DRMnotGranted_Uninstall() {
        when(mPackageManagerApiMock.isPackageExist(packageName)).thenReturn(true);
        when(mInstallerSaverMock.isAppInstalled(packageName)).thenReturn(true);
        when(mDRMPropertiesMock.appsDRMGrantInfo(packageName)).thenReturn(null);

        mRestoreApplication.restore();

        verifyUninstall(packageName);
    }

    @Test
    public void REF_30819_UT_015_DRMnotGranted_Skip() {
        when(mPackageManagerApiMock.isPackageExist(packageName)).thenReturn(false);
        when(mInstallerSaverMock.isAppInstalled(packageName)).thenReturn(false);
        when(mDRMPropertiesMock.appsDRMGrantInfo(packageName)).thenReturn(null);

        mRestoreApplication.restore();

        verifySkip(packageName);
    }

    @Test
    public void REF_30819_UT_016_DRMUpdated_old_Install() {
        when(mPackageManagerApiMock.isPackageExist(packageName)).thenReturn(true);
        when(mInstallerSaverMock.isAppInstalled(packageName)).thenReturn(true);
        when(RestoreUtils.isDrmUpdated()).thenReturn(true);
        when(mInstallerApiMock.isInstallConditionsApplied(mFileMock)).thenReturn(true);

        mRestoreApplication.restore();

        verifyInstall(packageName);
    }

    @Test
    public void REF_30819_UT_017_DRMUpdated_Uninstall() {
        when(mPackageManagerApiMock.isPackageExist(packageName)).thenReturn(true);
        when(mInstallerSaverMock.isAppInstalled(packageName)).thenReturn(true);
        when(RestoreUtils.isDrmUpdated()).thenReturn(true);
        when(mInstallerApiMock.isInstallConditionsApplied(mFileMock)).thenReturn(false);

        mRestoreApplication.restore();

        verifyUninstall(packageName);
    }

    @Test
    public void REF_30819_UT_018_ProxiUpdated_Uninstall() {
        when(RestoreUtils.isDrmUpdated()).thenReturn(false);
        when(mPackageManagerApiMock.isPackageExist(packageName)).thenReturn(true);
        when(mInstallerSaverMock.isAppInstalled(packageName)).thenReturn(true);
        when(mConfigSaverMock.detectConfigurationUpdate()).thenReturn(true);
        when(mInstallerApiMock.isInstallConditionsApplied(mFileMock)).thenReturn(false);

        mRestoreApplication.restore();

        verifyUninstall(packageName);
    }

    @Test
    public void REF_30819_UT_019_ProxiUpdated_NOP() {
        when(mPackageManagerApiMock.isPackageExist(packageName)).thenReturn(true);
        when(mInstallerSaverMock.isAppInstalled(packageName)).thenReturn(true);
        when(mConfigSaverMock.detectConfigurationUpdate()).thenReturn(true);
        when(mInstallerApiMock.isInstallConditionsApplied(mFileMock)).thenReturn(true);

        mRestoreApplication.restore();

        verifyNOP(packageName);
    }

    @Test
    public void REF_30819_UT_020_NOP() {
        when(mPackageManagerApiMock.isPackageExist(packageName)).thenReturn(true);
        when(mInstallerSaverMock.isAppInstalled(packageName)).thenReturn(true);
        when(RestoreUtils.isDrmUpdated()).thenReturn(false);
        when(mConfigSaverMock.detectConfigurationUpdate()).thenReturn(false);

        mRestoreApplication.restore();

        verifyNOP(packageName);
    }

    @Test
    public void REF_30819_UT_021_new_NotInstall() {
        when(mFirstBootSaverMock.isFirstBoot()).thenReturn(false);
        when(mConfigSaverMock.detectConfigurationUpdate()).thenReturn(false);
        when(RestoreUtils.isDrmUpdated()).thenReturn(false);
        when(mPackageManagerApiMock.isPackageExist(packageName)).thenReturn(false);
        when(mInstallerSaverMock.isAppInstalled(packageName)).thenReturn(false);

        mRestoreApplication.restore();

        verify(mInstallerApiMock, never()).installApp(mFileMock, packageName);
    }

    @Test
    public void REF_30819_UT_022_installedNotSaved_Install() {
        when(mFirstBootSaverMock.isFirstBoot()).thenReturn(false);
        when(mConfigSaverMock.detectConfigurationUpdate()).thenReturn(false);
        when(RestoreUtils.isDrmUpdated()).thenReturn(false);
        when(mPackageManagerApiMock.isPackageExist(packageName)).thenReturn(true);
        when(mInstallerSaverMock.isAppInstalled(packageName)).thenReturn(false);

        mRestoreApplication.restore();

        verifyInstall(packageName);
    }

    @Test
    public void REF_30819_UT_023_appToInstall_null() {
        when(RestoreUtils.getApkFromRepository()).thenReturn(null);

        mRestoreApplication.restore();

        // no verifications, test just must not fail due to NullPointerException
    }

    @Test
    public void REF_30819_UT_024_packageName_null() {
        when(mPackageManagerApiMock.getPackageName(mFileMock)).thenReturn(null);

        mRestoreApplication.restore();

        verifySkip();
    }

    @Test
    public void REF_30819_UT_025_canSaver_empty() {
        when(mConfigSaverMock.getAllCachedLidNames()).thenReturn(new String[]{});

        mRestoreApplication.restore();

        verify(mFirstBootSaverMock, never()).saveFirstBoot();
    }

    @Test
    public void REF_30819_UT_026_canSaver_notEmpty() {
        when(mConfigSaverMock.getAllCachedLidNames()).thenReturn(new String[]{"name"});

        mRestoreApplication.restore();

        verify(mFirstBootSaverMock).saveFirstBoot();
    }

    @Test
    public void REF_30819_UT_027_restore_interrupted_outside_the_cycle() {
        mAppToInstall.clear();
        when(mStrControllerMock.isRestoreMustBeInterrupted()).thenReturn(true);

        mRestoreApplication.restore();

        verifySkip();
    }

    @Test
    public void REF_30819_UT_028_restore_interrupted_within_the_cycle() {
        when(mStrControllerMock.isRestoreMustBeInterrupted()).thenReturn(true);

        mRestoreApplication.restore();

        verifySkip();
    }

    @Test
    public void REF_30819_UT_029_canArchi_via_CSM_is_null_uninstall() {
        when(mFcaCarServiceManagerMock.getCanArchi()).thenReturn(null);

        mRestoreApplication.restore();

        verify(mUninstallerMock).uninstallAll(false);
    }

    @Test
    public void REF_30819_UT_030_canArchi_via_CSM_and_VCMA_is_different_uninstall() {
        when(mCompletableArchiMock.getNow()).thenReturn(ECanArchi.ATL_H);

        mRestoreApplication.restore();

        verify(mUninstallerMock).uninstallAll(false);
    }

    @Test
    public void REF_30819_UT_031_prevConfigUpdated_true() {
        when(mPackageManagerApiMock.isPackageExist(packageName)).thenReturn(true);
        when(mRestoreApplicationSaverMock.getConfigUpdated()).thenReturn(true);

        mRestoreApplication.restore();

        verifyUninstall(packageName);
    }

    @Test
    public void REF_30819_UT_032_prevConfigUpdated_false() {
        when(mPackageManagerApiMock.isPackageExist(packageName)).thenReturn(true);
        when(mRestoreApplicationSaverMock.getDrmUpdated()).thenReturn(true);

        mRestoreApplication.restore();

        verifyUninstall(packageName);
    }

    private void verifyInstall(String packageName) {
        verify(mInstallerApiMock).installApp(mFileMock, packageName);
    }

    private void verifyUninstall(String packageName) {
        verify(mUninstallerMock).uninstallApp(packageName, null);
    }

    private void verifyNOP(String packageName) {
        verify(mApplicationManagerMock).addInitApplication(packageName);
        verify(mManifestReceiverApiMock).addFromManifest(mFileMock, packageName);
    }

    private void verifySkip(String packageName) {
        verify(mApplicationManagerMock, never()).addInitApplication(packageName);
        verify(mManifestReceiverApiMock, never()).addFromManifest(mFileMock, packageName);
        verify(mInstallerApiMock, never()).installApp(mFileMock, packageName);
        verify(mUninstallerMock, never()).uninstallApp(packageName, null);
    }

    private void verifySkip() {
        verify(mApplicationManagerMock, never()).addInitApplication(anyString());
        verify(mManifestReceiverApiMock, never()).addFromManifest(eq(mFileMock), anyString());
        verify(mInstallerApiMock, never()).installApp(eq(mFileMock), anyString());
        verify(mUninstallerMock, never()).uninstallApp(anyString(), eq(null));
    }
}
