/**
 * @file RovFotaHmiConstants.java
 * @brief This file contains the constants used for FOTA hmi.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Krishnendhu
 */

package com.mitsubishielectric.ahu.app.rovfotahmi.common;

/**
 * @brief This class contains the constants used for FOTA hmi
 */
public final class RovFotaHmiConstants {

    /**
     * Constant used for Category type to showing Confirmation Pop-up
     */
    public static final String CATEGORY_CONFIRMATION_POPUP = "rov_category_confirmation_popup";

    /**
     * Constant string to indicate remote view method.
     */
    public static final String PROGRESS_INDETERMINATE_TINT_LIST = "setProgressIndeterminateTintList";


    /**
     * Constant for package name of ROVFotaService
     */
    public static final String ROV_FOTA_SERVICE_PACKAGE_NAME =
            "com.mitsubishielectric.ahu.appservice.rovfotaservice";

    /**
     * Constant used for Category type to receiving update actions from HMI
     */
    public static final String CATEGORY_ROV_UPDATE_RESULT = "category_rov_update_action_notification";

    /**
     * Constant used for Action for TBM update notification action from HMI
     */
    public static final String ACTION_ROV_UPDATE_RESULT =
            "com.mitsubishielectric.ahu.appservice.rovfotaservice.constants.ACTION_ROV_UPDATE";

    /**
     * Constant used for Action type to showing Confirmation Pop-up
     */
    public static final String ACTION_TYPE_CONFIRMATION_POPUP = "rov_action_type_confirmation_popup";

    /**
     * Constant used for identifying the Pop-up who started Timer Picker activity.
     */
    public static final String POP_UP_SOURCE = "pop_up_source";

    /**
     * Constant used for the time selected from picker.
     */
    public static final String SELECTED_TIME_SCHEDULE = "time_selected";

    /**
     * Constant to indicate display x coordinate position
     */
    public static final int X_POSITION = 0;

    /**
     * Constant to indicate display y coordinate position
     */
    public static final int Y_POSITION = 0;

    /**
     * String constants for log TAG.
     */
    public static final String TAG = "ROVFOTAHMI";

    /**
     * Repeated message used in trace log.
     */
    public static final String NAME_NOT_FOUND_EXCEPTION = "name_not_found_exception";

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
     * Key used for software update progress max value
     */
    public static final int UPDATEPROGRESS_MAXVALUE = 100;

    /**
     * Key for storing driver distraction data.
     */
    public static final String KEY_DDSERVICE_DATA = "KEY_DDSERVICE_DATA";

    /**
     * Constant for broadcast category sending to ROVFOTA HMI
     */
    public static final String CATEGORY_ROV_UPDATE_NOTIFICATION =
            "com.mitsubishielectric.ahu.appservice.rovfotaservice.category.ROV_UPDATE";

    /**
     * Constant for broadcast action sending to ROVFOTA HMI
     */
    public static final String ACTION_ROV_UPDATE_NOTIFICATION =
            "com.mitsubishielectric.ahu.appservice.rovfotaservice.action.ROV_UPDATE";
    public static final String ACTION_ROV_UPDATE_CLOSE =
            "com.mitsubishielectric.ahu.appservice.rovfotaservice.action.ACTION_CLOSE";
    public static final String ACTION_ROV_UPDATE_REBOOT_REQUEST =
            "com.mitsubishielectric.ahu.appservice.rovfotaservice.action.OTA_REBOOT_REQUEST";
    public static final String ACTION_ROV_UPDATE_COMPLETE =
            "com.mitsubishielectric.ahu.appservice.rovfotaservice.action.ACTION_OTA_UPDATE_COMPLETE";
    public static final String ACTION_ROV_UPDATE_CONNECTIVITY =
            "com.mitsubishielectric.ahu.appservice.rovfotaservice.action.CONNECTION_STATUS";
    public static final String EXTRA_CONNECTIVITY_STATUS =
            "com.mitsubishielectric.ahu.appservice.rovfotaservice.extra.EXTRA_OTA_CONNECTION_BOOL";
    public static final String ACTION_ROV_ESTIMATED_TIME =
            "com.mitsubishielectric.ahu.appservice.rovfotaservice.action.ROV_UPDATE_ESTIMATED_TIME";
    public static final String ACTION_ROV_UPDATE_VEHICLE_LINE_MSG =
            "com.mitsubishielectric.ahu.appservice.rovfotaservice.action.VEHICLE_LINE_MSG";
    public static final String EXTRA_ESTIMATED_TIME =
            "com.mitsubishielectric.ahu.appservice.rovfotaservice.extra.ROV_UPDATE_ESTIMATED_TIME_INT";
    public static final String ROV_UPDATE_VEHICLE_LINE_INT =
            "com.mitsubishielectric.ahu.appservice.rovfotaservice.extra.EXTRA_OTA_VEHICLE_LINE_INT";

