///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    PopupWindowConst.java
/// @brief   The Const class
/// @details The Const class of showing popup window
/// @version 1.0
/// @author  Dening-Feng
/// @date    2019-08-12
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2019-08-12                  Dening-Feng                 Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.popupwindow;

public class PopupWindowConst {

    public static final String POPUP_TYPE_KEY = "popup_type";

    public static final String BT_NAME_KEY = "bt_name";
    public static final String BT_PIN_CODE_KEY = "bt_pin_code";

    /**
     * Message of change fragment.
     */
    public static final int MESSAGE_CHANGE_POPUP = 0;
    /**
     * Message of show exit dialog.
     */
    public static final int MESSAGE_SHOW_EXIT_DIALOG = 1;
    /**
     * Message of finish activity.
     */
    public static final int MESSAGE_FINISH_ACTIVITY = 3;
    /**
     * Delay 100ms.
     */
    public static final int POST_DELAY_TIME = 100;
    /**
     * Carlife error popup timeout.
     */
    public static final int CARLIFE_POPUP_TIMEOUT = 5000;
    /**
     * Carlife unplug popup timeout.
     */
    public static final int CARLIFE_UNPLUG_POPUP_TIMEOUT = 3000;

    /**
     * Text id of BT pairing popup strings.
     */
    public static final String SSP_PAIRING_HEADER_TEXT
            = "phone_textview_ssp_pairing_header_text";
    public static final String SSP_PAIRING_VEHICLE_DEVICE_NAME_LABEL_TEXT
            = "phone_textview_ssp_pairing_vehicle_device_name_label_text";
    public static final String SSP_PAIRING_PIN_TEXT
            = "phone_textview_ssp_pairing_pin_text";
    public static final String SSP_PAIRING_MSG_TEXT
            = "phone_textview_ssp_pairing_msg_text";
    public static final String SSP_PAIRING_YES = "phone_button_ssp_pairing_yes";
    public static final String SSP_PAIRING_NO = "phone_button_ssp_pairing_no";

    /**
     * Android Auto loading String of popup up.
     */
    public static final String POPUP_AAP_LOADING
            = "smartprojection_textview_popup_aa_loading";

    /**
     * CarPlay loading String of popup up.
     */
    public static final String POPUP_CP_LOADING
            = "smartprojection_textview_popup_cp_loading";

    /**
     * CarPlay Frx String of popup up.
     */
    public static final String POPUP_AAP_FRX
            = "smartprojection_textview_popup_aa_frx";

    /**
     * Connect Android auto time out status of popup up.
     */
    public static final String POPUP_AAP_TIME_OUT
            = "smartprojection_textview_popup_aa_timeout";

    /**
     * Connect Apple Carplay time out status of popup up.
     */
    public static final String POPUP_CP_TIME_OUT
            = "smartprojection_textview_popup_cp_timeout";

    /**
     * Connect Android auto failure text.
     */
    public static final String POPUP_AAP_CONNECT_FAILURE
            = "smartprojection_textview_popup_aa_connect_failure";

    /**
     * Connect Android auto ssl failure text.
     */
    public static final String POPUP_AAP_CONNECT_SSL_FAILURE
            = "smartprojection_textview_popup_aa_connect_ssl_failure";

    /**
     * Connect Apple Carplay failure text.
     */
    public static final String POPUP_CP_CONNECT_FAILURE
            = "smartprojection_textview_popup_cp_connect_failure";

    /**
     * Connect device failure text.
     */
    public static final String POPUP_AAP_USER_REFUSE
            = "smartprojection_textview_popup_aa_user_refuse";

    /**
     * The device is in low battery.
     */
    public static final String POPUP_LOW_BATTERY
            = "smartprojection_textview_popup_aa_low_battery";

    /**
     * The poor wireless network.
     */
    public static final String POPUP_POOR_WIRELESS_NETWORK
            = "smartprojection_textview_popup_aa_poor_wireless_network";

    /**
     * User switch can not started.
     */
    public static final String POPUP_USER_SWITCH_CAN_NOT_STARTED
            = "smartprojection_textview_popup_aa_switch_can_not_started";

    /**
     * User switch to second device failed.
     */
    public static final String POPUP_USER_SWITCH_SECOND_FAILED
            = "smartprojection_textview_popup_aa_switch_can_not_started";

    /**
     * Bt md auth failed.
     */
    public static final String POPUP_BT_MD_AUTH_FAILED
            = "smartprojection_textview_popup_aa_md_auth_failed";

    /**
     * Button text of one button layout.
     */
    public static final String POPUP_BUTTON_TEXT_OK
            = "smartprojection_button_text_ok";

    /**
     * Button text of two button layout.
     */
    public static final String POPUP_BUTTON_TEXT_YES
            = "smartprojection_button_text_yes";

    /**
     * Button text of two button layout.
     */
    public static final String POPUP_BUTTON_TEXT_NO
            = "smartprojection_button_text_no";

    /**
     * CarLife no device connected.
     */
    public static final String POPUP_CL_NO_DEVICE_CONNECTED
            = "smartprojection_textview_popup_cl_no_device_connected";

    /**
     * CarLife Button text of reconnect.
     */
    public static final String POPUP_CL_BUTTON_TEXT_RECONNECT
            = "smartprojection_button_text_reconnect";

