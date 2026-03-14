/**
 * @file VehicleSettingConstants.java
 * @brief VehicleSettingConstants class holds the Setting details parameter.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Susmita
 */

package com.mitsubishielectric.ahu.lib.vsmserviceinterface;

import androidx.annotation.IntDef;
import androidx.annotation.StringDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * @brief VehicleSettingConstants.java:
 *        VehicleSettingConstants contains functionality to provide ids for vehicle settings.
 */

public class VsmServiceInterfaceConstants {

    /**
     * Constant to denote TripService package name.
     */
    public static final String VSM_SERVICE_PACKAGE_NAME =
            "com.mitsubishielectric.ahu.appservice.vehicleservice";

    /**
     * Constant to denote TripService class name.
     */
    public static final String VSM_SERVICE_CLASS_NAME = ".vsmservice.VsmService";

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
     * Constant to check default setting value.
     */
    public static final int DEFAULT_SETTING_VALUE = 0;

    /**
     * Constant to set false to radio button.
     */
    public static final int DEFAULT_SETTING_VALUE_FALSE = 0;

    /**
     * Constant to set true to radio button.
     */
    public static final int DEFAULT_SETTING_VALUE_TRUE = 1;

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
     * Constant for default int value.
     */
    public static final int DEFAULT_INT_VALUE = 0;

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
     * Constant for Index ZERO.
     */
    public static final int ZERO_INDEX = 0;

    /**
     * Constant for Index FIRST.
     */
    public static final int FIRST_INDEX = 1;

    public static final int PRNDL_DISP_SNA = 255;

    /**
     * Constant for Index SECOND.
     */
    public static final int SECOND_INDEX = 2;

    /**
     * Constant for Index THIRD.
     */
    public static final int THIRD_INDEX = 3;

    /**
     * Constant for property reset value
     */
    public static final String PROPERTY_RESET_VALUE = "0";

    /**
     * Constant for Travel Time property reset value
     */
    public static final String TRAVEL_TIME_RESET_VALUE = "0:00:00";

    /**
     * Constant for Tire Pressure unit conversion to Kpa.
     */
    public static final double PSI_TO_KPA = 6.894757;

    /**
     * Constant for Tire Pressure unit conversion to Bar.
     */
    public static final double PSI_TO_BAR = 0.06894757;


    /**
     * Constant to hold the theme ID
     * Don't use kind values between 3140 to 3150
     */
    public static final int THEME_ID = 3140;

    /**
     * Initialize a string for short cut name.
     */
    public static final String SHORTCUT_NAME_KEY = "SHORTCUT_NAME_KEY";

    /**
     * Initialize a string for short cut widget clicked.
     */
    public static final String ACTION_WIDGET_CLICKED = "ACTION_WIDGET_CLICKED";

    /**
     * Initialize a string for short cut widget clicked.
     */
    public static final String KEY_DELETE_SHORTCUT = "delete_shortcut";

    /**
     * Initialize a string for short cut widget clicked.
     */
    public static final String ACTION_SHORTCUT_UPDATE = "com.mitsubishielectric.ahu.app.vehicle.SHORTCUT_UPDATE";

    /**
     * Initialize a string for short cut widget clicked.
     */
    public static final String ACTION_SHORTCUT_UPDATE_VIEW =
            "com.mitsubishielectric.ahu.app.vehicle.SHORTCUT_UPDATE_VIEW";

    /**
     * Constant for permission for sending BroadCast to HMI.
     */
    public static final String BROADCAST_PERMISSION_VEHICLE
            = "com.mitsubishielectric.ahu.appservice.vehicleservice.ACCESS_VEHICLE_SERVICE_BROADCAST";

    /**
     * Key for holding updated shortcut Ids.
     */
    public static final String KEY_WIDGET_IDS = "WIDGET_IDS";

    /**
     * Key for holding control shortcut Id.
     */
    public static final String KEY_SHORTCUT_CONTROL_ID = "SHORTCUT_CONTROL_ID";

    /**
     * Key for holding control shortcut widget Id.
     */
    public static final String KEY_SHORTCUT_WIDGET_ID = "SHORTCUT_WIDGET_ID";

    /**
     * Key for holding control shortcut status.
     */
    public static final String KEY_SHORTCUT_CONTROL_STATUS = "SHORTCUT_CONTROL_STATUS";

    /**
     * Key for holding shortcut action.
     */
    public static final String KEY_SHORTCUT_UPDATE_ACTION = "KEY_UPDATE_ACTION_SHORTCUT";

    /**
     * Key for holding shortcut action.
     */
    public static final String ACTION_CONTROL_SHORTCUT_LIST_ITEM = "CONTROL_SHORTCUT_LIST_ITEM";

    /**
     * Key for holding shortcut action on update item.
     */
    public static final String ACTION_SHORTCUT_UPDATE_ITEM = "ACTION_CONTROL_UPDATE_ITEM";

    /**
     * Key for holding shortcut action on update item.
     */
    public static final String ACTION_SHORTCUT_UPDATE_ITEM_ENABLE = "ACTION_CONTROL_UPDATE_ITEM_ENABLE";

    /**
     * Key for holding shortcut action on update item.
     */
    public static final String ACTION_SHORTCUT_UPDATE_ITEM_DISABLE = "ACTION_CONTROL_UPDATE_ITEM_DISABLE";

    /**
     * Key for holding Shortcut update action list.
     */
    public static final String ACTION_SHORTCUT_UPDATE_LIST = "ACTION_SHORTCUT_UPDATE_LIST";

    /**
     * Key for holding Shortcut update action item.
     */
    public static final String ACTION_SHORTCUT_UPDATE_STATUS = "ACTION_SHORTCUT_UPDATE_STATUS";

    /**
     * Key for holding shortcut action.
     */
    public static final String KEY_SHORTCUT_ACTION = "ACTION_SHORTCUT";

    /**
     * Key for holding shortcut list.
     */
    public static final String KEY_SHORTCUT_LIST = "SHORTCUT_LIST";

    /**
     * Constant for Last mode status of Vehicle screen.
     */
    public static final String LAST_MODE_STATUS = "lastmode_status";

    /**
     * Default constructor.
     */
    private VsmServiceInterfaceConstants() {

    }