    /**
     * Constant for broadcast action sending to ROVFOTA service
     */
    public static final String ACTION_OTA_UPDATE_RESPONSE =
            "com.mitsubishielectric.ahu.appservice.rovfotaservice.action.ROV_UPDATE_RESPONSE";
    public static final String ACTION_FOTA_NOT_AVAILABLE =
            "com.mitsubishielectric.ahu.appservice.rovfotaservice.action.ROV_FOTA_NOT_AVAILABLE";
    public static final String ACTION_UPDATE_LOCK =
            "com.mitsubishielectric.ahu.appservice.rovfotaservice.action.ROV_UPDATE_LOCK";
    public static final String ACTION_OTA_REBOOT_RESPONSE =
            "com.mitsubishielectric.ahu.appservice.rovfotaservice.action.ROV_REBOOT_RESPONSE";
    public static final String ACTION_UPDATE_COMPLETE_RESPONSE =
            "com.mitsubishielectric.ahu.appservice.rovfotaservice.action.ROV_UPDATE_COMPLETE_RESPONSE";
    public static final String EXTRA_ROV_UPDATE_RESPONSE =
            "com.mitsubishielectric.ahu.appservice.rovfotaservice.extra.EXTRA_ROV_UPDATE_RESPONSE";
    public static final String EXTRA_ROV_UPDATE_SCHEDULE_DATE =
            "com.mitsubishielectric.ahu.appservice.rovfotaservice.extra.EXTRA_ROV_UPDATE_SCHEDULE_DATE";

    /**
     * Constant for the package name for launch assist call
     */
    public static final String PACKAGE_ROV_ASSIST_CALL =
            "com.fca.uconnect.assist";
    /**
     * Constant for intent calltype extra sending to assist call
     */
    public static final String EXTRA_ROV_UPDATE_CALL_TYPE_ASSIST_CALL =
            "callType";

    /**
     * Constant for broadcast action sending to ROVFOTA HMI
     */
    public static final String ACTION_ROV_UPDATE_ERROR_MSG =
            "com.mitsubishielectric.ahu.appservice.rovfotaservice.action.OTA_ERROR_MSG";
    public static final String ACTION_ROV_UPDATE_PROGRESS_MSG =
            "com.mitsubishielectric.ahu.appservice.rovfotaservice.action.OTA_PROGRESS_MSG";
    public static final String ROV_UPDATE_STATUS_CODE =
            "com.mitsubishielectric.ahu.appservice.rovfotaservice.extra.ROV_UPDATE_STATUS_CODE";
    public static final String ROV_UPDATE_DESCRIPTION =
            "com.mitsubishielectric.ahu.appservice.rovfotaservice.extra.EXTRA_OTA_UPDATE_DESCRIPTION";
    public static final String EXTRA_OTA_PROGRESS_INT =
            "com.mitsubishielectric.ahu.appservice.rovfotaservice.extra.EXTRA_OTA_PROGRESS_INT";
    public static final String EXTRA_OTA_ERROR_INT =
            "com.mitsubishielectric.ahu.appservice.rovfotaservice.extra.EXTRA_OTA_ERROR_INT";
    public static final String EXTRA_OTA_ERROR_STRING =
            "com.mitsubishielectric.ahu.appservice.rovfotaservice.extra.EXTRA_OTA_ERROR_STRING";
    public static final String EXTRA_ROV_UPDATE_VEHICLE_LINE =
            "com.mitsubishielectric.ahu.appservice.rovfotaservice.extra.ROV_UPDATE_VEHICLE_LINE_CONFIGURATION_VALUE";
    /**
     * RovFOTA Hmi lock status broadcast
     */
    public static final String HU_ROV_DISABLED_ITEM_FOTA_ACTION
            = "com.mitsubishielectric.ahu.app.systemui.ROV_FOTA_DISABLED_ITEM_CLICK";

    /**
     * Constant used for Action for TBM update start
     */
    public static final String ACTION_USER_INTERACTION_FROM_POPUP =
            "com.mitsubishielectric.ahu.lib.commoncomponents.view.ACTION_USER_INTERACTION";

    /**
     * Constant for ROV update extras value sending to ROVFOTAHMI
     */
    public static final int UPDATE_ACCEPTED_BY_USER = 1;
    public static final int UPDATE_CANCELED_BY_USER = 2;


