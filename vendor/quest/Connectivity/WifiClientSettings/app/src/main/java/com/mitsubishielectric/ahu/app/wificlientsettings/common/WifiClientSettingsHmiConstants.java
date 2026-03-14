/**
 * @file      WifiClientSettingsHmiConstants.java
 * @brief     This file contains the constants used for wifi client settings.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Nimitha
 */

package com.mitsubishielectric.ahu.app.wificlientsettings.common;

import android.net.wifi.WifiManager;
import androidx.annotation.IntDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * The class contains constants used for wifi client settings.
 */
public final class WifiClientSettingsHmiConstants {

    /**
     * Constant defining TAG_TBM_FOTA_SERVICE used in Logger.
     */
    public static final String TAG_WIFICLIENTSETTINGS = "WIFICLIENTSETTINGS";

    /**
     * Constant to indicate class name
     */
    public static final String WIFICLIENTSETTINGS_CLASS_NAME =
            "com.mitsubishielectric.ahu.app.wificlientsettings.WifiClientSettingsActivity";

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
     * Constant to denote binder type.
     */
    public static final String WIFICLIENTSETTINGS_BINDER_TYPE = "binderType";

    /**
     * Key used for fetching vehicle model proxy parameter
     */
    public static final String PROXY_VEHICLE_MODEL = "VEHICLE_MODEL";

    /**
     * Constant for sending status code
     */
    public static final String VEHICLE_MODEL_STATUS = "vehicleModel";

    /**
     * Constant for default time interval.
     */
    public static final int DEFAULT_TIME_INTERVAL = 1000;

    /**
     * Constant for default last pressed.
     */
    public static final long DEFAULT_TIME_LAST_PRESSED = 0;

    /**
     * Constants used for default receipt number
     */
    public static final int DEFAULT_RECEIPT_NUMBER = 0;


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
     * CAN architecture constants will be added here.
     */
    public @interface CanArchitecture {
        int ATL_LOW = 0;
        int ATL_MI = 1;
        int ATL_HI = 2;
        int PNET = 3;
        int CUSW = 4;
        int DEFAULT = 5;
    }

    /**
     *  String constants for list item types.
     */
    public static final String TAG = "WifiClientSettings";

    /**
     * Constant to indicate wifi password default length
     */
    public static final int PASSWORD_LENGTH = 8;

    /**
     * Constant for sending status code
     */
    public static final String CAMPAIGN_STATUS_CODE = "statusCode";

    /**
     * Constant for getting calling activity package name
     */
    public static final String WC_PACKAGE_EXTRA = "WC_PACKAGE_EXTRA";

    /**
     * Constant for storing vehicle package name
     */
    public static final String VEHICLE_PACKAGE_NAME = "com.mitsubishielectric.ahu.app.vehicle";

    /**
     * Constant for no tbm
     */
    public static final String NO_TBM = "no_tbm";

    /**
     * Constant to indicate display x coordinate position
     */
    public static final int X_POSITION = 0;

    /**
     * Constant to indicate display y coordinate position
     */
    public static final int Y_POSITION = 0;

    /**
     * String constants for empty string.
     */
    public static final String EMPTY_STRING = "";

    /**
     * Key for checking invalid position in list.
     */
    public static final int INVALID_POSITION = -1;

    /**
     * String constants for dummy password.
     */
    public static final String DUMMY_PASS_WORD = "12345678";

    /**
     * Service class name used for binding with VehicleConfig service
     */
    public static final String VEHICLE_CONFIG_READER_SERVICE
            = "com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigServiceReader";

    /**
     * IDs used for default country code
     */
    public static final int DEFAULT_COUNTRY_CODE = 0;

    /**
     * IDs used for HongKong Country code
     */
    public static final int HONG_KONG_COUNTRY_CODE = 91;

    /**
     * Key used for fetching corresponding country code.
     */
    public static final String PROXI_COUNTRY_CODE = "PROXI_COUNTRY_CODE";

    /**
     * Key used for fetching corresponding country code in PNet architecture.
     */
    public static final String PNET_PROXI_COUNTRY_CODE = "PNET_PROXI_DESTINATION";

    /**
     * Constant to denote wifi network list item count
     */
    public static final int NETWORK_LIST_COUNT_TWO = 2;

    /**
     * Constant to denote wifi network list item count
     */
    public static final int NETWORK_LIST_COUNT_FOUR = 4;

    /**
     * Constant to denote AP disabled state
     */
    public static final int WC_AP_DISABLED = 1;

