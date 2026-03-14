/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.launcher;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.verifyNew;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.UserHandle;

import com.fca.uconnect.appmanager.AppManager;
import com.fca.uconnectservice.AppManagerConstants;
import com.fca.uconnectservice.AppManagerSAM;
import com.fca.uconnectservice.AppManagerService;
import com.fca.uconnectservice.Utils;
import com.fca.uconnectservice.applicationmanager.ApplicationManager;
import com.fca.uconnectservice.appmanagerdrm.AppManagerDRM;
import com.fca.uconnectservice.certprovider.AppManagerCertVerifier;
import com.fca.uconnectservice.saver.InstallerSaver;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.LinkedHashSet;
import java.util.List;

@PrepareForTest(fullyQualifiedNames = {
        "com.fca.uconnectservice.*",
        "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
        "android.content.ComponentName",
        "android.content.Context",
        "android.content.Intent",
        "android.os.AsyncTask",
        "android.os.UserHandle"})
@SuppressStaticInitializationFor("com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog")
@RunWith(PowerMockRunner.class)
public class LauncherTest {

    private Launcher mLauncher = null;

    private static final String APP_PACKAGE = "com.app";
    private static final String APP_HASH = "hash";

    private static final String APP2_INSTALLED_HIGH_PRIORITY = "com.app2";
    private static final String APP2_HASH = "hash2";
    private static final String APP1_INSTALLED = "com.app1";
    private static final String APP1_HASH = "hash1";
    private static final String APP3_NOT_INSTALLED = "com.app3";

    private static final LinkedHashSet<String> mAppSequence = new LinkedHashSet<>();

    static {
        // set with sequence of app's launch
        mAppSequence.add(APP2_INSTALLED_HIGH_PRIORITY);
        mAppSequence.add(APP1_INSTALLED);
        mAppSequence.add(APP3_NOT_INSTALLED);
    }

    @Mock private Context mContextMock;
    @Mock private LaunchTask mLaunchTaskMock;
    @Mock private InstallerSaver mInstallerSaverMock;
    @Mock private AppManagerSAM mAppManagerSAMMock;
    @Mock private AppManagerDRM mAppManagerDRMMock;
    @Mock private ApplicationManager mApplicationManagerMock;
    @Mock private Intent mIntentMock;
    @Mock private ComponentName mComponentNameMock;
    @Mock private AppManagerCertVerifier mAppManagerCertVerifierMock;

    @Captor ArgumentCaptor<String> mPackageNameCaptor;

    @Before
    public void createInstance() throws Exception {
        mockStatic(AppManagerService.class);
        mockStatic(AppManagerSAM.class);
        mockStatic(ApplicationManager.class);
        mockStatic(MLog.class);
        mockStatic(Utils.class);

        when(AppManagerService.getContext()).thenReturn(mContextMock);
        whenNew(InstallerSaver.class).withAnyArguments().thenReturn(mInstallerSaverMock);
        whenNew(AppManagerDRM.class).withAnyArguments().thenReturn(mAppManagerDRMMock);
        when(AppManagerSAM.getInstance()).thenReturn(mAppManagerSAMMock);
        when(ApplicationManager.getInstance()).thenReturn(mApplicationManagerMock);
        whenNew(Intent.class).withArguments(AppManager.ACTION_AUTO_START).thenReturn(mIntentMock);
        whenNew(AppManagerCertVerifier.class).withAnyArguments()
                .thenReturn(mAppManagerCertVerifierMock);

        when(mInstallerSaverMock.isAppInstalled(APP2_INSTALLED_HIGH_PRIORITY)).thenReturn(true);
        when(mInstallerSaverMock.isAppInstalled(APP1_INSTALLED)).thenReturn(true);
        when(mInstallerSaverMock.isAppInstalled(APP3_NOT_INSTALLED)).thenReturn(false);

        when(mInstallerSaverMock.getApplicationHash(APP2_INSTALLED_HIGH_PRIORITY))
                .thenReturn(APP2_HASH);
        when(mInstallerSaverMock.getApplicationHash(APP1_INSTALLED)).thenReturn(APP1_HASH);

        when(mAppManagerDRMMock.getAppStartSequence()).thenReturn(mAppSequence);
        when(mContextMock.startForegroundServiceAsUser(eq(mIntentMock), any()))
                .thenReturn(mComponentNameMock);

        mLauncher = new Launcher();
    }

    @Test
    public void REF_30808_UT_001_objectCreation() {
        assertNotNull(mLauncher);
    }

    @Test
    public void REF_30808_UT_002_bootComleteTask() throws Exception {
        whenNew(LaunchTask.class).withNoArguments().thenReturn(mLaunchTaskMock);

        mLauncher.bootComleteTask();

        verifyNew(LaunchTask.class).withNoArguments();
        verify(mLaunchTaskMock).executeOnExecutor(AsyncTask.SERIAL_EXECUTOR);
    }

