/**
 * @file       SystemSettingServiceConstant.java
 * @brief      SysInterfaceConstant contains ids for vehicle settings
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sarita
 */

package com.mitsubishielectric.ahu.lib.systemsettingserviceinterface;

import androidx.annotation.IntDef;
import androidx.annotation.StringDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * @brief  SysInterfaceConstant contains ids for vehicle settings.
 */
public class SysInterfaceConstant {

    /**
     * Constant to denote System Settings package name.
     */
    public static final String SYSTEM_SETTINGS_SERVICE_PACKAGE_NAME =
            "com.mitsubishielectric.ahu.appservice.systemsettingservice";

    /**
     * Constant to denote System Settings class name.
     */
    public static final String SYSTEM_SETTINGS_SERVICE_CLASS_NAME = ".SystemSettingService";

    /**
     * Constant to set value 12 hours.
     */
    public static final int TWELVE_HOURS_VALUE = 12;

    /**
     * Constant to denote initial int value.
     */
    public static final int INITIAL_VALUE = 0;

    /**
     * Constant to denote invalid int value.
     */
    public static final int INVALID_VALUE = -1;

    /**
     * Constant to set value to initial index.
     */
    public static final int DEFAULT_SETTING_VALUE_INDEX_FIRST = 0;

    /**
     * Constant to set value to second index.
     */
    public static final int DEFAULT_SETTING_VALUE_INDEX_SECOND = 1;

    /**
     * Constant to set value to third index.
     */
    public static final int DEFAULT_SETTING_VALUE_INDEX_THIRD = 2;

    /**
     * Constant to set value to fourth index.
     */
    public static final int DEFAULT_SETTING_VALUE_INDEX_FOURTH = 3;

    /**
     * Constant to set value 24 hours.
     */
    public static final String TWENTY_FOUR_HOURS = "24";

    /**
     * Constant to set value 12 hours.
     */
    public static final String TWELVE_HOURS = "12";

    /**
     * Constant to set true to radio button.
     */
    public static final int DEFAULT_SETTING_VALUE_TRUE = 1;

    /**
     * Constant to hold phone status false.
     */
    public static final int DEFAULT_PHONE_VALUE_FALSE = 0;

    /**
     * Constant to hold phone status true.
     */
    public static final int DEFAULT_PHONE_VALUE_TRUE = 1;

    /**
     * Constant to define true value.
     */
    public static final boolean DEFAULT_BOOLEAN_TRUE = true;


    /**
     * Constant for Trusted credential start index
     */
    public static final int TRUSTED_CREDENTIAL_START_INDEX = 5000;

    /**
     * Constant for binder type
     */
    public static final String BINDER_TYPE = "binderType";

    /**
     * Constant for preference
     */
    public static final String SYSTEM_SETTINGS = "system_setting";

    /**
     * Constant for theme mode preference
     */
    public static final String THEME_MODE = "theme_mode";


