/**
 * @file RovFotaServiceConstants.java
 * @brief This class provides constants for ROVFotaService.
 * @copyright COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Ebin Joy
 */

package com.mitsubishielectric.ahu.appservice.rovfotaservice.constants;

import androidx.annotation.IntDef;
import androidx.annotation.StringDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * @breif This class contains constants requires for the ROVFotaService.
 */
public final class RovFotaServiceConstants {

    /**
     * String constants for log TAG_TBM_FOTA_SERVICE.
     */
    public static final String TAG_ROV_FOTA_HMI = "ROVFOTAHMI";

    /**
     * Constant defining TAG_TBM_FOTA_SERVICE used in Logger.
     */
    public static final String TAG_ROV_FOTA_SERVICE = "ROVFOTASERVICE";

    /**
     * Constant defining TAG_TBM_FOTA_SERVICE_EV used in Logger.
     */
    public static final String TAG_ROV_FOTA_SERVICE_EV = "ROVFOTASERVICE_EV";

    /**
     * Constant defining key name in shared preference file.
     */
    public static final String ROV_FOTA_SERVICE_UPDATE_STATUS = "rov_update_status";

    /**
     * Constant defining key name for message in shared preference file.
     */
    public static final String ROV_FOTA_SERVICE_WHATS_NEW_MESSAGE = "rov_whats_new_message";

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
    public static final String ROVFOTA_BINDER_TYPE = "binderType";

    /**
     * Constant for default int value.
     */
    public static final int DEFAULT_BUNDLE_INT_VALUE = 0;

    /**
     * Constant for default remaining time int value.
     */
    public static final int DEFAULT_REMAINING_TIME_VALUE = 0;

    /**
     * Constant for default estimated time int value.
     */
    public static final int DEFAULT_ESTIMATED_TIME_VALUE = 0;

    /**
     * Constant to indicate service class name
     */
    public static final String SERVICE_CLASS_NAME
            = "com.mitsubishielectric.ahu.appservice.rovfotaservice.ROVFotaService";

    /**
     * Constant used for Action for ROV update notification action from HMI
     */
    public static final String ACTION_ROV_UPDATE_RESPONSE =
            "com.mitsubishielectric.ahu.appservice.rovfotaservice.action.ROV_UPDATE_RESPONSE";

    /**
     * Constant used for Action for ROV update notification action from HMI
     */
    public static final String ACTION_ROV_COMPLETE_UPDATE_RESPONSE =
            "com.mitsubishielectric.ahu.appservice.rovfotaservice.action.ROV_UPDATE_COMPLETE_RESPONSE";

    /**
     * Constant used for Action for ROV update reboot action from HMI
     */
    public static final String ACTION_ROV_ROV_REBOOT_RESPONSE =
            "com.mitsubishielectric.ahu.appservice.rovfotaservice.action.ROV_REBOOT_RESPONSE";

    /**
     * Constant used for Action for ROV category to HMI
     */
    public static final String CATEGORY_ROV_UPDATE =
            "com.mitsubishielectric.ahu.appservice.rovfotaservice.category.ROV_UPDATE";

    /**
     * Constant used for Action for ROV action to HMI
     */
    public static final String ACTION_ROV_UPDATE =
            "com.mitsubishielectric.ahu.appservice.rovfotaservice.action.ROV_UPDATE";

    /**
     * Constant used for Action for ROV update notification action from HMI
     */
    public static final String ACTION_ACTION_ROV_UPDATE =
            "com.mitsubishielectric.ahu.appservice.rovfotaservice.constants.ACTION_ROV_UPDATE";

    /**
     * Constant used for Action for ROV update error message
     */
    public static final String ACTION_ROV_UPDATE_ERROR_MSG =
            "com.mitsubishielectric.ahu.appservice.rovfotaservice.action.OTA_ERROR_MSG";

    /**
     * Constant used for Action for ROV update vehicle model value
     */
    public static final String ACTION_ROV_UPDATE_VEHICLE_MODEL_MSG =
            "com.mitsubishielectric.ahu.appservice.rovfotaservice.action.VEHICLE_LINE_MSG";

    /**
     * Constant used for Action for ROV update close
     */
    public static final String ACTION_ROV_UPDATE_ACTION_CLOSE =
            "com.mitsubishielectric.ahu.appservice.rovfotaservice.action.ACTION_CLOSE";

    /**
     * Constant used connection status for Action for ROV update close
     */
    public static final String ACTION_ROV_UPDATE_ACTION_CONNECTION_STATUS =
            "com.mitsubishielectric.ahu.appservice.rovfotaservice.action.CONNECTION_STATUS";

