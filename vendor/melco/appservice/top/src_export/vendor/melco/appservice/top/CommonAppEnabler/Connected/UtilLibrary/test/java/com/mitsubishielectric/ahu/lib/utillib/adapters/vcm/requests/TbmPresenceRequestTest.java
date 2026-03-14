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
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import com.mitsubishielectric.ahu.efw.lib.common.Error;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.lib.utillib.UtilLibraryLog;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.ECanArchi;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.ETbmPresence;

import org.junit.Before;
import org.junit.runner.RunWith;
import org.junit.Test;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
public class TbmPresenceRequestTest extends BaseTestRequest<ETbmPresence> {

    private final String PROXI_KEY_NAME_PNET = "PNET_PROXI_TBM";
    private final String PROXI_KEY_NAME_ATL = "PROXI_CAN_NODE_35";

    @Before
    public void before() throws Exception {
        mockStatic(UtilLibraryLog.class);
        mockStatic(MLog.class);

        whenNew(CompletableResponse.class).withAnyArguments().thenReturn(mCompletableResponseMock);
        whenNew(VCByte.class).withNoArguments().thenReturn(mVCByteMock);
        whenNew(CanArchiRequest.class).withAnyArguments().thenReturn(mCanArchiRequestMock);
        when(mCanArchiRequestMock.getResponse())
                .thenReturn(mCompletableResponseECanArchiMock);

        resetStatic(null, TbmPresenceRequest.class, "sCachedTbmPresence");
    }

    @Test
    public void REF_28855_UT_001_constructor() {
        TbmPresenceRequest request = new TbmPresenceRequest();
        assertNotNull(request);
    }

    @Test
    public void REF_28855_UT_002_getResponse() {
        TbmPresenceRequest request = new TbmPresenceRequest();
        assertEquals(request.getResponse(), mCompletableResponseMock);
    }

    @Test
    public void REF_28855_UT_003_execute_validResult_cacheEmpty() {
        byte providedData = TBM_PRESENCE_ON;
        ETbmPresence expectedData = ETbmPresence.ON;

        setupCanArchi(true, ECanArchi.PNET);
        setupVcmByte(Error.ERR_SUCCESS, providedData, PROXI_KEY_NAME_PNET);

        TbmPresenceRequest request = new TbmPresenceRequest();
        assertTrue(request.execute(mVehicleConfigManagerMock));

        verifyByteRequestedInVcm(1, PROXI_KEY_NAME_PNET);
        verifyRequestCompleted(1, expectedData);
        verifyValueCache(1, expectedData.ordinal());
    }

    @Test
    public void REF_28855_UT_004_execute_validResult_cache() {
        byte providedData = TBM_PRESENCE_ON;
        ETbmPresence expectedData = ETbmPresence.ON;

        setupCanArchi(true, ECanArchi.PNET);
        setupVcmByte(Error.ERR_SUCCESS, providedData, PROXI_KEY_NAME_PNET);

        TbmPresenceRequest request = new TbmPresenceRequest();
        assertTrue(request.execute(mVehicleConfigManagerMock));
        assertTrue(request.execute(mVehicleConfigManagerMock));

        verifyByteRequestedInVcm(1, PROXI_KEY_NAME_PNET);
        verifyRequestCompleted(2, expectedData);
        verifyValueCache(1, expectedData.ordinal());
    }
    @Test
    public void REF_28855_UT_005_execute_nullResult() {
        byte providedData = TBM_PRESENCE_ON;
        ETbmPresence expectedData = ETbmPresence.ON;

        setupCanArchi(true, ECanArchi.PNET);
        setupVcmByte(Error.ERR_FAILED, providedData, PROXI_KEY_NAME_PNET);

        TbmPresenceRequest request = new TbmPresenceRequest();
        assertFalse(request.execute(mVehicleConfigManagerMock));

        verifyByteRequestedInVcm(1, PROXI_KEY_NAME_PNET);
        verifyRequestNeverCompleted();
        verifyValueCache(0, ANY_STRING_FOR_VALUE_CACHE);
    }

    @Test
    public void REF_28855_UT_006_resolveName_notExecuted() {
        byte providedData = TBM_PRESENCE_ON;
        ETbmPresence expectedData = ETbmPresence.ON;

        setupCanArchi(false, ECanArchi.PNET);
        setupVcmByte(Error.ERR_SUCCESS, providedData, PROXI_KEY_NAME_PNET);

        TbmPresenceRequest request = new TbmPresenceRequest();
        assertFalse(request.execute(mVehicleConfigManagerMock));

        verifyByteRequestedInVcm(0, PROXI_KEY_NAME_PNET);
        verifyRequestNeverCompleted();
        verifyValueCache(0, ANY_STRING_FOR_VALUE_CACHE);
    }

    @Test
    public void REF_28855_UT_007_resolveName_responseNull() {
        byte providedData = TBM_PRESENCE_ON;
        ETbmPresence expectedData = ETbmPresence.ON;

        setupCanArchi(true, null);
        setupVcmByte(Error.ERR_SUCCESS, providedData, PROXI_KEY_NAME_PNET);

        TbmPresenceRequest request = new TbmPresenceRequest();
        assertFalse(request.execute(mVehicleConfigManagerMock));

        verifyByteRequestedInVcm(0, PROXI_KEY_NAME_PNET);
        verifyRequestNeverCompleted();
        verifyValueCache(0, ANY_STRING_FOR_VALUE_CACHE);
    }

