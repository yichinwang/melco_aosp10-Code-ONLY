/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.installconditions;

import static com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.ECanArchi.ATL_H;
import static com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.ECanArchi.ATL_M;
import static com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.ECanArchi.PNET;
import static com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.ECanArchi.PNET2;
import static com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.ECanArchi.UNSUPPORTED;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.content.Context;

import com.fca.uconnectservice.AppManagerService;
import com.fca.uconnectservice.packagemanagerapi.PackageManagerApi;
import com.fca.uconnectservice.saver.AppTbmDependencySaver;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.ECanArchi;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.VehicleConfigManagerAdapter;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.requests.CompletableResponse;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

import java.io.File;
import java.util.HashSet;
import java.util.Set;

@RunWith(PowerMockRunner.class)
@PrepareForTest(fullyQualifiedNames = {
        "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
        "com.fca.uconnectservice.installconditions.InstallConditionsParser",
        "com.fca.uconnectservice.installconditions.InstallConditionsChecker",
        "com.fca.uconnectservice.installconditions.InstallConditions",
        "com.fca.uconnectservice.AppManagerService",
        "com.fca.uconnectservice.saver.AppTbmDependencySaver",
        "com.fca.uconnectservice.packagemanagerapi.PackageManagerApi",
        "com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.VehicleConfigManagerAdapter",
        "com.fca.uconnectservice.installconditions.Condition*"})
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
        "com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.VehicleConfigManagerAdapter"})
public class InstallConditionsTest {

    private VehicleConfigManagerAdapter mVcmAdapterMock = null;
    private AppTbmDependencySaver mAppTbmDependencySaverMock = null;
    private PackageManagerApi mPackageManagerApiMock = null;
    private Context mContextMock = null;
    private File mApkFile = new File("file");
    private CompletableResponse<ECanArchi> mCompletableResponseMock;

    private static final String PACKAGE = "package";
    private static final String META_DATA = "metaData";

    private Set<String> mCanArchiKeysSet = new HashSet<>();

    @Before
    public void setup() throws Exception {
        mAppTbmDependencySaverMock = mock(AppTbmDependencySaver.class);
        mPackageManagerApiMock = mock(PackageManagerApi.class);
        mContextMock = mock(Context.class);
        mVcmAdapterMock = mock(VehicleConfigManagerAdapter.class);
        mCompletableResponseMock = (CompletableResponse<ECanArchi>) mock(CompletableResponse.class);

        mockStatic(InstallConditionsParser.class);
        mockStatic(InstallConditionsChecker.class);
        mockStatic(AppManagerService.class);
        mockStatic(Condition.class);
        mockStatic(MLog.class);
        mockStatic(VehicleConfigManagerAdapter.class);

        whenNew(AppTbmDependencySaver.class).withArguments(
                any()).thenReturn(mAppTbmDependencySaverMock);
        whenNew(PackageManagerApi.class).withNoArguments().thenReturn(mPackageManagerApiMock);

        when(VehicleConfigManagerAdapter.getInstance()).thenReturn(mVcmAdapterMock);
        when(InstallConditionsChecker.isTbmRequiredForProcessedConditions()).thenReturn(true);
        when(AppManagerService.getContext()).thenReturn(mContextMock);
        when(mVcmAdapterMock.getCanArchi()).thenReturn(mCompletableResponseMock);

        mCanArchiKeysSet.add("PNET");
        mCanArchiKeysSet.add("PNET2");
        mCanArchiKeysSet.add("ATL_M");
        mCanArchiKeysSet.add("ATL_H");
        mCanArchiKeysSet.add("CUSW");
    }

    private void initEnvCheck(ECanArchi canArchiType, String metaDataFromApk,
            Set<String> archiKeySet, Set<Condition> conditions, boolean icCheckResult, String packageName) {
        when(mCompletableResponseMock.getNow()).thenReturn(canArchiType);
        when(mPackageManagerApiMock.getMetaDataFromApkFile(any(), anyString())).
                thenReturn(metaDataFromApk);
        when(InstallConditionsParser.getDefinedCanArchiKeys(anyString())).thenReturn(archiKeySet);
        when(InstallConditionsParser.parseMetaData(anyString(),
                anyString())).thenReturn(conditions);
        when(InstallConditionsChecker.check(any())).thenReturn(icCheckResult);
        when(mPackageManagerApiMock.getPackageName(any())).thenReturn(packageName);
    }

    private void verifyCheck(int numInvokeSaveTbmPresenceStatusForApp, int numInvokeParseMetaData,
            int numInvokeCheck) {
        verify(mAppTbmDependencySaverMock, times(numInvokeSaveTbmPresenceStatusForApp))
                .saveTbmPresenceStatusForApp(anyString(), anyBoolean());
        verifyStatic(InstallConditionsParser.class, times(numInvokeParseMetaData));
        InstallConditionsParser.parseMetaData(anyString(), anyString());
        verifyStatic(InstallConditionsChecker.class, times(numInvokeCheck));
        InstallConditionsChecker.check(any());
    }