    /**
     * @brief Ids for vehicle settings features
     */
    @IntDef({

            Kind.SETTINGS_SNA,
            Kind.MAIN_SETTINGS,
            Kind.UNITS,
            Kind.UNITS_DISTANCE,
            Kind.UNITS_TEMPERATURE,
            Kind.UNITS_SPEED,
            Kind.UNITS_PRESSURE,
            Kind.UNITS_TORQUE,
            Kind.UNITS_FUEL_CONSUMPTION,
            Kind.UNITS_POWER,

            Kind.LIGHTS,
            Kind.LIGHT_CORNERING_LIGHTS,
            Kind.LIGHT_HEADLIGHT_SENSITIVITY,
            Kind.LIGHT_HEADLIGHT_OFF_DELAY,
            Kind.LIGHT_GREETING_LIGHTS,
            Kind.LIGHT_AUTO_DIM_HIGH_BEAMS,
            Kind.LIGHT_ADAPTIVE_FRONT_LIGHTS,
            Kind.LIGHT_DAYTIME_RUNNING_LIGHTS,
            Kind.LIGHT_INTERIOR_AMBIENT_LIGHTING,
            Kind.LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH,
            Kind.LIGHT_HEADLIGHTS_WITH_WIPERS,
            Kind.LIGHT_STEERING_DIRECTED_LIGHTS,
            Kind.LIGHT_HEADLIGHT_DIP,
            Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK,
            Kind.LIGHT_FLASH_LIGHTS_WITH_SLIDING_DOOR,
            Kind.LIGHT_REAR_GUIDANCE_CARGO_LIGHTS,

            Kind.TRAILER_SURROUND_CAMERA,
            Kind.TRAILER_LENGTH,
            Kind.TRAILER_WIDTH,
            Kind.TRAILER_CAMERA_HEIGHT,
            Kind.TRAILER_TYPE,
            Kind.TRAILER_TYPE_CONVENTIONAL,
            Kind.TRAILER_TYPE_GOOSENECK_FIFTH_WHEEL,

            Kind.MIRRORS,
            Kind.MIRROR_RAIN_SENSOR,
            Kind.MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE,
            Kind.MIRROR_AUTO_FOLDING_SIDE_MIRRORS,
            Kind.MIRROR_HEADLIGHTS_WITH_WIPERS,

            Kind.TRAILER_REVERSE_GUIDANCE,
            Kind.THEME_MODE_CHANGE_REQUEST,
            Kind.LAST_THEME_MODE_VALUE,

            Kind.DOORS_AND_LOCK,
            Kind.DOORS_SOUND_HORN_WITH_LOCK,
            Kind.DOORS_AUTO_UNLOCK_ON_EXIT,
            Kind.DOORS_AUTO_DOOR_LOCKS,
            Kind.DOORS_FLASH_LIGHTS_WITH_LOCK,
            Kind.DOORS_SOUND_HORN_WITH_REMOTE_START,
            Kind.DOORS_PASSIVE_ENTRY,
            Kind.DOORS_REMOTE_DOOR_UNLOCK,
            Kind.DOORS_FIRST_PRESS_OF_KEY_FOB_UNLOCKS,
            Kind.DOORS_PASSIVE_ENTRY_UNLOCK,
            Kind.DOORS_PERSONAL_SETTINGS_LINKED_TO_KEY_FOB,
            Kind.DOORS_POWER_LIFT_GATE_ALERT,
            Kind.DOORS_SLIDING_DOOR_ALERT,
            Kind.DOORS_FLASH_LIGHTS_WITH_SLIDING_DOOR,
            Kind.DOORS_HANDS_FREE_POWER_LIFT_GATE,
            Kind.DOORS_HANDS_FREE_POWER_SLIDING_DOOR,

            Kind.SUSPENSION,
            Kind.SUSPENSION_SOUND_HORN_WITH_LOWER,
            Kind.SUSPENSION_FLASH_LIGHTS_WITH_LOWER,
            Kind.SUSPENSION_AUTO_ENTRY_OR_EXIT_SUSPENSION,
            Kind.SUSPENSION_DISPLAY_SUSPENSION_MESSAGES,
            Kind.SUSPENSION_AERO_MODE,
            Kind.SUSPENSION_TIRE_JACK_MODE,
            Kind.SUSPENSION_AUXILIARY_MODE,
            Kind.SUSPENSION_TRANSPORT_MODE,
            Kind.SUSPENSION_WHEEL_ALIGNMENT,

            Kind.KEY_OFF_OPTIONS,
            Kind.KEY_OFF_OPTIONS_EASY_EXIT_SEAT,
            Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY,
            Kind.KEY_OFF_OPTIONS_DOORS_ON_KEY_OFF_POWER_DELAY,
            Kind.KEY_OFF_OPTIONS_DOORS_OFF_KEY_OFF_POWER_DELAY,
            Kind.KEY_OFF_OPTIONS_RADIO_OFF_DELAY,
            Kind.KEY_OFF_OPTIONS_RADIO_OFF_WITH_DOOR,
            Kind.KEY_OFF_OPTIONS_WINDOWS_WITH_KEY_FOB,
            Kind.KEY_OFF_OPTIONS_HEAD_LIGHT_OFF_DELAY,
            Kind.KEY_OFF_OPTIONS_AUTO_ENTRY_EXIT_SUSPENSION,

            Kind.DNA_MESSAGE_MAIN,
            Kind.DNA_MESSAGE,

            Kind.SAFETY_AND_ASSISTANCE,
            Kind.SAFETY_SIDE_DISTANCE_WARNING,
            Kind.SAFETY_BLIND_SPOT_ALERT,
            Kind.SAFETY_LANE_SENSE_WARNING,
            Kind.SAFETY_LANE_SENSE_STRENGTH,
            Kind.SAFETY_CHIME_VOLUME,
            Kind.SAFETY_AUTOMATIC_EMERGENCY_BRAKING,
            Kind.SAFETY_TRAFFIC_SIGN_ASSIST,
            Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING,
            Kind.SAFETY_NEW_SPEED_ZONE_INDICATION,
            Kind.SAFETY_INTELLIGENT_SPEED_LIMITER,
            Kind.SAFETY_ACTIVE_LANE_MANAGEMENT,
            Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT,
            Kind.SAFETY_POST_COLLISION_BRAKING,
            Kind.SAFETY_ELECTRIC_POWER_STEERING_DEFAULT,
            Kind.SAFETY_PADDLE_SHIFTERS,
            Kind.SAFETY_POWER_SIDE_STEP,
            Kind.SAFETY_HILL_START_ASSIST,
            Kind.SAFETY_TIRE_FILL_ASSIST,

            Kind.RESET,
            Kind.RESET_APP_DRAWER_TO_DEFAULT_ORDER,
            Kind.RESET_RESTORE_APPS,
            Kind.RESET_RESTORE_SETTINGS_TO_DEFAULT_USER_ACTION,
            Kind.RESET_RESTORE_SETTINGS_TO_DEFAULT,
            Kind.RESET_CLEAR_PERSONAL_DATA,
            Kind.RESET_CLEAR_PERSONAL_DATA_USER_ACTION,
            Kind.RESET_MODEM_RESET,
            Kind.RESET_WIFI_PASSWORD_PROJECTION,


            Kind.KEY_SENSE,
            Kind.KEYSENSE_AUTOMATIC_EMERGENCY_BRAKING,
            Kind.KEYSENSE_BLIND_SPOT_ALERT,
            Kind.KEYSENSE_MAXIMUM_VEHICLE_SPEED,
            Kind.KEYSENSE_START_UP_FUEL_LEVEL_MESSAGE,
            Kind.KEYSENSE_EARLIER_LOW_FUEL_ALERT,
            Kind.KEYSENSE_FORWARD_COLLISION_WARNING,
            Kind.KEYSENSE_FORWARD_COLLISION_SENSITIVITY,
            Kind.KEYSENSE_FORWARD_COLLISION_WARNING_ACTIVE_BREAKING,

            Kind.LANGUAGE,

            Kind.NUMBER_OF_AXLES,
            Kind.NUMBER_OF_TIRES,
            Kind.SET_NUMBER_OF_AXLES,
            Kind.SET_NUMBER_OF_TIRES,
            Kind.DISPLAY,
            Kind.DISPLAY_MODE,
            Kind.DISPLAY_BRIGHTNESS_HEADLIGHTS_ON,
            Kind.DISPLAY_BRIGHTNESS_HEADLIGHTS_OFF,
            Kind.DISPLAY_SET_THEME,
            Kind.THEME_MODE,
            Kind.DISPLAY_UNITS,
            Kind.TOUCH_SCREEN_BEEP,
            Kind.SHOW_MAIN_CATEGORY_BAR_LABELS,
            Kind.SYSTEM_TEXT_SIZE,
            Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER,
            Kind.PHONE_POP_UPS_DISPLAY_IN_CLUSTER,
            Kind.READY_TO_DRIVE_POP_UP,
            Kind.DISPLAY_SELEC_TERRAIN_THEME,
            Kind.DISPLAY_SELEC_TRACK_THEME,
            Kind.DISPLAY_JEEP_1,
            Kind.DISPLAY_JEEP_2,
            Kind.DISPLAY_JEEP_3,
            Kind.DISPLAY_JEEP_4,
            Kind.DISPLAY_FIAT_1,
            Kind.DISPLAY_FIAT_2,
            Kind.DISPLAY_FIAT_3,
            Kind.DISPLAY_FIAT_4,
            Kind.DISPLAY_PHONE_REPETITION,
            Kind.DISPLAY_NAV_TURN_BY_TURN,
            Kind.NAVIGATION_REPETITION,
            Kind.DISPLAY_AUTOSHOW_OFF,

            Kind.CLOCK_AND_DATE,
            Kind.SYNC_TIME_WITH_GPS,
            Kind.SET_TIME_HOURS,
            Kind.SET_TIME_MINUTES,
            Kind.TIME_FORMAT,
            Kind.SHOW_TIME_IN_STATUS_BAR,
            Kind.SET_DATE,
            Kind.SET_DATE_DAY,
            Kind.SET_DATE_MONTH,
            Kind.SET_DATE_YEAR,
            Kind.DATE_DD_MM_YY,
            Kind.DATE_MM_DD_YY,
            Kind.DATE_YY_MM_DD,
            Kind.TIME_CONVERSION,
            Kind.FORMAT_12_24,
            Kind.SHOW_TIME_DURING_SCREEN_OFF,
            Kind.SHOW_TIME_AND_DATE_DURING_SCREEN_OFF,

            Kind.ACCESSIBILITY_SETTINGS,
            Kind.VIDEO_BUTTON_PLAYBACK,

            Kind.GEOLOCATION,

            Kind.SOFTWARE_UPDATES,
            Kind.SOFTWARE_DOWNLOADS_OVER_WIFI,

            Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT,
            Kind.ACTIVE_LANE_MANAGEMENT_LANE_SENSITIVITY,
            Kind.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH,
            Kind.ACTIVE_LANE_MANAGEMENT_STEERING_ASSIST_STRENGTH,

            Kind.AUTOMATIC_EMERGENCY_BRAKING_FORWORD_COLLISION_WARNING,
            Kind.AUTOMATIC_EMERGENCY_BRAKING_FORWORD_COLLISION_SENSITIVITY,
            Kind.AUTOMATIC_EMERGENCY_FORWORD_COLLISION_WARNING_ACTIVE_BREAKING,
            Kind.AUTOMATIC_EMERGENCY_BRAKING_ACTIVE_BRAKING,

            Kind.BRAKES,
            Kind.BRAKES_HOLD_N_GO,
            Kind.BRAKES_AUTO_PARK_BRAKE,
            Kind.BRAKES_BRAKE_SERVICE,

            Kind.NOTIFICATION,
            Kind.NOTIFICATION_SOUND,
            Kind.NOTIFICATION_APP_DRAWER_FAVORITING_POPUPS,
            Kind.NOTIFICATION_APP_DRAWER_UNFAVORITING_POPUPS,
            Kind.NOTIFICATION_NEW_TEXT_MSG_POPUP,
            Kind.NOTIFICATION_MISSED_CALLS_MESSAGE,
            Kind.NOTIFICATION_NAVIGATION_POPUP,
            Kind.NOTIFICATION_TOUCH_KEY_SCREEN_EVENT,
            Kind.ENGINEERING_MODE,

            Kind.SET_UP_ALL_TIRES,
            Kind.REPLACE_SINGLE_TIRE,
            Kind.SET_TARGET_TIRE_PRESSURE,
            Kind.DELETE_TIRE_SETTINGS,

            Kind.EXTERNAL_TEMP,

            Kind.PAM_ALERT_MODE,
            Kind.PAM_ALERT_FRONT_VOLUME,
            Kind.PAM_ALERT_REAR_VOLUME,
            Kind.RADIO_SET_UP,
            Kind.RADIO_SET_UP_AVAILABILITY,
            Kind.RADIO_TRAFFIC_ANNOUNCEMENT_REQ,
            Kind.RADIO_DAB_ANNOUNCEMENT_REQ,
            Kind.RADIO_DAB_ANNOUNCEMENT_CATEGORIES,
            Kind.RADIO_ALTERNATIVE_FREQUENCY_REQ,
            Kind.RADIO_REGIONAL_REQ,
            Kind.RADIO_DAB_ALARM_REQ,
            Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_REQ,
            Kind.RADIO_DAB_FINANCIAL_REPORT_REQ,
            Kind.RADIO_DAB_NEWS_FLASH_REQ,
            Kind.RADIO_DAB_PROGRAM_INFORMATION_REQ,
            Kind.RADIO_DAB_SPECIAL_EVENT_REQ,
            Kind.RADIO_DAB_TRANSPORT_FLASH_REQ,
            Kind.RADIO_DAB_SPORT_REPORT_REQ,
            Kind.RADIO_DAB_WARNING_ANNOUNCEMENT_REQ,
            Kind.RADIO_DAB_WEATHER_FLASH_REQ,
            Kind.RADIO_DAB_SELECT_ALL_REQ,
            Kind.RADIO_DAB_ROAD_TRAFFIC_FLASH_REQ,
            Kind.RADIO_EMERGENCY_ALARM_REQ,
            Kind.RADIO_DAB_SLIDESHOW_REQ,

            Kind.RADIO_TRAFFIC_ANNOUNCEMENT_RES,
            Kind.RADIO_DAB_ANNOUNCEMENT_RES,
            Kind.RADIO_ALTERNATIVE_FREQUENCY_RES,
            Kind.RADIO_REGIONAL_RES,
            Kind.RADIO_DAB_ALARM_RES,
            Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_RES,
            Kind.RADIO_DAB_FINANCIAL_REPORT_RES,
            Kind.RADIO_DAB_NEWS_FLASH_RES,
            Kind.RADIO_DAB_PROGRAM_INFORMATION_RES,
            Kind.RADIO_DAB_SPECIAL_EVENT_RES,
            Kind.RADIO_DAB_TRANSPORT_FLASH_RES,
            Kind.RADIO_DAB_SPORT_REPORT_RES,
            Kind.RADIO_DAB_WARNING_ANNOUNCEMENT_RES,
            Kind.RADIO_DAB_WEATHER_FLASH_RES,
            Kind.RADIO_DAB_SELECT_ALL_RES,
            Kind.RADIO_DAB_ROAD_TRAFFIC_FLASH_RES,
            Kind.RADIO_EMERGENCY_ALARM_RES,
            Kind.RADIO_DAB_SLIDESHOW_RES,

            Kind.RADIO_TRAFFIC_ANNOUNCEMENT_AVAILABILITY,
            Kind.RADIO_DAB_ANNOUNCEMENT_AVAILABILITY,
            Kind.RADIO_ALTERNATIVE_FREQUENCY_AVAILABILITY,
            Kind.RADIO_REGIONAL_AVAILABILITY,
            Kind.RADIO_DAB_ALARM_AVAILABILITY,
            Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_AVAILABILITY,
            Kind.RADIO_DAB_FINANCIAL_REPORT_AVAILABILITY,
            Kind.RADIO_DAB_NEWS_FLASH_AVAILABILITY,
            Kind.RADIO_DAB_PROGRAM_INFORMATION_AVAILABILITY,
            Kind.RADIO_DAB_SPECIAL_EVENT_AVAILABILITY,
            Kind.RADIO_DAB_TRANSPORT_FLASH_AVAILABILITY,
            Kind.RADIO_DAB_SPORT_REPORT_AVAILABILITY,
            Kind.RADIO_DAB_WARNING_ANNOUNCEMENT_AVAILABILITY,
            Kind.RADIO_DAB_WEATHER_FLASH_AVAILABILITY,
            Kind.RADIO_DAB_ROAD_TRAFFIC_FLASH_AVAILABILITY,
            Kind.RADIO_EMERGENCY_ALARM_AVAILABILITY,
            Kind.RADIO_DAB_SLIDESHOW_AVAILABILITY,

            Kind.RESET_POPUP_CANCEL,

            Kind.SYSTEM_INFORMATION,
            Kind.SYSTEM_ENCRYPTION_AND_CREDENTIALS,
            Kind.SYSTEM_OPENING_LINKS,
            Kind.SYSTEM_VERSION_INFO,
            Kind.SYSTEM_LICENSE_INFO,
            Kind.SYSTEM_FCC_ID,
            Kind.ENCRYPT_IMPORT_CREDENTIALS,
            Kind.ENCRYPT_VIEW_MODIFY_CREDENTIALS,
            Kind.ENCRYPT_STORAGE_TYPE,
            Kind.ENCRYPT_TRUSTED_CREDENTIALS,
            Kind.ENCRYPT_ENCRYPT_DEVICE,
            Kind.VERSION_BUILD_NUMBER,
            Kind.VERSION_ANDROID_VERSION,
            Kind.VERSION_SECURITY_PATCH_LEVEL,
            Kind.VERSION_KERNEL_VERSION,
            Kind.VERSION_DEVICE_MODEL,
            Kind.RESET_FACTORY_RESET,
            Kind.LICENSE_INFO_THIRD_PARTY_LICENSES,
            Kind.LICENSE_INFO_SYSTEM_WEBVIEW_LICENSES,
            Kind.ENCRYPT_TRUSTED_CREDENTIALS_SYSTEM,
            Kind.ENCRYPT_TRUSTED_CREDENTIALS_USER,
            Kind.OPENING_LINKS_INSTANT_APPS,
            Kind.OPENING_LINKS_INSTALLED_APPS,
            Kind.DEVELOPER_OPTIONS,
            Kind.SAM_STATUS,
            Kind.DEV_OPTION_AVAILABILITY,
            Kind.PHONE_REPETITION,
            Kind.SET_TIME_SECONDS,
            Kind.DATE_TIME_OFFSET,
            Kind.DATE_TIME_OFFSET_INITIAL,
            Kind.DATE_TIME_OFFSET_MANUAL,
            Kind.MANUAL_TIME_SET,
            Kind.SIRIUS_XM_ACCOUNT_PROFILE_SETTINGS,
            Kind.CURRENT_TIME_DATE,
            Kind.CURRENT_TIME_HOUR,
            Kind.CURRENT_TIME_MINUTE,
            Kind.CURRENT_TIME_YEAR,
            Kind.CURRENT_TIME_MONTH,
            Kind.CURRENT_TIME_SECONDS,
            Kind.CURRENT_TIME_MILLI_SECONDS,
            Kind.RTC_TIME_DATE,
            Kind.RTC_TIME_HOUR,
            Kind.RTC_TIME_MINUTE,
            Kind.RTC_TIME_YEAR,
            Kind.RTC_TIME_MONTH,
            Kind.RTC_TIME_SECONDS,

            Kind.VOLUME_RINGTONE,

            Kind.UNITS_ACK,
            Kind.UNITS_DISTANCE_ACK,
            Kind.UNITS_TEMPERATURE_ACK,
            Kind.UNITS_SPEED_ACK,
            Kind.UNITS_PRESSURE_ACK,
            Kind.UNITS_TORQUE_ACK,
            Kind.UNITS_FUEL_CONSUMPTION_ACK,
            Kind.UNITS_POWER_ACK,
            Kind.LIGHTS_ACK,
            Kind.LIGHT_CORNERING_LIGHTS_ACK,
            Kind.LIGHT_HEADLIGHT_SENSITIVITY_ACK,
            Kind.LIGHT_HEADLIGHT_OFF_DELAY_ACK,
            Kind.LIGHT_GREETING_LIGHTS_ACK,
            Kind.LIGHT_AUTO_DIM_HIGH_BEAMS_ACK,
            Kind.LIGHT_DAYTIME_RUNNING_LIGHTS_ACK,
            Kind.LIGHT_INTERIOR_AMBIENT_LIGHTING_ACK,
            Kind.LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH_ACK,
            Kind.LIGHT_HEADLIGHTS_WITH_WIPERS_ACK,
            Kind.LIGHT_STEERING_DIRECTED_LIGHTS_ACK,
            Kind.LIGHT_HEADLIGHT_DIP_ACK,
            Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK_ACK,
            Kind.LIGHT_FLASH_LIGHTS_WITH_SLIDING_DOOR_ACK,
            Kind.LIGHT_REAR_GUIDANCE_CARGO_LIGHTS_ACK,
            Kind.MIRRORS_ACK,
            Kind.MIRROR_RAIN_SENSOR_ACK,
            Kind.MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE_ACK,
            Kind.MIRROR_AUTO_FOLDING_SIDE_MIRRORS_ACK,
            Kind.MIRROR_HEADLIGHTS_WITH_WIPERS_ACK,
            Kind.TRAILER_REVERSE_GUIDANCE_ACK,
            Kind.DOORS_AND_LOCK_ACK,
            Kind.DOORS_SOUND_HORN_WITH_LOCK_ACK,
            Kind.DOORS_AUTO_UNLOCK_ON_EXIT_ACK,
            Kind.DOORS_AUTO_DOOR_LOCKS_ACK,
            Kind.DOORS_FLASH_LIGHTS_WITH_LOCK_ACK,
            Kind.DOORS_SOUND_HORN_WITH_REMOTE_START_ACK,
            Kind.DOORS_PASSIVE_ENTRY_ACK,
            Kind.DOORS_REMOTE_DOOR_UNLOCK_ACK,
            Kind.DOORS_FIRST_PRESS_OF_KEY_FOB_UNLOCKS_ACK,
            Kind.DOORS_PASSIVE_ENTRY_UNLOCK_ACK,
            Kind.DOORS_PERSONAL_SETTINGS_LINKED_TO_KEY_FOB_ACK,
            Kind.DOORS_POWER_LIFT_GATE_ALERT_ACK,
            Kind.DOORS_SLIDING_DOOR_ALERT_ACK,
            Kind.DOORS_FLASH_LIGHTS_WITH_SLIDING_DOOR_ACK,
            Kind.DOORS_HANDS_FREE_POWER_LIFT_GATE_ACK,
            Kind.DOORS_HANDS_FREE_POWER_SLIDING_DOOR_ACK,
            Kind.SUSPENSION_ACK,
            Kind.SUSPENSION_SOUND_HORN_WITH_LOWER_ACK,
            Kind.SUSPENSION_FLASH_LIGHTS_WITH_LOWER_ACK,
            Kind.SUSPENSION_AUTO_ENTRY_OR_EXIT_SUSPENSION_ACK,
            Kind.SUSPENSION_DISPLAY_SUSPENSION_MESSAGES_ACK,
            Kind.SUSPENSION_AERO_MODE_ACK,
            Kind.SUSPENSION_TIRE_JACK_MODE_ACK,
            Kind.SUSPENSION_AUXILIARY_MODE_ACK,
            Kind.SUSPENSION_TRANSPORT_MODE_ACK,
            Kind.SUSPENSION_WHEEL_ALIGNMENT_ACK,
            Kind.KEY_OFF_OPTIONS_ACK,
            Kind.KEY_OFF_OPTIONS_EASY_EXIT_SEAT_ACK,
            Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY_ACK,
            Kind.KEY_OFF_OPTIONS_DOORS_ON_KEY_OFF_POWER_DELAY_ACK,
            Kind.KEY_OFF_OPTIONS_DOORS_OFF_KEY_OFF_POWER_DELAY_ACK,
            Kind.KEY_OFF_OPTIONS_RADIO_OFF_DELAY_ACK,
            Kind.KEY_OFF_OPTIONS_RADIO_OFF_WITH_DOOR_ACK,
            Kind.KEY_OFF_OPTIONS_WINDOWS_WITH_KEY_FOB_ACK,
            Kind.KEY_OFF_OPTIONS_HEAD_LIGHT_OFF_DELAY_ACK,
            Kind.KEY_OFF_OPTIONS_AUTO_ENTRY_EXIT_SUSPENSION_ACK,
            Kind.DNA_MESSAGE_MAIN_ACK,
            Kind.DNA_MESSAGE_ACK,
            Kind.SAFETY_AND_ASSISTANCE_ACK,
            Kind.SAFETY_SIDE_DISTANCE_WARNING_ACK,
            Kind.SAFETY_BLIND_SPOT_ALERT_ACK,
            Kind.SAFETY_LANE_SENSE_STRENGTH_ACK,
            Kind.SAFETY_LANE_SENSE_WARNING_ACK,
            Kind.SAFETY_CHIME_VOLUME_ACK,
            Kind.SAFETY_AUTOMATIC_EMERGENCY_BRAKING_ACK,
            Kind.SAFETY_TRAFFIC_SIGN_ASSIST_ACK,
            Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING_ACK,
            Kind.SAFETY_NEW_SPEED_ZONE_INDICATION_ACK,
            Kind.SAFETY_INTELLIGENT_SPEED_LIMITER_ACK,
            Kind.SAFETY_ACTIVE_LANE_MANAGEMENT_ACK,
            Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT_ACK,
            Kind.SAFETY_POST_COLLISION_BRAKING_ACK,
            Kind.SAFETY_ELECTRIC_POWER_STEERING_DEFAULT_ACK,
            Kind.SAFETY_PADDLE_SHIFTERS_ACK,
            Kind.SAFETY_POWER_SIDE_STEP_ACK,
            Kind.SAFETY_HILL_START_ASSIST_ACK,
            Kind.SAFETY_TIRE_FILL_ASSIST_ACK,
            Kind.KEY_SENSE_ACK,
            Kind.KEYSENSE_AUTOMATIC_EMERGENCY_BRAKING_ACK,
            Kind.KEYSENSE_BLIND_SPOT_ALERT_ACK,
            Kind.KEYSENSE_MAXIMUM_VEHICLE_SPEED_ACK,
            Kind.KEYSENSE_START_UP_FUEL_LEVEL_MESSAGE_ACK,
            Kind.KEYSENSE_EARLIER_LOW_FUEL_ALERT_ACK,
            Kind.KEYSENSE_FORWARD_COLLISION_WARNING_ACK,
            Kind.KEYSENSE_FORWARD_COLLISION_SENSITIVITY_ACK,
            Kind.KEYSENSE_FORWARD_COLLISION_WARNING_ACTIVE_BREAKING_ACK,
            Kind.NUMBER_OF_AXLES_ACK,
            Kind.NUMBER_OF_TIRES_ACK,
            Kind.LANGUAGE_ACK,
            Kind.DISPLAY_ACK,
            Kind.DISPLAY_MODE_ACK,
            Kind.DISPLAY_BRIGHTNESS_HEADLIGHTS_ON_ACK,
            Kind.DISPLAY_BRIGHTNESS_HEADLIGHTS_OFF_ACK,
            Kind.DISPLAY_SET_THEME_ACK,
            Kind.DISPLAY_UNITS_ACK,
            Kind.TOUCH_SCREEN_BEEP_ACK,
            Kind.SHOW_MAIN_CATEGORY_BAR_LABELS_ACK,
            Kind.SYSTEM_TEXT_SIZE_ACK,
            Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER_ACK,
            Kind.PHONE_POP_UPS_DISPLAY_IN_CLUSTER_ACK,
            Kind.READY_TO_DRIVE_POP_UP_ACK,
            Kind.DISPLAY_SELEC_TERRAIN_THEME_ACK,
            Kind.DISPLAY_SELEC_TRACK_THEME_ACK,
            Kind.DISPLAY_JEEP_1_ACK,
            Kind.DISPLAY_JEEP_2_ACK,
            Kind.DISPLAY_JEEP_3_ACK,
            Kind.DISPLAY_JEEP_4_ACK,
            Kind.DISPLAY_FIAT_1_ACK,
            Kind.DISPLAY_FIAT_2_ACK,
            Kind.DISPLAY_FIAT_3_ACK,
            Kind.DISPLAY_FIAT_4_ACK,
            Kind.CLOCK_AND_DATE_ACK,
            Kind.SYNC_TIME_WITH_GPS_ACK,
            Kind.SET_TIME_HOURS_ACK,
            Kind.SET_TIME_MINUTES_ACK,
            Kind.TIME_FORMAT_ACK,
            Kind.SHOW_TIME_IN_STATUS_BAR_ACK,
            Kind.SET_DATE_ACK,
            Kind.SET_DATE_DAY_ACK,
            Kind.SET_DATE_MONTH_ACK,
            Kind.SET_DATE_YEAR_ACK,
            Kind.DATE_DD_MM_YY_ACK,
            Kind.DATE_MM_DD_YY_ACK,
            Kind.DATE_YY_MM_DD_ACK,
            Kind.SHOW_TIME_DURING_SCREEN_OFF_ACK,
            Kind.SHOW_TIME_AND_DATE_DURING_SCREEN_OFF_ACK,
            Kind.ACCESSIBILITY_SETTINGS_ACK,
            Kind.VIDEO_BUTTON_PLAYBACK_ACK,
            Kind.AUTOMATIC_EMERGENCY_BRAKING_FORWORD_COLLISION_WARNING_ACK,
            Kind.AUTOMATIC_EMERGENCY_BRAKING_FORWORD_COLLISION_SENSITIVITY_ACK,
            Kind.AUTOMATIC_EMERGENCY_FORWORD_COLLISION_WARNING_ACTIVE_BREAKING_ACK,
            Kind.AUTOMATIC_EMERGENCY_BRAKING_ACTIVE_BRAKING_ACK,
            Kind.BRAKES_ACK,
            Kind.BRAKES_HOLD_N_GO_ACK,
            Kind.BRAKES_AUTO_PARK_BRAKE_ACK,
            Kind.BRAKES_BRAKE_SERVICE_ACK,
            Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT_ACK,
            Kind.ACTIVE_LANE_MANAGEMENT_LANE_SENSITIVITY_ACK,
            Kind.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH_ACK,
            Kind.ACTIVE_LANE_MANAGEMENT_STEERING_ASSIST_STRENGTH_ACK,
            Kind.GEOLOCATION_ACK,
            Kind.SOFTWARE_UPDATES_ACK,
            Kind.SOFTWARE_DOWNLOADS_OVER_WIFI_ACK,
            Kind.RESET_ACK,
            Kind.RESET_APP_DRAWER_TO_DEFAULT_ORDER_ACK,
            Kind.RESET_RESTORE_APPS_ACK,
            Kind.RESET_RESTORE_SETTINGS_TO_DEFAULT_ACK,
            Kind.RESET_CLEAR_PERSONAL_DATA_ACK,
            Kind.RESET_MODEM_RESET_ACK,
            Kind.RESET_WIFI_PASSWORD_PROJECTION_ACK,
            Kind.TIME_CONVERSION_ACK,
            Kind.FORMAT_12_24_ACK,
            Kind.SDW_SETTING_ACK,
            Kind.SDW_CHIME_VOLUME_ACK,
            Kind.NOTIFICATION_ACK,
            Kind.NOTIFICATION_SOUND_ACK,
            Kind.NOTIFICATION_APP_DRAWER_FAVORITING_POPUPS_ACK,
            Kind.NOTIFICATION_APP_DRAWER_UNFAVORITING_POPUPS_ACK,
            Kind.NOTIFICATION_NEW_TEXT_MSG_POPUP_ACK,
            Kind.NOTIFICATION_MISSED_CALLS_MESSAGE_ACK,
            Kind.NOTIFICATION_NAVIGATION_POPUP_ACK,
            Kind.NOTIFICATION_TOUCH_KEY_SCREEN_EVENT_ACK,
            Kind.SET_UP_ALL_TIRES_ACK,
            Kind.REPLACE_SINGLE_TIRE_ACK,
            Kind.SET_TARGET_TIRE_PRESSURE_ACK,
            Kind.DELETE_TIRE_SETTINGS_ACK,
            Kind.EXTERNAL_TEMP_ACK,
            Kind.ENGINEERING_MODE_ACK,
            Kind.DISPLAY_PHONE_REPETITION_ACK,
            Kind.DISPLAY_NAV_TURN_BY_TURN_ACK,
            Kind.AUDIO_AUTO_ON_RADIO_ACK,
            Kind.AUDIO_RADIO_OFF_WITH_DOOR_ACK,
            Kind.BALANCE_FADE_BALANCE_AXIS_POINT,
            Kind.BALANCE_FADE_FADE_AXIS_POINT,
            Kind.PAM_ALERT_MODE_ACK,
            Kind.PAM_ALERT_FRONT_VOLUME_ACK,
            Kind.PAM_ALERT_REAR_VOLUME_ACK,
            Kind.HOUR_MODE_ACK,
            Kind.DROWSY_DRIVER_ALERT_ACK,
            Kind.MASSAGE_POP_UP_DISPLAYED_WITH_BUTTON_PRESS_ACK,
            Kind.CAMERA_DYNAMIC_GRID_ACK,
            Kind.SEAT_BELT_PULL_ACK,
            Kind.HIGHWAY_ASSIST_ACK,
            Kind.STEERING_WHEEL_VIBRATION_ACK,
            Kind.DOORS_SOUND_HORN_WITH_LOCK_UNLOCK_ACK,
            Kind.MY_PROFILE_UNIT_SETTINGS_ACK,
            Kind.MY_PROFILE_UNITS_ACK,
            Kind.MY_PROFILE_AUDIO_ACK,
            Kind.MY_PROFILE_TIME_FORMAT_ACK,
            Kind.MY_PROFILE_SET_THEME_ACK,
            Kind.MY_PROFILE_LANGUAGE_ACK,
            Kind.MY_PROFILE_MORE_OPTIONS_ACK,
            Kind.MY_PROFILE_ACK,
            Kind.PARK_VIEW_CAMERA_ACTIVE_GUIDELINES_ACK,
            Kind.PARK_VIEW_CAMERA_DELAY_ACK,
            Kind.CAMERA_ACK,
            Kind.LAST_MODE_ACK,
            Kind.BALANCE_FADE_FADE_AXIS_POINT_ACK,
            Kind.BALANCE_FADE_BALANCE_AXIS_POINT_ACK,
            Kind.VOLUME_NAVIGATION_ACK,
            Kind.VOLUME_MEDIA_ACK,
            Kind.VOLUME_PHONE_ACK,
            Kind.VOLUME_VOICE_ACK,
            Kind.BALANCE_FADE_FADE_ACK,
            Kind.VOLUME_RINGTONE_ACK,
            Kind.BALANCE_FADE_BALANCE_ACK,
            Kind.EQUALIZER_TERBLE_ACK,
            Kind.EQUALIZER_MIDDLE_ACK,
            Kind.EQUALIZER_BASS_ACK,
            Kind.VOLUME_ADJUSTMENT_ACK,
            Kind.RADIO_OFF_WITH_DOOR_ACK,
            Kind.AUTO_ON_RADIO_ACK,
            Kind.AUTO_PLAY_ACK,
            Kind.AUX_VOLUME_OFFSET_ACK,
            Kind.LOUDNESS_ACK,
            Kind.SURROUND_SOUND_ACK,
            Kind.SPEED_ADJUSTED_VOLUME_ACK,
            Kind.EQUALIZER_ACK,
            Kind.BALANCE_FADE_ACK,
            Kind.AUDIO_ACK,
            Kind.PHONE_POPUPS_DISPLAYED_IN_CLUSTER_ACK,
            Kind.ENABLE_TWO_ACTIVE_PHONES_ACK,
            Kind.DO_NOT_DISTURB_MODE_ACK,
            Kind.DO_NOT_DISTURB_ALL_ACK,
            Kind.DEVICE_MAMAGER_ACK,
            Kind.PHONE_BLUETOOTH_ACK,
            Kind.COMPASS_ACK,
            Kind.ANTI_THEFT_ACK,
            Kind.DEALER_MODE_ACK,
            Kind.RESET_TRIP_B_ACK,
            Kind.RESET_TRIP_A_ACK,
            Kind.SCREEN_ON_OFF_ACK,
            Kind.SHOW_IGN_OFF_POPUP_ACK,
            Kind.SHOW_CANCELABLE_IGN_OFF_POPUP_ACK,
            Kind.SAFETY_LANE_SENSE_ACK,
            Kind.THREE_WAY_CALL_STATUS_ACK,
            Kind.ANTI_THEFT_STATUS_ACK,
            Kind.SHOW_SETTING_SAVED_POPUP_ACK,
            Kind.REAR_CAMERA_STATUS_ACK,
            Kind.DATE_FORMAT_ACK,
            Kind.RESET_POPUP_CANCEL_ACK,
            Kind.SYSTEM_INFORMATION_ACK,
            Kind.SYSTEM_ENCRYPTION_AND_CREDENTIALS_ACK,
            Kind.SYSTEM_OPENING_LINKS_ACK,
            Kind.SYSTEM_VERSION_INFO_ACK,
            Kind.SYSTEM_LICENSE_INFO_ACK,
            Kind.SYSTEM_FCC_ID_ACK,
            Kind.ENCRYPT_IMPORT_CREDENTIALS_ACK,
            Kind.ENCRYPT_VIEW_MODIFY_CREDENTIALS_ACK,
            Kind.ENCRYPT_STORAGE_TYPE_ACK,
            Kind.ENCRYPT_TRUSTED_CREDENTIALS_ACK,
            Kind.ENCRYPT_ENCRYPT_DEVICE_ACK,
            Kind.VERSION_BUILD_NUMBER_ACK,
            Kind.VERSION_ANDROID_VERSION_ACK,
            Kind.VERSION_SECURITY_PATCH_LEVEL_ACK,
            Kind.VERSION_KERNEL_VERSION_ACK,
            Kind.VERSION_DEVICE_MODEL_ACK,
            Kind.RESET_FACTORY_RESET_ACK,
            Kind.OPENING_LINKS_INSTANT_APPS_ACK,
            Kind.OPENING_LINKS_INSTALLED_APPS_ACK,
            Kind.BATTERY_RESET_RECEIVED_ACK,
            Kind.DEV_OPTION_AVAILABILITY_ACK,
            Kind.TRAILER_SURROUND_CAMERA_ACK,
            Kind.TRAILER_LENGTH_ACK,
            Kind.TRAILER_WIDTH_ACK,
            Kind.TRAILER_CAMERA_HEIGHT_ACK,
            Kind.TRAILER_TYPE_ACK,
            Kind.TRAILER_TYPE_CONVENTIONAL_ACK,
            Kind.TRAILER_TYPE_GOOSENECK_FIFTH_WHEEL_ACK,


            Kind.UNITS_ERR,
            Kind.UNITS_DISTANCE_ERR,
            Kind.UNITS_TEMPERATURE_ERR,
            Kind.UNITS_SPEED_ERR,
            Kind.UNITS_PRESSURE_ERR,
            Kind.UNITS_TORQUE_ERR,
            Kind.UNITS_FUEL_CONSUMPTION_ERR,
            Kind.UNITS_POWER_ERR,
            Kind.LIGHTS_ERR,
            Kind.LIGHT_CORNERING_LIGHTS_ERR,
            Kind.LIGHT_HEADLIGHT_SENSITIVITY_ERR,
            Kind.LIGHT_HEADLIGHT_OFF_DELAY_ERR,
            Kind.LIGHT_GREETING_LIGHTS_ERR,
            Kind.LIGHT_AUTO_DIM_HIGH_BEAMS_ERR,
            Kind.LIGHT_DAYTIME_RUNNING_LIGHTS_ERR,
            Kind.LIGHT_INTERIOR_AMBIENT_LIGHTING_ERR,
            Kind.LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH_ERR,
            Kind.LIGHT_HEADLIGHTS_WITH_WIPERS_ERR,
            Kind.LIGHT_STEERING_DIRECTED_LIGHTS_ERR,
            Kind.LIGHT_HEADLIGHT_DIP_ERR,
            Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK_ERR,
            Kind.LIGHT_FLASH_LIGHTS_WITH_SLIDING_DOOR_ERR,
            Kind.LIGHT_REAR_GUIDANCE_CARGO_LIGHTS_ERR,
            Kind.MIRRORS_ERR,
            Kind.MIRROR_RAIN_SENSOR_ERR,
            Kind.MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE_ERR,
            Kind.MIRROR_AUTO_FOLDING_SIDE_MIRRORS_ERR,
            Kind.MIRROR_HEADLIGHTS_WITH_WIPERS_ERR,
            Kind.TRAILER_REVERSE_GUIDANCE_ERR,
            Kind.DOORS_AND_LOCK_ERR,
            Kind.DOORS_SOUND_HORN_WITH_LOCK_ERR,
            Kind.DOORS_AUTO_UNLOCK_ON_EXIT_ERR,
            Kind.DOORS_AUTO_DOOR_LOCKS_ERR,
            Kind.DOORS_FLASH_LIGHTS_WITH_LOCK_ERR,
            Kind.DOORS_SOUND_HORN_WITH_REMOTE_START_ERR,
            Kind.DOORS_PASSIVE_ENTRY_ERR,
            Kind.DOORS_REMOTE_DOOR_UNLOCK_ERR,
            Kind.DOORS_FIRST_PRESS_OF_KEY_FOB_UNLOCKS_ERR,
            Kind.DOORS_PASSIVE_ENTRY_UNLOCK_ERR,
            Kind.DOORS_PERSONAL_SETTINGS_LINKED_TO_KEY_FOB_ERR,
            Kind.DOORS_POWER_LIFT_GATE_ALERT_ERR,
            Kind.DOORS_SLIDING_DOOR_ALERT_ERR,
            Kind.DOORS_FLASH_LIGHTS_WITH_SLIDING_DOOR_ERR,
            Kind.DOORS_HANDS_FREE_POWER_LIFT_GATE_ERR,
            Kind.DOORS_HANDS_FREE_POWER_SLIDING_DOOR_ERR,
            Kind.SUSPENSION_ERR,
            Kind.SUSPENSION_SOUND_HORN_WITH_LOWER_ERR,
            Kind.SUSPENSION_FLASH_LIGHTS_WITH_LOWER_ERR,
            Kind.SUSPENSION_AUTO_ENTRY_OR_EXIT_SUSPENSION_ERR,
            Kind.SUSPENSION_DISPLAY_SUSPENSION_MESSAGES_ERR,
            Kind.SUSPENSION_AERO_MODE_ERR,
            Kind.SUSPENSION_TIRE_JACK_MODE_ERR,
            Kind.SUSPENSION_AUXILIARY_MODE_ERR,
            Kind.SUSPENSION_TRANSPORT_MODE_ERR,
            Kind.SUSPENSION_WHEEL_ALIGNMENT_ERR,
            Kind.KEY_OFF_OPTIONS_ERR,
            Kind.KEY_OFF_OPTIONS_EASY_EXIT_SEAT_ERR,
            Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY_ERR,
            Kind.KEY_OFF_OPTIONS_DOORS_ON_KEY_OFF_POWER_DELAY_ERR,
            Kind.KEY_OFF_OPTIONS_DOORS_OFF_KEY_OFF_POWER_DELAY_ERR,
            Kind.KEY_OFF_OPTIONS_RADIO_OFF_DELAY_ERR,
            Kind.KEY_OFF_OPTIONS_RADIO_OFF_WITH_DOOR_ERR,
            Kind.KEY_OFF_OPTIONS_WINDOWS_WITH_KEY_FOB_ERR,
            Kind.KEY_OFF_OPTIONS_HEAD_LIGHT_OFF_DELAY_ERR,
            Kind.KEY_OFF_OPTIONS_AUTO_ENTRY_EXIT_SUSPENSION_ERR,
            Kind.DNA_MESSAGE_MAIN_ERR,
            Kind.DNA_MESSAGE_ERR,
            Kind.SAFETY_AND_ASSISTANCE_ERR,
            Kind.SAFETY_SIDE_DISTANCE_WARNING_ERR,
            Kind.SAFETY_BLIND_SPOT_ALERT_ERR,
            Kind.SAFETY_LANE_SENSE_STRENGTH_ERR,
            Kind.SAFETY_LANE_SENSE_WARNING_ERR,
            Kind.SAFETY_CHIME_VOLUME_ERR,
            Kind.SAFETY_AUTOMATIC_EMERGENCY_BRAKING_ERR,
            Kind.SAFETY_TRAFFIC_SIGN_ASSIST_ERR,
            Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING_ERR,
            Kind.SAFETY_NEW_SPEED_ZONE_INDICATION_ERR,
            Kind.SAFETY_INTELLIGENT_SPEED_LIMITER_ERR,
            Kind.SAFETY_ACTIVE_LANE_MANAGEMENT_ERR,
            Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT_ERR,
            Kind.SAFETY_POST_COLLISION_BRAKING_ERR,
            Kind.SAFETY_ELECTRIC_POWER_STEERING_DEFAULT_ERR,
            Kind.SAFETY_PADDLE_SHIFTERS_ERR,
            Kind.SAFETY_POWER_SIDE_STEP_ERR,
            Kind.SAFETY_HILL_START_ASSIST_ERR,
            Kind.SAFETY_TIRE_FILL_ASSIST_ERR,
            Kind.KEY_SENSE_ERR,
            Kind.KEYSENSE_AUTOMATIC_EMERGENCY_BRAKING_ERR,
            Kind.KEYSENSE_BLIND_SPOT_ALERT_ERR,
            Kind.KEYSENSE_MAXIMUM_VEHICLE_SPEED_ERR,
            Kind.KEYSENSE_START_UP_FUEL_LEVEL_MESSAGE_ERR,
            Kind.KEYSENSE_EARLIER_LOW_FUEL_ALERT_ERR,
            Kind.KEYSENSE_FORWARD_COLLISION_WARNING_ERR,
            Kind.KEYSENSE_FORWARD_COLLISION_SENSITIVITY_ERR,
            Kind.KEYSENSE_FORWARD_COLLISION_WARNING_ACTIVE_BREAKING_ERR,
            Kind.NUMBER_OF_AXLES_ERR,
            Kind.NUMBER_OF_TIRES_ERR,
            Kind.LANGUAGE_ERR,
            Kind.DISPLAY_ERR,
            Kind.DISPLAY_MODE_ERR,
            Kind.DISPLAY_BRIGHTNESS_HEADLIGHTS_ON_ERR,
            Kind.DISPLAY_BRIGHTNESS_HEADLIGHTS_OFF_ERR,
            Kind.DISPLAY_SET_THEME_ERR,
            Kind.THEME_MODE_ERR,
            Kind.DISPLAY_UNITS_ERR,
            Kind.TOUCH_SCREEN_BEEP_ERR,
            Kind.SHOW_MAIN_CATEGORY_BAR_LABELS_ERR,
            Kind.SYSTEM_TEXT_SIZE_ERR,
            Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER_ERR,
            Kind.PHONE_POP_UPS_DISPLAY_IN_CLUSTER_ERR,
            Kind.READY_TO_DRIVE_POP_UP_ERR,
            Kind.DISPLAY_SELEC_TERRAIN_THEME_ERR,
            Kind.DISPLAY_SELEC_TRACK_THEME_ERR,
            Kind.DISPLAY_JEEP_1_ERR,
            Kind.DISPLAY_JEEP_2_ERR,
            Kind.DISPLAY_JEEP_3_ERR,
            Kind.DISPLAY_JEEP_4_ERR,
            Kind.DISPLAY_FIAT_1_ERR,
            Kind.DISPLAY_FIAT_2_ERR,
            Kind.DISPLAY_FIAT_3_ERR,
            Kind.DISPLAY_FIAT_4_ERR,
            Kind.CLOCK_AND_DATE_ERR,
            Kind.SYNC_TIME_WITH_GPS_ERR,
            Kind.SET_TIME_HOURS_ERR,
            Kind.SET_TIME_MINUTES_ERR,
            Kind.TIME_FORMAT_ERR,
            Kind.SHOW_TIME_IN_STATUS_BAR_ERR,
            Kind.SET_DATE_ERR,
            Kind.SET_DATE_DAY_ERR,
            Kind.SET_DATE_MONTH_ERR,
            Kind.SET_DATE_YEAR_ERR,
            Kind.DATE_DD_MM_YY_ERR,
            Kind.DATE_MM_DD_YY_ERR,
            Kind.DATE_YY_MM_DD_ERR,
            Kind.SHOW_TIME_DURING_SCREEN_OFF_ERR,
            Kind.SHOW_TIME_AND_DATE_DURING_SCREEN_OFF_ERR,
            Kind.ACCESSIBILITY_SETTINGS_ERR,
            Kind.VIDEO_BUTTON_PLAYBACK_ERR,
            Kind.AUTOMATIC_EMERGENCY_BRAKING_FORWORD_COLLISION_WARNING_ERR,
            Kind.AUTOMATIC_EMERGENCY_BRAKING_FORWORD_COLLISION_SENSITIVITY_ERR,
            Kind.AUTOMATIC_EMERGENCY_FORWORD_COLLISION_WARNING_ACTIVE_BREAKING_ERR,
            Kind.AUTOMATIC_EMERGENCY_BRAKING_ACTIVE_BRAKING_ERR,
            Kind.BRAKES_ERR,
            Kind.BRAKES_HOLD_N_GO_ERR,
            Kind.BRAKES_AUTO_PARK_BRAKE_ERR,
            Kind.BRAKES_BRAKE_SERVICE_ERR,
            Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT_ERR,
            Kind.ACTIVE_LANE_MANAGEMENT_LANE_SENSITIVITY_ERR,
            Kind.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH_ERR,
            Kind.ACTIVE_LANE_MANAGEMENT_STEERING_ASSIST_STRENGTH_ERR,
            Kind.GEOLOCATION_ERR,
            Kind.SOFTWARE_UPDATES_ERR,
            Kind.SOFTWARE_DOWNLOADS_OVER_WIFI_ERR,
            Kind.RESET_ERR,
            Kind.RESET_APP_DRAWER_TO_DEFAULT_ORDER_ERR,
            Kind.RESET_RESTORE_APPS_ERR,
            Kind.RESET_RESTORE_SETTINGS_TO_DEFAULT_ERR,
            Kind.RESET_WIFI_PASSWORD_PROJECTION_ERR,
            Kind.RESET_CLEAR_PERSONAL_DATA_ERR,
            Kind.RESET_MODEM_RESET_ERR,
            Kind.TIME_CONVERSION_ERR,
            Kind.FORMAT_12_24_ERR,
            Kind.SDW_SETTING_ERR,
            Kind.SDW_CHIME_VOLUME_ERR,
            Kind.NOTIFICATION_ERR,
            Kind.NOTIFICATION_SOUND_ERR,
            Kind.NOTIFICATION_APP_DRAWER_FAVORITING_POPUPS_ERR,
            Kind.NOTIFICATION_APP_DRAWER_UNFAVORITING_POPUPS_ERR,
            Kind.NOTIFICATION_NEW_TEXT_MSG_POPUP_ERR,
            Kind.NOTIFICATION_MISSED_CALLS_MESSAGE_ERR,
            Kind.NOTIFICATION_NAVIGATION_POPUP_ERR,
            Kind.NOTIFICATION_TOUCH_KEY_SCREEN_EVENT_ERR,
            Kind.SET_UP_ALL_TIRES_ERR,
            Kind.REPLACE_SINGLE_TIRE_ERR,
            Kind.SET_TARGET_TIRE_PRESSURE_ERR,
            Kind.DELETE_TIRE_SETTINGS_ERR,
            Kind.EXTERNAL_TEMP_ERR,
            Kind.ENGINEERING_MODE_ERR,
            Kind.DISPLAY_PHONE_REPETITION_ERR,
            Kind.DISPLAY_NAV_TURN_BY_TURN_ERR,
            Kind.AUDIO_AUTO_ON_RADIO_ERR,
            Kind.AUDIO_RADIO_OFF_WITH_DOOR_ERR,
            Kind.PAM_ALERT_MODE_ERR,
            Kind.PAM_ALERT_FRONT_VOLUME_ERR,
            Kind.PAM_ALERT_REAR_VOLUME_ERR,
            Kind.HOUR_MODE_ERR,
            Kind.DROWSY_DRIVER_ALERT_ERR,
            Kind.MASSAGE_POP_UP_DISPLAYED_WITH_BUTTON_PRESS_ERR,
            Kind.CAMERA_DYNAMIC_GRID_ERR,
            Kind.SEAT_BELT_PULL_ERR,
            Kind.HIGHWAY_ASSIST_ERR,
            Kind.STEERING_WHEEL_VIBRATION_ERR,
            Kind.DOORS_SOUND_HORN_WITH_LOCK_UNLOCK_ERR,
            Kind.LAST_MODE_ERR,
            Kind.CAMERA_ERR,
            Kind.PARK_VIEW_CAMERA_DELAY_ERR,
            Kind.PARK_VIEW_CAMERA_ACTIVE_GUIDELINES_ERR,
            Kind.MY_PROFILE_ERR,
            Kind.MY_PROFILE_MORE_OPTIONS_ERR,
            Kind.MY_PROFILE_LANGUAGE_ERR,
            Kind.MY_PROFILE_SET_THEME_ERR,
            Kind.MY_PROFILE_TIME_FORMAT_ERR,
            Kind.MY_PROFILE_AUDIO_ERR,
            Kind.MY_PROFILE_UNITS_ERR,
            Kind.MY_PROFILE_UNIT_SETTINGS_ERR,
            Kind.BALANCE_FADE_BALANCE_AXIS_POINT_ERR,
            Kind.BALANCE_FADE_FADE_AXIS_POINT_ERR,
            Kind.RESET_TRIP_A_ERR,
            Kind.RESET_TRIP_B_ERR,
            Kind.DEALER_MODE_ERR,
            Kind.ANTI_THEFT_ERR,
            Kind.COMPASS_ERR,
            Kind.PHONE_BLUETOOTH_ERR,
            Kind.DEVICE_MAMAGER_ERR,
            Kind.DO_NOT_DISTURB_ALL_ERR,
            Kind.DO_NOT_DISTURB_MODE_ERR,
            Kind.ENABLE_TWO_ACTIVE_PHONES_ERR,
            Kind.PHONE_POPUPS_DISPLAYED_IN_CLUSTER_ERR,
            Kind.AUDIO_ERR,
            Kind.BALANCE_FADE_ERR,
            Kind.EQUALIZER_ERR,
            Kind.SPEED_ADJUSTED_VOLUME_ERR,
            Kind.SURROUND_SOUND_ERR,
            Kind.LOUDNESS_ERR,
            Kind.AUX_VOLUME_OFFSET_ERR,
            Kind.AUTO_PLAY_ERR,
            Kind.AUTO_ON_RADIO_ERR,
            Kind.RADIO_OFF_WITH_DOOR_ERR,
            Kind.VOLUME_ADJUSTMENT_ERR,
            Kind.EQUALIZER_BASS_ERR,
            Kind.EQUALIZER_MIDDLE_ERR,
            Kind.EQUALIZER_TERBLE_ERR,
            Kind.BALANCE_FADE_BALANCE_ERR,
            Kind.BALANCE_FADE_FADE_ERR,
            Kind.VOLUME_VOICE_ERR,
            Kind.VOLUME_PHONE_ERR,
            Kind.VOLUME_MEDIA_ERR,
            Kind.VOLUME_NAVIGATION_ERR,
            Kind.SCREEN_ON_OFF_ERR,
            Kind.SHOW_IGN_OFF_POPUP_ERR,
            Kind.SHOW_CANCELABLE_IGN_OFF_POPUP_ERR,
            Kind.SAFETY_LANE_SENSE_ERR,
            Kind.THREE_WAY_CALL_STATUS_ERR,
            Kind.ANTI_THEFT_STATUS_ERR,
            Kind.SHOW_SETTING_SAVED_POPUP_ERR,
            Kind.REAR_CAMERA_STATUS_ERR,
            Kind.DATE_FORMAT_ERR,
            Kind.RESET_POPUP_CANCEL_ERR,
            Kind.SYSTEM_INFORMATION_ERR,
            Kind.SYSTEM_ENCRYPTION_AND_CREDENTIALS_ERR,
            Kind.SYSTEM_OPENING_LINKS_ERR,
            Kind.SYSTEM_VERSION_INFO_ERR,
            Kind.SYSTEM_LICENSE_INFO_ERR,
            Kind.SYSTEM_FCC_ID_ERR,
            Kind.ENCRYPT_IMPORT_CREDENTIALS_ERR,
            Kind.ENCRYPT_VIEW_MODIFY_CREDENTIALS_ERR,
            Kind.ENCRYPT_STORAGE_TYPE_ERR,
            Kind.ENCRYPT_TRUSTED_CREDENTIALS_ERR,
            Kind.ENCRYPT_ENCRYPT_DEVICE_ACK_ERR,
            Kind.VERSION_BUILD_NUMBER_ERR,
            Kind.VERSION_ANDROID_VERSION_ERR,
            Kind.VERSION_SECURITY_PATCH_LEVEL_ERR,
            Kind.VERSION_KERNEL_VERSION_ERR,
            Kind.VERSION_DEVICE_MODEL_ERR,
            Kind.RESET_FACTORY_RESET_ERR,
            Kind.OPENING_LINKS_INSTANT_APPS_ERR,
            Kind.OPENING_LINKS_INSTALLED_APPS_ERR,
            Kind.BATTERY_RESET_RECEIVED_ERR,
            Kind.DEV_OPTION_AVAILABILITY_ERR,
            Kind.TRAILER_SURROUND_CAMERA_ERR,
            Kind.TRAILER_LENGTH_ERR,
            Kind.TRAILER_WIDTH_ERR,
            Kind.TRAILER_CAMERA_HEIGHT_ERR,
            Kind.TRAILER_TYPE_ERR,
            Kind.TRAILER_TYPE_CONVENTIONAL_ERR,
            Kind.TRAILER_TYPE_GOOSENECK_FIFTH_WHEEL_ERR,


            Kind.PROXI_CORNERING_LIGHT,
            Kind.PROXI_GREETING_LIGHTS_MENU,
            Kind.PROXI_HALF_TORQUE_SENSIBILITY,
            Kind.PROXI_SIDE_DISTANCE_WARNING,
            Kind.PROXI_RAIN_SENSOR,
            Kind.PROXI_ODO_UNITS_CHANGE,
            Kind.PROXI_TYRE_PRESSURE_UNIT_MENU,
            Kind.PROXI_EXTERNAL_TEMPERATURE_SENSOR,
            Kind.PROXI_FUEL_TYPE,
            Kind.PROXI_DRL_MENU_ENABLE,
            Kind.PROXI_TWILIGHT_SENSOR,
            Kind.PROXI_CAN_NODE_51,
            Kind.PROXI_CAN_NODE_52,
            Kind.PROXI_COUNTRY_CODE,
            Kind.PROXI_PASSIVE_ENTRY_MENU,
            Kind.PROXI_REMOTE_DOOR_UNLOCK_MENU,
            Kind.PROXI_SOUND_HORN_REMOTE_START_MENU,
            Kind.PROXI_AUTO_DOOR_UNLOCK_MENU,
            Kind.PROXI_HORN_CHIRP_MENU,
            Kind.PROXI_AUTO_CLOSE_MENU,
            Kind.PROXI_FLASH_LIGHT_WITH_LOCK_MENU,
            Kind.PROXI_AHBM_FEATURE_MENU,
            Kind.PROXI_AMBIENT_LIGHTING_FUNCTION,
            Kind.PROXI_AMBIENT_DIMMER_SWITCH,
            Kind.PROXI_SELEC_TRACK_THEME,
            Kind.PROXI_SELEC_TERRAIN_THEME,
            Kind.PROXI_BUILD_CONFIGURATION_2,
            Kind.PROXI_CLUSTER_DISPLAY_TYPE,
            Kind.PROXI_HALF_HMI_SETTING,
            Kind.PROXI_CAN_NODE_24,
            Kind.PROXI_ADDITIONAL_LANGUAGES,
            Kind.PROXI_AUX_AVAILABILITY,
            Kind.PROXI_MARKET_AREA,
            Kind.PROXI_REAR_VIEW_CAMERA,
            Kind.PROXI_CAN_NODE_35,
            Kind.PROXI_SWITCH_OFF_TIME,
            Kind.PROXI_MODEL_YEAR,
            Kind.PROXI_VEHICLE_LINE_CONFIGURATION,
            Kind.PROXI_PAM_CONFIGURATION,
            Kind.PROXI_GPS_PRESENCE,
            Kind.PROXI_NAV_PRESENCE,
            Kind.PROXI_PHONE_REPETITION_MENU,
            Kind.PROXI_SMMD_PRESENT,

            Kind.PROXI_AUTO_ON_DRIVER_COMFORT_MENU,
            Kind.PROXI_DISABLE_DISPLAY_RADIO_CLOCK,
            Kind.PROXI_PNET_GPS_PRESENCE,

            Kind.PROXI_DUAL_REAR_WHEEL,
            Kind.PROXI_MAX_LOAD_PRESSURE_FRONT_TIRE,
            Kind.PROXI_MAX_LOAD_PRESSURE_REAR_TIRE,

            Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_3,
            Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_4,
            Kind.DAY_NIGHT_STATUS,

            Kind.SIRIUS_XM_SETTINGS,
            Kind.SIRIUS_XM_SETTINGS_AVAILABILITY,
            Kind.SETTING_ERR_POPUP,
            Kind.PROXI_PHONE_REPETITION,
            Kind.SECOND_APP_PACKAGES_LIST,
            Kind.SECOND_APP_POPUP_STATUS,

            Kind.TRAILER_MAIN_SETTING,
            Kind.TRAILER_SETTING_CURRENT_TRAILER,
            Kind.TRAILER_SETTING_CURRENT_TRAILER_ACK,
            Kind.TRAILER_SETTING_CURRENT_TRAILER_ERR,
            Kind.TRAILER_SETTING_TRAILER_NAME,
            Kind.TRAILER_SETTING_TRAILER_NAME_ACK,
            Kind.TRAILER_SETTING_TRAILER_NAME_ERR,
            Kind.TRAILER_SETTING_BRAKING,
            Kind.TRAILER_SETTING_BRAKING_ACK,
            Kind.TRAILER_SETTING_BRAKING_ERR,
            Kind.TRAILER_SETTING_TOW_NAV,
            Kind.TRAILER_SETTING_TOW_NAV_ACK,
            Kind.TRAILER_SETTING_TOW_NAV_ERR,
            Kind.TRAILER_SETTING_TRAILER_REVERSE_STREEING,
            Kind.TRAILER_SETTING_TRAILER_REVERSE_STREEING_ACK,
            Kind.TRAILER_SETTING_TRAILER_REVERSE_STREEING_ERR,
            Kind.TRAILER_SETTING_TRAILER_TYRE_PRESSURE,
            Kind.TRAILER_SETTING_TRAILER_TYRE_PRESSURE_ACK,
            Kind.TRAILER_SETTING_TRAILER_TYRE_PRESSURE_ERR,
            Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER1,
            Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER1_ACK,
            Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER1_ERR,
            Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER2,
            Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER2_ACK,
            Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER2_ERR,
            Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER3,
            Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER3_ACK,
            Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER3_ERR,
            Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER4,
            Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER4_ACK,
            Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER4_ERR,
            Kind.TRAILER_SETTING_TRAILER_NAME_TRAILER,
            Kind.TRAILER_SETTING_TRAILER_NAME_TRAILER_ACK,
            Kind.TRAILER_SETTING_TRAILER_NAME_TRAILER_ERR,
            Kind.TRAILER_SETTING_TRAILER_NAME_BOAT,
            Kind.TRAILER_SETTING_TRAILER_NAME_BOAT_ACK,
            Kind.TRAILER_SETTING_TRAILER_NAME_BOAT_ERR,
            Kind.TRAILER_SETTING_TRAILER_NAME_CAR,
            Kind.TRAILER_SETTING_TRAILER_NAME_CAR_ACK,
            Kind.TRAILER_SETTING_TRAILER_NAME_CAR_ERR,
            Kind.TRAILER_SETTING_TRAILER_NAME_CARGO,
            Kind.TRAILER_SETTING_TRAILER_NAME_CARGO_ACK,
            Kind.TRAILER_SETTING_TRAILER_NAME_CARGO_ERR,
            Kind.TRAILER_SETTING_TRAILER_NAME_EQUIPMENT,
            Kind.TRAILER_SETTING_TRAILER_NAME_EQUIPMENT_ACK,
            Kind.TRAILER_SETTING_TRAILER_NAME_EQUIPMENT_ERR,
            Kind.TRAILER_SETTING_BRAKING_L_E_S_N,
            Kind.TRAILER_SETTING_BRAKING_L_E_S_N_ACK,
            Kind.TRAILER_SETTING_BRAKING_L_E_S_N_ERR,
            Kind.TRAILER_SETTING_BRAKING_HEAVY_ELECTRIC,
            Kind.TRAILER_SETTING_BRAKING_HEAVY_ELECTRIC_ACK,
            Kind.TRAILER_SETTING_BRAKING_HEAVY_ELECTRIC_ERR,
            Kind.TRAILER_SETTING_BRAKING_H_E_O_H,
            Kind.TRAILER_SETTING_BRAKING_H_E_O_H_ACK,
            Kind.TRAILER_SETTING_BRAKING_H_E_O_H_ERR,
            Kind.TRAILER_SETTING_BRAKING_L_E_O_H,
            Kind.TRAILER_SETTING_BRAKING_L_E_O_H_ACK,
            Kind.TRAILER_SETTING_BRAKING_L_E_O_H_ERR,
            Kind.TRAILER_SETTING_TOW_NAV_SPECIFIC_NAV,
            Kind.TRAILER_SETTING_TOW_NAV_SPECIFIC_NAV_ACK,
            Kind.TRAILER_SETTING_TOW_NAV_SPECIFIC_NAV_ERR,
            Kind.TRAILER_SETTING_TOW_NAV_TRAILER_INFO,
            Kind.TRAILER_SETTING_TOW_NAV_TRAILER_INFO_ACK,
            Kind.TRAILER_SETTING_TOW_NAV_TRAILER_INFO_ERR,
            Kind.TRAILER_SETTING_TOW_NAV_TRAILER_ADV_INFO,
            Kind.TRAILER_SETTING_TOW_NAV_TRAILER_ADV_INFO_ACK,
            Kind.TRAILER_SETTING_TOW_NAV_TRAILER_ADV_INFO_ERR,
            Kind.TRAILER_SETTING_TOW_NAV_TRAILER_COMMERCIAL_INFO,
            Kind.TRAILER_SETTING_TOW_NAV_TRAILER_COMMERCIAL_INFO_ACK,
            Kind.TRAILER_SETTING_TOW_NAV_TRAILER_COMMERCIAL_INFO_ERR,
            Kind.TRAILER_SETTING_TOW_NAV_SPECIFIC_ALERT,
            Kind.TRAILER_SETTING_TOW_NAV_SPECIFIC_ALERT_ACK,
            Kind.TRAILER_SETTING_TOW_NAV_SPECIFIC_ALERT_ERR,
            Kind.TRAILER_SETTING_TRAILER_NAME_DUMP,
            Kind.TRAILER_SETTING_TRAILER_NAME_DUMP_ACK,
            Kind.TRAILER_SETTING_TRAILER_NAME_DUMP_ERR,
            Kind.TRAILER_SETTING_TRAILER_NAME_FLATBED,
            Kind.TRAILER_SETTING_TRAILER_NAME_FLATBED_ACK,
            Kind.TRAILER_SETTING_TRAILER_NAME_FLATBED_ERR,
            Kind.TRAILER_SETTING_TRAILER_NAME_GOOSENECK,
            Kind.TRAILER_SETTING_TRAILER_NAME_GOOSENECK_ACK,
            Kind.TRAILER_SETTING_TRAILER_NAME_GOOSENECK_ERR,
            Kind.TRAILER_SETTING_TRAILER_NAME_HORSE,
            Kind.TRAILER_SETTING_TRAILER_NAME_HORSE_ACK,
            Kind.TRAILER_SETTING_TRAILER_NAME_HORSE_ERR,
            Kind.TRAILER_SETTING_TRAILER_NAME_LIVESTOCK,
            Kind.TRAILER_SETTING_TRAILER_NAME_LIVESTOCK_ACK,
            Kind.TRAILER_SETTING_TRAILER_NAME_LIVESTOCK_ERR,
            Kind.TRAILER_SETTING_TRAILER_NAME_MOTORCYCLE,
            Kind.TRAILER_SETTING_TRAILER_NAME_MOTORCYCLE_ACK,
            Kind.TRAILER_SETTING_TRAILER_NAME_MOTORCYCLE_ERR,
            Kind.TRAILER_SETTING_TRAILER_NAME_SNOWMOBILE,
            Kind.TRAILER_SETTING_TRAILER_NAME_SNOWMOBILE_ACK,
            Kind.TRAILER_SETTING_TRAILER_NAME_SNOWMOBILE_ERR,
            Kind.TRAILER_SETTING_TRAILER_NAME_TRAVEL,
            Kind.TRAILER_SETTING_TRAILER_NAME_TRAVEL_ACK,
            Kind.TRAILER_SETTING_TRAILER_NAME_TRAVEL_ERR,
            Kind.TRAILER_SETTING_TRAILER_NAME_UTILITY,
            Kind.TRAILER_SETTING_TRAILER_NAME_UTILITY_ACK,
            Kind.TRAILER_SETTING_TRAILER_NAME_UTILITY_ERR,
            Kind.TRAILER_SETTING_TRAILER_NAME_5TH_WHEEL,
            Kind.TRAILER_SETTING_TRAILER_NAME_5TH_WHEEL_ACK,
            Kind.TRAILER_SETTING_TRAILER_NAME_5TH_WHEEL_ERR,
            Kind.FCW_STATE,
            Kind.FCW_BRK_ON,
            Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP,
            Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP_WORKING_CONDITION,
            Kind.CLOCK_SETTINGS,
            Kind.TBM_GPS_FAIL_STATUS,
            Kind.SURROUND_SOUND_AVAILABILITY,
            Kind.NOTIFY_TIME_SETTING_COMPLETION,
            Kind.VEHICLE_CONTROLS_BED_LOWERING_MODE,
            Kind.TBM_STATUS,
            Kind.PROXI_SPECIAL_PACKAGES,
            Kind.KEY_SENSE_TEEN_KEY_PRESENCE,
            Kind.KEY_SENSE_PAM_ALERT_MODE,
            Kind.KEY_SENSE_PAM_ALERT_MODE_SOUND,
            Kind.KEY_SENSE_PAM_ALERT_REAR_VOLUME,
            Kind.KEY_SENSE_PAM_ALERT_FRONT_VOLUME,
            Kind.PAM_ALERT_SOUND_DISPLAY_MODE,
            Kind.PHONE_INFORMATION_IN_CLUSTER_ENABLED,
            Kind.NOTIFY_TIME_SETTING_COMPLETION,
            Kind.TRAILER_NOT_CONNECTED_POPUP,
            Kind.PROXI_NAV_REPETITION_MENU,
            Kind.PROXI_THEMED_SOUNDS,
            Kind.ACTIVE_PARK_MODE,
            Kind.ACTIVE_PARK_MODE_ACK,
            Kind.ACTIVE_PARK_MODE_ERR,
            Kind.PROXI_FULL_AUTOMATIC_PARKING_SYSTEM,
            Kind.WELCOME_ONBOARD_SOUND,
            Kind.WELCOME_ONBOARD_SOUND_ACK,
            Kind.WELCOME_ONBOARD_SOUND_ERR,
            Kind.TIME_AND_DATE_DT25,
            Kind.ACTIVE_PARK_PROX_CHIME,
            Kind.ACTIVE_PARK_PROX_CHIME_ACK,
            Kind.ACTIVE_PARK_PROX_CHIME_ERR
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface Kind {
        int SETTINGS_SNA  = -1;
        int MAIN_SETTINGS  = 0;
        int UNITS = 1;
        int UNITS_DISTANCE = 2;
        int UNITS_TEMPERATURE = 3;
        int UNITS_SPEED = 4;
        int UNITS_PRESSURE = 5;
        int UNITS_TORQUE = 6;
        int UNITS_FUEL_CONSUMPTION = 7;
        int UNITS_POWER = 8;
        int LIGHTS = 9;
        int LIGHT_CORNERING_LIGHTS = 10;
        int LIGHT_HEADLIGHT_SENSITIVITY = 11;
        int LIGHT_HEADLIGHT_OFF_DELAY = 12;
        int LIGHT_GREETING_LIGHTS = 13;
        int LIGHT_AUTO_DIM_HIGH_BEAMS = 14;
        int LIGHT_ADAPTIVE_FRONT_LIGHTS = 3042;
        int LIGHT_DAYTIME_RUNNING_LIGHTS = 15;
        int LIGHT_INTERIOR_AMBIENT_LIGHTING = 16;
        int LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH = 17;
        int LIGHT_HEADLIGHTS_WITH_WIPERS = 18;
        int LIGHT_STEERING_DIRECTED_LIGHTS = 19;
        int LIGHT_HEADLIGHT_DIP = 20;
        int LIGHT_FLASH_LIGHTS_WITH_LOCK = 21;
        int LIGHT_FLASH_LIGHTS_WITH_SLIDING_DOOR = 22;
        int LIGHT_REAR_GUIDANCE_CARGO_LIGHTS = 23;
        int MIRRORS = 24;
        int MIRROR_RAIN_SENSOR = 25;
        int MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE = 26;
        int MIRROR_AUTO_FOLDING_SIDE_MIRRORS = 27;
        int MIRROR_HEADLIGHTS_WITH_WIPERS = 28;
        int DOORS_AND_LOCK = 29;
        int DOORS_SOUND_HORN_WITH_LOCK = 30;
        int DOORS_AUTO_UNLOCK_ON_EXIT = 31;
        int DOORS_AUTO_DOOR_LOCKS = 32;
        int DOORS_FLASH_LIGHTS_WITH_LOCK = 33;
        int DOORS_SOUND_HORN_WITH_REMOTE_START = 34;
        int DOORS_PASSIVE_ENTRY = 35;
        int DOORS_REMOTE_DOOR_UNLOCK = 36;
        int DOORS_FIRST_PRESS_OF_KEY_FOB_UNLOCKS = 37;
        int DOORS_PASSIVE_ENTRY_UNLOCK = 38;
        int DOORS_PERSONAL_SETTINGS_LINKED_TO_KEY_FOB = 39;
        int DOORS_POWER_LIFT_GATE_ALERT = 40;
        int DOORS_SLIDING_DOOR_ALERT = 41;
        int DOORS_FLASH_LIGHTS_WITH_SLIDING_DOOR = 42;
        int DOORS_HANDS_FREE_POWER_LIFT_GATE = 43;
        int DOORS_HANDS_FREE_POWER_SLIDING_DOOR = 44;
        int SUSPENSION = 45;
        int SUSPENSION_SOUND_HORN_WITH_LOWER = 46;
        int SUSPENSION_FLASH_LIGHTS_WITH_LOWER = 47;
        int SUSPENSION_AUTO_ENTRY_OR_EXIT_SUSPENSION = 48;
        int SUSPENSION_DISPLAY_SUSPENSION_MESSAGES = 49;
        int SUSPENSION_AERO_MODE = 50;
        int SUSPENSION_TIRE_JACK_MODE = 51;
        int SUSPENSION_AUXILIARY_MODE = 52;
        int SUSPENSION_TRANSPORT_MODE = 53;
        int SUSPENSION_WHEEL_ALIGNMENT = 54;
        int KEY_OFF_OPTIONS = 55;
        int KEY_OFF_OPTIONS_EASY_EXIT_SEAT = 56;
        int KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY = 57;
        int KEY_OFF_OPTIONS_DOORS_ON_KEY_OFF_POWER_DELAY = 58;
        int KEY_OFF_OPTIONS_DOORS_OFF_KEY_OFF_POWER_DELAY = 59;
        int KEY_OFF_OPTIONS_RADIO_OFF_DELAY = 60;
        int KEY_OFF_OPTIONS_RADIO_OFF_WITH_DOOR = 61;
        int KEY_OFF_OPTIONS_WINDOWS_WITH_KEY_FOB = 62;
        int KEY_OFF_OPTIONS_HEAD_LIGHT_OFF_DELAY = 63;
        int KEY_OFF_OPTIONS_AUTO_ENTRY_EXIT_SUSPENSION = 64;
        int DNA_MESSAGE_MAIN = 65;
        int DNA_MESSAGE = 66;
        int SAFETY_AND_ASSISTANCE = 67;
        int SAFETY_SIDE_DISTANCE_WARNING = 68;
        int SAFETY_BLIND_SPOT_ALERT = 69;
        int SAFETY_LANE_SENSE_STRENGTH = 70;
        int SAFETY_LANE_SENSE_WARNING = 71;
        int SAFETY_CHIME_VOLUME = 72;
        int SAFETY_AUTOMATIC_EMERGENCY_BRAKING = 73;
        int SAFETY_TRAFFIC_SIGN_ASSIST = 74;
        int SAFETY_TRAFFIC_SIGN_ASSIST_WARNING = 75;
        int SAFETY_NEW_SPEED_ZONE_INDICATION = 76;
        int SAFETY_INTELLIGENT_SPEED_LIMITER = 77;
        int SAFETY_ACTIVE_LANE_MANAGEMENT = 78;
        int SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT = 79;
        int SAFETY_POST_COLLISION_BRAKING = 3060;
        int SAFETY_ELECTRIC_POWER_STEERING_DEFAULT = 80;
        int SAFETY_PADDLE_SHIFTERS = 81;
        int SAFETY_POWER_SIDE_STEP = 82;
        int SAFETY_HILL_START_ASSIST = 83;
        int SAFETY_TIRE_FILL_ASSIST = 87;
        int KEY_SENSE = 88;
        int KEYSENSE_AUTOMATIC_EMERGENCY_BRAKING = 89;
        int KEYSENSE_BLIND_SPOT_ALERT = 93;
        int KEYSENSE_MAXIMUM_VEHICLE_SPEED = 94;
        int KEYSENSE_START_UP_FUEL_LEVEL_MESSAGE = 95;
        int KEYSENSE_EARLIER_LOW_FUEL_ALERT = 96;
        int KEYSENSE_FORWARD_COLLISION_WARNING = 97;
        int KEYSENSE_FORWARD_COLLISION_SENSITIVITY = 98;
        int KEYSENSE_FORWARD_COLLISION_WARNING_ACTIVE_BREAKING = 99;
        int LANGUAGE = 100;
        int DISPLAY = 101;
        int DISPLAY_MODE = 102;
        int DISPLAY_BRIGHTNESS_HEADLIGHTS_ON = 103;
        int DISPLAY_BRIGHTNESS_HEADLIGHTS_OFF = 104;
        int DISPLAY_UNITS = 106;
        int TOUCH_SCREEN_BEEP = 107;
        int SHOW_MAIN_CATEGORY_BAR_LABELS = 108;
        int SYSTEM_TEXT_SIZE = 109;
        int FUEL_SAVER_DISPLAY_IN_CLUSTER = 110;
        int PHONE_POP_UPS_DISPLAY_IN_CLUSTER = 111;
        int READY_TO_DRIVE_POP_UP = 112;
        int DISPLAY_SELEC_TERRAIN_THEME = 113;
        int DISPLAY_SELEC_TRACK_THEME = 114;
        int DISPLAY_JEEP_1 = 115;
        int DISPLAY_JEEP_2 = 116;
        int DISPLAY_JEEP_3 = 117;
        int DISPLAY_JEEP_4 = 118;
        int DISPLAY_FIAT_1 = 119;
        int DISPLAY_FIAT_2 = 120;
        int DISPLAY_FIAT_3 = 121;
        int DISPLAY_FIAT_4 = 122;
        int CLOCK_AND_DATE = 123;
        int SYNC_TIME_WITH_GPS = 124;
        int SET_TIME_HOURS = 125;
        int SET_TIME_MINUTES = 126;
        int TIME_FORMAT = 127;
        int SHOW_TIME_IN_STATUS_BAR = 128;
        int SET_DATE = 129;
        int SET_DATE_DAY = 130;
        int SET_DATE_MONTH = 131;
        int SET_DATE_YEAR = 132;
        int DATE_DD_MM_YY = 133;
        int DATE_MM_DD_YY = 134;
        int DATE_YY_MM_DD = 135;
        int ACCESSIBILITY_SETTINGS = 136;
        int VIDEO_BUTTON_PLAYBACK = 137;
        int AUTOMATIC_EMERGENCY_BRAKING_FORWORD_COLLISION_WARNING = 138;
        int AUTOMATIC_EMERGENCY_BRAKING_FORWORD_COLLISION_SENSITIVITY = 139;
        int AUTOMATIC_EMERGENCY_FORWORD_COLLISION_WARNING_ACTIVE_BREAKING = 140;
        int AUTOMATIC_EMERGENCY_BRAKING_ACTIVE_BRAKING = 141;
        int BRAKES = 142;
        int BRAKES_HOLD_N_GO = 143;
        int BRAKES_AUTO_PARK_BRAKE = 144;
        int BRAKES_BRAKE_SERVICE = 145;
        int ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT = 146;
        int ACTIVE_LANE_MANAGEMENT_LANE_SENSITIVITY = 147;
        int ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH = 148;
        int ACTIVE_LANE_MANAGEMENT_STEERING_ASSIST_STRENGTH = 149;
        int GEOLOCATION = 150;
        int SOFTWARE_UPDATES = 151;
        int SOFTWARE_DOWNLOADS_OVER_WIFI = 152;
        int RESET = 153;
        int RESET_APP_DRAWER_TO_DEFAULT_ORDER = 154;
        int RESET_RESTORE_APPS = 155;
        int RESET_RESTORE_SETTINGS_TO_DEFAULT = 156;
        int RESET_RESTORE_SETTINGS_TO_DEFAULT_USER_ACTION = 3131;
        int RESET_CLEAR_PERSONAL_DATA = 157;
        int RESET_CLEAR_PERSONAL_DATA_USER_ACTION = 3132;
        int RESET_MODEM_RESET = 158;
        int TIME_CONVERSION = 159;
        int FORMAT_12_24 = 160;
        int SDW_SETTING = 161;
        int SDW_CHIME_VOLUME = 162;
        int NOTIFICATION = 163;
        int NOTIFICATION_APP_DRAWER_FAVORITING_POPUPS = 164;
        int NOTIFICATION_APP_DRAWER_UNFAVORITING_POPUPS = 165;
        int NOTIFICATION_NEW_TEXT_MSG_POPUP = 166;
        int NOTIFICATION_MISSED_CALLS_MESSAGE = 167;
        int NOTIFICATION_NAVIGATION_POPUP = 168;
        int NOTIFICATION_TOUCH_KEY_SCREEN_EVENT = 574;
        int EXTERNAL_TEMP = 169;
        int ENGINEERING_MODE = 170;
        int DISPLAY_PHONE_REPETITION = 171;
        int DISPLAY_NAV_TURN_BY_TURN = 172;
        int NAVIGATION_REPETITION = 1339;
        int NOTIFICATION_SOUND = 3005;

        //Trip Items
        int RESET_TRIP_A = 174;
        int RESET_TRIP_B = 175;

        // Dealer Mode Items
        int DEALER_MODE = 176;

        // Anti Theft Items
        int ANTI_THEFT = 177;

        // Compass Items
        int COMPASS = 178;

        //  Phone Bluetooth Items
        int PHONE_BLUETOOTH = 179;
        int DEVICE_MAMAGER = 180;
        int DO_NOT_DISTURB_ALL = 181;
        int DO_NOT_DISTURB_MODE = 182;
        int ENABLE_TWO_ACTIVE_PHONES = 183;
        int PHONE_POPUPS_DISPLAYED_IN_CLUSTER = 184;

        // Audio Items
        int AUDIO = 185;
        int BALANCE_FADE = 186;
        int EQUALIZER = 187;
        int SPEED_ADJUSTED_VOLUME = 188;
        int SURROUND_SOUND = 189;
        int LOUDNESS = 190;
        int AUX_VOLUME_OFFSET = 191;
        int AUTO_PLAY = 192;
        int AUTO_ON_RADIO = 193;
        int RADIO_OFF_WITH_DOOR = 194;
        int VOLUME_ADJUSTMENT = 195;
        int EQUALIZER_BASS = 196;
        int EQUALIZER_MIDDLE = 197;
        int EQUALIZER_TERBLE = 198;
        int BALANCE_FADE_BALANCE = 199;
        int BALANCE_FADE_FADE = 200;
        int VOLUME_VOICE = 201;
        int VOLUME_PHONE = 202;
        int VOLUME_MEDIA = 203;
        int VOLUME_NAVIGATION = 204;
        int VOLUME_RINGTONE = 3050;
        int AUDIO_AUTO_ON_RADIO = 206;
        int AUDIO_RADIO_OFF_WITH_DOOR = 207;
        int BALANCE_FADE_BALANCE_AXIS_POINT = 208;
        int BALANCE_FADE_FADE_AXIS_POINT = 209;
        int PAM_ALERT_MODE = 210;
        int PAM_ALERT_FRONT_VOLUME = 211;
        int PAM_ALERT_REAR_VOLUME = 212;
        int HOUR_MODE = 213;

        int LAST_MODE = 214;

        int CAMERA = 215;
        int PARK_VIEW_CAMERA_DELAY = 216;
        int PARK_VIEW_CAMERA_ACTIVE_GUIDELINES = 217;


        // My Profile Items
        int MY_PROFILE = 218;
        int MY_PROFILE_MORE_OPTIONS = 219;
        int MY_PROFILE_LANGUAGE = 220;
        int MY_PROFILE_SET_THEME = 221;
        int MY_PROFILE_TIME_FORMAT = 222;
        int MY_PROFILE_AUDIO = 223;
        int MY_PROFILE_UNITS = 224;
        int MY_PROFILE_UNIT_SETTINGS = 225;


        int DROWSY_DRIVER_ALERT = 226;
        int MASSAGE_POP_UP_DISPLAYED_WITH_BUTTON_PRESS = 227;
        int RESET_WIFI_PASSWORD_PROJECTION = 228;

        int DOORS_SOUND_HORN_WITH_LOCK_UNLOCK = 229;
        int CAMERA_DYNAMIC_GRID = 230;
        int SEAT_BELT_PULL = 231;
        int HIGHWAY_ASSIST = 232;
        int STEERING_WHEEL_VIBRATION = 233;

        int SCREEN_ON_OFF = 234;
        int SHOW_IGN_OFF_POPUP = 235;
        int SHOW_CANCELABLE_IGN_OFF_POPUP = 236;
        int SAFETY_LANE_SENSE = 237;
        // Three way call status to disable Enable two active phones inside phone_bluetooth.
        int THREE_WAY_CALL_STATUS = 238;
        int ANTI_THEFT_STATUS = 239;
        int SHOW_SETTING_SAVED_POPUP = 240;
        int REAR_CAMERA_STATUS = 241;
        int DATE_FORMAT = 242;

        //SiriusXM Constants
        int SIRIUS_XM_SETTINGS = 243;
        int SIRIUS_XM_SETTINGS_AVAILABILITY = 244;

        //DAB Constants
        int RADIO_SET_UP = 245;
        int RADIO_SET_UP_AVAILABILITY = 246;
        int RADIO_TRAFFIC_ANNOUNCEMENT_REQ = 247;
        int RADIO_DAB_ANNOUNCEMENT_REQ = 248;
        int RADIO_DAB_ANNOUNCEMENT_CATEGORIES = 249;
        int RADIO_ALTERNATIVE_FREQUENCY_REQ = 250;
        int RADIO_REGIONAL_REQ = 251;
        int RADIO_DAB_EVENT_ANNOUNCEMENT_REQ = 252;
        int RADIO_DAB_FINANCIAL_REPORT_REQ = 253;
        int RADIO_DAB_NEWS_FLASH_REQ = 254;
        int RADIO_DAB_PROGRAM_INFORMATION_REQ = 255;
        int RADIO_DAB_SPECIAL_EVENT_REQ = 256;
        int RADIO_DAB_TRANSPORT_FLASH_REQ = 257;
        int RADIO_DAB_SPORT_REPORT_REQ = 258;
        int RADIO_DAB_WARNING_ANNOUNCEMENT_REQ = 259;
        int RADIO_DAB_WEATHER_FLASH_REQ = 260;
        int RADIO_DAB_SELECT_ALL_REQ = 261;
        int RADIO_DAB_ROAD_TRAFFIC_FLASH_REQ = 262;
        int RADIO_DAB_SLIDESHOW_REQ = 1450;

        int RADIO_TRAFFIC_ANNOUNCEMENT_RES = 263;
        int RADIO_DAB_ANNOUNCEMENT_RES = 264;
        int RADIO_ALTERNATIVE_FREQUENCY_RES = 265;
        int RADIO_REGIONAL_RES = 266;
        int RADIO_DAB_EVENT_ANNOUNCEMENT_RES = 267;
        int RADIO_DAB_FINANCIAL_REPORT_RES = 268;
        int RADIO_DAB_NEWS_FLASH_RES = 269;
        int RADIO_DAB_PROGRAM_INFORMATION_RES = 270;
        int RADIO_DAB_SPECIAL_EVENT_RES = 271;
        int RADIO_DAB_TRANSPORT_FLASH_RES = 272;
        int RADIO_DAB_SPORT_REPORT_RES = 273;
        int RADIO_DAB_WARNING_ANNOUNCEMENT_RES = 274;
        int RADIO_DAB_WEATHER_FLASH_RES = 275;
        int RADIO_DAB_SELECT_ALL_RES = 276;
        int RADIO_DAB_ROAD_TRAFFIC_FLASH_RES = 277;
        int RADIO_DAB_SLIDESHOW_RES = 1451;

        int RADIO_TRAFFIC_ANNOUNCEMENT_AVAILABILITY = 278;
        int RADIO_DAB_ANNOUNCEMENT_AVAILABILITY = 279;
        int RADIO_ALTERNATIVE_FREQUENCY_AVAILABILITY = 280;
        int RADIO_REGIONAL_AVAILABILITY = 281;
        int RADIO_DAB_EVENT_ANNOUNCEMENT_AVAILABILITY = 282;
        int RADIO_DAB_FINANCIAL_REPORT_AVAILABILITY = 283;
        int RADIO_DAB_NEWS_FLASH_AVAILABILITY = 284;
        int RADIO_DAB_PROGRAM_INFORMATION_AVAILABILITY = 285;
        int RADIO_DAB_SPECIAL_EVENT_AVAILABILITY = 286;
        int RADIO_DAB_TRANSPORT_FLASH_AVAILABILITY = 287;
        int RADIO_DAB_SPORT_REPORT_AVAILABILITY = 3112;
        int RADIO_DAB_WARNING_ANNOUNCEMENT_AVAILABILITY = 289;
        int RADIO_DAB_WEATHER_FLASH_AVAILABILITY = 294;
        int RADIO_DAB_ROAD_TRAFFIC_FLASH_AVAILABILITY = 291;
        int RADIO_DAB_SLIDESHOW_AVAILABILITY = 1452;

        int SET_TIME_SECONDS = 292;


        int RADIO_DAB_ALARM_REQ = 3000;
        int RADIO_DAB_ALARM_RES = 3001;
        int RADIO_DAB_ALARM_AVAILABILITY = 3002;



        int SET_UP_ALL_TIRES = 3046;
        int REPLACE_SINGLE_TIRE = 3047;
        int SET_TARGET_TIRE_PRESSURE = 3048;
        int DELETE_TIRE_SETTINGS = 3049;

        int RESET_POPUP_CANCEL = 2017;

        int SYSTEM_INFORMATION = 1500;
        int SYSTEM_ENCRYPTION_AND_CREDENTIALS = 1501;
        int SYSTEM_OPENING_LINKS = 1502;
        int SYSTEM_VERSION_INFO = 1503;
        int SYSTEM_LICENSE_INFO = 1504;
        int SYSTEM_FCC_ID = 1505;
        int ENCRYPT_IMPORT_CREDENTIALS = 1506;
        int ENCRYPT_VIEW_MODIFY_CREDENTIALS = 1507;
        int ENCRYPT_STORAGE_TYPE = 1508;
        int ENCRYPT_TRUSTED_CREDENTIALS = 1509;
        int ENCRYPT_ENCRYPT_DEVICE = 1510;
        int VERSION_BUILD_NUMBER = 1511;
        int VERSION_ANDROID_VERSION = 1512;
        int VERSION_SECURITY_PATCH_LEVEL = 1513;
        int VERSION_KERNEL_VERSION = 1514;
        int VERSION_DEVICE_MODEL = 1515;

        int RESET_FACTORY_RESET = 1516;

        int LICENSE_INFO_THIRD_PARTY_LICENSES = 1517;
        int LICENSE_INFO_SYSTEM_WEBVIEW_LICENSES = 1518;
        int ENCRYPT_TRUSTED_CREDENTIALS_SYSTEM = 1519;
        int ENCRYPT_TRUSTED_CREDENTIALS_USER = 1520;

        int OPENING_LINKS_INSTANT_APPS = 1521;
        int OPENING_LINKS_INSTALLED_APPS = 1522;

        int BATTERY_RESET_RECEIVED = 1525;
        int HIDE_ALL_OPENED_POPUP = 1527;
        int AUDIO_REPETITION = 1528;

        int DEVELOPER_OPTIONS = 2018;
        int SAM_STATUS = 2019;
        int DEV_OPTION_AVAILABILITY = 2022;

        int PHONE_REPETITION = 2020;
        int DATE_TIME_OFFSET = 2053;
        int SIRIUS_XM_ACCOUNT_PROFILE_SETTINGS = 2028;
        int CURRENT_TIME_DATE = 2036;
        int CURRENT_TIME_MONTH = 2037;
        int CURRENT_TIME_YEAR = 2038;
        int CURRENT_TIME_HOUR = 2039;
        int CURRENT_TIME_MINUTE = 2040;
        int RTC_TIME_DATE = 2041;
        int RTC_TIME_MONTH = 2042;
        int RTC_TIME_YEAR = 2043;
        int RTC_TIME_HOUR = 2044;
        int RTC_TIME_MINUTE = 2045;

        int SETTING_ERR_POPUP = 2047;
        int CURRENT_TIME_SECONDS = 2054;
        int RTC_TIME_SECONDS = 2055;
        int TRAILER_SURROUND_CAMERA = 3100;
        int CURRENT_TIME_MILLI_SECONDS = 2056;
        int TRAILER_LENGTH = 3101;
        int TRAILER_WIDTH = 3102;
        int TRAILER_CAMERA_HEIGHT = 3103;
        int TRAILER_TYPE = 3104;
        int TRAILER_TYPE_CONVENTIONAL = 3127;
        int TRAILER_TYPE_GOOSENECK_FIFTH_WHEEL = 3128;
        int TRAILER_CONNECTION_STATUS = 3129;
        int TRAILER_PROGRAM_STATUS = 3130;

        int TRAILER_REVERSE_GUIDANCE = 3006;
        int THEME_MODE_CHANGE_REQUEST = 3091;
        int LAST_THEME_MODE_VALUE = 3092;

        int SHOW_TIME_DURING_SCREEN_OFF = 3003;
        int SHOW_TIME_DURING_SCREEN_OFF_ACK = 3303;
        int SHOW_TIME_DURING_SCREEN_OFF_ERR = 3603;

        int SHOW_TIME_AND_DATE_DURING_SCREEN_OFF = 3004;
        int SHOW_TIME_AND_DATE_DURING_SCREEN_OFF_ACK = 3304;
        int SHOW_TIME_AND_DATE_DURING_SCREEN_OFF_ERR = 3604;


        int NUMBER_OF_AXLES = 3061;
        int NUMBER_OF_TIRES = 3062;

        int UNITS_ACK = 301;
        int UNITS_DISTANCE_ACK = 302;
        int UNITS_TEMPERATURE_ACK = 303;
        int UNITS_SPEED_ACK = 304;
        int UNITS_PRESSURE_ACK = 305;
        int UNITS_TORQUE_ACK = 306;
        int UNITS_FUEL_CONSUMPTION_ACK = 307;
        int UNITS_POWER_ACK = 308;
        int LIGHTS_ACK = 309;
        int LIGHT_CORNERING_LIGHTS_ACK = 310;
        int LIGHT_HEADLIGHT_SENSITIVITY_ACK = 311;
        int LIGHT_HEADLIGHT_OFF_DELAY_ACK = 312;
        int LIGHT_GREETING_LIGHTS_ACK = 313;
        int LIGHT_AUTO_DIM_HIGH_BEAMS_ACK = 314;
        int LIGHT_DAYTIME_RUNNING_LIGHTS_ACK = 315;
        int LIGHT_INTERIOR_AMBIENT_LIGHTING_ACK = 316;
        int LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH_ACK = 317;
        int LIGHT_HEADLIGHTS_WITH_WIPERS_ACK = 318;
        int LIGHT_STEERING_DIRECTED_LIGHTS_ACK = 319;
        int LIGHT_HEADLIGHT_DIP_ACK = 320;
        int LIGHT_FLASH_LIGHTS_WITH_LOCK_ACK = 321;
        int LIGHT_FLASH_LIGHTS_WITH_SLIDING_DOOR_ACK = 322;
        int LIGHT_REAR_GUIDANCE_CARGO_LIGHTS_ACK = 323;
        int MIRRORS_ACK = 324;
        int MIRROR_RAIN_SENSOR_ACK = 325;
        int MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE_ACK = 326;
        int MIRROR_AUTO_FOLDING_SIDE_MIRRORS_ACK = 327;
        int MIRROR_HEADLIGHTS_WITH_WIPERS_ACK = 328;
        int DOORS_AND_LOCK_ACK = 329;
        int DOORS_SOUND_HORN_WITH_LOCK_ACK = 330;
        int DOORS_AUTO_UNLOCK_ON_EXIT_ACK = 331;
        int DOORS_AUTO_DOOR_LOCKS_ACK = 332;
        int DOORS_FLASH_LIGHTS_WITH_LOCK_ACK = 333;
        int DOORS_SOUND_HORN_WITH_REMOTE_START_ACK = 334;
        int DOORS_PASSIVE_ENTRY_ACK = 335;
        int DOORS_REMOTE_DOOR_UNLOCK_ACK = 336;
        int DOORS_FIRST_PRESS_OF_KEY_FOB_UNLOCKS_ACK = 337;
        int DOORS_PASSIVE_ENTRY_UNLOCK_ACK = 338;
        int DOORS_PERSONAL_SETTINGS_LINKED_TO_KEY_FOB_ACK = 339;
        int DOORS_POWER_LIFT_GATE_ALERT_ACK = 340;
        int DOORS_SLIDING_DOOR_ALERT_ACK = 341;
        int DOORS_FLASH_LIGHTS_WITH_SLIDING_DOOR_ACK = 342;
        int DOORS_HANDS_FREE_POWER_LIFT_GATE_ACK = 343;
        int DOORS_HANDS_FREE_POWER_SLIDING_DOOR_ACK = 344;
        int SUSPENSION_ACK = 345;
        int SUSPENSION_SOUND_HORN_WITH_LOWER_ACK = 346;
        int SUSPENSION_FLASH_LIGHTS_WITH_LOWER_ACK = 347;
        int SUSPENSION_AUTO_ENTRY_OR_EXIT_SUSPENSION_ACK = 348;
        int SUSPENSION_DISPLAY_SUSPENSION_MESSAGES_ACK = 349;
        int SUSPENSION_AERO_MODE_ACK = 350;
        int SUSPENSION_TIRE_JACK_MODE_ACK = 351;
        int SUSPENSION_AUXILIARY_MODE_ACK = 352;
        int SUSPENSION_TRANSPORT_MODE_ACK = 353;
        int SUSPENSION_WHEEL_ALIGNMENT_ACK = 354;
        int KEY_OFF_OPTIONS_ACK = 355;
        int KEY_OFF_OPTIONS_EASY_EXIT_SEAT_ACK = 356;
        int KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY_ACK = 357;
        int KEY_OFF_OPTIONS_DOORS_ON_KEY_OFF_POWER_DELAY_ACK = 358;
        int KEY_OFF_OPTIONS_DOORS_OFF_KEY_OFF_POWER_DELAY_ACK = 359;
        int KEY_OFF_OPTIONS_RADIO_OFF_DELAY_ACK = 360;
        int KEY_OFF_OPTIONS_RADIO_OFF_WITH_DOOR_ACK = 361;
        int KEY_OFF_OPTIONS_WINDOWS_WITH_KEY_FOB_ACK = 362;
        int KEY_OFF_OPTIONS_HEAD_LIGHT_OFF_DELAY_ACK = 363;
        int KEY_OFF_OPTIONS_AUTO_ENTRY_EXIT_SUSPENSION_ACK = 364;
        int DNA_MESSAGE_MAIN_ACK = 365;
        int DNA_MESSAGE_ACK = 366;
        int SAFETY_AND_ASSISTANCE_ACK = 367;
        int SAFETY_SIDE_DISTANCE_WARNING_ACK = 368;
        int SAFETY_BLIND_SPOT_ALERT_ACK = 369;
        int SAFETY_LANE_SENSE_STRENGTH_ACK = 370;
        int SAFETY_LANE_SENSE_WARNING_ACK = 371;
        int SAFETY_CHIME_VOLUME_ACK = 372;
        int SAFETY_AUTOMATIC_EMERGENCY_BRAKING_ACK = 373;
        int SAFETY_TRAFFIC_SIGN_ASSIST_ACK = 374;
        int SAFETY_TRAFFIC_SIGN_ASSIST_WARNING_ACK = 375;
        int SAFETY_NEW_SPEED_ZONE_INDICATION_ACK = 376;
        int SAFETY_INTELLIGENT_SPEED_LIMITER_ACK = 377;
        int SAFETY_ACTIVE_LANE_MANAGEMENT_ACK = 378;
        int SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT_ACK = 379;
        int SAFETY_POST_COLLISION_BRAKING_ACK = 3360;
        int SAFETY_ELECTRIC_POWER_STEERING_DEFAULT_ACK = 380;
        int SAFETY_PADDLE_SHIFTERS_ACK = 381;
        int SAFETY_POWER_SIDE_STEP_ACK = 382;
        int SAFETY_HILL_START_ASSIST_ACK = 383;
        int SAFETY_TIRE_FILL_ASSIST_ACK = 387;
        int KEY_SENSE_ACK = 388;
        int KEYSENSE_AUTOMATIC_EMERGENCY_BRAKING_ACK = 389;
        int KEYSENSE_BLIND_SPOT_ALERT_ACK = 393;
        int KEYSENSE_MAXIMUM_VEHICLE_SPEED_ACK = 394;
        int KEYSENSE_START_UP_FUEL_LEVEL_MESSAGE_ACK = 395;
        int KEYSENSE_EARLIER_LOW_FUEL_ALERT_ACK = 396;
        int KEYSENSE_FORWARD_COLLISION_WARNING_ACK = 397;
        int KEYSENSE_FORWARD_COLLISION_SENSITIVITY_ACK = 398;
        int KEYSENSE_FORWARD_COLLISION_WARNING_ACTIVE_BREAKING_ACK = 399;
        int LANGUAGE_ACK = 400;
        int DISPLAY_ACK = 401;
        int DISPLAY_MODE_ACK = 402;
        int DISPLAY_BRIGHTNESS_HEADLIGHTS_ON_ACK = 403;
        int DISPLAY_BRIGHTNESS_HEADLIGHTS_OFF_ACK = 404;
        int DISPLAY_SET_THEME_ACK = 405;
        int DISPLAY_UNITS_ACK = 406;
        int TOUCH_SCREEN_BEEP_ACK = 407;
        int SHOW_MAIN_CATEGORY_BAR_LABELS_ACK = 408;
        int SYSTEM_TEXT_SIZE_ACK = 409;
        int FUEL_SAVER_DISPLAY_IN_CLUSTER_ACK = 410;
        int PHONE_POP_UPS_DISPLAY_IN_CLUSTER_ACK = 411;
        int READY_TO_DRIVE_POP_UP_ACK = 412;
        int DISPLAY_SELEC_TERRAIN_THEME_ACK = 413;
        int DISPLAY_SELEC_TRACK_THEME_ACK = 414;
        int DISPLAY_JEEP_1_ACK = 415;
        int DISPLAY_JEEP_2_ACK = 416;
        int DISPLAY_JEEP_3_ACK = 417;
        int DISPLAY_JEEP_4_ACK = 418;
        int DISPLAY_FIAT_1_ACK = 419;
        int DISPLAY_FIAT_2_ACK = 420;
        int DISPLAY_FIAT_3_ACK = 421;
        int DISPLAY_FIAT_4_ACK = 422;
        int CLOCK_AND_DATE_ACK = 423;
        int SYNC_TIME_WITH_GPS_ACK = 424;
        int SET_TIME_HOURS_ACK = 425;
        int SET_TIME_MINUTES_ACK = 426;
        int TIME_FORMAT_ACK = 427;
        int SHOW_TIME_IN_STATUS_BAR_ACK = 428;
        int SET_DATE_ACK = 429;
        int SET_DATE_DAY_ACK = 430;
        int SET_DATE_MONTH_ACK = 431;
        int SET_DATE_YEAR_ACK = 432;
        int DATE_DD_MM_YY_ACK = 433;
        int DATE_MM_DD_YY_ACK = 434;
        int DATE_YY_MM_DD_ACK = 435;
        int ACCESSIBILITY_SETTINGS_ACK = 436;
        int VIDEO_BUTTON_PLAYBACK_ACK = 437;
        int AUTOMATIC_EMERGENCY_BRAKING_FORWORD_COLLISION_WARNING_ACK = 438;
        int AUTOMATIC_EMERGENCY_BRAKING_FORWORD_COLLISION_SENSITIVITY_ACK = 439;
        int AUTOMATIC_EMERGENCY_FORWORD_COLLISION_WARNING_ACTIVE_BREAKING_ACK = 440;
        int AUTOMATIC_EMERGENCY_BRAKING_ACTIVE_BRAKING_ACK = 441;
        int BRAKES_ACK = 442;
        int BRAKES_HOLD_N_GO_ACK = 443;
        int BRAKES_AUTO_PARK_BRAKE_ACK = 444;
        int BRAKES_BRAKE_SERVICE_ACK = 445;
        int ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT_ACK = 446;
        int ACTIVE_LANE_MANAGEMENT_LANE_SENSITIVITY_ACK = 447;
        int ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH_ACK = 448;
        int ACTIVE_LANE_MANAGEMENT_STEERING_ASSIST_STRENGTH_ACK = 449;
        int GEOLOCATION_ACK = 450;
        int SOFTWARE_UPDATES_ACK = 451;
        int SOFTWARE_DOWNLOADS_OVER_WIFI_ACK = 452;
        int RESET_ACK = 453;
        int RESET_APP_DRAWER_TO_DEFAULT_ORDER_ACK = 454;
        int RESET_RESTORE_APPS_ACK = 455;
        int RESET_RESTORE_SETTINGS_TO_DEFAULT_ACK = 456;
        int RESET_CLEAR_PERSONAL_DATA_ACK = 457;
        int RESET_MODEM_RESET_ACK = 458;
        int TIME_CONVERSION_ACK = 459;
        int FORMAT_12_24_ACK = 460;
        int SDW_SETTING_ACK = 461;
        int SDW_CHIME_VOLUME_ACK = 462;
        int NOTIFICATION_ACK = 463;
        int NOTIFICATION_APP_DRAWER_FAVORITING_POPUPS_ACK = 464;
        int NOTIFICATION_APP_DRAWER_UNFAVORITING_POPUPS_ACK = 465;
        int NOTIFICATION_NEW_TEXT_MSG_POPUP_ACK = 466;
        int NOTIFICATION_MISSED_CALLS_MESSAGE_ACK = 467;
        int NOTIFICATION_NAVIGATION_POPUP_ACK = 468;
        int NOTIFICATION_TOUCH_KEY_SCREEN_EVENT_ACK = 575;
        int EXTERNAL_TEMP_ACK = 469;
        int ENGINEERING_MODE_ACK = 470;
        int DISPLAY_PHONE_REPETITION_ACK = 471;
        int DISPLAY_NAV_TURN_BY_TURN_ACK = 472;
        int RESET_WIFI_PASSWORD_PROJECTION_ACK = 473;

        int RESET_TRIP_A_ACK = 474;
        int RESET_TRIP_B_ACK = 475;
        int DEALER_MODE_ACK = 476;
        int ANTI_THEFT_ACK = 477;
        int COMPASS_ACK = 478;
        int PHONE_BLUETOOTH_ACK = 479;
        int DEVICE_MAMAGER_ACK = 480;
        int DO_NOT_DISTURB_ALL_ACK = 481;
        int DO_NOT_DISTURB_MODE_ACK = 482;
        int ENABLE_TWO_ACTIVE_PHONES_ACK = 483;
        int PHONE_POPUPS_DISPLAYED_IN_CLUSTER_ACK = 484;
        int AUDIO_ACK = 485;
        int BALANCE_FADE_ACK = 486;
        int EQUALIZER_ACK = 487;
        int SPEED_ADJUSTED_VOLUME_ACK = 488;
        int SURROUND_SOUND_ACK = 489;
        int LOUDNESS_ACK = 490;
        int AUX_VOLUME_OFFSET_ACK = 491;
        int AUTO_PLAY_ACK = 492;
        int AUTO_ON_RADIO_ACK = 493;
        int RADIO_OFF_WITH_DOOR_ACK = 494;
        int VOLUME_ADJUSTMENT_ACK = 495;
        int EQUALIZER_BASS_ACK = 496;
        int EQUALIZER_MIDDLE_ACK = 497;
        int EQUALIZER_TERBLE_ACK = 498;
        int BALANCE_FADE_BALANCE_ACK = 499;
        int BALANCE_FADE_FADE_ACK = 500;
        int VOLUME_VOICE_ACK = 501;
        int VOLUME_PHONE_ACK = 502;
        int VOLUME_MEDIA_ACK = 503;
        int VOLUME_NAVIGATION_ACK = 504;
        int AUDIO_AUTO_ON_RADIO_ACK = 506;
        int VOLUME_RINGTONE_ACK = 505;
        int AUDIO_RADIO_OFF_WITH_DOOR_ACK = 507;
        int BALANCE_FADE_BALANCE_AXIS_POINT_ACK = 508;
        int BALANCE_FADE_FADE_AXIS_POINT_ACK = 509;
        int PAM_ALERT_MODE_ACK = 510;
        int PAM_ALERT_FRONT_VOLUME_ACK = 511;
        int PAM_ALERT_REAR_VOLUME_ACK = 512;
        int HOUR_MODE_ACK = 513;
        int LAST_MODE_ACK = 514;
        int CAMERA_ACK = 515;
        int PARK_VIEW_CAMERA_DELAY_ACK = 516;
        int PARK_VIEW_CAMERA_ACTIVE_GUIDELINES_ACK = 517;
        int MY_PROFILE_ACK = 518;
        int MY_PROFILE_MORE_OPTIONS_ACK = 519;
        int MY_PROFILE_LANGUAGE_ACK = 520;
        int MY_PROFILE_SET_THEME_ACK = 521;
        int MY_PROFILE_TIME_FORMAT_ACK = 522;
        int MY_PROFILE_AUDIO_ACK = 523;
        int MY_PROFILE_UNITS_ACK = 524;
        int MY_PROFILE_UNIT_SETTINGS_ACK = 525;
        int DROWSY_DRIVER_ALERT_ACK = 526;
        int MASSAGE_POP_UP_DISPLAYED_WITH_BUTTON_PRESS_ACK = 527;
        int DOORS_SOUND_HORN_WITH_LOCK_UNLOCK_ACK = 529;
        int CAMERA_DYNAMIC_GRID_ACK = 530;
        int SEAT_BELT_PULL_ACK = 531;
        int HIGHWAY_ASSIST_ACK = 532;
        int STEERING_WHEEL_VIBRATION_ACK = 533;
        int SCREEN_ON_OFF_ACK = 534;
        int SHOW_IGN_OFF_POPUP_ACK = 535;
        int SHOW_CANCELABLE_IGN_OFF_POPUP_ACK = 536;
        int SAFETY_LANE_SENSE_ACK = 537;
        int THREE_WAY_CALL_STATUS_ACK = 538;
        int ANTI_THEFT_STATUS_ACK = 539;
        int SHOW_SETTING_SAVED_POPUP_ACK = 540;
        int REAR_CAMERA_STATUS_ACK = 541;
        int DATE_FORMAT_ACK = 542;
        int RESET_POPUP_CANCEL_ACK = 543;
        int SYSTEM_INFORMATION_ACK = 544;
        int SYSTEM_ENCRYPTION_AND_CREDENTIALS_ACK = 545;
        int SYSTEM_OPENING_LINKS_ACK = 546;
        int SYSTEM_VERSION_INFO_ACK = 547;
        int SYSTEM_LICENSE_INFO_ACK = 548;
        int SYSTEM_FCC_ID_ACK = 549;
        int ENCRYPT_IMPORT_CREDENTIALS_ACK = 550;
        int ENCRYPT_VIEW_MODIFY_CREDENTIALS_ACK = 551;
        int ENCRYPT_STORAGE_TYPE_ACK = 552;
        int ENCRYPT_TRUSTED_CREDENTIALS_ACK = 553;
        int ENCRYPT_ENCRYPT_DEVICE_ACK = 554;
        int VERSION_BUILD_NUMBER_ACK = 555;
        int VERSION_ANDROID_VERSION_ACK = 556;
        int VERSION_SECURITY_PATCH_LEVEL_ACK = 557;
        int VERSION_KERNEL_VERSION_ACK = 558;
        int VERSION_DEVICE_MODEL_ACK = 559;
        int RESET_FACTORY_RESET_ACK = 560;
        int LICENSE_INFO_THIRD_PARTY_LICENSES_ACK = 561;
        int LICENSE_INFO_SYSTEM_WEBVIEW_LICENSES_ACK = 562;
        int ENCRYPT_TRUSTED_CREDENTIALS_SYSTEM_ACK = 563;
        int ENCRYPT_TRUSTED_CREDENTIALS_USER_ACK = 564;
        int OPENING_LINKS_INSTANT_APPS_ACK = 565;
        int OPENING_LINKS_INSTALLED_APPS_ACK = 566;
        int DEVELOPER_OPTIONS_ACK = 567;
        int SAM_STATUS_ACK = 568;
        int BATTERY_RESET_RECEIVED_ACK = 569;
        int DEV_OPTION_AVAILABILITY_ACK = 570;
        int TRAILER_REVERSE_GUIDANCE_ACK = 3306;
        int TRAILER_SURROUND_CAMERA_ACK = 3400;
        int TRAILER_LENGTH_ACK = 3401;
        int TRAILER_WIDTH_ACK = 3402;
        int TRAILER_CAMERA_HEIGHT_ACK = 3403;
        int TRAILER_TYPE_ACK = 3404;
        int NOTIFICATION_SOUND_ACK = 3305;
        int TRAILER_TYPE_CONVENTIONAL_ACK = 3427;
        int TRAILER_TYPE_GOOSENECK_FIFTH_WHEEL_ACK = 3428;
        int TRAILER_CONNECTION_STATUS_ACK = 3429;
        int TRAILER_PROGRAM_STATUS_ACK = 3430;

        int SET_UP_ALL_TIRES_ACK = 3346;
        int REPLACE_SINGLE_TIRE_ACK = 3347;
        int SET_TARGET_TIRE_PRESSURE_ACK = 3348;
        int DELETE_TIRE_SETTINGS_ACK = 3349;

        int SET_UP_ALL_TIRES_ERR = 3646;
        int REPLACE_SINGLE_TIRE_ERR = 3647;
        int SET_TARGET_TIRE_PRESSURE_ERR = 3648;
        int DELETE_TIRE_SETTINGS_ERR = 3649;
        int NUMBER_OF_AXLES_ACK = 3361;
        int NUMBER_OF_TIRES_ACK = 3362;

        int UNITS_ERR = 601;
        int UNITS_DISTANCE_ERR = 602;
        int UNITS_TEMPERATURE_ERR = 603;
        int UNITS_SPEED_ERR = 604;
        int UNITS_PRESSURE_ERR = 605;
        int UNITS_TORQUE_ERR = 606;
        int UNITS_FUEL_CONSUMPTION_ERR = 607;
        int UNITS_POWER_ERR = 608;
        int LIGHTS_ERR = 609;
        int LIGHT_CORNERING_LIGHTS_ERR = 610;
        int LIGHT_HEADLIGHT_SENSITIVITY_ERR = 611;
        int LIGHT_HEADLIGHT_OFF_DELAY_ERR = 612;
        int LIGHT_GREETING_LIGHTS_ERR = 613;
        int LIGHT_AUTO_DIM_HIGH_BEAMS_ERR = 614;
        int LIGHT_DAYTIME_RUNNING_LIGHTS_ERR = 615;
        int LIGHT_INTERIOR_AMBIENT_LIGHTING_ERR = 616;
        int LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH_ERR = 617;
        int LIGHT_HEADLIGHTS_WITH_WIPERS_ERR = 618;
        int LIGHT_STEERING_DIRECTED_LIGHTS_ERR = 619;
        int LIGHT_HEADLIGHT_DIP_ERR = 620;
        int LIGHT_FLASH_LIGHTS_WITH_LOCK_ERR = 621;
        int LIGHT_FLASH_LIGHTS_WITH_SLIDING_DOOR_ERR = 622;
        int LIGHT_REAR_GUIDANCE_CARGO_LIGHTS_ERR = 623;
        int MIRRORS_ERR = 624;
        int MIRROR_RAIN_SENSOR_ERR = 625;
        int MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE_ERR = 626;
        int MIRROR_AUTO_FOLDING_SIDE_MIRRORS_ERR = 627;
        int MIRROR_HEADLIGHTS_WITH_WIPERS_ERR = 628;
        int DOORS_AND_LOCK_ERR = 629;
        int DOORS_SOUND_HORN_WITH_LOCK_ERR = 630;
        int DOORS_AUTO_UNLOCK_ON_EXIT_ERR = 631;
        int DOORS_AUTO_DOOR_LOCKS_ERR = 632;
        int DOORS_FLASH_LIGHTS_WITH_LOCK_ERR = 633;
        int DOORS_SOUND_HORN_WITH_REMOTE_START_ERR = 634;
        int DOORS_PASSIVE_ENTRY_ERR = 635;
        int DOORS_REMOTE_DOOR_UNLOCK_ERR = 636;
        int DOORS_FIRST_PRESS_OF_KEY_FOB_UNLOCKS_ERR = 637;
        int DOORS_PASSIVE_ENTRY_UNLOCK_ERR = 638;
        int DOORS_PERSONAL_SETTINGS_LINKED_TO_KEY_FOB_ERR = 639;
        int DOORS_POWER_LIFT_GATE_ALERT_ERR = 640;
        int DOORS_SLIDING_DOOR_ALERT_ERR = 641;
        int DOORS_FLASH_LIGHTS_WITH_SLIDING_DOOR_ERR = 642;
        int DOORS_HANDS_FREE_POWER_LIFT_GATE_ERR = 643;
        int DOORS_HANDS_FREE_POWER_SLIDING_DOOR_ERR = 644;
        int SUSPENSION_ERR = 645;
        int SUSPENSION_SOUND_HORN_WITH_LOWER_ERR = 646;
        int SUSPENSION_FLASH_LIGHTS_WITH_LOWER_ERR = 647;
        int SUSPENSION_AUTO_ENTRY_OR_EXIT_SUSPENSION_ERR = 648;
        int SUSPENSION_DISPLAY_SUSPENSION_MESSAGES_ERR = 649;
        int SUSPENSION_AERO_MODE_ERR = 650;
        int SUSPENSION_TIRE_JACK_MODE_ERR = 651;
        int SUSPENSION_AUXILIARY_MODE_ERR = 652;
        int SUSPENSION_TRANSPORT_MODE_ERR = 653;
        int SUSPENSION_WHEEL_ALIGNMENT_ERR = 654;
        int KEY_OFF_OPTIONS_ERR = 655;
        int KEY_OFF_OPTIONS_EASY_EXIT_SEAT_ERR = 656;
        int KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY_ERR = 657;
        int KEY_OFF_OPTIONS_DOORS_ON_KEY_OFF_POWER_DELAY_ERR = 658;
        int KEY_OFF_OPTIONS_DOORS_OFF_KEY_OFF_POWER_DELAY_ERR = 659;
        int KEY_OFF_OPTIONS_RADIO_OFF_DELAY_ERR = 660;
        int KEY_OFF_OPTIONS_RADIO_OFF_WITH_DOOR_ERR = 661;
        int KEY_OFF_OPTIONS_WINDOWS_WITH_KEY_FOB_ERR = 662;
        int KEY_OFF_OPTIONS_HEAD_LIGHT_OFF_DELAY_ERR = 663;
        int KEY_OFF_OPTIONS_AUTO_ENTRY_EXIT_SUSPENSION_ERR = 664;
        int DNA_MESSAGE_MAIN_ERR = 665;
        int DNA_MESSAGE_ERR = 666;
        int SAFETY_AND_ASSISTANCE_ERR = 667;
        int SAFETY_SIDE_DISTANCE_WARNING_ERR = 668;
        int SAFETY_BLIND_SPOT_ALERT_ERR = 669;
        int SAFETY_LANE_SENSE_STRENGTH_ERR = 670;
        int SAFETY_LANE_SENSE_WARNING_ERR = 671;
        int SAFETY_CHIME_VOLUME_ERR = 672;
        int SAFETY_AUTOMATIC_EMERGENCY_BRAKING_ERR = 673;
        int SAFETY_TRAFFIC_SIGN_ASSIST_ERR = 674;
        int SAFETY_TRAFFIC_SIGN_ASSIST_WARNING_ERR = 675;
        int SAFETY_NEW_SPEED_ZONE_INDICATION_ERR = 676;
        int SAFETY_INTELLIGENT_SPEED_LIMITER_ERR = 677;
        int SAFETY_ACTIVE_LANE_MANAGEMENT_ERR = 678;
        int SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT_ERR = 679;
        int SAFETY_POST_COLLISION_BRAKING_ERR = 3660;
        int SAFETY_ELECTRIC_POWER_STEERING_DEFAULT_ERR = 680;
        int SAFETY_PADDLE_SHIFTERS_ERR = 681;
        int SAFETY_POWER_SIDE_STEP_ERR = 682;
        int SAFETY_HILL_START_ASSIST_ERR = 683;
        int SAFETY_TIRE_FILL_ASSIST_ERR = 687;
        int KEY_SENSE_ERR = 688;
        int KEYSENSE_AUTOMATIC_EMERGENCY_BRAKING_ERR = 689;
        int KEYSENSE_BLIND_SPOT_ALERT_ERR = 693;
        int KEYSENSE_MAXIMUM_VEHICLE_SPEED_ERR = 694;
        int KEYSENSE_START_UP_FUEL_LEVEL_MESSAGE_ERR = 695;
        int KEYSENSE_EARLIER_LOW_FUEL_ALERT_ERR = 696;
        int KEYSENSE_FORWARD_COLLISION_WARNING_ERR = 697;
        int KEYSENSE_FORWARD_COLLISION_SENSITIVITY_ERR = 698;
        int KEYSENSE_FORWARD_COLLISION_WARNING_ACTIVE_BREAKING_ERR = 699;
        int LANGUAGE_ERR = 700;
        int DISPLAY_ERR = 701;
        int DISPLAY_MODE_ERR = 702;
        int DISPLAY_BRIGHTNESS_HEADLIGHTS_ON_ERR = 703;
        int DISPLAY_BRIGHTNESS_HEADLIGHTS_OFF_ERR = 704;
        int DISPLAY_SET_THEME_ERR = 705;
        int DISPLAY_UNITS_ERR = 706;
        int TOUCH_SCREEN_BEEP_ERR = 707;
        int SHOW_MAIN_CATEGORY_BAR_LABELS_ERR = 708;
        int SYSTEM_TEXT_SIZE_ERR = 709;
        int FUEL_SAVER_DISPLAY_IN_CLUSTER_ERR = 710;
        int PHONE_POP_UPS_DISPLAY_IN_CLUSTER_ERR = 711;
        int READY_TO_DRIVE_POP_UP_ERR = 712;
        int DISPLAY_SELEC_TERRAIN_THEME_ERR = 713;
        int DISPLAY_SELEC_TRACK_THEME_ERR = 714;
        int DISPLAY_JEEP_1_ERR = 715;
        int DISPLAY_JEEP_2_ERR = 716;
        int DISPLAY_JEEP_3_ERR = 717;
        int DISPLAY_JEEP_4_ERR = 718;
        int DISPLAY_FIAT_1_ERR = 719;
        int DISPLAY_FIAT_2_ERR = 720;
        int DISPLAY_FIAT_3_ERR = 721;
        int DISPLAY_FIAT_4_ERR = 722;
        int CLOCK_AND_DATE_ERR = 723;
        int SYNC_TIME_WITH_GPS_ERR = 724;
        int SET_TIME_HOURS_ERR = 725;
        int SET_TIME_MINUTES_ERR = 726;
        int TIME_FORMAT_ERR = 727;
        int SHOW_TIME_IN_STATUS_BAR_ERR = 728;
        int SET_DATE_ERR = 729;
        int SET_DATE_DAY_ERR = 730;
        int SET_DATE_MONTH_ERR = 731;
        int SET_DATE_YEAR_ERR = 732;
        int DATE_DD_MM_YY_ERR = 733;
        int DATE_MM_DD_YY_ERR = 734;
        int DATE_YY_MM_DD_ERR = 735;
        int ACCESSIBILITY_SETTINGS_ERR = 736;
        int VIDEO_BUTTON_PLAYBACK_ERR = 737;
        int AUTOMATIC_EMERGENCY_BRAKING_FORWORD_COLLISION_WARNING_ERR = 738;
        int AUTOMATIC_EMERGENCY_BRAKING_FORWORD_COLLISION_SENSITIVITY_ERR = 739;
        int AUTOMATIC_EMERGENCY_FORWORD_COLLISION_WARNING_ACTIVE_BREAKING_ERR = 740;
        int AUTOMATIC_EMERGENCY_BRAKING_ACTIVE_BRAKING_ERR = 741;
        int BRAKES_ERR = 742;
        int BRAKES_HOLD_N_GO_ERR = 743;
        int BRAKES_AUTO_PARK_BRAKE_ERR = 744;
        int BRAKES_BRAKE_SERVICE_ERR = 745;
        int ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT_ERR = 746;
        int ACTIVE_LANE_MANAGEMENT_LANE_SENSITIVITY_ERR = 747;
        int ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH_ERR = 748;
        int ACTIVE_LANE_MANAGEMENT_STEERING_ASSIST_STRENGTH_ERR = 749;
        int GEOLOCATION_ERR = 750;
        int SOFTWARE_UPDATES_ERR = 751;
        int SOFTWARE_DOWNLOADS_OVER_WIFI_ERR = 752;
        int RESET_ERR = 753;
        int RESET_APP_DRAWER_TO_DEFAULT_ORDER_ERR = 754;
        int RESET_RESTORE_APPS_ERR = 755;
        int RESET_RESTORE_SETTINGS_TO_DEFAULT_ERR = 756;
        int RESET_CLEAR_PERSONAL_DATA_ERR = 757;
        int RESET_MODEM_RESET_ERR = 758;
        int TIME_CONVERSION_ERR = 759;
        int FORMAT_12_24_ERR = 760;
        int SDW_SETTING_ERR = 761;
        int SDW_CHIME_VOLUME_ERR = 762;
        int NOTIFICATION_ERR = 763;
        int NOTIFICATION_APP_DRAWER_FAVORITING_POPUPS_ERR = 764;
        int NOTIFICATION_APP_DRAWER_UNFAVORITING_POPUPS_ERR = 765;
        int NOTIFICATION_NEW_TEXT_MSG_POPUP_ERR = 766;
        int NOTIFICATION_MISSED_CALLS_MESSAGE_ERR = 767;
        int NOTIFICATION_NAVIGATION_POPUP_ERR = 768;
        int NOTIFICATION_TOUCH_KEY_SCREEN_EVENT_ERR = 576;
        int EXTERNAL_TEMP_ERR = 769;
        int ENGINEERING_MODE_ERR = 770;
        int DISPLAY_PHONE_REPETITION_ERR = 771;
        int DISPLAY_NAV_TURN_BY_TURN_ERR = 772;
        int RESET_TRIP_A_ERR = 774;
        int RESET_TRIP_B_ERR = 775;
        int DEALER_MODE_ERR = 776;
        int ANTI_THEFT_ERR = 777;
        int COMPASS_ERR = 778;
        int PHONE_BLUETOOTH_ERR = 779;
        int DEVICE_MAMAGER_ERR = 780;
        int DO_NOT_DISTURB_ALL_ERR = 781;
        int DO_NOT_DISTURB_MODE_ERR = 782;
        int ENABLE_TWO_ACTIVE_PHONES_ERR = 783;
        int PHONE_POPUPS_DISPLAYED_IN_CLUSTER_ERR = 784;
        int AUDIO_ERR = 785;
        int BALANCE_FADE_ERR = 786;
        int EQUALIZER_ERR = 787;
        int SPEED_ADJUSTED_VOLUME_ERR = 788;
        int SURROUND_SOUND_ERR = 789;
        int LOUDNESS_ERR = 790;
        int AUX_VOLUME_OFFSET_ERR = 791;
        int AUTO_PLAY_ERR = 792;
        int AUTO_ON_RADIO_ERR = 793;
        int RADIO_OFF_WITH_DOOR_ERR = 794;
        int VOLUME_ADJUSTMENT_ERR = 795;
        int EQUALIZER_BASS_ERR = 796;
        int EQUALIZER_MIDDLE_ERR = 797;
        int EQUALIZER_TERBLE_ERR = 798;
        int BALANCE_FADE_BALANCE_ERR = 799;
        int BALANCE_FADE_FADE_ERR = 800;
        int VOLUME_VOICE_ERR = 801;
        int VOLUME_PHONE_ERR = 802;
        int VOLUME_MEDIA_ERR = 803;
        int VOLUME_NAVIGATION_ERR = 804;
        int AUDIO_AUTO_ON_RADIO_ERR = 806;
        int AUDIO_RADIO_OFF_WITH_DOOR_ERR = 807;
        int BALANCE_FADE_BALANCE_AXIS_POINT_ERR = 808;
        int BALANCE_FADE_FADE_AXIS_POINT_ERR = 809;
        int PAM_ALERT_MODE_ERR = 810;
        int PAM_ALERT_FRONT_VOLUME_ERR = 811;
        int PAM_ALERT_REAR_VOLUME_ERR = 812;
        int HOUR_MODE_ERR = 813;
        int LAST_MODE_ERR = 814;
        int CAMERA_ERR = 815;
        int PARK_VIEW_CAMERA_DELAY_ERR = 816;
        int PARK_VIEW_CAMERA_ACTIVE_GUIDELINES_ERR = 817;
        int MY_PROFILE_ERR = 818;
        int MY_PROFILE_MORE_OPTIONS_ERR = 819;
        int MY_PROFILE_LANGUAGE_ERR = 820;
        int MY_PROFILE_SET_THEME_ERR = 821;
        int MY_PROFILE_TIME_FORMAT_ERR = 822;
        int MY_PROFILE_AUDIO_ERR = 823;
        int MY_PROFILE_UNITS_ERR = 824;
        int MY_PROFILE_UNIT_SETTINGS_ERR = 825;
        int DROWSY_DRIVER_ALERT_ERR = 826;
        int MASSAGE_POP_UP_DISPLAYED_WITH_BUTTON_PRESS_ERR = 827;
        int RESET_WIFI_PASSWORD_PROJECTION_ERR = 828;
        int DOORS_SOUND_HORN_WITH_LOCK_UNLOCK_ERR = 829;
        int CAMERA_DYNAMIC_GRID_ERR = 830;
        int SEAT_BELT_PULL_ERR = 831;
        int HIGHWAY_ASSIST_ERR = 832;
        int STEERING_WHEEL_VIBRATION_ERR = 833;
        int SCREEN_ON_OFF_ERR = 834;
        int SHOW_IGN_OFF_POPUP_ERR = 835;
        int SHOW_CANCELABLE_IGN_OFF_POPUP_ERR = 836;
        int SAFETY_LANE_SENSE_ERR = 837;
        int THREE_WAY_CALL_STATUS_ERR = 838;
        int ANTI_THEFT_STATUS_ERR = 839;
        int SHOW_SETTING_SAVED_POPUP_ERR = 840;
        int REAR_CAMERA_STATUS_ERR = 841;
        int DATE_FORMAT_ERR = 842;
        int RESET_POPUP_CANCEL_ERR = 843;
        int SYSTEM_INFORMATION_ERR = 844;
        int SYSTEM_ENCRYPTION_AND_CREDENTIALS_ERR = 845;
        int SYSTEM_OPENING_LINKS_ERR = 846;
        int SYSTEM_VERSION_INFO_ERR = 847;
        int SYSTEM_LICENSE_INFO_ERR = 848;
        int SYSTEM_FCC_ID_ERR = 849;
        int ENCRYPT_IMPORT_CREDENTIALS_ERR = 850;
        int ENCRYPT_VIEW_MODIFY_CREDENTIALS_ERR = 851;
        int ENCRYPT_STORAGE_TYPE_ERR = 852;
        int ENCRYPT_TRUSTED_CREDENTIALS_ERR = 853;
        int ENCRYPT_ENCRYPT_DEVICE_ACK_ERR = 854;
        int VERSION_BUILD_NUMBER_ERR = 855;
        int VERSION_ANDROID_VERSION_ERR = 856;
        int VERSION_SECURITY_PATCH_LEVEL_ERR = 857;
        int VERSION_KERNEL_VERSION_ERR = 858;
        int VERSION_DEVICE_MODEL_ERR = 859;
        int RESET_FACTORY_RESET_ERR = 860;
        int LICENSE_INFO_THIRD_PARTY_LICENSES_ERR = 861;
        int LICENSE_INFO_SYSTEM_WEBVIEW_LICENSES_ERR = 862;
        int ENCRYPT_TRUSTED_CREDENTIALS_SYSTEM_ERR = 863;
        int ENCRYPT_TRUSTED_CREDENTIALS_USER_ERR = 864;
        int OPENING_LINKS_INSTANT_APPS_ERR = 865;
        int OPENING_LINKS_INSTALLED_APPS_ERR = 866;
        int DEVELOPER_OPTIONS_ERR = 867;
        int SAM_STATUS_ERR = 868;
        int BATTERY_RESET_RECEIVED_ERR = 869;
        int DEV_OPTION_AVAILABILITY_ERR = 870;
        int NOTIFICATION_SOUND_ERR = 3605;
        int TRAILER_REVERSE_GUIDANCE_ERR = 3606;
        int TRAILER_SURROUND_CAMERA_ERR = 3700;
        int TRAILER_LENGTH_ERR = 3701;
        int TRAILER_WIDTH_ERR = 3702;
        int TRAILER_CAMERA_HEIGHT_ERR = 3703;
        int TRAILER_TYPE_ERR = 3704;
        int TRAILER_TYPE_CONVENTIONAL_ERR = 3727;
        int TRAILER_TYPE_GOOSENECK_FIFTH_WHEEL_ERR = 3728;
        int TRAILER_PROGRAM_STATUS_ERR = 3730;

        int NUMBER_OF_AXLES_ERR = 3661;
        int NUMBER_OF_TIRES_ERR = 3662;

        int PROXI_CORNERING_LIGHT  = 901;
        int PROXI_GREETING_LIGHTS_MENU  = 902;
        int PROXI_HALF_TORQUE_SENSIBILITY  = 903;
        int PROXI_SIDE_DISTANCE_WARNING  = 904;
        int PROXI_RAIN_SENSOR  = 905;
        int PROXI_ODO_UNITS_CHANGE  = 906;
        int PROXI_TYRE_PRESSURE_UNIT_MENU  = 907;
        int PROXI_EXTERNAL_TEMPERATURE_SENSOR  = 908;
        int PROXI_FUEL_TYPE  = 909;
        int PROXI_DRL_MENU_ENABLE  = 910;
        int PROXI_TWILIGHT_SENSOR  = 911;
        int PROXI_CAN_NODE_51  = 912;
        int PROXI_CAN_NODE_52  = 913;
        int PROXI_COUNTRY_CODE  = 914;
        int PROXI_PASSIVE_ENTRY_MENU  = 915;
        int PROXI_REMOTE_DOOR_UNLOCK_MENU  = 916;
        int PROXI_SOUND_HORN_REMOTE_START_MENU  = 917;
        int PROXI_AUTO_DOOR_UNLOCK_MENU  = 918;
        int PROXI_HORN_CHIRP_MENU  = 919;
        int PROXI_AUTO_CLOSE_MENU  = 920;
        int PROXI_FLASH_LIGHT_WITH_LOCK_MENU  = 921;
        int PROXI_AHBM_FEATURE_MENU  = 922;
        int PROXI_AMBIENT_LIGHTING_FUNCTION  = 923;
        int PROXI_AMBIENT_DIMMER_SWITCH = 924;
        int PROXI_SELEC_TRACK_THEME = 925;
        int PROXI_SELEC_TERRAIN_THEME = 926;
        int PROXI_BUILD_CONFIGURATION_2 = 927;
        int PROXI_CLUSTER_DISPLAY_TYPE = 928;
        int PROXI_HALF_HMI_SETTING = 929;
        int PROXI_CAN_NODE_24 = 930;
        int PROXI_ADDITIONAL_LANGUAGES = 931;
        int PROXI_AUX_AVAILABILITY = 932;
        int PROXI_MARKET_AREA = 933;
        int CHECK_FOR_SOFTWARE_UPDATES = 934;
        int PROXI_REAR_VIEW_CAMERA = 935;
        int PROXI_CAN_NODE_35 = 936;
        int PROXI_SWITCH_OFF_TIME = 937;
        int PROXI_MODEL_YEAR = 938;
        int PROXI_VEHICLE_LINE_CONFIGURATION = 939;
        int PROXI_PAM_CONFIGURATION = 940;
        int PROXI_TEMPERATURE_DISPLAY = 941;
        int PROXI_VEHICLE_MODEL = 942;
        int PROXI_STOP_AND_START_CFG = 943;
        int PROXI_HYBRID_TYPE = 944;
        int PROXI_DRIVER_SIDE = 945;
        int PROXI_HEATED_SEAT_LEVELS = 946;
        int PROXI_HEATED_STEERING_LEVELS = 947;
        int PROXI_AUTO_PARK_BRAKE = 948;
        int PROXI_BLIND_SPOT_MONITORING = 949;
        int PROXI_DROWSY_DRIVER_ALERT = 950;
        int PROXI_BRAKES_HOLD_N_GO = 951;
        int PROXI_TRAFFIC_SIGN_RECOGNITION_MENU = 952;
        int PROXI_INTELLIGENT_SPEED_FUNCTION_MENU = 953;
        int PROXI_REMOTE_START = 954;
        int PROXI_OFF_ROAD = 955;
        int PROXI_FWD_FACING_CAMERA = 956;
        int PROXI_GEOLOCATION = 957;
        int PROXI_PHONE_REPETITION_MENU = 958;
        int PROXI_SMMD_PRESENT = 959;
        int PROXI_SURROUND_VIEW_CAMERA = 960;
        int PROXI_CVPAM_PRESENCE = 961;
        int PROXI_CAN_NODE_81 = 962;



        int DRIVER_DISTRACTION_JUDGEMENT_TYPE_3 = 1201;
        int DRIVER_DISTRACTION_JUDGEMENT_TYPE_4 = 1202;

        int PROXI_GPS_PRESENCE = 1203;
        int PROXI_NAV_PRESENCE = 1204;

        int PROXI_AUTO_ON_DRIVER_COMFORT_MENU = 3650;
        int PROXI_DISABLE_DISPLAY_RADIO_CLOCK = 3651;
        int PROXI_PNET_GPS_PRESENCE = 3652;

        int DAY_NIGHT_STATUS = 1205;
        int DISPLAY_AUTOSHOW_OFF = 1206;
        int PROXI_PHONE_REPETITION = 1207;

        int PROXI_DUAL_REAR_WHEEL = 3643;
        int PROXI_MAX_LOAD_PRESSURE_FRONT_TIRE = 3644;
        int PROXI_MAX_LOAD_PRESSURE_REAR_TIRE = 3645;

        int PARK_VIEW_CAMERA_REAR_DOOR = 1208;
        int SYSTEM_SETTING_SERVICE_READY = 1209;
        int SECOND_APP_PACKAGES_LIST = 1432;
        int SECOND_APP_POPUP_STATUS = 1433;

        //Radio Emergency Alarm kinf newly added
        int RADIO_EMERGENCY_ALARM_REQ = 1436;
        int RADIO_EMERGENCY_ALARM_RES = 1437;
        int RADIO_EMERGENCY_ALARM_AVAILABILITY = 1438;
        int CLOCK_SETTINGS = 1210;
        int TBM_GPS_FAIL_STATUS = 1441;

        int SURROUND_SOUND_AVAILABILITY = 1442;

        int NOTIFY_TIME_SETTING_COMPLETION = 1444;
        int PROXI_NAV_REPETITION_MENU = 1445;
        int PROXI_THEMED_SOUNDS = 1446;
        int WELCOME_ONBOARD_SOUND = 1449;
        int WELCOME_ONBOARD_SOUND_ACK = 1450;
        int WELCOME_ONBOARD_SOUND_ERR = 1451;
        int TRAILER_MAIN_SETTING = 3007;
        int TRAILER_SETTING_CURRENT_TRAILER = 3008;
        int TRAILER_SETTING_CURRENT_TRAILER_ACK = 3308;
        int TRAILER_SETTING_CURRENT_TRAILER_ERR = 3608;
        int TRAILER_SETTING_TRAILER_NAME = 3009;
        int TRAILER_SETTING_TRAILER_NAME_ACK = 3309;
        int TRAILER_SETTING_TRAILER_NAME_ERR = 3609;
        int TRAILER_SETTING_BRAKING = 3010;
        int TRAILER_SETTING_BRAKING_ACK = 3310;
        int TRAILER_SETTING_BRAKING_ERR = 3610;
        int TRAILER_SETTING_TOW_NAV = 3011;
        int TRAILER_SETTING_TOW_NAV_ACK = 3311;
        int TRAILER_SETTING_TOW_NAV_ERR = 3611;
        int TRAILER_SETTING_TRAILER_REVERSE_STREEING = 3012;
        int TRAILER_SETTING_TRAILER_REVERSE_STREEING_ACK = 3312;
        int TRAILER_SETTING_TRAILER_REVERSE_STREEING_ERR = 3612;
        int TRAILER_SETTING_TRAILER_TYRE_PRESSURE = 3013;
        int TRAILER_SETTING_TRAILER_TYRE_PRESSURE_ACK = 3313;
        int TRAILER_SETTING_TRAILER_TYRE_PRESSURE_ERR = 3613;
        int TRAILER_SETTING_CURRENT_TRAILER_TRAILER1 = 3014;
        int TRAILER_SETTING_CURRENT_TRAILER_TRAILER1_ACK = 3314;
        int TRAILER_SETTING_CURRENT_TRAILER_TRAILER1_ERR = 3614;
        int TRAILER_SETTING_CURRENT_TRAILER_TRAILER2 = 3015;
        int TRAILER_SETTING_CURRENT_TRAILER_TRAILER2_ACK = 3315;
        int TRAILER_SETTING_CURRENT_TRAILER_TRAILER2_ERR = 3615;
        int TRAILER_SETTING_CURRENT_TRAILER_TRAILER3 = 3016;
        int TRAILER_SETTING_CURRENT_TRAILER_TRAILER3_ACK = 3316;
        int TRAILER_SETTING_CURRENT_TRAILER_TRAILER3_ERR = 3616;
        int TRAILER_SETTING_CURRENT_TRAILER_TRAILER4 = 3017;
        int TRAILER_SETTING_CURRENT_TRAILER_TRAILER4_ACK = 3317;
        int TRAILER_SETTING_CURRENT_TRAILER_TRAILER4_ERR = 3617;
        int TRAILER_SETTING_TRAILER_NAME_TRAILER = 3018;
        int TRAILER_SETTING_TRAILER_NAME_TRAILER_ACK = 3318;
        int TRAILER_SETTING_TRAILER_NAME_TRAILER_ERR = 3618;
        int TRAILER_SETTING_TRAILER_NAME_BOAT = 3019;
        int TRAILER_SETTING_TRAILER_NAME_BOAT_ACK = 3319;
        int TRAILER_SETTING_TRAILER_NAME_BOAT_ERR = 3619;
        int TRAILER_SETTING_TRAILER_NAME_CAR = 3020;
        int TRAILER_SETTING_TRAILER_NAME_CAR_ACK = 3320;
        int TRAILER_SETTING_TRAILER_NAME_CAR_ERR = 3620;
        int TRAILER_SETTING_TRAILER_NAME_CARGO = 3021;
        int TRAILER_SETTING_TRAILER_NAME_CARGO_ACK = 3321;
        int TRAILER_SETTING_TRAILER_NAME_CARGO_ERR = 3621;
        int TRAILER_SETTING_TRAILER_NAME_EQUIPMENT = 3022;
        int TRAILER_SETTING_TRAILER_NAME_EQUIPMENT_ACK = 3322;
        int TRAILER_SETTING_TRAILER_NAME_EQUIPMENT_ERR = 3622;
        int TRAILER_SETTING_BRAKING_L_E_S_N = 3023;
        int TRAILER_SETTING_BRAKING_L_E_S_N_ACK = 3323;
        int TRAILER_SETTING_BRAKING_L_E_S_N_ERR = 3623;
        int TRAILER_SETTING_BRAKING_HEAVY_ELECTRIC = 3024;
        int TRAILER_SETTING_BRAKING_HEAVY_ELECTRIC_ACK = 3324;
        int TRAILER_SETTING_BRAKING_HEAVY_ELECTRIC_ERR = 3624;
        int TRAILER_SETTING_BRAKING_H_E_O_H = 3025;
        int TRAILER_SETTING_BRAKING_H_E_O_H_ACK = 3325;
        int TRAILER_SETTING_BRAKING_H_E_O_H_ERR = 3625;
        int TRAILER_SETTING_BRAKING_L_E_O_H = 3026;
        int TRAILER_SETTING_BRAKING_L_E_O_H_ACK = 3326;
        int TRAILER_SETTING_BRAKING_L_E_O_H_ERR = 3626;
        int TRAILER_SETTING_TOW_NAV_SPECIFIC_NAV = 3027;
        int TRAILER_SETTING_TOW_NAV_SPECIFIC_NAV_ACK = 3327;
        int TRAILER_SETTING_TOW_NAV_SPECIFIC_NAV_ERR = 3627;
        int TRAILER_SETTING_TOW_NAV_TRAILER_INFO = 3028;
        int TRAILER_SETTING_TOW_NAV_TRAILER_INFO_ACK = 3328;
        int TRAILER_SETTING_TOW_NAV_TRAILER_INFO_ERR = 3628;
        int TRAILER_SETTING_TOW_NAV_TRAILER_ADV_INFO = 3029;
        int TRAILER_SETTING_TOW_NAV_TRAILER_ADV_INFO_ACK = 3329;
        int TRAILER_SETTING_TOW_NAV_TRAILER_ADV_INFO_ERR = 3629;
        int TRAILER_SETTING_TOW_NAV_TRAILER_COMMERCIAL_INFO = 3030;
        int TRAILER_SETTING_TOW_NAV_TRAILER_COMMERCIAL_INFO_ACK = 3330;
        int TRAILER_SETTING_TOW_NAV_TRAILER_COMMERCIAL_INFO_ERR = 3630;
        int TRAILER_SETTING_TOW_NAV_SPECIFIC_ALERT = 3031;
        int TRAILER_SETTING_TOW_NAV_SPECIFIC_ALERT_ACK = 3331;
        int TRAILER_SETTING_TOW_NAV_SPECIFIC_ALERT_ERR = 3631;
        int TRAILER_SETTING_TRAILER_NAME_DUMP = 3032;
        int TRAILER_SETTING_TRAILER_NAME_DUMP_ACK = 3332;
        int TRAILER_SETTING_TRAILER_NAME_DUMP_ERR = 3632;
        int TRAILER_SETTING_TRAILER_NAME_FLATBED = 3033;
        int TRAILER_SETTING_TRAILER_NAME_FLATBED_ACK = 3333;
        int TRAILER_SETTING_TRAILER_NAME_FLATBED_ERR = 3633;
        int TRAILER_SETTING_TRAILER_NAME_GOOSENECK = 3034;
        int TRAILER_SETTING_TRAILER_NAME_GOOSENECK_ACK = 3334;
        int TRAILER_SETTING_TRAILER_NAME_GOOSENECK_ERR = 3634;
        int TRAILER_SETTING_TRAILER_NAME_HORSE = 3035;
        int TRAILER_SETTING_TRAILER_NAME_HORSE_ACK = 3335;
        int TRAILER_SETTING_TRAILER_NAME_HORSE_ERR = 3635;
        int TRAILER_SETTING_TRAILER_NAME_LIVESTOCK = 3036;
        int TRAILER_SETTING_TRAILER_NAME_LIVESTOCK_ACK = 3336;
        int TRAILER_SETTING_TRAILER_NAME_LIVESTOCK_ERR = 3636;
        int TRAILER_SETTING_TRAILER_NAME_MOTORCYCLE = 3037;
        int TRAILER_SETTING_TRAILER_NAME_MOTORCYCLE_ACK = 3337;
        int TRAILER_SETTING_TRAILER_NAME_MOTORCYCLE_ERR = 3637;
        int TRAILER_SETTING_TRAILER_NAME_SNOWMOBILE = 3038;
        int TRAILER_SETTING_TRAILER_NAME_SNOWMOBILE_ACK = 3338;
        int TRAILER_SETTING_TRAILER_NAME_SNOWMOBILE_ERR = 3638;
        int TRAILER_SETTING_TRAILER_NAME_TRAVEL = 3039;
        int TRAILER_SETTING_TRAILER_NAME_TRAVEL_ACK = 3339;
        int TRAILER_SETTING_TRAILER_NAME_TRAVEL_ERR = 3639;
        int TRAILER_SETTING_TRAILER_NAME_UTILITY = 3040;
        int TRAILER_SETTING_TRAILER_NAME_UTILITY_ACK = 3340;
        int TRAILER_SETTING_TRAILER_NAME_UTILITY_ERR = 3640;
        int TRAILER_SETTING_TRAILER_NAME_5TH_WHEEL = 3041;
        int TRAILER_SETTING_TRAILER_NAME_5TH_WHEEL_ACK = 3341;
        int TRAILER_SETTING_TRAILER_NAME_5TH_WHEEL_ERR = 3641;
        int FCW_STATE = 3043;
        int FCW_BRK_ON = 3044;
        int VEHICLE_CONTROLS_POWER_SIDE_STEP = 3045;
        int VEHICLE_CONTROLS_POWER_SIDE_STEP_WORKING_CONDITION = 3051;
        int VEHICLE_CONTROLS_BED_LOWERING_MODE = 3094;
        int THEME_MODE = 3055;
        int DISPLAY_SET_THEME = 3056;
        int THEME_MODE_ERR = 3057;
        int KEY_SENSE_TEEN_KEY_PRESENCE = 3058;
        int KEY_SENSE_PAM_ALERT_MODE = 3059;
        int KEY_SENSE_PAM_ALERT_REAR_VOLUME = 3080;
        int KEY_SENSE_PAM_ALERT_FRONT_VOLUME = 3081;
        int TBM_STATUS = 3082;
        int PHONE_INFORMATION_IN_CLUSTER_ENABLED = 3083;
        int PROXI_SPECIAL_PACKAGES = 3084;
        int KEY_SENSE_PAM_ALERT_MODE_SOUND = 3090;
        int PAM_ALERT_SOUND_DISPLAY_MODE = 3095;
        int SET_NUMBER_OF_AXLES = 3097;
        int SET_NUMBER_OF_TIRES = 3098;

        int DATE_TIME_OFFSET_INITIAL = 3109;
        int DATE_TIME_OFFSET_MANUAL = 3110;
        int MANUAL_TIME_SET = 3111;
        int TRAILER_NOT_CONNECTED_POPUP = 3712;
        int TIME_AND_DATE_DT25 = 2604;

        int ACTIVE_PARK_MODE = 1371;
        int ACTIVE_PARK_MODE_ACK = 1454;
        int ACTIVE_PARK_MODE_ERR = 1455;
        int ACTIVE_PARK_PROX_CHIME = 1372;
        int ACTIVE_PARK_PROX_CHIME_ACK = 1456;
        int ACTIVE_PARK_PROX_CHIME_ERR = 1457;
        int PROXI_FULL_AUTOMATIC_PARKING_SYSTEM = 1458;
    }

    /**
     * Constant to hold the position of Trailer settings List.
     */
    @IntDef({TrailerSettingListIndex.TRAILER_SETTING_CURRENT_TRAILER,
            TrailerSettingListIndex.TRAILER_SURROUND_CAMERA,
            TrailerSettingListIndex.TRAILER_SETTING_TRAILER_NAME,
            TrailerSettingListIndex.TRAILER_SETTING_BRAKING,
            TrailerSettingListIndex.TRAILER_SETTING_TOW_NAV,
            TrailerSettingListIndex.TRAILER_SETTING_TRAILER_REVERSE_STREEING,
            TrailerSettingListIndex.TRAILER_SETTING_TRAILER_TYRE_PRESSURE})
    @Retention(RetentionPolicy.SOURCE)
    public @interface TrailerSettingListIndex {
        int TRAILER_SETTING_CURRENT_TRAILER = 1;
        int TRAILER_SURROUND_CAMERA = 2;
        int TRAILER_SETTING_TRAILER_NAME = 3;
        int TRAILER_SETTING_BRAKING = 4;
        int TRAILER_SETTING_TOW_NAV = 5;
        int TRAILER_SETTING_TRAILER_REVERSE_STREEING = 6;
        int TRAILER_SETTING_TRAILER_TYRE_PRESSURE = 7;
    }
    /**
     * Constant to hold the position of Trailer current settings List.
     */
    @IntDef({TrailerSettingCurrentListIndex.TRAILER_SETTING_CURRENT_TRAILER1,
            TrailerSettingCurrentListIndex.TRAILER_SETTING_CURRENT_TRAILER2,
            TrailerSettingCurrentListIndex.TRAILER_SETTING_CURRENT_TRAILER3,
            TrailerSettingCurrentListIndex.TRAILER_SETTING_CURRENT_TRAILER4
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface TrailerSettingCurrentListIndex {
        int TRAILER_SETTING_CURRENT_TRAILER1 = 1;
        int TRAILER_SETTING_CURRENT_TRAILER2 = 2;
        int TRAILER_SETTING_CURRENT_TRAILER3 = 3;
        int TRAILER_SETTING_CURRENT_TRAILER4 = 4;
    }
    /**
     * Constant to hold the position of Trailer name settings List.
     */
    @IntDef({TrailerSettingNameListIndex.TRAILER_SETTING_NAME_LIST_TRAILER,
            TrailerSettingNameListIndex.TRAILER_SETTING_NAME_LIST_BOAT,
            TrailerSettingNameListIndex.TRAILER_SETTING_NAME_LIST_CAR,
            TrailerSettingNameListIndex.TRAILER_SETTING_NAME_LIST_CARGO,
            TrailerSettingNameListIndex.TRAILER_SETTING_NAME_LIST_EQUIP,
            TrailerSettingNameListIndex.TRAILER_SETTING_TRAILER_NAME_FLATBED,
            TrailerSettingNameListIndex.TRAILER_SETTING_TRAILER_NAME_GOOSENECK,
            TrailerSettingNameListIndex.TRAILER_SETTING_TRAILER_NAME_HORSE,
            TrailerSettingNameListIndex.TRAILER_SETTING_TRAILER_NAME_LIVESTOCK,
            TrailerSettingNameListIndex.TRAILER_SETTING_TRAILER_NAME_MOTORCYCLE,
            TrailerSettingNameListIndex.TRAILER_SETTING_TRAILER_NAME_SNOWMOBILE,
            TrailerSettingNameListIndex.TRAILER_SETTING_TRAILER_NAME_TRAVEL,
            TrailerSettingNameListIndex.TRAILER_SETTING_TRAILER_NAME_UTILITY,
            TrailerSettingNameListIndex.TRAILER_SETTING_TRAILER_NAME_5TH_WHEEL
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface TrailerSettingNameListIndex {
        int TRAILER_SETTING_NAME_LIST_TRAILER = 1;
        int TRAILER_SETTING_NAME_LIST_BOAT = 2;
        int TRAILER_SETTING_NAME_LIST_CAR = 3;
        int TRAILER_SETTING_NAME_LIST_CARGO = 4;
        int TRAILER_SETTING_NAME_LIST_DUMP = 5;
        int TRAILER_SETTING_NAME_LIST_EQUIP = 6;
        int TRAILER_SETTING_TRAILER_NAME_FLATBED = 7;
        int TRAILER_SETTING_TRAILER_NAME_GOOSENECK = 8;
        int TRAILER_SETTING_TRAILER_NAME_HORSE = 9;
        int TRAILER_SETTING_TRAILER_NAME_LIVESTOCK = 10;
        int TRAILER_SETTING_TRAILER_NAME_MOTORCYCLE = 11;
        int TRAILER_SETTING_TRAILER_NAME_SNOWMOBILE = 12;
        int TRAILER_SETTING_TRAILER_NAME_TRAVEL = 13;
        int TRAILER_SETTING_TRAILER_NAME_UTILITY = 14;
        int TRAILER_SETTING_TRAILER_NAME_5TH_WHEEL = 15;
    }

    /**
     * Constant to hold the position of Trailer Braking settings List.
     */
    @IntDef({TrailerSettingBrakingListIndex.TRAILER_SETTING_BRAKING_LIST_L_E_S_N,
            TrailerSettingBrakingListIndex.TRAILER_SETTING_BRAKING_LIST_HEAVY_ELETRIC,
            TrailerSettingBrakingListIndex.TRAILER_SETTING_BRAKING_LIST_L_E_O_H,
            TrailerSettingBrakingListIndex.TRAILER_SETTING_BRAKING_LIST_H_E_O_H
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface TrailerSettingBrakingListIndex {
        int TRAILER_SETTING_BRAKING_LIST_L_E_S_N = 1;
        int TRAILER_SETTING_BRAKING_LIST_HEAVY_ELETRIC= 2;
        int TRAILER_SETTING_BRAKING_LIST_L_E_O_H = 3;
        int TRAILER_SETTING_BRAKING_LIST_H_E_O_H = 4;
    }
    /**
     * Constant to hold the position of Trailer Tow Nav settings List.
     */
    @IntDef({TrailerSettingTowNavListIndex.TRAILER_SETTING_TOW_NAV_LIST_SPECIFIC,
            TrailerSettingTowNavListIndex.TRAILER_SETTING_TOW_NAV_LIST_TRAILER_INFO,
            TrailerSettingTowNavListIndex.TRAILER_SETTING_TOW_NAV_LIST_ADV_INFO,
            TrailerSettingTowNavListIndex.TRAILER_SETTING_TOW_NAV_LIST_COMM_INFO,
            TrailerSettingTowNavListIndex.TRAILER_SETTING_TOW_NAV_LIST_ALERT
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface TrailerSettingTowNavListIndex {
        int TRAILER_SETTING_TOW_NAV_LIST_SPECIFIC = 1;
        int TRAILER_SETTING_TOW_NAV_LIST_TRAILER_INFO = 2;
        int TRAILER_SETTING_TOW_NAV_LIST_ADV_INFO = 3;
        int TRAILER_SETTING_TOW_NAV_LIST_COMM_INFO = 4;
        int TRAILER_SETTING_TOW_NAV_LIST_ALERT = 5;
    }
    /**
     * Constant to hold the position of Tire Pressure settings List.
     */
    @IntDef({TirePressureSettingListIndex.SET_UP_ALL_TIRES,
            TirePressureSettingListIndex.REPLACE_SINGLE_TIRE,
            TirePressureSettingListIndex.SET_TARGET_TIRE_PRESSURE,
            TirePressureSettingListIndex.DELETE_TIRE_SETTINGS})
    @Retention(RetentionPolicy.SOURCE)
    public @interface TirePressureSettingListIndex {
        int SET_UP_ALL_TIRES = 1;
        int REPLACE_SINGLE_TIRE = 2;
        int SET_TARGET_TIRE_PRESSURE = 3;
        int DELETE_TIRE_SETTINGS = 4;
    }

    /**
     * All Common Unit type constants will be added here.
     */
    @IntDef ({

            CommonUnit.ON,
            CommonUnit.OFF,
            CommonUnit.AUTO,

    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface CommonUnit {
        int ON = 0;
        int OFF = 1;
        int AUTO = 2;
    }


    /**
     * All  unit constants will be added here.
     */

    @IntDef({
            Units.INVALID,
            Units.DISTANCE_MI,
            Units.DISTANCE_KM,
            Units.TEMPERATURE_CELSIUS,
            Units.TEMPERATURE_FAHRENHEIT,
            Units.PRESSURE_PSI,
            Units.PRESSURE_KPA,
            Units.PRESSURE_BAR,
            Units.FUEL_MPG_US,
            Units.FUEL_MPG_UK,
            Units.FUEL_LITRE_PER_HUNDRED_KM,
            Units.FUEL_KM_PER_LITRE,
            Units.KPH,
            Units.MPH,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface Units {

        int INVALID = -1;
        int DISTANCE_MI = 3;
        int DISTANCE_KM = 4;
        int TEMPERATURE_CELSIUS = 5;
        int TEMPERATURE_FAHRENHEIT = 6;
        int PRESSURE_PSI = 7;
        int PRESSURE_KPA = 8;
        int PRESSURE_BAR = 9;
        int FUEL_MPG_US = 10;
        int FUEL_MPG_UK = 11;
        int FUEL_LITRE_PER_HUNDRED_KM = 12;
        int FUEL_KM_PER_LITRE = 13;
        int KPH = 14;
        int MPH = 15;

    }

    /**
     * All  Display constants will be added here.
     */

    @IntDef({
            Display.DISPLAY_DISPLAY_MODE_AUTO,
            Display.DISPLAY_DISPLAY_MODE_MANUAL,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface Display {

        int DISPLAY_DISPLAY_MODE_AUTO = 14;
        int DISPLAY_DISPLAY_MODE_MANUAL = 15;
    }

    /**
     * All Theme mode constants will be added here.
     */
    @IntDef({
            ThemeMode.LIGHT,
            ThemeMode.DARK,
            ThemeMode.AUTO,
    })

    @Retention(RetentionPolicy.SOURCE)
            public @interface ThemeMode {
        int AUTO = 0;
        int DARK = 1;
        int LIGHT = 2;

    }


    /**
     * All  Clock and Date constants will be added here.
     */

    @IntDef({

            ClockAndDate.CLOCK_AND_DATE_TIME_12_HRS,
            ClockAndDate.CLOCK_AND_DATE_TIME_24_HRS,
            ClockAndDate.CLOCK_AND_DATE_TIME_AM,
            ClockAndDate.CLOCK_AND_DATE_TIME_PM,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface ClockAndDate {

        int CLOCK_AND_DATE_TIME_12_HRS = 16;
        int CLOCK_AND_DATE_TIME_24_HRS = 17;
        int CLOCK_AND_DATE_TIME_AM = 18;
        int CLOCK_AND_DATE_TIME_PM = 19;

    }


    /**
     * All Side Distance Warning constants will be added here.
     */

    @IntDef({

            LaneSenseStrength.LANE_SENSE_STRENGTH_LOW,
            LaneSenseStrength.LANE_SENSE_STRENGTH_MED,
            LaneSenseStrength.LANE_SENSE_STRENGTH_HIGH,

    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface LaneSenseStrength {

        int LANE_SENSE_STRENGTH_LOW = 20;
        int LANE_SENSE_STRENGTH_MED = 21;
        int LANE_SENSE_STRENGTH_HIGH = 22;
    }


    /**
     * All Safety and driving assistance constants will be added here.
     */

    @IntDef({

            SafetyAndDrivingAssistance.BSA_OFF,
            SafetyAndDrivingAssistance.BSA_LIGHTS,
            SafetyAndDrivingAssistance.BSA_LIGHTS_AND_CHIME,
            SafetyAndDrivingAssistance.LSW_EARLY,
            SafetyAndDrivingAssistance.LSW_MED,
            SafetyAndDrivingAssistance.LSW_LATE,

    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SafetyAndDrivingAssistance {

        int BSA_OFF = 23;
        int BSA_LIGHTS = 24;
        int BSA_LIGHTS_AND_CHIME = 25;
        int LSW_EARLY = 26;
        int LSW_MED = 27;
        int LSW_LATE = 28;

    }

    /**
     * All Side Distance Warning constants will be added here.
     */

    @IntDef({

            SideDistanceWarning.SDA_OFF,
            SideDistanceWarning.SDA_SOUND,
            SideDistanceWarning.SDA_SOUND_AND_DISPLAY,

    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SideDistanceWarning {

        int SDA_OFF = 29;
        int SDA_SOUND = 31;
        int SDA_SOUND_AND_DISPLAY = 32;
    }


    /**
     * All Chime Volume constants will be added here.
     */

    @IntDef({

            ChimeVolume.SDA_LOW,
            ChimeVolume.SDA_MEDIUM,
            ChimeVolume.SDA_HIGH,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface ChimeVolume {

        int SDA_LOW = 33;
        int SDA_MEDIUM = 34;
        int SDA_HIGH = 35;

    }

    /**
     * All Suspension constants will be added here.
     */

    @IntDef({

            Suspension.DISPLAY_SUSPENSION_MESSAGES_ALL,
            Suspension.DISPLAY_SUSPENSION_MESSAGES_WARNING,
            Suspension.AUXILIARY_MODE_OFF,
            Suspension.AUXILIARY_MODE_TRANSPORT_MODE,
            Suspension.AUXILIARY_MODE_WHEEL_ALIGNMENT,

    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface Suspension {

        int DISPLAY_SUSPENSION_MESSAGES_ALL = 36;
        int DISPLAY_SUSPENSION_MESSAGES_WARNING = 37;
        int AUXILIARY_MODE_OFF = 38;
        int AUXILIARY_MODE_TRANSPORT_MODE = 39;
        int AUXILIARY_MODE_WHEEL_ALIGNMENT = 40;

    }

    /**
     * All Key of Options constants will be added here.
     */

    @IntDef({

            KeyOfOptions.RADIO_OFF_DELAY_ZERO_MIN,
            KeyOfOptions.RADIO_OFF_DELAY_TWENTY_MIN,
            KeyOfOptions.RADIO_OFF_DELAY_SIXTY_MIN,
            KeyOfOptions.RADIO_OFF_DELAY_ONE_EIGHTY_MIN,

    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface KeyOfOptions {

        int RADIO_OFF_DELAY_ZERO_MIN = 41;
        int RADIO_OFF_DELAY_TWENTY_MIN = 42;
        int RADIO_OFF_DELAY_SIXTY_MIN = 43;
        int RADIO_OFF_DELAY_ONE_EIGHTY_MIN = 44;
    }

    /**
     * All Key of Options constants will be added here.
     */

    @IntDef({

            DoorsAndLocks.SOUND_HORN_WITH_LOCK_SHL_OFF,
            DoorsAndLocks.SOUND_HORN_WITH_LOCK_FIRST_PRESS,
            DoorsAndLocks.SOUND_HORN_WITH_LOCK_SECOND_PRESS,
            DoorsAndLocks.SOUND_REMOTE_DOOR_UNLOCK_DRIVER,
            DoorsAndLocks.SOUND_REMOTE_DOOR_UNLOCK_ALL,
            DoorsAndLocks.FIRST_PRESS_OFF_KEY_FOB_UNLOCKS_DRIVER_DOOR,
            DoorsAndLocks.FIRST_PRESS_OFF_KEY_FOB_UNLOCKS_ALL_DOORS,
            DoorsAndLocks.PASSIVE_ENTRY_UNLOCK_APPROACH_DOOR,
            DoorsAndLocks.PASSIVE_ENTRY_UNLOCK_FRONT_DOORS,

    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface DoorsAndLocks {

        int SOUND_HORN_WITH_LOCK_SHL_OFF = 45;
        int SOUND_HORN_WITH_LOCK_FIRST_PRESS = 46;
        int SOUND_HORN_WITH_LOCK_SECOND_PRESS = 47;
        int SOUND_REMOTE_DOOR_UNLOCK_DRIVER = 48;
        int SOUND_REMOTE_DOOR_UNLOCK_ALL = 49;
        int FIRST_PRESS_OFF_KEY_FOB_UNLOCKS_DRIVER_DOOR = 50;
        int FIRST_PRESS_OFF_KEY_FOB_UNLOCKS_ALL_DOORS = 51;
        int PASSIVE_ENTRY_UNLOCK_APPROACH_DOOR = 52;
        int PASSIVE_ENTRY_UNLOCK_FRONT_DOORS = 53;
    }


    /**
     * All KeySense unit constants will be added here.
     */

    @IntDef({
            KeySenseUnit.KEYSENSE_MPH,
            KeySenseUnit.KEYSENSE_ONLY_WARNING,
            KeySenseUnit.KEYSENSE_WARNING_PLUS_ACTIVE_BRAKING,
            KeySenseUnit.KEYSENSE_NEAR,
            KeySenseUnit.KEYSENSE_MED,
            KeySenseUnit.KEYSENSE_FAR,
            KeySenseUnit.KEYSENSE_HIGH,
            KeySenseUnit.KEYSENSE_LOW

    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface KeySenseUnit {


        int KEYSENSE_ONLY_WARNING = 54;
        int KEYSENSE_WARNING_PLUS_ACTIVE_BRAKING = 55;
        int KEYSENSE_NEAR = 56;
        int KEYSENSE_MED = 57;
        int KEYSENSE_FAR = 58;
        int KEYSENSE_HIGH = 59;
        int KEYSENSE_LOW = 60;
        int KEYSENSE_MPH = 61;
        int KEYSENSE_SOUND = 62;
        int KEYSENSE_SOUND_AND_DISPLAY = 63;
        int KEYSENSE_LIGHTS = 64;
        int KEYSENSE_LIGHTS_AND_CHIME = 65;

    }


    /**
     * All property type constants will be added here.
     */


    public @interface ButtonType {

        int TOGGLE = 0;
        int SELECTOR = 1;
        int RADIO = 2;
        int RADIOTWOROWS = 7;
        int ARROW = 3;
        int SELECT = 4;
        int DEFAULT = 5;
        int ARROWVALUE = 6;

    }

    /**
     * All Power Side Step constants will be added here.
     */

    @IntDef({
            PowerSideStep.AUTO,
            PowerSideStep.STORE,

    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface PowerSideStep {
        int AUTO = 67;
        int STORE = 68;

    }

    /**
     * All Electric Power Steering Default constants will be added here.
     */

    @IntDef({
            ElectricPowerSteeringDefault.NORMAL,
            ElectricPowerSteeringDefault.SPORTS,
            ElectricPowerSteeringDefault.COMFORT,

    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface ElectricPowerSteeringDefault {
        int NORMAL = 69;
        int SPORTS = 70;
        int COMFORT = 71;

    }

    /**
     * All Trailer Length for Blind Spot Alert constants will be added here.
     */

    @IntDef({
            TrailerLengthforBlindSpotAlert.AUTO,
            TrailerLengthforBlindSpotAlert.MAX1,
            TrailerLengthforBlindSpotAlert.MAX2,


    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface TrailerLengthforBlindSpotAlert {
        int AUTO = 72;
        int MAX1 = 73;
        int MAX2 = 74;

    }

    /**
     * All Lane Management for Blind Spot Alert constants will be added here.
     */

    @IntDef({
            LaneManagement.VIBRATION,
            LaneManagement.STEERING_ASSIST,
            LaneManagement.VIBRATION_STEERING_ASSIST,


    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface LaneManagement {
        int VIBRATION = 75;
        int STEERING_ASSIST = 76;
        int VIBRATION_STEERING_ASSIST = 77;

    }

    /**
     * All Lane Management for Forward Collision constants will be added here.
     */

    @IntDef({
            ForwardCollisionHC1.OFF,
            ForwardCollisionHC1.ONLY_WARNING,
            ForwardCollisionHC1.WARNINGACTIVEBRAKING,


    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface ForwardCollisionHC1 {
        int  OFF = 78;
        int ONLY_WARNING = 79;
        int WARNINGACTIVEBRAKING = 80;

    }

    /**
     * All Traffic Sign Assist Warnings constants will be added here.
     */

    @IntDef({
            TrafficSignAssistWarning.OFF,
            TrafficSignAssistWarning.VISUAL,
            TrafficSignAssistWarning.VISUAL_PLUS_CHIME,


    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface TrafficSignAssistWarning {
        int OFF = 81;
        int VISUAL = 82;
        int VISUAL_PLUS_CHIME = 83;

    }

    /**
     * All Lane Management for Forward Collision constants will be added here.
     */

    @IntDef({
            ForwardCollisionwoHC2.NEAR,
            ForwardCollisionwoHC2.MED,
            ForwardCollisionwoHC2.FAR,


    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface ForwardCollisionwoHC2 {
        int  NEAR = 84;
        int MED = 85;
        int FAR = 86;

    }

    /**
     * All Lane Management for Forward Collision constants will be added here.
     */

    @IntDef({
            ForwardCollisionHC2.OFF,
            ForwardCollisionHC2.ONLY_ACTIVE_WARNING,
            ForwardCollisionHC2.WARNINGACTIVEBRAKING,


    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface ForwardCollisionHC2 {
        int  OFF = 87;
        int ONLY_ACTIVE_WARNING = 88;
        int WARNINGACTIVEBRAKING = 89;

    }

    /**
     * All Park sense constants will be added here.
     */

    @IntDef({
            ParkSense.WARNING,
            ParkSense.WARNING_BRAKING_ASSIST,

    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface ParkSense {
        int WARNING = 90;
        int WARNING_BRAKING_ASSIST = 91;

    }

    /**
     * All New Speed Zone Indication constants will be added here.
     */

    @IntDef({
            NewSpeedZoneIndication.OFF,
            NewSpeedZoneIndication.VISUAL,
            NewSpeedZoneIndication.CHIME,
            NewSpeedZoneIndication.VISUAL_CHIME,

    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface NewSpeedZoneIndication {
        int OFF = 92;
        int VISUAL = 93;
        int CHIME = 94;
        int VISUAL_CHIME = 95;

    }

    /**
     * All Blind Spot Alert unit constants will be added here.
     */

    @IntDef({

            BlindSpotAlertUnit.BSA_OFF,
            BlindSpotAlertUnit.LIGHTS,
            BlindSpotAlertUnit.LIGHTS_AND_CHIME,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface BlindSpotAlertUnit {

        int BSA_OFF = 96;
        int LIGHTS = 97;
        int LIGHTS_AND_CHIME = 98;

    }

    /**
     * All Lane Sense Warning Unit unit constants will be added here.
     */

    @IntDef({

            LaneSenseWarningUnit.EARLY,
            LaneSenseWarningUnit.MED,
            LaneSenseWarningUnit.LATE,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface LaneSenseWarningUnit {

        int EARLY = 99;
        int MED = 100;
        int LATE = 101;

    }

    /**
     * All Side Distance Warning unit constants will be added here.
     */

    @IntDef({
            SideDistanceWarningUnit.SDA_OFF,
            SideDistanceWarningUnit.SOUND,
            SideDistanceWarningUnit.SOUND_AND_DISPLAY,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SideDistanceWarningUnit {
        int SDA_OFF = 102;
        int SOUND = 103;
        int SOUND_AND_DISPLAY = 104;
    }

    /**
     * All Side Distance Warning chime volume constants will be added here.
     */

    @IntDef({

            SdwChimeVolume.LOW,
            SdwChimeVolume.MEDIUM,
            SdwChimeVolume.HIGH,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SdwChimeVolume {

        int LOW = 105;
        int MEDIUM = 106;
        int HIGH = 107;
    }

    /**
     * All Sound Horn With Lock unit constants will be added here.
     */

    @IntDef({
            SoundHornWithLockUnit.SHL_OFF,
            SoundHornWithLockUnit.FIRST_PRESS,
            SoundHornWithLockUnit.SECOND_PRESS,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SoundHornWithLockUnit {
        int SHL_OFF = 108;
        int FIRST_PRESS = 109;
        int SECOND_PRESS = 110;
    }

    /**
     * All Sound Remote Door Unlock unit constants will be added here.
     */

    @IntDef({
            SoundRemoteDoorUnlockUnit.DRIVER,
            SoundRemoteDoorUnlockUnit.ALL,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SoundRemoteDoorUnlockUnit {

        int DRIVER = 111;
        int ALL = 112;
    }


    /**
     * All Display Units unit constants will be added here.
     */
    @IntDef({
            DisplayUntisUnit.US,
            DisplayUntisUnit.METRIC,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface DisplayUntisUnit {

        int US = 113;
        int METRIC = 114;
        int IMPERIAL = 123;
        int STANDARD = 124;
        int CUSTOM = 125;
        int METRIC_A = 126;
        int METRIC_B = 129;
    }

    /**
     * All System text size unit constants will be added here.
     */
    @IntDef({
            SystemTextSizeUnit.STANDARD,
            SystemTextSizeUnit.LARGE,
            SystemTextSizeUnit.TALLER,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SystemTextSizeUnit {

        int STANDARD = 115;
        int LARGE = 116;
        int TALLER = 117;
    }

    /**
     * All Park Sense w/o HC.1 and HC.2 constants will be added here.
     */
    @IntDef({
            ParkSenseWithoutHc1AndHc2Unit.SOUND_DISPLAY,
            ParkSenseWithoutHc1AndHc2Unit.SOUND,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface ParkSenseWithoutHc1AndHc2Unit {

        int SOUND_DISPLAY = 118;
        int SOUND = 119;
    }

    /**
     * All Auto On Radio constants will be added here.
     */

    @IntDef({

            AutoOnRadio.AUDIO_AUTO_ON_RADIO_ON,
            AutoOnRadio.AUDIO_AUTO_ON_RADIO_OFF,
            AutoOnRadio.AUDIO_AUTO_ON_RADIO_RECALL_LAST,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface AutoOnRadio {

        int AUDIO_AUTO_ON_RADIO_ON = 120;
        int AUDIO_AUTO_ON_RADIO_OFF = 121;
        int AUDIO_AUTO_ON_RADIO_RECALL_LAST = 122;
    }

    /**
     * All Active ParkSense Mode constants will be added here.
     */

    @IntDef({
            ActiveParkSenseMode.FULL_AUTO,
            ActiveParkSenseMode.STEERING_ONLY,

    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface ActiveParkSenseMode {
        int FULL_AUTO = 176;
        int STEERING_ONLY = 177;

    }

    /**
     * Constant for property reset value
     */
    public static final String PROPERTY_RESET_VALUE = "0";

    /**
     * Constant for Travel Time property reset value
     */
    public static final String TRAVEL_TIME_RESET_VALUE = "0:00:00";


    /**
     * Driver Distraction Judgment State constants will be added here.
     */
    @IntDef({JudgmentState.RESTRICTED,
            JudgmentState.NOT_RESTRICTED})
    @Retention(RetentionPolicy.SOURCE)
    public @interface JudgmentState {
        int NOT_RESTRICTED = 0;
        int RESTRICTED = 1;
    }

    /**
     * Index of view pager.
     */
    @IntDef({TabId.TRIP_TAB_ID,
            TabId.CONTROLS_TAB_ID,
            TabId.CAMERA_TAB_ID,
            TabId.SETTINGS_TAB_ID})
    @Retention(RetentionPolicy.SOURCE)
    public @interface TabId {
        int INVALID_TAB_ID = -1;
        int TRIP_TAB_ID = 0;
        int CONTROLS_TAB_ID = 1;
        int CAMERA_TAB_ID = 2;
        int SETTINGS_TAB_ID = 3;
    }

    /**
     * Id for Trip Item.
     */
    @IntDef({TripId.CURRENT_TRIP_ID,
            TripId.TRIP_A_ID,
            TripId.TRIP_B_ID})
    @Retention(RetentionPolicy.SOURCE)
    public @interface TripId {
        int INVALID = -1;
        int CURRENT_TRIP_ID = 0;
        int TRIP_A_ID = 1;
        int TRIP_B_ID = 2;
    }

    /**
     * Id for trip detail.
     */
    @IntDef({TripDetailId.AVERAGE_CONSUMPTION,
            TripDetailId.AVERAGE_SPEED,
            TripDetailId.DISTANCE_COVERED,
            TripDetailId.TRAVEL_TIME,
            TripDetailId.CURRENT_CONSUMPTION,
            TripDetailId.DISTANCE})
    @Retention(RetentionPolicy.SOURCE)
    public @interface TripDetailId {
        int AVERAGE_CONSUMPTION = 0;
        int AVERAGE_SPEED = 1;
        int DISTANCE_COVERED = 2;
        int TRAVEL_TIME = 3;
        int CURRENT_CONSUMPTION = 4;
        int DISTANCE = 5;
    }

    /**
     * Id for Language status.
     */
    @IntDef({LanguageSelection.DISABLE,
            LanguageSelection.ENABLE})
    @Retention(RetentionPolicy.SOURCE)
    public @interface LanguageSelection {
        int DISABLE = 0;
        int ENABLE = 1;
    }

    /**
     * Id for Language.
     */
    @IntDef({
            LanguageId.ITALIAN,
            LanguageId.DEUTSCH,
            LanguageId.ENGLISH,
            LanguageId.ESPANOL,
            LanguageId.FRANCAIS,
            LanguageId.PORTUGUES,
            LanguageId.POLISH,
            LanguageId.DUTCH,
            LanguageId.BRAZILIAN,
            LanguageId.TURKISH,
            LanguageId.MEXICAN,
            LanguageId.ENGLISH_US,
            LanguageId.CANADIAN,
            LanguageId.RUSSIAN,
            LanguageId.CHINESE,
            LanguageId.JAPANESE,
            LanguageId.KOREAN,
            LanguageId.ARABIC
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface LanguageId {
        int ITALIAN = 1500;
        int DEUTSCH = 1501;
        int ENGLISH = 1502;
        int ESPANOL = 1503;
        int FRANCAIS = 1504;
        int PORTUGUES = 1505;
        int POLISH = 1506;
        int DUTCH = 1507;
        int BRAZILIAN = 1508;
        int TURKISH = 1509;
        int MEXICAN = 1510;
        int ENGLISH_US = 1511;
        int CANADIAN = 1512;
        int RUSSIAN = 1513;
        int CHINESE = 1514;
        int JAPANESE = 1515;
        int KOREAN = 1516;
        int ARABIC = 1517;
        int CZECH = 1518;
        int SLOVAK = 1519;
        int HUNGARIAN = 1520;
    }

    /**
     * Id for Locale.
     */
    @StringDef({
            LocaleId.ITALIAN,
            LocaleId.DEUTSCH,
            LocaleId.ENGLISH,
            LocaleId.ESPANOL,
            LocaleId.FRANCAIS,
            LocaleId.PORTUGUES,
            LocaleId.POLISH,
            LocaleId.DUTCH,
            LocaleId.BRAZILIAN,
            LocaleId.TURKISH,
            LocaleId.MEXICAN,
            LocaleId.ENGLISH_US,
            LocaleId.CANADIAN,
            LocaleId.RUSSIAN,
            LocaleId.CHINESE,
            LocaleId.JAPANESE,
            LocaleId.KOREAN,
            LocaleId.ARABIC,
            LocaleId.CZECH,
            LocaleId.SLOVAK,
            LocaleId.HUNGARIAN
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface LocaleId {
        String ITALIAN = "it";
        String DEUTSCH = "el";
        String ENGLISH = "en_";
        String ESPANOL = "es";
        String FRANCAIS = "fr";
        String PORTUGUES = "pt";
        String POLISH = "pl";
        String DUTCH = "nl";
        String BRAZILIAN = "pt_";
        String TURKISH = "tr";
        String MEXICAN = "es_";
        String ENGLISH_US = "en";
        String CANADIAN = "fr_";
        String RUSSIAN = "ru";
        String CHINESE = "zh";
        String JAPANESE = "ja";
        String KOREAN = "ko";
        String ARABIC = "ar";
        String CZECH = "cs";
        String SLOVAK = "sk";
        String HUNGARIAN = "hu";
    }

    /**
     * Id for Additional language Language.
     */
    @IntDef({
            AdditionalLanguage.DEFAULT,
            AdditionalLanguage.AD_RUSSIAN,
            AdditionalLanguage.AD_BRAZILIAN,
            AdditionalLanguage.AD_BOTH,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface AdditionalLanguage {
        int DEFAULT = 0;
        int AD_RUSSIAN = 1;
        int AD_BRAZILIAN = 2;
        int AD_BOTH = 3;
    }

    /**
     * Constants values for Build Configuration proxy parameter.
     */
    @IntDef({
            BuildConfiguration2Type.UNBRANDED,
            BuildConfiguration2Type.FIAT,
            BuildConfiguration2Type.LANCIA,
            BuildConfiguration2Type.ALFA_ROMEO,
            BuildConfiguration2Type.FIAT_PROFESSIONAL,
            BuildConfiguration2Type.ABARTH,
            BuildConfiguration2Type.MASERATI,
            BuildConfiguration2Type.FERRARI,
            BuildConfiguration2Type.CHRYSLER,
            BuildConfiguration2Type.DODGE,
            BuildConfiguration2Type.JEEP,
            BuildConfiguration2Type.RAM,
            BuildConfiguration2Type.SRT,
            BuildConfiguration2Type.PSA_CITROGEN,
            BuildConfiguration2Type.PSA_PEUGEOT,
            BuildConfiguration2Type.FORD,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface BuildConfiguration2Type {
        int UNBRANDED = 0;
        int FIAT = 1;
        int LANCIA = 2;
        int ALFA_ROMEO = 3;
        int FIAT_PROFESSIONAL = 4;
        int ABARTH = 5;
        int MASERATI = 6;
        int FERRARI = 7;
        int CHRYSLER = 8;
        int DODGE = 9;
        int JEEP = 10;
        int RAM = 11;
        int SRT = 12;
        int PSA_CITROGEN = 13;
        int PSA_PEUGEOT = 14;
        int FORD = 15;
    }

    /**
     * Constant for Cluster Display Type
     */
    @IntDef({
            ClusterDisplayType.NO_DISPLAY_AVAILABLE,
            ClusterDisplayType.BASE_DISPLAY,
            ClusterDisplayType.MEDIUM_DISPLAY,
            ClusterDisplayType.HIGH_DISPALY,
            ClusterDisplayType.TFT_B_W_DISPLAY,
            ClusterDisplayType.TFT_COLOR_DISPLAY,
    })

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
     * Constants for fuel type.
     */
    @IntDef({
            FuelType.INVALID,
            FuelType.GASOLINE,
            FuelType.DIESEL,
            FuelType.CNG,
            FuelType.GPL,
            FuelType.ELECTRIC,
            FuelType.HYBRID,
            FuelType.FLEX,
    })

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
     * Constants for CommonProxy.
     */
    @IntDef({

            CommonProxy.ABSENT,
            CommonProxy.PRESENT,

    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface CommonProxy {

        int ABSENT = 0;
        int PRESENT = 1;
    }


    /**
     * Constants for CommonProxy.
     */
    @IntDef({

            CommonProxyEnabled.DISABLED,
            CommonProxyEnabled.ENABLED,

    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface CommonProxyEnabled {

        int DISABLED = 0;
        int ENABLED = 1;
    }

    /**
     * Constants for Half Torque Sensibility.
     */
    @IntDef({

            HalfTorqueSensibility.LEVEL_ONE,
            HalfTorqueSensibility.LEVEL_TWO,
            HalfTorqueSensibility.LEVEL_THREE,
            HalfTorqueSensibility.LEVEL_FOUR,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface HalfTorqueSensibility {

        int LEVEL_ONE = 0;
        int LEVEL_TWO = 1;
        int LEVEL_THREE = 2;
        int LEVEL_FOUR = 3;

    }


    /**
     * Constants for Half Torque Sensibility.
     */
    @IntDef({

            HalfHmiSensibility.LEVEL_ONE,
            HalfHmiSensibility.LEVEL_TWO,
            HalfHmiSensibility.LEVEL_THREE,
            HalfHmiSensibility.LEVEL_FOUR,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface HalfHmiSensibility {

        int LEVEL_ONE = 0;
        int LEVEL_TWO = 1;
        int LEVEL_THREE = 2;
        int LEVEL_FOUR = 3;

    }

    /**
     * Id for ExternalLightSensorLevel.
     */
    @IntDef({
            ExternalLightSensorLevel.LEVEL_3,
            ExternalLightSensorLevel.LEVEL_2,
            ExternalLightSensorLevel.LEVEL_1,
            ExternalLightSensorLevel.LEVEL_0
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface ExternalLightSensorLevel {
        int LEVEL_3 = 0;
        int LEVEL_2 = 1;
        int LEVEL_1 = 2;
        int LEVEL_0 = 3;
    }

    /**
     * Id for ExternalLightSensorLevel.
     */
    @IntDef({
            MainStatusDataType.FOTA_UPDATE,
            MainStatusDataType.AUDIO_RADIO_OFF_WITH_DOOR,
            MainStatusDataType.AUDIO_AUTO_ON_RADIO,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface MainStatusDataType {
        int FOTA_UPDATE = 0;
        int AUDIO_RADIO_OFF_WITH_DOOR = 1;
        int AUDIO_AUTO_ON_RADIO = 2;
    }

    /**
     * Audio - All Speed adjusted constants will be added here
     */
    @IntDef({SpeedAdjustedVol.SPEED_ADJUSTED_VOL_OFF, SpeedAdjustedVol.SPEED_ADJUSTED_VOL_ONE,
            SpeedAdjustedVol.SPEED_ADJUSTED_VOL_TWO, SpeedAdjustedVol.SPEED_ADJUSTED_VOL_THREE})
    @Retention(RetentionPolicy.SOURCE)
    public @interface SpeedAdjustedVol {
        int SPEED_ADJUSTED_VOL_OFF = 0;
        int SPEED_ADJUSTED_VOL_ONE = 1;
        int SPEED_ADJUSTED_VOL_TWO = 2;
        int SPEED_ADJUSTED_VOL_THREE = 3;
    }

    /**
     * All Surround constants will be added here
     */
    @IntDef({SurroundStatus.AVAILABLE, SurroundStatus.NOT_AVAILABLE, SurroundStatus.DISABLED})
    @Retention(RetentionPolicy.SOURCE)
    public @interface SurroundStatus {
        int AVAILABLE = 1;
        int NOT_AVAILABLE = 0;
        int DISABLED = -1;
    }

    /**
     * All Auto play status constants
     */
    @IntDef({AutoPlayStatus.AUTO_PLAY_OFF, AutoPlayStatus.AUTO_PLAY_ON})
    @Retention(RetentionPolicy.SOURCE)
    public @interface AutoPlayStatus {
        int AUTO_PLAY_OFF = 0;
        int AUTO_PLAY_ON = 1;
    }

    /**
     * All Auto Radio status constants
     */
    @IntDef({AutoRadioStatus.AUTO_RADIO_OFF, AutoRadioStatus.AUTO_RADIO_ON,
            AutoRadioStatus.AUTO_RADIO_RECALL_LAST})
    @Retention(RetentionPolicy.SOURCE)
    public @interface AutoRadioStatus {
        int AUTO_RADIO_RECALL_LAST = 0;
        int AUTO_RADIO_OFF = 1;
        int AUTO_RADIO_ON = 2;
    }

    /**
     * All Auto Radio status constants
     */
    @IntDef({RadioOffWithDoorStatus.RADIO_OFF_WITH_DOOR_ON,
            RadioOffWithDoorStatus.RADIO_OFF_WITH_DOOR_OFF})
    @Retention(RetentionPolicy.SOURCE)
    public @interface RadioOffWithDoorStatus {
        int RADIO_OFF_WITH_DOOR_OFF = 0;
        int RADIO_OFF_WITH_DOOR_ON = 1;
    }

    /**
     * All Loudness constants
     */
    @IntDef({LoudnessStatus.LOUDNESS_ON,
            LoudnessStatus.LOUDNESS_OFF})
    @Retention(RetentionPolicy.SOURCE)
    public @interface LoudnessStatus {
        int LOUDNESS_OFF = 0;
        int LOUDNESS_ON = 1;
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
    @Retention(RetentionPolicy.SOURCE)
    public @interface MarketAreaProxy {

        int NAFTA = 0;
        int EMEA = 1;
        int LATAM = 2;
        int APAC = 3;
    }


    /**
     * Constant for Day Night mode status.
     */
    @IntDef({DayNightModeStatus.NIGHT,
            DayNightModeStatus.DAY})
    public @interface DayNightModeStatus {
        int DAY = 0;
        int NIGHT = 1;
    }

    /**
     * Constant for Time Conversion AM PM status.
     */
    @IntDef({TimeConversion.AM,
            TimeConversion.PM})
    public @interface TimeConversion {
        int AM = 0;
        int PM = 1;
    }

    /**
     * Constant for DAB categories.
     */
    @IntDef({SysInterfaceConstant.DabCategoriesListIndex.RADIO_DAB_SELECT_ALL,
            DabCategoriesListIndex.RADIO_DAB_ALARM_REQ,
            SysInterfaceConstant.DabCategoriesListIndex.RADIO_DAB_EVENT_ANNOUNCEMENT_REQ,
            SysInterfaceConstant.DabCategoriesListIndex.RADIO_DAB_FINANCIAL_REPORT_REQ,
            SysInterfaceConstant.DabCategoriesListIndex.RADIO_DAB_NEWS_FLASH_REQ,
            SysInterfaceConstant.DabCategoriesListIndex.RADIO_DAB_PROGRAM_INFORMATION_REQ,
            DabCategoriesListIndex.RADIO_DAB_ROAD_TRAFFIC_REQ,
            SysInterfaceConstant.DabCategoriesListIndex.RADIO_DAB_SPECIAL_EVENT_REQ,
            SysInterfaceConstant.DabCategoriesListIndex.RADIO_DAB_SPORT_REPORT_REQ,
            SysInterfaceConstant.DabCategoriesListIndex.RADIO_DAB_TRANSPORT_FLASH_REQ,
            SysInterfaceConstant.DabCategoriesListIndex.RADIO_DAB_WARNING_ANNOUNCEMENT_REQ,
            SysInterfaceConstant.DabCategoriesListIndex.RADIO_DAB_WEATHER_FLASH_REQ})
    public @interface DabCategoriesListIndex {
        int RADIO_DAB_SELECT_ALL = 1;
        int RADIO_DAB_ALARM_REQ = 2;
        int RADIO_DAB_EVENT_ANNOUNCEMENT_REQ = 3;
        int RADIO_DAB_FINANCIAL_REPORT_REQ = 4;
        int RADIO_DAB_NEWS_FLASH_REQ = 5;
        int RADIO_DAB_PROGRAM_INFORMATION_REQ = 6;
        int RADIO_DAB_ROAD_TRAFFIC_REQ = 7;
        int RADIO_DAB_SPECIAL_EVENT_REQ = 8;
        int RADIO_DAB_SPORT_REPORT_REQ = 9;
        int RADIO_DAB_TRANSPORT_FLASH_REQ = 10;
        int RADIO_DAB_WARNING_ANNOUNCEMENT_REQ = 11;
        int RADIO_DAB_WEATHER_FLASH_REQ = 12;
    }

    /**
     * Constants for Date Format.
     */
    @IntDef({
            DateFormat.DD_MM_YY,
            DateFormat.MM_DD_YY,
            DateFormat.YY_MM_DD,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface DateFormat {
        int DD_MM_YY = 0;
        int MM_DD_YY = 1;
        int YY_MM_DD = 2;
    }

    /**
     * Constants for Date Format.
     */
    @IntDef({
            StorageType.HARDWARE_BACKED,
            StorageType.SOFTWARE_ONLY,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface StorageType {
        int HARDWARE_BACKED = 0;
        int SOFTWARE_ONLY = 1;
    }

    /**
     * @brief Package names of SecondApps
     */
    @StringDef({
            SecondAppPackage.AOTA_UPDATER,
            SecondAppPackage.AOTA,
            SecondAppPackage.ASSIST,
            SecondAppPackage.BATTERY_VEHICLE,
            SecondAppPackage.ECO_ALGORITHM_SERVICE,
            SecondAppPackage.ECO_CACHING,
            SecondAppPackage.IVA,
            SecondAppPackage.IVM,
            SecondAppPackage.MARKET,
            SecondAppPackage.PHEV,
            SecondAppPackage.SOS,
            SecondAppPackage.TC,
            SecondAppPackage.WIFI_HOTSTOP,
            SecondAppPackage.MHEV
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface SecondAppPackage {
        String AOTA_UPDATER = "com.fca.uconnect.aotaupdater";
        String AOTA = "com.fca.uconnect.aota";
        String ASSIST = "com.fca.uconnect.assist";
        String BATTERY_VEHICLE = "com.fca.uconnect.batteryvehicle";
        String ECO_ALGORITHM_SERVICE = "com.fca.uconnect.ecoalgorithmservice";
        String ECO_CACHING = "com.fca.uconnect.ecocoaching";
        String IVA = "com.fca.uconnect.iva";
        String IVM = "com.fca.uconnect.ivm";
        String MARKET = "com.fca.uconnect.market";
        String PHEV = "com.fca.uconnect.phev";
        String SOS = "com.fca.uconnect.sos";
        String TC = "com.fca.uconnect.tc";
        String WIFI_HOTSTOP = "com.fca.uconnect.wifihotspot";
        String MHEV = "com.fca.uconnect.mhev";
    }

    /**
     * @brief Request Codes for Package names of SecondApps
     */
    @IntDef({
            SecondAppRequestCode.AOTA_UPDATER,
            SecondAppRequestCode.AOTA,
            SecondAppRequestCode.ASSIST,
            SecondAppRequestCode.BATTERY_VEHICLE,
            SecondAppRequestCode.ECO_ALGORITHM_SERVICE,
            SecondAppRequestCode.ECO_CACHING,
            SecondAppRequestCode.IVA,
            SecondAppRequestCode.IVM,
            SecondAppRequestCode.MARKET,
            SecondAppRequestCode.PHEV,
            SecondAppRequestCode.SOS,
            SecondAppRequestCode.TC,
            SecondAppRequestCode.WIFI_HOTSTOP,
            SecondAppRequestCode.MHEV
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface SecondAppRequestCode {
        int AOTA_UPDATER = 1;
        int AOTA = 2;
        int ASSIST = 3;
        int BATTERY_VEHICLE = 4;
        int ECO_ALGORITHM_SERVICE = 5;
        int ECO_CACHING = 6;
        int IVA = 7;
        int IVM = 8;
        int MARKET = 9;
        int PHEV = 10;
        int SOS = 11;
        int TC = 12;
        int WIFI_HOTSTOP = 13;
        int MHEV = 14;
    }

    /**
     * Constant for the value of WelcomeOnboard Sound.
     */
    @IntDef({
            WelcomeOnboardSound.ALWAYS,
            WelcomeOnboardSound.ONCE_A_DAY,
            WelcomeOnboardSound.NEVER,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface WelcomeOnboardSound {
        int ALWAYS = 0;
        int ONCE_A_DAY = 1;
        int NEVER = 2;
    }

    /**
     * Default constructor.
     */
    private SysInterfaceConstant() {

    }
}
