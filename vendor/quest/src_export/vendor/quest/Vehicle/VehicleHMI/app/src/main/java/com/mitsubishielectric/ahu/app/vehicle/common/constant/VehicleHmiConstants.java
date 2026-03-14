/**
 * @file VehicleHmiConstants.java
 * @brief VehicleHmiConstants class defines the constant variables used in Vehicle HMI.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Jayadev
 */

package com.mitsubishielectric.ahu.app.vehicle.common.constant;

import androidx.annotation.IntDef;
import androidx.annotation.StringDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;


/**
 * @brief VehicleHmiConstants class defines the constant variables used in Vehicle HMI.
 */
public final class VehicleHmiConstants {

    /**
     * Constant defining TAG used in Logger.
     */
    public static final String TAG = "VEHICLE_HMI";

    /**
     * Constant defining TAG used in Logger.
     */
    public static final String KEYSENSE_TAG = "KEYSENSE";

    /**
     * Constant defining TAG used in Logger.
     */
    public static final String TAG_WIDGET = "TRIP_WIDGET";

    /**
     * Constant for trip list recycler view horizontal span - to hold number of items in a row.
     */
    public static final int TRIP_LIST_HORIZONTAL_SPAN = 2;

    /**
     * Constant for Current trip detail recycler view vertical span - visible items without scroll.
     */
    public static final int CURRENT_TRIP_DETAIL_VERTICAL_SPAN = 3;

    /**
     * Constant for Fuel recycler view vertical span - visible items without scroll.
     */
    public static final int FUEL_VERTICAL_SPAN = 3;

    /**
     * Constant for Current trip detail recycler view vertical span - visible items without scroll.
     */
    public static final int CURRENT_SETTING_LIST_VERTICAL_SPAN = 5;

    /**
     * Constant for Current trip detail recycler view vertical span - visible items without scroll.
     */
    public static final int CURRENT_SETTING_DETAIL_VERTICAL_SPAN = 3;

    /**
     * Constant for Controls recycler view vertical span - visible items without scroll.
     */
    public static final int CONTROL_VERTICAL_SPAN = 9;

    /**
     * Constant for Camera recycler view vertical span - visible items without scroll.
     */
    public static final int CAMERA_VERTICAL_SPAN = 6;

    /**
     * Constant for Trip A or B detail recycler view vertical span - visible items without scroll.
     */
    public static final int TRIP_A_DETAIL_VERTICAL_SPAN = 2;

    /**
     * Constant for default bundle value.
     */
    public static final int DEFAULT_INT_VALUE = 0;

    /**
     * Constant for scroll fade delay.
     */
    public static final int FADE_DELAY = 5000;

    /**
     * Seek bar thumb offset value
     */
    public static final int SEEKBAR_THUMB_OFFSET = 10;

    /**
     * Seek bar thumb offset value for Volume adjustment
     */
    public static final int SEEKBAR_THUMB_OFFSET_VOL_ADJ = 11;

    /**
     * Seek bar thumb offset value for Aux Volume adjustment
     */
    public static final int SEEKBAR_THUMB_OFFSET_AUX_VOL = 6;

    /**
     * Constant for default int value one.
     */
    public static final int DEFAULT_INT_VALUE_ONE = 1;

    /**
     * Constant for default int value two.
     */
    public static final int DEFAULT_INT_VALUE_TWO = 2;

    /**
     * Constant for number of axles array size.
     */
    public static final int AXLES_ARRAY_SIZE = 3;

    /**
     * Constant for axle one.
     */
    public static final int AXLE_ONE = 1;

    /**
     * Constant for axle two.
     */
    public static final int AXLE_TWO = 2;

    /**
     * Constant for axle three.
     */
    public static final int AXLE_THREE = 3;

    /**
     * Constant for tire one.
     */
    public static final int TIRE_ONE = 1;

    /**
     * Constant for tire two.
     */
    public static final int TIRE_TWO = 2;

    /**
     * Constant for tire three.
     */
    public static final int TIRE_THREE = 3;

    /**
     * Constant for tire four.
     */
    public static final int TIRE_FOUR = 4;

    /**
     * Constant for tire five.
     */
    public static final int TIRE_FIVE = 5;

    /**
     * Constant for tire six.
     */
    public static final int TIRE_SIX = 6;

    /**
     * Constant for tire seven.
     */
    public static final int TIRE_SEVEN = 7;

    /**
     * Constant for tire eight.
     */
    public static final int TIRE_EIGHT = 8;

    /**
     * Constant for tire nine.
     */
    public static final int TIRE_NINE = 9;

    /**
     * Constant for tire ten.
     */
    public static final int TIRE_TEN = 10;

    /**
     * Constant for tire eleven.
     */
    public static final int TIRE_ELEVEN = 11;

    /**
     * Constant for tire twelve.
     */
    public static final int TIRE_TWELVE = 12;

    /**
     * Constant for default bundle value.
     */
    public static final int CONSUMPTION_MPG_VALUE = 2;

    /**
     * Constant to indicate length of the keysense pin
     */
    public static final int KEYSENSE_MIN_PIN_LENGHTH = 1;

    /**
     * Constant to denote length of entered pin
     */
    public static final int KEYSENSE_PIN_LENGHTH = 4;

    /**
     * Constant to denote pin setup popup
     */
    //public static final int KEYSENSE_PIN_SETUP = 1432;

    /**
     * Constant for default string value
     */
    public static final String DEFAULT_STRING_VALUE = "";

    /**
     * Constant for blank string value
     */
    public static final String BLANK_STRING_VALUE = " ";
    /**
     * Constant for two blank string value
     */
    public static final String TWO_BLANK_STRING_VALUE = "  ";

    /**
     * Constant for default string value
     */
    public static final int INVALID_INT_VALUE = -1;

    /**
     * Constant for max int invalid value
     */
    public static final int INVALID_MAX_INT_VALUE = 65535;

    /**
     * Constant for property reset value.
     */
    public static final String PROPERTY_RESET_VALUE = "0";

    /**
     * Constant for Travel Time property reset value.
     */
    public static final String TRAVEL_TIME_RESET_VALUE = "00:00:00";

    /**
     * Constant for Travel Time property reset value without seconds.
     */
    public static final String TRAVEL_TIME_RESET_2_VALUE = "0:00";

    /**
     * Constant for Travel Time property reset value without seconds.
     */
    public static final String TRAVEL_TIME_RESET_3_VALUE = "--h--m--s";

    /**
     * Constant for Travel Time property reset value without seconds.
     */
    public static final String TRAVEL_TIME_RESET_4_VALUE = "0h0m0s";

    /**
     * Constant for Travel Time property reset value without seconds.
     */
    public static final String TRAVEL_TIME_RESET_5_VALUE = "-- ";

    /**
     * Constant to hold phone status false.
     */
    public static final int DISPLAY_BRIGHTNESS_TIMEOUT = 1000;

    /**
     * Constant to denote initial tab index.
     */
    public static final int INITIAL_TAB_INDEX = 0;

    /**
     * Hmi constant for empty checked value
     */
    public static final int EMPTY_CHECK_ID = -1;

    /**
     * Constant for tune knob right rotation.
     */
    public static final int TUNE_KNOB_RIGHT_ROTATION = 2;

    /**
     * Constant for tune knob left rotation.
     */
    public static final int TUNE_KNOB_LEFT_ROTATION = 3;

    /**
     * Constant for tune knob browse enter.
     */
    public static final int TUNE_KNOB_BROWSE_ENTER = 1;

    /**
     * Constant for bck button press.
     */
    public static final int BACK_KEY_PRESS = 40;

    /**
     * Constant for ZERO value.
     */
    public static final int ZERO_VALUE = 0;

    /**
     * Constant for value TWO.
     */
    public static final int CONST_VALUE_TWO = 2;

    /**
     * Constant for value FIFTY.
     */
    public static final int CONST_VALUE_FIFTY = 50;

