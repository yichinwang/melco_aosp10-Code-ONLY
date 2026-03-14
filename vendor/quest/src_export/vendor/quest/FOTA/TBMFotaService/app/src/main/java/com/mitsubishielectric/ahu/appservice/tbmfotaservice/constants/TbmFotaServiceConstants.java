/**
 * @file      TbmFotaServiceConstants.java
 * @brief     This class provides constants for TBMFotaService  .
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Sreejith S
 */

package com.mitsubishielectric.ahu.appservice.tbmfotaservice.constants;

public final class TbmFotaServiceConstants {

    /**
     * Constant defining TAG_TBM_FOTA_SERVICE used in Logger.
     */
    public static final String TAG_TBM_FOTA_SERVICE = "TBMFOTASERVICE";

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
    public static final String TBMFOTA_BINDER_TYPE = "binderType";

    /**
     * Constant for default int value.
     */
    public static final int DEFAULT_BUNDLE_INT_VALUE = 0;

    /**
     * Constant to indicate service class name
     */
    public static final String SERVICE_CLASS_NAME
            = "com.mitsubishielectric.ahu.appservice.tbmfotaservice.TBMFotaService";

    /**
     * Constant used for Category type to receiving update actions from HMI
     */
    public static final String CATEGORY_TBM_UPDATE_ACTION_NOTIFICATION
            = "category_tbm_update_action_notification";

    /**
     * Constant used for Action for TBM update notification action from TbmFotaHmi
     */
    public static final String ACTION_TBM_UPDATE =
            "com.mitsubishielectric.ahu.appservice.tbmfotaservice.constants.ACTION_TBM_UPDATE";


    /**
     * Constant used for Action for TBM update end or fail notification action from TbmFotaHmi
     */
    public static final String ACTION_TBM_UPDATE_NOT_AVAILABLE =
            "com.mitsubishielectric.ahu.appservice.tbmfotaservice.constants.ACTION_TBM_UPDATE_NOT_AVAILABLE";

    /**
     * Constant used for Action for TBM update start from TbmFotaHmi
     */
    public static final String ACTION_TBM_UPDATE_ONGOING =
            "com.mitsubishielectric.ahu.appservice.tbmfotaservice.constants.ACTION_TBM_UPDATE_ONGOING";

    /**
     * Constant used for Action for TBM update silent from TbmFotaHmi
     */
    public static final String ACTION_TBM_UPDATE_SILENT =
            "com.mitsubishielectric.ahu.appservice.tbmfotaservice.constants.ACTION_TBM_UPDATE_SILENT";

    /**
     * Constant used for Action TimeOut expired
     */
    public static final String ACTION_TBM_UPDATE_TIMEOUT =
            "com.mitsubishielectric.ahu.appservice.tbmfotaservice.constants.ACTION_TBM_UPDATE_TIMEOUT";

    /**
     * Constant used for saving data for TBM update notification action.
     */
    public static final String EXTRA_TBM_UPDATE_ACTION
            = "com.mitsubishielectric.ahu.appservice.tbmfotaservice.constants.TBM_UPDATE_ACTION";

    /**
     * Constant for package name of FOTA HMI
     */
    public static final String FOTA_HMI_PACKAGE_NAME = "com.mitsubishielectric.ahu.app.fotahmi";

    /**
     * Constant for TBM update status code
     */
    public static final String TBM_UPDATE_STATUS_CODE = "TBM_UPDATE_STATUS_CODE";

    /**
     * Constant for TBM ECall button value
     */
    public static final String TBM_ECALL_BUTTON_VALUE = "TBM_ECALL_BUTTON_VALUE";

    /**
     * Constant for TBM update screen on/off state
     */
    public static final String TBM_UPDATE_USER_ON_OFF_STATE = "TBM_UPDATE_USER_ON_OFF_STATE";

    /**
     * Constant for dismissing Tbm popup when user on/off true is trigerred
     */
    public static final String TBM_UPDATE_DISMISS_POPUP_STATE = "TBM_UPDATE_DISMISS_POPUP_STATE";

    /**
     * Constant for broadcast category sending to TBMFOTAHMI
     */
    public static final String CATEGORY_TBM_UPDATE_NOTIFICATION =
            "com.mitsubishielectric.ahu.appservice.tbmfotaservice.category.TBM_UPDATE";
    /**
     * Constant for broadcast action sending to TBMFOTAHMI
     */
    public static final String ACTION_TBM_UPDATE_NOTIFICATION =
            "com.mitsubishielectric.ahu.appservice.tbmfotaservice.action.TBM_UPDATE";

