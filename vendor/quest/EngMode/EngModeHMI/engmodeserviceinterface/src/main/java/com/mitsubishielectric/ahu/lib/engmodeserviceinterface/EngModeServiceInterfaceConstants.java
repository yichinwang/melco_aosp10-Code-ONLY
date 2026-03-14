/**
 * @file       EtService.java
 * @brief      EngModeServiceInterfaceConstants class contains all the constants related to EngModeService.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Jayadev Sirurmath
 */

package com.mitsubishielectric.ahu.lib.engmodeserviceinterface;

import androidx.annotation.IntDef;
import androidx.annotation.StringDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * @brief EngModeServiceInterfaceConstants class contains all the constants related to EngModeService.
 */
public final class EngModeServiceInterfaceConstants {

    /**
     * Constant for invalid value
     */
    public static final String INVALID_VALUE = "--";


    /**
     * Constants for Status
     */
    @StringDef({
        ParameterStatus.CONNECTED,
        ParameterStatus.SHORT_TO_GROUND,
        ParameterStatus.SHORT_TO_BATT,
        ParameterStatus.SHORT_BETWEEN,
        ParameterStatus.OPEN_CIRCUIT,
        ParameterStatus.UNUSED
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface ParameterStatus {
        String CONNECTED = "0";
        String SHORT_TO_GROUND = "1";
        String SHORT_TO_BATT = "2";
        String SHORT_BETWEEN = "3";
        String OPEN_CIRCUIT = "4";
        String UNUSED = "5";
    }

    /**
     * Constants for Vehicle Line Configuration value.
     */
    @IntDef({VehicleLineConfiguration.TORO,
            VehicleLineConfiguration.STRADA})
    @Retention(RetentionPolicy.SOURCE)
    public @interface VehicleLineConfiguration {
        int TORO = 53;
        int STRADA = 102;
    }

    /**
     * Default constructor.
     */
    private EngModeServiceInterfaceConstants() {
        /**
         * Default constructor.
         */
    }


    /**
     * Constant for Engineering mode request Id
     */
    @IntDef({
        EngModeKindId.HW_PART_NUMBER,
        EngModeKindId.SERIAL_NUMBER,
        EngModeKindId.HW_PRODUCTION_DATE,
        EngModeKindId.HW_RELEASE_NUMBER,
        EngModeKindId.ECU_VOLTAGE_BYTE,
        EngModeKindId.MIC_1_STATUS_BYTE,
        EngModeKindId.MIC_2_STATUS_BYTE,
        EngModeKindId.FL_SPEAKER_STATUS,
        EngModeKindId.FR_SPEAKER_STATUS,
        EngModeKindId.RL_SPEAKER_STATUS,
        EngModeKindId.RR_SPEAKER_STATUS,
        EngModeKindId.WIFI_CONNECTION_STATUS,
        EngModeKindId.GPS_CONNECTION_STATUS,
        EngModeKindId.GPS_SIGNAL_STRENGTH,
        EngModeKindId.EQ_VERSION,
        EngModeKindId.USER_EQ_SETTING_TOTAL_DATA_SIZE,
        EngModeKindId.USER_EQ_SETTING_SEND_DATA_SIZE,
        EngModeKindId.USER_EQ_SETTING_DATA_NO,
        EngModeKindId.USER_EQ_SETTING_EQUALIZER_DATA,
        EngModeKindId.DTC_INFO_TOTAL_DATA_SIZE,
        EngModeKindId.DTC_INFO_SEND_DATA_SIZE,
        EngModeKindId.DTC_INFO_DATA_NO,
        EngModeKindId.DTC_INFO_DTC_CODE,
        EngModeKindId.DTC_INFO_DTC_STATUS,
        EngModeKindId.DTC_INFO_DID_1008,
        EngModeKindId.DTC_INFO_ECU_LIFE_TIME,
        EngModeKindId.DTC_INFO_DID_1009,
        EngModeKindId.DTC_INFO_ECU_TIME_STAMP_FROM_IGNITION_ON,
        EngModeKindId.DTC_INFO_DID_200A,
        EngModeKindId.DTC_INFO_IGNITION_ON_COUNTER,
        EngModeKindId.DTC_INFO_DID_6082,
        EngModeKindId.DTC_INFO_DTC_FAILURE_TYPE,
        EngModeKindId.DTC_INFO_DID_1921,
        EngModeKindId.DTC_INFO_OPERATION_MODE_STATUS,
        EngModeKindId.DTC_INFO_DID_2001,
        EngModeKindId.DTC_INFO_ODOMETER,
        EngModeKindId.DTC_INFO_DID_1002,
        EngModeKindId.DTC_INFO_VEHICLE_SPEED,
        EngModeKindId.DTC_INFO_DID_1004,
        EngModeKindId.DTC_INFO_BATTERY_VOLTAGE,
        EngModeKindId.DTC_INFO_DID_1823,
        EngModeKindId.DTC_INFO_INTERNAL_TEMPERATURE,
        EngModeKindId.SERIAL_LOG,
        EngModeKindId.CYCLIC_LOG,
        EngModeKindId.LOG_CAT,
        EngModeKindId.KMSG,

    })
    @Retention(RetentionPolicy.SOURCE)
    public  @interface EngModeKindId {
        int HW_PART_NUMBER = 76;
        int SERIAL_NUMBER = 78;
        int HW_PRODUCTION_DATE = 79;
        int HW_RELEASE_NUMBER = 80;
        int ECU_VOLTAGE_BYTE = 22;
        int MIC_1_STATUS_BYTE = 50;
        int MIC_2_STATUS_BYTE = 51;
        int FL_SPEAKER_STATUS = 52;
        int FR_SPEAKER_STATUS = 53;
        int RL_SPEAKER_STATUS = 54;
        int RR_SPEAKER_STATUS = 55;
        int WIFI_CONNECTION_STATUS = 40;
        int GPS_CONNECTION_STATUS = 110;
        int GPS_SIGNAL_STRENGTH = 111;
        int EQ_VERSION = 77;

        int USER_EQ_SETTING_TOTAL_DATA_SIZE = 166;
        int USER_EQ_SETTING_SEND_DATA_SIZE = 167;
        int USER_EQ_SETTING_DATA_NO = 168;
        int USER_EQ_SETTING_EQUALIZER_DATA = 169;
        int DTC_INFO_TOTAL_DATA_SIZE = 170;
        int DTC_INFO_SEND_DATA_SIZE = 171;
        int DTC_INFO_DATA_NO = 172;
        int DTC_INFO_DTC_CODE = 173;
        int DTC_INFO_DTC_STATUS = 174;
        int DTC_INFO_DID_1008 = 175;
        int DTC_INFO_ECU_LIFE_TIME = 176;
        int DTC_INFO_DID_1009 = 177;
        int DTC_INFO_ECU_TIME_STAMP_FROM_IGNITION_ON = 178;
        int DTC_INFO_DID_200A = 179;
        int DTC_INFO_IGNITION_ON_COUNTER = 180;
        int DTC_INFO_DID_6082 = 181;
        int DTC_INFO_DTC_FAILURE_TYPE = 182;
        int DTC_INFO_DID_1921 = 183;
        int DTC_INFO_OPERATION_MODE_STATUS = 184;
        int DTC_INFO_DID_2001 = 185;
        int DTC_INFO_ODOMETER = 186;
        int DTC_INFO_DID_1002 = 187;
        int DTC_INFO_VEHICLE_SPEED = 188;
        int DTC_INFO_DID_1004 = 189;
        int DTC_INFO_BATTERY_VOLTAGE = 190;
        int DTC_INFO_DID_1823 = 191;
        int DTC_INFO_INTERNAL_TEMPERATURE = 192;

        int SERIAL_LOG = 154;
        int CYCLIC_LOG = 155;
        int LOG_CAT = 156;
        int KMSG = 157;
        int VEHICLE_SPEED_LOCKOUT = 67;

        int DTC_DATA_REQUEST = 158;
        int DTC_DATA_RECEIVE = 159;
        int DTC_DATA_END = 160;
        int DTC_ERROR_DATA = 161;
        int DTC_DATA_COUNT = 162;
        int DTC_TIME_OUT = 163;
        int VEHICLE_DATA_DOWNLOAD_PROXY = 135;
        int DTC_NOTIFY_ERROR_DATA = 165;
        int IGNITION_STATUS_OFF = 166;
        int PROXI_VEHICLE_LINE_CONFIGURATION = 939;
        int DTC_DATA_REQUEST_NEXT_DATA = 170;
        int EXTERNAL_LOGGING = 150;
        int HU_RESET_START_REQUEST = 200;
        int UART_CONNECTION = 210;
    }

    /**
     * Constant for Engineering mode request Id
     */
    @StringDef({
            Unit.INVALID
    })
    @Retention(RetentionPolicy.SOURCE)
    public  @interface Unit {
        String INVALID = "-1";
    }

    /**
     * Constant for Engineering mode request Id
     */
    @IntDef({
            ToggleStatus.INVALID,
            ToggleStatus.DISABLE,
            ToggleStatus.ENABLE,
    })
    @Retention(RetentionPolicy.SOURCE)
    public  @interface ToggleStatus {
        int INVALID = -1;
        int DISABLE = 0;
        int ENABLE = 1;
    }

}

