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
import static org.mockito.Mockito.never;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import com.mitsubishielectric.ahu.efw.lib.common.Error;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.lib.utillib.UtilLibraryLog;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.EEcuPresence;

import org.junit.After;
import org.junit.Before;
import org.junit.runner.RunWith;
import org.junit.Test;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
public class EcuKeyPresenceRequestTest extends BaseTestRequest<EEcuPresence> {
    private final String PROXI_KEY_1 = "PROXI_CAN_NODE_0";
    private final String PROXI_KEY_2 = "PROXI_CAN_NODE_1";

    @Before
    public void before() throws Exception {
        mockStatic(UtilLibraryLog.class);
        mockStatic(MLog.class);

        whenNew(VCByte.class).withNoArguments().thenReturn(mVCByteMock);
        whenNew(CompletableResponse.class).withAnyArguments()
                .thenReturn(mCompletableResponseMock);
    }

    @After
    public void after() {
        verifyStatic(MLog.class, never());
        MLog.w(UtilLibraryLog.FUNC_ID,
                UtilLibraryLog.LOG_ID_VCM_ADAPTER_DATA_UNPROCESSED_NOT_SUPPORTED);
    }

    @Test
    public void REF_28855_UT_001_constructor() {
        EcuKeyPresenceRequest request = new EcuKeyPresenceRequest(PROXI_KEY_1);
        assertNotNull(request);
    }

    @Test
    public void REF_28855_UT_002_getResponse() {
        EcuKeyPresenceRequest request = new EcuKeyPresenceRequest(PROXI_KEY_1);
        assertEquals(request.getResponse(), mCompletableResponseMock);
    }

    @Test
    public void REF_28855_UT_003_execute_validResult_cacheEmpty() {
        byte providedData = ECU_PRESENCE_PRESENT;
        EEcuPresence expectedData = EEcuPresence.PRESENT;

        setupVcmByte(Error.ERR_SUCCESS, providedData, PROXI_KEY_1);

        EcuKeyPresenceRequest request = new EcuKeyPresenceRequest(PROXI_KEY_1);
        assertTrue(request.execute(mVehicleConfigManagerMock));

        verifyByteRequestedInVcm(1, PROXI_KEY_1);
        verifyRequestCompleted(1, expectedData);
        verifyValueCache(1, expectedData.ordinal());
    }

    @Test
    public void REF_28855_UT_004_execute_validResult_cache() {
        byte providedData = ECU_PRESENCE_PRESENT;
        EEcuPresence expectedData = EEcuPresence.PRESENT;

        setupVcmByte(Error.ERR_SUCCESS, providedData, PROXI_KEY_1);

        EcuKeyPresenceRequest request = new EcuKeyPresenceRequest(PROXI_KEY_1);
        assertTrue(request.execute(mVehicleConfigManagerMock));
        assertTrue(request.execute(mVehicleConfigManagerMock));

        verifyByteRequestedInVcm(1, PROXI_KEY_1);
        verifyRequestCompleted(2, expectedData);
        verifyValueCache(1, expectedData.ordinal());

        /*
         * a new cached variable should be created for each EcuKeyPresenceRequest,
         * i.e. the data should be cached only within one object.
         * This is required because all missing keys will be treated
         * as present after at least one is available
         */
        EcuKeyPresenceRequest request2 = new EcuKeyPresenceRequest(PROXI_KEY_1);
        assertTrue(request2.execute(mVehicleConfigManagerMock));

        verifyByteRequestedInVcm(2, PROXI_KEY_1);
        verifyRequestCompleted(3, expectedData);
        verifyValueCache(2, expectedData.ordinal());
    }

    @Test
    public void REF_28855_UT_005_execute_nullResult() {
        byte providedData = ECU_PRESENCE_PRESENT;

        setupVcmByte(Error.ERR_FAILED, providedData, PROXI_KEY_1);

        EcuKeyPresenceRequest request = new EcuKeyPresenceRequest(PROXI_KEY_1);
        assertFalse(request.execute(mVehicleConfigManagerMock));

        verifyByteRequestedInVcm(1, PROXI_KEY_1);
        verifyRequestNeverCompleted();
        verifyValueCache(0, ANY_STRING_FOR_VALUE_CACHE);
    }

    @Test
    public void REF_28855_UT_006_receiveByte_NOT_PRESENT() {
        byte providedData = ECU_PRESENCE_NOT_PRESENT;
        EEcuPresence expectedData = EEcuPresence.NOT_PRESENT;

        setupVcmByte(Error.ERR_SUCCESS, providedData, PROXI_KEY_2);

        EcuKeyPresenceRequest request = new EcuKeyPresenceRequest(PROXI_KEY_2);
        assertTrue(request.execute(mVehicleConfigManagerMock));

        verifyByteRequestedInVcm(1, PROXI_KEY_2);
        verifyRequestCompleted(1, expectedData);
        verifyValueCache(1, expectedData.ordinal());
    }

    @Test
    public void REF_28855_UT_007_receiveByte_Invalid() {
        byte providedData = ECU_PRESENCE_INVALID;

        setupVcmByte(Error.ERR_SUCCESS, providedData, PROXI_KEY_2);

        EcuKeyPresenceRequest request = new EcuKeyPresenceRequest(PROXI_KEY_2);
        assertFalse(request.execute(mVehicleConfigManagerMock));

        verifyByteRequestedInVcm(1, PROXI_KEY_2);
        verifyRequestCompleted(0, null);
        verifyValueCache(0, ANY_STRING_FOR_VALUE_CACHE);
    }
}
