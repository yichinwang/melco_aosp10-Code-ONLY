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
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.never;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import com.mitsubishielectric.ahu.efw.lib.common.Error;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.lib.utillib.UtilLibraryLog;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.ENavPresence;

import org.junit.After;
import org.junit.Before;
import org.junit.runner.RunWith;
import org.junit.Test;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
public class NavPresenceRequestTest extends BaseTestRequest<ENavPresence> {

    private final String PROXI_KEY_NAME = "PROXI_NAV_PRESENCE";

    @Before
    public void before() throws Exception {
        mockStatic(UtilLibraryLog.class);
        mockStatic(MLog.class);

        whenNew(VCByte.class).withNoArguments().thenReturn(mVCByteMock);
        whenNew(CompletableResponse.class).withAnyArguments()
                .thenReturn(mCompletableResponseMock);

        resetStatic(null, NavPresenceRequest.class, "sCachedNavPresence");
    }

    @After
    public void after() {
        verifyStatic(MLog.class, never());
        MLog.w(UtilLibraryLog.FUNC_ID,
                UtilLibraryLog.LOG_ID_VCM_ADAPTER_DATA_UNPROCESSED_NOT_SUPPORTED);
    }

    @Test
    public void REF_28855_UT_001_constructor() {
        NavPresenceRequest request = new NavPresenceRequest();
        assertNotNull(request);
    }

    @Test
    public void REF_28855_UT_002_getResponse() {
        NavPresenceRequest request = new NavPresenceRequest();
        assertEquals(request.getResponse(), mCompletableResponseMock);
    }

    @Test
    public void REF_28855_UT_003_execute_validResult_cacheEmpty() {
        byte providedData = NAV_PRESENCE_NOT_PRESENT;
        ENavPresence expectedData = ENavPresence.NOT_PRESENT;

        setupVcmByte(Error.ERR_SUCCESS, providedData, PROXI_KEY_NAME);

        NavPresenceRequest request = new NavPresenceRequest();
        assertTrue(request.execute(mVehicleConfigManagerMock));

        verifyByteRequestedInVcm(1, PROXI_KEY_NAME);
        verifyRequestCompleted(1, expectedData);
        verifyValueCache(1, expectedData.ordinal());
    }

    @Test
    public void REF_28855_UT_004_execute_validResult_cache() {
        byte providedData = NAV_PRESENCE_NOT_PRESENT;
        ENavPresence expectedData = ENavPresence.NOT_PRESENT;

        setupVcmByte(Error.ERR_SUCCESS, providedData, PROXI_KEY_NAME);

        NavPresenceRequest request = new NavPresenceRequest();
        assertTrue(request.execute(mVehicleConfigManagerMock));
        assertTrue(request.execute(mVehicleConfigManagerMock));

        verifyByteRequestedInVcm(1, PROXI_KEY_NAME);
        verifyRequestCompleted(2, expectedData);
        verifyValueCache(1, expectedData.ordinal());
    }

    @Test
    public void REF_28855_UT_005_execute_nullResult() {
        byte providedData = NAV_PRESENCE_NOT_PRESENT;

        setupVcmByte(Error.ERR_FAILED, providedData, PROXI_KEY_NAME);

        NavPresenceRequest request = new NavPresenceRequest();
        assertFalse(request.execute(mVehicleConfigManagerMock));

        verifyByteRequestedInVcm(1, PROXI_KEY_NAME);
        verifyRequestNeverCompleted();
        verifyValueCache(0, ANY_STRING_FOR_VALUE_CACHE);
    }

    @Test
    public void REF_28855_UT_006_receiveByte_PresentProxiVal() {
        byte providedData = NAV_PRESENCE_PRESENT;
        ENavPresence expectedData = ENavPresence.PRESENT;

        setupVcmByte(Error.ERR_SUCCESS, providedData, PROXI_KEY_NAME);

        NavPresenceRequest request = new NavPresenceRequest();
        assertTrue(request.execute(mVehicleConfigManagerMock));

        verifyByteRequestedInVcm(1, PROXI_KEY_NAME);
        verifyRequestCompleted(1, expectedData);
        verifyValueCache(1, expectedData.ordinal());
    }

    @Test
    public void REF_28855_UT_007_receiveByte_InvalidProxiVal() {
        byte providedData = NAV_PRESENCE_INVALID;

        setupVcmByte(Error.ERR_SUCCESS, providedData, PROXI_KEY_NAME);

        NavPresenceRequest request = new NavPresenceRequest();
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
