/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.requests;

import static com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstantsTest.*;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import com.mitsubishielectric.ahu.efw.lib.common.Error;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.utillib.UtilLibraryLog;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.ECanArchi;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.EVehicleLine;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.VehicleConfigManagerAdapter;

import org.junit.After;
import org.junit.Before;
import org.junit.runner.RunWith;
import org.junit.Test;
import org.mockito.Mock;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
public class CanArchiRequestTest extends BaseTestRequest<ECanArchi> {

    private static final String PROXI_KEY_NAME = "CAN_ARCHI";

    @Mock private CompletableResponse<EVehicleLine> mCompletableResponseEVehicleLineMock;

    private VehicleConfigManagerAdapter mVehicleConfigManagerAdapterMock;

    @Before
    public void before() throws Exception {
        mockStatic(MLog.class);
        mockStatic(VehicleConfigManagerAdapter.class);

        mVehicleConfigManagerAdapterMock = mock(VehicleConfigManagerAdapter.class);

        whenNew(VCByte.class).withNoArguments().thenReturn(mVCByteMock);
        whenNew(CompletableResponse.class).withAnyArguments()
                .thenReturn(mCompletableResponseMock);
        when(VehicleConfigManagerAdapter.getInstance())
                .thenReturn(mVehicleConfigManagerAdapterMock);
        when(mVehicleConfigManagerAdapterMock.getVehicleLine())
                .thenReturn(mCompletableResponseEVehicleLineMock);

        resetStatic(null, CanArchiRequest.class, "sCachedCanArchi");
    }

    @After
    public void after() {
        verifyStatic(MLog.class, never());
        MLog.w(UtilLibraryLog.FUNC_ID,
                UtilLibraryLog.LOG_ID_VCM_ADAPTER_DATA_UNPROCESSED_NOT_SUPPORTED);
    }

    @Test
    public void REF_28855_UT_001_constructor() {
        CanArchiRequest canArchiReq = new CanArchiRequest(true);
        assertNotNull(canArchiReq);
    }

    @Test
    public void REF_28855_UT_002_getResponse() {
        CanArchiRequest canArchiReq = new CanArchiRequest(true);
        assertEquals(canArchiReq.getResponse(), mCompletableResponseMock);
    }

    @Test
    public void REF_28855_UT_003_execute_validResult_cacheEmpty() {
        byte providedData = CANARCHI_ATLH;
        ECanArchi expectedData = ECanArchi.ATL_H;

        setupVcmByte(Error.ERR_SUCCESS, providedData, PROXI_KEY_NAME);

        CanArchiRequest canArchiReq = new CanArchiRequest(true);
        assertTrue(canArchiReq.execute(mVehicleConfigManagerMock));

        verifyByteRequestedInVcm(1, PROXI_KEY_NAME);
        verifyRequestCompleted(1, expectedData);
        verifyValueCache(1, expectedData.ordinal());
    }

    @Test
    public void REF_28855_UT_004_execute_validResult_cache() {
        byte providedData = CANARCHI_ATLH;
        ECanArchi expectedData = ECanArchi.ATL_H;

        setupVcmByte(Error.ERR_SUCCESS, providedData, PROXI_KEY_NAME);

        CanArchiRequest canArchiReq = new CanArchiRequest(true);
        assertTrue(canArchiReq.execute(mVehicleConfigManagerMock));
        assertTrue(canArchiReq.execute(mVehicleConfigManagerMock));

        verifyByteRequestedInVcm(1, PROXI_KEY_NAME);
        verifyRequestCompleted(2, expectedData);
        verifyValueCache(1, expectedData.ordinal());
    }

    @Test
    public void REF_28855_UT_005_execute_nullResult() {
        byte providedData = CANARCHI_ATLH;

        setupVcmByte(Error.ERR_FAILED, providedData, PROXI_KEY_NAME);

        CanArchiRequest canArchiReq = new CanArchiRequest(true);
        assertFalse(canArchiReq.execute(mVehicleConfigManagerMock));

        verifyByteRequestedInVcm(1, PROXI_KEY_NAME);
        verifyRequestNeverCompleted();
        verifyValueCache(0, ANY_STRING_FOR_VALUE_CACHE);
    }

    @Test
    public void REF_28855_UT_006_receiveByte_PNET_notResolve() {
        byte providedData = CANARCHI_PNET;
        ECanArchi expectedData = ECanArchi.PNET;

        setupVcmByte(Error.ERR_SUCCESS, providedData, PROXI_KEY_NAME);

        CanArchiRequest canArchiReq = new CanArchiRequest(false);
        assertTrue(canArchiReq.execute(mVehicleConfigManagerMock));

        verify(mVehicleConfigManagerAdapterMock, never()).getVehicleLine();
        verifyByteRequestedInVcm(1, PROXI_KEY_NAME);
        verifyRequestCompleted(1, expectedData);
        verifyValueCache(0, ANY_STRING_FOR_VALUE_CACHE);
    }

    @Test
    public void REF_28855_UT_007_receiveByte_PNET_resolve() {
        byte providedData = CANARCHI_PNET;
        ECanArchi expectedData = ECanArchi.PNET;

        setupVcmByte(Error.ERR_SUCCESS, providedData, PROXI_KEY_NAME);

        when(mCompletableResponseEVehicleLineMock.isDone())
                .thenReturn(true);
        when(mCompletableResponseEVehicleLineMock.getNow())
                .thenReturn(EVehicleLine.RU);

        CanArchiRequest canArchiReq = new CanArchiRequest(true);
        assertTrue(canArchiReq.execute(mVehicleConfigManagerMock));

        verify(mVehicleConfigManagerAdapterMock, times(1)).getVehicleLine();
        verifyByteRequestedInVcm(1, PROXI_KEY_NAME);
        verifyRequestCompleted(1, expectedData);
        verifyValueCache(1, expectedData.ordinal());
    }