    @Test
    public void REF_30808_UT_003_LAUNCH_ALL_SAM1() {
        when(mAppManagerSAMMock.getSamState()).thenReturn(true);
        when(mAppManagerDRMMock.isAppAutoStart(anyString()))
                .thenReturn(AppManagerDRM.LAUNCH_APPLICATION);

        mLauncher.launch2ndPartyApp();

        // app2 must be launched before app1 (according to launch sequence)
        InOrder launchSequence = inOrder(mIntentMock);
        launchSequence.verify(mIntentMock).setPackage(APP2_INSTALLED_HIGH_PRIORITY);
        launchSequence.verify(mIntentMock).setPackage(APP1_INSTALLED);
        verify(mContextMock, atLeast(2))
                .startForegroundServiceAsUser(mIntentMock, UserHandle.CURRENT);
    }

    @Test
    public void REF_30808_UT_004_LAUNCH_ALL_SAM0() {
        when(mAppManagerSAMMock.getSamState()).thenReturn(false);
        when(mAppManagerDRMMock.isAppAutoStart(anyString()))
                .thenReturn(AppManagerDRM.LAUNCH_APPLICATION);
        when(Utils.apkHashMatch(anyString(), anyString())).thenReturn(true);
        when(mAppManagerCertVerifierMock.isApkCertified(anyString())).thenReturn(true);

        mLauncher.launch2ndPartyApp();

        // app2 must be launched before app1 (according to launch sequence)
        InOrder launchSequence = inOrder(mIntentMock);
        launchSequence.verify(mIntentMock).setPackage(APP2_INSTALLED_HIGH_PRIORITY);
        launchSequence.verify(mIntentMock).setPackage(APP1_INSTALLED);
        verify(mContextMock, atLeast(2))
                .startForegroundServiceAsUser(mIntentMock, UserHandle.CURRENT);
    }

    @Test
    public void REF_30808_UT_005_LAUNCH_ALL_EMPTY() {
        when(mAppManagerDRMMock.getAppStartSequence()).thenReturn(new LinkedHashSet<>());

        mLauncher.launch2ndPartyApp();

        verify(mContextMock, never()).startForegroundServiceAsUser(mIntentMock, UserHandle.CURRENT);
    }

    @Test
    public void REF_30808_UT_006_LAUNCH_SAM1() {
        String appPackageName = APP_PACKAGE;

        when(mAppManagerSAMMock.getSamState()).thenReturn(true);
        when(mAppManagerDRMMock.isAppAutoStart(appPackageName))
                .thenReturn(AppManagerDRM.LAUNCH_APPLICATION);

        mLauncher.launchApp(appPackageName, false);

        verify(mIntentMock).setPackage(appPackageName);
        verify(mContextMock).startForegroundServiceAsUser(mIntentMock, UserHandle.CURRENT);
    }

    @Test
    public void REF_30808_UT_007_LAUNCH_SAM0() {
        String appPackageName = APP_PACKAGE;
        String appHash = APP_HASH;

        when(mInstallerSaverMock.getApplicationHash(appPackageName)).thenReturn(appHash);
        when(mAppManagerSAMMock.getSamState()).thenReturn(false);
        when(mAppManagerDRMMock.isAppAutoStart(appPackageName))
                .thenReturn(AppManagerDRM.LAUNCH_APPLICATION);
        when(Utils.apkHashMatch(appPackageName, appHash)).thenReturn(true);
        when(mAppManagerCertVerifierMock.isApkCertified(appPackageName)).thenReturn(true);

        mLauncher.launchApp(appPackageName, false);

        verify(mIntentMock).setPackage(appPackageName);
        verify(mContextMock).startForegroundServiceAsUser(mIntentMock, UserHandle.CURRENT);
    }

    @Test
    public void REF_30808_UT_008_LAUNCH_SAM0_HASH_ERR() {
        String appPackageName = APP_PACKAGE;
        String appHash = APP_HASH;

        when(mInstallerSaverMock.getApplicationHash(appPackageName)).thenReturn(appHash);
        when(mAppManagerSAMMock.getSamState()).thenReturn(false);
        when(mAppManagerDRMMock.isAppAutoStart(appPackageName))
                .thenReturn(AppManagerDRM.LAUNCH_APPLICATION);
        when(Utils.apkHashMatch(appPackageName, appHash)).thenReturn(false);

        mLauncher.launchApp(appPackageName, false);

        verify(mIntentMock, never()).setPackage(appPackageName);
        verify(mContextMock, never()).startForegroundServiceAsUser(mIntentMock, UserHandle.CURRENT);
        verify(mApplicationManagerMock).setAPKHASH_ERR(appPackageName, true);
    }

