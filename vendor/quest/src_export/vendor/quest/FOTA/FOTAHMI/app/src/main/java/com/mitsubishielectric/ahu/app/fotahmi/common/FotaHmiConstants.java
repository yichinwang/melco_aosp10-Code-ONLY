/**
 * @file      FotaHmiConstants.java
 * @brief     This file contains the constants used for FOTA hmi.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Nimitha
 */

package com.mitsubishielectric.ahu.app.fotahmi.common;

/**
 * @brief This class contains the constants used for FOTA hmi
 */
public final class FotaHmiConstants {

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
     * Constant used for Category type to showing Confirmation Pop-up
     */
    public static final String CATEGORY_CONFIRMATION_POPUP  = "category_confirmation_popup";

    /**
     * Constant used for Action type to showing Confirmation Pop-up
     */
    public static final String ACTION_TYPE_CONFIRMATION_POPUP  = "action_type_confirmation_popup";

    /**
     * Constant used for wificlientsettings enable status
     */
    public static final String WIFI_CLIENT_SETTINGS_WIFI_ENABLE  = "wificlientsettings_wifi_enable";

    /**
     * Constant used for wificlientsettings disable status
     */
    public static final String WIFI_CLIENT_SETTINGS_WIFI_DISABLE  = "wificlientsettings_wifi_disable";

    /**
     * Constant used for wificlientsettings cancel status
     */
    public static final String WIFI_CLIENT_SETTINGS_WIFI_CANCELED  = "wificlientsettings_wifi_canceled";

    /**
     * Constant used for wificlientsettings cancel status
     */
    public static final String WIFI_CLIENT_TIMER_INTENT  = "wificlientsettings_timer_intent";

    /**
     * Constant used for identifying the Pop-up who started Timer Picker activity.
     */
    public static final String POP_UP_SOURCE  = "pop_up_source";

    /**
     * Constant used for the time selected from picker.
     */
    public static final String SELECTED_TIME_SCHEDULE  = "time_selected";

    /**
     * Constant value to store the string to be replaced with time.
     */
    public static final String STRING_TO_BE_REPLACED_WITH_TIME = "%s";

    /**
     *  String constants for FOTA HMI Service package
     */
    public static final String SOFTWARE_UPDATE_SERVICE_PACKAGE = "com.mitsubishielectric.ahu.app.fotahmi";

    /**
     * Constant to indicate display x coordinate position
     */
    public static final int X_POSITION = 0;

    /**
     * Constant to indicate display y coordinate position
     */
    public static final int Y_POSITION = 0;

    /**
     *  String constants for log TAG.
     */
    public static final String TAG = "FOTAHMI";

    /**
     *Repeated message used in trace log.
     */
    public static final String NAME_NOT_FOUND_EXCEPTION = "name_not_found_exception";

    /**
     * Key used for BOOT_COMPLETED action
     */
    public static final String ACTION_BOOT_COMPLETED = "android.intent.action.BOOT_COMPLETED";

    /**
     * Key used for software update progress max value
     */
    public static final int UPDATEPROGRESS_MAXVALUE = 100;

    /**
     * Key used for software update progress max value
     */
    public static final int UPDATEPROGRESS_DEFVALUE_ROLLBACK_POPOUP = 75;

    /**
     * Service package name used for binding with Extended service
     */
    public static final String EXTENDED_SERVICE_PACKAGE
            = "com.mitsubishielectric.ahu.efw.lib.extendedservicemanager";

    /**
     * Service class name used for binding with EXTENDED service
     */
    public static final String EXTENDED_SERVICE_CLASS = "com.mitsubishielectric.ahu.fw."
            + "extendedservicemanager.ExtSrvMngService";

    /**
     * Service class name used for binding with VehicleConfig service
     */
    public static final String VEHICLE_CONFIG_READER_SERVICE
            = "com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigServiceReader";