    @Test
    public void REF_28855_UT_008_resolveName_PNET() {
        byte providedData = TBM_PRESENCE_ON;
        ETbmPresence expectedData = ETbmPresence.ON;

        setupCanArchi(true, ECanArchi.PNET);
        setupVcmByte(Error.ERR_SUCCESS, providedData, PROXI_KEY_NAME_PNET);

        TbmPresenceRequest request = new TbmPresenceRequest();
        assertTrue(request.execute(mVehicleConfigManagerMock));

        verifyByteRequestedInVcm(1, PROXI_KEY_NAME_PNET);
        verifyRequestCompleted(1, expectedData);
        verifyValueCache(1, expectedData.ordinal());
    }

    @Test
    public void REF_28855_UT_009_resolveName_PNET2() {
        byte providedData = TBM_PRESENCE_ON;
        ETbmPresence expectedData = ETbmPresence.ON;

        setupCanArchi(true, ECanArchi.PNET2);
        setupVcmByte(Error.ERR_SUCCESS, providedData, PROXI_KEY_NAME_PNET);

        TbmPresenceRequest request = new TbmPresenceRequest();
        assertTrue(request.execute(mVehicleConfigManagerMock));

        verifyByteRequestedInVcm(1, PROXI_KEY_NAME_PNET);
        verifyRequestCompleted(1, expectedData);
        verifyValueCache(1, expectedData.ordinal());
    }

    @Test
    public void REF_28855_UT_010_resolveName_ATL_M() {
        byte providedData = TBM_PRESENCE_ON;
        ETbmPresence expectedData = ETbmPresence.ON;

        setupCanArchi(true, ECanArchi.ATL_M);
        setupVcmByte(Error.ERR_SUCCESS, providedData, PROXI_KEY_NAME_ATL);

        TbmPresenceRequest request = new TbmPresenceRequest();
        assertTrue(request.execute(mVehicleConfigManagerMock));

        verifyByteRequestedInVcm(1, PROXI_KEY_NAME_ATL);
        verifyRequestCompleted(1, expectedData);
        verifyValueCache(1, expectedData.ordinal());
    }

    @Test
    public void REF_28855_UT_011_resolveName_ATL_H() {
        byte providedData = TBM_PRESENCE_ON;
        ETbmPresence expectedData = ETbmPresence.ON;

        setupCanArchi(true, ECanArchi.ATL_H);
        setupVcmByte(Error.ERR_SUCCESS, providedData, PROXI_KEY_NAME_ATL);

        TbmPresenceRequest request = new TbmPresenceRequest();
        assertTrue(request.execute(mVehicleConfigManagerMock));

        verifyByteRequestedInVcm(1, PROXI_KEY_NAME_ATL);
        verifyRequestCompleted(1, expectedData);
        verifyValueCache(1, expectedData.ordinal());
    }

    @Test
    public void REF_28855_UT_012_resolveName_default() {
        byte providedData = TBM_PRESENCE_ON;
        ETbmPresence expectedData = ETbmPresence.OFF;

        setupCanArchi(true, ECanArchi.UNSUPPORTED);

        TbmPresenceRequest request = new TbmPresenceRequest();
        assertTrue(request.execute(mVehicleConfigManagerMock));

        verifyByteRequestedInVcm(0, PROXI_KEY_NAME_ATL);
        verifyByteRequestedInVcm(0, PROXI_KEY_NAME_PNET);
        verifyRequestCompleted(1, expectedData);
        verifyValueCache(1, expectedData.ordinal());
    }

    @Test
    public void REF_28855_UT_013_receiveByte_OFF() {
        byte providedData = TBM_PRESENCE_OFF;
        ETbmPresence expectedData = ETbmPresence.OFF;

        setupCanArchi(true, ECanArchi.PNET);
        setupVcmByte(Error.ERR_SUCCESS, providedData, PROXI_KEY_NAME_PNET);

        TbmPresenceRequest request = new TbmPresenceRequest();
        assertTrue(request.execute(mVehicleConfigManagerMock));

        verifyByteRequestedInVcm(1, PROXI_KEY_NAME_PNET);
        verifyRequestCompleted(1, expectedData);
        verifyValueCache(1, expectedData.ordinal());
    }

    @Test
    public void REF_28855_UT_014_receiveByte_ON() {
        byte providedData = TBM_PRESENCE_ON;
        ETbmPresence expectedData = ETbmPresence.ON;

        setupCanArchi(true, ECanArchi.PNET);
        setupVcmByte(Error.ERR_SUCCESS, providedData, PROXI_KEY_NAME_PNET);

        TbmPresenceRequest request = new TbmPresenceRequest();
        assertTrue(request.execute(mVehicleConfigManagerMock));

        verifyByteRequestedInVcm(1, PROXI_KEY_NAME_PNET);
        verifyRequestCompleted(1, expectedData);
        verifyValueCache(1, expectedData.ordinal());
    }

    @Test
    public void REF_28855_UT_015_receiveByte_invalid() {
        byte providedData = TBM_PRESENCE_INVALID;

        setupCanArchi(true, ECanArchi.PNET);
        setupVcmByte(Error.ERR_SUCCESS, providedData, PROXI_KEY_NAME_PNET);

        TbmPresenceRequest request = new TbmPresenceRequest();
        assertFalse(request.execute(mVehicleConfigManagerMock));

        verifyByteRequestedInVcm(1, PROXI_KEY_NAME_PNET);
        verifyRequestCompleted(0, null);
        verifyValueCache(0, ANY_STRING_FOR_VALUE_CACHE);
    }
}
