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
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import com.mitsubishielectric.ahu.efw.lib.common.Error;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.utillib.UtilLibraryLog;

import org.junit.After;
import org.junit.Before;
import org.junit.runner.RunWith;
import org.junit.Test;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
public class PackageVersionRequestTest extends BaseTestRequest<byte[]> {
    private final String PROXI_KEY_NAME = "UPDATE_PKG_VERSION";

    private final byte[] EXPECTED_BYTE_ARRAY =
            {0x00, (byte)0x11, (byte)0x6C, 0x01, 0x00, 0x00, 0x00, (byte)0xFF};

    @Before
    public void before() throws Exception {
        mockStatic(UtilLibraryLog.class);
        mockStatic(MLog.class);

        whenNew(CompletableResponse.class).withAnyArguments().thenReturn(mCompletableResponseMock);

        resetStatic(null, PackageVersionRequest.class, "sCachedPackageVersion");
    }

    @After
    public void after() {
        verifyStatic(MLog.class, never());
        MLog.w(UtilLibraryLog.FUNC_ID,
                UtilLibraryLog.LOG_ID_VCM_ADAPTER_DATA_UNPROCESSED_NOT_SUPPORTED);
    }

    @Test
    public void REF_28855_UT_001_constructor() {
        PackageVersionRequest request = new PackageVersionRequest();
        assertNotNull(request);
    }

    @Test
    public void REF_28855_UT_002_getResponse() {
        PackageVersionRequest request = new PackageVersionRequest();
        assertEquals(request.getResponse(), mCompletableResponseMock);
    }

    @Test
    public void REF_28855_UT_003_execute_validResult_cacheEmpty() {
        setupVcmByteArray(Error.ERR_SUCCESS, EXPECTED_BYTE_ARRAY, PROXI_KEY_NAME);

        PackageVersionRequest request = new PackageVersionRequest();
        assertTrue(request.execute(mVehicleConfigManagerMock));

        verifyByteArrayRequestedInVcm(1, EXPECTED_BYTE_ARRAY, PROXI_KEY_NAME);
        verifyRequestCompleted(1, EXPECTED_BYTE_ARRAY);
        verifyValueCache(1, EXPECTED_BYTE_ARRAY);
    }

    @Test
    public void REF_28855_UT_004_execute_validResult_cache() {
        setupVcmByteArray(Error.ERR_SUCCESS, EXPECTED_BYTE_ARRAY, PROXI_KEY_NAME);

        PackageVersionRequest request = new PackageVersionRequest();
        assertTrue(request.execute(mVehicleConfigManagerMock));
        assertTrue(request.execute(mVehicleConfigManagerMock));

        verifyByteArrayRequestedInVcm(1, EXPECTED_BYTE_ARRAY, PROXI_KEY_NAME);
        verifyRequestCompleted(2, EXPECTED_BYTE_ARRAY);
        verifyValueCache(1, EXPECTED_BYTE_ARRAY);
    }

    @Test
    public void REF_28855_UT_005_execute_nullResult() {
        setupVcmByteArray(Error.ERR_FAILED, EXPECTED_BYTE_ARRAY, PROXI_KEY_NAME);

        PackageVersionRequest request = new PackageVersionRequest();
        assertFalse(request.execute(mVehicleConfigManagerMock));

        verifyByteArrayRequestedInVcm(1, EXPECTED_BYTE_ARRAY, PROXI_KEY_NAME);
        verifyRequestNeverCompleted();
        verifyValueCache(0, null);
    }
}
