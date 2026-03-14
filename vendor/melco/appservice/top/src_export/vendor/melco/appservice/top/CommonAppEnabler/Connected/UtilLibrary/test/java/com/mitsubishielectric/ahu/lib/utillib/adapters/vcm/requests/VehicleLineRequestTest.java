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
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import com.mitsubishielectric.ahu.efw.lib.common.Error;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.lib.utillib.UtilLibraryLog;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.ECanArchi;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.EVehicleLine;

import org.junit.After;
import org.junit.Before;
import org.junit.runner.RunWith;
import org.junit.Test;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
public class VehicleLineRequestTest extends BaseTestRequest<EVehicleLine> {

    private static final String PROXI_KEY_NAME_PNET = "PNET_PROXI_VEHICLE_LINE";
    private static final String PROXI_KEY_NAME_ATL = "PROXI_VEHICLE_LINE_CONFIGURATION";

    @Before
    public void before() throws Exception {
        mockStatic(UtilLibraryLog.class);
        mockStatic(MLog.class);

        whenNew(CompletableResponse.class).withAnyArguments().thenReturn(mCompletableResponseMock);
        whenNew(VCByte.class).withNoArguments().thenReturn(mVCByteMock);
        whenNew(CanArchiRequest.class).withAnyArguments().thenReturn(mCanArchiRequestMock);
        when(mCanArchiRequestMock.getResponse())
                .thenReturn(mCompletableResponseECanArchiMock);

        resetStatic(null, VehicleLineRequest.class, "sCachedVehicleLine");
    }

    @After
    public void after() {
        verifyStatic(MLog.class, never());
        MLog.w(UtilLibraryLog.FUNC_ID,
                UtilLibraryLog.LOG_ID_VCM_ADAPTER_DATA_UNPROCESSED_NOT_SUPPORTED);
    }

    @Test
    public void REF_28855_UT_001_constructor() {
        VehicleLineRequest vehLineReq = new VehicleLineRequest();
        assertNotNull(vehLineReq);
    }

    @Test
    public void REF_28855_UT_002_getResponse() {
        VehicleLineRequest vehLineReq = new VehicleLineRequest();
        assertEquals(vehLineReq.getResponse(), mCompletableResponseMock);
    }

    @Test
    public void REF_28855_UT_003_execute_validResult_cacheEmpty() {
        byte providedData = VEHLINE_RU;
        EVehicleLine expectedData = EVehicleLine.RU;

        setupCanArchi(true, ECanArchi.PNET);
        setupVcmByte(Error.ERR_SUCCESS, providedData, PROXI_KEY_NAME_PNET);

        VehicleLineRequest vehLineReq = new VehicleLineRequest();
        assertTrue(vehLineReq.execute(mVehicleConfigManagerMock));

        verifyByteRequestedInVcm(1, PROXI_KEY_NAME_PNET);
        verifyRequestCompleted(1, expectedData);
        verifyValueCache(1, expectedData.ordinal());
    }

    @Test
    public void REF_28855_UT_004_execute_validResult_cache() {
        byte providedData = VEHLINE_RU;
        EVehicleLine expectedData = EVehicleLine.RU;

        setupCanArchi(true, ECanArchi.PNET);
        setupVcmByte(Error.ERR_SUCCESS, providedData, PROXI_KEY_NAME_PNET);

        VehicleLineRequest vehLineReq = new VehicleLineRequest();
        assertTrue(vehLineReq.execute(mVehicleConfigManagerMock));
        assertTrue(vehLineReq.execute(mVehicleConfigManagerMock));

        verifyByteRequestedInVcm(1, PROXI_KEY_NAME_PNET);
        verifyRequestCompleted(2, expectedData);
        verifyValueCache(1, expectedData.ordinal());
    }

    @Test
    public void REF_28855_UT_005_execute_nullResult() {
        byte providedData = VEHLINE_RU;
        EVehicleLine expectedData = EVehicleLine.RU;

        setupCanArchi(true, ECanArchi.PNET);
        setupVcmByte(Error.ERR_FAILED, providedData, PROXI_KEY_NAME_PNET);

        VehicleLineRequest vehLineReq = new VehicleLineRequest();
        assertFalse(vehLineReq.execute(mVehicleConfigManagerMock));

        verifyByteRequestedInVcm(1, PROXI_KEY_NAME_PNET);
        verifyRequestNeverCompleted();
        verifyValueCache(0, ANY_STRING_FOR_VALUE_CACHE);
    }

