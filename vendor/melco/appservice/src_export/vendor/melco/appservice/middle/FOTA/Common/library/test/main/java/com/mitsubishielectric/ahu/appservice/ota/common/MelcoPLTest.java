/*
 * COPYRIGHT (C) 2018, 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common;

import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;
import android.os.SystemProperties;

import com.mitsubishielectric.ahu.appservice.ota.arbiter.ArbiterServiceManager;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.mcpu.UAHelper;
import com.mitsubishielectric.ahu.appservice.ota.rb.engmode.EngModeServiceManager;
import com.mitsubishielectric.ahu.efw.lib.common.Error;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

import com.mitsubishielectric.ahu.appservice.ota.common.util.MelcoPLModelCodeTestHelper;

import java.io.File;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import static junit.framework.Assert.assertTrue;
import static junit.framework.TestCase.assertNotNull;
import static org.junit.Assert.assertEquals;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyString;
import static org.mockito.Matchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests for MelcoPL class
 */
@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({
        "android.os.Bundle",
})
@PrepareForTest({
        UAHelper.class,
        ExtSrvManager.class,
        VehicleConfigManager.class,
        SystemProperties.class,
        EngModeServiceManager.class,
        ArbiterServiceManager.class,
        Bundle.class,
})
public class MelcoPLTest extends MelcoPLModelCodeTestHelper {
    @Mock private ArbiterServiceManager mockArbiterServiceManager;

    private Bundle mockBundle = PowerMockito.mock(Bundle.class);

    private void do_init() {
        PowerMockito.when(ExtSrvManager.getInstance()).thenReturn(mockExtSrvManager);
        when(mockExtSrvManager.getService(anyString())).thenReturn(mock(IBinder.class));
        PowerMockito.when(VehicleConfigManager.getInstance()).thenReturn(mockVehicleConfigManager);
        PowerMockito.when(ArbiterServiceManager.getInstance(any())).thenReturn(mockArbiterServiceManager);
        // TODO: mock EngMode
        MelcoPL.init(mockIntent,mockContext);
    }
    @Before
    public void setup() {
        super.setup();
        PowerMockito.mockStatic(UAHelper.class);
        PowerMockito.mockStatic(SystemProperties.class);
        PowerMockito.mockStatic(ArbiterServiceManager.class);
    }

    @Test
    public void init() {
        do_init();
        Assert.fail("TODO: implement me");
    }

    @Test
    public void getDevModel() {
        final String MODEL = "NewClientECU";
        String result = MelcoPL.getDevModel();
        assertEquals("Model value", MODEL, result);
    }

    @Test
    public void getManufacturer() {
        final byte VALUE = 1;
        final String MANUFACTURER = "1";
        final String INPUT_KEY = "PROXI_BRAND_CONFIGURATION_2";
        do_init();
        when(mockVehicleConfigManager.getByte(anyString(), any())).thenAnswer(getVCByteAnswer(VALUE)).thenReturn(Error.ERR_SUCCESS);
        String result = MelcoPL.getManufacturer();
        assertEquals("Manufacturer value", MANUFACTURER, result);
        verify(mockVehicleConfigManager).getByte(eq(INPUT_KEY), any());
    }

    @Test
    public void getFwId() {
        final byte VALUE = 1;
        final String FW_ID = "R1L_AtlMi_ROW";
        final String INPUT_KEY = "CAN_ARCHI";
        do_init();
        when(mockVehicleConfigManager.getByte(anyString(), any())).thenAnswer(getVCByteAnswer(VALUE)).thenReturn(Error.ERR_SUCCESS);
        String result = MelcoPL.getFwId();
        assertEquals("Fw Id value", FW_ID, result);
        verify(mockVehicleConfigManager).getByte(eq(INPUT_KEY), any());
    }

    @Test
    public void format_12345() {
        final String strExpectedValue = "01.02.03.04.05";
        String strActualValue = MelcoPL.format("%02d.%02d.%02d.%02d.%02d", 1, 2, 3, 4, 5);
        assertEquals(strActualValue, strExpectedValue);
    }

    @Test
    public void format_12345_arabic_locale_is_set() {
        // set Arabic locale
        Locale testLocale = Locale.forLanguageTag("ar-u-nu-arab");
        Locale.setDefault(testLocale);

        // Just make sure that String.format(String format, Object... args)
        // is sensitive when Arabic locale is applied
        String strExpectedArabicValue = "٠١.٠٢.٠٣.٠٤.٠٥";
        String strArabicValue = String.format("%02d.%02d.%02d.%02d.%02d", 1, 2, 3, 4, 5);
        assertEquals(strExpectedArabicValue, strArabicValue);

        // Make sure that MelcoPL.format
        // is NOT sensitive when Arabic locale is applied
        final String strExpectedValue = "01.02.03.04.05";
        String strActualValue = MelcoPL.format("%02d.%02d.%02d.%02d.%02d", 1, 2, 3, 4, 5);
        assertEquals(strActualValue, strExpectedValue);
    }