    /**
     * Constant for Vehicle Speed Three mph.
     */
    public static final double VEHICLE_SPEED_THREE_MPH_TO_KMPH = 620.16;

    public static final double VEHICLE_SPEED_EIGHT_MPH_TO_KMPH = 1662.8;

    /**
     * Constant for Vehicle Speed Three mph.
     */
    public static final double VEHICLE_SPEED_THREE_MPH_TO_KMPH_DT25 = 48.28;

    /**
     * Constant for default value for Fade Value.
     */
    public static final double MINIMUM_FADE_POINT = 90;

    /**
     * Minimum pixel value of layout touch fade axis.
     */
    public static final double MINIMUM_LAYOUT_TOUCH_FADE_POINT = 60;

    /**
     * Center pixel value of the fade axis.
     */
    public static final double FADE_CENTER_POINT = 121;

    /**
     * Maximum pixel value of the balance axis.
     */
    public static final double MAXIMUM_BALANCE_POINT = 538;

    /**
     * Minimum pixel value of the balance axis.
     */
    public static final double MINIMUM_BALANCE_POINT = -18;

    /**
     * Maximum count of points in an axis.
     */
    public static final double MAXIMUM_UNIT_COUNT = 18;

    /**
     * Center pixel value of the balance axis.
     */
    public static final double BALANCE_CENTER_POINT = 207.5;

    /**
     * Default value of the balance and fade.
     */
    public static final int DEFAULT_BALANCE_FADE_VALUE = 0;

    /**
     * Constant value to store the max seek bar value for equalizer.
     */
    public static final int EQUALIZER_MAXVAL = 9;

    /**
     * Constant value to store the min seek bar value for equalizer.
     */
    public static final int EQUALIZER_MINVAL = -9;

    /**
     * Constant value to store the max seek bar value for aux.
     */
    public static final int AUX_MAXVAL = 3;
    /**
     * Constant value to store the min seek bar value for aux.
     */
    public static final int AUX_MINVAL = -3;

    /**
     * Constant value to store the max seek bar value for volume adjustment.
     */
    public static final int VOLUME_MAXVAL = 38;

    /**
     * Constant value to store the min seek bar value for volume adjustment.
     */
    public static final int VOLUME_MINVAL = 0;

    /**
     * Constant value for time delay.
     */
    public static final long HANDLER_DELAY = 500;

    /**
     * Constant value for clock shortcut timeout delay.
     */
    public static final long CLOCK_SHORTCUT_TIMEOUT_DELAY = 5000;

    /**
     * Constant value for audio notify timeout delay.
     */
    public static final long AUDIO_NOTIFY_TIMEOUT_DELAY = 2000;

    /**
     * Constant value for trailer notify timeout delay.
     */
    public static final long TRAILER_NOTIFY_TIMEOUT_DELAY = 100;

    /**
     * Constant value for Tune Knob Hold Status FALSE.
     */
    public static final boolean TUNE_KNOB_HOLD_STATUS_FALSE = false;

    /**
     * Constant value for Tune Knob Hold Status TRUE.
     */
    public static final boolean TUNE_KNOB_HOLD_STATUS_TRUE = true;

    /**
     * Static final int to store delay for browse enter action
     */
    public static final int BROWSE_ENTER_ACTION_DELAY = 200;

    /**
     * Static final int to store increment value of STFA pressure selector in psi/KPa unit
     */
    public static final float STFA_TIRE_PRESSURE_INCREMENT = 1F;

    /**
     * Constant for sixty seconds
     */
    public static final int SIXTY_SECONDS = 60;

    /**
     * Constant value to store default vehicle speed for country USA
     */
    public static final int KEYSENSE_MAXIMUM_VEHICLE_SPEED_INITIAL_VALUE = 65;

    /**
     * Constant value to store default vehicle speed for country Other than USA
     */
    public static final int KEYSENSE_MAXIMUM_VEHICLE_SPEED_INITIAL_VALUE_OTHER_THAN_USA = 90;

    /**
     * Static final int to store increment value of STFA pressure selector in bar unit
     */
    public static final float STFA_TIRE_PRESSURE_INCREMENT_FOR_BAR = 0.1F;

    /**
     * Constant for the factor to calculate Tire Pressure Value
     */
    public static final float TIRE_PRESSURE_FACTOR = 0.1f;

    /**
     * Static final float factor for STFA
     */
    public static final float STFA_FLOAT_FACTOR = 10.0F;

    /**
     * Static final float factor for Target Tire Pressure
     */
    public static final float TIRE_PRESSURE_FLOAT_FACTOR = 10.0F;

    /**
     * Vehicle service package name.
     */
    public static final String VEHICLE_SERVICE_PACKAGE_NAME =
            "com.mitsubishielectric.ahu.appservice" + ".vehicleservice";

    /**
     * Constant for to store shortcut add action
     */
    public static final String ADD_SHORTCUT_ACTION =
            "com.mitsubishielectric.ahu.appservice.vehicleservice.addShortcutAction";


    /**
     * Constant for to store shortcut switch source action
     */
    public static final String SHORTCUT_ACTION_SWITCH_SOURCE =
            "com.mitsubishielectric.ahu.appservice.mediaservice.shortcutSourceSwitch";

    /**
     * Vehicle service class name.
     */
    public static final String VEHICLE_SERVICE_CLASS_NAME = ".VehicleService";

    /**
     * Constant for sending status code
     */
    public static final String STATUS_CODE = "statusCode";

    /**
     * Vehicle hmi constant name.
     */
    public static final String FROM_VEHICLE = "from_vehicle";

    /**
     * Vehicle service Binder type.
     */
    public static final String BINDER_TYPE = "binderType";

    /**
     * Vehicle service Vehicle HMI shared prefs.
     */
    public static final String PREFS_FILE = "vehiclehmi_prefs";

    /**
     * Variable to hold the package name of vehicle hmi
     */
    public static final String PACKAGE_VEHICLE_HMI = "com.mitsubishielectric.ahu.app.vehicle";

    /**
     * Variable to hold vehicle camera extra value
     */
    public static final String VEHICLE_CAMERAS_EXTRA = "_extra_select_cameara_app_tab_";

    /**
     * Variable to hold bank scroller index value.
     */
    public static final String BANK_SCROLLER_INDEX = "bank_scroller_index";

    /**
     * Variable to hold tab index value.
     */
    public static final String TAB_INDEX = "tab_index";

    /**
     * Vehicle service Binder type.
     */
    public static final int VIEW_ZERO_MARGIN = 0;

    /**
     * Button Long Press delay for brightness and compass.
     */
    public static final int LONG_PRESS_DELAY = 500;

    /**
     * Button Long Press delay.
     */
    public static final int SETTINGS_LONG_PRESS_DELAY = 200;

    /**
     * Constant for scroll displacement.
     */
    public static final int DISPLACEMENT = 0;

    /**
     * Constant for recycler view Index.
     */
    public static final int INITIAL_RECYCLERVIEW_INDEX = -1;

    /**
     * Constant for recycler view top position.
     */
    public static final int INITIAL_RECYCLERVIEW_TOP = -1;

    /**
     * Constant for recycler view index zero.
     */
    public static final int ZERO_INDEX = 0;

    /**
     * Constant for recycler view index first.
     */
    public static final int FIRST_INDEX = 1;

    /**
     * Constant for recycler view index second.
     */
    public static final int SECOND_INDEX = 2;

    /**
     * Constant for recycler view index three.
     */
    public static final int THIRD_INDEX = 3;

    /**
     * Constant for recycler view index five.
     */
    public static final int FIFTH_INDEX = 5;

    /**
     * Constant for default PSI value
     */
    public static final int DEFAULT_PSI_VALUE = 50;


    /**
     * Constant for PSI conversion
     */
    public static final int PSI_VALUE_CONVERSION = 10;

    /**
     * Constant for list size two.
     */
    public static final int LIST_SIZE_TWO = 2;

    /**
     * Constant for recycler view index zero.
     */
    public static final int PROPERTY_INDEX_STEP = 300;

