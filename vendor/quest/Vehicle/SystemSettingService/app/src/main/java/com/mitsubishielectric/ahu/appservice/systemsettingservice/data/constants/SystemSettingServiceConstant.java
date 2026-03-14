/**
 * @file       SystemSettingServiceConstant.java
 * @brief      Contains constants values for System Setting service.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sarita
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants;

import androidx.annotation.IntDef;
import androidx.annotation.StringDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;


/**
* @brief  Contains constants values for System Setting service.
*/
public final class SystemSettingServiceConstant {

    /**
     * Constant defining TAG used in Logger.
     */
    public static final String TAG = "SYSTEM_SETTING_SERVICE";

    /**
     * Constant defining GPS TAG used in Logger.
     */
    public static final String GPS_TIME_TAG = "GPS_TIME";

    /**
     * Constant defining Date Time Offset TAG used in Logger.
     */
    public static final String DATE_TIME_OFFSET_TAG = "DATE_TIME_OFFSET";

    /**
     * Constant to denote binder type.
     */
    public static final String BINDER_TYPE = "binderType";

    /**
     * Constant for default int value.
     */
    public static final int DEFAULT_BUNDLE_INT_VALUE = 0;

    /**
     * Constant for Vehicle Speed Three mph.
     */
    public static final double VEHICLE_SPEED_THREE_MPH_TO_KMPH = 620.16;

    /**
     * Constant defining package for FeatureSetService.
     */
    public static final String FEATURE_SET_SERVICE_PACKAGE_NAME =
            "com.mitsubishielectric.ahu.appservice.featuresetservice";

    /**
     * Constant for the vehicle app package name
     */
    public static final String VEHICLE_PACKAGE_NAME = "com.mitsubishielectric.ahu.app.vehicle";

    /**
     * Constant defining class name for FeatureSetService.
     */
    public static final String FEATURE_SET_SERVICE_CLASS_NAME = ".FeatureSetService";

    /**
     * Constant to denote system setting service package name.
     */
    public static final String SYSTEM_SETTING_SERVICE_PACKAGE_NAME =
            "com.mitsubishielectric.ahu.appservice.systemsettingservice";

    /**
     * Constant to indicate service class name
     */
    public static final String CLASS_NAME
            = "com.mitsubishielectric.ahu.appservice.systemsettingservice.SystemSettingService";

    /**
     * Constant to indicate Toro FCC Id
     */
    public static final String TORO_FCC_ID = "UJHR1LOW";

    /**
     * Constant to indicate Credential package name.
     */
    public static final String CREDENTIAL_PACKAGE_NAME = "com.android.certinstaller";

    /**
     * Constant to indicate Credential class name.
     */
    public static final String CREDENTIAL_CLASS_NAME = "com.android.certinstaller.CertInstallerMain";

    /**
     * Constant to indicate Credential action.
     */
    public static final String CREDENTIAL_ACTION = "android.credentials.INSTALL";

    /**
     * Constant for keeping the AppManagerService package name.
     */
    public static final String APP_MANAGER_PACKAGE_NAME
            = "com.fca.uconnectservice";

    /**
     * Constant for keeping the AppManagerService service name.
     */
    public static final String APP_MANAGE_SERVICE_NAME
            = "com.fca.uconnectservice.AppManagerService";

    /**
     * Constant to hold the value of ack timeout
     */
    public static final int ACK_TIMEOUT = 5000;

    /**
     * Constant to hold the theme ID
     * Don't use kind values between 3140 to 3150
     */
    public static final int THEME_ID = 3140;


    /**
     * Constant to hold the value of response time
     */
    public static final int RESPONSE_TIME = 750;

    /**
     * Constant to hold the value of ack timeout
     */
    public static final int ACK_TIMEOUT_VALUE = 1500;

    public static final int INITIAL_DEFAULT_LANGUAGE_VALUE = 11;

    /**
     * Constant for ignition status on.
     */
    public static final byte IGNITION_ON = 0x04;

    /**
     * Constant to hold the value of int.
     */
    public static final int INVALID_INT_VALUE = -1;

    /**
     * Constant for initial value.
     */
    public static final int INITIAL_VALUE = 0;

    /**
     * Constant for default int value.
     */
    public static final int DEFAULT_INT_VALUE = 0;

    /**
     * Constant for initial value one.
     */
    public static final int INITIAL_VALUE_ONE = 1;

    /**
     * Constant for initial value two.
     */
    public static final int INITIAL_VALUE_TWO = 2;

    /**
     * Constant for value five.
     */
    public static final int VALUE_FIVE = 5;

    /**
     * Constant for initial value six.
     */
    public static final int INITIAL_VALUE_SIX = 6;

    /**
     * Constant for initial value four.
     */
    public static final int INITIAL_VALUE_FOUR = 4;

    /**
     * Constant for initial value eight.
     */
    public static final int INITIAL_VALUE_EIGHT = 8;

    /**
     * Constant for max month value
     */
    public static final int MAX_MONTH_VALUE = 12;

    /**
     * Constant for max day date value
     */
    public static final int MAX_DAY_VALUE = 31;

    /**
     * Constant for hour value in 24h time format
     */
    public static final int MAX_24_HOUR_VALUE = 23;

    /**
     * Constant for minute value
     */
    public static final int MAX_MINUTE_VALUE = 59;

    /**
     * Constant to hold phone status false.
     */
    public static final int DEFAULT_PHONE_VALUE_FALSE = 0;

    /**
     * Constant to hold zero index value.
     */
    public static final int INDEX_ZERO = 0;

    /**
     * Constant to hold phone status true.
     */
    public static final int DEFAULT_PHONE_VALUE_TRUE = 1;

    /**
     * Constant for IPC time Timeout.
     **/
    public static final int IPC_TIME_TIMEOUT = 1500;

    /**
     * Location update timeout
     */
    public static final int LOCATION_UPDATE_TIME_TIMEOUT = 5000;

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
     * Constant for Telematic Vehicle Setup timeout for WL.
     */
    public static final int TELEMATIC_VEHICLE_SETUP_TIMEOUT_WL = 1500;

    /**
     * Constant for Telematic Vehicle Setup timeout for Non WL.
     */
    public static final int TELEMATIC_VEHICLE_SETUP_TIMEOUT_NON_WL = 10000;

    /**
     * Constant for the value of one milli sec.
     */
    public static final int SEC_TO_MILLI_SEC = 1000;

    /**
     * Unix epoch offset for GPS epoch Jan. 6, 1980 in second
     */
    public static final long UNIX_EPOCH_OFFSET_JAN_6_1980_SECONDS = 315964800;

    /**
     * Constant to hold the value of one minute in sec
     */
    public static final int ONE_MIN_TO_SEC = 60;

    /**
     * Constant for pop up timeout.
     */
    public static final int POPUP_TIMEOUT = 0;

    /**
     * Constant for driver distraction pop up timeout.
     */
    public static final int DRIVER_DISTRACTION_POPUP_TIMEOUT = 3;

    /**
     * Constant for abnormal temperature pop up timeout.
     */
    public static final int ABNORMAL_TEMP_POPUP_TIMEOUT = 10;

    /**
     * Constant for abnormal temperature timer timeout.
     */
    public static final int ABNORMAL_TEMP_TIMER_TIMEOUT = 10000;

    /**
     * Constant for Category 2 Popup priority.
     */
    public static final int POPUP_PRIORITY_CAT_2 = 3;

    /**
     * Constant for Category 3 Popup priority.
     */
    public static final int POPUP_PRIORITY_CAT_3 = 2;

    /**
     * Constant for dd popup priority.
     */
    public static final int DD_POPUP_PRIORITY = 6;

    /**
     * Constant for popup display popup status dispose.
     */
    public static final int DISPLAY_STATUS_DISPOSE = 2;

    /**
     * Constant for invalid popup receipt number.
     */
    public static final int INVALID_RECEIPT_NUMBER = -1;

    /**
     * Constant for DayNightModeStatus position.
     */
    public static final int DAY_NIGHT_MODE_STATUS_POSITION = 0;
    /**
     * Constant for DayNightModeStatus position.
     */
    public static final int FUEL_SAVER_DISPLAY_IN_CLUSTER_POSITION = 3;

    /**
     * Constant for CPU COM Language position.
     */
    public static final int LANGUAGE_POSITION = 18;
    /**
     * Constant for CPU COM GWC_I3 Language position.
     */
    public static final int LANGUAGE_POSITION_GWC = 6;

    /**
     * Constant for CPU COM FORMAT_12-24 position.
     */
    public static final int FORMAT_12_24_POSITION = 19;

    /**
     * Constant for CPU COM PAM_ALERT_MODE position.
     */
    public static final int PAM_ALERT_MODE = 20;


    /**
     * Constant for CPU COM PAM_ALERT_FRONT_VOLUME position.
     */
    public static final int PAM_ALERT_FRONT_VOLUME = 21;

    /**
     * Constant for CPU COM PAM_ALERT_RARE_VOLUME position.
     */
    public static final int PAM_ALERT_REAR_VOLUME = 22;

    /**
     * Constant for CPU COM PHONE_REPETITION position.
     */
    public static final int PHONE_REPETITION = 23;

    /**
     * Constant for CPU COM NAV_REPETITION position.
     */
    public static final int NAV_REPETITION = 27;

    /**
     * Constant for CPU COM PAM_ALERT_RARE_VOLUME position.
     */
    public static final int PHONE_REPETITION_INDEX = 23;

    /**
     * Constant defining Geolocation popup TAG used in Logger.
     */
    public static final String GEOLOCATION_POPUP_TAG = "GEOLOCATION_POPUP";

    /**
     * Constant for CPU COM PAM_ALERT_RARE_VOLUME position.
     */
    public static final int AUDIO_REPETITION_INDEX = 24;

    /**
     * Constant for default byte value FF.
     */
    public static final byte DEFAULT_BYTE_VALUE_FF = (byte) 0xFF;

    /**
     * Constant for default year.
     */
    public static final int DEFAULT_YEAR = 2021;

    /**
     * Constant for max default year.
     */
    public static final int MAX_DEFAULT_YEAR = 2099;

    /**
     * Constant for max HU default year.
     */
    public static final int MAX_HU_DEFAULT_YEAR = 3000;

