///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    DatabaseManager.java
/// @brief   The class of manager sqlite datebase.
/// @details The class of manager sqlite datebase.
/// @version 1.0
/// @author  bing-song
/// @date    2018-09-28
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2018-09-28                  bing-song                 Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.common;

/**
 * The const class.
 */

public class Const {


    /**
     * The message of connect device timeout.
     */
    public static final int MESSAGE_CONNECT_DEIVCE_TIMEOUT = 1;

    /**
     * The message of connect wireless device timeout.
     */
    public static final int MESSAGE_CONNECT_WIRELESS_DEIVCE_TIMEOUT = 2;

    /**
     * The message of remove popup .
     */
    public static final int MESSAGE_REMOVE_POPUP = 3;

    /**
     * The message of reconnect hfp connection timout when rfcomm not connected.
     */
    public static final int MESSAGE_RECONNECT_HFP_TIMEOUT_RFCOMM_NOTCONNECT = 4;

    /**
     * The message of show popup .
     */
    public static final int MESSAGE_SHOW_POPUP = 5;

    /**
     * The message of request ipc service whether started.
     */
    public static final int MESSAGE_REQUEST_IPC_SERVICE = 6;

    /**
     * The message of request IMS service whether started.
     */
    public static final int MESSAGE_REQUEST_IMS_SERVICE = 7;

    /**
     * The message of delay show loading popup.
     */
    public static final int MESSAGE_DELAY_SHOW_LOADING_POPUP = 8;

    /**
     * The message of connect ipod timeout.
     */
    public static final int MESSAGE_CONNECT_IPOD_TIMEOUT = 9;

    /**
     * The message of show CarLife connecting popup.
     */
    public static final int MESSAGE_SHOW_CL_CONNECTING_POPUP = 10;

    /**
     * The message of cancel CarLife connecting popup.
     */
    public static final int MESSAGE_CANCEL_CL_CONNECTING_POPUP = 11;

    /**
     * The message of set CarLife connecting progress bar.
     */
    public static final int MESSAGE_CL_SET_PROGRESS_BAR = 12;

    /**
     * The message of set CarLife connecting progress bar.
     */
    public static final int MESSAGE_REQUEST_MEDIA_SERVICE = 13;

    /**
     * The message of request DMS service whether started.
     */
    public static final int MESSAGE_REQUEST_DMS_SERVICE = 14;

    /**
     * The message of request connect after show launch page.
     */
    public static final int MESSAGE_REQUEST_CONNECT_CL = 15;

    /**
     * The message of request to show CP FRX  popup.
     */
    public static final int MESSAGE_REQUEST_SHOW_CP_FRX = 16;

    /**
     * The message of request phone service whether started.
     */
    public static final int MESSAGE_REQUEST_PHONE_SERVICE = 17;

    /**
     * The message of role switch tiemout.
     */
    public static final int MESSAGE_ROLE_SWITCH_TIMEOUT = 18;

    /**
     * The message of get available vehicle mode retry.
     */
    public static final int MESSAGE_RETRY_GET_VEHICLE_MODE = 19;

    /**
     * The message of notify ipc phone repetition changed.
     */
    public static final int MESSAGE_IPC_PHONE_REPETITION_CHANGED = 20;

    /**
     * The message of notify ipc clear audio.
     */
    public static final int MESSAGE_SEND_IPC_CLEAR_AUDIO = 21;

    /**
     * The message of notify ipc clear phone.
     */
    public static final int MESSAGE_SEND_IPC_CLEAR_PHONE = 22;

    /**
     * The message of notify ipc clear navigation.
     */
    public static final int MESSAGE_SEND_IPC_CLEAR_NAVI = 23;

    /**
     * The message of add application icon.
     */
    public static final int MESSAGE_ADD_APPLICATION_ICON = 24;

    /**
     * The message of request SystemSetting service whether started.
     */
    public static final int MESSAGE_REQUEST_SYSTEMSETTING_SERVICE = 25;

    /**
     * The message of notify DM OOB started.
     */
    public static final int MESSAGE_SEND_DM_OOB_START = 26;

    /**
     * The message of notify CMS setup WiFiAP.
     */
    public static final int MESSAGE_SETUP_WIFI_AP = 27;

    /**
     * The message of FeasureSet value.
     */
    public static final int MESSAGE_REQUEST_IPC_FEASURESET = 28;

    /**
     * The message to wait service start.
     */
    public static final int MESSAGE_WAIT_IPC_START = 29;


    /**
     * The OOB start message is delayed for 1s to notified to the DM.
     */
    public static final long TIME_DELAY_ONE_SECOND_NOTIFY_OOB_START = 1000;

    /**
     * The setup WiFiAP message is delayed for 1s to notified to the CMS.
     */
    public static final long TIME_DELAY_ONE_SECOND_SETUP_WIFI_AP = 1000;

    /**
     * The OOB start message is delayed for 5s to notified to the DM.
     */
    public static final long TIME_DELAY_FIVE_SECOND_NOTIFY_OOB_START = 5000;

    /**
     * The wait IPC start message is delayed for 100ms .
     */
    public static final long TIME_DELAY_WAIT_IPC_START = 100;

    /**
     * The timeout of auto connect device.
     */
    public static final long AUTO_CONNECT_TIMEOUT = 5000;

    /**
     * The timeout of connect wire device.
     */
    public static final long WIRE_CONNECT_TIMEOUT = 15000;