    /**
     * Constant to denote AP enabled state
     */
    public static final int WC_AP_ENABLED = 4;

    /**
     * Constant to denote WiFi STA enabled state
     */
    public static final int WC_STA_ENABLED = 0;

    /**
     * Constant to denote WiFi STA disabled state
     */
    public static final int WC_STA_DISABLED = 1;

    /**
     * Constant to denote popup height
     */
    public static final int POPUP_HEIGHT = 768;

    /**
     * Constant to denote popup width
     */
    public static final int POPUP_WIDTH = 1500;

    /**
     * Integer constants for minimum password characters.
     */
    public static final int MINIMUM_PASSWORD_LENGTH = 8;

    /**
     * Integer constants for minimum password characters.
     */
    public static final int HK_ACTION_VALUE_TWO = 2;

    /**
     * Integer constants for minimum password characters.
     */
    public static final int HK_ACTION_VALUE_THREE = 3;

    /**
     * String constants for wifi configuration format.
     */
    public static final String WIFI_CONFIGURATION_FORMAT = "\"%s\"";

    /**
     * String constants for Wifi network type WPA2.
     */
    public static final String WIFI_NETWORKTYPE_WPA2 = "WPA2";

    /**
     * String constants for Wifi network type SAE.
     */
    public static final String WIFI_NETWORKTYPE_SAE = "SAE";

    /**
     * String constants for Wifi Canceled Intent
     */
    public static final String WIFI_CANCELED_INTENT = "wificlientsettings_wifi_canceled";

    /**
     * String constants for Wifi Canceled Intent
     */
    public static final String WIFI_ENABLED_INTENT = "wificlientsettings_wifi_enable";

    /**
     * String constants for Wifi Canceled Intent
     */
    public static final String WIFI_DISABLED_INTENT = "wificlientsettings_wifi_disable";

    /**
     * String constants for Wifi Canceled Intent
     */
    public static final String WIFI_CLIENT_EXIT_INTENT = "wificlientsettings_exit_intent";

    /**
     *Repeated message used in trace log.
     */
    public static final String NAME_NOT_FOUND_EXCEPTION = "name_not_found_exception";

    /**
     * Intent action used for timer broadcast
     */
    public static final String WIFI_CLIENT_TIMER_INTENT  = "wificlientsettings_timer_intent";

    /**
     * Integer constants for default style attribute.
     */
    public static final int DEFAULT_STYLE_ATTRIBUTE = 0;

    /**
     * Integer constants for default style resource.
     */
    public static final int DEFAULT_STYLE_RESOURCE = 0;

    /**
     * Intent indicating WC back button pressed
     */
    public static final String INTENT_WC_BACKBUTTON_PRESSED = "WC_BACKBUTTON_PRESSED";

    /**
     * Integer constants for default start position.
     */
    public static final int DEFAULT_LIST_START_POSITION = 0;

    /**
     * Integer constant for default margin
     */
    public static final int DEFAULT_MARGIN = 0;

    /**
     * Integer constant for wifi host mode
     */
    public static final int WIFI_HOST_MODE = 1;

    /**
     * Integer constant for wifi client mode
     */
    public static final int WIFI_CLIENT_MODE = 2;

    /**
     * Key used for fetching architecture value.
     */
    public static final String PROXI_CAN_ARCHI_CODE = "CAN_ARCHI";

    /**
     *  Constant to indicate the default CAN architecture value
     */
    public static final int DEFAULT_ARCHITECTURE_VALUE = -1;