    /*
     * Constant for the max calender month value
     */
    public static final int MAX_CALENDER_MONTH_VALUE = 11;

    /**
     * Constant for min default year.
     */
    public static final int MIN_DEFAULT_YEAR = 2010;

    /**
     * Constant for default year.
     */
    public static final int DATE_RANGE = 2000;

    /**
     * Constant for default month.
     */
    public static final int DEFAULT_MONTH = 0;

    /**
     * Constant for default day.
     */
    public static final byte DEFAULT_DAY = 1;

    /**
     * Constant for default hour.
     */
    public static final int DEFAULT_HOUR = 0;

    /**
     * Constant for default minute.
     */
    public static final byte DEFAULT_MINUTE = 0;

    /**
     * Constant for default second.
     */
    public static final byte DEFAULT_SECOND = 0;

    /**
     * Constant for default milli seconds.
     */
    public static final byte DEFAULT_MILLISECOND = 0;

    /**
     * Constant for default offset value.
     */
    public static final long DEFAULT_OFFSET_VALUE = 0L;

    /**
     * Constant for SNA.
     */
    public static final int SNA = 0xff;

    /**
     * Constant for ZERO Index.
     */
    public static final int ZERO_INDEX = 0;

    /**
     * Constant for FIRST Index.
     */
    public static final byte FIRST_INDEX = 1;

    /**
     * Constant for SECOND Index.
     */
    public static final byte SECOND_INDEX = 1;

    /**
     * Constant for size zero.
     */
    public static final int SIZE_ZERO = 0;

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
     * Constant for Set Char Sequence Method name
     */
    public static final String SET_CHAR_SEQ_METHOD_NAME = "setText";

    /**
     * Constant for Set setBackgroundResource Method name
     */
    public static final String SET_BG_CHAR_SEQ_METHOD_NAME = "setBackgroundResource";

    /**
     * Constant for Set App Drawer Favourite Applications Key
     */
    public static final String APP_DRAWER_FAVOURITE_APPS_KEY = "favourite_applications";

    /**
     * Constant value to store the max seek bar value for volume adjustment.
     */
    public static final int VOLUME_MAXVAL = 38;

    /**
     * Constant value to store the min seek bar value for volume adjustment.
     */
    public static final int VOLUME_MINVAL = 0;

    /**
     * Constant for OperationModeSts position.
     */
    public static final int OPERATION_MODE_STATUS_POSITION = 0;

    /**
     * Constant for CmdIgnSts position.
     */
    public static final int CMD_IGNITION_STATUS_POSITION = 0;

    /**
     * Constant for SystemState position.
     */
    public static final int CMD_SYSTEM_STATE_POSITION = 3;

    /**
     * Constant for ISM State Load Shed position.
     */
    public static final int CMD_ISM_STATE_LOAD_SHED_POSITION = 8;

    /**
     * Constant for CmdIgnSts position.
     */
    public static final int IGNITION_STATUS_POSITION = 1;

    /**
     * Constant for default Settings Value.
     * */
    public static final int DEFAULT_SETTING_VALUE = 0;

    /**
     * Constant for default Settings Value one.
     * */
    public static final int DEFAULT_SETTING_VALUE_ONE = 1;

    /**
     * Constant for default Settings Type.
     */
    public static final int DEFAULT_SETTING_TYPE = 0;

    /**
     * Constant to hold the value of Dash String.
     */
    public static final String DASH = "-";

    /**
     * Constant to hold the colon String.
     */
    public static final String COLON = ": ";

    /**
     * Constant to hold the new line String.
     */
    public static final String NEWLINE = "\n";

    /**
     * Constant ti hold the value of time array length.
     */
    public static final int TIME_DATE_ARRAY_LENGTH = 6;

    /**
     * Constant ti hold the value of time array length.
     */
    public static final int TIME_ARRAY_LENGTH = 3;

    /**
     * Constant for AOSP Enable.
     */
    public static final int AOSP_ENABLE = 1;

    /**
     * Constant for denoting PROXI Special Package value not applicable
     */
    public static final int PROXI_SPECIAL_PACKAGE_NOT_APPLICABLE = 0;

    /**
     * Constant for default zero value.
     */
    public static final int DEFAULT_AUDIO_ZERO_VALUE = 0;

    /**
     * Constant for default one value.
     */
    public static final int DEFAULT_AUDIO_ONE_VALUE = 1;

    /**
     * Constant for minimum time to close popup
     */
    public static final int MIN_POPUP_CLOSE_TIME = 2000;

    /**
     * Drawable constant
     */
    public static final String IC_POPUP_SUCCESS = "ic_popup_notification_check";

    /**
     * Drawable constant
     */
    public static final String IC_POPUP_CLOSE = "ic_popup_notification_close";

    /**
     * FCC Id drawable constant
     */
    public static final String FCC_ID_LOGO = "graphics_fcc_logo";

    /**
     * Constant string for Apostrophe
     */
    public static final String CHAR_STRING_APOSTROPHE = "'";

    /**
     * Constant empty string
     */
    public static final String EMPTY_CHAR_STRING_APOSTROPHE = " ";

    /**
     * Constant ti hold the value of Blank String.
     */
    public static final String BLANK_STRING = "";

    /**
     * Constant for setting saved priority.
     */
    public static final int SETTING_SAVED_POPUP_PRIORITY = 3;

    /**
     * Constant for setting saved pop up timeout.
     */
    public static final int SETTING_SAVED_POPUP_TIMEOUT = 5;

    /**
     * Constant for default boolean false value
     */
    public static final boolean DEFAULT_BOOLEAN_FALSE_VALUE = false;

    /**
     * Constant for default boolean true value
     */
    public static final boolean DEFAULT_BOOLEAN_TRUE_VALUE = true;

    /**
     * Constant for minimum themes count to install Theme
     */
    public static final int MIN_NO_THEMES_COUNT = 1;

    /**
     * Constant for Date and Time Shared Preference name
     */
    public static final String DATE_TIME_SHARED_PREF = "DATE_TIME";

    /**
     * Constant to hold the value of Gps time length
     */
    public static final int GPS_TIME_LENGTH = 6;

    /**
     * Constant to hold the value of year index in date and time array.
     */
    public static final int YEAR_INDEX = 0;
    /**
     * Constant for default value.
     */
    public static final byte DEFAULT_BYTE_VALUE = 0x0;


    /**
     * Constant to hold the value of month index in date and time array.
     */
    public static final int MONTH_INDEX = 1;

    /**
     * Constant to hold the value of date index in date and time array.
     */
    public static final int DATE_INDEX = 2;

    /**
     * Constant to hold the value of hour index in date and time array.
     */
    public static final int HOUR_INDEX = 3;

    /**
     * Constant to hold the value of minute index in date and time array.
     */
    public static final int MINUTE_INDEX = 4;

    /**
     * Constant to hold the value of seconds index in date and time array.
     */
    public static final int SECONDS_INDEX = 5;

    /**
     * Constant for Time serial log output string 1
     */
    public static final String TIME_SERIAL_OUTPUT_STRING_1 = "[currTime:";

    /**
     * Constant for Time serial log output string 2
     */
    public static final String TIME_SERIAL_OUTPUT_STRING_2 = "] Changed time by ";

    /**
     * Constant for battery reset.
     */
    public static final int BATTERY_RESET = 1;

    /**
     * Constant for Reset App Action
     */
    public static final String RESET_APP_ACTION = "com.fca.Uconnect.CommonApp.ACTION_HMI_RTN";

    /**
     * Constant for Reset App Package
     */
    public static final String RESET_APP_PACKAGE = "com.fca.uconnectservice";

    /**
     * Constant for Reset App Extra Request Code
     */
    public static final String RESET_APP_EXTRA_REQUEST_CODE = "com.fca.Uconnect.CommonApp.extra.REQUEST_CODE";

    /**
     * Constant for Reset App Extra Callback
     */
    public static final String RESET_APP_EXTRA_CALLBACK = "com.fca.Uconnect.CommonApp.extra.CALLBACK";

    /**
     * Constant for Reset App Request Code
     */
    public static final int RESET_APP_REQUEST_CODE = 0;

    /**
     * Constant for Reset App timeout
     */
    public static final long ACK_TIMEOUT_RESET_APP = 10000;
    public static final int RESTORE_APP = 1;
    public static final int GEOLOCATION = 2;

    /**
     * Fetch Language timeout
     */
    public static final int FETCH_LANGUAGE_TIME_TIMEOUT = 500;

    /**
     * Constant to hold the value hour value 12.
     */
    public static final int HOUR_12_VALUE = 12;

    /**
     * Constant value for GNSS correction not applicable.
     */
    public static final int GNSS_CORRECTION_NA = 0;

    /**
     * Constant value for GNSS correction applicable and inprogress.
     */
    public static final int GNSS_CORRECTION_IN_PROGRESS = 1;

    /**
     * Constant value for GNSS correction completed.
     */
    public static final int GNSS_CORRECTION_COMPLETED = 2;

    /**
     * Constant value for the time out for GNSS time correction completion.
     */
    public static final int GPS_TIME_RETRY_TIMEOUT = 50000;

    /**
     * Constant value for the time out for GNSS time correction completion.
     */
    public static final int PROXI_BODY_TYPE = 967;

    /**
     * Constant string for Portugal
     */
    public static final String PORTUGAL_STRING_VALUE = "pt";

    /**
     * Constant for reason of time change
     */
    public static final String VEHICLE_DISPLAY_THEME = "vehicle_display_theme";

    /**
     * Constant to hold the value of UJH-R1LOW-SB.
     */
    private static final String UJH_R1LOW_SB = "UJH-R1LOW-SB";

    /**
     * Constant to hold the value of UJH_R1LOW_R_SBM.
     */
    private static final String UJH_R1LOW_R_SBM = "UJH-R1LOW-R-SBM";

    /**
     * Constant to hold the value of UJH_R1LOW_R.
     */
    private static final String UJH_R1LOW_R = "UJH-R1LOW-R";

    /**
     * Constant to hold the value of UJH-R1LOW.
     */
    private static final String UJH_R1LOW = "UJH-R1LOW";