    /**
     * Constant for recycler view index zero.
     */
    public static final int PROPERTY_VALUE_INDEX = 0;

    /**
     * Constant for recycler view index zero.
     */
    public static final int PROPERTY_ACK_INDEX = 1;

    /**
     * Constant for recycler view index zero.
     */
    public static final int PROPERTY_ERROR_INDEX = 2;

    /**
     * Constant for recycler view index zero.
     */
    public static final int PROPERTY_PROXI_INDEX = 3;

    /**
     * Constant for recycler view index zero.
     */
    public static final int PROPERTY_DRIVER_DISTRACTION_INDEX = 4;

    /**
     * Constant for non-sequential values.
     */
    public static final int STEP_VALUE = 0;

    /**
     * Constant for max radio check.
     */
    public static final int MAX_RADIO_INDEX_CHECKED = 2;

    /**
     * Constant for array index.
     */
    public static final int SETTING_VALUES_ARRAY_INDEX = -1;

    /**
     * Constant for increment value.
     */
    public static final int INCREMENT_VALUE = 1;

    /**
     * Constant for decrement value.
     */
    public static final int DECREMENT_VALUE = 1;

    /**
     * Constant for 12 hour format.
     */
    public static final int FORMAT_12 = 12;

    /**
     * Constant for 0 hour format.
     */
    public static final int FORMAT_ZERO = 0;

    /**
     * Lane Sense Warning Low value index.
     */
    public static final int LSW_LOW_INDEX = 2;

    /**
     * Lane Sense Warning Low value index when level three.
     */
    public static final int LSW_LOW_LEVEL_THREE_INDEX = 1;

    /**
     * Lane Sense Strength High value index.
     */
    public static final int LSS_HIGH_INDEX = 2;

    /**
     * Lane Sense Strength High value index when level three.
     */
    public static final int LSS_HIGH_LEVEL_THREE_INDEX = 1;

    /**
     * Sirius xm settings click status value.
     */
    public static final int SIRIUS_XM_SETTINGS_CLICK_STATUS_VALUE = 1;

    /**
     * Index
     */
    public static final int FOUR_INDEX = 4;

    /**
     * Index
     */
    public static final int FIVE_INDEX = 5;

    /**
     * Index
     */
    public static final int SIX_INDEX = 6;

    /**
     * Index
     */
    public static final int SEVEN_INDEX = 7;

    /**
     * Index
     */
    public static final int EIGHT_INDEX = 8;

    /**
     * Index
     */
    public static final int NINE_INDEX = 9;

    /**
     * Index
     */
    public static final int TEN_INDEX = 10;

    /**
     * Index
     */
    public static final int ELEVEN_INDEX = 11;

    /**
     * Index
     */
    public static final int TWELVEINDEX = 12;

    /**
     * Index
     */
    public static final int THIRTEEN_INDEX = 13;

    /**
     * Index
     */
    public static final int FOURTEEN_INDEX = 14;

    /**
     * Index
     */
    public static final int FIFTEEN_INDEX = 15;

    /**
     * Constant for max target tire pressure.
     */
    public static final int MAX_TARGET_TIRE_PRESSURE = 125;

    /**
     * Constant for min target tire pressure.
     */
    public static final int MIN_TARGET_TIRE_PRESSURE = 25;

    /**
     * Constant for max target tire pressure in Bar.
     */
    public static final float MAX_TARGET_TIRE_PRESSURE_BAR = 8.6F;

    /**
     * Constant for min target tire pressure in Bar.
     */
    public static final float MIN_TARGET_TIRE_PRESSURE_BAR = 1.7F;

    /**
     * Constant Bar Value
     */
    public static final String CONSTANT_BAR = ".5";

    /**
     * Constant KPA Value
     */
    public static final String CONSTANT_KPA = "35";

    /**
     * Constant PSI Value
     */
    public static final String CONSTANT_PSI = "5";

    /**
     * Constant for Day and Month Formatter.
     */
    public static final String DAY_MONTH_FORMATTER = "%02d";

    /**
     * Constant for Engineering mode package.
     */
    public static final String ENGINEERING_MODE_APP_PACKAGE_NAME
            = "com.mitsubishielectric.ahu.app.engmode";

    /**
     * Constant for Dealer mode package.
     */
    public static final String DEALER_MODE_APP_PACKAGE_NAME
            = "com.mitsubishielectric.ahu.app.dealermode";

    /**
     * Constant for Anti Theft package.
     */
    public static final String ANTI_THEFT_APP_PACKAGE_NAME
            = "com.mitsubishielectric.ahu.app.antitheft";

    /**
     * Constant for Compass app package.
     */
    public static final String COMPASS_APP_PACKAGE_NAME
            = "com.mitsubishielectric.ahu.app.compass";

    /**
     * Constant for Wifi Client Settings package name.
     */
    public static final String WIFI_CLIENT_SETTINGS_PACKAGE_NAME
            = "com.mitsubishielectric.ahu.app.wificlientsettings";

    /**
     * Constant for Personal Account package name.
     */
    public static final String PERSONAL_ACCOUNT_PACKAGE_NAME
            = "com.mitsubishielectric.ahu.app.personalaccount";

    /**
     * Constant for Personal Account Activity name.
     */
    public static final String PERSONAL_ACCOUNT_ACTIVITY
            = "com.mitsubishielectric.ahu.app.personalaccount.PersonalAccountActivity";

    /**
     * Constant for Rear View Camera package name.
     */
    public static final String REAR_VIEW_CAMERA_PACKAGE_NAME
            = "com.mitsubishielectric.ahu.app.normalrvc";

    /**
     * Constant for Rear View Camera Activity name.
     */
    public static final String REAR_VIEW_CAMERA_ACTIVITY_NAME
            = "com.mitsubishielectric.ahu.app.normalrvc.CameraMainActivity";

    /**
     * Constant for the Notification app package name
     */
    public static final String NOTIFICATION_PACKAGE_NAME_ACTIVITY
            = "com.android.systemui.service.statusbar.view.notificationlist.MeaaNotificationActivity";

    /**
     * Static variable to store key for camera launch mode
     */
    public static final String CAMERA_LAUNCH_MODE = "EXTRA_CAMERA_LAUNCH_MODE";

    /**
     * Constant for Screen Off package name.
     */
    public static final String SCREEN_OFF_PACKAGE_NAME
            = "com.mitsubishielectric.ahu.app.appdrawer.stub.screenoff";

    /**
     * Constant for Screen Off broadcast action name.
     */
    public static final String SCREEN_OFF_ACTION_NAME
            = SCREEN_OFF_PACKAGE_NAME + ".ACTION_SCREEN_OFF";

    /**
     * Constant for Screen Off Activity name.
     */
    public static final String SCREEN_OFF_ACTIVITY_NAME
            = "com.mea.meaa.screenoff.ScreenOffActivity";

    /**
     * Constant for Navigation Settings package name.
     */
    public static final String NAV_SETTINGS_PACKAGE_NAME
            = "com.tomtom.r1navapp";

    /**
     * Constant for Navigation Settings Activity name.
     */
    public static final String NAV_SETTINGS_ACTIVITY_NAME
            = "com.tomtom.r1navapp.R1NavSettingActivity";

    /**
     * Constant to hold the action intent to launch Navigation Settings
     */
    public static final String ACTION_NAV_SETTINGS_LAUNCH = "com.tomtom.r1navapp.ACTION_LAUNCH_NAV_SETTINGS";

    /**
     * Static variable to store key for Navigation launch key
     */
    public static final String NAV_LAUNCH_KEY = "com.tomtom.r1navapp.SettingScreen";

    /**
     * Constant for default Settings Value.
     */
    public static final int DEFAULT_SETTING_VALUE = 0;

    /**
     * Constant for default Settings Type.
     */
    public static final int DEFAULT_SETTING_TYPE = 0;

    /**
     * Constant for size zero.
     */
    public static final int SIZE_ZERO = 0;