    /**
     * @brief Ids for vehicle settings features
     */
    @IntDef({

            Kind.SETTINGS_SNA,
            Kind.MAIN_SETTINGS,
            Kind.UNITS,
            Kind.UNIT_SET,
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
            Kind.LIGHT_SIGNATURE_LIGHTING,

            Kind.VEHICLE_CAMERA_TAB,
            Kind.EC_MIRROR_STATUS_SHORTCUT,
            Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP_SHORTCUT,
            Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST_SHORTCUT,
            Kind.VEHICLE_CONTROLS_BED_LOWERING_MODE_SHORTCUT,

            Kind.TRAILER_LENGTH,
            Kind.TRAILER_WIDTH,
            Kind.TRAILER_CAMERA_HEIGHT,
            Kind.TRAILER_TYPE,
            Kind.TRAILER_TYPE_CONVENTIONAL,
            Kind.TRAILER_TYPE_GOOSENECK_FIFTH_WHEEL,

            Kind.MIRRORS,
            Kind.MIRROR_RAIN_SENSOR,
            Kind.MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE,
            Kind.MIRROR_AUTO_FOLD,
            Kind.MIRROR_HEADLIGHTS_WITH_WIPERS,

            Kind.TRAILER_REVERSE_GUIDANCE,

            Kind.TRAILER_SURROUND_CAMERA,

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
            Kind.SAFETY_INTELLIGENT_SPEED_LIMITER_W_OUT_CONFIRMATION,
            Kind.SAFETY_ACTIVE_LANE_MANAGEMENT,
            Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT,
            Kind.SAFETY_POST_COLLISION_BRAKING,
            Kind.SAFETY_ELECTRIC_POWER_STEERING_DEFAULT,
            Kind.SAFETY_PADDLE_SHIFTERS,
            Kind.SAFETY_POWER_SIDE_STEP,
            Kind.SAFETY_HILL_START_ASSIST,
            Kind.SAFETY_PARK_SENSE,
            Kind.SAFETY_FRONT_PARK_SENSE,
            Kind.SAFETY_TIRE_FILL_ASSIST,
            Kind.SAFETY_REAR_PARK_SENSE,
            Kind.SAFETY_PARK_SENSE_WITH_OUT_HC1_AND_HC2,

            Kind.RESET,
            Kind.RESET_APP_DRAWER_TO_DEFAULT_ORDER,
            Kind.RESET_RESTORE_APPS,
            Kind.RESET_RESTORE_SETTINGS_TO_DEFAULT_USER_ACTION,
            Kind.RESET_RESTORE_SETTINGS_TO_DEFAULT,
            Kind.RESET_CLEAR_PERSONAL_DATA_USER_ACTION,
            Kind.RESET_CLEAR_PERSONAL_DATA,
            Kind.RESET_MODEM_RESET,
            Kind.RESET_WIFI_PASSWORD_PROJECTION,


            Kind.KEY_SENSE,
            Kind.KEY_SENSE_SETUP_YES,
            Kind.KEY_SENSE_PIN_VALIDATION,
            Kind.KEY_SENSE_INCORRECT_PIN,
            Kind.KEY_SENSE_SETUP_BLOCKED,
            Kind.KEY_SENSE_SETTINGS,
            Kind.KEYSENSE_AUTOMATIC_EMERGENCY_BRAKING,
            Kind.KEYSENSE_PARK_SENSE,
            Kind.KEYSENSE_FRONT_PARKSENSE_VOLUME,
            Kind.KEYSENSE_REAR_PARKSENSE_VOLUME,
            Kind.KEYSENSE_BLIND_SPOT_ALERT,
            Kind.KEYSENSE_MAXIMUM_VEHICLE_SPEED,
            Kind.KEYSENSE_START_UP_FUEL_LEVEL_MESSAGE,
            Kind.KEYSENSE_EARLIER_LOW_FUEL_ALERT,
            Kind.FORWARD_COLLISION_WARNING,
            Kind.FORWARD_COLLISION_SENSITIVITY,
            Kind.KEYSENSE_FORWARD_COLLISION_WARNING_ACTIVE_BREAKING,

            Kind.LANGUAGE,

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
            Kind.MASSAGE_POP_UP_DISPLAYED_WITH_BUTTON_PRESS,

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
            Kind.TIME_FORMAT_12_24,
            Kind.SHOW_TIME_DURING_SCREEN_OFF,
            Kind.SHOW_TIME_AND_DATE_DURING_SCREEN_OFF,

            Kind.ACCESSIBILITY_SETTINGS,
            Kind.VIDEO_BUTTON_PLAYBACK,

            Kind.GEOLOCATION,

            Kind.SOFTWARE_UPDATES,
            Kind.SOFTWARE_DOWNLOADS_OVER_WIFI,
            Kind.CHECK_FOR_SOFTWARE_UPDATES,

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

            Kind.DD_POPUP_ON_SHORTCUT_CONFIRM,
            Kind.DD_POPUP_ON_SHORTCUT,
            Kind.DD_POPUP_ON_SHORTCUT_CLOSE,
            Kind.DD_POPUP_STATUS,

            Kind.EXTERNAL_TEMP,

            Kind.PAM_ALERT_MODE,
            Kind.PAM_ALERT_FRONT_VOLUME,
            Kind.PAM_ALERT_REAR_VOLUME,
            Kind.HOUR_MODE,
            Kind.LAST_MODE,

            Kind.MY_PROFILE,
            Kind.MY_PROFILE_MORE_OPTIONS,
            Kind.MY_PROFILE_LANGUAGE,
            Kind.MY_PROFILE_SET_THEME,
            Kind.MY_PROFILE_TIME_FORMAT,
            Kind.MY_PROFILE_AUDIO,
            Kind.MY_PROFILE_UNITS,
            Kind.MY_PROFILE_UNIT_SETTINGS,
            Kind.MY_PROFILE_NAVIGATION_SETTINGS,

            Kind.DROWSY_DRIVER_ALERT,
            Kind.DOORS_SOUND_HORN_WITH_LOCK_UNLOCK,
            Kind.CAMERA_DYNAMIC_GRID,
            Kind.SEAT_BELT_PULL,
            Kind.HIGHWAY_ASSIST,
            Kind.STEERING_WHEEL_VIBRATION,
            Kind.AUDIO_AUTO_ON_RADIO,
            Kind.AUDIO_RADIO_OFF_WITH_DOOR,
            Kind.VOLUME_NAVIGATION,
            Kind.VOLUME_MEDIA,
            Kind.VOLUME_PHONE,
            Kind.VOLUME_VOICE,
            Kind.BALANCE_FADE_FADE,
            Kind.BALANCE_FADE_BALANCE,
            Kind.EQUALIZER_TERBLE,
            Kind.EQUALIZER_MIDDLE,
            Kind.EQUALIZER_BASS,
            Kind.AUTO_PLAY,
            Kind.AUX_VOLUME_OFFSET,
            Kind.SURROUND_SOUND,
            Kind.SPEED_ADJUSTED_VOLUME,
            Kind.EQUALIZER,
            Kind.BALANCE_FADE,
            Kind.ENABLE_TWO_ACTIVE_PHONES,
            Kind.DO_NOT_DISTURB_MODE,
            Kind.DO_NOT_DISTURB_ALL,
            Kind.DEVICE_MAMAGER,
            Kind.PHONE_BLUETOOTH,
            Kind.COMPASS,
            Kind.ANTI_THEFT,
            Kind.DEALER_MODE,
            Kind.SCREEN_ON_OFF,
            Kind.SHOW_IGN_OFF_POPUP,
            Kind.SHOW_CANCELABLE_IGN_OFF_POPUP,
            Kind.SAFETY_LANE_SENSE,
            Kind.THREE_WAY_CALL_STATUS,
            Kind.SIRIUS_XM_SETTINGS,
            Kind.ANTI_THEFT_STATUS,
            Kind.SHOW_SETTING_SAVED_POPUP,
            Kind.REAR_CAMERA_STATUS,
            Kind.DATE_FORMAT,
            Kind.RESET_POPUP_CANCEL,
            Kind.SEATS_COMFORT,
            Kind.AUTO_ON_DRIVER_COMFORT,
            Kind.HEADLIGHT_OFF_DELAY_AVAILABILITY,
            Kind.SET_TIME_SECONDS,
            Kind.FORWARD_COLLISION_WARNING_AVAILABILITY,
            Kind.TRAFFIC_SIGN_ASSIST_AVAILABILITY,

            Kind.KEYSENSE_FORWARD_COLLISION_SENSITIVITY,
            Kind.KEYSENSE_FORWARD_COLLISION_WARNING,
            Kind.THEME_MODE_CHANGE_REQUEST,
            Kind.LAST_THEME_MODE_VALUE,


            Kind.TRAILER_ONE,
            Kind.TRAILER_TWO,
            Kind.TRAILER_THREE,
            Kind.TRAILER_FOUR,

            Kind.TRAILER_SETTING_USE_THIS_TRAILER_ONE,
            Kind.TRAILER_SETTING_USE_THIS_TRAILER_TWO,
            Kind.TRAILER_SETTING_USE_THIS_TRAILER_THREE,
            Kind.TRAILER_SETTING_USE_THIS_TRAILER_FOUR,

            Kind.TRAILER_SETTING_DELETE_TIRE_POPUP,

            Kind.IGN_CANCELABLE_POPUP_ACTION,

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
            Kind.PHONE_REPETITION,
            Kind.BATTERY_RESET_RECEIVED,
            Kind.DEV_OPTION_AVAILABILITY,
            Kind.RESET_TRIP_A,
            Kind.RESET_TRIP_B,
            Kind.PEDESTRIAN_EMERGENCY_BRAKING,
            Kind.GREETING_LIGHTS_TIME_SELECTION,
            Kind.SEATS_COMFORT_EASY_EXIT_SEATS,
            Kind.THIRD_ROW_SEAT_RECLINE_LOCKOUT,
            Kind.CURRENT_TIME_DATE,
            Kind.CURRENT_TIME_HOUR,
            Kind.CURRENT_TIME_MINUTE,
            Kind.CURRENT_TIME_YEAR,
            Kind.CURRENT_TIME_MONTH,
            Kind.CURRENT_TIME_SECONDS,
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
            Kind.SAFETY_PARK_SENSE_ACK,
            Kind.SAFETY_FRONT_PARK_SENSE_ACK,
            Kind.SAFETY_REAR_PARK_SENSE_ACK,
            Kind.SAFETY_TIRE_FILL_ASSIST_ACK,
            Kind.KEY_SENSE_ACK,
            Kind.KEYSENSE_AUTOMATIC_EMERGENCY_BRAKING_ACK,
            Kind.KEYSENSE_PARK_SENSE_ACK,
            Kind.KEYSENSE_FRONT_PARKSENSE_VOLUME_ACK,
            Kind.KEYSENSE_REAR_PARKSENSE_VOLUME_ACK,
            Kind.KEYSENSE_BLIND_SPOT_ALERT_ACK,
            Kind.KEYSENSE_MAXIMUM_VEHICLE_SPEED_ACK,
            Kind.KEYSENSE_START_UP_FUEL_LEVEL_MESSAGE_ACK,
            Kind.KEYSENSE_EARLIER_LOW_FUEL_ALERT_ACK,
            Kind.FORWARD_COLLISION_WARNING_ACK,
            Kind.FORWARD_COLLISION_SENSITIVITY_ACK,
            Kind.KEYSENSE_FORWARD_COLLISION_WARNING_ACTIVE_BREAKING_ACK,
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
            Kind.RESET_SHORTCUTS_CLEAR_PERSONAL_DATA,
            Kind.RESET_MODEM_RESET_ACK,
            Kind.TIME_CONVERSION_ACK,
            Kind.TIME_FORMAT_12_24_ACK,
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
            Kind.EXTERNAL_TEMP_ACK,
            Kind.ENGINEERING_MODE_ACK,
            Kind.DISPLAY_PHONE_REPETITION_ACK,
            Kind.DISPLAY_NAV_TURN_BY_TURN_ACK,
            Kind.SAFETY_PARK_SENSE_WITH_OUT_HC1_AND_HC2_ACK,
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
            Kind.RESET_WIFI_PASSWORD_PROJECTION_ACK,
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
            Kind.VOLUME_RINGTONE_ACK,
            Kind.BALANCE_FADE_FADE_ACK,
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
            Kind.SIRIUS_XM_SETTINGS_ACK,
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
            Kind.LICENSE_INFO_THIRD_PARTY_LICENSES_ACK,
            Kind.LICENSE_INFO_SYSTEM_WEBVIEW_LICENSES_ACK,
            Kind.ENCRYPT_TRUSTED_CREDENTIALS_SYSTEM_ACK,
            Kind.ENCRYPT_TRUSTED_CREDENTIALS_USER_ACK,
            Kind.DEVELOPER_OPTIONS_ACK,
            Kind.SAM_STATUS_ACK,
            Kind.TRAILER_SURROUND_CAMERA_ACK,
            Kind.TRAILER_LENGTH_ACK,
            Kind.TRAILER_WIDTH_ACK,
            Kind.TRAILER_CAMERA_HEIGHT_ACK,
            Kind.TRAILER_TYPE_ACK,
            Kind.TRAILER_TYPE_CONVENTIONAL_ACK,
            Kind.TRAILER_TYPE_GOOSENECK_FIFTH_WHEEL_ACK,

            Kind.SET_UP_ALL_TIRES_ACK,
            Kind.REPLACE_SINGLE_TIRE_ACK,
            Kind.SET_TARGET_TIRE_PRESSURE_ACK,
            Kind.DELETE_TIRE_SETTINGS_ACK,
            Kind.SET_UP_ALL_TIRES_DELETE_POPUP_ACK,
            Kind.SET_UP_ALL_TIRES_DELETE_POPUP_YES_ACK,

            Kind.KEYSENSE_FORWARD_COLLISION_SENSITIVITY_ACK,
            Kind.KEYSENSE_FORWARD_COLLISION_WARNING_ACK,

            Kind.TRAILER_ONE_ACK,
            Kind.TRAILER_TWO_ACK,
            Kind.TRAILER_THREE_ACK,
            Kind.TRAILER_FOUR_ACK,

            Kind.TRAILER_SETTING_USE_THIS_TRAILER_ONE_ACK,
            Kind.TRAILER_SETTING_USE_THIS_TRAILER_TWO_ACK,
            Kind.TRAILER_SETTING_USE_THIS_TRAILER_THREE_ACK,
            Kind.TRAILER_SETTING_USE_THIS_TRAILER_FOUR_ACK,

            Kind.TRAILER_SETTING_DELETE_TIRE_POPUP_ACK,

            Kind.VEHICLE_CAMERA_TAB_ACK,
            Kind.EC_MIRROR_STATUS_SHORTCUT_ACK,
            Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP_ACK,
            Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST_ACK,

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
            Kind.SAFETY_PARK_SENSE_ERR,
            Kind.SAFETY_FRONT_PARK_SENSE_ERR,
            Kind.SAFETY_REAR_PARK_SENSE_ERR,
            Kind.SAFETY_TIRE_FILL_ASSIST_ERR,
            Kind.KEY_SENSE_ERR,
            Kind.KEYSENSE_AUTOMATIC_EMERGENCY_BRAKING_ERR,
            Kind.KEYSENSE_PARK_SENSE_ERR,
            Kind.KEYSENSE_FRONT_PARKSENSE_VOLUME_ERR,
            Kind.KEYSENSE_REAR_PARKSENSE_VOLUME_ERR,
            Kind.KEYSENSE_BLIND_SPOT_ALERT_ERR,
            Kind.KEYSENSE_MAXIMUM_VEHICLE_SPEED_ERR,
            Kind.KEYSENSE_START_UP_FUEL_LEVEL_MESSAGE_ERR,
            Kind.KEYSENSE_EARLIER_LOW_FUEL_ALERT_ERR,
            Kind.FORWARD_COLLISION_WARNING_ERR,
            Kind.FORWARD_COLLISION_SENSITIVITY_ERR,
            Kind.KEYSENSE_FORWARD_COLLISION_WARNING_ACTIVE_BREAKING_ERR,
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
            Kind.RESET_CLEAR_PERSONAL_DATA_ERR,
            Kind.RESET_MODEM_RESET_ERR,
            Kind.TIME_CONVERSION_ERR,
            Kind.TIME_FORMAT_12_24_ERR,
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
            Kind.EXTERNAL_TEMP_ERR,
            Kind.ENGINEERING_MODE_ERR,
            Kind.DISPLAY_PHONE_REPETITION_ERR,
            Kind.DISPLAY_NAV_TURN_BY_TURN_ERR,
            Kind.SAFETY_PARK_SENSE_WITH_OUT_HC1_AND_HC2_ERR,
            Kind.AUDIO_AUTO_ON_RADIO_ERR,
            Kind.AUDIO_RADIO_OFF_WITH_DOOR_ERR,
            Kind.PAM_ALERT_MODE_ERR,
            Kind.PAM_ALERT_FRONT_VOLUME_ERR,
            Kind.PAM_ALERT_REAR_VOLUME_ERR,
            Kind.HOUR_MODE_ERR,
            Kind.DROWSY_DRIVER_ALERT_ERR,
            Kind.MASSAGE_POP_UP_DISPLAYED_WITH_BUTTON_PRESS_ERR,
            Kind.RESET_WIFI_PASSWORD_PROJECTION_ERR,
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
            Kind.SIRIUS_XM_SETTINGS_ERR,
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
            Kind.TRIP_AVAILABILITY,
            Kind.LICENSE_INFO_THIRD_PARTY_LICENSES_ERR,
            Kind.LICENSE_INFO_SYSTEM_WEBVIEW_LICENSES_ERR,
            Kind.ENCRYPT_TRUSTED_CREDENTIALS_SYSTEM_ERR,
            Kind.ENCRYPT_TRUSTED_CREDENTIALS_USER_ERR,
            Kind.DEVELOPER_OPTIONS_ERR,
            Kind.SAM_STATUS_ERR,
            Kind.TRAILER_SURROUND_CAMERA_ERR,
            Kind.TRAILER_LENGTH_ERR,
            Kind.TRAILER_WIDTH_ERR,
            Kind.TRAILER_CAMERA_HEIGHT_ERR,
            Kind.TRAILER_TYPE_ERR,
            Kind.TRAILER_TYPE_CONVENTIONAL_ERR,
            Kind.TRAILER_TYPE_GOOSENECK_FIFTH_WHEEL_ERR,

            Kind.SET_UP_ALL_TIRES_ERR,
            Kind.REPLACE_SINGLE_TIRE_ERR,
            Kind.SET_TARGET_TIRE_PRESSURE_ERR,
            Kind.DELETE_TIRE_SETTINGS_ERR,
            Kind.SET_UP_ALL_TIRES_DELETE_POPUP_ERR,
            Kind.SET_UP_ALL_TIRES_DELETE_POPUP_YES_ERR,

            Kind.KEYSENSE_FORWARD_COLLISION_SENSITIVITY_ERR,
            Kind.KEYSENSE_FORWARD_COLLISION_WARNING_ERR,

            Kind.TRAILER_ONE_ERR,
            Kind.TRAILER_TWO_ERR,
            Kind.TRAILER_THREE_ERR,
            Kind.TRAILER_FOUR_ERR,

            Kind.TRAILER_SETTING_USE_THIS_TRAILER_ONE_ERR,
            Kind.TRAILER_SETTING_USE_THIS_TRAILER_TWO_ERR,
            Kind.TRAILER_SETTING_USE_THIS_TRAILER_THREE_ERR,
            Kind.TRAILER_SETTING_USE_THIS_TRAILER_FOUR_ERR,

            Kind.TRAILER_SETTING_DELETE_TIRE_POPUP_ERR,

            Kind.VEHICLE_CAMERA_TAB_ERR,
            Kind.EC_MIRROR_STATUS_SHORTCUT_ERR,
            Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP_ERR,
            Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST_ERR,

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
            Kind.PROXI_BRAND_CONFIGURATION_2,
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
            Kind.PROXI_TEMPERATURE_DISPLAY,
            Kind.PROXI_VEHICLE_MODEL,

            Kind.PROXI_STOP_AND_START_CFG,
            Kind.PROXI_HYBRID_TYPE,
            Kind.PROXI_DRIVER_SIDE,
            Kind.PROXI_HEATED_SEAT_LEVELS,
            Kind.PROXI_HEATED_STEERING_LEVELS,
            Kind.PROXI_AUTO_PARK_BRAKE,
            Kind.PROXI_BLIND_SPOT_MONITORING,

            Kind.PROXI_DROWSY_DRIVER_ALERT,
            Kind.PROXI_BRAKES_HOLD_N_GO,
            Kind.PROXI_TRAFFIC_SIGN_RECOGNITION_MENU,
            Kind.PROXI_INTELLIGENT_SPEED_FUNCTION_MENU,
            Kind.PROXI_REMOTE_START,
            Kind.PROXI_OFF_ROAD,
            Kind.PROXI_FWD_FACING_CAMERA,
            Kind.PROXI_GEOLOCATION,
            Kind.PROXI_PHONE_REPETITION_MENU,
            Kind.PROXI_SMMD_PRESENT,
            Kind.PROXI_SURROUND_VIEW_CAMERA,
            Kind.PROXI_CVPAM_PRESENCE,
            Kind.PROXI_CAN_NODE_81,
            Kind.PARK_VIEW_CAMERA_REAR_DOOR,
            Kind.PROXI_FULL_AUTOMATIC_PARKING_SYSTEM,

            Kind.DOORS_PASSIVE_ENTRY_SELECTION,
            Kind.PROXI_PASSIVE_ENTRY_TYPES,

            Kind.PROXI_DUAL_REAR_WHEEL,
            Kind.PROXI_MAX_LOAD_PRESSURE_FRONT_TIRE,
            Kind.PROXI_MAX_LOAD_PRESSURE_REAR_TIRE,
            Kind.PROXI_AUTO_ON_DRIVER_COMFORT_MENU,
            Kind.PNET_PROXI_TRAILER_TPM,
            Kind.PNET_PROXI_ITBM,

            Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_3,
            Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_4,
            Kind.WORKING_CONDITION,
            Kind.EPB_MAINTENANCE_MODE_STATUS,
            Kind.EPB_MAINTENANCE_MODE_HMI_INDICATION,

            Kind.SET_UP_ALL_TIRES,
            Kind.REPLACE_SINGLE_TIRE,
            Kind.SET_TARGET_TIRE_PRESSURE,
            Kind.DELETE_TIRE_SETTINGS,
            Kind.SET_UP_ALL_TIRES_DELETE_POPUP,
            Kind.SET_UP_ALL_TIRES_DELETE_POPUP_YES,

            //newly added for G.Cherokke request : B527h
            Kind.TSR_ENABLE,
            Kind.EPB_MAINTENANCE_MODE,
            Kind.UNITS_EV_CONSUMPTION,
            Kind.POWER_LEVEL,
            Kind.PROFILE_NUMBER,
            Kind.PROFILE_SAVE_RECALL,
            Kind.ACT_LANE_MGT,
            Kind.ACT_LANE_MGT_STRENGTH,
            Kind.AUTO_FOLD_MIRROR,
            Kind.AUTO_SHOW_OFF_ROAD,
            Kind.BACKUP_CAMERA_DELAY,
            Kind.CALL_ACTION,
            Kind.CALL_REQUEST,
            Kind.CLEAR_PERSONAL_DATA,
            Kind.EASY_EXIT_D,
            Kind.EC_MIRROR_STATUS,
            Kind.ENG_OFF_PWR_DELAY,
            Kind.FL_HS_TLM,
            Kind.FL_VS_TLM,
            Kind.FR_HS_TLM,
            Kind.FR_VS_TLM,
            Kind.FORWARD_CAMERA_GUIDELINES,
            Kind.HP_UNITS,
            Kind.HSW_TLM,
            Kind.HWA_WHL_VIB,
            Kind.LIGHT_INTERIOR_ACCENT_LIGHTING,
            Kind.MOTORIZED_BELT,
            Kind.NIGHT_VISION,
            Kind.PED_EM_BREAK_WARN_ACT,
            Kind.PRIVACY_MODE,
            Kind.PROXIMITY_WU,
            Kind.RKE_MEMORY_LINK_ENABLE,
            Kind.STEER_FEEL,
            Kind.SVC_DELAY,
            Kind.SVC_GUIDELINES,
            Kind.THEFT_ALARM_NOTIFICATION,
            Kind.THIRD_ROW_POWER_LKT,
            Kind.TIRE_FILL_ALERT,
            Kind.TORQUE_UNIT,
            Kind.TRAIL_NAME,
            Kind.VIRTUAL_WALL,
            Kind.WIFI,
            Kind.AUDIO_REPETITION,
            Kind.EPB_MAINTENANCE_FDBK,
            Kind.ACTIVE_PARK_MODE,
            Kind.ACTIVE_PARK_MODE_ACK,
            Kind.ACTIVE_PARK_MODE_ERR,
            Kind.ACTIVE_PARK_PROX_CHIME,
            Kind.ACTIVE_PARK_PROX_CHIME_ACK,
            Kind.ACTIVE_PARK_PROX_CHIME_ERR,
            Kind.BACK_LIGHT_LEVEL,
            Kind.LIGHT_GREETING_LIGHTS_LEVEL,
            Kind.EPB_WORKING_CONDITION,
            Kind.RESTORE_APP_WL,
            Kind.RESTORE_DEFAULT_SETTINGS_WL,
            Kind.DISPLAY_AUTOSHOW_OFF_ROAD,
            Kind.TELEMATICSETUPACK,
            Kind.POWER_LEVEL_ONE,
            Kind.POWER_LEVEL_TWO,
            Kind.POWER_LEVEL_THREE,
            Kind.POWER_LEVEL_FOUR,
            Kind.POWER_LEVEL_FIVE,
            Kind.TIRE_PRESSURE_FRONT_AXLE_1,
            Kind.TIRE_PRESSURE_REAR_AXLE_1,
            Kind.TIRE_PRESSURE_FRONT_AXLE_2,
            Kind.TIRE_PRESSURE_REAR_AXLE_2,
            Kind.VEHICLE_REAR_SUNSHADE,
            Kind.VEHICLE_SCREEN_OFF,
            Kind.VEHICLE_CARGO_CAMERA,
            Kind.VEHICLE_BACKUP_CAMERA,
            Kind.VEHICLE_SURROUND_CAMERA,
            Kind.VEHICLE_REAR_VIEW_CAMERA,
            Kind.VEHICLE_TIRE_PRESSURE_WORKING_CONDITION,
            Kind.VEHICLE_ECO,
            Kind.VEHICLE_DRIVE_MODES,
            Kind.VEHICLE_SPORT,
            Kind.VEHICLE_SETTINGS,
            Kind.VEHICLE_HEADREST_FOLD,
            Kind.VEHICLE_POWER_SIDE_STEP,
            Kind.VEHICLE_AUX_CAMERA_1,
            Kind.VEHICLE_AUX_CAMERA_2,
            Kind.VEHICLE_EC_MIRROR_WORKING_CONDITION,
            Kind.VEHICLE_CONTROLS_TAB_AVAILABILITY,
            Kind.VEHICLE_CHANGED_CONTROLS_ID,
            Kind.VEHICLE_TIRE_FILL_ALERT,
            Kind.VEHICLE_TIRE_PRESSURE_FRONT_AXLE,
            Kind.VEHICLE_TIRE_PRESSURE_REAR_AXLE,
            Kind.PROXI_PROXIMITY_WAKEUP,
            Kind.E_CHARGE_SOC_RANGE,
            Kind.RESET_RESTORE_APPS_REQ,
            Kind.EV_CONSUMPTION_FUEL_KM_PER_KWH,
            Kind.EV_CONSUMPTION_FUEL_KWH_PER_HUNDRED_KM,
            Kind.EV_CONSUMPTION_FUEL_MILES_PER_KWH,
            Kind.EV_CONSUMPTION_FUEL_KWH_PER_MILES,
            Kind.EV_CONSUMPTION_FUEL_MPGE,
            Kind.SAFETY_TRAFFIC_SIGN_INFORMATION,
            Kind.E_SAVE,
            Kind.AUTO_ON_COMFORT,
            Kind.VALET_MODE,
            Kind.HEATED_SEAT_FL_STATUS,
            Kind.HEATED_SEAT_FR_STATUS,
            Kind.VENTED_SEAT_FL_STATUS,
            Kind.VENTED_SEAT_FR_STATUS,
            Kind.HEATED_STEERING_WHEEL_STATUS,
            Kind.BRAKES_SETTINGS_ENTERED,
            Kind.SETTING_ERR_POPUP,
            Kind.NAVIGATION,
            Kind.SHOW,
            Kind.ROUTING,
            Kind.SOUND,
            Kind.GENERAL,
            Kind.MAPVIEW,
            Kind.BALANCE,
            Kind.FADE,
            Kind.VEHICLE_FWD_FACING_CAMERA,
            Kind.VEHICLE_CAMERA_WORKING_CONDITION,
            Kind.TRAILER_LENGTH_STATUS,
            Kind.LANGUAGE_SET,
            Kind.SECOND_APP_PACKAGES_LIST,
            Kind.SECOND_APP_POPUP_STATUS,
            Kind.CLOCK_SETTINGS,
            Kind.RESET_RESTORE_APPS_USER_ACTION,
            Kind.VEHICLE_CONTROLS_THIRD_ROW_HEAD_REST,
            Kind.VEHICLE_CONTROLS_THIRD_ROW_HEAD_REST_WORKING_CONDITION,
            Kind.TBM_GPS_FAIL_STATUS,
            Kind.SURROUND_SOUND_AVAILABILITY,
            Kind.NOTIFY_TIME_SETTING_COMPLETION,
            Kind.RADIO_DAB_ALARM_REQ,
            Kind.RADIO_DAB_ALARM_RES,
            Kind.RADIO_DAB_ALARM_AVAILABILITY,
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
            Kind.NUMBER_OF_AXLES,
            Kind.SET_NUMBER_OF_AXLES,
            Kind.NUMBER_OF_TIRES,
            Kind.SET_NUMBER_OF_TIRES,
            Kind.NUMBER_OF_AXLES_ACK,
            Kind.NUMBER_OF_TIRES_ACK,
            Kind.NUMBER_OF_AXLES_ERR,
            Kind.NUMBER_OF_TIRES_ERR,
            Kind.TRAILER_TYRE_PRESSURE_CONFIGURED,
            Kind.TRAILER_TYRE_PRESSURE_CONFIGURED_ACK,
            Kind.TRAILER_TYRE_PRESSURE_CONFIGURED_ERR,
            Kind.TRAILER_TYRE_PRESSURE_NOT_CONFIGURED,
            Kind.TRAILER_TYRE_PRESSURE_NOT_CONFIGURED_ACK,
            Kind.CLEAR_TRLR_TPM_SETTINGS,
            Kind.CLEAR_TRLR_TPM_SETTINGS_ACK,
            Kind.CLEAR_TRLR_TPM_SETTINGS_ERR,
            Kind.TRAILER_POWER_MODE_CHANGE,
            Kind.TRAILER_POWER_MODE_CHANGE_ACK,
            Kind.TRAILER_POWER_MODE_CHANGE_ERR,
            Kind.PROGRAM_SINGLE_TPM,
            Kind.PROGRAM_SINGLE_TPM_ACK,
            Kind.PROGRAM_SINGLE_TPM_ERR,
            Kind.PROGRAM_SINGLE_TPM_RESET,
            Kind.PROGRAM_SINGLE_TPM_RESET_ACK,
            Kind.PROGRAM_SINGLE_TPM_RESET_ERR,
            Kind.START_TPM_PROGRAMMING,
            Kind.START_TPM_PROGRAMMING_ACK,
            Kind.START_TPM_PROGRAMMING_ERR,
            Kind.STOP_TPM_PROGRAMMING,
            Kind.STOP_TPM_PROGRAMMING_ACK,
            Kind.STOP_TPM_PROGRAMMING_ERR,
            Kind.SET_TRLR_TPM_PRESS,
            Kind.SET_TRLR_TPM_PRESS_ACK,
            Kind.SET_TRLR_TPM_PRESS_ERR,
            Kind.TPM_PROGRAM_COMPLETE,
            Kind.TPM_PROGRAM_NOT_COMPLETE,
            Kind.PROXI_VEHICLE_CAN_ARCHITECTURE,
            Kind.PROXI_PNET_PARK_SENSE_SETTING,
            Kind.PROXI_PNET_REAR_PARK_SENSE_VOLUME,
            Kind.PROXI_PNET_FRONT_PARK_SENSE_VOLUME,
            Kind.VEHICLE_TRAILER_REVERSE_CAMERA,
            Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA,
            Kind.PNET_PROXI_VEHICLE_LINE,
            Kind.PNET_PROXI_TBM_SECOND_GENERATION,
            Kind.PNET_PROXI_NETCFG_TBM,
            Kind.TRAILER_TIRE_PRESSURE_DELETE_POPUP_YES,
            Kind.TRAILER_TIRE_PRESSURE_DRIVER_DISTRACTION,
            Kind.TRAILER_TIRE_PRESSURE_DELETE_POPUP_NO,
            Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST,
            Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST_WORKING_CONDITION,
            Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST_ACC_DELAY,
            Kind.KEY_SENSE_PAM_ALERT_MODE,
            Kind.KEY_SENSE_PAM_ALERT_REAR_VOLUME,
            Kind.KEY_SENSE_PAM_ALERT_FRONT_VOLUME,
            Kind.PROXI_PNET_PARK_SENSE_KEYSENSE_SETTING,
            Kind.PROXI_PNET_KEYSENSE_FRONT_PARK_SENSE_VOLUME,
            Kind.PROXI_PNET_KEYSENSE_REAR_PARK_SENSE_VOLUME,
            Kind.PROXI_PNET_PARK_SENSE_KEYSENSE_WARNING_SETTING,
            Kind.KEY_SENSE_TEEN_KEY_PRESENCE,
            Kind.PHONE_INFORMATION_IN_CLUSTER_ENABLED,
            Kind.PROXI_SPECIAL_PACKAGES,
            Kind.KEY_SENSE_PAM_ALERT_MODE_SOUND,
            Kind.VEHICLE_CONTROLS_BED_LOWERING_MODE,
            Kind.TBM_STATUS,
            Kind.PROXI_PNET_PARK_SENSE_SOUND_DISPLAY_SETTING,
            Kind.PAM_ALERT_SOUND_DISPLAY_MODE,
            Kind.KEYSENSE_PIN_SETUP,
            Kind.KEYSENSE_PIN_STATUS_OK,
            Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_FRONT_VIEW,
            Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_REAR_VIEW,
            Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_LEFT_VIEW,
            Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_RIGHT_VIEW,
            Kind.LEFT_MIRROR_VIEW,
            Kind.RIGHT_MIRROR_VIEW,
            Kind.PRNDL_DISP,
            Kind.LANGUAGE_SET,
            Kind.PROXI_THEMED_SOUNDS,
            Kind.KEY_SENSE_RESET_PIN,
            Kind.KEY_SENSE_RESET_PIN_ACK,
            Kind.KEY_SENSE_RESET,
            Kind.LANGUAGE_HMI,
            Kind.CAMERA_FAVORITE,
            Kind.CAMERA_VEHICLE,
            Kind.CAMERA_TRAILER,
            Kind.CAMERA_AUX,
            Kind.CAMERA_MAIN_LIST,
            Kind.DATE_TIME_OFFSET_INITIAL,
            Kind.DATE_TIME_OFFSET_MANUAL,
            Kind.MANUAL_TIME_SET,
            Kind.PROXI_TRAILER_REVERSE_GUIDANCE,
            Kind.CONTROL_TAB_AVAILABILITY,
            Kind.PARK_VIEW_BACKUP_CAMERA_DYNAMIC_GUIDELINES,
            Kind.PARK_VIEW_BACKUP_CAMERA_STATIC_GUIDELINES,
            Kind.TRAILER_NOT_CONNECTED_POPUP,
            Kind.VEHICLE_FWD_FACING_CAMERA_WORKING_CONDITION,
            Kind.VEHICLE_REAR_VIEW_CAMERA_WORKING_CONDITION,
            Kind.VEHICLE_SURROUND_CAMERA_WORKING_CONDITION,
            Kind.VEHICLE_AUX_CAMERA_1_WORKING_CONDITION,
            Kind.VEHICLE_AUX_CAMERA_2_WORKING_CONDITION,
            Kind.VEHICLE_CARGO_CAMERA_WORKING_CONDITION,
            Kind.VEHICLE_TRAILER_REVERSE_CAMERA_WORKING_CONDITION,
            Kind.LEFT_MIRROR_VIEW_CAMERA_WORKING_CONDITION,
            Kind.RIGHT_MIRROR_VIEW_CAMERA_WORKING_CONDITION,
            Kind.CAMERA_CHMSL_DYNAMIC_CENTERLINE,
            Kind.CAMERA_CHMSL_GUIDEANCELINE,
            Kind.AUTO_ON_DRIVER_COMFORT_FEATURE,
            Kind.TRAILER_360_SURROUND_VIEW_CAMERA_WORKING_CONDITION,
            Kind.TRAILER_360_SURROUND_VIEW_CAMERA_FRONT_VIEW_WORKING_CONDITION,
            Kind.TRAILER_360_SURROUND_VIEW_CAMERA_REAR_VIEW_WORKING_CONDITION,
            Kind.TRAILER_360_SURROUND_VIEW_CAMERA_LEFT_VIEW_WORKING_CONDITION,
            Kind.TRAILER_360_SURROUND_VIEW_CAMERA_RIGHT_VIEW_WORKING_CONDITION,
            Kind.VEHICLE_CONTROLS_THIRD_ROW_HEAD_REST,
            Kind.VEHICLE_CONTROLS_THIRD_ROW_HEAD_REST_WORKING_CONDITION,
            Kind.CAMERA_TAB_PRESENCE_CAMERA_WORKING_CONDITION_CHANGE,
            Kind.NOTIFY_IGN_ALL_CAMERA,
            Kind.VEHICLE_TOP_PLUS_FRONT_CAMERA,
            Kind.VEHICLE_TOP_PLUS_FRONT_CAMERA_WORKING_CONDITION,
            Kind.VEHICLE_TOP_PLUS_REAR_CAMERA,
            Kind.VEHICLE_TOP_PLUS_REAR_CAMERA_WORKING_CONDITION,
            Kind.VEHICLE_FRONT_CROSS_PATH_CAMERA,
            Kind.VEHICLE_FRONT_CROSS_PATH_CAMERA_WORKING_CONDITION,
            Kind.VEHICLE_REAR_CROSS_PATH_CAMERA,
            Kind.VEHICLE_REAR_CROSS_PATH_CAMERA_WORKING_CONDITION,
            Kind.IGN_UPDATE,
            Kind.TIME_AND_DATE_DT25,
            Kind.WELCOME_ONBOARD_SOUND,
            Kind.WELCOME_ONBOARD_SOUND_ACK,
            Kind.WELCOME_ONBOARD_SOUND_ERR,
            Kind.REAR_SEAT_ALERT_WL23,
            Kind.TRAFFIC_SIGN_ASSIST_OFFSET_KPH_WL23,
            Kind.TRAFFIC_SIGN_ASSIST_OFFSET_MPH_WL23,
            Kind.TRAFFIC_SIGN_ASSIST_OFFSET_WL23,
            Kind.BLIND_SPOT_ALERT_WARNING_POPUP,
            Kind.SUSPENSION_DEFAULT_RIDE_HEIGHT,
            Kind.AUTO_TRAILER_LIGHT_CHECK,
            Kind.AUX_SWITCHES,
            Kind.AUX_ONE,
            Kind.AUX_ONE_TYPE,
            Kind.AUX_ONE_POWER_SOURCE,
            Kind.AUX_ONE_RECALL_LAST_STATE,
            Kind.AUX_TWO,
            Kind.AUX_TWO_TYPE,
            Kind.AUX_TWO_POWER_SOURCE,
            Kind.AUX_TWO_RECALL_LAST_STATE,
            Kind.AUX_THREE,
            Kind.AUX_THREE_TYPE,
            Kind.AUX_THREE_POWER_SOURCE,
            Kind.AUX_THREE_RECALL_LAST_STATE,
            Kind.AUX_FOUR,
            Kind.AUX_FOUR_TYPE,
            Kind.AUX_FOUR_POWER_SOURCE,
            Kind.AUX_FOUR_RECALL_LAST_STATE,
            Kind.AUX_FIVE,
            Kind.AUX_FIVE_TYPE,
            Kind.AUX_FIVE_POWER_SOURCE,
            Kind.AUX_FIVE_RECALL_LAST_STATE,
            Kind.AUX_SIX,
            Kind.AUX_SIX_TYPE,
            Kind.AUX_SIX_POWER_SOURCE,
            Kind.AUX_SIX_RECALL_LAST_STATE,
            Kind.SERVICE_MODE,
            Kind.POWER_TAILGATE,
            Kind.VEHICLE_TRAILER_TIRE_PRESSURE_WORKING_CONDITION,
            Kind.TIRE_PRESSURE_ALERT_PRESS_WL23,
            Kind.SAVED_TIRE_PRESSURE_FRONT_AXLE,
            Kind.SAVED_TIRE_PRESSURE_REAR_AXLE
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface Kind {
        int SETTINGS_SNA = -1;

        int MAIN_SETTINGS = 0;
        int UNITS = 1;
        int UNIT_SET = 3175;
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
        int MIRROR_AUTO_FOLD = 27;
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
        int SAFETY_INTELLIGENT_SPEED_LIMITER_W_OUT_CONFIRMATION = 77;
        int SAFETY_ACTIVE_LANE_MANAGEMENT = 78;
        int SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT = 79;
        int SAFETY_POST_COLLISION_BRAKING = 3060;
        int SAFETY_ELECTRIC_POWER_STEERING_DEFAULT = 80;
        int SAFETY_PADDLE_SHIFTERS = 81;
        int SAFETY_POWER_SIDE_STEP = 82;
        int SAFETY_HILL_START_ASSIST = 83;
        int SAFETY_PARK_SENSE = 84;
        int SAFETY_FRONT_PARK_SENSE = 85;
        int SAFETY_REAR_PARK_SENSE = 86;
        int SAFETY_TIRE_FILL_ASSIST = 87;
        int KEY_SENSE = 88;
        int KEY_SENSE_SETUP_YES = 1010;
        int KEY_SENSE_PIN_VALIDATION = 1011;
        int KEY_SENSE_INCORRECT_PIN = 1012;
        int KEY_SENSE_SETUP_BLOCKED = 1013;
        int KEY_SENSE_SETTINGS = 1014;
        int KEYSENSE_AUTOMATIC_EMERGENCY_BRAKING = 89;
        int KEYSENSE_PARK_SENSE = 90;
        int KEYSENSE_FRONT_PARKSENSE_VOLUME = 91;
        int KEYSENSE_REAR_PARKSENSE_VOLUME = 92;
        int KEYSENSE_BLIND_SPOT_ALERT = 93;
        int KEYSENSE_MAXIMUM_VEHICLE_SPEED = 94;
        int KEYSENSE_START_UP_FUEL_LEVEL_MESSAGE = 95;
        int KEYSENSE_EARLIER_LOW_FUEL_ALERT = 96;
        int FORWARD_COLLISION_WARNING = 97;
        int FORWARD_COLLISION_SENSITIVITY = 98;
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
        int TIME_FORMAT_12_24 = 160;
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
        int SAFETY_PARK_SENSE_WITH_OUT_HC1_AND_HC2 = 173;
        int NOTIFICATION_SOUND = 3005;

        int SET_UP_ALL_TIRES = 3046;
        int REPLACE_SINGLE_TIRE = 3047;
        int SET_TARGET_TIRE_PRESSURE = 3048;
        int DELETE_TIRE_SETTINGS = 3049;
        int SET_UP_ALL_TIRES_DELETE_POPUP = 3251;
        int SET_UP_ALL_TIRES_DELETE_POPUP_YES = 3252;

        int KEYSENSE_FORWARD_COLLISION_SENSITIVITY = 3282;
        int KEYSENSE_FORWARD_COLLISION_WARNING = 3083;
        int VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_FRONT_VIEW = 3150;
        int VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_REAR_VIEW = 3151;
        int VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_LEFT_VIEW = 3152;
        int VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_RIGHT_VIEW = 3153;

        int TRAILER_ONE = 3290;
        int TRAILER_TWO = 3291;
        int TRAILER_THREE = 3292;
        int TRAILER_FOUR = 3293;

        int VEHICLE_CAMERA_TAB = 3299;
        int EC_MIRROR_STATUS_SHORTCUT = 3300;
        int VEHICLE_CONTROLS_POWER_SIDE_STEP_SHORTCUT = 3301;
        int VEHICLE_CONTROLS_THIRD_ROW_HEADREST_SHORTCUT = 3302;
        int VEHICLE_CONTROLS_BED_LOWERING_MODE_SHORTCUT = 3345;

        int TRAILER_SETTING_USE_THIS_TRAILER_ONE = 3294;
        int TRAILER_SETTING_USE_THIS_TRAILER_TWO = 3295;
        int TRAILER_SETTING_USE_THIS_TRAILER_THREE = 3296;
        int TRAILER_SETTING_USE_THIS_TRAILER_FOUR = 3297;

        int TRAILER_SETTING_DELETE_TIRE_POPUP = 3298;

        int DD_POPUP_ON_SHORTCUT_CONFIRM = 3390;
        int DD_POPUP_ON_SHORTCUT = 3391;
        int DD_POPUP_ON_SHORTCUT_CLOSE = 3392;
        int DD_POPUP_STATUS = 3393;

        int IGN_CANCELABLE_POPUP_ACTION = 3358;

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
        int SIRIUS_XM_SETTINGS = 243;
        int SIRIUS_XM_SETTINGS_AVAILABILITY = 244;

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
        int RADIO_DAB_SLIDESHOW_REQ = 1450;
        int RADIO_DAB_SELECT_ALL_REQ = 261;
        int RADIO_DAB_ROAD_TRAFFIC_FLASH_REQ = 262;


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
        int RADIO_DAB_SLIDESHOW_RES = 1451;

        int RADIO_DAB_SELECT_ALL_RES = 276;
        int RADIO_DAB_ROAD_TRAFFIC_FLASH_RES = 277;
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
        int RADIO_DAB_SPORT_REPORT_AVAILABILITY = 288;
        int RADIO_DAB_WARNING_ANNOUNCEMENT_AVAILABILITY = 289;
        int RADIO_DAB_WEATHER_FLASH_AVAILABILITY = 294;
        int HEADLIGHT_OFF_DELAY_AVAILABILITY = 291;
        int SET_TIME_SECONDS = 292;

        int SEATS_COMFORT = 293;
        int AUTO_ON_DRIVER_COMFORT = 290;

        int FORWARD_COLLISION_WARNING_AVAILABILITY = 293;
        int TRAFFIC_SIGN_ASSIST_AVAILABILITY = 294;
        int SYSTEM_INFORMATION = 295;
        int SYSTEM_ENCRYPTION_AND_CREDENTIALS = 296;
        int SYSTEM_OPENING_LINKS = 297;
        int SYSTEM_VERSION_INFO = 298;
        int SYSTEM_LICENSE_INFO = 299;
        int SYSTEM_FCC_ID = 300;


        int ENCRYPT_IMPORT_CREDENTIALS = 2000;
        int ENCRYPT_VIEW_MODIFY_CREDENTIALS = 2001;
        int ENCRYPT_STORAGE_TYPE = 2002;
        int ENCRYPT_TRUSTED_CREDENTIALS = 2003;
        int ENCRYPT_ENCRYPT_DEVICE = 2004;
        int VERSION_BUILD_NUMBER = 2005;
        int VERSION_ANDROID_VERSION = 2006;
        int VERSION_SECURITY_PATCH_LEVEL = 2007;
        int VERSION_KERNEL_VERSION = 2008;
        int VERSION_DEVICE_MODEL = 2009;
        int RADIO_DAB_SLIDESHOW_AVAILABILITY = 1452;

        int RESET_FACTORY_RESET = 2010;
        int LICENSE_INFO_THIRD_PARTY_LICENSES = 2011;
        int LICENSE_INFO_SYSTEM_WEBVIEW_LICENSES = 2012;
        int ENCRYPT_TRUSTED_CREDENTIALS_SYSTEM = 2013;
        int ENCRYPT_TRUSTED_CREDENTIALS_USER = 2014;

        int OPENING_LINKS_INSTANT_APPS = 2015;
        int OPENING_LINKS_INSTALLED_APPS = 2016;
        int RESET_POPUP_CANCEL = 2017;
        int DEVELOPER_OPTIONS = 2018;

        int SAM_STATUS = 2019;
        int PHONE_REPETITION = 2020;
        int BATTERY_RESET_RECEIVED = 2021;
        int DEV_OPTION_AVAILABILITY = 2022;
        int PEDESTRIAN_EMERGENCY_BRAKING = 2023;
        int GREETING_LIGHTS_TIME_SELECTION = 2024;
        int SEATS_COMFORT_EASY_EXIT_SEATS = 2025;
        int THIRD_ROW_SEAT_RECLINE_LOCKOUT = 2026;
        int HEATED_SEAT_FL_STATUS = 2028;
        int HEATED_SEAT_FR_STATUS = 2029;
        int VENTED_SEAT_FL_STATUS = 2030;
        int VENTED_SEAT_FR_STATUS = 2031;
        int HEATED_STEERING_WHEEL_STATUS = 2032;

        int POWER_LEVEL_WORKING_CONDITION = 2034;

        int BRAKES_SETTINGS_ENTERED = 2035;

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
        int HIDE_ALL_OPENED_POPUP = 2046;
        int SETTING_ERR_POPUP = 2047;
        int BALANCE = 2048;
        int FADE = 2049;
        int SETTING_ECALL_STATUS = 2050;
        int SETTING_ECALL_NOT_AVAILABLE_POPUP = 2051;
        int TRAILER_LENGTH_STATUS = 2052;


        int GEOLOCATION_POPUP = 3906;
        int CURRENT_TIME_SECONDS = 2054;
        int RTC_TIME_SECONDS = 2055;
        int TRAILER_REVERSE_GUIDANCE = 3006;
        int TRAILER_SURROUND_CAMERA = 3100;
        int TRAILER_LENGTH = 3101;
        int TRAILER_WIDTH = 3102;
        int TRAILER_CAMERA_HEIGHT = 3103;
        int TRAILER_TYPE = 3104;
        int VOLUME_RINGTONE = 1001;
        int TRAILER_TYPE_CONVENTIONAL = 3027;
        int TRAILER_TYPE_GOOSENECK_FIFTH_WHEEL = 3028;

        int SHOW_TIME_DURING_SCREEN_OFF = 3003;
        int SHOW_TIME_DURING_SCREEN_OFF_ACK = 3303;
        int SHOW_TIME_DURING_SCREEN_OFF_ERR = 3603;
        int VEHICLE_TRAILER_REVERSE_CAMERA = 3053;
        int VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA = 3054;

        int SHOW_TIME_AND_DATE_DURING_SCREEN_OFF = 3004;
        int SHOW_TIME_AND_DATE_DURING_SCREEN_OFF_ACK = 3304;
        int SHOW_TIME_AND_DATE_DURING_SCREEN_OFF_ERR = 3604;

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
        int SAFETY_PARK_SENSE_ACK = 384;
        int SAFETY_FRONT_PARK_SENSE_ACK = 385;
        int SAFETY_REAR_PARK_SENSE_ACK = 386;
        int SAFETY_TIRE_FILL_ASSIST_ACK = 387;
        int KEY_SENSE_ACK = 388;
        int KEYSENSE_AUTOMATIC_EMERGENCY_BRAKING_ACK = 389;
        int KEYSENSE_PARK_SENSE_ACK = 390;
        int KEYSENSE_FRONT_PARKSENSE_VOLUME_ACK = 391;
        int KEYSENSE_REAR_PARKSENSE_VOLUME_ACK = 392;
        int KEYSENSE_BLIND_SPOT_ALERT_ACK = 393;
        int KEYSENSE_MAXIMUM_VEHICLE_SPEED_ACK = 394;
        int KEYSENSE_START_UP_FUEL_LEVEL_MESSAGE_ACK = 395;
        int KEYSENSE_EARLIER_LOW_FUEL_ALERT_ACK = 396;
        int FORWARD_COLLISION_WARNING_ACK = 397;
        int FORWARD_COLLISION_SENSITIVITY_ACK = 398;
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
        int TIME_FORMAT_12_24_ACK = 460;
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
        int SAFETY_PARK_SENSE_WITH_OUT_HC1_AND_HC2_ACK = 473;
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
        int VOLUME_RINGTONE_ACK = 505;
        int BALANCE_FADE_FADE_ACK = 500;
        int VOLUME_VOICE_ACK = 501;
        int VOLUME_PHONE_ACK = 502;
        int VOLUME_MEDIA_ACK = 503;
        int VOLUME_NAVIGATION_ACK = 504;
        int AUDIO_AUTO_ON_RADIO_ACK = 506;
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
        int RESET_WIFI_PASSWORD_PROJECTION_ACK = 528;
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
        int SIRIUS_XM_SETTINGS_ACK = 543;
        int AUTO_ON_COMFORT_ACK = 544;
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
        int OPENING_LINKS_INSTANT_APPS_ACK = 566;
        int OPENING_LINKS_INSTALLED_APPS_ACK = 567;
        int RESET_POPUP_CANCEL_ACK = 568;
        int SYSTEM_INFORMATION_ACK = 569;
        int DEVELOPER_OPTIONS_ACK = 570;
        int SAM_STATUS_ACK = 571;
        int BATTERY_RESET_RECEIVED_ACK = 572;
        int DEV_OPTION_AVAILABILITY_ACK = 573;
        int TRAILER_REVERSE_GUIDANCE_ACK = 3306;
        int TRAILER_SURROUND_CAMERA_ACK = 3400;
        int TRAILER_LENGTH_ACK = 3401;
        int TRAILER_WIDTH_ACK = 3402;
        int TRAILER_CAMERA_HEIGHT_ACK = 3403;
        int TRAILER_TYPE_ACK = 3404;
        int NOTIFICATION_SOUND_ACK = 3305;
        int TRAILER_TYPE_CONVENTIONAL_ACK = 3327;
        int TRAILER_TYPE_GOOSENECK_FIFTH_WHEEL_ACK = 3328;

        int SET_UP_ALL_TIRES_ACK = 3346;
        int REPLACE_SINGLE_TIRE_ACK = 3347;
        int SET_TARGET_TIRE_PRESSURE_ACK = 3348;
        int DELETE_TIRE_SETTINGS_ACK = 3349;
        int SET_UP_ALL_TIRES_DELETE_POPUP_ACK = 3551;
        int SET_UP_ALL_TIRES_DELETE_POPUP_YES_ACK = 3552;

        int KEYSENSE_FORWARD_COLLISION_SENSITIVITY_ACK = 3382;
        int KEYSENSE_FORWARD_COLLISION_WARNING_ACK = 3383;

        int TRAILER_ONE_ACK = 3590;
        int TRAILER_TWO_ACK = 3591;
        int TRAILER_THREE_ACK = 3592;
        int TRAILER_FOUR_ACK = 3593;

        int TRAILER_SETTING_USE_THIS_TRAILER_ONE_ACK = 3594;
        int TRAILER_SETTING_USE_THIS_TRAILER_TWO_ACK = 3595;
        int TRAILER_SETTING_USE_THIS_TRAILER_THREE_ACK = 3596;
        int TRAILER_SETTING_USE_THIS_TRAILER_FOUR_ACK = 3597;

        int TRAILER_SETTING_DELETE_TIRE_POPUP_ACK = 3598;

        int VEHICLE_CAMERA_TAB_ACK = 3599;
        int EC_MIRROR_STATUS_SHORTCUT_ACK = 3600;
        int VEHICLE_CONTROLS_POWER_SIDE_STEP_ACK = 3601;
        int VEHICLE_CONTROLS_THIRD_ROW_HEADREST_ACK = 3602;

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
        int SAFETY_PARK_SENSE_ERR = 684;
        int SAFETY_FRONT_PARK_SENSE_ERR = 685;
        int SAFETY_REAR_PARK_SENSE_ERR = 686;
        int SAFETY_TIRE_FILL_ASSIST_ERR = 687;
        int KEY_SENSE_ERR = 688;
        int KEYSENSE_AUTOMATIC_EMERGENCY_BRAKING_ERR = 689;
        int KEYSENSE_PARK_SENSE_ERR = 690;
        int KEYSENSE_FRONT_PARKSENSE_VOLUME_ERR = 691;
        int KEYSENSE_REAR_PARKSENSE_VOLUME_ERR = 692;
        int KEYSENSE_BLIND_SPOT_ALERT_ERR = 693;
        int KEYSENSE_MAXIMUM_VEHICLE_SPEED_ERR = 694;
        int KEYSENSE_START_UP_FUEL_LEVEL_MESSAGE_ERR = 695;
        int KEYSENSE_EARLIER_LOW_FUEL_ALERT_ERR = 696;
        int FORWARD_COLLISION_WARNING_ERR = 697;
        int FORWARD_COLLISION_SENSITIVITY_ERR = 698;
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
        int TIME_FORMAT_12_24_ERR = 760;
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
        int SAFETY_PARK_SENSE_WITH_OUT_HC1_AND_HC2_ERR = 773;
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
        int SIRIUS_XM_SETTINGS_ERR = 843;
        int AUTO_ON_COMFORT_ERR = 844;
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
        int OPENING_LINKS_INSTANT_APPS_ERR = 866;
        int OPENING_LINKS_INSTALLED_APPS_ERR = 867;
        int RESET_POPUP_CANCEL_ERR = 868;
        int SYSTEM_INFORMATION_ERR = 869;
        int DEVELOPER_OPTIONS_ERR = 870;
        int SAM_STATUS_ERR = 871;
        int BATTERY_RESET_RECEIVED_ERR = 872;
        int DEV_OPTION_AVAILABILITY_ERR = 873;
        int TRIP_AVAILABILITY = 874;
        int TRAILER_REVERSE_GUIDANCE_ERR = 3606;
        int TRAILER_SURROUND_CAMERA_ERR = 3700;
        int TRAILER_LENGTH_ERR = 3701;
        int TRAILER_WIDTH_ERR = 3702;
        int TRAILER_CAMERA_HEIGHT_ERR = 3703;
        int TRAILER_TYPE_ERR = 3704;
        int TRAILER_TYPE_CONVENTIONAL_ERR = 3627;
        int TRAILER_TYPE_GOOSENECK_FIFTH_WHEEL_ERR = 3628;
        int NOTIFICATION_SOUND_ERR = 3605;


        int SET_UP_ALL_TIRES_ERR = 3646;
        int REPLACE_SINGLE_TIRE_ERR = 3647;
        int SET_TARGET_TIRE_PRESSURE_ERR = 3648;
        int DELETE_TIRE_SETTINGS_ERR = 3649;
        int SET_UP_ALL_TIRES_DELETE_POPUP_ERR = 3851;
        int SET_UP_ALL_TIRES_DELETE_POPUP_YES_ERR = 3852;

        int KEYSENSE_FORWARD_COLLISION_SENSITIVITY_ERR = 3682;
        int KEYSENSE_FORWARD_COLLISION_WARNING_ERR = 3683;

        int TRAILER_ONE_ERR = 3890;
        int TRAILER_TWO_ERR = 3891;
        int TRAILER_THREE_ERR = 3892;
        int TRAILER_FOUR_ERR = 3893;

        int TRAILER_SETTING_USE_THIS_TRAILER_ONE_ERR = 3894;
        int TRAILER_SETTING_USE_THIS_TRAILER_TWO_ERR = 3895;
        int TRAILER_SETTING_USE_THIS_TRAILER_THREE_ERR = 3896;
        int TRAILER_SETTING_USE_THIS_TRAILER_FOUR_ERR = 3897;

        int TRAILER_SETTING_DELETE_TIRE_POPUP_ERR = 3898;

        int VEHICLE_CAMERA_TAB_ERR = 3899;
        int EC_MIRROR_STATUS_SHORTCUT_ERR = 3900;
        int VEHICLE_CONTROLS_POWER_SIDE_STEP_ERR = 3901;
        int VEHICLE_CONTROLS_THIRD_ROW_HEADREST_ERR = 3902;

        int PROXI_CORNERING_LIGHT = 901;
        int PROXI_GREETING_LIGHTS_MENU = 902;
        int PROXI_HALF_TORQUE_SENSIBILITY = 903;
        int PROXI_SIDE_DISTANCE_WARNING = 904;
        int PROXI_RAIN_SENSOR = 905;
        int PROXI_ODO_UNITS_CHANGE = 906;
        int PROXI_TYRE_PRESSURE_UNIT_MENU = 907;
        int PROXI_EXTERNAL_TEMPERATURE_SENSOR = 908;
        int PROXI_FUEL_TYPE = 909;
        int PROXI_DRL_MENU_ENABLE = 910;
        int PROXI_TWILIGHT_SENSOR = 911;
        int PROXI_CAN_NODE_51 = 912;
        int PROXI_CAN_NODE_52 = 913;
        int PROXI_COUNTRY_CODE = 914;
        int PROXI_PASSIVE_ENTRY_MENU = 915;
        int PROXI_REMOTE_DOOR_UNLOCK_MENU = 916;
        int PROXI_SOUND_HORN_REMOTE_START_MENU = 917;
        int PROXI_AUTO_DOOR_UNLOCK_MENU = 918;
        int PROXI_HORN_CHIRP_MENU = 919;
        int PROXI_AUTO_CLOSE_MENU = 920;
        int PROXI_FLASH_LIGHT_WITH_LOCK_MENU = 921;
        int PROXI_AHBM_FEATURE_MENU = 922;
        int PROXI_AMBIENT_LIGHTING_FUNCTION = 923;
        int PROXI_AMBIENT_DIMMER_SWITCH = 924;
        int PROXI_SELEC_TRACK_THEME = 925;
        int PROXI_SELEC_TERRAIN_THEME = 926;
        int PROXI_BRAND_CONFIGURATION_2 = 927;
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
        int PARK_VIEW_CAMERA_REAR_DOOR = 963;

        int PROXI_FULL_AUTOMATIC_PARKING_SYSTEM = 1458;

        int PROXI_PASSIVE_ENTRY_TYPES = 965;
        int DOORS_PASSIVE_ENTRY_SELECTION = 2060;


        int DRIVER_DISTRACTION_JUDGEMENT_TYPE_1 = 2200;
        int DRIVER_DISTRACTION_JUDGEMENT_TYPE_3 = 2201;
        int DRIVER_DISTRACTION_JUDGEMENT_TYPE_4 = 2202;
        int WORKING_CONDITION = 2203;

        int EPB_MAINTENANCE_MODE_STATUS = 1204;
        int EPB_MAINTENANCE_MODE_HMI_INDICATION = 1205;
        int SAFETY_INTELLIGENT_SPEED_LIMITER = 1206;

        int VEHICLE_INFO_SPEED_VSO = 1207;

        int TSR_ENABLE = 1311;
        int EPB_MAINTENANCE_MODE = 1312;
        int UNITS_EV_CONSUMPTION = 1313;
        int POWER_LEVEL = 1314;
        int PROFILE_NUMBER = 1315;
        int PROFILE_SAVE_RECALL = 1316;
        int ACT_LANE_MGT = 1317;
        int ACT_LANE_MGT_STRENGTH = 1318;
        int AUTO_FOLD_MIRROR = 1319;
        int AUTO_SHOW_OFF_ROAD = 1320;
        int BACKUP_CAMERA_DELAY = 1321;
        int CALL_ACTION = 1322;
        int CALL_REQUEST = 1323;
        int CLEAR_PERSONAL_DATA = 1324;
        int EASY_EXIT_D = 1325;
        int EC_MIRROR_STATUS = 1326;
        int ENG_OFF_PWR_DELAY = 1327;
        int FL_HS_TLM = 1328;
        int FL_VS_TLM = 1329;
        int FR_HS_TLM = 1330;
        int FR_VS_TLM = 1331;
        int FORWARD_CAMERA_GUIDELINES = 1332;
        int HP_UNITS = 1333;
        int HSW_TLM = 1334;
        int HWA_WHL_VIB = 1335;
        int LIGHT_INTERIOR_ACCENT_LIGHTING = 1337;
        int MOTORIZED_BELT = 1338;
        int NAVIGATION_REPETITION = 1339;
        int NIGHT_VISION = 1340;
        int PED_EM_BREAK_WARN_ACT = 1341;
        int PRIVACY_MODE = 1343;
        int PROXIMITY_WU = 1344;
        int RKE_MEMORY_LINK_ENABLE = 1347;
        int STEER_FEEL = 1348;
        int STEER_DIRECT_LIGHTS = 1349;
        int SVC_DELAY = 1350;
        int SVC_GUIDELINES = 1351;
        int THEFT_ALARM_NOTIFICATION = 1352;
        int THIRD_ROW_POWER_LKT = 1353;
        int TIRE_FILL_ALERT = 1354;
        int TORQUE_UNIT = 1355;
        int TRAIL_NAME = 1356;
        int VIRTUAL_WALL = 1358;
        int WIFI = 1359;
        int AUDIO_REPETITION = 1360;
        int EPB_MAINTENANCE_FDBK = 1370;

        int ACTIVE_PARK_MODE = 1371;
        int ACTIVE_PARK_MODE_ACK = 1454;
        int ACTIVE_PARK_MODE_ERR = 1455;
        int ACTIVE_PARK_PROX_CHIME = 1372;
        int ACTIVE_PARK_PROX_CHIME_ACK = 1456;
        int ACTIVE_PARK_PROX_CHIME_ERR = 1457;
        int BACK_LIGHT_LEVEL = 1373;
        int LIGHT_GREETING_LIGHTS_LEVEL = 1374;
        int EPB_WORKING_CONDITION = 1375;
        int RESTORE_APP_WL = 1376;
        int RESTORE_DEFAULT_SETTINGS_WL = 1377;
        int DISPLAY_AUTOSHOW_OFF_ROAD = 1378;
        int TELEMATICSETUPACK = 1379;

        int POWER_LEVEL_ONE = 1380;
        int POWER_LEVEL_TWO = 1381;
        int POWER_LEVEL_THREE = 1382;
        int POWER_LEVEL_FOUR = 1383;
        int POWER_LEVEL_FIVE = 1384;

        //VC options
        int TIRE_PRESSURE_FRONT_AXLE_1 = 1385;
        int TIRE_PRESSURE_REAR_AXLE_1 = 1386;
        int TIRE_PRESSURE_FRONT_AXLE_2 = 1387;
        int TIRE_PRESSURE_REAR_AXLE_2 = 1388;

        int VEHICLE_REAR_SUNSHADE = 1389;
        int VEHICLE_SCREEN_OFF = 1390;
        int VEHICLE_CARGO_CAMERA = 1391;
        int VEHICLE_BACKUP_CAMERA = 1392;
        int VEHICLE_SURROUND_CAMERA = 1393;
        int VEHICLE_REAR_VIEW_CAMERA = 1394;
        int VEHICLE_TIRE_PRESSURE_WORKING_CONDITION = 1395;
        int VEHICLE_ECO = 1396;
        int VEHICLE_DRIVE_MODES = 1397;
        int VEHICLE_SPORT = 1398;
        int VEHICLE_SETTINGS = 1399;
        int VEHICLE_HEADREST_FOLD = 1400;
        int VEHICLE_POWER_SIDE_STEP = 1401;
        int VEHICLE_AUX_CAMERA_1 = 1402;
        int VEHICLE_AUX_CAMERA_2 = 1403;
        int VEHICLE_CHANGED_CONTROLS_ID = 1404;
        int VEHICLE_CONTROLS_TAB_AVAILABILITY = 1405;
        int VEHICLE_EC_MIRROR_WORKING_CONDITION = 1406;
        int VEHICLE_TIRE_FILL_ALERT = 1407;
        int VEHICLE_TIRE_PRESSURE_FRONT_AXLE = 1408;
        int VEHICLE_TIRE_PRESSURE_REAR_AXLE = 1409;
        int PROXI_PROXIMITY_WAKEUP = 1410;

        int E_CHARGE_SOC_RANGE = 1411;
        int RESET_RESTORE_APPS_REQ = 1412;

        int EV_CONSUMPTION_FUEL_KM_PER_KWH = 1413;
        int EV_CONSUMPTION_FUEL_KWH_PER_HUNDRED_KM = 1414;
        int EV_CONSUMPTION_FUEL_MILES_PER_KWH = 1415;
        int EV_CONSUMPTION_FUEL_KWH_PER_MILES = 1416;
        int EV_CONSUMPTION_FUEL_MPGE = 1417;
        int SAFETY_TRAFFIC_SIGN_INFORMATION = 1418;
        int E_SAVE = 1419;
        int AUTO_ON_COMFORT = 1420;

        int NAVIGATION = 1421;
        int SHOW = 1422;
        int ROUTING = 1423;
        int SOUND = 1424;
        int GENERAL = 1425;
        int MAPVIEW = 1426;
        int MY_PROFILE_NAVIGATION_SETTINGS = 1427;
        int VEHICLE_FWD_FACING_CAMERA = 1428;
        int VALET_MODE = 1429;
        int VEHICLE_CAMERA_WORKING_CONDITION = 1430;
        int LANGUAGE_SET = 1431;

        int SECOND_APP_PACKAGES_LIST = 1432;
        int SECOND_APP_POPUP_STATUS = 1433;
        int CLOCK_SETTINGS = 1210;

        //Radio Emergency Alarm kinf newly added
        int RADIO_EMERGENCY_ALARM_REQ = 1436;
        int RADIO_EMERGENCY_ALARM_RES = 1437;
        int RADIO_EMERGENCY_ALARM_AVAILABILITY = 1438;

        int RESET_RESTORE_APPS_USER_ACTION = 1211;
        int RADIO_DAB_ALARM_REQ = 3000;
        int RADIO_DAB_ALARM_RES = 3001;
        int RADIO_DAB_ALARM_AVAILABILITY = 3002;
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
        int TRAILER_SETTING_TOW_NAV_SPECIFIC_NAV = 4000;
        int TRAILER_SETTING_TOW_NAV_SPECIFIC_NAV_ACK = 4300;
        int TRAILER_SETTING_TOW_NAV_SPECIFIC_NAV_ERR = 4600;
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

        int TRAILER_TYRE_PRESSURE_CONFIGURED = 3068;
        int TRAILER_TYRE_PRESSURE_CONFIGURED_ACK = 3342;
        int TRAILER_TYRE_PRESSURE_CONFIGURED_ERR = 3642;
        int TRAILER_TYRE_PRESSURE_NOT_CONFIGURED = 3069;
        int TRAILER_TYRE_PRESSURE_NOT_CONFIGURED_ACK = 3343;
        int NUMBER_OF_AXLES = 3061;
        int NUMBER_OF_TIRES = 3062;
        int NUMBER_OF_AXLES_ACK = 3361;
        int NUMBER_OF_TIRES_ACK = 3362;
        int NUMBER_OF_AXLES_ERR = 3661;
        int NUMBER_OF_TIRES_ERR = 3662;
        int CLEAR_TRLR_TPM_SETTINGS = 3063;
        int CLEAR_TRLR_TPM_SETTINGS_ACK = 3363;
        int CLEAR_TRLR_TPM_SETTINGS_ERR = 3663;
        int TRAILER_POWER_MODE_CHANGE = 3170;
        int TRAILER_POWER_MODE_CHANGE_ACK = 3470;
        int TRAILER_POWER_MODE_CHANGE_ERR = 3770;
        int PROGRAM_SINGLE_TPM = 3064;
        int PROGRAM_SINGLE_TPM_ACK = 3364;
        int PROGRAM_SINGLE_TPM_ERR = 3664;
        int PROGRAM_SINGLE_TPM_RESET = 3164;
        int PROGRAM_SINGLE_TPM_RESET_ACK = 3464;
        int PROGRAM_SINGLE_TPM_RESET_ERR = 3764;
        int START_TPM_PROGRAMMING = 3065;
        int START_TPM_PROGRAMMING_ACK = 3365;
        int START_TPM_PROGRAMMING_ERR = 3665;
        int STOP_TPM_PROGRAMMING = 3066;
        int STOP_TPM_PROGRAMMING_ACK = 3366;
        int STOP_TPM_PROGRAMMING_ERR = 3666;
        int SET_TRLR_TPM_PRESS = 3067;
        int SET_TRLR_TPM_PRESS_BSM = 3071;
        int SET_TRLR_TPM_PRESS_LSM = 3072;
        int SET_TRLR_TPM_PRESS_ACK = 3367;
        int SET_TRLR_TPM_PRESS_ERR = 3667;
        int TPM_PROGRAM_COMPLETE = 3070;
        int TPM_PROGRAM_NOT_COMPLETE = 3073;
        int PROXI_VEHICLE_CAN_ARCHITECTURE = 3074;
        int PROXI_DUAL_REAR_WHEEL = 3643;
        int PROXI_MAX_LOAD_PRESSURE_FRONT_TIRE = 3644;
        int PROXI_MAX_LOAD_PRESSURE_REAR_TIRE = 3645;
        int PROXI_AUTO_ON_DRIVER_COMFORT_MENU = 3650;
        int KEYSENSE_PIN_SETUP = 1015;
        int KEYSENSE_PIN_STATUS_OK = 1016;
        int PNET_PROXI_TRAILER_TPM = 3654;
        int PNET_PROXI_ITBM = 3655;
        int TRAILER_TIRE_PRESSURE_DELETE_POPUP_NO = 3656;
        int PROXI_PNET_PARK_SENSE_SETTING = 3651;
        int PROXI_PNET_REAR_PARK_SENSE_VOLUME = 3652;
        int PROXI_PNET_FRONT_PARK_SENSE_VOLUME = 3653;
        int PNET_PROXI_TBM_SECOND_GENERATION = 3659;
        int PNET_PROXI_NETCFG_TBM = 3657;
        int PNET_PROXI_VEHICLE_LINE = 3658;
        int TRAILER_TIRE_PRESSURE_DELETE_POPUP_YES = 3075;
        int TRAILER_TIRE_PRESSURE_DRIVER_DISTRACTION = 3076;
        int VEHICLE_CONTROLS_THIRD_ROW_HEADREST = 3077;
        int VEHICLE_CONTROLS_THIRD_ROW_HEADREST_WORKING_CONDITION = 3078;
        int VEHICLE_CONTROLS_THIRD_ROW_HEADREST_ACC_DELAY = 3079;
        int THEME_MODE = 3055;
        int DISPLAY_SET_THEME = 3056;
        int THEME_MODE_ERR = 3057;
        int KEY_SENSE_TEEN_KEY_PRESENCE = 3058;
        int KEY_SENSE_PAM_ALERT_MODE = 3059;
        int KEY_SENSE_PAM_ALERT_REAR_VOLUME = 3080;
        int KEY_SENSE_PAM_ALERT_FRONT_VOLUME = 3081;
        int PROXI_PNET_PARK_SENSE_KEYSENSE_SETTING = 3082;
        int PROXI_PNET_KEYSENSE_FRONT_PARK_SENSE_VOLUME = 3200;
        int PROXI_PNET_KEYSENSE_REAR_PARK_SENSE_VOLUME = 3084;
        int PROXI_PNET_PARK_SENSE_KEYSENSE_WARNING_SETTING = 3201;
        int TEEN_KEY_PARK_SENSE = 3091;
        int PHONE_INFORMATION_IN_CLUSTER_ENABLED = 3093;
        int TBM_STATUS = 3088;
        int PROXI_SPECIAL_PACKAGES = 3089;
        int KEY_SENSE_PAM_ALERT_MODE_SOUND = 3090;
        int KEY_SENSE_CLOSE_KEYPAD = 3086;
        int VEHICLE_CONTROLS_BED_LOWERING_MODE = 3096;
        int SET_NUMBER_OF_AXLES = 3097;
        int SET_NUMBER_OF_TIRES = 3098;
        int PROXI_PNET_PARK_SENSE_SOUND_DISPLAY_SETTING = 3094;
        int PAM_ALERT_SOUND_DISPLAY_MODE = 3095;
        int KEY_SENSE_RESET_PIN = 3500;
        int KEY_SENSE_RESET_PIN_ACK = 3101;
        int KEY_SENSE_RESET = 3102;

        int VEHICLE_CONTROLS_THIRD_ROW_HEAD_REST = 1439;
        int VEHICLE_CONTROLS_THIRD_ROW_HEAD_REST_WORKING_CONDITION = 1440;
        int THEME_MODE_CHANGE_REQUEST = 3091;
        int LAST_THEME_MODE_VALUE = 3092;

        int TBM_GPS_FAIL_STATUS = 1441;
        int SURROUND_SOUND_AVAILABILITY = 1442;
        int NOTIFY_TIME_SETTING_COMPLETION = 1444;
        int PRNDL_DISP = 1521;
        int LANGUAGE_HMI = 1448;
        int PROXI_THEMED_SOUNDS = 1446;


        int CAMERA_FAVORITE = 3133;
        int CAMERA_FAVORITE_ACK = 3397;
        int CAMERA_FAVORITE_ERR = 3697;

        int CAMERA_VEHICLE = 3134;
        int CAMERA_VEHICLE_ACK = 3398;
        int CAMERA_VEHICLE_ERR = 3698;

        int CAMERA_TRAILER = 3099;
        int CAMERA_TRAILER_ACK = 3399;
        int CAMERA_TRAILER_ERR = 3699;

        int CAMERA_AUX = 3105;
        int CAMERA_AUX_ACK = 3405;
        int CAMERA_AUX_ERR = 3705;

        int CAMERA_MAIN_LIST = 3106;
        int CAMERA_MAIN_LIST_ACK = 3406;
        int CAMERA_MAIN_LIST_ERR = 3706;
        int LEFT_MIRROR_VIEW = 3107;
        int LEFT_MIRROR_VIEW_ACK = 3407;
        int LEFT_MIRROR_VIEW_ERR = 3707;
        int RIGHT_MIRROR_VIEW = 3108;
        int RIGHT_MIRROR_VIEW_ACK = 3408;
        int RIGHT_MIRROR_VIEW_ERR = 3708;

        int DATE_TIME_OFFSET_INITIAL = 3109;
        int DATE_TIME_OFFSET_MANUAL = 3110;
        int MANUAL_TIME_SET = 3111;
        int AUTO_ON_DRIVER_COMFORT_FEATURE = 1449;
        int PROXI_TRAILER_REVERSE_GUIDANCE = 3709;
        int CONTROL_TAB_AVAILABILITY = 3113;
        int PARK_VIEW_BACKUP_CAMERA_DYNAMIC_GUIDELINES = 3710;
        int PARK_VIEW_BACKUP_CAMERA_STATIC_GUIDELINES = 3711;
        int TRAILER_NOT_CONNECTED_POPUP = 3712;
        int CAMERA_CHMSL_DYNAMIC_CENTERLINE = 3713;
        int CAMERA_CHMSL_GUIDEANCELINE = 3714;

        int VEHICLE_FWD_FACING_CAMERA_WORKING_CONDITION = 3114;
        int VEHICLE_REAR_VIEW_CAMERA_WORKING_CONDITION = 3115;
        int VEHICLE_SURROUND_CAMERA_WORKING_CONDITION = 3116;
        int VEHICLE_AUX_CAMERA_1_WORKING_CONDITION = 3117;
        int VEHICLE_AUX_CAMERA_2_WORKING_CONDITION = 3118;
        int VEHICLE_CARGO_CAMERA_WORKING_CONDITION = 3119;
        int VEHICLE_TRAILER_REVERSE_CAMERA_WORKING_CONDITION = 3120;
        int LEFT_MIRROR_VIEW_CAMERA_WORKING_CONDITION = 3121;
        int RIGHT_MIRROR_VIEW_CAMERA_WORKING_CONDITION = 3122;

        int TRAILER_360_SURROUND_VIEW_CAMERA_WORKING_CONDITION = 3123;
        int TRAILER_360_SURROUND_VIEW_CAMERA_FRONT_VIEW_WORKING_CONDITION = 3124;
        int TRAILER_360_SURROUND_VIEW_CAMERA_REAR_VIEW_WORKING_CONDITION = 3125;
        int TRAILER_360_SURROUND_VIEW_CAMERA_LEFT_VIEW_WORKING_CONDITION = 3126;
        int TRAILER_360_SURROUND_VIEW_CAMERA_RIGHT_VIEW_WORKING_CONDITION = 3127;
        int CAMERA_TAB_PRESENCE_CAMERA_WORKING_CONDITION_CHANGE = 3128;
        int NOTIFY_IGN_ALL_CAMERA = 3129;
        int IGN_UPDATE = 3130;

        int VEHICLE_TOP_PLUS_FRONT_CAMERA = 3135;
        int VEHICLE_TOP_PLUS_REAR_CAMERA = 3136;
        int VEHICLE_FRONT_CROSS_PATH_CAMERA = 3137;
        int VEHICLE_REAR_CROSS_PATH_CAMERA = 3138;

        int VEHICLE_TOP_PLUS_FRONT_CAMERA_WORKING_CONDITION = 3139;
        int VEHICLE_TOP_PLUS_REAR_CAMERA_WORKING_CONDITION = 3140;
        int VEHICLE_REAR_CROSS_PATH_CAMERA_WORKING_CONDITION = 3141;
        int VEHICLE_FRONT_CROSS_PATH_CAMERA_WORKING_CONDITION = 3142;

        int REAR_SEAT_ALERT = 3145;

        int LIGHT_SIGNATURE_LIGHTING = 3146;

        int WELCOME_ONBOARD_SOUND = 1449;
        int WELCOME_ONBOARD_SOUND_ACK = 1450;
        int WELCOME_ONBOARD_SOUND_ERR = 1451;
        int COUNTRY_CODE_PNET_VEHICLE = 3143;

        int TIME_AND_DATE_DT25 = 2604;

        int RESET_SHORTCUTS_CLEAR_PERSONAL_DATA = 3144;
        int REAR_SEAT_ALERT_WL23 = 1463;
        int TRAFFIC_SIGN_ASSIST_OFFSET_KPH_WL23 = 1462;
        int TRAFFIC_SIGN_ASSIST_OFFSET_MPH_WL23 = 1461;
        int TRAFFIC_SIGN_ASSIST_OFFSET_WL23 = 1460;
        int BLIND_SPOT_ALERT_WARNING_POPUP = 1453;

        int SUSPENSION_DEFAULT_RIDE_HEIGHT = 1489;

        int AUTO_TRAILER_LIGHT_CHECK = 1490;

        int AUX_SWITCHES = 1491;
        int AUX_ONE = 1492;
        int AUX_ONE_TYPE = 1493;
        int AUX_ONE_POWER_SOURCE = 1494;
        int AUX_ONE_RECALL_LAST_STATE = 1495;
        int AUX_TWO = 1496;
        int AUX_TWO_TYPE = 1497;
        int AUX_TWO_POWER_SOURCE = 1498;
        int AUX_TWO_RECALL_LAST_STATE = 1499;
        int AUX_THREE = 1530;
        int AUX_THREE_TYPE = 1531;
        int AUX_THREE_POWER_SOURCE = 1532;
        int AUX_THREE_RECALL_LAST_STATE = 1533;
        int AUX_FOUR = 1534;
        int AUX_FOUR_TYPE = 1535;
        int AUX_FOUR_POWER_SOURCE = 1536;
        int AUX_FOUR_RECALL_LAST_STATE = 1537;
        int AUX_FIVE = 1538;
        int AUX_FIVE_TYPE = 1539;
        int AUX_FIVE_POWER_SOURCE = 1540;
        int AUX_FIVE_RECALL_LAST_STATE = 1541;
        int AUX_SIX = 1542;
        int AUX_SIX_TYPE = 1543;
        int AUX_SIX_POWER_SOURCE = 1544;
        int AUX_SIX_RECALL_LAST_STATE = 1545;
        int SERVICE_MODE = 1546;
        int POWER_TAILGATE = 1547;
        int VEHICLE_TRAILER_TIRE_PRESSURE_WORKING_CONDITION = 1602;

        int TIRE_PRESSURE_ALERT_PRESS_WL23 = 1464;
        int SAVED_TIRE_PRESSURE_FRONT_AXLE = 1466;
        int SAVED_TIRE_PRESSURE_REAR_AXLE = 1467;
    }


    /**
     * Constant for Tire Pressure Preset index
     */
    public @interface PresetIndex {
        int INVALID_INDEX = -1;
        int PRESET_1 = 0;
        int PRESET_2 = 1;
    }

    /**
     * All Common Unit type constants will be added here.
     */
    @IntDef({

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
            Units.FUEL_MPGE,
            Units.KPH,
            Units.MPH,
            Units.LB_FT,
            Units.NM,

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
        int FUEL_MPGE = 1432;
        int KPH = 145;
        int MPH = 146;
        int LB_FT = 151;
        int NM = 152;
    }

    /**
     * Id for Ev Consumption Units.
     */
    @IntDef({
            UnitsEvConsumption.FUEL_KM_PER_KWH,
            UnitsEvConsumption.FUEL_KWH_PER_HUNDRED_KM,
            UnitsEvConsumption.FUEL_MILES_PER_KWH,
            UnitsEvConsumption.FUEL_KWH_PER_MILES,
            UnitsEvConsumption.FUEL_MPGE
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface UnitsEvConsumption {
        int FUEL_KM_PER_KWH = 158;
        int FUEL_KWH_PER_HUNDRED_KM = 159;
        int FUEL_MILES_PER_KWH = 160;
        int FUEL_KWH_PER_MILES = 161;
        int FUEL_MPGE = 162;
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
        int LIGHT = 2;
        int DARK = 1;
    }

    /**
     * All Aux switch Type constants will be added here.
     */
    @IntDef({
            AuxSwitchType.LATCHING,
            AuxSwitchType.MOMENTARY
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface AuxSwitchType {
        int LATCHING = 180;
        int MOMENTARY = 181;
    }

    /**
     * All Aux switch power source constants will be added here.
     */
    @IntDef({
            AuxSwitchPowerSource.BATTERY,
            AuxSwitchPowerSource.IGNITION
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface AuxSwitchPowerSource {
        int BATTERY = 178;
        int IGNITION = 179;
    }

    /**
     * All  Display constants will be added here.
     */

    @IntDef({

            TirePressureUnit.UNIT_KPA,
            TirePressureUnit.UNIT_PSI,
            TirePressureUnit.UNIT_BAR,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface TirePressureUnit {

        int UNIT_KPA = 0;
        int UNIT_PSI = 1;
        int UNIT_BAR = 2;

    }

    /**
     * Tire Pressure Units constants for PNet will be added here.
     */
    @IntDef({

            TirePressureUnitPnet.UNIT_KPA,
            TirePressureUnitPnet.UNIT_BAR,
            TirePressureUnitPnet.UNIT_PSI,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface TirePressureUnitPnet {

        int UNIT_KPA = 0;
        int UNIT_BAR = 1;
        int UNIT_PSI = 2;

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
            Suspension.RIDE_HEIGHT_NORMAL,
            Suspension.RIDE_HEIGHT_AERO,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface Suspension {

        int DISPLAY_SUSPENSION_MESSAGES_ALL = 36;
        int DISPLAY_SUSPENSION_MESSAGES_WARNING = 37;
        int AUXILIARY_MODE_OFF = 38;
        int AUXILIARY_MODE_TRANSPORT_MODE = 39;
        int AUXILIARY_MODE_WHEEL_ALIGNMENT = 40;
        int RIDE_HEIGHT_NORMAL = 1345;
        int RIDE_HEIGHT_AERO = 1346;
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
            DoorsAndLocks.PASSIVE_ENTRY_SELECTION_OFF,
            DoorsAndLocks.PASSIVE_ENTRY_SELECTION_APPROACH_DOOR,
            DoorsAndLocks.PASSIVE_ENTRY_SELECTION_ALL_DOORS,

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
        int PASSIVE_ENTRY_SELECTION_OFF = 3903;
        int PASSIVE_ENTRY_SELECTION_APPROACH_DOOR = 3904;
        int PASSIVE_ENTRY_SELECTION_ALL_DOORS = 3905;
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
        int KEYSENSE_NEAR = 3900;
        int KEYSENSE_MED = 3901;
        int KEYSENSE_FAR = 3902;
        int KEYSENSE_HIGH = 59;
        int KEYSENSE_LOW = 60;
        int KEYSENSE_MPH = 61;
        int KEYSENSE_SOUND = 62;
        int KEYSENSE_SOUND_AND_DISPLAY = 63;
        int KEYSENSE_LIGHTS = 64;
        int KEYSENSE_LIGHTS_AND_CHIME = 65;
        int KEYSENSE_OFF = 66;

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
        int OPTION_TEXT = 8;
        int MULTITEXTTOGGLE = 9;
        int SELECT_RADIO = 10;
        int BUTTONS = 11;
        int ARROW_WITH_ICONS = 12;
        int TOGGLE_TEXT = 13;
        int TOGGLE_WITH_SPACE = 14;
        int ARROW_WITH_SPACE = 15;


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
     * All Lane Management for Lane management constants will be added here.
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
        int OFF = 78;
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
        int NEAR = 84;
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
        int OFF = 87;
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
     * Shortcut update actions defined for receiver registered in Service.
     */

    @IntDef({
            ShortcutAction.DELETE,
            ShortcutAction.UPDATE,
            ShortcutAction.CLICK_ON_UPDATE,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface ShortcutAction {
        int DELETE = 0;
        int UPDATE = 1;
        int CLICK_ON_UPDATE = 2;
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
     * All Intelligent Speed Limiter constants will be added here.
     */
    @IntDef({

            SignCaptureMode.CONFIRMATION,
            SignCaptureMode.AUTOMATIC,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SignCaptureMode {

        int CONFIRMATION = 127;
        int AUTOMATIC = 128;
    }

    /**
     * All Seat Belt Pull constants will be added here.
     */
    @IntDef({

            SeatBeltPull.OFF,
            SeatBeltPull.LESS_FIRM,
            SeatBeltPull.FIRM,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SeatBeltPull {

        int OFF = 163;
        int LESS_FIRM = 164;
        int FIRM = 165;
    }

    /**
     * All Highway Assist constants will be added here.
     */
    @IntDef({

            HighwayAssist.OFF,
            HighwayAssist.ON,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface HighwayAssist {

        int OFF = 0;
        int ON = 1;
    }

    /*
     * All ParkSense Strength constants will be added here.
     */
    @IntDef({

            ParkSenseStrength.PARK_SENSE_STRENGTH_LOW,
            ParkSenseStrength.PARK_SENSE_STRENGTH_MED,
            ParkSenseStrength.PARK_SENSE_STRENGTH_HIGH,

    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface ParkSenseStrength {

        int PARK_SENSE_STRENGTH_LOW = 130;
        int PARK_SENSE_STRENGTH_MED = 131;
        int PARK_SENSE_STRENGTH_HIGH = 132;
    }

    /**
     * All Safety Paddle Shifter constants will be added here.
     */
    @IntDef({
            SafetyPaddleShifters.DISABLE,
            SafetyPaddleShifters.ENABLE,

    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SafetyPaddleShifters {
        int DISABLE = 133;
        int ENABLE = 134;

    }

    /**
     * All Trailer Reverse Guidance constants will be added here.
     */
    @IntDef({
            TrailerReverseGuidance.OFF,
            TrailerReverseGuidance.DISPLAY_ONLY,
            TrailerReverseGuidance.DISPLAY_PLUS_SOUND,

    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface TrailerReverseGuidance {
        int OFF = 3050;
        int DISPLAY_ONLY = 3051;
        int DISPLAY_PLUS_SOUND = 3052;

    }

    /**
     * All Auto on comfort constants will be added here.
     */
    @IntDef({
            AutoOnComfort.OFF,
            AutoOnComfort.REMOTE_START,
            AutoOnComfort.ALL_STARTS,
            AutoOnComfort.ON,

    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface AutoOnComfort {
        int OFF = 135;
        int REMOTE_START = 136;
        int ALL_STARTS = 137;
        int ON = 138;

    }

    /**
     * Third power lockout constants will be added here.
     */
    @IntDef({
            ThirdRowPowerLockout.OFF,
            ThirdRowPowerLockout.LOCK_ON_IGN,
            ThirdRowPowerLockout.ALWAYS_LOCKED,

    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface ThirdRowPowerLockout {
        int OFF = 0;
        int LOCK_ON_IGN = 1;
        int ALWAYS_LOCKED = 2;

    }

    /**
     * All forward collision warning constants will be added here.
     */
    @IntDef({
            ForwardCollisionWarning.OFF,
            ForwardCollisionWarning.ONLY_WARNING,
            ForwardCollisionWarning.ONLY_BRAKE,
            ForwardCollisionWarning.WARNING_AND_BRAKE,

    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface ForwardCollisionWarning {
        int OFF = 139;
        int ONLY_WARNING = 140;
        int ONLY_BRAKE = 141;
        int WARNING_AND_BRAKE = 142;

    }

    /**
     * All Safety Paddle Shifter constants will be added here.
     */
    @IntDef({
            IntelligentSpeedLimiter.ON,
            IntelligentSpeedLimiter.OFF,

    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface IntelligentSpeedLimiter {
        int ON = 143;
        int OFF = 144;

    }

    /**
     * All Night Vision constants will be added here.
     */
    @IntDef({

            NightVision.OFF,
            NightVision.ON,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface NightVision {

        int OFF = 145;
        int ON = 146;
    }

    /**
     * All Pedestrian Emergency Braking constants will be added here.
     */
    @IntDef({
            PedestrianEmgBreaking.OFF,
            PedestrianEmgBreaking.WARNING_AND_BRAKE,

    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface PedestrianEmgBreaking {
        int OFF = 147;
        int WARNING_AND_BRAKE = 148;
    }


    /**
     * All RKE Linked Memory constants will be added here.
     */
    @IntDef({
            RkeLinkedMemory.OFF,
            RkeLinkedMemory.ON,

    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface RkeLinkedMemory {
        int OFF = 149;
        int ON = 150;

    }

    /**
     * All SteerFeel constants will be added here.
     */
    @IntDef({
            SteerFeel.NORMAL,
            SteerFeel.SPORT,
            SteerFeel.COMFORT,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface SteerFeel {
        int NORMAL = 169;
        int SPORT = 170;
        int COMFORT = 171;
    }

    /**
     * All Lane Management for Lane management constants will be added here.
     */

    @IntDef({
            LaneManagementStrength.LOW,
            LaneManagementStrength.MED,
            LaneManagementStrength.HIGH,


    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface LaneManagementStrength {
        int LOW = 154;
        int MED = 155;
        int HIGH = 156;

    }

    /**
     * Autoshow off feature constants will be added here.
     */
    @IntDef({

            DispalyAutoShowOff.OFF,
            DispalyAutoShowOff.FORWARD_FACING_CAMERA,
            DispalyAutoShowOff.OFF_ROAD_PAGES,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface DispalyAutoShowOff {

        int OFF = 166;
        int FORWARD_FACING_CAMERA = 167;
        int OFF_ROAD_PAGES = 168;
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
     * All Auto on comfort constants for Jeep compass will be added here .
     */
    @IntDef({
            AutoOnDriverComfortCompass.OFF,
            AutoOnDriverComfortCompass.REMOTE_START_ONLY,
            AutoOnDriverComfortCompass.REMOTE_AND_NORMAL_START,
            AutoOnDriverComfortCompass.NORMAL_START_ONLY,

    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface AutoOnDriverComfortCompass {
        int OFF = 172;
        int REMOTE_START_ONLY = 173;
        int REMOTE_AND_NORMAL_START = 174;
        int NORMAL_START_ONLY = 175;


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
     * All Radio Off delay Options constants will be added here.
     */

    @IntDef({

            RadioOffDelayOptions.RADIO_OFF_DELAY_ZERO_MIN,
            RadioOffDelayOptions.RADIO_OFF_DELAY_FOURTY_FIVE_SEC,
            RadioOffDelayOptions.RADIO_OFF_DELAY_FIVE_MIN,
            RadioOffDelayOptions.RADIO_OFF_DELAY_TEN_MIN,

    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface RadioOffDelayOptions {

        int RADIO_OFF_DELAY_ZERO_MIN = 0;
        int RADIO_OFF_DELAY_FOURTY_FIVE_SEC = 45;
        int RADIO_OFF_DELAY_FIVE_MIN = 5;
        int RADIO_OFF_DELAY_TEN_MIN = 10;
    }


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
            TabId.CAMERA_TAB_ID,
            TabId.CONTROLS_TAB_ID,
            TabId.SETTINGS_TAB_ID})
    @Retention(RetentionPolicy.SOURCE)
    public @interface TabId {
        int INVALID_TAB_ID = -1;
        int TRIP_TAB_ID = 0;
        int CAMERA_TAB_ID = 1;
        int CONTROLS_TAB_ID = 2;
        int SETTINGS_TAB_ID = 3;
    }

    /**
     * Id for Trip Item.
     */
    @IntDef({TripId.CURRENT_TRIP_ID,
            TripId.TRIP_A_ID,
            TripId.TRIP_B_ID,
            TripId.FUEL_ID})
    @Retention(RetentionPolicy.SOURCE)
    public @interface TripId {
        int INVALID = -1;
        int CURRENT_TRIP_ID = 0;
        int TRIP_A_ID = 1;
        int TRIP_B_ID = 2;
        int FUEL_ID = 3;
    }

    /**
     * Id for Language Set.
     */
    @IntDef({LanguageSet.LANGUGAE_SET_ONE,
            LanguageSet.LANGUGAE_SET_TWO,
            LanguageSet.LANGUGAE_SET_THREE,
            LanguageSet.LANGUGAE_SET_FOUR,
            LanguageSet.LANGUGAE_SET_FIVE})
    @Retention(RetentionPolicy.SOURCE)
    public @interface LanguageSet {
        int LANGUGAE_SET_ONE = 1;
        int LANGUGAE_SET_TWO = 2;
        int LANGUGAE_SET_THREE = 3;
        int LANGUGAE_SET_FOUR = 4;
        int LANGUGAE_SET_FIVE = 5;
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
     * Id for SettingDetail Option
     */
    @IntDef({SettingDetailOption.SOUND_HORN_WITH_LOCK_OFF,
            SettingDetailOption.SOUND_HORN_WITH_LOCK_FIRST_PRESS,
            SettingDetailOption.SOUND_HORN_WITH_LOCK_SECOND_PRESS,
            SettingDetailOption.NEW_SPEED_ZONE_INDICATION_OFF,
            SettingDetailOption.NEW_SPEED_ZONE_INDICATION_VISUAL,
            SettingDetailOption.NEW_SPEED_ZONE_INDICATION_VISUAL_CHIME,
            SettingDetailOption.AUTO_SHOW_OFF,
            SettingDetailOption.AUTO_SHOW_FORWARD_FACING_CAMERA,
            SettingDetailOption.AUTO_SHOW_OFF_ROAD_PAGES,
            SettingDetailOption.TRAFFIC_SIGN_ASSIST_WARNING_VISUAL,
            SettingDetailOption.TRAFFIC_SIGN_ASSIST_WARNING_OFF,
            SettingDetailOption.TRAFFIC_SIGN_ASSIST_WARNING_VISUAL_PLUS_CHIME,
            SettingDetailOption.SUSPENSION_AUXILIARY_MODE_OFF,
            SettingDetailOption.SUSPENSION_AUXILIARY_MODE_WHEEL_ALIGNMENT,
            SettingDetailOption.LMS_LOW,
            SettingDetailOption.LMS_MED,
            SettingDetailOption.LMS_HIGH,
            SettingDetailOption.LSW_EARLY,
            SettingDetailOption.LSW_MED,
            SettingDetailOption.LSW_LATE,
            SettingDetailOption.LM_VIBRATION,
            SettingDetailOption.LM_VIBRATION_STEERING_ASSIST,
            SettingDetailOption.SUSPENSION_AUXILIARY_MODE_TRANSPORT_MODE,
            SettingDetailOption.LM_STEERING_ASSIST,
            SettingDetailOption.BSA_OFF,
            SettingDetailOption.BSA_LIGHTS,
            SettingDetailOption.BSA_LIGHTS_AND_CHIME,
            SettingDetailOption.LANE_SENSE_WARNING_EARLY,
            SettingDetailOption.LANE_SENSE_WARNING_LATE,
            SettingDetailOption.LANE_SENSE_WARNING_MED,
            SettingDetailOption.LANE_SENSE_STRENGTH_LOW,
            SettingDetailOption.LANE_SENSE_STRENGTH_MED,
            SettingDetailOption.LANE_SENSE_STRENGTH_HIGH,
            SettingDetailOption.AUTO_ON_COMFORT_COMPASS_OFF,
            SettingDetailOption.AUTO_ON_COMFORT_REMOTE_START_ONLY,
            SettingDetailOption.AUTO_ON_COMFORT_REMOTE_NORMAL_START,
            SettingDetailOption.AUTO_ON_COMFORT_WL_OFF,
            SettingDetailOption.AUTO_ON_COMFORT_REMOTE_START,
            SettingDetailOption.AUTO_ON_COMFORT_ALL_START,
            SettingDetailOption.PRESSURE_BAR,
            SettingDetailOption.PRESSURE_KPA,
            SettingDetailOption.PRESSURE_PSI,
            SettingDetailOption.FUEL_KM_PER_LITRE,
            SettingDetailOption.FUEL_LITRE_PER_HUNDRED_KM,
            SettingDetailOption.FUEL_MPG_US,
            SettingDetailOption.PARK_SENSE_STRENGTH_LOW,
            SettingDetailOption.PARK_SENSE_STRENGTH_MED,
            SettingDetailOption.PARK_SENSE_STRENGTH_HIGH,
            SettingDetailOption.FCW_OFF,
            SettingDetailOption.FCS_FAR,
            SettingDetailOption.FCS_NEAR,
            SettingDetailOption.FCS_MED,
            SettingDetailOption.FCW_ONLY_BRAKE,
            SettingDetailOption.FCW_ONLY_WARNING,
            SettingDetailOption.FCW_WARNING_AND_BRAKE,
            SettingDetailOption.POWER_HP,
            SettingDetailOption.POWER_PS,
            SettingDetailOption.POWER_KW,
            SettingDetailOption.FUEL_MPG_UK,
            SettingDetailOption.PED_WARNING_AND_BRAKE,
            SettingDetailOption.PED_EM_OFF,
            SettingDetailOption.POWER_HP_US,
            SettingDetailOption.POWER_HP_UK,
            SettingDetailOption.PASSIVE_ENTRY_SELECTION_OFF,
            SettingDetailOption.PASSIVE_ENTRY_SELECTION_APPROACH_DOOR,
            SettingDetailOption.PASSIVE_ENTRY_SELECTION_ALL_DOORS,
            SettingDetailOption.THIRD_ROW_POWER_OFF,
            SettingDetailOption.THIRD_ROW_POWER_LCK_ON_IGN,
            SettingDetailOption.THIRD_ROW_POWER_ALW_LKD,
            SettingDetailOption.WELCOME_ONBOARD_SOUND_ALWAYS,
            SettingDetailOption.WELCOME_ONBOARD_SOUND_ONCE_A_DAY,
            SettingDetailOption.WELCOME_ONBOARD_SOUND_NEVER
            })
    @Retention(RetentionPolicy.SOURCE)
    public @interface SettingDetailOption {
        //Id value is set with a margin from below Language Id
        int SOUND_HORN_WITH_LOCK_OFF = 1630;
        int SOUND_HORN_WITH_LOCK_FIRST_PRESS = 1631;
        int SOUND_HORN_WITH_LOCK_SECOND_PRESS = 1632;
        int NEW_SPEED_ZONE_INDICATION_OFF = 1633;
        int NEW_SPEED_ZONE_INDICATION_VISUAL = 1634;
        int NEW_SPEED_ZONE_INDICATION_VISUAL_CHIME = 1635;
        int AUTO_SHOW_OFF = 1636;
        int AUTO_SHOW_FORWARD_FACING_CAMERA = 1637;
        int AUTO_SHOW_OFF_ROAD_PAGES = 1638;
        int TRAFFIC_SIGN_ASSIST_WARNING_OFF = 1639;
        int TRAFFIC_SIGN_ASSIST_WARNING_VISUAL = 1640;
        int TRAFFIC_SIGN_ASSIST_WARNING_VISUAL_PLUS_CHIME = 1641;
        int SUSPENSION_AUXILIARY_MODE_OFF = 1642;
        int SUSPENSION_AUXILIARY_MODE_TRANSPORT_MODE = 1643;
        int SUSPENSION_AUXILIARY_MODE_WHEEL_ALIGNMENT = 1644;
        int LMS_LOW = 1645;
        int LMS_MED = 1646;
        int LMS_HIGH = 1647;
        int LSW_EARLY = 1548;
        int LSW_MED = 1549;
        int LSW_LATE = 1550;
        int LM_VIBRATION = 1551;
        int LM_STEERING_ASSIST = 1552;
        int LM_VIBRATION_STEERING_ASSIST = 1553;
        int BSA_OFF = 1554;
        int BSA_LIGHTS = 1555;
        int BSA_LIGHTS_AND_CHIME = 1556;
        int LANE_SENSE_WARNING_EARLY = 1557;
        int LANE_SENSE_WARNING_MED = 1558;
        int LANE_SENSE_WARNING_LATE = 1559;
        int LANE_SENSE_STRENGTH_LOW = 1560;
        int LANE_SENSE_STRENGTH_MED = 1561;
        int LANE_SENSE_STRENGTH_HIGH = 1562;
        int AUTO_ON_COMFORT_COMPASS_OFF = 1563;
        int AUTO_ON_COMFORT_REMOTE_START_ONLY = 1564;
        int AUTO_ON_COMFORT_REMOTE_NORMAL_START = 1565;
        int AUTO_ON_COMFORT_WL_OFF = 1566;
        int AUTO_ON_COMFORT_REMOTE_START = 1567;
        int AUTO_ON_COMFORT_ALL_START = 1568;
        int PRESSURE_KPA = 1569;
        int PRESSURE_PSI = 1570;
        int PRESSURE_BAR = 1571;
        int FUEL_KM_PER_LITRE = 1572;
        int FUEL_LITRE_PER_HUNDRED_KM = 1573;
        int FUEL_MPG_US = 1574;
        int PARK_SENSE_STRENGTH_LOW = 1575;
        int PARK_SENSE_STRENGTH_MED = 1576;
        int PARK_SENSE_STRENGTH_HIGH = 1577;
        int FCW_OFF = 1578;
        int FCW_ONLY_WARNING = 1579;
        int FCW_ONLY_BRAKE = 1580;
        int FCW_WARNING_AND_BRAKE = 1581;
        int FCS_NEAR = 1582;
        int FCS_MED = 1583;
        int FCS_FAR = 1584;
        int POWER_HP = 1585;
        int POWER_PS = 1586;
        int POWER_KW = 1587;
        int FUEL_MPG_UK = 1588;
        int PED_WARNING_AND_BRAKE = 1589;
        int PED_EM_OFF = 1590;
        int POWER_HP_US = 1591;
        int POWER_HP_UK = 1592;
        int PASSIVE_ENTRY_SELECTION_OFF = 1593;
        int PASSIVE_ENTRY_SELECTION_APPROACH_DOOR = 1594;
        int PASSIVE_ENTRY_SELECTION_ALL_DOORS = 1595;
        int THIRD_ROW_POWER_OFF = 1596;
        int THIRD_ROW_POWER_LCK_ON_IGN = 1597;
        int THIRD_ROW_POWER_ALW_LKD = 1598;
        int WELCOME_ONBOARD_SOUND_ALWAYS = 1599;
        int WELCOME_ONBOARD_SOUND_ONCE_A_DAY = 1600;
        int WELCOME_ONBOARD_SOUND_NEVER = 1601;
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
            LanguageId.ARABIC,
            LanguageId.CZECH,
            LanguageId.SLOVAK,
            LanguageId.HUNGARIAN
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
            LocaleId.HUNGARIAN,
            LocaleId.FRENCH,
            LocaleId.SPANISH
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface LocaleId {
        String ITALIAN = "it_IT";
        String DEUTSCH = "de_DE";
        String ENGLISH = "en_GB";
        String ESPANOL = "es_ES";
        String FRANCAIS = "fr_FR";
        String PORTUGUES = "pt_PT";
        String POLISH = "pl_PL";
        String DUTCH = "nl_NL";
        String BRAZILIAN = "pt_BR";
        String TURKISH = "tr_TR";
        String MEXICAN = "es_MX";
        String ENGLISH_US = "en_US";
        String CANADIAN = "en_CA";
        String RUSSIAN = "ru_RU";
        String CHINESE = "zh_CN";
        String JAPANESE = "ja_JP";
        String KOREAN = "ko_KR";
        String ARABIC = "ar_SA";
        String CZECH = "cs_CZ";
        String SLOVAK = "sk_SK";
        String HUNGARIAN = "hu_HU";
        String FRENCH = "fr_CA";
        String SPANISH = "es_MX";
    }

    /**
     * Id for Additional language Language.
     */
    @IntDef({
            AdditionalLanguage.DEFAULT,
            AdditionalLanguage.AD_RUSSIAN,
            AdditionalLanguage.AD_BRAZILIAN,
            AdditionalLanguage.AD_BOTH_RUSSIAN_BRAZILIAN,
            AdditionalLanguage.AD_ARABIC,
            AdditionalLanguage.AD_CZECH,
            AdditionalLanguage.AD_SLOVAK,
            AdditionalLanguage.AD_HUNGARIAN

    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface AdditionalLanguage {
        int DEFAULT = 0;
        int AD_RUSSIAN = 1;
        int AD_BRAZILIAN = 2;
        int AD_BOTH_RUSSIAN_BRAZILIAN = 3;
        int AD_ARABIC = 4;
        int AD_CZECH = 5;
        int AD_SLOVAK = 6;
        int AD_HUNGARIAN = 7;
    }

    /**
     * Id for country code.
     */
    @IntDef({
            CountryCode.JAPAN,
            CountryCode.CHINA,
            CountryCode.ALGERIA,
            CountryCode.SOUTH_KOREA,
            CountryCode.WORLD,
            CountryCode.UNITED_STATES_OF_AMERICA,
            CountryCode.CANADA,
            CountryCode.UNITED_KINGDOM,
            CountryCode.MEXICO,
            CountryCode.BRAZIL,
            CountryCode.BELGIUM,
            CountryCode.CHILE,
            CountryCode.NETHERLANDS,
            CountryCode.ARGENTINA,
            CountryCode.PARAGUAY,
            CountryCode.URUGUAY,
            CountryCode.FAEROE_ISLANDS,
            CountryCode.PUERTO_RICO,
            CountryCode.BOLIVIA,
            CountryCode.COLOMBIA,
            CountryCode.COSTA_RICA,
            CountryCode.CUBA,
            CountryCode.CEUTA,
            CountryCode.DOMINICAN_REPUBLIC,
            CountryCode.ECUADOR,
            CountryCode.EL_SALVADOR,
            CountryCode.GUATEMALA,
            CountryCode.HAITI,
            CountryCode.HONDURAS,
            CountryCode.NICARAGUA,
            CountryCode.PANAMA,
            CountryCode.PERU,
            CountryCode.VENEZUELA,
            CountryCode.AMERICAN_SAMOA,
            CountryCode.ANGUILLA,
            CountryCode.ANTARCTICA,
            CountryCode.ANTIGUA,
            CountryCode.ARUBA,
            CountryCode.AUSTRALIA,
            CountryCode.BAHAMAS,
            CountryCode.BARBADOS_ISLANDS,
            CountryCode.BELIZE,
            CountryCode.BERMUDA,
            CountryCode.BRITISH_INDIA_OCEAN,
            CountryCode.BRITISH_VIRGIN_ISLANDS,
            CountryCode.BRUNEI,
            CountryCode.BURMA,
            CountryCode.BHUTAN,
            CountryCode.CAMBODIA_KAMPUCHEA,
            CountryCode.CAYMAN_ISLANDS,
            CountryCode.DOMINICA,
            CountryCode.FALKLAND_ISLANDS,
            CountryCode.FIJI,
            CountryCode.FRENCH_GUIANA,
            CountryCode.FRENCH_POLYNESIA_TAHITI,
            CountryCode.GRENADA,
            CountryCode.GUADELOUPE,
            CountryCode.GUAM,
            CountryCode.GUYANA,
            CountryCode.HONG_KONG,
            CountryCode.INDIA,
            CountryCode.INDONESIA,
            CountryCode.JAMACIA,
            CountryCode.KIRIBATI_GILBERT,
            CountryCode.LAOS,
            CountryCode.MACAO,
            CountryCode.MALAYSIA,
            CountryCode.MALDIVES,
            CountryCode.MARSHALL_ISLANDS,
            CountryCode.MARTINIQUE,
            CountryCode.MICRONESIA,
            CountryCode.MONGOLIA,
            CountryCode.NAURU,
            CountryCode.NEPAL,
            CountryCode.NETHERLANDS_ANTILLES_CURACOA,
            CountryCode.NEW_CALEDONIA,
            CountryCode.NEW_ZEALAND,
            CountryCode.NORTH_KOREA,
            CountryCode.PAPUA_NEW_GUINEA,
            CountryCode.PHILIPPINES,
            CountryCode.PITCAIRN_ISLANDS,
            CountryCode.SINGAPORE,
            CountryCode.SOLOMAN_ISLANDS,
            CountryCode.SRI_LANKA,
            CountryCode.ST_KITTS_AND_NEVIS,
            CountryCode.ST_LUCIA,
            CountryCode.ST_PIERRE_MIQUELON,
            CountryCode.ST_THOMAS_US_VIRGIN_ISLANDS,
            CountryCode.ST_VINCENT,
            CountryCode.SURINAME,
            CountryCode.TAIWAN,
            CountryCode.THAILAND,
            CountryCode.TONGA,
            CountryCode.TRINIDAD_TOBAGO,
            CountryCode.TURKS_CAICAO_ISLAND,
            CountryCode.TUVALU,
            CountryCode.VANUATU,
            CountryCode.VIETNAM,
            CountryCode.WALLIS_FUTUNA,
            CountryCode.WESTERN_SAMOA,
            CountryCode.LIBERIA,
            CountryCode.AFGAHANISTAN,
            CountryCode.GERMANY,
            CountryCode.SWITZERLAND,
            CountryCode.EGYPT,
            CountryCode.BAHRAIN,
            CountryCode.BELARUS,
            CountryCode.BENIN,
            CountryCode.BOSNIA_HERZEGOVINA,
            CountryCode.BOTSWANA,
            CountryCode.AZERBAIJAN,
            CountryCode.BULGARIA,
            CountryCode.BURKINA_FASO,
            CountryCode.BURUNDI,
            CountryCode.CAMEROON,
            CountryCode.CANARY_ISLANDS,
            CountryCode.CAPE_VERDE,
            CountryCode.CENTRAL_AFRICAN_REPUBLIC,
            CountryCode.CHAD,
            CountryCode.AZORES,
            CountryCode.COMOROS,
            CountryCode.CONGO,
            CountryCode.CROATIA,
            CountryCode.CYPRUS,
            CountryCode.CZECH_REPUBLIC,
            CountryCode.DENMARK,
            CountryCode.EQUATORIAL_GUINEA,
            CountryCode.ERITREA,
            CountryCode.ESTONIA,
            CountryCode.ETHOPIA,
            CountryCode.FINLAND,
            CountryCode.FRANCE,
            CountryCode.GABON,
            CountryCode.GAMBIA,
            CountryCode.GEORGIA,
            CountryCode.GHANA,
            CountryCode.GIBRALTAR,
            CountryCode.GREECE,
            CountryCode.GREENLAND,
            CountryCode.GUINEA,
            CountryCode.GUINEA_BISSAU,
            CountryCode.HUNGARY,
            CountryCode.ICELAND,
            CountryCode.ARMENIA,
            CountryCode.IRAN,
            CountryCode.IRAQ,
            CountryCode.IRELAND,
            CountryCode.ISRAEL,
            CountryCode.ITALY,
            CountryCode.IVORY_COAST,
            CountryCode.ANGOLA,
            CountryCode.JORDAN,
            CountryCode.KAZAKSTAN,
            CountryCode.KENYA,
            CountryCode.KUWAIT,
            CountryCode.KYRGHYSTAN,
            CountryCode.LATVIA,
            CountryCode.LEBANON,
            CountryCode.LESOTHO,
            CountryCode.LIBYA,
            CountryCode.LITHUANIA,
            CountryCode.MALAGASY_MADASGAR,
            CountryCode.MALAWI,
            CountryCode.MALI,
            CountryCode.MALTA_GOZO,
            CountryCode.MAURITANIA,
            CountryCode.MAURITIUS,
            CountryCode.MAYOTTE,
            CountryCode.AUSTRIA,
            CountryCode.MOLDOVA,
            CountryCode.MONACO,
            CountryCode.MOROCCO,
            CountryCode.MOZAMBIQUE,
            CountryCode.NAMBIA,
            CountryCode.NIGER,
            CountryCode.NIGERIA,
            CountryCode.NORWAY,
            CountryCode.OMAN,
            CountryCode.PAKISTAN,
            CountryCode.POLAND,
            CountryCode.PORTUGAL,
            CountryCode.QATAR,
            CountryCode.ROMANIA,
            CountryCode.RUSSIA,
            CountryCode.RWANDA,
            CountryCode.SAO_TOME,
            CountryCode.SAUDI_ARABIA,
            CountryCode.SENEGAL,
            CountryCode.SERBIA,
            CountryCode.SEYCHELLES,
            CountryCode.SIERRA_LEONE,
            CountryCode.SLOVAKIA,
            CountryCode.SLOVENIA,
            CountryCode.SOMALIA,
            CountryCode.SOUTH_AFRICA,
            CountryCode.SPAIN,
            CountryCode.SUDAN,
            CountryCode.SWAZILAND,
            CountryCode.SWEDEN,
            CountryCode.SYRIA,
            CountryCode.TAJIKISTAN,
            CountryCode.TANZANIA,
            CountryCode.TOGO,
            CountryCode.TUNISIA,
            CountryCode.TURKEY,
            CountryCode.TURKMENISTAN,
            CountryCode.UGANDA,
            CountryCode.UKRAINE,
            CountryCode.UNITED_ARAB_EMIRATES,
            CountryCode.ANDORRA,
            CountryCode.ALBANIA,
            CountryCode.UZBEKISTAN,
            CountryCode.VATICAN_CITY,
            CountryCode.YEMEN,
            CountryCode.ZAIRE,
            CountryCode.ZAMBIA,
            CountryCode.ZIMBABWE,
            CountryCode.LUXEMBOURG,
            CountryCode.REUNION,
            CountryCode.LIECHTENSTEIN,
            CountryCode.MACEDONIA,
            CountryCode.MONTENEGRO,
    })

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
        int CEUTA = 53;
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
        int FALKLAND_ISLANDS = 68;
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
     *  Sting Constants for Vehicle MOdel.
     */
    @StringDef({

            VehicleModelString.BEV,
            VehicleModelString.G_CHEROKEE,
            VehicleModelString.TORO,
            VehicleModelString.STRADA,
            VehicleModelString.TORO_MCA,
            VehicleModelString.COMPASS,
            VehicleModelString.RENEGADE,
            VehicleModelString.DUCATO,
            VehicleModelString.TIPO,
            VehicleModelString.B_UV,
            VehicleModelString.FASTBACK,
            VehicleModelString.D_UV,
            VehicleModelString.DT,
            VehicleModelString.HDCC,
            VehicleModelString.DS,
            VehicleModelString.RU,
            VehicleModelString.PROMASTER,
            VehicleModelString.UNKNOWN,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface VehicleModelString {
        String BEV = "500BEV";
        String G_CHEROKEE = "G.Cherokee";
        String TORO = "Toro";
        String STRADA = "Strada";
        String TORO_MCA = "Toro MCA";
        String COMPASS = "Compass";
        String RENEGADE = "Renegade";
        String DUCATO = "250";
        String TIPO = "Tipo";
        String B_UV = "363";
        String FASTBACK = "376";
        String D_UV = "598";
        String DT = "DT";
        String HDCC = "DJ/D2";
        String DS = "DS";
        String RU = "RU";
        String PROMASTER = "637MCA";
        String UNKNOWN = "Unknown";
    }

    /**
     * Constants for Vehicle Model.
     */
    @IntDef({
            VehicleModel.TORO,
            VehicleModel.STRADA,
            VehicleModel.BEV,
            VehicleModel.G_CHEROKEE,
            VehicleModel.COMPASS,
            VehicleModel.TORO_MCA,
            VehicleModel.RENEGADE,
            VehicleModel.DUCATO,
            VehicleModel.TIPO,
            VehicleModel.B_UV,
            VehicleModel.FASTBACK,
            VehicleModel.D_UV,
            VehicleModel.HDCC,
            VehicleModel.DT,
            VehicleModel.DS,
            VehicleModel.RU,
            VehicleModel.PROMASTER,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface VehicleModel {
        int TORO = 0;
        int STRADA = 1;
        int BEV = 2;
        int G_CHEROKEE = 3;
        int COMPASS = 4;
        int TORO_MCA = 5;
        int RENEGADE = 6;
        int DUCATO = 7;
        int TIPO = 8;
        int B_UV = 9;
        int FASTBACK = 10;
        int D_UV = 11;
        int HDCC = 12;
        int DT = 13;
        int DS = 14;
        int RU = 15;
        int PROMASTER = 16;
    }

    /**
     *  Sting Constants for Can Architecture.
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
     *  Integer Constants for Can Architecture.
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
     * Constants for Model Year.
     */
    @IntDef({
            ModelYear.NINETEEN,
            ModelYear.TWENTYONE,
            ModelYear.TWENTYTWO,
            ModelYear.TWENTYTHREE,
            ModelYear.TWENTYFOUR,
            ModelYear.TWENTYFIVE

    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface ModelYear {
        int NINETEEN = 19;
        int TWENTYONE = 21;
        int TWENTYTWO = 22;
        int TWENTYTHREE = 23;
        int TWENTYFOUR = 24;
        int TWENTYFIVE = 25;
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
     * Constants for Timeformat. Here We reverted the value.Because the conversion applied before send to VCPU.
     * Check com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.TelematicProfileData#fillData(int, int).
     */
    @IntDef({

            TimeFormat.HOUR_12,
            TimeFormat.HOUR_24,

    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface TimeFormat {

        int HOUR_12 = 0;
        int HOUR_24 = 1;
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
     * Id for GreetingLightLevel.
     */
    @IntDef({
            GreetingLightLevel.LEVEL_3,
            GreetingLightLevel.LEVEL_2,
            GreetingLightLevel.LEVEL_1,
            GreetingLightLevel.LEVEL_0
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface GreetingLightLevel {
        int LEVEL_0 = 0;
        int LEVEL_1 = 1;
        int LEVEL_2 = 2;
        int LEVEL_3 = 3;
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
     * Constant for Working condition.
     */
    @IntDef({WorkingConditionStatus.VALID,
            WorkingConditionStatus.INVALID})
    public @interface WorkingConditionStatus {
        int INVALID = 0;
        int VALID = 1;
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
     * All Auto Camera Delay Status constants
     */
    @IntDef({CameraDelayStatus.ON,
            CameraDelayStatus.OFF})
    @Retention(RetentionPolicy.SOURCE)
    public @interface CameraDelayStatus {
        int OFF = 0;
        int ON = 1;
    }

    /**
     * All Auto GuideLine Delay Status constants
     */
    @IntDef({GuidelineStatus.ON,
            GuidelineStatus.OFF})
    @Retention(RetentionPolicy.SOURCE)
    public @interface GuidelineStatus {
        int OFF = 0;
        int ON = 1;
    }

    /**
     * All Auto GuideLine Delay Status constants
     */
    @IntDef({ScreenStatus.ON,
            ScreenStatus.OFF})
    @Retention(RetentionPolicy.SOURCE)
    public @interface ScreenStatus {
        int OFF = 0;
        int ON = 1;
    }

    /**
     * All AntiTheft Status constants
     */
    @IntDef({AntiTheftStatus.OFF,
            AntiTheftStatus.ON})
    @Retention(RetentionPolicy.SOURCE)
    public @interface AntiTheftStatus {
        int OFF = 0;
        int ON = 1;
    }

    /**
     * Rear Camera Status constants
     */
    @IntDef({RearCamera.OFF,
            RearCamera.ON})
    @Retention(RetentionPolicy.SOURCE)
    public @interface RearCamera {
        int OFF = 0;
        int ON = 1;
    }

    /**
     * Id for RadioOffDelay.
     */
    @IntDef({
            SwitchOffTimeProxi.ZERO_MIN,
            SwitchOffTimeProxi.TWENTY_MIN,
            SwitchOffTimeProxi.SIXTY_MIN,
            SwitchOffTimeProxi.ONE_EIGHTY_MIN
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SwitchOffTimeProxi {
        int ZERO_MIN = 0;
        int TWENTY_MIN = 20;
        int SIXTY_MIN = 60;
        int ONE_EIGHTY_MIN = 180;
    }

    /**
     * Constants for Vehicle Line Configuration value.
     */
    @IntDef({VehicleLineConfiguration.TORO,
            VehicleLineConfiguration.STRADA,
            VehicleLineConfiguration.RENEGADE,
            VehicleLineConfiguration.WL,
            VehicleLineConfiguration.MP,
            VehicleLineConfiguration.M1,
            VehicleLineConfiguration.M4,
            VehicleLineConfiguration.MV,
            VehicleLineConfiguration.M6,
            VehicleLineConfiguration.BEV500,
            VehicleLineConfiguration.D_UV,
            VehicleLineConfiguration.B_UV,
            VehicleLineConfiguration.FASTBACK})
    @Retention(RetentionPolicy.SOURCE)
    public @interface VehicleLineConfiguration {
        int TORO = 53;
        int STRADA = 102;
        int RENEGADE = 88;
        int WL = 101;
        int MP = 93;
        int M1 = 86;
        int M4 = 98;
        int M6 = 99;
        int MV = 106;
        int BEV500 = 105;
        int D_UV = 110;
        int B_UV = 103;
        int FASTBACK = 111;
    }

    /**
     * Constants for PAM Configuration value.
     */
    @IntDef({PamConfiguration.REAR,
            PamConfiguration.FRONT_AND_REAR})
    @Retention(RetentionPolicy.SOURCE)
    public @interface PamConfiguration {
        int REAR = 0;
        int FRONT_AND_REAR = 1;
    }

    /**
     * Constants for EPB Maintenance modes
     */
    @IntDef({
            EpbMaintenanceMode.OFF,
            EpbMaintenanceMode.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface EpbMaintenanceMode {
        int OFF = 0;
        int ON = 1;
    }

    /**
     * Constants for Power Side Step Status
     */
    @IntDef({
            PowerSideStepStatus.RESERVED_ZERO,
            PowerSideStepStatus.L_SS_RETRACTING,
            PowerSideStepStatus.L_SS_DEPLOYING,
            PowerSideStepStatus.L_SS_DEPLOYED,
            PowerSideStepStatus.L_SS_IP_STATE,
            PowerSideStepStatus.L_SS_RETRACTED,
            PowerSideStepStatus.RESERVED_SIX,
            PowerSideStepStatus.SNA
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface PowerSideStepStatus {
        int RESERVED_ZERO = 0;
        int L_SS_RETRACTING = 1;
        int L_SS_DEPLOYING = 2;
        int L_SS_DEPLOYED = 3;
        int L_SS_IP_STATE = 4;
        int L_SS_RETRACTED = 5;
        int RESERVED_SIX = 6;
        int SNA = 7;
    }

    /*
     *Constants for Third Row HeadRest
     */
    @IntDef({
            ThirdRowHeadRestStatus.ZERO,
            ThirdRowHeadRestStatus.ONE,
    })


    @Retention(RetentionPolicy.SOURCE)
    public @interface ThirdRowHeadRestStatus {
        int ZERO = 0;
        int ONE = 1;
    }

    /**
     * Constants for EPB Maintenance modes
     */
    @IntDef({
            EpbMaintenanceFeedbackMode.EPB_SERVICE_MODE_ERR_VEHICLE_IN_MOTION,
            EpbMaintenanceFeedbackMode.EPB_SERVICE_MODE_ERR_VEHICLE_PARK_NEUTRAL,
            EpbMaintenanceFeedbackMode.EPB_SERVICE_MODE_ERR_RELEASE_PARK_BRAKE,
            EpbMaintenanceFeedbackMode.EPB_SERVICE_MODE_ERR_RELEASE_PARK_BRAKE_2,
            EpbMaintenanceFeedbackMode.EPB_SERVICE_MODE_ERR_VEHICLE_BRAKE_PRESSED,
            EpbMaintenanceFeedbackMode.EPB_EXIT_SERVICE_MODE_RETRACTED_ACTIVATE_PARK_BRAKE,
            EpbMaintenanceFeedbackMode.EPB_EXIT_SERVICE_MODE_ERR_VEHICLE_SPEED_NOT_ZERO,
            EpbMaintenanceFeedbackMode.EPB_EXIT_SERVICE_MODE_ERR_VEHICLE_IN_MOTION,
            EpbMaintenanceFeedbackMode.EPB_EXIT_SERVICE_MODE_COMPLETE,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface EpbMaintenanceFeedbackMode {
        int EPB_SERVICE_MODE_ERR_VEHICLE_IN_MOTION = 2;
        int EPB_SERVICE_MODE_ERR_VEHICLE_PARK_NEUTRAL = 3;
        int EPB_SERVICE_MODE_ERR_RELEASE_PARK_BRAKE = 4;
        int EPB_SERVICE_MODE_ERR_RELEASE_PARK_BRAKE_2 = 5;
        int EPB_SERVICE_MODE_ERR_VEHICLE_BRAKE_PRESSED = 6;
        int EPB_EXIT_SERVICE_MODE_RETRACTED_ACTIVATE_PARK_BRAKE = 8;
        int EPB_EXIT_SERVICE_MODE_ERR_VEHICLE_SPEED_NOT_ZERO = 9;
        int EPB_EXIT_SERVICE_MODE_ERR_VEHICLE_IN_MOTION = 10;
        int EPB_EXIT_SERVICE_MODE_COMPLETE = 11;
        int EPB_EXIT_SERVICE_MODE_ERR_ACTIVATE_PARK_BRAKE_2 = 26;
    }

    /**
     * Constants for EPB Maintenance Feedback modes in PNet.
     */
    @IntDef({
            EpbMaintenanceFeedbackModePNet.EPB_SERVICE_MODE_ERR_VEHICLE_IN_MOTION,
            EpbMaintenanceFeedbackModePNet.EPB_SERVICE_MODE_ERR_VEHICLE_BRAKE_PRESSED,
            EpbMaintenanceFeedbackModePNet.EPB_SERVICE_MODE_ERR_RELEASE_PARK_BRAKE,
            EpbMaintenanceFeedbackModePNet.EPB_SERVICE_MODE_ERR_VEHICLE_PARK_NEUTRAL,
            EpbMaintenanceFeedbackModePNet.EPB_EXIT_SERVICE_MODE_ERR_VEHICLE_SPEED_NOT_ZERO,
            EpbMaintenanceFeedbackModePNet.EPB_EXIT_SERVICE_MODE_ERR_VEHICLE_IN_MOTION,
            EpbMaintenanceFeedbackModePNet.EPB_EXIT_SERVICE_MODE_RETRACTED_ACTIVATE_PARK_BRAKE,
            EpbMaintenanceFeedbackModePNet.EPB_EXIT_SERVICE_MODE_COMPLETE,
            EpbMaintenanceFeedbackModePNet.EPB_EXIT_SERVICE_MODE_RETRACTED_ACTIVATE_PARK_BRAKE_2,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface EpbMaintenanceFeedbackModePNet {
        int EPB_SERVICE_MODE_ERR_VEHICLE_IN_MOTION = 5;
        int EPB_SERVICE_MODE_ERR_VEHICLE_BRAKE_PRESSED = 6;
        int EPB_SERVICE_MODE_ERR_RELEASE_PARK_BRAKE = 7;
        int EPB_SERVICE_MODE_ERR_VEHICLE_PARK_NEUTRAL = 8;
        int EPB_EXIT_SERVICE_MODE_ERR_VEHICLE_SPEED_NOT_ZERO = 9;
        int EPB_EXIT_SERVICE_MODE_ERR_VEHICLE_IN_MOTION = 10;
        int EPB_EXIT_SERVICE_MODE_RETRACTED_ACTIVATE_PARK_BRAKE = 13;
        int EPB_EXIT_SERVICE_MODE_COMPLETE = 14;
        int EPB_EXIT_SERVICE_MODE_RETRACTED_ACTIVATE_PARK_BRAKE_2 = 17;
    }

    /**
     * Constants for EPB Maintenance mode statuses
     */
    @IntDef({
            EpbMaintenanceFeedbackStatus.EPB_SERVICE_MODE_INITIAL,
            EpbMaintenanceFeedbackStatus.EPB_SERVICE_MODE_NO_RESPONSE,
            EpbMaintenanceFeedbackStatus.EPB_SERVICE_MODE_INITIALIZING,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface EpbMaintenanceFeedbackStatus {
        int EPB_SERVICE_MODE_INITIAL = 30;
        int EPB_SERVICE_MODE_NO_RESPONSE = 31;
        int EPB_SERVICE_MODE_INITIALIZING = 32;
    }


    /**
     * Id for Settings List Item.
     */
    public @interface ToggleSelection {
        int CHECKED = 1;
        int NOT_CHECKED = 0;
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
     * Margin constants for setting detail list
     */
    public @interface HeadLightSensitivityLevel {
        int LEVEL_0 = 0;
        int LEVEL_1 = 1;
        int LEVEL_2 = 2;
        int LEVEL_3 = 3;
    }

    /**
     * Constant to show units for time.
     */
    @IntDef({TimeUnitsValue.UNIT_SEC,
            TimeUnitsValue.UNIT_MIN})
    public @interface TimeUnitsValue {
        int UNIT_SEC = 0;
        int UNIT_MIN = 1;
    }

    /**
     * Constant to show units for time.
     */
    @IntDef({LightListIndex.LIGHT_INTERIOR_AMBIENT_LIGHTING,
            LightListIndex.LIGHT_HEADLIGHT_SENSITIVITY,
            LightListIndex.LIGHT_HEADLIGHT_OFF_DELAY,
            LightListIndex.LIGHT_GREETING_LIGHTS,
            LightListIndex.PROXI_PROXIMITY_WAKEUP,
            LightListIndex.LIGHT_AUTO_DIM_HIGH_BEAMS,
            LightListIndex.LIGHT_ADAPTIVE_FRONT_LIGHTS,
            LightListIndex.LIGHT_DAYTIME_RUNNING_LIGHTS,
            LightListIndex.LIGHT_CORNERING_LIGHTS,
            LightListIndex.LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH,
            LightListIndex.LIGHT_HEADLIGHTS_WITH_WIPERS,
            LightListIndex.LIGHT_STEERING_DIRECTED_LIGHTS,
            LightListIndex.LIGHT_HEADLIGHT_DIP,
            LightListIndex.LIGHT_FLASH_LIGHTS_WITH_SLIDING_DOOR,
            LightListIndex.LIGHT_REAR_GUIDANCE_CARGO_LIGHTS,
            LightListIndex.LIGHT_INTERIOR_ACCENT_LIGHTING,
            LightListIndex.LIGHT_FLASH_LIGHTS_WITH_LOCK,
            LightListIndex.LIGHT_SIGNATURE_LIGHTING})
    public @interface LightListIndex {
        int LIGHT_INTERIOR_AMBIENT_LIGHTING = 1;
        int LIGHT_HEADLIGHT_SENSITIVITY = 2;
        int LIGHT_HEADLIGHT_OFF_DELAY = 3;
        int LIGHT_GREETING_LIGHTS = 4;
        int PROXI_PROXIMITY_WAKEUP = 5;
        int LIGHT_AUTO_DIM_HIGH_BEAMS = 6;
        int LIGHT_ADAPTIVE_FRONT_LIGHTS = 7;
        int LIGHT_DAYTIME_RUNNING_LIGHTS = 8;
        int LIGHT_CORNERING_LIGHTS = 9;
        int LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH = 10;
        int LIGHT_HEADLIGHTS_WITH_WIPERS = 11;
        int LIGHT_STEERING_DIRECTED_LIGHTS = 12;
        int LIGHT_HEADLIGHT_DIP = 13;
        int LIGHT_FLASH_LIGHTS_WITH_SLIDING_DOOR = 14;
        int LIGHT_REAR_GUIDANCE_CARGO_LIGHTS = 15;
        int LIGHT_INTERIOR_ACCENT_LIGHTING = 16;
        int LIGHT_FLASH_LIGHTS_WITH_LOCK = 17;
        int LIGHT_SIGNATURE_LIGHTING = 18;
    }

    /**
     * Constant for setting list index.
     */
    @IntDef({SettingMainListIndex.KEY_SENSE,
            SettingMainListIndex.MY_PROFILE,
            SettingMainListIndex.LANGUAGE,
            SettingMainListIndex.DISPLAY,
            SettingMainListIndex.UNITS,
            SettingMainListIndex.SAFETY_AND_ASSISTANCE,
            SettingMainListIndex.CLOCK_DATE,
            SettingMainListIndex.PHONE_BLUETOOTH,
            SettingMainListIndex.NAVIGATION,
            SettingMainListIndex.CAMERA,
            SettingMainListIndex.MIRRORS,
            SettingMainListIndex.LIGHTS,
            SettingMainListIndex.BRAKES,
            SettingMainListIndex.DOORS_AND_LOCK,
            SettingMainListIndex.SEATS_COMFORT,
            SettingMainListIndex.KEY_OFF_OPTIONS,
            SettingMainListIndex.SUSPENSION,
            SettingMainListIndex.AUX_SWITCHES,
            SettingMainListIndex.AUDIO,
            SettingMainListIndex.NOTIFICATION,
            SettingMainListIndex.SIRIUS_XM_SETTINGS,
            SettingMainListIndex.RADIO_SETUP,
            SettingMainListIndex.DNA_MESSAGE_MAIN,
            SettingMainListIndex.ACCESSIBILITY_SETTINGS,
            SettingMainListIndex.GEOLOCATION,
            SettingMainListIndex.SOFTWARE_UPDATE,
            SettingMainListIndex.RESET,
            SettingMainListIndex.SYSTEM_INFORMATION,
            SettingMainListIndex.TRAILER})
    public @interface SettingMainListIndex {
        int KEY_SENSE = 1;
        int MY_PROFILE = 2;
        int LANGUAGE = 3;
        int DISPLAY = 4;
        int UNITS = 5;
        int SAFETY_AND_ASSISTANCE = 6;
        int CLOCK_DATE = 7;
        int PHONE_BLUETOOTH = 8;
        int NAVIGATION = 9;
        int TRAILER = 10;
        int CAMERA = 11;
        int MIRRORS = 12;
        int LIGHTS = 13;
        int BRAKES = 14;
        int DOORS_AND_LOCK = 15;
        int SEATS_COMFORT = 16;
        int KEY_OFF_OPTIONS = 17;
        int SUSPENSION = 18;
        int AUX_SWITCHES = 19;
        int AUDIO = 20;
        int NOTIFICATION = 21;
        int SIRIUS_XM_SETTINGS = 22;
        int RADIO_SETUP = 23;
        int DNA_MESSAGE_MAIN = 24;
        int ACCESSIBILITY_SETTINGS = 25;
        int GEOLOCATION = 26;
        int SOFTWARE_UPDATE = 27;
        int SYSTEM_INFORMATION = 28;
        int RESET = 29;
    }

    /**
     * Constant for display setting list index.
     */
    @IntDef({DisplaySettingIndex.LANGUAGE,
            DisplaySettingIndex.DISPLAY_MODE,
            DisplaySettingIndex.DISPLAY_BRIGHTNESS_HEADLIGHTS_ON,
            DisplaySettingIndex.DISPLAY_BRIGHTNESS_HEADLIGHTS_OFF,
            DisplaySettingIndex.DISPLAY_SET_THEME,
            DisplaySettingIndex.THEME_MODE,
            DisplaySettingIndex.UNITS,
            DisplaySettingIndex.DISPLAY_UNITS,
            DisplaySettingIndex.TOUCH_SCREEN_BEEP,
            DisplaySettingIndex.WELCOME_ONBOARD_SOUND,
            DisplaySettingIndex.SHOW_MAIN_CATEGORY_BAR_LABELS,
            DisplaySettingIndex.FUEL_SAVER_DISPLAY_IN_CLUSTER,
            DisplaySettingIndex.DISPLAY_NAV_TURN_BY_TURN,
            DisplaySettingIndex.DISPLAY_PHONE_REPETITION,
            DisplaySettingIndex.PHONE_POP_UPS_DISPLAY_IN_CLUSTER,
            DisplaySettingIndex.READY_TO_DRIVE_POP_UP,
            DisplaySettingIndex.MASSAGE_POP_UP_DISPLAYED_WITH_BUTTON_PRESS,
            DisplaySettingIndex.DISPLAY_AUTOSHOW_OFF_ROAD, })
    public @interface DisplaySettingIndex {
        int LANGUAGE = 0;
        int DISPLAY_MODE = 1;
        int DISPLAY_BRIGHTNESS_HEADLIGHTS_ON = 2;
        int DISPLAY_BRIGHTNESS_HEADLIGHTS_OFF = 3;
        int DISPLAY_SET_THEME = 4;
        int THEME_MODE = 5;
        int UNITS = 6;
        int DISPLAY_UNITS = 7;
        int TOUCH_SCREEN_BEEP = 8;
        int WELCOME_ONBOARD_SOUND = 9;
        int SHOW_MAIN_CATEGORY_BAR_LABELS = 10;
        int FUEL_SAVER_DISPLAY_IN_CLUSTER = 11;
        int DISPLAY_NAV_TURN_BY_TURN = 12;
        int DISPLAY_PHONE_REPETITION = 13;
        int PHONE_POP_UPS_DISPLAY_IN_CLUSTER = 14;
        int READY_TO_DRIVE_POP_UP = 15;
        int MASSAGE_POP_UP_DISPLAYED_WITH_BUTTON_PRESS = 16;
        int DISPLAY_AUTOSHOW_OFF_ROAD = 17;

    }

    /**
     * Constant for Navigation setting list index.
     */
    @IntDef({NavigationSettingIndex.SHOW,
            NavigationSettingIndex.MAP_VIEW,
            NavigationSettingIndex.ROUTING,
            NavigationSettingIndex.SOUND,
            NavigationSettingIndex.GENERAL
    })
    public @interface NavigationSettingIndex {
        int SHOW = 0;
        int MAP_VIEW = 1;
        int ROUTING = 2;
        int SOUND = 3;
        int GENERAL = 4;

    }

    /**
     * Constant for RainSensorSensibility.
     */
    @IntDef({RainSensorSensibility.RAIN_SENSOR_SENSIBILITY_OFF,
            RainSensorSensibility.RAIN_SENSOR_SENSIBILITY_AUTO_1,
            RainSensorSensibility.RAIN_SENSOR_SENSIBILITY_AUTO_2,
    })
    public @interface RainSensorSensibility {
        int RAIN_SENSOR_SENSIBILITY_OFF = 1433;
        int RAIN_SENSOR_SENSIBILITY_AUTO_1 = 1434;
        int RAIN_SENSOR_SENSIBILITY_AUTO_2 = 1435;
    }

    /**
     * All SteerFeel constants will be added here.
     */
    @IntDef({
            SteeringFeel.NORMAL,
            SteeringFeel.SPORT,
            SteeringFeel.COMFORT,

    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface SteeringFeel {
        int NORMAL = 1441;
        int SPORT = 1442;
        int COMFORT = 1443;

    }

    /**
     * All IntelligentSpeedLimit constants will be added here.
     */
    @IntDef({
            IntelligentSpeedLimit.CONFIRMATION,
            IntelligentSpeedLimit.AUTOMATIC,

    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface IntelligentSpeedLimit {
        int CONFIRMATION = 1444;
        int AUTOMATIC = 1445;

    }

    /**
     * All IntelligentSpeedLimit constants will be added here.
     */
    @IntDef({
            AutoOnDriver.HEATED_SEAT,
            AutoOnDriver.HEATED_SEAT_STEERING_WHEEL,
            AutoOnDriver.HEATED_SEAT_VENTED_SEAT,
            AutoOnDriver.HEATED_SEAT_VENTED_SEAT_STEERING_WHEEL,

    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface AutoOnDriver {
        int HEATED_SEAT = 0;
        int HEATED_SEAT_STEERING_WHEEL = 1;
        int HEATED_SEAT_VENTED_SEAT = 2;
        int HEATED_SEAT_VENTED_SEAT_STEERING_WHEEL = 3;

    }

    /**
     * All IntelligentSpeedLimit constants will be added here.
     */
    @IntDef({
            RemoteDoorUnlock.SOUND_REMOTE_DOOR_UNLOCK_DRIVER,
            RemoteDoorUnlock.SOUND_REMOTE_DOOR_UNLOCK_ALL,

    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface RemoteDoorUnlock {
        int SOUND_REMOTE_DOOR_UNLOCK_DRIVER = 1446;
        int SOUND_REMOTE_DOOR_UNLOCK_ALL = 1447;

    }

    /**
     * Constant for setting profile list index.
     */
    @IntDef({MyProfileListIndex.LANGUAGE,
            MyProfileListIndex.DISPLAY_MODE,
            MyProfileListIndex.DISPLAY_BRIGHTNESS_HEADLIGHTS_ON,
            MyProfileListIndex.DISPLAY_BRIGHTNESS_HEADLIGHTS_OFF,
            MyProfileListIndex.DISPLAY_SET_THEME,
            MyProfileListIndex.DISPLAY_UNITS,
            MyProfileListIndex.THEME_MODE,
            MyProfileListIndex.UNITS,
            MyProfileListIndex.TOUCH_SCREEN_BEEP,
            MyProfileListIndex.WELCOME_ONBOARD_SOUND,
            MyProfileListIndex.SHOW_MAIN_CATEGORY_BAR_LABELS,
            MyProfileListIndex.DISPLAY_AUTOSHOW_OFF_ROAD,
            MyProfileListIndex.SYSTEM_TEXT_SIZE,
            MyProfileListIndex.FUEL_SAVER_DISPLAY_IN_CLUSTER,
            MyProfileListIndex.PHONE_POP_UPS_DISPLAY_IN_CLUSTER,
            MyProfileListIndex.READY_TO_DRIVE_POP_UP,
            MyProfileListIndex.TIME_FORMAT_12_24,
            MyProfileListIndex.TIME_CONVERSION_AM_PM,
            MyProfileListIndex.NAVIGATION_SETTINGS,
            MyProfileListIndex.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY,
            MyProfileListIndex.KEY_OFF_OPTIONS_RADIO_OFF_DELAY,
            MyProfileListIndex.KEY_OFF_OPTIONS_RADIO_OFF_WITH_DOOR,
            MyProfileListIndex.AUDIO,
            MyProfileListIndex.NOTIFICATION_APP_DRAWER_FAVORITING_POPUPS,
            MyProfileListIndex.NOTIFICATION_APP_DRAWER_UNFAVORITING_POPUPS,
            MyProfileListIndex.NOTIFICATION_NEW_TEXT_MSG_POPUP,
            MyProfileListIndex.NOTIFICATION_MISSED_CALLS_MESSAGE,
            MyProfileListIndex.NOTIFICATION_NAVIGATION_POPUP,
            MyProfileListIndex.TRAFFIC_ANNOUNCEMENT,
            MyProfileListIndex.RADIO_EMERGENCY_ALARM,
            MyProfileListIndex.DAB_ANNOUNCEMENTS,
            MyProfileListIndex.DAB_ANNOUNCEMENT_CATEGORY,
            MyProfileListIndex.RADIO_ALTERNATIVE_FREQUENCY,
            MyProfileListIndex.RADIO_REGIONAL,
            MyProfileListIndex.RESET_APP_DRAWER_TO_DEFAULT_ORDER,
            MyProfileListIndex.RESET_RESTORE_SETTINGS_TO_DEFAULT,
            MyProfileListIndex.MY_PROFILE_MORE_OPTIONS,
            MyProfileListIndex.AUTO_ON_DRIVER,
            MyProfileListIndex.DISPLAY_AUTOSHOW_OFF,
            MyProfileListIndex.DISPLAY_NAV_TURN_BY_TURN,
            MyProfileListIndex.MASSAGE_POP_UP_DISPLAYED_WITH_BUTTON_PRESS,
    })
    public @interface MyProfileListIndex {
        int LANGUAGE = 1;
        int DISPLAY_MODE = 2;
        int DISPLAY_BRIGHTNESS_HEADLIGHTS_ON = 3;
        int DISPLAY_BRIGHTNESS_HEADLIGHTS_OFF = 4;
        int DISPLAY_SET_THEME = 5;
        int THEME_MODE = 6;
        int DISPLAY_UNITS = 7;
        int UNITS = 8;
        int TOUCH_SCREEN_BEEP = 9;
        int WELCOME_ONBOARD_SOUND = 10;
        int SHOW_MAIN_CATEGORY_BAR_LABELS = 11;
        int DISPLAY_AUTOSHOW_OFF_ROAD = 12;
        int SYSTEM_TEXT_SIZE = 13;
        int FUEL_SAVER_DISPLAY_IN_CLUSTER = 14;
        int DISPLAY_NAV_TURN_BY_TURN = 15;
        int PHONE_POP_UPS_DISPLAY_IN_CLUSTER = 16;
        int READY_TO_DRIVE_POP_UP = 17;
        int TIME_FORMAT_12_24 = 18;
        int TIME_CONVERSION_AM_PM = 19;
        int NAVIGATION_SETTINGS = 20;
        int KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY = 21;
        int KEY_OFF_OPTIONS_RADIO_OFF_DELAY = 22;
        int KEY_OFF_OPTIONS_RADIO_OFF_WITH_DOOR = 23;
        int AUDIO = 24;
        int NOTIFICATION_APP_DRAWER_FAVORITING_POPUPS = 25;
        int NOTIFICATION_APP_DRAWER_UNFAVORITING_POPUPS = 26;
        int NOTIFICATION_NEW_TEXT_MSG_POPUP = 27;
        int NOTIFICATION_MISSED_CALLS_MESSAGE = 28;
        int NOTIFICATION_NAVIGATION_POPUP = 29;
        int TRAFFIC_ANNOUNCEMENT = 30;
        int RADIO_EMERGENCY_ALARM = 31;
        int DAB_ANNOUNCEMENTS = 32;
        int DAB_ANNOUNCEMENT_CATEGORY = 33;
        int RADIO_ALTERNATIVE_FREQUENCY = 34;
        int RADIO_REGIONAL = 35;
        int RESET_APP_DRAWER_TO_DEFAULT_ORDER = 36;
        int RESET_RESTORE_SETTINGS_TO_DEFAULT = 37;
        int AUTO_ON_DRIVER = 38;
        int MY_PROFILE_MORE_OPTIONS = 39;
        int DISPLAY_AUTOSHOW_OFF = 40;
        int MASSAGE_POP_UP_DISPLAYED_WITH_BUTTON_PRESS = 41;


    }

    /**
     * Constant to hold the position of Safety and Driving Assistant List.
     */
    @IntDef({SafetyListIndex.SAFETY_AUTOMATIC_EMERGENCY_BRAKING,
            SafetyListIndex.SEAT_BELT_PULL,
            SafetyListIndex.HIGHWAY_ASSIST,
            SafetyListIndex.SAFETY_TRAFFIC_SIGN_ASSIST,
            SafetyListIndex.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING,
            SafetyListIndex.SAFETY_INTELLIGENT_SPEED_LIMITER_W_OUT_CONFIRMATION,
            SafetyListIndex.SAFETY_NEW_SPEED_ZONE_INDICATION,
            SafetyListIndex.SAFETY_LANE_SENSE,
            SafetyListIndex.PAM_ALERT_MODE,
            SafetyListIndex.PAM_ALERT_SOUND_DISPLAY_MODE,
            SafetyListIndex.PAM_ALERT_FRONT_VOLUME,
            SafetyListIndex.PAM_ALERT_REAR_VOLUME,
            SafetyListIndex.SDW_SETTING,
            SafetyListIndex.SDW_CHIME_VOLUME,
            SafetyListIndex.DROWSY_DRIVER_ALERT,
            SafetyListIndex.SAFETY_BLIND_SPOT_ALERT,
            SafetyListIndex.SAFETY_ACTIVE_LANE_MANAGEMENT,
            SafetyListIndex.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT,
            SafetyListIndex.SAFETY_POST_COLLISION_BRAKING,
            SafetyListIndex.SAFETY_ELECTRIC_POWER_STEERING_DEFAULT,
            SafetyListIndex.SAFETY_PADDLE_SHIFTERS,
            SafetyListIndex.SAFETY_POWER_SIDE_STEP,
            SafetyListIndex.SAFETY_HILL_START_ASSIST,
            SafetyListIndex.ACTIVE_PARK_MODE,
            SafetyListIndex.ACTIVE_PARK_PROX_CHIME,
            SafetyListIndex.SAFETY_TIRE_FILL_ASSIST,
            SafetyListIndex.KEY_SENSE,
            SafetyListIndex.SAFETY_INTELLIGENT_SPEED_LIMITER,
            SafetyListIndex.PEDESTRIAN_EMERGENCY_BREAKING,
            SafetyListIndex.RKE_MEMORY_LINK_ENABLE,
            SafetyListIndex.STEER_FEEL,
            SafetyListIndex.NIGHT_VISION})
    @Retention(RetentionPolicy.SOURCE)
    public @interface SafetyListIndex {
        int SAFETY_AUTOMATIC_EMERGENCY_BRAKING = 1;
        int SEAT_BELT_PULL = 2;
        int HIGHWAY_ASSIST = 3;
        int SAFETY_TRAFFIC_SIGN_ASSIST = 4;
        int SAFETY_TRAFFIC_SIGN_ASSIST_WARNING = 5;
        int SAFETY_INTELLIGENT_SPEED_LIMITER_W_OUT_CONFIRMATION = 6;
        int SAFETY_NEW_SPEED_ZONE_INDICATION = 7;
        int SAFETY_LANE_SENSE = 8;
        int PAM_ALERT_MODE = 9;
        int PAM_ALERT_SOUND_DISPLAY_MODE = 10;
        int PAM_ALERT_FRONT_VOLUME = 11;
        int PAM_ALERT_REAR_VOLUME = 12;
        int SDW_SETTING = 13;
        int SDW_CHIME_VOLUME = 14;
        int DROWSY_DRIVER_ALERT = 15;
        int SAFETY_BLIND_SPOT_ALERT = 16;
        int SAFETY_ACTIVE_LANE_MANAGEMENT = 17;
        int SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT = 18;
        int SAFETY_POST_COLLISION_BRAKING = 19;
        int SAFETY_ELECTRIC_POWER_STEERING_DEFAULT = 20;
        int SAFETY_PADDLE_SHIFTERS = 21;
        int SAFETY_POWER_SIDE_STEP = 22;
        int SAFETY_HILL_START_ASSIST = 23;
        int ACTIVE_PARK_MODE = 24;
        int ACTIVE_PARK_PROX_CHIME = 25;
        int SAFETY_TIRE_FILL_ASSIST = 26;
        int KEY_SENSE = 27;
        int SAFETY_INTELLIGENT_SPEED_LIMITER = 28;
        int PEDESTRIAN_EMERGENCY_BREAKING = 29;
        int RKE_MEMORY_LINK_ENABLE = 30;
        int STEER_FEEL = 31;
        int NIGHT_VISION = 32;
    }

    /**
     * Constant to hold the position of Key Sense List.
     */
    @IntDef({KeySenseListIndex.KEYSENSE_AUTOMATIC_EMERGENCY_BRAKING,
            KeySenseListIndex.KEY_SENSE_PAM_ALERT_MODE,
            KeySenseListIndex.KEY_SENSE_PAM_ALERT_MODE_SOUND,
            KeySenseListIndex.KEY_SENSE_PAM_ALERT_FRONT_VOLUME,
            KeySenseListIndex.KEY_SENSE_PAM_ALERT_REAR_VOLUME,
            KeySenseListIndex.KEYSENSE_BLIND_SPOT_ALERT,
            KeySenseListIndex.KEYSENSE_MAXIMUM_VEHICLE_SPEED,
            KeySenseListIndex.KEYSENSE_START_UP_FUEL_LEVEL_MESSAGE,
            KeySenseListIndex.KEYSENSE_EARLIER_LOW_FUEL_ALERT})
    @Retention(RetentionPolicy.SOURCE)
    public @interface KeySenseListIndex {
        int KEYSENSE_AUTOMATIC_EMERGENCY_BRAKING = 1;
        int KEY_SENSE_PAM_ALERT_MODE = 2;
        int KEY_SENSE_PAM_ALERT_FRONT_VOLUME = 3;
        int KEY_SENSE_PAM_ALERT_REAR_VOLUME = 4;
        int KEYSENSE_BLIND_SPOT_ALERT = 5;
        int KEYSENSE_MAXIMUM_VEHICLE_SPEED = 6;
        int KEYSENSE_START_UP_FUEL_LEVEL_MESSAGE = 7;
        int KEYSENSE_EARLIER_LOW_FUEL_ALERT = 8;
        int KEY_SENSE_PAM_ALERT_MODE_SOUND = 9;
    }

    /**
     * Constant to hold the position of Trailer current settings List.
     */
    @IntDef({TrailerSettingCurrentListIndex.TRAILER_SETTING_SURROUND_CAMERA,
            TrailerSettingCurrentListIndex.TRAILER_SETTING_CURRENT_TRAILER1,
            TrailerSettingCurrentListIndex.TRAILER_SETTING_CURRENT_TRAILER2,
            TrailerSettingCurrentListIndex.TRAILER_SETTING_CURRENT_TRAILER3,
            TrailerSettingCurrentListIndex.TRAILER_SETTING_CURRENT_TRAILER4
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface TrailerSettingCurrentListIndex {
        int TRAILER_SETTING_SURROUND_CAMERA = 1;
        int TRAILER_SETTING_CURRENT_TRAILER1 = 2;
        int TRAILER_SETTING_CURRENT_TRAILER2 = 3;
        int TRAILER_SETTING_CURRENT_TRAILER3 = 4;
        int TRAILER_SETTING_CURRENT_TRAILER4 = 5;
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
        int TRAILER_SETTING_BRAKING_LIST_HEAVY_ELETRIC = 2;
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
     * Constant to hold the position of Trailer settings List.
     */
    @IntDef({
            TrailerSettingListIndex.TRAILER_SETTING_CURRENT_TRAILER,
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
        int TRAILER_SETTING_BRAKING = 3;
        int TRAILER_SETTING_TRAILER_TYRE_PRESSURE = 4;
        int TRAILER_SETTING_TRAILER_NAME = 5;
        int TRAILER_SETTING_TOW_NAV = 6;
        int TRAILER_SETTING_TRAILER_REVERSE_STREEING = 7;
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
     * Constant to hold the position of Key Off Options List.
     */
    @IntDef({KeyOffOptionsListIndex.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY,
            KeyOffOptionsListIndex.KEY_OFF_OPTIONS_HEAD_LIGHT_OFF_DELAY,
            KeyOffOptionsListIndex.KEY_OFF_OPTIONS_RADIO_OFF_DELAY,
            KeyOffOptionsListIndex.KEY_OFF_OPTIONS_RADIO_OFF_WITH_DOOR,
            KeyOffOptionsListIndex.KEY_OFF_OPTIONS_DOORS_ON_KEY_OFF_POWER_DELAY,
            KeyOffOptionsListIndex.KEY_OFF_OPTIONS_DOORS_OFF_KEY_OFF_POWER_DELAY,
            KeyOffOptionsListIndex.KEY_OFF_OPTIONS_EASY_EXIT_SEAT,
            KeyOffOptionsListIndex.KEY_OFF_OPTIONS_AUTO_ENTRY_EXIT_SUSPENSION,
            KeyOffOptionsListIndex.KEY_OFF_OPTIONS_WINDOWS_WITH_KEY_FOB})
    @Retention(RetentionPolicy.SOURCE)
    public @interface KeyOffOptionsListIndex {
        int KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY = 7;
        int KEY_OFF_OPTIONS_HEAD_LIGHT_OFF_DELAY = 4;
        int KEY_OFF_OPTIONS_RADIO_OFF_DELAY = 6;
        int KEY_OFF_OPTIONS_RADIO_OFF_WITH_DOOR = 8;
        int KEY_OFF_OPTIONS_DOORS_ON_KEY_OFF_POWER_DELAY = 2;
        int KEY_OFF_OPTIONS_DOORS_OFF_KEY_OFF_POWER_DELAY = 3;
        int KEY_OFF_OPTIONS_EASY_EXIT_SEAT = 1;
        int KEY_OFF_OPTIONS_AUTO_ENTRY_EXIT_SUSPENSION = 5;
        int KEY_OFF_OPTIONS_WINDOWS_WITH_KEY_FOB = 9;
    }

    /**
     * Constant to hold the position of System Information List.
     */
    @IntDef({SystemInfoListIndex.SYSTEM_ENCRYPTION_AND_CREDENTIALS,
            SystemInfoListIndex.SYSTEM_OPENING_LINKS,
            SystemInfoListIndex.SYSTEM_VERSION_INFO,
            SystemInfoListIndex.SYSTEM_LICENSE_INFO,
            SystemInfoListIndex.SYSTEM_FCC_ID,
            SystemInfoListIndex.DEVELOPER_OPTIONS})
    @Retention(RetentionPolicy.SOURCE)
    public @interface SystemInfoListIndex {
        int SYSTEM_ENCRYPTION_AND_CREDENTIALS = 1;
        int SYSTEM_OPENING_LINKS = 2;
        int SYSTEM_VERSION_INFO = 3;
        int SYSTEM_LICENSE_INFO = 4;
        int SYSTEM_FCC_ID = 5;
        int DEVELOPER_OPTIONS = 6;
    }

    /**
     * All Side Distance Warning constants will be added here.
     */

    @IntDef({

            IgnOffPopUp.SHOW_IGN_OFF_POPUP,
            IgnOffPopUp.HIDE_IGN_ON_POPUP,

    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface IgnOffPopUp {
        int SHOW_IGN_OFF_POPUP = 0;
        int HIDE_IGN_ON_POPUP = 1;
    }


    /**
     * Id for AutoshowOFF Availabilty status

     */


    @IntDef({

            CameraType.CAMERA_TYPE_NONE,

            CameraType.CAMERA_TYPE_ARVC,

            CameraType.CAMERA_TYPE_DRVC,

            CameraType.CAMERA_TYPE_SVC,

            CameraType.CAMERA_TYPE_FFC,

    })

    @Retention(RetentionPolicy.SOURCE)

    public @interface CameraType {

        int CAMERA_TYPE_NONE = 0;

        int CAMERA_TYPE_ARVC = 1;

        int CAMERA_TYPE_DRVC = 2;

        int CAMERA_TYPE_SVC = 3;

        int CAMERA_TYPE_FFC = 4;

    }

    /**
     * Constant to hold the position of Camera settings List.

     */

    @IntDef({CameraSettingIndex.SVC_DELAY,

            CameraSettingIndex.SVC_GUIDELINES,

            CameraSettingIndex.PV_BACKUP_CAMERA,

            CameraSettingIndex.PV_BACKUP_CAMERA_DELAY,

            CameraSettingIndex.PV_BACKUP_CAMERA_ACTIVE_GUIDELINES,

            CameraSettingIndex.PV_BACKUP_CAMERA_FIXED_GUIDELINES,

            CameraSettingIndex.PARK_VIEW_CAMERA_REAR_DOOR,

            CameraSettingIndex.VIRTUAL_WALL,

            CameraSettingIndex.CARGO_CAMERA_DYNAMIC_CENTER_LINE,

            CameraSettingIndex.FFC_GUIDELINES,

            CameraSettingIndex.TRAILER_REVERSE_GUIDANCE,


            CameraSettingIndex.TRAILER_SURROUND_CAMERA})

    @Retention(RetentionPolicy.SOURCE)

    public @interface CameraSettingIndex {

        int SVC_DELAY = 1;

        int SVC_GUIDELINES = 2;

        int PV_BACKUP_CAMERA = 3;

        int PV_BACKUP_CAMERA_DELAY = 4;

        int PV_BACKUP_CAMERA_ACTIVE_GUIDELINES = 5;

        int PV_BACKUP_CAMERA_FIXED_GUIDELINES = 6;

        int PARK_VIEW_CAMERA_REAR_DOOR = 7;

        int VIRTUAL_WALL = 8;

        int CARGO_CAMERA_DYNAMIC_CENTER_LINE = 9;

        int FFC_GUIDELINES = 11;

        int TRAILER_REVERSE_GUIDANCE = 11;

        int TRAILER_SURROUND_CAMERA = 12;

    }

    /**
     * Id for Sam Status.
     */

    @IntDef({
            SamStatus.PRESENT,
            SamStatus.ABSENT,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface SamStatus {
        int PRESENT = 1;
        int ABSENT = 0;
    }

    /**
     * Id for AutoshowOFF Availabilty status
     */

    @IntDef({
            AutoshowOffRoadStatus.ZERO,
            AutoshowOffRoadStatus.ONE,
            AutoshowOffRoadStatus.TWO,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface AutoshowOffRoadStatus {
        int ZERO = 0;
        int ONE = 1;
        int TWO = 2;
    }

    /**
     * Constant for Valet Mode Status.
     */
    @IntDef({ValetModeStatus.NOT_ACTIVE,
            ValetModeStatus.ACTIVE})
    public @interface ValetModeStatus {
        int NOT_ACTIVE = 0;
        int ACTIVE = 1;
    }

    /**
     * Id for TrailerLengthStatus.
     */
    @IntDef({
            TrailerLengthStatus.NOT_CONNECTED,
            TrailerLengthStatus.CONNECTED,
            TrailerLengthStatus.SNA,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface TrailerLengthStatus {
        int NOT_CONNECTED = 0;
        int CONNECTED = 1;
        int SNA = 3;
    }


    /**
     * Constant for display setting list index.
     */
    @IntDef({PNetProxyVehicleLine.D2,
            PNetProxyVehicleLine.DJ,
            PNetProxyVehicleLine.DS,
            PNetProxyVehicleLine.DT,
            PNetProxyVehicleLine.RU,
    })
    public @interface PNetProxyVehicleLine {
        int D2 = 31;
        int DJ = 22;
        int DS = 29;
        int DT = 53;
        int RU = 45;
    }

    /**
     * Id for Keysense Forward collision sensitivity.
     */
    @IntDef({
            KeySenseForwardCollisionSensitivity.NEAR,
            KeySenseForwardCollisionSensitivity.FAR,
            KeySenseForwardCollisionSensitivity.MEDIUM,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface KeySenseForwardCollisionSensitivity {
        int NEAR = 3085;
        int FAR = 3086;
        int MEDIUM = 3087;
    }

    /**
     * Id for Aux switch type feature value.
     */
    @IntDef({
            AuxSwitchTypeFeature.ABSENT,
            AuxSwitchTypeFeature.TYPE1,
            AuxSwitchTypeFeature.TYPE2,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface AuxSwitchTypeFeature {
        int ABSENT = 0;
        int TYPE1 = 4;
        int TYPE2 = 6;
    }
}