    /**
     * Key for getting scrolling start position and invalid position in list.
     */
    @IntDef({ScrollBarPosition.INVALID_POSITION,
            ScrollBarPosition.START_POSITION,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface ScrollBarPosition {
        int INVALID_POSITION = -1;
        int START_POSITION = 0;
    }

    /**
     * Key for Keeping MessageFragment message states.
     */
    @IntDef({MessageState.WIFI_ENABLING,
            MessageState.WIFI_CONFIGURING,
            MessageState.WIFI_EXITING,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface MessageState {
        int WIFI_ENABLING = 0;
        int WIFI_CONFIGURING = 1;
        int WIFI_EXITING = 2;
    }

    /**
     * IDs used for WiFi strength icon states.
     */
    @IntDef({SignalStrength.SIGNAL_STRENGTH_INVALID,
            SignalStrength.SIGNAL_STRENGTH_ZERO,
            SignalStrength.SIGNAL_STRENGTH_ONE,
            SignalStrength.SIGNAL_STRENGTH_TWO,
            SignalStrength.SIGNAL_STRENGTH_THREE,
            SignalStrength.SIGNAL_STRENGTH_FOUR
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface SignalStrength {
        int SIGNAL_STRENGTH_INVALID = -1;
        int SIGNAL_STRENGTH_ZERO = 0;
        int SIGNAL_STRENGTH_ONE = 1;
        int SIGNAL_STRENGTH_TWO = 2;
        int SIGNAL_STRENGTH_THREE = 3;
        int SIGNAL_STRENGTH_FOUR = 4;
    }

    /**
     * IDs used for screen transitions
     */
    @IntDef({ScreenId.SCREEN_ID_WIFI_MESSAGE,
            ScreenId.SCREEN_ID_WIFI_LIST})
    @Retention(RetentionPolicy.SOURCE)
    public @interface ScreenId {
        int SCREEN_ID_WIFI_MESSAGE = 0;
        int SCREEN_ID_WIFI_LIST = 1;
    }

    /**
     * Hard key constance
     */
    @IntDef({HkSubscribeStatus.SUBSCRIBE,
            HkSubscribeStatus.UNSUBSCRIBE})
    @Retention(RetentionPolicy.SOURCE)
    public @interface HkSubscribeStatus {
        int SUBSCRIBE = 0;
        int UNSUBSCRIBE = 1;
    }
    /**
     * Constants used for software update popup types
     */
    public static final int POPUP_WC_DRIVER_DISTRACTION = 1;
    public static final int POPUP_WC_INCORRECT_PASSWORD = 2;
    public static final int POPUP_WC_DELAY_POPUP = 3;

    /**
     * Constants used for network security types
     */
    public static final int WIFI_NETWORK_SECURITY_WPA2 = 1;
    public static final int WIFI_NETWORK_SECURITY_SAE = 8;

    /**
     * Popup constants.
     */
    public static final int DEFAULT_SHOWING_STATUS = 0;
    public static final int INVALID_RECEIPT_NUMBER = -1;
    public static final int POPUP_REQUEST_CODE = 1;

    /**
     * Constants to indicate events for wifi client settings.
     */
    public static final String SCAN_RESULT =
            WifiManager.SCAN_RESULTS_AVAILABLE_ACTION;

    public static final String NETWORK_STATE_CHANGE =
            WifiManager.NETWORK_STATE_CHANGED_ACTION;

    public static final String WIFI_STATE_CHANGED =
            WifiManager.WIFI_STATE_CHANGED_ACTION;

    public static final String SUPPLICANT_STATE_CHANGED =
            WifiManager.SUPPLICANT_STATE_CHANGED_ACTION;

    /**
     * Service package name used for binding with Extended service
     */
    public static final String EXTENDED_SERVICE_PACKAGE
            = "com.mitsubishielectric.ahu.efw.lib.extendedservicemanager";

    /**
     * Service class name used for binding with EXTENDED service
     */
    public static final String EXTENDED_SERVICE_CLASS = "com.mitsubishielectric.ahu.efw.lib."
            + "extendedservicemanager.ExtSrvMngService";

    /**
     * IDs used for service side trigger identification
     */
    public static final int TYPE_DRIVER_DISTRACTION_STATUS = 1;

    /**
     * Key for storing driver distraction data.
     */
    public static final String KEY_DDSERVICE_DATA = "KEY_DDSERVICE_DATA";

    /**
     * Constants to replace double quotes
     */
    public static final String DOUBLE_QUOTES_TEMPLATE = "\"";

    /**
     * Constants to Vehicle model DS
     */
    public static final String VEHICLE_DS = "DS";

    /**
     * Float constants for default alpha value.
     */
    public static final float DEFAULT_ALPHA_VALUE = 0;

    /**
     * Float constants for Invalid index.
     */
    public static final int INVALID_INDEX = -1;

    /**
     * IDs used for back button event
     */
    public static final int BACK_BUTTON_EVENT = 1;

    /**
     * Constants for WifiDetailsFragment.
     */
    public static final String WIFIDETAILS_FRAGMENT_KEY =  "WIFIDETAILS_FRAGMENT_KEY";

    /**
     * Constants for System state default value.
     */
    public static final String ISM_SYSTEM_STATE_DEFAULT =  "NOT_FULL";

    /**
     * @brief Default private constructor
     */
    private WifiClientSettingsHmiConstants() {}
}