    /**
     * Constant for empty character.
     */
    public static final String EMPTY_CHARACTER = "--";

    /**
     * Constant defining TAG used for Bundle tab position.
     */
    public static final String BUNDLE_TAB_POSITION = "BUNDLE_TAB_POSITION";

    /**
     * Constant defining TAG used for Extra in Personal Account.
     */
    public static final String EXTRA_PERSONAL_ACCOUNT = "EXTRA_PERSONAL_ACCOUNT";

    /**
     * Constant defining Vehicle setting source screen.
     */
    public static final String BUNDLE_VEHICLE_SETTINGS_SOURCE_SCREEN =
            "BUNDLE_VEHICLE_SETTINGS_SOURCE_SCREEN";

    /**
     * Constant defining TAG for Device Manager tab position.
     */
    public static final int DEVICE_MANAGER_TAB_POSITION = 3;

    /**
     * Constant value for 0 sec.
     */
    public static final int SETTING_KEY_OFF_OPTIONS_DELAY_0_SEC = 0;

    /**
     * Constant value for 45 sec.
     */
    public static final int SETTING_KEY_OFF_OPTIONS_DELAY_45_SEC = 45;

    /**
     * Constant value for 5 min.
     */
    public static final int SETTING_KEY_OFF_OPTIONS_DELAY_5_MIN = 5;

    /**
     * Constant value for 10 min.
     */
    public static final int SETTING_KEY_OFF_OPTIONS_DELAY_10_MIN = 10;

    /**
     * Constant defining TAG for Personal Account tab position.
     */
    public static final int PERSONAL_ACCOUNT_TAB_POSITION_VALUE = 1;

    /**
     * Constant defining TAG for Personal Account Tab position text.
     */
    public static final String PERSONAL_ACCOUNT_TAB_POSITION_KEY = "PERSONAL_ACCOUNT_TAB_POSITION";

    /**
     * Phone App package name.
     */
    public static final String PHONE_PACKAGE_NAME =
            "com.mitsubishielectric.ahu.app.phone";

    /**
     * Constant string to no such filed found exception.
     */
    public static final String NO_SUCH_FIELD_ERROR = "No such field exception";

    /**
     * Constant defining Vehicle Bundle Key to use in Phone App.
     */
    public static final String VEHICLE_BUNDLE_KEY =
            "EXTRA_VEHICLE";

    /**
     * Intent indicating DM back button pressed
     */
    public static final String INTENT_DM_BACKBUTTON_PRESSED = "DM_BACKBUTTON_PRESSED";
    /**
     * Intent indicating WC back button pressed
     */
    public static final String INTENT_WC_BACKBUTTON_PRESSED = "WC_BACKBUTTON_PRESSED";
    /**
     * Intent indicating WC package Name
     */
    public static final String VEHICLE_PACKAGE_EXTRA = "WC_PACKAGE_EXTRA";

    /**
     * Constant defining Vehicle Bundle Key for number of axles.
     */
    public static final String VEHICLE_AXLES_BUNDLE_KEY =
            "AXLES";

    /**
     * Constant defining Vehicle Bundle Key for number of tires.
     */
    public static final String VEHICLE_TIRES_BUNDLE_KEY =
            "TIRES";

    /**
     * Constant defining Vehicle Bundle Key for identifying tire pressure screen.
     */
    public static final String VEHICLE_SCREEN_BUNDLE_KEY =
            "SCREEN";

    /**
     * Constant defining Vehicle Bundle Key for storing tire pressure PSI value.
     */
    public static final String VEHICLE_TIRE_PRESSURE_KEY =
            "PSI";

    /**
     * Constant BAR value.
     */
    public static final String UNIT_BAR =
            "BAR";

    /**
     * Constant KPA value.
     */
    public static final String UNIT_KPA =
            "KPA";

    /**
     * Constant PSI value.
     */
    public static final String UNIT_PSI =
            "PSI";

    /**
     * Constant unit key.
     */
    public static final String CURRENT_UNIT =
            "UNIT";

    /**
     * Constant defining Vehicle Bundle Key for selected tires.
     */
    public static final String VEHICLE_SELECTED_TIRE_KEY =
            "SELECTED_TIRE";

    /**
     * Constant value for repeat time delay.
     */
    public static final long REPEAT_HANDLER_DELAY = 200;

    /**
     * Constant for Expected Travel Time property reset value
     */
    public static final String EXPECTED_TRAVEL_TIME_RESET_VALUE = "0:0:0";

    /**
     * Constant for Expected strada Travel Time property reset value
     */
    public static final String EXPECTED_STRADA_TRAVEL_TIME_RESET_VALUE = "0:0";

    /**
     * Constant for Expected Travel Time empty value
     */
    public static final String EXPECTED_TRAVEL_TIME_EMPTY_VALUE = "--:--:--";

    /**
     * Constant to store invalid value
     */
    public static final String INVALID_VALUE = "-999";

    /**
     * Constant to store dash character
     */
    public static final String DASH = "--";
    /**
     * Constant value for date format MM/DD/YY.
     */
    public static final String DATE_FORMAT_MM_DD_YY = "MM/DD/YY";

    /**
     * Constant value for date format DD/MM/YY.
     */
    public static final String DATE_FORMAT_DD_MM_YY = "DD/MM/YY";

    /**
     * Constant value for date format YY/DD/MM.
     */
    public static final String DATE_FORMAT_YY_DD_MM = "YY/DD/MM";

    /**
     * Constant value for date constant.
     */
    public static final String DD_CONSTANT = "DD";

    /**
     * Constant value for month constant.
     */
    public static final String MM_CONSTANT = "MM";

    /**
     * Constant value for year constant.
     */
    public static final String YY_CONSTANT = "YY";

    /**
     * Constant value for date format index.
     */
    public static final int DATE_FORMAT_INDEX = 2;

    /**
     * Hmi constant for empty checked value
     */
    public static final int VALUE_INVALID = -1;

    /**
     * Hmi constant for trip Hour value index
     */
    public static final int TRIP_HOUR_VALUE_INDEX = 0;

    /**
     * Hmi constant for trip Minute value index
     */
    public static final int TRIP_MINUTE_VALUE_INDEX = 1;

    /**
     * Hmi constant for trip Hour value index
     */
    public static final int TRIP_SECOND_VALUE_INDEX = 2;

    /**
     * Hmi constant for empty checked value
     */
    public static final int MIN_TWO_DIGIT_TRAVEL_TIME = 10;

    /**
     * Hmi constant for Maximum speed
     */
    public static final int PRNDL_DISP_P = 80;

    /**
     * Hmi constant for Maximum value of MODEL_YEAR above which Sound Horn With Lock is not available.
     */
    public static final int MAX_MODEL_YEAR_FOR_SOUND_HORN_WITH_LOCK = 20;

    /**
     * Constant for the min MODEL_YEAR value for which SOUND_HORN_LOCK_UNLOCK should be available
     */
    public static final int MIN_SOUND_HORN_LOCK_UNLOCK_MODEL_YEAR_VALUE = 20;

    /**
     * Hmi constant to hold clock setting extra
     */
    public static final String EXTRA_SELECT_CLOCK_SETTINGS = "_extra_select_clock_settings_tab_";

    /**
     * Hmi constant to hold trip or setting extra
     */
    public static final String EXTRA_SELECT_TRIP_OR_SETTINGS = "extra_select_trip_or_settings_shortcut";

    /**
     * Constant to hold the action intent to launch Trip Tab
     */
    public static final String ACTION_TRIP_LAUNCH = "ACTION_RUN_TRIP_SHORTCUT";

    /**
     * Constant to hold the action intent to launch Ev Tab
     */
    public static final String ACTION_EV_LAUNCH = "ACTION_RUN_EV_SHORTCUT";

    /**
     * Hmi constant to hold set page position extra
     */
    public static final String EXTRA_SET_DETAIL_PAGE_POSITION = "_extra_set_detail_page_position";