    /**
     * FOTA Hmi lock status broadcast
     */
    public static final String HU_FOTA_ACTION
            = "com.mitsubishielectric.ahu.app.systemui.HU_FOTA_DISABLED_ITEM_CLICK";

    /**
     * Key used for fetching corresponding country code.
     */
    public static final String PROXI_COUNTRY_CODE = "PROXI_COUNTRY_CODE";

    /**
     * IDs used for HongKong Country code
     */
    public static final int HONG_KONG_COUNTRY_CODE = 91;

    /**
     * IDs used for default country code
     */
    public static final int DEFAULT_COUNTRY_CODE = 0;

    /**
     * IDs used for service side trigger identification
     */
    public static final int TYPE_DRIVER_DISTRACTION_STATUS = 1;

    /**
     * Constant to denote popup height
     */
    public static final int POPUP_HEIGHT = 500;

    /**
     * Constant to denote popup width
     */
    public static final int POPUP_WIDTH = 1500;

    /**
     * Key for storing driver distraction data.
     */
    public static final String KEY_DDSERVICE_DATA = "KEY_DDSERVICE_DATA";

    /**
     * Constant used for broadcast permission.
     */
    public static final String FOTA_BROADCAST_PERMISSION
            = "com.mitsubishielectric.ahu.app.fotahmi.ACCESS_FOTA_BROADCAST";

    /**
     * Constant to indicate service class name
     */
    public static final String SERVICE_CLASS_NAME = "com.mitsubishielectric.ahu.app.fotahmi.SoftwareUpdateService";

    /**
     * Constant string to no such filed found exception.
     */
    public static final String NO_SUCH_FIELD_ERROR = "No such field exception";

    /**
     * Constant string to indicate remote view method.
     */
    public static final String PROGRESS_INDETERMINATE_TINT_LIST = "setProgressIndeterminateTintList";

    /**
     * Constant string to indicate wificlientsettings package name
     */
    public static final String PACKAGE_WIFICLIENTSETTINGS = "com.mitsubishielectric.ahu.app.wificlientsettings";

    /**
     * Constant value for ECallButtonVariant
     */
    public static final String ECALL_BUTTON_VARIANT = "PROXI_ECALL_BUTTON_VARIANT";

    /**
     * Constant for ECallButtonValue zero
     */
    public static final int ECALL_BUTTON_VALUE_ZERO = 0;

    /**
     * Constant for ECallButtonValue one
     */
    public static final int ECALL_BUTTON_VALUE_ONE = 1;

    /**
     * Constant used for time selector separator.
     */
    public static final String TIME_SELECTOR_SEPARATOR = ":";

    /**
     * Key used for fetching corresponding country code in PNet architecture.
     */
    public static final String PNET_PROXI_COUNTRY_CODE = "PNET_PROXI_DESTINATION";

    /**
     * Key used for fetching architecture value.
     */
    public static final String PROXI_CAN_ARCHI_CODE = "CAN_ARCHI";
    /**
     *  Constant to indicate the default CAN architecture value
     */
    public static final int DEFAULT_ARCHITECTURE_VALUE = -1;