    @Test
    public void getFwVersion() {
        final byte[] VALUE = {99,1, 2, 3, 4};
        final String INPUT_KEY = "UPDATE_PKG_VERSION";
        final String FW_VERSION = "01.02.03.04";
        do_init();
        when(mockVehicleConfigManager.getValueSizeInBytes(anyString(), any())).thenAnswer(getVCIntAnswer(VALUE.length)).thenReturn(Error.ERR_SUCCESS);
        when(mockVehicleConfigManager.getByteArray(anyString(), any())).thenAnswer(getVCByteArrayAnswer(VALUE)).thenReturn(Error.ERR_SUCCESS);
        String result = MelcoPL.getFwVersion();
        assertEquals("Fw Id version", FW_VERSION, result);
        verify(mockVehicleConfigManager).getValueSizeInBytes(eq(INPUT_KEY), any());
        verify(mockVehicleConfigManager).getByteArray(eq(INPUT_KEY), any());
    }

    @Test
    public void getVin() throws Exception {
        Assert.fail("TODO: implement me");
    }

    @Test
    public void getVin_Exception() throws Exception {
        Assert.fail("TODO: implement me");

    }

    @Test
    public void getBearer() {
        final String BEARER = "1";
        String result = MelcoPL.getBearer();
        assertEquals("Bearer", BEARER, result);
    }

    @Test
    public void getFilesDir() {
        final String TEST_DIR_NAME = "MelcoPLTestDir";
        PowerMockito.when(UAHelper.getUpdateDir()).thenReturn(TEST_DIR_NAME);
        File testFile = MelcoPL.getFilesDir(mockContext);
        assertNotNull(testFile);
        assertEquals(TEST_DIR_NAME, testFile.getName());
    }

    @Test
    public void isForcedUpdate() {
        boolean result = MelcoPL.isForcedUpdate();
        assertTrue("isForceUpdate()", result);
    }

    @Test
    public void getModelCode() {
        final byte[] MODEL_CODE_VALUE_BIN = {0x33, 0x41, 0x46, 0x4D, 0x32, 0x32};
        final String MODEL_CODE_VALUE_STR_EXPECTED = "3AFM22";

        Assert.assertTrue(initModelCode(MODEL_CODE_VALUE_BIN));

        String result = MelcoPL.getModelCode();
        assertEquals(MODEL_CODE_VALUE_STR_EXPECTED, result);
    }

    @Test
    public void getDefaultModelCode() {
        final byte[] DEFAULT_MODEL_CODE_VALUE_BIN = {0x00, 0x00, 0x00, 0x00, 0x00, 0x00};
        final String DEFAULT_MODEL_CODE_VALUE_STR_EXPECTED = "";

        Assert.assertTrue(initModelCode(DEFAULT_MODEL_CODE_VALUE_BIN));

        String result = MelcoPL.getModelCode();
        assertEquals(DEFAULT_MODEL_CODE_VALUE_STR_EXPECTED, result);
    }

    @Test
    public void getCANArchitectureByModelCode() {
        final byte[] MODEL_CODE_VALUE_BIN = {0x33, 0x41, 0x46, 0x4D, 0x32, 0x32};
        final String MODEL_CODE_VALUE_STR_EXPECTED = "3AFM22";
        final String CAN_ARCHI_BY_MODEL_CODE = "AtlLo";

        Assert.assertTrue(initModelCode(MODEL_CODE_VALUE_BIN));

        String DiagPNTableFileName = createDiagPNTable(DIAG_PN_TABLE,
                getDiagPNTableEntry(MODEL_CODE_VALUE_STR_EXPECTED, CAN_ARCHI_BY_MODEL_CODE));
        Assert.assertNotNull(DiagPNTableFileName);

        String modelCode = MelcoPL.getModelCode();
        assertEquals(MODEL_CODE_VALUE_STR_EXPECTED, modelCode);

        String result = MelcoPL.getCANArchitecture(modelCode, DiagPNTableFileName);
        assertEquals(CAN_ARCHI_BY_MODEL_CODE, result);
    }

