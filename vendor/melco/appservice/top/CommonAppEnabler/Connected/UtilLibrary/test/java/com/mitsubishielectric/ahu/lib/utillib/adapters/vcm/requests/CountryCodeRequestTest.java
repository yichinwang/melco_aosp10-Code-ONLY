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
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import com.mitsubishielectric.ahu.efw.lib.common.Error;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.utillib.UtilLibraryLog;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.ECanArchi;

import org.junit.After;
import org.junit.Before;
import org.junit.runner.RunWith;
import org.junit.Test;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
public class CountryCodeRequestTest extends BaseTestRequest<Integer> {

    private static final String PROXI_KEY_NAME_PNET = "PNET_PROXI_DESTINATION";
    private static final String PROXI_KEY_NAME_ATL = "PROXI_COUNTRY_CODE";

    @Before
    public void before() throws Exception {
        mockStatic(UtilLibraryLog.class);
        mockStatic(MLog.class);

        whenNew(CompletableResponse.class).withAnyArguments().thenReturn(mCompletableResponseMock);
        whenNew(VCByte.class).withNoArguments().thenReturn(mVCByteMock);
        whenNew(CanArchiRequest.class).withAnyArguments()
                .thenReturn(mCanArchiRequestMock);
        when(mCanArchiRequestMock.getResponse())
                .thenReturn(mCompletableResponseECanArchiMock);

        resetStatic(null, CountryCodeRequest.class, "sCachedCountryCode");
    }

    @After
    public void after() {
        verifyStatic(MLog.class, never());
        MLog.w(UtilLibraryLog.FUNC_ID,
                UtilLibraryLog.LOG_ID_VCM_ADAPTER_DATA_UNPROCESSED_NOT_SUPPORTED);
    }

    @Test
    public void REF_28855_UT_001_constructor() {
        CountryCodeRequest request = new CountryCodeRequest();
        assertNotNull(request);
    }

    @Test
    public void REF_28855_UT_002_getResponse() {
        CountryCodeRequest request = new CountryCodeRequest();
        assertEquals(request.getResponse(), mCompletableResponseMock);
    }

    @Test
    public void REF_28855_UT_003_execute_validResult_cacheEmpty() {
        final int worldCountryCode = 0;

        setupCanArchi(true, ECanArchi.PNET);
        setupVcmByte(Error.ERR_SUCCESS, (byte)worldCountryCode, PROXI_KEY_NAME_PNET);

        CountryCodeRequest request = new CountryCodeRequest();
        assertTrue(request.execute(mVehicleConfigManagerMock));

        verifyByteRequestedInVcm(1, PROXI_KEY_NAME_PNET);
        verifyRequestCompleted(1, worldCountryCode);
        verifyValueCache(1, worldCountryCode);
    }

    @Test
    public void REF_28855_UT_004_execute_validResult_cache() {
        final int canadaCountryCode = (byte)4;

        setupCanArchi(true, ECanArchi.PNET);
        setupVcmByte(Error.ERR_SUCCESS, (byte)canadaCountryCode, PROXI_KEY_NAME_PNET);

        CountryCodeRequest request = new CountryCodeRequest();
        assertTrue(request.execute(mVehicleConfigManagerMock));
        assertTrue(request.execute(mVehicleConfigManagerMock));

        verifyByteRequestedInVcm(1, PROXI_KEY_NAME_PNET);
        verifyRequestCompleted(2, canadaCountryCode);
        verifyValueCache(1, canadaCountryCode);
    }

    @Test
    public void REF_28855_UT_005_execute_nullResult() {
        final int ugandaCountryCode = (byte)202;

        setupCanArchi(true, ECanArchi.PNET);
        setupVcmByte(Error.ERR_FAILED, (byte)ugandaCountryCode, PROXI_KEY_NAME_PNET);

        CountryCodeRequest request = new CountryCodeRequest();
        assertFalse(request.execute(mVehicleConfigManagerMock));

        verifyByteRequestedInVcm(1, PROXI_KEY_NAME_PNET);
        verifyRequestNeverCompleted();
        verifyValueCache(0, ANY_STRING_FOR_VALUE_CACHE);
    }

