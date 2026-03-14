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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import com.mitsubishielectric.ahu.efw.lib.common.Error;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.lib.utillib.UtilLibraryLog;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.EClusterDisplayType;

import org.junit.After;
import org.junit.Before;
import org.junit.runner.RunWith;
import org.junit.Test;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
public class ClusterDisplayTypeRequestTest extends BaseTestRequest<EClusterDisplayType> {

    private final String PROXI_KEY_NAME = "PROXI_CLUSTER_DISPLAY_TYPE";

    @Before
    public void before() throws Exception {
        mockStatic(UtilLibraryLog.class);
        mockStatic(MLog.class);

        whenNew(VCByte.class).withNoArguments().thenReturn(mVCByteMock);
        whenNew(CompletableResponse.class).withAnyArguments()
                .thenReturn(mCompletableResponseMock);

        resetStatic(null, ClusterDisplayTypeRequest.class, "sCachedClusterDisplayType");
    }

    @After
    public void after() {
        verifyStatic(MLog.class, never());
        MLog.w(UtilLibraryLog.FUNC_ID,
                UtilLibraryLog.LOG_ID_VCM_ADAPTER_DATA_UNPROCESSED_NOT_SUPPORTED);
    }

    @Test
    public void REF_28855_UT_001_constructor() {
        ClusterDisplayTypeRequest request = new ClusterDisplayTypeRequest();
        assertNotNull(request);
    }

    @Test
    public void REF_28855_UT_002_getResponse() {
        ClusterDisplayTypeRequest request = new ClusterDisplayTypeRequest();
        assertEquals(request.getResponse(), mCompletableResponseMock);
    }

    @Test
    public void REF_28855_UT_003_execute_validResult_cacheEmpty() {
        byte providedData = CLUSTER_DISPLAY_TYPE_MEDIUM;
        EClusterDisplayType expectedData = EClusterDisplayType.MEDIUM;

        setupVcmByte(Error.ERR_SUCCESS, providedData, PROXI_KEY_NAME);

        ClusterDisplayTypeRequest request = new ClusterDisplayTypeRequest();
        assertTrue(request.execute(mVehicleConfigManagerMock));

        verifyByteRequestedInVcm(1, PROXI_KEY_NAME);
        verifyRequestCompleted(1, expectedData);
        verifyValueCache(1, expectedData.ordinal());
    }

    @Test
    public void REF_28855_UT_004_execute_validResult_cache() {
        byte providedData = CLUSTER_DISPLAY_TYPE_MEDIUM;
        EClusterDisplayType expectedData = EClusterDisplayType.MEDIUM;

        setupVcmByte(Error.ERR_SUCCESS, providedData, PROXI_KEY_NAME);

        ClusterDisplayTypeRequest request = new ClusterDisplayTypeRequest();
        assertTrue(request.execute(mVehicleConfigManagerMock));
        assertTrue(request.execute(mVehicleConfigManagerMock));

        verifyByteRequestedInVcm(1, PROXI_KEY_NAME);
        verifyRequestCompleted(2, expectedData);
        verifyValueCache(1, expectedData.ordinal());
    }

    @Test
    public void REF_28855_UT_005_execute_nullResult() {
        byte providedData = CLUSTER_DISPLAY_TYPE_MEDIUM;

        setupVcmByte(Error.ERR_FAILED, providedData, PROXI_KEY_NAME);

        ClusterDisplayTypeRequest request = new ClusterDisplayTypeRequest();
        assertFalse(request.execute(mVehicleConfigManagerMock));

        verifyByteRequestedInVcm(1, PROXI_KEY_NAME);
        verifyRequestNeverCompleted();
        verifyValueCache(0, ANY_STRING_FOR_VALUE_CACHE);
    }

    @Test
    public void REF_28855_UT_006_receiveByte_NoAvailableProxiVal() {
        byte providedData = CLUSTER_DISPLAY_TYPE_NO_AVAILABLE;
        EClusterDisplayType expectedData = EClusterDisplayType.NO_AVAILABLE;

        setupVcmByte(Error.ERR_SUCCESS, providedData, PROXI_KEY_NAME);

        ClusterDisplayTypeRequest request = new ClusterDisplayTypeRequest();
        assertTrue(request.execute(mVehicleConfigManagerMock));

        verifyByteRequestedInVcm(1, PROXI_KEY_NAME);
        verifyRequestCompleted(1, expectedData);
        verifyValueCache(1, expectedData.ordinal());
    }

