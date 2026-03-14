/**
 * @file       Constants.java
 * @brief      Constants class defines the constant variables used in Climate HMI.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Merlin
 */

package com.mitsubishielectric.ahu.app.climate.common.constant;

import androidx.annotation.IntDef;
import androidx.annotation.StringDef;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;


/**
 * @brief Constants class  provide Constants for Climate HMI.
 */
public final class Constants {

    /**
     * Constant defining TAG used in Logger.
     */
    public static final String TAG = "CLIMATE_HMI";

    /**
     * Service binder type.
     */
    public static final String BINDER_TYPE = "binderType";

    /**
     *  Constant key for space.
     */
    public static final String SPACE = " ";

    /**
     * Method to update the degree symbol while showing the temp.
     */
    public static final char DEGREE_SYMBOL = 0x00B0;

    /**
     * Event status
     */
    public static final int ON_DESTROY = 201;

    /**
     * Event status.
     */
    public static final int ON_CREATE = 202;

    /**
     * Invalid data index
     */
    public static final int INVALID_DATA_VALUE = -1;

    /**
     * Initial seat mode constant for handling view visibility to VISIBLE after all initialization
     * is completed
     */
    public static final int INITIAL_VISIBILITY_UPDATE = -1;

    /**
     * Invalid data index
     */
    public static final int INVALID_MODE_DATA_VALUE = -5;

    /**
     * Invalid data index
     */
    public static final int INVALID_POWER_VALUE = -1;

    /**
     * Invalid data index
     */
    public static final int INVALID_LEVEL = -1;

    /**
     * Binder type value.
     */
    public static final int BINDER_TYPE_VALUE = 0;

    /**
     * Constant defining Status for the initial state.
     */
    public static final String CLIMATE_INITIAL_POWER_STATUS = "climate_initial_state";

    /**
     * Vehicle service Vehicle HMI shared prefs.
     */
    public static final String CLIMATE_PREFS_FILE = "climatehmi_prefs";

    /**
     * Constant for holding bundle extra.
     */
    public static final String BROADCAST_HMI_EXTRA = "data";

    /**
     * String constant comma delimiter.
     */
    public static final String COMMA_DELIMITER = ",";

    /**
     * String constant for Arabic Language.
     */
    public static final String CLIMATE_ARABIC_LANGUAGE = "ar";

    /**
     * Constant defining Status ON.
     */
    public static final int STATUS_ON = 1;

    /**
     * Constant defining Status OFF.
     */
    public static final int STATUS_OFF = 0;

    /**
     * Constant default value.
     */
    public static final int INDICATOR_POSITION_LEFT = 0;

    /**
     * Constant default value.
     */
    public static final int INDICATOR_POSITION_RIGHT = 1;

    /**
     * Constant defining comfort fault not present.
     */
    public static final int COMFORT_FAULT_NOT_PRESENT = 0;

    /**
     * Constant for default Settings Value.
     * */
    public static final int DEFAULT_SHORTCUT_COLUMNS = 3;

    /**
     * Constant for default Settings Value.
     * */
    public static final int DEFAULT_SHORTCUT_COLUMNS_TEN_POINT_INCH = 3;
    /**
     * Constant for default Settings Value.
     * */
    public static final int DEFAULT_INT_VALUE_ONE = 1;

    /**
     * Constant for 180 Rotation Value.
     * */
    public static final int CLIMATE_ROTATE_180 = 180;

    /**
     * Constant defining Climate Seat service initialized.
     */
    public static final int CLIMATE_SEAT_SERVICE_INITIALIZED = 2000;

    /**
     * Feature is not available.
     */
    public static final int FEATURE_UPDATE_COMPLETED = 3000;

    /**
     * Constant for the data initial status update complited.
     */
    public static final int CLIMATE_FRONT_STATUS_UPDATE_COMPLETED = 3001;

    /**
     * Constant for the data initial status update complited.
     */
    public static final int CLIMATE_REAR_STATUS_UPDATE_COMPLETED = 3002;

    /**
     * Feature is not available.
     */
    public static final int FEATURE_AVAILABILITY_UPDATE_COMPLETED = 3003;

    /**
     * Feature is not available.
     */
    public static final int COMFORT_FEATURE_UPDATED = 4000;

    /**
     * Constant for the data initial status update complited.
     */
    public static final int COMFORT_STATUS_UPDATE_COMPLETED = 4001;

    /**
     * Constant for keeping the width of 25*50 widget for 10.1P.
     */

    public static final int WIDGET_ONE_FULL_WIDTH = 928;

    /**
     * Constant for keeping the width of 25*50 widget for 10.1P.
     */
    public static final int WIDGET_ONE_FULL_HEIGHT = 376;

    /**
     * Constant for keeping the width of 25*50 widget for 10.1L.
     */
    public static final int WIDGET_ONE_FULL_HEIGHT_TEN = 380;

    /**
     * Bundle extras key
     */
    public static final String EXTRA_CLIMATE_TAB_INDEX = "extra_climate_tab_index";

    /**
     * Constant defining for Climate tab index.
     */
    public static final int CLIMATE_TAB_INDEX = 0;

    /**
     * Constant defining for Comfort tab index.
     */
    public static final int COMFORT_TAB_INDEX = 2;

    /**
     * Constance value of the current index value.
     */
    public static final String EXTRA_CURRENT_TAB_INDEX = "climate_current_tab_index";

    /**
     * Constant defining for driver seat zone
     */
    public static final int CLIMATE_DRIVER_SEAT_ZONE = 21;

    /**
     * Constant defining for driver seat zone
     */
    public static final int CLIMATE_DRIVER_TEMP_ZONE = 22;


    /**
     * Constant defined for error present
     */
    public static final int FAIL_STATUS_PRESENT = 1;

    /**
     * Service connected status.
     */
    public static final int SERVICE_CONNECTED = 1;

    /**
     * Constant defining Default Value.
     */
    public static final int PROPERTY_DEFAULT_VALUE = -1;

    /**
     * Feature is not available.
     */
    public static final int FEATURE_NOT_AVAILABLE = -99;

    /**
     * Climate seat feature working.
     */
    public static final int CLIMATE_SEAT_FEATURE_WORKING = 1;

    /**
     * Climate seat feature not working.
     */
    public static final int CLIMATE_SEAT_FEATURE_NOT_WORKING = -1;

    /**
     * Constant for default Settings Value.
     */
    public static final int DEFAULT_COMFORT_COLUMNS = 3;

    /**
     * Feature is not available.
     */
    public static final int FEATURE_AVAILABLE = 1;

    /**
     * Constant default value.
     */
    public static final int DEFAULT_INDEX_VALUE = 0;

    /**
     *  Constant for empty String.
     */
    public static final String EMPTY_STRING = "";

    /**
     * Constant for Blank Space.
     */
    public static final String BLANK_SPACE = " ";

    /**
     * Climate Hmi broadcast init receiver action id.
     */
    public static final String CLIMATE_HMI_PACKAGE_NAME
            = "com.mitsubishielectric.ahu.app.climate";

    public static final int CLIMATE_HMI_NULL = 0;

    /**
     * Constant for keeping the width of 50*50 widget for 10.1P.
     */
    public static final int WIDGET_HALF = 1104;

    /**
     * Constant for keeping the width of 25*50 widget for 10.1P.
     */
    public static final int WIDGET_ONE_FULL_WIDTH_POTRAIT = 548;

    /**
     * Constant for keeping the height of 25*50 widget for 10.1.
     */
    public static final int WIDGET_ONE_FULL_HEIGHT_POTRAIT = 376;

    /**
     * Constant for Pressed/Not Pressed delay for Hvac Power request
     */
    public static final int POWER_PRESSED_DELAY = 50;

    /**
     * Tag of Handler thread
     */
    public static final String HVAC_POWER_HANDLER_THREAD = "HvacPowerHandlerThread";