    @Test
    public void REF_28855_UT_008_receiveByte_PNET2_resolve() {
        byte providedData = CANARCHI_PNET;
        ECanArchi expectedData = ECanArchi.PNET2;

        setupVcmByte(Error.ERR_SUCCESS, providedData, PROXI_KEY_NAME);

        when(mCompletableResponseEVehicleLineMock.isDone())
                .thenReturn(true);
        when(mCompletableResponseEVehicleLineMock.getNow())
                .thenReturn(EVehicleLine.DT23);

        CanArchiRequest canArchiReq = new CanArchiRequest(true);
        assertTrue(canArchiReq.execute(mVehicleConfigManagerMock));

        verify(mVehicleConfigManagerAdapterMock, times(1)).getVehicleLine();
        verifyByteRequestedInVcm(1, PROXI_KEY_NAME);
        verifyRequestCompleted(1, expectedData);
        verifyValueCache(1, expectedData.ordinal());
    }

    @Test
    public void REF_28855_UT_009_receiveByte_PNET2_resolve_notDone() {
        byte providedData = CANARCHI_PNET;
        ECanArchi expectedData = ECanArchi.PNET;

        setupVcmByte(Error.ERR_SUCCESS, providedData, PROXI_KEY_NAME);

        when(mCompletableResponseEVehicleLineMock.isDone())
                .thenReturn(false);

        CanArchiRequest canArchiReq = new CanArchiRequest(true);
        assertTrue(canArchiReq.execute(mVehicleConfigManagerMock));

        verify(mVehicleConfigManagerAdapterMock, times(1)).getVehicleLine();
        verifyByteRequestedInVcm(1, PROXI_KEY_NAME);
        verifyRequestCompleted(1, expectedData);
        verifyValueCache(1, expectedData.ordinal());
    }

    @Test
    public void REF_28855_UT_010_receiveByte_PNET2_resolve_notDT23() {
        byte providedData = CANARCHI_PNET;
        ECanArchi expectedData = ECanArchi.PNET;

        setupVcmByte(Error.ERR_SUCCESS, providedData, PROXI_KEY_NAME);

        when(mCompletableResponseEVehicleLineMock.isDone())
                .thenReturn(true);
        when(mCompletableResponseEVehicleLineMock.getNow())
                .thenReturn(EVehicleLine.RU);

        CanArchiRequest canArchiReq = new CanArchiRequest(true);
        assertTrue(canArchiReq.execute(mVehicleConfigManagerMock));

        verify(mVehicleConfigManagerAdapterMock, times(1)).getVehicleLine();
        verifyByteRequestedInVcm(1, PROXI_KEY_NAME);
        verifyRequestCompleted(1, expectedData);
        verifyValueCache(1, expectedData.ordinal());
    }

    @Test
    public void REF_28855_UT_011_receiveByte_ATLH() {
        byte providedData = CANARCHI_ATLH;
        ECanArchi expectedData = ECanArchi.ATL_H;

        setupVcmByte(Error.ERR_SUCCESS, providedData, PROXI_KEY_NAME);

        CanArchiRequest canArchiReq = new CanArchiRequest(true);
        assertTrue(canArchiReq.execute(mVehicleConfigManagerMock));

        verifyByteRequestedInVcm(1, PROXI_KEY_NAME);
        verifyRequestCompleted(1, expectedData);
        verifyValueCache(1, expectedData.ordinal());
    }

    @Test
    public void REF_28855_UT_012_receiveByte_ATLM() {
        byte providedData = CANARCHI_ATLM;
        ECanArchi expectedData = ECanArchi.ATL_M;

        setupVcmByte(Error.ERR_SUCCESS, providedData, PROXI_KEY_NAME);

        CanArchiRequest canArchiReq = new CanArchiRequest(true);
        assertTrue(canArchiReq.execute(mVehicleConfigManagerMock));

        verifyByteRequestedInVcm(1, PROXI_KEY_NAME);
        verifyRequestCompleted(1, expectedData);
        verifyValueCache(1, expectedData.ordinal());
    }

    @Test
    public void REF_28855_UT_013_receiveByte_UNSUPPORTED() {
        byte providedData = CANARCHI_ATLL;
        ECanArchi expectedData = ECanArchi.UNSUPPORTED;

        setupVcmByte(Error.ERR_SUCCESS, providedData, PROXI_KEY_NAME);

        CanArchiRequest canArchiReq = new CanArchiRequest(true);
        assertTrue(canArchiReq.execute(mVehicleConfigManagerMock));

        verifyByteRequestedInVcm(1, PROXI_KEY_NAME);
        verifyRequestCompleted(1, expectedData);
        verifyValueCache(1, expectedData.ordinal());
    }

    @Test
    public void REF_28855_UT_014_receiveByte_invalid() {
        byte providedData = CANARCHI_INVALID;
        ECanArchi expectedData = ECanArchi.ATL_H;

        setupVcmByte(Error.ERR_SUCCESS, providedData, PROXI_KEY_NAME);

        CanArchiRequest canArchiReq = new CanArchiRequest(true);
        assertFalse(canArchiReq.execute(mVehicleConfigManagerMock));

        verifyByteRequestedInVcm(1, PROXI_KEY_NAME);
        verifyRequestNeverCompleted();
        verifyValueCache(0, ANY_STRING_FOR_VALUE_CACHE);
        verifyStatic(MLog.class, times(1));
        MLog.w(eq(UtilLibraryLog.FUNC_ID),
                eq(UtilLibraryLog.LOG_ID_VCM_ADAPTER_REQUEST_DATA_INVALID),
                anyInt(), eq(new Byte(providedData).intValue()));
    }
}