    @Test
    public void REF_28855_UT_006_resolveName_notExecuted() {
        byte providedData = VEHLINE_RU;
        EVehicleLine expectedData = EVehicleLine.RU;

        setupCanArchi(false, ECanArchi.PNET);
        setupVcmByte(Error.ERR_SUCCESS, providedData, PROXI_KEY_NAME_PNET);

        VehicleLineRequest vehLineReq = new VehicleLineRequest();
        assertFalse(vehLineReq.execute(mVehicleConfigManagerMock));

        verifyByteRequestedInVcm(0, PROXI_KEY_NAME_PNET);
        verifyRequestNeverCompleted();
        verifyValueCache(0, ANY_STRING_FOR_VALUE_CACHE);
    }

    @Test
    public void REF_28855_UT_007_resolveName_responseNull() {
        byte providedData = VEHLINE_RU;
        EVehicleLine expectedData = EVehicleLine.RU;

        setupCanArchi(true, null);
        setupVcmByte(Error.ERR_SUCCESS, providedData, PROXI_KEY_NAME_PNET);

        VehicleLineRequest vehLineReq = new VehicleLineRequest();
        assertFalse(vehLineReq.execute(mVehicleConfigManagerMock));

        verifyByteRequestedInVcm(0, PROXI_KEY_NAME_PNET);
        verifyRequestNeverCompleted();
        verifyValueCache(0, ANY_STRING_FOR_VALUE_CACHE);
    }

    @Test
    public void REF_28855_UT_008_resolveName_PNET() {
        byte providedData = VEHLINE_RU;
        EVehicleLine expectedData = EVehicleLine.RU;

        setupCanArchi(true, ECanArchi.PNET);
        setupVcmByte(Error.ERR_SUCCESS, providedData, PROXI_KEY_NAME_PNET);

        VehicleLineRequest vehLineReq = new VehicleLineRequest();
        assertTrue(vehLineReq.execute(mVehicleConfigManagerMock));

        verifyByteRequestedInVcm(1, PROXI_KEY_NAME_PNET);
        verifyRequestCompleted(1, expectedData);
        verifyValueCache(1, expectedData.ordinal());
    }

    @Test
    public void REF_28855_UT_009_resolveName_PNET2() {
        byte providedData = VEHLINE_DT23;
        EVehicleLine expectedData = EVehicleLine.DT23;

        setupCanArchi(true, ECanArchi.PNET2);
        setupVcmByte(Error.ERR_SUCCESS, providedData, PROXI_KEY_NAME_PNET);

        VehicleLineRequest vehLineReq = new VehicleLineRequest();
        assertTrue(vehLineReq.execute(mVehicleConfigManagerMock));

        verifyByteRequestedInVcm(1, PROXI_KEY_NAME_PNET);
        verifyRequestCompleted(1, expectedData);
        verifyValueCache(1, expectedData.ordinal());
    }

    @Test
    public void REF_28855_UT_010_resolveName_ATL() {
        byte providedData = VEHLINE_DT25;
        EVehicleLine expectedData = EVehicleLine.DT25;

        setupCanArchi(true, ECanArchi.ATL_H);
        setupVcmByte(Error.ERR_SUCCESS, providedData, PROXI_KEY_NAME_ATL);

        VehicleLineRequest vehLineReq = new VehicleLineRequest();
        assertTrue(vehLineReq.execute(mVehicleConfigManagerMock));

        verifyByteRequestedInVcm(1, PROXI_KEY_NAME_ATL);
        verifyRequestCompleted(1, expectedData);
        verifyValueCache(1, expectedData.ordinal());
    }

    @Test
    public void REF_28855_UT_011_receiveByte_DT25() {
        byte providedData = VEHLINE_DT25;
        EVehicleLine expectedData = EVehicleLine.DT25;

        setupCanArchi(true, ECanArchi.ATL_H);
        setupVcmByte(Error.ERR_SUCCESS, providedData, PROXI_KEY_NAME_ATL);

        VehicleLineRequest vehLineReq = new VehicleLineRequest();
        assertTrue(vehLineReq.execute(mVehicleConfigManagerMock));

        verifyByteRequestedInVcm(1, PROXI_KEY_NAME_ATL);
        verifyRequestCompleted(1, expectedData);
        verifyValueCache(1, expectedData.ordinal());
    }

