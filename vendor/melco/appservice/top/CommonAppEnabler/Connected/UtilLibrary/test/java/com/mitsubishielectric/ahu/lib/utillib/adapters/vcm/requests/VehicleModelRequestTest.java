/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.requests;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.never;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import com.mitsubishielectric.ahu.efw.lib.common.Error;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.lib.utillib.UtilLibraryLog;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
public class VehicleModelRequestTest extends BaseTestRequest<String> {

    private final String PROXI_KEY_NAME = "VEHICLE_MODEL";
    private final String BEV_MODEL_NAME = "500BEV";

    @Before
    public void before() throws Exception {
        mockStatic(UtilLibraryLog.class);
        mockStatic(MLog.class);

        whenNew(VCString.class).withNoArguments().thenReturn(mVCStringMock);
        whenNew(CompletableResponse.class).withAnyArguments()
                .thenReturn(mCompletableResponseMock);

        resetStatic(null, VehicleModelRequest.class, "sCachedVehicleModelStr");
    }

    @After
    public void after() {
        verifyStatic(MLog.class, never());
        MLog.w(UtilLibraryLog.FUNC_ID,
                UtilLibraryLog.LOG_ID_VCM_ADAPTER_DATA_UNPROCESSED_NOT_SUPPORTED);
    }

    @Test
    public void REF_28855_UT_001_constructor() {
        VehicleModelRequest request = new VehicleModelRequest();
        assertNotNull(request);
    }

    @Test
    public void REF_28855_UT_002_getResponse() {
        VehicleModelRequest request = new VehicleModelRequest();
        assertEquals(request.getResponse(), mCompletableResponseMock);
    }

    @Test
    public void REF_28855_UT_003_execute_validResult_cacheEmpty() {
        setupVcmString(Error.ERR_SUCCESS, BEV_MODEL_NAME, PROXI_KEY_NAME);

        VehicleModelRequest request = new VehicleModelRequest();
        assertTrue(request.execute(mVehicleConfigManagerMock));

        verifyStringRequestedInVcm(1, PROXI_KEY_NAME);
        verifyRequestCompleted(1, BEV_MODEL_NAME);
        verifyValueCache(1, BEV_MODEL_NAME);
    }

    @Test
    public void REF_28855_UT_004_execute_validResult_cache() {
        setupVcmString(Error.ERR_SUCCESS, BEV_MODEL_NAME, PROXI_KEY_NAME);

        VehicleModelRequest request = new VehicleModelRequest();
        assertTrue(request.execute(mVehicleConfigManagerMock));
        assertTrue(request.execute(mVehicleConfigManagerMock));

        verifyStringRequestedInVcm(1, PROXI_KEY_NAME);
        verifyRequestCompleted(2, BEV_MODEL_NAME);
        verifyValueCache(1, BEV_MODEL_NAME);
    }

    @Test
    public void REF_28855_UT_005_execute_nullResult() {
        setupVcmString(Error.ERR_FAILED, BEV_MODEL_NAME, PROXI_KEY_NAME);

        VehicleModelRequest request = new VehicleModelRequest();
        assertFalse(request.execute(mVehicleConfigManagerMock));

        verifyStringRequestedInVcm(1, PROXI_KEY_NAME);
        verifyRequestNeverCompleted();
        verifyValueCache(0, null);
    }
}