    /**
     * Constant used for Action for ROV update progress request
     */
    public static final String ACTION_ROV_UPDATE_PROGRESS_REQUEST =
            "com.mitsubishielectric.ahu.appservice.rovfotaservice.action.OTA_PROGRESS_MSG";

    /**
     * Constant used for Action for ROV update completion reboot request
     */
    public static final String ACTION_ROV_UPDATE_COMPLETE_REBOOT_REQUEST =
            "com.mitsubishielectric.ahu.appservice.rovfotaservice.action.OTA_REBOOT_REQUEST";


    /**
     * Constant used for Action for ROV update complete request
     */
    public static final String ACTION_ROV_UPDATE_COMPLETE_REQUEST =
            "com.mitsubishielectric.ahu.appservice.rovfotaservice.action.ACTION_OTA_UPDATE_COMPLETE";

    /**
     * Constant used for Action for ROV update end or fail notification action from HMI
     */
    public static final String ACTION_TBM_UPDATE_NOT_AVAILABLE =
            "com.mitsubishielectric.ahu.appservice.rovfotaservice.constants.ACTION_TBM_UPDATE_NOT_AVAILABLE";

    /**
     * Constant used for saving data for ROV update notification action.
     */
    public static final String EXTRA_ROV_UPDATE_ACTION
            = "com.mitsubishielectric.ahu.appservice.rovfotaservice.extra.EXTRA_ROV_UPDATE_RESPONSE";

    /**
     * Constant used for saving data for ROV update scedule notification time.
     */
    public static final String EXTRA_ROV_UPDATE_SCHEDULE_ACTION_VALUE
            = "com.mitsubishielectric.ahu.appservice.rovfotaservice.extra.EXTRA_ROV_UPDATE_SCHEDULE_DATE";

    /**
     * Constant for ROV update status code
     */
    public static final String ROV_UPDATE_STATUS_CODE =
            "com.mitsubishielectric.ahu.appservice.rovfotaservice.extra.ROV_UPDATE_STATUS_CODE";

    /**
     * Constant for ROV update vehicle model configuration
     */
    public static final String ROV_UPDATE_VEHICLE_MODEL_CONFIGURATION_VALUE =
            "com.mitsubishielectric.ahu.appservice.rovfotaservice.extra.ROV_UPDATE_VEHICLE_LINE_CONFIGURATION_VALUE";

    /**
     * Constant for Rov update progress value
     */
    public static final String ROV_UPDATE_PROGRESS_VALUE =
            "com.mitsubishielectric.ahu.appservice.rovfotaservice.extra.EXTRA_OTA_PROGRESS_INT";

    /**
     * Constant for Rov update progress value
     */
    public static final String ROV_UPDATE_REMAINING_TIME_VALUE =
            "com.mitsubishielectric.ahu.appservice.rovfotaservice.extra.EXTRA_OTA_REMAINING_TIME_INT";

    /**
     * Constant for Rov update progress value
     */
    public static final String ROV_UPDATE_ESTIMATED_TIME_VALUE =
            "com.mitsubishielectric.ahu.appservice.rovfotaservice.extra.EXTRA_OTA_ESTIMATED_TIME_INT";

    /**
     * Constant for Rov update error code
     */
    public static final String ROV_UPDATE_ERROR_INT =
            "com.mitsubishielectric.ahu.appservice.rovfotaservice.extra.EXTRA_OTA_ERROR_INT";

    /**
     * Constant for Rov update vehicle model value
     */
    public static final String ROV_UPDATE_VEHICLE_MODEL_INT =
            "com.mitsubishielectric.ahu.appservice.rovfotaservice.extra.EXTRA_OTA_VEHICLE_LINE_INT";

    /**
     * Constant for Rov update connection status
     */
    public static final String ROV_UPDATE_CONNECTION_BOOL =
            "com.mitsubishielectric.ahu.appservice.rovfotaservice.extra.EXTRA_OTA_CONNECTION_BOOL";

    /**
     * Constant for Rov update progress value
     */
    public static final String ROV_UPDATE_DESCRIPTION =
            "com.mitsubishielectric.ahu.appservice.rovfotaservice.extra.EXTRA_OTA_UPDATE_DESCRIPTION";

    /**
     * Constant for broadcast category sending to FOTA HMI
     */
    public static final String CATEGORY_TBM_UPDATE_NOTIFICATION =
            "com.mitsubishielectric.ahu.appservice.rovfotaservice.category.TBM_UPDATE";

