/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.applicationmanager;

import static com.fca.uconnectservice.AppManagerConstants.AOTA_UPDATE;
import static com.fca.uconnectservice.AppManagerConstants.APKHASH_ERR;
import static com.fca.uconnectservice.AppManagerConstants.AVAILABLE;
import static com.fca.uconnectservice.AppManagerConstants.BUB_ERR;
import static com.fca.uconnectservice.AppManagerConstants.ECALL_ACTIVE;
import static com.fca.uconnectservice.AppManagerConstants.ECALL_ERR;
import static com.fca.uconnectservice.AppManagerConstants.GPS_ERR;
import static com.fca.uconnectservice.AppManagerConstants.INITIALIZING;
import static com.fca.uconnectservice.AppManagerConstants.IVA_APK;
import static com.fca.uconnectservice.AppManagerConstants.SIGNATURE_ERR;
import static com.fca.uconnectservice.AppManagerConstants.SYSTEM_ERR;
import static com.fca.uconnectservice.AppManagerConstants.TBM_UPDATE;
import static com.fca.uconnectservice.AppManagerConstants.WIFIHOTSPOT_APK;
import static com.fca.uconnectservice.AppManagerConstants.WIFI_ERR;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.content.Context;

import com.fca.uconnectservice.AppManagerConstants;
import com.fca.uconnectservice.AppManagerService;
import com.fca.uconnectservice.RemoteCallbacks;
import com.fca.uconnectservice.SecondAppSts;
import com.fca.uconnectservice.connections.ism.InfortaimentStateManager;
import com.fca.uconnectservice.packagemanagerapi.PackageManagerApi;
import com.fca.uconnectservice.saver.InstallerSaver;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.EWifiPresence;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.VehicleConfigManagerAdapter;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.requests.CompletableResponse;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.util.Arrays;
import java.util.HashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Stream;

@PrepareForTest({
        Application.class,
        ApplicationManager.class,
        AppManagerService.class,
        RemoteCallbacks.class,
        InstallerSaver.class,
        MLog.class,
        PackageManagerApi.class,
        InfortaimentStateManager.class,
        SecondAppSts.class,
        CompletableResponse.class,
        VehicleConfigManagerAdapter.class})
@SuppressStaticInitializationFor({
        "com.fca.uconnectservice.RemoteCallbacks",
        "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
        "com.fca.uconnectservice.SecondAppSts"})
@RunWith(PowerMockRunner.class)
public class ApplicationManagerTest {

    private static final String APP_HASH = "0123456789abcdef";

    private static final String AVAILABLE_PACKAGE_NAME = "available.package.name";

    private static final String UNAVAILABLE_PACKAGE_NAME = "unavailable.package.name";

    private static final String OTHER_AVAILABLE_PACKAGE_NAME = "other.available.package.name";

    private static final String OTHER_UNAVAILABLE_PACKAGE_NAME = "other.unavailable.package.name";

    private static final SecondAppSts[] ONE_AVAILABLE_APP =
            { mockSecondAppSts(AVAILABLE_PACKAGE_NAME, true) };

    private static final SecondAppSts[] ONE_UNAVAILABLE_APP =
            { mockSecondAppSts(UNAVAILABLE_PACKAGE_NAME, false) };

    private static final SecondAppSts[] TWO_AVAILABLE_APPS = {
            mockSecondAppSts(AVAILABLE_PACKAGE_NAME, true),
            mockSecondAppSts(OTHER_AVAILABLE_PACKAGE_NAME, true)
    };

    private static final SecondAppSts[] TWO_UNAVAILABLE_APPS = {
            mockSecondAppSts(UNAVAILABLE_PACKAGE_NAME, false),
            mockSecondAppSts(OTHER_UNAVAILABLE_PACKAGE_NAME, false)
    };

    private static final SecondAppSts[] TWO_APPS_APPS_WITH_DIFF_STS = {
        mockSecondAppSts(UNAVAILABLE_PACKAGE_NAME, false),
        mockSecondAppSts(AVAILABLE_PACKAGE_NAME, true)
    };

    private static final SecondAppSts[] NO_APPS = {};

    private static final SecondAppSts[] NOTHING_SENT = { mockSecondAppSts("12345", false) };

    // these codes are set using setSMTHG(boolean) methods
    private final static int[] PKG_DEPENDENT_STATUS_CODES =
            { WIFI_ERR, SYSTEM_ERR, ECALL_ERR, ECALL_ACTIVE, TBM_UPDATE };

    // these codes are set using setSMTHG(package) methods
    private final static int[] PKG_INDEPENDENT_STATUS_CODES =
            { SIGNATURE_ERR, APKHASH_ERR, INITIALIZING, AOTA_UPDATE };

    @Mock private InstallerSaver mInstallerSaverMock;

    @Mock private Context mContextMock;

    @Mock private RemoteCallbacks mRemoteCallbacksMock;

    @Mock private PackageManagerApi mPackageManagerApiMock;

    @Mock private InfortaimentStateManager mIsmMock;

    @Mock private CompletableResponse<EWifiPresence> mWiFiResponseMock;

    private VehicleConfigManagerAdapter mVcmaMock;

    private CompletableResponse.IPostponedResult<EWifiPresence> mWifiPresencePostponedCb;

    private SecondAppSts[] mNotifiedStatuses;

    private ApplicationManager mApplicationManager;

    @Before
    public void before() throws Exception {
        mockStatic(AppManagerService.class);
        mockStatic(RemoteCallbacks.class);
        mockStatic(MLog.class);
        mockStatic(VehicleConfigManagerAdapter.class);

        mVcmaMock = mock(VehicleConfigManagerAdapter.class);

        when(AppManagerService.getContext()).thenReturn(mContextMock);
        when(RemoteCallbacks.getInstance()).thenReturn(mRemoteCallbacksMock);
        when(VehicleConfigManagerAdapter.getInstance()).thenReturn(mVcmaMock);
        when(mVcmaMock.getWifiPresence()).thenReturn(mWiFiResponseMock);
        whenNew(InstallerSaver.class).withArguments(mContextMock).thenReturn(mInstallerSaverMock);
        whenNew(PackageManagerApi.class).withNoArguments().thenReturn(mPackageManagerApiMock);
        whenNew(InfortaimentStateManager.class).withNoArguments().thenReturn(mIsmMock);

        whenNew(SecondAppSts.class).withArguments(anyString(), anyBoolean())
                .then(inv -> {
                    return mockSecondAppSts(
                        inv.getArgument(0, String.class), inv.getArgument(1, Boolean.class));
                });

        // catch the sendToSubscribers result
        doAnswer(inv -> {
            mNotifiedStatuses = inv.getArgument(0, SecondAppSts[].class);
            return null;
        }).when(mRemoteCallbacksMock).sendAppStatuses(any(SecondAppSts[].class));
        mNotifiedStatuses = NOTHING_SENT;

        // catch the mWifiPresencePostponedCb callback
        doAnswer(inv -> {
            mWifiPresencePostponedCb = inv.getArgument(0);
            return null;
        }).when(mWiFiResponseMock).getPostponed(any());
        mWifiPresencePostponedCb = null;

        mApplicationManager = instanceOfApplicationManager();
    }

    @Test
    public void REF_30260_UT_001_init_not_empty_cache() throws Exception {
        setupApplicationMock(UNAVAILABLE_PACKAGE_NAME);
        setupSavedApps(UNAVAILABLE_PACKAGE_NAME);
        setupApplicationExists(UNAVAILABLE_PACKAGE_NAME);

        mApplicationManager.init();

        verifySentToSubscribers(ONE_UNAVAILABLE_APP);
        verifyBinaryStatusSet(UNAVAILABLE_PACKAGE_NAME, INITIALIZING);
    }

    @Test
    public void REF_30260_UT_002_init_empty_cache() {
        mApplicationManager.init();

        verify(mRemoteCallbacksMock, never()).sendAppStatuses(any());
    }

    @Test
    public void REF_30260_UT_003_init_already_initialized() throws Exception {
        setupApplicationMock(UNAVAILABLE_PACKAGE_NAME);
        setupSavedApps(UNAVAILABLE_PACKAGE_NAME);
        setupApplicationExists(UNAVAILABLE_PACKAGE_NAME);

        mApplicationManager.init();

        verify(mRemoteCallbacksMock, times(1)).sendAppStatuses(any());
        verifyBinaryStatusSet(UNAVAILABLE_PACKAGE_NAME, INITIALIZING);

        mApplicationManager.init();

        verify(mRemoteCallbacksMock, times(1)).sendAppStatuses(any());
        verifyBinaryStatusSet(UNAVAILABLE_PACKAGE_NAME, INITIALIZING);
    }

    @Test
    public void REF_30260_UT_004_initEmptyList() {
        mApplicationManager.initEmptyList();

        verifySentToSubscribers(NO_APPS);
    }

    @Test
    public void REF_30260_UT_005_addInitApplication_iva_valet_off() throws Exception {
        setupApplicationMock(IVA_APK);
        setupApplicationExists(IVA_APK);

        mApplicationManager.addInitApplication(IVA_APK);
        // valet mode is turned off by default

        verifySentToSubscribers(new SecondAppSts[] {mockSecondAppSts(IVA_APK, false)});
        verifyBinaryStatusSet(IVA_APK, INITIALIZING);
    }

    @Test
    public void REF_30260_UT_006_addInitApplication_iva_valet_on() throws Exception {
        setupApplicationMock(IVA_APK);
        setupApplicationExists(IVA_APK);

        mApplicationManager.setValetMode(true);
        mApplicationManager.addInitApplication(IVA_APK);

        verifySentToSubscribers(NO_APPS);
    }

    @Test
    public void REF_30260_UT_007_addInitApplication_valet_on() throws Exception {
        setupApplicationMock(UNAVAILABLE_PACKAGE_NAME);
        setupApplicationExists(UNAVAILABLE_PACKAGE_NAME);

        mApplicationManager.setValetMode(true);
        mApplicationManager.addInitApplication(UNAVAILABLE_PACKAGE_NAME);

        verifySentToSubscribers(ONE_UNAVAILABLE_APP);
        verifyBinaryStatusSet(UNAVAILABLE_PACKAGE_NAME, INITIALIZING);
    }

    @Test
    public void REF_30260_UT_008_addInitApplication_valet_off() throws Exception {
        setupApplicationMock(UNAVAILABLE_PACKAGE_NAME);
        setupApplicationExists(UNAVAILABLE_PACKAGE_NAME);

        // valet mode is turned off by default
        mApplicationManager.addInitApplication(UNAVAILABLE_PACKAGE_NAME);

        verifySentToSubscribers(ONE_UNAVAILABLE_APP);
        verifyBinaryStatusSet(UNAVAILABLE_PACKAGE_NAME, INITIALIZING);
    }

    @Test
    public void REF_30260_UT_009_addInitApplication_already_existed_app() throws Exception {
        setupApplicationMock(UNAVAILABLE_PACKAGE_NAME);
        setupApplicationExists(UNAVAILABLE_PACKAGE_NAME);

        // first call sends ONE_UNAVAILABLE_APP
        mApplicationManager.addInitApplication(UNAVAILABLE_PACKAGE_NAME);
        // second call sends empty arr + ONE_UNAVAILABLE_APP
        mApplicationManager.addInitApplication(UNAVAILABLE_PACKAGE_NAME);

        verifySentToSubscribers(ONE_UNAVAILABLE_APP);
        verifyBinaryStatusSet(UNAVAILABLE_PACKAGE_NAME, INITIALIZING);
    }

    @Test
    public void REF_30260_UT_010_addInitApplication_app_is_not_installed() throws Exception {
        setupApplicationMock(UNAVAILABLE_PACKAGE_NAME);

        mApplicationManager.addInitApplication(UNAVAILABLE_PACKAGE_NAME);

        verify(mRemoteCallbacksMock, never()).sendAppStatuses(any());
    }

    @Test
    public void REF_30260_UT_011_addInitApplication_iva_valet_off() throws Exception {
        setupApplicationMock(IVA_APK);
        setupApplicationExists(IVA_APK);

        mApplicationManager.addApplication(IVA_APK);
        // valet mode is turned off by default

        verifySentToSubscribers(new SecondAppSts[] {mockSecondAppSts(IVA_APK, true)});
        verifyBinaryStatusSet(IVA_APK, AVAILABLE);
    }

    @Test
    public void REF_30260_UT_012_addInitApplication_iva_valet_on() throws Exception {
        setupApplicationMock(IVA_APK);
        setupApplicationExists(IVA_APK);

        mApplicationManager.setValetMode(true);
        mApplicationManager.addApplication(IVA_APK);

        verifySentToSubscribers(NO_APPS);
    }

    @Test
    public void REF_30260_UT_013_addInitApplication_valet_on() throws Exception {
        setupApplicationMock(AVAILABLE_PACKAGE_NAME);
        setupApplicationExists(AVAILABLE_PACKAGE_NAME);

        mApplicationManager.setValetMode(true);
        mApplicationManager.addApplication(AVAILABLE_PACKAGE_NAME);

        verifySentToSubscribers(ONE_AVAILABLE_APP);
        verifyBinaryStatusSet(AVAILABLE_PACKAGE_NAME, AVAILABLE);
    }

