/**
 * @file       EtService.java
 * @brief      EngModeServiceConstants class contains all the constants related to EngModeService.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Jayadev Sirurmath
 */

package com.mitsubishielectric.ahu.app.engmode.data.constant;

import androidx.annotation.IntDef;
import androidx.annotation.StringDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * @brief EngModeServiceConstants class contrains all the constants related to EngModeService.
 */
public final class EngModeServiceConstants {

    /**
     * @brief Constant for EngModeService Binder.
     */
    public static final String TAG = "EngModeService";

    /**
     * @brief Constant to denote engmode service package name.
     */
    public static final String ENG_MODE_SERVICE_PACKAGE_NAME = "com.mitsubishielectric.ahu.app.engmode";

    public static final String INVALID_ENGMODE = "Inavlid Engineering mode received-";

    public static final String INVALID_DATA_LENGTH = "Invalid data length-";

    public static final String NULL_BYTE_ARRAY = "Null byte array";

    public static final String REMOTE_EXCEPTION = "RemoteException";

    /**
     * @brief Constant to denote binder type.
     */
    public static final String VEHICLE_BINDER_TYPE = "binderType";

    /**
     * @brief Constant for default int value.
     */
    public static final int DEFAULT_INT_VALUE = 0;

    /**
     * @brief Constant for position of Eng Mode Id byte 1
     */
    public static final int ENG_MODE_BYTE_1_POSITION = 0;

    /**
     * @brief Constant for position of Eng Mode Id byte 2
     */
    public static final int ENG_MODE_BYTE_2_POSITION = 1;

    /**
     * @brief Constant for Eng Mode Id length
     */
    public static final int ENG_MODE_ID_LENGTH = 2;

    /**
     * @brief Constant for ECU Voltage Data Byte Length
     */
    public static final int ECU_VOLTAGE_DATA_BYTE_LENGTH = 1;

    /**
     * @brief Constant for ECU Voltage Data Byte Length
     */
    public static final int ECU_VOLTAGE_DATA_BYTE_POSITION = 2;

    /**
     * @brief Constant for Mic Status Data Byte Length
     */
    public static final int MIC_STATUS_DATA_BYTE_LENGTH = 2;

    /**
     * @brief Constant for Mic Status Data Byte Length
     */
    public static final int MIC_1_STATUS_DATA_BYTE_POSITION = 2;

    /**
     * @brief Constant for Mic Status Data Byte Length
     */
    public static final int MIC_2_STATUS_DATA_BYTE_POSITION = 3;

    /**
     * @brief Constant for Speaker Status Data Byte Length
     */
    public static final int SPEAKER_STATUS_DATA_BYTE_LENGTH = 4;

    /**
     * @brief Constant for Speaker Status Data Byte Length
     */
    public static final int FRONT_LEFT_SPEAKER_DATA_BYTE_POSITION = 2;

    /**
     * @brief Constant for Speaker Status Data Byte Length
     */
    public static final int FRONT_RIGHT_SPEAKER_DATA_BYTE_POSITION = 3;

    /**
     * @brief Constant for Speaker Status Data Byte Length
     */
    public static final int REAR_LEFT_SPEAKER_DATA_BYTE_POSITION = 4;

    /**
     * @brief Constant for Speaker Status Data Byte Length
     */
    public static final int REAR_RIGHT_SPEAKER_DATA_BYTE_POSITION = 5;

    /**
     * @brief Constant for Wifi Antenna Connection Data Byte Length
     */
    public static final int WIFI_ANTENNA_DATA_BYTE_LENGTH = 1;

    /**
     * @brief Constant for Wifi Antenna Connection Data Byte Length
     */
    public static final int WIFI_ANTENNA_DATA_BYTE_POSITION = 2;

    /**
     * @brief Constant for GPS Antenna Connection Data Byte Length
     */
    public static final int GPS_ANTENNA_DATA_BYTE_LENGTH = 1;

    /**
     * @brief Constant for GPS Antenna Connection Data Byte Length
     */
    public static final int GPS_ANTENNA_DATA_BYTE_POSITION = 2;

    /**
     * @brief Constant for GPS DTC Data Byte Length
     */
    public static final int DTC_INFO_BYTE_INI_LENGTH = 51;

    /**
     * @brief Constant for GPS DTC Data Byte data Length
     */
    public static final int DTC_INFO_BYTE_DATA_LENGTH = 48;

