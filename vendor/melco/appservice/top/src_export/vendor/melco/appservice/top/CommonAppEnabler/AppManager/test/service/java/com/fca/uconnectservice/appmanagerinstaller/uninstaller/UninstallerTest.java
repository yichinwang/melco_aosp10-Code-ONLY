/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.appmanagerinstaller.uninstaller;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.content.Context;
import android.content.Intent;
import android.content.IntentSender;
import android.content.pm.PackageInstaller;
import android.content.pm.PackageManager;

import com.fca.uconnect.appmanager.AppManager;
import com.fca.uconnectservice.AppManagerConstants;
import com.fca.uconnectservice.AppManagerService;
import com.fca.uconnectservice.applicationmanager.ApplicationManager;
import com.fca.uconnectservice.appmanagerdrm.AppManagerDRM;
import com.fca.uconnectservice.appmanagerinstaller.AnsweringMachine;
import com.fca.uconnectservice.appmanagerinstaller.LocalIntentReceiver;
import com.fca.uconnectservice.log.LogUtil;
import com.fca.uconnectservice.manifestreceiverdeclaration.ManifestReceiverApi;
import com.fca.uconnectservice.packagemanagerapi.PackageManagerApi;
import com.fca.uconnectservice.saver.InstallerSaver;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

@PrepareForTest({MLog.class, Uninstaller.class, AnsweringMachine.class, ApplicationManager.class,
        PackageInstaller.class, InstallerSaver.class, PackageManagerApi.class, AppManagerDRM.class,
        AppManagerService.class, LogUtil.class})
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
        "android.content.pm.PackageInstaller"})
@RunWith(PowerMockRunner.class)
public class UninstallerTest {

    private final static int UNINSTALL_SESSION = 0;
    private final static double INIT_WORK = 0.33d;

    private final static String PACKAGE_NAME = "com.fca.uconnect.package";
    private final static String PACKAGE_NAME2 = "com.fca.uconnect.package2";

    @Mock private Context mContextMock;
    @Mock private AnsweringMachine mAnsweringMachineMock;
    @Mock private ApplicationManager mApplicationManagerMock;
    @Mock private PackageManager mPackageManagerMock;
    @Mock private PackageInstaller mPackageInstallerMock;
    @Mock private LocalIntentReceiver mLocalIntentReceiverMock;
    @Mock private InstallerSaver mInstallerSaverMock;
    @Mock private PackageManagerApi mPackageManagerApiMock;
    @Mock private IntentSender mIntentSenderMock;
    @Mock private Intent mIntentMock;
    @Mock private ManifestReceiverApi mManifestReceiverApiMock;
    @Mock private AppManagerDRM mAppManagerDrmMock;

    private Uninstaller mUninstaller;

    @Before
    public void setup() {
        mockStatic(MLog.class);
        mockStatic(AppManagerService.class);
        mockStatic(LogUtil.class);

        when(AppManagerService.getContext()).thenReturn(mContextMock);

        mUninstaller = new Uninstaller();
    }

    @Test
    public void REF_30629_UT_001_uninstallApp_success() throws Exception {
        mockApplicationManagerInstance();
        setupGetingPackageInstaller();
        setupIsAppInstalledCheck(true, true);
        setupUninstallResult(PackageInstaller.STATUS_SUCCESS);

        whenNew(ManifestReceiverApi.class).withAnyArguments().thenReturn(mManifestReceiverApiMock);

        assertTrue(mUninstaller.uninstallApp(PACKAGE_NAME, mAnsweringMachineMock));
        verifyUninstallIsSuccess(PACKAGE_NAME);
        verifyAnsweringMachineInteraction(PACKAGE_NAME, AppManager.STATE_UNINSTALL_FINISHED,
                PackageInstaller.STATUS_SUCCESS);
    }