    /**
     * Constant for ROV update errorcode
     */
    public static final int ERROR_UPDATE_FAILED = 7;
    public static final int ERROR_UPDATE_FAILED_REVERTED = 6;

    /**
     * Constant used for time selector separator.
     */
    public static final String TIME_SELECTOR_SEPARATOR = ":";

    /**
     * Constants used for software update popup types
     */
    public static final int POPUP_ROV_SOFTWARE_UPDATE_AVAILABLE = 1;
    public static final int POPUP_ROV_SOFTWARE_UPDATE_AVAILABLE_SECOND = 2;
    public static final int POPUP_ROV_SOFTWARE_UPDATE_FORCED = 3;
    public static final int POPUP_ROV_SOFTWARE_UPDATE_WAITING_PROGRESS = 4;
    public static final int POPUP_ROV_SOFTWARE_UPDATE_PROGRESS = 5;
    public static final int POPUP_ROV_SOFTWARE_UPDATE_COMPLETED = 6;
    public static final int POPUP_ROV_SOFTWARE_UPDATE_INSTALL_DONE = 7;
    public static final int POPUP_SOFTWARE_UPDATE_WHATS_NEW = 8;
    public static final int POPUP_SOFTWARE_UPDATE_DRIVER_DISTRACTION = 9;
    public static final int POPUP_ROV_SOFTWARE_UPDATE_SCHEDULE_CONFIRMATION = 10;
    public static final int POPUP_SOFTWARE_UPDATE_ERROR_POPUP_PU0968 = 11;
    public static final int POPUP_SOFTWARE_UPDATE_ERROR_POPUP_PU0969 = 12;
    public static final int POPUP_SOFTWARE_UPDATE_ERROR_POPUP_PU0970 = 13;

    /**
     * Constants used for software update popup EV types
     */
    public static final Boolean POPUP_ROV_SOFTWARE_UPDATE_AVAILABLE_FOR_EV = true;

    /**
     * Constant for RovFotaHmi package name
     */
    public static final String ROV_FOTA_HMI_PACKAGE_NAME =
            "com.mitsubishielectric.ahu.app.rovfotahmi";

    /**
     * Constant for RovFota vehicle line
     */
    public static final String ROV_FOTA_VEHICLE_LINE =
            "rov_fota_vehicle_line";

    /**
     * Popup constants.
     */
    public static final int DEFAULT_SHOWING_STATUS = 0;
    public static final int INVALID_RECEIPT_NUMBER = -1;
    public static final int POPUP_REQUEST_CODE = 1;
    public static final int SOFTWARE_UPDATE_WAITING_PROGRESS_NUMBER = 0;

    /**
     * Constants used for ROVFOTA update popup types
     */
    public static final int POPUP_ROV_UPDATE_AVAILABLE = 0;
    public static final int POPUP_ROV_FORCED_UPDATE = 1;

    /**
     * Constants used for ROVFOTA vehicle line default unbranded.
     */
    public static final int VEHICLE_LINE_BRAND_UNBRANDED = 0;

    /**
     * Command to the service to register a client, receiving callbacks
     * from the service.  The Message's replyTo field must be a Messenger of
     * the client where callbacks should be sent.
     */
    public static final int MSG_REGISTER_CLIENT = 1;

    /**
     * Constant value to denote EV variant
     */
    public static final int MSG_REGISTER_CLIENT_EV = 6;

    /**
     * Constant value to denote Power button pressed
     */
    public static final int MSG_POWER_BUTTON_PRESSED = 2;

    /**
     * Constant value to denote request installation finish
     */
    public static final int MSG_REQUEST_INSTALLATION_FINISH = 3;

    /**
     * Command to send use interaction timer expired
     */
    public static final int MSG_USER_INTERACTION_TIMER_EXPIRED = 4;

    /**
     * Command to receive system state
     */
    public static final int MSG_SYSTEM_STATE_CHANGE = 5;

    /**
     * Constant to denote key for system state
     */
    public static final String KEY_SYSTEM_STATE = "system_state";

    /**
     * Constant for default time interval.
     */
    public static final int USER_INTERACTION_TIME_INTERVAL = 60000;

    /**
     * Constant to denote key for activity finish
     */
    public static final String ACTION_FINISH = "finish_activity";

    /**
     * Constant to denote key for update status
     */
    public static final String KEY_INSTALLATION_STATUS = "installation_status";

    /**
     * @brief Default private constructor
     */
    private RovFotaHmiConstants() {

    }


}
