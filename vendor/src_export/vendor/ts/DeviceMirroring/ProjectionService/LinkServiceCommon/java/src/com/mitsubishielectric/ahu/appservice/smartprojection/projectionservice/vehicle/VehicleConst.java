/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    VehicleDataConst.java
/// @brief    Vehicle Const Data.
/// @details  Vehicle Const Data.
/// @version 1.0
/// @author  xiaoyu-wang
/// @date    2018-07-07
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-07-07            xiaoyu-wang         Create.
/////////////////////////////////////////////////////////////////


package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle;

public class VehicleConst {

    public static final int VEHICLE_CMD = 0xF9;
    public static final int VEHICLE_SPEED_SUBCMD = 0x80;
    public static final int VEHICLE_ENGINE_SPEED_SUBCMD = 0x81;
    public static final int VEHICLE_ODOMETER_SUBCMD = 0x82;
    public static final int VEHICLE_FUELDATA_SUBCMD = 0x83;
    public static final int VEHICLE_PARKING_SUBCMD = 0x84;
    public static final int VEHICLE_NIGHTMODE_SUBCMD = 0x85;
    public static final int VEHICLE_GEAR_SUBCMD = 0x86;
    public static final int VEHICLE_REVERSE_GEAR_STATUS_SUBCMD = 0x87;

    public static final int VEHICLE_DOOR_REQUEST = 0x0C;
    public static final int VEHICLE_DOOR_NOTIFY = 0x8C;

    public static final int VEHICLE_FUELTYPE_REQUEST = 0x15;
    public static final int VEHICLE_FUELTYPE_NOTIFY = 0x95;

    public static final int VEHICLE_FUELTYPE_UNLEDED = 0;
    public static final int VEHICLE_FUELTYPE_DIESEL = 1;
    public static final int VEHICLE_FUELTYPE_FLEX = 2;
    public static final int VEHICLE_FUELTYPE_CNG = 3;
    public static final int VEHICLE_FUELTYPE_SNA = 7;

    public static final int VEHICLE_TIRE_PRESSURE_REQUEST = 0x0B;
    public static final int VEHICLE_TIRE_PRESSURE_NOTIFY = 0x8B;

    public static final int REQUEST_ODOMETER_SUBCMD = 0x02;
    public static final int REQUEST_FUELDATA_SUBCMD = 0x03;
    public static final int REQUEST_PARKING_SUBCMD = 0x04;
    public static final int REQUEST_NIGHTMODE_SUBCMD = 0x05;
    public static final int REQUEST_GEAR_SUBCMD = 0x06;
    public static final int REQUEST_REVERSE_GEAR_STATUS = 0x07;

    public static final int INTERACTION_CMD = 0x85;
    public static final int INTERACTION_SUBCMD = 0x80;
    public static final int REQUEST_INTERACTION_SUBCMD = 0x00;
    public static final int BH_BCM2_STATUS_REQUEST = 0x08;
    public static final int BH_BCM2_STATUS_NOTIFY = 0x88;

    public static final int ENGINEERING_MODE_CMD = 0xD3;
    public static final int ENGINEERING_MODE_REQUEST_SUBCMD = 0x01;
    public static final int ENGINEERING_MODE_RESPONSE_SUBCMD = 0x81;
    public static final int ENGINEERING_MODE_ID_SERIAL_HIGH = 0x00;
    public static final int ENGINEERING_MODE_ID_SERIAL_LOW = 0x02;
    public static final int ENGINEERING_MODE_ID_LENGTH = 2;
    public static final int ENGINEERING_MODE_MIN_SERIAL_LENGTH = 3;

    public static final int DUCK_AUDIO_CMD = 0x95;
    public static final int DUCK_AUDIO_SUBCMD = 0x1E;
    public static final int UNDUCK_AUDIO_SUBCMD = 0x1F;

    public static final int MIC_MUTE_HWKEY_MAP_REQUEST_CMD = 0x71;
    // public static final int MIC_MUTE_HWKEY_MAP_REQUEST_SUBCMD = 0x87;
    public static final int MIC_MUTE_HWKEY_MAP_CMD = 0x11;
    public static final int MIC_MUTE_HWKEY_MAP_SUBCMD = 0x80;

