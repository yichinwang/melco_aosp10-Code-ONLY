/**
 * @file       EngModeResponseStructure.java
 * @brief      EngModeResponseStructure class is the structure of Engineering Mode response.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Jayadev Sirurmath
 */

package com.mitsubishielectric.ahu.app.engmode.data;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeLogIds;
import com.mitsubishielectric.ahu.lib.engmodeserviceinterface.EngModeServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

/**
 * @brief EngModeResponseStructure class is the structure of Engineering Mode response.
 */
public class EngModeResponseStructure {

    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogerInstance;

    /**
     * Member variable to hold the value of HW Part Number
     */
    private String mHwPartNumber = EngModeServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of Serial Number
     */
    private String mSerialNumber = EngModeServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of HW Production Date
     */
    private String mHwProductionDate = EngModeServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of HW Release Number
     */
    private String mHwReleaseNumber = EngModeServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of ECU Voltage
     */
    private String mEcuVoltage = EngModeServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of MIC1 Status
     */
    private String mMic1Status = EngModeServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of MIC2 Status
     */
    private String mMic2Status = EngModeServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of Front Left Loud Speaker Status
     */
    private String mFrontLeftLoudSpeakerStatus = EngModeServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of Front Right Loud Speaker Status
     */
    private String mFrontRightLoudSpeakerStatus = EngModeServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of Rear Left Loud Speaker Status
     */
    private String mRearLeftLoudSpeakerStatus = EngModeServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of Rear Right Loud Speaker Status
     */
    private String mRearRightLoudSpeakerStatus = EngModeServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of Wifi Antenna Status
     */
    private String mWifiAntennaConnectionStatus = EngModeServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of GPSC Antenna Status
     */
    private String mGpsAntennaConnectionStatus = EngModeServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of GPS Signal Strength
     */
    private String mGpsSignalStrength = EngModeServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of EQ version
     */
    private String mEqVersion = EngModeServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of EQ Settings Data Size
     */
    private String mEqSettingTotalDataSize = EngModeServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of EQ Settings Send Data Size
     */
    private String mEqSettingSendDataSize = EngModeServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of EQ Settings Data No
     */
    private String mEqSettingDataNo = EngModeServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of EQ Settings Equalizer Data
     */
    private String mEqSettingEqualizerData = EngModeServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of DTC Data Size
     */
    private String mDtcTotalDataSize = EngModeServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of DTC Send Data Size
     */
    private String mDtcSendDataSize = EngModeServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of DTC Data No
     */
    private String mDtcDataNo = EngModeServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of DTC Code
     */
    private String mDtcCode = EngModeServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of DTC Status
     */
    private String mDtcStatus = EngModeServiceInterfaceConstants.INVALID_VALUE;


    /**
     * Member variable to hold the value of DTC DID 1008
     */
    private String mDtcDid1008 = EngModeServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of DTC ECU Life Time
     */
    private String mDtcEcuLifeTime = EngModeServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of DTC DID 1009
     */
    private String mDtcDid1009 = EngModeServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of DTC ECU Time Stamp from Ignition on
     */
    private String mDtcEcuTimeStampFromIgnitionOn = EngModeServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of DTC DID 200A
     */
    private String mDtcDid200A = EngModeServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of DTC Ignition on counter
     */
    private String mDtcIgnitionOnCounter = EngModeServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of DTC DID 6082
     */
    private String mDtcDid6082 = EngModeServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of DTC Failure Type
     */
    private String mDtcFailureType = EngModeServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of DTC DID 1921
     */
    private String mDtcDid1921 = EngModeServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of DTC Operation Mode Status
     */
    private String mDtcOperationModeStatus = EngModeServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of DTC DID 2001
     */
    private String mDtcDid2001 = EngModeServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of DTC Odometer
     */
    private String mDtcOdometer = EngModeServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of DTC DID 1002
     */
    private String mDtcDid1002 = EngModeServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of DTC Vehicle Speed
     */
    private String mDtcVehicleSpeed = EngModeServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of DTC DID 1004
     */
    private String mDtcDid1004 = EngModeServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of DTC Battery Voltage
     */
    private String mDtcBatteryVoltage = EngModeServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to hold the value of DTC DID 1823
     */
    private String mDtcDid1823 = EngModeServiceInterfaceConstants.INVALID_VALUE;



