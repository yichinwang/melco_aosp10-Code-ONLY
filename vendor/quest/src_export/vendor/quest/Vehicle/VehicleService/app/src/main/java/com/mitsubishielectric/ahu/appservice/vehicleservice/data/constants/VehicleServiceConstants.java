/**
 * @file VehicleServiceConstants.java
 * @brief Contains constants values for vehicle service.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *     ALL RIGHTS RESERVED
 * @author Susmita
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants;

import androidx.annotation.IntDef;
import androidx.annotation.StringDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * @brief This class contains constants values for vehicle service.
 */
public final class VehicleServiceConstants {

    /**
     * Constant defining TAG used in Logger.
     */
    public static final String TAG = "VEHICLE_SERVICE";

    /**
     * Constant defining TAG used in Logger.
     */
    public static final String KEYSENSE_TAG = "KESENSE";

    /**
     * Constant for default int value.
     */
    public static final int DEFAULT_BUNDLE_INT_VALUE = 0;

    /**
     * Constant to denote binder type.
     */
    public static final String VEHICLE_BINDER_TYPE = "binderType";

    /**
     * Constant to store popup id intent extra.
     */
    public static final String INTENT_EXTRA_POPUP_ID_KEY = "INTENT_EXTRA_POPUP_ID_KEY";

    /**
     * Constant to store popup fallback id intent extra.
     */
    public static final String INTENT_EXTRA_POPUP_FALLBACK_ID_KEY = "INTENT_EXTRA_POPUP_FALLBACK_ID_KEY";


    /**
     * Constant to denote vehicle service package name.
     */
    public static final String VEHICLE_SERVICE_PACKAGE_NAME =
        "com.mitsubishielectric.ahu.appservice" + ".vehicleservice";

    /**
     * Constant to denote vehicle service class.
     */
    public static final String VEHICLE_SERVICE_CLASS_NAME = ".VehicleService";

    /**
     * Constant to denote vehicle power service package name.
     */
    public static final String VEHICLE_POWER_SERVICE =
        "com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerService";

    /**
     * Constant to indicate service class name
     */
    public static final String CLASS_NAME
        = "com.mitsubishielectric.ahu.appservice.vehicleservice.VehicleService";

    /**
     * Constant to store Selectable Tire Fill Alert application name
     */
    public static final String SELECTABLE_TIRE_FILL_ALERT_APP_NAME
        = "com.mitsubishielectric.ahu.app.appdrawer.stub.select_tire_fill_alert";

    /**
     * Popup constants.
     */
    public static final String ACTION_KEYSENSE = "com.vehicleservice.action.keysense";

    /**
     * Popup Actions.
     */
    public static final String BUTTON_ACTION = "button_action";
    /**
     * Constant for Current Trailer Name
     */
    public static final String T_ONE = "name_0";
    /**
     * Constant for Current Trailer Name
     */
    public static final String T_TWO = "name_1";
    /**
     * Constant for Current Trailer Name
     */
    public static final String T_THREE = "name_2";
    /**
     * Constant for Current Trailer Name
     */
    public static final String T_FOUR = "name_3";

    /**
     * Constant for Current Trailer Name
     */
    public static final String CURRENT_TRAILER_NAME = "name_";

    /**
     * Constant for Current Trailer BRAKE
     */
    public static final String CURRENT_TRAILER_BRAKE = "brake_";

    /**
     * Constant to SD card permission.
     */
    public static final int PERMISSION_REQUEST_CODE = 200;

    /**
     * Constant to check availability of property.
     */
    public static final String PROPERTY_UNAVAILABLE_CODE = "0";

    /**
     * Constant for default value.
     */
    public static final byte DEFAULT_BYTE_VALUE = 0;

    /**
     * Constant for default int value.
     */
    public static final int DEFAULT_INT_VALUE = 0;

    /**
     * Constant for default int value.
     */
    public static final int DEFAULT_STRING_VALUE = 0;

    /**
     * Constant to check default return value.
     */
    public static final int DEFAULT_RETURN_VALUE = 0;

    /**
     * Constant to check default setting value.
     */
    public static final int DEFAULT_SETTING_VALUE = 0;

    /**
     * Constant to check default setting type.
     */
    public static final int DEFAULT_SETTING_TYPE = 0;

    /**
     * Constant to set false to radio button.
     */
    public static final int DEFAULT_SETTING_VALUE_FALSE = 0;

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
     * Constant to set value to initial index for loop.
     */
    public static final int INITIAL_INDEX = 0;

    /**
     * Constant to 12 Hours format.
     */
    public static final int FORMAT_12 = 12;

    /**
     * Constant to 0 Hours format.
     */
    public static final int FORMAT_ZERO = 0;


    /**
     * Constant for default value.
     */
    public static final byte DEFAULT_VALUE = 0;

    /**
     * Constant for initial value.
     */
    public static final int INITIAL_VALUE = 0;

    /**
     * Constant for initial value one.
     */
    public static final int INITIAL_VALUE_ONE = 1;

    /**
     * Constant for NAFTA.
     */
    public static final int NAFTA = 1;

    /**
     * Constant for NON_NAFTA.
     */
    public static final int NON_NAFTA = 2;

    /**
     * Constant for initial value two.
     */
    public static final int INITIAL_VALUE_TWO = 2;

    /**
     * Constant for initial value three.
     */
    public static final int INITIAL_VALUE_THREE = 3;

    /**
     * Constant for initial value four.
     */
    public static final int INITIAL_VALUE_FOUR = 4;

    /**
     * Constant for initial value eight.
     */
    public static final int INITIAL_VALUE_EIGHT = 8;

    /**
     * Constant for initial value six.
     */
    public static final int INITIAL_VALUE_SIX = 6;

    /**
     * Constant for key sense max speed initial value for USA.
     */
    public static final int KEYSENSE_MAXIMUM_VEHICLE_SPEED_INITIAL_VALUE = 65;

    /**
     * Constant for Key sense maximum speed initial value for other countries
     */
    public static final int KEYSENSE_MAXIMUM_VEHICLE_SPEED_INITIAL_VALUE_OTHER_THAN_USA = 90;

    /**
     * Constant for telematic setting size.
     */
    public static final int SETTING_SIZE = 19;

    /**
     * Constant for telematic setting2 size.
     */
    public static final int SETTING2_SIZE = 6;

    /**
     * Constant for External temperature  size.
     */
    public static final int ETEMP_SIZE = 8;

    /**
     * Constant for max day date value
     */
    public static final int MAX_DAY_VALUE = 31;

    /**
     * Constant for max month value
     */
    public static final int MAX_MONTH_VALUE = 12;

    /**
     * Constant for default byte value 00.
     */
    public static final byte DEFAULT_BYTE_VALUE_00 = (byte) 0x00;

    /**
     * Constant for default byte value FF.
     */
    public static final byte DEFAULT_BYTE_VALUE_FF = (byte) 0xFF;

    /**
     * Constant for default byte value 1F.
     */
    public static final byte DEFAULT_BYTE_VALUE_1F = (byte) 0x1F;
    /**
     * Constant for pop up close button request code.
     */
    public static final int CLOSE_BUTTON_REQUEST_CODE = 1001;

    /**
     * Constant for pop up ok button request code.
     */
    public static final int OK_BUTTON_REQUEST_CODE = 1002;

    /**
     * Constant for pop up cancel button request code.
     */
    public static final int CANCEL_BUTTON_REQUEST_CODE = 1003;

    /**
     * Constant used for timout request.
     */
    public static final int ONE_SEC_TIMEOUT_IN_MILLISECOND = 1000;

    /**
     * Constant for default priority.
     */
    public static final int POPUP_PRIORITY = 3;

    /**
     * Constant for dd popup priority.
     */
    public static final int DD_POPUP_PRIORITY = 6;

    /**
     * Constant for setting saved priority.
     */
    public static final int SETTING_SAVED_POPUP_PRIORITY = 5;

    /**
     * Constant for pop up timout.
     */
    public static final int POPUP_TIMEOUT = 0;

    /**
     * Constant for pop up timout.
     */
    public static final int POPUP_30MIN_TIMEOUT = 1800;

    /**
     * Constant for setting Blind spot alert pop up timeout.
     */
    public static final int BLIND_SPOT_ALERT_POPUP_TIMEOUT = 5;

    /**
     * @breif Instance of the climate initial data collection of data
     *        time in milli sec.
     */
    public static final int CLIMATE_INITIAL_COLLECTION_TIME = 10 * 1000;

    /**
     * Constant for driver distraction pop up timeout.
     */
    public static final int DRIVER_DISTRACTION_POPUP_TIMEOUT = 3;

    /**
     * Constant for setting saved pop up timeout.
     */
    public static final int SETTING_SAVED_POPUP_TIMEOUT = 5000;

    /**
     * Constant for setting EPB feedback pop up timeout.
     */
    public static final int EPB_FEEDBACK_POPUP_TIMEOUT = 0;

    /**
     * Constant for popup display popup status dispose.
     */
    public static final int DISPLAY_STATUS_DISPOSE = 2;

    /**
     * Constant for the data type value of AutoOnRadio.
     */
    public static final int MAIN_STATUS_DATA_TYPE_RADIO_OFF_DELAY = 0x04;

    /**
     * Constant for invalid popup receipt number.
     */
    public static final int INVALID_RECEIPT_NUMBER = -1;

    /**
     * Constant for invalid trailer value.
     */
    public static final int TRAILER_SETTING_CURRENT_INVALID = -1;

    /**
     * Constant for invalid brand config number.
     */
    public static final int INVALID_BRAND_CONFIG_NUMBER = -1;

    /**
     * Constant for status bar.
     */
    public static final int STATUSBAR_SUPPORT = 500;

    /**
     * Constant for pop up title.
     */
    public static final String POPUP_TITLE = "dd_title";

    /**
     * Constant for pop content.
     */
    public static final String POPUP_CONTENT_DATA = "dd_content_data";

    /**
     * Constant for pop content.
     */
    public static final String POPUP_CONTENT = "dd_content";

    /**
     * Constant for Set Char Sequence Method name
     */
    public static final String SET_CHAR_SEQ_METHOD_NAME = "setText";

    /**
     * Constant for pop up title.
     */
    public static final String KEY_SAVE_PIN_NUMBER = "keysense_pin";

    /**
     * Constant for key sense time remaining
     */
    public static final String KEYSENSE_TIME_REMAINING = "keysense_remaining_time";

    /**
     * Constant for key sense lockout status
     */
    public static final String KEYSENSE_LOCKOUT_RUNNING_STATUS = "keysense_lockout_running_status";


    /**
     * Constant for rtc time
     */
    public static final String RTC_TIME_SAVED = "rtc_time_saved";

    /**
     * Constant for rtc time
     */
    public static final String IS_RTC_TIME_SAVED = "is_rtc_time_saved";

    /**
     * Constant for key sense time default vaule
     */
    public static final int TIME_REMAINING_DEF_VALUE = 0;


    /**
     * Constant for pop up title.
     */
    public static final String KEY_KEYSENSE_STATUS = "keysense_status";

    /**
     * Constant for two zeros value.
     */
    public static final String TWO_ZERO_STRING_VALUE = "00";

    /**
     * Constant for three zero value.
     */
    public static final String THREE_ZERO_STRING_VALUE = "000";

    /**
     * Constant for four zero value..
     */
    public static final String FOUR_ZERO_STRING_VALUE = "0000";

    /**
     * Constant for default value of Head light illumination on approach value.
     */
    public static final int DEFAULT_LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH_VALUE = 30;

    /**
     * Constant for zero index  .
     */
    public static final int ZERO_INDEX = 0;