    /**
     * The timeout of carlife connect wire device.
     */
    public static final long WIRE_CL_CONNECT_TIMEOUT = 20000;

    /**
     * The timeout of connect wireless device.
     */
    public static final long WIRELESS_CONNECT_TIMEOUT = 80000;

    /**
     * The timeout of cp connect wireless device.
     */
    public static final long WIRELESS_CARPLAY_MANUAL_CONNECT_TIMEOUT = 50000;

    /**
     * The timeout of cp connect wireless device.
     */
    public static final long WIRELESS_CARPLAY_AUTO_CONNECT_TIMEOUT = 20000;

    /**
     * The timeout of remove popup window when aap or cp connected.
     */
    public static final long REMOVE_POPUP_TIMEOUT = 1500;
    /**
     * The timeout of reconnect hfp when rfcomm not connect.
     */
    public static final int TIMEOUT_RECONNECT_HFP_WHEN_RFCOMM_NOT_CONNECT = 30000;

    /**
     * The timeout of show popup window when aap or cp connected.
     */
    public static final long SHOW_POPUP_TIMEOUT = 1500;

    /**
     * Wait 3000ms to show connected success icon, can hide CarLife black screen.
     */
    public static final long SHOW_CL_CONNECT_SUCCESS_DURATION = 1500;

    /**
     * The internal time of request icp service status.
     */
    public static final long TIME_DELAY_REQUEST_IPC_SERVICE = 1000;

    /**
     * The internal time of request icp service status.
     */
    public static final long TIME_DELAY_REQUEST_MEDIA_SERVICE = 1000;

    /**
     * The time delay show loading popup.
     */
    public static final long TIME_DELAY_SHOW_LOADING_POPUP = 10000;

    /**
     * The time delay show FRX popup.
     */
    public static final long TIME_DELAY_SHOW_CP_FRX_POPUP = 2000;

    /**
     * The time delay add application icon.
     */
    public static final long TIME_DELAY_ADD_APPLICATION_ICON = 100;
    /**
     * The timeout of connect ipod.
     */
    public static final long TIMEOUT_IPOD_CONNECT = 8000;

    /**
     * The timeout of carplay role switch.
     */
    public static final long TIMEOUT_CP_ROLE_SWITCH = 3000;

    /**
     * The timeout of get available vehicle mode retry.
     */
    public static final long TIMEOUT_GET_VEHICLE_MODE = 500;

    /**
     * Parameter name of first connect aap.
     */
    public static final String NAME_AAP_CONNECT = "AapConnect";
    /**
     * Parameter name of WifiStartRequests reason.
     */
    public static final String WIFI_START_REQUEST_REASON = "start_request_reason_To_MD";
    /**
     * Value of first connect aap.
     */
    public static final String VALUE_AAP_CONNECT = "false";
    /**
     * Parameter name of first connect CP.
     */
    public static final String NAME_CP_CONNECT = "CpConnect";
    /**
     * Value of first connect cp.
     */
    public static final String VALUE_CP_CONNECT = "false";
    /**
     * Parameter name of first wirless cp connect.
     */
    public static final String NAME_WIRELESS_CP_CONNECT = "WirelessCpConnect";
    /**
     * Value of first connect cp.
     */
    public static final String VALUE_WIRELESS_CP_CONNECT = "false";
    /**
     * The sharedPreferences file name.
     */
    public static final String DEVICE_INFO = "device_info";

    /**
     * wifi mac address of connected cp device.
     */
    public static final String WIFI_MAC_ADDR_CP_CONNETED = "CpConnectWifiMac";

    /**
     * Showing flag key in SharedPreferences.
     */
    public static final String PORT_NUM_KEY = "port_num_key";

    public static final String VERSION_AAP = "1.5";

    public static final String VERSION_CP = "R14G17.4";

    public static final String VERSION_CL = "2.1.5";

    public static final int RETRY_DEVICE_STASUT_TIME = 500;

    public static final int MTP_VALUE_0 = 0;

    public static final int MTP_VALUE_1 = 1;

    public static final int MTP_VALUE_6 = 6;

    public static final int MTP_VALUE_255 = 255;

    public static final String MTP = "mtp";

    public static final int INVALID_PID_6016 = 6016;

    public static final int INVALID_PID_30496 = 30496;

    public static final int INVALID_VID_2965 = 2965;

    public static final int INVALID_VID_11241 = 11241;

    public static final int INVALID_PID_272 = 272;
    /**
     * ipc_type from the FEASURESET.
     */
    //TOROMCA/Strada
    public static final int IPC_FEASURESET_VALUE_1 = 1;
    //GCherokee
    public static final int IPC_FEASURESET_VALUE_2 = 2;
    //CompassMX
    public static final int IPC_FEASURESET_VALUE_3 = 3;
    //Renegade/226MCA
    public static final int IPC_FEASURESET_VALUE_4 = 4;
    //Tipo
    public static final int IPC_FEASURESET_VALUE_5 = 5;
    //ArgoX/376
    public static final int IPC_FEASURESET_VALUE_6 = 6;
    //598
    public static final int IPC_FEASURESET_VALUE_7 = 7;
    //500BEV/Ducato/Promaster
    public static final int IPC_FEASURESET_VALUE_8 = 8;
    //RAM1500/RAM3500/RAM2500/RAM-Classic/Voyage/HDCC
    public static final int IPC_FEASURESET_VALUE_9 = 9;
}