    @Test
    public void REF_30629_UT_002_uninstallApp_failure_throwInterruptedException() throws Exception {
        mockStatic(Thread.class);

        mockApplicationManagerInstance();
        setupGetingPackageInstaller();
        setupIsAppInstalledCheck(true, true);

        whenNew(LocalIntentReceiver.class).withAnyArguments().thenReturn(mLocalIntentReceiverMock);
        when(mLocalIntentReceiverMock.getIntentSender()).thenReturn(mIntentSenderMock);

        doThrow(InterruptedException.class).when(mLocalIntentReceiverMock).getResult();

        assertFalse(mUninstaller.uninstallApp(PACKAGE_NAME, mAnsweringMachineMock));
        verifyAppInstalledButUninstallIsFailure(PACKAGE_NAME);
        verifyAnsweringMachineInteraction(PACKAGE_NAME, AppManager.STATE_UNINSTALL_FAILED,
                PackageInstaller.STATUS_FAILURE);
        verifyThreadIsInterrupted();
    }

    @Test
    public void REF_30629_UT_003_uninstallApp_failure_nullAnsweringMachine() throws Exception {
        mockApplicationManagerInstance();
        setupGetingPackageInstaller();
        setupIsAppInstalledCheck(true, true);
        setupUninstallResult(PackageInstaller.STATUS_FAILURE);

        assertFalse(mUninstaller.uninstallApp(PACKAGE_NAME, null));
        verifyAppInstalledButUninstallIsFailure(PACKAGE_NAME);
        verifyAnsweringMachineLackOfInteraction();
    }

    @Test
    public void REF_30629_UT_004_uninstallApp_fcaPermissionApk_answMachineNull() throws Exception {
        mockApplicationManagerInstance();
        setupGetingPackageInstaller();
        whenNew(LocalIntentReceiver.class).withAnyArguments().thenReturn(mLocalIntentReceiverMock);

        assertFalse(mUninstaller.uninstallApp(AppManagerConstants.FCA_PERMISSION_APK, null));
        verifyUninstallIsFailure(AppManagerConstants.FCA_PERMISSION_APK);
        verifyAnsweringMachineLackOfInteraction();
    }

    @Test
    public void REF_30629_UT_005_uninstallApp_fcaPermissionApk() throws Exception {
        mockApplicationManagerInstance();
        setupGetingPackageInstaller();
        whenNew(LocalIntentReceiver.class).withAnyArguments().thenReturn(mLocalIntentReceiverMock);

        assertFalse(mUninstaller.uninstallApp(
                AppManagerConstants.FCA_PERMISSION_APK, mAnsweringMachineMock));
        verifyUninstallIsFailure(AppManagerConstants.FCA_PERMISSION_APK);
        verifyAnsweringMachineInteraction(AppManagerConstants.FCA_PERMISSION_APK,
                AppManager.STATE_UNINSTALL_FAILED, PackageInstaller.STATUS_FAILURE_BLOCKED);
    }

    @Test
    public void REF_30629_UT_006_uninstallApp_packageNotExist_appInstalled() throws Exception {
        mockApplicationManagerInstance();
        setupGetingPackageInstaller();
        setupIsAppInstalledCheck(false, true);
        whenNew(LocalIntentReceiver.class).withAnyArguments().thenReturn(mLocalIntentReceiverMock);

        assertFalse(mUninstaller.uninstallApp(PACKAGE_NAME, null));
        verifyRemoveAppWithUndefinedPackage(PACKAGE_NAME);
        verifyAnsweringMachineLackOfInteraction();
    }

    @Test
    public void REF_30629_UT_007_uninstallApp_packageNotExist_appNotInstalled() throws Exception {
        mockApplicationManagerInstance();
        setupGetingPackageInstaller();
        setupIsAppInstalledCheck(false, false);
        whenNew(LocalIntentReceiver.class).withAnyArguments().thenReturn(mLocalIntentReceiverMock);

        assertFalse(mUninstaller.uninstallApp(PACKAGE_NAME, mAnsweringMachineMock));
        verifyNotRemoveAppWithUndefinedPackage(PACKAGE_NAME);
        verifyAnsweringMachineInteraction(PACKAGE_NAME, AppManager.STATE_UNINSTALL_FAILED,
                AppManager.ERROR_APK_NOT_FOUND);
    }