    /**
     * Constant for TbmFotaHmi package name
     */
    public static final String TBM_FOTA_HMI_PACKAGE_NAME =
            "com.mitsubishielectric.ahu.app.tbmfotahmi";

    /**
     * Constant for TbmFotaHmi service name
     */
    public static final String TBM_FOTA_HMI_SERVICE_NAME =
            "com.mitsubishielectric.ahu.app.tbmfotahmi.TbmFotaHmiUpdateService";

    /**
     * Constant value for ECallButtonVariant
     */
    public static final String ECALL_BUTTON_VARIANT = "PROXI_ECALL_BUTTON_VARIANT";

    /**
     * Constant value for VehicleLineConfig
     */
    public static final String PROXI_VEHICLE_LINE_CONFIG = "PROXI_VEHICLE_LINE_CONFIGURATION";

    /**
     * Constant value for VehicleModelYear
     */
    public static final String PROXY_MODEL_YEAR = "PROXI_MODEL_YEAR";

    /**
     * Constant value for VehicleModel
     */
    public static final String PROXY_VEHICLE_MODEL = "VEHICLE_MODEL";

    /**
     * Constant used for saving data for TBM update notification action value.
     */
    public static final int EXTRA_TBM_UPDATE_ACTION_VALUE = 1;

    /**
     * Constant for Tbm update not available status code
     */
    public static final int TBM_UPDATE_NOT_AVAIL = 0;

    /**
     * Constant for Tbm update available status code
     */
    public static final int TBM_UPDATE_AVAIL = 1;

    /**
     * Constant for Tbm update start status code
     */
    public static final int TBM_UPDATE_START = 2;

    /**
     * Constant for Tbm update end status code
     */
    public static final int TBM_UPDATE_END = 3;

    /**
     * Constant for Tbm update forced status code
     */
    public static final int TBM_UPDATE_FORCED = 4;

    /**
     * Constant for Tbm update failed status code
     */
    public static final int TBM_UPDATE_FAIL = 5;

    /**
     * Constant for Tbm update silent status code
     */
    public static final int TBM_UPDATE_SILENT = 6;

    /**
     * Constant for Tbm update silent status code
     */
    public static final int PREV_TBM_STATUS = -1;

    /**
     * Constant for ECallButtonValue zero
     */
    public static final int ECALL_BUTTON_VALUE_ZERO = 0;

    /**
     * Constant for ECallButtonValue one
     */
    public static final int ECALL_BUTTON_VALUE_ONE = 1;

    /**
     * Constant for default time interval.
     */
    public static final int DEFAULT_TIME_INTERVAL = 1000;

    /**
     * Constant for default timeout time interval.
     */
    public static final int DEFAULT_TIMEOUT_INTERVAL = 1800000;

    /**
     * Constant uses for System State
     */
    public static final int SYSTEM_STATE = 1;

    /**
     * Constant uses for ESystemState TIMED
     */
    public static final int SYSTEM_STATE_TIMED = 1;

    /**
     * Constant uses for ESystemState NOT TIMED
     */
    public static final int SYSTEM_STATE_NOT_TIMED = 0;

    /**
     * Constant uses for Power Button Pressed
     */
    public static final int POWER_BUTTON_PRESSED = 2;

    /**
     * Constant uses for ESystemState FULL
     */
    public static final int SYSTEM_STATE_FULL = 3;

    /**
     * Constant used for USerOnOff status
     */
    public static final int USER_ON_OFF_CHANGED = 4;

    /**
     * Constant used for UserOn
     */
    public static final int USER_ON = 1;

    /**
     * Constant used for UserOff
     */
    public static final int USER_OFF = 0;

    /**
     * Constant uses to get current TbmStatus
     */
    public static final String TBM_STATUS = "TBM_STATUS";

    /**
     * Constant uses to get ECallValue
     */
    public static final String ECALL_VALUE = "ECALL_VALUE";

    /**
     * Constant uses to get User OnOff
     */
    public static final String USER_ONOFF = "USER_ONOFF";

    /**
     * Default constructor of TBMFotaServiceConstants.
     */
    private TbmFotaServiceConstants() {

    }



}