    @Test
    public void REF_28855_UT_007_receiveByte_baseProxiVal() {
        byte providedData = CLUSTER_DISPLAY_TYPE_BASE;
        EClusterDisplayType expectedData = EClusterDisplayType.BASE;

        setupVcmByte(Error.ERR_SUCCESS, providedData, PROXI_KEY_NAME);

        ClusterDisplayTypeRequest request = new ClusterDisplayTypeRequest();
        assertTrue(request.execute(mVehicleConfigManagerMock));

        verifyByteRequestedInVcm(1, PROXI_KEY_NAME);
        verifyRequestCompleted(1, expectedData);
        verifyValueCache(1, expectedData.ordinal());
    }

    @Test
    public void REF_28855_UT_008_receiveByte_highProxiVal() {
        byte providedData = CLUSTER_DISPLAY_TYPE_HIGH;
        EClusterDisplayType expectedData = EClusterDisplayType.HIGH;

        setupVcmByte(Error.ERR_SUCCESS, providedData, PROXI_KEY_NAME);

        ClusterDisplayTypeRequest request = new ClusterDisplayTypeRequest();
        assertTrue(request.execute(mVehicleConfigManagerMock));

        verifyByteRequestedInVcm(1, PROXI_KEY_NAME);
        verifyRequestCompleted(1, expectedData);
        verifyValueCache(1, expectedData.ordinal());
    }

    @Test
    public void REF_28855_UT_009_receiveByte_TFTBWProxiVal() {
        byte providedData = CLUSTER_DISPLAY_TYPE_TFT_B_W;
        EClusterDisplayType expectedData = EClusterDisplayType.TFT_B_W;

        setupVcmByte(Error.ERR_SUCCESS, providedData, PROXI_KEY_NAME);

        ClusterDisplayTypeRequest request = new ClusterDisplayTypeRequest();
        assertTrue(request.execute(mVehicleConfigManagerMock));

        verifyByteRequestedInVcm(1, PROXI_KEY_NAME);
        verifyRequestCompleted(1, expectedData);
        verifyValueCache(1, expectedData.ordinal());
    }

    @Test
    public void REF_28855_UT_010_receiveByte_TFTColorProxiVal() {
        byte providedData = CLUSTER_DISPLAY_TYPE_TFT_COLOR;
        EClusterDisplayType expectedData = EClusterDisplayType.TFT_COLOR;

        setupVcmByte(Error.ERR_SUCCESS, providedData, PROXI_KEY_NAME);

        ClusterDisplayTypeRequest request = new ClusterDisplayTypeRequest();
        assertTrue(request.execute(mVehicleConfigManagerMock));

        verifyByteRequestedInVcm(1, PROXI_KEY_NAME);
        verifyRequestCompleted(1, expectedData);
        verifyValueCache(1, expectedData.ordinal());
    }

    @Test
    public void REF_28855_UT_011_receiveByte_TFTColorProxiVal() {
        byte providedData = CLUSTER_DISPLAY_TYPE_TFT_COLOR;
        EClusterDisplayType expectedData = EClusterDisplayType.TFT_COLOR;

        setupVcmByte(Error.ERR_SUCCESS, providedData, PROXI_KEY_NAME);

        ClusterDisplayTypeRequest request = new ClusterDisplayTypeRequest();
        assertTrue(request.execute(mVehicleConfigManagerMock));

        verifyByteRequestedInVcm(1, PROXI_KEY_NAME);
        verifyRequestCompleted(1, expectedData);
        verifyValueCache(1, expectedData.ordinal());
    }

    @Test
    public void REF_28855_UT_012_receiveByte_InvalidProxiVal() {
        byte providedData = CLUSTER_DISPLAY_TYPE_INVALID;

        setupVcmByte(Error.ERR_SUCCESS, providedData, PROXI_KEY_NAME);

        ClusterDisplayTypeRequest request = new ClusterDisplayTypeRequest();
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