    public static final int IGNITION_INITIALIZATION = 0;
    public static final int IGNITION_OFF = 2;
    public static final int IGNITION_ON = 4;
    public static final int IGNITION_PRE_START = 5;
    public static final int IGNITION_START = 6;
    public static final int IGNITION_CRANKING = 7;
    public static final int IGNITION_ON_ENGINE_ON = 8;
    public static final int IGNITION_PRE_OFF = 10;
    public static final int IGNITION_SNA = 15;

    public static final int GEAR_BOX_TYPE_MTX = 1;
    public static final int GEAR_BOX_TYPE_MTA = 2;

    public static final int AUDIO_REPETITION_ABSENT = 0;
    public static final int AUDIO_REPETITION_PRESENT = 1;

    //CACAQ-12566
    public static final int PHONE_REPETITION_ABSENT = 0;
    public static final int PHONE_REPETITION_PRESENT = 1;
    public static final int BROWSING_REPETITION_PRESENT = 1;
    public static final int BROWSING_REPETITION_ABSENT = 0;

    public static final int PRODUCT_BASE_YEAR = 2000;

    // Apple Fuel type define.
    public static final int ENGINE_TYPE_GASOLINE = 0;
    public static final int ENGINE_TYPE_DIESEL = 1;
    public static final int ENGINE_TYPE_ELECTRIC = 2;
    public static final int ENGINE_TYPE_CNG = 3;

    // Reverse status
    public static final int REVERSE_NOT_INSERTED = 0x00;
    public static final int REVERSE_INSERTED = 0x01;
    public static final int REVERSE_NOT_USED = 0x02;
    public static final int REVERSE_SNA = 0x03;

    //CAN_ARCHI
    public static final int CAN_ATLLO = 0;
    public static final int CAN_ATLMI = 1;
    public static final int CAN_ATLHI = 2;
    public static final int CAN_PNET = 3;

    // Gear data for PNET(DT RU HDCC DS)
    public static final int PNET_VEHICLE_GEAR_VALUE_P = 0;
    public static final int PNET_VEHICLE_GEAR_VALUE_R = 1;
    public static final int PNET_VEHICLE_GEAR_VALUE_N = 2;
    public static final int PNET_VEHICLE_GEAR_VALUE_D = 4;
    public static final int PNET_VEHICLE_GEAR_VALUE_NOT_R = 5;
    public static final int PNET_VEHICLE_GEAR_VALUE_SNA = 7;

    // Gear data
    public static final int VEHICLE_GEAR_VALUE_AVAIABLE = 0;
    public static final int VEHICLE_GEAR_VALUE_P = 1;
    public static final int VEHICLE_GEAR_VALUE_R = 2;
    public static final int VEHICLE_GEAR_VALUE_N = 3;
    public static final int VEHICLE_GEAR_VALUE_D = 4;
    public static final int VEHICLE_GEAR_VALUE_L = 5;
    public static final int VEHICLE_GEAR_VALUE_TIP_AUTOSTICK = 6;
    public static final int VEHICLE_GEAR_VALUE_PLUS = 7;
    public static final int VEHICLE_GEAR_VALUE_MINUS = 8;
    public static final int VEHICLE_GEAR_VALUE_SPORT = 9;

    // Value of PNET_PROXI_UNIQUE_CORE_STEERING_WHEEL.
    public static final int ABSENT = 0x00;
    public static final int PRESENT = 0x01;

    /**
     * The Status of Vehicle Driving.
     */
    public enum VehicleDrivingStatus {
        /**
         * The status under 3MPH and parkingbreak and P position.
         */
        DRIVING_STATUS_UNDER_THREE_PARKINGBREAK_AND_P,
        /**
         * The status under 3MPH.
         */
        DRIVING_STATUS_UNDER_THREE,
        /**
         * The status exceed 5MPH.
         */
        DRIVING_STATUS_EXCEED_FIVE;

        @Override
        public String toString() {
            return this.name();
        }
    }

    public enum VehicleFuelType {
        FUEL_TYPE_GASOLINE,
        FUEL_TYPE_DIESEL,
        FUEL_TYPE_CNG,
        FUEL_TYPE_GPL,
        FUEL_TYPE_ELECTRIC,
        FUEL_TYPE_HYBRID,
        FUEL_TYPE_FLEX,
        FUEL_TYPE_OTHER;