    /*
     *Touch handler key status.
     */
    @StringDef({
            TouchHandler.VIEW_ID,
            TouchHandler.KEY_STATUS
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface TouchHandler {
        String VIEW_ID = "VIEW_ID";
        String KEY_STATUS = "KEY_STATUS";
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

    /**
     * Tab index
     */
    @IntDef({
            TabIndex.INVALID_TAB_INDEX,
            TabIndex.FRONT_TAB_INDEX,
            TabIndex.REAR_TAB_INDEX,
            TabIndex.SEATS_TAB_INDEX
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface TabIndex {
        int INVALID_TAB_INDEX = -1;
        int FRONT_TAB_INDEX = 0;
        int REAR_TAB_INDEX = 1;
        int SEATS_TAB_INDEX = 2;
    }

    /**
     * Tab
     */
    @StringDef({
            TabIndexStr.INVALID_TAB_INDEX,
            TabIndexStr.FRONT_TAB_INDEX,
            TabIndexStr.REAR_TAB_INDEX,
            TabIndexStr.SEATS_TAB_INDEX
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface TabIndexStr {
        String INVALID_TAB_INDEX = "-1";
        String FRONT_TAB_INDEX = "0";
        String REAR_TAB_INDEX = "1";
        String SEATS_TAB_INDEX = "2";
    }

    /**
     * Page Id status
     */
    @IntDef({
            PageId.FRONT_ON,
            PageId.FRONT_OFF,
            PageId.REAR_ON,
            PageId.REAR_OFF,
            PageId.FRONT_AUTO_ON,
            PageId.FRONT_AUTO_OFF
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface PageId {
        int FRONT_ON = 1001;
        int FRONT_OFF = 1002;
        int REAR_ON = 1003;
        int REAR_OFF = 1004;
        int FRONT_AUTO_ON = 1005;
        int FRONT_AUTO_OFF = 1006;
    }

    /**
     * Button status
     */
    @IntDef({
            ButtonStatus.STATUS_ON,
            ButtonStatus.STATUS_OFF
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface ButtonStatus {
        int STATUS_ON = 1;
        int STATUS_OFF = 0;
    }

    /**
     * Comfort Type status
     */
    @IntDef({
            ComfortSeatFailStatus.PRESENT,
            ComfortSeatFailStatus.NOT_PRESENT
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface ComfortSeatFailStatus {
        int PRESENT = 1;
        int NOT_PRESENT = 0;
    }


    /**
     * Comfort widget Type status
     */
    @IntDef({
            WidgetPageConfig.SMALL,
            WidgetPageConfig.MEDIUM,
            WidgetPageConfig.LARGE,
            WidgetPageConfig.INVALID
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface WidgetPageConfig {
        int SMALL = 1;
        int MEDIUM = 2;
        int LARGE = 3;
        int INVALID = -1;
    }

    /**
     * Comfort Type status
     */
    @IntDef({
            ComfortType.HEATED,
            ComfortType.VENTED,
            ComfortType.STEERING_WHEEL
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface ComfortType {
        int HEATED = 1;
        int VENTED = 2;
        int STEERING_WHEEL = 3;
    }

    /**
     * HVAC Service info
     */
    @StringDef({HvacServiceInfo.PACKAGE_NAME,
            HvacServiceInfo.CLASS_NAME})
    @Retention(RetentionPolicy.SOURCE)
    public @interface HvacServiceInfo {
        String PACKAGE_NAME = "com.mitsubishielectric.ahu.appservice.vehicleservice";
        String CLASS_NAME = "com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.HvacService";
    }

    /**
     * Climate seat Service info
     */
    @StringDef({SeatServiceInfo.PACKAGE_NAME,
            SeatServiceInfo.CLASS_NAME})
    @Retention(RetentionPolicy.SOURCE)
    public @interface SeatServiceInfo {
        String PACKAGE_NAME = "com.mitsubishielectric.ahu.appservice.vehicleservice";
        String CLASS_NAME = "com.mitsubishielectric.ahu.appservice.vehicleservice"
                + ".comfortseatservice.ComfortSeatService";
    }

    /**
     * Comfort Shortcut Data indices
     */
    public @interface ComfortShortcutListItemDataIndex {
        int COMFORT_ID = 0;
        int COMFORT_TITLE_KEY = 1;
        int COMFORT_ENABLED_STATUS = 2;
        int COMFORT_SHORTCUT_ID = 3;
        int COMFORT_STATUS = 4;
        int COMFORT_MAXLEVEL = 5;
        int COMFORT_WIDGET_SIZE = 6;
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
     *  Constant key for Is Transparent.
     */
    public static final String IS_TRANSPARENT = "IsTransparent";

    /**
     *  Constant key for Notify Property type.
     */
    public static final String KEY_PROPERTY_TYPE = "NotifyPropertyType";

    /**
     *  Constant key for Notify status.
     */
    public static final String KEY_STATUS = "NotifyStatus";

    /**
     *  Constant key for vehicle model.
     */
    public static final String KEY_VEHICLE_MODEL = "VehicleModel";

    /**
     *  Constant key target.
     */
    public static final String TARGET = ",";

    /**
     *  Constant key for replacement.
     */
    public static final String REPLACEMENT = ".";

    /**
     *  Constant key for log dog.
     */
    public static final int CLIMATE_ON_FRAGMENT_ID = 1;

    /**
     *  Constant key for log dog.
     */
    public static final int CLIMATE_OFF_FRAGMENT_ID = 2;

    /**
     *  Constant key for comfort hmi logger id.
     */
    public static final int COMFORT_LOGGER_ID = LogUtility.CLIMATE_HMI_LOG_FUNCTION_ID;

    /**
     * Initialize a string for short cut ID.
     */
    public static final int COMFORT_ID = 0;

    /**
     * Initialize a string for short cut ID.
     */
    public static final int EXTERNAL_BACK_KEY_PRESS = 600;

    /**
     * Hmi constant to hold control Id of Control Item
     */
    public static final String COMFORT_ITEM_ID = "comfort_item_id";

    /**
     * Hmi constant to hold control Id of Control Item
     */
    public static final String COMFORT_SHORTCUT_ID = "comfort_shortcut_id";

    /**
     * String constant hmi resources project.
     */
    public static final String PACKAGE_NAME = "hmi.common.resources";

    /**
     * Initialize a string for short cut name.
     */
    public static final String COMFORT_SHORTCUT_NAME_KEY = "SHORTCUT_NAME_KEY";

    /**
     * Initialize a string for short cut key.
     */
    public static final String SHORTCUT_NAME_KEY = "SHORTCUT_NAME_KEY";

    /**
     * Initialize a string for short cut key.
     */
    public static final String SHORTCUT_VALUE = "SHORTCUT_VALUE";

    /**
     * Initialize a string for short cut widget clicked.
     */
    public static final String ACTION_WIDGET_CLICKED = "ACTION_COMFORT_WIDGET_CLICKED";

    /**
     * Initialize a string for edit mode.
     */
    public static final String EXTRA_EDIT_MODE = "edit_mode";

    /**
     * Initialize a string for mode.
     */
    public static final String EXTRA_SHORTCUT_EXTERNAL_UPDATE = "external_update";

    /**
     * Initialize a string for recovery mode.
     */
    public static final String EXTRA_SHORTCUT_RECOVERY_MODE = "recovery_mode";

    /**
     * Flag used for updating the shortcut
     */
    public static final String EXTRA_SHORTCUT_IS_UPDATED = "is_updated";

    /**
     * Constant for default string value
     */
    public static final String DEFAULT_STRING_VALUE = "";

    /**
     * Variable to store the shortcut widget size bundle key.
     */
    public static final String EXTRA_WIDGET_SIZE = "widget_size";

    /**
     * Variable to store the shortcut widget size H100_W50.
     */
    public static final String WIDGET_SIZE_H100_W50 = "H100_W50";

    /**
     * Variable to store the shortcut widget size H50_W50.
     */
    public static final String WIDGET_SIZE_H50_W50 = "H50_W50";

    /**
     * Variable to store the shortcut widget size H50_W50.
     */
    public static final boolean BUNDLE_CONST_FALSE = false;

    /**
     *  Constant key for log dog.
     */
    private static int sLogConstant = 3000;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CURRENT_SCREEN_RESOLUTION = sLogConstant + 1;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CURRENT_SELECTED_SCREEN = sLogConstant + 2;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CURRENT_CHANGE_SCREEN = sLogConstant + 3;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_REAR_TAB_AVAILABLE = sLogConstant + 4;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_INIT_HVAC_SERVICE_CONNECTION = sLogConstant + 5;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_INIT_HVAC_SERVICE_DISCONNECTION = sLogConstant + 6;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_FRONT_FRAGMENT = sLogConstant + 7;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_FRONT_OFF_FRAGMENT = sLogConstant + 8;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_FRONT_PAGE_CREATED = sLogConstant + 9;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_FRONT_PAGE_ANIMATION = sLogConstant + 10;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_INVALID_LEFT_TEMP_INC = sLogConstant + 11;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_INVALID_LEFT_TEMP_DEC = sLogConstant + 12;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_INVALID_RIGHT_TEMP_INC = sLogConstant + 13;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_INVALID_RIGHT_TEMP_DEC = sLogConstant + 14;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_INVALID_AIRFLOW_MODE = sLogConstant + 15;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_MAX_DEFROST_STATUS = sLogConstant + 16;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_REAR_DEFROST_STATUS = sLogConstant + 17;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_OFF_UNREGISTER = sLogConstant + 18;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_REAR_PAGE_SELCTED = sLogConstant + 19;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_REAR_PAGE_UNSELCTED = sLogConstant + 20;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_REAR_LEFT_TEMP = sLogConstant + 21;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_REAR_RIGHT_TEMP = sLogConstant + 22;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_REAR_SYNC = sLogConstant + 23;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_REAR_LOCK = sLogConstant + 24;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_REAR_AUTO = sLogConstant + 25;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_REAR_BLOWER_OFF = sLogConstant + 26;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_REAR_BLOWER_SPEED = sLogConstant + 27;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_REAR_BLOWER_MODE = sLogConstant + 28;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_SEAT_ANIMATION = sLogConstant + 29;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_SEAT_LEFT_HAND = sLogConstant + 30;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_SEAT_RIGHT_HAND = sLogConstant + 31;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_DRIVER_SEAT_HEATED_MODE = sLogConstant + 32;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_DRIVER_SEAT_VENTED_MODE = sLogConstant + 33;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_STEERING_MODE = sLogConstant + 34;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_PSG_SEAT_HEATED_MODE = sLogConstant + 35;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_PSG_SEAT_VENTED_MODE = sLogConstant + 36;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_SERVICE_CONNECTED = sLogConstant + 37;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_SERVICE_DISCONNECTED = sLogConstant + 38;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_FRONT_TEMP_CHANGE_ERROR = sLogConstant + 39;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_DRIVER_COMFORT_SEAT_HEATED_ERROR = sLogConstant + 40;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_DRIVER_COMFORT_HEATED_WHEEL_ERROR = sLogConstant + 41;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_PSG_COMFORT_SEAT_HEATED_ERROR = sLogConstant + 42;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_POWER_STATUS_SNA = sLogConstant + 43;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_AC_STATUS_BLINK = sLogConstant + 44;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_AUTO_STATUS_BLINK = sLogConstant + 45;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_AUTO_STATUS_SNA = sLogConstant + 46;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_REAR_DEFROST_STATUS_BLINK = sLogConstant + 47;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_REAR_DEFROST_STATUS_SNA = sLogConstant + 48;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_MAX_AC_STATUS_BLINK = sLogConstant + 49;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_MAX_AC_STATUS_SNA = sLogConstant + 50;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_MAX_DEFROST_STATUS_BLINK = sLogConstant + 51;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_MAX_DEFROST_STATUS_SNA = sLogConstant + 52;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_RECIRCULATION_STATUS_BLINK = sLogConstant + 53;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_RECIRCULATION_STATUS_SNA = sLogConstant + 54;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_SYNC_STATUS_BLINK = sLogConstant + 55;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_SYNC_STATUS_SNA = sLogConstant + 56;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_REAR_LOCK_STATUS_BLINK = sLogConstant + 57;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_REAR_LOCK_STATUS_SNA = sLogConstant + 58;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_REAR_FRAGMENT = sLogConstant + 59;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_REAR_POWER_STATUS_SNA = sLogConstant + 60;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_FRONT_PAGE_TOUCH_STATUS = sLogConstant + 61;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_FEATURE_AVAILABILITY = sLogConstant + 62;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_WIDGET_UPDATE_STATUS = sLogConstant + 63;

    /**
     *  Constant key for log dog.
     */
    public static final int CLIMATE_HMI_COMFORT_SHORTCUT_CLICK = sLogConstant + 64;

    /**
     *  Constant key for log dog.
     */
    public static final int CLIMATE_HMI_COMFORT_SHORTCUT_UPDATE = sLogConstant + 65;

    /**
     *  Constant key for log dog.
     */
    public static final int CLIMATE_HMI_COMFORT_SHORTCUT_DELETE = sLogConstant + 66;

    /**
     *  Constant key for log dog.
     */
    public static final int CLIMATE_HMI_COMFORT_LOAD_CONTROLS = sLogConstant + 67;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_FRONT_MODEL_HANDLER = sLogConstant + 68;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_DRIVER_SEAT_HANDLER = sLogConstant + 69;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_UPDATE_BLOWER_SPEED_VIEW = sLogConstant + 70;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_UPDATE_TOUCH_QUEUE = sLogConstant + 71;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_UPDATE_BLOWER_SPEED_AUTO = sLogConstant + 72;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_UPDATED_STEERING_WHEEL = sLogConstant + 73;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_UPDATED_VENTED_SEAT = sLogConstant + 74;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_UPDATED_DRIVER_HEATED_SEAT = sLogConstant + 75;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_PASSENGER_UPDATED_HEATED_SEAT = sLogConstant + 76;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_PASSENGER_UPDATED_VENTED_SEAT = sLogConstant + 77;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_IS_AIRFLOW_AVAILABLE = sLogConstant + 78;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_IS_TRIMODE_AVAILABLE = sLogConstant + 79;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_IS_ALTERNATIVE = sLogConstant + 80;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_PASSENGER_SEAT_HANDLER = sLogConstant + 81;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_TOGGLE_CLIMATE_STATUS = sLogConstant + 82;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_COMFORT_FEATURE_UPDATED_ERROR = sLogConstant + 83;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_COMFORT_SEAT_NOT_AVAILABLE = sLogConstant + 84;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_UPDATE_RIGHT_TEMPERATURE_TEXT_VIEW = sLogConstant + 85;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_UPDATE_LEFT_TEMPERATURE_TEXT_VIEW = sLogConstant + 86;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_UPDATE_RIGHT_TEMPERATURE_PROGRESS_VIEW = sLogConstant + 87;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_UPDATE_LEFT_TEMPERATURE_PROGRESS_VIEW = sLogConstant + 88;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_UPDATE_TEMPERATURE_PROGRESS_VIEW = sLogConstant + 89;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_UPDATE_TEMPERATURE_CALCULATION = sLogConstant + 90;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_MAIN_ACTIVITY_CREATED = sLogConstant + 91;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_MAIN_ACTIVITY_DESTROYED = sLogConstant + 92;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_SHORTCUT_FRAGMENT_CREATED = sLogConstant + 93;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_SHORTCUT_FRAGMENT_DESTROYED = sLogConstant + 94;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_SHORTCUT_FRAGMENT_RESUMED = sLogConstant + 95;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_SHORTCUT_FRAGMENT_PAUSED = sLogConstant + 96;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_SHORTCUT_PRESENTER_SUBSCRIBED_BACK_HK = sLogConstant + 97;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_SHORTCUT_PRESENTER_UNSUBSCRIBED_BACK_HK = sLogConstant + 98;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_SHORTCUT_FRAGMENT_BACK_BUTTON_CLICKED = sLogConstant + 99;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_SHORTCUT_PRESENTER_START_OBSERVER = sLogConstant + 100;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_SHORTCUT_PRESENTER_STOP_OBSERVER = sLogConstant + 101;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_SHORTCUT_PRESENTER_BACK_BUTTON_CLICKED = sLogConstant + 102;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_SHORTCUT_MODEL_NOTIFY_PROPERTY_CHANGE = sLogConstant + 103;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_SHORTCUT_MODEL_START_OBSERVING = sLogConstant + 104;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_SHORTCUT_MODEL_STOP_OBSERVING = sLogConstant + 105;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_SHORTCUT_MODEL_BACK_BUTTON_CLICKED = sLogConstant + 106;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_SHORTCUT_MODEL_SUBSCRIBE_EXTERNAL_KEY = sLogConstant + 107;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_SHORTCUT_MODEL_UNSUBSCRIBE_EXTERNAL_KEY = sLogConstant + 108;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_PROPERY_POOL_GET_SEAT_OBSERVABLE = sLogConstant + 109;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_DRIVER_COMFORT_SEAT_VENTED_ERROR = sLogConstant + 110;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_AC_STATUS_SNA = sLogConstant + 111;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_PSG_COMFORT_SEAT_VENTED_ERROR = sLogConstant + 112;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_COMFORT_WIDGET_RELOAD_CALLED = sLogConstant + 113;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_COMFORT_WIDGET_VISIBILITY_CALLED = sLogConstant + 114;


    /**
     *  Constant key for log dog.
     */
    public static final int LOG_COMFORT_WIDGET_UPDATING_CALLED = sLogConstant + 115;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_COMFORT_WIDGET_DESTROY_CALLED = sLogConstant + 116;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_COMFORT_WIDGET_OFF_PAGE_UPDATED = sLogConstant + 117;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_COMFORT_INVALID_FRAGMENT = sLogConstant + 118;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_COMFORT_SHORTCUT_WIDGET_ID = sLogConstant + 119;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_COMFORT_INVALID_SHORTCUT_WIDGET_ID = sLogConstant + 120;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_REAR_POWER_STATUS_ON = sLogConstant + 121;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_REAR_POWER_STATUS_OFF = sLogConstant + 122;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_REAR_LOCK_STATUS = sLogConstant + 123;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_POWER_STATUS_ON = sLogConstant + 124;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_POWER_STATUS_OFF = sLogConstant + 125;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_MAX_DEFROST_STATUS_ON = sLogConstant + 126;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_MAX_DEFROST_STATUS_OFF = sLogConstant + 127;


    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_REAR_DEFROST_STATUS_ON = sLogConstant + 128;


    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_REAR_DEFROST_STATUS_OFF = sLogConstant + 129;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_POWER_MANUAL_MODE_MAN = sLogConstant + 130;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_POWER_MANUAL_MODE_AUTO = sLogConstant + 131;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_POWER_AUTO_MODE_AUTO = sLogConstant + 132;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_POWER_AUTO_MODE_MAN = sLogConstant + 133;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_UPDATED_HEATED_SEAT = sLogConstant + 134;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_UPDATE_REAR_HVAC_AUTO_MODE_AUTO = sLogConstant + 135;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_UPDATE_REAR_HVAC_AUTO_MODE_MAN = sLogConstant + 136;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_UPDATE_REAR_HVAC_MANUAL_MODE_AUTO = sLogConstant + 137;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_UPDATE_REAR_HVAC_MANUAL_MODE_MAN = sLogConstant + 138;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_BLOWER_FAN_SPEED_AUTO = sLogConstant + 139;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_SYNC_STATUS_ON = sLogConstant + 140;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_SYNC_STATUS_OFF = sLogConstant + 141;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_REAR_LOCKED_STATUS_OFF = sLogConstant + 142;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_REAR_LOCKED_STATUS_ON = sLogConstant + 143;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_AUTO_STATUS_ON = sLogConstant + 144;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_AUTO_STATUS_OFF = sLogConstant + 145;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_VENTED_SEAT_STATUS = sLogConstant + 146;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_HEATED_STEERING_WHEEL = sLogConstant + 147;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_HEATED_SEAT_FAIL_STATUS = sLogConstant + 148;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_VENTED_SEAT_FAIL_STATUS = sLogConstant + 149;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_HEATED_STEERING_WHEEL_FAIL_STATUS = sLogConstant + 150;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_PASSENGER_SEAT_ZONE_LEFT = sLogConstant + 151;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_PASSENGER_HEATED_SEAT_STATUS = sLogConstant + 152;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_PASSENGER_VENTED_SEAT_STATUS = sLogConstant + 153;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_PASSENGER_HEATED_SEAT_FAIL = sLogConstant + 154;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_PASSENGER_VENTED_SEAT_FAIL = sLogConstant + 155;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_LEFT_HAND_DRIVE = sLogConstant + 156;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_RIGHT_HAND_DRIVE = sLogConstant + 157;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_SHORTCUT_LIST_ITEM = sLogConstant + 158;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_HMI_NULL = sLogConstant + 159;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_BIND_CLIMATE_SERVICE = sLogConstant + 160;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_REGISTER_OBSERVER = sLogConstant + 161;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_UPDATE_WIDGET_VISIBILTY = sLogConstant + 162;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_UNREGISTER_OBSERVER = sLogConstant + 163;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_WIDGET_POWER_STATUS = sLogConstant + 164;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_AVAILIBILITY_DATA_UPDATE_COMPLETED = sLogConstant + 165;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_WIDGET_POWER_STATUS_UPDATE = sLogConstant + 166;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_WIDGET_BIND_CLIMATE_SERVICE = sLogConstant + 167;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_DRIVER_SEAT_LEFT = sLogConstant + 168;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_WIDGET_DRIVER_HEATED_SEAT = sLogConstant + 169;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_WIDGET_DRIVER_VENTED_SEAT = sLogConstant + 170;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_WIDGET_PASSENGER_HEATED_SEAT = sLogConstant + 171;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_WIDGET_PASSENGER_VENTED_SEAT = sLogConstant + 172;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_WIDGET_HEATED_WHEEL = sLogConstant + 173;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_MESSAGE_HANDLER = sLogConstant + 174;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_ON_DECREASE_LEFT_TEMP = sLogConstant + 175;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_ON_INCREASE_LEFT_TEMP = sLogConstant + 176;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_ON_DECREASE_RIGHT_TEMP = sLogConstant + 177;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_ON_LEFT_TEMP_STATUS = sLogConstant + 178;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_ON_RIGHT_TEMP_STATUS = sLogConstant + 179;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_ON_UPDATE_CURRENT_STATUS = sLogConstant + 180;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_ON_SET_HEATED_SEAT_STATUS = sLogConstant + 181;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_SET_VENTED_SEAT_STATUS = sLogConstant + 182;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_SET_HEATED_SEERING_STATUS = sLogConstant + 183;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_CLIMATE_BINDING_SUCCESS = sLogConstant + 184;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_CLIMATE_SET_SERVICE_CONNECTION_FAILED = sLogConstant + 185;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_UPDATE_CURRENT_VENTED_SEAT = sLogConstant + 186;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_UPDATE_CURRENT_HEATED_SEAT = sLogConstant + 187;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_UPDATE_CURRENT_HEATED_STEERING = sLogConstant + 188;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_REAR_POWER_OFF = sLogConstant + 189;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_ON_INCREASE_RIGHT_TEMP = sLogConstant + 190;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_REAR_LOCK_STATUS_OFF = sLogConstant + 191;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_UPDATE_TEMPERATURE = sLogConstant + 192;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_UPDATE_TEMPERATURE_UNIT = sLogConstant + 193;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_NOTIFY_TEMPERATURE = sLogConstant + 194;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_NOTIFY_TEMPERATURE_UNIT = sLogConstant + 195;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_NOTIFY_STATUS = sLogConstant + 196;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_GET_TEMP_INDEX = sLogConstant + 197;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_GET_INDEX = sLogConstant + 198;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_GET_SHORTCUT_INDEX = sLogConstant + 199;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_POWERCHANGED_CLIMATESTATUS = sLogConstant + 200;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_POWERCHANGED_STATUS = sLogConstant + 201;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_WIDGET_REUPDATE_DETAILS_CALLED = sLogConstant + 202;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_WIDGET_HANDLER = sLogConstant + 203;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_HVACINITIAL_UPDATE_AIRFLOW = sLogConstant + 204;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_HVAC_LISTENER_UPDATEAIRFLOW = sLogConstant + 205;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_HVACINITIAL_UPDATECURRENT_STATE = sLogConstant + 206;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_HVACINITIAL_UPDATEAVAILABILITY_CALLED = sLogConstant + 207;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_ISAIRFLOWAVAILABLE = sLogConstant + 208;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATEFRONT_PAGESELECTED_CALLED = sLogConstant + 209;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATEFRONT_ONRESUME_CALLED = sLogConstant + 210;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_REAR_ONRESUME_CALLED = sLogConstant + 211;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_REAR_ONPAUSE_CALLED = sLogConstant + 212;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_HVACMANAGER_SETCLIMATEVISIBILITY = sLogConstant + 213;

    /**
     * Constant key for log dog.
     */
    public static final int LOG_HVACMANAGER_BINDSERVICE = sLogConstant + 214;

    /**
     * Constant key for log dog.
     */
    public static final int LOG_HVACMANAGER_UNBINDSERVICEHMI = sLogConstant + 215;

    /**
     * Constant key for log dog.
     */
    public static final int LOG_CLIMATE_REAR_VISIBLEHINT_CALLED = sLogConstant + 216;

    /**
     * Constant key for log dog.
     */
    public static final int LOG_CLIMATESEATS_ONRESUME_CALLED = sLogConstant + 217;

    /**
     * Constant key for log dog.
     */
    public static final int LOG_CLIMATESEATS_ONPAGESELECTED_CALLED = sLogConstant + 218;

    /**
     * Constant key for log dog.
     */
    public static final int LOG_CLIMATE_REARBASE_PAGE_SELCTED = sLogConstant + 219;

    /**
     * Constant key for log dog.
     */
    public static final int LOG_CLIMATE_REARBASE_PAGE_UNSELCTED = sLogConstant + 220;

    /**
     * Constant key for log dog.
     */
    public static final int LOG_CLIMATE_SEATS_VISIBLEHINT_CALLED = sLogConstant + 221;

    /**
     * Constant key for log dog.
     */
    public static final int LOG_CLIMATE_FRONT_VISIBLEHINT_CALLED = sLogConstant + 222;

    /**
     * Constant key for log dog.
     */
    public static final int CLIMATE_HMI_COMFORT_SHORTCUT_WIDGET_CHANGED = sLogConstant + 223;

    /**
     * Constant key for log dog.
     */
    public static final int CLIMATE_HMI_COMFORT_SHORTCUT_UPDATE_SHORTCUT_ENTRY = sLogConstant + 224;

    /**
     * Constant key for log dog.
     */
    public static final int CLIMATE_HMI_COMFORT_SHORTCUT_RECOVERY_MODE = sLogConstant + 225;

    /**
     * Constant key for log dog.
     */
    public static final int LOG_CLIMATE_HMI_SHORTCUT_FRAGMENT = sLogConstant + 226;

    /**
     * Constant key for log dog.
     */
    public static final int LOG_CLIMATE_HMI_GETWIDGET_ID = sLogConstant + 227;

    /**
     * Constant key for log dog.
     */
    public static final int LOG_CLIMATE_HMI_CREATE_SHORTCUT_VIEW = sLogConstant + 228;

    /**
     * Constant key for log dog.
     */
    public static final int LOG_CLIMATE_HMI_INVALID_COMFORT_WIDGET_ID = sLogConstant + 229;

    /**
     * Constant key for log dog.
     */
    public static final int LOG_CLIMATE_HMI_SELECT_SHORTCUT_SOURCE_COMFORT_ID = sLogConstant + 230;

    /**
     * Constant key for log dog.
     */
    public static final int LOG_CLIMATE_HMI_SETACTIVITYRESULT = sLogConstant + 231;

    /**
     * Constant key for log dog.
     */
    public static final int LOG_CLIMATE_HMI_SHORTCUT_SELECTED_SOURCE = sLogConstant + 232;

    /**
     * Constant key for log dog.
     */
    public static final int LOG_DISABLED_SHORTCUT_INDICATOTOR_LEVEL = sLogConstant + 233;

    /**
     * Constant key for log dog.
     */
    public static final int LOG_SHORTCUT_COMFORT_VEHICLE_MODEL_CSSIM = sLogConstant + 260;

    /**
     * Constant key for log dog.
     */
    public static final int LOG_SHORTCUT_COMFORT_VEHICLE_MODEL_CSP = sLogConstant + 261;

    /**
     * Constant key for log dog.
     */
    public static final int LOG_SHORTCUT_COMFORT_VEHICLE_MODEL_CSP_SP = sLogConstant + 262;

    /**
     * Constant key for log dog.
     */
    public static final int LOG_SHORTCUT_COMFORT_VEHICLE_MODEL_SAVE_SP = sLogConstant + 263;

    /**
     * Constant key for log dog.
     */
    public static final int LOG_SHORTCUT_COMFORT_VEHICLE_MODEL_GET_SP = sLogConstant + 264;

    /**
     * Constant key for log dog.
     */
    public static final int LOG_DISABLED_SHORTCUT_ICON_MODEL_HS = sLogConstant + 265;

    /**
     * Constant key for log dog.
     */
    public static final int LOG_DISABLED_SHORTCUT_ICON_MODEL_VS = sLogConstant + 266;

    /**
     * Constant key for log dog.
     */
    public static final int LOG_SHORTCUT_COMFORT_VEHICLE_MODEL_HVAC_SM = sLogConstant + 267;

    /**
     * Constant key for log dog.
     */
    public static final int GET_LOG_SHORTCUT_COMFORT_VEHICLE_MODEL_CSSIM = sLogConstant + 268;

    /**
     * Constant key for log dog.
     */
    public static final int LOG_SHORTCUT_COMFORT_UPDATE_FROM_CACHE = sLogConstant + 269;
    /**
     * Constant key for log dog.
     */
    public static final int LOG_SHORTCUT_COMFORT_UPDATE = sLogConstant + 270;
    /**
     * Constant key for log dog.
     */
    public static final int LOG_SHORTCUT_COMFORT_NOTIFY_EVENT = sLogConstant + 271;
    /**
     * Constant key for log dog.
     */
    public static final int LOG_SHORTCUT_COMFORT_NOTIFY_TASK_NULL = sLogConstant + 272;
    /**
     * Constant key for log dog.
     */
    public static final int LOG_SHORTCUT_COMFORT_UPDATE_CALLBACK = sLogConstant + 273;
    /**
     * Constant key for log dog.
     */
    public static final int LOG_SHORTCUT_COMFORT_INIT_DATA = sLogConstant + 274;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_COMFORT_WIDGET_LAYOUTLISTENER_NULL_CHECK = sLogConstant + 269;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_COMFORT_WID_GLOB_LAYOUTLISTENER_NULL_CHECK = sLogConstant + 270;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_WIDGET_LAYOUTLISTENER_NULL_CHECK = sLogConstant + 271;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_WID_GLOB_LAYOUTLISTENER_NULL_CHECK = sLogConstant + 272;

    /**
     *  Constant key for log dog.
     */
    public static final int LOG_CLIMATE_UPDATE_REAR = sLogConstant + 273;

    /**
     * Constant key for log dog.
     */
    public static final int LOG_CLIMATE_ENABLEORDISABLE = sLogConstant + 274;

    /**
     * Constant key for log dog.
     */
    public static final int LOG_CLIMATE_REAR_INVISIBLE_TABSTATECHANGED = sLogConstant + 275;

    /**
     * Constant key for log dog.
     */
    public static final int LOG_CLIMATE_REAR_INVISIBLE = sLogConstant + 276;
    public static final int LOG_CLIMATE_HMI_HANDLER_NULL = sLogConstant + 277;
    public static final int LOG_CLIMATE_HMI_LEFT_TEMP_DOWN_PRESS_STATUS = sLogConstant + 278;
    public static final int LOG_CLIMATE_HMI_LEFT_TEMP_UP_PRESS_STATUS = sLogConstant + 279;
    public static final int LOG_CLIMATE_HMI_RIGHT_TEMP_DOWN_PRESS_STATUS = sLogConstant + 280;
    public static final int LOG_CLIMATE_HMI_RIGHT_TEMP_UP_PRESS_STATUS = sLogConstant + 281;
    public static final int LOG_CLIMATE_HMI_LEFT_TEMP_SELECTED_STATUS = sLogConstant + 282;
    public static final int LOG_CLIMATE_HMI_RIGHT_TEMP_SELECTED_STATUS = sLogConstant + 283;
    public static final int LOG_CLIMATE_HMI_STATUS_TEMP_SELECTED = sLogConstant + 284;
    public static final int LOG_CLIMATE_HMI_HVACCONTROL_CHANGED_STATUS = sLogConstant + 285;
    public static final int LOG_CLIMATE_HMI_UPDATED_BLOWER_SPEED_STATUS = sLogConstant + 286;
    public static final int LOG_CLIMATE_HMI_UPDATE_BLOWER_SPEED_AUTO = sLogConstant + 287;
    public static final int LOG_CLIMATE_HMI_UPDATE_BLOWER_SPEED_MANUAL = sLogConstant + 288;
    public static final int LOG_CLIMATE_HMI_LEFT_TEMP_CHANGED = sLogConstant + 289;
    public static final int LOG_CLIMATE_HMI_RIGHT_TEMP_CHANGED = sLogConstant + 290;
    public static final int LOG_CLIMATE_HMI_ON_FAN_SPEED_CHANGED = sLogConstant + 291;
    public static final int LOG_CLIMATE_HMI_NO_WINDSHIELD_IN_PNET = sLogConstant + 292;
    public static final int LOG_CLIMATE_HMI_AIRFLOW_PANEL_CHANGED_IN_PNET = sLogConstant + 293;
    public static final int LOG_CLIMATE_HMI_AIRFLOW_FLOOR_CHANGED_IN_PNET = sLogConstant + 294;
    public static final int LOG_CLIMATE_HMI_AIRFLOW_PANEL_FLOOR_CHANGED_IN_PNET = sLogConstant + 295;
    public static final int LOG_CLIMATE_HMI_AIRFLOW_WINDSHIELD_FLOOR_CHANGED_IN_PNET = sLogConstant + 296;

    public static final int LOG_CLIMATE_HMI_DETAILS_WIDGET_WIDTH = sLogConstant + 297;
    public static final int LOG_CLIMATE_HMI_DETAILS_WIDGET_WIDTH_100_50 = sLogConstant + 298;
    public static final int LOG_CLIMATE_HMI_WIDGET_DETAILS_PRESENTER_NULL = sLogConstant + 299;
    public static final int LOG_CLIMATE_HMI_INIT_WL_VIEW = sLogConstant + 300;
    public static final int LOG_CLIMATE_HMI_NULL_REFERENCE = sLogConstant + 301;
    public static final int LOG_CLIMATE_HMI_LEFT_TEMP_PROGRESS_VALUE = sLogConstant + 302;
    public static final int LOG_CLIMATE_HMI_LEFT_TEMP_SELECTED_VALUE = sLogConstant + 303;
    public static final int LOG_CLIMATE_HMI_RIGHT_TEMP_PROGRESS_VALUE = sLogConstant + 304;
    public static final int LOG_CLIMATE_HMI_RIGHT_TEMP_SELECTED_VALUE = sLogConstant + 305;
    public static final int LOG_CLIMATE_HMI_ON_TOUCH = sLogConstant + 306;
    public static final int LOG_CLIMATE_HMI_AIRFLOW_WINDSHIELD_VIEW_PNET = sLogConstant + 307;
    public static final int LOG_CLIMATE_HMI_AIRFLOW_PANEL_VIEW_PNET = sLogConstant + 308;
    public static final int LOG_CLIMATE_HMI_AIRFLOW_FLOOR_VIEW_PNET = sLogConstant + 309;
    public static final int LOG_CLIMATE_HMI_AIRFLOW_PANEL_FLOOR_VIEW_PNET = sLogConstant + 310;
    public static final int LOG_CLIMATE_HMI_AIRFLOW_WINDSHIELD_FLOOR_VIEW_PNET = sLogConstant + 311;
    public static final int LOG_CLIMATE_HMI_DETAILS_DESTROY_VIEW = sLogConstant + 312;
    public static final int LOG_CLIMATE_HMI_DETAILS_DESTROY_VIEW_UNREGISTER_OBSERVER = sLogConstant + 313;
    public static final int LOG_CLIMATE_HMI_DETAILS_DESTROY_VIEW_ENTRY = sLogConstant + 314;
    public static final int LOG_CLIMATE_HMI_ON_CLICK_ID = sLogConstant + 315;

    public static final int LOG_CLIMATE_HMI_INITIAL_POWER_STATUS = sLogConstant + 316;
    public static final int LOG_CLIMATE_HMI_LEFT_SEAT_VIEW_INVISIBLE = sLogConstant + 317;
    public static final int LOG_CLIMATE_HMI_RIGHT_SEAT_VIEW_INVISIBLE = sLogConstant + 318;
    public static final int LOG_CLIMATE_HMI_UPDATE_AIRFLOW_PANEL_VIEW_PNET = sLogConstant + 319;
    public static final int LOG_CLIMATE_HMI_UPDATE_AIRFLOW_FLOOR_VIEW_PNET = sLogConstant + 320;
    public static final int LOG_CLIMATE_HMI_UPDATE_WINDSHIELD_FLOOR_VIEW_PNET = sLogConstant + 321;
    public static final int LOG_CLIMATE_HMI_UPDATE_PANEL_FLOOR_VIEW_PNET = sLogConstant + 322;
    public static final int LOG_CLIMATE_HMI_UPDATE_WINDSHIELD_VIEW_PNET = sLogConstant + 323;
    public static final int LOG_CLIMATE_HMI_ON_TOUCH_ID = sLogConstant + 324;
    public static final int LOG_CLIMATE_HMI_INVALID_VIEW_ID = sLogConstant + 325;
    public static final int LOG_CLIMATE_HMI_FEATURE_VUEW_POWER_STATUS = sLogConstant + 326;
    public static final int LOG_CLIMATE_HMI_ON_OFF_BUTTON_VISIBLE = sLogConstant + 327;
    public static final int LOG_CLIMATE_HMI_DISABLE_COMPLETE_VIEW = sLogConstant + 328;

    public static final int LOG_CLIMATE_HMI_PAGEGROUP_FRAGMENT_NULL = sLogConstant + 329;
    public static final int LOG_CLIMATE_HMI_REAR_TAB_DISABLED = sLogConstant + 330;
    public static final int LOG_CLIMATE_HMI_SWITCH_TO_FRONT_TAB = sLogConstant + 331;
    public static final int LOG_CLIMATE_HMI_REAR_TAB_INDEX_IS = sLogConstant + 332;

    public static final int LOG_CLIMATE_HMI_LI_REAR_LOCK_CLICK_STATUS = sLogConstant + 333;
    public static final int LOG_CLIMATE_HMI_RL_ON_OFF_CLICK_STATUS = sLogConstant + 334;
    public static final int LOG_CLIMATE_HMI_UNHANDLED_CLICK = sLogConstant + 335;
    public static final int LOG_CLIMATE_HMI_UPDATE_LOCK_VIEW_STATUS = sLogConstant + 336;
    public static final int LOG_CLIMATE_HMI_UPDATE_BLOWER_SPEED = sLogConstant + 337;
    public static final int LOG_CLIMATE_HMI_UPDATE_BLOWER_SPEED_LOCK_ON = sLogConstant + 338;
    public static final int LOG_CLIMATE_HMI_REAR_BLOWER_ON_OFF_STATUS = sLogConstant + 339;
    public static final int LOG_CLIMATE_HMI_REAR_BLOWER_AVAILABILITY_STATUS = sLogConstant + 340;
    public static final int LOG_CLIMATE_HMI_REAR_UPDATE_STATUS = sLogConstant + 341;
    public static final int LOG_CLIMATE_HMI_REAR_ITEM_SELECTED = sLogConstant + 342;

    public static final int LOG_CLIMATE_HMI_WIDGET_ONCREATE = sLogConstant + 343;
    public static final int LOG_CLIMATE_HMI_WIDGET_ONCREATE_VIEW_CALL = sLogConstant + 344;
    public static final int LOG_CLIMATE_HMI_WIDGET_ONRESUME_CALL = sLogConstant + 345;
    public static final int LOG_CLIMATE_HMI_WIDGET_ONPAUSECALL = sLogConstant + 346;
    public static final int LOG_CLIMATE_HMI_WIDGET_ONDESTROY_CALL = sLogConstant + 347;
    public static final int LOG_CLIMATE_HMI_RESET_VALUE_WIDGET_COUNT = sLogConstant + 348;
    public static final int LOG_CLIMATE_HMI_RESET_VALUE_WIDGET_LAST_COUNT = sLogConstant + 349;

    public static final int LOG_CLIMATE_HMI_COMFORT_SHORTCUT_NAME = sLogConstant + 350;
    public static final int LOG_CLIMATE_HMI_CS_APPWIDGET_SHORTCUT_ID = sLogConstant + 351;
    public static final int LOG_CLIMATE_HMI_DELETE_SHORTCUT_ID = sLogConstant + 352;
    public static final int LOG_CLIMATE_HMI_DELETE_SHORTCUT_CORRUPTED = sLogConstant + 353;
    public static final int LOG_CLIMATE_HMI_IS_IN_EDIT_MODE = sLogConstant + 354;
    public static final int LOG_CLIMATE_HMI_CS_SHORTCUT_ID = sLogConstant + 355;
    public static final int LOG_CLIMATE_HMI_CS_SHORTCUT_WIDGET_SIZE = sLogConstant + 356;

    public static final int LOG_CLIMATE_HMI_UTILS_TEMP_FAHRENHEIT_LIST = sLogConstant + 357;
    public static final int LOG_CLIMATE_HMI_UTILS_TEMP_CELSIUS_LIST = sLogConstant + 358;
    public static final int LOG_CLIMATE_HMI_UTILS_GET_ROTATION_ANGLE = sLogConstant + 359;
    public static final int LOG_CLIMATE_HMI_UTILS_GET_CELSIOUS_TEMP_INDEX = sLogConstant + 360;
    public static final int LOG_CLIMATE_HMI_UTILS_GET_FAHRENHEIT_TEMP_INDEX = sLogConstant + 361;
    public static final int LOG_CLIMATE_HMI_UTILS_GET_MANUAL_TEMP_INDEX = sLogConstant + 362;
    public static final int LOG_CLIMATE_HMI_UTILS_GET_PREV_TEMP_AUTO_TYPE = sLogConstant + 363;
    public static final int LOG_CLIMATE_HMI_UTILS_GET_INCREASE_TEMP_AUTO_TYPE = sLogConstant + 364;
    public static final int LOG_CLIMATE_HMI_UTILS_GET_INCREASE_TEMP_UNIT = sLogConstant + 365;
    public static final int LOG_CLIMATE_HMI_UTILS_GET_MANUAL_INCREASE_TEMP_UNIT = sLogConstant + 366;
    public static final int LOG_CLIMATE_HMI_UTILS_GET_SELECTED_TEMP = sLogConstant + 367;
    public static final int LOG_CLIMATE_HMI_UTILS_GET_RELATED_TEMP = sLogConstant + 368;
    public static final int LOG_CLIMATE_HMI_UTILS_TEMP_UNIT_CELSIOUS = sLogConstant + 369;
    public static final int LOG_CLIMATE_HMI_UTILS_TEMP_UNIT_FAHRENHEIT = sLogConstant + 370;
    public static final int LOG_CLIMATE_HMI_UTILS_TEMP_UNIT = sLogConstant + 371;
    public static final int LOG_CLIMATE_HMI_UTILS_GET_PREV_TEMP_CELSIOUS = sLogConstant + 372;
    public static final int LOG_CLIMATE_HMI_UTILS_GET_PREV_TEMP_FAHRENHEIT = sLogConstant + 373;
    public static final int LOG_CLIMATE_HMI_UTILS_GET_PREV_TEMP_MANUAL = sLogConstant + 374;
    public static final int LOG_CLIMATE_HMI_UTILS_GET_NEXT_TEMP_CELSIOUS = sLogConstant + 375;
    public static final int LOG_CLIMATE_HMI_UTILS_GET_NEXT_TEMP_FAHRENHEIT = sLogConstant + 376;
    public static final int LOG_CLIMATE_HMI_UTILS_GET_NEXT_TEMP_MANUAL = sLogConstant + 377;
    public static final int LOG_CLIMATE_HMI_UTILS_GET_SELECTED_ROTATION_ANGLE = sLogConstant + 378;
    public static final int LOG_CLIMATE_HMI_UTILS_GET_SELECTED_TEMP_CELSIOUS = sLogConstant + 379;
    public static final int LOG_CLIMATE_HMI_UTILS_GET_SELECTED_TEMP_FAHRENHEIT = sLogConstant + 380;
    public static final int LOG_CLIMATE_HMI_UTILS_GET_VALUE_TEMP_CELSIOUS = sLogConstant + 381;
    public static final int LOG_CLIMATE_HMI_UTILS_GET_VALUE_TEMP_FAHRENHEIT = sLogConstant + 382;
    public static final int LOG_CLIMATE_HMI_UTILS_GET_VALUE_TEMP_MANUAL = sLogConstant + 383;

    public static final int LOG_CLIMATE_HMI_UTILS_VENTED_LEFT_SEAT_DRAWABLE = sLogConstant + 384;
    public static final int LOG_CLIMATE_HMI_UTILS_VENTED_RIGHT_SEAT_DRAWABLE = sLogConstant + 385;
    public static final int LOG_CLIMATE_HMI_UTILS_HEATED_LEFT_SEAT_DRAWABLE = sLogConstant + 386;
    public static final int LOG_CLIMATE_HMI_UTILS_HEATED_RIGHT_SEAT_DRAWABLE = sLogConstant + 387;
    public static final int LOG_CLIMATE_HMI_UTILS_HEATED_WHEEL_SEAT_DRAWABLE = sLogConstant + 388;
    public static final int LOG_CLIMATE_HMI_SEAT_WORKNG_CONDITION = sLogConstant + 389;
    public static final int LOG_CLIMATE_HMI_SEAT_ON_TOUCH_ENABLED = sLogConstant + 390;
    public static final int LOG_CLIMATE_HMI_SEAT_ON_TOUCH_HANDLED = sLogConstant + 391;
    public static final int LOG_CLIMATE_HMI_SEAT_ON_TOUCH_PLAYTONE_KEY = sLogConstant + 392;

    public static final int LOG_CLIMATE_HMI_HVAC_ISAPPFORGROUND_FALSE = sLogConstant + 393;
    public static final int LOG_CLIMATE_HMI_COMFORT_WIDGET_BINDING_CALL = sLogConstant + 394;
    public static final int LOG_CLIMATE_HMI_COMFORT_WIDGET_BINDING_SUCCESSFUL = sLogConstant + 395;
    public static final int LOG_CLIMATE_HMI_COMFORT_WIDGET_IS_FORGROUND_STATUS = sLogConstant + 396;
    public static final int LOG_CLIMATE_HMI_COMFORT_WIDGET_INTERFACE_NOT_NULL = sLogConstant + 397;
    public static final int LOG_CLIMATE_HMI_COMFORT_UNBIND_INTERFACE_NOT_NULL = sLogConstant + 398;
    public static final int LOG_CLIMATE_HMI_SERVICE_NOT_REGISTERED = sLogConstant + 399;

    public static final int LOG_CLIMATE_HMI_TOGGLE_CLIMATE_POWER = sLogConstant + 400;
    public static final int LOG_CLIMATE_HMI_TOGGLE_CLIMATE_POWER_PRESS_STATUS = sLogConstant + 401;
    public static final int LOG_CLIMATE_HMI_TOGGLE_CLIMATE_SET_POWER_PRESS_STATUS = sLogConstant + 402;
    public static final int LOG_CLIMATE_HMI_TOGGLE_CLIMATE_SEND_POWER_PRESS_STATUS = sLogConstant + 403;
    public static final int LOG_CLIMATE_HMI_COMFORT_INTERFACE_NULL = sLogConstant + 404;
    public static final int LOG_CLIMATE_HMI_SET_TEMPERATURE = sLogConstant + 405;
    public static final int LOG_CLIMATE_HMI_SET_TEMPERATURE_CALLED = sLogConstant + 406;
    public static final int LOG_CLIMATE_HMI_SET_REAR_LOCK_CALLED = sLogConstant + 407;
    public static final int LOG_CLIMATE_HMI_SET_REAR_MODE_PRESS_STATUS = sLogConstant + 408;
    public static final int LOG_CLIMATE_HMI_SET_BINDING_CALL_APP_STATE = sLogConstant + 409;
    public static final int LOG_CLIMATE_HMI_FRONT_POWER_STATE = sLogConstant + 410;
    public static final int LOG_CLIMATE_HMI_HAVC_AVAILABILITY_COMPLETE_STATUS = sLogConstant + 411;
    public static final int LOG_CLIMATE_HMI_GET_CAN_ARCHITECTURE_STATUS = sLogConstant + 412;

    public static final int LOG_CLIMATE_HMI_IS_SAMLL_FRAGMENT = sLogConstant + 413;
    public static final int LOG_CLIMATE_HMI_ON_RESUME_WIDGET_VISIBLE_STATUS = sLogConstant + 414;
    public static final int LOG_CLIMATE_HMI_ON_POUSE_WIDGET_VISIBLE_FALSE = sLogConstant + 415;
    public static final int LOG_CLIMATE_HMI_COMFORT_WIDGET_PRESENTER_NULL = sLogConstant + 416;
    public static final int LOG_CLIMATE_HMI_COMFORT_WIDGET_ON_RESUME_CALLED = sLogConstant + 417;
    public static final int LOG_CLIMATE_HMI_COMFORT_WIDGET_ON_PAUSE_CALLED = sLogConstant + 418;
    public static final int LOG_CLIMATE_HMI_COMFORT_WIDGET_ON_DESTROY_CALLED = sLogConstant + 419;

    public static final int LOG_CLIMATE_HMI_OFF_PAGE_CALLED = sLogConstant + 420;
    public static final int LOG_CLIMATE_HMI_FRAGMRNT_NULL = sLogConstant + 421;
    public static final int LOG_CLIMATE_HMI_FRONT_PAGE_CALLED = sLogConstant + 422;
    public static final int LOG_CLIMATE_HMI_FRONT_HAVC_CONTROL_AUTO_RIGHT = sLogConstant + 423;
    public static final int LOG_CLIMATE_HMI_FRONT_HAVC_CONTROL_MANUAL_RIGHT = sLogConstant + 424;
    public static final int LOG_CLIMATE_HMI_RU_VEHICLE_MODELS = sLogConstant + 425;
    public static final int LOG_CLIMATE_HMI_NOT_RU_VEHICLE_MODELS = sLogConstant + 426;
    public static final int LOG_CLIMATE_HMI_FRONT_HAVC_CONTROL_MANUAL_LEFT = sLogConstant + 427;

    public static final int LOG_CLIMATE_HMI_INCREMENT_RIGHT_TEMP_STATUS = sLogConstant + 428;
    public static final int LOG_CLIMATE_HMI_DECREMENT_RIGHT_TEMP_STATUS = sLogConstant + 429;
    public static final int LOG_CLIMATE_HMI_INCREMENT_LEFT_TEMP_STATUS = sLogConstant + 430;
    public static final int LOG_CLIMATE_HMI_DECREMENT_LEFT_TEMP_STATUS = sLogConstant + 431;

    public static final int LOG_CLIMATE_HMI_REAR_TAB_AVAILABLE = sLogConstant + 432;
    public static final int LOG_CLIMATE_HMI_REAR_TAB_GRAYED_OUT = sLogConstant + 433;
    public static final int LOG_CLIMATE_HMI_CURRENT_IMAGE_LIST_LENGTH = sLogConstant + 434;
    public static final int LOG_CLIMATE_HMI_SET_SEAT_MODE_STATUS = sLogConstant + 435;
    public static final int LOG_CLIMATE_HMI_DISABLE_VIEW_STATUS = sLogConstant + 436;
    public static final int LOG_CLIMATE_HMI_ENABLE_VIEW_STATUS = sLogConstant + 437;
    public static final int LOG_CLIMATE_HMI_CALCULATE_SEAT_MODE = sLogConstant + 438;
    public static final int LOG_CLIMATE_HMI_CALCULATE_STEERING_MODE = sLogConstant + 439;
    public static final int LOG_CLIMATE_HMI_MULTISTATE_BUTTON_ONCLICK = sLogConstant + 440;
    public static final int LOG_CLIMATE_HMI_MULTISTATE_BUTTON_SETACTION =  sLogConstant + 441;
    public static final int LOG_CLIMATE_HMI_SELECTED_LANGUAGE =  sLogConstant + 442;
    public static final int LOG_CLIMATE_HMI_FILTER_VALID_SHORTCUTS =  sLogConstant + 443;
    public static final int LOG_CLIMATE_HMI_COMFORT_SHORTCUT_RECEIVER =  sLogConstant + 444;
    public static final int LOG_CLIMATE_HMI_COMFORT_LEFT_TEMERATURE_PROGRESS =  sLogConstant + 445;
    public static final int LOG_CLIMATE_HMI_COMFORT_REAR_NOTIFY_PROPERTY_CHANGED =  sLogConstant + 446;
    public static final int LOG_CLIMATE_HMI_COMFORT_WIDEGET_MODEL_UNBIND_SERVICE =  sLogConstant + 447;
    public static final int LOG_CLIMATE_HMI_COMFORT_SHORTCUT_INTENT =  sLogConstant + 448;
    public static final int LOG_CLIMATE_HMI_MAIN_MODEL_PROPERTY_CHANGE =  sLogConstant + 449;
    public static final int LOG_CLIMATE_HMI_FRONT_MODEL_PROPERTY_CHANGE =  sLogConstant + 450;
    public static final int LOG_CLIMATE_HMI_MAIN_FRAG_POWER_STAT =  sLogConstant + 451;
    public static final int LOG_CLIMATE_HMI_HVAC_TRIP_MODE_AVAILABILITY =  sLogConstant + 452;
    public static final int LOG_CLIMATE_HMI_SERVICE_INITIAL_STATE_UPDATE_AVAILABILITY_STATUS =  sLogConstant + 453;
    public static final int LOG_CLIMATE_HMI_SERVICE_INITIAL_STATE_UPDATE_STATUS =  sLogConstant + 454;
    public static final int LOG_CLIMATE_HMI_INPUT_KEY_SERVICE_KEYCB =  sLogConstant + 455;
    public static final int LOG_CLIMATE_HMI_INPUT_KEY_SERVICE_BACKKEY =  sLogConstant + 456;
    public static final int LOG_CLIMATE_HMI_SHORTCUT_UPDATEVIEW_RECEIVER =  sLogConstant + 457;
    public static final int LOG_HVACMANAGER_SETREARVISIBILITY =  sLogConstant + 458;
    public static final int LOG_COMFORT_SHORTCUT_GRID_ADAPTER =  sLogConstant + 459;
    public static final int LOG_COMFORT_HVAC_SERVICE_LISTENER =  sLogConstant + 460;
    public static final int LOG_COMFORT_SMALL_DETAILS_FRAGMENT =  sLogConstant + 461;
    public static final int LOG_CLIMATE_WIDGET_SMALL_DETAILS_FRAGMENT =  sLogConstant + 462;
    public static final int LOG_CLIMATE_REAR_OFF_PAGE =  sLogConstant + 463;
    public static final int LOG_COMFORT_WIDGET_DETAILS_FRAGMENT =  sLogConstant + 464;
    public static final int LOG_CLIMATE_REAR_BASE_FRAGMENT =  sLogConstant + 464;
    public static final int LOG_COMFORT_DRIVER_DISTRACTION =  sLogConstant + 465;
    public static final int LOG_CLIMATE_GET_SHORTCUT_ITEMS =  sLogConstant + 466;
    public static final int LOG_CLIMATE_WIDGET_DETAIL_PRESENTER =  sLogConstant + 467;
    public static final int LOG_CLIMATE_REAR_PRESENTER =  sLogConstant + 468;
    public static final int LOG_CLIMATE_SERVICE_INTERFACE_MANAGER =  sLogConstant + 469;
    public static final int LOG_CLIMATE_REAR_BASE_PRERSENTER =  sLogConstant + 470;
    public static final int LOG_CLIMATE_WIDGET_DETAILS_OFF_FRAGMENT =  sLogConstant + 471;
    public static final int LOG_CLIMATE_SHORTCUT_PRESENTER =  sLogConstant + 472;
    public static final int LOG_CLIMATE_HMI_WIDGET_CONSTRUCTOR =  sLogConstant + 473;
    public static final int LOG_CLIMATE_HMI_COMFORT_WIDEGET_MODEL_BIND_SERVICE =  sLogConstant + 474;
    public static final int LOG_CLIMATE_HMI_COMFORT_WIDGET_BIND_SERVICE =  sLogConstant + 475;
    public static final int LOG_CLIMATE_HMI_COMFORT_WIDGET_IS_ADDED = sLogConstant + 476;
    public static final int LOG_CLIMATE_HMI_COMFORT_WIDGET_LOADIND_DELAY = sLogConstant + 477;
    public static final int LOG_CLIMATE_HMI_COMFORT_WIDGET_HANDLE_ON_RESUME = sLogConstant + 478;
    public static final int LOG_CLIMATE_HMI_COMFORT_WIDGET_HANDLE_ON_PAUSE = sLogConstant + 479;
    public static final int LOG_CLIMATE_HMI_COMFORT_WIDGET_ON_RELOAD_UPDATE = sLogConstant + 480;
    public static final int LOG_SHORTCUT_COMFORT_INIT_DRIVER =  sLogConstant + 481;
    public static final int LOG_FRAGMENT_STATE_SAVED = sLogConstant + 482;
    public static final int LOG_CLIMATE_HMI_VIEW_ID = sLogConstant + 483;
    public static final int LOG_CLIMATE_NOTIFY_POWER_STATUS = sLogConstant + 484;
    public static final int LOG_CLIMATE_NOTIFY_DEFROST_STATUS = sLogConstant + 485;
    public static final int LOG_CLIMATE_NOTIFY_AC_STATUS = sLogConstant + 486;
    public static final int LOG_CLIMATE_NOTIFY_AIRFLOWMODE = sLogConstant + 487;
    public static final int LOG_CLIMATE_PRESS_REQUEST_SENT = sLogConstant + 488;
    public static final int LOG_CLIMATE_NOTIFY_SYNC = sLogConstant + 488;
    public static final int LOG_CLIMATE_NOTIFY_AUTO = sLogConstant + 489;
    public static final int LOG_COMFORT_WORKING_STATUS = sLogConstant + 490;
    public static final int LOG_CLIMATE_HMI_WIDGET_ONSTART_CALL = sLogConstant + 491;
    public static final int LOG_CLIMATE_HMI_SETACTIVITYRESULT_CALL = sLogConstant + 492;
    public static final int LOG_CLIMATE_HMI_NOTIFY_DRIVER_DISTRACTION = sLogConstant + 493;
    public static final int LOG_CLIMATE_HMI_ON_SELECT_SHORTCUT_SOURCE = sLogConstant + 494;
    public static final int LOG_CLIMATE_HMI_FINISHACTIVITY = sLogConstant + 495;
    public static final int LOG_COMFORT_ONCONFIGURATION_CHANGED = sLogConstant + 496;
    public static final int LOG_CLIMATE_HMI_IS_BEV_VEHICLE = sLogConstant + 497;
    public static final int LOG_CLIMATE_HMI_TAB_INDEX = sLogConstant + 498;
    public static final int LOG_CLIMATE_HMI_ISPNET = sLogConstant + 499;
    public static final int LOG_CLIMATE_HMI_CANARCH = sLogConstant + 500;
    public static final int LOG_CLIMATE_HMI_FINISHACTIVITY_NULL = sLogConstant + 501;
    public static final int LOG_CLIMATE_HMI_WL_BLOWER_AVILABILITY = sLogConstant + 502;
    public static final int LOG_CLIMATE_HMI_AIRFLOW_DRAWABLE = sLogConstant + 503;
    public static final int LOG_CLIMATE_SET_BACKGROUND = sLogConstant + 504;
    public static final int LOG_CLIMATE_SET_SELECTED = sLogConstant + 505;
    public static final int LOG_CLIMATE_GET_SELECTED = sLogConstant + 505;
    public static final int LOG_CLIMATE_HMI_GET_DRAWABLE = sLogConstant + 506;
    public static final int LOG_CLIMATE_HMI_ILLEGALSTATE_ERROR = sLogConstant + 507;


    /**
     *  Constructor method
     */
    private Constants() {

    }

}