    /**
     * Constant for first index .
     */
    public static final int FIRST_INDEX = 1;

    /**
     * Constant to define true value.
     */
    public static final boolean DEFAULT_BOOLEAN_TRUE = true;

    /**
     * Constant to define false value.
     */
    public static final boolean DEFAULT_BOOLEAN_FALSE = false;

    /**
     * Constant string for Apostrophe
     */
    public static final String CHAR_STRING_APOSTROPHE = "'";

    /**
     * Constant empty string
     */
    public static final String EMPTY_CHAR_STRING_APOSTROPHE = " ";

    /**
     * Drawable constant
     */
    public static final String EMPTY = "";
    /**
     * Drawable constant
     */
    public static final String IC_POPUP_SUCCESS = "ic_popup_notification_check";

    /**
     * Drawable constant
     */
    public static final String IC_POPUP_CLOSE = "ic_popup_notification_close";

    /**
     * Drawable constant
     */
    public static final String IC_POPUP_NOTIFICATION_ALERT = "ic_popup_notification_alert";

    /**
     * Drawable constant
     */
    public static final String IC_POPUP_COMFORT = "ic_comfort_background_primary_56";

    /**
     * Constant for invalid value.
     */
    public static final int INVALID_VALUE = 0;

    /**
     * Constant for battery reset.
     */
    public static final int BATTERY_RESET = 1;

    /**
     * Constant for forward slash.
     */
    public static final String FORWARD_SLASH = "/";

    /**
     * Constant for setting saved pop up timeout.
     */
    public static final int CLIMATE_IGNITION_ON_OFF_TIME = 5000;

    /**
     * Constant for Rear lock.
     */
    public static final int REAR_LOCK = 1;

    /**
     * Constant for Rear Unlock.
     */
    public static final int REAR_UNLOCK = 0;

    /**
     * Constant for Rear locked.
     */
    public static final int POPUP_FLAG_OFF = 0;

    /**
     * Constant for Rear locked.
     */
    public static final int POPUP_FLAG_ON = 1;
    /**
     * Constant for setting Target Tire Pressure Initial Value.
     */
    public static final int TARGET_TIRE_PRESSURE_INITIAL_VALUE = 50;


    public static final int PRNDL_DISP_P = 80;

    /**
     * Constant for Timeout of Notify Timer.
     */
    public static final int ACK_TIMEOUT = 5000;

    /**
     * Constant for Timeout of Notify Timer of connected profile.
     */
    public static final int CONNECTED_PROFILE_TIMEOUT = 2000;

    /**
     * Constant for Timeout of Notify Timer of connected profile telematic signal.
     */
    public static final int CONNECTED_PROFILE_TELEMATIC_TIMEOUT = 1500;

    /**
     * Constant to store changed settings map size.
     */
    public static final int CONNECTED_PROFILE_CHANGED_SETTINGS_MAP_SIZE_ONE = 1;

    /**
     * Constant for Timeout of Notify Timer.
     */
    public static final int ACK_TIMEOUT_CAMERA_WORKING_CONDITION = 400;

    /**
     * Constant for Response time of Timer.
     */
    public static final int RESPONSE_TIME = 750;

    /**
     * Constant to denote timer running status
     */
    public static final int TIMER_STOPPED = 0;
    public static final int TIMER_RUNNNING = 1;

    /**
     * Constant for Vehicle Speed Three mph.
     */
    public static final double VEHICLE_SPEED_THREE_MPH_TO_KMPH = 620.16;

    /**
     * Constant for Vehicle Speed Three mph.
     */
    public static final double VEHICLE_SPEED_THREE_MPH_TO_KMPH_DT25 = 48.28;

    /**
     * Constant used to denote trailer one
     */
    public static final String TRAILER_ONE = "trailer_one";

    /**
     * Constant used to denote trailer two
     */
    public static final String TRAILER_TWO = "trailer_two";

    /**
     * Constant used to denote trailer three
     */
    public static final String TRAILER_THREE = "trailer_three";

    /**
     * Constant used to denote trailer four
     */
    public static final String TRAILER_FOUR = "trailer_four";

    /**
     * Constant used to denote current trailer
     */
    public static final String CURRENT_TRAILER = "current_trailer";

    /**
     * Constant used to denote trailer name.
     */
    public static final String TRAILER_NAME = "trailer_name";

    /**
     * Constant used to denote current brake type
     */
    public static final String CURRENT_BRAKE_TYPE = "current_brake_type";


    /**
     * Constant for STFA initial tire pressure 15psi * factor.
     */
    public static final int TIRE_INFLATE_INITIAL_VALUE = 1035;
    /**
     * Constant ti hold the value of Blank String.
     */
    public static final String BLANK_STRING = "";

    /**
     * Constant value to trailer.
     */
    public static final int TRAILER_POPUP_CLOSE = 5;


    /**
     * Default constructor of VehicleServiceConstants.
     */
    private VehicleServiceConstants() {

    }