    @Test
    public void REF_30629_UT_008_uninstallAll() throws Exception {
        setupGetRstExemptyAppList(PACKAGE_NAME2);
        setupGetAllInstalledApps(PACKAGE_NAME);

        mockApplicationManagerInstance();
        setupGetingPackageInstaller();
        setupIsAppInstalledCheck(true, true);
        setupUninstallResult(PackageInstaller.STATUS_SUCCESS);

        whenNew(ManifestReceiverApi.class).withAnyArguments().thenReturn(mManifestReceiverApiMock);

        mUninstaller.uninstallAll(false);
        verifyUninstallIsSuccess(PACKAGE_NAME);
        verifyAnsweringMachineLackOfInteraction();
    }

    @Test
    public void REF_30629_UT_009_uninstallAll_rstConsidered_packagesAreDifferent()
            throws Exception {
        setupGetRstExemptyAppList(PACKAGE_NAME2);
        setupGetAllInstalledApps(PACKAGE_NAME);

        mockApplicationManagerInstance();
        setupGetingPackageInstaller();
        setupIsAppInstalledCheck(true, true);
        setupUninstallResult(PackageInstaller.STATUS_SUCCESS);

        whenNew(ManifestReceiverApi.class).withAnyArguments().thenReturn(mManifestReceiverApiMock);

        mUninstaller.uninstallAll(true);
        verifyUninstallIsSuccess(PACKAGE_NAME);
        verifyAnsweringMachineLackOfInteraction();
    }

    @Test
    public void REF_30629_UT_010_uninstallAll_rstExemptyIsEqualToAllInstalled_rstNotConsider()
            throws Exception {
        setupGetRstExemptyAppList(PACKAGE_NAME);
        setupGetAllInstalledApps(PACKAGE_NAME);

        mockApplicationManagerInstance();
        setupGetingPackageInstaller();
        setupIsAppInstalledCheck(true, true);
        setupUninstallResult(PackageInstaller.STATUS_SUCCESS);

        whenNew(ManifestReceiverApi.class).withAnyArguments().thenReturn(mManifestReceiverApiMock);

        mUninstaller.uninstallAll(false);
        verifyUninstallIsSuccess(PACKAGE_NAME);
        verifyAnsweringMachineLackOfInteraction();
    }

    @Test
    public void REF_30629_UT_011_uninstallAll_rstExemptyIsEqualToAllInstalled_rstConsider()
            throws Exception {
        setupGetRstExemptyAppList(PACKAGE_NAME);
        setupGetAllInstalledApps(PACKAGE_NAME);

        mUninstaller.uninstallAll(true);
        verifyUninstallIsFailure(PACKAGE_NAME);
        verifyAnsweringMachineLackOfInteraction();
    }

    @Test
    public void REF_30629_UT_012_uninstallAll_fcaPermissionApk() throws Exception {
        setupGetAllInstalledApps(AppManagerConstants.FCA_PERMISSION_APK);
        setupGetRstExemptyAppList(PACKAGE_NAME);

        mUninstaller.uninstallAll(false);
        verifyUninstallIsFailure(PACKAGE_NAME);
        verifyAnsweringMachineLackOfInteraction();
    }

    @Test
    public void REF_30629_UT_013_uninstallApp_failure_nonNullAnsweringMachine() throws Exception {
        mockApplicationManagerInstance();
        setupGetingPackageInstaller();
        setupIsAppInstalledCheck(true, true);
        setupUninstallResult(PackageInstaller.STATUS_FAILURE);

        assertFalse(mUninstaller.uninstallApp(PACKAGE_NAME, mAnsweringMachineMock));
        verifyAppInstalledButUninstallIsFailure(PACKAGE_NAME);
        verifyAnsweringMachineInteraction(PACKAGE_NAME, AppManager.STATE_UNINSTALL_FAILED,
                PackageInstaller.STATUS_FAILURE);
    }