    @Test
    public void REF_30260_UT_014_addInitApplication_valet_off() throws Exception {
        setupApplicationMock(AVAILABLE_PACKAGE_NAME);
        setupApplicationExists(AVAILABLE_PACKAGE_NAME);

        // valet mode is turned off by default
        mApplicationManager.addApplication(AVAILABLE_PACKAGE_NAME);

        verifySentToSubscribers(ONE_AVAILABLE_APP);
        verifyBinaryStatusSet(AVAILABLE_PACKAGE_NAME, AVAILABLE);
    }

    @Test
    public void REF_30260_UT_015_addInitApplication_already_existed_app() throws Exception {
        setupApplicationMock(AVAILABLE_PACKAGE_NAME);
        setupApplicationExists(AVAILABLE_PACKAGE_NAME);

        mApplicationManager.addApplication(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(AVAILABLE_PACKAGE_NAME);

        verifySentToSubscribers(ONE_AVAILABLE_APP);
        verifyBinaryStatusSet(AVAILABLE_PACKAGE_NAME, AVAILABLE);
    }

    @Test
    public void REF_30260_UT_016_addApplication_app_is_not_installed() throws Exception {
        setupApplicationMock(AVAILABLE_PACKAGE_NAME);

        mApplicationManager.addApplication(AVAILABLE_PACKAGE_NAME);

        verify(mRemoteCallbacksMock, never()).sendAppStatuses(any());
    }

    @Test
    public void REF_30260_UT_017_removeApplication_empty_data() {
        mApplicationManager.removeApplication(AVAILABLE_PACKAGE_NAME);

        verifySentToSubscribers(NO_APPS);
    }

    @Test
    public void REF_30260_UT_018_removeApplication() throws Exception {
        setupApplicationMock(AVAILABLE_PACKAGE_NAME);
        setupApplicationExists(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(AVAILABLE_PACKAGE_NAME);

        mApplicationManager.removeApplication(AVAILABLE_PACKAGE_NAME);

        verifySentToSubscribers(NO_APPS);
    }

    @Test
    public void REF_30260_UT_019_removeApplication_not_empty_data_after_removal() throws Exception {
        setupApplicationMock(AVAILABLE_PACKAGE_NAME, UNAVAILABLE_PACKAGE_NAME);
        setupApplicationExists(AVAILABLE_PACKAGE_NAME, UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(UNAVAILABLE_PACKAGE_NAME);

        mApplicationManager.removeApplication(UNAVAILABLE_PACKAGE_NAME);

        verifySentToSubscribers(ONE_AVAILABLE_APP);
        verifyBinaryStatusSet(AVAILABLE_PACKAGE_NAME, AVAILABLE);
    }

    @Test
    public void REF_30260_UT_020_removeApplications() {
        mApplicationManager.removeAllApplications();

        verifySentToSubscribers(NO_APPS);
    }

    @Test
    public void REF_30260_UT_021_removeApplications_not_empty_data() throws Exception {
        setupApplicationMock(AVAILABLE_PACKAGE_NAME, UNAVAILABLE_PACKAGE_NAME);
        setupApplicationExists(AVAILABLE_PACKAGE_NAME, UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(UNAVAILABLE_PACKAGE_NAME);

        mApplicationManager.removeAllApplications();

        verifySentToSubscribers(NO_APPS);
    }

    @Test
    public void REF_30260_UT_022_setAOTA_UPDATE() throws Exception {
        setupApplicationMock(UNAVAILABLE_PACKAGE_NAME);
        setupApplicationExists(UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(UNAVAILABLE_PACKAGE_NAME);

        mApplicationManager.setAOTA_UPDATE(UNAVAILABLE_PACKAGE_NAME);

        verifySentToSubscribers(ONE_UNAVAILABLE_APP);
        verifyBinaryStatusSet(UNAVAILABLE_PACKAGE_NAME, AOTA_UPDATE);
    }

    @Test
    public void REF_30260_UT_023_setAOTA_UPDATE_empty_data() {
        mApplicationManager.setAOTA_UPDATE(UNAVAILABLE_PACKAGE_NAME);

        verifySentToSubscribers(NOTHING_SENT);
    }

    @Test
    public void REF_30260_UT_024_setAOTA_UPDATE_no_target_app() throws Exception {
        setupApplicationMock(AVAILABLE_PACKAGE_NAME);
        setupApplicationExists(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(AVAILABLE_PACKAGE_NAME); // sends ONE_AVAILABLE_APP

        mApplicationManager.setAOTA_UPDATE(UNAVAILABLE_PACKAGE_NAME);

        verifySentToSubscribers(ONE_AVAILABLE_APP);
        verifyBinaryStatusSet(AVAILABLE_PACKAGE_NAME, AVAILABLE);
    }

    @Test
    public void REF_30260_UT_025_setTBMupdate_true() throws Exception {
        setupTbmApplicationMock(UNAVAILABLE_PACKAGE_NAME);
        setupApplicationExists(UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(UNAVAILABLE_PACKAGE_NAME);

        mApplicationManager.setTBMupdate(true);

        verifySentToSubscribers(ONE_UNAVAILABLE_APP);
        verifyBinaryStatusSet(UNAVAILABLE_PACKAGE_NAME, TBM_UPDATE);
    }

    @Test
    public void REF_30260_UT_026_setTBMupdate_false() throws Exception {
        setupTbmApplicationMock(AVAILABLE_PACKAGE_NAME);
        setupApplicationExists(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.setTBMupdate(true);

        mApplicationManager.setTBMupdate(false);

        verifySentToSubscribers(ONE_AVAILABLE_APP);
        verifyBinaryStatusSet(AVAILABLE_PACKAGE_NAME, AVAILABLE);
    }

    @Test
    public void REF_30260_UT_027_setTBMupdate_true_no_target_app() throws Exception {
        setupApplicationMock(AVAILABLE_PACKAGE_NAME);
        setupApplicationExists(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(AVAILABLE_PACKAGE_NAME); // sends ONE_AVAILABLE_APP

        mApplicationManager.setTBMupdate(true);

        verifySentToSubscribers(ONE_AVAILABLE_APP);
        verifyBinaryStatusSet(AVAILABLE_PACKAGE_NAME, AVAILABLE);
    }

    @Test
    public void REF_30260_UT_028_setTBMupdate_true_not_changed() throws Exception {
        setupTbmApplicationMock(UNAVAILABLE_PACKAGE_NAME);
        setupApplicationExists(UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.setTBMupdate(true);

        mApplicationManager.setTBMupdate(true);

        verifySentToSubscribers(ONE_UNAVAILABLE_APP);
        verifyBinaryStatusSet(UNAVAILABLE_PACKAGE_NAME, TBM_UPDATE);
    }

    @Test
    public void REF_30260_UT_029_setTBMupdate_false_not_changed() throws Exception {
        setupTbmApplicationMock(AVAILABLE_PACKAGE_NAME);
        setupApplicationExists(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.setTBMupdate(false);

        mApplicationManager.setTBMupdate(false);

        verifySentToSubscribers(ONE_AVAILABLE_APP);
        verifyBinaryStatusSet(AVAILABLE_PACKAGE_NAME, AVAILABLE);
    }

    @Test
    public void REF_30260_UT_030_setTBMupdate_true_other_bits_unchanged() throws Exception {
        setupTbmApplicationMock(UNAVAILABLE_PACKAGE_NAME);
        setupApplicationExists(UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(UNAVAILABLE_PACKAGE_NAME);
        setStatusCodes(APKHASH_ERR | SIGNATURE_ERR, UNAVAILABLE_PACKAGE_NAME);

        mApplicationManager.setTBMupdate(true);

        verifySentToSubscribers(ONE_UNAVAILABLE_APP);
        verifyBinaryStatusSet(UNAVAILABLE_PACKAGE_NAME, TBM_UPDATE | APKHASH_ERR | SIGNATURE_ERR);
    }

    @Test
    public void REF_30260_UT_031_setTBMupdate_false_other_bits_unchanged() throws Exception {
        setupTbmApplicationMock(UNAVAILABLE_PACKAGE_NAME);
        setupApplicationExists(UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(UNAVAILABLE_PACKAGE_NAME);
        setStatusCodes(APKHASH_ERR | SIGNATURE_ERR, UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.setTBMupdate(true);

        mApplicationManager.setTBMupdate(false);

        verifySentToSubscribers(ONE_UNAVAILABLE_APP);
        verifyBinaryStatusSet(UNAVAILABLE_PACKAGE_NAME, APKHASH_ERR | SIGNATURE_ERR);
    }

    @Test
    public void REF_30260_UT_032_setTBMupdate_true_several_tbm_apps() throws Exception {
        setupTbmApplicationMock(UNAVAILABLE_PACKAGE_NAME, OTHER_UNAVAILABLE_PACKAGE_NAME);
        setupApplicationExists(UNAVAILABLE_PACKAGE_NAME, OTHER_UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(OTHER_UNAVAILABLE_PACKAGE_NAME);

        mApplicationManager.setTBMupdate(true);

        verifySentToSubscribers(TWO_UNAVAILABLE_APPS);
        verifyBinaryStatusSet(UNAVAILABLE_PACKAGE_NAME, TBM_UPDATE);
        verifyBinaryStatusSet(OTHER_UNAVAILABLE_PACKAGE_NAME, TBM_UPDATE);
    }

    @Test
    public void REF_30260_UT_033_setTBMupdate_false_several_tbm_apps() throws Exception {
        setupTbmApplicationMock(AVAILABLE_PACKAGE_NAME, OTHER_AVAILABLE_PACKAGE_NAME);
        setupApplicationExists(AVAILABLE_PACKAGE_NAME, OTHER_AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(OTHER_AVAILABLE_PACKAGE_NAME);
        mApplicationManager.setTBMupdate(true);

        mApplicationManager.setTBMupdate(false);

        verifySentToSubscribers(TWO_AVAILABLE_APPS);
        verifyBinaryStatusSet(AVAILABLE_PACKAGE_NAME, AVAILABLE);
        verifyBinaryStatusSet(OTHER_AVAILABLE_PACKAGE_NAME, AVAILABLE);
    }

    @Test
    public void REF_30260_UT_034_setTBMupdate_true_several_apps_one_tbm() throws Exception {
        setupTbmApplicationMock(UNAVAILABLE_PACKAGE_NAME);
        setupApplicationMock(AVAILABLE_PACKAGE_NAME);
        setupApplicationExists(UNAVAILABLE_PACKAGE_NAME, AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(AVAILABLE_PACKAGE_NAME);

        mApplicationManager.setTBMupdate(true);

        verifySentToSubscribers(TWO_APPS_APPS_WITH_DIFF_STS);
        verifyBinaryStatusSet(UNAVAILABLE_PACKAGE_NAME, TBM_UPDATE);
        verifyBinaryStatusSet(AVAILABLE_PACKAGE_NAME, AVAILABLE);
    }

    @Test
    public void REF_30260_UT_035_setTBMupdate_false_no_target_app() throws Exception {
        setupApplicationMock(AVAILABLE_PACKAGE_NAME);
        setupApplicationExists(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.setTBMupdate(true);

        mApplicationManager.setTBMupdate(false);

        verifySentToSubscribers(ONE_AVAILABLE_APP);
        verifyBinaryStatusSet(AVAILABLE_PACKAGE_NAME, AVAILABLE);
    }

    @Test
    public void REF_30260_UT_036_setTBMupdate_true_empty_data() {
        mApplicationManager.setTBMupdate(true);

        verifySentToSubscribers(NOTHING_SENT);
    }

    @Test
    public void REF_30260_UT_037_setTBMupdate_false_empty_data() {
        mApplicationManager.setTBMupdate(true);

        mApplicationManager.setTBMupdate(false);

        verifySentToSubscribers(NOTHING_SENT);
    }

    @Test
    public void REF_30260_UT_038_setTBMupdate_false_several_apps_one_tbm() throws Exception {
        setupTbmApplicationMock(OTHER_AVAILABLE_PACKAGE_NAME);
        setupApplicationMock(AVAILABLE_PACKAGE_NAME);
        setupApplicationExists(OTHER_AVAILABLE_PACKAGE_NAME, AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(OTHER_AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.setTBMupdate(true);

        mApplicationManager.setTBMupdate(false);

        verifySentToSubscribers(TWO_AVAILABLE_APPS);
        verifyBinaryStatusSet(OTHER_AVAILABLE_PACKAGE_NAME, AVAILABLE);
        verifyBinaryStatusSet(AVAILABLE_PACKAGE_NAME, AVAILABLE);
    }

    @Test
    public void REF_30260_UT_039_setWIFI_ERR_true() throws Exception {
        when(mWiFiResponseMock.getNow()).thenReturn(EWifiPresence.PRESENT);
        setupApplicationMock(WIFIHOTSPOT_APK);
        setupApplicationExists(WIFIHOTSPOT_APK);
        mApplicationManager.addApplication(WIFIHOTSPOT_APK);

        mApplicationManager.setWIFI_ERR(true);

        verifySentToSubscribers(mockSecondAppSts(WIFIHOTSPOT_APK, false));
        verifyBinaryStatusSet(WIFIHOTSPOT_APK, WIFI_ERR);
    }

    @Test
    public void REF_30260_UT_040_setWIFI_ERR_false() throws Exception {
        when(mWiFiResponseMock.getNow()).thenReturn(EWifiPresence.PRESENT);
        setupApplicationMock(WIFIHOTSPOT_APK);
        setupApplicationExists(WIFIHOTSPOT_APK);
        mApplicationManager.addApplication(WIFIHOTSPOT_APK);
        mApplicationManager.setWIFI_ERR(true);

        mApplicationManager.setWIFI_ERR(false);

        verifySentToSubscribers(mockSecondAppSts(WIFIHOTSPOT_APK, true));
        verifyBinaryStatusSet(WIFIHOTSPOT_APK, AVAILABLE);
    }

    @Test
    public void REF_30260_UT_041_setWIFI_ERR_true_no_target_app() throws Exception {
        when(mWiFiResponseMock.getNow()).thenReturn(EWifiPresence.PRESENT);
        setupApplicationMock(AVAILABLE_PACKAGE_NAME);
        setupApplicationExists(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(AVAILABLE_PACKAGE_NAME);

        mApplicationManager.setWIFI_ERR(true);

        verifySentToSubscribers(ONE_AVAILABLE_APP);
        verifyBinaryStatusSet(AVAILABLE_PACKAGE_NAME, AVAILABLE);
    }

    @Test
    public void REF_30260_UT_042_setWIFI_ERR_false_no_target_app() throws Exception {
        when(mWiFiResponseMock.getNow()).thenReturn(EWifiPresence.PRESENT);
        setupApplicationMock(AVAILABLE_PACKAGE_NAME);
        setupApplicationExists(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.setWIFI_ERR(true);

        mApplicationManager.setWIFI_ERR(false);

        verifySentToSubscribers(ONE_AVAILABLE_APP);
        verifyBinaryStatusSet(AVAILABLE_PACKAGE_NAME, AVAILABLE);
    }

    @Test
    public void REF_30260_UT_043_setWIFI_ERR_true_not_changed() throws Exception {
        setupTbmApplicationMock(WIFIHOTSPOT_APK);
        setupApplicationExists(WIFIHOTSPOT_APK);
        mApplicationManager.addApplication(WIFIHOTSPOT_APK);
        mApplicationManager.setWIFI_ERR(true);

        mApplicationManager.setWIFI_ERR(true);

        verifySentToSubscribers(mockSecondAppSts(WIFIHOTSPOT_APK, false));
        verifyBinaryStatusSet(WIFIHOTSPOT_APK, WIFI_ERR);
    }

    @Test
    public void REF_30260_UT_044_setWIFI_ERR_false_not_changed() throws Exception {
        setupTbmApplicationMock(WIFIHOTSPOT_APK);
        setupApplicationExists(WIFIHOTSPOT_APK);
        mApplicationManager.addApplication(WIFIHOTSPOT_APK);
        mApplicationManager.setWIFI_ERR(false);

        mApplicationManager.setWIFI_ERR(false);

        verifySentToSubscribers(mockSecondAppSts(WIFIHOTSPOT_APK, true));
        verifyBinaryStatusSet(WIFIHOTSPOT_APK, AVAILABLE);
    }

    @Test
    public void REF_30260_UT_045_setWIFI_ERR_true_other_bits_unchanged() throws Exception {
        setupTbmApplicationMock(WIFIHOTSPOT_APK);
        setupApplicationExists(WIFIHOTSPOT_APK);
        mApplicationManager.addApplication(WIFIHOTSPOT_APK);
        setStatusCodes(APKHASH_ERR | SIGNATURE_ERR, WIFIHOTSPOT_APK);

        mApplicationManager.setWIFI_ERR(true);

        verifySentToSubscribers(mockSecondAppSts(WIFIHOTSPOT_APK, false));
        verifyBinaryStatusSet(WIFIHOTSPOT_APK, WIFI_ERR | APKHASH_ERR | SIGNATURE_ERR);
    }

    @Test
    public void REF_30260_UT_046_setWIFI_ERR_false_other_bits_unchanged() throws Exception {
        setupTbmApplicationMock(WIFIHOTSPOT_APK);
        setupApplicationExists(WIFIHOTSPOT_APK);
        mApplicationManager.addApplication(WIFIHOTSPOT_APK);
        setStatusCodes(APKHASH_ERR | SIGNATURE_ERR, WIFIHOTSPOT_APK);
        mApplicationManager.setWIFI_ERR(true);

        mApplicationManager.setWIFI_ERR(false);

        verifySentToSubscribers(mockSecondAppSts(WIFIHOTSPOT_APK, false));
        verifyBinaryStatusSet(WIFIHOTSPOT_APK, APKHASH_ERR | SIGNATURE_ERR);
    }

    @Test
    public void REF_30260_UT_047_setWIFI_ERR_true_empty_data() {
        when(mWiFiResponseMock.getNow()).thenReturn(EWifiPresence.PRESENT);

        mApplicationManager.setWIFI_ERR(true);

        verifySentToSubscribers(NOTHING_SENT);
    }

    @Test
    public void REF_30260_UT_048_setWIFI_ERR_false_empty_data() {
        when(mWiFiResponseMock.getNow()).thenReturn(EWifiPresence.PRESENT);
        mApplicationManager.setWIFI_ERR(false);

        mApplicationManager.setWIFI_ERR(true);

        verifySentToSubscribers(NOTHING_SENT);
    }

    @Test
    public void REF_30260_UT_049_setWIFI_ERR_true_nulled_response() throws Exception {
        when(mWiFiResponseMock.getNow()).thenReturn(null);
        setupApplicationMock(WIFIHOTSPOT_APK);
        setupApplicationExists(WIFIHOTSPOT_APK);
        mApplicationManager.addApplication(WIFIHOTSPOT_APK);

        mApplicationManager.setWIFI_ERR(true);

        verifySentToSubscribers(mockSecondAppSts(WIFIHOTSPOT_APK, false));
        verifyBinaryStatusSet(WIFIHOTSPOT_APK, WIFI_ERR);
    }

    @Test
    public void REF_30260_UT_050_setWIFI_ERR_false_nulled_response() throws Exception {
        when(mWiFiResponseMock.getNow()).thenReturn(null);
        setupApplicationMock(WIFIHOTSPOT_APK);
        setupApplicationExists(WIFIHOTSPOT_APK);
        mApplicationManager.addApplication(WIFIHOTSPOT_APK);
        mApplicationManager.setWIFI_ERR(true);

        mApplicationManager.setWIFI_ERR(false);

        verifySentToSubscribers(mockSecondAppSts(WIFIHOTSPOT_APK, true));
        verifyBinaryStatusSet(WIFIHOTSPOT_APK, AVAILABLE);
    }

    @Test
    public void REF_30260_UT_051_setWIFI_ERR_true_wifi_not_present() throws Exception {
        when(mWiFiResponseMock.getNow()).thenReturn(EWifiPresence.NOT_PRESENT);
        setupApplicationMock(WIFIHOTSPOT_APK);
        setupApplicationExists(WIFIHOTSPOT_APK);
        mApplicationManager.addApplication(WIFIHOTSPOT_APK);

        mApplicationManager.setWIFI_ERR(true);

        verifySentToSubscribers(mockSecondAppSts(WIFIHOTSPOT_APK, false));
        verifyBinaryStatusSet(WIFIHOTSPOT_APK, WIFI_ERR);
    }

    @Test
    public void REF_30260_UT_052_setWIFI_ERR_false_wifi_not_present() throws Exception {
        when(mWiFiResponseMock.getNow()).thenReturn(EWifiPresence.NOT_PRESENT);
        setupApplicationMock(WIFIHOTSPOT_APK);
        setupApplicationExists(WIFIHOTSPOT_APK);
        mApplicationManager.addApplication(WIFIHOTSPOT_APK);
        mApplicationManager.setWIFI_ERR(true);

        mApplicationManager.setWIFI_ERR(false);

        verifySentToSubscribers(mockSecondAppSts(WIFIHOTSPOT_APK, false));
        verifyBinaryStatusSet(WIFIHOTSPOT_APK, WIFI_ERR);
    }

    @Test
    public void REF_30260_UT_053_setSYSTEM_ERR_true() throws Exception {
        setupTbmApplicationMock(UNAVAILABLE_PACKAGE_NAME);
        setupApplicationExists(UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(UNAVAILABLE_PACKAGE_NAME);

        mApplicationManager.setSYSTEM_ERR(true);

        verifySentToSubscribers(ONE_UNAVAILABLE_APP);
        verifyBinaryStatusSet(UNAVAILABLE_PACKAGE_NAME, SYSTEM_ERR);
    }

    @Test
    public void REF_30260_UT_054_setSYSTEM_ERR_false() throws Exception {
        setupTbmApplicationMock(AVAILABLE_PACKAGE_NAME);
        setupApplicationExists(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.setSYSTEM_ERR(true);

        mApplicationManager.setSYSTEM_ERR(false);

        verifySentToSubscribers(ONE_AVAILABLE_APP);
        verifyBinaryStatusSet(AVAILABLE_PACKAGE_NAME, AVAILABLE);
    }

    @Test
    public void REF_30260_UT_055_setSYSTEM_ERR_true_no_target_app() throws Exception {
        setupApplicationMock(AVAILABLE_PACKAGE_NAME);
        setupApplicationExists(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(AVAILABLE_PACKAGE_NAME); // sends ONE_AVAILABLE_APP

        mApplicationManager.setSYSTEM_ERR(true);

        verifySentToSubscribers(ONE_AVAILABLE_APP);
        verifyBinaryStatusSet(AVAILABLE_PACKAGE_NAME, AVAILABLE);
    }

    @Test
    public void REF_30260_UT_056_setSYSTEM_ERR_true_not_changed() throws Exception {
        setupTbmApplicationMock(UNAVAILABLE_PACKAGE_NAME);
        setupApplicationExists(UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.setSYSTEM_ERR(true);

        mApplicationManager.setSYSTEM_ERR(true);

        verifySentToSubscribers(ONE_UNAVAILABLE_APP);
        verifyBinaryStatusSet(UNAVAILABLE_PACKAGE_NAME, SYSTEM_ERR);
    }

    @Test
    public void REF_30260_UT_057_setSYSTEM_ERR_false_not_changed() throws Exception {
        setupTbmApplicationMock(AVAILABLE_PACKAGE_NAME);
        setupApplicationExists(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.setSYSTEM_ERR(false);

        mApplicationManager.setSYSTEM_ERR(false);

        verifySentToSubscribers(ONE_AVAILABLE_APP);
        verifyBinaryStatusSet(AVAILABLE_PACKAGE_NAME, AVAILABLE);
    }

    @Test
    public void REF_30260_UT_058_setSYSTEM_ERR_true_other_bits_unchanged() throws Exception {
        setupTbmApplicationMock(UNAVAILABLE_PACKAGE_NAME);
        setupApplicationExists(UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(UNAVAILABLE_PACKAGE_NAME);
        setStatusCodes(APKHASH_ERR | SIGNATURE_ERR, UNAVAILABLE_PACKAGE_NAME);

        mApplicationManager.setSYSTEM_ERR(true);

        verifySentToSubscribers(ONE_UNAVAILABLE_APP);
        verifyBinaryStatusSet(UNAVAILABLE_PACKAGE_NAME, SYSTEM_ERR | APKHASH_ERR | SIGNATURE_ERR);
    }

    @Test
    public void REF_30260_UT_059_setSYSTEM_ERR_false_other_bits_unchanged() throws Exception {
        setupTbmApplicationMock(UNAVAILABLE_PACKAGE_NAME);
        setupApplicationExists(UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(UNAVAILABLE_PACKAGE_NAME);
        setStatusCodes(APKHASH_ERR | SIGNATURE_ERR, UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.setSYSTEM_ERR(true);

        mApplicationManager.setSYSTEM_ERR(false);

        verifySentToSubscribers(ONE_UNAVAILABLE_APP);
        verifyBinaryStatusSet(UNAVAILABLE_PACKAGE_NAME, APKHASH_ERR | SIGNATURE_ERR);
    }

    @Test
    public void REF_30260_UT_060_setSYSTEM_ERR_true_several_tbm_apps() throws Exception {
        setupTbmApplicationMock(UNAVAILABLE_PACKAGE_NAME, OTHER_UNAVAILABLE_PACKAGE_NAME);
        setupApplicationExists(UNAVAILABLE_PACKAGE_NAME, OTHER_UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(OTHER_UNAVAILABLE_PACKAGE_NAME);

        mApplicationManager.setSYSTEM_ERR(true);

        verifySentToSubscribers(TWO_UNAVAILABLE_APPS);
        verifyBinaryStatusSet(UNAVAILABLE_PACKAGE_NAME, SYSTEM_ERR);
        verifyBinaryStatusSet(OTHER_UNAVAILABLE_PACKAGE_NAME, SYSTEM_ERR);
    }

    @Test
    public void REF_30260_UT_061_setSYSTEM_ERR_false_several_tbm_apps() throws Exception {
        setupTbmApplicationMock(AVAILABLE_PACKAGE_NAME, OTHER_AVAILABLE_PACKAGE_NAME);
        setupApplicationExists(AVAILABLE_PACKAGE_NAME, OTHER_AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(OTHER_AVAILABLE_PACKAGE_NAME);
        mApplicationManager.setSYSTEM_ERR(true);

        mApplicationManager.setSYSTEM_ERR(false);

        verifySentToSubscribers(TWO_AVAILABLE_APPS);
        verifyBinaryStatusSet(AVAILABLE_PACKAGE_NAME, AVAILABLE);
        verifyBinaryStatusSet(OTHER_AVAILABLE_PACKAGE_NAME, AVAILABLE);
    }

    @Test
    public void REF_30260_UT_062_setSYSTEM_ERR_true_several_apps_one_tbm() throws Exception {
        setupTbmApplicationMock(UNAVAILABLE_PACKAGE_NAME);
        setupApplicationMock(AVAILABLE_PACKAGE_NAME);
        setupApplicationExists(UNAVAILABLE_PACKAGE_NAME, AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(AVAILABLE_PACKAGE_NAME);

        mApplicationManager.setSYSTEM_ERR(true);

        verifySentToSubscribers(TWO_APPS_APPS_WITH_DIFF_STS);
        verifyBinaryStatusSet(UNAVAILABLE_PACKAGE_NAME, SYSTEM_ERR);
        verifyBinaryStatusSet(AVAILABLE_PACKAGE_NAME, AVAILABLE);
    }

    @Test
    public void REF_30260_UT_063_setSYSTEM_ERR_false_no_target_app() throws Exception {
        setupApplicationMock(AVAILABLE_PACKAGE_NAME);
        setupApplicationExists(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.setSYSTEM_ERR(true);

        mApplicationManager.setSYSTEM_ERR(false);

        verifySentToSubscribers(ONE_AVAILABLE_APP);
        verifyBinaryStatusSet(AVAILABLE_PACKAGE_NAME, AVAILABLE);
    }

    @Test
    public void REF_30260_UT_064_setSYSTEM_ERR_true_empty_data() {
        mApplicationManager.setSYSTEM_ERR(true);

        verifySentToSubscribers(NOTHING_SENT);
    }

    @Test
    public void REF_30260_UT_065_setSYSTEM_ERR_false_empty_data() {
        mApplicationManager.setSYSTEM_ERR(true);

        mApplicationManager.setSYSTEM_ERR(false);

        verifySentToSubscribers(NOTHING_SENT);
    }

    @Test
    public void REF_30260_UT_066_setSYSTEM_ERR_false_several_apps_one_tbm() throws Exception {
        setupTbmApplicationMock(OTHER_AVAILABLE_PACKAGE_NAME);
        setupApplicationMock(AVAILABLE_PACKAGE_NAME);
        setupApplicationExists(OTHER_AVAILABLE_PACKAGE_NAME, AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(OTHER_AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.setSYSTEM_ERR(true);

        mApplicationManager.setSYSTEM_ERR(false);

        verifySentToSubscribers(TWO_AVAILABLE_APPS);
        verifyBinaryStatusSet(OTHER_AVAILABLE_PACKAGE_NAME, AVAILABLE);
        verifyBinaryStatusSet(AVAILABLE_PACKAGE_NAME, AVAILABLE);
    }

    @Test
    public void REF_30260_UT_067_setECALL_ERR_true() throws Exception {
        setupErrCallerApplicationMock(UNAVAILABLE_PACKAGE_NAME);
        setupApplicationExists(UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(UNAVAILABLE_PACKAGE_NAME);

        mApplicationManager.setECALL_ERR(true);

        verifySentToSubscribers(ONE_UNAVAILABLE_APP);
        verifyBinaryStatusSet(UNAVAILABLE_PACKAGE_NAME, ECALL_ERR);
    }

    @Test
    public void REF_30260_UT_068_setECALL_ERR_false() throws Exception {
        setupErrCallerApplicationMock(AVAILABLE_PACKAGE_NAME);
        setupApplicationExists(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.setECALL_ERR(true);

        mApplicationManager.setECALL_ERR(false);

        verifySentToSubscribers(ONE_AVAILABLE_APP);
        verifyBinaryStatusSet(AVAILABLE_PACKAGE_NAME, AVAILABLE);
    }

    @Test
    public void REF_30260_UT_069_setECALL_ERR_true_no_target_app() throws Exception {
        setupApplicationMock(AVAILABLE_PACKAGE_NAME);
        setupApplicationExists(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(AVAILABLE_PACKAGE_NAME); // sends ONE_AVAILABLE_APP

        mApplicationManager.setECALL_ERR(true);

        verifySentToSubscribers(ONE_AVAILABLE_APP);
        verifyBinaryStatusSet(AVAILABLE_PACKAGE_NAME, AVAILABLE);
    }

    @Test
    public void REF_30260_UT_070_setECALL_ERR_true_not_changed() throws Exception {
        setupErrCallerApplicationMock(UNAVAILABLE_PACKAGE_NAME);
        setupApplicationExists(UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.setECALL_ERR(true);

        mApplicationManager.setECALL_ERR(true);

        verifySentToSubscribers(ONE_UNAVAILABLE_APP);
        verifyBinaryStatusSet(UNAVAILABLE_PACKAGE_NAME, ECALL_ERR);
    }

    @Test
    public void REF_30260_UT_071_setECALL_ERR_false_not_changed() throws Exception {
        setupErrCallerApplicationMock(AVAILABLE_PACKAGE_NAME);
        setupApplicationExists(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.setECALL_ERR(false);

        mApplicationManager.setECALL_ERR(false);

        verifySentToSubscribers(ONE_AVAILABLE_APP);
        verifyBinaryStatusSet(AVAILABLE_PACKAGE_NAME, AVAILABLE);
    }

    @Test
    public void REF_30260_UT_072_setECALL_ERR_true_other_bits_unchanged() throws Exception {
        setupErrCallerApplicationMock(UNAVAILABLE_PACKAGE_NAME);
        setupApplicationExists(UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(UNAVAILABLE_PACKAGE_NAME);
        setStatusCodes(APKHASH_ERR | SIGNATURE_ERR, UNAVAILABLE_PACKAGE_NAME);

        mApplicationManager.setECALL_ERR(true);

        verifySentToSubscribers(ONE_UNAVAILABLE_APP);
        verifyBinaryStatusSet(UNAVAILABLE_PACKAGE_NAME, ECALL_ERR | APKHASH_ERR | SIGNATURE_ERR);
    }

    @Test
    public void REF_30260_UT_073_setECALL_ERR_false_other_bits_unchanged() throws Exception {
        setupErrCallerApplicationMock(UNAVAILABLE_PACKAGE_NAME);
        setupApplicationExists(UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(UNAVAILABLE_PACKAGE_NAME);
        setStatusCodes(APKHASH_ERR | SIGNATURE_ERR, UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.setECALL_ERR(true);

        mApplicationManager.setECALL_ERR(false);

        verifySentToSubscribers(ONE_UNAVAILABLE_APP);
        verifyBinaryStatusSet(UNAVAILABLE_PACKAGE_NAME, APKHASH_ERR | SIGNATURE_ERR);
    }

    @Test
    public void REF_30260_UT_074_setECALL_ERR_true_several_errCaller_apps() throws Exception {
        setupErrCallerApplicationMock(UNAVAILABLE_PACKAGE_NAME, OTHER_UNAVAILABLE_PACKAGE_NAME);
        setupApplicationExists(UNAVAILABLE_PACKAGE_NAME, OTHER_UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(OTHER_UNAVAILABLE_PACKAGE_NAME);

        mApplicationManager.setECALL_ERR(true);

        verifySentToSubscribers(TWO_UNAVAILABLE_APPS);
        verifyBinaryStatusSet(UNAVAILABLE_PACKAGE_NAME, ECALL_ERR);
        verifyBinaryStatusSet(OTHER_UNAVAILABLE_PACKAGE_NAME, ECALL_ERR);
    }

    @Test
    public void REF_30260_UT_075_setECALL_ERR_false_several_errCaller_apps() throws Exception {
        setupErrCallerApplicationMock(AVAILABLE_PACKAGE_NAME, OTHER_AVAILABLE_PACKAGE_NAME);
        setupApplicationExists(AVAILABLE_PACKAGE_NAME, OTHER_AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(OTHER_AVAILABLE_PACKAGE_NAME);
        mApplicationManager.setECALL_ERR(true);

        mApplicationManager.setECALL_ERR(false);

        verifySentToSubscribers(TWO_AVAILABLE_APPS);
        verifyBinaryStatusSet(AVAILABLE_PACKAGE_NAME, AVAILABLE);
        verifyBinaryStatusSet(OTHER_AVAILABLE_PACKAGE_NAME, AVAILABLE);
    }

    @Test
    public void REF_30260_UT_076_setECALL_ERR_true_several_apps_one_errCaller() throws Exception {
        setupErrCallerApplicationMock(UNAVAILABLE_PACKAGE_NAME);
        setupApplicationMock(AVAILABLE_PACKAGE_NAME);
        setupApplicationExists(UNAVAILABLE_PACKAGE_NAME, AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(AVAILABLE_PACKAGE_NAME);

        mApplicationManager.setECALL_ERR(true);

        verifySentToSubscribers(TWO_APPS_APPS_WITH_DIFF_STS);
        verifyBinaryStatusSet(UNAVAILABLE_PACKAGE_NAME, ECALL_ERR);
        verifyBinaryStatusSet(AVAILABLE_PACKAGE_NAME, AVAILABLE);
    }

    @Test
    public void REF_30260_UT_077_setECALL_ERR_false_no_target_app() throws Exception {
        setupApplicationMock(AVAILABLE_PACKAGE_NAME);
        setupApplicationExists(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.setECALL_ERR(true);

        mApplicationManager.setECALL_ERR(false);

        verifySentToSubscribers(ONE_AVAILABLE_APP);
        verifyBinaryStatusSet(AVAILABLE_PACKAGE_NAME, AVAILABLE);
    }

    @Test
    public void REF_30260_UT_078_setECALL_ERR_true_empty_data() {
        mApplicationManager.setECALL_ERR(true);

        verifySentToSubscribers(NOTHING_SENT);
    }

    @Test
    public void REF_30260_UT_079_setECALL_ERR_false_empty_data() {
        mApplicationManager.setECALL_ERR(true);

        mApplicationManager.setECALL_ERR(false);

        verifySentToSubscribers(NOTHING_SENT);
    }

    @Test
    public void REF_30260_UT_080_setECALL_ERR_false_several_apps_one_errCaller() throws Exception {
        setupErrCallerApplicationMock(OTHER_AVAILABLE_PACKAGE_NAME);
        setupApplicationMock(AVAILABLE_PACKAGE_NAME);
        setupApplicationExists(OTHER_AVAILABLE_PACKAGE_NAME, AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(OTHER_AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.setECALL_ERR(true);

        mApplicationManager.setECALL_ERR(false);

        verifySentToSubscribers(TWO_AVAILABLE_APPS);
        verifyBinaryStatusSet(OTHER_AVAILABLE_PACKAGE_NAME, AVAILABLE);
        verifyBinaryStatusSet(AVAILABLE_PACKAGE_NAME, AVAILABLE);
    }

    @Test
    public void REF_30260_UT_081_setECALL_ACTIVE_true() throws Exception {
        setupECallerApplicationMock(UNAVAILABLE_PACKAGE_NAME);
        setupApplicationExists(UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(UNAVAILABLE_PACKAGE_NAME);

        mApplicationManager.setECALL_ACTIVE(true);

        verifySentToSubscribers(ONE_UNAVAILABLE_APP);
        verifyBinaryStatusSet(UNAVAILABLE_PACKAGE_NAME, ECALL_ACTIVE);
    }

    @Test
    public void REF_30260_UT_082_setECALL_ACTIVE_false() throws Exception {
        setupECallerApplicationMock(AVAILABLE_PACKAGE_NAME);
        setupApplicationExists(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.setECALL_ACTIVE(true);

        mApplicationManager.setECALL_ACTIVE(false);

        verifySentToSubscribers(ONE_AVAILABLE_APP);
        verifyBinaryStatusSet(AVAILABLE_PACKAGE_NAME, AVAILABLE);
    }

    @Test
    public void REF_30260_UT_083_setECALL_ACTIVE_true_no_target_app() throws Exception {
        setupApplicationMock(AVAILABLE_PACKAGE_NAME);
        setupApplicationExists(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(AVAILABLE_PACKAGE_NAME); // sends ONE_AVAILABLE_APP

        mApplicationManager.setECALL_ACTIVE(true);

        verifySentToSubscribers(ONE_AVAILABLE_APP);
        verifyBinaryStatusSet(AVAILABLE_PACKAGE_NAME, AVAILABLE);
    }

    @Test
    public void REF_30260_UT_084_setECALL_ACTIVE_true_not_changed() throws Exception {
        setupECallerApplicationMock(UNAVAILABLE_PACKAGE_NAME);
        setupApplicationExists(UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.setECALL_ACTIVE(true);

        mApplicationManager.setECALL_ACTIVE(true);

        verifySentToSubscribers(ONE_UNAVAILABLE_APP);
        verifyBinaryStatusSet(UNAVAILABLE_PACKAGE_NAME, ECALL_ACTIVE);
    }

    @Test
    public void REF_30260_UT_085_setECALL_ACTIVE_false_not_changed() throws Exception {
        setupECallerApplicationMock(AVAILABLE_PACKAGE_NAME);
        setupApplicationExists(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.setECALL_ACTIVE(false);

        mApplicationManager.setECALL_ACTIVE(false);

        verifySentToSubscribers(ONE_AVAILABLE_APP);
        verifyBinaryStatusSet(AVAILABLE_PACKAGE_NAME, AVAILABLE);
    }

    @Test
    public void REF_30260_UT_086_setECALL_ACTIVE_true_other_bits_unchanged() throws Exception {
        setupECallerApplicationMock(UNAVAILABLE_PACKAGE_NAME);
        setupApplicationExists(UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(UNAVAILABLE_PACKAGE_NAME);
        setStatusCodes(APKHASH_ERR | SIGNATURE_ERR, UNAVAILABLE_PACKAGE_NAME);

        mApplicationManager.setECALL_ACTIVE(true);

        verifySentToSubscribers(ONE_UNAVAILABLE_APP);
        verifyBinaryStatusSet(UNAVAILABLE_PACKAGE_NAME, ECALL_ACTIVE | APKHASH_ERR | SIGNATURE_ERR);
    }

    @Test
    public void REF_30260_UT_087_setECALL_ACTIVE_false_other_bits_unchanged() throws Exception {
        setupECallerApplicationMock(UNAVAILABLE_PACKAGE_NAME);
        setupApplicationExists(UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(UNAVAILABLE_PACKAGE_NAME);
        setStatusCodes(APKHASH_ERR | SIGNATURE_ERR, UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.setECALL_ACTIVE(true);

        mApplicationManager.setECALL_ACTIVE(false);

        verifySentToSubscribers(ONE_UNAVAILABLE_APP);
        verifyBinaryStatusSet(UNAVAILABLE_PACKAGE_NAME, APKHASH_ERR | SIGNATURE_ERR);
    }

    @Test
    public void REF_30260_UT_088_setECALL_ACTIVE_true_several_eCaller_apps() throws Exception {
        setupECallerApplicationMock(UNAVAILABLE_PACKAGE_NAME, OTHER_UNAVAILABLE_PACKAGE_NAME);
        setupApplicationExists(UNAVAILABLE_PACKAGE_NAME, OTHER_UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(OTHER_UNAVAILABLE_PACKAGE_NAME);

        mApplicationManager.setECALL_ACTIVE(true);

        verifySentToSubscribers(TWO_UNAVAILABLE_APPS);
        verifyBinaryStatusSet(UNAVAILABLE_PACKAGE_NAME, ECALL_ACTIVE);
        verifyBinaryStatusSet(OTHER_UNAVAILABLE_PACKAGE_NAME, ECALL_ACTIVE);
    }

    @Test
    public void REF_30260_UT_089_setECALL_ACTIVE_false_several_eCaller_apps() throws Exception {
        setupECallerApplicationMock(AVAILABLE_PACKAGE_NAME, OTHER_AVAILABLE_PACKAGE_NAME);
        setupApplicationExists(AVAILABLE_PACKAGE_NAME, OTHER_AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(OTHER_AVAILABLE_PACKAGE_NAME);
        mApplicationManager.setECALL_ACTIVE(true);

        mApplicationManager.setECALL_ACTIVE(false);

        verifySentToSubscribers(TWO_AVAILABLE_APPS);
        verifyBinaryStatusSet(AVAILABLE_PACKAGE_NAME, AVAILABLE);
        verifyBinaryStatusSet(OTHER_AVAILABLE_PACKAGE_NAME, AVAILABLE);
    }

    @Test
    public void REF_30260_UT_090_setECALL_ACTIVE_true_several_apps_one_eCaller() throws Exception {
        setupECallerApplicationMock(UNAVAILABLE_PACKAGE_NAME);
        setupApplicationMock(AVAILABLE_PACKAGE_NAME);
        setupApplicationExists(UNAVAILABLE_PACKAGE_NAME, AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(AVAILABLE_PACKAGE_NAME);

        mApplicationManager.setECALL_ACTIVE(true);

        verifySentToSubscribers(TWO_APPS_APPS_WITH_DIFF_STS);
        verifyBinaryStatusSet(UNAVAILABLE_PACKAGE_NAME, ECALL_ACTIVE);
        verifyBinaryStatusSet(AVAILABLE_PACKAGE_NAME, AVAILABLE);
    }

    @Test
    public void REF_30260_UT_091_setECALL_ACTIVE_false_no_target_app() throws Exception {
        setupApplicationMock(AVAILABLE_PACKAGE_NAME);
        setupApplicationExists(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.setECALL_ACTIVE(true);

        mApplicationManager.setECALL_ACTIVE(false);

        verifySentToSubscribers(ONE_AVAILABLE_APP);
        verifyBinaryStatusSet(AVAILABLE_PACKAGE_NAME, AVAILABLE);
    }

    @Test
    public void REF_30260_UT_092_setECALL_ACTIVE_true_empty_data() {
        mApplicationManager.setECALL_ACTIVE(true);

        verifySentToSubscribers(NOTHING_SENT);
    }

    @Test
    public void REF_30260_UT_093_setECALL_ACTIVE_false_empty_data() {
        mApplicationManager.setECALL_ACTIVE(true);

        mApplicationManager.setECALL_ACTIVE(false);

        verifySentToSubscribers(NOTHING_SENT);
    }

    @Test
    public void REF_30260_UT_094_setECALL_ACTIVE_false_several_apps_one_eCaller() throws Exception {
        setupECallerApplicationMock(OTHER_AVAILABLE_PACKAGE_NAME);
        setupApplicationMock(AVAILABLE_PACKAGE_NAME);
        setupApplicationExists(OTHER_AVAILABLE_PACKAGE_NAME, AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(OTHER_AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.setECALL_ACTIVE(true);

        mApplicationManager.setECALL_ACTIVE(false);

        verifySentToSubscribers(TWO_AVAILABLE_APPS);
        verifyBinaryStatusSet(OTHER_AVAILABLE_PACKAGE_NAME, AVAILABLE);
        verifyBinaryStatusSet(AVAILABLE_PACKAGE_NAME, AVAILABLE);
    }

    @Test
    public void REF_30260_UT_095_setINITIALIZING_true() throws Exception {
        setupApplicationMock(UNAVAILABLE_PACKAGE_NAME);
        setupApplicationExists(UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(UNAVAILABLE_PACKAGE_NAME);

        mApplicationManager.setINITIALIZING(UNAVAILABLE_PACKAGE_NAME, true);

        verifySentToSubscribers(ONE_UNAVAILABLE_APP);
        verifyBinaryStatusSet(UNAVAILABLE_PACKAGE_NAME, INITIALIZING);
    }

    @Test
    public void REF_30260_UT_096_setINITIALIZING_false() throws Exception {
        setupApplicationMock(AVAILABLE_PACKAGE_NAME);
        setupApplicationExists(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.setINITIALIZING(AVAILABLE_PACKAGE_NAME, true);

        mApplicationManager.setINITIALIZING(AVAILABLE_PACKAGE_NAME, false);

        verifySentToSubscribers(ONE_AVAILABLE_APP);
        verifyBinaryStatusSet(AVAILABLE_PACKAGE_NAME, AVAILABLE);
    }

    @Test
    public void REF_30260_UT_097_setINITIALIZING_true_no_target_app() throws Exception {
        setupApplicationMock(AVAILABLE_PACKAGE_NAME, UNAVAILABLE_PACKAGE_NAME);
        setupApplicationExists(AVAILABLE_PACKAGE_NAME, UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(AVAILABLE_PACKAGE_NAME); // sends ONE_AVAILABLE_APP

        mApplicationManager.setINITIALIZING(UNAVAILABLE_PACKAGE_NAME, true);

        verifySentToSubscribers(ONE_AVAILABLE_APP);
        verifyBinaryStatusSet(AVAILABLE_PACKAGE_NAME, AVAILABLE);
    }

    @Test
    public void REF_30260_UT_098_setINITIALIZING_true_not_changed() throws Exception {
        setupApplicationMock(UNAVAILABLE_PACKAGE_NAME);
        setupApplicationExists(UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.setINITIALIZING(UNAVAILABLE_PACKAGE_NAME, true);

        mApplicationManager.setINITIALIZING(UNAVAILABLE_PACKAGE_NAME, true);

        verifySentToSubscribers(ONE_UNAVAILABLE_APP);
        verifyBinaryStatusSet(UNAVAILABLE_PACKAGE_NAME, INITIALIZING);
    }

    @Test
    public void REF_30260_UT_099_setINITIALIZING_false_not_changed() throws Exception {
        setupApplicationMock(AVAILABLE_PACKAGE_NAME);
        setupApplicationExists(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.setINITIALIZING(AVAILABLE_PACKAGE_NAME, false);

        mApplicationManager.setINITIALIZING(AVAILABLE_PACKAGE_NAME, false);

        verifySentToSubscribers(ONE_AVAILABLE_APP);
        verifyBinaryStatusSet(AVAILABLE_PACKAGE_NAME, AVAILABLE);
    }

    @Test
    public void REF_30260_UT_100_setINITIALIZING_true_other_bits_unchanged() throws Exception {
        setupApplicationMock(UNAVAILABLE_PACKAGE_NAME);
        setupApplicationExists(UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(UNAVAILABLE_PACKAGE_NAME);
        setStatusCodes(APKHASH_ERR | SIGNATURE_ERR, UNAVAILABLE_PACKAGE_NAME);

        mApplicationManager.setINITIALIZING(UNAVAILABLE_PACKAGE_NAME, true);

        verifySentToSubscribers(ONE_UNAVAILABLE_APP);
        verifyBinaryStatusSet(UNAVAILABLE_PACKAGE_NAME, INITIALIZING | APKHASH_ERR | SIGNATURE_ERR);
    }

    @Test
    public void REF_30260_UT_101_setINITIALIZING_false_other_bits_unchanged() throws Exception {
        setupApplicationMock(UNAVAILABLE_PACKAGE_NAME);
        setupApplicationExists(UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(UNAVAILABLE_PACKAGE_NAME);
        setStatusCodes(APKHASH_ERR | SIGNATURE_ERR, UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.setINITIALIZING(UNAVAILABLE_PACKAGE_NAME, true);

        mApplicationManager.setINITIALIZING(UNAVAILABLE_PACKAGE_NAME, false);

        verifySentToSubscribers(ONE_UNAVAILABLE_APP);
        verifyBinaryStatusSet(UNAVAILABLE_PACKAGE_NAME, APKHASH_ERR | SIGNATURE_ERR);
    }

    @Test
    public void REF_30260_UT_102_setINITIALIZING_true_several_apps() throws Exception {
        setupApplicationMock(UNAVAILABLE_PACKAGE_NAME, OTHER_UNAVAILABLE_PACKAGE_NAME);
        setupApplicationExists(UNAVAILABLE_PACKAGE_NAME, OTHER_UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(OTHER_UNAVAILABLE_PACKAGE_NAME);

        mApplicationManager.setINITIALIZING(UNAVAILABLE_PACKAGE_NAME, true);
        mApplicationManager.setINITIALIZING(OTHER_UNAVAILABLE_PACKAGE_NAME, true);

        verifySentToSubscribers(TWO_UNAVAILABLE_APPS);
        verifyBinaryStatusSet(UNAVAILABLE_PACKAGE_NAME, INITIALIZING);
        verifyBinaryStatusSet(OTHER_UNAVAILABLE_PACKAGE_NAME, INITIALIZING);
    }

    @Test
    public void REF_30260_UT_103_setINITIALIZING_false_several_apps() throws Exception {
        setupApplicationMock(AVAILABLE_PACKAGE_NAME, OTHER_AVAILABLE_PACKAGE_NAME);
        setupApplicationExists(AVAILABLE_PACKAGE_NAME, OTHER_AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(OTHER_AVAILABLE_PACKAGE_NAME);
        mApplicationManager.setINITIALIZING(AVAILABLE_PACKAGE_NAME, true);
        mApplicationManager.setINITIALIZING(OTHER_AVAILABLE_PACKAGE_NAME, true);

        mApplicationManager.setINITIALIZING(AVAILABLE_PACKAGE_NAME, false);
        mApplicationManager.setINITIALIZING(OTHER_AVAILABLE_PACKAGE_NAME, false);

        verifySentToSubscribers(TWO_AVAILABLE_APPS);
        verifyBinaryStatusSet(AVAILABLE_PACKAGE_NAME, AVAILABLE);
        verifyBinaryStatusSet(OTHER_AVAILABLE_PACKAGE_NAME, AVAILABLE);
    }

    @Test
    public void REF_30260_UT_104_setINITIALIZING_true_several_apps_one_initializing()
            throws Exception {
        setupApplicationMock(AVAILABLE_PACKAGE_NAME, UNAVAILABLE_PACKAGE_NAME);
        setupApplicationExists(UNAVAILABLE_PACKAGE_NAME, AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(AVAILABLE_PACKAGE_NAME);

        mApplicationManager.setINITIALIZING(UNAVAILABLE_PACKAGE_NAME, true);

        verifySentToSubscribers(TWO_APPS_APPS_WITH_DIFF_STS);
        verifyBinaryStatusSet(UNAVAILABLE_PACKAGE_NAME, INITIALIZING);
        verifyBinaryStatusSet(AVAILABLE_PACKAGE_NAME, AVAILABLE);
    }

    @Test
    public void REF_30260_UT_105_setINITIALIZING_false_no_target_app() throws Exception {
        setupApplicationMock(AVAILABLE_PACKAGE_NAME);
        setupApplicationExists(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.setINITIALIZING(AVAILABLE_PACKAGE_NAME, true);

        mApplicationManager.setINITIALIZING(AVAILABLE_PACKAGE_NAME, false);

        verifySentToSubscribers(ONE_AVAILABLE_APP);
        verifyBinaryStatusSet(AVAILABLE_PACKAGE_NAME, AVAILABLE);
    }

    @Test
    public void REF_30260_UT_106_setINITIALIZING_true_empty_data() {
        mApplicationManager.setINITIALIZING(UNAVAILABLE_PACKAGE_NAME, true);

        verifySentToSubscribers(NOTHING_SENT);
    }

    @Test
    public void REF_30260_UT_107_setINITIALIZING_false_empty_data() {
        mApplicationManager.setINITIALIZING(AVAILABLE_PACKAGE_NAME, true);

        mApplicationManager.setINITIALIZING(AVAILABLE_PACKAGE_NAME, false);

        verifySentToSubscribers(NOTHING_SENT);
    }

    @Test
    public void REF_30260_UT_108_setINITIALIZING_false_several_apps_one_initializing()
            throws Exception {
        setupApplicationMock(OTHER_AVAILABLE_PACKAGE_NAME, AVAILABLE_PACKAGE_NAME);
        setupApplicationExists(OTHER_AVAILABLE_PACKAGE_NAME, AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(OTHER_AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.setINITIALIZING(OTHER_AVAILABLE_PACKAGE_NAME, true);

        mApplicationManager.setINITIALIZING(OTHER_AVAILABLE_PACKAGE_NAME, false);

        verifySentToSubscribers(TWO_AVAILABLE_APPS);
        verifyBinaryStatusSet(OTHER_AVAILABLE_PACKAGE_NAME, AVAILABLE);
        verifyBinaryStatusSet(AVAILABLE_PACKAGE_NAME, AVAILABLE);
    }

    @Test
    public void REF_30260_UT_109_setAPKHASH_ERR_true() throws Exception {
        setupApplicationMock(UNAVAILABLE_PACKAGE_NAME);
        setupApplicationExists(UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(UNAVAILABLE_PACKAGE_NAME);

        mApplicationManager.setAPKHASH_ERR(UNAVAILABLE_PACKAGE_NAME, true);

        verifySentToSubscribers(ONE_UNAVAILABLE_APP);
        verifyBinaryStatusSet(UNAVAILABLE_PACKAGE_NAME, APKHASH_ERR);
    }

    @Test
    public void REF_30260_UT_110_setAPKHASH_ERR_false() throws Exception {
        setupApplicationMock(AVAILABLE_PACKAGE_NAME);
        setupApplicationExists(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.setAPKHASH_ERR(AVAILABLE_PACKAGE_NAME, true);

        mApplicationManager.setAPKHASH_ERR(AVAILABLE_PACKAGE_NAME, false);

        verifySentToSubscribers(ONE_AVAILABLE_APP);
        verifyBinaryStatusSet(AVAILABLE_PACKAGE_NAME, AVAILABLE);
    }

    @Test
    public void REF_30260_UT_111_setAPKHASH_ERR_true_no_target_app() throws Exception {
        setupApplicationMock(AVAILABLE_PACKAGE_NAME, UNAVAILABLE_PACKAGE_NAME);
        setupApplicationExists(AVAILABLE_PACKAGE_NAME, UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(AVAILABLE_PACKAGE_NAME); // sends ONE_AVAILABLE_APP

        mApplicationManager.setAPKHASH_ERR(UNAVAILABLE_PACKAGE_NAME, true);

        verifySentToSubscribers(ONE_AVAILABLE_APP);
        verifyBinaryStatusSet(AVAILABLE_PACKAGE_NAME, AVAILABLE);
    }

    @Test
    public void REF_30260_UT_112_setAPKHASH_ERR_true_not_changed() throws Exception {
        setupApplicationMock(UNAVAILABLE_PACKAGE_NAME);
        setupApplicationExists(UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.setAPKHASH_ERR(UNAVAILABLE_PACKAGE_NAME, true);

        mApplicationManager.setAPKHASH_ERR(UNAVAILABLE_PACKAGE_NAME, true);

        verifySentToSubscribers(ONE_UNAVAILABLE_APP);
        verifyBinaryStatusSet(UNAVAILABLE_PACKAGE_NAME, APKHASH_ERR);
    }

    @Test
    public void REF_30260_UT_113_setAPKHASH_ERR_false_not_changed() throws Exception {
        setupApplicationMock(AVAILABLE_PACKAGE_NAME);
        setupApplicationExists(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.setAPKHASH_ERR(AVAILABLE_PACKAGE_NAME, false);

        mApplicationManager.setAPKHASH_ERR(AVAILABLE_PACKAGE_NAME, false);

        verifySentToSubscribers(ONE_AVAILABLE_APP);
        verifyBinaryStatusSet(AVAILABLE_PACKAGE_NAME, AVAILABLE);
    }

    @Test
    public void REF_30260_UT_114_setAPKHASH_ERR_true_other_bits_unchanged() throws Exception {
        setupApplicationMock(UNAVAILABLE_PACKAGE_NAME);
        setupApplicationExists(UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(UNAVAILABLE_PACKAGE_NAME);
        setStatusCodes(INITIALIZING | SIGNATURE_ERR, UNAVAILABLE_PACKAGE_NAME);

        mApplicationManager.setAPKHASH_ERR(UNAVAILABLE_PACKAGE_NAME, true);

        verifySentToSubscribers(ONE_UNAVAILABLE_APP);
        verifyBinaryStatusSet(UNAVAILABLE_PACKAGE_NAME, APKHASH_ERR | INITIALIZING | SIGNATURE_ERR);
    }

    @Test
    public void REF_30260_UT_115_setAPKHASH_ERR_false_other_bits_unchanged() throws Exception {
        setupApplicationMock(UNAVAILABLE_PACKAGE_NAME);
        setupApplicationExists(UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(UNAVAILABLE_PACKAGE_NAME);
        setStatusCodes(INITIALIZING | SIGNATURE_ERR, UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.setAPKHASH_ERR(UNAVAILABLE_PACKAGE_NAME, true);

        mApplicationManager.setAPKHASH_ERR(UNAVAILABLE_PACKAGE_NAME, false);

        verifySentToSubscribers(ONE_UNAVAILABLE_APP);
        verifyBinaryStatusSet(UNAVAILABLE_PACKAGE_NAME, INITIALIZING | SIGNATURE_ERR);
    }

    @Test
    public void REF_30260_UT_116_setAPKHASH_ERR_true_several_apps() throws Exception {
        setupApplicationMock(UNAVAILABLE_PACKAGE_NAME, OTHER_UNAVAILABLE_PACKAGE_NAME);
        setupApplicationExists(UNAVAILABLE_PACKAGE_NAME, OTHER_UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(OTHER_UNAVAILABLE_PACKAGE_NAME);

        mApplicationManager.setAPKHASH_ERR(UNAVAILABLE_PACKAGE_NAME, true);
        mApplicationManager.setAPKHASH_ERR(OTHER_UNAVAILABLE_PACKAGE_NAME, true);

        verifySentToSubscribers(TWO_UNAVAILABLE_APPS);
        verifyBinaryStatusSet(UNAVAILABLE_PACKAGE_NAME, APKHASH_ERR);
        verifyBinaryStatusSet(OTHER_UNAVAILABLE_PACKAGE_NAME, APKHASH_ERR);
    }

    @Test
    public void REF_30260_UT_117_setAPKHASH_ERR_false_several_apps() throws Exception {
        setupApplicationMock(AVAILABLE_PACKAGE_NAME, OTHER_AVAILABLE_PACKAGE_NAME);
        setupApplicationExists(AVAILABLE_PACKAGE_NAME, OTHER_AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(OTHER_AVAILABLE_PACKAGE_NAME);
        mApplicationManager.setAPKHASH_ERR(AVAILABLE_PACKAGE_NAME, true);
        mApplicationManager.setAPKHASH_ERR(OTHER_AVAILABLE_PACKAGE_NAME, true);

        mApplicationManager.setAPKHASH_ERR(AVAILABLE_PACKAGE_NAME, false);
        mApplicationManager.setAPKHASH_ERR(OTHER_AVAILABLE_PACKAGE_NAME, false);

        verifySentToSubscribers(TWO_AVAILABLE_APPS);
        verifyBinaryStatusSet(AVAILABLE_PACKAGE_NAME, AVAILABLE);
        verifyBinaryStatusSet(OTHER_AVAILABLE_PACKAGE_NAME, AVAILABLE);
    }

    @Test
    public void REF_30260_UT_118_setAPKHASH_ERR_true_several_apps_one_has_hash_err()
            throws Exception {
        setupApplicationMock(AVAILABLE_PACKAGE_NAME, UNAVAILABLE_PACKAGE_NAME);
        setupApplicationExists(UNAVAILABLE_PACKAGE_NAME, AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(AVAILABLE_PACKAGE_NAME);

        mApplicationManager.setAPKHASH_ERR(UNAVAILABLE_PACKAGE_NAME, true);

        verifySentToSubscribers(TWO_APPS_APPS_WITH_DIFF_STS);
        verifyBinaryStatusSet(UNAVAILABLE_PACKAGE_NAME, APKHASH_ERR);
        verifyBinaryStatusSet(AVAILABLE_PACKAGE_NAME, AVAILABLE);
    }

    @Test
    public void REF_30260_UT_119_setAPKHASH_ERR_false_no_target_app() throws Exception {
        setupApplicationMock(AVAILABLE_PACKAGE_NAME);
        setupApplicationExists(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.setAPKHASH_ERR(AVAILABLE_PACKAGE_NAME, true);

        mApplicationManager.setAPKHASH_ERR(AVAILABLE_PACKAGE_NAME, false);

        verifySentToSubscribers(ONE_AVAILABLE_APP);
        verifyBinaryStatusSet(AVAILABLE_PACKAGE_NAME, AVAILABLE);
    }

    @Test
    public void REF_30260_UT_120_setAPKHASH_ERR_true_empty_data() {
        mApplicationManager.setAPKHASH_ERR(UNAVAILABLE_PACKAGE_NAME, true);

        verifySentToSubscribers(NOTHING_SENT);
    }

    @Test
    public void REF_30260_UT_121_setAPKHASH_ERR_false_empty_data() {
        mApplicationManager.setAPKHASH_ERR(AVAILABLE_PACKAGE_NAME, true);

        mApplicationManager.setAPKHASH_ERR(AVAILABLE_PACKAGE_NAME, false);

        verifySentToSubscribers(NOTHING_SENT);
    }

    @Test
    public void REF_30260_UT_122_setAPKHASH_ERR_false_several_apps_one_has_hash_err()
            throws Exception {
        setupApplicationMock(OTHER_AVAILABLE_PACKAGE_NAME, AVAILABLE_PACKAGE_NAME);
        setupApplicationExists(OTHER_AVAILABLE_PACKAGE_NAME, AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(OTHER_AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.setAPKHASH_ERR(OTHER_AVAILABLE_PACKAGE_NAME, true);

        mApplicationManager.setAPKHASH_ERR(OTHER_AVAILABLE_PACKAGE_NAME, false);

        verifySentToSubscribers(TWO_AVAILABLE_APPS);
        verifyBinaryStatusSet(OTHER_AVAILABLE_PACKAGE_NAME, AVAILABLE);
        verifyBinaryStatusSet(AVAILABLE_PACKAGE_NAME, AVAILABLE);
    }

    @Test
    public void REF_30260_UT_123_setSIGNATURE_ERR_true() throws Exception {
        setupApplicationMock(UNAVAILABLE_PACKAGE_NAME);
        setupApplicationExists(UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(UNAVAILABLE_PACKAGE_NAME);

        mApplicationManager.setSIGNATURE_ERR(UNAVAILABLE_PACKAGE_NAME, true);

        verifySentToSubscribers(ONE_UNAVAILABLE_APP);
        verifyBinaryStatusSet(UNAVAILABLE_PACKAGE_NAME, SIGNATURE_ERR);
    }

    @Test
    public void REF_30260_UT_124_setSIGNATURE_ERR_false() throws Exception {
        setupApplicationMock(AVAILABLE_PACKAGE_NAME);
        setupApplicationExists(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.setSIGNATURE_ERR(AVAILABLE_PACKAGE_NAME, true);

        mApplicationManager.setSIGNATURE_ERR(AVAILABLE_PACKAGE_NAME, false);

        verifySentToSubscribers(ONE_AVAILABLE_APP);
        verifyBinaryStatusSet(AVAILABLE_PACKAGE_NAME, AVAILABLE);
    }

    @Test
    public void REF_30260_UT_125_setSIGNATURE_ERR_true_no_target_app() throws Exception {
        setupApplicationMock(AVAILABLE_PACKAGE_NAME, UNAVAILABLE_PACKAGE_NAME);
        setupApplicationExists(AVAILABLE_PACKAGE_NAME, UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(AVAILABLE_PACKAGE_NAME); // sends ONE_AVAILABLE_APP

        mApplicationManager.setSIGNATURE_ERR(UNAVAILABLE_PACKAGE_NAME, true);

        verifySentToSubscribers(ONE_AVAILABLE_APP);
        verifyBinaryStatusSet(AVAILABLE_PACKAGE_NAME, AVAILABLE);
    }

    @Test
    public void REF_30260_UT_126_setSIGNATURE_ERR_true_not_changed() throws Exception {
        setupApplicationMock(UNAVAILABLE_PACKAGE_NAME);
        setupApplicationExists(UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.setSIGNATURE_ERR(UNAVAILABLE_PACKAGE_NAME, true);

        mApplicationManager.setSIGNATURE_ERR(UNAVAILABLE_PACKAGE_NAME, true);

        verifySentToSubscribers(ONE_UNAVAILABLE_APP);
        verifyBinaryStatusSet(UNAVAILABLE_PACKAGE_NAME, SIGNATURE_ERR);
    }

    @Test
    public void REF_30260_UT_127_setSIGNATURE_ERR_false_not_changed() throws Exception {
        setupApplicationMock(AVAILABLE_PACKAGE_NAME);
        setupApplicationExists(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.setSIGNATURE_ERR(AVAILABLE_PACKAGE_NAME, false);

        mApplicationManager.setSIGNATURE_ERR(AVAILABLE_PACKAGE_NAME, false);

        verifySentToSubscribers(ONE_AVAILABLE_APP);
        verifyBinaryStatusSet(AVAILABLE_PACKAGE_NAME, AVAILABLE);
    }

    @Test
    public void REF_30260_UT_128_setSIGNATURE_ERR_true_other_bits_unchanged() throws Exception {
        setupApplicationMock(UNAVAILABLE_PACKAGE_NAME);
        setupApplicationExists(UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(UNAVAILABLE_PACKAGE_NAME);
        setStatusCodes(INITIALIZING | APKHASH_ERR, UNAVAILABLE_PACKAGE_NAME);

        mApplicationManager.setSIGNATURE_ERR(UNAVAILABLE_PACKAGE_NAME, true);

        verifySentToSubscribers(ONE_UNAVAILABLE_APP);
        verifyBinaryStatusSet(UNAVAILABLE_PACKAGE_NAME, SIGNATURE_ERR | INITIALIZING | APKHASH_ERR);
    }

    @Test
    public void REF_30260_UT_129_setSIGNATURE_ERR_false_other_bits_unchanged() throws Exception {
        setupApplicationMock(UNAVAILABLE_PACKAGE_NAME);
        setupApplicationExists(UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(UNAVAILABLE_PACKAGE_NAME);
        setStatusCodes(INITIALIZING | APKHASH_ERR, UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.setSIGNATURE_ERR(UNAVAILABLE_PACKAGE_NAME, true);

        mApplicationManager.setSIGNATURE_ERR(UNAVAILABLE_PACKAGE_NAME, false);

        verifySentToSubscribers(ONE_UNAVAILABLE_APP);
        verifyBinaryStatusSet(UNAVAILABLE_PACKAGE_NAME, INITIALIZING | APKHASH_ERR);
    }

    @Test
    public void REF_30260_UT_130_setSIGNATURE_ERR_true_several_apps() throws Exception {
        setupApplicationMock(UNAVAILABLE_PACKAGE_NAME, OTHER_UNAVAILABLE_PACKAGE_NAME);
        setupApplicationExists(UNAVAILABLE_PACKAGE_NAME, OTHER_UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(OTHER_UNAVAILABLE_PACKAGE_NAME);

        mApplicationManager.setSIGNATURE_ERR(UNAVAILABLE_PACKAGE_NAME, true);
        mApplicationManager.setSIGNATURE_ERR(OTHER_UNAVAILABLE_PACKAGE_NAME, true);

        verifySentToSubscribers(TWO_UNAVAILABLE_APPS);
        verifyBinaryStatusSet(UNAVAILABLE_PACKAGE_NAME, SIGNATURE_ERR);
        verifyBinaryStatusSet(OTHER_UNAVAILABLE_PACKAGE_NAME, SIGNATURE_ERR);
    }

    @Test
    public void REF_30260_UT_131_setSIGNATURE_ERR_false_several_apps() throws Exception {
        setupApplicationMock(AVAILABLE_PACKAGE_NAME, OTHER_AVAILABLE_PACKAGE_NAME);
        setupApplicationExists(AVAILABLE_PACKAGE_NAME, OTHER_AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(OTHER_AVAILABLE_PACKAGE_NAME);
        mApplicationManager.setSIGNATURE_ERR(AVAILABLE_PACKAGE_NAME, true);
        mApplicationManager.setSIGNATURE_ERR(OTHER_AVAILABLE_PACKAGE_NAME, true);

        mApplicationManager.setSIGNATURE_ERR(AVAILABLE_PACKAGE_NAME, false);
        mApplicationManager.setSIGNATURE_ERR(OTHER_AVAILABLE_PACKAGE_NAME, false);

        verifySentToSubscribers(TWO_AVAILABLE_APPS);
        verifyBinaryStatusSet(AVAILABLE_PACKAGE_NAME, AVAILABLE);
        verifyBinaryStatusSet(OTHER_AVAILABLE_PACKAGE_NAME, AVAILABLE);
    }

    @Test
    public void REF_30260_UT_132_setSIGNATURE_ERR_true_several_apps_one_has_sign_err()
            throws Exception {
        setupApplicationMock(AVAILABLE_PACKAGE_NAME, UNAVAILABLE_PACKAGE_NAME);
        setupApplicationExists(UNAVAILABLE_PACKAGE_NAME, AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(AVAILABLE_PACKAGE_NAME);

        mApplicationManager.setSIGNATURE_ERR(UNAVAILABLE_PACKAGE_NAME, true);

        verifySentToSubscribers(TWO_APPS_APPS_WITH_DIFF_STS);
        verifyBinaryStatusSet(UNAVAILABLE_PACKAGE_NAME, SIGNATURE_ERR);
        verifyBinaryStatusSet(AVAILABLE_PACKAGE_NAME, AVAILABLE);
    }

    @Test
    public void REF_30260_UT_133_setSIGNATURE_ERR_false_no_target_app() throws Exception {
        setupApplicationMock(AVAILABLE_PACKAGE_NAME);
        setupApplicationExists(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.setSIGNATURE_ERR(AVAILABLE_PACKAGE_NAME, true);

        mApplicationManager.setSIGNATURE_ERR(AVAILABLE_PACKAGE_NAME, false);

        verifySentToSubscribers(ONE_AVAILABLE_APP);
        verifyBinaryStatusSet(AVAILABLE_PACKAGE_NAME, AVAILABLE);
    }

    @Test
    public void REF_30260_UT_134_setSIGNATURE_ERR_true_empty_data() {
        mApplicationManager.setSIGNATURE_ERR(UNAVAILABLE_PACKAGE_NAME, true);

        verifySentToSubscribers(NOTHING_SENT);
    }

    @Test
    public void REF_30260_UT_135_setSIGNATURE_ERR_false_empty_data() {
        mApplicationManager.setSIGNATURE_ERR(AVAILABLE_PACKAGE_NAME, true);

        mApplicationManager.setSIGNATURE_ERR(AVAILABLE_PACKAGE_NAME, false);

        verifySentToSubscribers(NOTHING_SENT);
    }

    @Test
    public void REF_30260_UT_136_setSIGNATURE_ERR_false_several_apps_one_has_sign_err()
            throws Exception {
        setupApplicationMock(OTHER_AVAILABLE_PACKAGE_NAME, AVAILABLE_PACKAGE_NAME);
        setupApplicationExists(OTHER_AVAILABLE_PACKAGE_NAME, AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(OTHER_AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.setSIGNATURE_ERR(OTHER_AVAILABLE_PACKAGE_NAME, true);

        mApplicationManager.setSIGNATURE_ERR(OTHER_AVAILABLE_PACKAGE_NAME, false);

        verifySentToSubscribers(TWO_AVAILABLE_APPS);
        verifyBinaryStatusSet(OTHER_AVAILABLE_PACKAGE_NAME, AVAILABLE);
        verifyBinaryStatusSet(AVAILABLE_PACKAGE_NAME, AVAILABLE);
    }

    @Test
    public void REF_30260_UT_137_setValetMode_true() throws Exception {
        setupApplicationMock(IVA_APK, AVAILABLE_PACKAGE_NAME);
        setupApplicationExists(IVA_APK, AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(AVAILABLE_PACKAGE_NAME);

        mApplicationManager.setValetMode(true);

        verifySentToSubscribers(ONE_AVAILABLE_APP);
    }

    @Test
    public void REF_30260_UT_138_setValetMode_false() throws Exception {
        setupApplicationMock(IVA_APK, AVAILABLE_PACKAGE_NAME);
        setupApplicationExists(IVA_APK, AVAILABLE_PACKAGE_NAME);
        when(mInstallerSaverMock.isAppInstalled(IVA_APK)).thenReturn(true);
        mApplicationManager.addApplication(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.setValetMode(true);

        mApplicationManager.setValetMode(false);

        verifySentToSubscribers(new SecondAppSts[] {
                ONE_AVAILABLE_APP[0], mockSecondAppSts(IVA_APK, true) });
    }

    @Test
    public void REF_30260_UT_139_setValetMode_true_not_changed() throws Exception {
        setupApplicationMock(IVA_APK, AVAILABLE_PACKAGE_NAME);
        setupApplicationExists(IVA_APK, AVAILABLE_PACKAGE_NAME);
        when(mInstallerSaverMock.isAppInstalled(IVA_APK)).thenReturn(true);
        mApplicationManager.addApplication(AVAILABLE_PACKAGE_NAME);

        mApplicationManager.setValetMode(true);
        mApplicationManager.setValetMode(true);

        verifySentToSubscribers(ONE_AVAILABLE_APP);
    }

    @Test
    public void REF_30260_UT_140_setValetMode_false_not_changed() throws Exception {
        setupApplicationMock(IVA_APK, AVAILABLE_PACKAGE_NAME);
        setupApplicationExists(IVA_APK, AVAILABLE_PACKAGE_NAME);
        when(mInstallerSaverMock.isAppInstalled(IVA_APK)).thenReturn(true);
        mApplicationManager.addApplication(AVAILABLE_PACKAGE_NAME);

        mApplicationManager.setValetMode(false);
        mApplicationManager.setValetMode(false);

        verifySentToSubscribers(ONE_AVAILABLE_APP);
    }

    @Test
    public void REF_30260_UT_141_setValetMode_false_dependent_app_is_not_installed()
            throws Exception {
        setupApplicationMock(IVA_APK, AVAILABLE_PACKAGE_NAME);
        setupApplicationExists(IVA_APK, AVAILABLE_PACKAGE_NAME);
        when(mInstallerSaverMock.isAppInstalled(IVA_APK)).thenReturn(false);
        mApplicationManager.addApplication(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.setValetMode(true);

        mApplicationManager.setValetMode(false);

        verifySentToSubscribers(ONE_AVAILABLE_APP);
    }

    @Test
    public void REF_30260_UT_142_setInitManualApps() throws Exception {
        setupApplicationMock(UNAVAILABLE_PACKAGE_NAME, OTHER_UNAVAILABLE_PACKAGE_NAME);
        setupApplicationExists(UNAVAILABLE_PACKAGE_NAME, OTHER_UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(OTHER_UNAVAILABLE_PACKAGE_NAME);
        setStatusCodes(INITIALIZING | SIGNATURE_ERR | APKHASH_ERR, UNAVAILABLE_PACKAGE_NAME);
        setStatusCodes(INITIALIZING | SIGNATURE_ERR | APKHASH_ERR, OTHER_UNAVAILABLE_PACKAGE_NAME);

        mApplicationManager.setInitManualApps();

        verifySentToSubscribers(TWO_UNAVAILABLE_APPS);
        verifyBinaryStatusSet(UNAVAILABLE_PACKAGE_NAME, SIGNATURE_ERR | APKHASH_ERR);
        verifyBinaryStatusSet(OTHER_UNAVAILABLE_PACKAGE_NAME, SIGNATURE_ERR | APKHASH_ERR);
    }

    @Test
    public void REF_30260_UT_143_setInitManualApps_empty_data() {
        mApplicationManager.setInitManualApps();

        verifySentToSubscribers(NO_APPS);
    }

    @Test
    public void REF_30260_UT_144_setInitialStatusToApps_isECallFromIsm_true() throws Exception {
        setupApplicationMock(UNAVAILABLE_PACKAGE_NAME, true, true, true);
        setupApplicationMock(WIFIHOTSPOT_APK);
        setupApplicationExists(UNAVAILABLE_PACKAGE_NAME, WIFIHOTSPOT_APK);
        setStatusCodes(WIFI_ERR | TBM_UPDATE | SYSTEM_ERR | ECALL_ERR);
        mApplicationManager.addApplication(UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(WIFIHOTSPOT_APK);
        when(mIsmMock.isECallFromIsm()).thenReturn(true);

        mApplicationManager.setInitialStatusToApps();

        verifySentToSubscribers(new SecondAppSts[] {
            ONE_UNAVAILABLE_APP[0], mockSecondAppSts(WIFIHOTSPOT_APK, false) });
        verifyBinaryStatusSet(WIFIHOTSPOT_APK, WIFI_ERR);
        verifyBinaryStatusSet(UNAVAILABLE_PACKAGE_NAME,
                TBM_UPDATE | SYSTEM_ERR | ECALL_ACTIVE | ECALL_ERR);
    }

    @Test
    public void REF_30260_UT_145_setInitialStatusToApps_isECallFromIsm_false() throws Exception {
        setupApplicationMock(UNAVAILABLE_PACKAGE_NAME, true, true, true);
        setupApplicationMock(WIFIHOTSPOT_APK);
        setupApplicationExists(UNAVAILABLE_PACKAGE_NAME, WIFIHOTSPOT_APK);
        setStatusCodes(WIFI_ERR | TBM_UPDATE | SYSTEM_ERR | ECALL_ACTIVE | ECALL_ERR);
        mApplicationManager.addApplication(UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(WIFIHOTSPOT_APK);
        when(mIsmMock.isECallFromIsm()).thenReturn(false);

        mApplicationManager.setInitialStatusToApps();

        verifySentToSubscribers(new SecondAppSts[] {
            ONE_UNAVAILABLE_APP[0], mockSecondAppSts(WIFIHOTSPOT_APK, false) });
        verifyBinaryStatusSet(WIFIHOTSPOT_APK, WIFI_ERR);
        verifyBinaryStatusSet(UNAVAILABLE_PACKAGE_NAME,
                TBM_UPDATE | SYSTEM_ERR | ECALL_ACTIVE | ECALL_ERR);
    }

    @Test
    public void REF_30260_UT_146_setInitialStatusToApps_no_errors_set() throws Exception {
        setupApplicationMock(AVAILABLE_PACKAGE_NAME, true, true, true);
        setupApplicationMock(WIFIHOTSPOT_APK);
        setupApplicationExists(AVAILABLE_PACKAGE_NAME, WIFIHOTSPOT_APK);
        mApplicationManager.addApplication(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(WIFIHOTSPOT_APK);
        when(mIsmMock.isECallFromIsm()).thenReturn(false);

        mApplicationManager.setInitialStatusToApps();

        verifySentToSubscribers(new SecondAppSts[] {
            ONE_AVAILABLE_APP[0], mockSecondAppSts(WIFIHOTSPOT_APK, true) });
        verifyBinaryStatusSet(WIFIHOTSPOT_APK, AVAILABLE);
        verifyBinaryStatusSet(AVAILABLE_PACKAGE_NAME, AVAILABLE);
    }

    @Test
    public void REF_30260_UT_147_setInitialStatus() throws Exception {
        setupApplicationMock(UNAVAILABLE_PACKAGE_NAME, true, true, true);
        setupApplicationMock(WIFIHOTSPOT_APK);
        setupApplicationExists(UNAVAILABLE_PACKAGE_NAME, WIFIHOTSPOT_APK);

        mApplicationManager.setInitialStatus(
                WIFI_ERR | TBM_UPDATE | SYSTEM_ERR | ECALL_ACTIVE | ECALL_ERR);
        mApplicationManager.addInitApplication(UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.addInitApplication(WIFIHOTSPOT_APK);

        verifySentToSubscribers(new SecondAppSts[] {
            ONE_UNAVAILABLE_APP[0], mockSecondAppSts(WIFIHOTSPOT_APK, false) });
        verifyBinaryStatusSet(WIFIHOTSPOT_APK, INITIALIZING | WIFI_ERR);
        verifyBinaryStatusSet(UNAVAILABLE_PACKAGE_NAME,
                INITIALIZING | TBM_UPDATE | SYSTEM_ERR | ECALL_ACTIVE | ECALL_ERR);
    }

    @Test
    public void REF_30260_UT_148_getStatusForApp_no_target_app() throws Exception {
        setupApplicationMock(AVAILABLE_PACKAGE_NAME);
        setupApplicationExists(AVAILABLE_PACKAGE_NAME);
        mApplicationManager.addApplication(AVAILABLE_PACKAGE_NAME);

        assertEquals(AppManagerConstants.OTHER_ERROR,
                mApplicationManager.getStatusForApp(OTHER_AVAILABLE_PACKAGE_NAME));
    }

    @Test
    public void REF_30260_UT_149_mWifiPresencePostponedCb_receive_status_not_set()
            throws Exception {
        setupApplicationMock(WIFIHOTSPOT_APK);
        setupApplicationExists(WIFIHOTSPOT_APK);
        mApplicationManager.addApplication(WIFIHOTSPOT_APK);
        when(mWiFiResponseMock.getNow()).thenReturn(null);
        mApplicationManager.setWIFI_ERR(false);

        mWifiPresencePostponedCb.receive(EWifiPresence.PRESENT);

        verifySentToSubscribers(new SecondAppSts[] {mockSecondAppSts(WIFIHOTSPOT_APK, true)});
        verifyBinaryStatusSet(WIFIHOTSPOT_APK, AVAILABLE);
    }

    @Test
    public void REF_30260_UT_150_mWifiPresencePostponedCb_receive_status_set() throws Exception {
        setupApplicationMock(WIFIHOTSPOT_APK);
        setupApplicationExists(WIFIHOTSPOT_APK);
        mApplicationManager.addApplication(WIFIHOTSPOT_APK);
        when(mWiFiResponseMock.getNow()).thenReturn(null);
        mApplicationManager.setWIFI_ERR(true);

        mWifiPresencePostponedCb.receive(EWifiPresence.PRESENT);

        verifySentToSubscribers(new SecondAppSts[] {mockSecondAppSts(WIFIHOTSPOT_APK, false)});
        verifyBinaryStatusSet(WIFIHOTSPOT_APK, WIFI_ERR);
    }

    @Test
    public void REF_30260_UT_151_gps_error_ignored() throws Exception {
        setupApplicationMock(UNAVAILABLE_PACKAGE_NAME, true, true, true);
        setupApplicationExists(UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.setInitialStatus(GPS_ERR);

        mApplicationManager.addInitApplication(UNAVAILABLE_PACKAGE_NAME);

        verifySentToSubscribers(ONE_UNAVAILABLE_APP);
        verifyBinaryStatusSet(UNAVAILABLE_PACKAGE_NAME, INITIALIZING);
    }

    @Test
    public void REF_30260_UT_152_bub_error_ignored() throws Exception {
        setupApplicationMock(UNAVAILABLE_PACKAGE_NAME, true, true, true);
        setupApplicationExists(UNAVAILABLE_PACKAGE_NAME);
        mApplicationManager.setInitialStatus(BUB_ERR);

        mApplicationManager.addInitApplication(UNAVAILABLE_PACKAGE_NAME);

        verifySentToSubscribers(ONE_UNAVAILABLE_APP);
        verifyBinaryStatusSet(UNAVAILABLE_PACKAGE_NAME, INITIALIZING);
    }

    public ApplicationManager instanceOfApplicationManager() {
        ApplicationManager am = ApplicationManager.getInstance();

        Whitebox.setInternalState(am, "mInitialStatus", AVAILABLE);
        Whitebox.setInternalState(am, "mValetDependentApps",
                Arrays.asList(IVA_APK));
        Whitebox.setInternalState(am, "mIsValetModeOn", new AtomicBoolean());
        Whitebox.setInternalState(am, "mApp", new HashMap<String, Application>());

        return am;
    }

    private void setupSavedApps(String... packages) {
        when(mInstallerSaverMock.getAllInstalledAplication()).then(inv -> {
            return Stream.of(packages)
                    .collect(HashMap::new, (m, s) -> m.put(s, APP_HASH), HashMap::putAll);
        });
    }

    private void setupApplicationExists(String... packages) {
        for (String pkg : packages) {
            when(mPackageManagerApiMock.isPackageExist(pkg)).thenReturn(true);
        }
    }

    private void verifySentToSubscribers(SecondAppSts... expected) {
        // verify notified packages count
        assertEquals(expected.length, mNotifiedStatuses.length);
        // verify that the notified information is the same as expected one
        for (SecondAppSts sts : expected) {
            assertTrue(
                    Stream.of(mNotifiedStatuses)
                            .filter(
                                    s -> s.getPackageName() == sts.getPackageName() &&
                                    s.getAvailability() == sts.getAvailability())
                            .count() == 1);
        }
    }

    private void verifyBinaryStatusSet(String pkg, int expectedStatusesMask) {
        assertEquals(expectedStatusesMask, mApplicationManager.getStatusForApp(pkg));
    }

    private void setStatusCodes(int statusesMask) {
        setStatusCodesToValue(statusesMask, true);
    }

    private void setStatusCodes(int statusesMask, String pkg) {
        setStatusCodesToValue(statusesMask, true, pkg);
    }

    private void setStatusCodesToValue(int statusesMask, boolean statusValue) {
        for (int code : PKG_DEPENDENT_STATUS_CODES) {
            switch (statusesMask & code) {
                case WIFI_ERR:
                    mApplicationManager.setWIFI_ERR(statusValue);
                    break;
                case SYSTEM_ERR:
                    mApplicationManager.setSYSTEM_ERR(statusValue);
                    break;
                case ECALL_ERR:
                    mApplicationManager.setECALL_ERR(statusValue);
                    break;
                case ECALL_ACTIVE:
                    mApplicationManager.setECALL_ACTIVE(statusValue);
                    break;
                case TBM_UPDATE:
                    mApplicationManager.setTBMupdate(statusValue);
                    break;
                default:
                    continue;
            }
        }
    }

    private void setStatusCodesToValue(int statusesMask, boolean statusValue, String pkg) {
        for (int status : PKG_INDEPENDENT_STATUS_CODES) {
            switch (statusesMask & status) {
                case SIGNATURE_ERR:
                    mApplicationManager.setSIGNATURE_ERR(pkg, statusValue);
                    break;
                case APKHASH_ERR:
                    mApplicationManager.setAPKHASH_ERR(pkg, statusValue);
                    break;
                case INITIALIZING:
                    mApplicationManager.setINITIALIZING(pkg, statusValue);
                    break;
                case AOTA_UPDATE:
                    setStatusCodeToValueForAotaUpdate(pkg, statusValue);
                    break;
                default:
                    continue;
            }
        }
    }

    private void setStatusCodeToValueForAotaUpdate(String pkg, boolean statusValue) {
        if (statusValue) {
            mApplicationManager.setAOTA_UPDATE(pkg);
        } else {
            int savedStatusesMask = mApplicationManager.getStatusForApp(pkg);
            mApplicationManager.removeApplication(pkg);
            savedStatusesMask = savedStatusesMask & ~AOTA_UPDATE;
            setStatusCodes(savedStatusesMask, pkg);
            setStatusCodes(savedStatusesMask);
        }
    }

    private static SecondAppSts mockSecondAppSts(String packageName, boolean available) {
        SecondAppSts mocked = mock(SecondAppSts.class);
        when(mocked.getPackageName()).thenReturn(packageName);
        when(mocked.getAvailability()).thenReturn(available);
        return mocked;
    }

    private void setupApplicationMock(String... pkg) throws Exception {
        for (String p : pkg) {
            setupApplicationMock(p, false, false, false);
        }
    }

    private void setupTbmApplicationMock(String... pkg) throws Exception {
        for (String p : pkg) {
            setupApplicationMock(p, false, false, true);
        }
    }

    private void setupErrCallerApplicationMock(String... pkg) throws Exception {
        for (String p : pkg) {
            setupApplicationMock(p, false, true, false);
        }
    }

    private void setupECallerApplicationMock(String... pkg) throws Exception {
        for (String p : pkg) {
            setupApplicationMock(p, true, false, false);
        }
    }

    private void setupApplicationMock(String pkg, boolean eCaller, boolean errCaller, boolean tbm)
            throws Exception {
        whenNew(Application.class).withArguments(pkg).then(ctorInv -> {
            Application mocked = mock(Application.class);
            // tie setErrorStatus with getErrorStatus for the Application mock
            doAnswer(setInv -> {
                when(mocked.getmErrorStatus()).thenReturn(setInv.getArgument(0));
                return null;
            }).when(mocked).setmErrorStatus(anyInt());
            when(mocked.getmECaller()).thenReturn(eCaller);
            when(mocked.getmErrorCaller()).thenReturn(errCaller);
            when(mocked.getmTbmPresent()).thenReturn(tbm);
            return mocked;
        });
    }

}