    @Test
    public void getCANArchitectureByDefaultModelCode() {
        final byte[] DEFAULT_MODEL_CODE_VALUE_BIN = {0x00, 0x00, 0x00, 0x00, 0x00, 0x00};
        final String DEFAULT_MODEL_CODE_VALUE_STR_EXPECTED = "";
        final String CAN_ARCHI_BY_DEFAULT_MODEL_CODE = "";

        Assert.assertTrue(initModelCode(DEFAULT_MODEL_CODE_VALUE_BIN));

        String DiagPNTableFileName = createDiagPNTable(DIAG_PN_TABLE,
                getDiagPNTableEntry(DEFAULT_MODEL_CODE_VALUE_STR_EXPECTED,
                        CAN_ARCHI_BY_DEFAULT_MODEL_CODE));
        Assert.assertNotNull(DiagPNTableFileName);

        String modelCode = MelcoPL.getModelCode();
        assertEquals(DEFAULT_MODEL_CODE_VALUE_STR_EXPECTED, modelCode);

        String result = MelcoPL.getCANArchitecture(modelCode, DiagPNTableFileName);
        assertEquals(CAN_ARCHI_BY_DEFAULT_MODEL_CODE, result);
    }

    @Test
    public void connectEngModeService() throws Exception {
        MelcoPL.connectEngModeService(mockContext);
        Assert.fail("TODO: implement me");
    }

    @Test
    public void disconnectEngModeService() {
        MelcoPL.disconnectEngModeService();
        Assert.fail("TODO: implement me");
    }

    @Test
    public void initArbiterService() {
        MelcoPL.initArbiterService(mockContext);
        PowerMockito.verifyStatic(ArbiterServiceManager.class);
    }

    @Test
    public void disconnectArbiterService() {
        MelcoPL.disconnectArbiterService();
        PowerMockito.verifyStatic(ArbiterServiceManager.class);
    }

    @Test
    public void connectArbiterService() {
        do_init();
        MelcoPL.connectArbiterService(mock(ServiceConnection.class));
        verify(mockArbiterServiceManager).connect(any());
    }

    @Test
    public void connectToESM() {
        final String ESM_SERVICE = "com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvMngService";
        do_init();
        when(mockIntent.getExtras()).thenReturn(mockBundle);
        when(mockBundle.getBinder(anyString())).thenReturn(mock(IBinder.class));
        MelcoPL.connectToESM(mockIntent, mockContext);
        verify(mockBundle).getBinder(ESM_SERVICE);
    }

    @Test
    public void connectToESM_getExtras_is_null() {
        do_init();
        when(mockIntent.getExtras()).thenReturn(null);
        MelcoPL.connectToESM(mockIntent, mockContext);
        verify(mockBundle, never()).getBinder(anyString());
    }

    @Test
    public void connectToESM_getExtras_getBinder_is_null() {
        do_init();
        when(mockIntent.getExtras()).thenReturn(mockBundle);
        when(mockBundle.getBinder(anyString())).thenReturn(null);
        MelcoPL.connectToESM(mockIntent, mockContext);
        verify(mockBundle).getBinder(anyString());
    }

    @Test
    public void getCodeSigningRootCertPath() {
        MelcoPL.getCodeSigningRootCertPath();
        Assert.fail("TODO: implement me");
    }

    @Test
    public void getECUIdentityKeystorePath() {
        MelcoPL.getECUIdentityKeystorePath();
        Assert.fail("TODO: implement me");
    }

    @Test
    public void getECUNodeAddress() {
        assertEquals("CAN00x87",MelcoPL.getECUNodeAddress());
    }

    @Test
    public void getCANArchitecture() {
        do_init();

        List<Object[]> testValues = Arrays.asList(new Object[][]{
                {(byte) 0, "AtlLo"},
                {(byte) 1, "AtlMi"},
                {(byte) 2, "AtlHi"},
                {(byte) 3, "PNet"},
                {(byte) 4, "CUSW"},
                {(byte) 5, "Invaild"},
        });

        for (Object[] testVal : testValues) {
            final byte VALUE = (byte) testVal[0];
            final String EXPECTED_RESULT = (String) testVal[1];

            when(mockVehicleConfigManager.getByte(anyString(), any())).thenAnswer(getVCByteAnswer(VALUE)).thenReturn(Error.ERR_SUCCESS);
            String result = MelcoPL.getCANArchitecture();
            assertEquals("Can architecture", EXPECTED_RESULT, result);
        }
    }

