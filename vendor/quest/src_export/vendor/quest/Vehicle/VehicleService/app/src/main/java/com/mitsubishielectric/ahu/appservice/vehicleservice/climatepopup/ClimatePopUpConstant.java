/**
 * @file      ClimatePopUpConstant.java
 * @brief     This is constant class for comfort related pop up and handling from it.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup;

import androidx.annotation.IntDef;
import androidx.annotation.StringDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;


/**
 * @breif Class to provide the pop up constant.
 */
public class ClimatePopUpConstant {

    /**
     * String tag data for the climate.
     */
    public static final String TAG = "ClimatePopup";

    /**
     * Constant for the ipc result code.
     */
    public static final int DEFAULT_INDEX_VALUE = 0;

    /**
     * Constant for the blower speed.
     */
    public static final int BLOWER_MAX_SPEED = 7;

    /**
     * @breif Instance of the climate initial data collection of data
     *        time in milli sec.
     */
    public static final int INITIAL_STATUS_UPDATE_WAIT_TIME = 60 * 1000;

    /**
     * Constant for the first tab
     */
    public static final int TAB_PAGE_INDEX_FIRST = 0;

    /**
     * Constant for the second tab
     */
    public static final int TAB_PAGE_INDEX_SECOND = 1;

    /**
     *  Constant key target.
     */
    public static final String TARGET = ",";

    /**
     *  Constant key for replacement.
     */
    public static final String REPLACEMENT = ".";

    /**
     * Invalid data index
     */
    public static final int INVALID_DATA_VALUE = -1;

    /**
     * Default driver position
     */
    public static final int DEFAULT_DRIVER_POSITION = 0;

    /**
     * Default driver position
     */
    public static final int DEFAULT_LEVEL_POSITION = 0;

    /**
     * Default driver position
     */
    public static final int COMFORT_LEVEL_INCREMENTER = 1;

    /**
     * Instance for the climate action data for the remote view.
     */
    public static final String STATUS_ACTION = "climateStatusAction";

    /**
     * @breif Method to update the status data for the climate remote view.
     */
    public static final String STATUS_DATA = "climateStatusData";

    /**
     * Method to update the degree symbol while showing the temp.
     */
    public static final char DEGREE_SYMBOL = 0x00B0;

    /**
     * Instance for the max climate temperature.
     */
    public static final int CLIMATE_TEMP_MAX_VALUE = 26;

    /**
     * Instance for the min climate temperature.
     */
    public static final int CLIMATE_TEMP_MIN_VALUE = 0;

    /**
     * Instance for feature not available.
     */
    public static final int CLIMATE_FEATURE_NOT_AVAILABLE = -99;

    /**
     * Instance for feature not available.
     */
    public static final int FAIL_STATUS_NOT_PRESENT = 0;

    /**
     * Instance for disabled statsus.
     */
    public static final int COMFORT_SEAT_DISABLED_STATUS = 100;

    /**
     * Constant for Power pressed/not pressed delay
     */
    public static final int POWER_PRESSED_DELAY = 50;

    /**
     * Constant for ISM Notification delay on popup closed
     */
    public static final int ISM_NOTIFY_DELAY = 3000;

    /**
     * Constant for name of HandlerThread for power request
     */
    public static final String HVAC_POWER_HANDLER_THREAD = "HvacPowerHandlerThread";