    @Test
    public void REF_30808_UT_009_LAUNCH_SAM0_SIGN_ERR() {
        String appPackageName = APP_PACKAGE;
        String appHash = APP_HASH;

        when(mInstallerSaverMock.getApplicationHash(appPackageName)).thenReturn(appHash);
        when(mAppManagerSAMMock.getSamState()).thenReturn(false);
        when(mAppManagerDRMMock.isAppAutoStart(appPackageName))
                .thenReturn(AppManagerDRM.LAUNCH_APPLICATION);
        when(Utils.apkHashMatch(appPackageName, appHash)).thenReturn(true);
        when(mAppManagerCertVerifierMock.isApkCertified(appPackageName)).thenReturn(false);

        mLauncher.launchApp(appPackageName, false);

        verify(mIntentMock, never()).setPackage(appPackageName);
        verify(mContextMock, never()).startForegroundServiceAsUser(mIntentMock, UserHandle.CURRENT);
        verify(mApplicationManagerMock).setSIGNATURE_ERR(appPackageName, true);
    }

    @Test
    public void REF_30808_UT_010_LAUNCH_SAM0_RESET() {
        String appPackageName = APP_PACKAGE;
        String appHash = APP_HASH;

        when(mInstallerSaverMock.getApplicationHash(appPackageName)).thenReturn(appHash);
        when(mAppManagerSAMMock.getSamState()).thenReturn(false);
        when(mAppManagerDRMMock.isAppAutoStart(appPackageName))
                .thenReturn(AppManagerDRM.LAUNCH_APPLICATION);
        when(Utils.apkHashMatch(appPackageName, appHash)).thenReturn(true);
        when(mAppManagerCertVerifierMock.isApkCertified(appPackageName)).thenReturn(true);

        mLauncher.launchApp(appPackageName, true);

        verify(mIntentMock).setPackage(appPackageName);
        verify(mContextMock).startForegroundServiceAsUser(mIntentMock, UserHandle.CURRENT);
        verify(mApplicationManagerMock).setINITIALIZING(appPackageName, false);
    }

    @Test
    public void REF_30808_UT_011_LAUNCH_SAM0_HASH_ERR_RESET() {
        String appPackageName = APP_PACKAGE;
        String appHash = APP_HASH;

        when(mInstallerSaverMock.getApplicationHash(appPackageName)).thenReturn(appHash);
        when(mAppManagerSAMMock.getSamState()).thenReturn(false);
        when(mAppManagerDRMMock.isAppAutoStart(appPackageName))
                .thenReturn(AppManagerDRM.LAUNCH_APPLICATION);
        when(Utils.apkHashMatch(appPackageName, appHash)).thenReturn(false);

        mLauncher.launchApp(appPackageName, true);

        verify(mIntentMock, never()).setPackage(appPackageName);
        verify(mContextMock, never()).startForegroundServiceAsUser(mIntentMock, UserHandle.CURRENT);
        verify(mApplicationManagerMock).setINITIALIZING(appPackageName, false);
        verify(mApplicationManagerMock).setAPKHASH_ERR(appPackageName, true);
    }

    @Test
    public void REF_30808_UT_012_LAUNCH_SAM0_SIGN_ERR_RESET() {
        String appPackageName = APP_PACKAGE;
        String appHash = APP_HASH;

        when(mInstallerSaverMock.getApplicationHash(appPackageName)).thenReturn(appHash);
        when(mAppManagerSAMMock.getSamState()).thenReturn(false);
        when(mAppManagerDRMMock.isAppAutoStart(appPackageName))
                .thenReturn(AppManagerDRM.LAUNCH_APPLICATION);
        when(Utils.apkHashMatch(appPackageName, appHash)).thenReturn(true);
        when(mAppManagerCertVerifierMock.isApkCertified(appPackageName)).thenReturn(false);

        mLauncher.launchApp(appPackageName, true);

        verify(mIntentMock, never()).setPackage(appPackageName);
        verify(mContextMock, never()).startForegroundServiceAsUser(mIntentMock, UserHandle.CURRENT);
        verify(mApplicationManagerMock).setINITIALIZING(appPackageName, false);
        verify(mApplicationManagerMock).setSIGNATURE_ERR(appPackageName, true);
    }

    @Test
    public void REF_30808_UT_013_NOT_LAUNCH() {
        String appPackageName = APP_PACKAGE;

        when(mAppManagerDRMMock.isAppAutoStart(appPackageName))
                .thenReturn(AppManagerDRM.NOT_LAUNCH_APPLICATION);

        mLauncher.launchApp(appPackageName, false);

        verify(mIntentMock, never()).setPackage(appPackageName);
        verify(mContextMock, never()).startForegroundServiceAsUser(mIntentMock, UserHandle.CURRENT);
    }