    /**
     * Constant for broadcast action sending to FOTA HMI
     */
    public static final String ACTION_TBM_UPDATE_NOTIFICATION =
            "com.mitsubishielectric.ahu.appservice.rovfotaservice.action.TBM_UPDATE";

    /**
     * Constant for broadcast action sending Estimated time to HMI
     */
    public static final String ACTION_ROV_UPDATE_ESTIMATED_TIME =
            "com.mitsubishielectric.ahu.appservice.rovfotaservice.action.ROV_UPDATE_ESTIMATED_TIME";

    /**
     * Constant for intent extra key for sending Estimated time to HMI
     */
    public static final String ROV_UPDATE_ESTIMATED_TIME_INT =
            "com.mitsubishielectric.ahu.appservice.rovfotaservice.extra.ROV_UPDATE_ESTIMATED_TIME_INT";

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
     * Constant for TbmFotaHmi service name
     */
    public static final String ROV_FOTA_HMI_SERVICE_NAME =
            "com.mitsubishielectric.ahu.app.rovfotahmi.RovSoftwareUpdateService";

    /**
     * Constant for RovFotaHmi available second popup name
     */
    public static final String ROV_FOTA_HMI_TIME_PICKER_ACT =
            "com.mitsubishielectric.ahu.app.rovfotahmi.presentation.view.TimePickerActivity";

    /**
     * Constant used for saving data for ROV update notification action value not accepted.
     */
    public static final int EXTRA_ROV_UPDATE_ACTION_VALUE_NOT_ACCEPTED = 2;

    /**
     * Constant used for saving data for ROV update notification action value accepted.
     */
    public static final int EXTRA_ROV_UPDATE_ACTION_VALUE_ACCEPTED = 1;

    /**
     * Constant for Rov Fota update schedule time zero
     */
    public static final int FOTA_UPDATE_SCHEDULE_TIME_ZERO = 0;

    /**
     * Constant for Rov Fota update schedule time max
     */
    public static final int FOTA_UPDATE_SCHEDULE_TIME_MAX = 2047;

    public static final boolean TRUE = true;

    public static final boolean FALSE = false;

    public static final int DELAY_PROHIBITED_TRUE = 1;

    public static final int DELAY_PROHIBITED_FALSE = 0;

    public static final String ROV_FOTA_SERVICE_EMPTY_STRING = "";

    /**
     * Constant defining shared preference key for saving error update status.
     */
    public static final String ROV_FOTA_SERVICE_UPDATE_STATUS_ERROR_POPUP
            = "rov_fota_service_update_status_error_popup";

    /**
     * Constant defining shared preference file name.
     */
    public static final String ROV_FOTA_SERVICE_PREF = "rov_fota_service_preference";

    /**
     * Constant for default time interval.
     */
    public static final int DEFAULT_TIME_INTERVAL = 1000;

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
     * Constant for default timeout time interval.
     */
    public static final int DEFAULT_TIMEOUT_INTERVAL = 1800000;

    /**
     * Constant value to denote Power button pressed
     */
    public static final int MSG_POWER_BUTTON_PRESSED = 2;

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
     * Constant to denote key for update status
     */
    public static final String KEY_INSTALLATION_STATUS = "installation_status";

    /**
     * Default constructor of TBMFotaServiceConstants.
     */
    private RovFotaServiceConstants() {

    }

    /**
     * Constants for ROVFOTA state status.
     */
    @StringDef({
            RovFotaState.STATE_IDLE,
            RovFotaState.STATE_PRE_INSTALLATION,
            RovFotaState.STATE_INSTALLATION_PROGRESS,
            RovFotaState.STATE_POST_INSTALLATION
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface RovFotaState {
        String STATE_IDLE = "IDLE";
        String STATE_PRE_INSTALLATION = "PRE_INSTALLATION";
        String STATE_INSTALLATION_PROGRESS = "INSTALLATION_PROGRESS";
        String STATE_POST_INSTALLATION = "POST_INSTALLATION";
    }

    /**
     * @brief Constant for VehicleConfigProxy
     */
    public @interface VehicleConfigProxy {
        String VEHICLE_BRAND_CONFIGURATION = "PROXI_BRAND_CONFIGURATION_2";
        String VEHICLE_LINE_CONFIGURATION = "PROXI_VEHICLE_LINE_CONFIGURATION";
        String VEHICLE_HYBRID_TYPE = "PROXI_HYBRID_TYPE";
        String PROXI_MODEL_YEAR = "PROXI_MODEL_YEAR";
        String PROXY_VEHICLE_MODEL = "VEHICLE_MODEL";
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
}