    /**
     * @brief Constant for length of data array to be removed to exclude engmode and param length
     */
    public static final int DATA_LENGTH_TO_EXCLUDE = 3;

    /**
     * @brief Constant for sw version start byte
     */
    public static final int SW_VERSION_START_BYTE = 1;

    /**
     * @brief Constant for sw version end byte
     */
    public static final int SW_VERSION_END_BYTE = 5;


    /**
     * @brief Constant for DTC total data size start index
     */
    public static final int DTC_TOTAL_DATA_SIZE_START_INDEX = 1;

    /**
     * @brief Constant for DTC total data size end index
     */
    public static final int DTC_TOTAL_DATA_SIZE_END_INDEX = 2;

    /**
     * @brief Constant for DTC next Data Start Index
     */
    public static final int DTC_NEXT_DATA_START_INDEX = 3;

    /**
     * @brief Constant for DTC next Data end Index
     */
    public static final int DTC_NEXT_DATA_END_INDEX = 4;

    /**
     * @brief Constant for DTC data Num start index
     */
    public static final int DTC_DATA_NO_START_INDEX = 4;

    /**
     * @brief Constant for DTC data Num end index
     */
    public static final int DTC_DATA_NO_END_INDEX = 8;

    /**
     * @brief Constant for DTC code start index
     */
    public static final int DTC_CODE_START_INDEX = 8;

    /**
     * @brief Constant for DTC code end index
     */
    public static final int DTC_CODE_END_INDEX = 14;

    /**
     * @brief Constant for DTC status position
     */
    public static final int DTC_STATUS_START_INDEX = 14;

    /**
     * @brief Constant for DTC status position
     */
    public static final int DTC_STATUS_END_INDEX = 16;

    /**
     * @brief Constant for DTC DID 1008 start index
     */
    public static final int DTC_DID_1008_START_INDEX = 16;

    /**
     * @brief Constant for DTC DID 1008 end index
     */
    public static final int DTC_DID_1008_END_INDEX = 20;

    /**
     * @brief Constant for DTC ECU life time start index
     */
    public static final int DTC_ECU_LIFE_TIME_START_INDEX = 20;

    /**
     * @brief Constant for DTC ECU life time end index
     */
    public static final int DTC_ECU_LIFE_TIME_END_INDEX = 24;

    /**
     * @brief Constant for DTC DID 1009 start index
     */
    public static final int DTC_DID_1009_START_INDEX = 24;

    /**
     * @brief Constant for DTC DID 1009 end index
     */
    public static final int DTC_DID_1009_END_INDEX = 28;

    /**
     * @brief Constant for DTC ECU time stamp start index
     */
    public static final int DTC_ECU_TIME_STAMP_START_INDEX = 28;

    /**
     * @brief Constant for DTC ECU time stamp end index
     */
    public static final int DTC_ECU_TIME_STAMP_END_INDEX = 32;

    /**
     * @brief Constant for DTC DID 200A start index
     */
    public static final int DTC_DID_200A_START_INDEX = 32;

    /**
     * @brief Constant for DTC DID 200A end index
     */
    public static final int DTC_DID_200A_END_INDEX = 36;

    /**
     * @brief Constant for DTC Ignition ON counter start index
     */
    public static final int DTC_IGNITION_ON_COUNTER_START_INDEX = 36;

    /**
     * @brief Constant for DTC Ignition ON counter end index
     */
    public static final int DTC_IGNITION_ON_COUNTER_END_INDEX = 40;

    /**
     * @brief Constant for DTC DID 6082 start index
     */
    public static final int DTC_DID_6082_START_INDEX = 40;

    /**
     * @brief Constant for DTC DID 6082 end index
     */
    public static final int DTC_DID_6082_END_INDEX = 44;

    /**
     * @brief Constant for DTC failure type position
     */
    public static final int DTC_FAILURE_START_INDEX = 44;

    /**
     * @brief Constant for DTC failure type position
     */
    public static final int DTC_FAILURE_END_INDEX = 46;

    /**
     * @brief Constant for DTC DID 1921 start index
     */
    public static final int DTC_DID_1921_START_INDEX = 46;

    /**
     * @brief Constant for DTC DID 1921 end index
     */
    public static final int DTC_DID_1921_END_INDEX = 54;

    /**
     * @brief Constant for DTC Operation Mode Status start index
     */
    public static final int DTC_OPERATION_MODE_STATUS_START_INDEX = 54;