    @Test
    public void REF_28855_UT_006_resolveName_notExecuted() {
        final int omanCountryCode = (byte)149;

        setupCanArchi(false, ECanArchi.PNET);
        setupVcmByte(Error.ERR_SUCCESS, (byte)omanCountryCode, PROXI_KEY_NAME_PNET);

        CountryCodeRequest request = new CountryCodeRequest();
        assertFalse(request.execute(mVehicleConfigManagerMock));

        verifyByteRequestedInVcm(0, PROXI_KEY_NAME_PNET);
        verifyRequestNeverCompleted();
        verifyValueCache(0, ANY_STRING_FOR_VALUE_CACHE);
    }

    @Test
    public void REF_28855_UT_007_resolveName_responseNull() {
        final int algeriaCountryCode = (byte)3;

        setupCanArchi(true, null);
        setupVcmByte(Error.ERR_SUCCESS, (byte)algeriaCountryCode, PROXI_KEY_NAME_PNET);

        CountryCodeRequest request = new CountryCodeRequest();
        assertFalse(request.execute(mVehicleConfigManagerMock));

        verifyByteRequestedInVcm(0, PROXI_KEY_NAME_PNET);
        verifyRequestNeverCompleted();
        verifyValueCache(0, ANY_STRING_FOR_VALUE_CACHE);
    }

    @Test
    public void REF_28855_UT_008_resolveName_PNET() {
        final int algeriaCountryCode = (byte)3;

        setupCanArchi(true, ECanArchi.PNET);
        setupVcmByte(Error.ERR_SUCCESS, (byte)algeriaCountryCode, PROXI_KEY_NAME_PNET);

        CountryCodeRequest request = new CountryCodeRequest();
        assertTrue(request.execute(mVehicleConfigManagerMock));

        verifyByteRequestedInVcm(1, PROXI_KEY_NAME_PNET);
        verifyRequestCompleted(1, algeriaCountryCode);
        verifyValueCache(1, algeriaCountryCode);
    }

    @Test
    public void REF_28855_UT_009_resolveName_PNET2() {
        final int worldCountryCode = (byte)0;

        setupCanArchi(true, ECanArchi.PNET2);
        setupVcmByte(Error.ERR_SUCCESS, (byte)worldCountryCode, PROXI_KEY_NAME_PNET);

        CountryCodeRequest request = new CountryCodeRequest();
        assertTrue(request.execute(mVehicleConfigManagerMock));

        verifyByteRequestedInVcm(1, PROXI_KEY_NAME_PNET);
        verifyRequestCompleted(1, worldCountryCode);
        verifyValueCache(1, worldCountryCode);
    }

    @Test
    public void REF_28855_UT_010_resolveName_ATL() {
        final int belgiumCountryCode = (byte)21;

        setupCanArchi(true, ECanArchi.ATL_H);
        setupVcmByte(Error.ERR_SUCCESS, (byte)belgiumCountryCode, PROXI_KEY_NAME_ATL);

        CountryCodeRequest request = new CountryCodeRequest();
        assertTrue(request.execute(mVehicleConfigManagerMock));

        verifyByteRequestedInVcm(1, PROXI_KEY_NAME_ATL);
        verifyRequestCompleted(1, belgiumCountryCode);
        verifyValueCache(1, belgiumCountryCode);
    }

    @Test
    public void REF_28855_UT_011_resolveName_default() {
        final int unspecifiedCountryCode = (byte)-1;

        setupCanArchi(true, ECanArchi.UNSUPPORTED);

        CountryCodeRequest request = new CountryCodeRequest();
        assertTrue(request.execute(mVehicleConfigManagerMock));

        verifyByteRequestedInVcm(0, PROXI_KEY_NAME_ATL);
        verifyByteRequestedInVcm(0, PROXI_KEY_NAME_PNET);
        verifyRequestCompleted(1, unspecifiedCountryCode);
        verifyValueCache(1, unspecifiedCountryCode);
    }
}