    /**
     * Hmi constant to hold boolean constant true
     */
    public static final Boolean CONSTANT_BOOLEAN_TRUE = true;

    /**
     * Hmi constant to hold boolean constant false
     */
    public static final Boolean CONSTANT_BOOLEAN_FALSE = false;

    /**
     * Hmi constant to hold default trip or setting extra
     */
    public static final int CONSTANT_EXTRA_TRIP_SETTING_DEFAULT = 0;

    /**
     * Constant for VSM ACK Timeout
     */
    public static final int VSM_ACK_TIMEOUT = 1500;

    /**
     * Constant for VSM Minimum kind value gor a property
     */
    public static final int VSM_MAX_KIND_VALUE = 1500;

    /**
     * Constant for VSM Maximum kind value gor a Driver Distraction.
     */
    public static final int VSM_MIN_DD_KIND_VALUE = 2200;

    /**
     * Constant for VSM Maximum kind value gor a Driver Distraction.
     */
    public static final int VSM_MAX_DD_KIND_VALUE = 2202;

    /**
     * Constant for VSM ACK Offset value.
     */
    public static final int VSM_ACK_OFFSET_VALUE = 300;

    /**
     * Constant for default Settings Value.
     */
    public static final int DEFAULT_CONTROLS_COLUMNS = 3;

    /**
     * Constant for default Settings Value.
     */
    public static final int DEFAULT_CONTROLS_COLUMNS_TEN_POINT_INCH = 4;

    /**
     * Constant for default Settings Value 8.4".
     */
    public static final int DEFAULT_CONTROLS_COLUMNS_EIGHT_POINT_FOUR = 3;

    /**
     * Constant for Changed controls id.
     */
    public static final int VEHICLE_CHANGED_CONTROLS_ID = 99;

    /**
     * Constant for Trailer length keypad
     */
    public static final String INPUT_VALUE_ZERO = "0";

    /**
     * Constant for maximum Tire Pressure Value in psi
     */
    public static final int VEHICLE_TIRE_PLACARD_PRESSURE_MIN = 15;

    /**
     * Constant for the vehicle app package name
     */
    public static final String VEHICLE_PACKAGE_NAME = "com.mitsubishielectric.ahu.app.vehicle";

    /**
     * Constant for Scroll state Listener.
     */
    public static final int SCROLL_STATE_ENTER = 1;

    /**
     * Constant for web view load Percentage.
     */
    public static final int WEBVIEW_LOAD_PERCENTAGE = 80;

    /**
     * Hmi constant to hold maximum count of presets allowed
     */
    public static final int MAX_PRESET_COUNT = 2;

    /**
     * Constant for one second value in milli sec
     */
    public static final int ONE_SEC = 1000;

    /**
     * Constant for 10 second value in milli sec
     */
    public static final int TEN_SEC = 10000;

    /**
     * Constant for Three second value in milli sec
     */
    public static final int THREE_SEC = 3000;

    /**
     * Constant for one second value in milli sec
     */
    public static final int VOLUME_ADJUST_MAX_VALUE = 39;

    /**
     * Hmi constant to hold extra
     */
    public static final String EXTRA_CALLED_FROM = "_extra_called_from";

    /**
     * Hmi constant to hold audio setting extra
     */
    public static final String EXTRA_AUDIO_SETTINGS_CONTAINER = "_extra_audio_settings_container";

    /**
     * Hmi constant to hold audio settings from profile setting extra
     */
    public static final String EXTRA_AUDIO_SETTINGS_FROM_PROFILE = "_extra_audio_settings_from_profile";

    /**
     * Constant for keeping the width of 50*50 widget for 8.4.
     */
    public static final int WIDGET_ONE_HALF_WIDTH = 808;

    /**
     * Constant for keeping the width of 33*33 widget for 8.4.
     */
    public static final int WIDGET_ONE_THIRD_WIDTH = 534;
    /*
     * Horizontal step in audio settings.
     */
    public static final double HORIZONTAL_STEP = 22;

    /**
     * Vertical step in audio settings.
     */
    public static final double VERTICAL_STEP = 12;

    /**
     * Constant for keeping the width of 25*50 widget for 10.1P.
     */
    public static final int WIDGET_ONE_FULL_WIDTH_POTRAIT = 548;

    /**
     * Constant for keeping the height of 25*50 widget for 10.1.
     */
    public static final int WIDGET_ONE_FULL_HEIGHT_POTRAIT = 376;

    /**
     * Constant for int value for one feet in inches.
     */
    public static final int INT_FEET_VALUE_TWELVE = 12;

    /**
     * BEV tab application package name
     */
    public static final String BEV_APP_PACKAGE_NAME = "com.fca.uconnect.batteryvehicle";

    /**
     * PHEV tab application package name
     */
    public static final String PHEV_APP_PACKAGE_NAME = "com.fca.uconnect.phev";

    /**
     *MHEV tab application package name
     */
    public static final String MHEV_APP_PACKAGE_NAME = "com.fca.uconnect.mhev";

    /**
     * Off Road tab application package name
     */
    public static final String OFF_ROAD_PACKAGE_NAME = "com.fca.uconnect.offroadpages";

    /**
     * Performance tab application package name
     */
    public static final String PERFORMANCE_PACKAGE_NAME = "com.fca.uconnect.performancepages";

    /**
     * Third Party Package name
     */
    public static final String THIRD_PARTY_PACKAGE_NAME = "com.fca.uconnect";

    /**
     * Constant for Tab Sequence Name
     */
    public static final String TAB_APP_NAME = "VehicleTabAppName";

    /**
     * Constant for Tab Sequence Resource Name
     */
    public static final String TAB_SEQ_NAME_RESOURCE = "VehicleTabAppNameResource";

    /**
     * Constant for Tab Sequence Resource Name
     */
    public static final String TAB_APP_NAME_VALUE = "VehicleTabAppNameValue";

    /**
     * Constant for Tab Sequence No
     */
    public static final String TAB_SEQ_NO = "VehicleTabAppSeq";

    /**
     * constant used for trailer 360 camera settings navigation
     */
    public static final String VEHICLE_360CAMERAS_EXTRA = "extra_navigate_trailer_360_settings";

    /**
     * Constant for keypad title key.
     */
    public static final String TRAILER_KEYPAD_POPUP_TITLE_KEY = "trailer_keypad_title_key";

    /**
     * KeyStrings Strings
     */
    public static final String BTN_ONE = "1";
    public static final String BTN_TWO = "2";
    public static final String BTN_THREE = "3";
    public static final String BTN_FOUR = "4";
    public static final String BTN_FIVE = "5";
    public static final String BTN_SIX = "6";
    public static final String BTN_SEVEN = "7";
    public static final String BTN_EIGHT = "8";
    public static final String BTN_NINE = "9";
    public static final String BTN_ZERO = "0";
    public static final String BTN_PLUS = "+";
    public static final String BTN_MINUS = "-";

    /**
     * Initialize a string for short cut ID.
     */
    public static final int INVALID_CONTROL_ID = 0;

    /**
     * Hmi constant to hold control Id of Control Item
     */
    public static final String CONTROL_ITEM_ID = "control_item_id";

    /**
     * Hmi constant to hold control shortcut Id of Control Item
     */
    public static final String CONTROL_SHORTCUT_ID = "shortcut_id";

    /**
     * String constant hmi resources project.
     */
    public static final String PACKAGE_NAME = "hmi.common.resources";

    /**
     * String constant comma delimiter.
     */
    public static final String COMMA_DELIMITER = ",";

    /**
     * Constant for edit mode.
     */
    public static final String EXTRA_EDIT_MODE = "edit_mode";

    /**
     * Constant for external update.
     */
    public static final String EXTRA_EXTERNAL_UPDATE = "external_update";

    /**
     * Flag used for updating the shortcut
     */
    public static final String EXTRA_SHORTCUT_IS_UPDATED = "is_updated";

    /**
     * Initialize a string for recovery mode.
     */
    public static final String EXTRA_SHORTCUT_RECOVERY_MODE = "recovery_mode";

