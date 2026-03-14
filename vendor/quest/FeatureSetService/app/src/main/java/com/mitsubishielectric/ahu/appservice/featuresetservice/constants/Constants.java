/**
 * @file Constants.java
 * @brief This class is for saving commonly used constant values used across the
 * module.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Unnikrishnan SR
 */

package com.mitsubishielectric.ahu.appservice.featuresetservice.constants;

import androidx.annotation.IntDef;
import androidx.annotation.StringDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;


/**
 * @brief This class is for saving commonly used constant values used across the module. 
 */
public final class Constants {

    /**
     * Constant for storing tag name
     */
    public static final String TAG = "FeatureSetService";

    /**
     * Constant for storing invalid vehicle model in log
     */
    public static final String INVALID_VEHICLE_MODEL_LOG = "Vehicle model is invalid (feature Id): ";

    /**
     * Constant for storing feature id in log
     */
    public static final String LOG_FEATURE_ID = "Status: Feature Id: ";

    /**
     * Constant for storing status in log
     */
    public static final String LOG_STATUS = " Status: ";

    /**
     * Constant for storing vehicle model in log
     */
    public static final String LOG_VEHICLE_MODEL = " Vehicle model is: ";

    /**
     * Constant for storing invalid feature id in log
     */
    public static final String LOG_INVALID_FEATURE_ID = "Invalid value for featureid ";

    /**
     * Constant for storing invalid data in log
     */
    public static final String INVALID_FEATURE_DATA_LOG = "Feature data is invalid for this (feature Id): ";

    /**
     * Constant for storing feature set service manager in log
     */
    public static final String SERVICE_MANAGER_LOG = "Feature set service manager query (feature Id): ";

    /**
     * Constant for storing class name
     */
    public static final String CLASS_NAME = "com.mitsubishielectric.ahu.appservice.featuresetservice.FeatureSetService";

    /**
     * Constant to denote invalid vehicle configuration
     */
    public static final int INVALID_VEHICLE_CONFIGURATION = -1;

    /**
     * Constant to denote invalid vehicle model
     */
    public static final String INVALID_VEHICLE_MODEL = "";

    /**
     * Default return value for non-boolean typed feature
     */
    public static final int DEFAULT_VALUE = 0;

    /**
     * Default return value for non-boolean typed feature
     */
    public static final int DEFAULT_VALUE_ONE = 1;

    /**
     * Default return value for non-boolean typed feature
     */
    public static final int DEFAULT_VALUE_TWO = 2;

    /**
     * Default return value 3 for non-boolean typed feature
     */
    public static final int DEFAULT_VALUE_THREE = 3;
    /**
     * Default return value 4 for non-boolean typed feature
     */
    public static final int DEFAULT_VALUE_FOUR = 4;
    /**
     * Default return value 5 for non-boolean typed feature
     */
    public static final int DEFAULT_VALUE_FIVE = 5;
    /**
     * Default return value 6 for non-boolean typed feature
     */
    public static final int DEFAULT_VALUE_SIX = 6;
    /**
     * Default return value 7 for non-boolean typed feature
     */
    public static final int DEFAULT_VALUE_SEVEN = 7;
    /**
     * Default return value 8 for non-boolean typed feature
     */
    public static final int DEFAULT_VALUE_EIGHT = 8;
    /**
     * Default return value 9 for non-boolean typed feature
     */
    public static final int DEFAULT_VALUE_NINE = 9;


    /**
     * Default model year value for hor chirp menu
     */
    public static final int MODEL_YEAR_VALUE = 20;

    /**
     * Default model year value for model year
     */
    public static final int MODEL_YEAR_VALUE_22 = 22;

    /**
     * Default model year value for model year
     */
    public static final int MODEL_YEAR_VALUE_23 = 23;

    /**
     * Constant to denote region china
     */
    public static final String REGION_CHINA = "Region_China";

    /**
     * Default model year value for model year
     */
    public static final int MODEL_YEAR_VALUE_25 = 25;

    /**
     * Constant to denote EOL RESET
     */
    public static final String EOL_RESET = "Eol_Reset";

    /**
     * Constant to denote PRODUCT_REGION
     */
    public static final String PRODUCT_REGION = "ro.vendor.build.region";

    /**
     * Constants for available features
     */
    public enum AvailableFeatures {
        GEN2ONLY,
        GEN2WLONLY,
        ALL

    }