        @Override
        public String toString() {
            return this.name();
        }
    }

    public enum ProjectionModeSelection {
        CARPLAY_AA,
        CARPLAY_ONLY,
        AA_ONLY,
        CARLIFE_ONLY,
        CARLIFE_CARPLAY,
        CARLIFE_AA,
        CARLIFE_AA_CP,
        SUPPORT_NOTHING
    }

    //for Check Gen3
    public static final String CAN_ARCHI = "CAN_ARCHI";
    public static final String MODEL_PNET = "PNET_PROXI_VEHICLE_LINE";
    //for carplay
    public static final String CP_NAME = "ACCESSORY_NAME";
    public static final String CP_HW_VERSION = "HW_LEVEL";
    //for android auto
    public static final String AA_MAKE = "VEHICLE_MAKE";
    //for common
    public static final String SERIAL_NUMBER = "SERIAL_NO";
    public static final String HU_MODEL = "ACCESSORY_MODEL_NUMBER";
    public static final String HU_MANUFACTURE = "HU_MANUFACTURE";
    public static final String VENDOR_ID = "VENDORID";
    public static final String PRODUCT_ID = "PRODUCTID";
    public static final String PROXI_PROJECTION_MODE = "PROXI_PROJECTION_MODE";
    public static final String PROXI_MODEL = "PROXI_VEHICLE_LINE_CONFIGURATION";

    // hu mode
    public static final String TORO_226 = "226";
    public static final String BEV_332 = "332";
    public static final String MX = "MX";
    public static final String WL = "WL";
    public static final String RENEGADE_521 = "521";
    public static final String RENEGADE_MCA_5211 = "5211";
    public static final String TIPO_356 = "356";
    public static final String DUCATE_250 = "250";
    public static final String ARGOX_363 = "363";
    public static final String BUV_376 = "376";
    public static final String DUV_598 = "598";
    public static final String PROMASTER_637 = "637";
    public static final String MOBI_341 = "341";
    public static final String STRADA_SW2_2810 = "2810";
    public static final String DT = "DT";
    public static final String DJ = "DJ";
    public static final String D2 = "D2";
    public static final String DS = "DS";
    public static final String RU = "RU";
    public static final String DD = "DD";
    public static final String DP = "DP";
    public static final String DF = "DF";
    public static final String DT25 = "DT25";
    public static final String OTHERS = "OTHERS";

    public static final int VEHICLE_YEAR_2022 = 2022;

    // Hu mode configuration
    public static final String DEBUG_HU_CONFIGURATION = "debug.hu.configurarion";
    // Vehicle type
    public static final String DEBUG_VEHICLE_TYPE = "debug.vehicle.type";
    // vehicle year
    public static final String DEBUG_VEHICLE_YEAR = "debug.vehicle.dmm.year";
    // vehicle mode
    public static final String DEBUG_VEHICLE_MODE = "debug.vehicle.dmm.mode";
    // steer wheel command type
    public static final String DEBUG_STEERING_WHEEL_COMMAND_TYPE
                                    = "debug.steering_wheel_command.type";
    // only for gen3 cp 8.4 inch vehicle configuration
    public static final String DEBUG_GEN3_CP_8_4_INCH_CONFIG = "debug.gen3.cp.84.config";

    // Hu support Route Guidance or not.
    public static final String DEBUG_HU_SUPPORT_ROUTE_GUIDANCE = "debug.hu.support.route.guidance";
    public static final String SUPPORT_ROUTE_GUIDANCE = "1";
    public static final String NOT_SUPPORT_ROUTE_GUIDANCE = "0";

    // vehicle navi presence
    public static final String DEBUG_VEHICLE_NAV_PRESENCE = "debug.vehicle.nav.presence";
    public static final int SCREEN_WIDTH_1024 = 1024;
    public static final int SCREEN_WIDTH_1280 = 1280;
    public static final int SCREEN_WIDTH_1920 = 1920;
    public static final int SCREEN_WIDTH_1200 = 1200;

