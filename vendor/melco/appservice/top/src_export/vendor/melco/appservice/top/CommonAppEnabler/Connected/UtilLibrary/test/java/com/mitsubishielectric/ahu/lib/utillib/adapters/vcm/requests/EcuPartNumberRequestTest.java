/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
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
import org.junit.runner.RunWith;
import org.junit.Test;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
public class EcuPartNumberRequestTest extends BaseTestRequest<String> {
    private final String PROXI_ECU_PART_NUM_KEY_NAME = "ECU_PART_NUMBER";
    private final String PROXI_ECU_SPACE_PART_NUM_KEY_NAME = "ECU_SPARE_PART_NUMBER";
    private final String NAFTA_REGION_NAME = "NAFTA";
    private final String OTHER_REGION_NAME = "OTHER";
    private final String ANY_PART_NUMBER = "some part number";

    @Before
    public void before() throws Exception {
        mockStatic(UtilLibraryLog.class);
        mockStatic(MLog.class);

        whenNew(VCString.class).withNoArguments().thenReturn(mVCStringMock);
        whenNew(CompletableResponse.class).withAnyArguments()
                .thenReturn(mCompletableResponseMock);

        resetStatic(null, EcuPartNumberRequest.class, "sCachedEcuPartNumber");
    }

    @After
    public void after() {
        verifyStatic(MLog.class, never());
        MLog.w(UtilLibraryLog.FUNC_ID,
                UtilLibraryLog.LOG_ID_VCM_ADAPTER_DATA_UNPROCESSED_NOT_SUPPORTED);
    }

    @Test
    public void REF_28855_UT_001_constructor() {
        EcuPartNumberRequest request = new EcuPartNumberRequest(NAFTA_REGION_NAME);
        assertNotNull(request);
    }

    @Test
    public void REF_28855_UT_002_getResponse() {
        EcuPartNumberRequest request = new EcuPartNumberRequest(NAFTA_REGION_NAME);
        assertEquals(request.getResponse(), mCompletableResponseMock);
    }

    @Test
    public void REF_28855_UT_003_execute_validResult_cacheEmpty() {
        setupVcmString(Error.ERR_SUCCESS, ANY_PART_NUMBER, PROXI_ECU_PART_NUM_KEY_NAME);

        EcuPartNumberRequest request = new EcuPartNumberRequest(NAFTA_REGION_NAME);
        assertTrue(request.execute(mVehicleConfigManagerMock));

        verifyStringRequestedInVcm(1, PROXI_ECU_PART_NUM_KEY_NAME);
        verifyRequestCompleted(1, ANY_PART_NUMBER);
        verifyValueCache(1, ANY_PART_NUMBER);
    }

    @Test
    public void REF_28855_UT_004_execute_validResult_cache() {
        setupVcmString(Error.ERR_SUCCESS, ANY_PART_NUMBER, PROXI_ECU_PART_NUM_KEY_NAME);

        EcuPartNumberRequest request = new EcuPartNumberRequest(NAFTA_REGION_NAME);
        assertTrue(request.execute(mVehicleConfigManagerMock));
        assertTrue(request.execute(mVehicleConfigManagerMock));

        verifyStringRequestedInVcm(1, PROXI_ECU_PART_NUM_KEY_NAME);
        verifyRequestCompleted(2, ANY_PART_NUMBER);
        verifyValueCache(1, ANY_PART_NUMBER);
    }

    @Test
    public void REF_28855_UT_005_execute_nullResult() {
        setupVcmString(Error.ERR_FAILED, ANY_PART_NUMBER, PROXI_ECU_SPACE_PART_NUM_KEY_NAME);

        EcuPartNumberRequest request = new EcuPartNumberRequest(OTHER_REGION_NAME);
        assertFalse(request.execute(mVehicleConfigManagerMock));

        verifyStringRequestedInVcm(1, PROXI_ECU_SPACE_PART_NUM_KEY_NAME);
        verifyRequestNeverCompleted();
        verifyValueCache(0, null);
    }
}