    /**
     * All Vehicle Configs for feature set.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface VehicleProxy {
        String DEFAULT_VALUE = "NA";
        String DEFAULT_ALWAYS_TRUE = "NO_PROXI_ALWAYS_TRUE";
        String DEFAULT_ALWAYS_FALSE = "NO_PROXI_ALWAYS_FALSE";
        String AUX_PRESENCE = "PROXI_AUX_PRESENCE";
        String USB_PRESENCE = "PROXI_USB_PRESENCE";
        String BRAND_CONFIGURATION_2 = "PROXI_BRAND_CONFIGURATION_2";
        String REAR_CAMERA = "PROXI_REAR_VIEW_CAMERA";
        String HEATED_SEATS = "PROXI_HEATED_SEATS";
        String HEATED_STEERING_WHEELS = "PROXI_HEATED_STEERING_WHEEL";
        String NAV_PRESENCE = "PROXI_NAV_PRESENCE";
        String TIRE_FILL_ALERT = "PROXI_TIRE_FILL_ALERT";
        String SDARS_PRESENCE = "PROXI_SDARS_PRESENCE";
        String DAB_PRESENCE = "PROXI_DAB_PRESENCE";
        String SD_PRESENCE = "PROXI_SD_PRESENCE";
        String FM2_PRESENCE = "PROXI_FM2_PRESENCE";
        String CLIMATE_TYPE = "PROXI_CLIMATE_TYPE";
        String CLIMA_ZONE = "PROXI_CLIMA_ZONE";
        String CAN_NODE_120 = "PROXI_CAN_NODE_120";
        String VEHICLE_LINE_CONFIGURATION = "PROXI_VEHICLE_LINE_CONFIGURATION";
        String VEHICLE_MODEL = "VEHICLE_MODEL";
        String COOLED_SEATS = "PROXI_COOLED_SEATS";
        String EC_MIRROR = "PROXI_EC_MIRROR";
        String EC_MIRROR_HARD_BUTTON_PRESENT = "PROXI_EC_MIRROR_HARD_BUTTON_PRESENT";
        String CAN_NODE_83 = "PROXI_CAN_NODE_83";
        String AUTONOMY_LEVEL = "PROXI_AUTONOMY_LEVEL";
        String EPB_MAINTENANCE_MENU = "PROXI_EPB_MAINTENANCE_MENU";
        String HEATED_SEAT_LEVEL = "PROXI_HEATED_SEAT_LEVELS";
        String HEATED_STEERING_WHEEL_LEVEL = "PROXI_HEATED_STEERING_WHEEL_LEVELS";
        String CORNERING_LIGHT = "PROXI_CORNERING_LIGHT";
        String GREETING_LIGHTS_MENU = "PROXI_GREETING_LIGHTS_MENU";
        String HALF_TORQUE_SENSIBILITY = "PROXI_HALF_TORQUE_SENSIBILITY";
        String HALF_HMI_SETTING = "PROXI_HALF_HMI_SETTING";
        String SIDE_DISTANCE_WARNING = "PROXI_SIDE_DISTANCE_WARNING";
        String RAIN_SENSOR = "PROXI_RAIN_SENSOR";
        String AUTO_CLOSE_MENU = "PROXI_AUTO_CLOSE_MENU";
        String FUEL_TYPE = "PROXI_FUEL_TYPE";
        String ODO_UNITS_CHANGE = "PROXI_ODO_UNITS_CHANGE";
        String EXTERNAL_TEMPERATURE_SENSOR = "PROXI_EXTERNAL_TEMPERATURE_SENSOR";
        String TYRE_PRESSURE_UNIT_MENU = "PROXI_TYRE_PRESSURE_UNIT_MENU";
        String DRL_MENU_ENABLE = "PROXI_DRL_MENU_ENABLE";
        String TWILIGHT_SENSOR = "PROXI_TWILIGHT_SENSOR";
        String HEADLAMP_DELAY_FEATURE = "PROXI_HEADLAMP_DELAY_FEATURE";
        String CAN_NODE_51_LBSS = "PROXI_CAN_NODE_51";
        String PASSIVE_ENTRY_MENU = "PROXI_PASSIVE_ENTRY_MENU";
        String REMOTE_DOOR_UNLOCK_MENU = "PROXI_REMOTE_DOOR_UNLOCK_MENU";
        String SOUND_HORN_REMOTE_START_MENU = "PROXI_SOUND_HORN_REMOTE_START_MENU";
        String HORN_CHIRP_MENU = "PROXI_HORN_CHIRP_MENU";
        String MARKET_AREA = "PROXI_MARKET_AREA";
        String AUTO_DOOR_UNLOCK_MENU = "PROXI_AUTO_DOOR_UNLOCK_MENU";
        String FLASH_LIGHT_WITH_LOCK_MENU = "PROXI_FLASH_LIGHT_WITH_LOCK_MENU";
        String AHBM_FEATURE_MENU = "PROXI_AHBM_FEATURE_MENU";
        String AMBIENT_LIGHTING_FUNCTION = "PROXI_AMBIENT_LIGHTING_FUNCTION";
        String AMBIENT_DIMMER_SWITCH = "PROXI_AMBIENT_DIMMER_SWITCH";
        String FORWARD_COLLISION_MITIGATION = "PROXI_FORWARD_COLLISION_MITIGATION";
        String AUTO_PARK_BRAKE_MENU = "PROXI_AUTO_PARK_BRAKE_MENU";
        String AUTO_ON_COMFORT_MENU = "PROXI_AUTO_ON_COMFORT_MENU";
        String DRIVER_DROWSY_ALERT = "PROXI_DRIVER_DROWSY_ALERT";
        String AUTO_VEH_HOLD_MENU = "PROXI_AUTO_VEH_HOLD_MENU";
        String INTELLIGENT_SPEED_FUNCTION_MENU = "PROXI_INTELLIGENT_SPEED_FUNCTION_MENU";
        String INTELLIGENT_SPEED_FUNCTION = "PROXI_INTELLIGENT_SPEED_FUNCTION";
        String SRT = "PROXI_SRT";
        String BLIND_SPOT_MONITORING = "PROXI_BLIND_SPOT_MONITORING";
        String REMOTE_START = "PROXI_REMOTE_START";
        String FORWARD_FACING_CAMERA = "PROXI_FORWARD_FACING_CAMERA";
        String OFF_ROAD_PAGES = "PROXI_OFF_ROAD_PAGES";
        String AUTO_POWER_FOLDING_MIRRORS = "PROXI_AUTO_POWER_FOLDING_MIRRORS";
        String EASY_ENTRY_MENU = "PROXI_EASY_ENTRY_MENU";
        String COUNTRY_CODE = "PROXI_COUNTRY_CODE";
        String GLOBAL_WINDOW_DOWN = "PROXI_GLOBAL_WINDOW_DOWN";
        String HFRM_MODULE = "PROXI_HFRM_MODULE";
        String HILL_START_MENU_PRESENCE = "PROXI_HILL_START_MENU_PRESENCE";
        String CAN_NODE_90 = "PROXI_CAN_NODE_90";
        String GEAR_BOX_PADDLE = "PROXI_GEAR_BOX_PADDLES";
        String CAN_NODE_69 = "PROXI_CAN_NODE_69";
        String STEERING_CUSTOMER_SETTINGS = "PROXI_STEERING_CUSTOMER_SETTINGS";
        String CAN_NODE_27 = "PROXI_CAN_NODE_27";
        String MEMORY_SYSTEM = "PROXI_MEMORY_SYSTEM";
        String SELECTABLE_TIRE_FILL_ALERT = "PROXI_SELECTABLE_TIRE_FILL_ALERT";
        String READY_TO_DRIVE_MENU = "PROXI_READY_TO_DRIVE_MENU";
        String TRAFFIC_SIGN_RECOGNITION_MENU = "PROXI_TRAFFIC_SIGN_RECOGNITION_MENU";
        String LANE_ASSIST = "PROXI_LANE_ASSIST";
        String CAN_NODE_79 = "PROXI_CAN_NODE_79";
        String HYBRID_TYPE = "PROXI_HYBRID_TYPE";
        String CLUSTER_DISPLAY_TYPE = "PROXI_CLUSTER_DISPLAY_TYPE";
        String HEATED_SEAT_LEVELS = "PROXI_HEATED_SEAT_LEVELS";
        String HEATED_STEERING_WHEEL = "PROXI_HEATED_STEERING_WHEEL";
        String HEATED_STEERING_WHEEL_LEVELS = "PROXI_HEATED_STEERING_WHEEL_LEVELS";
        String CAN_NODE_98 = "PROXI_CAN_NODE_98";
        String ESAVE_MENU = "PROXI_ESAVE_MENU";
        String CORNERING_LIGHTS = "PROXI_CORNERING_LIGHTS";
        String CAN_NODE_52_RBSS = "PROXI_CAN_NODE_52";
        String PROJECTION_MODE_SELECTION = "PROXI_PROJECTION_MODE_SELECTION";
        String SURROUND_VIEW_CAMERA = "PROXI_SURROUND_VIEW_CAMERA";
        String CVPAM_PRESENCE = "PROXI_CVPAM_PRESENCE";
        String CAN_NODE_81 = "PROXI_CAN_NODE_81";
        String REAR_VIEW_CAMERA_SOFT_BUTTON = "PROXI_REAR_VIEW_CAMERA_SOFT_BUTTON";
        String CAN_NODE_50 = "PROXI_CAN_NODE_50";
        String CAN_NODE_35 = "PROXI_CAN_NODE_35";
        String GEOLOCATION_MENU = "PROXI_GEOLOCATION_MENU";
        String CAN_NODE_63 = "PROXI_CAN_NODE_63";
        String MODEL_YEAR = "PROXI_MODEL_YEAR";
        String ECALL_BUTTON_VARIANT = "PROXI_ECALL_BUTTON_VARIANT";
        String ECALL_BUTTON_CONFIG = "PROXI_ECALL_BUTTON_CONFIG";
        String INTEGRATED_CLIMATE_TOUCHSCREEN = "PROXI_INTEGRATED_CLIMATE_TOUCHSCREEN";
        String EOLRESET = "EOL_RESET";
        String PADDLE_SHIFTER_MENU = "PROXI_PADDLE_SHIFTER_MENU";
        String HEADREST_DUMP_PRESENT = "PROXI_HEADREST_DUMP_PRESENT";
        String INDEPENDENT_REAR_FAN = "PROXI_INDEPENDENT_REAR_FAN";
        String TILT_IN_REVERSE_MIRROR = "PROXI_TILT_IN_REVERSE_MIRROR";
        String CONNECTED_SERVICES_PRESENCE = "PROXI_CONNECTED_SERVICES_PRESENCE";
        String HEADLAMP_ON_WITH_WIPER = "PROXI_HEADLAMP_ON_WITH_WIPER";
        String FOA_PRESENCE = "PROXI_FOA_PRESENCE";
        String COMFORT_CLOSING_OPENING = "PROXI_COMFORT_CLOSING_OPENING";
        String PARKSENSE_CAMERA_VIEW = "PROXI_PARKSENSE_CAMERA_VIEW";
        String CAN_NODE_24 = "PROXI_CAN_NODE_24";
        String PAM_CONFIGURATION = "PROXI_PAM_CONFIGURATION";
        String TRIP = "PROXI_TRIP";
        String CAN_NODE_82 = "PROXI_CAN_NODE_82";
        String AUX_SWITCH_TYPE = "PROXI_AUX_SWITCH_TYPES";
        String TRAILER_LIGHT_CHECK = "PROXI_TRAILER_LIGHT_CHECK";
        String UTILITY_LIGHTING = "PROXI_UTILITY_LIGHTING";
        String BLINDSPOT_TRAILER_DETECTION = "PROXI_BLINDSPOT_TRAILER_DETECTION";
        String CAN_NODE_95 = "PROXI_CAN_NODE_95";
        String CAN_NODE_97 = "PROXI_CAN_NODE_97";
        String ENGINE_TYPE = "PROXI_ENGINE_TYPE";
        String TRAILER_TPMS = "PROXI_TRAILER_TPMS";
        String AUXILIARY_TRAILER_CAMERA = "PROXI_AUXILIARY_TRAILER_CAMERA";
        String TRAILER_SURROUND_PRESENCE = "PROXI_TRAILER_SURROUND_PRESENCE";
        String TRAILER_REVERSE_GUIDANCE_PRESENCE = "PROXI_TRAILER_REVERSE_GUIDANCE_PRESENCE";
        String COMPASS_DISPLAY = "PROXI_COMPASS_DISPLAY";
        String REAR_VIEW_CAMERA = "PROXI_REAR_VIEW_CAMERA";
        String TRAILER_REVERSE_STEERING_PRESENCE = "PROXI_TRAILER_REVERSE_STEERING_PRESENCE";
        String TRAILER_HITCH_ASSIST_PRESENCE = "PROXI_TRAILER_HITCH_ASSIST_PRESENCE";
        String BODY_TYPES = "PROXI_BODY_TYPES";
        String REAR_VIEW_CAMERA_TYPE = "PROXI_REAR_VIEW_CAMERA_TYPE";

    }

    /**
     * All Vehicle Configs for feature set.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface PNetVehicleProxy {
        String CAN_ARCHITECTURE = "CAN_ARCHI";
        String CHMSL_CAMERA = "PNET_PROXI_CHMSL_CAMERA";
        String DIGITAL_CHMSL_CAMERA = "PNET_PROXI_DIGITAL_CHMSL_CAMERA";
        String FULL_CENTRAL_VISION_PROCESSING = "PNET_PROXI_FULL_CENTRAL_VISION_PROCESSING_PRESENT";
        String PROXI_CAMERA_APP_PRESENT = "PNET_PROXI_CAMERA_APP_PRESENT";
        String TRAILER_REVERSE_GUIDANCE = "PNET_PROXI_TRAILER_REVERSE_GUIDANCE";
        String TGWM = "PNET_PROXI_TGWM";
        String VC_CAMERA_APP_PRSNT = "PROXI_VC_CAMERA_APP_PRESENT";
        String SHOW_PHONE_INFORMATION_IN_CLUSTER_ENABLED = "PNET_PROXI_SHOW_PHONE_INFORMATION_IN_CLUSTER_ENABLED";
        String PHONE_INFORMATION_IN_CLUSTER_ENABLED = "PNET_PROXI_PHONE_INFORMATION_IN_CLUSTER_ENABLED";
        String FORWARD_COLLISION_WARNING_AND_BRAKE_CUSTOMER_SETTINGS_MENU
                = "PNET_PROXI_FORWARD_COLLISION_WARNING_AND_BRAKE_CUSTOMER_SETTINGS_MENU";
        String FORWARD_COLLISION_WARNING_CUSTOMER_SETTINGS_MENU
                = "PNET_PROXI_FORWARD_COLLISION_WARNING_CUSTOMER_SETTINGS_MENU";
        String TRAILER_TYPE_CUSTOMER_SETTINGS_MENU = "PNET_PROXI_TRAILER_TYPE_CUSTOMER_SETTINGS_MENU";
        String TRAILER_NAME_CUSTOMER_SETTINGS_PRESENT = "PNET_PROXI_TRAILER_NAME_CUSTOMER_SETTINGS_PRESENT";
        String TRAILER_SELECTED_CUSTOMER_SETTINGS_MENU = "PNET_PROXI_TRAILER_SELECTED_CUSTOMER_SETTINGS_MENU";
        String WHEEL_ALIGNMENT_CUSTOMER_SETTINGS_MENU = "PNET_PROXI_WHEEL_ALIGNMENT_CUSTOMER_SETTINGS_MENU";
        String TRANSPORT_MODE_CUSTOMER_SETTINGS_MENU = "PNET_PROXI_TRANSPORT_MODE_CUSTOMER_SETTINGS_MENU";
        String ADAPTIVE_FRONT_LIGHTING_SYSTEM_CUSTOMER_SETTINGS_PRESENT
                = "PNET_PROXI_ADAPTIVE_FRONT_LIGHTING_SYSTEM_CUSTOMER_SETTINGS_PRESENT";
        String POWER_SIDE_STEP_CUSTOMER_SETTINGS_MENU = "PNET_PROXI_POWER_SIDE_STEP_CUSTOMER_SETTINGS_MENU";
        String FUEL_SAVER_CUSTOMER_SETTINGS_MENU = "PNET_PROXI_FUEL_SAVER_CUSTOMER_SETTINGS_MENU";
        String AUTOMATIC_AERO_MODE_CUSTOMER_SETTINGS_MENU = "PNET_PROXI_AUTOMATIC_AERO_MODE_CUSTOMER_SETTINGS_MENU";
        String SOUND_HORN_WITH_REMOTE_LOWER_CUSTOMER_SETTINGS_MENU
                = "PNET_PROXI_SOUND_HORN_WITH_REMOTE_LOWER_CUSTOMER_SETTINGS_MENU";
        String FLASH_LIGHTS_WITH_REMOTE_LOWER_LOCK_CUSTOMER_SETTINGS_MENU
                = "PNET_PROXI_FLASH_LIGHTS_WITH_REMOTE_LOWER_LOCK_CUSTOMER_SETTINGS_MENU";
        String INTERIOR_EC_MIRROR_PRESENT = "PNET_PROXI_INTERIOR_EC_MIRROR_PRESENT";
        String AUTO_DIMMING_MIRROR_HARD_BUTTON_PRESENT = "PNET_PROXI_AUTO_DIMMING_MIRROR_HARD_BUTTON_PRESENT";
        String REAR_CARGO_GUIDANCE_LIGHTS_ENABLE
                = "PNET_PROXI_REAR_CARGO_GUIDANCE_LIGHTS_ENABLE_DISABLE_CUSTOMER_SETTINGS_MENU";
        String AUTOMATIC_SIDE_STEP_CSM = "PNET_PROXI_AUTOMATIC_SIDE_STEP_CSM";
        String ITBM = "PNET_PROXI_ITBM";
        String TRAILER_TPM = "PNET_PROXI_TRAILER_TPM";
        String REAR_VIEW_CAMERA = "PNET_PROXI_REAR_VIEW_CAMERA";
        String AUXILIARY_TRAILER_CAMERA = "PNET_PROXI_AUXILIARY_TRAILER_CAMERA";
        String DGTL_RVC_PRSNT = "PNET_PROXI_DGTL_RVC_PRSNT_DIGITAL_REAR_VIEW_CAMERA_PRESENT";
        String NETCFG_TGWM = "PROXI_NETCFG_TGWM";
        String DAB_DMB_PRESENT = "PNET_PROXI_DAB_DMB_PRESENT";
        String EXTERNAL_PORT_TYPE = "PNET_PROXI_EXTERNAL_PORT_TYPE";
        String ANTENNA_TYPE = "PNET_PROXI_ANTENNA_TYPE";
        String COUNTRY_CODE = "PNET_PROXI_COUNTRY_CODE";
        String CSWM = "PNET_PROXI_CSWM";
        String FRONT_HEATED_SEATS_PRESENT = "PNET_PROXI_FRONT_HEATED_SEATS_PRESENT_EC_AUDTEL1A";
        String FRONT_VENTED_SEATS_PRESENT = "PNET_PROXI_FRONT_VENTED_SEATS_PRESENT_EC_AUDTEL1A";
        String SELECTABLE_TIRE_FILL_ALERT = "PNET_PROXI_SELECTABLE_TIRE_FILL_ALERT";
        String EPB_SERVICE_MODE_CUSTOMER_SETTINGS_MENU = "PNET_PROXI_EPB_SERVICE_MODE_CUSTOMER_SETTINGS_MENU";
        String LANE_DEPARTURE_WARNING_CUSTOMER_SETTINGS_MENU
                = "PNET_PROXI_LANE_DEPARTURE_WARNING_CUSTOMER_SETTINGS_MENU";
        String LANE_DEPARTURE_TORQUE_CUSTOMER_SETTINGS_MENU
                = "PNET_PROXI_LANE_DEPARTURE_TORQUE_CUSTOMER_SETTINGS_MENU";
        String RAIN_SENSITIVE_WIPERS_CUSTOMER_SETTINGS_MENU
                = "PNET_PROXI_RAIN_SENSITIVE_WIPERS_CUSTOMER_SETTINGS_MENU";
        String AUTO_DOOR_LOCK_CUSTOMER_SETTINGS_MENU = "PNET_PROXI_AUTO_DOOR_LOCK_CUSTOMER_SETTINGS_MENU";
        String CONSUMPTION_UNIT_CUSTOMER_SETTINGS_MENU = "PNET_PROXI_CONSUMPTION_UNIT_CUSTOMER_SETTINGS_MENU";
        String DISTANCE_UNIT_CUSTOMER_SETTINGS_MENU = "PNET_PROXI_DISTANCE_UNIT_CUSTOMER_SETTINGS_MENU";
        String TEMPERATURE_UNIT_CUSTOMER_SETTINGS_MENU = "PNET_PROXI_TEMPERATURE_UNIT_CUSTOMER_SETTINGS_MENU";
        String PRESSURE_UNIT_CUSTOMER_SETTINGS_MENU = "PNET_PROXI_PRESSURE_UNIT_CUSTOMER_SETTINGS_MENU";
        String SPEED_UNIT_CUSTOMER_SETTINGS_MENU = "PNET_PROXI_SPEED_UNIT_CUSTOMER_SETTINGS_MENU";
        String DAYTIME_RUNNING_LIGHTS_CUSTOMER_SETTINGS_PRESENT
                = "PNET_PROXI_DAYTIME_RUNNING_LIGHTS_CUSTOMER_SETTINGS_PRESENT";
        String HEADLAMP_OFF_DELAY_CUSTOMER_SETTINGS_MENU = "PNET_PROXI_HEADLAMP_OFF_DELAY_CUSTOMER_SETTINGS_MENU";
        String BLIND_SPOT_ALERT_CUSTOMER_SETTINGS_MENU = "PNET_PROXI_BLIND_SPOT_ALERT_CUSTOMER_SETTINGS_MENU";
        String PASSIVE_ENTRY_CUSTOMER_SETTINGS_MENU = "PNET_PROXI_PASSIVE_ENTRY_CUSTOMER_SETTINGS_MENU";
        String RKE_UNLOCK_CUSTOMER_SETTINGS_MENU = "PNET_PROXI_RKE_UNLOCK_CUSTOMER_SETTINGS_MENU";
        String SOUND_HORN_WITH_REMOTE_START_CUSTOMER_SETTINGS_MENU
                = "PNET_PROXI_SOUND_HORN_WITH_REMOTE_START_CUSTOMER_SETTINGS_MENU";
        String SOUND_HORN_WITH_REMOTE_LOCK_CUSTOMER_SETTINGS_MENU
                = "PNET_PROXI_SOUND_HORN_WITH_REMOTE_LOCK_CUSTOMER_SETTINGS_MENU";
        String AUTO_DOOR_UNLOCK_CUSTOMER_SETTINGS_MENU = "PNET_PROXI_AUTO_DOOR_UNLOCK_CUSTOMER_SETTINGS_MENU";
        String FLASH_LAMPS_WITH_LOCK_CUSTOMER_SETTINGS_MENU
                = "PNET_PROXI_FLASH_LAMPS_WITH_LOCK_CUSTOMER_SETTINGS_MENU";
        String AUTO_HIGH_BEAM_CUSTOMER_SETTINGS_MENU = "PNET_PROXI_AUTO_HIGH_BEAM_CUSTOMER_SETTINGS_MENU";
        String AUTO_PARK_CUSTOMER_SETTINGS_MENU = "PNET_PROXI_AUTO_PARK_CUSTOMER_SETTINGS_MENU";
        String POWER_UNIT_CUSTOMER_SETTINGS_MENU = "PNET_PROXI_POWER_UNIT_CUSTOMER_SETTINGS_MENU";
        String PEDESTRIAN_EMERGENCY_BRAKE_ENABLE = "PROXI_PEDESTRIAN_EMERGENCY_BRAKE_ENABLE";
        String TORQUE_UNIT_CUSTOMER_SETTINGS_MENU = "PNET_PROXI_TORQUE_UNIT_CUSTOMER_SETTINGS_MENU";
        String RKE_LINKED_TO_MEMORY_CUSTOMER_SETTINGS_MENU = "PNET_PROXI_RKE_LINKED_TO_MEMORY_CUSTOMER_SETTINGS_MENU";
        String AUTO_ON_DRIVER_COMFORT_CUSTOMER_SETTINGS_MENU
                = "PNET_PROXI_AUTO_ON_DRIVER_COMFORT_CUSTOMER_SETTINGS_MENU";
        String HEADLAMPS_ON_WITH_WIPER_CUSTOMER_SETTINGS_MENU
                = "PNET_PROXI_HEADLAMPS_ON_WITH_WIPER_CUSTOMER_SETTINGS_MENU";
        String EASY_EXIT_SEAT_CUSTOMER_SETTINGS_MENU
                = "PNET_PROXI_EASY_EXIT_SEAT_CUSTOMER_SETTINGS_MENU";
        String POWER_ACCESSORY_DELAY_CUSTOMER_SETTINGS_MENU
                = "PNET_PROXI_POWER_ACCESSORY_DELAY_CUSTOMER_SETTINGS_MENU";
        String HILL_START_ASSIST_CUSTOMER_SETTINGS_PRESENT
                = "PNET_PROXI_HILL_START_ASSIST_CUSTOMER_SETTINGS_PRESENT";
        String ILLUMINATED_APPROACH_CUSTOMER_SETTINGS_MENU
                = "PNET_PROXI_ILLUMINATED_APPROACH_CUSTOMER_SETTINGS_MENU";
        String TIRE_JACK_MODE_CUSTOMER_SETTINGS_MENU
                = "PNET_PROXI_TIRE_JACK_MODE_CUSTOMER_SETTINGS_MENU";
        String AIR_SUSPENSION_WARNING_CUSTOMER_SETTINGS_MENU
                = "PNET_PROXI_AIR_SUSPENSION_WARNING_CUSTOMER_SETTINGS_MENU";
        String TILT_MIRROR_IN_REVERSE_CUSTOMER_SETTINGS_MENU
                = "PNET_PROXI_TILT_MIRROR_IN_REVERSE_CUSTOMER_SETTINGS_MENU";
        String TIRE_FILL_ALERT_CUSTOMER_SETTINGS_MENU
                = "PNET_PROXI_TIRE_FILL_ALERT_CUSTOMER_SETTINGS_MENU";
        String HEATED_STEERING_WHEEL_PRESENT
                = "PNET_PROXI_HEATED_STEERING_WHEEL_PRESENT_EC_AUDTEL2";
        String TRAILER_LENGTH_BLIND_SPOT_CUSTOMER_SETTINGS_MENU
                = "PNET_PROXI_TRAILER_LENGTH_BLIND_SPOT_CUSTOMER_SETTINGS_MENU";
        String DSP_SK_PRESENT = "PNET_PROXI_DSP_SK_PRESENT";
        String RADIO_DISPLAY_ON_OFF_SOFTKEY_PRESENT
                = "PNET_PROXI_RADIO_DISPLAY_ON_OFF_SOFTKEY_PRESENT";
        String MODEL_YEAR = "PNET_PROXI_MODEL_YEAR";
        String HEADREST_PRESENT = "PNET_PROXI_HEADREST_PRESENT";
        String POWER_LIFTGATE_CHIME_CUSTOMER_SETTINGS_MENU
                = "PNET_PROXI_POWER_LIFTGATE_CHIME_CUSTOMER_SETTINGS_MENU";
        String HANDS_FREE_LIFTGATE_CUSTOMER_SETTINGS_MENU
                = "PNET_PROXI_HANDS_FREE_LIFTGATE_CUSTOMER_SETTINGS_MENU";
        String ICS_I = "PNET_PROXI_ICS_I";
        String BLM_PRSNT_BED_LOWERING_MODE_SOFTKEY_PRESENT
                = "PNET_PROXI_BLM_PRSNT_BED_LOWERING_MODE_SOFTKEY_PRESENT";
        String DEFROST_MODE_AND_HEATED_MIRRORS_PRESENT
                = "PNET_PROXI_DEFROST_MODE_AND_HEATED_MIRRORS_PRESENT";
        String HVAC_CONFIGURATION = "PNET_PROXI_HVAC_CONFIGURATION";
        String DESTINATION = "PNET_PROXI_DESTINATION";
        String EOLRESET = "EOL_RESET";
        String TBM = "PNET_PROXI_TBM";
        String TBM_SECOND_GENERATION = "PNET_PROXI_TBM_SECOND_GENERATION";
        String DISPLAY_COMPASS_HEADING_PRESENT
                = "PNET_PROXI_DISPLAY_COMPASS_HEADING_PRESENT";
        String TEEN_KEY_MAX_SPEED_CUSTOMER_SETTINGS_MENU = "PNET_PROXI_TEEN_KEY_MAX_SPEED_CUSTOMER_SETTINGS_MENU";
        String TEEN_KEY_EARLY_FUEL_WARNING_CUSTOMER_SETTINGS_MENU
                = "PNET_PROXI_TEEN_KEY_EARLY_FUEL_WARNING_CUSTOMER_SETTINGS_MENU";
        String TEEN_KEY_FUEL_POP_UP_CUSTOMER_SETTINGS_MENU = "PNET_PROXI_TEEN_KEY_FUEL_POP_UP_CUSTOMER_SETTINGS_MENU";
        String TEEN_KEY_BLIND_SPOT_CUSTOMER_SETTINGS_MENU = "PNET_PROXI_TEEN_KEY_BLIND_SPOT_CUSTOMER_SETTINGS_MENU";
        String TEEN_KEY_FCW_BRAKING_CUSTOMER_SETTINGS_MENU = "PNET_PROXI_TEEN_KEY_FCW_BRAKING_CUSTOMER_SETTINGS_MENU";
        String TEEN_KEY_FCW_SENSITIVITY_CUSTOMER_SETTINGS_MENU
                = "PNET_PROXI_TEEN_KEY_FCW_SENSITIVITY_CUSTOMER_SETTINGS_MENU";
        String THIRD_ROW_LOCK_CSO = "PNET_PROXI_3RD_ROW_LOCK_CSO";
        String FLASH_LAMPS_WITH_SLIDING_DOOR_CUSTOMER_SETTINGS_MENU
                = "PNET_PROXI_FLASH_LAMPS_WITH_SLIDING_DOOR_CUSTOMER_SETTINGS_MENU";
        String SLIDING_DOOR_ALERT_CUSTOMER_SETTINGS_MENU = "PNET_PROXI_SLIDING_DOOR_ALERT_CUSTOMER_SETTINGS_MENU";
        String HANDS_FREE_SLIDING_DOOR_CUSTOMER_SETTINGS_MENU
                = "PNET_PROXI_HANDS_FREE_SLIDING_DOOR_CUSTOMER_SETTINGS_MENU";
        String HVAC_R = "PNET_PROXI_HVAC_R";
        String PEDESTRIAN_EMERGENCY_BRAKING = "PNET_PROXI_PEDESTRIAN_EMERGENCY_BRAKING";
        String ME_SDARS_PRESENCE = "ME_SDARS_PRESENCE";
        String OFF_ROAD_CAMERA = "PNET_PROXI_OFF_ROAD_CAMERA";
        String REAR_VIEW_CAMERA_DELAY_CUSTOMER_SETTINGS_MENU
                = "PNET_PROXI_REAR_VIEW_CAMERA_DELAY_CUSTOMER_SETTINGS_MENU";
        String SURROUND_VIEW_CAMERA_DELAY_CUSTOMER_SETTING_MENU
                = "PNET_PROXI_SURROUND_VIEW_CAMERA_DELAY_CUSTOMER_SETTING_MENU";
        String SURROUND_VIEW_CAMERA_GRIDLINES_CUSTOMER_SETTING_MENU
                = "PNET_PROXI_SURROUND_VIEW_CAMERA_GRIDLINES_CUSTOMER_SETTING_MENU";
        String FORWARD_FACING_CAMERA_GRIDLINES = "PNET_PROXI_FORWARD_FACING_CAMERA_GRIDLINES";
        String CHMSL_CAMERA_DYNAMIC_CENTERLINE = "PNET_PROXI_CHMSL_CAMERA_DYNAMIC_CENTERLINE";
        String REAR_VIEW_CAMERA_GRIDLINES_CUSTOMER_SETTINGS_MENU
                = "PNET_PROXI_REAR_VIEW_CAMERA_GRIDLINES_CUSTOMER_SETTINGS_MENU";
        String REAR_CARGO_GUIDANCE_LIGHTS_ENABLE_DISABLE_CUSTOMER_SETTINGS_MENU
                = "PNET_PROXI_REAR_CARGO_GUIDANCE_LIGHTS_ENABLE_DISABLE_CUSTOMER_SETTINGS_MENU";
        String TRI_STATE_COMFORT_CLIMATE_SOFTKEY_FUNCTION_PRESEN
                = "PNET_PROXI_TRI_STATE_COMFORT_CLIMATE_SOFTKEY_FUNCTION_PRESENT";
        String USB_PRESENCE = "PNET_PROXI_USB_PRESENCE";
        String AUX_PRESENCE = "PNET_PROXI_AUX_PRESENCE";
        String FOA_PRESENCE = "PNET_PROXI_FOA_PRESENCE";
        String FOA_TYPE = "PNET_PROXI_FOA_TYPE";
        String US_METRIC_CUSTOMER_SETTINGS_MENU = "PNET_PROXI_US_METRIC_CUSTOMER_SETTINGS_MENU";
        String CONTROLS = "CONTROLS";
        String POWER_FOLDING_MIRROR_CUSTOMER_SETTINGS_MENU = "PNET_PROXI_POWER_FOLDING_MIRROR_CUSTOMER_SETTINGS_MENU";
        String PADDLE_SHIFTER_CUSTOMER_SETTINGS_MENU = "PNET_PROXI_PADDLE_SHIFTER_CUSTOMER_SETTINGS_MENU";
        String UNIQUE_CORE_STEERING_WHEEL = "PNET_PROXI_UNIQUE_CORE_STEERING_WHEEL";
        String PROXI_TRSCM = "PNET_PROXI_TRSCM";
        String SIGNATURE_CSO = "PNET_PROXI_SIGNATURE_CSO";
        String CVPM = "PNET_PROXI_CVPM";
    }

    /**
     * Sting Constants for Can Architecture.
     */
    @StringDef({
            CanArchitectureString.ATL_LO,
            CanArchitectureString.ATL_MID,
            CanArchitectureString.ATL_HI,
            CanArchitectureString.P_NET
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface CanArchitectureString {
        String ATL_LO = "AtlLo";
        String ATL_MID = "AtlMi";
        String ATL_HI = "AtlHi";
        String P_NET = "PNet";
    }

    /**
     * Integer Constants for Can Architecture.
     */
    @IntDef({
            CanArchitecture.ATL_LO,
            CanArchitecture.ATL_MID,
            CanArchitecture.ATL_HI,
            CanArchitecture.P_NET
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface CanArchitecture {
        int ATL_LO = 0;
        int ATL_MID = 1;
        int ATL_HI = 2;
        int P_NET = 3;
    }

    /**
     * Integer Constants for Camera Gridlines
     */
    @IntDef({
            CameraGridlines.ABSENT,
            CameraGridlines.STATIC,
            CameraGridlines.DYNAMIC,
            CameraGridlines.STATICANDDYNAMIC
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface CameraGridlines {
        int ABSENT = 0;
        int STATIC = 1;
        int DYNAMIC = 2;
        int STATICANDDYNAMIC = 3;
    }

    /**
     * All Brand configurations.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface BrandConfiguration {
        int UNBRANDED = 0;
        int FIAT = 1;
        int LANCIA = 2;
        int ALFA_REMEO = 3;
        int FIAT_PROFESSIONAL = 4;
        int ABARTH = 5;
        int MASERATI = 6;
        int FERRARI = 7;
        int CHYSLER = 8;
        int DODGE = 9;
        int JEEP = 10;
        int RAM = 11;
        int SRT = 12;
        int PSA_CITROEN = 13;
        int PSA_PEUGEOT = 14;
        int FORD = 15;
    }


    /**
     * Feature availability.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface FeatureAvailability {
        int ABSENT = 0;
        int PRESENT = 1;
        int NOT_USED = 3;
    }

    /**
     * Me SDARS Presence.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface SdarsPresence {
        int ABSENT = 0;
    }

    /**
     * Feature availability.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface ExternalPortType {
        int ABSENT = 0;
        int AUX_ONLY = 1;
        int AUX_USB = 2;
        int AUX_USB_SD = 3;
        int AUX_USB_EXTRA_USB = 4;
        int AUXUSB_SD_EXTRAUSB = 5;
        int NOT_USED = 6;
        int SNA = 7;
    }

    /**
     * AutoOnDriverCustomerSettingsMenu.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface AutoOnDriverComfort {
        int FEATURE_12_OPTION = 1;
        int FEATURE_23_OPTION = 2;
    }

    /**
     * AutoOnDriverCustomerSettingsMenu.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface ForwardCollisionWarningCustomer {
        int FEATURE_1_2_OPTION = 1;
        int FEATURE_2_3_OPTION = 2;
    }

    /**
     * Body_Types
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface BodyTypes {
        int TYPE_ABSENT = 0;
        int TYPE_1 = 1;
        int TYPE_2 = 2;
        int TYPE_3 = 3;
        int TYPE_4 = 4;
        int TYPE_5 = 5;
        int TYPE_6 = 6;
        int TYPE_7 = 7;
    }


    /**
     * Pam Configuration availability
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface PamConfiguration {
        int PAM_ABSENT = 0;
        int REAR = 1;
        int FRONT_AND_REAR = 2;
    }

    @Retention(RetentionPolicy.SOURCE)
    public @interface PamConfigurationFeatureAvailability {
        int REAR = 0;
        int FRONT_AND_REAR = 1;
    }

    /**
     * Driver Drowsy Alert status.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface DriverDrowsyAlert {
        int IPCVP = 3;
        int VP = 1;
    }

    /**
     * Constants for Ecall variants.
     */
    @IntDef({
            ECallVariants.SOSBUTTON,
            ECallVariants.HELP,
    })
    /**
     * Constants for MarketAreaProxy.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface ECallVariants {
        int SOSBUTTON = 0;
        int HELP = 1;
    }

    /**
     * Constants for Ecall config.
     */
    @IntDef({
            ECallConfig.ABSENT,
            ECallConfig.HARDWIRED,
            ECallConfig.VIRTUAL,
            ECallConfig.TBMCALL,
    })
    /**
     * Constants for ECallConfig.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface ECallConfig {
        int ABSENT = 0;
        int HARDWIRED = 1;
        int VIRTUAL = 2;
        int TBMCALL = 3;
    }

    /**
     * USB availability.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface UsbAvailability {
        int ABSENT = 0;
        int USB_1 = 1;
        int USB_2 = 2;
        int USB_3 = 3;
        int USB_4 = 4;
        int USB_5 = 5;
        int USB_6 = 6;
        int USB_7 = 7;
    }

    /**
     * EolStatus
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface EolStatus {
        int NOT_EXECUTED = 0;
        int EXECUTED = 1;
    }

    /**
     * Vehicle line configuration.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface VehicleLineConfiguration {
        int TORO = 53;
        int STRADA = 102;
        int WL = 101;
        int F500BEV = 105;
        int UNKNOWN = -1;
    }

    /**
     * Vehicle line configuration.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface VehicleModel {
        String F500BEV = "500BEV";
        String WL = "G.Cherokee";
        String TORO = "Toro";
        String STRADA = "Strada";
        String UNKNOWN = "Unknown";
        String TOROMCA = "Toro MCA";
        String COMPASS = "Compass";
        String RENEGADE = "Renegade";
        String DUCATO = "250";
        String TIPO = "Tipo";
        String ARGOX = "363";
        String DUV = "598";
        String FASTBACK = "376";
        String PROMASTER = "637MCA";
        String DT = "DT";
        String D2_DJ = "DJ/D2";
        String DS = "DS";
        String RU = "RU";
    }

    /**
     * Climate Type
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface ClimateType {
        int ABSENT = 0;
        int MANUAL = 1;
        int AUTOMATIC = 2;
    }

    /**
     * Clima Zone
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface ClimaZone {
        int MONO_ZONE = 0;
        int ZONE_2 = 1;
        int ZONE_3 = 2;
        int ZONE_4 = 3;
    }

    /**
     * Heated Seats config
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface HeatedSeats {
        int ABSENT = 0;
        int FRONT_SEATS = 1;
        int FRONT_AND_REAR_SEATS = 2;
        int NOT_USED = 3;
    }

    /**
     * Cooled Seats config
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface CooledSeats {
        int ABSENT = 0;
        int FRONT_SEATS = 1;
        int FRONT_AND_REAR_SEATS = 2;
        int NOT_USED = 3;
    }

    /**
     * AutonomyLevel
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface AutonomyLevel {
        int LEVEL_1 = 0;
        int LEVEL_2 = 1;
        int LEVEL_3 = 2;
    }


    /**
     * HeatedSeat Level
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface HeatedSeatLevel {
        int LEVEL_1 = 0;
        int LEVEL_2 = 1;
        int LEVEL_3 = 2;
    }

    /**
     * CooledSeat Level
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface CooledSeatLevel {
        int NOT_USED = 0;
        int LEVEL_1 = 1;
        int LEVEL_2 = 2;
        int LEVEL_3 = 3;
    }

    /**
     * HeatedSteeringWheel Level
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface HeatedSteeringWheel {
        int NOT_USED = 0;
        int LEVEL_1 = 1;
        int LEVEL_2 = 2;
        int LEVEL_3 = 3;
    }

    /**
     * ForwardFacingCamera Level
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface ForwardFacingCamera {
        int NOT_USED = 0;
        int LEVEL_1 = 1;
        int LEVEL_2 = 2;
        int LEVEL_3 = 3;
    }

    /**
     * HeatedSteering wheel Level
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface HeatedSteeringWheelLevel {
        int NOT_USED = 0;
        int LEVEL_1 = 0;
        int LEVEL_2 = 1;
        int LEVEL_3 = 2;
    }

    /**
     * Model Year
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface ModelYear {
        int YEAR_2000 = 0;
        int YEAR_2001 = 1;
        int YEAR_2002 = 2;
        int YEAR_2003 = 3;
        int YEAR_2004 = 4;
        int YEAR_2005 = 5;
        int YEAR_2006 = 6;
        int YEAR_2007 = 7;
        int YEAR_2008 = 8;
        int YEAR_2009 = 9;
        int YEAR_2010 = 10;
        int YEAR_2011 = 11;
        int YEAR_2012 = 12;
        int YEAR_2013 = 13;
        int YEAR_2014 = 14;
        int YEAR_2015 = 15;
        int YEAR_2016 = 16;
        int YEAR_2017 = 17;
        int YEAR_2018 = 18;
        int YEAR_2019 = 19;
        int YEAR_2020 = 20;
        int YEAR_2021 = 21;
        int YEAR_2022 = 22;
        int YEAR_2023 = 23;
        int YEAR_2024 = 24;
        int YEAR_2025 = 25;
        int YEAR_2026 = 26;
        int YEAR_2027 = 27;
        int YEAR_2028 = 28;
        int YEAR_2029 = 29;
        int YEAR_2030 = 30;
        int YEAR_2099 = 99;
    }

    /**
     * Model Year
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface IntialYear {
        int INTIALYEAR_2000 = 2000;
        int INTIALYEAR_2001 = 2001;
        int INTIALYEAR_2002 = 2002;
        int INTIALYEAR_2003 = 2003;
        int INTIALYEAR_2004 = 2004;
        int INTIALYEAR_2005 = 2005;
        int INTIALYEAR_2006 = 2006;
        int INTIALYEAR_2007 = 2007;
        int INTIALYEAR_2008 = 2008;
        int INTIALYEAR_2009 = 2009;
        int INTIALYEAR_2010 = 2010;
        int INTIALYEAR_2011 = 2011;
        int INTIALYEAR_2012 = 2012;
        int INTIALYEAR_2013 = 2013;
        int INTIALYEAR_2014 = 2014;
        int INTIALYEAR_2015 = 2015;
        int INTIALYEAR_2016 = 2016;
        int INTIALYEAR_2017 = 2017;
        int INTIALYEAR_2018 = 2018;
        int INTIALYEAR_2019 = 2019;
        int INTIALYEAR_2020 = 2020;
        int INTIALYEAR_2021 = 2021;
        int INTIALYEAR_2022 = 2022;
        int INTIALYEAR_2023 = 2023;
        int INTIALYEAR_2024 = 2024;
        int INTIALYEAR_2025 = 2025;
        int INTIALYEAR_2026 = 2026;
        int INTIALYEAR_2027 = 2027;
        int INTIALYEAR_2028 = 2028;
        int INTIALYEAR_2029 = 2029;
        int INTIALYEAR_2030 = 2030;
        int INTIALYEAR_2099 = 2099;
    }

    /**
     * HalfTorqueSensibility Level
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface HalfTorqueSensibilityLevel {
        int LEVEL_1 = 0;
        int LEVEL_2 = 1;
        int LEVEL_3 = 2;
        int LEVE_4 = 3;
    }

    /**
     * LaneAssist Level
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface LaneAssistLevel {
        int NOT_PRESENT = 0;
        int LANE_DEPARTURE_WARING = 1;
        int LANE_DEPARTURE_WARING_AND_KEEP_ASSIST = 2;
        int ACTIVE_LANE_MANAGEMENT = 3;

    }

    /**
     * HalfHmiSettingsLevel Level
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface HalfHmiSettingsLevel {
        int LEVEL_1 = 0;
        int LEVEL_2 = 1;
        int LEVEL_3 = 2;
        int LEVEL_4 = 3;
    }

    /**
     * Feature Enable state.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface FeatureEnableState {
        int DISABLED = 0;
        int ENABLED = 1;
    }

    /**
     * Forward Collision Mitigation
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface ForwardCollisionMitigation {
        int ABSENT = 0;
        int FULL_SPEED_FCW_WITH_PEDESTRIAN_CYCLIST_EMERGENCY_BRAKING = 1;
        int FULL_SPEED_FCW_WITH_PEDESTRIAN_EMERGENCY_BRAKING = 2;
        int FULL_SPEED_FORWARD_COLLISION_WARNING_WITH_MITIGATION = 3;

    }

    @Retention(RetentionPolicy.SOURCE)
    public @interface CountryCode {
        int WORLD = 0;
        int AFGAHANISTAN = 1;
        int UNITED_STATES_OF_AMERICA = 2;
        int ALGERIA = 3;
        int CANADA = 4;
        int UNITED_KINGDOM = 5;
        int JAPAN = 6;
        int GERMANY = 7;
        int SWITZERLAND = 8;
        int MALAYSIA = 9;
        int AUSTRALIA = 10;
        int INDONESIA = 11;
        int ARUBA = 12;
        int VENEZUELA = 13;
        int MEXICO = 14;
        int BRAZIL = 15;
        int CHINA = 16;
        int EGYPT = 17;
        int BAHRAIN = 18;
        int BARBADOS_ISLANDS = 19;
        int BELARUS = 20;
        int BELGIUM = 21;
        int BELIZE = 22;
        int BENIN = 23;
        int BERMUDA = 24;
        int BOLIVIA = 25;
        int BOSNIA_HERZEGOVINA = 26;
        int BOTSWANA = 27;
        int AZERBAIJAN = 28;
        int BRITISH_INDIA_OCEAN = 29;
        int BRITISH_VIRGIN_ISLANDS = 30;
        int BRUNEI = 31;
        int BULGARIA = 32;
        int BURKINA_FASO = 33;
        int BURMA = 34;
        int BURUNDI = 35;
        int BHUTAN = 36;
        int CAMBODIA_KAMPUCHEA = 37;
        int CAMEROON = 38;
        int AMERICAN_SAMOA = 39;
        int CANARY_ISLANDS = 40;
        int CAPE_VERDE = 41;
        int CAYMAN_ISLANDS = 42;
        int CENTRAL_AFRICAN_REPUBLIC = 43;
        int CHAD = 44;
        int CHILE = 45;
        int AZORES = 46;
        int COLOMBIA = 47;
        int COMOROS = 48;
        int CONGO = 49;
        int COSTA_RICA = 50;
        int CROATIA = 51;
        int CUBA = 52;
        int CUETA = 53;
        int CYPRUS = 54;
        int CZECH_REPUBLIC = 55;
        int DENMARK = 56;
        int DOMINICA = 58;
        int DOMINICAN_REPUBLIC = 59;
        int ECUADOR = 60;
        int BAHAMAS = 61;
        int EL_SALVADOR = 62;
        int EQUATORIAL_GUINEA = 63;
        int ERITREA = 64;
        int ESTONIA = 65;
        int ETHOPIA = 66;
        int FAEROE_ISLANDS = 67;
        int FAUKLAND_ISLANDS = 68;
        int FIJI = 69;
        int FINLAND = 70;
        int FRANCE = 71;
        int FRENCH_GUIANA = 72;
        int FRENCH_POLYNESIA_TAHITI = 73;
        int GABON = 74;
        int GAMBIA = 75;
        int GEORGIA = 76;
        int ANGUILLA = 77;
        int GHANA = 78;
        int GIBRALTAR = 79;
        int GREECE = 80;
        int GREENLAND = 81;
        int GRENADA = 82;
        int GUADELOUPE = 83;
        int GUAM = 84;
        int GUATEMALA = 85;
        int GUINEA = 86;
        int GUINEA_BISSAU = 87;
        int GUYANA = 88;
        int HAITI = 89;
        int HONDURAS = 90;
        int HONG_KONG = 91;
        int HUNGARY = 92;
        int ICELAND = 93;
        int INDIA = 94;
        int ARMENIA = 95;
        int IRAN = 96;
        int IRAQ = 97;
        int IRELAND = 98;
        int ISRAEL = 99;
        int ITALY = 100;
        int IVORY_COAST = 101;
        int JAMACIA = 102;
        int ANGOLA = 103;
        int JORDAN = 104;
        int KAZAKSTAN = 105;
        int KENYA = 106;
        int KIRIBATI_GILBERT = 107;
        int KUWAIT = 108;
        int KYRGHYSTAN = 109;
        int LAOS = 110;
        int LATVIA = 111;
        int LEBANON = 112;
        int LESOTHO = 113;
        int LIBERIA = 114;
        int LIBYA = 115;
        int LITHUANIA = 116;
        int MACAO = 117;
        int MALAGASY_MADASGAR = 118;
        int MALAWI = 119;
        int ANTIGUA = 120;
        int MALDIVES = 121;
        int MALI = 122;
        int MALTA_GOZO = 123;
        int MARSHALL_ISLANDS = 124;
        int MARTINIQUE = 125;
        int MAURITANIA = 126;
        int MAURITIUS = 127;
        int MAYOTTE = 128;
        int AUSTRIA = 129;
        int MICRONESIA = 130;
        int MOLDOVA = 132;
        int MONACO = 133;
        int MONGOLIA = 134;
        int MOROCCO = 135;
        int MOZAMBIQUE = 136;
        int NAMBIA = 137;
        int NAURU = 138;
        int NEPAL = 139;
        int NETHERLANDS = 140;
        int NETHERLANDS_ANTILLES_CURACOA = 141;
        int NEW_CALEDONIA = 142;
        int NEW_ZEALAND = 143;
        int NICARAGUA = 144;
        int NIGER = 145;
        int NIGERIA = 146;
        int NORTH_KOREA = 147;
        int NORWAY = 148;
        int OMAN = 149;
        int PAKISTAN = 150;
        int PANAMA = 151;
        int PAPUA_NEW_GUINEA = 152;
        int PARAGUAY = 153;
        int PERU = 154;
        int PHILIPPINES = 155;
        int PITCAIRN_ISLANDS = 156;
        int POLAND = 157;
        int PORTUGAL = 158;
        int PUERTO_RICO = 159;
        int QATAR = 160;
        int ROMANIA = 161;
        int RUSSIA = 162;
        int RWANDA = 163;
        int SAO_TOME = 164;
        int SAUDI_ARABIA = 165;
        int SENEGAL = 166;
        int SERBIA = 167;
        int SEYCHELLES = 168;
        int SIERRA_LEONE = 169;
        int SINGAPORE = 170;
        int SLOVAKIA = 171;
        int SLOVENIA = 172;
        int SOLOMAN_ISLANDS = 173;
        int SOMALIA = 174;
        int SOUTH_AFRICA = 175;
        int SOUTH_KOREA = 176;
        int SPAIN = 177;
        int SRI_LANKA = 178;
        int ST_KITTS_AND_NEVIS = 179;
        int ST_LUCIA = 180;
        int ST_PIERRE_MIQUELON = 181;
        int ST_THOMAS_US_VIRGIN_ISLANDS = 182;
        int ST_VINCENT = 183;
        int SUDAN = 184;
        int SURINAME = 185;
        int SWAZILAND = 186;
        int SWEDEN = 187;
        int ANTARCTICA = 188;
        int SYRIA = 189;
        int TAIWAN = 190;
        int TAJIKISTAN = 191;
        int TANZANIA = 192;
        int THAILAND = 193;
        int TOGO = 194;
        int TONGA = 195;
        int TRINIDAD_TOBAGO = 196;
        int TUNISIA = 197;
        int TURKEY = 198;
        int TURKMENISTAN = 199;
        int TURKS_CAICAO_ISLAND = 200;
        int TUVALU = 201;
        int UGANDA = 202;
        int UKRAINE = 203;
        int UNITED_ARAB_EMIRATES = 204;
        int ANDORRA = 205;
        int ALBANIA = 206;
        int URUGUAY = 207;
        int UZBEKISTAN = 208;
        int VANUATU = 209;
        int VATICAN_CITY = 210;
        int ARGENTINA = 211;
        int VIETNAM = 212;
        int WALLIS_FUTUNA = 213;
        int WESTERN_SAMOA = 214;
        int YEMEN = 215;
        int ZAIRE = 217;
        int ZAMBIA = 218;
        int ZIMBABWE = 219;
        int LUXEMBOURG = 220;
        int REUNION = 221;
        int LIECHTENSTEIN = 222;
        int MACEDONIA = 223;
        int MONTENEGRO = 224;
        int MADAGASCAR = 225;
        int REPUBLIC_SOUTH_SUDAN = 226;
        int BANGLADESH = 227;
    }

    /**
     * Feature Enable state.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface HybridType {
        int OTHERS = 0;
        int BATTERY_ELECTRIC_VEHICLE = 1;
    }

    /**
     * Trip availability.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface TripAvailability {
        int INVALID = 0;
        int PARTICULAR_LAYOUT = 1;
        int BASE_DISPLAY = 2;
        int OTHER_BASE_DISPLAY = 3;
        int BASE_DISPLAY_RENEGADE = 4;
        int OTHER_BASE_DISPLAY_RENEGADE = 5;
        int BASE_DISPLAY_ARGOX = 6;
        int OTHER_BASE_DISPLAY_ARGOX = 7;
    }

    /**
     * Trip availability.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface AntennaType {
        int PASSIVE_PRIMARY_AND_NO_SECONDARY_ANTENNA = 0;
        int ACTIVE_PRIMARY_AND_NO_SECONDARY_ANTENNA = 1;
        int ACTIVE_PRIMARY_AND_ACTIVE_SECONDARY_ANTENNA = 2;
        int PASSIVE_PRIMARY_AND_ACTIVE_SECONDARY_ANTENNA = 3;
    }

    /**
     * Fuel Type.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface FuelType {
        int INVALID = 0;
        int GASOLINE = 1;
        int DIESEL = 2;
        int CNG = 3;
        int GPL = 4;
        int ELECTRIC = 5;
        int HYBRID = 6;
        int FLEX = 7;
    }

    /**
     * Cluster Display Type.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface ClusterDisplayType {
        int NO_DISPLAY_AVAILABLE = 0;
        int BASE_DISPLAY = 1;
        int MEDIUM_DISPLAY = 2;
        int HIGH_DISPALY = 3;
        int TFT_B_W_DISPLAY = 4;
        int TFT_COLOR_DISPLAY = 5;
    }

    /**
     * Projection Mode Selection.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface ProjectionModeSelection {
        int CARPLAY_ANDROID_AUTO = 0;
        int CARPLAY_ONLY = 1;
        int ANDROID_AUTO_ONLY = 2;
        int CARLIFE_ONLY = 4;
        int CARLIFE_CARPLAY = 5;
        int CARLIFE_ANDROID_AUTO = 6;
        int CARLIFE_ANDROID_AUTO_CARPLAY = 7;
        int NOT_USED = 8;
    }
    /**
     * ENGINE TYPE.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface EngineType {
        int TYPE_6 = 6;
        int TYPE_10 = 10;
    }
    /**
     * Constants for MarketAreaProxy.
     */
    @IntDef({
            MarketAreaProxy.NAFTA,
            MarketAreaProxy.LATAM,
            MarketAreaProxy.EMEA,
            MarketAreaProxy.APAC,
    })

    /**
     * Constants for MarketAreaProxy.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface MarketAreaProxy {

        int NAFTA = 0;
        int EMEA = 1;
        int LATAM = 2;
        int APAC = 3;
    }


    /**
     * Constants for Ecall variants.
     */
    @IntDef({
            ECallVariants.SOSBUTTON,
            ECallVariants.HELP,

    })




    /**
     * Constants for Geographical Region.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface GeographicalRegion {

        int NA = 0;
        int C_AMERICA = 1;
        int N_AMERICA = 2;
        int S_AMERICA = 3;
        int CARIBBEAN = 4;
        int EUROPE = 5;
        int AFRICA = 6;
        int MIDDLE_EAST = 7;
        int INDIA = 8;
        int C_ASIA = 9;
        int SE_ASIA = 10;
        int CHINA = 11;
        int JAPAN = 12;
        int KOREA = 13;
        int OCEANIA = 14;
        int ANTARTICA = 15;
    }

    /**
     * Constants for Radio Tuner Configuration.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface RadioTunerConfiguration {
        int EUROPE = 0;
        int N_AMERICA = 1;
        int S_AMERICA = 2;
        int AUSTRALIA = 3;
        int ROW = 4;
        int JAPAN = 5;
        int CHINA = 6;
        int SOUTH_KOREA = 7;
        int BRAZIL = 8;
        int BOLIVIA = 9;
        int UAE = 100;
        int SAUDI_ARABIA = 101;
    }

    /**
     * GDPR Countries
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface GdprCountries {
        int UNITED_KINGDOM = 5;
        int GERMANY = 7;
        int SWITZERLAND = 8;
        int BELGIUM = 21;
        int BULGARIA = 32;
        int CANARY_ISLANDS = 40;
        int AZORES = 46;
        int CROATIA = 51;
        int CYPRUS = 54;
        int CZECH_REPUBLIC = 55;
        int DENMARK = 56;
        int ESTONIA = 65;
        int FINLAND = 70;
        int FRANCE = 71;
        int FRENCH_GUIANA = 72;
        int GREECE = 80;
        int GUADELOUPE = 83;
        int HUNGARY = 92;
        int ICELAND = 93;
        int IRELAND = 98;
        int ITALY = 100;
        int LATVIA = 111;
        int LITHUANIA = 116;
        int MALTA_GOZO = 123;
        int MARTINIQUE = 125;
        int MAYOTTE = 128;
        int AUSTRIA = 129;
        int NETHERLANDS = 140;
        int NORWAY = 148;
        int POLAND = 157;
        int PORTUGAL = 158;
        int ROMANIA = 161;
        int SLOVAKIA = 171;
        int SLOVENIA = 172;
        int SPAIN = 177;
        int SWEDEN = 187;
        int LUXEMBOURG = 220;
        int REUNION = 221;
        int LIECHTENSTEIN = 222;
        int BRAZIL = 15;
    }

    /**
     * Constants for camera.
     */
    @IntDef({
            CameraConstants.NOT_SET,
            CameraConstants.SET,
            CameraConstants.DIGITAL,
    })

    /**
     * Constants for camera.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface CameraConstants {
        int NOT_SET = 0;
        int SET = 1;
        int DIGITAL = 2;
    }

    /**
     * Constants for FOA Types.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface FoaTypes {
        int TYPE_ONE = 1;
        int TYPE_TWO = 2;
        int TYPE_THREE = 3;
    }

    /**
     * Constants for DIGITAL RVC.
     */
    @IntDef({
            RvcConstants.ANALOG,
            RvcConstants.DIGITAL,
    })


    /**
     * Constants for Digital RVC.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface RvcConstants {
        int ANALOG = 0;
        int DIGITAL = 1;
    }

    /**
     * Constants for Rear Camera.
     */
    @IntDef({
            RearCameraConstants.NONE,
            RearCameraConstants.REAR_ONLY,
            RearCameraConstants.MIRROR_ONLY,
            RearCameraConstants.BOTH,
    })
    /**
     * Constants for Rear camera.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface RearCameraConstants {
        int NONE = 0;
        int REAR_ONLY = 1;
        int MIRROR_ONLY = 2;
        int BOTH = 3;
    }

    /**
     * Constants for Rear Camera.
     */
    @IntDef({
            HvacConstants.SINGLE_ZONE_MTC,
            HvacConstants.SINGLE_ZONE_MTC_REAR,
            HvacConstants.SINGLE_ZONE_ATC,
            HvacConstants.DUAL_ZONE_MTC,
            HvacConstants.DUAL_ZONE_ATC,
            HvacConstants.DUAL_ZONE_ATC_REAR,
            HvacConstants.DUAL_ZONE_MTC_REAR,
            HvacConstants.SNA,
    })
    /**
     * Constants for camera.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface HvacConstants {
        int SINGLE_ZONE_MTC = 0;
        int SINGLE_ZONE_MTC_REAR = 1;
        int SINGLE_ZONE_ATC = 2;
        int DUAL_ZONE_MTC = 3;
        int DUAL_ZONE_ATC = 4;
        int DUAL_ZONE_ATC_REAR = 5;
        int DUAL_ZONE_MTC_REAR = 6;
        int SNA = 7;
    }

    /**
     * Feature availability.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface AuxSwitchType {
        int ABSENT = 0;
        int TYPE_1 = 1;
        int TYPE_2 = 2;
    }
    /**
     * Feature availability.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface UtilityLighting {
        int ABSENT = 0;
        int TYPE_1 = 1;
        int TYPE_2 = 2;
        int TYPE_3 = 3;
    }
    /**

     * Feature availability.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface TrailerLightCheck {
        int ABSENT = 0;
        int TYPE_1 = 1;
        int TYPE_2 = 2;
        int TYPE_3 = 3;
    }
    /**
     * Constants for RearViewCameraType .
     */
    @IntDef({
            RearViewCameraType.ANALOGIC,
            RearViewCameraType.DIGITAL,
    })

    /**
     * Constants for RearViewCameraType.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface RearViewCameraType {
        int ANALOGIC = 0;
        int DIGITAL = 1;
    }
}