    /**
     * Constant string for profile
     */
    public static final String CHAR_STRING_PROFILE = " your'";

    /**
     * Constant string for french
     */
    public static final String FRENCH_STRING_VALUE = "fr";

    /**
     * Constant string for Arabic
     */
    public static final String ARABIC_STRING_VALUE = "ar";

    /**
     * Constant string for spanish
     */
    public static final String SPANISH_STRING_VALUE = "es";

    /**
     * Constant string for russian
     */
    public static final String RUSSIAN_STRING_VALUE = "ru";

    /**
     * Constant string for Portugal
     */
    public static final String PORTUGAL_STRING_VALUE = "pt";

    /**
     * Constant string for Portugal
     */
    public static final String DEUTSCH_STRING_VALUE = "de";

    /**
     * Constant string for Italian
     */
    public static final String ITALIAN_STRING_VALUE = "it";

    /**
     * Constant string for Polish
     */
    public static final String POLISH_STRING_VALUE = "pl";

    /**
     * Constant string for Turkish
     */
    public static final String TURKISH_STRING_VALUE = "tr";

    /**
     * Constant string for DUTCH
     */
    public static final String DUTCH_STRING_VALUE = "nl";

    /**
     * Constant string for English
     */
    public static final String ENGILISH_GB_STRING_VALUE = "en_gb";


    /**
     * Constant value  for ten point two five radio text width
     */
    public static final float TEN_POINT_TWO_FIVE_WIDTH = 0.52F;

    /**
     * Constant value  for ten point two five radio text width
     */
    public static final float TEN_POINT_TWO_FIVE_DEFAULT_WIDTH = 0.35f;

    /**
     * Constant value  for ten point one radio text width
     */
    public static final float TEN_POINT_ONE_WIDTH = 0.47F;


    /**
     * Constant for psi factor.
     */
    public static final float PSI_FACTOR = 0.0145F;


    /**
     * Constant for maximum psi value to send V-CPU.
     */
    public static final float MAX_PSI_VALUE = 255F;


    /**
     * Constant for maximum kPa value to send V-CPU.
     */
    public static final float MAX_KPA_VALUE = 1758F;


    /**
     * Constant for default psi value set in HU.
     */
    public static final float DEFAULT_PSI_VALUE_STFA = 0F;

    /**
     * Hmi constant to hold clock setting extra
     */
    public static final String EXTRA_SELECT_TIRE_ALERT_SETTINGS = "_extra_item_position_";

    /**
     * Constant to hold the action intent to launch Ev Tab
     */
    public static final String ACTION_STFA_LAUNCH = "5/6";

    /**
     * Constant to hold country name USA.
     */
    public static final String COUNTRY_USA = "usa";

    /**
     * Constant to hold country name others.
     */
    public static final String COUNTRY_OTHERS = "others";

    /**
     * Constant string for Intent action
     */
    public static final String INTENT_ACTION = "android.intent.action.MAIN";

    /**
     * Constant string for Intent category
     */
    public static final String INTENT_CATEGORY = "android.intent.category.LAUNCHER";

    /**
     * Variable is to hold the preference key name.
     */
    public static final String PREFS_KEY_TRAILER = "trailer_key";

    /**
     * Variable is to hold the preference key trailer number.
     */
    public static final String PREFS_KEY_TRAILER_NUMBER = "trailer_no_key";

    /**
     * Variable is to hold the preference key EC Mirror.
     */
    public static final String PREFS_KEY_EC_MIRROR = "ec_mirror_key";

    /**
     * Constant for default int value three.
     */
    public static final int DEFAULT_INT_VALUE_THREE = 3;

    /**
     * Constant for default int value nine.
     */
    public static final int DEFAULT_INT_VALUE_NINE = 9;

    /**
     * Constant for maximum length.
     */
    public static final int MAX_LENGTH_INCH = 636;

    /**
     * Constant for maximum width.
     */
    public static final int MAX_WIDTH_INCH = 102;

    /**
     * Constant for maximum height.
     */
    public static final int MAX_HEIGHT_INCH = 162;

    /**
     * Constant value for action ACTION_ACTIVITY_FINISH .
     */
    public static final String ACTION_ACTIVITY_FINISH = "action_finish";

    /**
     * Constant value to check enable/disable status of widget shortcut.
     */
    public static final String WIDGET_SHORTCUT_STATUS = "widget_shortcut_status";

    /**
     * Constant for minimum time gap between item clicks.
     */
    public static final int MIN_CLICK_TIME_GAP = 100;


    /**
     * Constant for select a control page position.
     */
    public static final int SELECT_CONTROL_PAGE_POSITION = 4;

    /**
     * Constant for Visibility of Views
     */
    public @interface Visibility {
        int VIEW_VISIBLE = 0;
        int VIEW_INVISIBLE = 1;
    }

    /**
     * Constant for Tire Pressure Max & Min
     */
    public @interface Range {
        int MAX = 0;
        int MIN = 1;
    }

    /**
     * Constant for Tire Pressure Front & Rear Axles
     */
    public @interface Axle {
        int FRONT = 0;
        int REAR = 1;
    }

    /**
     * Id for Vehicle property.
     */
    public @interface TripPropertyId {
        int VEHICLE_TRIP_VIEW = 0;
        int VEHICLE_TRIP_ID = 1;
        int VEHICLE_CHANGED_TRIP_ID = 2;
        int EXTERNAL_INPUT_KEY = 3;
    }

    /**
     * Id for Vehicle property.
     */
    public @interface ScreenPropertyId {
        int SCREEN_SIZE = 1010;
    }

    /**
     * Id for Trip View.
     */
    public @interface TripViewId {
        int TRIP_LIST_VIEW = 0;
        int TRIP_DETAIL_VIEW = 1;
    }

    public @interface TripDetailListParam {
        int MARGIN_TOP = 20;
        int MARGIN_LEFT = 10;
    }

    /**
     * Id for Vehicle Settings property.
     */
    @IntDef({SettingsPropertyId.VEHICLE_SETTINGS_VIEW,
            SettingsPropertyId.VEHICLE_SETTINGS_ID,
            SettingsPropertyId.VEHICLE_CHANGED_SETTINGS_ID,
            SettingsPropertyId.DRIVER_DISTRACTION,
            SettingsPropertyId.EXTERNAL_INPUT_KEY,
            SettingsPropertyId.AUDIO_SETTINGS,
            SettingsPropertyId.VEHICLE_SETTING_DISPLAY})
    @Retention(RetentionPolicy.SOURCE)
    public @interface SettingsPropertyId {
        int VEHICLE_SETTINGS_VIEW = 0;
        int VEHICLE_SETTINGS_ID = 1;
        int VEHICLE_CHANGED_SETTINGS_ID = 2;
        int DRIVER_DISTRACTION = 3;
        int EXTERNAL_INPUT_KEY = 4;
        int AUDIO_SETTINGS = 5;
        int VEHICLE_SETTING_DISPLAY = 6;
        int VEHICLE_TIMEOUT_SCREEN = 7;
        int VEHICLE_RESET_TIMEOUT_SCREEN = 8;
    }