    /**
     * @brief Constant for DTC Operation Mode Status end index
     */
    public static final int DTC_OPERATION_MODE_STATUS_END_INDEX = 72;

    /**
     * @brief Constant for DTC DID 2001 start index
     */
    public static final int DTC_DID_2001_START_INDEX = 72;

    /**
     * @brief Constant for DTC DID 2001 end index
     */
    public static final int DTC_DID_2001_END_INDEX = 76;

    /**
     * @brief Constant for DTC Odometer start index
     */
    public static final int DTC_ODOMETER_START_INDEX = 76;

    /**
     * @brief Constant for DTC Odometer end index
     */
    public static final int DTC_ODOMETER_END_INDEX = 82;

    /**
     * @brief Constant for DTC DID 1002 start index
     */
    public static final int DTC_DID_1002_START_INDEX = 82;

    /**
     * @brief Constant for DTC DID 1002 end index
     */
    public static final int DTC_DID_1002_END_INDEX = 86;

    /**
     * @brief Constant for DTC Vehicle Speed start index
     */
    public static final int DTC_VEHICLE_SPEED_START_INDEX = 86;

    /**
     * @brief Constant for DTC Vehicle Speed end index
     */
    public static final int DTC_VEHICLE_SPEED_END_INDEX = 88;

    /**
     * @brief Constant for DTC DID 1004 start index
     */
    public static final int DTC_DID_1004_START_INDEX = 88;

    /**
     * @brief Constant for DTC DID 1004 end index
     */
    public static final int DTC_DID_1004_END_INDEX = 92;

    /**
     * @brief Constant for DTC Battery voltage start index
     */
    public static final int DTC_BATTERY_VOLTAGE_START_INDEX = 92;

    /**
     * @brief Constant for DTC Battery voltage end index
     */
    public static final int DTC_BATTERY_VOLTAGE_END_INDEX = 94;

    /**
     * @brief Constant for DTC DID 1823 start index
     */
    public static final int DTC_DID_1823_START_INDEX = 94;

    /**
     * @brief Constant for DTC DID 1823 end index
     */
    public static final int DTC_DID_1823_END_INDEX = 98;

    /**
     * @brief Constant for DTC Internal Temperature start index
     */
    public static final int DTC_INTERNAL_TEMP_START_INDEX = 98;

    /**
     * @brief Constant for TIMEOUT.
     */
    public static final int TIMEOUT = 5000;

    /**
     * Constant for Operation Mode Status position.
     */
    public static final int OPERATION_MODE_STATUS_POSITION = 0;

    /**
     * @brief Constant for INVALID_RECEIPT_NUMBER.
     */
    public static final int INVALID_RECEIPT_NUMBER = -1;

    /**
     * @brief Constant for DISPLAY_STATUS_DISPOSE.
     */
    public static final int DISPLAY_STATUS_DISPOSE = 2;

    /**
     * @brief Constant for OK_BUTTON_REQUEST_CODE.
     */
    public static final int OK_BUTTON_REQUEST_CODE = 1002;

    /**
     * @brief Constant for Delay for Popup.
     */
    public static final long POPUP_DELAY = 5000;

    /**
     * @brief Constant for LOGDOG_SERVICE_CLASS_NAME.
     */
    public static final String LOGDOG_SERVICE_CLASS_NAME =
            "com.mitsubishielectric.ahu.efw.lib.logdogservice.LogdogService";

    /**
     * @brief Constant for LOGDOG_SERVICE_ACTION.
     */
    public static final String LOGDOG_SERVICE_ACTION = "com.mitsubishielectric.ahu.efw.lib.logdogservice.BIND";

    /**
     * @brief Constant for Toggle checked status.
     */
    public static final String CHECKED = "1";

    /**
     * @brief Constant for ignition status position.
     */
    public static final int IGNITION_STATUS_POSITION = 1;

    /**
     * Constant for keeping the InfotainmentStateService package name.
     */
    public static final String ISM_PACKAGE_NAME
            = "com.mitsubishielectric.ahu.appservice.infotainmentstatemanager";

    /**
     * Constant for keeping the InfotainmentStateService service name.
     */
    public static final String ISM_SERVICE_NAME
            = "com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.InfotainmentStateService";


    /**
     * @brief Default constructor.
     */
    private EngModeServiceConstants() {

    }