    @StringDef({
            TimeChangeReason.MANUAL,
            TimeChangeReason.GPS,
            TimeChangeReason.RVC,
            TimeChangeReason.DEFAULT,
            TimeChangeReason.IPC,
            TimeChangeReason.INVALID_YEAR})
    @Retention(RetentionPolicy.SOURCE)
    public @interface TimeChangeReason {
        String MANUAL = "Manual Setting";
        String GPS = "GPS";
        String RVC = "RVC";
        String IPC = "IPC";
        String INVALID_YEAR = "INVALID_YEAR";
        String DEFAULT = "DEFAULT";
    }

    /**
     * Constant for Date and Time Shared Preference constant
     */
    @StringDef({
            DateTimeShredPref.CURRENT_TIME_DATE,
            DateTimeShredPref.CURRENT_TIME_HOUR,
            DateTimeShredPref.CURRENT_TIME_MINUTE,
            DateTimeShredPref.CURRENT_TIME_SECONDS,
            DateTimeShredPref.CURRENT_TIME_MILLI_SECONDS,
            DateTimeShredPref.CURRENT_TIME_MONTH,
            DateTimeShredPref.CURRENT_TIME_YEAR,
            DateTimeShredPref.RTC_TIME_DATE,
            DateTimeShredPref.RTC_TIME_HOUR,
            DateTimeShredPref.RTC_TIME_MINUTE,
            DateTimeShredPref.RTC_TIME_SECONDS,
            DateTimeShredPref.RTC_TIME_MONTH,
            DateTimeShredPref.RTC_TIME_YEAR,
            DateTimeShredPref.DATE_TIME_OFFSET_INITIAL,
            DateTimeShredPref.DATE_TIME_OFFSET_MANUAL,
            DateTimeShredPref.MANUAL_TIME_SET,
            DateTimeShredPref.SYNC_TIME_WITH_GPS_STATUS})
    @Retention(RetentionPolicy.SOURCE)
    public @interface DateTimeShredPref {
        String RTC_TIME_YEAR = "RTC_TIME_YEAR";
        String RTC_TIME_MONTH = "RTC_TIME_MONTH";
        String RTC_TIME_DATE = "RTC_TIME_DATE";
        String RTC_TIME_HOUR = "RTC_TIME_HOUR";
        String RTC_TIME_MINUTE = "RTC_TIME_MINUTE";
        String RTC_TIME_SECONDS = "RTC_TIME_SECONDS";
        String CURRENT_TIME_YEAR = "CURRENT_TIME_YEAR";
        String CURRENT_TIME_MONTH = "CURRENT_TIME_MONTH";
        String CURRENT_TIME_DATE = "CURRENT_TIME_DATE";
        String CURRENT_TIME_HOUR = "CURRENT_TIME_HOUR";
        String CURRENT_TIME_MINUTE = "CURRENT_TIME_MINUTE";
        String CURRENT_TIME_SECONDS = "CURRENT_TIME_SECONDS";
        String CURRENT_TIME_MILLI_SECONDS = "CURRENT_TIME_MILLI_SECONDS";
        String DATE_TIME_OFFSET_INITIAL = "DATE_TIME_OFFSET_INITIAL";
        String DATE_TIME_OFFSET_MANUAL = "DATE_TIME_OFFSET_MANUAL";
        String MANUAL_TIME_SET = "MANUAL_TIME_SET";
        String SYNC_TIME_WITH_GPS_STATUS = "SYNC_TIME_WITH_GPS_STATUS";
    }

    /**
     * Id for AmbientLightingLevel.
     */
    @IntDef({
            State.INVALID_TIME,
            State.INITIALIZATION,
            State.PLAUSIBLE_CURRENT_TIME,
            State.NEW_SET_TIME,
            State.SNA,
            State.INCOMPLETE})

    @Retention(RetentionPolicy.SOURCE)
    public @interface State {
        byte INVALID_TIME = 0x00;
        byte INITIALIZATION = 0x01;
        byte PLAUSIBLE_CURRENT_TIME = 0x02;
        byte NEW_SET_TIME = 0x03;
        byte SNA = 0x04;
        byte INCOMPLETE = 0x05;
    }

    /**
     * Constant for Accessory_ID
     */
    @StringDef({
            AccessoryId.NR_28,
            AccessoryId.NR_MY24_28,
            AccessoryId.NR_37,
            AccessoryId.NR_39,
            AccessoryId.NR_33,
            AccessoryId.NR_36,
            AccessoryId.NR_38,
            AccessoryId.NR_31,
            AccessoryId.NR_35,
            AccessoryId.NR_13,
            AccessoryId.NR_14,
            AccessoryId.NR_40,
            AccessoryId.NR_42,
            AccessoryId.NR_45,
            AccessoryId.NR_43,
            AccessoryId.NR_MY24_43,
            AccessoryId.NR_41,
            AccessoryId.NR_46,
            AccessoryId.NR_48,
            AccessoryId.NR_29,
            AccessoryId.NR_53,
            AccessoryId.NR_50,
            AccessoryId.NR_MY23_50,
            AccessoryId.NR_52,
            AccessoryId.NR_MY23_52,
            AccessoryId.NR_49,
            AccessoryId.NR_51,
            AccessoryId.NR_54,
            AccessoryId.NR_55,
            AccessoryId.NR_56,
            AccessoryId.NR_57,
            AccessoryId.NR_58,
            AccessoryId.NR_59,
            AccessoryId.NR_61,
            AccessoryId.NR_62,
            AccessoryId.NR_66,
            AccessoryId.NR_MY25_79,
            AccessoryId.NR_MY25_80,
            AccessoryId.NR_MY23_56, })

    @Retention(RetentionPolicy.SOURCE)
    public @interface AccessoryId {
        String NR_28 = "NR-0CU0R50-T";
        String NR_MY24_28 = "NR-0CU0R50-T-R";
        String NR_37 = "NR-0CB0R52-X";
        String NR_39 = "NR-0CE0R52-T";
        String NR_33 = "NR-0CU0R52-T";
        String NR_36 = "NR-0CB0R49-X";
        String NR_38 = "NR-0CE0R49-T";
        String NR_31 = "NR-0CC0R49-T";
        String NR_35 = "NR-0CU0R49-T";
        String NR_13 = "NR-0CB0R43-X";
        String NR_14 = "NR-0CB0R44-X";
        String NR_40 = "NR-0CB0R53-X";
        String NR_42 = "NR-0CE1R56-T";
        String NR_45 = "NR-0CB0R47-X";
        String NR_43 = "NR-0CU0R55-T";
        String NR_MY24_43 = "NR-0CU0R55-T-R";
        String NR_53 = "NR-0CB1R66-X";
        String NR_41 = "NR-0CB0R54-X";
        String NR_46 = "NR-0CB1R59-X";
        String NR_48 = "NR-0CB1R61-X";
        String NR_29 = "NR-0CE0R51-T";
        String NR_50 = "NR-0CU1R63-T";
        String NR_MY23_50 = "NR-0CU1R63-X-R";
        String NR_52 = "NR-0CU1R65-T";
        String NR_MY23_52 = "NR-0CU1R65-X-R";
        String NR_49 = "NR-0CU1R62-T";
        String NR_51 = "NR-0CU1R64-T";
        String NR_54 = "NR-0CU1R71-T";
        String NR_55 = "NR-0CU1R72-T";
        String NR_56 = "NR-0CU1R73-T";
        String NR_57 = "NR-0CU1R74-T";
        String NR_58 = "NR-0CB1R76-X";
        String NR_59 = "NR-0CB2R69-X";
        String NR_61 = "NR-0CB1R78-X";
        String NR_62 = "NR-0CB1R79-X";
        String NR_66 = "NR-0CB1R80-T";
        String NR_MY25_79 = "NR-0CU3R95-X-R";
        String NR_MY25_79_T_R = "NR-0CU3R95-T-R";
        String NR_MY25_80 = "NR-0CU3R96-X-R";
        String NR_MY25_80_T_R = "NR-0CU3R96-T-R";
        String NR_MY23_56 = "NR-0CU1R73-T-R";
    }


    /**
     * Constant for FCC_ID
     */
    @StringDef({
            FccId.WL_28,
            FccId.WL_MY24_28,
            FccId.REN_45,
            FccId.REN_13,
            FccId.MV_38,
            FccId.MP_35,
            FccId.M1_36,
            FccId.TORO_14,
            FccId.TORO_40,
            FccId.M1_37,
            FccId.MP_33,
            FccId.MV_39,
            FccId.M4_31,
            FccId.WL_43,
            FccId.WL_MY24_43,
            FccId.TORO_41,
            FccId.DUCATO_42,
            FccId.FAST_46,
            FccId.DUV_48,
            FccId.TIPO_29,
            FccId.ARGOX_53,
            FccId.D2_DJ_50,
            FccId.D2_DJ_MY23_50,
            FccId.D2_DJ_52,
            FccId.D2_DJ_MY23_52,
            FccId.DS_49,
            FccId.DS_51,
            FccId.DT_50,
            FccId.DT_MY23_50,
            FccId.DT_52,
            FccId.DT_MY23_52,
            FccId.PROMASTER_54,
            FccId.PROMASTER_55,
            FccId.RU_56,
            FccId.RU_57,
            FccId.TORO_58,
            FccId.ARGOX_59,
            FccId.REN_61,
            FccId.REN_62,
            FccId.MP_66,
            FccId.DT_MY25_79,
            FccId.DT_MY25_80,
            FccId.RU_MY23_56, })