    /**
     * Id for Settings View.
     */
    public @interface SettingsViewId {
        int VEHICLE_SETTINGS_LIST_VIEW = 0;
        int VEHICLE_DETAIL_LIST_VIEW = 1;
        int VEHICLE_DETAIL_SELECTION_LIST_VIEW = 2;
        int BALANCE_FADE = 3;
        int EQUALIZER = 4;
        int SPEED_ADJUSTED_VOLUME = 5;
        int SURROUND_SOUND = 6;
        int LOUDNESS = 7;
        int AUX_VOLUME_OFFSET = 8;
        int AUTO_PLAY = 9;
        int AUTO_ON_RADIO = 10;
        int RADIO_OFF_WITH_DOOR = 11;
        int VOLUME_ADJUSTMENT = 12;
        int BALANCE_FADE_BALANCE = 13;
        int BALANCE_FADE_FADE = 14;
        int EQUALIZER_BASS = 15;
        int EQUALIZER_MIDDLE = 16;
        int EQUALIZER_TERBLE = 17;
        int VERSION_BUILD_NUMBER = 18;
        int VERSION_ANDROID_VERSION = 19;
        int VERSION_SECURITY_PATCH_LEVEL = 20;
        int VERSION_KERNEL_VERSION = 21;
        int VERSION_DEVICE_MODEL = 22;
        int THIRD_PARTY_LICENSES = 23;
        int ENCRYPT_TRUSTED_CREDENTIALS = 24;
        int ENCRYPT_DEVICE = 25;
        int AUDIO_SETTINGS = 26;
        int SYSTEM_WEBVIEW_LICENSES = 27;
        int SET_TARGET_TIRE_PRESSURE = 28;
        int SET_UP_ALL_TIRE = 29;
        int REPLACE_SIGNGLE = 30;
        int TIRE_PRESSURE_MONITOR = 31;
        int TIRE_PRESSURE_SENSOR = 32;
        int TIRE_PRESSURE_FILL_ALERT = 33;
        int TIRE_PRESSURE_PRESET = 34;
        int VEHICLE_CONTROL_SHORTCUT_VIEW = 35;

    }


    /**
     * Types of Control options.
     */
    public @interface ControlsOptionType {
        int TYPE_SHORTCUT = 0;
        int TYPE_BUTTON = 1;
    }

    /**
     * Status of Control tab.
     */
    public @interface ControlsTabStatus {
        int UNAVAILABLE = 0;
        int AVAILABLE = 1;
    }

    /**
     * Id for Settings List Item.
     */
    public @interface ToggleSelection {
        int CHECKED = 1;
        int NOT_CHECKED = 0;
    }

    /**
     * Id for Info List Item.
     */
    public @interface InfoSelectionButtonType {
        int BUTTON_TYPE_RADIO = 0;
        int BUTTON_TYPE_SELECTOR = 1;
        int BUTTON_TYPE_SELECT = 2;
        int BUTTON_TYPE_TOGGLE = 3;


    }

    /**
     * Status for control list items.
     */
    public @interface ControlStatus {
        int SELECTED = 1;
        int NOT_SELECTED = 0;
        int DISABLED = 2;
    }

    /**
     * Availability status for control list items.
     */
    public @interface ControlAvailablityStatus {
        int OFF = 0;
        int ON = 1;
        int UNAVAILABLE = 2;
    }

    /**
     * Margin constants for setting detail list
     */
    public @interface SettingDetailListParam {
        int MARGIN_TOP = 20;
        int MARGIN_LEFT = 48;
        int MARGIN_RIGHT = 10;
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
     * Margin constants for index
     */
    public @interface ShortcutListItemIndex {
        int CONTROL_ID = 0;
        int CONTROL_TYPE = 1;
        int CONTROL_DRAWABLE_KEY = 2;
        int CONTROL_TITLE_KEY = 3;
        int CONTROL_ENABLED_STATUS = 4;
        int CONTROL_SHORTCUT_ID = 5;
    }

    /*return mControlId + "," + mType + "," + mDrawableId + "," + mTitleKey + "," + mEnabledStatus
                + "," + mControlShortcutId;*/

    /**
     * Constant to load specific screen using extra
     */
    @IntDef({ShortcutPageId.TRIP_A_DETAIL_PAGE,
            ShortcutPageId.TRIP_B_DETAIL_PAGE,
            ShortcutPageId.SETTING_MAIN_LIST,
            ShortcutPageId.TRIP_MAIN_LIST,
            ShortcutPageId.SETTING_MY_PROFILE_DETAIL_PAGE,
            ShortcutPageId.SETTING_NOTIFICATION_PAGE,
            ShortcutPageId.VEHICLE_CONTROL_TAB,
            ShortcutPageId.EV_TAB,
            ShortcutPageId.VEHICLE_CAMERA_TAB,
            ShortcutPageId.VEHICLE_SVC_SETTINGS_PAGE})
    @Retention(RetentionPolicy.SOURCE)
    public @interface ShortcutPageId {
        int TRIP_A_DETAIL_PAGE = 1;
        int TRIP_B_DETAIL_PAGE = 2;
        int SETTING_MAIN_LIST = 3;
        int TRIP_MAIN_LIST = 4;
        int SETTING_MY_PROFILE_DETAIL_PAGE = 5;
        int SETTING_NOTIFICATION_PAGE = 6;
        int VEHICLE_CONTROL_TAB = 8;
        int EV_TAB = 9;
        int VEHICLE_CAMERA_TAB = 10;
        int VEHICLE_SVC_SETTINGS_PAGE = 11;
    }

    /**
     * Keys for Shared Preference data
     */
    public @interface Preferences {
        String KEY_SHORTCUT_MAP = "prefs_shortcut_map";
    }

    /**
     * Id for Settings detail Item extra.
     */
    public @interface SettingDetailExtra {
        int CLOCK_AND_DATE_SETTING = 1;
        int MY_PROFILE_SETTING = 2;
        int NOTIFICATION_SETTING = 3;
        int ENCRYPT_TRUSTED_CREDENTIALS_SYSTEM = 4;
    }

    /**
     * Id for the constants to show the display status of Setting Screen.
     */
    @IntDef({SettingScreenDisplay.NOT_ACTIVE_SCREEN,
            SettingScreenDisplay.ACTIVE_SCREEN})
    @Retention(RetentionPolicy.SOURCE)
    public @interface SettingScreenDisplay {
        int NOT_ACTIVE_SCREEN = 0;
        int ACTIVE_SCREEN = 1;
    }

    /**
     * Application Color constants
     */
    public @interface ColorConst {
        String COLOR_AVAILABLE = "color_available";
        String COLORBACKGROUND = "colorBackground";
        String COLOR_BACKGROUND_LIGHT = "color_background_light";
        String COLOR_BACKGROUND_MENU = "color_background_menu";
        String COLOR_BACKGROUND_PRIMARY = "color_background_primary";
        String COLOR_BACKGROUND_PRIMARY_SCREEN = "color_background_primary_screen";
        String COLOR_BACKGROUND_SECONDARY = "color_background_secondary";
        String COLOR_BACKGROUND_SECONDARY_SCREEN_85 = "color_background_secondary_screen_85";
        String COLOR_BACKGROUND_SECONDARY_SCREEN_60 = "color_background_secondary_screen_60";
        String COLOR_BACKGROUND_STATUSBAR = "color_background_statusbar";
        String COLOR_COMFORT_COOL = "color_comfort_cool";
        String COLOR_BASE = "color_master_foreground_active_1";
        String COLOR_DISABLED = "color_list_item_disabled_fg_text_color_1";
        String COLOR_DIVIDER = "color_master_background_active_4";
        String COLOR_SELECTED = "color_master_background_highlight_1";
        String COLOR_SELECTED_SCREEN_60 = "color_selected_screen_60";
        String COLOR_TRANSPARENT = "color_master_transparent";
        String COLOR_SILVER = "color_silver";
        String COLOR_ENABLED = "color_list_item_fg_text_color_1";
    }