    /**
     * Member variable to hold the value of DTC Internal Temperature
     */
    private String mDtcInternalTemperature = EngModeServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Default Constructor
     */
    public EngModeResponseStructure() {

        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.ENG_MODE_HMI_FUNCTION_ID);
    }

    /**
     * @brief Method to get Data
     * @return String : Kind value
     */
    public String getData(int kind) {
        entryLog();
        String value = "";
        switch (kind) {
            case EngModeServiceInterfaceConstants.EngModeKindId.HW_PART_NUMBER:
                value = getHwPartNumber();
                break;
            case EngModeServiceInterfaceConstants.EngModeKindId.SERIAL_NUMBER:
                value = getSerialNumber();
                break;
            case EngModeServiceInterfaceConstants.EngModeKindId.HW_RELEASE_NUMBER:
                value = getHwReleaseNumber();
                break;
            case EngModeServiceInterfaceConstants.EngModeKindId.HW_PRODUCTION_DATE:
                value = getHwProductionDate();
                break;
            case EngModeServiceInterfaceConstants.EngModeKindId.ECU_VOLTAGE_BYTE:
                value = getEcuVoltage();
                break;
            case EngModeServiceInterfaceConstants.EngModeKindId.MIC_1_STATUS_BYTE:
                value = getMic1Status();
                break;
            case EngModeServiceInterfaceConstants.EngModeKindId.MIC_2_STATUS_BYTE:
                value = getMic2Status();
                break;
            case EngModeServiceInterfaceConstants.EngModeKindId.FL_SPEAKER_STATUS:
                value = getFrontLeftLoudSpeakerStatus();
                break;
            case EngModeServiceInterfaceConstants.EngModeKindId.FR_SPEAKER_STATUS:
                value = getFrontRightLoudSpeakerStatus();
                break;
            case EngModeServiceInterfaceConstants.EngModeKindId.RL_SPEAKER_STATUS:
                value = getRearLeftLoudSpeakerStatus();
                break;
            case EngModeServiceInterfaceConstants.EngModeKindId.RR_SPEAKER_STATUS:
                value = getRearRightLoudSpeakerStatus();
                break;
            case EngModeServiceInterfaceConstants.EngModeKindId.WIFI_CONNECTION_STATUS:
                value = getWifiAntennaConnectionStatus();
                break;
            case EngModeServiceInterfaceConstants.EngModeKindId.GPS_CONNECTION_STATUS:
                value = getGpsAntennaConnectionStatus();
                break;
            case EngModeServiceInterfaceConstants.EngModeKindId.GPS_SIGNAL_STRENGTH:
                value = getGpsSignalStrength();
                break;
            case EngModeServiceInterfaceConstants.EngModeKindId.DTC_INFO_SEND_DATA_SIZE:
                value = getDtcTotalDataSize();
                break;
            case EngModeServiceInterfaceConstants.EngModeKindId.DTC_INFO_DATA_NO:
                value = getDtcDataNo();
                break;
            case EngModeServiceInterfaceConstants.EngModeKindId.DTC_INFO_DTC_CODE:
                value = getDtcCode();
                break;
            case EngModeServiceInterfaceConstants.EngModeKindId.DTC_INFO_DTC_STATUS:
                value = getDtcStatus();
                break;
            case EngModeServiceInterfaceConstants.EngModeKindId.DTC_INFO_DID_1008:
                value = getDtcDid1008();
                break;
            case EngModeServiceInterfaceConstants.EngModeKindId.DTC_INFO_ECU_LIFE_TIME:
                value = getDtcEcuLifeTime();
                break;
            case EngModeServiceInterfaceConstants.EngModeKindId.DTC_INFO_DID_1009:
                value = getDtcDid1009();
                break;
            case EngModeServiceInterfaceConstants.EngModeKindId.DTC_INFO_ECU_TIME_STAMP_FROM_IGNITION_ON:
                value = getDtcEcuTimeStampFromIgnitionOn();
                break;
            case EngModeServiceInterfaceConstants.EngModeKindId.DTC_INFO_DID_200A:
                value = getDtcDid200A();
                break;
            case EngModeServiceInterfaceConstants.EngModeKindId.DTC_INFO_IGNITION_ON_COUNTER:
                value = getDtcIgnitionOnCounter();
                break;
            case EngModeServiceInterfaceConstants.EngModeKindId.DTC_INFO_DID_6082:
                value = getDtcDid6082();
                break;
            case EngModeServiceInterfaceConstants.EngModeKindId.DTC_INFO_DTC_FAILURE_TYPE:
                value = getDtcFailureType();
                break;
            case EngModeServiceInterfaceConstants.EngModeKindId.DTC_INFO_DID_1921:
                value = getDtcDid1921();
                break;
            case EngModeServiceInterfaceConstants.EngModeKindId.DTC_INFO_OPERATION_MODE_STATUS:
                value = getDtcOperationModeStatus();
                break;
            case EngModeServiceInterfaceConstants.EngModeKindId.DTC_INFO_DID_2001:
                value = getDtcDid2001();
                break;
            case EngModeServiceInterfaceConstants.EngModeKindId.DTC_INFO_ODOMETER:
                value = getDtcOdometer();
                break;
            case EngModeServiceInterfaceConstants.EngModeKindId.DTC_INFO_DID_1002:
                value = getDtcDid1002();
                break;
            case EngModeServiceInterfaceConstants.EngModeKindId.DTC_INFO_VEHICLE_SPEED:
                value = getDtcVehicleSpeed();
                break;
            case EngModeServiceInterfaceConstants.EngModeKindId.DTC_INFO_DID_1004:
                value = getDtcDid1004();
                break;
            case EngModeServiceInterfaceConstants.EngModeKindId.DTC_INFO_BATTERY_VOLTAGE:
                value = getDtcBatteryVoltage();
                break;
            case EngModeServiceInterfaceConstants.EngModeKindId.DTC_INFO_DID_1823:
                value = getDtcDid1823();
                break;
            case EngModeServiceInterfaceConstants.EngModeKindId.DTC_INFO_INTERNAL_TEMPERATURE:
                value = getDtcInternalTemperature();
                break;
            default:
                mLogerInstance.warn(EngModeLogIds
                        .ENG_MODE_RESPONSE_STRUCTURE_GETDATA_INVALID_ENGMODE_RECEIVED);
                break;
        }
        exitLog();
        return value;
    }

    /**
     * @brief Method to set Hw Part Number
     * @return String : Hw Part Number
     */
    public String getHwPartNumber() {
        String hwPartnumber = "HwPartnumber" + mHwPartNumber;
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_GET_HWPARTNUMBER,
                hwPartnumber);
        return mHwPartNumber;
    }

    /**
     * @brief Method to set Serial Number
     * @return String : Serial Number
     */
    public String getSerialNumber() {
        String serialNumber = "serialNumber" + mSerialNumber;
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_GET_SERIALNUMBER,
                serialNumber);
        return mSerialNumber;
    }

    /**
     * @brief Method to set Hw Production Date
     * @return String : Hw Production Date
     */
    public String getHwProductionDate() {
        String hwProductionDate = "HwProductionDate" + mHwProductionDate;
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_GET_HWPRODUCTIONDATE,
                hwProductionDate);
        return mHwProductionDate;
    }

    /**
     * @brief Method to set Hw Release Number
     * @return String : Hw Release Number
     */
    public String getHwReleaseNumber() {
        String hwReleaseNumber = "hwReleaseNumber" + mHwReleaseNumber;
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_GET_HWRELEASENUMBER,
                hwReleaseNumber);
        return mHwReleaseNumber;
    }

    /**
     * @brief Method to set ECU Voltage
     * @return String : ECU Voltage
     */
    public String getEcuVoltage() {
        String ecuVoltage = "EcuVoltage" + mEcuVoltage;
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_GET_ECUVOLTAGE,
                ecuVoltage);
        return mEcuVoltage;
    }

    /**
     * @brief Method to set Mic1 Status
     * @return String : Mic1 Status
     */
    public String getMic1Status() {
        String mic1Status = "Mic1Status" + mMic1Status;
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_GET_MIC1_STATUS,
                mic1Status);
        return mMic1Status;
    }

    /**
     * @brief Method to set Mic2 Status
     * @return String : Mic2 Status
     */
    public String getMic2Status() {
        String mic2Status = "Mic2Status" + mMic2Status;
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_GET_MIC2_STATUS,
                mic2Status);
        return mMic2Status;
    }

    /**
     * @brief Method to set Loud Speaker Front Left Status
     * @return String : Loud Speaker Front Left Status
     */
    public String getFrontLeftLoudSpeakerStatus() {
        String frontLeftLoudSpeakerStatus = "FrontLeftLoudSpeakerStatus" + mFrontLeftLoudSpeakerStatus;
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_GET_FL_LOUDSPEAKER_STATUS,
                frontLeftLoudSpeakerStatus);
        return mFrontLeftLoudSpeakerStatus;
    }

    /**
     * @brief Method to set Loud Speaker Front Right Status
     * @return String : Loud Speaker Front Right Status
     */
    public String getFrontRightLoudSpeakerStatus() {
        String frontRightLoudSpeakerStatus = "FrontRightLoudSpeakerStatus"
                + mFrontRightLoudSpeakerStatus;
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_GET_FR_LOUDSPEAKER_STATUS,
                frontRightLoudSpeakerStatus);
        return mFrontRightLoudSpeakerStatus;
    }

    /**
     * @brief Method to set Loud Speaker Rear Left Status
     * @return String : Rear Speaker Front Left Status
     */
    public String getRearLeftLoudSpeakerStatus() {
        String rearLeftLoudSpeakerStatus = "RearLeftLoudSpeakerStatus" + mRearLeftLoudSpeakerStatus;
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_GET_RL_LOUDSPEAKER_STATUS,
                rearLeftLoudSpeakerStatus);
        return mRearLeftLoudSpeakerStatus;
    }

    /**
     * @brief Method to set Loud Speaker Rear Right Status
     * @return String : Loud Speaker Rear Right Status
     */
    public String getRearRightLoudSpeakerStatus() {
        String rearRightLoudSpeakerStatus = "RearRightLoudSpeakerStatus"
                + mRearRightLoudSpeakerStatus;
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_GET_RR_LOUDSPEAKER_STATUS,
                rearRightLoudSpeakerStatus);
        return mRearRightLoudSpeakerStatus;
    }

    /**
     * @brief Method to set Wifi Antenna Status
     * @return String : Wifi Antenna Status
     */
    public String getWifiAntennaConnectionStatus() {
        String wifiAntennaConnectionStatus = "WifiAntennaConnectionStatus"
                + mWifiAntennaConnectionStatus;
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_GET_WIFI_ANTENNA_CONN_STATUS,
                wifiAntennaConnectionStatus);
        return mWifiAntennaConnectionStatus;
    }

    /**
     * @brief Method to set GPS Antenna Status
     * @return String : GPS Antenna Status
     */
    public String getGpsAntennaConnectionStatus() {
        String gpsAntennaConnectionStatus = "GpsAntennaConnectionStatus"
                + mGpsAntennaConnectionStatus;
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_GET_GPS_ANTENNA_CONN_STATUS,
                gpsAntennaConnectionStatus);
        return mGpsAntennaConnectionStatus;
    }

    /**
     * @brief Method to set GPS Signal Strength
     * @return String : GPS Signal Strength
     */
    public String getGpsSignalStrength() {
        String gpsSignalStrength = "GpsSignalStrength" + mGpsSignalStrength;
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_GET_GPS_SIGNAL_STRENGTH,
                gpsSignalStrength);
        return mGpsSignalStrength;
    }

    /**
     * @brief Method to set EQ Version
     * @return String : EQ Version
     */
    public String getEqVersion() {
        String eqVersion = "EqVersion" + mEqVersion;
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_GET_EQ_VERSION,
                eqVersion);
        return mEqVersion;
    }

    /**
     * @brief Method to set EQ Setting Total Data Size
     * @return String : EQ Setting Total Data Size
     */
    public String getEqSettingTotalDataSize() {
        String eqSettingTotalDataSize = "EqSettingTotalDataSize" + mEqSettingTotalDataSize;
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_GET_EQ_SETTING_TOTAL_DATA_SIZE,
                eqSettingTotalDataSize);
        return mEqSettingTotalDataSize;
    }

    /**
     * @brief Method to set EQ Setting Send Data Size
     * @return String : EQ Setting Send Data Size
     */
    public String getEqSettingSendDataSize() {
        String eqSettingSendDataSize = "EqSettingSendDataSize" + mEqSettingSendDataSize;
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_GET_EQ_SETTING_SEND_DATA_SIZE,
                eqSettingSendDataSize);
        return mEqSettingSendDataSize;
    }

    /**
     * @brief Method to set EQ Setting Data No
     * @return String : EQ Setting Data No
     */
    public String getEqSettingDataNo() {
        String eqSettingDataNo = "EqSettingDataNo" + mEqSettingDataNo;
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_GET_EQ_SETTING_DATA_NO,
                eqSettingDataNo);
        return mEqSettingDataNo;
    }

    /**
     * @brief Method to set EQ Setting Equalizer Data
     * @return String : EQ Setting Equalizer Data
     */
    public String getEqSettingEqualizerData() {
        String eqSettingEqualizerData = "EqSettingEqualizerData" + mEqSettingEqualizerData;
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_GET_EQ_SETTING_EQUALIZER_DATA,
                eqSettingEqualizerData);
        return mEqSettingEqualizerData;
    }

    /**
     * @brief Method to set DTC Total Data Size
     * @return String : DTC Total Data Size
     */
    public String getDtcTotalDataSize() {
        String dtcTotalDataSize = "DtcTotalDataSize" + mDtcTotalDataSize;
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_GET_DTC_TOTAL_DATA_SIZE,
                dtcTotalDataSize);
        return mDtcTotalDataSize;
    }

    /**
     * @brief Method to set DTC Send Data Size
     * @return String : DTC Send Data Size
     */
    public String getDtcSendDataSize() {
        String dtcSendDataSize = "DtcSendDataSize" + mDtcSendDataSize;
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_GET_DTC_SEND_DATA_SIZE,
                dtcSendDataSize);
        return mDtcSendDataSize;
    }

    /**
     * @brief Method to set DTC Data No
     * @return String : DTC Data No
     */
    public String getDtcDataNo() {
        String dtcDataNo = "DtcDataNo" + mDtcDataNo;
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_GET_DTC_DATA_NO,
                dtcDataNo);
        return mDtcDataNo;
    }

    /**
     * @brief Method to set DTC Code
     * @return String : DTC Code
     */
    public String getDtcCode() {
        String dtcCode = "DtcCode" + mDtcCode;
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_GET_DTC_CODE,
                dtcCode);
        return mDtcCode;
    }

    /**
     * @brief Method to set DTC DID 1008
     * @return String : DTC DID 1008
     */
    public String getDtcDid1008() {
        String dtcDid1008 = "DtcDid1008" + mDtcDid1008;
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_GET_DTCDID1008,
                dtcDid1008);
        return mDtcDid1008;
    }

    /**
     * @brief Method to set DTC Ecu Life Time
     * @return String : DTC Ecu Life Time
     */
    public String getDtcEcuLifeTime() {
        String dtcEcuLifeTime = "dtcEcuLifeTime" + mDtcEcuLifeTime;
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_GET_DTCECULIFETIME,
                dtcEcuLifeTime);
        return mDtcEcuLifeTime;
    }

    /**
     * @brief Method to set DTC DID 1009
     * @return String : DTC DID 1009
     */
    public String getDtcDid1009() {
        String dtcDid1009 = "DtcDid1009" + mDtcDid1009;
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_GET_DTCDID1009,
                dtcDid1009);
        return mDtcDid1009;
    }

    /**
     * @brief Method to set DTC Ecu Time Stamp from Ignition On
     * @return String : DTC Ecu Time Stamp from Ignition On
     */
    public String getDtcEcuTimeStampFromIgnitionOn() {
        String dtcEcuTimeStampFromIgnitionOn = "DtcEcuTimeStampFromIgnitionOn"
                + mDtcEcuTimeStampFromIgnitionOn;
        mLogerInstance.info(EngModeLogIds
                        .ENG_MODE_RESPONSE_STRUCTURE_GET_DTCECU_TIMESTAMP_FROMIGNITION_ON,
                "" + mDtcEcuTimeStampFromIgnitionOn);
        return mDtcEcuTimeStampFromIgnitionOn;
    }

    /**
     * @brief Method to set DTC DID 200A
     * @return String : DTC DID 200A
     */
    public String getDtcDid200A() {
        String dtcDid200A = "DtcDid200A" + mDtcDid200A;
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_GET_DTCDID200A,
                dtcDid200A);
        return mDtcDid200A;
    }

    /**
     * @brief Method to set DTC Ignition ON Counter
     * @return String : DTC Ignition ON Counter
     */
    public String getDtcIgnitionOnCounter() {
        String dtcIgnitionOnCounter = "DtcIgnitionOnCounter" + mDtcIgnitionOnCounter;
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_GET_DTCIGNITION_ONCOUNTER,
                dtcIgnitionOnCounter);
        return mDtcIgnitionOnCounter;
    }

    /**
     * @brief Method to set DTC DID 6082
     * @return String : DTC DID 6082
     */
    public String getDtcDid6082() {
        String dtcDid6082 = "DtcDid6082" + mDtcDid6082;
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_GET_DTCDID6082,
                dtcDid6082);
        return mDtcDid6082;
    }

    /**
     * @brief Method to set DTC Failure Type
     * @return String : DTC Failure Type
     */
    public String getDtcFailureType() {
        String dtcFailureType = "DtcFailureType" + mDtcFailureType;
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_GET_DTC_FAILURETYPE,
                dtcFailureType);
        return mDtcFailureType;
    }

    /**
     * @brief Method to set DTC DID 1921
     * @return String : DTC DID 1921
     */
    public String getDtcDid1921() {
        String dtcDid1921 = "DtcDid1921" + mDtcDid1921;
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_GET_DTCDID1921,
                dtcDid1921);
        return mDtcDid1921;
    }

    /**
     * @brief Method to set DTC Operation Mode Status
     * @return String : DTC Operation Mode Status
     */
    public String getDtcOperationModeStatus() {
        String dtcOperationModeStatus = "DtcOperationModeStatus" + mDtcOperationModeStatus;
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_GET_DTC_OPERATIONMODE_STATUS,
                dtcOperationModeStatus);
        return mDtcOperationModeStatus;
    }

    /**
     * @brief Method to set DTC DID 2001
     * @return String : DTC DID 2001
     */
    public String getDtcDid2001() {
        String dtcDid2001 = "DtcDid2001" + mDtcDid2001;
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_GET_DTCDID2001,
                dtcDid2001);
        return mDtcDid2001;
    }

    /**
     * @brief Method to set DTC Odometer
     * @return String : DTC Odometer
     */
    public String getDtcOdometer() {
        String dtcOdometer = "DtcOdometer" + mDtcOdometer;
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_GET_DTC_ODOMETER,
                dtcOdometer);
        return mDtcOdometer;
    }

    /**
     * @brief Method to set DTC DID 1002
     * @return String : DTC DID 1002
     */
    public String getDtcDid1002() {
        String dtcDid1002 = "DtcDid1002" + mDtcDid1002;
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_GET_DTCDID1002,
                dtcDid1002);
        return mDtcDid1002;
    }

    /**
     * @brief Method to set DTC Vehicle Speed
     * @return String : DTC Vehicle Speed
     */
    public String getDtcVehicleSpeed() {
        String dtcVehicleSpeed = "DtcVehicleSpeed" + mDtcVehicleSpeed;
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_GET_DTC_VEHICLESPEED,
                dtcVehicleSpeed);
        return mDtcVehicleSpeed;
    }

    /**
     * @brief Method to set DTC DID 1004
     * @return String : DTC DID 1004
     */
    public String getDtcDid1004() {
        String dtcDid1004 = "DtcDid1004" + mDtcDid1004;
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_GET_DTCDID1004,
                dtcDid1004);
        return mDtcDid1004;
    }

    /**
     * @brief Method to set DTC Battery Voltage
     * @return String : DTC Battery Voltage
     */
    public String getDtcBatteryVoltage() {
        String dtcBatteryVoltage = "DtcBatteryVoltage" + mDtcBatteryVoltage;
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_GET_DTC_BATTERYVOLTAGE,
                dtcBatteryVoltage);
        return mDtcBatteryVoltage;
    }

    /**
     * @brief Method to set DTC DID 1823
     * @return String : DTC DID 1823
     */
    public String getDtcDid1823() {
        String dtcDid1823 = "DtcDid1823" + mDtcDid1823;
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_GET_DTCDID1823,
                dtcDid1823);
        return mDtcDid1823;
    }

    /**
     * @brief Method to set DTC Internal Temperature
     * @return String : DTC Internal Temperature
     */
    public String getDtcInternalTemperature() {
        String dtcInternalTemperature = "DtcInternalTemperature" + mDtcInternalTemperature;
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_GET_DTC_INTERNALTEMPERATURE,
                dtcInternalTemperature);
        return mDtcInternalTemperature;
    }

    /**
     * @brief Method to set DTC Status
     * @return String : DTC Status
     */
    public String getDtcStatus() {
        mLogerInstance.info(EngModeLogIds.ENG_MODE_DTC_STATUS,
                mDtcStatus);
        return mDtcStatus;
    }



    /**
     * @brief Method to set HwPartNumber.
     * @param hwPartNumber : Hw Part Number
     */
    public void setHwPartNumber(String hwPartNumber) {
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_SET_HWPARTNUMBER,
                hwPartNumber);
        this.mHwPartNumber = hwPartNumber;
    }

    /**
     * @brief Method to set Serial number.
     * @param serialNumber : Serial number.
     */
    public void setSerialNumber(String serialNumber) {
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_SET_SERIALNUMBER,
                serialNumber);
        this.mSerialNumber = serialNumber;
    }

    /**
     * @brief Method to set  Hw Production State.
     * @param hwProductionDate : Hw Production State.
     */
    public void setHwProductionDate(String hwProductionDate) {
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_SET_HWPRODUCTIONDATE,
                hwProductionDate);
        this.mHwProductionDate = hwProductionDate;
    }

    /**
     * @brief Method to set  Hw Release Number.
     * @param hwReleaseNumber : Hw Release Number.
     */
    public void setHwReleaseNumber(String hwReleaseNumber) {
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_SET_HWRELEASENUMBER,
                hwReleaseNumber);
        this.mHwReleaseNumber = hwReleaseNumber;
    }

    /**
     * @brief Method to set  ECU Voltage.
     * @param ecuVoltage : ECU Voltage.
     */
    public void setEcuVoltage(String ecuVoltage) {
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_SET_ECUVOLTAGE,
                ecuVoltage);
        this.mEcuVoltage = ecuVoltage;
    }

    /**
     * @brief Method to set Mic1 Status.
     * @param mic1Status : Mic1 Status.
     */
    public void setMic1Status(String mic1Status) {
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_SET_MIC1_STATUS,
                mic1Status);
        this.mMic1Status = mic1Status;
    }

    /**
     * @brief Method to set Mic2 Status.
     * @param mic2Status : Mic2 Status.
     */
    public void setMic2Status(String mic2Status) {
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_SET_MIC2_STATUS,
                mic2Status);
        this.mMic2Status = mic2Status;
    }

    /**
     * @brief Method to set Front Left Loud Speaker Status.
     * @param frontLeftLoudSpeakerStatus : Front Left Loud Speaker Status.
     */
    public void setFrontLeftLoudSpeakerStatus(String frontLeftLoudSpeakerStatus) {
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_SET_FL_LOUDSPEAKER_STATUS,
                frontLeftLoudSpeakerStatus);
        this.mFrontLeftLoudSpeakerStatus = frontLeftLoudSpeakerStatus;
    }

    /**
     * @brief Method to set Front Right Loud Speaker Status.
     * @param frontRightLoudSpeakerStatus : Mic2 Status.
     */
    public void setFrontRightLoudSpeakerStatus(String frontRightLoudSpeakerStatus) {
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_SET_FR_LOUDSPEAKER_STATUS,
                frontRightLoudSpeakerStatus);
        this.mFrontRightLoudSpeakerStatus = frontRightLoudSpeakerStatus;
    }

    /**
     * @brief Method to set Rear Left Loud Speaker Status.
     * @param rearLeftLoudSpeakerStatus : Mic2 Status.
     */
    public void setRearLeftLoudSpeakerStatus(String rearLeftLoudSpeakerStatus) {
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_SET_RL_LOUDSPEAKER_STATUS,
                rearLeftLoudSpeakerStatus);
        this.mRearLeftLoudSpeakerStatus = rearLeftLoudSpeakerStatus;
    }

    /**
     * @brief Method to set Rear Right Loud Speaker Status.
     * @param rearRightLoudSpeakerStatus : Mic2 Status.
     */
    public void setRearRightLoudSpeakerStatus(String rearRightLoudSpeakerStatus) {
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_SET_RR_LOUDSPEAKER_STATUS,
                rearRightLoudSpeakerStatus);
        this.mRearRightLoudSpeakerStatus = rearRightLoudSpeakerStatus;
    }

    /**
     * @brief Method to set Wifi Antenna Connection Status.
     * @param wifiAntennaConnectionStatus : Wifi Antenna Connection Status.
     */
    public void setWifiAntennaConnectionStatus(String wifiAntennaConnectionStatus) {
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_SET_WIFI_ANTENNA_CONN_STATUS,
                wifiAntennaConnectionStatus);
        this.mWifiAntennaConnectionStatus = wifiAntennaConnectionStatus;
    }

    /**
     * @brief Method to set Gps Antenna Connection Status.
     * @param gpsAntennaConnectionStatus : Gps Antenna Connection Status.
     */
    public void setGpsAntennaConnectionStatus(String gpsAntennaConnectionStatus) {
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_SET_GPS_ANTENNA_CONN_STATUS,
                gpsAntennaConnectionStatus);
        this.mGpsAntennaConnectionStatus = gpsAntennaConnectionStatus;
    }

    /**
     * @brief Method to set Gps Signal Strength.
     * @param gpsSignalStrength : Gps Signal Strength.
     */
    public void setGpsSignalStrength(String gpsSignalStrength) {
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_SET_GPS_SIGNAL_STRENGTH,
                gpsSignalStrength);
        this.mGpsSignalStrength = gpsSignalStrength;
    }

    /**
     * @brief Method to set EQ Version.
     * @param eqVersion : EQ Version.
     */
    public void setEqVersion(String eqVersion) {
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_SET_EQ_VERSION,
                eqVersion);
        this.mEqVersion = eqVersion;
    }

    /**
     * @brief Method to set EQ Setting Total Data Size.
     * @param eqSettingTotalDataSize : EQ Setting Total Data Size.
     */
    public void setEqSettingTotalDataSize(String eqSettingTotalDataSize) {
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_SET_EQ_SETTING_TOTAL_DATA_SIZE,
                eqSettingTotalDataSize);
        this.mEqSettingTotalDataSize = eqSettingTotalDataSize;
    }

    /**
     * @brief Method to set EQ Setting Send Data Size.
     * @param eqSettingSendDataSize : EQ Setting Send Data Size.
     */
    public void setEqSettingSendDataSize(String eqSettingSendDataSize) {
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_SET_EQ_SETTING_SEND_DATA_SIZE,
                eqSettingSendDataSize);
        this.mEqSettingSendDataSize = eqSettingSendDataSize;
    }

    /**
     * @brief Method to set EQ Setting Data No.
     * @param eqSettingDataNo : EQ Setting Data No.
     */
    public void setEqSettingDataNo(String eqSettingDataNo) {
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_SET_EQ_SETTING_DATA_NO,
                eqSettingDataNo);
        this.mEqSettingDataNo = eqSettingDataNo;
    }

    /**
     * @brief Method to set EQ Setting Equalizer Data.
     * @param eqSettingEqualizerData : EQ Setting Equalizer Data.
     */
    public void setEqSettingEqualizerData(String eqSettingEqualizerData) {
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_SET_EQ_SETTING_EQUALIZER_DATA,
                eqSettingEqualizerData);
        this.mEqSettingEqualizerData = eqSettingEqualizerData;
    }

    /**
     * @brief Method to set Dtc Total Data Size.
     * @param dtcTotalDataSize : Dtc Total Data Size.
     */
    public void setDtcTotalDataSize(String dtcTotalDataSize) {
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_SET_DTC_TOTAL_DATA_SIZE,
                dtcTotalDataSize);
        this.mDtcTotalDataSize = dtcTotalDataSize;
    }

    /**
     * @brief Method to set Dtc Total Data Size.
     * @param dtcSendDataSize : Dtc Send Data Size.
     */
    public void setDtcSendDataSize(String dtcSendDataSize) {
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_SET_DTC_SEND_DATA_SIZE,
                dtcSendDataSize);
        this.mDtcSendDataSize = dtcSendDataSize;
    }

    /**
     * @brief Method to set Dtc Total Data Size.
     * @param dtcDataNo : Dtc Data No.
     */
    public void setDtcDataNo(String dtcDataNo) {
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_SET_DTC_DATA_NO,
                dtcDataNo);
        this.mDtcDataNo = dtcDataNo;
    }

    /**
     * @brief Method to set Dtc Code.
     * @param dtcCode : Dtc Code.
     */
    public void setDtcCode(String dtcCode) {
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_SET_DTC_CODE,
                dtcCode);
        this.mDtcCode = dtcCode;
    }

    /**
     * @brief Method to set Dtc Total Data Size.
     * @param dtcDid1008 : Dtc Did 1008.
     */
    public void setDtcDid1008(String dtcDid1008) {
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_SET_DTCDID1008,
                dtcDid1008);
        this.mDtcDid1008 = dtcDid1008;
    }

    /**
     * @brief Method to set Dtc Total Data Size.
     * @param dtcEcuLifeTime : Dtc Ecu Life Time.
     */
    public void setDtcEcuLifeTime(String dtcEcuLifeTime) {
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_SET_DTCECULIFETIME,
                dtcEcuLifeTime);
        this.mDtcEcuLifeTime = dtcEcuLifeTime;
    }

    /**
     * @brief Method to set Dtc Did 1009.
     * @param dtcDid1009 : Dtc Did 1009.
     */
    public void setDtcDid1009(String dtcDid1009) {
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_SET_DTCDID1009,
                dtcDid1009);
        this.mDtcDid1009 = dtcDid1009;
    }

    /**
     * @brief Method to set Dtc Ecu Time Stamp From Ignition On.
     * @param dtcEcuTimeStampFromIgnitionOn : Dtc Ecu Time Stamp From Ignition On.
     */
    public void setDtcEcuTimeStampFromIgnitionOn(String dtcEcuTimeStampFromIgnitionOn) {
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_SET_DTCECU_TIMESTAMP_FROMIGNITION_ON,
                dtcEcuTimeStampFromIgnitionOn);
        this.mDtcEcuTimeStampFromIgnitionOn = dtcEcuTimeStampFromIgnitionOn;
    }

    /**
     * @brief Method to set Dtc Did 200A.
     * @param dtcDid200A : Dtc Did 200A.
     */
    public void setDtcDid200A(String dtcDid200A) {
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_SET_DTCDID200A,
                dtcDid200A);
        this.mDtcDid200A = dtcDid200A;
    }

    /**
     * @brief Method to set Dtc Ignition On Counter.
     * @param dtcIgnitionOnCounter : Dtc Ignition On Counter.
     */
    public void setDtcIgnitionOnCounter(String dtcIgnitionOnCounter) {
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_SET_DTCIGNITION_ONCOUNTER,
                dtcIgnitionOnCounter);
        this.mDtcIgnitionOnCounter = dtcIgnitionOnCounter;
    }

    /**
     * @brief Method to set Dtc Did 6082.
     * @param dtcDid6082 : Dtc Did 6082.
     */
    public void setDtcDid6082(String dtcDid6082) {
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_SET_DTCDID6082,
                dtcDid6082);
        this.mDtcDid6082 = dtcDid6082;
    }

    /**
     * @brief Method to set Dtc FailureType.
     * @param dtcFailureType : Dtc Failure Type.
     */
    public void setDtcFailureType(String dtcFailureType) {
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_SET_DTC_FAILURETYPE,
                dtcFailureType);
        this.mDtcFailureType = dtcFailureType;
    }

    /**
     * @brief Method to set Dtc Did 1921.
     * @param dtcDid1921 : Dtc Did 1921.
     */
    public void setDtcDid1921(String dtcDid1921) {
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_SET_DTCDID1921,
                dtcDid1921);
        this.mDtcDid1921 = dtcDid1921;
    }

    /**
     * @brief Method to set Dtc Operation Mode Status.
     * @param dtcOperationModeStatus : Dtc Operation Mode Status.
     */
    public void setDtcOperationModeStatus(String dtcOperationModeStatus) {
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_SET_DTC_OPERATIONMODE_STATUS,
                dtcOperationModeStatus);
        this.mDtcOperationModeStatus = dtcOperationModeStatus;
    }

    /**
     * @brief Method to set Dtc Did 2001.
     * @param dtcDid2001 : Dtc Did 2001.
     */
    public void setDtcDid2001(String dtcDid2001) {
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_SET_DTCDID2001,
                dtcDid2001);
        this.mDtcDid2001 = dtcDid2001;
    }

    /**
     * @brief Method to set Dtc Odometer.
     * @param dtcOdometer : Dtc Odometer.
     */
    public void setDtcOdometer(String dtcOdometer) {
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_SET_DTC_ODOMETER,
                dtcOdometer);
        this.mDtcOdometer = dtcOdometer;
    }

    /**
     * @brief Method to set Dtc Did 1002.
     * @param dtcDid1002 : Dtc Did 1002.
     */
    public void setDtcDid1002(String dtcDid1002) {
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_SET_DTCDID1002,
                dtcDid1002);
        this.mDtcDid1002 = dtcDid1002;
    }

    /**
     * @brief Method to set Dtc Total Data Size.
     * @param dtcVehicleSpeed : Dtc Vehicle Speed.
     */
    public void setDtcVehicleSpeed(String dtcVehicleSpeed) {
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_SET_DTC_VEHICLESPEED,
                dtcVehicleSpeed);
        this.mDtcVehicleSpeed = dtcVehicleSpeed;
    }

    /**
     * @brief Method to set Dtc Did 1004.
     * @param dtcDid1004 : Dtc Did 1004.
     */
    public void setDtcDid1004(String dtcDid1004) {
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_SET_DTCDID1004,
                dtcDid1004);
        this.mDtcDid1004 = dtcDid1004;
    }

    /**
     * @brief Method to set Dtc Battery Voltage.
     * @param dtcBatteryVoltage : Dtc Battery Voltagee.
     */
    public void setDtcBatteryVoltage(String dtcBatteryVoltage) {
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_SET_DTC_BATTERYVOLTAGE,
                dtcBatteryVoltage);
        this.mDtcBatteryVoltage = dtcBatteryVoltage;
    }

    /**
     * @brief Method to set Dtc Did 1823.
     * @param dtcDid1823 : Dtc Did 1823.
     */
    public void setDtcDid1823(String dtcDid1823) {
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_SET_DTCDID1823,
                dtcDid1823);
        this.mDtcDid1823 = dtcDid1823;
    }

    /**
     * @brief Method to set Dtc Internal Temperature.
     * @param dtcInternalTemperature : Dtc Internal Temperature.
     */
    public void setDtcInternalTemperature(String dtcInternalTemperature) {
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_SET_DTC_INTERNALTEMPERATURE,
                dtcInternalTemperature);
        this.mDtcInternalTemperature = dtcInternalTemperature;
    }

    /**
     * @brief Method to set Dtc status.
     * @param dtcStatus : Dtc Internal Temperature.
     */
    public void setDtcStatus(String dtcStatus) {
        mLogerInstance.info(EngModeLogIds.ENG_MODE_RESPONSE_STRUCTURE_SET_DTC_STATUS, dtcStatus);
        this.mDtcStatus = dtcStatus;
    }



}