    public static final String VEHICLE_LINE_MODE_NAME_2261 = "2261";
    public static final String VEHICLE_LINE_MODE_NAME_M1 = "M1";
    public static final String VEHICLE_LINE_MODE_NAME_521 = "521";
    public static final String VEHICLE_LINE_MODE_NAME_521_22_YEAR = "5211";
    public static final String VEHICLE_LINE_MODE_NAME_356 = "356";
    public static final String VEHICLE_LINE_MODE_NAME_3410 = "3410";
    public static final String VEHICLE_LINE_MODE_NAME_MP = "MP";
    public static final String VEHICLE_LINE_MODE_NAME_M4 = "M4";
    public static final String VEHICLE_LINE_MODE_NAME_M6 = "M6";
    public static final String VEHICLE_LINE_MODE_NAME_WL = "WL";
    public static final String VEHICLE_LINE_MODE_NAME_2810 = "2810";
    public static final String VEHICLE_LINE_MODE_NAME_363 = "363";
    public static final String VEHICLE_LINE_MODE_NAME_332 = "332";
    public static final String VEHICLE_LINE_MODE_NAME_MV = "MV";
    public static final String VEHICLE_LINE_MODE_NAME_598 = "598";
    public static final String VEHICLE_LINE_MODE_NAME_376 = "376";
    public static final String VEHICLE_LINE_MODE_NAME_250 = "250";

    public static final String VEHICLE_LINE_MODE_INVALID = "Invalid";
    public static final String VEHICLE_LINE_MODE_343 = "343";
    public static final String VEHICLE_LINE_MODE_327FL = "327FL";
    public static final String VEHICLE_LINE_MODE_226 = "226";
    public static final String VEHICLE_LINE_MODE_PF = "PF";
    public static final String VEHICLE_LINE_MODE_KL_K4 = "KL/K4";
    public static final String VEHICLE_LINE_MODE_UF = "UF";
    public static final String VEHICLE_LINE_MODE_UT = "UT";
    public static final String VEHICLE_LINE_MODE_334 = "334";
    public static final String VEHICLE_LINE_MODE_520 = "520";
    public static final String VEHICLE_LINE_MODE_551_M1 = "551/M1";
    public static final String VEHICLE_LINE_MODE_338 = "338";
    public static final String VEHICLE_LINE_MODE_521 = "521";
    public static final String VEHICLE_LINE_MODE_636VM = "636 VM";
    public static final String VEHICLE_LINE_MODE_356 = "356";
    public static final String VEHICLE_LINE_MODE_952 = "952";
    public static final String VEHICLE_LINE_MODE_341 = "341";
    public static final String VEHICLE_LINE_MODE_552_MP = "552/MP";
    public static final String VEHICLE_LINE_MODE_949 = "949";
    public static final String VEHICLE_LINE_MODE_523 = "523";
    public static final String VEHICLE_LINE_MODE_358 = "358";
    public static final String VEHICLE_LINE_MODE_359 = "359";
    public static final String VEHICLE_LINE_MODE_553_M4 = "553/M4";
    public static final String VEHICLE_LINE_MODE_556_M6 = "556/M6";
    public static final String VEHICLE_LINE_MODE_K8 = "K8";
    public static final String VEHICLE_LINE_MODE_WL = "WL";
    public static final String VEHICLE_LINE_MODE_2810 = "2810";
    public static final String VEHICLE_LINE_MODE_363 = "363";
    public static final String VEHICLE_LINE_MODE_WS = "WS";
    public static final String VEHICLE_LINE_MODE_332 = "332";
    public static final String VEHICLE_LINE_MODE_560_MV = "560/MV";
    public static final String VEHICLE_LINE_MODE_M240 = "M240";
    public static final String VEHICLE_LINE_MODE_M182 = "M182";
    public static final String VEHICLE_LINE_MODE_M189 = "M189";
    public static final String VEHICLE_LINE_MODE_598 = "598";
    public static final String VEHICLE_LINE_MODE_250 = "250";
    public static final String VEHICLE_LINE_MODE_637 = "637";
    public static final String VEHICLE_LINE_MODE_965 = "965"; // AR965
    public static final String VEHICLE_LINE_MODE_DT25 = "DT25";