    /**
     * Constants used for software update popup types
     */
    public static final int POPUP_WIFI_SOFTWARE_UPDATE_AVAILABLE = 1;
    public static final int POPUP_WIFI_SOFTWARE_UPDATE_PROGRESS = 2;
    public static final int POPUP_WIFI_SOFTWARE_UPDATE_COMPLETED = 3;
    public static final int POPUP_WIFI_SOFTWARE_UPDATE_DONE = 4;
    public static final int POPUP_SOFTWARE_UPDATE_WHATS_NEW = 5;
    public static final int POPUP_SOFTWARE_UPDATE_DRIVER_DISTRACTION = 6;
    public static final int POPUP_WIFI_SOFTWARE_UPDATE_WIFI_CONFIGURATION = 7;
    public static final int POPUP_WIFI_SOFTWARE_UPDATE_ERROR = 8;
    public static final int POPUP_SOFTWARE_UPDATE_IGNITION_POPUP = 9;
    public static final int POPUP_WIFI_SOFTWARE_UPDATE_SCHEDULE = 10;
    public static final int POPUP_WIFI_SOFTWARE_UPDATE_SCHEDULE_CONFIRMATION = 11;
    public static final int POPUP_WIFI_SOFTWARE_UPDATE_SETTINGS = 12;
    public static final int POPUP_WIFI_SOFTWARE_UPDATE_WAITING_PROGRESS = 13;
    public static final int POPUP_SOFTWARE_UPDATE_WIFI_NO_TBM_REMINDER_POPUP = 14;
    public static final int POPUP_SOFTWARE_UPDATE_WIFI_NO_TBM_DOWNLOAD_REJECTION_POPUP = 15;
    public static final int POPUP_SOFTWARE_UPDATE_WIFI_FOUND_NO_TBM_POPUP = 16;
    public static final int POPUP_SOFTWARE_UPDATE_WIFI_NOT_FOUND_NO_TBM_POPUP = 17;
    public static final int POPUP_WIFI_SOFTWARE_UPDATE_ERROR_PU03010 = 18;
    public static final int POPUP_WIFI_SOFTWARE_UPDATE_ERROR_PU0417 = 19;

    /**
     * Constants used for software update USB popup types
     */
    public static final int POPUP_USB_SOFTWARE_UPDATE_AVAILABLE = 1;
    public static final int POPUP_USB_SOFTWARE_UPDATE_ERROR = 2;
    public static final int POPUP_USB_SOFTWARE_UPDATE_INSTALL_COMPLETED = 3;
    public static final int POPUP_USB_SOFTWARE_UPDATE_INSTALL_DONE = 4;
    public static final int POPUP_USB_SOFTWARE_UPDATE_PROGRESS = 5;
    public static final int POPUP_USB_SOFTWARE_UPDATE_DISCLAIMER = 6;
    public static final int POPUP_USB_SOFTWARE_UPDATE_ERROR_PU0152 = 7;
    public static final int POPUP_USB_SOFTWARE_UPDATE_ERROR_PU0153 = 8;
    public static final int POPUP_USB_SOFTWARE_UPDATE_ERROR_PU0157 = 9;
    public static final int POPUP_USB_SOFTWARE_UPDATE_ERROR_PU0196 = 10;
    public static final int POPUP_USB_SOFTWARE_UPDATE_ERROR_PU0276 = 11;
    public static final int POPUP_USB_SOFTWARE_UPDATE_WAITING_PROGRESS = 12;
    public static final int POPUP_USB_SOFTWARE_UPDATE_ERROR_PU0301 = 13;
    public static final int POPUP_USB_SOFTWARE_UPDATE_ERROR_PU03010 = 14;

    /**
     * Popup constants.
     */
    public static final int DEFAULT_SHOWING_STATUS = 0;
    public static final int INVALID_RECEIPT_NUMBER = -1;
    public static final int POPUP_REQUEST_CODE = 1;
    public static final int SOFTWARE_UPDATE_WAITING_PROGRESS_NUMBER = 0;

    /**
     * Constant for default time interval.
     */
    public static final int USER_INTERACTION_TIME_INTERVAL = 60000;

    /**
     * Constant for default time interval.
     */
    public static final int DEFAULT_RETRY_TIME_INTERVAL = 1000;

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
     * Constant used for Action for TBM update start
     */
    public static final String ACTION_USER_INTERACTION_FROM_POPUP =
            "com.mitsubishielectric.ahu.lib.commoncomponents.view.ACTION_USER_INTERACTION";

    /**
     * Constant used for Action to finish SchedulerActivity
     */
    public static final String ACTION_CLOSE_SCHEDULER_ACTIVITY =
            "com.mitsubishielectric.ahu.appservice.ACTION_CLOSE_SCHEDULER_ACTIVITY";

    /**
     * @brief Default private constructor
     */
    private FotaHmiConstants() {

    }


}
