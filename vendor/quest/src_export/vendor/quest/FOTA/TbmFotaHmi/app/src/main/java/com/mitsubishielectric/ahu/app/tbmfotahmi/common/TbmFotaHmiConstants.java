/**
 * @file      TbmFotaHmiConstants.java
 * @brief     This file contains the constants used for TbmFotaHmi.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Sreejith S
 */

package com.mitsubishielectric.ahu.app.tbmfotahmi.common;

/**
 * @brief This class contains the constants used for FOTA hmi
 */
public final class TbmFotaHmiConstants {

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
    public static final String TAG = "TBMFOTAHMI";

    /**
     *Repeated message used in trace log.
     */
    public static final String NAME_NOT_FOUND_EXCEPTION = "name_not_found_exception";


    /**
     * Constant to denote popup height
     */
    public static final int POPUP_HEIGHT = 500;

    /**
     * Constant to denote popup width
     */
    public static final int POPUP_WIDTH = 1500;

    /**
     * Constant for broadcast category sending to FOTA HMI
     */
    public static final String CATEGORY_TBM_UPDATE_NOTIFICATION =
            "com.mitsubishielectric.ahu.appservice.tbmfotaservice.category.TBM_UPDATE";

    /**
     * Constant for broadcast action sending to FOTA HMI
     */
    public static final String ACTION_TBM_UPDATE_NOTIFICATION =
            "com.mitsubishielectric.ahu.appservice.tbmfotaservice.action.TBM_UPDATE";

    /**
     * Constant for broadcast grey out button action click
     */
    public static final String ACTION_TBM_UPDATE_GREY_OUT_ICON_CLICK =
            "com.mitsubishielectric.ahu.app.appdrawer.TBM_FOTA_DISABLED_ITEM_CLICK";


    /**
     * Constant for package name of TBMFotaService
     */
    public static final String TBM_FOTA_SERVICE_PACKAGE_NAME =
            "com.mitsubishielectric.ahu.appservice.tbmfotaservice";

    /**
     * Constant for TBM update status code
     */
    public static final String TBM_UPDATE_STATUS_CODE = "TBM_UPDATE_STATUS_CODE";

    /**
     * Constant used for denoting TBM update action LATER.
     */
    public static final int TBM_UPDATE_ACTION_LATER = 0x01;


    /**
     * Constant used for denoting TBM update action NOW.
     */
    public static final int TBM_UPDATE_ACTION_NOW = 0x02;

    /**
     * Constant used for user interaction timeout.
     */
    public static final long TBM_USERINTERACTION_TIMEOUT = 60000;

    /**
     * Constant used for Action for TBM update notification action from HMI
     */
    public static final String ACTION_TBM_UPDATE_RESULT =
            "com.mitsubishielectric.ahu.appservice.tbmfotaservice.constants.ACTION_TBM_UPDATE";

    /**
     * Constant used for Action for TBM update end or fail notification action
     */
    public static final String ACTION_TBM_UPDATE_NOT_AVAILABLE =
            "com.mitsubishielectric.ahu.appservice.tbmfotaservice.constants.ACTION_TBM_UPDATE_NOT_AVAILABLE";

    /**
     * Constant used for Action for TBM update start
     */
    public static final String ACTION_TBM_UPDATE_ONGOING =
            "com.mitsubishielectric.ahu.appservice.tbmfotaservice.constants.ACTION_TBM_UPDATE_ONGOING";

    /**
     * Constant used for Action for TBM update silent
     */
    public static final String ACTION_TBM_UPDATE_SILENT =
            "com.mitsubishielectric.ahu.appservice.tbmfotaservice.constants.ACTION_TBM_UPDATE_SILENT";

    /**
     * Constant used for Action for TBM update silent
     */
    public static final String ACTION_TBM_UPDATE_TIMEOUT =
            "com.mitsubishielectric.ahu.appservice.tbmfotaservice.constants.ACTION_TBM_UPDATE_TIMEOUT";

    /**
     * Constant used for Category type to receiving update actions from HMI
     */
    public static final String CATEGORY_TBM_UPDATE_RESULT
            = "category_tbm_update_action_notification";

    /**
     * Constant used for saving data for TBM update notification action.
     */
    public static final String EXTRA_TBM_UPDATE_ACTION
            = "com.mitsubishielectric.ahu.appservice.tbmfotaservice.constants.TBM_UPDATE_ACTION";

    /**
     * Constant used to get the status of user on/off state
     */
    public static final String TBM_UPDATE_USER_ON_OFF_STATE = "TBM_UPDATE_USER_ON_OFF_STATE";

    /**
     * Constant for dismissing Tbm popup when user on/off true is trigerred from tbmfotaservice
     */
    public static final String TBM_UPDATE_DISMISS_POPUP_STATE = "TBM_UPDATE_DISMISS_POPUP_STATE";

    /**
     * Constant for getting ECallButton value
     */
    public static final String TBM_UPDATE_ECALL_BUTTON_VALUE = "TBM_ECALL_BUTTON_VALUE";

    /**
     * Constant used for User Interaction in popups
     */
    public static final String ACTION_TBM_USER_INTERACTION =
            "com.mitsubishielectric.ahu.lib.commoncomponents.view.ACTION_USER_INTERACTION";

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
     * Constant uses for ESystemState TIMED
     */
    public static final int SYSTEM_STATE_FULL = 3;

    /**
     * Constant used for USerOnOff status
     */
    public static final int USER_ON_OFF_CHANGED = 4;

    /**
     * Constant used for USerOn
     */
    public static final int USER_ON = 1;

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
     * Popup constants.
     */
    public static final int DEFAULT_SHOWING_STATUS = 0;
    public static final int INVALID_RECEIPT_NUMBER = -1;
    public static final int POPUP_REQUEST_CODE = 1;
    public static final int SOFTWARE_UPDATE_WAITING_PROGRESS_NUMBER = 0;

    /**
     * Constants used for TBM update popup types
     */
    public static final int POPUP_TBM_NO_UPDATE = 0;
    public static final int POPUP_TBM_UPDATE_AVAILABLE = 1;
    public static final int POPUP_TBM_UPDATE_START = 2;
    public static final int POPUP_TBM_UPDATE_END = 3;
    public static final int POPUP_TBM_UPDATE_FORCED_UPDATE = 4;
    public static final int POPUP_TBM_UPDATE_FAIL = 5;
    public static final int POPUP_TBM_UPDATE_SILENT_UPDATE = 6;

    public static final int SW_STATUS_BAR_CLICK_REQUEST_CODE = 10;

    /**
     * Constants used for current TBM update status when it is in complete/fail
     */
    public static final int CURRENT_TBM_STATUS_IN_ONGOING_DISMISSAL = -1;

    /**
     * Constants used for default receipt number
     */
    public static final int DEFAULT_RECEIPT_NUMBER = 0;

    /**
     * Constants used for default Tbm Status
     */
    public static final int DEFAULT_TBM_STATUS = 0;

    /**
     * Constants used for default Ecall Value
     */
    public static final int DEFAULT_ECALL_VALUE = 0;

    /**
     * @brief Default private constructor
     */
    private TbmFotaHmiConstants() {

    }


}