    /**
     * @brief Id for EngineeringMode.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface EngineeringMode {
        byte HW_PART_NUMBER_BYTE_1 = 0x00;
        byte HW_PART_NUMBER_BYTE_2 = 0x01;
        byte SERIAL_NUMBER_BYTE_1 = 0x00;
        byte SERIAL_NUMBER_BYTE_2 = 0x02;
        byte HW_PRODUCTION_DATE_BYTE_1 = 0x00;
        byte HW_PRODUCTION_DATE_BYTE_2 = 0x03;
        byte HW_RELEASE_NUMBER_BYTE_1 = 0x00;
        byte HW_RELEASE_NUMBER_BYTE_2 = 0x04;
        byte ECU_VOLTAGE_BYTE_1 = 0x00;
        byte ECU_VOLTAGE_BYTE_2 = 0x05;
        byte MIC_STATUS_BYTE_1 = 0x10;
        byte MIC_STATUS_BYTE_2 = 0x01;
        byte SPEAKER_STATUS_BYTE_1 = 0x10;
        byte SPEAKER_STATUS_BYTE_2 = 0x02;
        byte WIFI_CONNECTION_STATUS_BYTE_1 = 0x10;
        byte WIFI_CONNECTION_STATUS_BYTE_2 = 0x03;
        byte GPS_CONNECTION_STATUS_BYTE_1 = 0x10;
        byte GPS_CONNECTION_STATUS_BYTE_2 = 0x04;
        byte GPS_SIGNAL_STRENGTH_BYTE_1 = 0x10;
        byte GPS_SIGNAL_STRENGTH_BYTE_2 = 0x05;
        byte EQ_VERSION_BYTE_1 = 0x20;
        byte EQ_VERSION_BYTE_2 = 0x01;
        byte USER_EQ_SETTING_BYTE_1 = 0x20;
        byte USER_EQ_SETTING_BYTE_2 = 0x02;
        byte DTC_INFO_BYTE_1 = 0x30;
        byte DTC_INFO_BYTE_2 = 0x01;
        byte HU_RESET_BYTE_1 = 0x40;
        byte HU_RESET_BYTE_2 = 0x01;
    }

    /**
     * @brief Constant for Engineering mode based on first byte value
     */
    @IntDef({
        EngModeGroup.GROUP1,
        EngModeGroup.GROUP2,
        EngModeGroup.GROUP3,
        EngModeGroup.GROUP4,
        EngModeGroup.GROUP5,
    })
    @Retention(RetentionPolicy.SOURCE)
    public  @interface EngModeGroup {
        byte GROUP1 = 0x00;
        byte GROUP2 = 0x10;
        byte GROUP3 = 0x20;
        byte GROUP4 = 0x30;
        byte GROUP5 = 0x40;
    }

    /**
     * @brief Constant for Engineering mode request Id
     */
    @IntDef({
        EngModeReqId.HW_PART_NUMBER_REQ,
        EngModeReqId.SERIAL_NUMBER_REQ,
        EngModeReqId.HW_PRODUCTION_DATE_REQ,
        EngModeReqId.HW_RELEASE_NUMBER_REQ,
        EngModeReqId.ECU_VOLTAGE_BYTE_REQ,
        EngModeReqId.MIC_STATUS_BYTE_REQ,
        EngModeReqId.SPEAKER_STATUS_REQ,
        EngModeReqId.WIFI_CONNECTION_STATUS_REQ,
        EngModeReqId.GPS_CONNECTION_STATUS_REQ,
        EngModeReqId.GPS_SIGNAL_STRENGTH_REQ,
        EngModeReqId.EQ_VERSION_REQ,
        EngModeReqId.USER_EQ_SETTING_REQ,
        EngModeReqId.DTC_INFO_REQ,
        EngModeReqId.DTC_INFO_REQ_DATA,
        EngModeReqId.HU_RESET_START_REQ
    })
    @Retention(RetentionPolicy.SOURCE)
    public  @interface EngModeReqId {
        int HW_PART_NUMBER_REQ = 0;
        int SERIAL_NUMBER_REQ = 1;
        int HW_PRODUCTION_DATE_REQ = 2;
        int HW_RELEASE_NUMBER_REQ = 3;
        int ECU_VOLTAGE_BYTE_REQ = 4;
        int MIC_STATUS_BYTE_REQ = 5;
        int SPEAKER_STATUS_REQ = 6;
        int WIFI_CONNECTION_STATUS_REQ = 7;
        int GPS_CONNECTION_STATUS_REQ = 8;
        int GPS_SIGNAL_STRENGTH_REQ = 9;
        int EQ_VERSION_REQ = 10;
        int USER_EQ_SETTING_REQ = 11;
        int DTC_INFO_REQ = 12;
        int DTC_INFO_REQ_DATA = 13;
        int HU_RESET_START_REQ = 15;
    }

