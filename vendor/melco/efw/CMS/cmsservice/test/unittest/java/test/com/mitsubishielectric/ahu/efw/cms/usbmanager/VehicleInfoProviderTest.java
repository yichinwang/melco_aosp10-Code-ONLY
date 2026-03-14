/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.usbmanager;

import static com.mitsubishielectric.ahu.efw.lib.common.Error.ERR_FAILED;
import static com.mitsubishielectric.ahu.efw.lib.common.Error.ERR_SUCCESS;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.when;

import com.mitsubishielectric.ahu.efw.cms.service.VehicleLine;
import com.mitsubishielectric.ahu.efw.cms.service.VehicleInfoProvider;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;

import junit.framework.TestCase;

import org.mockito.Mockito;

public class VehicleInfoProviderTest extends TestCase {

    private VehicleInfoProvider mProvider = new VehicleInfoProvider();
    private VehicleConfigManager mConfigManager = Mockito.mock(VehicleConfigManager.class);

    private static final byte COUNTRY_CODE = 0x12;

    private static final byte DEFAULT_CAN_ARCHI = 0x05;
    private static final byte ALTMI_CAN_ARCHI = 0x01;
    private static final byte PNET_CAN_ARCHI = 0x03;

    private static final String VEHICLE_LINE_KEY = "PROXI_VEHICLE_LINE_CONFIGURATION";
    private static final String PNET_VEHICLE_LINE_KEY = "PNET_PROXI_VEHICLE_LINE";

    private static final String PROXI_COUNTRY_CODE = "PROXI_COUNTRY_CODE";
    private static final String PNET_PROXI_COUNTRY_CODE = "PNET_PROXI_COUNTRY_CODE";
    private static final String PNET_PROXI_DESTINATION_CODE = "PNET_PROXI_DESTINATION";

    public void testGetVehicleLineCanArchiError() {
        when(mConfigManager.getByte(anyString(), any())).thenReturn(ERR_FAILED);
        mProvider.setVehicleConfigManager(mConfigManager);

        assertEquals(VehicleLine.DEFAULT, mProvider.getVehicleLine());
    }

    public void testGetVehicleLineCanArchiDefault() {
        mProvider.setVehicleConfigManager(mConfigManager);
        mockCanArchi(DEFAULT_CAN_ARCHI);

        assertEquals(VehicleLine.DEFAULT, mProvider.getVehicleLine());
    }

    public void testGetVehicleLineRAM_1500_25DT() {
        mProvider.setVehicleConfigManager(mConfigManager);
        mockCanArchi(ALTMI_CAN_ARCHI);
        mockGetByte((byte) 0x7C, "DT", VEHICLE_LINE_KEY);
        mockVehicleConfigByte((byte) 0xFF);
        assertEquals(VehicleLine.RAM_1500_25DT, mProvider.getVehicleLine());
    }

    public void testGetVehicleLineRAM_3500_25HDCC() {
        mProvider.setVehicleConfigManager(mConfigManager);
        mockCanArchi(ALTMI_CAN_ARCHI);
        mockGetByte((byte) 0x7C, "DT", VEHICLE_LINE_KEY);
        mockVehicleConfigByte((byte) 0x82);
        assertEquals(VehicleLine.RAM_3500_25HDCC, mProvider.getVehicleLine());
    }

    public void testGetVehicleLine() {
        mockCanArchi(ALTMI_CAN_ARCHI);
        mProvider.setVehicleConfigManager(mConfigManager);
        mockGetByte((byte) -1, "", VEHICLE_LINE_KEY);
        assertEquals(VehicleLine.DEFAULT, mProvider.getVehicleLine());

        mockGetByte((byte) 0x35, "Toro", VEHICLE_LINE_KEY);
        mockVehicleConfigByte((byte) 0xFF);
        assertEquals(VehicleLine.FIAT_TORO, mProvider.getVehicleLine());
    }

    public void testGetVehicleLinePNET() {
        mockCanArchi(PNET_CAN_ARCHI);
        mProvider.setVehicleConfigManager(mConfigManager);
        mockGetByte((byte) -1, "", PNET_VEHICLE_LINE_KEY);
        assertEquals(VehicleLine.DEFAULT, mProvider.getVehicleLine());

        mockGetByte((byte) 0x1F, "D2", PNET_VEHICLE_LINE_KEY);
        mockVehicleConfigByte((byte) 0xFF);
        assertEquals(VehicleLine.RAM_3500, mProvider.getVehicleLine());
    }