    /**
     * @breif Constant nav pop up.
     */
    @IntDef({
            NavBarPopUp.X,
            NavBarPopUp.Y,
            NavBarPopUp.X_TEN_POINT_FIVE,
            NavBarPopUp.Y_TEN_POINT_FIVE
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface NavBarPopUp {
        int X = 126;
        int Y = 272;
        int X_TEN_POINT_FIVE = 182;
        int Y_TEN_POINT_FIVE = 274;
    }

    /**
     * @breif Constant nav pop up.
     */
    @IntDef({
            NavBlowerMeterPos.X,
            NavBlowerMeterPos.Y,
            NavBlowerMeterPos.X_TEN_POINT_ONE,
            NavBlowerMeterPos.Y_TEN_POINT_ONE,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface NavBlowerMeterPos {
        int X = 122;
        int Y = 25;
        int X_TEN_POINT_FIVE = 175;
        int Y_TEN_POINT_FIVE = 20;
        int X_TEN_POINT_ONE = 33;
        int Y_TEN_POINT_ONE = 804;
        int X_TEN_POINT_ONE_P = 25;
        int Y_TEN_POINT_ONE_P = 1589;
    }

    /**
     * @breif Constant status pop up.
     */
    @IntDef({
            StatusPopUpPos.X,
            StatusPopUpPos.Y
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface StatusPopUpPos {
        int X = 140;
        int Y = 0;
    }

    /**
     * @breif Constant popup display pop up.
     */
    @IntDef({
            PopupDisplayType.NAV_POPUP,
            PopupDisplayType.STATUS_POPUP
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface PopupDisplayType {
        int NAV_POPUP = 1;
        int STATUS_POPUP = 2;
    }

    /**
     * @breif Constant popup increment.
     */
    @IntDef({
            Position.ONE,
            Position.TWO
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface Position {
        int ONE = 1;
        int TWO = 2;
    }

    /**
     * @breif Constant data for the Pop up type.
     */
    @IntDef({
            PopupType.DEFAULT_TYPE,
            PopupType.DRIVER_PASSENGER_SYNCED_TEMP,
            PopupType.DRIVER_PASSENGER_TEMP_SEAT,
            PopupType.DRIVER_TEMP_SEAT,
            PopupType.PASSENGER_TEMP_SEAT,
            PopupType.DRIVER_TEMP,
            PopupType.PASSENGER_TEMP,
            PopupType.PASSENGER_SEAT,
            PopupType.NAV_BAR_AUTO_POPUP,
            PopupType.NAV_BAR_OFF_POPUP,
            PopupType.NAV_BAR_TEMP_POPUP,
            PopupType.NAV_BAR_BLOWER_MODE_POPUP,
            PopupType.NAV_BAR_DEFROST_POPUP,
            PopupType.NAV_BAR_BLOWER_POPUP,
            PopupType.DRIVER_PASSENGER_TEMP_SEAT_OFF,
            PopupType.NAV_BAR_ALTERNATE_BLOWER_POPUP
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface PopupType {
        int DEFAULT_TYPE = -1;
        int DRIVER_PASSENGER_SYNCED_TEMP = 1;
        int DRIVER_PASSENGER_TEMP_SEAT = 2;
        int DRIVER_TEMP_SEAT = 3;
        int PASSENGER_TEMP_SEAT = 4;
        int DRIVER_TEMP = 5;
        int PASSENGER_TEMP = 6;
        int PASSENGER_SEAT = 7;
        int NAV_BAR_AUTO_POPUP = 8;
        int NAV_BAR_OFF_POPUP = 9;
        int NAV_BAR_TEMP_POPUP = 10;
        int NAV_BAR_BLOWER_MODE_POPUP = 11;
        int NAV_BAR_DEFROST_POPUP = 12;
        int NAV_BAR_BLOWER_POPUP = 13;
        int DRIVER_PASSENGER_TEMP_SEAT_OFF = 14;
        int NAV_BAR_ALTERNATE_BLOWER_POPUP = 15;
    }

    /**
     * @breif Constant data for the Pop up sLogValue change type.
     */
    @IntDef({
            ValueType.SYNC_CHANGED,
            ValueType.DRIVER_TEMP_CHANGED,
            ValueType.PASSENGER_TEMP_CHANGED,
            ValueType.DRIVER_HEATED_CHANGED,
            ValueType.DRIVER_VENTED_CHANGED,
            ValueType.HEATED_WHEEL_CHANGED,
            ValueType.PASSENGER_HEATED_CHANGED,
            ValueType.PASSENGER_VENTED_CHANGED,
            ValueType.BLOWER_AUTO_STATE_CHANGED,
            ValueType.BLOWER_SPEED_STATE_CHANGED,
            ValueType.BLOWER_MODE_STATE_CHANGED,
            ValueType.CLIMATE_POWER_STATE_CHANGED,
            ValueType.REAR_LEFT_TEMP_CHANGED,
            ValueType.REAR_RIGHT_TEMP_CHANGED
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface ValueType {
        int SYNC_CHANGED = 0;
        int DRIVER_TEMP_CHANGED = 1;
        int PASSENGER_TEMP_CHANGED = 2;
        int DRIVER_HEATED_CHANGED = 3;
        int DRIVER_VENTED_CHANGED = 4;
        int HEATED_WHEEL_CHANGED = 5;
        int PASSENGER_HEATED_CHANGED = 6;
        int PASSENGER_VENTED_CHANGED = 7;
        int BLOWER_AUTO_STATE_CHANGED = 8;
        int BLOWER_SPEED_STATE_CHANGED = 9;
        int BLOWER_MODE_STATE_CHANGED = 10;
        int CLIMATE_POWER_STATE_CHANGED = 11;
        int REAR_LEFT_TEMP_CHANGED = 12;
        int REAR_RIGHT_TEMP_CHANGED = 13;
        int REAR_ZONE_TEMPERATURE = 14;
    }

    /*
     *Temperature index status.
     */
    @IntDef({TemperatureRange.RANGE_ZERO,
            TemperatureRange.RANGE_ONE,
            TemperatureRange.RANGE_TWO,
            TemperatureRange.RANGE_THREE,
            TemperatureRange.RANGE_FOUR,
            TemperatureRange.RANGE_FIVE,
            TemperatureRange.RANGE_SIX,
            TemperatureRange.RANGE_SEVEN,
            TemperatureRange.RANGE_EIGHT,
            TemperatureRange.RANGE_NINE,
            TemperatureRange.RANGE_TEN,
            TemperatureRange.RANGE_ELEVEN,
            TemperatureRange.RANGE_TWELVE,
            TemperatureRange.RANGE_THIRTEEN,
            TemperatureRange.RANGE_FOURTEEN,
            TemperatureRange.RANGE_FIFTEEN,
            TemperatureRange.RANGE_SIXTEEN,
            TemperatureRange.RANGE_SEVENTEEN,
            TemperatureRange.RANGE_EIGHTEEN,
            TemperatureRange.RANGE_NINETEEN,
            TemperatureRange.RANGE_TWENTY,
            TemperatureRange.RANGE_TWENTY_ONE,
            TemperatureRange.RANGE_TWENTY_TWO,
            TemperatureRange.RANGE_TWENTY_THREE,
            TemperatureRange.RANGE_TWENTY_FOUR,
            TemperatureRange.RANGE_TWENTY_FIVE,
            TemperatureRange.RANGE_TWENTY_SIX,
            TemperatureRange.RANGE_TWENTY_SEVEN
    })


    @Retention(RetentionPolicy.SOURCE)
    public @interface TemperatureRange {
        int RANGE_ZERO = 0;
        int RANGE_ONE = 1;
        int RANGE_TWO = 2;
        int RANGE_THREE = 3;
        int RANGE_FOUR = 4;
        int RANGE_FIVE = 5;
        int RANGE_SIX = 6;
        int RANGE_SEVEN = 7;
        int RANGE_EIGHT = 8;
        int RANGE_NINE = 9;
        int RANGE_TEN = 10;
        int RANGE_ELEVEN = 11;
        int RANGE_TWELVE = 12;
        int RANGE_THIRTEEN = 13;
        int RANGE_FOURTEEN = 14;
        int RANGE_FIFTEEN = 15;
        int RANGE_SIXTEEN = 16;
        int RANGE_SEVENTEEN = 17;
        int RANGE_EIGHTEEN = 18;
        int RANGE_NINETEEN = 19;
        int RANGE_TWENTY = 20;
        int RANGE_TWENTY_ONE = 21;
        int RANGE_TWENTY_TWO = 22;
        int RANGE_TWENTY_THREE = 23;
        int RANGE_TWENTY_FOUR = 24;
        int RANGE_TWENTY_FIVE = 25;
        int RANGE_TWENTY_SIX = 26;
        int RANGE_TWENTY_SEVEN = 27;
    }

    /*
     *Blower speed index status.
     */
    @IntDef({BlowerSpeedRange.RANGE_ZERO,
            BlowerSpeedRange.RANGE_ONE,
            BlowerSpeedRange.RANGE_TWO,
            BlowerSpeedRange.RANGE_THREE,
            BlowerSpeedRange.RANGE_FOUR,
            BlowerSpeedRange.RANGE_FIVE,
            BlowerSpeedRange.RANGE_SIX,
            BlowerSpeedRange.RANGE_SEVEN})

    @Retention(RetentionPolicy.SOURCE)
    public @interface BlowerSpeedRange {
        int RANGE_ZERO = 0;
        int RANGE_ONE = 1;
        int RANGE_TWO = 2;
        int RANGE_THREE = 3;
        int RANGE_FOUR = 4;
        int RANGE_FIVE = 5;
        int RANGE_SIX = 6;
        int RANGE_SEVEN = 7;
    }

    /**
     * Status bar click action type
     */
    @IntDef({StatusBarActionType.DRIVER_TEMP,
            StatusBarActionType.DRIVER_COMFORT,
            StatusBarActionType.PASSENGER_TEMP,
            StatusBarActionType.PASSENGER_COMFORT,
            StatusBarActionType.STARING_COMFORT})

    @Retention(RetentionPolicy.SOURCE)
    public @interface StatusBarActionType {
        int DRIVER_TEMP = 0;
        int DRIVER_COMFORT = 1;
        int PASSENGER_TEMP = 2;
        int PASSENGER_COMFORT = 3;
        int STARING_COMFORT = 4;

    }

    /**
     * @breif Constant climate popup action
     */
    @StringDef({
            PopUpIntentDetails.CLIMATE_ACTION,
            PopUpIntentDetails.CLIMATE_DATA,
            PopUpIntentDetails.CLIMATE_STATUS,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface PopUpIntentDetails {
        String CLIMATE_ACTION = "com.mitsubishielectric.ahu.appservice.climate.popup";
        String CLIMATE_DATA = "climate.data";
        String CLIMATE_STATUS = "climate.status";
    }

    /**
     * @breif Constant climate status action
     */
    @StringDef({
            StatusIntentDetails.CLIMATE_STATUS_ACTION,
            StatusIntentDetails.CLIMATE_STATUS_DATA
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface StatusIntentDetails {
        String CLIMATE_STATUS_ACTION = "com.mitsubishielectric.ahu.appservice.climate.status";
        String CLIMATE_STATUS_DATA = "climate.status.data";
    }

    /**
     * @breif Constant climate status action
     */
    @StringDef({
            StatusHashMapDetails.CLIMATE_TEXT_MAP,
            StatusHashMapDetails.CLIMATE_VISIBILITY_MAP,
            StatusHashMapDetails.CLIMATE_BACKGROUND_MAP,
            StatusHashMapDetails.CLIMATE_COLOR_MAP
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface StatusHashMapDetails {
        String CLIMATE_TEXT_MAP = "climate.text.map";
        String CLIMATE_VISIBILITY_MAP = "climate.visibility.map";
        String CLIMATE_BACKGROUND_MAP = "climate.background.map";
        String CLIMATE_COLOR_MAP = "climate.color.map";
    }

    /**
     * Status Pop up click action request code.
     */
    @IntDef({StatusPopUpRequestCode.DRV_TEMP_INC,
            StatusPopUpRequestCode.DRV_TEMP_DEC,
            StatusPopUpRequestCode.PSG_TEMP_INC,
            StatusPopUpRequestCode.PSG_TEMP_DEC,
            StatusPopUpRequestCode.TEMP_SYNC,
            StatusPopUpRequestCode.CLIMATE_POWER_ON,
            StatusPopUpRequestCode.DRV_VENTED_SEAT,
            StatusPopUpRequestCode.DRV_HEATED_SEAT,
            StatusPopUpRequestCode.HEATED_WHEEL,
            StatusPopUpRequestCode.PSG_VENTED,
            StatusPopUpRequestCode.PSG_HEATED,
            StatusPopUpRequestCode.CLOSE,
            StatusPopUpRequestCode.LEFT_CONTAINER_CLICKED,
            StatusPopUpRequestCode.RIGHT_CONTAINER_CLICKED,
            StatusPopUpRequestCode.CLIMATE_MENU_POWER_CLICKED,
            StatusPopUpRequestCode.CLIMATE_MENU_BLOWER_CLICKED,
            StatusPopUpRequestCode.CLIMATE_MENU_MODE_CLICKED,
            StatusPopUpRequestCode.CLIMATE_MENU_AUTO_CLICKED,
            StatusPopUpRequestCode.CLIMATE_MENU_MAX_DEFROST_CLICKED,
            StatusPopUpRequestCode.CLIMATE_MENU_BLOWER_CLICKED_ONE,
            StatusPopUpRequestCode.CLIMATE_MENU_BLOWER_CLICKED_TWO,
            StatusPopUpRequestCode.CLIMATE_MENU_BLOWER_CLICKED_THREE,
            StatusPopUpRequestCode.CLIMATE_MENU_BLOWER_CLICKED_FOUR,
            StatusPopUpRequestCode.CLIMATE_MENU_BLOWER_CLICKED_FIVE,
            StatusPopUpRequestCode.CLIMATE_MENU_BLOWER_CLICKED_SIX,
            StatusPopUpRequestCode.CLIMATE_MENU_BLOWER_CLICKED_SEVEN,
            StatusPopUpRequestCode.CLIMATE_MENU_MODE_FEET_CLICKED,
            StatusPopUpRequestCode.CLIMATE_MENU_MODE_FACE_CLICKED,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface StatusPopUpRequestCode {
        int DRV_TEMP_INC = 501;
        int DRV_TEMP_DEC = 502;
        int PSG_TEMP_INC = 503;
        int PSG_TEMP_DEC = 504;
        int TEMP_SYNC = 505;
        int CLIMATE_POWER_ON = 506;
        int DRV_VENTED_SEAT = 507;
        int DRV_HEATED_SEAT = 508;
        int HEATED_WHEEL = 509;
        int PSG_VENTED = 510;
        int PSG_HEATED = 511;
        int CLOSE = 512;
        int LEFT_CONTAINER_CLICKED = 513;
        int RIGHT_CONTAINER_CLICKED = 514;
        int CLIMATE_MENU_POWER_CLICKED = 515;
        int CLIMATE_MENU_BLOWER_CLICKED = 516;
        int CLIMATE_MENU_MODE_CLICKED = 517;
        int CLIMATE_MENU_AUTO_CLICKED = 518;
        int CLIMATE_MENU_MAX_DEFROST_CLICKED = 519;
        int CLIMATE_MENU_BLOWER_CLICKED_ONE = 520;
        int CLIMATE_MENU_BLOWER_CLICKED_TWO = 521;
        int CLIMATE_MENU_BLOWER_CLICKED_THREE = 522;
        int CLIMATE_MENU_BLOWER_CLICKED_FOUR = 523;
        int CLIMATE_MENU_BLOWER_CLICKED_FIVE = 524;
        int CLIMATE_MENU_BLOWER_CLICKED_SIX = 525;
        int CLIMATE_MENU_BLOWER_CLICKED_SEVEN = 526;
        int CLIMATE_MENU_MODE_FACE_CLICKED = 527;
        int CLIMATE_MENU_MODE_FEET_CLICKED = 528;
        int CLIMATE_MENU_FRONTAL_MODE1_CLICKED = 529;
        int CLIMATE_MENU_FRONTAL_MODE2_CLICKED = 530;
        int CLIMATE_MENU_REAR_UNLOCK_CLICKED = 531;
        int CLIMATE_MENU_REAR_YES_CLICKED = 532;
        int CLIMATE_DRIVER_DISTRACTION_OK_CLICKED = 533;
        int CLIMATE_DRIVER_DISTRACTION_CLOSE_CLICKED = 534;
    }

    /**
     * Status bar click action request code.
     */
    @IntDef({StatusBarRequestCode.DRIVER_TEMP,
            StatusBarRequestCode.DRIVER_COMFORT,
            StatusBarRequestCode.PASSENGER_TEMP,
            StatusBarRequestCode.PASSENGER_COMFORT,
            StatusBarRequestCode.STARING_COMFORT
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface StatusBarRequestCode {
        int DRIVER_TEMP = 5001;
        int DRIVER_COMFORT = 5002;
        int PASSENGER_TEMP = 5003;
        int PASSENGER_COMFORT = 5004;
        int STARING_COMFORT = 5005;
    }


    /**
     * Status bar click action request code.
     */
    @IntDef({BlowerModeRequestCode.MODE_WINDSHILD,
            BlowerModeRequestCode.MODE_FACE,
            BlowerModeRequestCode.MODE_FEET
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface BlowerModeRequestCode {
        int MODE_WINDSHILD = 7001;
        int MODE_FACE = 7002;
        int MODE_FEET = 7003;
    }

    @IntDef({PopupId.STATUS_DRV_TEMP,
            PopupId.STATUS_DRV_TEMP_SEAT_OFF,
            PopupId.STATUS_DRV_PSG_TEMP_AND_SEAT,
            PopupId.STATUS_DRV_PSG_TEMP_SYNCED,
            PopupId.STATUS_PSG_TEMP_AND_SEAT,
            PopupId.STATUS_PSG_TEMP,
            PopupId.STATUS_DRV_TEMP_AND_SEAT,
            PopupId.PSG_NAV_COMFORT,
            PopupId.DRV_NAV_COMFORT,
            PopupId.NAV_DEFROST,
            PopupId.COMFORT_NAV_OFF_ON,
            PopupId.NAV_TEMP,
            PopupId.NAV_AUTO,
            PopupId.NAV_MODE,
            PopupId.NAV_SPEED,
            PopupId.ALTERNATE_REAR_BLOWER
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface PopupId {
        int STATUS_DRV_TEMP = 8001;
        int STATUS_DRV_TEMP_SEAT_OFF = 8002;
        int STATUS_DRV_PSG_TEMP_AND_SEAT = 8003;
        int STATUS_DRV_PSG_TEMP_SYNCED = 8004;
        int STATUS_PSG_TEMP_AND_SEAT = 8005;
        int STATUS_PSG_TEMP = 8006;
        int STATUS_DRV_TEMP_AND_SEAT = 8007;
        int PSG_NAV_COMFORT = 8008;
        int DRV_NAV_COMFORT = 8009;
        int NAV_DEFROST = 8010;
        int COMFORT_NAV_OFF_ON = 8011;
        int NAV_TEMP = 8012;
        int NAV_AUTO = 8013;
        int NAV_MODE = 8014;
        int NAV_SPEED = 8015;
        int ALTERNATE_REAR_BLOWER = 8016;
    }
    /**
     * Log dog constants*/
    private static int sLogValue = 10155;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_CLIMATE_INITIATION_COMPLETED = sLogValue + 1;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_CLIMATE_HMI_VISIBILITY = sLogValue + 2;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_CLIMATE_CURRENT_CONTEXT = sLogValue + 3;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_CLIMATE_POWER_STATE = sLogValue + 4;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_CLIMATE_MODE_STATE = sLogValue + 5;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_CLIMATE_AUTO_STATE = sLogValue + 6;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_CLIMATE_DEF_STATE = sLogValue + 7;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_CLIMATE_TEMP_STATE = sLogValue + 8;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_CLIMATE_SYNC_STATE = sLogValue + 9;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_CLIMATE_SPEED_STATE = sLogValue + 10;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_CLIMATE_HEATED_SEAT_STATE = sLogValue + 11;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_CLIMATE_VENTED_SEAT_STATE = sLogValue + 12;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_CLIMATE_HEATED_STEERING_STATE = sLogValue + 13;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_CLIMATE_CANCEL_POPUP = sLogValue + 14;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_CLIMATE_OFF_POPUP = sLogValue + 15;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_CLIMATE_TEMP_VIEW_POPUP = sLogValue + 16;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_COMFORT_DETAILS_POPUP = sLogValue + 17;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_CLIMATE_TYPE_SUPPORTED_POPUP = sLogValue + 18;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_CLIMATE_POPUP_SHOWING_STATUS = sLogValue + 19;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_CLIMATE_POPUP_ACTION_STATUS = sLogValue + 20;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_CLIMATE_POPUP_TEMP_FR_CL = sLogValue + 21;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_CLIMATE_DRV_SEAT_POSITION = sLogValue + 22;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_CLIMATE_SHOWING_BLOWER_POPUP = sLogValue + 23;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_CLIMATE_SHOWING_AUTO_POPUP = sLogValue + 24;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_CLIMATE_SHOWING_DEF_POPUP = sLogValue + 25;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_CLIMATE_SHOWING_TEMP_POPUP = sLogValue + 26;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_CLIMATE_SHOWING_MODE_POPUP = sLogValue + 27;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_CLIMATE_SHOWING_BLOWER_SPEED_POPUP = sLogValue + 28;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_NAV_MODE_POPUP_SUPPORTED_STATUS = sLogValue + 29;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_NAV_SPEED_POPUP_SUPPORTED_STATUS = sLogValue + 30;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_NAV_AUTO_POPUP_SUPPORTED_STATUS = sLogValue + 31;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_NAV_OFF_POPUP_SUPPORTED_STATUS = sLogValue + 32;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_NAV_TEMP_POPUP_SUPPORTED_STATUS = sLogValue + 33;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_CLIMATE_SHOWING_DRV_TEMP_POPUP = sLogValue + 34;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_STATUS_SHOWING_CLIMATE_OFF_POPUP = sLogValue + 35;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_STATUS_SHOWING_DRV_PSG_POPUP = sLogValue + 36;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_STATUS_SHOWING_DRV_PSG_TEMP_POPUP = sLogValue + 37;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_STATUS_SHOWING_DRV_DETAILS_POPUP = sLogValue + 38;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_CLIMATE_SHOWING_PSG_TEMP_POPUP = sLogValue + 39;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_CLIMATE_SHOWING_PSG_DETAILS_POPUP = sLogValue + 40;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_CLIMATE_MODE_UPDATE_ERROR = sLogValue + 41;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_CLIMATE_BLOWER_SPEED_UPDATE_ERROR = sLogValue + 42;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_CLIMATE_CLIMATE_STATUS_UPDATE_ERROR = sLogValue + 43;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_CLIMATE_CLIMATE_TEMP_UPDATE_ERROR = sLogValue + 44;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_CLIMATE_COMFORT_VENTED_UPDATE_ERROR = sLogValue + 45;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_CLIMATE_COMFORT_HEATED_UPDATE_ERROR = sLogValue + 46;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_CLIMATE_HEATED_WHEEL_UPDATE_ERROR = sLogValue + 47;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_CLIMATE_COMFORT_PSG_VENTED_UPDATE_ERROR = sLogValue + 48;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_CLIMATE_COMFORT_PSG_HEATED_UPDATE_ERROR = sLogValue + 49;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_CLIMATE_CLIMATE_SYNC_UPDATE_ERROR = sLogValue + 50;

    /**
     *  Instance for the log dog.*/
    public static final int LOG_COMFORT_OFF_DETAILS_POPUP = sLogValue + 51;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_CLIMATE_MODE_STATUS_UPDATE = sLogValue + 56;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_CLIMATE_CONTROL_DRV_HEAT = sLogValue + 57;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_CLIMATE_CONTROL_DRV_VENT = sLogValue + 58;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_CLIMATE_CONTROL_PSG_HEAT = sLogValue + 59;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_CLIMATE_CONTROL_PSG_VENT = sLogValue + 60;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_CLIMATE_CONTROL_EC_MIRROR = sLogValue + 61;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_CLIMATE_CONTROL_STEERING = sLogValue + 62;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_CLIMATE_SHOWING_ALTERNATE_BLOWER_POPUP = sLogValue + 63;
    /**
     *  Instance for the log dog.*/
    public static final  int LOG_CLIMATE_ALTERNATE_REAR_BLOWER_AVAILABILITY = sLogValue + 64;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_CLIMATE_ALTERNATE_REAR_BLOWER_AIRFLOW_MODE_POPUP = sLogValue + 65;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_CONTROL_BED_LOWERING_MODE = sLogValue + 66;


    /**
     *  Instance for the log dog.*/
    public static final  int LOG_CLIMATE_OPEN_POWER_POPUP = sLogValue + 67;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_CLIMATE_OPEN_AUTO_POPUP = sLogValue + 68;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_CLIMATE_OPEN_DEF_POPUP = sLogValue + 69;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_CLIMATE_OPEN_TEMP_POPUP = sLogValue + 70;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_CLIMATE_OPEN_MODE_POPUP = sLogValue + 71;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_CLIMATE_OPEN_BLOWER_SPEED_POPUP = sLogValue + 72;


    /**
     *  Instance for the log dog.*/
    public static final  int LOG_OPEN_DRV_DETAILS_POPUP = sLogValue + 73;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_OPEN_PSG_DETAILS_POPUP = sLogValue + 74;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_OPEN_DRV_PSG_TEMP_POPUP = sLogValue + 75;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_OPEN_DRV_PSG_POPUP = sLogValue + 76;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_OPEN_CLIMATE_OFF_POPUP = sLogValue + 77;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_OPEN_DRV_TEMP_POPUP = sLogValue + 78;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_OPEN_PSG_TEMP_POPUP = sLogValue + 79;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_UPDATE_HEATED_WHEEL_ENTRY = sLogValue + 80;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_UPDATE_HEATED_WHEEL_NOT_PRESS = sLogValue + 81;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_UPDATE_PASSENGER_VENT_ENTRY = sLogValue + 82;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_UPDATE_PASSENGER_VENT_NOT_PRESS = sLogValue + 83;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_UPDATE_PASSENGER_HEAT_ENTRY = sLogValue + 84;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_UPDATE_PASSENGER_HEAT_NOT_PRESS = sLogValue + 85;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_UPDATE_DRIVER_VENT_ENTRY = sLogValue + 86;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_UPDATE_DRIVER_VENT_NOT_PRESS = sLogValue + 87;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_UPDATE_DRIVER_HEAT_ENTRY = sLogValue + 88;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_UPDATE_DRIVER_HEAT_NOT_PRESS = sLogValue + 89;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_SET_DRIVER_VENT_RUNNABLE = sLogValue + 90;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_SET_DRIVER_HEAT_RUNNABLE = sLogValue + 91;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_SET_HEATED_WHEEL_RUNNABLE = sLogValue + 92;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_SET_PASSENGER_VENT_RUNNABLE = sLogValue + 93;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_SET_PASSENGER_HEAT_RUNNABLE = sLogValue + 94;

    /**
     *  Instance for the log dog.*/
    public static final  int LOG_CLIMATE_UPDATE_INITIALCALL_STATUS = sLogValue + 95;

}