    /**
     * @brief Constant for VehicleConfigProxy
     */
    public @interface VehicleConfigProxy {

        String LOGDOG_SERIAL_ADB_OUTPUT = "LOGDOG_SERIAL_ADB_OUTPUT";
        String LOGDOG_LOGCAT_RAM_SAVE = "LOGDOG_LOGCAT_RAM_SAVE";
        String LOGDOG_KMSG_RAM_SAVE = "LOGDOG_KMSG_RAM_SAVE";
        String LOGDOG_CYCLIC_RAM_SAVE = "LOGDOG_CYCLIC_RAM_SAVE";
        String PROXI_SOFTWARE_VER = "UPDATE_PKG_VERSION";
        String PROXI_ALL_DATA = "PROXI_ALL_DATA";
        String VEHICLE_LINE_CONFIGURATION = "PROXI_VEHICLE_LINE_CONFIGURATION";
        String PROXI_SDARS_PRESENCE = "PROXI_SDARS_PRESENCE";
        String PROXI_DAB_PRESENCE = "PROXI_DAB_PRESENCE";
        String CODEP_ECU_PN = "CODEP_ECU_PN";
        String CODEP_SW_PN = "CODEP_SW_PN";
        String EBOM_ECU_PN = "EBOM_ECU_PN";
        String EBOM_SW_PN = "EBOM_SW_PN";
        String PROXI_NAV_PRESENCE = "PROXI_NAV_PRESENCE";
        String PROXI_ME_SDARS_PRESENCE = "ME_SDARS_PRESENCE";
    }

    /**
     * Constant for ECU Voltage param
     */
    @IntDef({
            EcuVoltageParam.TRANSMISSION_START_REQ,
            EcuVoltageParam.TRANSMISSION_SOP_REQ,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface EcuVoltageParam {
        byte TRANSMISSION_START_REQ = 0x00;
        byte TRANSMISSION_SOP_REQ = 0x01;
    }

    /**
     * Constant for User EQ Setting param
     */
    @IntDef({
            UserEqSettingParam.INITIAL_REQ,
            UserEqSettingParam.NEXT_DATA_REQ,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface UserEqSettingParam {
        byte INITIAL_REQ = 0x00;
        byte NEXT_DATA_REQ = 0x01;
    }

    /**
     * Constant for DTC Information param
     */
    @IntDef({
            DtcInfoParam.INITIAL_REQ,
            DtcInfoParam.NEXT_DATA_REQ,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface DtcInfoParam {
        byte INITIAL_REQ = 0x00;
        byte NEXT_DATA_REQ = 0x01;
    }

    /**
     * Constants for Status
     */
    @StringDef({
            EngModeServiceConstants.SpeakerStatus.CONNECTED,
            EngModeServiceConstants.SpeakerStatus.SHORT_TO_GROUND,
            EngModeServiceConstants.SpeakerStatus.SHORT_TO_BATT,
            EngModeServiceConstants.SpeakerStatus.SHORT_BETWEEN,
            EngModeServiceConstants.SpeakerStatus.OPEN_CIRCUIT,
            EngModeServiceConstants.SpeakerStatus.UNUSED
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface SpeakerStatus {
        String CONNECTED = "Connected";
        String SHORT_TO_GROUND = "Short to Ground";
        String SHORT_TO_BATT = "Short to Batt";
        String SHORT_BETWEEN = "Short Between";
        String OPEN_CIRCUIT = "Open Circuit";
        String UNUSED = "Un Used";
        String INVALID = "--";
    }


    /**
     * Constants for Operation mode status
     */
    @IntDef({
            OperationModeStatus.IGNITION_OFF,

    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface OperationModeStatus {
        int IGNITION_OFF = 2;

    }

    @Retention(RetentionPolicy.SOURCE)
    public @interface PopUpId {
        int EXPORT_CONFIG = 0;
        int EXPORT_RESULT = 1;
    }


    /**
     * Constants for Power mode status
     */
    @IntDef({
            PowerMode.IGN_LK,

    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface PowerMode {
        int IGN_LK = 0;
    }
}