    @Test
    public void REF_28855_UT_012_receiveByte_DT23() {
        byte providedData = VEHLINE_DT23;
        EVehicleLine expectedData = EVehicleLine.DT23;

        setupCanArchi(true, ECanArchi.PNET);
        setupVcmByte(Error.ERR_SUCCESS, providedData, PROXI_KEY_NAME_PNET);


        VehicleLineRequest vehLineReq = new VehicleLineRequest();
        assertTrue(vehLineReq.execute(mVehicleConfigManagerMock));

        verifyByteRequestedInVcm(1, PROXI_KEY_NAME_PNET);
        verifyRequestCompleted(1, expectedData);
        verifyValueCache(1, expectedData.ordinal());
    }

    @Test
    public void REF_28855_UT_013_receiveByte_DJ() {
        byte providedData = VEHLINE_DJ;
        EVehicleLine expectedData = EVehicleLine.DJ;

        setupCanArchi(true, ECanArchi.PNET);
        setupVcmByte(Error.ERR_SUCCESS, providedData, PROXI_KEY_NAME_PNET);

        VehicleLineRequest vehLineReq = new VehicleLineRequest();
        assertTrue(vehLineReq.execute(mVehicleConfigManagerMock));

        verifyByteRequestedInVcm(1, PROXI_KEY_NAME_PNET);
        verifyRequestCompleted(1, expectedData);
        verifyValueCache(1, expectedData.ordinal());
    }

    @Test
    public void REF_28855_UT_014_receiveByte_D2() {
        byte providedData = VEHLINE_D2;
        EVehicleLine expectedData = EVehicleLine.D2;

        setupCanArchi(true, ECanArchi.PNET);
        setupVcmByte(Error.ERR_SUCCESS, providedData, PROXI_KEY_NAME_PNET);

        VehicleLineRequest vehLineReq = new VehicleLineRequest();
        assertTrue(vehLineReq.execute(mVehicleConfigManagerMock));

        verifyByteRequestedInVcm(1, PROXI_KEY_NAME_PNET);
        verifyRequestCompleted(1, expectedData);
        verifyValueCache(1, expectedData.ordinal());
    }

    @Test
    public void REF_28855_UT_015_receiveByte_RU() {
        byte providedData = VEHLINE_RU;
        EVehicleLine expectedData = EVehicleLine.RU;

        setupCanArchi(true, ECanArchi.PNET);
        setupVcmByte(Error.ERR_SUCCESS, providedData, PROXI_KEY_NAME_PNET);

        VehicleLineRequest vehLineReq = new VehicleLineRequest();
        assertTrue(vehLineReq.execute(mVehicleConfigManagerMock));

        verifyByteRequestedInVcm(1, PROXI_KEY_NAME_PNET);
        verifyRequestCompleted(1, expectedData);
        verifyValueCache(1, expectedData.ordinal());
    }

    @Test
    public void REF_28855_UT_016_receiveByte_invalid() {
        byte providedData = VEHLINE_INVALID;
        EVehicleLine expectedData = null;

        setupCanArchi(true, ECanArchi.PNET);
        setupVcmByte(Error.ERR_SUCCESS, providedData, PROXI_KEY_NAME_PNET);

        VehicleLineRequest vehLineReq = new VehicleLineRequest();
        assertFalse(vehLineReq.execute(mVehicleConfigManagerMock));

        verifyByteRequestedInVcm(1, PROXI_KEY_NAME_PNET);
        verifyRequestNeverCompleted();
        verifyValueCache(0, ANY_STRING_FOR_VALUE_CACHE);
        verifyStatic(MLog.class, times(1));
        MLog.w(eq(UtilLibraryLog.FUNC_ID),
                eq(UtilLibraryLog.LOG_ID_VCM_ADAPTER_REQUEST_DATA_INVALID),
                anyInt(), eq(new Byte(providedData).intValue()));
    }
}