    /**
     * CarLife Button text of exit.
     */
    public static final String POPUP_CL_BUTTON_TEXT_EXIT
            = "smartprojection_button_text_exit";

    /**
     * CarLife Button text of help.
     */
    public static final String POPUP_CL_BUTTON_TEXT_HELP
            = "smartprojection_button_text_help";

    /**
     * CarLife connection failed.
     */
    public static final String POPUP_CL_CONNECTION_FAILED
            = "smartprojection_textview_popup_cl_connection_failed";

    /**
     * CarLife incorrect android version.
     */
    public static final String POPUP_CL_INCORRECT_ANDROID_VERSION
            = "smartprojection_textview_popup_cl_incorrect_android_version";

    /**
     * CarLife incorrect android version as notification.
     */
    public static final String POPUP_CL_NOTIFICATION_INCORRECT_ANDROID_VERSION
            = "smartprojection_textview_popup_cl_notification_incorrect_android_version";

    /**
     * CarLife device unplugged.
     */
    public static final String POPUP_CL_DEVICE_UNPLUGGED
            = "smartprojection_textview_popup_cl_device_unplugged";

    /**
     * CarLife Button text of ok.
     */
    public static final String POPUP_CL_BUTTON_TEXT_OK
            = "smartprojection_button_cl_text_ok";

    /**
     * CarLife connection lost.
     */
    public static final String POPUP_CL_CONNECTION_LOST
            = "smartprojection_textview_popup_cl_connection_lost";

    /**
     * CarLife connection lost as notification.
     */
    public static final String POPUP_CL_NOTIFICATION_CONNECTION_LOST
            = "smartprojection_textview_popup_cl_notification_connection_lost";

    /**
     * CarLife help content 1.
     */
    public static final String POPUP_CL_HELP_CONTENT_1
            = "smartprojection_textview_popup_cl_help_content_1";

    /**
     * CarLife help content 2.
     */
    public static final String POPUP_CL_HELP_CONTENT_2
            = "smartprojection_textview_popup_cl_help_content_2";

    /**
     * CarLife help content 3.
     */
    public static final String POPUP_CL_HELP_CONTENT_3
            = "smartprojection_textview_popup_cl_help_content_3";

    /**
     * CarLife help sub content of 2.
     */
    public static final String POPUP_CL_HELP_CONTENT_2_SUB
            = "smartprojection_textview_popup_cl_help_content_2_sub";

    /**
     * CarLife start navigation.
     */
    public static final String POPUP_CL_START_NAV
            = "smartprojection_textview_popup_cl_start_navigation";

    /**
     * CarLife stop navigation.
     */
    public static final String POPUP_CL_STOP_NAV
            = "smartprojection_textview_popup_cl_stop_navigation";

    /**
     * Start CarLife button text.
     */
    public static final String POPUP_CL_START_CARLIFE_BUTTON_TEXT
            = "smartprojection_textview_popup_cl_start_md_cl";

    /**
     * Start CarLife text.
     */
    public static final String POPUP_CL_START_CARLIFE_TEXT
            = "smartprojection_textview_popup_cl_start_md";

    /**
     * Popup window type.
     */
    public enum PopupWindowType {
        /**
         * Default type.
         */
        POPUP_DEFAULT,
        /**
         * Android Auto loading.
         */
        AA_LOADING,
        /**
         * CarPlay loading.
         */
        CP_LOADING,
        /**
         * Android Auto first screen.
         */
        AA_FRX,
        /**
         * Android Auto connect time out.
         */
        AA_TIME_OUT,
        /**
         * Carplay time connect out.
         */
        CP_TIME_OUT,
        /**
         * Android Auto connect failure.
         */
        AA_CONNECT_FAILURE,
        /**
         * Android Auto connect ssl failure.
         */
        AA_CONNECT_SSL_FAILURE,
        /**
         * Carplay connect failure.
         */
        CP_CONNECT_FAILURE,
        /**
         * Android Auto user refuse.
         */
        AA_USER_REFUSE,
        /**
         * Android Auto low battery.
         */
        AA_LOW_BATTERY,
        /**
         * Android Auto wireless network.
         */
        AA_WIRELESS_NETWORK,
        /**
         * Android Auto user switch can not started.
         */
        AA_USER_SWITCH_CAN_NOT_STARTED,
        /**
         * Android Auto user switch second failed.
         */
        AA_USER_SWITCH_SECOND_FAILED,
        /**
         * Android Auto user auth failed.
         */
        AA_MD_AUTH_FAILED,
        /**
         * Request BT pair.
         */
        REQ_BT_PAIR,
        /**
         * CarLife connecting.
         */
        CL_CONNECTING,
        /**
         * CarLife no device connect.
         */
        CL_NO_DEVICE,
        /**
         * CarLife connect failed.
         */
        CL_CONNECT_FAILED,
        /**
         * CarLife connect lost.
         */
        CL_CONNECT_LOST,
        /**
         * CarLife connect higher system.
         */
        CL_CONNECT_HIGHER_SYSTEM,
        /**
         * CarLife is unplugged.
         */
        CL_UNPLUG,
        /**
         * CarLife start navigation.
         */
        CL_START_NAV,
        /**
         * CarLife stop navigation.
         */
        CL_STOP_NAV,
        /**
         * CarLife help popup.
         */
        CL_HELP,
        /**
         * CarLife app on background.
         */
        CL_PHONE_BACKGROUND,
    }
}