    @Test
    public void REF_27108_UT_001_check_when_canArchiType_ATL_M() throws Exception {
        initEnvCheck(ATL_M, META_DATA, mCanArchiKeysSet, new HashSet<>(), true, PACKAGE);

        assertTrue(new InstallConditions().check(mApkFile));

        verifyCheck(1, 1, 1);
    }

    @Test
    public void REF_27108_UT_002_check_when_canArchiType_ATL_H() {
        initEnvCheck(ATL_H, META_DATA, mCanArchiKeysSet, new HashSet<>(), true, PACKAGE);

        assertTrue(new InstallConditions().check(mApkFile));

        verifyCheck(1, 1, 1);
    }

    @Test
    public void REF_27108_UT_003_check_when_canArchiType_PNET() {
        initEnvCheck(PNET, META_DATA, mCanArchiKeysSet, new HashSet<>(), true, PACKAGE);

        assertTrue(new InstallConditions().check(mApkFile));

        verifyCheck(1, 1, 1);
    }

    @Test
    public void REF_27108_UT_004_check_when_canArchiType_PNET2() {
        initEnvCheck(PNET2, META_DATA, mCanArchiKeysSet, new HashSet<>(), true, PACKAGE);

        assertTrue(new InstallConditions().check(mApkFile));

        verifyCheck(1, 1, 1);
    }

    @Test
    public void REF_27108_UT_005_check_when_canArchiType_unsupported() {
        initEnvCheck(UNSUPPORTED, META_DATA, mCanArchiKeysSet, new HashSet<>(), true, PACKAGE);

        assertFalse(new InstallConditions().check(mApkFile));

        verifyCheck(0, 0, 0);
    }

    @Test
    public void REF_27108_UT_006_check_when_null_meta_data() {
        initEnvCheck(ATL_M, null, mCanArchiKeysSet, new HashSet<>(), true, PACKAGE);

        assertTrue(new InstallConditions().check(mApkFile));

        verifyStatic(InstallConditionsParser.class, never());
        InstallConditionsParser.getDefinedCanArchiKeys(anyString());
        verifyCheck(1, 0, 0);
    }

    @Test
    public void REF_27108_UT_007_check_when_null_package_name() {
        initEnvCheck(ATL_M, META_DATA, mCanArchiKeysSet, new HashSet<>(), true, null);

        assertTrue(new InstallConditions().check(mApkFile));

        verifyCheck(0, 1, 1);
    }

    @Test
    public void REF_27108_UT_008_check_when_null_can_archi_key_set() {
        initEnvCheck(ATL_M, META_DATA, null, new HashSet<>(), true, PACKAGE);

        assertFalse(new InstallConditions().check(mApkFile));

        verifyCheck(0, 0, 0);
    }

    @Test
    public void REF_27108_UT_009_check_when_null_conditions() {
        initEnvCheck(ATL_M, META_DATA, mCanArchiKeysSet, null, true, PACKAGE);

        assertFalse(new InstallConditions().check(mApkFile));

        verifyCheck(0, 1, 0);
    }

    @Test
    public void REF_27108_UT_010_check_when_false_tbm_status() {
        initEnvCheck(ATL_M, META_DATA, mCanArchiKeysSet, new HashSet<>(), false, PACKAGE);

        assertFalse(new InstallConditions().check(mApkFile));

        verifyCheck(0, 1, 1);
    }

    @Test
    public void REF_27108_UT_011_is_tbm_presence_required() {
        when(mCompletableResponseMock.getNow()).thenReturn(ATL_M);
        when(mAppTbmDependencySaverMock.getTbmPresenceStatusForApp(anyString())).thenReturn(true);

        assertTrue(InstallConditions.isTbmPresenceRequired(PACKAGE));
    }

    @Test
    public void REF_27108_UT_012_check_when_emty_meta_data() {
        initEnvCheck(ATL_M, new String(), mCanArchiKeysSet, new HashSet<>(), true, PACKAGE);

        assertTrue(new InstallConditions().check(mApkFile));

        verifyStatic(InstallConditionsParser.class, never());
        InstallConditionsParser.getDefinedCanArchiKeys(anyString());
        verifyCheck(1, 0, 0);
    }

    @Test
    public void REF_27108_UT_013_canArchiType_null() {
        initEnvCheck(null, META_DATA, mCanArchiKeysSet, new HashSet<>(), true, PACKAGE);

        assertFalse(new InstallConditions().check(mApkFile));

        verifyCheck(0, 0, 0);
    }

    @Test
    public void REF_27108_UT_014_check_when_empty_can_archi_key_set() {
        initEnvCheck(ATL_M, META_DATA, new HashSet<>(), new HashSet<>(), true, PACKAGE);

        assertTrue(new InstallConditions().check(mApkFile));

        verifyCheck(1, 0, 0);
    }

}