    @Test
    public void REF_30629_UT_014_uninstallAll_exemptAppsListIsEmpty() throws Exception {
        setupGetRstExemptyAppListEmptyList();
        setupGetAllInstalledApps(PACKAGE_NAME);

        mockApplicationManagerInstance();
        setupGetingPackageInstaller();
        setupIsAppInstalledCheck(true, true);
        setupUninstallResult(PackageInstaller.STATUS_SUCCESS);

        whenNew(ManifestReceiverApi.class).withAnyArguments().thenReturn(mManifestReceiverApiMock);

        mUninstaller.uninstallAll(false);
        verifyUninstallIsSuccess(PACKAGE_NAME);
        verifyAnsweringMachineLackOfInteraction();
    }

    @Test
    public void REF_30629_UT_015_uninstallAll_emptyInstalledAppsMap() throws Exception {
        setupGetRstExemptyAppListEmptyList();
        setupGetAllInstalledAppsEmptyMap();

        mUninstaller.uninstallAll(false);
        verifyUninstallIsFailure(PACKAGE_NAME);
        verifyAnsweringMachineLackOfInteraction();
    }

    private void mockApplicationManagerInstance() {
        mockStatic(ApplicationManager.class);
        when(ApplicationManager.getInstance()).thenReturn(mApplicationManagerMock);
    }

    private void setupGetingPackageInstaller() {
        when(mContextMock.getPackageManager()).thenReturn(mPackageManagerMock);
        when(mPackageManagerMock.getPackageInstaller()).thenReturn(mPackageInstallerMock);
    }

    private void setupIsAppInstalledCheck(boolean isPackageExist, boolean isAppInstalled)
            throws Exception {
        whenNew(PackageManagerApi.class).withAnyArguments().thenReturn(mPackageManagerApiMock);
        whenNew(InstallerSaver.class).withAnyArguments().thenReturn(mInstallerSaverMock);

        when(mPackageManagerApiMock.isPackageExist(anyString())).thenReturn(isPackageExist);
        when(mInstallerSaverMock.isAppInstalled(anyString())).thenReturn(isAppInstalled);
    }

    private void setupUninstallResult(int res) throws Exception {
        whenNew(LocalIntentReceiver.class).withAnyArguments().thenReturn(mLocalIntentReceiverMock);

        when(mLocalIntentReceiverMock.getIntentSender()).thenReturn(mIntentSenderMock);

        when(mLocalIntentReceiverMock.getResult()).thenReturn(mIntentMock);
        when(mIntentMock.getIntExtra(PackageInstaller.EXTRA_STATUS,
                PackageInstaller.STATUS_FAILURE)).thenReturn(res);
    }

    private void setupGetRstExemptyAppList(String... packages) throws Exception {
        whenNew(AppManagerDRM.class).withAnyArguments().thenReturn(mAppManagerDrmMock);

        ArrayList<String> list = new ArrayList<>();

        for (String packageName : packages) {
            list.add(packageName);
        }

        when(mAppManagerDrmMock.getRstExemptAppList()).thenReturn(list);
    }

    private void setupGetAllInstalledApps(String... apps) throws Exception {
        whenNew(InstallerSaver.class).withAnyArguments().thenReturn(mInstallerSaverMock);

        Map<String, ?> appsMap = new HashMap<>();

        for (String app : apps) {
            appsMap.put(app, null);
        }

        when(mInstallerSaverMock.getAllInstalledAplication()).thenAnswer(
                new Answer<Map<String, ?>>() {
                    @Override
                    public Map<String, ?> answer(InvocationOnMock invocation) throws Throwable {
                        return appsMap;
                    }
        });
    }