    @Test
    public void REF_30808_UT_014_DRM_NO_RECORDS_AOTA() {
        String appPackageName = AppManagerConstants.AOTA_APK;

        when(mAppManagerDRMMock.isAppAutoStart(appPackageName))
                .thenReturn(AppManagerDRM.DRM_NO_RECORDS);

        mLauncher.launchApp(appPackageName, false);

        verify(mIntentMock, never()).setPackage(appPackageName);
        verify(mContextMock, never()).startForegroundServiceAsUser(mIntentMock, UserHandle.CURRENT);
    }

    @Test
    public void REF_30808_UT_015_DRM_NO_RECORDS_AOTA_UPDATER() {
        String appPackageName = AppManagerConstants.AOTA_UPDATER_APK;

        when(mAppManagerDRMMock.isAppAutoStart(appPackageName))
                .thenReturn(AppManagerDRM.DRM_NO_RECORDS);

        mLauncher.launchApp(appPackageName, false);

        verify(mIntentMock, never()).setPackage(appPackageName);
        verify(mContextMock, never()).startForegroundServiceAsUser(mIntentMock, UserHandle.CURRENT);
    }

    @Test
    public void REF_30808_UT_016_DRM_NO_RECORDS_TC() {
        String appPackageName = AppManagerConstants.TC_APK;

        when(mAppManagerDRMMock.isAppAutoStart(appPackageName))
                .thenReturn(AppManagerDRM.DRM_NO_RECORDS);

        mLauncher.launchApp(appPackageName, false);

        verify(mIntentMock, never()).setPackage(appPackageName);
        verify(mContextMock, never()).startForegroundServiceAsUser(mIntentMock, UserHandle.CURRENT);
    }

    @Test
    public void REF_30808_UT_017_DELAYED_QUEUE() {
        when(mAppManagerSAMMock.getSamState()).thenReturn(true);
        when(mAppManagerDRMMock.isAppAutoStart(anyString()))
                .thenReturn(AppManagerDRM.DRM_NO_RECORDS);

        mLauncher.launchApp(APP1_INSTALLED, true);
        mLauncher.launchApp(APP2_INSTALLED_HIGH_PRIORITY, true);
        mLauncher.launchApp(APP3_NOT_INSTALLED, true);

        // apps with DRM_NO_RECORDS must be added to delayed queue for launching
        // except AOTA, AOTA updater and TC (see tests above)
        verify(mIntentMock, never()).setPackage(anyString());
        verify(mContextMock, never()).startForegroundServiceAsUser(mIntentMock, UserHandle.CURRENT);

        when(mAppManagerDRMMock.isAppAutoStart(anyString()))
                .thenReturn(AppManagerDRM.LAUNCH_APPLICATION);

        mLauncher.launchDelayedApps();

        verify(mIntentMock, times(3)).setPackage(mPackageNameCaptor.capture());
        List<String> packageNames = mPackageNameCaptor.getAllValues();
        // apps must be launched from delayed queue
        assertTrue(packageNames.contains(APP1_INSTALLED));
        assertTrue(packageNames.contains(APP2_INSTALLED_HIGH_PRIORITY));
        assertTrue(packageNames.contains(APP3_NOT_INSTALLED));
        verify(mContextMock, times(3))
                .startForegroundServiceAsUser(mIntentMock, UserHandle.CURRENT);
    }

    @Test
    public void REF_30808_UT_018_LAUNCH_SECURITY_EXC() {
        String appPackageName = APP_PACKAGE;

        when(mAppManagerSAMMock.getSamState()).thenReturn(true);
        when(mAppManagerDRMMock.isAppAutoStart(appPackageName))
                .thenReturn(AppManagerDRM.LAUNCH_APPLICATION);
        when(mContextMock.startForegroundServiceAsUser(eq(mIntentMock), any()))
                .thenThrow(new SecurityException());

        mLauncher.launchApp(appPackageName, false);
    }

    @Test
    public void REF_30808_UT_019_LAUNCH_SERVICE_NULL() {
        String appPackageName = APP_PACKAGE;

        when(mAppManagerSAMMock.getSamState()).thenReturn(true);
        when(mAppManagerDRMMock.isAppAutoStart(appPackageName))
                .thenReturn(AppManagerDRM.LAUNCH_APPLICATION);
        when(mContextMock.startForegroundServiceAsUser(eq(mIntentMock), any()))
                .thenReturn(null);

        mLauncher.launchApp(appPackageName, false);

        verify(mContextMock, times(3))
                .startForegroundServiceAsUser(mIntentMock, UserHandle.CURRENT);
    }

}