    /**
     * Constant to load specific screen using extra
     */
    @IntDef({
            PreviousPageId.NO_SCREEN_SELECTED,
            PreviousPageId.SETTING_MAIN_LIST,
            PreviousPageId.TRIP_MAIN_LIST,
            PreviousPageId.CONTROL_MAIN_LIST,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface PreviousPageId {
        int NO_SCREEN_SELECTED = 0;
        int SETTING_MAIN_LIST = 1;
        int TRIP_MAIN_LIST = 2;
        int CONTROL_MAIN_LIST = 3;
    }

    /**
     * Constant to handle enter/exit feature
     */
    @IntDef({
            Operation.EXIT,
            Operation.ENTER
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface Operation {
        int EXIT = 0;
        int ENTER = 1;
    }

    /**
     * Constant to handle Multipager tab reset
     */
    @IntDef({
            TabPosition.CAMERA_WITHOUT_TRIP,
            TabPosition.CONTROL_WITHOUT_TRIP,
            TabPosition.SETTINGS_WITHOUT_CONTROL,
            TabPosition.SETTINGS_WITHOUT_CONTROL_AND_TRIP
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface TabPosition {
        int CAMERA_WITHOUT_TRIP = 5;
        int CONTROL_WITHOUT_TRIP = 6;
        int SETTINGS_WITHOUT_CONTROL = 7;
        int SETTINGS_WITHOUT_CONTROL_AND_TRIP = 8;
    }

    /**
     * Constant for Camera shortcut
     */
    @IntDef({
            CameraType.REAR_VIEW_CAMERA_ANALOG,
            CameraType.REAR_VIEW_CAMERA_DIGITAL,
            CameraType.SURROUND_VIEW_CAMERA,
            CameraType.FORWARD_FACING_CAMERA,
            CameraType.CARGO_CAMERA,
            CameraType.AUX_CAMERA_1,
            CameraType.AUX_CAMERA_2,
            CameraType.FAMCAM,
            CameraType.TRG,
            CameraType.TRAILER_SURROUND_CAM,
            CameraType.TRAILER_SURROUND_REAR_VIEW,
            CameraType.TRAILER_SURROUND_FRONT_VIEW,
            CameraType.TRAILER_SURROUND_LEFT_VIEW,
            CameraType.TRAILER_SURROUND_RIGHT_VIEW,
            CameraType.LEFT_MIRROR_VIEW,
            CameraType.RIGHT_MIRROR_VIEW,
            CameraType.TOP_PLUS_FRONT_CAMERA,
            CameraType.TOP_PLUS_REAR_CAMERA,
            CameraType.FRONT_CROSS_PATH_CAMERA,
            CameraType.REAR_CROSS_PATH_CAMERA
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface CameraType {
        int REAR_VIEW_CAMERA_ANALOG = 1;
        int REAR_VIEW_CAMERA_DIGITAL = 2;
        int SURROUND_VIEW_CAMERA = 3;
        int FORWARD_FACING_CAMERA = 4;
        int CARGO_CAMERA = 5;
        int AUX_CAMERA_1 = 6;
        int AUX_CAMERA_2 = 7;
        int FAMCAM = 16;
        int TRG = 15;
        int TRAILER_SURROUND_CAM = 10;
        int TRAILER_SURROUND_REAR_VIEW = 11;
        int TRAILER_SURROUND_FRONT_VIEW = 12;
        int TRAILER_SURROUND_LEFT_VIEW = 13;
        int TRAILER_SURROUND_RIGHT_VIEW = 14;
        int LEFT_MIRROR_VIEW = 8;
        int RIGHT_MIRROR_VIEW = 9;
        int TOP_PLUS_FRONT_CAMERA = 17;
        int TOP_PLUS_REAR_CAMERA = 18;
        int FRONT_CROSS_PATH_CAMERA = 19;
        int REAR_CROSS_PATH_CAMERA = 20;

    }

    /**
     * Constants for Navigation key value.
     */
    @StringDef({
            NavSettingsValue.NAV_LAUNCH_VALUE_SHOW,
            NavSettingsValue.NAV_LAUNCH_VALUE_MAPVIEW,
            NavSettingsValue.NAV_LAUNCH_VALUE_ROUTING,
            NavSettingsValue.NAV_LAUNCH_VALUE_SOUNDS,
            NavSettingsValue.NAV_LAUNCH_VALUE_GENERAL
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface NavSettingsValue {
        String NAV_LAUNCH_VALUE_SHOW = "show";
        String NAV_LAUNCH_VALUE_MAPVIEW = "mapview";
        String NAV_LAUNCH_VALUE_ROUTING = "routing";
        String NAV_LAUNCH_VALUE_SOUNDS = "sounds";
        String NAV_LAUNCH_VALUE_GENERAL = "general";
    }


    /**
     * All brand config type constants will be added here.
     */
    @IntDef({

            BrandConfig.UNBRANDED,
            BrandConfig.FIAT,
            BrandConfig.LANCIA,
            BrandConfig.ALFA_ROMEO,
            BrandConfig.FIAT_PROFESSIONAL,
            BrandConfig.ABARTH,
            BrandConfig.MASERATI,
            BrandConfig.FERRARI,
            BrandConfig.CHRYSLER,
            BrandConfig.DODGE,
            BrandConfig.JEEP,
            BrandConfig.RAM,
            BrandConfig.SRT,
            BrandConfig.PSA_CITROEN,
            BrandConfig.PSA_PEUGEOT,
            BrandConfig.FORD,

    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface BrandConfig {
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
        int PSA_CITROEN = 13;
        int PSA_PEUGEOT = 14;
        int FORD = 15;
    }

    /**
     * Constant for DualRearWheel status
     */
    @IntDef({
            DualRearWheel.ABSENT,
            DualRearWheel.PRESENT
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface DualRearWheel {
        int ABSENT = 0;
        int PRESENT = 1;
    }

    /**
     * Constant for Power Side Step status
     */
    @IntDef({
            PowerSideStep.NOT_PRESSED,
            PowerSideStep.DEPLOY,
            PowerSideStep.RETRACT,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface PowerSideStep {
        int NOT_PRESSED = 0;
        int DEPLOY = 1;
        int RETRACT = 2;
    }

    /**
     * Constants for CmdIgnSts in G.Cherokee
     */
    @IntDef({
            CmdIgnStsWl.IGN_LK,
            CmdIgnStsWl.IGN_OFF_ACC,
            CmdIgnStsWl.IGN_RUN,
            CmdIgnStsWl.IGN_START,
            CmdIgnStsWl.SNA
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface CmdIgnStsWl {
        int IGN_LK = 1;
        int IGN_OFF_ACC = 3;
        int IGN_RUN = 4;
        int IGN_START = 5;
        int SNA = 7;
    }

    /**
     * Constant for Power Side Step status
     */
    @IntDef({
            ThirdHeadRest.ZERO,
            ThirdHeadRest.ONE,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface ThirdHeadRest {
        int ZERO = 0;
        int ONE = 1;

    }

    /**
     * Constants for CmdIgnSts in PNet
     */
    @IntDef({
            CmdIgnStsPNet.IGN_LK,
            CmdIgnStsPNet.IGN_OFF_ACC,
            CmdIgnStsPNet.IGN_RUN,
            CmdIgnStsPNet.IGN_START,
            CmdIgnStsPNet.SNA
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface CmdIgnStsPNet {
        int IGN_LK = 0;
        int IGN_OFF_ACC = 3;
        int IGN_RUN = 4;
        int IGN_START = 5;
        int SNA = 7;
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
    }

    /**
     * Id for KeySensePopup Operation.
     */
    @IntDef({
            KeySenseStatus.SUCCESS,
            KeySenseStatus.FAIL,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface KeySenseStatus {
        int SUCCESS = 1;
        int FAIL = 0;
    }


    /**
     * Id for KeySense invalid pin entry handel Operation.
     */
    @IntDef({
            KeySenseTimer.RUNNING,
            KeySenseTimer.STOP,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface KeySenseTimer {
        int RUNNING = 1;
        int STOP = 0;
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
     * Id for ControlBindMode.
     */
    @IntDef({
            ControlBindMode.CONTROL,
            ControlBindMode.CONTROL_SHORTCUT,
            ControlBindMode.STFA,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface ControlBindMode {
        int CONTROL = 0;
        int CONTROL_SHORTCUT = 1;
        int STFA = 2;
    }

    /**
     * Id for ControlBindMode.
     */
    @IntDef({
            TrailerTypeValue.CONVENTIONAL,
            TrailerTypeValue.GOOSNECK,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface TrailerTypeValue {
        int CONVENTIONAL = 7000;
        int GOOSNECK = 7001;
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
}