    public void testGetVehicleLineNullConfigManager() {
        mockGetByte((byte) -1, "", VEHICLE_LINE_KEY);
        assertEquals(VehicleLine.DEFAULT, mProvider.getVehicleLine());
    }

    public void testgetHuManufacturer() {
        mProvider.setVehicleConfigManager(mConfigManager);

        mockGetString(null, 0);
        assertEquals("UNKNOWN", mProvider.getVehicleManufacturer());

        mockGetString(null, -1);
        assertEquals("UNKNOWN", mProvider.getVehicleManufacturer());

        mockGetString("DUMMY_MANUFACTURER", 0);
        assertEquals("DUMMY_MANUFACTURER", mProvider.getVehicleManufacturer());

        mockGetString("DUMMY_MANUFACTURER_SECOND", 0);
        assertEquals("DUMMY_MANUFACTURER", mProvider.getVehicleManufacturer());
    }


    public void testgetHuManufacturerNullConfigManager() {
        mockGetString(null, 0);
        assertEquals("UNKNOWN", mProvider.getVehicleManufacturer());

        mockGetString(null, -1);
        assertEquals("UNKNOWN", mProvider.getVehicleManufacturer());

        mockGetString("DUMMY_MANUFACTURER", 0);
        assertEquals("UNKNOWN", mProvider.getVehicleManufacturer());

        mockGetString("DUMMY_MANUFACTURER_SECOND", 0);
        assertEquals("UNKNOWN", mProvider.getVehicleManufacturer());
    }

    public void testGetCountryCode() {
        mockCanArchi(ALTMI_CAN_ARCHI);
        mProvider.setVehicleConfigManager(mConfigManager);
        mockGetByte(COUNTRY_CODE, "", PROXI_COUNTRY_CODE);
        assertEquals(COUNTRY_CODE, mProvider.getCountryCode());
    }

    public void testGetCountryCodePNet() {
        mockCanArchi(PNET_CAN_ARCHI);
        mProvider.setVehicleConfigManager(mConfigManager);
        mockGetByte(COUNTRY_CODE, "", PNET_PROXI_DESTINATION_CODE);
        assertEquals(COUNTRY_CODE, mProvider.getCountryCode());
    }

    public void testGetCountryCodeGetByteError() {
        mProvider.setVehicleConfigManager(mConfigManager);
        when(mConfigManager.getByte(anyString(), any())).thenReturn(ERR_FAILED);
        assertEquals(0, mProvider.getCountryCode());
    }

    public void testGetCountryCodeNullConfigManager() {
        assertEquals(0, mProvider.getCountryCode());
    }

    public void testGetConfigManager() {
        mProvider.setVehicleConfigManager(mConfigManager);
        assertEquals(mConfigManager, mProvider.getVehicleConfigManager());
    }

    private void mockCanArchi(int result) {
        Mockito.doAnswer(i -> {
            VCByte b = i.getArgument(1);
            b.value = (byte) result;
            return ERR_SUCCESS;
        }).when(mConfigManager).getByte(eq("CAN_ARCHI"), any());
    }

    private void mockGetByte(byte result, String model, String proxyParam) {
        Mockito.doAnswer(i -> {
            VCByte b = i.getArgument(1);
            b.value = result;
            return 0;
        }).when(mConfigManager).getByte(eq(proxyParam), any());
        doAnswer(i -> {
            ((VCString) i.getArgument(1)).value = model;
            return 0;
        }).when(mConfigManager).getString(eq("VEHICLE_MODEL"), any());
    }

    private void mockVehicleConfigByte(byte config) {
        doAnswer(i -> {
            ((VCByte) i.getArgument(1)).value = config;
            return 0;
        }).when(mConfigManager).getByte(eq("ME_VEHICLE_LINE_CONFIGURATION"), any());
    }

    private void mockGetString(String result, int retVal) {
        Mockito.doAnswer(i -> {
            VCString b = i.getArgument(1);
            b.value = result;
            return retVal;
        }).when(mConfigManager).getString(eq("HU_MANUFACTURE"), any());
    }

}