    /**
     * @brief constant for popup text
     */
    @StringDef({

        PopupConstant.POPUP_TITLE,
        PopupConstant.POPUP_CONTENT,
        PopupConstant.POPUP_CONTENT_COM,
        PopupConstant.POPUP_CONTENT_DATA,
        PopupConstant.RESET_APP_DRAWER_TITLE,
        PopupConstant.POPUP_RESET_APP_DRAWER_CONTENT,
        PopupConstant.RESTORE_APPS_TITLE,
        PopupConstant.RESTORE_APPS_CONTENT,
        PopupConstant.RESTORE_SETTING_DEFAULT_TITLE,
        PopupConstant.RESTORE_SETTING_DEFAULT_CONTENT,
        PopupConstant.CLEAR_PERSONAL_DATA_TITLE,
        PopupConstant.CLEAR_PERSONAL_DATA_CONTENT,
        PopupConstant.MODEM_RESET_TITLE,
        PopupConstant.MODEM_RESET_CONTENT,
        PopupConstant.BRAKE_SERVICE_TITLE,
        PopupConstant.BRAKE_SERVICE_CONTENT,
        PopupConstant.LANGUAGE_TITLE,
        PopupConstant.LANGUAGE_CONTENT,
        PopupConstant.SETTING_ERROR_TITLE,
        PopupConstant.SETTING_ERROR_CONTENT,
        PopupConstant.TRIP_ERROR_TITLE,
        PopupConstant.TRIP_ERROR_TITLE_SHORT_CLICK,
        PopupConstant.TRIPA_ERROR_CONTENT,
        PopupConstant.TRIPB_ERROR_CONTENT,
        PopupConstant.TRIP_ERROR_CONTENT_SHORT_CLICK,
        PopupConstant.HIGHWAY_ASSIST_TITLE,
        PopupConstant.HIGHWAY_ASSIST_CONTENT,
        PopupConstant.SEAT_BELT_PULL_TITLE,
        PopupConstant.SEAT_BELT_PULL_CONTENT,
        PopupConstant.IGN_OFF_POPUP_CONTENT,
        PopupConstant.BUTTON_OK,
        PopupConstant.BUTTON_YES,
        PopupConstant.BUTTON_NO,
        PopupConstant.BUTTON_CLOSE,
        PopupConstant.EPB_TEXT_SERVICE_MODE_ENABLE,
        PopupConstant.EPB_TEXT_SERVICE_MODE_ERR_PARK_NEUTRAL,
        PopupConstant.EPB_TEXT_SERVICE_MODE_ERR_MOTION,
        PopupConstant.EPB_TEXT_SERVICE_MODE_ERR_RELEASE_PARK_BRAKE,
        PopupConstant.EPB_TEXT_SERVICE_MODE_ERR_BRAKE_PRESSED,
        PopupConstant.EPB_TEXT_EXIT_ERR_VEHICLE_IN_MOTION,
        PopupConstant.EPB_TEXT_EXIT_ERR_ACTIVATE_PARK_BRAKE,
        PopupConstant.EPB_TEXT_EXIT_COMPLETE,
        PopupConstant.EPB_TEXT_SERVICE_MODE_PARK_BRAKE_RETRACTED,
        PopupConstant.EPB_TEXT_SERVICE_MODE_INITIALIZING,
        PopupConstant.EPB_TEXT_SERVICE_MODE_ERR_NO_REPONSE,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface PopupConstant {

        String POPUP_TITLE = "vf_service_dd_title";
        String POPUP_CONTENT = "vf_service_dd_content";
        String POPUP_CONTENT_COM = "media_text_popup_vehicle_in_motion_function";
        String POPUP_CONTENT_DATA = "vf_service_dd_content_data";
        String DD_POPUP_CONTENT = "media_text_popup_vehicle_in_motion_function";
        String RESET_APP_DRAWER_TITLE = "vf_service_reset_app_drawer_title";
        String POPUP_RESET_APP_DRAWER_CONTENT = "vf_service_reset_app_drawer_content";
        String RESTORE_APPS_TITLE = "vf_service_restore_apps_title";
        String RESTORE_APPS_CONTENT = "vf_service_restore_apps_content";
        String RESTORE_SETTING_DEFAULT_TITLE = "vf_service_restore_setting_default_title";
        String RESTORE_SETTING_DEFAULT_CONTENT = "vf_service_restore_setting_default_content";
        String CLEAR_PERSONAL_DATA_TITLE = "vf_service_clear_personal_data_title";
        String CLEAR_PERSONAL_DATA_CONTENT = "vf_service_clear_personal_data_content";
        String MODEM_RESET_TITLE = "vf_service_modem_reset_title";
        String MODEM_RESET_CONTENT = "vf_service_modem_reset_content";
        String BRAKE_SERVICE_TITLE = "vf_service_brake_service_title";
        String BRAKE_SERVICE_CONTENT = "vf_service_brake_service_content";
        String LANGUAGE_TITLE = "vf_service_language_title";
        String LANGUAGE_CONTENT = "vf_service_language_content";
        String SETTING_ERROR_TITLE = "vf_service_setting_error_title";
        String SETTING_ERROR_CONTENT = "vf_service_setting_error_content";
        String TRIP_ERROR_TITLE = "vf_service_trip_error_title";
        String TRIPA_ERROR_CONTENT = "vf_service_tripA_error_content";
        String TRIPB_ERROR_CONTENT = "vf_service_tripB_error_content";
        String TRIP_ERROR_TITLE_SHORT_CLICK = "vf_service_trip_error_short_click_title";
        String TRIP_ERROR_CONTENT_SHORT_CLICK = "vf_service_trip_error_short_click_content";
        String HIGHWAY_ASSIST_TITLE = "vf_service_highway_assist_title";
        String HIGHWAY_ASSIST_CONTENT = "vf_service_highway_assist_content";
        String SEAT_BELT_PULL_TITLE = "vf_service_seat_belt_pull_title";
        String SEAT_BELT_PULL_CONTENT = "vf_service_seat_belt_pull_content";
        String IGN_OFF_POPUP_CONTENT = "vf_service_popup_ign_off_title";
        String BUTTON_OK = "vf_service_button_string_ok";
        String BUTTON_YES = "vf_service_popup_button_yes";
        String BUTTON_NO = "vf_service_popup_button_no";
        String BUTTON_CLOSE = "vf_service_popup_button_close";
        String PROFILE_SETTING_CONFIRMATION = "vf_profile_setting_confirmation";
        String PROFILE_SETTING_CONFIRMATION_PREFIX = "vf_profile_setting_confirmation_prefix";
        String TIRE_PRESSURE_DELETE_CONFIRMATION_PREFIX = "vf_text_tire_pressure_delete_tire_pressure";
        String PROFILE_SETTING_CONFIRMATION_POSTFIX = "vf_profile_setting_confirmation_postfix";
        String SETTING_SAVED_CLOSE_TEXT = "phonebook_download_complete_close_text";
        String PROFILE_DEFAULT_ACCOUNT_NAME = "pa_default_account_name";
        String EPB_TEXT_SERVICE_MODE_ENABLE = "vf_text_epb_service_mode_enable";
        String EPB_TEXT_SERVICE_MODE_ERR_PARK_NEUTRAL = "vf_text_epb_service_mode_err_park_neutral";
        String EPB_TEXT_SERVICE_MODE_ERR_MOTION = "vf_text_epb_service_mode_err_motion";
        String EPB_TEXT_SERVICE_MODE_ERR_RELEASE_PARK_BRAKE = "vf_text_epb_service_mode_err_release_park_brake";
        String EPB_TEXT_SERVICE_MODE_ERR_BRAKE_PRESSED = "vf_text_epb_service_mode_err_brake_pressed";
        String EPB_TEXT_EXIT_ERR_VEHICLE_IN_MOTION = "vf_text_epb_service_mode_exit_err_motion";
        String EPB_TEXT_EXIT_ERR_ACTIVATE_PARK_BRAKE = "vf_text_epb_service_mode_exit_err_activate_park_brake";
        String EPB_TEXT_EXIT_COMPLETE = "vf_text_epb_service_mode_exit_complete";
        String EPB_TEXT_SERVICE_MODE_PARK_BRAKE_RETRACTED = "vf_text_epb_service_mode_park_brake_retracted";
        String EPB_TEXT_SERVICE_MODE_INITIALIZING = "vf_text_epb_service_mode_initializing";
        String EPB_TEXT_SERVICE_MODE_ERR_NO_REPONSE = "vf_text_epb_service_mode_err_no_response";
        String KEYSENSE_POPUP_TITLE = "vf_text_keysense_popup_title";
        String KEYSENSE_POPUP_OK = "vf_text_keysense_popup_ok";
        String KEYSENSE_POPUP_YES = "vf_text_keysense_popup_yes";
        String KEYSENSE_POPUP_CANCEL = "vf_text_keysense_popup_cancel";
        String KEYSENSE_POPUP_CONFIRM_MAIN_CONTENT = "vf_text_keysense_popup_confirm_content_1";
        String KEYSENSE_POPUP_CONFIRM_SUB_CONTENT = "vf_text_keysense_popup_confirm_content_2";
        String KEYSENSE_POPUP_CONFIRM_PIN_MAIN_CONTENT = "vf_text_keysense_popup_confirm_pin_content_1";
        String KEYSENSE_POPUP_CONFIRM_PIN_SUB_CONTENT = "vf_text_keysense_popup_confirm_pin_content_2";
        String KEYSENSE_POPUP_ERROR_PIN_MAIN_CONTENT = "vf_text_keysense_popup_error_pin_content_1";
        String KEYSENSE_POPUP_PIN_SAVE_CONTENT = "vf_text_keysense_popup_save_content";
        String KEYSENSE_POPUP_INCORRECT_PIN_MAIN_CONTENT = "vf_text_keysense_popup_incorrect_pin_content_1";
        String KEYSENSE_POPUP_INCORRECT_PIN_SUB_CONTENT = "vf_text_keysense_popup_incorrect_pin_content_2";
        String KEYSENSE_POPUP_INCORRECT_PIN_LOCK_MAIN_CONTENT = "vf_text_keysense_popup_incorrect_pin_locked_content_1";

        String ALTERNATE_REAR_ACTIVATION_TITLE = "cf_text_rear_comfort_activation_popup";
        String ALTERNATE_REAR_ACTIVATION_SUB_TITLE = "cf_text_rear_comfort_allow_turn_on_popup";
        String REAR_COMFORT_UNLOCK_POPUP_BTN_TEXT = "cf_text_unlock_button";
        String REAR_COMFORT_UNLOCK_POPUP_SUB_TITLE = "cf_text_rear_comfort_system_is_locked";
        String REAR_COMFORT_UNLOCK_POPUP_TITLE = "cf_text_rear_comfort_popup";
        String REAR_COMFORT_UNLOCK_POPUP_BTN_YES = "cf_text_yes_button";
        String BLIND_SPOT_ALERT_POPUP_CONTENT = "vf_blind_spot_alert_popup_content";

    }


    /**
     * @brief Proxy for vehicle settings features
     */
    @StringDef({

        VehicleProxy.CORNERING_LIGHT,
        VehicleProxy.GREETING_LIGHTS_MENU,
        VehicleProxy.AHBM_FEATURE_MENU,
        VehicleProxy.HALF_TORQUE_SENSIBILITY,
        VehicleProxy.SIDE_DISTANCE_WARNING,
        VehicleProxy.RAIN_SENSOR,
        VehicleProxy.ODO_UNITS_CHANGE,
        VehicleProxy.TYRE_PRESSURE_UNIT_MENU,
        VehicleProxy.EXTERNAL_TEMPERATURE_SENSOR,
        VehicleProxy.FUEL_TYPE,
        VehicleProxy.DRL_MENU_ENABLE,
        VehicleProxy.TWILIGHT_SENSOR,
        VehicleProxy.CAN_NODE_51,
        VehicleProxy.CAN_NODE_52,
        VehicleProxy.COUNTRY_CODE,
        VehicleProxy.COUNTRY_CODE_PNET,
        VehicleProxy.PASSIVE_ENTRY_MENU,
        VehicleProxy.REMOTE_DOOR_UNLOCK_MENU,
        VehicleProxy.SOUND_HORN_REMOTE_START_MENU,
        VehicleProxy.AUTO_CLOSE_MENU,
        VehicleProxy.HORN_CHIRP_MENU,
        VehicleProxy.AUTO_DOOR_UNLOCK_MENU,
        VehicleProxy.FLASH_LIGHT_WITH_LOCK_MENU,
        VehicleProxy.AMBIENT_LIGHTING_FUNCTION,
        VehicleProxy.SELEC_TERRAIN_THEME,
        VehicleProxy.SELEC_TRACK_THEME,
        VehicleProxy.DEFAULT_VALUE,
        VehicleProxy.BUILD_CONFIGURATION_2,
        VehicleProxy.CLUSTER_DISPLAY_TYPE,
        VehicleProxy.AMBIENT_DIMMER_SWITCH,
        VehicleProxy.HALF_HMI_SETTING,
        VehicleProxy.CAN_NODE_24,
        VehicleProxy.ADDITIONAL_LANGUAGES,
        VehicleProxy.MARKET_AREA,
        VehicleProxy.SWITCH_OFF_TIME,
        VehicleProxy.MODEL_YEAR,
        VehicleProxy.VEHICLE_LINE_CONFIGURATION,
        VehicleProxy.TEMPERATURE_DISPLAY,
        VehicleProxy.VEHICLE_MODEL,
        VehicleProxy.STOP_AND_START,
        VehicleProxy.DRIVER_SDIE,
        VehicleProxy.VC_LHD_RHD,
        VehicleProxy.HYBRID_TYPE,
        VehicleProxy.BLIND_SPOT_MONITORING,
        VehicleProxy.REMOTE_START,
        VehicleProxy.DUAL_REAR_WHEEL,
        VehicleProxy.DUAL_REAR_WHEEL_PNET,
        VehicleProxy.MAX_LOAD_PRESSURE_FRONT_TIRE,
        VehicleProxy.MAX_LOAD_PRESSURE_REAR_TIRE,
        VehicleProxy.PNET_PROXI_TEMPERATURE_DISPLAY,
        VehicleProxy.PNET_AUTO_ON_DRIVER_COMFORT,
        VehicleProxy.PNET_PROXI_TRAILER_TPM,
        VehicleProxy.CAN_ARCHITECTURE,
        VehicleProxy.PASSIVE_ENTRY_TYPES,
        VehicleProxy.PROXI_TRAILER_REVERSE_GUIDANCE
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface VehicleProxy {


        String DEFAULT_VALUE = "Not_Applicable";
        String CORNERING_LIGHT = "PROXI_CORNERING_LIGHT";
        String GREETING_LIGHTS_MENU = "PROXI_GREETING_LIGHTS_MENU";
        String HALF_TORQUE_SENSIBILITY = "PROXI_HALF_TORQUE_SENSIBILITY";
        String SIDE_DISTANCE_WARNING = "PROXI_SIDE_DISTANCE_WARNING";
        String RAIN_SENSOR = "PROXI_RAIN_SENSOR";
        String ODO_UNITS_CHANGE = "PROXI_ODO_UNITS_CHANGE";
        String TYRE_PRESSURE_UNIT_MENU = "PROXI_TYRE_PRESSURE_UNIT_MENU";
        String EXTERNAL_TEMPERATURE_SENSOR = "PROXI_EXTERNAL_TEMPERATURE_SENSOR";
        String FUEL_TYPE = "PROXI_FUEL_TYPE";
        String DRL_MENU_ENABLE = "PROXI_DRL_MENU_ENABLE";
        String TWILIGHT_SENSOR = "PROXI_TWILIGHT_SENSOR";
        String CAN_NODE_51 = "PROXI_CAN_NODE_51";
        String CAN_NODE_52 = "PROXI_CAN_NODE_52";
        String COUNTRY_CODE = "PROXI_COUNTRY_CODE";
        String PNET_COUNTRY_CODE = "PNET_PROXI_COUNTRY_CODE";
        String COUNTRY_CODE_PNET = "PNET_PROXI_DESTINATION";

        String PASSIVE_ENTRY_MENU = "PROXI_PASSIVE_ENTRY_MENU";
        String PASSIVE_ENTRY_TYPES = "PROXI_PASSIVE_ENTRY_TYPES";
        String REMOTE_DOOR_UNLOCK_MENU = "PROXI_REMOTE_DOOR_UNLOCK_MENU";
        String SOUND_HORN_REMOTE_START_MENU = "PROXI_SOUND_HORN_REMOTE_START_MENU";
        String AUTO_DOOR_UNLOCK_MENU = "PROXI_AUTO_DOOR_UNLOCK_MENU";
        String HORN_CHIRP_MENU = "PROXI_HORN_CHIRP_MENU";
        String AUTO_CLOSE_MENU = "PROXI_AUTO_CLOSE_MENU";
        String FLASH_LIGHT_WITH_LOCK_MENU = "PROXI_FLASH_LIGHT_WITH_LOCK_MENU";
        String AHBM_FEATURE_MENU = "PROXI_AHBM_FEATURE_MENU";
        String AMBIENT_LIGHTING_FUNCTION = "PROXI_AMBIENT_LIGHTING_FUNCTION";
        String AMBIENT_DIMMER_SWITCH = "PROXI_AMBIENT_DIMMER_SWITCH";
        String SELEC_TRACK_THEME = "PROXI_SELEC_TRACK_THEME";
        String SELEC_TERRAIN_THEME = "PROXI_SELEC_TERRAIN_THEME";
        String BUILD_CONFIGURATION_2 = "PROXI_BRAND_CONFIGURATION_2";
        String CLUSTER_DISPLAY_TYPE = "PROXI_CLUSTER_DISPLAY_TYPE";
        String HALF_HMI_SETTING = "PROXI_HALF_HMI_SETTING";
        String CAN_NODE_24 = "PROXI_CAN_NODE_24";
        String ADDITIONAL_LANGUAGES = "PROXI_ADDITIONAL_LANGUAGES";
        String MARKET_AREA = "PROXI_MARKET_AREA";
        String SWITCH_OFF_TIME = "PROXI_SWITCH_OFF_TIME";
        String MODEL_YEAR = "PROXI_MODEL_YEAR";
        String VEHICLE_LINE_CONFIGURATION = "PROXI_VEHICLE_LINE_CONFIGURATION";
        String PAM_CONFIGURATION = "PROXI_PAM_CONFIGURATION";
        String TEMPERATURE_DISPLAY = "PROXI_TEMPERATURE_DISPLAY";
        String DROWSY_DRIVER_ALERT = "PROXI_DRIVER_DROWSY_ALERT";
        String AUTO_VEH_HOLD_MENU = "PROXI_AUTO_VEH_HOLD_MENU";
        String VEHICLE_MODEL = "VEHICLE_MODEL";
        String AUTO_PARK_BRAKE = "PROXI_AUTO_PARK_BRAKE_MENU";

        String STOP_AND_START = "PROXI_STOP_AND_START";
        String DRIVER_SDIE = "PROXI_DRIVER_SIDE";
        String VC_LHD_RHD = "PNET_PROXI_LEFT_RIGHT_HAND_DRIVE";
        String HYBRID_TYPE = "PROXI_HYBRID_TYPE";
        String VC_HYBRIDTYPE = "PNET_PROXI_IDENTIFY_THE_KIND_OF_HYBRID_VEHICLE";
        String HEATED_SEAT_LEVEL = "PROXI_HEATED_SEAT_LEVELS";
        String STEERING_WHEEL_LEVEL = "PROXI_HEATED_STEERING_WHEEL_LEVELS";
        String BLIND_SPOT_MONITORING = "PROXI_BLIND_SPOT_MONITORING";
        String REMOTE_START = "PROXI_REMOTE_START";
        String TRAFFIC_SIGN_RECOGNITION_MENU = "PROXI_TRAFFIC_SIGN_RECOGNITION_MENU";
        String INTELLIGENT_SPEED_FUNCTION_MENU = "PROXI_INTELLIGENT_SPEED_FUNCTION_MENU";
        String PROXIMITY_WAKEUP = "PROXI_PROXIMITY_PE_WAKEUP";
        String REAR_VIEW_CAMERA = "PROXI_REAR_VIEW_CAMERA";
        String PROXI_SURROUND_VIEW_CAMERA = "PROXI_SURROUND_VIEW_CAMERA";
        String PROXI_CVPAM_PRESENCE = "PROXI_CVPAM_PRESENCE";
        String AUTO_FWD_FACING_CAMERA = "PROXI_FORWARD_FACING_CAMERA";
        String CAN_ARCHITECTURE = "CAN_ARCHI";
        String DUAL_REAR_WHEEL = "PROXI_DUAL_REAR_WHEELS_PRESENT";

        String DUAL_REAR_WHEEL_PNET = "PNET_PROXI_DUAL_REAR_WHEEL_DRW_VEHICLE_PRESENT";
        String MAX_LOAD_PRESSURE_FRONT_TIRE = "PNET_PROXI_MAX_LOAD_INFLATION_PRESSURE_FRONT_TIRE";
        String MAX_LOAD_PRESSURE_REAR_TIRE = "PNET_PROXI_MAX_LOAD_INFLATION_PRESSURE_REAR_TIRE";

        String PNET_PROXI_TEMPERATURE_DISPLAY = "PNET_PROXI_DISPLAY_OUTSIDE_TEMPERATURE_PRESENT";

        String PNET_AUTO_ON_DRIVER_COMFORT = "PNET_PROXI_AUTO_ON_DRIVER_COMFORT_CUSTOMER_SETTINGS_MENU";
        String PNET_PROXI_TRAILER_TPM = "PNET_PROXI_TRAILER_TPM";
        String PNET_PROXI_ITBM = "PNET_PROXI_ITBM";
        String PROXI_TRAILER_REVERSE_GUIDANCE = "PNET_PROXI_TRAILER_REVERSE_GUIDANCE";
    }

    /**
     * Id for AutoHighBeamEnable.
     */
    @IntDef({
        AutoHighBeamEnableId.NOT_ENABLE,
        AutoHighBeamEnableId.ENABLE
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface AutoHighBeamEnableId {
        int NOT_ENABLE = 0;
        int ENABLE = 1;
    }

    /**
     * Id for AmbientLightingLevel.
     */
    @IntDef({
        AmbientLightingLevelId.LEVEL_1,
        AmbientLightingLevelId.LEVEL_2,
        AmbientLightingLevelId.LEVEL_3,
        AmbientLightingLevelId.LEVEL_4,
        AmbientLightingLevelId.LEVEL_5,
        AmbientLightingLevelId.LEVEL_6,
        AmbientLightingLevelId.LEVEL_7,
        AmbientLightingLevelId.LEVEL_8,
        AmbientLightingLevelId.LEVEL_9,
        AmbientLightingLevelId.LEVEL_10,
        AmbientLightingLevelId.LEVEL_11,
        AmbientLightingLevelId.LEVEL_12,
        AmbientLightingLevelId.LEVEL_13,
        AmbientLightingLevelId.LEVEL_14,
        AmbientLightingLevelId.LEVEL_15,
        AmbientLightingLevelId.LEVEL_16
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface AmbientLightingLevelId {
        int LEVEL_1 = 0;
        int LEVEL_2 = 1;
        int LEVEL_3 = 2;
        int LEVEL_4 = 3;
        int LEVEL_5 = 4;
        int LEVEL_6 = 5;
        int LEVEL_7 = 6;
        int LEVEL_8 = 7;
        int LEVEL_9 = 8;
        int LEVEL_10 = 9;
        int LEVEL_11 = 10;
        int LEVEL_12 = 11;
        int LEVEL_13 = 12;
        int LEVEL_14 = 13;
        int LEVEL_15 = 14;
        int LEVEL_16 = 15;
    }


    /**
     * Id for BsdEnable.
     */
    @IntDef({
        BsdEnableId.NOT_ENABLE,
        BsdEnableId.ENABLE_LED,
        BsdEnableId.ENABLE_LED_CHIME
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface BsdEnableId {
        int NOT_ENABLE = 0;
        int ENABLE_LED = 1;
        int ENABLE_LED_CHIME = 2;
    }

    /**
     * Id for ConsumptionUnit.
     */
    @IntDef({
        ConsumptionUnitId.KM_PER_LITRE,
        ConsumptionUnitId.LITRES_PER_100KM,
        ConsumptionUnitId.MILES_PER_GALLON,
        ConsumptionUnitId.MILES_PER_GALLON_US,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface ConsumptionUnitId {
        int KM_PER_LITRE = 0;
        int LITRES_PER_100KM = 1;
        int MILES_PER_GALLON = 2;
        int MILES_PER_GALLON_US = 3;
    }

    /**
     * Id for ConsumptionUnitMpgValue.
     */
    @IntDef({
        ConsumptionUnitMpgValue.MILES_PER_GALLON_VALUE,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface ConsumptionUnitMpgValue {
        int MILES_PER_GALLON_VALUE = 0;
    }

    /**
     * Id for CorneringEnable.
     */
    @IntDef({
        CorneringEnableId.TRUE,
        CorneringEnableId.FALSE
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface CorneringEnableId {
        int TRUE = 0;
        int FALSE = 1;
    }

    /**
     * Id for rearCargoLight.
     */
    @IntDef({
        RearCargoLight.OFF,
        RearCargoLight.ON
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface RearCargoLight {
        int OFF = 0;
        int ON = 1;
    }

    /**
     * Id for Signature Lighting.
     */
    @IntDef({
            SignatureLighting.OFF,
            SignatureLighting.ON
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface SignatureLighting {
        int OFF = 0;
        int ON = 1;
    }

    /**
     * Id for CorneringEnable.
     */
    @IntDef({
        PamAlertMode.SOUND,
        PamAlertMode.SOUND_DISPLAY
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface PamAlertMode {
        int SOUND = 1;
        int SOUND_DISPLAY = 0;
    }

    /**
     * Id for CorneringEnable.
     */
    @IntDef({
        PamAlertModeWl.WARNING,
        PamAlertModeWl.WARNING_BRAKE
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface PamAlertModeWl {
        int WARNING = 1;
        int WARNING_BRAKE = 0;
    }

    /**
     * Id for Forward collision warning.
     */
    @IntDef({
        ForwardCollisionWarningId.OFF,
        ForwardCollisionWarningId.AUDIO_OR_BREAK,
        ForwardCollisionWarningId.AUDIO_AND_BREAK
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface ForwardCollisionWarningId {
        int OFF = 0;
        int AUDIO_OR_BREAK = 1;
        int AUDIO_AND_BREAK = 2;
    }

    /**
     * Id for Forward collision sensitivity.
     */
    @IntDef({
        ForwardCollisionSensitivityId.NEAR,
        ForwardCollisionSensitivityId.MED,
        ForwardCollisionSensitivityId.FAR
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface ForwardCollisionSensitivityId {
        int NEAR = 0;
        int MED = 1;
        int FAR = 2;
    }

    /**
     * Id for Forward collision sensitivity.
     */
    @IntDef({
        ForwardCollisionSensitivityRuId.NEAR,
        ForwardCollisionSensitivityRuId.FAR,
        ForwardCollisionSensitivityRuId.MED

    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface ForwardCollisionSensitivityRuId {
        int NEAR = 0;
        int FAR = 1;
        int MED = 2;
    }

    /**
     * Id for Forward collision warning
     */
    @IntDef({
        ForwardCollisionWarningRuId.OFF,
        ForwardCollisionWarningRuId.ON

    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface ForwardCollisionWarningRuId {
        int OFF = 0;
        int ON = 1;
    }

    /**
     * Id for Forward collision sensitivity.
     */
    @IntDef({
        PamAlertVolumeFrontId.LOW,
        PamAlertVolumeFrontId.MED,
        PamAlertVolumeFrontId.HIGH
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface PamAlertVolumeFrontId {
        int LOW = 2;
        int MED = 1;
        int HIGH = 0;
    }

    /**
     * Id for Forward collision sensitivity.
     */
    @IntDef({
        PamAlertVolumeRearId.LOW,
        PamAlertVolumeRearId.MED,
        PamAlertVolumeRearId.HIGH
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface PamAlertVolumeRearId {
        int LOW = 2;
        int MED = 1;
        int HIGH = 0;
    }

    /**
     * Id for DistanceUnit.
     */
    @IntDef({
        DistanceUnitId.KM,
        DistanceUnitId.MILES
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface DistanceUnitId {
        int KM = 0;
        int MILES = 1;
    }

    /**
     * Id for 500BEV SpeedUnit.
     */
    @IntDef({
        SpeedUnit500BevId.KPH,
        SpeedUnit500BevId.MPH
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SpeedUnit500BevId {
        int KPH = 0;
        int MPH = 1;
    }

    /**
     * Id for WL SpeedUnit.
     */
    @IntDef({
        SpeedUnitWlId.KPH,
        SpeedUnitWlId.MPH
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SpeedUnitWlId {
        int KPH = 0;
        int MPH = 1;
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
        int FUEL_KM_PER_KWH = 1413;
        int FUEL_KWH_PER_HUNDRED_KM = 1414;
        int FUEL_MILES_PER_KWH = 1415;
        int FUEL_KWH_PER_MILES = 1416;
        int FUEL_MPGE = 1417;
    }

    /**
     * Id for Ev Consumption Units.
     */
    @IntDef({
        PowerUnit.HP,
        PowerUnit.KW,
        PowerUnit.PS,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface PowerUnit {
        int HP = 0;
        int KW = 1;
        int PS = 2;
    }

    /**
     * Id for Ev Consumption Units.
     */
    @IntDef({
        PnetPowerUnit.KW,
        PnetPowerUnit.HP_UK,
        PnetPowerUnit.HP_US,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface PnetPowerUnit {
        int KW = 0;
        int HP_UK = 1;
        int HP_US = 2;
    }

    /**
     * Id for Adaptive front lights Enable.
     */
    @IntDef({
        AflEnableId.OFF,
        AflEnableId.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface AflEnableId {
        int OFF = 0;
        int ON = 1;
    }

    /**
     * Id for DrlEnable.
     */
    @IntDef({
        DrlEnableId.TRUE,
        DrlEnableId.FALSE
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface DrlEnableId {
        int TRUE = 0;
        int FALSE = 1;
    }

    /**
     * Id for DrlEnable for PNet.
     */
    @IntDef({
        DrlEnableIdPNet.OFF,
        DrlEnableIdPNet.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface DrlEnableIdPNet {
        int OFF = 1;
        int ON = 0;
    }

    /**
     * Id for ProximityWakeUpEnable.
     */
    @IntDef({
        ProximityWakeUpEnableId.TRUE,
        ProximityWakeUpEnableId.FALSE
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface ProximityWakeUpEnableId {
        int FALSE = 0;
        int TRUE = 1;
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
     * Id for StfaSysEnabledFault.
     */
    @IntDef({
        StfaSysEnabledFault.ABSENT,
        StfaSysEnabledFault.PRESENT
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface StfaSysEnabledFault {
        int ABSENT = 0;
        int PRESENT = 1;
    }

    /**
     * Id for ExternalLightSensorLevel.
     */
    @IntDef({
        ExternalLightSensorLevelId.LEVEL_3,
        ExternalLightSensorLevelId.LEVEL_2,
        ExternalLightSensorLevelId.LEVEL_1,
        ExternalLightSensorLevelId.LEVEL_0
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface ExternalLightSensorLevelId {
        int LEVEL_3 = 0;
        int LEVEL_2 = 1;
        int LEVEL_1 = 2;
        int LEVEL_0 = 3;
    }

    /**
     * Id for GreetingLightsEnable.
     */
    @IntDef({
        GreetingLightsEnableId.TRUE,
        GreetingLightsEnableId.FALSE
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface GreetingLightsEnableId {
        int TRUE = 0;
        int FALSE = 1;
    }

    /**
     * Id for GreetingLightsLevel.
     */
    @IntDef({
        GreetingLightsLevelId.LEVEL_0,
        GreetingLightsLevelId.LEVEL_30,
        GreetingLightsLevelId.LEVEL_60,
        GreetingLightsLevelId.LEVEL_90,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface GreetingLightsLevelId {
        int LEVEL_0 = 0;
        int LEVEL_30 = 1;
        int LEVEL_60 = 2;
        int LEVEL_90 = 3;
    }

    /**
     * Id for PassiveEntry.
     */
    @IntDef({
        PassiveEntryId.ON,
        PassiveEntryId.OFF
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface PassiveEntryId {
        int ON = 0;
        int OFF = 1;
    }

    /**
     * Id for PNet PassiveEntry.
     */
    @IntDef({
        PassiveEntryIdPNet.OFF,
        PassiveEntryIdPNet.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface PassiveEntryIdPNet {
        int OFF = 1;
        int ON = 0;
    }

    /**
     * Id for PassiveEntryUnlock.
     */
    @IntDef({
        PassiveEntryUnlockId.DRIVER,
        PassiveEntryUnlockId.ALL
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface PassiveEntryUnlockId {
        int DRIVER = 0;
        int ALL = 1;
    }

    /**
     * Id for PassiveEntrySelection.
     */
    @IntDef({
        PassiveEntrySelection.OFF,
        PassiveEntrySelection.APPROACH_DOOR,
        PassiveEntrySelection.ALL_DOORS
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface PassiveEntrySelection {
        int OFF = 0;
        int APPROACH_DOOR = 1;
        int ALL_DOORS = 2;
    }

    /**
     * Id for HeadlightWithWipers.
     */
    @IntDef({
        HeadlightWithWipers.OFF,
        HeadlightWithWipers.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface HeadlightWithWipers {
        int OFF = 0;
        int ON = 1;
    }


    /**
     * Id for KeySenseFuelPopup.
     */
    @IntDef({
        KeySenseFuelPopup.OFF,
        KeySenseFuelPopup.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface KeySenseFuelPopup {
        byte OFF = 0x00;
        byte ON = 0x01;
    }

    /**
     * Id for KeySenseEarlyFuelWarning.
     */
    @IntDef({
        KeySenseEarlyFuelWarning.OFF,
        KeySenseEarlyFuelWarning.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface KeySenseEarlyFuelWarning {
        byte OFF = 0x00;
        byte ON = 0x01;
    }

    /**
     * Id for Sound Horn lock unlock.
     */
    @IntDef({
        SoundHornLockUnlockId.ON,
        SoundHornLockUnlockId.OFF
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SoundHornLockUnlockId {
        int ON = 1;
        int OFF = 0;
    }

    /**
     * Id for Geolocation.
     */
    @IntDef({
        Geolocation.ON,
        Geolocation.OFF
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface Geolocation {
        int ON = 1;
        int OFF = 0;
    }

    /**
     * Id for Speed.
     */
    @IntDef({
        SpeedId.KPH,
        SpeedId.MPH
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SpeedId {
        int KPH = 0;
        int MPH = 1;
    }

    /**
     * Id for RainSensorLevel.
     */
    @IntDef({
        RainSensorLevelId.NOT_ENABLE,
        RainSensorLevelId.ENABLE
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface RainSensorLevelId {
        int NOT_ENABLE = 0;
        int ENABLE = 1;
        int MANUAL = 2;
        int AUTO_1 = 3;
        int AUTO_2 = 4;
    }

    /**
     * Constant for RainSensorSensibility.
     */
    @IntDef({
        RainSensorSensibilityId.MANUAL,
        RainSensorSensibilityId.AUTO_1,
        RainSensorSensibilityId.AUTO_2,
    })
    public @interface RainSensorSensibilityId {
        int MANUAL = 0;
        int AUTO_1 = 1;
        int AUTO_2 = 2;
    }

    /**
     * Id for RemoteDoorUnlock.
     */
    @IntDef({
        RemoteDoorUnlockId.DRIVER,
        RemoteDoorUnlockId.ALL
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface RemoteDoorUnlockId {
        int DRIVER = 0;
        int ALL = 1;
    }

    /**
     * Id for ResetTripA.
     */
    @IntDef({
        ResetTripAId.NOT_ACTIVE,
        ResetTripAId.ACTIVE
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface ResetTripAId {
        int NOT_ACTIVE = 0;
        int ACTIVE = 1;
    }

    /**
     * Id for ResetTripB.
     */
    @IntDef({
        ResetTripBId.NOT_ACTIVE,
        ResetTripBId.ACTIVE
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface ResetTripBId {
        int NOT_ACTIVE = 0;
        int ACTIVE = 1;
    }

    /**
     * Id for Sdw.
     */
    @IntDef({
        SdwId.OFF,
        SdwId.SOUND,
        SdwId.SOUND_DSPLAY
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SdwId {
        int OFF = 0;
        int SOUND = 1;
        int SOUND_DSPLAY = 2;
    }

    /**
     * Id for SdwChimeVolume.
     */
    @IntDef({
        SdwChimeVolumeId.LOW,
        SdwChimeVolumeId.MEDIUM,
        SdwChimeVolumeId.HIGH
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SdwChimeVolumeId {
        int LOW = 0;
        int MEDIUM = 1;
        int HIGH = 2;
    }

    /**
     * Id for SoundHornLock.
     */
    @IntDef({
        SoundHornLockId.OFF,
        SoundHornLockId.FIRST_PRESS,
        SoundHornLockId.SECOND_PRESS
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SoundHornLockId {
        int OFF = 0;
        int FIRST_PRESS = 1;
        int SECOND_PRESS = 2;
    }

    /**
     * Id for SoundHornRemoteStart.
     */
    @IntDef({
        SoundHornRemoteStartId.ON,
        SoundHornRemoteStartId.OFF
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SoundHornRemoteStartId {
        int ON = 0;
        int OFF = 1;
    }

    /**
     * Id for SoundHornRemoteStart in PNet.
     */
    @IntDef({
        SoundHornRemoteStartIdPNet.OFF,
        SoundHornRemoteStartIdPNet.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SoundHornRemoteStartIdPNet {
        int OFF = 1;
        int ON = 0;
    }

    /**
     * Id for SpeedLockDoorEnable.
     */
    @IntDef({
        SpeedLockDoorEnableId.NOT_ENABLE,
        SpeedLockDoorEnableId.ENABLE
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SpeedLockDoorEnableId {
        int NOT_ENABLE = 0;
        int ENABLE = 1;
    }

    /**
     * Id for TemperatureUnit.
     */
    @IntDef({
        TemperatureUnitId.CELSIUS,
        TemperatureUnitId.FAHRENHEIT
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface TemperatureUnitId {
        int CELSIUS = 0;
        int FAHRENHEIT = 1;
    }

    /**
     * Id for AutoUnlockDoorExit.
     */
    @IntDef({
        AutoUnlockDoorExitId.NOT_ENABLE,
        AutoUnlockDoorExitId.ENABLE
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface AutoUnlockDoorExitId {
        int NOT_ENABLE = 0;
        int ENABLE = 1;
    }

    /**
     * Id for FlashLightWithSlidingDoor.
     */
    @IntDef({
        FlashLightWithSlidingDoor.OFF,
        FlashLightWithSlidingDoor.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface FlashLightWithSlidingDoor {
        int OFF = 0;
        int ON = 1;
    }

    /**
     * Id for FlashLightWLock.
     */
    @IntDef({
        FlashLightWLockId.OFF,
        FlashLightWLockId.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface FlashLightWLockId {
        int OFF = 0;
        int ON = 1;
    }

    /**
     * Id for HeadlightsOffDelay.
     */
    @IntDef({
        HeadlightsOffDelayId.ZERO_SEC,
        HeadlightsOffDelayId.THIRTY_SEC,
        HeadlightsOffDelayId.SIXTY_SEC,
        HeadlightsOffDelayId.NINTY_SEC
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface HeadlightsOffDelayId {
        int ZERO_SEC = 0;
        int THIRTY_SEC = 30;
        int SIXTY_SEC = 60;
        int NINTY_SEC = 90;
    }

    /**
     * Id for HeadlightsOffDelay.
     */
    @IntDef({
        HeadlightIllumination.ZERO_SEC,
        HeadlightIllumination.THIRTY_SEC,
        HeadlightIllumination.SIXTY_SEC,
        HeadlightIllumination.NINTY_SEC
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface HeadlightIllumination {
        int ZERO_SEC = 0;
        int THIRTY_SEC = 30;
        int SIXTY_SEC = 60;
        int NINTY_SEC = 90;
    }

    /**
     * Id for GreetingLightLevelId.
     */
    @IntDef({
        GreetingLightLevelId.ZERO_SEC,
        GreetingLightLevelId.THIRTY_SEC,
        GreetingLightLevelId.SIXTY_SEC,
        GreetingLightLevelId.NINTY_SEC
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface GreetingLightLevelId {
        int ZERO_SEC = 0;
        int THIRTY_SEC = 30;
        int SIXTY_SEC = 60;
        int NINTY_SEC = 90;
    }


    /**
     * Id for LdwIntensity.
     */
    @IntDef({
        LdwIntensityId.LOW,
        LdwIntensityId.MEDIUM,
        LdwIntensityId.HIGH
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface LdwIntensityId {
        int LOW = 0;
        int MEDIUM = 1;
        int HIGH = 2;
    }

    /**
     * Id for LdwSensibility.
     */
    @IntDef({
        LdwSensibilityId.EARLY,
        LdwSensibilityId.MEDIUM,
        LdwSensibilityId.LATE
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface LdwSensibilityId {
        int EARLY = 0;
        int MEDIUM = 1;
        int LATE = 2;
    }

    /**
     * Id for TyrePressureUnit.
     */
    @IntDef({
        TyrePressureUnitId.KPA,
        TyrePressureUnitId.PSI,
        TyrePressureUnitId.BAR
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface TyrePressureUnitId {
        int KPA = 0;
        int PSI = 1;
        int BAR = 2;
    }

    /**
     * Id for TyrePressureUnit.
     */
    @IntDef({
        PressureUnitId.KPA,
        PressureUnitId.BAR,
        PressureUnitId.PSI
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface PressureUnitId {
        int BAR = 2;
        int KPA = 1;
        int PSI = 0;
    }

    /**
     * Id for Torque Unit.
     */
    @IntDef({
        TorqueUnit.NM,
        TorqueUnit.LB_FT,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface TorqueUnit {
        int NM = 0;
        int LB_FT = 1;
    }

    /**
     * Id for Active ParkSense Mode.
     */
    @IntDef({
            ActiveParkSenseMode.FULL_AUTO,
            ActiveParkSenseMode.STEERING_ONLY
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface ActiveParkSenseMode {
        int FULL_AUTO = 0;
        int STEERING_ONLY = 1;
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
        int ITALIAN = 0;
        int DEUTSCH = 1;
        int ENGLISH = 2;
        int ESPANOL = 3;
        int FRANCAIS = 4;
        int PORTUGUES = 5;
        int POLISH = 6;
        int DUTCH = 7;
        int BRAZILIAN = 8;
        int TURKISH = 9;
        int MEXICAN = 10;
        int ENGLISH_US = 11;
        int CANADIAN = 12;
        int RUSSIAN = 13;
        int CHINESE = 14;
        int JAPANESE = 15;
        int KOREAN = 16;
        int ARABIC = 17;
        int CZECH = 18;
        int SLOVAK = 19;
        int HUNGARIAN = 20;
    }

    /**
     * Popup confirmation tone types.
     */
    public @interface ConfirmationTones {
        int CONFIRMATION_TONE_ZERO = 0;
        int CONFIRMATION_TONE_ONE = 1;
        int CONFIRMATION_TONE_TWO = 2;
    }

    /*
     * Id for Hour Mode.
     */
    @IntDef({
        HourModeId.HOUR_24,
        HourModeId.HOUR_12
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface HourModeId {
        int HOUR_24 = 1;
        int HOUR_12 = 0;
    }


    /**
     * Popup types.
     */
    @IntDef({
        PopupType.BASIC_POPUP,
        PopupType.THREE_BUTTON_POPUP,
        PopupType.IGN_OFF_POPUP,
        PopupType.TWO_BUTTON_POPUP,
        PopupType.INFORMATION_POPUP,
        PopupType.INFORMATION_POPUP_WITH_CLOSE,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface PopupType {
        int BASIC_POPUP = 0;
        int THREE_BUTTON_POPUP = 1;
        int IGN_OFF_POPUP = 2;
        int TWO_BUTTON_POPUP = 3;
        int INFORMATION_POPUP = 4;
        int INFORMATION_POPUP_WITH_CLOSE = 5;
        int INFORMATION_POPUP_WITH_PROGRESS = 6;
        int TWO_BUTTON_POPUP_WITH_TWO_MESSAGES = 7;
        int KEYPAD_POPUP = 8;
    }


    /*
     * Id for AudioAutoOnRadio.
     */
    @IntDef({
        AudioAutoOnRadioId.RECALL,
        AudioAutoOnRadioId.NOT_ACTIVE,
        AudioAutoOnRadioId.ACTIVE,

    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface AudioAutoOnRadioId {
        int RECALL = 0;
        int NOT_ACTIVE = 1;
        int ACTIVE = 2;
    }

    /**
     * Id for RadioOffWithDoor.
     */
    @IntDef({
        RadioOffWithDoorId.OFF,
        RadioOffWithDoorId.ON,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface RadioOffWithDoorId {
        int OFF = 0;
        int ON = 1;
    }

    /**
     * Id for PopUp.
     */
    @IntDef({
        PopUpId.INVALID,
        PopUpId.TRIP_A_RESET_FAILURE,
        PopUpId.TRIP_B_RESET_FAILURE,
        PopUpId.VALIDATION_POPUPS_SEAT_BELT,
        PopUpId.LANGUAGE,
        PopUpId.SETTINGS_FAILURE,
        PopUpId.SETTINGS_FAILURE_ACK,
        PopUpId.BRAKE_SERVICE,
        PopUpId.IGN_OFF,
        PopUpId.CANCELABLE_IGN_OFF,
        PopUpId.VALIDATION_POPUPS_STEERING_WHEEL,
        PopUpId.VALIDATION_POPUPS_BRAKE,
        PopUpId.SETTING_SAVED_POPUP,
        PopUpId.POPUP_EPB_SERVICE_MODE_ERR_VEHICLE_PARK_NEUTRAL,
        PopUpId.POPUP_EPB_SERVICE_MODE_ERR_VEHICLE_IN_MOTION,
        PopUpId.POPUP_EPB_SERVICE_MODE_ERR_RELEASE_PARK_BRAKE,
        PopUpId.POPUP_EPB_SERVICE_MODE_ERR_VEHICLE_BRAKE_PRESSED,
        PopUpId.POPUP_EPB_EXIT_SERVICE_MODE_ERR_VEHICLE_IN_MOTION,
        PopUpId.POPUP_EPB_EXIT_SERVICE_MODE_ACTIVATE_PARK_BRAKE,
        PopUpId.POPUP_EPB_EXIT_SERVICE_MODE_COMPLETE,
        PopUpId.POPUP_EPB_SERVICE_MODE_PARK_BRAKE_RETRACTED,
        PopUpId.POPUP_EPB_SERVICE_MODE_INITIALIZING,
        PopUpId.POPUP_EPB_SERVICE_MODE_ENABLE,
        PopUpId.POPUP_EPB_SERVICE_MODE_ERR_NO_RESPONSE,
        PopUpId.CLIMATE_TEMP_POPUP,
        PopUpId.CLIMATE_OFF_POPUP,
        PopUpId.CLIMATE_AUTO_POPUP,
        PopUpId.TIRE_PRESSURE_DELETE_POPUP,
        PopUpId.SAFETY_ASSISTANCE,
        PopUpId.TRAILER_TIRE_PRESSURE_DRIVER_DISTRACTION,
        PopUpId.POPUP_DRIVER_DISTRACTION,
        PopUpId.SETUP_ALL_TIRE_PRESSURE_DELETE_POPUP,
        PopUpId.SHORTCUT_DD_POPUP,
        PopUpId.BLIND_SPOT_ALERT_POPUP


    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface PopUpId {
        int INVALID = -1;
        int TRIP_A_RESET_FAILURE = 0;
        int TRIP_B_RESET_FAILURE = 1;
        int VALIDATION_POPUPS_SEAT_BELT = 2;
        int LANGUAGE = 4;
        int SETTINGS_FAILURE = 3;
        int SETTINGS_FAILURE_ACK = 5;
        int BRAKE_SERVICE = 6;
        int IGN_OFF = 7;
        int CANCELABLE_IGN_OFF = 8;
        int VALIDATION_POPUPS_STEERING_WHEEL = 9;
        int VALIDATION_POPUPS_BRAKE = 10;
        int SETTING_SAVED_POPUP = 11;
        int POPUP_EPB_SERVICE_MODE_ERR_VEHICLE_PARK_NEUTRAL = 12;
        int POPUP_EPB_SERVICE_MODE_ERR_VEHICLE_IN_MOTION = 13;
        int POPUP_EPB_SERVICE_MODE_ERR_RELEASE_PARK_BRAKE = 14;
        int POPUP_EPB_SERVICE_MODE_ERR_VEHICLE_BRAKE_PRESSED = 15;
        int POPUP_EPB_EXIT_SERVICE_MODE_ERR_VEHICLE_IN_MOTION = 16;
        int POPUP_EPB_EXIT_SERVICE_MODE_ACTIVATE_PARK_BRAKE = 17;
        int POPUP_EPB_EXIT_SERVICE_MODE_COMPLETE = 18;
        int POPUP_EPB_SERVICE_MODE_PARK_BRAKE_RETRACTED = 19;
        int POPUP_EPB_SERVICE_MODE_INITIALIZING = 20;
        int POPUP_EPB_SERVICE_MODE_ENABLE = 21;
        int POPUP_EPB_SERVICE_MODE_ERR_NO_RESPONSE = 22;
        int CLIMATE_TEMP_POPUP = 23;
        int CLIMATE_OFF_POPUP = 24;
        int CLIMATE_AUTO_POPUP = 25;
        int SAFETY_ASSISTANCE = 26;
        int ALTERNATE_REAR_COMFORT_ACTIVATION = 27;
        int REAR_COMFORT_UNLOCK = 28;
        int REAR_COMFORT_MODE_POPUP = 29;
        int DRIVER_DISTRACTION_COMFORT_POPUP = 30;
        int TRIP_RESET_SHORT_CLICK_POPUP = 35;
        int TIRE_PRESSURE_DELETE_POPUP = 27;
        int TRAILER_TIRE_PRESSURE_DRIVER_DISTRACTION = 28;
        int CONFIRM_KEYSENSE_POPUP = 29;
        int POPUP_KEYSENSE_PIN_SETUP = 30;
        int POPUP_CONFIRM_PIN_SETUP = 31;
        int POPUP_REJECT_PIN_SETUP = 32;
        int POPUP_SAVE_PIN = 33;
        int POPUP_KEYSENSE_INCORRECT_PIN = 34;
        int POPUP_KEYSENSE_PIN_BLOCKED = 35;
        int POPUP_DRIVER_DISTRACTION = 36;
        int POPUP_KEYSENSE = 41;
        int SETUP_ALL_TIRE_PRESSURE_DELETE_POPUP = 42;
        int SHORTCUT_DD_POPUP = 43;
        int BLIND_SPOT_ALERT_POPUP = 44;
    }

    /**
     * Popup priority constant
     */
    @IntDef({
        PopupPriority.PRIORITY_ONE,
        PopupPriority.PRIORITY_TWO,
        PopupPriority.PRIORITY_THREE,
        PopupPriority.PRIORITY_FOUR,
        PopupPriority.PRIORITY_FIVE,
        PopupPriority.PRIORITY_SIX,
        PopupPriority.PRIORITY_SEVEN,
        PopupPriority.PRIORITY_EIGHT,
        PopupPriority.PRIORITY_NINE
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface PopupPriority {
        int PRIORITY_ONE = 1;
        int PRIORITY_TWO = 2;
        int PRIORITY_THREE = 3;
        int PRIORITY_FOUR = 4;
        int PRIORITY_FIVE = 5;
        int PRIORITY_SIX = 6;
        int PRIORITY_SEVEN = 7;
        int PRIORITY_EIGHT = 8;
        int PRIORITY_NINE = 9;
    }

    /**
     * Id for RadioOffDelay.
     */
    @IntDef({
        RadioOffDelayId.ZERO_MIN,
        RadioOffDelayId.TWENTY_MIN,
        RadioOffDelayId.SIXTY_MIN,
        RadioOffDelayId.ONE_EIGHTY_MIN,
        RadioOffDelayId.FOURTY_FIVE_SEC,
        RadioOffDelayId.FIVE_MIN,
        RadioOffDelayId.TEN_MIN
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface RadioOffDelayId {
        int ZERO_MIN = 0;
        int TWENTY_MIN = 1200;
        int SIXTY_MIN = 3600;
        int ONE_EIGHTY_MIN = 10800;
        int FOURTY_FIVE_SEC = 45;
        int FIVE_MIN = 300;
        int TEN_MIN = 600;
    }

    /**
     *  Id for RadioOffDelay.
     */
    @IntDef({
        ProxiSwitchOffTime.TWENTY_MIN,
        ProxiSwitchOffTime.SIXTY_MIN,
        ProxiSwitchOffTime.ONE_EIGHTY_MIN,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface ProxiSwitchOffTime {
        int TWENTY_MIN = 0;
        int SIXTY_MIN = 1;
        int ONE_EIGHTY_MIN = 2;
    }


    /*
     * Id for Dynamic Grid.
     */
    @IntDef({
        DynamicGridId.ON,
        DynamicGridId.OFF
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface DynamicGridId {
        int ON = 1;
        int OFF = 0;
    }

    /**
     * Id for Auto Park Brake.
     */
    @IntDef({
        AutoParkBrake.ON,
        AutoParkBrake.OFF
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface AutoParkBrake {
        int ON = 0;
        int OFF = 1;
    }

    /**
     * Id for Auto Park Brake PNet.
     */
    @IntDef({
        AutoParkBrakePNet.OFF,
        AutoParkBrakePNet.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface AutoParkBrakePNet {
        int OFF = 1;
        int ON = 0;
    }

    /**
     * Id for EPB Service.
     */
    @IntDef({
        EpbServiceMode.ON,
        EpbServiceMode.OFF
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface EpbServiceMode {
        int ON = 1;
        int OFF = 0;
    }

    /**
     * Id for Traffic sign assist.
     */
    @IntDef({
        TrafficSignAssistId.OFF,
        TrafficSignAssistId.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface TrafficSignAssistId {
        int OFF = 0;
        int ON = 1;
    }

    /*
     * Id for Auto on comfort.
     */
    @IntDef({
        AutoOnComfortId.OFF,
        AutoOnComfortId.REMOTE_START,
        AutoOnComfortId.REMOTE_NORMAL_START,
        AutoOnComfortId.NORMAL_START
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface AutoOnComfortId {
        int OFF = 0;
        int REMOTE_START = 1;
        int REMOTE_NORMAL_START = 2;
        int NORMAL_START = 3;
    }

    /*
     * Id for Third row  power lock.
     */
    @IntDef({
        ThirdRowPowerLockoutId.OFF,
        ThirdRowPowerLockoutId.LOCK_ON_IGN,
        ThirdRowPowerLockoutId.ALWAYS_LOCKED
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface ThirdRowPowerLockoutId {
        int OFF = 0;
        int LOCK_ON_IGN = 1;
        int ALWAYS_LOCKED = 2;
    }


    /*
     * Id for Auto on comfort in PNet.
     */
    @IntDef({
        AutoOnComfortIdPNet.OFF,
        AutoOnComfortIdPNet.REMOTE_START,
        AutoOnComfortIdPNet.REMOTE_NORMAL_START
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface AutoOnComfortIdPNet {
        int REMOTE_NORMAL_START = 0;
        int REMOTE_START = 1;
        int OFF = 2;
    }

    /*
     * Id for Easy exit driver.
     */
    @IntDef({
        EasyExitDriver.OFF,
        EasyExitDriver.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface EasyExitDriver {
        int OFF = 0;
        int ON = 1;
    }

    public @interface VehiclePwrNotifyConstants {
        int APP_START = 0;
        int APP_RESTART = 1;
        int APP_STOP = 2;
        int APP_RESUME = 4;
    }

    /**
     * Id for SoundHorn.
     */
    @IntDef({
        SoundHorn.OFF,
        SoundHorn.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SoundHorn {
        int OFF = 0;
        int ON = 1;
    }

    /**
     * Id for Hands Free Power Sliding Door.
     */
    @IntDef({
        HandsFreePowerSlidingDoor.OFF,
        HandsFreePowerSlidingDoor.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface HandsFreePowerSlidingDoor {
        int OFF = 0;
        int ON = 1;
    }

    /**
     * Id for Sliding Door Alert.
     */
    @IntDef({
        SlidingDoorAlert.OFF,
        SlidingDoorAlert.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SlidingDoorAlert {
        int OFF = 0;
        int ON = 1;
    }

    /**
     * Id for Hands free lift gate.
     */
    @IntDef({
        HandsFreeLiftGate.OFF,
        HandsFreeLiftGate.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface HandsFreeLiftGate {
        int OFF = 0;
        int ON = 1;
    }

    /**
     * Id for power lift gate alert.
     */
    @IntDef({
        PowerLiftGateAlert.OFF,
        PowerLiftGateAlert.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface PowerLiftGateAlert {
        int OFF = 0;
        int ON = 1;
    }

    /**
     * Id for Target battery level.
     */
    @IntDef({
        TargetBatteryLevel.FORTY,
        TargetBatteryLevel.SIXTY,
        TargetBatteryLevel.EIGHTY
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface TargetBatteryLevel {
        int FORTY = 40;
        int SIXTY = 60;
        int EIGHTY = 80;
    }

    /**
     * Id for Drowsy Alert.
     */
    @IntDef({
        DrowsyAlert.OFF,
        DrowsyAlert.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface DrowsyAlert {
        int OFF = 0;
        int ON = 1;
    }

    /**
     * Id for Paddle  Shifter.
     */
    @IntDef({
        PaddleShifter.OFF,
        PaddleShifter.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface PaddleShifter {
        int OFF = 0;
        int ON = 1;
    }

    /**
     * Id for Power Side Step.
     */
    @IntDef({
        PowerSideStep.AUTO,
        PowerSideStep.STORE
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface PowerSideStep {
        int AUTO = 1;
        int STORE = 0;
    }

    /**
     * Id for Hill Start.
     */
    @IntDef({
        HillStart.OFF,
        HillStart.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface HillStart {
        int OFF = 0;
        int ON = 1;
    }

    /**
     * Id for Steering  Wheel.
     */
    @IntDef({
        SteeringWheel.OFF,
        SteeringWheel.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SteeringWheel {
        int OFF = 0;
        int ON = 1;
    }

    /**
     * Id for Steering Feel.
     */
    @IntDef({
        SteeringFeel.NORMAL,
        SteeringFeel.SPORT,
        SteeringFeel.COMFORT
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SteeringFeel {
        int NORMAL = 0;
        int SPORT = 1;
        int COMFORT = 2;
    }


    /**
     * Id for Auto Hold.
     */
    @IntDef({
        AutoHold.OFF,
        AutoHold.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface AutoHold {
        int OFF = 0;
        int ON = 1;
    }

    /**
     * Id for Tire Fill Assist.
     */
    @IntDef({
        TireFillAssist.OFF,
        TireFillAssist.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface TireFillAssist {
        int OFF = 0;
        int ON = 1;
    }

    /**
     * Id for Power Level.
     */
    @IntDef({
        PowerLevel.LEVEL_ONE,
        PowerLevel.LEVEL_TWO,
        PowerLevel.LEVEL_THREE,
        PowerLevel.LEVEL_FOUR,
        PowerLevel.LEVEL_FIVE
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface PowerLevel {
        int LEVEL_ONE = 1380;
        int LEVEL_TWO = 1381;
        int LEVEL_THREE = 1382;
        int LEVEL_FOUR = 1383;
        int LEVEL_FIVE = 1384;
    }

    /**
     * Id for Tilt Mirror in reverse.
     */
    @IntDef({
        TiltMirrorReverse.OFF,
        TiltMirrorReverse.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface TiltMirrorReverse {
        int OFF = 0;
        int ON = 1;
    }

    /**
     * Id for Tilt Mirror in reverse.
     */
    @IntDef({
        AutoFoldMirror.OFF,
        AutoFoldMirror.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface AutoFoldMirror {
        int OFF = 0;
        int ON = 1;
    }

    /**
     * Id for Autofold mirror in JEEP COMPASS
     */
    @IntDef({
        AutoFoldMirrorJCompass.MANUAL,
        AutoFoldMirrorJCompass.SEMI_AUTOMATED,
        AutoFoldMirrorJCompass.FULL_AUTOMATED,
        AutoFoldMirrorJCompass.NOT_USED

    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface AutoFoldMirrorJCompass {
        int MANUAL = 0;
        int SEMI_AUTOMATED = 1;
        int FULL_AUTOMATED = 2;
        int NOT_USED = 3;
    }

    /**
     * Id for Windows with Key fob.
     */
    @IntDef({
        WindowsKeyFob.OFF,
        WindowsKeyFob.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface WindowsKeyFob {
        int OFF = 0;
        int ON = 1;
    }

    /**
     * Id for Easy Driver Exit Seat.
     */
    @IntDef({
        EasyDriverExitSeat.OFF,
        EasyDriverExitSeat.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface EasyDriverExitSeat {
        int OFF = 0;
        int ON = 1;
    }


    /**
     * Id for Ready To Drive PopUp.
     */
    @IntDef({
        ReadyToDrivePopUp.OFF,
        ReadyToDrivePopUp.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface ReadyToDrivePopUp {
        int OFF = 0;
        int ON = 1;
    }

    /*
     * Id for Active Park Mode Chime.
     */
    @IntDef({
            ActiveParkModeChimeId.OFF,
            ActiveParkModeChimeId.ON
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface ActiveParkModeChimeId {
        int OFF = 0;
        int ON = 1;
    }

    /**
     * Id for Key Off Power delay.
     */
    @IntDef({
        KeyOffPowerDelay.ZERO_SEC,
        KeyOffPowerDelay.FORTY_FIVE_SEC,
        KeyOffPowerDelay.FIVE_MIN,
        KeyOffPowerDelay.TEN_MIN
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface KeyOffPowerDelay {
        int ZERO_SEC = 0;
        int FORTY_FIVE_SEC = 45;
        int FIVE_MIN = 5;
        int TEN_MIN = 10;
    }

    /**
     * Id for Radio Off Delay.
     */
    @IntDef({
        RadioOffDelay.ZERO_SEC,
        RadioOffDelay.FORTY_FIVE_SEC,
        RadioOffDelay.FIVE_MIN,
        RadioOffDelay.TEN_MIN
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface RadioOffDelay {
        int ZERO_SEC = 0;
        int FORTY_FIVE_SEC = 45;
        int FIVE_MIN = 5;
        int TEN_MIN = 10;
    }


    /**
     * Id for Traffic Sign assist warn.
     */
    @IntDef({
        TrafficSignWarn.OFF,
        TrafficSignWarn.VISUAL,
        TrafficSignWarn.VISUAL_CHIME
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface TrafficSignWarn {
        int OFF = 0;
        int VISUAL = 1;
        int VISUAL_CHIME = 2;
    }

    /**
     * Id for Traffic Sign assist warn.
     */
    @IntDef({
        SignCaptureMode.CONFIRMATION,
        SignCaptureMode.AUTOMATIC
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SignCaptureMode {
        int CONFIRMATION = 0;
        int AUTOMATIC = 1;
    }

    /**
     * Id for Intelligent Speed.
     */
    @IntDef({
        IntelligentSpeed.OFF,
        IntelligentSpeed.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface IntelligentSpeed {
        int OFF = 0;
        int ON = 1;
    }

    /**
     * Id for New Speed Indication.
     */
    @IntDef({
        NewSpeedIndication.OFF,
        NewSpeedIndication.VISUAL,
        NewSpeedIndication.CHIME,
        NewSpeedIndication.VISUAL_CHIME
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface NewSpeedIndication {
        int OFF = 0;
        int VISUAL = 1;
        int CHIME = 3;
        int VISUAL_CHIME = 2;
    }

    /**
     * Constants for Popup intent actions.
     */
    @StringDef({
        PopupAction.BUTTON1_ACTION,
        PopupAction.BUTTON2_ACTION,
        PopupAction.CLOSE_BUTTON_ACTION
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface PopupAction {
        String BUTTON1_ACTION = "popup_action_button1";
        String BUTTON2_ACTION = "popup_action_button2";
        String CLOSE_BUTTON_ACTION = "popup_action_close_button";
    }

    /**
     * Constants for Popup button ids.
     */
    @IntDef({
        PopupButtonId.BUTTON_ID_INVALID,
        PopupButtonId.BUTTON_ID_OK,
        PopupButtonId.BUTTON_ID_NO,
        PopupButtonId.BUTTON_ID_CLOSE
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface PopupButtonId {
        int BUTTON_ID_INVALID = -1;
        int BUTTON_ID_OK = 0;
        int BUTTON_ID_NO = 1;
        int BUTTON_ID_CLOSE = 2;
    }

    /**
     * Id for Suspension Sound Horn with Lower.
     */
    @IntDef({
        SuspensionSoundHornLower.OFF,
        SuspensionSoundHornLower.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SuspensionSoundHornLower {
        int OFF = 0;
        int ON = 1;
    }

    /**
     * Id for Suspension Flash Lights with Lower.
     */
    @IntDef({
        FlashLightsLower.OFF,
        FlashLightsLower.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface FlashLightsLower {
        int OFF = 0;
        int ON = 1;
    }

    /**
     * Id for Suspension Auto entry/exit
     */
    @IntDef({
        SuspensionAutoEntry.OFF,
        SuspensionAutoEntry.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SuspensionAutoEntry {
        int OFF = 0;
        int ON = 1;

    }

    /**
     * Id for Suspension Aero Mode
     */
    @IntDef({
        SuspensionAeroMode.OFF,
        SuspensionAeroMode.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SuspensionAeroMode {
        int OFF = 0;
        int ON = 1;
    }

    /**
     * Id for Suspension Tire Jack
     */
    @IntDef({
        SuspensionTireJack.OFF,
        SuspensionTireJack.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SuspensionTireJack {
        int OFF = 0;
        int ON = 1;
    }

    /**
     * Id for Suspension Display message
     */
    @IntDef({
        SuspensionDisplayMsg.ALL,
        SuspensionDisplayMsg.WARNINGS_ONLY
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SuspensionDisplayMsg {
        int ALL = 1;
        int WARNINGS_ONLY = 0;
    }


    /**
     * Id for Suspension Auxillary
     */
    @IntDef({
        SuspensionAuxillary.OFF,
        SuspensionAuxillary.TRANSPORT,
        SuspensionAuxillary.WHEEL_ALIGNMENT
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SuspensionAuxillary {
        int OFF = 0;
        int TRANSPORT = 1;
        int WHEEL_ALIGNMENT = 2;
    }

    /**
     * Id for Suspension Transport Mode
     */
    @IntDef({
        SuspensionTransportMode.OFF,
        SuspensionTransportMode.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SuspensionTransportMode {
        int OFF = 0;
        int ON = 1;
    }

    /**
     * Id for Suspension Wheel Alignment Mode
     */
    @IntDef({
        SuspensionWheelAlignmentMode.OFF,
        SuspensionWheelAlignmentMode.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SuspensionWheelAlignmentMode {
        int OFF = 0;
        int ON = 1;
    }

    /**
     * Id for Suspension Default Ride Height
     */
    @IntDef({
            SuspensionDefaultRideHeight.NORMAL,
            SuspensionDefaultRideHeight.AERO
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SuspensionDefaultRideHeight {
        int NORMAL = 1;
        int AERO = 0;
    }

    /**
     * Id for Active Lane Management Strength
     */
    @IntDef({
        LaneManagementStrength.LOW,
        LaneManagementStrength.MEDIUM,
        LaneManagementStrength.HIGH
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface LaneManagementStrength {
        int LOW = 0;
        int MEDIUM = 1;
        int HIGH = 2;
    }

    /**
     * Id for Active Lane Management
     */
    @IntDef({
        LaneManagement.VIB_ONLY,
        LaneManagement.STEER_ASST_ONLY,
        LaneManagement.VIB_STEER_ASST
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface LaneManagement {
        int VIB_ONLY = 0;
        int STEER_ASST_ONLY = 1;
        int VIB_STEER_ASST = 2;
    }

    /**
     * Id for Night Vision.
     */
    @IntDef({
        NightVision.OFF,
        NightVision.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface NightVision {
        int OFF = 0;
        int ON = 1;
    }

    /**
     * All Pedestrian Emergency Braking constants will be added here.
     */
    @IntDef({
        PedestrianEmgBreaking.OFF,
        PedestrianEmgBreaking.ON,

    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface PedestrianEmgBreaking {
        int OFF = 1;
        int ON = 0;
    }

    /**
     * All RKE Linked Memory constants will be added here.
     */
    @IntDef({
        CpuComServiceConstants.RkeLinkedMemory.OFF,
        CpuComServiceConstants.RkeLinkedMemory.ON,

    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface RkeLinkedMemory {
        int OFF = 0;
        int ON = 1;

    }

    /**
     * Id for Trailer Length for Blind spot Alert.
     */
    @IntDef({
        TrailerLengthforBlindSpotAlert.AUTO,
        TrailerLengthforBlindSpotAlert.MAX
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface TrailerLengthforBlindSpotAlert {
        int AUTO = 1;
        int MAX = 0;
    }

    /*
     * Constants for Nav bar item count.
     */
    @IntDef({
        NavBarItemCount.ONE,
        NavBarItemCount.TWO,
        NavBarItemCount.THREE,
        NavBarItemCount.FOUR,
        NavBarItemCount.FIVE,
        NavBarItemCount.SIX,
        NavBarItemCount.SEVEN,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface NavBarItemCount {
        int ONE = 1;
        int TWO = 2;
        int THREE = 3;
        int FOUR = 4;
        int FIVE = 5;
        int SIX = 6;
        int SEVEN = 7;
    }

    /**
     * Constants for Hill Start Assist.
     */
    @IntDef({
        HillStartAssist.CFG_DSBL,
        HillStartAssist.CFG_ENBL
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface HillStartAssist {
        int CFG_DSBL = 1;
        int CFG_ENBL = 2;
    }

    /**
     * Constants for Tire Fill Alert.
     */
    @IntDef({
        TireFillAlert.CFG_DSBL,
        TireFillAlert.CFG_ENBL
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface TireFillAlert {
        int CFG_DSBL = 1;
        int CFG_ENBL = 2;
    }

    /**
     * Constants for Rear Seat Alert Req Sending Values.
     */
    @IntDef({
        CfgStatRqRearSeatAlert.CFG_DSBL,
        CfgStatRqRearSeatAlert.CFG_ENBL
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface CfgStatRqRearSeatAlert {
        int CFG_DSBL = 1;
        int CFG_ENBL = 2;
    }

    /**
     * Constants for Rear Seat Alert checkbox values.
     */
    @IntDef({
        RearSeatAlert.OFF,
        RearSeatAlert.ON
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface RearSeatAlert {
        int OFF = 0;
        int ON = 1;
    }

    /**
     * Constants for Aux switches type.
     */
    @IntDef({
            AuxSwitchesType.MOMENTARY,
            AuxSwitchesType.LATCHING
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface AuxSwitchesType {
        int MOMENTARY = 0;
        int LATCHING = 1;
    }

    /**
     * Constants for Aux switches power source.
     */
    @IntDef({
            AuxSwitchesPowerSource.IGNITION,
            AuxSwitchesPowerSource.BATTERY
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface   AuxSwitchesPowerSource {
        int IGNITION = 0;
        int BATTERY = 1;

    }

    /**
     * Constants for Aux switches Recall Last State.
     */
    @IntDef({
            AuxSwitchesRecallLastState.OFF,
            AuxSwitchesRecallLastState.ON
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface AuxSwitchesRecallLastState {
        int OFF = 0;
        int ON = 1;
    }

    /*
     *Constants for FUEL CONSUMPTION value while create new profile based on HMI
     */
    @IntDef({
        UnitFuelConsumption.KM_PER_LITRE,
        UnitFuelConsumption.LITRES_PER_100KM,
        UnitFuelConsumption.MILES_PER_GALLON,
        UnitFuelConsumption.MILES_PER_GALLON_US,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface UnitFuelConsumption {
        int KM_PER_LITRE = 3;
        int LITRES_PER_100KM = 2;
        int MILES_PER_GALLON = 1;
        int MILES_PER_GALLON_US = 0;
    }

    /**
     * Id for Blind spot alert.
     */
    @IntDef({
        BlindSpotAlertRuId.NT_ENB,
        BlindSpotAlertRuId.ENB_LED,
        BlindSpotAlertRuId.ENB_LED_CHM

    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface BlindSpotAlertRuId {
        int NT_ENB = 0;
        int ENB_LED = 1;
        int ENB_LED_CHM = 2;
    }

    /**
     * Id for USA speed limiter
     */
    @IntDef({
        SpeedLimiterUsARuId.NT_OPT,
        SpeedLimiterUsARuId.OPT1,
        SpeedLimiterUsARuId.OPT2,
        SpeedLimiterUsARuId.OPT3,
        SpeedLimiterUsARuId.OPT4,
        SpeedLimiterUsARuId.OPT5

    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SpeedLimiterUsARuId {
        int NT_OPT = 0;
        int OPT1 = 65;
        int OPT2 = 70;
        int OPT3 = 75;
        int OPT4 = 80;
        int OPT5 = 85;
    }

    /**
     * Id for speed limiter
     */
    @IntDef({
        SpeedLimiterRuId.NT_OPT,
        SpeedLimiterRuId.OPT1,
        SpeedLimiterRuId.OPT2,
        SpeedLimiterRuId.OPT3,
        SpeedLimiterRuId.OPT4,
        SpeedLimiterRuId.OPT5

    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SpeedLimiterRuId {
        int NT_OPT = 0;
        int OPT1 = 90;
        int OPT2 = 95;
        int OPT3 = 100;
        int OPT4 = 105;
        int OPT5 = 110;
    }

    /**
     * Id for KeySensePopup.
     */
    @IntDef({
        KeySensePopup.CONFIRM_POPUP,
        KeySensePopup.CONFIRM_PIN_POPUP,
        KeySensePopup.REJECTION_POPUP,
        KeySensePopup.PIN_SAVE_POPUP,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface KeySensePopup {
        int CONFIRM_POPUP = 0;
        int CONFIRM_PIN_POPUP = 1;
        int REJECTION_POPUP = 3;
        int PIN_SAVE_POPUP = 4;
        int KEYSENSE_PIN_SETUP = 1432;
    }

    /**
     * Id for KeySensePinComparison.
     */
    @IntDef({
        KeySensePinComparison.STATUS_EQUAL,
        KeySensePinComparison.STATUS_NOT_EQUAL,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface KeySensePinComparison {
        int STATUS_EQUAL = 1;
        int STATUS_NOT_EQUAL = 0;
    }

    /**
     * Id for RadioOffDelay.
     */
    @IntDef({
        RadioOffDelayValue.ZERO_MIN,
        RadioOffDelayValue.FOURTY_FIVE_SEC,
        RadioOffDelayValue.FIVE_MIN,
        RadioOffDelayValue.TEN_MIN
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface RadioOffDelayValue {
        int ZERO_MIN = 0;
        int FOURTY_FIVE_SEC = 45;
        int FIVE_MIN = 300;
        int TEN_MIN = 600;
    }
}