    @Test
    public void getHWNumber() {
        final String ECU_HW = "\t test  ";
        final String EXPECTED_RESULT = "test";
        final String INPUT_KEY = "ECU_HARDWARE_NUMBER";
        do_init();
        when(mockVehicleConfigManager.getString(anyString(), any()))
                .thenAnswer(getVCStringAnswer(ECU_HW))
                .thenReturn(Error.ERR_SUCCESS);
        String result = MelcoPL.getHWNumber();
        assertEquals("ECU hardware number", EXPECTED_RESULT, result);
        verify(mockVehicleConfigManager).getString(eq(INPUT_KEY), any());
    }

    @Test
    public void getECUSN() {
        final String ECU_SN = "TF00000000000";
        final String INPUT_KEY = "ECUSERIALNUMBER";
        do_init();
        when(mockVehicleConfigManager.getString(anyString(), any()))
                .thenAnswer(getVCStringAnswer(ECU_SN))
                .thenReturn(Error.ERR_SUCCESS);
        String result = MelcoPL.getECUSN();
        assertEquals("ECU serial number", ECU_SN, result);
        verify(mockVehicleConfigManager).getString(eq(INPUT_KEY), any());
    }

    @Test
    public void getFwVersionForInventory() {
        Assert.fail("TODO: implement me");
    }

    @Test
    public void getAutoLogAfterUpdateSuccess() {
        Assert.fail("TODO: implement me");
    }

    @Test
    public void getPkgFormatVerCheck() {
        Assert.fail("TODO: implement me");
    }

    @Test
    public void getConditionCheck() {
        Assert.fail("TODO: implement me");
    }

    @Test
    public void getUseDevServer() {
        Assert.fail("TODO: implement me");
    }

    @Test
    public void getVcpuUpdateCommunicationMethod() {
        Assert.fail("TODO: implement me");
    }

    @Test
    public void getNetworkPath() {
        Assert.fail("TODO: implement me");
    }

    @Test
    public void setUSBListener() {
        Assert.fail("TODO: implement me");
    }

    @Test
    public void installationRequest() {
        Assert.fail("TODO: implement me");
    }

    @Test
    public void installationFinished() {
        Assert.fail("TODO: implement me");
    }

    @Test
    public void startSystemUpdate() {
        Assert.fail("TODO: implement me");
    }

    @Test
    public void finishSystemUpdate() {
        Assert.fail("TODO: implement me");
    }

    @Test
    public void addSystemUpdateListener() {
        Assert.fail("TODO: implement me");
    }

    @Test
    public void testGetVin() {
        Assert.fail("TODO: implement me");
    }

    @Test
    public void testGetBearer() {
        Assert.fail("TODO: implement me");
    }

    @Test
    public void testGetFilesDir() {
        Assert.fail("TODO: implement me");
    }

    @Test
    public void readSoftwareVersion() {
        Assert.fail("TODO: implement me");
    }

    @Test
    public void readPackageVersion() {
        Assert.fail("TODO: implement me");
    }

    @Test
    public void isAutoUpdateEnabled() {
        Assert.fail("TODO: implement me");
    }

    @Test
    public void disableAutoUpdate() {
        Assert.fail("TODO: implement me");
    }

    @Test
    public void setUpdateStatus() {
        Assert.fail("TODO: implement me");
    }

    @Test
    public void writeSoftwareVersion() {
        Assert.fail("TODO: implement me");
    }

    @Test
    public void writePackageVersion() {
        Assert.fail("TODO: implement me");
    }

    @Test
    public void isTBMAvailable() {
        Assert.fail("TODO: implement me");
    }

    @Test
    public void testIsForcedUpdate() {
        Assert.fail("TODO: implement me");
    }

    @Test
    public void isSkipBatteryCheck() {
        Assert.fail("TODO: implement me");
    }

    @Test
    public void isEnoughFreeSpaceAvailable() {
        Assert.fail("TODO: implement me");
    }

    @Test
    public void isSDWLPackageSizeAcceptable() {
        Assert.fail("TODO: implement me");
    }

    @Test
    public void isFOTAPackageSizeAcceptable() {
        Assert.fail("TODO: implement me");
    }

    @Test
    public void getFreeSpace() {
        Assert.fail("TODO: implement me");
    }

    @Test
    public void deleteTempArtifacts() {
        Assert.fail("TODO: implement me");
    }

    @Test
    public void isRegionChina() {
        Assert.fail("TODO: implement me");
    }

    @Test
    public void setIsRegionChina() {
        Assert.fail("TODO: implement me");
    }

    @Test
    public void getScomoID() {
        Assert.fail("TODO: implement me");
    }
}
