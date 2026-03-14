/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.configprovider;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class ConfigProviderTest {

    private static final String ARCHITECTURE_KEY = "CAN_ARCHI";
    private static final String TBM_PRESENT_KEY = "PROXI_CAN_NODE_35";
    private static final String PNET_TBM_PRESENT_KEY = "PNET_PROXI_TBM_SECOND_GENERATION";
    private static final String ACALL_BUTTON_CONFIG_KEY = "PROXI_ASSIST_CALL_BUTTON_CONFIG";
    private static final String PNET_ACALL_BUTTON_CONFIG_KEY
            = "PNET_PROXI_ASSIST_CALL_BUTTON_CONFIG";
    private static final String PNET_USB_CONNECTION_KEY = "PNET_PROXI_USB_CONNECTION_PRESENCE";
    private static final String MARKET_AREA_KEY = "PROXI_MARKET_AREA";
    private static final String VEHICLE_MODEL_KEY = "VEHICLE_MODEL";
    private static final String ECALL_BUTTON_VARIANT_KEY = "PROXI_ECALL_BUTTON_VARIANT";
    private static final String PNET_ECALL_BUTTON_VARIANT_KEY = "PNET_PROXI_ECALL_BUTTON_VARIANT";
    private static final String PNET_TBM_PRESENCE_KEY_RU_VEHICLE = "PNET_PROXI_TBM";
    private static final String PROXI_MODEL_YEAR = "PROXI_MODEL_YEAR";
    private static final String PNET_PROXI_MODEL_YEAR = "PNET_PROXI_MODEL_YEAR";

    private static final byte ATLANTIS_LOW = 0;
    private static final byte ATLANTIS_MID = 1;
    private static final byte ATLANTIS_HIGH = 2;
    private static final byte PNET = 3;
    private static final byte TBM_IS_ABSENT = 0;
    private static final byte TBM_IS_PRESENT = 1;
    private static final byte UNEXPECTED_VALUE = 6;
    private static final byte ACALL_BUT_ABSENT = 0;
    private static final byte ACALL_BUT_HARD_WIRED_TBM_DIRECT = 1;
    private static final byte ACALL_BUT_HARD_WIRED_HU_SELECTION = 2;
    private static final byte ACALL_BUT_REMOTE_TBM_DIRECT = 3;
    private static final byte ACALL_BUT_REMOTE_HU_SELECTION = 4;
    private static final byte USB_PRESENT = 1;
    private static final byte USB_ABSENT = 0;

    @Mock
    private IVehicleConfigReader mVehicleConfigReaderMock;

    private ConfigProvider mConfigProvider;

    @Before
    public void setUp() {
        when(mVehicleConfigReaderMock.getByte(ARCHITECTURE_KEY))
                .thenReturn((byte) EArchitectureType.ATL_MI.ordinal());
        mConfigProvider = new ConfigProvider(mVehicleConfigReaderMock);
    }

    @Test(expected = NullPointerException.class)
    public void vehicleConfigReaderIsNull() {
        mConfigProvider = new ConfigProvider(null);
    }

    @Test
    public void getArchitectureHigh() {
        when(mVehicleConfigReaderMock.getByte(ARCHITECTURE_KEY)).thenReturn(ATLANTIS_HIGH);
        EArchitectureType archType = mConfigProvider.getArchitecture();
        assertEquals(EArchitectureType.ATL_HI, archType);
    }

    @Test
    public void getArchitectureMid() {
        when(mVehicleConfigReaderMock.getByte(ARCHITECTURE_KEY)).thenReturn(ATLANTIS_MID);
        EArchitectureType archType = mConfigProvider.getArchitecture();
        assertEquals(EArchitectureType.ATL_MI, archType);
    }

    @Test
    public void getArchitectureWrongValue() {
        when(mVehicleConfigReaderMock.getByte(ARCHITECTURE_KEY)).thenReturn(UNEXPECTED_VALUE);
        EArchitectureType archType = mConfigProvider.getArchitecture();
        assertEquals(EArchitectureType.UNKNOWN, archType);
    }

    @Test
    public void getArchitectureFail() {
        doThrow(new VehicleConfigException("error"))
                .when(mVehicleConfigReaderMock).getByte(ARCHITECTURE_KEY);
        EArchitectureType archType = mConfigProvider.getArchitecture();
        assertEquals(EArchitectureType.UNKNOWN, archType);
    }

    @Test
    public void tbmIsPresent() {
        when(mVehicleConfigReaderMock.getByte(TBM_PRESENT_KEY)).thenReturn(TBM_IS_PRESENT);
        boolean result = mConfigProvider.isTBMPresent();
        assertTrue(result);
    }

    @Test
    public void testIsTbmPresentPNet() {
        when(mVehicleConfigReaderMock.getByte(ARCHITECTURE_KEY))
                .thenReturn((byte) EArchitectureType.PNET.ordinal());
        when(mVehicleConfigReaderMock.getByte(PNET_TBM_PRESENT_KEY)).thenReturn(TBM_IS_PRESENT);
        boolean result = mConfigProvider.isTBMPresent();
        assertTrue(result);
    }

    @Test
    public void testIsTbmPresentPNetRuVehicleNetCfgTbmCase() {
        when(mVehicleConfigReaderMock.getByte(ARCHITECTURE_KEY))
                .thenReturn((byte) EArchitectureType.PNET.ordinal());
        when(mVehicleConfigReaderMock.getString(VEHICLE_MODEL_KEY))
                .thenReturn(EVehicleModel.R1L_PACIFICA.getVehicleModelName());
        when(mVehicleConfigReaderMock.getByte(PNET_TBM_PRESENCE_KEY_RU_VEHICLE))
                .thenReturn(TBM_IS_PRESENT);
        assertTrue(mConfigProvider.isTBMPresent());
    }

    @Test
    public void testIsTbmPresentPNetRuVehicleTbmSecondGenerationCase() {
        when(mVehicleConfigReaderMock.getByte(ARCHITECTURE_KEY))
                .thenReturn((byte) EArchitectureType.PNET.ordinal());
        when(mVehicleConfigReaderMock.getString(VEHICLE_MODEL_KEY))
                .thenReturn(EVehicleModel.R1L_PACIFICA.getVehicleModelName());
        when(mVehicleConfigReaderMock.getByte(PNET_TBM_PRESENCE_KEY_RU_VEHICLE))
                .thenReturn(TBM_IS_ABSENT);
        when(mVehicleConfigReaderMock.getByte(PNET_TBM_PRESENT_KEY))
                .thenReturn(TBM_IS_PRESENT);
        assertTrue(mConfigProvider.isTBMPresent());
    }

    @Test
    public void testIsTbmPresentPNetRuVehicleAbsentCase() {
        when(mVehicleConfigReaderMock.getByte(ARCHITECTURE_KEY))
                .thenReturn((byte) EArchitectureType.PNET.ordinal());
        when(mVehicleConfigReaderMock.getString(VEHICLE_MODEL_KEY))
                .thenReturn(EVehicleModel.R1L_PACIFICA.getVehicleModelName());
        when(mVehicleConfigReaderMock.getByte(PNET_TBM_PRESENCE_KEY_RU_VEHICLE))
                .thenReturn(TBM_IS_ABSENT);
        when(mVehicleConfigReaderMock.getByte(PNET_TBM_PRESENT_KEY))
                .thenReturn(TBM_IS_ABSENT);
        assertFalse(mConfigProvider.isTBMPresent());
    }

    @Test
    public void testIsTbmPresentCusw() {
        when(mVehicleConfigReaderMock.getByte(ARCHITECTURE_KEY))
                .thenReturn((byte) EArchitectureType.CUSW.ordinal());
        boolean result = mConfigProvider.isTBMPresent();
        assertFalse(result);
    }

    @Test
    public void tbmIsAbsent() {
        when(mVehicleConfigReaderMock.getByte(TBM_PRESENT_KEY)).thenReturn(TBM_IS_ABSENT);
        boolean result = mConfigProvider.isTBMPresent();
        assertFalse(result);
    }

    @Test
    public void tbmIsPresentWrongValue() {
        when(mVehicleConfigReaderMock.getByte(TBM_PRESENT_KEY)).thenReturn(UNEXPECTED_VALUE);
        boolean result = mConfigProvider.isTBMPresent();
        assertFalse(result);
    }

    @Test
    public void testGetUsbConnectionPresentAtlantisLow() {
        when(mVehicleConfigReaderMock.getByte(ARCHITECTURE_KEY)).thenReturn(ATLANTIS_LOW);
        assertFalse(mConfigProvider.getUsbConnectionPresent());
    }

    @Test
    public void testGetUsbConnectionPresentAtlantisMidHigh() {
        when(mVehicleConfigReaderMock.getByte(ARCHITECTURE_KEY)).thenReturn(ATLANTIS_MID);
        assertTrue(mConfigProvider.getUsbConnectionPresent());
    }

    @Test
    public void testGetUsbConnectionPresentPnetCusw() {
        when(mVehicleConfigReaderMock.getByte(ARCHITECTURE_KEY)).thenReturn(PNET);
        when(mVehicleConfigReaderMock.getByte(PNET_USB_CONNECTION_KEY)).thenReturn(USB_PRESENT);
        assertTrue(mConfigProvider.getUsbConnectionPresent());

        when(mVehicleConfigReaderMock.getByte(PNET_USB_CONNECTION_KEY)).thenReturn(USB_ABSENT);
        assertFalse(mConfigProvider.getUsbConnectionPresent());
    }

    @Test
    public void usbIsPresentWithException() {
        when(mVehicleConfigReaderMock.getByte(ARCHITECTURE_KEY)).thenReturn(PNET);
        when(mVehicleConfigReaderMock.getByte(PNET_USB_CONNECTION_KEY))
                .thenThrow(new VehicleConfigException("error"));
        assertFalse(mConfigProvider.getUsbConnectionPresent());
    }

    @Test
    public void tbmIsPresentFail() {
        doThrow(new VehicleConfigException("error"))
                .when(mVehicleConfigReaderMock).getByte(TBM_PRESENT_KEY);
        boolean result = mConfigProvider.isTBMPresent();
        assertFalse(result);
    }

    @Test
    public void getACallButtonAbsent() {
        when(mVehicleConfigReaderMock.getByte(ACALL_BUTTON_CONFIG_KEY))
                .thenReturn(ACALL_BUT_ABSENT);
        EACallButtonConfig callButtonConfig = mConfigProvider.getACallButtonConfig();
        assertEquals(EACallButtonConfig.ABSENT, callButtonConfig);
    }

    @Test
    public void testGetACallButtonConfigPNet() {
        when(mVehicleConfigReaderMock.getByte(ARCHITECTURE_KEY))
                .thenReturn((byte) EArchitectureType.PNET.ordinal());
        when(mVehicleConfigReaderMock.getByte(PNET_ACALL_BUTTON_CONFIG_KEY))
                .thenReturn(ACALL_BUT_HARD_WIRED_HU_SELECTION);
        EACallButtonConfig callButtonConfig = mConfigProvider.getACallButtonConfig();
        assertEquals(EACallButtonConfig.HARD_WIRED_HU_SELECTION, callButtonConfig);
    }

    @Test
    public void testGetACallButtonConfigCusw() {
        when(mVehicleConfigReaderMock.getByte(ARCHITECTURE_KEY))
                .thenReturn((byte) EArchitectureType.CUSW.ordinal());
        EACallButtonConfig callButtonConfig = mConfigProvider.getACallButtonConfig();
        assertEquals(EACallButtonConfig.ABSENT, callButtonConfig);
    }

    @Test
    public void getACallButtonHwTbmDirect() {
        when(mVehicleConfigReaderMock.getByte(ACALL_BUTTON_CONFIG_KEY))
                .thenReturn(ACALL_BUT_HARD_WIRED_TBM_DIRECT);
        EACallButtonConfig callButtonConfig = mConfigProvider.getACallButtonConfig();
        assertEquals(EACallButtonConfig.HARD_WIRED_TBM_DIRECT, callButtonConfig);
    }

    @Test
    public void getACallButtonHwHuSelect() {
        when(mVehicleConfigReaderMock.getByte(ACALL_BUTTON_CONFIG_KEY))
                .thenReturn(ACALL_BUT_HARD_WIRED_HU_SELECTION);
        EACallButtonConfig callButtonConfig = mConfigProvider.getACallButtonConfig();
        assertEquals(EACallButtonConfig.HARD_WIRED_HU_SELECTION, callButtonConfig);
    }

    @Test
    public void getACallButtonRemoteTbmDirect() {
        when(mVehicleConfigReaderMock.getByte(ACALL_BUTTON_CONFIG_KEY))
                .thenReturn(ACALL_BUT_REMOTE_TBM_DIRECT);
        EACallButtonConfig callButtonConfig = mConfigProvider.getACallButtonConfig();
        assertEquals(EACallButtonConfig.REMOTE_TBM_DIRECT, callButtonConfig);
    }

    @Test
    public void getACallButtonRemoteHuSelect() {
        when(mVehicleConfigReaderMock.getByte(ACALL_BUTTON_CONFIG_KEY))
                .thenReturn(ACALL_BUT_REMOTE_HU_SELECTION);
        EACallButtonConfig callButtonConfig = mConfigProvider.getACallButtonConfig();
        assertEquals(EACallButtonConfig.REMOTE_HU_SELECTION, callButtonConfig);
    }

    @Test
    public void getACallButtonWrongValue() {
        when(mVehicleConfigReaderMock.getByte(ACALL_BUTTON_CONFIG_KEY))
                .thenReturn(UNEXPECTED_VALUE);
        EACallButtonConfig callButtonConfig = mConfigProvider.getACallButtonConfig();
        assertEquals(EACallButtonConfig.NOT_USED, callButtonConfig);
    }

    @Test
    public void getACallButtonFail() {
        doThrow(new VehicleConfigException())
                .when(mVehicleConfigReaderMock).getByte(ACALL_BUTTON_CONFIG_KEY);
        EACallButtonConfig callButtonConfig = mConfigProvider.getACallButtonConfig();
        assertEquals(EACallButtonConfig.NOT_USED, callButtonConfig);
    }

    @Test
    public void testGetMarketArea() {
        when(mVehicleConfigReaderMock.getByte(MARKET_AREA_KEY))
                .thenReturn((byte) EMarketArea.EMEA.ordinal());
        EMarketArea marketArea = mConfigProvider.getMarketArea();
        assertEquals(EMarketArea.EMEA, marketArea);
    }

    @Test
    public void testGetMarketAreaInvalidValue() {
        when(mVehicleConfigReaderMock.getByte(MARKET_AREA_KEY)).thenReturn((byte) 42);
        EMarketArea marketArea = mConfigProvider.getMarketArea();
        assertEquals(EMarketArea.UNKNOWN, marketArea);
    }

    @Test
    public void testGetMarketAreaFail() {
        doThrow(new VehicleConfigException())
                .when(mVehicleConfigReaderMock).getByte(MARKET_AREA_KEY);
        EMarketArea marketArea = mConfigProvider.getMarketArea();
        assertEquals(EMarketArea.UNKNOWN, marketArea);
    }

    @Test
    public void testGetVehicleLine() {
        when(mVehicleConfigReaderMock.getString(VEHICLE_MODEL_KEY))
                .thenReturn(EVehicleModel.R1L_500BEV.getVehicleModelName());
        EVehicleModel vehicleLine = mConfigProvider.getVehicleModel();
        assertEquals(EVehicleModel.R1L_500BEV, vehicleLine);
    }

    @Test
    public void testGetVehicleLineRenegade521() {
        when(mVehicleConfigReaderMock.getString(VEHICLE_MODEL_KEY)).thenReturn(
                EVehicleModel.R1L_RENEGADE.getVehicleModelName());
        when(mVehicleConfigReaderMock.getByte(PROXI_MODEL_YEAR)).thenReturn((byte) 0x15);
        EVehicleModel vehicleLine = mConfigProvider.getVehicleModel();
        assertEquals(EVehicleModel.R1L_RENEGADE, vehicleLine);
    }

    @Test
    public void testGetVehicleLineRenegade5211() {
        when(mVehicleConfigReaderMock.getString(VEHICLE_MODEL_KEY)).thenReturn(
                EVehicleModel.R1L_RENEGADE.getVehicleModelName());
        when(mVehicleConfigReaderMock.getByte(PROXI_MODEL_YEAR)).thenReturn((byte) 0x16);
        EVehicleModel vehicleLine = mConfigProvider.getVehicleModel();
        assertEquals(EVehicleModel.R1L_5211, vehicleLine);
    }

    @Test
    public void testGetVehicleLineDT22() {
        when(mVehicleConfigReaderMock.getString(VEHICLE_MODEL_KEY)).thenReturn(
                EVehicleModel.R1L_DT22.getVehicleModelName());
        when(mVehicleConfigReaderMock.getByte(ARCHITECTURE_KEY)).thenReturn((byte) 0x3);
        when(mVehicleConfigReaderMock.getByte(PNET_PROXI_MODEL_YEAR)).thenReturn((byte) 0x16);
        EVehicleModel vehicleLine = mConfigProvider.getVehicleModel();
        assertEquals(EVehicleModel.R1L_DT22, vehicleLine);
    }

    @Test
    public void testGetVehicleLineDT23() {
        when(mVehicleConfigReaderMock.getString(VEHICLE_MODEL_KEY)).thenReturn(
                EVehicleModel.R1L_DT23.getVehicleModelName());
        when(mVehicleConfigReaderMock.getByte(ARCHITECTURE_KEY)).thenReturn((byte) 0x3);
        when(mVehicleConfigReaderMock.getByte(PNET_PROXI_MODEL_YEAR)).thenReturn((byte) 0x17);
        EVehicleModel vehicleLine = mConfigProvider.getVehicleModel();
        assertEquals(EVehicleModel.R1L_DT23, vehicleLine);
    }

    @Test
    public void testGetVehicleLineDT24() {
        when(mVehicleConfigReaderMock.getString(VEHICLE_MODEL_KEY)).thenReturn(
                EVehicleModel.R1L_DT23.getVehicleModelName());
        when(mVehicleConfigReaderMock.getByte(ARCHITECTURE_KEY)).thenReturn((byte) 0x3);
        when(mVehicleConfigReaderMock.getByte(PNET_PROXI_MODEL_YEAR)).thenReturn((byte) 0x18);
        EVehicleModel vehicleLine = mConfigProvider.getVehicleModel();
        assertEquals(EVehicleModel.R1L_DT23, vehicleLine);
    }

    @Test
    public void testGetVehicleLineDT25() {
        when(mVehicleConfigReaderMock.getString(VEHICLE_MODEL_KEY)).thenReturn(
                EVehicleModel.R1L_DT25.getVehicleModelName());
        when(mVehicleConfigReaderMock.getByte(ARCHITECTURE_KEY)).thenReturn((byte) 0x3);
        when(mVehicleConfigReaderMock.getByte(PNET_PROXI_MODEL_YEAR)).thenReturn((byte) 0x19);
        EVehicleModel vehicleLine = mConfigProvider.getVehicleModel();
        assertEquals(EVehicleModel.R1L_DT25, vehicleLine);
    }

    @Test
    public void testGetVehicleLineDT25MaxYear() {
        when(mVehicleConfigReaderMock.getString(VEHICLE_MODEL_KEY)).thenReturn(
                EVehicleModel.R1L_DT25.getVehicleModelName());
        when(mVehicleConfigReaderMock.getByte(ARCHITECTURE_KEY)).thenReturn((byte) 0x3);
        when(mVehicleConfigReaderMock.getByte(PNET_PROXI_MODEL_YEAR)).thenReturn(Byte.MAX_VALUE);
        EVehicleModel vehicleLine = mConfigProvider.getVehicleModel();
        assertEquals(EVehicleModel.R1L_DT25, vehicleLine);
    }

    @Test
    public void testGetVehicleLineInvalidValue() {
        when(mVehicleConfigReaderMock.getString(VEHICLE_MODEL_KEY)).thenReturn("123");
        EVehicleModel vehicleLine = mConfigProvider.getVehicleModel();
        assertEquals(EVehicleModel.INVALID, vehicleLine);
    }

    @Test
    public void testGetVehicleLineFail() {
        doThrow(new VehicleConfigException())
                .when(mVehicleConfigReaderMock).getString(VEHICLE_MODEL_KEY);
        EVehicleModel vehicleLine = mConfigProvider.getVehicleModel();
        assertEquals(EVehicleModel.INVALID, vehicleLine);
    }

    @Test
    public void testGetECallButtonVariant() {
        when(mVehicleConfigReaderMock.getByte(ECALL_BUTTON_VARIANT_KEY))
                .thenReturn((byte) EECallButtonVariant.SOS.ordinal());
        EECallButtonVariant buttonVariant = mConfigProvider.getECallButtonVariant();
        assertEquals(EECallButtonVariant.SOS, buttonVariant);
    }

    @Test
    public void testGetECallButtonVariantPNet() {
        when(mVehicleConfigReaderMock.getByte(ARCHITECTURE_KEY))
                .thenReturn((byte) EArchitectureType.PNET.ordinal());
        when(mVehicleConfigReaderMock.getByte(PNET_ECALL_BUTTON_VARIANT_KEY))
                .thenReturn((byte) EECallButtonVariant.SOS.ordinal());
        EECallButtonVariant buttonVariant = mConfigProvider.getECallButtonVariant();
        assertEquals(EECallButtonVariant.SOS, buttonVariant);
    }

    @Test
    public void testGetECallButtonVariantPNetAbsentParameter() {
        when(mVehicleConfigReaderMock.getByte(ARCHITECTURE_KEY))
                .thenReturn((byte) EArchitectureType.PNET.ordinal());
        when(mVehicleConfigReaderMock.getByte(PNET_ECALL_BUTTON_VARIANT_KEY))
                .thenThrow(VehicleConfigException.class);
        EECallButtonVariant buttonVariant = mConfigProvider.getECallButtonVariant();
        assertEquals(EECallButtonVariant.HELP, buttonVariant);
    }

    @Test
    public void testGetECallButtonVariantCusw() {
        when(mVehicleConfigReaderMock.getByte(ARCHITECTURE_KEY))
                .thenReturn((byte) EArchitectureType.CUSW.ordinal());
        EECallButtonVariant buttonVariant = mConfigProvider.getECallButtonVariant();
        assertEquals(EECallButtonVariant.UNKNOWN, buttonVariant);
    }

    @Test
    public void testGetECallButtonVariantInvalidValue() {
        final byte invalidButtonVariantValue = 42;
        when(mVehicleConfigReaderMock.getByte(ECALL_BUTTON_VARIANT_KEY))
                .thenReturn(invalidButtonVariantValue);
        EECallButtonVariant buttonVariant = mConfigProvider.getECallButtonVariant();
        assertEquals(EECallButtonVariant.UNKNOWN, buttonVariant);
    }

    @Test
    public void testGetECallButtonVariantFail() {
        doThrow(new VehicleConfigException())
                .when(mVehicleConfigReaderMock).getByte(ECALL_BUTTON_VARIANT_KEY);
        EECallButtonVariant buttonVariant = mConfigProvider.getECallButtonVariant();
        assertEquals(EECallButtonVariant.UNKNOWN, buttonVariant);
    }
}