    @Retention(RetentionPolicy.SOURCE)
    public @interface FccId {
        String WL_28 = UJH_R1LOW_SB;
        String WL_MY24_28 = UJH_R1LOW_R_SBM;
        String REN_45 = UJH_R1LOW;
        String REN_13 = UJH_R1LOW;
        String MV_38 = UJH_R1LOW;
        String MP_35 = UJH_R1LOW;
        String M1_36 = UJH_R1LOW;
        String TORO_14 = UJH_R1LOW;
        String TORO_40 = UJH_R1LOW;
        String M1_37 = UJH_R1LOW_SB;
        String MP_33 = UJH_R1LOW_SB;
        String MV_39 = UJH_R1LOW_SB;
        String M4_31 = UJH_R1LOW;
        String WL_43 = UJH_R1LOW_SB;
        String WL_MY24_43 = UJH_R1LOW_R_SBM;
        String ARGOX_53 = UJH_R1LOW_SB;
        String TORO_41 = UJH_R1LOW_SB;
        String DUCATO_42 = UJH_R1LOW;
        String FAST_46 = UJH_R1LOW_SB;
        String DUV_48 = UJH_R1LOW_SB;
        String TIPO_29 = UJH_R1LOW_SB;
        String D2_DJ_50 = UJH_R1LOW;
        String D2_DJ_MY23_50 = UJH_R1LOW_R;
        String D2_DJ_52 = UJH_R1LOW;
        String D2_DJ_MY23_52 = UJH_R1LOW_R;
        String DS_49 = UJH_R1LOW;
        String DS_51 = UJH_R1LOW;
        String DT_50 = UJH_R1LOW;
        String DT_MY23_50 = UJH_R1LOW_R;
        String DT_52 = UJH_R1LOW;
        String DT_MY23_52 = UJH_R1LOW_R;
        String PROMASTER_54 = UJH_R1LOW;
        String PROMASTER_55 = UJH_R1LOW;
        String RU_56 = UJH_R1LOW;
        String RU_57 = UJH_R1LOW;
        String TORO_58 = UJH_R1LOW;
        String ARGOX_59 = UJH_R1LOW_SB;
        String REN_61 = UJH_R1LOW;
        String REN_62 = UJH_R1LOW;
        String MP_66 = UJH_R1LOW_SB;
        String DT_MY25_79 = UJH_R1LOW_R;
        String DT_MY25_80 = UJH_R1LOW_R;
        String RU_MY23_56 = UJH_R1LOW_R;
    }


    /**
     * Constant for FCC_ID integer
     */
    @IntDef({
            MelcoId.WL_28,
            MelcoId.WL_MY24_28,
            MelcoId.REN_45,
            MelcoId.REN_13,
            MelcoId.MV_38,
            MelcoId.MP_35,
            MelcoId.M1_36,
            MelcoId.TORO_14,
            MelcoId.TORO_40,
            MelcoId.M1_37,
            MelcoId.MP_33,
            MelcoId.MV_39,
            MelcoId.M4_31,
            MelcoId.WL_43,
            MelcoId.WL_MY24_43,
            MelcoId.TORO_41,
            MelcoId.DUCATO_42,
            MelcoId.FAST_46,
            MelcoId.DUV_48,
            MelcoId.TIPO_29,
            MelcoId.ARGOX_53,
            MelcoId.D2_DJ_50,
            MelcoId.D2_DJ_MY23_50,
            MelcoId.D2_DJ_52,
            MelcoId.D2_DJ_MY23_52,
            MelcoId.DS_49,
            MelcoId.DS_51,
            MelcoId.DT_50,
            MelcoId.DT_MY23_50,
            MelcoId.DT_52,
            MelcoId.DT_MY23_52,
            MelcoId.PROMASTER_54,
            MelcoId.PROMASTER_55,
            MelcoId.RU_56,
            MelcoId.RU_57,
            MelcoId.TORO_58,
            MelcoId.ARGOX_59,
            MelcoId.REN_61,
            MelcoId.REN_62,
            MelcoId.MP_66,
            MelcoId.DT_MY25_79,
            MelcoId.DT_MY25_80,
            MelcoId.RU_MY23_56, })

    @Retention(RetentionPolicy.SOURCE)
    public @interface MelcoId {
        int WL_28 = 28;
        int WL_MY24_28 = 28;
        int REN_45 = 45;
        int REN_13 = 13;
        int MV_38 = 38;
        int MP_35 = 35;
        int M1_36 = 36;
        int TORO_14 = 14;
        int TORO_40 = 40;
        int M1_37 = 37;
        int MP_33 = 33;
        int MV_39 = 39;
        int M4_31 = 31;
        int WL_43 = 43;
        int WL_MY24_43 = 43;
        int ARGOX_53 = 53;
        int TORO_41 = 41;
        int DUCATO_42 = 42;
        int FAST_46 = 46;
        int DUV_48 = 48;
        int TIPO_29 = 29;
        int D2_DJ_50 = 50;
        int D2_DJ_MY23_50 = 50;
        int D2_DJ_52 = 52;
        int D2_DJ_MY23_52 = 52;
        int DS_49 = 49;
        int DS_51 = 51;
        int DT_50 = 50;
        int DT_MY23_50 = 50;
        int DT_52 = 52;
        int DT_MY23_52 = 52;
        int PROMASTER_54 = 54;
        int PROMASTER_55 = 55;
        int RU_56 = 56;
        int RU_57 = 56;
        int TORO_58 = 58;
        int ARGOX_59 = 59;
        int REN_61 = 61;
        int REN_62 = 62;
        int MP_66 = 66;
        int DT_MY25_79 = 79;
        int DT_MY25_80 = 80;
        int RU_MY23_56 = 56;
    }


