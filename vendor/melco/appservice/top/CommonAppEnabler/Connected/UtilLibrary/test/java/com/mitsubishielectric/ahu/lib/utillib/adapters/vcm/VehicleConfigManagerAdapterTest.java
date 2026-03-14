/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.lib.utillib.adapters.vcm;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.utillib.UtilLibraryLog;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.ECanArchi;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.EClusterDisplayType;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.EEcuPresence;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.EGpsPresence;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.ENavPresence;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.ESwUpdateStatus;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.ETbmPresence;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.EVehicleLine;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.EWifiPresence;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.requests.CanArchiRequest;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.requests.ClusterDisplayTypeRequest;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.requests.CompletableResponse;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.requests.CountryCodeRequest;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.requests.EcuKeyPresenceRequest;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.requests.EcuPartNumberRequest;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.requests.EcuSerialNumberRequest;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.requests.GpsPresenceRequest;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.requests.IProxiKeyResolver;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.requests.NavPresenceRequest;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.requests.PackageVersionRequest;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.requests.TbmPresenceRequest;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.requests.SwUpdateStatusRequest;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.requests.VehicleConfigManagerRequest;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.requests.VehicleLineRequest;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.requests.VehicleModelRequest;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.requests.WifiPresenceRequest;

import org.junit.Before;
import org.junit.runner.RunWith;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MLog.class, VehicleConfigManagerAdapter.class,
        UtilLibraryLog.class, VehicleConfigManager.class, VehicleConfigManagerRequest.class})
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class VehicleConfigManagerAdapterTest {

    private VehicleConfigManagerAdapter mVehicleConfigManagerAdapter;

    @Mock private CompletableResponse<EVehicleLine> mCompletableResponseEVehicleLineMock;
    @Mock private CompletableResponse<ECanArchi> mCompletableResponseECanArchiMock;
    @Mock private CompletableResponse<EWifiPresence> mCompletableResponseEWifiPresenceMock;
    @Mock private CompletableResponse<EEcuPresence> mCompletableResponseEEcuPresenceMock;
    @Mock
    private CompletableResponse<EClusterDisplayType> mCompletableResponseEClusterDisplayTypeMock;
    @Mock private CompletableResponse<ESwUpdateStatus> mCompletableResponseESwUpdateStatusMock;
    @Mock private CompletableResponse<Integer> mCompletableResponseIntegerMock;
    @Mock private CompletableResponse<String> mCompletableResponseStringMock;
    @Mock private CompletableResponse<byte[]> mCompletableResponseByteArrayMock;
    @Mock private CompletableResponse<ETbmPresence> mCompletableResponseETbmPresenceMock;
    @Mock private CompletableResponse<EGpsPresence> mCompletableResponseEGpsPresenceMock;
    @Mock private CompletableResponse<ENavPresence> mCompletableResponseENavPresenceMock;

    private VehicleConfigManager mVehicleConfigManagerMock = mock(VehicleConfigManager.class);
    private VehicleLineRequest mVehicleLineRequestMock = mock(VehicleLineRequest.class);
    private CanArchiRequest mCanArchiRequestMock = mock(CanArchiRequest.class);
    private WifiPresenceRequest mWifiPresenceRequestMock = mock(WifiPresenceRequest.class);
    private EcuKeyPresenceRequest mEcuKeyPresenceRequestMock = mock(EcuKeyPresenceRequest.class);
    private ClusterDisplayTypeRequest mClusterDisplayTypeRequestMock =
            mock(ClusterDisplayTypeRequest.class);
    private SwUpdateStatusRequest mSwUpdateStatusRequestMock = mock(SwUpdateStatusRequest.class);
    private CountryCodeRequest mCountryCodeRequestMock = mock(CountryCodeRequest.class);
    private EcuPartNumberRequest mEcuPartNumberRequestMock = mock(EcuPartNumberRequest.class);
    private EcuSerialNumberRequest mEcuSerialNumberRequestMock = mock(EcuSerialNumberRequest.class);
    private PackageVersionRequest mPackageVersionRequestMock = mock(PackageVersionRequest.class);
    private TbmPresenceRequest mTbmPresenceRequestMock = mock(TbmPresenceRequest.class);
    private GpsPresenceRequest mGpsPresenceRequestMock = mock(GpsPresenceRequest.class);
    private NavPresenceRequest mNavPresenceRequestMock = mock(NavPresenceRequest.class);
    private VehicleModelRequest mVehicleModelRequestMock = mock(VehicleModelRequest.class);
    private AtomicBoolean mIsAdapterInitializedMock = mock(AtomicBoolean.class);

    private void resetSingleton(VehicleConfigManager vcm, ReentrantLock initLock,
            Condition initCv, AtomicBoolean isAdapterInitialized) {
        Whitebox.setInternalState(mVehicleConfigManagerAdapter,
                "mVcm", new AtomicReference<>(vcm));
        Whitebox.setInternalState(mVehicleConfigManagerAdapter,
                "mInitLock", initLock);
        Whitebox.setInternalState(mVehicleConfigManagerAdapter,
                "mInitCv", initCv);
        Whitebox.setInternalState(mVehicleConfigManagerAdapter,
                "mIsAdapterInitialized", isAdapterInitialized);
    }

    private void resetSingleton(VehicleConfigManager vcm, AtomicBoolean isAdapterInitialized) {
        ReentrantLock initLock = new ReentrantLock();
        resetSingleton(vcm, initLock, initLock.newCondition(), isAdapterInitialized);
    }

    private void verifyRequestExecuted(VehicleConfigManagerRequest request) {
        verify(request).execute(mVehicleConfigManagerMock);
        verify(request, never()).submitDeferredRepeatingTask(any());
    }

    private void verifyRequestNotExecuted(VehicleConfigManagerRequest request) {
        verify(request, never()).execute(mVehicleConfigManagerMock);
        verify(request).submitDeferredRepeatingTask(any());
    }

    @Before
    public void before() throws Exception {
        MockitoAnnotations.openMocks(this);

        mockStatic(UtilLibraryLog.class);
        mockStatic(MLog.class);

        mVehicleConfigManagerAdapter = VehicleConfigManagerAdapter.getInstance();
        resetSingleton(null, new AtomicBoolean(false));
    }

    @Test
    public void REF_28855_UT_001_getInstance() {
        resetSingleton(null, new AtomicBoolean(false));
        VehicleConfigManagerAdapter instance =
                VehicleConfigManagerAdapter.getInstance();
        assertNotNull(instance);
        assertEquals(instance, mVehicleConfigManagerAdapter);
    }

    @Test
    public void REF_28855_UT_002_initializeConnection() {
        mVehicleConfigManagerAdapter.initializeConnection(mVehicleConfigManagerMock);

        assertTrue(mVehicleConfigManagerAdapter.isAdapterInitialized());
        verifyStatic(MLog.class, times(1));
        MLog.i(UtilLibraryLog.FUNC_ID,
                UtilLibraryLog.LOG_ID_VCM_ADAPTER_INITIALIZED);
    }

    @Test
    public void REF_28855_UT_003_initializeConnection_null() {
        // NOT A USE CASE, vcm is non-null acording to the annotation
        mVehicleConfigManagerAdapter.initializeConnection(null);

        assertFalse(mVehicleConfigManagerAdapter.isAdapterInitialized());
        verifyStatic(MLog.class, times(1));
        MLog.i(UtilLibraryLog.FUNC_ID,
                UtilLibraryLog.LOG_ID_VCM_ADAPTER_INITIALIZED);
    }

    @Test
    public void REF_28855_UT_004_terminateConnection_notInitialized() {
        mVehicleConfigManagerAdapter.terminateConnection();

        assertFalse(mVehicleConfigManagerAdapter.isAdapterInitialized());
        verifyStatic(MLog.class, times(1));
        MLog.i(UtilLibraryLog.FUNC_ID,
                UtilLibraryLog.LOG_ID_VCM_ADAPTER_TERMINATED);
    }

    @Test
    public void REF_28855_UT_005_terminateConnection_initialized() {
        mVehicleConfigManagerAdapter.initializeConnection(mVehicleConfigManagerMock);
        assertTrue(mVehicleConfigManagerAdapter.isAdapterInitialized());
        mVehicleConfigManagerAdapter.terminateConnection();

        assertFalse(mVehicleConfigManagerAdapter.isAdapterInitialized());

        verifyStatic(MLog.class, times(1));
        MLog.i(UtilLibraryLog.FUNC_ID,
                UtilLibraryLog.LOG_ID_VCM_ADAPTER_TERMINATED);
    }

    @Test
    public void REF_28855_UT_006_getVehicleLine_initialized_executed() throws Exception {
        when(mVehicleLineRequestMock.execute(mVehicleConfigManagerMock)).thenReturn(true);
        mVehicleConfigManagerAdapter.initializeConnection(mVehicleConfigManagerMock);
        whenNew(VehicleLineRequest.class).withNoArguments().thenReturn(mVehicleLineRequestMock);
        when(mVehicleLineRequestMock.getResponse())
                .thenReturn(mCompletableResponseEVehicleLineMock);

        assertEquals(mCompletableResponseEVehicleLineMock,
                mVehicleConfigManagerAdapter.getVehicleLine());

        verifyRequestExecuted(mVehicleLineRequestMock);
        verify(mVehicleLineRequestMock).getResponse();
        verifyStatic(MLog.class, times(1));
        MLog.i(eq(UtilLibraryLog.FUNC_ID),
                eq(UtilLibraryLog.LOG_ID_VCM_ADAPTER_REQUEST_SUBMITTED),
                anyInt(), eq(VehicleLineRequest.class.getSimpleName()));
    }

    @Test
    public void REF_28855_UT_007_getCanArchi_initialized_executed() throws Exception {
        when(mCanArchiRequestMock.execute(mVehicleConfigManagerMock)).thenReturn(true);
        mVehicleConfigManagerAdapter.initializeConnection(mVehicleConfigManagerMock);
        whenNew(CanArchiRequest.class).withAnyArguments().thenReturn(mCanArchiRequestMock);
        when(mCanArchiRequestMock.getResponse()).thenReturn(mCompletableResponseECanArchiMock);

        assertEquals(mCompletableResponseECanArchiMock, mVehicleConfigManagerAdapter.getCanArchi());

        verifyRequestExecuted(mCanArchiRequestMock);
        verify(mCanArchiRequestMock).getResponse();
        verifyStatic(MLog.class, times(1));
        MLog.i(eq(UtilLibraryLog.FUNC_ID),
                eq(UtilLibraryLog.LOG_ID_VCM_ADAPTER_REQUEST_SUBMITTED),
                anyInt(), eq(CanArchiRequest.class.getSimpleName()));
    }

    @Test
    public void REF_28855_UT_008_getWifiPresence_initialized_executed() throws Exception {
        when(mWifiPresenceRequestMock.execute(mVehicleConfigManagerMock)).thenReturn(true);
        mVehicleConfigManagerAdapter.initializeConnection(mVehicleConfigManagerMock);
        whenNew(WifiPresenceRequest.class).withNoArguments().thenReturn(mWifiPresenceRequestMock);
        when(mWifiPresenceRequestMock.getResponse())
                .thenReturn(mCompletableResponseEWifiPresenceMock);

        assertEquals(mCompletableResponseEWifiPresenceMock,
                mVehicleConfigManagerAdapter.getWifiPresence());

        verifyRequestExecuted(mWifiPresenceRequestMock);
        verify(mWifiPresenceRequestMock).getResponse();
        verifyStatic(MLog.class, times(1));
        MLog.i(eq(UtilLibraryLog.FUNC_ID),
                eq(UtilLibraryLog.LOG_ID_VCM_ADAPTER_REQUEST_SUBMITTED),
                anyInt(), eq(WifiPresenceRequest.class.getSimpleName()));
    }

    @Test
    public void REF_28855_UT_009_getEcuKeyPresence_initialized_executed() throws Exception {
        when(mEcuKeyPresenceRequestMock.execute(mVehicleConfigManagerMock)).thenReturn(true);
        mVehicleConfigManagerAdapter.initializeConnection(mVehicleConfigManagerMock);
        whenNew(EcuKeyPresenceRequest.class).withAnyArguments().
                thenReturn(mEcuKeyPresenceRequestMock);
        when(mEcuKeyPresenceRequestMock.getResponse())
                .thenReturn(mCompletableResponseEEcuPresenceMock);

        assertEquals(mCompletableResponseEEcuPresenceMock,
                mVehicleConfigManagerAdapter.getEcuKeyPresence(anyString()));

        verifyRequestExecuted(mEcuKeyPresenceRequestMock);
        verify(mEcuKeyPresenceRequestMock).getResponse();
        verifyStatic(MLog.class, times(1));
        MLog.i(eq(UtilLibraryLog.FUNC_ID),
                eq(UtilLibraryLog.LOG_ID_VCM_ADAPTER_REQUEST_SUBMITTED),
                anyInt(), eq(EcuKeyPresenceRequest.class.getSimpleName()));
    }

    @Test
    public void REF_28855_UT_010_getClusterDisplayType_initialized_executed() throws Exception {
        when(mClusterDisplayTypeRequestMock.execute(mVehicleConfigManagerMock)).thenReturn(true);
        mVehicleConfigManagerAdapter.initializeConnection(mVehicleConfigManagerMock);
        whenNew(ClusterDisplayTypeRequest.class).withNoArguments().
                thenReturn(mClusterDisplayTypeRequestMock);
        when(mClusterDisplayTypeRequestMock.getResponse())
                .thenReturn(mCompletableResponseEClusterDisplayTypeMock);

        assertEquals(mCompletableResponseEClusterDisplayTypeMock,
                mVehicleConfigManagerAdapter.getClusterDisplayType());

        verifyRequestExecuted(mClusterDisplayTypeRequestMock);
        verify(mClusterDisplayTypeRequestMock).getResponse();
        verifyStatic(MLog.class, times(1));
        MLog.i(eq(UtilLibraryLog.FUNC_ID),
                eq(UtilLibraryLog.LOG_ID_VCM_ADAPTER_REQUEST_SUBMITTED),
                anyInt(), eq(ClusterDisplayTypeRequest.class.getSimpleName()));
    }

    @Test
    public void REF_28855_UT_011_getSwUpdateStatus_initialized_executed() throws Exception {
        when(mSwUpdateStatusRequestMock.execute(mVehicleConfigManagerMock)).thenReturn(true);
        mVehicleConfigManagerAdapter.initializeConnection(mVehicleConfigManagerMock);
        whenNew(SwUpdateStatusRequest.class).withNoArguments().
                thenReturn(mSwUpdateStatusRequestMock);
        when(mSwUpdateStatusRequestMock.getResponse())
                .thenReturn(mCompletableResponseESwUpdateStatusMock);

        assertEquals(mCompletableResponseESwUpdateStatusMock,
                mVehicleConfigManagerAdapter.getSwUpdateStatus());

        verifyRequestExecuted(mSwUpdateStatusRequestMock);
        verify(mSwUpdateStatusRequestMock).getResponse();
        verifyStatic(MLog.class, times(1));
        MLog.i(eq(UtilLibraryLog.FUNC_ID),
                eq(UtilLibraryLog.LOG_ID_VCM_ADAPTER_REQUEST_SUBMITTED),
                anyInt(), eq(SwUpdateStatusRequest.class.getSimpleName()));
    }

    @Test
    public void REF_28855_UT_012_getCountryCode_initialized_executed() throws Exception {
        when(mCountryCodeRequestMock.execute(mVehicleConfigManagerMock)).thenReturn(true);
        mVehicleConfigManagerAdapter.initializeConnection(mVehicleConfigManagerMock);
        whenNew(CountryCodeRequest.class).withNoArguments().thenReturn(mCountryCodeRequestMock);
        when(mCountryCodeRequestMock.getResponse()).thenReturn(mCompletableResponseIntegerMock);

        assertEquals(mCompletableResponseIntegerMock,
                mVehicleConfigManagerAdapter.getCountryCode());

        verifyRequestExecuted(mCountryCodeRequestMock);
        verify(mCountryCodeRequestMock).getResponse();
        verifyStatic(MLog.class, times(1));
        MLog.i(eq(UtilLibraryLog.FUNC_ID),
                eq(UtilLibraryLog.LOG_ID_VCM_ADAPTER_REQUEST_SUBMITTED),
                anyInt(), eq(CountryCodeRequest.class.getSimpleName()));
    }

    @Test
    public void REF_28855_UT_013_getEcuPartNumber_initialized_executed() throws Exception {
        when(mEcuPartNumberRequestMock.execute(mVehicleConfigManagerMock)).thenReturn(true);
        mVehicleConfigManagerAdapter.initializeConnection(mVehicleConfigManagerMock);
        whenNew(EcuPartNumberRequest.class).withAnyArguments().
                thenReturn(mEcuPartNumberRequestMock);
        when(mEcuPartNumberRequestMock.getResponse()).thenReturn(mCompletableResponseStringMock);

        assertEquals(mCompletableResponseStringMock,
                mVehicleConfigManagerAdapter.getEcuPartNumber(anyString()));

        verifyRequestExecuted(mEcuPartNumberRequestMock);
        verify(mEcuPartNumberRequestMock).getResponse();
        verifyStatic(MLog.class, times(1));
        MLog.i(eq(UtilLibraryLog.FUNC_ID),
                eq(UtilLibraryLog.LOG_ID_VCM_ADAPTER_REQUEST_SUBMITTED),
                anyInt(), eq(EcuPartNumberRequest.class.getSimpleName()));
    }

    @Test
    public void REF_28855_UT_014_getEcuSerialNumber_initialized_executed() throws Exception {
        when(mEcuSerialNumberRequestMock.execute(mVehicleConfigManagerMock)).thenReturn(true);
        mVehicleConfigManagerAdapter.initializeConnection(mVehicleConfigManagerMock);
        whenNew(EcuSerialNumberRequest.class).withAnyArguments().
                thenReturn(mEcuSerialNumberRequestMock);
        when(mEcuSerialNumberRequestMock.getResponse()).thenReturn(mCompletableResponseStringMock);

        assertEquals(mCompletableResponseStringMock,
                mVehicleConfigManagerAdapter.getEcuSerialNumber());

        verifyRequestExecuted(mEcuSerialNumberRequestMock);
        verify(mEcuSerialNumberRequestMock).getResponse();
        verifyStatic(MLog.class, times(1));
        MLog.i(eq(UtilLibraryLog.FUNC_ID),
                eq(UtilLibraryLog.LOG_ID_VCM_ADAPTER_REQUEST_SUBMITTED),
                anyInt(), eq(EcuSerialNumberRequest.class.getSimpleName()));
    }

    @Test
    public void REF_28855_UT_015_getPackageVersion_initialized_executed() throws Exception {
        when(mPackageVersionRequestMock.execute(mVehicleConfigManagerMock)).thenReturn(true);
        mVehicleConfigManagerAdapter.initializeConnection(mVehicleConfigManagerMock);
        whenNew(PackageVersionRequest.class).withAnyArguments().
                thenReturn(mPackageVersionRequestMock);
        when(mPackageVersionRequestMock.getResponse()).
                thenReturn(mCompletableResponseByteArrayMock);

        assertEquals(mCompletableResponseByteArrayMock,
                mVehicleConfigManagerAdapter.getPackageVersion());

        verifyRequestExecuted(mPackageVersionRequestMock);
        verify(mPackageVersionRequestMock).getResponse();
        verifyStatic(MLog.class, times(1));
        MLog.i(eq(UtilLibraryLog.FUNC_ID),
                eq(UtilLibraryLog.LOG_ID_VCM_ADAPTER_REQUEST_SUBMITTED),
                anyInt(), eq(PackageVersionRequest.class.getSimpleName()));
    }

    @Test
    public void REF_28855_UT_016_getTbmPresence_initialized_executed() throws Exception {
        when(mTbmPresenceRequestMock.execute(mVehicleConfigManagerMock)).thenReturn(true);
        mVehicleConfigManagerAdapter.initializeConnection(mVehicleConfigManagerMock);
        whenNew(TbmPresenceRequest.class).withAnyArguments().thenReturn(mTbmPresenceRequestMock);
        when(mTbmPresenceRequestMock.getResponse()).
                thenReturn(mCompletableResponseETbmPresenceMock);

        assertEquals(mCompletableResponseETbmPresenceMock,
                mVehicleConfigManagerAdapter.getTbmPresence());

        verifyRequestExecuted(mTbmPresenceRequestMock);
        verify(mTbmPresenceRequestMock).getResponse();
        verifyStatic(MLog.class, times(1));
        MLog.i(eq(UtilLibraryLog.FUNC_ID),
                eq(UtilLibraryLog.LOG_ID_VCM_ADAPTER_REQUEST_SUBMITTED),
                anyInt(), eq(TbmPresenceRequest.class.getSimpleName()));
    }

    @Test
    public void REF_28855_UT_017_getGpsPresence_initialized_executed() throws Exception {
        when(mGpsPresenceRequestMock.execute(mVehicleConfigManagerMock)).thenReturn(true);
        mVehicleConfigManagerAdapter.initializeConnection(mVehicleConfigManagerMock);
        whenNew(GpsPresenceRequest.class).withAnyArguments().thenReturn(mGpsPresenceRequestMock);
        when(mGpsPresenceRequestMock.getResponse()).
                thenReturn(mCompletableResponseEGpsPresenceMock);

        assertEquals(mCompletableResponseEGpsPresenceMock,
                mVehicleConfigManagerAdapter.getGpsPresence());

        verifyRequestExecuted(mGpsPresenceRequestMock);
        verify(mGpsPresenceRequestMock).getResponse();
        verifyStatic(MLog.class, times(1));
        MLog.i(eq(UtilLibraryLog.FUNC_ID),
                eq(UtilLibraryLog.LOG_ID_VCM_ADAPTER_REQUEST_SUBMITTED),
                anyInt(), eq(GpsPresenceRequest.class.getSimpleName()));
    }

    @Test
    public void REF_28855_UT_018_getNavPresence_initialized_executed() throws Exception {
        when(mNavPresenceRequestMock.execute(mVehicleConfigManagerMock)).thenReturn(true);
        mVehicleConfigManagerAdapter.initializeConnection(mVehicleConfigManagerMock);
        whenNew(NavPresenceRequest.class).withAnyArguments().thenReturn(mNavPresenceRequestMock);
        when(mNavPresenceRequestMock.getResponse()).
                thenReturn(mCompletableResponseENavPresenceMock);

        assertEquals(mCompletableResponseENavPresenceMock,
                mVehicleConfigManagerAdapter.getNavPresence());

        verifyRequestExecuted(mNavPresenceRequestMock);
        verify(mNavPresenceRequestMock).getResponse();
        verifyStatic(MLog.class, times(1));
        MLog.i(eq(UtilLibraryLog.FUNC_ID),
                eq(UtilLibraryLog.LOG_ID_VCM_ADAPTER_REQUEST_SUBMITTED),
                anyInt(), eq(NavPresenceRequest.class.getSimpleName()));
    }

    @Test
    public void REF_28855_UT_019_getNavPresence_not_init() throws Exception {
        mVehicleConfigManagerAdapter.terminateConnection();
        whenNew(NavPresenceRequest.class).withAnyArguments().thenReturn(mNavPresenceRequestMock);
        when(mNavPresenceRequestMock.getResponse()).
                thenReturn(mCompletableResponseENavPresenceMock);

        assertEquals(mCompletableResponseENavPresenceMock,
                mVehicleConfigManagerAdapter.getNavPresence());

        verifyRequestNotExecuted(mNavPresenceRequestMock);
        verify(mNavPresenceRequestMock).getResponse();
        verifyStatic(MLog.class, times(1));
        MLog.i(eq(UtilLibraryLog.FUNC_ID),
                eq(UtilLibraryLog.LOG_ID_VCM_ADAPTER_REQUEST_SUBMITTED),
                anyInt(), eq(NavPresenceRequest.class.getSimpleName()));
    }

    @Test
    public void REF_28855_UT_020_getNavPresence_execute_false() throws Exception {
        when(mNavPresenceRequestMock.execute(mVehicleConfigManagerMock)).thenReturn(false);
        mVehicleConfigManagerAdapter.initializeConnection(mVehicleConfigManagerMock);
        whenNew(NavPresenceRequest.class).withAnyArguments().thenReturn(mNavPresenceRequestMock);
        when(mNavPresenceRequestMock.getResponse()).
                thenReturn(mCompletableResponseENavPresenceMock);

        assertEquals(mCompletableResponseENavPresenceMock,
                mVehicleConfigManagerAdapter.getNavPresence());

        verify(mNavPresenceRequestMock).execute(mVehicleConfigManagerMock);
        verify(mNavPresenceRequestMock).submitDeferredRepeatingTask(any());
        verify(mNavPresenceRequestMock).getResponse();
        verifyStatic(MLog.class, times(1));
        MLog.i(eq(UtilLibraryLog.FUNC_ID),
                eq(UtilLibraryLog.LOG_ID_VCM_ADAPTER_REQUEST_SUBMITTED),
                anyInt(), eq(NavPresenceRequest.class.getSimpleName()));
    }

    @Test
    public void REF_28855_UT_021_getVehicleModel_initialized_executed() throws Exception {
        when(mVehicleModelRequestMock.execute(mVehicleConfigManagerMock)).thenReturn(true);
        mVehicleConfigManagerAdapter.initializeConnection(mVehicleConfigManagerMock);
        whenNew(VehicleModelRequest.class).withAnyArguments().thenReturn(mVehicleModelRequestMock);
        when(mVehicleModelRequestMock.getResponse()).
                thenReturn(mCompletableResponseStringMock);

        assertEquals(mCompletableResponseStringMock,
                mVehicleConfigManagerAdapter.getVehicleModel());

        verifyRequestExecuted(mVehicleModelRequestMock);
        verify(mVehicleModelRequestMock).getResponse();
        verifyStatic(MLog.class, times(1));
        MLog.i(eq(UtilLibraryLog.FUNC_ID),
                eq(UtilLibraryLog.LOG_ID_VCM_ADAPTER_REQUEST_SUBMITTED),
                anyInt(), eq(VehicleModelRequest.class.getSimpleName()));
    }

    @Test
    public void REF_28855_UT_022_getVehicleModel_not_init() throws Exception {
        mVehicleConfigManagerAdapter.terminateConnection();
        whenNew(VehicleModelRequest.class).withAnyArguments().thenReturn(mVehicleModelRequestMock);
        when(mVehicleModelRequestMock.getResponse()).
                thenReturn(mCompletableResponseStringMock);

        assertEquals(mCompletableResponseStringMock,
                mVehicleConfigManagerAdapter.getVehicleModel());

        verifyRequestNotExecuted(mVehicleModelRequestMock);
        verify(mVehicleModelRequestMock).getResponse();
        verifyStatic(MLog.class, times(1));
        MLog.i(eq(UtilLibraryLog.FUNC_ID),
                eq(UtilLibraryLog.LOG_ID_VCM_ADAPTER_REQUEST_SUBMITTED),
                anyInt(), eq(VehicleModelRequest.class.getSimpleName()));
    }
}
