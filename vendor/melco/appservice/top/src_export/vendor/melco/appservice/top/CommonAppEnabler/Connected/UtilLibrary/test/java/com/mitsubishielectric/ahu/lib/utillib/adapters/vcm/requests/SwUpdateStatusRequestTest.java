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
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import com.mitsubishielectric.ahu.efw.lib.common.Error;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.lib.utillib.UtilLibraryLog;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.ESwUpdateStatus;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.VehicleConfigManagerAdapter;

import org.junit.After;
import org.junit.Before;
import org.junit.runner.RunWith;
import org.junit.Test;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
public class SwUpdateStatusRequestTest extends BaseTestRequest<ESwUpdateStatus> {

    private final String PROXI_KEY_NAME = "SW_UPDATE_STATUS";

    @Before
    public void before() throws Exception {
        mockStatic(UtilLibraryLog.class);
        mockStatic(MLog.class);

        whenNew(VCByte.class).withNoArguments().thenReturn(mVCByteMock);
        whenNew(CompletableResponse.class).withAnyArguments().thenReturn(mCompletableResponseMock);

        resetStatic(null, SwUpdateStatusRequest.class, "sCachedSwUpdateStatus");
    }

    @After
    public void after() {
        verifyStatic(MLog.class, never());
        MLog.w(UtilLibraryLog.FUNC_ID,
                UtilLibraryLog.LOG_ID_VCM_ADAPTER_DATA_UNPROCESSED_NOT_SUPPORTED);
    }

    @Test
    public void REF_28855_UT_001_constructor() {
        SwUpdateStatusRequest request = new SwUpdateStatusRequest();
        assertNotNull(request);
    }

    @Test
    public void REF_28855_UT_002_getResponse() {
        SwUpdateStatusRequest request = new SwUpdateStatusRequest();
        assertEquals(request.getResponse(), mCompletableResponseMock);
    }

    @Test
    public void REF_28855_UT_003_execute_validResult_cacheEmpty() {
        byte providedData = SW_UPDATE_STATUS_RUNNING;
        ESwUpdateStatus expectedData = ESwUpdateStatus.RUNNING;

        setupVcmByte(Error.ERR_SUCCESS, providedData, PROXI_KEY_NAME);

        SwUpdateStatusRequest request = new SwUpdateStatusRequest();
        assertTrue(request.execute(mVehicleConfigManagerMock));

        verifyByteRequestedInVcm(1, PROXI_KEY_NAME);
        verifyRequestCompleted(1, expectedData);
        verifyValueCache(1, expectedData.ordinal());
    }

    @Test
    public void REF_28855_UT_004_execute_validResult_cache() {
        byte providedData = SW_UPDATE_STATUS_RUNNING;
        ESwUpdateStatus expectedData = ESwUpdateStatus.RUNNING;

        setupVcmByte(Error.ERR_SUCCESS, providedData, PROXI_KEY_NAME);

        SwUpdateStatusRequest request = new SwUpdateStatusRequest();
        assertTrue(request.execute(mVehicleConfigManagerMock));
        assertTrue(request.execute(mVehicleConfigManagerMock));

        verifyByteRequestedInVcm(1, PROXI_KEY_NAME);
        verifyRequestCompleted(2, expectedData);
        verifyValueCache(1, expectedData.ordinal());
    }

    @Test
    public void REF_28855_UT_005_execute_nullResult() {
        byte providedData = SW_UPDATE_STATUS_RUNNING;

        setupVcmByte(Error.ERR_FAILED, providedData, PROXI_KEY_NAME);

        SwUpdateStatusRequest request = new SwUpdateStatusRequest();
        assertFalse(request.execute(mVehicleConfigManagerMock));

        verifyByteRequestedInVcm(1, PROXI_KEY_NAME);
        verifyRequestNeverCompleted();
        verifyValueCache(0, ANY_STRING_FOR_VALUE_CACHE);
    }

    @Test
    public void REF_28855_UT_006_receiveByte_RunningProxiVal() {
        byte providedData = SW_UPDATE_STATUS_RUNNING;
        ESwUpdateStatus expectedData = ESwUpdateStatus.RUNNING;

        setupVcmByte(Error.ERR_SUCCESS, providedData, PROXI_KEY_NAME);

        SwUpdateStatusRequest request = new SwUpdateStatusRequest();
        assertTrue(request.execute(mVehicleConfigManagerMock));

        verifyByteRequestedInVcm(1, PROXI_KEY_NAME);
        verifyRequestCompleted(1, expectedData);
        verifyValueCache(1, expectedData.ordinal());
    }

    @Test
    public void REF_28855_UT_007_receiveByte_failedProxiVal() {
        byte providedData = SW_UPDATE_STATUS_FAILED;
        ESwUpdateStatus expectedData = ESwUpdateStatus.FAILED;

        setupVcmByte(Error.ERR_SUCCESS, providedData, PROXI_KEY_NAME);

        SwUpdateStatusRequest request = new SwUpdateStatusRequest();
        assertTrue(request.execute(mVehicleConfigManagerMock));

        verifyByteRequestedInVcm(1, PROXI_KEY_NAME);
        verifyRequestCompleted(1, expectedData);
        verifyValueCache(1, expectedData.ordinal());
    }

    @Test
    public void REF_28855_UT_008_receiveByte_successfulProxiVal() {
        byte providedData = SW_UPDATE_STATUS_SUCCESSFUL;
        ESwUpdateStatus expectedData = ESwUpdateStatus.SUCCESSFUL;

        setupVcmByte(Error.ERR_SUCCESS, providedData, PROXI_KEY_NAME);

        SwUpdateStatusRequest request = new SwUpdateStatusRequest();
        assertTrue(request.execute(mVehicleConfigManagerMock));

        verifyByteRequestedInVcm(1, PROXI_KEY_NAME);
        verifyRequestCompleted(1, expectedData);
        verifyValueCache(1, expectedData.ordinal());
    }

    @Test
    public void REF_28855_UT_009_receiveByte_InvalidProxiVal() {
        byte providedData = SW_UPDATE_STATUS_INVALID;

        setupVcmByte(Error.ERR_SUCCESS, providedData, PROXI_KEY_NAME);

        SwUpdateStatusRequest request = new SwUpdateStatusRequest();
        assertFalse(request.execute(mVehicleConfigManagerMock));

        verifyByteRequestedInVcm(1, PROXI_KEY_NAME);
        verifyRequestNeverCompleted();
        verifyValueCache(0, ANY_STRING_FOR_VALUE_CACHE);
        verifyStatic(MLog.class);
        MLog.w(eq(UtilLibraryLog.FUNC_ID),
                eq(UtilLibraryLog.LOG_ID_VCM_ADAPTER_REQUEST_DATA_INVALID),
                anyInt(), eq(new Byte(providedData).intValue()));
    }
}
