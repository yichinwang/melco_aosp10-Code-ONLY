package com.mitsubishielectric.ahu.app.engmode.data;

import com.mitsubishielectric.ahu.lib.engmodeserviceinterface.EngModeServiceInterfaceConstants;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;


public class EngModeResponseStructureTest {

    EngModeResponseStructure engModeResponseStructure = new EngModeResponseStructure();

    /**
     * Method to be called before a test case
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * Method to test the getData.
     */
    @Test
    public void test_getData() throws Exception {
        String result = engModeResponseStructure.getData(0);
        Assert.assertEquals("", result);
    }

    /**
     * Method to test the getData.
     */
    @Test
    public void test_getData_hupartnum() throws Exception {
        String result = engModeResponseStructure.getData(EngModeServiceInterfaceConstants
                .EngModeKindId.HW_PART_NUMBER);
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getData.
     */
    @Test
    public void test_getData_serial_num() throws Exception {
        String result = engModeResponseStructure.getData(EngModeServiceInterfaceConstants
                .EngModeKindId.SERIAL_NUMBER);
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getData.
     */
    @Test
    public void test_getData_hw_release_num() throws Exception {
        String result = engModeResponseStructure.getData(EngModeServiceInterfaceConstants
                .EngModeKindId.HW_RELEASE_NUMBER);
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getData.
     */
    @Test
    public void test_getData_hw_production_date() throws Exception {
        String result = engModeResponseStructure.getData(EngModeServiceInterfaceConstants
                .EngModeKindId.HW_PRODUCTION_DATE);
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getData.
     */
    @Test
    public void test_getData_ecuVoltage() throws Exception {
        String result = engModeResponseStructure.getData(EngModeServiceInterfaceConstants
                .EngModeKindId.ECU_VOLTAGE_BYTE);
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getData.
     */
    @Test
    public void test_getData_miconeStatus() throws Exception {
        String result = engModeResponseStructure.getData(EngModeServiceInterfaceConstants
                .EngModeKindId.MIC_1_STATUS_BYTE);
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getData.
     */
    @Test
    public void test_getData_mictwoStatus() throws Exception {
        String result = engModeResponseStructure.getData(EngModeServiceInterfaceConstants
                .EngModeKindId.MIC_2_STATUS_BYTE);
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getData.
     */
    @Test
    public void test_getData_fl() throws Exception {
        String result = engModeResponseStructure.getData(EngModeServiceInterfaceConstants
                .EngModeKindId.FL_SPEAKER_STATUS);
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getData.
     */
    @Test
    public void test_getData_fr() throws Exception {
        String result = engModeResponseStructure.getData(EngModeServiceInterfaceConstants
                .EngModeKindId.FR_SPEAKER_STATUS);
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getData.
     */
    @Test
    public void test_getData_rl() throws Exception {
        String result = engModeResponseStructure.getData(EngModeServiceInterfaceConstants
                .EngModeKindId.RL_SPEAKER_STATUS);
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getData.
     */
    @Test
    public void test_getData_rr() throws Exception {
        String result = engModeResponseStructure.getData(EngModeServiceInterfaceConstants
                .EngModeKindId.RR_SPEAKER_STATUS);
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getData.
     */
    @Test
    public void test_getData_wifi_antenna() throws Exception {
        String result = engModeResponseStructure.getData(EngModeServiceInterfaceConstants
                .EngModeKindId.WIFI_CONNECTION_STATUS);
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getData.
     */
    @Test
    public void test_getData_gps_antenna() throws Exception {
        String result = engModeResponseStructure.getData(EngModeServiceInterfaceConstants
                .EngModeKindId.GPS_CONNECTION_STATUS);
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getData.
     */
    @Test
    public void test_getData_gps_signal_strength() throws Exception {
        String result = engModeResponseStructure.getData(EngModeServiceInterfaceConstants
                .EngModeKindId.GPS_SIGNAL_STRENGTH);
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getData.
     */
    @Test
    public void test_getData_dtc_info_send_data_size() throws Exception {
        String result = engModeResponseStructure.getData(EngModeServiceInterfaceConstants
                .EngModeKindId.DTC_INFO_SEND_DATA_SIZE);
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getData.
     */
    @Test
    public void test_getData_dtc_info_data_no() throws Exception {
        String result = engModeResponseStructure.getData(EngModeServiceInterfaceConstants
                .EngModeKindId.DTC_INFO_DATA_NO);
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getData.
     */
    @Test
    public void test_getData_dtc_info_dtc_code() throws Exception {
        String result = engModeResponseStructure.getData(EngModeServiceInterfaceConstants
                .EngModeKindId.DTC_INFO_DTC_CODE);
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getData.
     */
    @Test
    public void test_getData_dtc_info_dtc_status() throws Exception {
        String result = engModeResponseStructure.getData(EngModeServiceInterfaceConstants
                .EngModeKindId.DTC_INFO_DTC_STATUS);
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getData.
     */
    @Test
    public void test_getData_dtc_info_did() throws Exception {
        String result = engModeResponseStructure.getData(EngModeServiceInterfaceConstants
                .EngModeKindId.DTC_INFO_DID_1008);
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getData.
     */
    @Test
    public void test_getData_dtc_info_ecu_life_theme() throws Exception {
        String result = engModeResponseStructure.getData(EngModeServiceInterfaceConstants
                .EngModeKindId.DTC_INFO_ECU_LIFE_TIME);
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getData.
     */
    @Test
    public void test_getData_dtc_info_did_1009() throws Exception {
        String result = engModeResponseStructure.getData(EngModeServiceInterfaceConstants
                .EngModeKindId.DTC_INFO_DID_1009);
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getData.
     */
    @Test
    public void test_getData_dtc_info_ecu_time_stamp_from_ignition_on() throws Exception {
        String result = engModeResponseStructure.getData(EngModeServiceInterfaceConstants
                .EngModeKindId.DTC_INFO_ECU_TIME_STAMP_FROM_IGNITION_ON);
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getData.
     */
    @Test
    public void test_getData_dtc_info_did_200A() throws Exception {
        String result = engModeResponseStructure.getData(EngModeServiceInterfaceConstants
                .EngModeKindId.DTC_INFO_DID_200A);
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getData.
     */
    @Test
    public void test_getData_dtc_info_ignition_on_counter() throws Exception {
        String result = engModeResponseStructure.getData(EngModeServiceInterfaceConstants
                .EngModeKindId.DTC_INFO_IGNITION_ON_COUNTER);
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getData.
     */
    @Test
    public void test_getData_dtc_info_did_6082() throws Exception {
        String result = engModeResponseStructure.getData(EngModeServiceInterfaceConstants
                .EngModeKindId.DTC_INFO_DID_6082);
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getData.
     */
    @Test
    public void test_getData_dtc_info_dtc_failure_type() throws Exception {
        String result = engModeResponseStructure.getData(EngModeServiceInterfaceConstants
                .EngModeKindId.DTC_INFO_DTC_FAILURE_TYPE);
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getData.
     */
    @Test
    public void test_getData_dtc_info_did_1921() throws Exception {
        String result = engModeResponseStructure.getData(EngModeServiceInterfaceConstants
                .EngModeKindId.DTC_INFO_DID_1921);
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getData.
     */
    @Test
    public void test_getData_dtc_info_operation_mode_status() throws Exception {
        String result = engModeResponseStructure.getData(EngModeServiceInterfaceConstants
                .EngModeKindId.DTC_INFO_OPERATION_MODE_STATUS);
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getData.
     */
    @Test
    public void test_getData_dtc_info_did_2001() throws Exception {
        String result = engModeResponseStructure.getData(EngModeServiceInterfaceConstants
                .EngModeKindId.DTC_INFO_DID_2001);
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getData.
     */
    @Test
    public void test_getData_dtc_info_odometer() throws Exception {
        String result = engModeResponseStructure.getData(EngModeServiceInterfaceConstants
                .EngModeKindId.DTC_INFO_ODOMETER);
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getData.
     */
    @Test
    public void test_getData_dtc_info_did_1002() throws Exception {
        String result = engModeResponseStructure.getData(EngModeServiceInterfaceConstants
                .EngModeKindId.DTC_INFO_DID_1002);
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getData.
     */
    @Test
    public void test_getData_dtc_info_vehicle_speed() throws Exception {
        String result = engModeResponseStructure.getData(EngModeServiceInterfaceConstants
                .EngModeKindId.DTC_INFO_VEHICLE_SPEED);
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getData.
     */
    @Test
    public void test_getData_dtc_info_did_1004() throws Exception {
        String result = engModeResponseStructure.getData(EngModeServiceInterfaceConstants
                .EngModeKindId.DTC_INFO_DID_1004);
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getData.
     */
    @Test
    public void test_getData_dtc_info_battery_voltage() throws Exception {
        String result = engModeResponseStructure.getData(EngModeServiceInterfaceConstants
                .EngModeKindId.DTC_INFO_BATTERY_VOLTAGE);
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getData.
     */
    @Test
    public void test_getData_dtc_info_did_1823() throws Exception {
        String result = engModeResponseStructure.getData(EngModeServiceInterfaceConstants
                .EngModeKindId.DTC_INFO_DID_1823);
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getData.
     */
    @Test
    public void test_getData_dtc_info_internal_temperature() throws Exception {
        String result = engModeResponseStructure.getData(EngModeServiceInterfaceConstants
                .EngModeKindId.DTC_INFO_INTERNAL_TEMPERATURE);
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getHwPartNumber.
     */
    @Test
    public void test_getHwPartNumber() throws Exception {
        String result = engModeResponseStructure.getHwPartNumber();
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getSerialNumber.
     */
    @Test
    public void test_getSerialNumber() throws Exception {
        String result = engModeResponseStructure.getSerialNumber();
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getHwProductionDate.
     */
    @Test
    public void test_getHwProductionDate() throws Exception {
        String result = engModeResponseStructure.getHwProductionDate();
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getHwReleaseNumber.
     */
    @Test
    public void test_getHwReleaseNumber() throws Exception {
        String result = engModeResponseStructure.getHwReleaseNumber();
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getEcuVoltage.
     */
    @Test
    public void test_getEcuVoltage() throws Exception {
        String result = engModeResponseStructure.getEcuVoltage();
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getMic1Status.
     */
    @Test
    public void test_getMic1Status() throws Exception {
        String result = engModeResponseStructure.getMic1Status();
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getMic2Status.
     */
    @Test
    public void test_getMic2Status() throws Exception {
        String result = engModeResponseStructure.getMic2Status();
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getFrontLeftLoudSpeakerStatus.
     */
    @Test
    public void test_getFrontLeftLoudSpeakerStatus() throws Exception {
        String result = engModeResponseStructure.getFrontLeftLoudSpeakerStatus();
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getFrontRightLoudSpeakerStatus.
     */
    @Test
    public void test_getFrontRightLoudSpeakerStatus() throws Exception {
        String result = engModeResponseStructure.getFrontRightLoudSpeakerStatus();
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getRearLeftLoudSpeakerStatus.
     */
    @Test
    public void test_getRearLeftLoudSpeakerStatus() throws Exception {
        String result = engModeResponseStructure.getRearLeftLoudSpeakerStatus();
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getRearRightLoudSpeakerStatus.
     */
    @Test
    public void test_getRearRightLoudSpeakerStatus() throws Exception {
        String result = engModeResponseStructure.getRearRightLoudSpeakerStatus();
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getWifiAntennaConnectionStatus.
     */
    @Test
    public void test_getWifiAntennaConnectionStatus() throws Exception {
        String result = engModeResponseStructure.getWifiAntennaConnectionStatus();
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getGpsAntennaConnectionStatus.
     */
    @Test
    public void test_getGpsAntennaConnectionStatus() throws Exception {
        String result = engModeResponseStructure.getGpsAntennaConnectionStatus();
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getGpsSignalStrength.
     */
    @Test
    public void test_getGpsSignalStrength() throws Exception {
        String result = engModeResponseStructure.getGpsSignalStrength();
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getEqVersion.
     */
    @Test
    public void test_getEqVersion() throws Exception {
        String result = engModeResponseStructure.getEqVersion();
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getEqSettingTotalDataSize.
     */
    @Test
    public void test_getEqSettingTotalDataSize() throws Exception {
        String result = engModeResponseStructure.getEqSettingTotalDataSize();
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getEqSettingSendDataSize.
     */
    @Test
    public void test_getEqSettingSendDataSize() throws Exception {
        String result = engModeResponseStructure.getEqSettingSendDataSize();
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getEqSettingDataNo.
     */
    @Test
    public void test_getEqSettingDataNo() throws Exception {
        String result = engModeResponseStructure.getEqSettingDataNo();
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getEqSettingEqualizerData.
     */
    @Test
    public void test_getEqSettingEqualizerData() throws Exception {
        String result = engModeResponseStructure.getEqSettingEqualizerData();
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getDtcTotalDataSize.
     */
    @Test
    public void test_getDtcTotalDataSize() throws Exception {
        String result = engModeResponseStructure.getDtcTotalDataSize();
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getDtcSendDataSize.
     */
    @Test
    public void test_getDtcSendDataSize() throws Exception {
        String result = engModeResponseStructure.getDtcSendDataSize();
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getDtcDataNo.
     */
    @Test
    public void test_getDtcDataNo() throws Exception {
        String result = engModeResponseStructure.getDtcDataNo();
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getDtcCode.
     */
    @Test
    public void test_getDtcCode() throws Exception {
        String result = engModeResponseStructure.getDtcCode();
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getDtcDid1008.
     */
    @Test
    public void test_getDtcDid1008() throws Exception {
        String result = engModeResponseStructure.getDtcDid1008();
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getDtcEcuLifeTime.
     */
    @Test
    public void test_getDtcEcuLifeTime() throws Exception {
        String result = engModeResponseStructure.getDtcEcuLifeTime();
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getDtcDid1009.
     */
    @Test
    public void test_getDtcDid1009() throws Exception {
        String result = engModeResponseStructure.getDtcDid1009();
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getDtcEcuTimeStampFromIgnitionOn.
     */
    @Test
    public void test_getDtcEcuTimeStampFromIgnitionOn() throws Exception {
        String result = engModeResponseStructure.getDtcEcuTimeStampFromIgnitionOn();
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getDtcDid200A.
     */
    @Test
    public void test_getDtcDid200A() throws Exception {
        String result = engModeResponseStructure.getDtcDid200A();
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getDtcIgnitionOnCounter.
     */
    @Test
    public void test_getDtcIgnitionOnCounter() throws Exception {
        String result = engModeResponseStructure.getDtcIgnitionOnCounter();
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getDtcDid6082.
     */
    @Test
    public void test_getDtcDid6082() throws Exception {
        String result = engModeResponseStructure.getDtcDid6082();
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getDtcFailureType.
     */
    @Test
    public void test_getDtcFailureType() throws Exception {
        String result = engModeResponseStructure.getDtcFailureType();
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getDtcDid1921.
     */
    @Test
    public void test_getDtcDid1921() throws Exception {
        String result = engModeResponseStructure.getDtcDid1921();
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getDtcOperationModeStatus.
     */
    @Test
    public void test_getDtcOperationModeStatus() throws Exception {
        String result = engModeResponseStructure.getDtcOperationModeStatus();
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getDtcDid2001.
     */
    @Test
    public void test_getDtcDid2001() throws Exception {
        String result = engModeResponseStructure.getDtcDid2001();
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getDtcOdometer.
     */
    @Test
    public void test_getDtcOdometer() throws Exception {
        String result = engModeResponseStructure.getDtcOdometer();
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getDtcDid1002.
     */
    @Test
    public void test_getDtcDid1002() throws Exception {
        String result = engModeResponseStructure.getDtcDid1002();
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getDtcVehicleSpeed.
     */
    @Test
    public void test_getDtcVehicleSpeed() throws Exception {
        String result = engModeResponseStructure.getDtcVehicleSpeed();
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getDtcDid1004.
     */
    @Test
    public void test_getDtcDid1004() throws Exception {
        String result = engModeResponseStructure.getDtcDid1004();
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getDtcBatteryVoltage.
     */
    @Test
    public void test_getDtcBatteryVoltage() throws Exception {
        String result = engModeResponseStructure.getDtcBatteryVoltage();
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getDtcDid1823.
     */
    @Test
    public void test_getDtcDid1823() throws Exception {
        String result = engModeResponseStructure.getDtcDid1823();
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getDtcInternalTemperature.
     */
    @Test
    public void test_getDtcInternalTemperature() throws Exception {
        String result = engModeResponseStructure.getDtcInternalTemperature();
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the getDtcStatus.
     */
    @Test
    public void test_getDtcStatus() throws Exception {
        String result = engModeResponseStructure.getDtcStatus();
        Assert.assertEquals("--", result);
    }

    /**
     * Method to test the setHwPartNumber.
     */
    @Test
    public void test_setHwPartNumber() throws Exception {
        engModeResponseStructure.setHwPartNumber("hwPartNumber");
    }

    /**
     * Method to test the setSerialNumber.
     */
    @Test
    public void test_setSerialNumber() throws Exception {
        engModeResponseStructure.setSerialNumber("serialNumber");
    }

    /**
     * Method to test the setHwProductionDate.
     */
    @Test
    public void test_setHwProductionDate() throws Exception {
        engModeResponseStructure.setHwProductionDate("hwProductionDate");
    }

    /**
     * Method to test the setHwReleaseNumber.
     */
    @Test
    public void test_setHwReleaseNumber() throws Exception {
        engModeResponseStructure.setHwReleaseNumber("hwReleaseNumber");
    }

    /**
     * Method to test the setEcuVoltage.
     */
    @Test
    public void test_setEcuVoltage() throws Exception {
        engModeResponseStructure.setEcuVoltage("ecuVoltage");
    }

    /**
     * Method to test the setMic1Status.
     */
    @Test
    public void test_setMic1Status() throws Exception {
        engModeResponseStructure.setMic1Status("mic1Status");
    }

    /**
     * Method to test the setMic2Status.
     */
    @Test
    public void test_setMic2Status() throws Exception {
        engModeResponseStructure.setMic2Status("mic2Status");
    }

    /**
     * Method to test the setFrontLeftLoudSpeakerStatus.
     */
    @Test
    public void test_setFrontLeftLoudSpeakerStatus() throws Exception {
        engModeResponseStructure.setFrontLeftLoudSpeakerStatus("frontLeftLoudSpeakerStatus");
    }

    /**
     * Method to test the setFrontRightLoudSpeakerStatus.
     */
    @Test
    public void test_setFrontRightLoudSpeakerStatus() throws Exception {
        engModeResponseStructure.setFrontRightLoudSpeakerStatus("frontRightLoudSpeakerStatus");
    }

    /**
     * Method to test the setRearLeftLoudSpeakerStatus.
     */
    @Test
    public void test_setRearLeftLoudSpeakerStatus() throws Exception {
        engModeResponseStructure.setRearLeftLoudSpeakerStatus("rearLeftLoudSpeakerStatus");
    }

    /**
     * Method to test the setRearRightLoudSpeakerStatus.
     */
    @Test
    public void test_setRearRightLoudSpeakerStatus() throws Exception {
        engModeResponseStructure.setRearRightLoudSpeakerStatus("rearRightLoudSpeakerStatus");
    }

    /**
     * Method to test the setWifiAntennaConnectionStatus.
     */
    @Test
    public void test_setWifiAntennaConnectionStatus() throws Exception {
        engModeResponseStructure.setWifiAntennaConnectionStatus("wifiAntennaConnectionStatus");
    }

    /**
     * Method to test the setGpsAntennaConnectionStatus.
     */
    @Test
    public void test_setGpsAntennaConnectionStatus() throws Exception {
        engModeResponseStructure.setGpsAntennaConnectionStatus("gpsAntennaConnectionStatus");
    }

    /**
     * Method to test the setGpsSignalStrength.
     */
    @Test
    public void test_setGpsSignalStrength() throws Exception {
        engModeResponseStructure.setGpsSignalStrength("gpsSignalStrength");
    }

    /**
     * Method to test the setEqVersion.
     */
    @Test
    public void test_setEqVersion() throws Exception {
        engModeResponseStructure.setEqVersion("eqVersion");
    }

    /**
     * Method to test the setEqSettingTotalDataSize.
     */
    @Test
    public void test_setEqSettingTotalDataSize() throws Exception {
        engModeResponseStructure.setEqSettingTotalDataSize("eqSettingTotalDataSize");
    }

    /**
     * Method to test the setEqSettingSendDataSize.
     */
    @Test
    public void test_setEqSettingSendDataSize() throws Exception {
        engModeResponseStructure.setEqSettingSendDataSize("eqSettingSendDataSize");
    }

    /**
     * Method to test the setEqSettingDataNo.
     */
    @Test
    public void test_setEqSettingDataNo() throws Exception {
        engModeResponseStructure.setEqSettingDataNo("eqSettingDataNo");
    }

    /**
     * Method to test the setEqSettingEqualizerData.
     */
    @Test
    public void test_setEqSettingEqualizerData() throws Exception {
        engModeResponseStructure.setEqSettingEqualizerData("eqSettingEqualizerData");
    }

    /**
     * Method to test the setDtcTotalDataSize.
     */
    @Test
    public void test_setDtcTotalDataSize() throws Exception {
        engModeResponseStructure.setDtcTotalDataSize("dtcTotalDataSize");
    }

    /**
     * Method to test the setDtcSendDataSize.
     */
    @Test
    public void test_setDtcSendDataSize() throws Exception {
        engModeResponseStructure.setDtcSendDataSize("dtcSendDataSize");
    }

    /**
     * Method to test the setDtcDataNo.
     */
    @Test
    public void test_setDtcDataNo() throws Exception {
        engModeResponseStructure.setDtcDataNo("dtcDataNo");
    }

    /**
     * Method to test the setDtcCode.
     */
    @Test
    public void test_setDtcCode() throws Exception {
        engModeResponseStructure.setDtcCode("dtcCode");
    }

    /**
     * Method to test the setDtcDid1008.
     */
    @Test
    public void test_setDtcDid1008() throws Exception {
        engModeResponseStructure.setDtcDid1008("dtcDid1008");
    }

    /**
     * Method to test the setDtcEcuLifeTime.
     */
    @Test
    public void test_setDtcEcuLifeTime() throws Exception {
        engModeResponseStructure.setDtcEcuLifeTime("dtcEcuLifeTime");
    }

    /**
     * Method to test the setDtcDid1009.
     */
    @Test
    public void test_setDtcDid1009() throws Exception {
        engModeResponseStructure.setDtcDid1009("dtcDid1009");
    }

    /**
     * Method to test the setDtcEcuTimeStampFromIgnitionOn.
     */
    @Test
    public void test_setDtcEcuTimeStampFromIgnitionOn() throws Exception {
        engModeResponseStructure.setDtcEcuTimeStampFromIgnitionOn("dtcEcuTimeStampFromIgnitionOn");
    }

    /**
     * Method to test the setDtcDid200A.
     */
    @Test
    public void test_setDtcDid200A() throws Exception {
        engModeResponseStructure.setDtcDid200A("dtcDid200A");
    }

    /**
     * Method to test the setDtcIgnitionOnCounter.
     */
    @Test
    public void test_setDtcIgnitionOnCounter() throws Exception {
        engModeResponseStructure.setDtcIgnitionOnCounter("dtcIgnitionOnCounter");
    }

    /**
     * Method to test the setDtcDid6082.
     */
    @Test
    public void test_setDtcDid6082() throws Exception {
        engModeResponseStructure.setDtcDid6082("dtcDid6082");
    }

    /**
     * Method to test the setDtcFailureType.
     */
    @Test
    public void test_setDtcFailureType() throws Exception {
        engModeResponseStructure.setDtcFailureType("dtcFailureType");
    }

    /**
     * Method to test the setDtcDid1921.
     */
    @Test
    public void test_setDtcDid1921() throws Exception {
        engModeResponseStructure.setDtcDid1921("dtcDid1921");
    }

    /**
     * Method to test the setDtcOperationModeStatus.
     */
    @Test
    public void test_setDtcOperationModeStatus() throws Exception {
        engModeResponseStructure.setDtcOperationModeStatus("dtcOperationModeStatus");
    }

    /**
     * Method to test the setDtcDid2001.
     */
    @Test
    public void test_setDtcDid2001() throws Exception {
        engModeResponseStructure.setDtcDid2001("dtcDid2001");
    }

    /**
     * Method to test the setDtcOdometer.
     */
    @Test
    public void test_setDtcOdometer() throws Exception {
        engModeResponseStructure.setDtcOdometer("dtcOdometer");
    }

    /**
     * Method to test the setDtcDid1002.
     */
    @Test
    public void test_setDtcDid1002() throws Exception {
        engModeResponseStructure.setDtcDid1002("dtcDid1002");
    }

    /**
     * Method to test the setDtcVehicleSpeed.
     */
    @Test
    public void test_setDtcVehicleSpeed() throws Exception {
        engModeResponseStructure.setDtcVehicleSpeed("dtcVehicleSpeed");
    }

    /**
     * Method to test the setDtcDid1004.
     */
    @Test
    public void test_setDtcDid1004() throws Exception {
        engModeResponseStructure.setDtcDid1004("dtcDid1004");
    }

    /**
     * Method to test the setDtcBatteryVoltage.
     */
    @Test
    public void test_setDtcBatteryVoltage() throws Exception {
        engModeResponseStructure.setDtcBatteryVoltage("dtcBatteryVoltage");
    }

    /**
     * Method to test the setDtcDid1823.
     */
    @Test
    public void test_setDtcDid1823() throws Exception {
        engModeResponseStructure.setDtcDid1823("dtcDid1823");
    }

    /**
     * Method to test the setDtcInternalTemperature.
     */
    @Test
    public void test_setDtcInternalTemperature() throws Exception {
        engModeResponseStructure.setDtcInternalTemperature("dtcInternalTemperature");
    }

    /**
     * Method to test the setDtcStatus.
     */
    @Test
    public void test_setDtcStatus() throws Exception {
        engModeResponseStructure.setDtcStatus("dtcStatus");
    }
}