    private void setupGetRstExemptyAppListEmptyList() throws Exception {
        whenNew(AppManagerDRM.class).withAnyArguments().thenReturn(mAppManagerDrmMock);

        when(mAppManagerDrmMock.getRstExemptAppList()).thenReturn(new ArrayList<>());
    }

    private void setupGetAllInstalledAppsEmptyMap() throws Exception {
        whenNew(InstallerSaver.class).withAnyArguments().thenReturn(mInstallerSaverMock);

        when(mInstallerSaverMock.getAllInstalledAplication()).thenAnswer(
                new Answer<Map<String, ?>>() {
                    @Override
                    public Map<String, ?> answer(InvocationOnMock invocation) throws Throwable {
                        return new HashMap<>();
                    }
        });
    }

    private void verifyUninstallIsSuccess(String packageName) {
        verify(mPackageInstallerMock).uninstall(packageName, mIntentSenderMock);
        verify(mApplicationManagerMock).removeApplication(packageName);
        verify(mInstallerSaverMock).removeApplication(packageName);
        verify(mManifestReceiverApiMock).removeEntry(packageName);
    }

    private void verifyAppInstalledButUninstallIsFailure(String packageName) {
        verify(mPackageInstallerMock).uninstall(packageName, mIntentSenderMock);
        verify(mApplicationManagerMock, never()).removeApplication(packageName);
        verify(mInstallerSaverMock, never()).removeApplication(packageName);
        verify(mManifestReceiverApiMock, never()).removeEntry(packageName);
    }

    private void verifyUninstallIsFailure(String packageName) {
        verify(mPackageInstallerMock, never()).uninstall(packageName, mIntentSenderMock);
        verify(mApplicationManagerMock, never()).removeApplication(packageName);
        verify(mInstallerSaverMock, never()).removeApplication(packageName);
        verify(mManifestReceiverApiMock, never()).removeEntry(packageName);
    }

    private void verifyRemoveAppWithUndefinedPackage(String packageName) {
        verify(mPackageInstallerMock, never()).uninstall(packageName, mIntentSenderMock);
        verify(mApplicationManagerMock).removeApplication(packageName);
        verify(mInstallerSaverMock).removeApplication(packageName);
        verify(mManifestReceiverApiMock, never()).removeEntry(packageName);
    }

    private void verifyNotRemoveAppWithUndefinedPackage(String packageName) {
        verify(mPackageInstallerMock, never()).uninstall(packageName, mIntentSenderMock);
        verify(mApplicationManagerMock).removeApplication(packageName);
        verify(mInstallerSaverMock, never()).removeApplication(packageName);
        verify(mManifestReceiverApiMock, never()).removeEntry(packageName);
    }

    private void verifyAnsweringMachineInteraction(String packageName, int state, int status) {
        InOrder orderVerifier = inOrder(mAnsweringMachineMock);

        orderVerifier.verify(mAnsweringMachineMock).addSession(UNINSTALL_SESSION, packageName);
        orderVerifier.verify(mAnsweringMachineMock).onProgressChanged(UNINSTALL_SESSION,
                AppManager.STATE_UNINSTALL_STARTED, INIT_WORK);
        orderVerifier.verify(mAnsweringMachineMock).onSessionComplete(UNINSTALL_SESSION,
                state, status);
    }

    private void verifyAnsweringMachineLackOfInteraction() {
        verify(mAnsweringMachineMock, never()).addSession(anyInt(), anyString());
        verify(mAnsweringMachineMock, never()).onProgressChanged(anyInt(), anyInt(), anyDouble());
        verify(mAnsweringMachineMock, never()).onSessionComplete(anyInt(), anyInt(), anyInt());
    }

    private void verifyThreadIsInterrupted() {
        verifyStatic(Thread.class);
        Thread.currentThread().interrupt();
    }
}