    public static final String PNET_VEHICLE_LINE_MODE_INVALID = "Invalid";
    public static final String PNET_VEHICLE_LINE_MODE_WK = "WK";
    public static final String PNET_VEHICLE_LINE_MODE_LX = "LX";
    public static final String PNET_VEHICLE_LINE_MODE_JC = "JC";
    public static final String PNET_VEHICLE_LINE_MODE_DS = "DS";
    public static final String PNET_VEHICLE_LINE_MODE_D2 = "D2";
    public static final String PNET_VEHICLE_LINE_MODE_DD = "DD";
    public static final String PNET_VEHICLE_LINE_MODE_DP = "DP";
    public static final String PNET_VEHICLE_LINE_MODE_DJ = "DJ";
    public static final String PNET_VEHICLE_LINE_MODE_WD = "WD";
    public static final String PNET_VEHICLE_LINE_MODE_DX = "DX";
    public static final String PNET_VEHICLE_LINE_MODE_DZ = "DZ";
    public static final String PNET_VEHICLE_LINE_MODE_LD = "LD";
    public static final String PNET_VEHICLE_LINE_MODE_M156 = "M156";
    public static final String PNET_VEHICLE_LINE_MODE_ZD = "ZD";
    public static final String PNET_VEHICLE_LINE_MODE_LA = "LA";
    public static final String PNET_VEHICLE_LINE_MODE_RU = "RU";
    public static final String PNET_VEHICLE_LINE_MODE_WM = "WM";
    public static final String PNET_VEHICLE_LINE_MODE_WS = "WS";
    public static final String PNET_VEHICLE_LINE_MODE_DF = "DF";
    public static final String PNET_VEHICLE_LINE_MODE_M157 = "M157";
    public static final String PNET_VEHICLE_LINE_MODE_DT = "DT";
    public static final String PNET_VEHICLE_LINE_MODE_2261 = "2261";

    public static final String VEHICLE_BRAND_UNBRANDED = "Uconnect";
    public static final String VEHICLE_BRAND_CHRYSLER = "Chrysler";
    public static final String VEHICLE_BRAND_DODGE = "Dodge";
    public static final String VEHICLE_BRAND_JEEP = "Jeep";
    public static final String VEHICLE_BRAND_MERCEDES_BENZ = "Uconnect";
    public static final String VEHICLE_BRAND_MITSUBISHI = "Uconnect";
    public static final String VEHICLE_BRAND_VOLKSWAGEN = "Uconnect";
    public static final String VEHICLE_BRAND_FREIGHTLINER = "Uconnect";
    public static final String VEHICLE_BRAND_ALPHA_ROMEO = "Alfa Romeo";
    public static final String VEHICLE_BRAND_FIAT = "Fiat";
    public static final String VEHICLE_BRAND_LANCIA = "Lancia";
    public static final String VEHICLE_BRAND_MASERATI = "Maserati";
    public static final String VEHICLE_BRAND_RAM_TRUNK = "RAM";
    public static final String VEHICLE_BRAND_RAM = "RAM";
    public static final String VEHICLE_BRAND_SNA = "Uconnect";
    public static final String VEHICLE_BRAND_FIAT_PROFESSIONAL = "Uconnect";
    public static final String VEHICLE_BRAND_FERRARI = "Uconnect";
    public static final String VEHICLE_BRAND_ABARTH  = "Uconnect";
    public static final String VEHICLE_BRAND_SRT  = "Uconnect";
    public static final String VEHICLE_BRAND_PSA_CITROEN  = "Uconnect";
    public static final String VEHICLE_BRAND_PSA_PEUGEOT  = "Uconnect";
    public static final String VEHICLE_BRAND_FORD  = "Uconnect";

    public static final int[] SUBSCRIBE_SUBCMD = {
        VEHICLE_SPEED_SUBCMD,
        VEHICLE_ENGINE_SPEED_SUBCMD,
        VEHICLE_ODOMETER_SUBCMD,
        VEHICLE_FUELDATA_SUBCMD,
        VEHICLE_PARKING_SUBCMD,
        VEHICLE_NIGHTMODE_SUBCMD,
        VEHICLE_GEAR_SUBCMD,
        VEHICLE_DOOR_NOTIFY,
        // VEHICLE_TIRE_PRESSURE_NOTIFY,
        VEHICLE_REVERSE_GEAR_STATUS_SUBCMD,
        VEHICLE_FUELTYPE_NOTIFY,
    };
}