    /**
     * @brief Proxy for gps time  features
     */
    @StringDef({

            Proxy.GPS_PRESENCE,
            Proxy.NAV_PRESENCE,
            Proxy.COUNTRY_CODE,
            Proxy.SELEC_TERRAIN_THEME,
            Proxy.SELEC_TRACK_THEME,
            Proxy.DEFAULT_VALUE,
            Proxy.CLUSTER_DISPLAY_TYPE,
            Proxy.ADDITIONAL_LANGUAGES,
            Proxy.MARKET_AREA,
            Proxy.MODEL_YEAR,
            Proxy.PNET_PROXI_MODEL_YEAR,
            Proxy.VEHICLE_LINE_CONFIGURATION,
            Proxy.BRAND_CONFIGURATION_2,
            Proxy.PROXIMITY_WAKEUP,
            Proxy.PROXI_PHONE_REPETITION_MENU,
            Proxy.PROXI_SMMD_PRESENT,
            Proxy.PROXI_PHONE_REPETITION,
            Proxy.PNET_PROXI_PARKSENSE_SETTING,
            Proxy.PNET_PROXI_PARKSENSE_SOUND_DISPLAY_SETTING,
            Proxy.PNET_PROXI_PARKSENSE_RR_VOLUME,
            Proxy.PNET_PROXI_PARKSENSE_FR_VOLUME,
            Proxy.PROXI_FULL_AUTOMATIC_PARKING_SYSTEM,
            Proxy.PNET_BRAND_CONFIGURATION_2,
            Proxy.PROXI_NAV_REPETITION_MENU,

    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface Proxy {

        String GPS_PRESENCE = "PROXI_GPS_PRESENCE";
        String NAV_PRESENCE  = "PROXI_NAV_PRESENCE";
        String DEFAULT_VALUE = "Not_Applicable";
        String COUNTRY_CODE  = "PROXI_COUNTRY_CODE";
        String PNET_COUNTRY_CODE  = "PNET_PROXI_DESTINATION";
        String SELEC_TRACK_THEME = "PROXI_SELEC_TRACK_THEME";
        String SELEC_TERRAIN_THEME = "PROXI_SELEC_TERRAIN_THEME";
        String CLUSTER_DISPLAY_TYPE = "PROXI_CLUSTER_DISPLAY_TYPE";
        String ADDITIONAL_LANGUAGES = "PROXI_ADDITIONAL_LANGUAGES";
        String MARKET_AREA = "PROXI_MARKET_AREA";
        String MODEL_YEAR = "PROXI_MODEL_YEAR";
        String PNET_PROXI_MODEL_YEAR = "PNET_PROXI_MODEL_YEAR";
        String CAN_NODE_24 = "PROXI_CAN_NODE_24";
        String VEHICLE_LINE_CONFIGURATION = "PROXI_VEHICLE_LINE_CONFIGURATION";
        String PAM_CONFIGURATION = "PROXI_PAM_CONFIGURATION";
        String BRAND_CONFIGURATION_2 = "PROXI_BRAND_CONFIGURATION_2";
        String CAN_NODE_35 = "PROXI_CAN_NODE_35";
        String PROXIMITY_WAKEUP = "PROXI_PROXIMITY_PE_WAKEUP";
        String PROXI_PHONE_REPETITION_MENU = "PROXI_PHONE_REPETITION_MENU";
        String PROXI_SMMD_PRESENT = "PROXI_CAN_NODE_83";
        String PROXI_PHONE_REPETITION = "PROXI_PHONE_REPETITION";
        String PROXI_SPECIAL_PACKAGE_VP = "PROXI_SPECIAL_PACKAGE_VP";
        String PNET_PROXI_PARKSENSE_SETTING = "PNET_PROXI_PARK_ASSIST_BRAKE_CUSTOMER_SETTINGS_MENU";
        String PNET_PROXI_PARKSENSE_SOUND_DISPLAY_SETTING = "PNET_PROXI_PARK_ASSIST_CUSTOMER_SETTINGS_MENU";
        String PNET_PROXI_PARKSENSE_RR_VOLUME = "PNET_PROXI_PARK_ASSIST_REAR_VOLUME_CUSTOMER_SETTINGS_MENU";
        String PNET_PROXI_PARKSENSE_FR_VOLUME = "PNET_PROXI_PARK_ASSIST_FRONT_VOLUME_CUSTOMER_SETTINGS_MENU";
        String PNET_PROXI_VEHICLE_LINE = "PNET_PROXI_VEHICLE_LINE";
        String PNET_PROXI_TBM_SECOND_GENERATION = "PNET_PROXI_TBM_SECOND_GENERATION";
        String PNET_PROXI_NETCFG_TBM = "PNET_PROXI_TBM";
        String PNET_BRAND_CONFIGURATION_2 = "PNET_PROXI_VEHICLE_BRAND";
        String PNET_PROXI_SPECIAL_PACKAGES = "PNET_PROXI_SPECIAL_PACKAGES";
        String PNET_PROXI_KEYSENSE_PARKSENSE_SETTING = "PNET_PROXI_TEEN_KEY_PARK_ASSIST_CUSTOMER_SETTINGS_MENU";
        String PNET_PROXI_KEYSENSE_PARKSENSE_WARNING_SETTING
                = "PNET_PROXI_TEEN_KEY_PARK_ASSIST_BRAKE_CUSTOMER_SETTINGS_MENU";
        String PNET_PROXI_KEYSENSE_PARKSENSE_RR_VOLUME
                = "PNET_PROXI_TEEN_KEY_REAR_PARK_ASSIST_CHIME_VOLUME_CUSTOMER_SETTINGS_MENU";
        String PNET_PROXI_KEYSENSE_PARKSENSE_FT_VOLUME
                = "PNET_PROXI_TEEN_KEY_FRONT_PARK_ASSIST_CHIME_VOLUME_CUSTOMER_SETTINGS_MENU";
        String PROXI_NAV_REPETITION_MENU = "PROXI_NAV_REPETITION_MENU";
        String PROXI_FULL_AUTOMATIC_PARKING_SYSTEM = "PROXI_FULL_AUTOMATIC_PARKING_SYSTEM";
        String BODY_TYPES = "PROXI_BODY_TYPES";

    }

    /**
     * @brief Error codes for Second party apps
     */
    @IntDef({
            SecondAppErrorCode.AVAILABLE,
            SecondAppErrorCode.APKHASH_ERR,
            SecondAppErrorCode.SIGNATURE_ERR,
            SecondAppErrorCode.APKHASH_ERR_2,
            SecondAppErrorCode.AOTA_UPDATE,
            SecondAppErrorCode.INITIALIZING,
            SecondAppErrorCode.TBM_UPDATE,
            SecondAppErrorCode.WIFI_ERR,
            SecondAppErrorCode.SYSTEM_ERR,
            SecondAppErrorCode.GPS_ERR,
            SecondAppErrorCode.BUB_ERR,
            SecondAppErrorCode.ECALL_ERR,
            SecondAppErrorCode.ECALL_ACTIVE
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface SecondAppErrorCode {
        int AVAILABLE = 0x00000000;
        int APKHASH_ERR = 0x00000001;
        int SIGNATURE_ERR = 0x00000002;
        int APKHASH_ERR_2 = 0x00000003;
        int AOTA_UPDATE = 0x00000004;
        int INITIALIZING = 0x00000008;
        int TBM_UPDATE = 0x00000100;
        int WIFI_ERR = 0x00010000;
        int SYSTEM_ERR = 0x00020000;
        int GPS_ERR = 0x00040000;
        int BUB_ERR = 0x00080000;
        int ECALL_ERR = 0x00100000;
        int ECALL_ACTIVE = 0x00200000;
    }

    /**
     * @brief Second party app popup constants
     */
    @IntDef({
            SecondAppPopupConstant.APP_AVAILABLE,
            SecondAppPopupConstant.APKHASH_ERR,
            SecondAppPopupConstant.SIGNATURE_ERR,
            SecondAppPopupConstant.AOTA_UPDATE_ERR,
            SecondAppPopupConstant.TBM_UPDATE_ERR,
            SecondAppPopupConstant.WIFI_ERR,
            SecondAppPopupConstant.SYSTEM_ERR,
            SecondAppPopupConstant.GPS_ERR,
            SecondAppPopupConstant.BUB_ERR,
            SecondAppPopupConstant.ECALL_ERR,
            SecondAppPopupConstant.INITIALIZING,
            SecondAppPopupConstant.ECALL_ACTIVE_ERR
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SecondAppPopupConstant {
        int APP_AVAILABLE = 1;
        int APKHASH_ERR = -1;
        int SIGNATURE_ERR = -2;
        int AOTA_UPDATE_ERR = -3;
        int TBM_UPDATE_ERR = -4;
        int WIFI_ERR = -5;
        int SYSTEM_ERR = -6;
        int GPS_ERR = -7;
        int BUB_ERR = -8;
        int ECALL_ERR = -9;
        int ECALL_ACTIVE_ERR = -10;
        int INITIALIZING = -11;
        int APP_UNKNOWN_ERROR = 0;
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
     * Constants for FuelSaver.
     */
    @IntDef({

            FuelSaver.DISABLE,
            FuelSaver.ENABLE,

    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface FuelSaver {

        int DISABLE = 1;
        int ENABLE = 2;
    }

    /**
     * Constant for the value of TouchScreen Beep.
     */
    @IntDef({
            TouchScreenBeep.OFF,
            TouchScreenBeep.ON,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface TouchScreenBeep {
        int OFF = 0;
        int ON = 1;
    }

    /**
     * Popup types.
     */
    @IntDef({
            PopupType.BASIC_POPUP,
            PopupType.THREE_BUTTON_POPUP,
            PopupType.TWO_BUTTON_POPUP,
            PopupType.NO_BUTTON_POPUP,
            PopupType.BANNER_TYPE_POPUP,
            PopupType.INFORMATION_POPUP,
            PopupType.TWO_BUTTON_POPUP_WITH_IMAGE,
            PopupType.PROGRESS_BAR_POPUP,
            PopupType.NO_BUTTON_POPUP_FULL_SCREEN,
            PopupType.TWO_TEXT_ONE_BUTTON,
            PopupType.TWO_TEXT_NO_CLOSE_BUTTON,
            PopupType.THREE_TEXT_ONE_BUTTON

    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface PopupType {
        int BASIC_POPUP = 0;
        int THREE_BUTTON_POPUP = 1;
        int TWO_BUTTON_POPUP = 2;
        int NO_BUTTON_POPUP = 3;
        int BANNER_TYPE_POPUP = 4;
        int INFORMATION_POPUP = 5;
        int BASIC_POPUP_WITH_CLOSE = 6;
        int BASIC_POPUP_WITH_PROGRESS = 7;
        int BANNER_TYPE_POPUP_PORTRAT = 8;
        int TWO_BUTTON_POPUP_WITH_IMAGE = 9;
        int PROGRESS_BAR_POPUP = 10;
        int NO_BUTTON_POPUP_FULL_SCREEN = 11;
        int TWO_TEXT_ONE_BUTTON = 12;
        int TWO_TEXT_NO_CLOSE_BUTTON = 13;
        int THREE_TEXT_ONE_BUTTON = 14;
    }

    /**
     * Constant for the value of Popup title and content
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface PopupConstant {

        String POPUP_TITLE = "vf_service_dd_title";
        String POPUP_CONTENT = "vf_service_dd_content_data";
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
        String RESET_WIFI_PROJECTION_TITLE = "vf_service_reset_wifi_password_projection_title";
        String RESET_WIFI_PROJECTION_CONTENT = "vf_service_reset_wifi_password_projection_content";
        String RESET_WIFI_PROJECTION_SUCCESS_TITLE =
                "vf_service_reset_wifi_password_projection_success_title";
        String RESET_WIFI_PROJECTION_SUCCESS_CONTENT =
                "vf_service_reset_wifi_password_projection_success_content";
        String CLEAR_PERSONAL_DATA_SUCCESS_TITLE = "vf_service_clear_personal_data_success_title";
        String CLEAR_PERSONAL_DATA_SUCCESS_CONTENT = "vf_service_clear_personal_data_success_content";
        String RESTORE_SETTING_DEFAULT_SUCCESS_TITLE = "vf_service_restore_setting_default_success_title";
        String RESTORE_SETTING_DEFAULT_SUCCESS_CONTENT = "vf_service_restore_setting_default_success_content";
        String EXTRA_POPUP_ID_KEY = "extra_popup_id_key";
        String BUTTON_OK = "vf_service_button_string_ok";
        String BUTTON_YES = "vf_service_popup_button_yes";
        String BUTTON_NO = "vf_service_popup_button_no";
        String BUTTON_CANCEL = "vf_service_popup_button_cancel";
        String BUTTON_CLOSE = "vf_service_popup_button_close";
        String BUTTON_NEXT = "vf_service_popup_button_next";
        String BUTTON_BACK = "vf_service_popup_button_back";
        String RESTORE_APPS_CONFIRMATION_CONTENT = "vf_service_restore_apps_confirmation_content";
        String RESTORE_APPS_STATUS_ACK = "vf_service_restore_apps_status_ack";
        String RESTORE_APPS_SUCCESS_CONTENT = "vf_service_restore_apps_success_content";
        String RESTORE_APPS_FAILED_TITLE = "vf_service_restore_apps_failed_title";
        String RESTORE_APPS_FAILED_CONTENT = "vf_service_restore_apps_failed_content";
        String RESET_APP_DRAWER_SUCCESS_CONTENT = "vf_service_reset_app_drawer_success_content";
        String PROFILE_SETTING_CONFIRMATION = "vf_profile_setting_confirmation";
        String PROFILE_SETTING_CONFIRMATION_PREFIX = "vf_profile_setting_confirmation_prefix";
        String PROFILE_SETTING_CONFIRMATION_POSTFIX = "vf_profile_setting_confirmation_postfix";
        String SETTING_SAVED_CLOSE_TEXT = "phonebook_download_complete_close_text";
        String PROFILE_DEFAULT_ACCOUNT_NAME = "pa_default_account_name";
        String SYS_INFO_FCC_ID = "vf_text_sys_fcc_id";
        String SYS_INFO_FCC_ID_STATUS = "vf_sys_info_fcc_id_status";
        String RESET_FACTORY_RESET_TITLE = "vf_service_reset_factory_reset_title";
        String RESET_FACTORY_RESET_CONTENT = "vf_service_reset_factory_reset_content";
        String RESET_FACTORY_RESET_CONTENT_NEW = "vf_service_reset_factory_reset_content_new";
        String RESET_FACTORY_RESET_CONTENT_MAIN = "vf_service_reset_factory_reset_content"
                + "_main";
        String RESET_FACTORY_RESET_CONTENT_SUB = "vf_service_reset_factory_reset_content_sub";
        String TBM_ERROR_TITLE = "vf_service_tbm_error_title";
        String TBM_ERROR_CONTENT = "vf_service_tbm_error_content";
        String TBM_ERROR_NAME = "vf_service_tbm_marketing_name";
        String ABNORMAL_TEMP_CONTENT = "vf_service_abnormal_temp";
        String RESTORE_APPS_PROGRESS_TITILE = "vf_service_restore_app_progress_title";
        String PROGRESS_MESSAGE = "vf_service_progress";
        String SYS_INFO_FCC_LABEL = "vf_sys_info_fcc_regulatory_Label";
        String SYS_INFO_FCC_LABEL_SUB = "vf_sys_info_fcc_regulatory_heading";
        String SYS_INFO_FCC_LABEL_SUB_1 = "vf_sys_info_fcc_regulatory_sub_1";
        String SYS_INFO_FCC_LABEL_SUB_2 = "vf_sys_info_fcc_regulatory_sub_2";

        String AOTA_UPDATE_HEADER = "vf_aota_update_popup_header";
        String AOTA_UPDATE_TEXT_UNAVAILABLE = "vf_aota_update_popup_text_not_available";
        String APP_VERIFICATION_FAILED = "vf_app_verification_failed";
        String AOTA_UPDATE_TEXT_TRY_AGAIN = "vf_aota_update_popup_text_try again";
        String TBM_UPDATE_HEADER = "vf_tbm_update_popup_header";
        String TBM_UPDATE_TEXT_UPDATING = "vf_tbm_update_popup_box_updating";
        String TBM_UPDATE_TEXT_ESTIMATED_TIME = "vf_tbm_update_popup_estimated_time";
        String TBM_UPDATE_TEXT_UNAVAILABLE = "vf_tbm_update_popup_text_unavailable";
        String WIFI_ERROR_HEADER = "vf_wifi_error_popup_header";
        String WIFI_ERROR_TEXT_UNAVAILABLE = "vf_wifi_error_popup_text_unavailable";
        String WIFI_ERROR_TEXT_PLS_VISIT = "vf_wifi_error_popup_text_pls_visit";
        String TBM_SYS_ERROR_HEADER = "vf_tbm_system_error_popup_header";
        String TBM_SYS_ERROR_TEXT_REQUIRE_SERVICE = "vf_tbm_system_error_popup_text_require_service";
        String GPS_ERROR_HEADER = "vf_gps_error_popup_header";
        String GPS_ERROR_TEXT_REQUIRE_SERVICE = "vf_gps_error_popup_text_require_service";
        String GPS_ERROR_TEXT_FUNCTION_DISABLED = "vf_gps_error_popup_text_fuction_disabled";
        String ECALL_ERROR_HEADER = "vf_ecall_error_header";
        String ECALL_ERROR_TEXT_UNAVAILABLE = "vf_ecall_error_text_unavailable";
        String ECALL_ERROR_HELP_TEXT_UNAVAILABLE = "vf_ecall_error_help_text_unavailable";
        String ECALL_ACTIVE_HEADER = "vf_ecall_active_header";
        String ECALL_ACTIVE_TEXT_CALL_PROGRESS = "vf_ecall_active_text_call_progress";
        String ECALL_ACTIVE_TEXT_UNAVAILABLE = "vf_ecall_active_text_unavailable";
        String ECALL_ACTIVE_HELP_TEXT_UNAVAIILABLE = "vf_ecall_active_help_text_unavailable";
        String ECALL_ACTIVE_HELP_TEXT_CALL_PROGRESS = "vf_ecall_active_help_text_call_progress";
        String TRAILER_NOT_CONNECTED_POPUP_TITLE = "vf_text_trailer_not_connected_popup_title";
        String TRAILER_NOT_CONNECTED_POPUP_CONTENT = "vf_text_trailer_not_connected_popup_content";


    }

    /**
     * @brief Proxy for vehicle settings features
     */
    @StringDef({

            VehicleProxy.REAR_VIEW_CAMERA,
            VehicleProxy.PROXI_CAN_NODE_35,
            VehicleProxy.PROXI_THEMED_SOUNDS,
            VehicleProxy.VEHICLE_MODEL,
            VehicleProxy.ACCESSORY_MODEL_NUMBER,
            VehicleProxy.PROXI_SURROUND_VIEW_CAMERA,
            VehicleProxy.PROXI_CVPAM_PRESENCE,
            VehicleProxy.PROXI_CAN_NODE_81,
            VehicleProxy.CAN_ARCHITECTURE,
            VehicleProxy.DISABLE_DISPLAY_RADIO_CLOCK,
            VehicleProxy.COUNTRY_CODE_PNET,
            VehicleProxy.COUNTRY_CODE,
            VehicleProxy.GPS_PRESENCE_PNET
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface VehicleProxy {

        String REAR_VIEW_CAMERA = "PROXI_REAR_VIEW_CAMERA";
        String PROXI_CAN_NODE_35 = "PROXI_CAN_NODE_35";
        String PROXI_THEMED_SOUNDS = "PROXI_THEMED_SOUNDS";
        String VEHICLE_MODEL = "VEHICLE_MODEL";
        String AUTO_OFF_ROAD_PAGE = "PROXI_OFF_ROAD_PAGES";
        String AUTO_FWD_FACING_CAMERA = "PROXI_FORWARD_FACING_CAMERA";
        String PROXI_GEOLOCATION    = "PROXI_GEOLOCATION_MENU";
        String ACCESSORY_MODEL_NUMBER    = "ACCESSORY_MODEL_NUMBER";
        String PROXI_SURROUND_VIEW_CAMERA    = "PROXI_SURROUND_VIEW_CAMERA";
        String PROXI_CVPAM_PRESENCE   = "PROXI_CVPAM_PRESENCE";
        String PROXI_CAN_NODE_81   = "PROXI_CAN_NODE_81";
        String CAN_ARCHITECTURE = "CAN_ARCHI";
        String DISABLE_DISPLAY_RADIO_CLOCK = "PNET_PROXI_DISABLE_DISPLAY_OF_RADIO_CLOCK";
        String COUNTRY_CODE_PNET = "PNET_PROXI_DESTINATION";
        String COUNTRY_CODE  = "PROXI_COUNTRY_CODE";
        String GPS_PRESENCE_PNET = "PNET_PROXI_GPS_PRESENCE";
    }

    /**
     * Constant for the value of day night status.
     */
    @IntDef({
            DayNightStaus.OFF,
            DayNightStaus.ON,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface DayNightStaus {
        int OFF = 0;
        int ON = 1;
    }

    /**
     * Constants for CmdIgnSts
     */
    @IntDef({
            CmdIgnSts.INITIALIZATION,
            CmdIgnSts.IGN_LK,
            CmdIgnSts.ACC,
            CmdIgnSts.RUN,
            CmdIgnSts.START,
            CmdIgnSts.SNA
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface CmdIgnSts {
        int INITIALIZATION = 0;
        int IGN_LK = 1;
        int ACC = 3;
        int RUN = 4;
        int START = 5;
        int SNA = 7;
    }

    /**
     * Id for PopUp.
     */
    @IntDef({
            PopUpId.INVALID,
            PopUpId.DRIVER_DISTRACTION_1,
            PopUpId.DRIVER_DISTRACTION_2,
            PopUpId.RESET_APP_DRAWER,
            PopUpId.LANGUAGE,
            PopUpId.RESTORE_SETTING_DEFAULT_SUCCESS,
            PopUpId.CLEAR_PERSONAL_DATA_SUCCESS,
            PopUpId.RESET_WIFI_PASSWORD_PROJECTION_SUCCESS,
            PopUpId.RESET_RESTORE_APPS,
            PopUpId.RESET_RESTORE_SETTINGS,
            PopUpId.RESET_CLEAR_PERSONAL_DATA,
            PopUpId.RESET_MODEM_RESET,
            PopUpId.RESET_WIFI_PASSWORD,
            PopUpId.RESET_RESTORE_APPS_CONFIRMATION,
            PopUpId.RESET_RESTORE_APPS_STATUS,
            PopUpId.RESET_RESTORE_APPS_SUCCESS,
            PopUpId.RESET_RESTORE_APPS_FAILED,
            PopUpId.SETTING_SAVED_POPUP,
            PopUpId.SYSTEM_INFO_FCC_ID,
            PopUpId.RESET_FACTORY_RESET,
            PopUpId.TBM_FAILURE_ACK,
            PopUpId.ABNORMAL_TEMP_STATUS,
            PopUpId.RESTORE_APP_PROGRESS,
            PopUpId.SECOND_APP_POPUP,
            PopUpId.GPS_FAIL_POPUP,
            PopUpId.TRAILER_NOT_CONNECTED_POPUP

    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface PopUpId {
        int INVALID = -1;
        int DRIVER_DISTRACTION_1 = 1;
        int DRIVER_DISTRACTION_2 = 2;
        int RESET_APP_DRAWER = 3;
        int LANGUAGE = 4;
        int RESTORE_SETTING_DEFAULT_SUCCESS = 5;
        int CLEAR_PERSONAL_DATA_SUCCESS = 6;
        int RESET_WIFI_PASSWORD_PROJECTION_SUCCESS = 7;
        int RESET_RESTORE_APPS = 8;
        int RESET_RESTORE_SETTINGS = 9;
        int RESET_CLEAR_PERSONAL_DATA = 10;
        int RESET_MODEM_RESET = 11;
        int RESET_WIFI_PASSWORD = 12;
        int RESET_RESTORE_APPS_CONFIRMATION = 13;
        int RESET_RESTORE_APPS_STATUS = 14;
        int RESET_RESTORE_APPS_SUCCESS = 15;
        int RESET_RESTORE_APPS_FAILED = 16;
        int RESET_APP_DRAWER_SUCCESS = 17;
        int SETTING_SAVED_POPUP = 18;
        int SYSTEM_INFO_FCC_ID = 19;
        int RESET_FACTORY_RESET = 20;
        int SETTINGS_FAILURE_ACK = 21;
        int TBM_FAILURE_ACK = 22;
        int ABNORMAL_TEMP_STATUS = 23;
        int RESTORE_APP_PROGRESS = 24;
        int SECOND_APP_POPUP = 25;
        int GPS_FAIL_POPUP = 26;
        int TRAILER_NOT_CONNECTED_POPUP = 27;
    }

    /**
     * All popup action constants.
     */
    @StringDef({PopupAction.BUTTON_CLOSE,
            PopupAction.BUTTON_OK,
            PopupAction.BUTTON_CANCEL,
            PopupAction.BUTTON_ACCEPT,
            PopupAction.BUTTON_BACK,
            PopupAction.BUTTON_NEXT})
    @Retention(RetentionPolicy.SOURCE)
    public @interface PopupAction {
        String BUTTON_CLOSE = "button_close";
        String BUTTON_OK = "button_ok";
        String BUTTON_CANCEL = "button_cancel";
        String BUTTON_ACCEPT = "button_accept";
        String BUTTON_BACK = "button_back";
        String BUTTON_NEXT = "button_next";
    }

    /**
     * All popup button id constants.
     */
    @IntDef({PopupButtonId.BUTTON_CLOSE,
            PopupButtonId.BUTTON_OK,
            PopupButtonId.BUTTON_CANCEL,
            PopupButtonId.BUTTON_ACCEPT,
            PopupButtonId.BUTTON_BACK,
            PopupButtonId.BUTTON_NEXT})
    @Retention(RetentionPolicy.SOURCE)
    public @interface PopupButtonId {
        int BUTTON_CLOSE = 0;
        int BUTTON_OK = 1;
        int BUTTON_CANCEL = 2;
        int BUTTON_ACCEPT = 3;
        int BUTTON_BACK = 4;
        int BUTTON_NEXT = 5;
    }

    /**
     * @brief default constructor
     */
    private SystemSettingServiceConstant() {

    }

    /**
     * Id for Settings List Item.
     */
    public @interface ToggleSelection {
        int CHECKED = 1;
        int NOT_CHECKED = 0;
    }

    /**
     * Constants for Operation mode status
     */
    @IntDef({
            OperationModeStatus.INVALID,
            OperationModeStatus.INITIALIZATION,
            OperationModeStatus.IGNITION_OFF_WITHOUT_KEY,
            OperationModeStatus.IGNITION_OFF,
            OperationModeStatus.IGNITION_ACC,
            OperationModeStatus.IGNITION_ON,
            OperationModeStatus.IGNITION_PRE_START,
            OperationModeStatus.IGNITION_START,
            OperationModeStatus.IGNITION_CRANKING,
            OperationModeStatus.IGNITION_ON_ENG_ON,
            OperationModeStatus.IGNITION_PRE_ACC,
            OperationModeStatus.IGNITION_PRE_OFF,
            OperationModeStatus.AUTOMATIC_CRANKING,
            OperationModeStatus.AUTOMATIC_STOP,
            OperationModeStatus.KEY_AUTHENTICATED,
            OperationModeStatus.NOT_USED,
            OperationModeStatus.SNA
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface OperationModeStatus {
        int INVALID = -1;
        int INITIALIZATION = 0;
        int IGNITION_OFF_WITHOUT_KEY = 1;
        int IGNITION_OFF = 2;
        int IGNITION_ACC = 3;
        int IGNITION_ON = 4;
        int IGNITION_PRE_START = 5;
        int IGNITION_START = 6;
        int IGNITION_CRANKING = 7;
        int IGNITION_ON_ENG_ON = 8;
        int IGNITION_PRE_ACC = 9;
        int IGNITION_PRE_OFF = 10;
        int AUTOMATIC_CRANKING = 11;
        int AUTOMATIC_STOP = 12;
        int KEY_AUTHENTICATED = 13;
        int NOT_USED = 14;
        int SNA = 15;
    }

    /**
     * Constants for System State
     */
    @IntDef({
            SystemState.SLEEP,
            SystemState.STAND_BY,
            SystemState.TIMED,
            SystemState.IDLE,
            SystemState.FULL,
            SystemState.LOGISTIC_IDLE,
            SystemState.BENCH,
            SystemState.PARTIAL,
            SystemState.LOGISTIC_STANDBY,
            SystemState.LOGISTIC_SLEEP
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface SystemState {
        int SLEEP = 0;
        int STAND_BY = 1;
        int TIMED = 2;
        int IDLE = 3;
        int FULL = 4;
        int LOGISTIC_IDLE = 5;
        int BENCH = 6;
        int PARTIAL = 7;
        int LOGISTIC_STANDBY = 8;
        int LOGISTIC_SLEEP = 9;
    }

    /**
     * Constants for ISM Load Shed State
     */
    @IntDef({
            LoadShed.OFF,
            LoadShed.ON
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface LoadShed {
        int OFF = 0;
        int ON = 1;
    }

    /**
     * Constants for IPC Receipt Value
     */
    @IntDef({
            IpcVehicleSettingWlIndex.ACT_LANE_MGT,
            IpcVehicleSettingWlIndex.ACT_LANE_MGT_STRENGTH,
            IpcVehicleSettingWlIndex.AMBIENT_LIGHT_ING_LEVEL,
            IpcVehicleSettingWlIndex.AUTO_FOLD_MIRR,
            IpcVehicleSettingWlIndex.AUTO_HIGH_BEAM_ENABLE,
            IpcVehicleSettingWlIndex.AUTO_PARK_BRAKE,
            IpcVehicleSettingWlIndex.AUTOSHOW_OFF_RD,
            IpcVehicleSettingWlIndex.AUTO_UNLOCK_DOOR_EXIT,
            IpcVehicleSettingWlIndex.BACK_LIGHT_LEVEL,
            IpcVehicleSettingWlIndex.BACKUP_CAM_DELAY,
            IpcVehicleSettingWlIndex.BSD_ENABLE,
            IpcVehicleSettingWlIndex.CONSUM_UNIT,
            IpcVehicleSettingWlIndex.CORNERING_ENABLE,
            IpcVehicleSettingWlIndex.DIST_UNIT,
            IpcVehicleSettingWlIndex.DRL_ENABLE,
            IpcVehicleSettingWlIndex.DROWSY_DRIVER_ALERT,
            IpcVehicleSettingWlIndex.DYNAMIC_GRID,
            IpcVehicleSettingWlIndex.EASY_EXIT_D,
            IpcVehicleSettingWlIndex.ENG_OFF_PWR_DELAY,
            IpcVehicleSettingWlIndex.EPB_MAINTENANCE_MODE,
            IpcVehicleSettingWlIndex.FLASH_LIGHT_W_LOCK,
            IpcVehicleSettingWlIndex.FSFCW_PLUS_ACTIVATION_MODE,
            IpcVehicleSettingWlIndex.FSFCW_PLUS_SETTING,
            IpcVehicleSettingWlIndex.FWRD_CAM_GUIDELINES,
            IpcVehicleSettingWlIndex.GREETING_LIGHTS_ENABLE,
            IpcVehicleSettingWlIndex.HANDSFREE_LIFTGATE,
            IpcVehicleSettingWlIndex.HEADLIGHT_DIP,
            IpcVehicleSettingWlIndex.HEADLIGHTS_OFF_DELAY,
            IpcVehicleSettingWlIndex.HEADLIGHT_WIPERS,
            IpcVehicleSettingWlIndex.HILL_START_ASSIST,
            IpcVehicleSettingWlIndex.HOUR_MODE,
            IpcVehicleSettingWlIndex.HP_UNIT,
            IpcVehicleSettingWlIndex.HIGHWAY_ASSIST_STEERING_WHEELVIBRATION,
            IpcVehicleSettingWlIndex.ILLUMINATED_APPROACH,
            IpcVehicleSettingWlIndex.ILLUMINATEDAPPROACH,
            IpcVehicleSettingWlIndex.INT_ACCENT_LGHT,
            IpcVehicleSettingWlIndex.IPCPROGRAMMED,
            IpcVehicleSettingWlIndex.LANGUAGESELECTION,
            IpcVehicleSettingWlIndex.LDW_INTENSITY,
            IpcVehicleSettingWlIndex.LDW_SENSIBILITY,
            IpcVehicleSettingWlIndex.MOTORIZED_BELT,
            IpcVehicleSettingWlIndex.NAVIGATION_REPETITION,
            IpcVehicleSettingWlIndex.NEW_SPD_ZONE_IND,
            IpcVehicleSettingWlIndex.NIGHT_VISION,
            IpcVehicleSettingWlIndex.PADDLE_SHIFTER,
            IpcVehicleSettingWlIndex.PAM_CHIME_VOLUME_FRONT,
            IpcVehicleSettingWlIndex.PAM_CHIME_VOLUME_REAR,
            IpcVehicleSettingWlIndex.PASSIVE_ENTRY,
            IpcVehicleSettingWlIndex.PED_EM_BRK_WARN_ACT,
            IpcVehicleSettingWlIndex.PHONE_REPETITION,
            IpcVehicleSettingWlIndex.PL_GALERT,
            IpcVehicleSettingWlIndex.PROXIMITY_WU,
            IpcVehicleSettingWlIndex.RAINSENSOR_LEVEL,
            IpcVehicleSettingWlIndex.RDY_TO_DRIVE,
            IpcVehicleSettingWlIndex.REAR_BRK_ASST,
            IpcVehicleSettingWlIndex.REMOTE_DOOR_UNLOCK,
            IpcVehicleSettingWlIndex.REM_STN_RML_ST_ENBL,
            IpcVehicleSettingWlIndex.RKE_MEMORYLINK_ENABLE,
            IpcVehicleSettingWlIndex.SDW,
            IpcVehicleSettingWlIndex.SOUND_HORN_LOCK,
            IpcVehicleSettingWlIndex.SOUND_HORN_REMOTE_START,
            IpcVehicleSettingWlIndex.SPEED_UNIT,
            IpcVehicleSettingWlIndex.SPEED_LOCK_DOOR_ENABLE,
            IpcVehicleSettingWlIndex.STEER_DIRECT_LGHTS,
            IpcVehicleSettingWlIndex.STEER_FEEL,
            IpcVehicleSettingWlIndex.SUSP_AUTO_ENT_EXT,
            IpcVehicleSettingWlIndex.SUSP_AUX_MODE,
            IpcVehicleSettingWlIndex.SUSP_DISP_MESSAGE,
            IpcVehicleSettingWlIndex.SUSP_TIRE_JACK,
            IpcVehicleSettingWlIndex.SVC_DELAY,
            IpcVehicleSettingWlIndex.SVC_GUIDELINES,
            IpcVehicleSettingWlIndex.TELEMATICSETUPACK,
            IpcVehicleSettingWlIndex.TEMP_UNIT,
            IpcVehicleSettingWlIndex.THIRD_ROW_PWR_LKT,
            IpcVehicleSettingWlIndex.TILT_MIRR_REV,
            IpcVehicleSettingWlIndex.TIRE_FILL_ALERT,
            IpcVehicleSettingWlIndex.TORQUE_UNIT,
            IpcVehicleSettingWlIndex.TRAFFIC_SIGN_INFO,
            IpcVehicleSettingWlIndex.TRAFFIC_SIGN_WARN,
            IpcVehicleSettingWlIndex.TYREPRESS_UNIT,
            IpcVehicleSettingWlIndex.VIRTUAL_WALL,
            IpcVehicleSettingWlIndex.WINDOWS_WITH_FOB,
            IpcVehicleSettingWlIndex.ACTIVE_PARK_MODE,
            IpcVehicleSettingWlIndex.ACTIVE_PARK_PROX_CHIME,

    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface IpcVehicleSettingWlIndex {
        int ACT_LANE_MGT = 0;
        int ACT_LANE_MGT_STRENGTH = 1;
        int AMBIENT_LIGHT_ING_LEVEL = 4;
        int AUTO_FOLD_MIRR = 5;
        int AUTO_HIGH_BEAM_ENABLE = 6;
        int AUTO_PARK_BRAKE = 7;
        int AUTOSHOW_OFF_RD = 8;
        int AUTO_UNLOCK_DOOR_EXIT = 9;
        int BACK_LIGHT_LEVEL = 10;
        int BACKUP_CAM_DELAY = 11;
        int BSD_ENABLE = 12;
        int CONSUM_UNIT = 13;
        int CORNERING_ENABLE = 14;
        int DIST_UNIT = 15;
        int DRL_ENABLE = 16;
        int DROWSY_DRIVER_ALERT = 17;
        int DYNAMIC_GRID = 18;
        int EASY_EXIT_D = 19;
        int ENG_OFF_PWR_DELAY = 20;
        int EPB_MAINTENANCE_MODE = 21;
        int FLASH_LIGHT_W_LOCK = 22;
        int FSFCW_PLUS_ACTIVATION_MODE = 23;
        int FSFCW_PLUS_SETTING = 24;
        int FWRD_CAM_GUIDELINES = 25;
        int GREETING_LIGHTS_ENABLE = 26;
        int HANDSFREE_LIFTGATE = 27;
        int HEADLIGHT_DIP = 28;
        int HEADLIGHTS_OFF_DELAY = 29;
        int HEADLIGHT_WIPERS = 30;
        int HILL_START_ASSIST = 31;
        int HOUR_MODE = 32;
        int HP_UNIT = 33;
        int HIGHWAY_ASSIST_STEERING_WHEELVIBRATION = 34;
        int ILLUMINATED_APPROACH = 35;
        int ILLUMINATEDAPPROACH = 36;
        int INT_ACCENT_LGHT = 37;
        int IPCPROGRAMMED = 38;
        int LANGUAGESELECTION = 39;
        int LDW_INTENSITY = 40;
        int LDW_SENSIBILITY = 41;
        int MOTORIZED_BELT = 42;
        int NAVIGATION_REPETITION = 43;
        int NEW_SPD_ZONE_IND = 44;
        int NIGHT_VISION = 45;
        int PADDLE_SHIFTER = 46;
        int PAM_CHIME_VOLUME_FRONT = 47;
        int PAM_CHIME_VOLUME_REAR = 48;
        int PASSIVE_ENTRY = 49;
        int PED_EM_BRK_WARN_ACT = 50;
        int PHONE_REPETITION = 51;
        int PL_GALERT = 52;
        int PROXIMITY_WU = 53;
        int RAINSENSOR_LEVEL = 54;
        int RDY_TO_DRIVE = 55;
        int REAR_BRK_ASST = 56;
        int REMOTE_DOOR_UNLOCK = 57;
        int REM_STN_RML_ST_ENBL = 58;
        int RKE_MEMORYLINK_ENABLE = 59;
        int SDW = 60;
        int SOUND_HORN_LOCK = 61;
        int SOUND_HORN_REMOTE_START = 62;
        int SPEED_UNIT = 63;
        int SPEED_LOCK_DOOR_ENABLE = 64;
        int STEER_DIRECT_LGHTS = 65;
        int STEER_FEEL = 66;
        int SUSP_AUTO_ENT_EXT = 67;
        int SUSP_AUX_MODE = 68;
        int SUSP_DISP_MESSAGE = 69;
        int SUSP_TIRE_JACK = 70;
        int SVC_DELAY = 71;
        int SVC_GUIDELINES = 72;
        int TELEMATICSETUPACK = 73;
        int TEMP_UNIT = 74;
        int THIRD_ROW_PWR_LKT = 75;
        int TILT_MIRR_REV = 76;
        int TIRE_FILL_ALERT = 77;
        int TORQUE_UNIT = 78;
        int TRAFFIC_SIGN_INFO = 79;
        int TRAFFIC_SIGN_WARN = 80;
        int TYREPRESS_UNIT = 81;
        int VIRTUAL_WALL = 82;
        int WINDOWS_WITH_FOB = 83;
        int ACTIVE_PARK_MODE = 88;
        int ACTIVE_PARK_PROX_CHIME = 89;


    }

    /*
     * Id for Vehicle Service data position.
     */
    @IntDef({
            VehicleSetupDataPosition.TELEMATICSETUP_ACK_POSITION,
            VehicleSetupDataPosition.CLEAR_PERSONAL_DATA_POSITION,
            VehicleSetupDataPosition.PRIVACY_MODE_POSITION,
            VehicleSetupDataPosition.RESTORE_APP_POSITION,
            VehicleSetupDataPosition.RESTORE_DEFAULT_SETTING_POSITION,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface VehicleSetupDataPosition {
        int TELEMATICSETUP_ACK_POSITION = 0;
        int CLEAR_PERSONAL_DATA_POSITION = 1;
        int PRIVACY_MODE_POSITION = 2;
        int RESTORE_APP_POSITION = 3;
        int RESTORE_DEFAULT_SETTING_POSITION = 4;
        int NON_RECEPTION_SIGNAL = 5;
    }

    /*
     * Id for Vehicle TBM Reset data position.
     */
    @IntDef({
            TbmResetDataPosition.PRIVACY_MODE_POSITION,
            TbmResetDataPosition.RESTORE_APP_POSITION,
            TbmResetDataPosition.CLEAR_PERSONAL_DATA_POSITION,
            TbmResetDataPosition.RESTORE_DEFAULT_SETTING_POSITION,
            TbmResetDataPosition.TELEMATICSETUP_ACK_TBM_POSITION,
            TbmResetDataPosition.NON_RECEPTION_SIGNAL,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface TbmResetDataPosition {
        int PRIVACY_MODE_POSITION = 0;
        int RESTORE_APP_POSITION = 1;
        int CLEAR_PERSONAL_DATA_POSITION = 2;
        int RESTORE_DEFAULT_SETTING_POSITION = 3;
        int TELEMATICSETUP_ACK_TBM_POSITION = 4;
        int NON_RECEPTION_SIGNAL = 5;
    }


    /**
     * TimeDate data position constants.
     */
    @IntDef({TimeDateDataPosition.MONTH,
            TimeDateDataPosition.DATE,
            TimeDateDataPosition.TIME,
            TimeDateDataPosition.YEAR})
    @Retention(RetentionPolicy.SOURCE)
    public @interface TimeDateDataPosition {
        int MONTH = 1;
        int DATE = 2;
        int TIME = 3;
        int YEAR = 5;
    }

    /**
     * TimeDate data position constants.
     */
    @IntDef({TimeDataPosition.HOUR,
            TimeDataPosition.MINUTE})
    @Retention(RetentionPolicy.SOURCE)
    public @interface TimeDataPosition {
        int HOUR = 0;
        int MINUTE = 1;
    }

    /**
     * StatusBar popup display status.
     */
    @IntDef({StatusBarPopupDisplayStatus.DISPLAY_STATUS_SHOW,
            StatusBarPopupDisplayStatus.DISPLAY_STATUS_REMAIN,
            StatusBarPopupDisplayStatus.DISPLAY_STATUS_DISPOSE})
    @Retention(RetentionPolicy.SOURCE)
    public @interface StatusBarPopupDisplayStatus {
        int DISPLAY_STATUS_SHOW = 0;
        int DISPLAY_STATUS_REMAIN = 1;
        int DISPLAY_STATUS_DISPOSE = 2;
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
     * Id for PamAlertVolumeFront.
     */
    @IntDef({
            PamAlertVolumeFront.LOW,
            PamAlertVolumeFront.MED,
            PamAlertVolumeFront.HIGH
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface PamAlertVolumeFront {
        int LOW = 2;
        int MED = 1;
        int HIGH = 0;
    }
    /**
     * Id for PamAlertVolumeRear.
     */
    @IntDef({
            PamAlertVolumeRear.LOW,
            PamAlertVolumeRear.MED,
            PamAlertVolumeRear.HIGH
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface PamAlertVolumeRear {
        int LOW = 2;
        int MED = 1;
        int HIGH = 0;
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
     * Id for GeoLocationPopupType.
     */
    @IntDef({
            GeoLocationPopupType.NOT_DISPLAY,
            GeoLocationPopupType.SOS_FOR_332,
            GeoLocationPopupType.SOS,
            GeoLocationPopupType.SOS_WITH_HELP
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface GeoLocationPopupType {
        int NOT_DISPLAY = 0;
        int SOS_FOR_332 = 1;
        int SOS = 2;
        int SOS_WITH_HELP = 3;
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
        int FIVE_MIN        = 300;
        int TEN_MIN         = 600;

    }

    /**
     * Id for BodyType.
     */
    @IntDef({
            BodyType.TYPE_7,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface BodyType {
        int TYPE_7 = 7;
    }

    /*
     * Id for Vehicle TBM Status data position.
     */
    @IntDef({
            TbmStatusDataPosition.GPSFAILSTATUS
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface TbmStatusDataPosition {
        int GPSFAILSTATUS = 4;
    }

    /**
     * Id for Reset - Clear Personal Data Type.
     */
    @IntDef({
            ClearPersonalDataType.HMI_USER_ACTION,
            ClearPersonalDataType.CAE_REMOTE
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface ClearPersonalDataType {
        int HMI_USER_ACTION = 0;
        int CAE_REMOTE = 1;
    }

    /**
     * Id for vehicle telematic setting request type.
     */
    @IntDef({
            TelematicSettingRequestType.TELEMATIC_REQ_1,
            TelematicSettingRequestType.TELEMATIC_REQ_2,
            TelematicSettingRequestType.TELEMATIC_REQ_3,
            TelematicSettingRequestType.TELEMATIC_REQ_4,
            TelematicSettingRequestType.TELEMATIC_FD_1
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface TelematicSettingRequestType {
        int TELEMATIC_REQ_1 = 1;
        int TELEMATIC_REQ_2 = 2;
        int TELEMATIC_REQ_3 = 3;
        int TELEMATIC_REQ_4 = 4;
        int TELEMATIC_FD_1 = 5;
    }
}
