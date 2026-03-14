/**
 * @file        DeviceManagerServiceLogIds.java
 * @brief       This class is for saving Log IDs for Device Manager Service
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Christin Philip Chacko
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data;

/**
 * @brief This class is for saving Log IDs for Device Manager Service
 */
public class DeviceManagerServiceLogIds {

    /**
     * Log Id's starting from 5001 to 7000 is reserved for Radio Service
     */
    private static final int DEV_MGR_SRV_HEADER_ID_START = 7000;

    /**
     * Log dog id start for Gen3
     */
    private static final int GEN3_HEADER_ID_START = 12000;

    /**
     * Log dog id start for Gen4
     */
    private static final int GEN4_HEADER_ID_START = 20000;

    /**
     * Variable to represent A2DP device list have only connected devices.
     */
    public static final int DEV_MGR_SRV_A2DP_DEVICE_LIST_HAVE_ONLY_CONNECTED_DEVICE = DEV_MGR_SRV_HEADER_ID_START + 1;

    /**
     * Variable to represent exception in A2DP profile connect.
     */
    public static final int DEV_MGR_SRV_EXCEPTION_IN_A2DP_PROFILE_CONNECT = DEV_MGR_SRV_HEADER_ID_START + 2;

    /**
     * Variable to represent exception in A2DP profile disconnect.
     */
    public static final int DEV_MGR_SRV_EXCEPTION_IN_A2DP_PROFILE_DISCONNECT = DEV_MGR_SRV_HEADER_ID_START + 3;

    /**
     * Variable to represent get profile proxy for A2DP called.
     */
    public static final int DEV_MGR_SRV_GET_PROFILE_PROXY_FOR_A2DP_CALLED = DEV_MGR_SRV_HEADER_ID_START + 4;


    /**
     * Variable to represent  A2DP connection status.
     */
    public static final int DEV_MGR_SRV_A2DP_CONNECTION_STATUS = DEV_MGR_SRV_HEADER_ID_START + 6;

    /**
     * Variable to represent unhandled A2DP connection state.
     */
    public static final int DEV_MGR_SRV_UNHANDLED_A2DP_CONNECTION_STATE = DEV_MGR_SRV_HEADER_ID_START + 7;

    /**
     * Variable to represent A2DP connected device.
     */
    public static final int DEV_MGR_SRV_TO_GET_A2DP_CONNECTED_DEVICE = DEV_MGR_SRV_HEADER_ID_START + 8;

    /**
     * Variable to represent list of A2DP connected devices.
     */
    public static final int DEV_MGR_SRV_LIST_OF_A2DP_CONNECTED_DEVICES = DEV_MGR_SRV_HEADER_ID_START + 9;


    /**
     * Variable to represent message type.
     */
    public static final int DEV_MGR_SRV_MESSAGE_TYPE = DEV_MGR_SRV_HEADER_ID_START + 11;

    /**
     * Variable to represent unhandled message type.
     */
    public static final int DEV_MGR_SRV_MESSAGE_UNHANDLED_TYPE = DEV_MGR_SRV_HEADER_ID_START + 12;

    /**
     * Variable to represent A2DP client profile is filed.
     */
    public static final int DEV_MGR_SRV_FILED_A2DP_CLIENT_PROFILE = DEV_MGR_SRV_HEADER_ID_START + 13;

    /**
     * Variable to represent A2DP profile proxy is obtained.
     */
    public static final int DEV_MGR_SRV_A2DP_PROFILE_PROXY_OBTAINED = DEV_MGR_SRV_HEADER_ID_START + 14;

    /**
     * Variable to represent A2DP device action.
     */
    public static final int DEV_MGR_SRV_A2DP_DEVICE_ACTION = DEV_MGR_SRV_HEADER_ID_START + 15;

    /**
     * Variable to represent A2DP unhandled event.
     */
    public static final int DEV_MGR_SRV_A2DP_UNHANDLED_EVENT = DEV_MGR_SRV_HEADER_ID_START + 16;

    /**
     * Variable to represent A2DP unhandled event.
     */
    public static final int DEV_MGR_SRV_A2DP_RECIEVER_CONTEXT = DEV_MGR_SRV_HEADER_ID_START + 17;

    /**
     * Variable to represent exception in AVRCP profile connect.
     */
    public static final int DEV_MGR_SRV_AVRCP_PROFILE_CONNECT_EXCEPTION = DEV_MGR_SRV_HEADER_ID_START + 18;

    /**
     * Variable to represent exception in AVRCP profile disconnect.
     */
    public static final int DEV_MGR_SRV_AVRCP_PROFILE_DISCONNECT_EXCEPTION = DEV_MGR_SRV_HEADER_ID_START + 19;

    /**
     * Variable to represent exception in AVRCP profile disconnect.
     */
    public static final int DEV_MGR_SRV_AVRCP_DEVICE_ONLY_HAVING_CONNECTED_DEVICE = DEV_MGR_SRV_HEADER_ID_START + 20;

    /**
     * Variable to represent get profile proxy for AVRCP called.
     */
    public static final int DEV_MGR_SRV_GET_PROFILE_PROXY_FOR_AVRCP_CALLED = DEV_MGR_SRV_HEADER_ID_START + 21;


    /**
     * Variable to represent AVRCP connection status.
     */
    public static final int DEV_MGR_SRV_AVRCP_CONNECTION_STATUS = DEV_MGR_SRV_HEADER_ID_START + 23;

    /**
     * Variable to represent AVRCP unhandled connection state.
     */
    public static final int DEV_MGR_SRV_UNHANDLED_AVRCP_CONNECTION_STATE = DEV_MGR_SRV_HEADER_ID_START + 24;

    /**
     * Variable to represent AVRCP device name.
     */
    public static final int DEV_MGR_SRV_AVRCP_DEVICE_NAME = DEV_MGR_SRV_HEADER_ID_START + 25;

    /**
     * Variable to represent disconnected AVRCP device.
     */
    public static final int DEV_MGR_SRV_AVRCP_DISCONNECT = DEV_MGR_SRV_HEADER_ID_START + 26;

    /**
     * Variable to represent  AVRCP profile connected device.
     */
    public static final int DEV_MGR_SRV_AVRCP_PROFILE_CONNECTED_DEVICES = DEV_MGR_SRV_HEADER_ID_START + 27;


    /**
     * Variable to represent Avrcp message type.
     */
    public static final int DEV_MGR_SRV_AVRCP_MESSAGE_TYPE = DEV_MGR_SRV_HEADER_ID_START + 29;

    /**
     * Variable to represent Avrcp unhandled message type.
     */
    public static final int DEV_MGR_SRV_AVRCP_UNHANDLED_MESSAGE_TYPE = DEV_MGR_SRV_HEADER_ID_START + 30;

    /**
     * Variable to represent Avrcp unhandled message type.
     */
    public static final int DEV_MGR_SRV_AVRCP_PROFILE_PROXY_OBTAINED = DEV_MGR_SRV_HEADER_ID_START + 31;

    /**
     * Variable to represent Avrcp device action.
     */
    public static final int DEV_MGR_SRV_AVRCP_DEVICE_ACTION = DEV_MGR_SRV_HEADER_ID_START + 32;

    /**
     * Variable to represent Avrcp unhandled event.
     */
    public static final int DEV_MGR_SRV_AVRCP_UNHANDLED_EVENT = DEV_MGR_SRV_HEADER_ID_START + 33;

    /**
     * Variable to represent Avrcp reciever context and intent.
     */
    public static final int DEV_MGR_SRV_AVRCP_RECIEVER_CONTEXT = DEV_MGR_SRV_HEADER_ID_START + 34;

    /**
     * Variable to represent exception in getting bluetooth service.
     */
    public static final int DEV_MGR_SRV_GET_BLUETOOTH_SERVICE_EXCEPTION = DEV_MGR_SRV_HEADER_ID_START + 35;

    /**
     * Variable to represent bluetooth instance.
     */
    public static final int DEV_MGR_SRV_GET_BLUETOOTH_INSTANCE = DEV_MGR_SRV_HEADER_ID_START + 36;

    /**
     * Variable to represent bluetooth instance when bluetooth service is up.
     */
    public static final int DEV_MGR_SRV_ON_BLUETOOTH_SERVICE_UP = DEV_MGR_SRV_HEADER_ID_START + 37;

    /**
     * Variable to represent exception in getMapFromString.
     */
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_GET_MAP_FROM_STRING_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 38;

    /**
     * Variable to represent getFavorite selection query.
     */
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_FAVORITE_SELECTION_QUERY =
            DEV_MGR_SRV_HEADER_ID_START + 39;

    /**
     * Variable to represent getFavorite conditions.
     */
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_FAVORITE_CONDITIONS =
            DEV_MGR_SRV_HEADER_ID_START + 40;

    /**
     * Variable to represent getFavorite update conditions.
     */
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_FAVORITE_UPDATE_CONDITIONS =
            DEV_MGR_SRV_HEADER_ID_START + 41;

    /**
     * Variable to represent getSortedDeviceList SQLException.
     */
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_SORTED_DEVICE_LIST_SQL_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 42;

    /**
     * Variable to represent data insertion failed.
     */
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_DATA_INSERTION_FAIL =
            DEV_MGR_SRV_HEADER_ID_START + 43;

    /**
     * Variable to represent data insertion success.
     */
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_DATA_INSERTION_SUCCESS =
            DEV_MGR_SRV_HEADER_ID_START + 44;

    /**
     * Variable to represent insert device favorite SQLException.
     */
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_INSERT_DEVICE_FAVORITE_SQL_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 45;

    /**
     * Variable to represent data deleted successfully.
     */
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_DATA_DELETION_SUCCESS =
            DEV_MGR_SRV_HEADER_ID_START + 46;

    /**
     * Variable to represent no data to delete.
     */
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_NO_DATA_DELETED =
            DEV_MGR_SRV_HEADER_ID_START + 47;

    /**
     * Variable to represent sql exception in delete device favorite.
     */
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_DELETE_DEVICE_FAVORITE_SQL_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 48;

    /**
     * Variable to represent data update success.
     */
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_DATA_UPDATE_SUCCESS =
            DEV_MGR_SRV_HEADER_ID_START + 49;

    /**
     * Variable to represent no data to  update.
     */
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_NO_DATA_UPDATED =
            DEV_MGR_SRV_HEADER_ID_START + 50;

    /**
     * Variable to represent update favorite data sql exception.
     */
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_UPDATE_FAVORITE_DATA_SQL_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 51;

    /**
     * Variable to represent add device sql exception.
     */
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_ADD_DEVICE_SQL_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 52;

    /**
     * Variable to represent set operator name sql exception.
     */
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_SET_OPERATOR_NAME_SQL_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 53;

    /**
     * Variable to represent add settings sql exception.
     */
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_ADD_SETTINGS_SQL_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 54;

    /**
     * Variable to represent get global settings sql exception.
     */
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_GET_GLOBAL_SETTINGS_SQL_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 55;

    /**
     * Variable to represent get favorite list size.
     */
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_FAVORITE_LIST_SIZE =
            DEV_MGR_SRV_HEADER_ID_START + 56;

    /**
     * Variable to represent get favorite list sql exception.
     */
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_FAVORITE_LIST_SQL_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 57;

    /**
     * Variable to represent get favorite list db instance sql exception.
     */
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_FAVORITE_LIST_SQLITE_DB_INSTANCE_SQL_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 58;

    /**
     * Variable to represent remote device sql exception.
     */
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_REMOTE_DEVICE_SQL_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 59;

    /**
     * Variable to represent set profile enable status sql exception.
     */
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_SET_PROFILE_ENABLE_STATUS_SQL_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 60;
    /**
     * Variable to represent get profile enable status sql exception.
     */
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_GET_PROFILE_ENABLE_STATUS_SQL_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 61;

    /**
     * Variable to represent set dnd auto play status sql exception.
     */
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_SET_DND_AUTO_PLAY_STATUS_SQL_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 62;

    /**
     * Variable to represent set dnd auto play msg option sql exception.
     */
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_SET_DND_AUTO_PLAY_MSG_OPTION_SQL_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 63;

    /**
     * Variable to represent set dnd customer auto replay msg sql exception.
     */
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_SET_DND_CUSTOMER_AUTO_REPLAY_MSG_SQL_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 64;

    /**
     * Variable to represent set dnd  auto replay option sql exception.
     */
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_SET_DND_AUTO_REPLAY_OPTION_SQL_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 65;

    /**
     * Variable to represent device id of device.
     */
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_DEVICE_ID =
            DEV_MGR_SRV_HEADER_ID_START + 66;

    /**
     * Variable to represent number of affected rows.
     */
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_AFFECTED_ROW_NUM =

            DEV_MGR_SRV_HEADER_ID_START + 67;

    /**
     * Variable to represent set last active state sql exception.
     */
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_SET_LAST_ACTIVE_STATE_SQL_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 68;

    /**
     * Variable to represent current active state.
     */
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_CURRENT_ACTIVE_STATE =
            DEV_MGR_SRV_HEADER_ID_START + 69;

    /**
     * Variable to represent get current active state sql exception.
     */
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_GET_CURRENT_ACTIVE_STATE_SQL_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 70;

    /**
     * Variable to represent set last active time sql exception.
     */
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_SET_LAST_ACTIVE_TIME_SQL_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 71;

    /**
     * Variable to represent set support profile sql exception.
     */
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_SET_SUPPORT_PROFILE_SQL_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 72;

    /**
     * Variable to represent remove support profile sql exception.
     */
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_REMOVE_SUPPORT_PROFILE_SQL_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 73;

    /**
     * Variable to represent remove connected profile sql exception.
     */
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_REMOVE_CONNECTED_PROFILE_SQL_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 74;

    /**
     * Variable to represent get supported profile sql exception.
     */
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_GET_SUPPORT_PROFILE_SQL_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 75;

    /**
     * Variable to represent get connected profile sql exception.
     */
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_GET_CONNECTED_PROFILE_SQL_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 76;

    /**
     * Variable to represent get connected profile sql exception.
     */
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_GET_GLOBAL_SETTINGS_ID_FROM_DEVICE_ID_SQL_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 77;

    /**
     * Variable to represent device is not available.
     */
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_DEVICE_NOT_AVAILABLE =
            DEV_MGR_SRV_HEADER_ID_START + 78;

    /**
     * Variable to represent device check in favorites sql exception.
     */
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_CHECK_DEVICE_IN_FAVORITE_SQL_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 79;

    /**
     * Variable to represent set enable status HFP.
     */
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_SET_PROFILE_ENABLE_STATUS_HFP =
            DEV_MGR_SRV_HEADER_ID_START + 80;

    /**
     * Variable to represent set enable status A2DP.
     */
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_SET_PROFILE_ENABLE_STATUS_A2DP =
            DEV_MGR_SRV_HEADER_ID_START + 81;

    /**
     * Variable to represent get all device settings sql exception.
     */
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_GET_ALL_DEVICE_SETTINGS_SQL_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 82;

    /**
     * Variable to represent check device id sql exception.
     */
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_CHECK_DEVICE_ID_IN_DB_SQL_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 83;

    /**
     * Variable to represent check favorite in db sql exception.
     */
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_CHECK_FAVORITE_IN_DB_SQL_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 84;

    /**
     * Variable to represent updated number of rows affected.
     */
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_AFFECTED_ROW_NUM_UPDATED =
            DEV_MGR_SRV_HEADER_ID_START + 85;

    /**
     * Variable to represent reset last active state sql exception.
     */
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_RESET_LAST_ACTIVE_STATE_SQL_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 86;

    /**
     * Variable to represent get unique id from favorite.
     */
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_GET_UNIQUE_ID_FROM_FAVORITE =
            DEV_MGR_SRV_HEADER_ID_START + 87;

    /**
     * Variable to represent get unique id from favorite sql exception.
     */
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_GET_UNIQUE_ID_FROM_FAVORITE_SQL_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 88;

    /**
     * Variable to represent get device id from usb serial number.
     */
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_GET_DEVICE_FROM_USB_SERIAL_NUMBER =
            DEV_MGR_SRV_HEADER_ID_START + 89;

    /**
     * Variable to represent get device id from usb serial number sql exception.
     */
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_GET_DEVICE_FROM_USB_SERIAL_NUMBER_SQL_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 90;

    /**
     * Variable to represent add disconnection count sql exception.
     */
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_ADD_DISCONNECTION_COUNT_SQL_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 91;

    /**
     * Variable to represent update disconnection count sql exception.
     */
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_UPDATE_DISCONNECTION_COUNT_SQL_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 92;

    /**
     * Variable to represent get disconnection count from db sql exception.
     */
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_GET_DISCONNECTION_COUNT_FROM_DB_SQL_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 93;

    /**
     * Variable to represent get max ignition id sql exception.
     */
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_GET_MAX_IGNITION_ID_FROM_DB_SQL_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 94;

    /**
     * Variable to represent add disconnection count last paired sql exception.
     */
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_ADD_DISCONNECTION_COUNT_LAST_PAIRED_SQL_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 95;

    /**
     * Variable to represent last pairing status.
     */
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_GET_LAST_PAIRING_STATUS =
            DEV_MGR_SRV_HEADER_ID_START + 96;

    /**
     * Variable to represent last pairing status sql exception.
     */
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_GET_LAST_PAIRING_STATUS_SQL_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 97;

    /**
     * Variable to represent delete device favorite data.
     */
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_DELETE_DEVICE_FAVORITE_DATA =
            DEV_MGR_SRV_HEADER_ID_START + 98;

    /**
     * Variable to represent delete device favorite data sql exception.
     */
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_DELETE_DEVICE_FAVORITE_DATA_SQL_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 99;

    /**
     * Variable to represent insert favorite data success.
     */
    public static final int DEV_MGR_SRV_DEVICE_LIST_MANAGER_INSERT_FAVORITE_DATA_SUCCESS =
            DEV_MGR_SRV_HEADER_ID_START + 100;

    /**
     * Variable to represent insert favorite data failed.
     */
    public static final int DEV_MGR_SRV_DEVICE_LIST_MANAGER_INSERT_FAVORITE_DATA_FAILED =
            DEV_MGR_SRV_HEADER_ID_START + 101;

    /**
     * Variable to represent set device favorite index.
     */
    public static final int DEV_MGR_SRV_DEVICE_LIST_MANAGER_SET_DEVICE_FAVORITE_INDEX =
            DEV_MGR_SRV_HEADER_ID_START + 102;

    /**
     * Variable to represent set device id favorite .
     */
    public static final int DEV_MGR_SRV_DEVICE_LIST_MANAGER_SET_DEVICE_FAVORITE_ID =
            DEV_MGR_SRV_HEADER_ID_START + 103;

    /**
     * Variable to represent device favorite available.
     */
    public static final int DEV_MGR_SRV_DEVICE_LIST_MANAGER_DEVICE_FAVORITE_AVAILABLE =
            DEV_MGR_SRV_HEADER_ID_START + 104;

    /**
     * Variable to represent invalid favorite index.
     */
    public static final int DEV_MGR_SRV_DEVICE_LIST_MANAGER_INVALID_FAVORITE_INDEX =
            DEV_MGR_SRV_HEADER_ID_START + 105;

    /**
     * Variable to represent favorite list not updated.
     */
    public static final int DEV_MGR_SRV_DEVICE_LIST_MANAGER_FAVORITE_LIST_NOT_UPDATED =
            DEV_MGR_SRV_HEADER_ID_START + 106;

    /**
     * Variable to represent device added.
     */
    public static final int DEV_MGR_SRV_DEVICE_LIST_MANAGER_DEVICE_ADDED =
            DEV_MGR_SRV_HEADER_ID_START + 107;

    /**
     * Variable to represent add device.
     */
    public static final int DEV_MGR_SRV_DEVICE_LIST_MANAGER_ADD_DEVICE =
            DEV_MGR_SRV_HEADER_ID_START + 108;

    /**
     * Variable to represent remove device.
     */
    public static final int DEV_MGR_SRV_DEVICE_LIST_MANAGER_REMOVE_DEVICE =
            DEV_MGR_SRV_HEADER_ID_START + 109;

    /**
     * Variable to represent replace device id.
     */
    public static final int DEV_MGR_SRV_DEVICE_LIST_MANAGER_REPLACE_DEVICE_ID =
            DEV_MGR_SRV_HEADER_ID_START + 110;

    /**
     * Variable to represent replace device favorite id.
     */
    public static final int DEV_MGR_SRV_DEVICE_LIST_MANAGER_REPLACE_DEVICE_FAVORITE_ID =
            DEV_MGR_SRV_HEADER_ID_START + 111;

    /**
     * Variable to represent validate and replace favorite index.
     */
    public static final int DEV_MGR_SRV_DEVICE_LIST_MANAGER_VALIDATE_AND_REPLACE_FAVORITE_INDEX =
            DEV_MGR_SRV_HEADER_ID_START + 112;

    /**
     * Variable to represent validate and replace device id.
     */
    public static final int DEV_MGR_SRV_DEVICE_LIST_MANAGER_VALIDATE_AND_REPLACE_DEVICE_ID =
            DEV_MGR_SRV_HEADER_ID_START + 113;

    /**
     * Variable to represent favorite deletion failed.
     */
    public static final int DEV_MGR_SRV_DEVICE_LIST_MANAGER_FAVORITE_DELETE_FAILED =
            DEV_MGR_SRV_HEADER_ID_START + 114;

    /**
     * Variable to represent multi phone support status .
     */
    public static final int DEV_MGR_SRV_DEVICE_LIST_MANAGER_MULTI_PHONE_SUPPORT_STATUS =
            DEV_MGR_SRV_HEADER_ID_START + 115;

    /**
     * Variable to represent connected device list size.
     */
    public static final int DEV_MGR_SRV_DEVICE_LIST_MANAGER_CONNECTED_DEVICE_LIST_SIZE =
            DEV_MGR_SRV_HEADER_ID_START + 116;

    /**
     * Variable to represent remote exception.
     */
    public static final int DEV_MGR_SRV_DEVICE_LIST_MANAGER_REMOTE_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 117;

    /**
     * Variable to represent No need for disconnection.
     */
    public static final int DEV_MGR_SRV_DEVICE_LIST_MANAGER_DISCONNECTION_NOT_NEEDED =
            DEV_MGR_SRV_HEADER_ID_START + 118;

    /**
     * Variable to represent call data list size.
     */
    public static final int DEV_MGR_SRV_DEVICE_LIST_MANAGER_CALL_DATA_LIST_SIZE =
            DEV_MGR_SRV_HEADER_ID_START + 119;

    /**
     * Variable to represent call available device
     */
    public static final int DEV_MGR_SRV_DEVICE_LIST_MANAGER_CALL_AVAILABLE_DEVICE =
            DEV_MGR_SRV_HEADER_ID_START + 120;

    /**
     * Variable to represent disconnected device.
     */
    public static final int DEV_MGR_SRV_DEVICE_LIST_MANAGER_DISCONNECTION_DEVICE =
            DEV_MGR_SRV_HEADER_ID_START + 121;

    /**
     * Variable to represent disconnected device status.
     */
    public static final int DEV_MGR_SRV_DEVICE_LIST_MANAGER_DISCONNECTION_DEVICE_STATUS =
            DEV_MGR_SRV_HEADER_ID_START + 122;

    /**
     * Variable to represent get sorted connected list.
     */
    public static final int DEV_MGR_SRV_DEVICE_LIST_MANAGER_GET_SORTED_DEVICE_LIST =
            DEV_MGR_SRV_HEADER_ID_START + 123;

    /**
     * Variable to represent get sorted device list is empty.
     */
    public static final int DEV_MGR_SRV_DEVICE_LIST_MANAGER_GET_SORTED_DEVICE_LIST_EMPTY =
            DEV_MGR_SRV_HEADER_ID_START + 124;

    /**
     * Variable to represent get favorite list size.
     */
    public static final int DEV_MGR_SRV_DEVICE_LIST_MANAGER_GET_FAVORITE_LIST_SIZE =
            DEV_MGR_SRV_HEADER_ID_START + 125;

    /**
     * Variable to represent last pairing status.
     */
    public static final int DEV_MGR_SRV_DEVICE_LIST_MANAGER_GET_LAST_PAIRING_STATUS =
            DEV_MGR_SRV_HEADER_ID_START + 126;

    /**
     * Variable to represent get usb serial number
     */
    public static final int DEV_MGR_SRV_DEVICE_LIST_MANAGER_GET_USB_SERIAL_NUMBER =
            DEV_MGR_SRV_HEADER_ID_START + 128;

    /**
     * Variable to represent vehicle power initialized
     */
    public static final int DEV_MGR_SRV_DEVICE_POWER_MANAGER_VEHICLE_POWER_INITIALIZED =
            DEV_MGR_SRV_HEADER_ID_START + 129;

    /**
     * Variable to represent vehicle power subscribed
     */
    public static final int DEV_MGR_SRV_DEVICE_POWER_MANAGER_VEHICLE_POWER_SUBSCRIBED =
            DEV_MGR_SRV_HEADER_ID_START + 130;

    /**
     * Variable to represent vehicle power subscribe exception
     */
    public static final int DEV_MGR_SRV_DEVICE_POWER_MANAGER_VEHICLE_POWER_SUBSCRIBE_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 131;

    /**
     * Variable to represent stop process completed
     */
    public static final int DEV_MGR_SRV_DEVICE_POWER_MANAGER_STOP_PROCESS_COMPLETED =
            DEV_MGR_SRV_HEADER_ID_START + 132;

    /**
     * Variable to represent stop process exception
     */
    public static final int DEV_MGR_SRV_DEVICE_POWER_MANAGER_STOP_PROCESS_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 133;

    /**
     * Variable to represent notify start completed
     */
    public static final int DEV_MGR_SRV_DEVICE_POWER_MANAGER_NOTIFY_START_COMPLETED =
            DEV_MGR_SRV_HEADER_ID_START + 134;

    /**
     * Variable to represent notify start complete exception
     */
    public static final int DEV_MGR_SRV_DEVICE_POWER_MANAGER_NOTIFY_START_COMPLETE_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 135;

    /**
     * Variable to represent connected device details
     */
    public static final int DEV_MGR_SRV_DEVICE_STATUS_MANAGER_CONNECTED_DEVICE_DETAILS =
            DEV_MGR_SRV_HEADER_ID_START + 136;

    /**
     * Variable to represent connected device operator name
     */
    public static final int DEV_MGR_SRV_DEVICE_STATUS_MANAGER_CONNECTED_DEVICE_OPERATOR_NAME =
            DEV_MGR_SRV_HEADER_ID_START + 137;

    /**
     * Variable to represent device status not null
     */
    public static final int DEV_MGR_SRV_DEVICE_STATUS_MANAGER_DEVICE_STATUS_NOT_NULL =
            DEV_MGR_SRV_HEADER_ID_START + 138;

    /**
     * Variable to represent connected device status map empty
     */
    public static final int DEV_MGR_SRV_DEVICE_STATUS_MANAGER_DEVICE_STATUS_MAP_EMPTY =
            DEV_MGR_SRV_HEADER_ID_START + 139;

    /**
     * Variable to represent connected remove device status map empty
     */
    public static final int DEV_MGR_SRV_DEVICE_STATUS_MANAGER_REMOVE_DEVICE_STATUS_MAP_EMPTY =
            DEV_MGR_SRV_HEADER_ID_START + 140;

    /**
     * Variable to represent device mirror service connected
     */
    public static final int DEV_MGR_SRV_DM_CONNECTION_MANAGER_DEVICE_MIRROR_SERVICE_CONNECTED =
            DEV_MGR_SRV_HEADER_ID_START + 141;

    /**
     * Variable to represent device mirror service disconnected
     */
    public static final int DEV_MGR_SRV_DM_CONNECTION_MANAGER_DEVICE_MIRROR_SERVICE_DISCONNECTED =
            DEV_MGR_SRV_HEADER_ID_START + 142;

    /**
     * Variable to represent bind service status
     */
    public static final int DEV_MGR_SRV_DM_CONNECTION_MANAGER_BIND_SERVICE_STATUS =
            DEV_MGR_SRV_HEADER_ID_START + 143;

    /**
     * Variable to represent Unhandled projection last mode
     */
    public static final int DEV_MGR_SRV_DM_CONNECTION_MANAGER_UNHANDLED_PROJECTION_LAST_MODE =
            DEV_MGR_SRV_HEADER_ID_START + 144;

    /**
     * Variable to represent projection last mode
     */
    public static final int DEV_MGR_SRV_DM_CONNECTION_MANAGER_PROJECTION_LAST_MODE =
            DEV_MGR_SRV_HEADER_ID_START + 145;

    /**
     * Variable to represent bind success
     */
    public static final int DEV_MGR_SRV_PERSONAL_ACCOUNT_MANAGER_BIND_SUCCESS =
            DEV_MGR_SRV_HEADER_ID_START + 146;

    /**
     * Variable to represent bind not success
     */
    public static final int DEV_MGR_SRV_PERSONAL_ACCOUNT_MANAGER_BIND_UNSUCCESS =
            DEV_MGR_SRV_HEADER_ID_START + 147;

    /**
     * Variable to represent security exception
     */
    public static final int DEV_MGR_SRV_PERSONAL_ACCOUNT_MANAGER_SECURITY_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 148;

    /**
     * Variable to represent personal account url
     */
    public static final int DEV_MGR_SRV_PERSONAL_ACCOUNT_MANAGER_GET_PERSONAL_ACCOUNT_URL =
            DEV_MGR_SRV_HEADER_ID_START + 149;

    /**
     * Variable to represent favorite data value
     */
    public static final int DEV_MGR_SRV_PERSONAL_ACCOUNT_MANAGER_GET_FAV_DATA_VALUE =
            DEV_MGR_SRV_HEADER_ID_START + 150;

    /**
     * Variable to represent data update failed
     */
    public static final int DEV_MGR_SRV_PERSONAL_ACCOUNT_MANAGER_DATA_UPDATE_FAILED =
            DEV_MGR_SRV_HEADER_ID_START + 151;

    /**
     * Variable to represent data update success
     */
    public static final int DEV_MGR_SRV_PERSONAL_ACCOUNT_MANAGER_DATA_UPDATE_SUCCESS =
            DEV_MGR_SRV_HEADER_ID_START + 152;

    /**
     * Variable to represent favorite data
     */
    public static final int DEV_MGR_SRV_PERSONAL_ACCOUNT_MANAGER_FAVORITE_DATA =
            DEV_MGR_SRV_HEADER_ID_START + 153;

    /**
     * Variable to represent favorite list size
     */
    public static final int DEV_MGR_SRV_PERSONAL_ACCOUNT_MANAGER_FAVORITE_LIST_SIZE =
            DEV_MGR_SRV_HEADER_ID_START + 154;

    /**
     * Variable to represent notifyPersonalAccountChange update status
     */
    public static final int DEV_MGR_SRV_PERSONAL_ACCOUNT_MANAGER_UPDATE_STATUS =
            DEV_MGR_SRV_HEADER_ID_START + 155;

    /**
     * Variable to represent on service remote exception
     */
    public static final int DEV_MGR_SRV_PERSONAL_ACCOUNT_MANAGER_ON_SERVICE_CONNECTED_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 156;

    /**
     * Variable to represent connect is called
     */
    public static final int DEV_MGR_SRV_PBAP_CONNECTION_MANAGER_CONNECT_CALLED =
            DEV_MGR_SRV_HEADER_ID_START + 157;

    /**
     * Variable to represent connect is called in thread
     */
    public static final int DEV_MGR_SRV_PBAP_CONNECTION_MANAGER_CONNECT_CALLED_IN_THREAD =
            DEV_MGR_SRV_HEADER_ID_START + 158;

    /**
     * Variable to represent connect is called exception
     */
    public static final int DEV_MGR_SRV_PBAP_CONNECTION_MANAGER_CONNECT_CALLED_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 159;

    /**
     * Variable to represent disconnect is called
     */
    public static final int DEV_MGR_SRV_PBAP_CONNECTION_MANAGER_DISCONNECT_CALLED =
            DEV_MGR_SRV_HEADER_ID_START + 160;

    /**
     * Variable to represent disconnect is called in thread
     */
    public static final int DEV_MGR_SRV_PBAP_CONNECTION_MANAGER_DISCONNECT_CALLED_IN_THREAD =
            DEV_MGR_SRV_HEADER_ID_START + 161;

    /**
     * Variable to represent disconnect call exception
     */
    public static final int DEV_MGR_SRV_PBAP_CONNECTION_MANAGER_DISCONNECT_CALLED_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 162;

    /**
     * Variable to represent set priority is called in thread
     */
    public static final int DEV_MGR_SRV_PBAP_CONNECTION_MANAGER_SET_PRIORITY_CALLED_IN_THREAD =
            DEV_MGR_SRV_HEADER_ID_START + 163;

    /**
     * Variable to represent setPriority  call exception
     */
    public static final int DEV_MGR_SRV_PBAP_CONNECTION_MANAGER_SET_PRIORITY_CALLED_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 164;

    /**
     * Variable to represent phoneBook access permission exception
     */
    public static final int DEV_MGR_SRV_PBAP_CONNECTION_MANAGER_SET_PHONEBOOK_ACCESS_PERMISSION_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 165;

    /**
     * Variable to represent connected device name
     */
    public static final int DEV_MGR_SRV_PBAP_CONNECTION_MANAGER_CONNECTED_DEVICE_NAME =
            DEV_MGR_SRV_HEADER_ID_START + 166;

    /**
     * Variable to represent connected device list size
     */

    public static final int DEV_MGR_SRV_PBAP_CONNECTION_MANAGER_CONNECTED_DEVICE_LIST_SIZE =
            DEV_MGR_SRV_HEADER_ID_START + 167;


    /**
     * Variable to represent profile proxy called
     */
    public static final int DEV_MGR_SRV_PBAP_CONNECTION_MANAGER_GET_PROFILE_PROXY_CALLED =
            DEV_MGR_SRV_HEADER_ID_START + 169;


    /**
     * Variable to represent Pbap connection status
     */
    public static final int DEV_MGR_SRV_PBAP_CONNECTION_MANAGER_PBAP_CONNECTION_STATUS =
            DEV_MGR_SRV_HEADER_ID_START + 171;

    /**
     * Variable to represent Pbap connection state
     */
    public static final int DEV_MGR_SRV_PBAP_CONNECTION_MANAGER_PBAP_CONNECTION_STATE =
            DEV_MGR_SRV_HEADER_ID_START + 172;

    /**
     * Variable to represent download state
     */
    public static final int DEV_MGR_SRV_PBAP_CONNECTION_MANAGER_DOWNLOAD_STATE =
            DEV_MGR_SRV_HEADER_ID_START + 173;

    /**
     * Variable to represent invalid download state
     */
    public static final int DEV_MGR_SRV_PBAP_CONNECTION_MANAGER_INVALID_DOWNLOAD_STATE =
            DEV_MGR_SRV_HEADER_ID_START + 174;

    /**
     * Variable to represent handle message type
     */
    public static final int DEV_MGR_SRV_PBAP_CONNECTION_MANAGER_HANDLE_MESSAGE_TYPE =
            DEV_MGR_SRV_HEADER_ID_START + 175;

    /**
     * Variable to represent unHandle message type
     */
    public static final int DEV_MGR_SRV_PBAP_CONNECTION_MANAGER_UNHANDLE_MESSAGE_TYPE =
            DEV_MGR_SRV_HEADER_ID_START + 176;

    /**
     * Variable to represent profile proxy obtained
     */
    public static final int DEV_MGR_SRV_PBAP_CONNECTION_MANAGER_PROFILE_PROXY_OBTAINED =
            DEV_MGR_SRV_HEADER_ID_START + 177;

    /**
     * Variable to represent action
     */
    public static final int DEV_MGR_SRV_PBAP_CONNECTION_MANAGER_ACTION =
            DEV_MGR_SRV_HEADER_ID_START + 178;

    /**
     * Variable to represent invalid value
     */
    public static final int DEV_MGR_SRV_PBAP_CONNECTION_MANAGER_INVALID_VALUE =
            DEV_MGR_SRV_HEADER_ID_START + 179;

    /**
     * Variable to represent Hfp device list have only connected device
     */
    public static final int DEV_MGR_SRV_HFP_CONNECTION_MANAGER_ONLY_CONNECTED_DEVICE_IN_HFP_CONNECTED_LIST =
            DEV_MGR_SRV_HEADER_ID_START + 180;
    /**
     * Variable to represent Hfp profile connect exception
     */
    public static final int DEV_MGR_SRV_HFP_CONNECTION_MANAGER_HFP_PROFILE_CONNECT_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 181;
    /**
     * Variable to represent Hfp profile disconnect exception
     */
    public static final int DEV_MGR_SRV_HFP_CONNECTION_MANAGER_HFP_PROFILE_DISCONNECT_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 182;
    /**
     * Variable to represent device status
     */
    public static final int DEV_MGR_SRV_HFP_CONNECTION_MANAGER_DEVICE_STATUS =
            DEV_MGR_SRV_HEADER_ID_START + 183;
    /**
     * Variable to represent getting audio state
     */
    public static final int DEV_MGR_SRV_HFP_CONNECTION_MANAGER_GET_AUDIO_STATE =
            DEV_MGR_SRV_HEADER_ID_START + 184;
    /**
     * Variable to represent getting audio state return
     */
    public static final int DEV_MGR_SRV_HFP_CONNECTION_MANAGER_GET_AUDIO_STATE_RETURN =
            DEV_MGR_SRV_HEADER_ID_START + 185;
    /**
     * Variable to represent getting audio state exception
     */
    public static final int DEV_MGR_SRV_HFP_CONNECTION_MANAGER_GET_AUDIO_STATE_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 186;
    /**
     * Variable to represent audio connect
     */
    public static final int DEV_MGR_SRV_HFP_CONNECTION_MANAGER_CONNECT_AUDIO =
            DEV_MGR_SRV_HEADER_ID_START + 189;
    /**
     * Variable to represent audio connect return
     */
    public static final int DEV_MGR_SRV_HFP_CONNECTION_MANAGER_CONNECT_AUDIO_RETURN =
            DEV_MGR_SRV_HEADER_ID_START + 190;
    /**
     * Variable to represent audio connect exception
     */
    public static final int DEV_MGR_SRV_HFP_CONNECTION_MANAGER_CONNECT_AUDIO_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 191;
    /**
     * Variable to represent get current agEvents
     */
    public static final int DEV_MGR_SRV_HFP_CONNECTION_MANAGER_GET_CURRENT_AGEVENTS =
            DEV_MGR_SRV_HEADER_ID_START + 194;
    /**
     * Variable to represent get current agEvents return
     */
    public static final int DEV_MGR_SRV_HFP_CONNECTION_MANAGER_GET_CURRENT_AGEVENTS_RETURN =
            DEV_MGR_SRV_HEADER_ID_START + 195;
    /**
     * Variable to represent get current agEvents exception
     */
    public static final int DEV_MGR_SRV_HFP_CONNECTION_MANAGER_GET_CURRENT_AGEVENTS_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 196;
    /**
     * Variable to represent disconnected audio
     */
    public static final int DEV_MGR_SRV_HFP_CONNECTION_MANAGER_DISCONNECT_AUDIO =
            DEV_MGR_SRV_HEADER_ID_START + 199;
    /**
     * Variable to represent disconnected audio return
     */
    public static final int DEV_MGR_SRV_HFP_CONNECTION_MANAGER_DISCONNECT_AUDIO_RETURN =
            DEV_MGR_SRV_HEADER_ID_START + 200;
    /**
     * Variable to represent disconnect audio exception
     */
    public static final int DEV_MGR_SRV_HFP_CONNECTION_MANAGER_DISCONNECT_AUDIO_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 201;
    /**
     * Variable to represent hfp called for get profile proxy
     */
    public static final int DEV_MGR_SRV_HFP_CONNECTION_MANAGER_HFP_CALLED_FOR_GETPROFILE_PROXY =
            DEV_MGR_SRV_HEADER_ID_START + 204;
    /**
     * Variable to represent hfp connection status
     */
    public static final int DEV_MGR_SRV_HFP_CONNECTION_MANAGER_HFP_CONNECTION_STATUS =
            DEV_MGR_SRV_HEADER_ID_START + 206;
    /**
     * Variable to represent unhandled hfp connection state
     */
    public static final int DEV_MGR_SRV_HFP_CONNECTION_MANAGER_UNHANDLED_HFP_CONNECTION_STATE =
            DEV_MGR_SRV_HEADER_ID_START + 207;
    /**
     * Variable to represent device status manager
     */
    public static final int DEV_MGR_SRV_HFP_CONNECTION_MANAGER_UPDATE_CONNECTION_STATE =
            DEV_MGR_SRV_HEADER_ID_START + 208;
    /**
     * Variable to represent name of connected device
     */
    public static final int DEV_MGR_SRV_HFP_CONNECTION_MANAGER_INTIALIZE_CONNECTED_DEVICE =
            DEV_MGR_SRV_HEADER_ID_START + 209;
    /**
     * Variable to represent connected device size
     */
    public static final int DEV_MGR_SRV_HFP_CONNECTION_MANAGER_HFP_PROFILE_CONNECTED_DEVICES =
            DEV_MGR_SRV_HEADER_ID_START + 210;
    /**
     * Variable to represent handle message type
     */
    public static final int DEV_MGR_SRV_HFP_CONNECTION_MANAGER_HANDLE_MESSAGE_TYPE =
            DEV_MGR_SRV_HEADER_ID_START + 212;
    /**
     * Variable to represent unhandled message type
     */
    public static final int DEV_MGR_SRV_HFP_CONNECTION_MANAGER_UNHANDLE_MESSAGE_TYPE =
            DEV_MGR_SRV_HEADER_ID_START + 213;
    /**
     * Variable to represent hfp profile proxy obtained
     */
    public static final int DEV_MGR_SRV_HFP_CONNECTION_MANAGER_HFP_PROFILE_PROXY_OBTAINED =
            DEV_MGR_SRV_HEADER_ID_START + 214;
    /**
     * Variable to represent on receive action
     */
    public static final int DEV_MGR_SRV_HFP_CONNECTION_MANAGER_ONRECEIVE_ACTION =
            DEV_MGR_SRV_HEADER_ID_START + 215;
    /**
     * Variable to represent on receive unhandled event
     */
    public static final int DEV_MGR_SRV_HFP_CONNECTION_MANAGER_ONRECEIVE_UNHANDLED_EVENT =
            DEV_MGR_SRV_HEADER_ID_START + 216;
    /**
     * Variable to represent on receive unhandled intent
     */
    public static final int DEV_MGR_SRV_HFP_CONNECTION_MANAGER_ONRECEIVE_INTENT =
            DEV_MGR_SRV_HEADER_ID_START + 217;
    /**
     * Variable to represent handle audio state
     */
    public static final int DEV_MGR_SRV_HFP_CONNECTION_MANAGER_HANDLE_AUDIO_STATE =
            DEV_MGR_SRV_HEADER_ID_START + 218;
    /**
     * Variable to represent profile proxy
     */
    public static final int DEV_MGR_SRV_MAP_CONNECTION_MANAGER_GET_PROFILE_PROXY =
            DEV_MGR_SRV_HEADER_ID_START + 219;
    /**
     * Variable to represent send message status
     */
    public static final int DEV_MGR_SRV_MAP_CONNECTION_MANAGER_SEND_MESSAGE_STATUS =
            DEV_MGR_SRV_HEADER_ID_START + 221;
    /**
     * Variable to represent send message intent
     */
    public static final int DEV_MGR_SRV_MAP_CONNECTION_MANAGER_SEND_MESSAGE_INTENT =
            DEV_MGR_SRV_HEADER_ID_START + 225;
    /**
     * Variable to represent device name
     */
    public static final int DEV_MGR_SRV_MAP_CONNECTION_MANAGER_DEVICE_NAME =
            DEV_MGR_SRV_HEADER_ID_START + 226;
    /**
     * Variable to represent connected device list size
     */
    public static final int DEV_MGR_SRV_MAP_CONNECTION_MANAGER_CONNECTED_DEVICE_SIZE =
            DEV_MGR_SRV_HEADER_ID_START + 227;
    /**
     * Variable to represent handle amp connection state
     */
    public static final int DEV_MGR_SRV_MAP_CONNECTION_MANAGER_HANDLE_MAP_CONNECTION_STATE =
            DEV_MGR_SRV_HEADER_ID_START + 229;
    /**
     * Variable to represent map profile
     */
    public static final int DEV_MGR_SRV_MAP_CONNECTION_MANAGER_HANDLE_MAP_PROFILE =
            DEV_MGR_SRV_HEADER_ID_START + 230;
    /**
     * Variable to represent unhandled state
     */
    public static final int DEV_MGR_SRV_MAP_CONNECTION_MANAGER_UNHANDLED_STATE =
            DEV_MGR_SRV_HEADER_ID_START + 231;
    /**
     * Variable to represent map profile state
     */
    public static final int DEV_MGR_SRV_MAP_CONNECTION_MANAGER_MAP_PROFILE_STATE =
            DEV_MGR_SRV_HEADER_ID_START + 232;
    /**
     * Variable to represent do in background
     */
    public static final int DEV_MGR_SRV_MAP_CONNECTION_MANAGER_DO_IN_BACKGROUND =
            DEV_MGR_SRV_HEADER_ID_START + 233;
    /**
     * Variable to represent on post execute
     */
    public static final int DEV_MGR_SRV_MAP_CONNECTION_MANAGER_ON_POST_EXECUTE =
            DEV_MGR_SRV_HEADER_ID_START + 234;
    /**
     * Variable to represent sendMessage status
     */
    public static final int DEV_MGR_SRV_MAP_CONNECTION_MANAGER_SEND_MESSAGE_FROM_MAP_STATUS =
            DEV_MGR_SRV_HEADER_ID_START + 235;
    /**
     * Variable to represent send message pending msg list size
     */
    public static final int DEV_MGR_SRV_MAP_CONNECTION_MANAGER_SEND_MESSAGE_PENDING_MSG_LIST =
            DEV_MGR_SRV_HEADER_ID_START + 236;
    /**
     * Variable to represent send message pending msg map size
     */
    public static final int DEV_MGR_SRV_MAP_CONNECTION_MANAGER_SEND_MESSAGE_PENDING_MSG_MAP_SIZE =
            DEV_MGR_SRV_HEADER_ID_START + 237;
    /**
     * Variable to represent send message pending msg list size
     */
    public static final int DEV_MGR_SRV_MAP_CONNECTION_MANAGER_SEND_MESSAGE_PENDING_MSG_LIST_SIZE =
            DEV_MGR_SRV_HEADER_ID_START + 238;
    /**
     * Variable to represent remove message pending
     */
    public static final int DEV_MGR_SRV_MAP_CONNECTION_MANAGER_REMOVE_MESSAGE_PENDING_MSG =
            DEV_MGR_SRV_HEADER_ID_START + 239;
    /**
     * Variable to represent remove message pending device
     */
    public static final int DEV_MGR_SRV_MAP_CONNECTION_MANAGER_REMOVE_MESSAGE_PENDING_DEVICE =
            DEV_MGR_SRV_HEADER_ID_START + 240;
    /**
     * Variable to represent add to pending msg device id
     */
    public static final int DEV_MGR_SRV_MAP_CONNECTION_MANAGER_ADD_TO_PENDING_MESSAGE_DEVICE_ID =
            DEV_MGR_SRV_HEADER_ID_START + 241;
    /**
     * Variable to represent  handle message  type
     */
    public static final int DEV_MGR_SRV_MAP_CONNECTION_MANAGER_HANDLE_MESSAGE_TYPE =
            DEV_MGR_SRV_HEADER_ID_START + 242;
    /**
     * Variable to represent handle message unhandled type
     */
    public static final int DEV_MGR_SRV_MAP_CONNECTION_MANAGER_HANDLE_MESSAGE_UNHANDLED_TYPE =
            DEV_MGR_SRV_HEADER_ID_START + 243;
    /**
     * Variable to represent on service connected
     */
    public static final int DEV_MGR_SRV_MAP_CONNECTION_MANAGER_MAP_PROFILE_ON_SERVICE_CONNECTED =
            DEV_MGR_SRV_HEADER_ID_START + 244;
    /**
     * Variable to represent on receive action
     */
    public static final int DEV_MGR_SRV_MAP_CONNECTION_MANAGER_ONRECEIVE_ACTION =
            DEV_MGR_SRV_HEADER_ID_START + 245;
    /**
     * Variable to represent unhandled event on receive
     */
    public static final int DEV_MGR_SRV_MAP_CONNECTION_MANAGER_ONRECEIVE_UNHANDLED_EVENT =
            DEV_MGR_SRV_HEADER_ID_START + 246;
    /**
     * Variable to represent usb device id
     */
    public static final int DEV_MGR_SRV_CONNECTION_MANAGER_IS_PROJECTION_ENABLED_USB_DEVICE_ID =
            DEV_MGR_SRV_HEADER_ID_START + 253;
    /**
     * Variable to represent request projection usb device id
     */
    public static final int CONNECTION_MANAGER_REQUEST_PROJECTION_DIRECTLY =
            DEV_MGR_SRV_HEADER_ID_START + 254;
    /**
     * Variable to represent capabilities
     */
    public static final int DEV_MGR_SRV_CONNECTION_MANAGER_REQUEST_PROJECTION_CAPABILITIES =
            DEV_MGR_SRV_HEADER_ID_START + 255;
    /**
     * Variable to represent ipod device id
     */
    public static final int DEV_MGR_SRV_CONNECTION_MANAGER_CHECK_FOR_IPOD_DEVICE_ID =
            DEV_MGR_SRV_HEADER_ID_START + 257;
    /**
     * Variable to represent handle projection profile
     */
    public static final int DEV_MGR_SRV_CONNECTION_MANAGER_HANDLE_PROJECTION_PROFILE =
            DEV_MGR_SRV_HEADER_ID_START + 263;
    /**
     * Variable to represent projection not active
     */
    public static final int DEV_MGR_SRV_CONNECTION_MANAGER_PROJECTION_NOT_ACTIVE =
            DEV_MGR_SRV_HEADER_ID_START + 264;
    /**
     * Variable to represent projection  active on same device
     */
    public static final int DEV_MGR_SRV_CONNECTION_MANAGER_PROJECTION_ACTIVE_ON_SAME_DEVICE =
            DEV_MGR_SRV_HEADER_ID_START + 265;
    /**
     * Variable to represent projection  active on another device
     */
    public static final int DEV_MGR_SRV_CONNECTION_MANAGER_PROJECTION_ACTIVE_ON_ANOTHER_DEVICE =
            DEV_MGR_SRV_HEADER_ID_START + 266;
    /**
     * Variable to represent no active call
     */
    public static final int DEV_MGR_SRV_CONNECTION_MANAGER_NO_ACTIVE_CALL =
            DEV_MGR_SRV_HEADER_ID_START + 268;
    /**
     * Variable to represent active call on same device
     */
    public static final int DEV_MGR_SRV_CONNECTION_MANAGER_ACTIVE_CALL_ON_SAME_DEVICE =
            DEV_MGR_SRV_HEADER_ID_START + 269;
    /**
     * Variable to represent active call on another device
     */
    public static final int DEV_MGR_SRV_CONNECTION_MANAGER_ACTIVE_CALL_ON_ANOTHER_DEVICE =
            DEV_MGR_SRV_HEADER_ID_START + 270;
    /**
     * Variable to represent active call on new device
     */
    public static final int DEV_MGR_SRV_CONNECTION_MANAGER_ACTIVE_CALL_ON_NEW_DEVICE =
            DEV_MGR_SRV_HEADER_ID_START + 271;
    /**
     * Variable to represent call data list size
     */
    public static final int DEV_MGR_SRV_CONNECTION_MANAGER_CALL_DATA_LIST_SIZE =
            DEV_MGR_SRV_HEADER_ID_START + 272;
    /**
     * Variable to represent call available device
     */
    public static final int DEV_MGR_SRV_CONNECTION_MANAGER_CALL_AVAILABLE_DEVICE =
            DEV_MGR_SRV_HEADER_ID_START + 273;
    /**
     * Variable to represent usb detach device id
     */
    public static final int DEV_MGR_SRV_CONNECTION_MANAGER_ON_USB_DETACH_DEVICE_ID =
            DEV_MGR_SRV_HEADER_ID_START + 274;
    /**
     * Variable to represent check contain status
     */
    public static final int DEV_MGR_SRV_CONNECTION_MANAGER_CHECK_CONTAINS =
            DEV_MGR_SRV_HEADER_ID_START + 276;
    /**
     * Variable to represent prepare projection profile
     */
    public static final int DEV_MGR_SRV_CONNECTION_MANAGER_PREPARE_PROJECTION_PROFILE =
            DEV_MGR_SRV_HEADER_ID_START + 277;
    /**
     * Variable to represent no receivers found
     */
    public static final int DEV_MGR_SRV_CONNECTION_MANAGER_NO_RCEIVERS_FOUND =
            DEV_MGR_SRV_HEADER_ID_START + 279;

    /**
     * Variable to represent no receivers found
     */
    public static final int DEV_MGR_SRV_CHECK_AND_NOTIFY_CONNECTION_LOST =
            DEV_MGR_SRV_HEADER_ID_START + 282;
    /**
     * Variable to represent map profile connect exception
     */
    public static final int DEV_MGR_SRV_MAP_CONNECTION_MANAGER_MAP_PROFILE_CONNECT_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 280;
    /**
     * Variable to represent map profile disconnect exception
     */
    public static final int DEV_MGR_SRV_MAP_CONNECTION_MANAGER_MAP_PROFILE_DISCONNECT_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 281;

    public static final int CONNECTION_POLICY_MANAGER_PROJCTIONMODE_ACTIVE_CAPABILITY_CHANGE =
            DEV_MGR_SRV_HEADER_ID_START + 283;

    public static final int CONNECTION_MANAGER_SERVICE_CALL_BACK_NORMAL_PROJECTION_ON_FINISH_STATUS
            = DEV_MGR_SRV_HEADER_ID_START + 284;

    public static final int CONNECTION_MANAGER_SERVICE_CALL_BACK_NORMAL_PROJECTION_ON_FINISH_DEVICE_ID
            = DEV_MGR_SRV_HEADER_ID_START + 285;

    public static final int CONNECTION_MANAGER_SERVICE_CALL_BACK_CLICKED_PROJECTION_ON_FINISH_STATUS
            = DEV_MGR_SRV_HEADER_ID_START + 286;

    public static final int CONNECTION_MANAGER_SERVICE_CALL_BACK_CLICKED_PROJECTION_ON_FINISH_DEVICE_ID
            = DEV_MGR_SRV_HEADER_ID_START + 287;

    public static final int CONNECTION_POLICY_MANAGER_CHECK_IS_INTERMEDIATE_STATUS
            = DEV_MGR_SRV_HEADER_ID_START + 288;

    public static final int CONNECTION_POLICY_MANAGER_CHECK_IS_PROJECTION_REQUEST_ONGOING
            = DEV_MGR_SRV_HEADER_ID_START + 289;

    public static final int CONNECTION_POLICY_MANAGER_HANDLE_REQUEST_PROJECTION_CALLBACK_STATUS
            = DEV_MGR_SRV_HEADER_ID_START + 290;

    public static final int BT_PROFILE_QUEUE_HANDLER_REMOVE_DEVICE_FROM_MAP_CONNECTION_MANAGER_ID
            = DEV_MGR_SRV_HEADER_ID_START + 293;


    /**
     * Variable to represent close Database connection.
     */
    public static final int DEV_MGR_SRV_DEVICE_USER_DB_CLOSE_DB =
            DEV_MGR_SRV_HEADER_ID_START + 500;

    /**
     * Variable to represent addDevice name.
     */
    public static final int DEV_MGR_SRV_DEVICE_ADD_DEVICE_NAME =
            DEV_MGR_SRV_HEADER_ID_START + 501;

    /**
     * Variable to represent bindService method exception.
     */
    public static final int DEV_MGR_SRV_DEVICE_BIND_SERVICE_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 502;

    /**
     * Variable to represent getCurrentCallList remote exception.
     */
    public static final int DEV_MGR_SRV_DEVICE_GET_CURRENT_CALLS_REMOTE_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 503;

    /**
     * Variable to represent getMarketType remote exception.
     */
    public static final int DEV_MGR_SRV_DEVICE_MARKET_TYPE_REMOTE_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 504;

    /**
     * Variable to represent Call list size.
     */
    public static final int DEV_MGR_SRV_DEVICE_CALL_LIST_SIZE =
            DEV_MGR_SRV_HEADER_ID_START + 505;


    /**
     * Variable to represent onServiceConnected remote exception.
     */
    public static final int DEV_MGR_SRV_DEVICE_ON_SERVICE_REMOTE_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 506;


    /**
     * Variable to represent BroadcastReceiver invalid action.
     */
    public static final int CONNECTION_POLICY_MANAGER_BROADCAST_INVALID_ACTION =
            DEV_MGR_SRV_HEADER_ID_START + 508;

    /**
     * Variable to represent BroadcastReceiver onReceiveBtState
     */
    public static final int CONNECTION_POLICY_MANAGER_BROADCAST_ON_RECEIVE_BT_STATE =
            DEV_MGR_SRV_HEADER_ID_START + 509;

    /**
     * Variable to represent BroadcastReceiver bluetoothState
     */
    public static final int CONNECTION_POLICY_MANAGER_DEVICE_BROADCAST_ON_RECEIVE_BLUETOOTH_STATE =
            DEV_MGR_SRV_HEADER_ID_START + 510;

    /**
     * Variable to represent extraPairingVariant.
     */
    public static final int CONNECTION_POLICY_MANAGER_DEVICE_EXTRA_PAIRING_VARIANT =
            DEV_MGR_SRV_HEADER_ID_START + 514;

    /**
     * Variable to represent favoriteList size.
     */
    public static final int CONNECTION_POLICY_MANAGER_DEVICE_FAVOURITE_LIST_SIZE =
            DEV_MGR_SRV_HEADER_ID_START + 515;

    /**
     * Variable to represent favoriteList null.
     */
    public static final int CONNECTION_POLICY_MANAGER_DEVICE_FAVOURITE_LIST_NULL =
            DEV_MGR_SRV_HEADER_ID_START + 516;

    /**
     * Variable to represent favoriteList null.
     */
    public static final int CONNECTION_POLICY_MANAGER_DEVICE_FAVOURITE_LIST_DELETION =
            DEV_MGR_SRV_HEADER_ID_START + 517;

    /**
     * Variable to represent onServiceConnected JSONException.
     */
    public static final int CONNECTION_POLICY_MANAGER_DEVICE_ON_SERVICE_JSON_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 518;

    /**
     * Variable to represent mIgnitionId.
     */
    public static final int CONNECTION_POLICY_MANAGER_DEVICE_IGNITION_ID =
            DEV_MGR_SRV_HEADER_ID_START + 519;

    /**
     * Variable to represent initialisePairedDeviceList deviceId.
     */
    public static final int CONNECTION_POLICY_MANAGER_DEVICE_PAIRED_DEVICE_LIST_DEVICE_ID =
            DEV_MGR_SRV_HEADER_ID_START + 523;

    /**
     * Variable to represent initialisePairedDeviceList deviceName.
     */
    public static final int CONNECTION_POLICY_MANAGER_DEVICE_PAIRED_DEVICE_LIST_DEVICE_NAME =
            DEV_MGR_SRV_HEADER_ID_START + 524;

    /**
     * Variable to represent getDeviceInfoFromDb deviceName.
     */
    public static final int CONNECTION_POLICY_MANAGER_DEVICE_GET_DEVICE_FROM_DB_DEVICE_NAME =
            DEV_MGR_SRV_HEADER_ID_START + 525;

    /**
     * Variable to represent getDeviceInfoFromDb deviceId.
     */
    public static final int CONNECTION_POLICY_MANAGER_DEVICE_GET_DEVICE_FROM_DB_DEVICE_ID =
            DEV_MGR_SRV_HEADER_ID_START + 526;

    /**
     * Variable to represent onProfileStatusChanged deviceId.
     */
    public static final int CONNECTION_POLICY_MANAGER_DEVICE_ON_PROFILE_STATUS_CHANGED_DEVICE_ID =
            DEV_MGR_SRV_HEADER_ID_START + 527;

    /**
     * Variable to represent onProfileStatusChanged invalid profile.
     */
    public static final int CONNECTION_POLICY_MANAGER_DEVICE_ON_PROFILE_STATUS_CHANGED_INVALID_PROFILE =
            DEV_MGR_SRV_HEADER_ID_START + 530;

    /**
     * Variable to represent startAutoConnectionTimer excluded list.
     */
    public static final int CONNECTION_POLICY_MANAGER_DEVICE_START_AUTO_CONNECTION_TIMER_EXCLUDED_LIST =
            DEV_MGR_SRV_HEADER_ID_START + 539;


    /**
     * Variable to represent isIntermediateProcessInProgress.
     */
    public static final int CONNECTION_POLICY_MANAGER_DEVICE_START_IS_INTERMEDIATE_PROCESS =
            DEV_MGR_SRV_HEADER_ID_START + 540;

    /**
     * Variable to represent isDeviceInDb in Device id.
     */
    public static final int CONNECTION_POLICY_MANAGER_DEVICE_START_IS_DEVICE_IN_DB_DEVICE_ID =
            DEV_MGR_SRV_HEADER_ID_START + 542;

    /**
     * Variable to represent isDeviceInDb.
     */
    public static final int CONNECTION_POLICY_MANAGER_DEVICE_START_IS_DEVICE_IN_DB =
            DEV_MGR_SRV_HEADER_ID_START + 543;

    /**
     * Variable to represent actionBluetoothDeviceFound device Name.
     */
    public static final int CONNECTION_POLICY_MANAGER_DEVICE_START_ACTION_DEVICE_FOUND_DEVICE_NAME =
            DEV_MGR_SRV_HEADER_ID_START + 544;


    /**
     * Variable to represent mBluetoothFoundDeviceList.
     */
    public static final int CONNECTION_POLICY_MANAGER_DEVICE_START_BLUETOOTH_DEVICE_LIST =
            DEV_MGR_SRV_HEADER_ID_START + 545;

    /**
     * Variable to represent addUsbDeviceToDb device Name.
     */
    public static final int CONNECTION_POLICY_MANAGER_DEVICE_START_NOTIFY_PROFILE_STATUS_DEVICE_ID =
            DEV_MGR_SRV_HEADER_ID_START + 546;
    /**
     * Variable to represent addUsbDeviceToDb device Name.
     */
    public static final int CONNECTION_POLICY_MANAGER_DEVICE_START_ADD_DEVICE_TO_DB_DEVICE_ADDRESS =
            DEV_MGR_SRV_HEADER_ID_START + 547;


    /**
     * Variable to represent onPhoneProfileStatusChanged enable Status.
     */
    public static final int CONNECTION_POLICY_MANAGER_DEVICE_START_ON_PROFILE_STATUS_CHANGED_ENABLE_STATUS =
            DEV_MGR_SRV_HEADER_ID_START + 549;

    /**
     * Variable to represent onPhoneProfileStatusChanged Charge only mode.
     */
    public static final int DEV_MGR_SRV_DEVICE_START_ON_PROFILE_STATUS_CHANGED_CHARGE_ONLY =
            DEV_MGR_SRV_HEADER_ID_START + 550;


    /**
     * Variable to represent onBtsaProfileStatusChanged enable Status.
     */

    public static final int CONNECTION_POLICY_MANAGER_ON_BTSA_STATUS_CHANGED_ENABLE_STATUS =
            DEV_MGR_SRV_HEADER_ID_START + 553;

    /**
     * Variable to represent onBtsaProfileStatusChanged Charge only mode.
     */
    public static final int CONNECTION_POLICY_MANAGER_ON_BTSA_STATUS_CHANGED_CHARGE_ONLY =

            DEV_MGR_SRV_HEADER_ID_START + 554;


    /**
     * Variable to represent onProjectionProfileStatusChanged Profile.
     */
    public static final int CONNECTION_POLICY_MANAGER_ON_PROJECTION_PROFILE_STATUS_CHANGED_PROFILE =
            DEV_MGR_SRV_HEADER_ID_START + 556;

    /**
     * Variable to represent onProjectionProfileStatusChanged status.
     */
    public static final int CONNECTION_POLICY_MANAGER_ON_PROJECTION_PROFILE_STATUS_CHANGED_STATUS =

            DEV_MGR_SRV_HEADER_ID_START + 557;

    /**
     * Variable to represent onProjectionProfileStatusChanged device ID.
     */

    public static final int CONNECTION_POLICY_MANAGER_START_ON_PROJECTION_PROFILE_STATUS_CHANGED_DEVICE_ID =
            DEV_MGR_SRV_HEADER_ID_START + 558;

    /**
     * Variable to represent getProjectionProfileType Invalid profile.
     */
    public static final int CONNECTION_POLICY_MANAGER_ON_PROJECTION_PROFILE_TYPE_INVALID_PROFILE =
            DEV_MGR_SRV_HEADER_ID_START + 559;

    /**
     * Variable to represent getProfileTypeId profileTypeId.
     */
    public static final int CONNECTION_POLICY_MANAGER_PROFILE_TYPE_ID =
            DEV_MGR_SRV_HEADER_ID_START + 560;

    /**
     * Variable to represent getProfileTypeId profileType.
     */
    public static final int CONNECTION_POLICY_MANAGER_PROFILE_TYPE =
            DEV_MGR_SRV_HEADER_ID_START + 561;

    /**
     * Variable to represent validateConnectionChange profileType.
     */
    public static final int CONNECTION_POLICY_MANAGER_VALIDATE_CONNECTION_CHANGE =
            DEV_MGR_SRV_HEADER_ID_START + 562;

    /**
     * Variable to represent validateConnectionChange invalid case.
     */
    public static final int CONNECTION_POLICY_MANAGER_VALIDATE_CONNECTION_CHANGE_INVALID_CASE =
            DEV_MGR_SRV_HEADER_ID_START + 565;

    /**
     * Variable to represent processProfileFromMap device id.
     */
    public static final int CONNECTION_POLICY_MANAGER_VALIDATE_CONNECTION_CHANGE_STATUS =
            DEV_MGR_SRV_HEADER_ID_START + 566;

    /**
     * Variable to represent processProfileFromMap device id.
     */
    public static final int CONNECTION_POLICY_MANAGER_PROCESS_PROFILE_FROM_MAP_DEVICE_ID =
            DEV_MGR_SRV_HEADER_ID_START + 567;

    /**
     * Variable to represent processProfileFromMap finalStatus.
     */
    public static final int CONNECTION_POLICY_MANAGER_PROCESS_PROFILE_FROM_MAP_FINAL_STATUS =
            DEV_MGR_SRV_HEADER_ID_START + 568;

    /**
     * Variable to represent processProfileFromMap profileType.
     */
    public static final int CONNECTION_POLICY_MANAGER_PROCESS_PROFILE_FROM_MAP_PROFILE_TYPE =
            DEV_MGR_SRV_HEADER_ID_START + 569;

    /**
     * Variable to represent processProfileFromMap Projection type.
     */
    public static final int CONNECTION_POLICY_MANAGER_PROCESS_PROFILE_FROM_MAP_PROJECTION_TYPE =
            DEV_MGR_SRV_HEADER_ID_START + 570;

    /**
     * Variable to represent processProfileFromMap HFP profileType.
     */
    public static final int CONNECTION_POLICY_MANAGER_PROCESS_PROFILE_FROM_MAP_PROFILE_TYPE_HFP =
            DEV_MGR_SRV_HEADER_ID_START + 571;

    /**
     * Variable to represent processProfileFromMap PBAP profileType.
     */
    public static final int CONNECTION_POLICY_MANAGER_PROCESS_PROFILE_FROM_MAP_PROFILE_TYPE_PBAP =
            DEV_MGR_SRV_HEADER_ID_START + 572;

    /**
     * Variable to represent processProfileFromMap MAP profileType.
     */
    public static final int CONNECTION_POLICY_MANAGER_PROCESS_PROFILE_FROM_MAP_PROFILE_TYPE_MAP =
            DEV_MGR_SRV_HEADER_ID_START + 573;

    /**
     * Variable to represent processProfileFromMap AVRCP profileType.
     */
    public static final int CONNECTION_POLICY_MANAGER_PROCESS_PROFILE_FROM_MAP_PROFILE_TYPE_A2DP =
            DEV_MGR_SRV_HEADER_ID_START + 574;
    /**
     * Variable to represent processProfileFromMap AVRCP profileType.
     */
    public static final int CONNECTION_POLICY_MANAGER_PROCESS_PROFILE_FROM_MAP_PROFILE_TYPE_AVRCP =
            DEV_MGR_SRV_HEADER_ID_START + 575;

    /**
     * Variable to represent processProfileTypeAvrcp profile connected.
     */
    public static final int CONNECTION_POLICY_MANAGER_PROCESS_PROFILE_PROFILE_TYPE_AVRCP_CONNECTED =

            DEV_MGR_SRV_HEADER_ID_START + 576;

    /**
     * Variable to represent processProfileTypeAvrcp profile disconnected.
     */
    public static final int CONNECTION_POLICY_MANAGER_PROCESS_PROFILE_PROFILE_TYPE_AVRCP_DISCONNECTED =
            DEV_MGR_SRV_HEADER_ID_START + 577;

    /**
     * Variable to represent processProfileTypeA2dp profile connected.
     */
    public static final int CONNECTION_POLICY_MANAGER_PROCESS_PROFILE_PROFILE_TYPE_A2DP_CONNECTED =
            DEV_MGR_SRV_HEADER_ID_START + 578;

    /**
     * Variable to represent processProfileTypeMap profile connected.
     */
    public static final int CONNECTION_POLICY_MANAGER_PROCESS_PROFILE_PROFILE_TYPE_A2DP_DISCONNECTED =
            DEV_MGR_SRV_HEADER_ID_START + 579;


    /**
     * Variable to represent processProfileTypeMap profile connected.
     */

    public static final int CONNECTION_POLICY_MANAGER_PROCESS_PROFILE_PROFILE_TYPE_MAP_CONNECTED =
            DEV_MGR_SRV_HEADER_ID_START + 580;

    /**
     * Variable to represent processProfileTypeMap profile disconnected.
     */
    public static final int CONNECTION_POLICY_MANAGER_PROCESS_PROFILE_PROFILE_TYPE_MAP_DISCONNECTED =
            DEV_MGR_SRV_HEADER_ID_START + 581;

    /**
     * Variable to represent processProfileType PBAP profile connected.
     */
    public static final int CONNECTION_POLICY_MANAGER_PROCESS_PROFILE_PROFILE_TYPE_PBAP_CONNECTED =
            DEV_MGR_SRV_HEADER_ID_START + 582;

    /**
     * Variable to represent processProfileType PBAP profile disconnected.
     */
    public static final int CONNECTION_POLICY_MANAGER_PROCESS_PROFILE_PROFILE_TYPE_PBAP_DISCONNECTED =
            DEV_MGR_SRV_HEADER_ID_START + 583;

    /**
     * Variable to represent processProjectionProfileTypes number format exception.
     */
    public static final int CN_POLCY_MANGR_PROJTON_PROFILE_PROFILE_TYPE_NUM_FORMAT_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 584;

    /**
     * Variable to represent processProfileType HFP profile connected.
     */
    public static final int CONNECTION_POLICY_MANAGER_PROJECTION_PROFILE_PROFILE_TYPE_DEVICE_ID =
            DEV_MGR_SRV_HEADER_ID_START + 585;


    /**
     * Variable to represent processProfileType HFP profile connected.
     */
    public static final int CONNECTION_POLICY_MANAGER_PROCESS_PROFILE_PROFILE_TYPE_HFP_CONNECTED =
            DEV_MGR_SRV_HEADER_ID_START + 586;

    /**
     * Variable to represent performChangeProfileConnectionState device id.
     */
    public static final int CONNECTION_POLICY_MANAGER_PROCESS_PROFILE_PROFILE_TYPE_HFP_DISCONNECTED =
            DEV_MGR_SRV_HEADER_ID_START + 587;


    /**
     * Variable to represent performChangeProfileConnectionState device id.
     */
    public static final int CONNECTION_POLICY_MANAGER_PERFORM_CHANGE_PROFILE_CONNECTION_STATE_DEVICEID =
            DEV_MGR_SRV_HEADER_ID_START + 588;


    /**
     * Variable to represent performChangeProfileConnectionState invalid function state.
     */
    public static final int CONNECTION_POLICY_MANAGER_PERFORM_CHANGE_CONNECTION_STATE_INVALID_FUNCTION_STATE =
            DEV_MGR_SRV_HEADER_ID_START + 591;

    /**
     * Variable to represent handleProjectionStop unknown profile.
     */
    public static final int CONNECTION_POLICY_MANAGER_HANDLE_PROJECTION_STOP_UNKNOWN_PROFILE =
            DEV_MGR_SRV_HEADER_ID_START + 592;

    /**
     * Variable to represent handleProjectionStop deviceID.
     */
    public static final int CONNECTION_POLICY_MANAGER_HANDLE_PROJECTION_STOP_DEVICE_ID =
            DEV_MGR_SRV_HEADER_ID_START + 593;

    /**
     * Variable to represent handleProjectionStop  profile type.
     */
    public static final int CONNECTION_POLICY_MANAGER_HANDLE_PROJECTION_STOP_PROFILE_TYPE =
            DEV_MGR_SRV_HEADER_ID_START + 594;

    /**
     * Variable to represent handleProjectionStart deviceID.
     */
    public static final int CONNECTION_POLICY_MANAGER_HANDLE_PROJECTION_START_DEVICE_ID =
            DEV_MGR_SRV_HEADER_ID_START + 595;

    /**
     * Variable to represent handleProjectionStart  function type.
     */
    public static final int CONNECTION_POLICY_MANAGER_HANDLE_PROJECTION_START_FUNCTION_TYPE =
            DEV_MGR_SRV_HEADER_ID_START + 596;

    /**
     * Variable to represent handleProjectionStart  function state.
     */
    public static final int CONNECTION_POLICY_MANAGER_HANDLE_PROJECTION_START_FUNCTION_STATE =
            DEV_MGR_SRV_HEADER_ID_START + 597;

    /**
     * Variable to represent handleProjectionStart  DeviceData.
     */
    public static final int CONNECTION_POLICY_MANAGER_HANDLE_PROJECTION_START_DEVICE_DATA =
            DEV_MGR_SRV_HEADER_ID_START + 598;


    /**
     * Variable to represent handleProjectionConnections deviceID.
     */
    public static final int CONNECTION_POLICY_MANAGER_HANDLE_PROJECTION_CONNECTIONS_DEVICE_ID =
            DEV_MGR_SRV_HEADER_ID_START + 599;

    /**
     * Variable to represent changePhoneProfileStatus Invalid function state.
     */
    public static final int CONNECTION_POLICY_MANAGER_CHANGE_PROFILE_STATUS_INVALID =
            DEV_MGR_SRV_HEADER_ID_START + 600;

    /**
     * Variable to represent stopActiveProjection device id.
     */
    public static final int CPM_STOP_ACTIVE_PROJECTION_PARAMS =
            DEV_MGR_SRV_HEADER_ID_START + 601;

    /**
     * Variable to represent stopActiveProjection no active projection.
     */
    public static final int CONNECTION_POLICY_MANAGER_CHANGE_STOP_ACTIVE_PROJECTION_NO_ACTIVE_PROJECTION =
            DEV_MGR_SRV_HEADER_ID_START + 605;

    /**
     * Variable to represent changeMediaProfileStatus Invalid function state.
     */
    public static final int CONNECTION_POLICY_MANAGER_CHANGE_MEDIA_PROFILE_STATUS_INVALID_FN_STATE =
            DEV_MGR_SRV_HEADER_ID_START + 606;

    /**
     * Variable to represent changeProjectionProfileStatus deviceId
     */
    public static final int CONNECTION_POLICY_MANAGER_CHANGE_PROJECTION_PROFILE_STATUS_DEVICE_ID =
            DEV_MGR_SRV_HEADER_ID_START + 607;

    /**
     * Variable to represent changeProjectionProfileStatus Invalid function state.
     */
    public static final int CONNECTION_POLICY_MANAGER_CHANGE_PROJECTION_PROFILE_STATUS_INVALID_FN_STATE =
            DEV_MGR_SRV_HEADER_ID_START + 610;

    /**
     * Variable to represent getAudioState deviceId
     */
    public static final int CONNECTION_POLICY_MANAGER_GET_AUDIO_STATE_DEVICE_ID =
            DEV_MGR_SRV_HEADER_ID_START + 611;

    /**
     * Variable to represent getAudioState state
     */
    public static final int CONNECTION_POLICY_MANAGER_GET_AUDIO_STATE_STATE =
            DEV_MGR_SRV_HEADER_ID_START + 612;

    /**
     * Variable to represent disconnectAudio deviceId
     */
    public static final int CONNECTION_POLICY_MANAGER_DISCONNECT_AUDIO_DEVICE_ID =
            DEV_MGR_SRV_HEADER_ID_START + 613;

    /**
     * Variable to represent disconnectAudio rect
     */
    public static final int CONNECTION_POLICY_MANAGER_DISCONNECT_AUDIO_RECT =
            DEV_MGR_SRV_HEADER_ID_START + 614;

    /**
     * Variable to represent connectAudio deviceId
     */
    public static final int CONNECTION_POLICY_MANAGER_CONNECT_AUDIO_DEVICE_ID =
            DEV_MGR_SRV_HEADER_ID_START + 615;

    /**
     * Variable to represent connectAudio rect
     */
    public static final int CONNECTION_POLICY_MANAGER_CONNECT_AUDIO_RECT =
            DEV_MGR_SRV_HEADER_ID_START + 616;

    /**
     * Variable to represent setScanMode enable
     */
    public static final int CONNECTION_POLICY_MANAGER_SET_SCAN_MODE_ENABLE =
            DEV_MGR_SRV_HEADER_ID_START + 617;

    /**
     * Variable to represent setScanMode status
     */
    public static final int CONNECTION_POLICY_MANAGER_SET_SCAN_MODE_STATUS =
            DEV_MGR_SRV_HEADER_ID_START + 618;

    /**
     * Variable to represent setScanMode UnsupportedOperationException
     */
    public static final int CONNECTION_POLICY_MANAGER_SET_SCAN_MODE_UNSUPPROT_PERATION_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 619;

    /**
     * Variable to represent HashMap Paired device list size
     */
    public static final int CONNECTION_POLICY_MANAGER_HASH_MAP_PAIRED_DEVICE_LIST_SIZE =
            DEV_MGR_SRV_HEADER_ID_START + 620;

    /**
     * Variable to represent enableScanMode mIsScanMode
     */
    public static final int CONNECTION_POLICY_MANAGER_ENABLE_SCAN_MODE_IS_SCANMODE =
            DEV_MGR_SRV_HEADER_ID_START + 621;

    /**
     * Variable to represent broadCastProjectionCallbacks broadcast count
     */
    public static final int CONNECTION_POLICY_MANAGER_BROADCAST_PROJECTION_CALLBACKS_BROADCAST_COUNT =
            DEV_MGR_SRV_HEADER_ID_START + 622;


    /**
     * Variable to represent broadCastProjectionCallbacks notificationType
     */
    public static final int CONNECTION_POLICY_MANAGER_BROADCAST_PROJECTION_CALLBACKS_NOTIFICATION_TYPE =
            DEV_MGR_SRV_HEADER_ID_START + 624;

    /**
     * Variable to represent broadCastProjectionCallbacks unhandled broadCastCallbacks
     */
    public static final int CONNECTION_POLICY_MANAGER_BROADCAST_PROJECTION_CALLBACKS_UNHANDLED =
            DEV_MGR_SRV_HEADER_ID_START + 625;

    /**
     * Variable to represent broadCastProjectionCallbacks remoteException
     */
    public static final int CONNECTION_POLICY_MANAGER_BROADCAST_PROJECTION_CALLBACKS_REMOTE_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 626;

    /**
     * Variable to represent broadCastCallbacks broadcast count
     */
    public static final int CONNECTION_POLICY_MANAGER_BROADCAST_CALLBACKS_BROADCAST_COUNT =
            DEV_MGR_SRV_HEADER_ID_START + 627;

    /**
     * Variable to represent broadCastCallbacks notificationType
     */
    public static final int CONNECTION_POLICY_MANAGER_BROADCAST_CALLBACKS_NOTIFICATION_TYPE =
            DEV_MGR_SRV_HEADER_ID_START + 628;

    /**
     * Variable to represent broadCastCallbacks unhandled broadCastCallbacks
     */
    public static final int CONNECTION_POLICY_MANAGER_BROADCAST_CALLBACKS_UNHANDLED =
            DEV_MGR_SRV_HEADER_ID_START + 629;

    /**
     * Variable to represent broadCastCallbacks remoteException
     */
    public static final int CONNECTION_POLICY_MANAGER_BROADCAST_CALLBACKS_REMOTE_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 630;

    /**
     * Variable to represent broadCastMediaCallbacks broadcast count
     */
    public static final int CONNECTION_POLICY_MANAGER_BROADCAST_MEDIA_CALLBACKS_BROADCAST_COUNT =
            DEV_MGR_SRV_HEADER_ID_START + 631;

    /**
     * Variable to represent broadCastMediaCallbacks notificationType
     */
    public static final int CONNECTION_POLICY_MANAGER_BROADCAST_MEDIA_CALLBACKS_NOTIFICATION_TYPE =
            DEV_MGR_SRV_HEADER_ID_START + 632;

    /**
     * Variable to represent broadCastMediaCallbacks unhandled broadCastCallbacks
     */
    public static final int CONNECTION_POLICY_MANAGER_BROADCAST_MEDIA_CALLBACKS_UNHANDLED =
            DEV_MGR_SRV_HEADER_ID_START + 633;

    /**
     * Variable to represent broadCastMediaCallbacks remoteException
     */
    public static final int CONNECTION_POLICY_MANAGER_BROADCAST_MEDIA_CALLBACKS_REMOTE_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 634;

    /**
     * Variable to represent broadCastVehicleCallbacks broadcast count
     */
    public static final int CONNECTION_POLICY_MANAGER_BROADCAST_VEHICLE_CALLBACKS_BROADCAST_COUNT =
            DEV_MGR_SRV_HEADER_ID_START + 635;

    /**
     * Variable to represent broadCastVehicleCallbacks notificationType
     */
    public static final int CONNECTION_POLICY_MANAGER_BROADCAST_VEHICLE_CALLBACKS_NOTIFICATION_TYPE =
            DEV_MGR_SRV_HEADER_ID_START + 636;

    /**
     * Variable to represent broadCastVehicleCallbacks unhandled broadCastCallbacks
     */
    public static final int CONNECTION_POLICY_MANAGER_BROADCAST_VEHICLE_CALLBACKS_UNHANDLED =
            DEV_MGR_SRV_HEADER_ID_START + 637;

    /**
     * Variable to represent broadCastVehicleCallbacks remoteException
     */
    public static final int CONNECTION_POLICY_MANAGER_BROADCAST_VEHICLE_CALLBACKS_REMOTE_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 638;

    /**
     * Variable to represent  performStartProjection projectionConnectionStatus
     */
    public static final int CONNECTION_POLICY_MANAGER_PERFORM_START_PROJECTION_CONN_STATUS =
            DEV_MGR_SRV_HEADER_ID_START + 639;

    /**
     * Variable to represent  performStartProjection profileType
     */
    public static final int CONNECTION_POLICY_MANAGER_PERFORM_START_PROJECTION_PROFILE_TYPE =
            DEV_MGR_SRV_HEADER_ID_START + 640;

    /**
     * Variable to represent  performStopProjection profileType
     */
    public static final int CONNECTION_POLICY_MANAGER_PERFORM_STOP_PROJECTION_PROFILE_TYPE =
            DEV_MGR_SRV_HEADER_ID_START + 641;


    /**
     * Variable to represent  setBluetoothOobInfo name
     */
    public static final int CONNECTION_POLICY_MANAGER_SET_BT_INFO_NAME =
            DEV_MGR_SRV_HEADER_ID_START + 643;

    /**
     * Variable to represent  setBluetoothOobInfo linkKey
     */
    public static final int CONNECTION_POLICY_MANAGER_SET_BT_INFO_LINK_KEY =
            DEV_MGR_SRV_HEADER_ID_START + 644;

    /**
     * Variable to represent  setBluetoothOobInfo mac
     */
    public static final int CONNECTION_POLICY_MANAGER_SET_BT_INFO_MAC =
            DEV_MGR_SRV_HEADER_ID_START + 645;

    /**
     * Variable to represent  setBluetoothOobInfo linkKeyType
     */
    public static final int CONNECTION_POLICY_MANAGER_SET_BT_INFO_LINK_KEY_TYPE =
            DEV_MGR_SRV_HEADER_ID_START + 646;

    /**
     * Variable to represent  getPairedDeviceList sPairedDeviceListMap size
     */
    public static final int CONNECTION_POLICY_MANAGER_GET_PAIRED_DEVICE_LIST_MAP_SIZE =
            DEV_MGR_SRV_HEADER_ID_START + 647;


    /**
     * Variable to represent  onProjectionSwitchPopupYesPressed profile
     */
    public static final int CONNECTION_POLICY_MANAGER_PROJ_SWITCH_POPUP_YES_PROFILE =
            DEV_MGR_SRV_HEADER_ID_START + 651;

    /**
     * Variable to represent  getAvailableWiredProjectionDevices wiredProjectionDevices size
     */
    public static final int CONNECTION_POLICY_MANAGER_GET_AVAILABLE_WIRED_PROJECTION_DEVICES_SIZE =
            DEV_MGR_SRV_HEADER_ID_START + 652;


    /**
     * Variable to represent  getAvailableWirelessProjectionDevices wirelessDevices size
     */
    public static final int CONNECTION_POLICY_MANAGER_GET_AVAILABLE_WIRELESS_PROJECTION_DEVICES_SIZE =
            DEV_MGR_SRV_HEADER_ID_START + 653;


    /**
     * Variable to represent BtProfileQueueHandler  processMapOnStatusChange function device id
     */
    public static final int BT_PROFILE_QUEUE_HANDLER_PROCESS_MAP_STATUS_CHANGE_DEVICE_ID =
            DEV_MGR_SRV_HEADER_ID_START + 660;

    /**
     * Variable to represent BtProfileQueueHandler  processMapOnStatusChange function profileName
     */
    public static final int BT_PROFILE_QUEUE_HANDLER_PROCESS_MAP_STATUS_CHANGE_PROFILE_NAME =
            DEV_MGR_SRV_HEADER_ID_START + 661;

    /**
     * Variable to represent BtProfileQueueHandler  processMapOnStatusChange maximum profile connected
     */
    public static final int BT_PROFILE_QUEUE_HANDLER_PROCESS_MAP_STATUS_CHANGE_CONNECTED_MAX_PROFILE =
            DEV_MGR_SRV_HEADER_ID_START + 662;

    /**
     * Variable to represent BtProfileQueueHandler  processPendingItemsFromQueue deviceId
     */
    public static final int BT_PROFILE_QUEUE_HANDLER_PROCESS_PENDING_ITEM_FRM_QUEUE =
            DEV_MGR_SRV_HEADER_ID_START + 663;

    /**
     * Variable to represent BtProfileQueueHandler  processPendingItemsFromQueue PendingItemsMap size
     */
    public static final int BT_PROFILE_QUEUE_HANDLER_PROCESS_PENDING_ITEM_FRM_QUEUE_PENDING_MAP_LIST =
            DEV_MGR_SRV_HEADER_ID_START + 666;


    /**
     * Variable to represent BtProfileQueueHandler  processPendingItemsFromQueue PendingActionsList size
     */
    public static final int BT_PROFILE_QUEUE_HANDLER_PROCESS_PENDING_ITEM_FRM_QUEUE_PENDING_ACTION_LIST =
            DEV_MGR_SRV_HEADER_ID_START + 667;


    /**
     * Variable to represent BtProfileQueueHandler  processPendingItemsFromQueue mConnectionProgress
     */
    public static final int BT_PROFILE_QUEUE_HANDLER_PROCESS_PENDING_ITEM_FRM_QUEUE_PENDING_CONN_PROGRESS =
            DEV_MGR_SRV_HEADER_ID_START + 668;


    /**
     * Variable to represent BtProfileQueueHandler  startTimer
     */
    public static final int BT_PROFILE_QUEUE_HANDLER_START_TIMER =
            DEV_MGR_SRV_HEADER_ID_START + 669;

    /**
     * Variable to represent addToQueue ConnectionProgress
     */
    public static final int BT_PROFILE_QUEUE_HANDLER_ADD_QUEUE_CONNECTION_PROGRESS =
            DEV_MGR_SRV_HEADER_ID_START + 670;


    /**
     * Variable to represent addToQueue deviceId
     */
    public static final int BT_PROFILE_QUEUE_HANDLER_ADD_QUEUE =
            DEV_MGR_SRV_HEADER_ID_START + 671;

    /**
     * Variable to represent isAutoConnection
     */
    public static final int BT_PROFILE_QUEUE_HANDLER_IS_AUTO_CONNECTION =
            DEV_MGR_SRV_HEADER_ID_START + 674;


    /**
     * Variable to represent setAutoConnection
     */
    public static final int BT_PROFILE_QUEUE_HANDLER_SET_AUTO_CONNECTION =
            DEV_MGR_SRV_HEADER_ID_START + 675;

    /**
     * Variable to represent confirmAddToQueue
     */
    public static final int BT_PROFILE_QUEUE_HANDLER_CONFIRM_ADD_QUEUE =
            DEV_MGR_SRV_HEADER_ID_START + 676;

    /**
     * Variable to represent confirmAddToQueue mPendingItemsMap size
     */
    public static final int BT_PROFILE_QUEUE_HANDLER_CONFIRM_ADD_QUEUE_PENDING_ITEM_MAP_SIZE =
            DEV_MGR_SRV_HEADER_ID_START + 677;

    /**
     * Variable to represent processProfileFromMap  default profileType.
     */
    public static final int CONNECTION_POLICY_MANAGER_PROCESS_PROFILE_FROM_MAP_DEFAULT_PROFILE_TYPE =
            DEV_MGR_SRV_HEADER_ID_START + 678;

    /**
     * Variable to represent startAutoConnectionTimer Reconnection list.
     */
    public static final int CONNECTION_POLICY_MANAGER_DEVICE_START_AUTO_CONNECTION_TIMER_RECONNECTION_LIST =
            DEV_MGR_SRV_HEADER_ID_START + 679;
    /**
     * Variable to represent actionBluetoothDeviceFound device Name.
     */
    public static final int CONNECTION_POLICY_MANAGER_DEVICE_START_ACTION_DEVICE_FOUND_DEVICE_ADDRESS =
            DEV_MGR_SRV_HEADER_ID_START + 680;
    /**
     * Variable to represent CallWaitClient profile.
     */
    public static final int CALL_WAIT_CLIENT_CONNECTION_PROFILE =
            DEV_MGR_SRV_HEADER_ID_START + 681;

    /**
     * Variable to represent removeDevicesFromMap device id
     */
    public static final int BT_PROFILE_QUEUE_HANDLER_REMOVE_DEVICE_FROM_MAP_DEVICE_ID =
            DEV_MGR_SRV_HEADER_ID_START + 682;

    /**
     * Variable to represent broadCastCallbacks type
     */
    public static final int CONNECTION_POLICY_MANAGER_HANDLE_BROADCAST_TYPE =
            DEV_MGR_SRV_HEADER_ID_START + 683;

    /**
     * Variable to represent broadCastCallbacks invalid type
     */
    public static final int CONNECTION_POLICY_MANAGER_HANDLE_BROADCAST_INVALID_TYPE =
            DEV_MGR_SRV_HEADER_ID_START + 684;

    /**
     * Variable to represent type of database handler.
     */
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_NOTIFY_TYPE =
            DEV_MGR_SRV_HEADER_ID_START + 685;

    /**
     * Variable to represent type of database handler.
     */
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_NOTIFY_INVALID_TYPE =
            DEV_MGR_SRV_HEADER_ID_START + 686;

    /**
     * Variable to represent type of connection manager handler.
     */
    public static final int DEV_MGR_SRV_CONNECTION_MANAGER_HANDLER_NOTIFY_TYPE =
            DEV_MGR_SRV_HEADER_ID_START + 687;

    /**
     * Variable to represent invalid type of connection manager handler.
     */
    public static final int DEV_MGR_SRV_CONNECTION_MANAGER_HANDLER_NOTIFY_INVALID_TYPE =
            DEV_MGR_SRV_HEADER_ID_START + 688;

    /**
     * Variable to represent type of connection manager handler.
     */
    public static final int DEV_MGR_SRV_CONNECTION_MANAGER_CMS_HANDLER_NOTIFY_TYPE =
            DEV_MGR_SRV_HEADER_ID_START + 689;

    /**
     * Variable to represent invalid type of connection manager handler.
     */
    public static final int DEV_MGR_SRV_CONNECTION_MANAGER_CMS_HANDLER_NOTIFY_INVALID_TYPE =
            DEV_MGR_SRV_HEADER_ID_START + 690;

    /**
     * Variable to represent on usb attach remote exception.
     */
    public static final int DEV_MGR_SRV_CONNECTION_MANAGER_CMS_NOTIFY_USB_ATTACH =
            DEV_MGR_SRV_HEADER_ID_START + 691;

    /**
     * Variable to represent getCurrentCallList remote exception.
     */
    public static final int DEV_MGR_SRV_CM_NOTIFY_REQUEST_CAPABILITIES_REMOTE_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 692;


    public static final int DEV_MGR_SRV_CON_MGR_NOTIF_ACT_PRJ_MODE_CAP_CHANGED_ACT_CPB =
            DEV_MGR_SRV_HEADER_ID_START + 694;

    public static final int DEV_MGR_SRV_CON_MGR_ADD_DEVICE_INFO_TO_DB_MAC_ADDR =
            DEV_MGR_SRV_HEADER_ID_START + 695;

    public static final int DEV_MGR_SRV_CON_MGR_ADD_DEVICE_INFO_TO_DB_CAPABILITES =
            DEV_MGR_SRV_HEADER_ID_START + 696;

    public static final int DEV_MGR_SRV_CON_MGR_ADD_DEVICE_INFO_TO_DB_NOT_ADDED =
            DEV_MGR_SRV_HEADER_ID_START + 697;

    public static final int DEV_MGR_SRV_CON_MGR_GET_CONN_TYPE_DEVICE_ID =
            DEV_MGR_SRV_HEADER_ID_START + 698;

    public static final int DEV_MGR_SRV_CON_MGR_GET_CONN_TYPE_INVALID_CONN_TYPE =
            DEV_MGR_SRV_HEADER_ID_START + 699;

    public static final int DEV_MGR_SRV_CON_MGR_GET_CONN_TYPE =
            DEV_MGR_SRV_HEADER_ID_START + 700;


    public static final int DEV_MGR_SRV_CON_MGR_IS_USB_CONNECTED_DEVICE_DEVICE_ID =
            DEV_MGR_SRV_HEADER_ID_START + 702;

    public static final int DEV_MGR_SRV_CON_MGR_GET_DEVICE_INFO_KEY_DEVICE_ID =
            DEV_MGR_SRV_HEADER_ID_START + 703;

    public static final int DEV_MGR_SRV_CON_MGR_GET_DEVICE_INFO_KEY =
            DEV_MGR_SRV_HEADER_ID_START + 704;

    public static final int DEV_MGR_SRV_CON_MGR_GET_DEVICE_INFO_ARG_DEVICE_ID =
            DEV_MGR_SRV_HEADER_ID_START + 705;


    public static final int DEV_MGR_SRV_CON_MGR_REQUEST_PROJ_ARG_DEVICEID_PROFTYPE_PROFSTATUS =
            DEV_MGR_SRV_HEADER_ID_START + 707;


    public static final int DEV_MGR_SRV_CON_MGR_GET_REQ_PROJ_TYPE =
            DEV_MGR_SRV_HEADER_ID_START + 712;

    public static final int DEV_MGR_SRV_CON_MGR_GETOPTYPEOFCARLF_BT_UNHAND_CON_TP =
            DEV_MGR_SRV_HEADER_ID_START + 713;

    public static final int DEV_MGR_SRV_CON_MGR_GETOPTYPEOFCARLF_USB_UNHAND_CON_TP =
            DEV_MGR_SRV_HEADER_ID_START + 714;

    public static final int DEV_MGR_SRV_CON_MGR_GETOPTYPEOFCARLF_UNHANDLED_CON_TYPE =
            DEV_MGR_SRV_HEADER_ID_START + 715;

    public static final int DEV_MGR_SRV_CON_MGR_GETOPTYPEOFCARLF_OPERATION_TYPE =
            DEV_MGR_SRV_HEADER_ID_START + 716;

    public static final int DEV_MGR_SRV_CON_MGR_GETOPTYPEOFCARLF_CONNECTION_TYPE =
            DEV_MGR_SRV_HEADER_ID_START + 717;

    public static final int DEV_MGR_SRV_CON_MGR_GETOPTYPANDRAUTO_BT_UNHAND_CON_TP =
            DEV_MGR_SRV_HEADER_ID_START + 718;

    public static final int DEV_MGR_SRV_CON_MGR_GETOPTYPANDRAUTO_USB_UNHAND_CON_TP =
            DEV_MGR_SRV_HEADER_ID_START + 719;

    public static final int DEV_MGR_SRV_CON_MGR_GETOPTYPEOFANDRAUTO_UNHANDLED_CON_TYPE =
            DEV_MGR_SRV_HEADER_ID_START + 720;

    public static final int DEV_MGR_SRV_CON_MGR_GETOPTYPANDRAUTO_OPERATION_TYPE =
            DEV_MGR_SRV_HEADER_ID_START + 721;

    public static final int DEV_MGR_SRV_CON_MGR_GETOPTYPANDRAUTO_CONNECTION_TYPE =
            DEV_MGR_SRV_HEADER_ID_START + 722;

    public static final int DEV_MGR_SRV_CON_MGR_GETOPTYPCARPLAY_BT_UNHAND_CON_TP =
            DEV_MGR_SRV_HEADER_ID_START + 723;

    public static final int DEV_MGR_SRV_CON_MGR_GETOPTYPCARPLAY_UNHANDLED_CON_TYPE =
            DEV_MGR_SRV_HEADER_ID_START + 724;

    public static final int DEV_MGR_SRV_CON_MGR_GETOPTYPCARPLAY_OPERATION_TYPE =
            DEV_MGR_SRV_HEADER_ID_START + 725;

    public static final int DEV_MGR_SRV_CON_MGR_GETOPTYPCARPLAY_CONNECTION_TYPE =
            DEV_MGR_SRV_HEADER_ID_START + 726;

    public static final int DEV_MGR_SRV_CON_MGR_GETOPTYPCARPLAY_USB_UNHAND_CON_TP =
            DEV_MGR_SRV_HEADER_ID_START + 727;

    public static final int DEV_MGR_SRV_CON_MGR_GETPROJSTATUS_UNHANDLD_PROF_TP =
            DEV_MGR_SRV_HEADER_ID_START + 728;

    public static final int DEV_MGR_SRV_CON_MGR_GET_CPBSTATEANDRAUTO_USB_CPB_STATE =
            DEV_MGR_SRV_HEADER_ID_START + 729;

    public static final int DEV_MGR_SRV_CON_MGR_GET_CPBSTATEANDRAUTO_USB_CAPABILTY =
            DEV_MGR_SRV_HEADER_ID_START + 730;

    public static final int DEV_MGR_SRV_CON_MGR_GET_CPBSTATEANDRAUTO_BT_CPB_STATE =
            DEV_MGR_SRV_HEADER_ID_START + 731;

    public static final int DEV_MGR_SRV_CON_MGR_GET_CPBSTATEANDRAUTO_BT_CAPABILTY =
            DEV_MGR_SRV_HEADER_ID_START + 732;

    public static final int DEV_MGR_SRV_CON_MGR_GET_CPBSTATEANDRAUTO_UNHDL_CN_TYPE =
            DEV_MGR_SRV_HEADER_ID_START + 733;


    public static final int DEV_MGR_SRV_CON_MGR_GET_CPBSTATECARPLAY_UNHDL_CN_TYPE =
            DEV_MGR_SRV_HEADER_ID_START + 738;

    public static final int DEV_MGR_SRV_CON_MGR_GET_CPBSTATECARLIFE_UNHDL_CN_TYPE =
            DEV_MGR_SRV_HEADER_ID_START + 739;

    public static final int DEV_MGR_SRV_CON_MGR_GET_PROF_CON_STATUS_INVALID_CPB_STATE =
            DEV_MGR_SRV_HEADER_ID_START + 740;

    public static final int DEV_MGR_SRV_CON_MGR_GET_PROF_CON_STATUS =
            DEV_MGR_SRV_HEADER_ID_START + 741;

    public static final int DEV_MGR_SRV_CON_MGR_GET_ACTIVE_PROJ_LIST_SIZE =
            DEV_MGR_SRV_HEADER_ID_START + 742;

    public static final int DEV_MGR_SRV_CON_MGR_GETDEVICEBYQUERY_QUERY_STRING =
            DEV_MGR_SRV_HEADER_ID_START + 743;


    public static final int DEV_MGR_SRV_CON_MGR_SRVCCALLBACK_CONSTRUCT_ARG_DEVID_ACTION =
            DEV_MGR_SRV_HEADER_ID_START + 745;


    public static final int DEV_MGR_SRV_BT_REFLECTION_HANDLER_UNPAIR_DEV_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 747;

    public static final int DEV_MGR_SRV_BT_REFLECTION_HANDLER_EN_SCAN_MODE_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 748;

    public static final int DEV_MGR_SRV_BT_REFLECTION_HANDLER_CNCL_BND_PRCS_EXCPTION =
            DEV_MGR_SRV_HEADER_ID_START + 749;

    public static final int DEV_MGR_CONN_POLICY_MGR_GETDEVBYCONNTYPE_INVALID_CONN_TYPE =
            DEV_MGR_SRV_HEADER_ID_START + 750;

    public static final int DEV_MGR_CONN_POLICY_MGR_GET_DEV_BY_CONN_TYPE_DEVICES_LIST =
            DEV_MGR_SRV_HEADER_ID_START + 751;


    public static final int DEV_MGR_CONN_POLICY_MGR_UPDATEACTPROJCAPB_PROF_MAP =
            DEV_MGR_SRV_HEADER_ID_START + 759;

    public static final int DEV_MGR_CONN_POLICY_MGR_UPDATEACTPROJCAPB_PROF_MAP_UPDATED =
            DEV_MGR_SRV_HEADER_ID_START + 760;

    public static final int DEV_MGR_CONN_POLICY_MGR_GETDEVDATAFROMDEVLISTMAP_DEV_DATA =
            DEV_MGR_SRV_HEADER_ID_START + 761;

    public static final int DEV_MGR_CONN_POLICY_MGR_PERF_REPLACE_DEV_ARG_PROFILE =
            DEV_MGR_SRV_HEADER_ID_START + 762;

    public static final int DEV_MGR_CONN_POLICY_MGR_PERF_REPLACE_DEV_INVALID_PROF_TYPE =
            DEV_MGR_SRV_HEADER_ID_START + 763;

    public static final int DEV_MGR_CONN_POLICY_MGR_GET_SORTED_DEVICE_LIST =
            DEV_MGR_SRV_HEADER_ID_START + 764;

    public static final int DEV_MGR_CONN_POLICY_MGR_GET_ACTIVE_PHONE =
            DEV_MGR_SRV_HEADER_ID_START + 765;

    public static final int DEV_MGR_CONN_POLICY_MGR_PERF_DISCONN_DEV_INVALID_PROF_TYPE =
            DEV_MGR_SRV_HEADER_ID_START + 766;

    public static final int DEV_MGR_CONN_POLICY_MGR_GET_TOTAL_NUM_DISCONNECTIONS_ARRAY =
            DEV_MGR_SRV_HEADER_ID_START + 767;

    public static final int DEV_MGR_CONN_POLICY_MGR_PERFSETMULTIPHSUPPORT_ARG_STATUS =
            DEV_MGR_SRV_HEADER_ID_START + 768;

    public static final int DEV_MGR_CONN_POLICY_MGR_PERFSETMULTIPHSUPPORT_MULTIPHONE_STATUS =
            DEV_MGR_SRV_HEADER_ID_START + 769;

    public static final int DEV_MGR_CONN_POLICY_MGR_IS_MULTIPHONE_SUPPORT_ENABLED =
            DEV_MGR_SRV_HEADER_ID_START + 770;

    public static final int DEV_MGR_CONN_POLICY_MGR_ADDDEVTODEVLISTMAP_ARG_DEVICE_DATA =
            DEV_MGR_SRV_HEADER_ID_START + 771;

    public static final int DEV_MGR_CONN_POLICY_MGR_GET_HFP_CONN_STATUS =
            DEV_MGR_SRV_HEADER_ID_START + 772;

    public static final int DEV_MGR_CONN_POLICY_MGR_GET_CONN_STATUS_PROFTYPE_STATUS =
            DEV_MGR_SRV_HEADER_ID_START + 773;


    public static final int DEV_MGR_CONN_POLICY_MGR_IS_MAX_HFP_CONNECTED =
            DEV_MGR_SRV_HEADER_ID_START + 775;

    public static final int DEV_MGR_CONN_POLICY_MGR_IS_MAX_BTSA_CONNECTED =
            DEV_MGR_SRV_HEADER_ID_START + 776;

    public static final int DEV_MGR_CONN_POLICY_MGR_NOTIF_SORTED_LIST_CHNGED_ARG_LIST =
            DEV_MGR_SRV_HEADER_ID_START + 777;


    public static final int DEV_MGR_CONN_POLICY_MGR_HANDLE_HFP_STATE_CHNGE_ARG_HPF_STATUS =
            DEV_MGR_SRV_HEADER_ID_START + 782;

    public static final int DEV_MGR_CONN_POLICY_MGR_HANDLE_HFP_STATE_CHNGE_DEVICE_NAME =
            DEV_MGR_SRV_HEADER_ID_START + 783;

    public static final int DEV_MGR_CONN_POLICY_MGR_HANDL_PROJ_STATE_CHANGE_DEV_NAME =
            DEV_MGR_SRV_HEADER_ID_START + 784;

    public static final int DEV_MGR_CONN_POLICY_MGR_HANDLPROJSTATECHNGE_PROF_STS_PROF_TYPE =
            DEV_MGR_SRV_HEADER_ID_START + 785;

    public static final int DEV_MGR_CONN_POLICY_MGR_HANDLE_A2DP_STATE_CHNGE_ARG_HPF_STATUS =
            DEV_MGR_SRV_HEADER_ID_START + 786;

    public static final int DEV_MGR_CONN_POLICY_MGR_HANDLE_A2DP_STATE_CHNGE_DEV_NAME =
            DEV_MGR_SRV_HEADER_ID_START + 787;

    public static final int DEV_MGR_CONN_POLICY_MGR_HANDLE_AVRCP_STATE_CHNGE_A2DP_STATUS =
            DEV_MGR_SRV_HEADER_ID_START + 788;

    public static final int DEV_MGR_CONN_POLICY_MGR_HNDLE_AVRCP_STATE_CHNGEUNHNDLD_STS =
            DEV_MGR_SRV_HEADER_ID_START + 789;


    public static final int DEV_MGR_SRV_CON_MGR_GET_REQ_PROJ_TYPE_ARG_PROFILE_TYPE =
            DEV_MGR_SRV_HEADER_ID_START + 800;

    public static final int DEV_MGR_SRV_CON_MGR_GET_CPBSTATECARPLAY_CPB_STATE =
            DEV_MGR_SRV_HEADER_ID_START + 801;

    public static final int DEV_MGR_SRV_CON_MGR_GET_CPBSTATECARLIFE_CPB_STATE_CONN_TYPE =
            DEV_MGR_SRV_HEADER_ID_START + 802;

    public static final int DEV_MGR_CONN_POLICY_MGR_ACTION_STATE_CHANGED_PBAP_STATUS =
            DEV_MGR_SRV_HEADER_ID_START + 803;

    public static final int DEV_MGR_CONN_POLICY_MGR_ACTION_BTSA_STATE_CHANGED_AVRCP_STATUS =
            DEV_MGR_SRV_HEADER_ID_START + 804;

    public static final int DEV_MGR_CONN_POLICY_MGR_HANDLE_PBAP_STAT_CHANGED_PBAP_STATUS =
            DEV_MGR_SRV_HEADER_ID_START + 805;

    public static final int DEV_MGR_CONN_POLICY_MGR_HANDLE_PBAP_STAT_CHANGED_HFP_STATUS =
            DEV_MGR_SRV_HEADER_ID_START + 806;

    public static final int DEV_MGR_CONN_POLICY_MGR_HANDLE_MAP_STAT_CHANGED_MAP_STATUS =
            DEV_MGR_SRV_HEADER_ID_START + 807;

    public static final int DEV_MGR_CONN_POLICY_MGR_HANDLE_MAP_STAT_CHANGED_HFP_STATUS =
            DEV_MGR_SRV_HEADER_ID_START + 808;

    public static final int DEV_MGR_CONN_POLICY_MGR_UPDATE_PROF_STATUS_DEVICE_DATA =
            DEV_MGR_SRV_HEADER_ID_START + 809;

    public static final int DEV_MGR_CONN_POLICY_MGR_UPDATEPROFSTS_INVALID_PROF =
            DEV_MGR_SRV_HEADER_ID_START + 810;


    public static final int DEV_MGR_CONN_POLICY_MGR_PAIR_STATUS_PAIRING_STATUS =
            DEV_MGR_SRV_HEADER_ID_START + 813;

    public static final int DEV_MGR_CONN_POLICY_MGR_PAIR_STATUS_DEVICE_NAME =
            DEV_MGR_SRV_HEADER_ID_START + 814;


    public static final int DEV_MGR_CONN_POLICY_MGR_PAIR_DEVICE_PAIR_CODE =
            DEV_MGR_SRV_HEADER_ID_START + 816;


    public static final int DEV_MGR_CONN_POLICY_MGR_GET_CONN_DEV_DETAILS =
            DEV_MGR_SRV_HEADER_ID_START + 818;

    public static final int DEV_MGR_CONN_POLICY_MGR_GET_CONN_DEV_LIST_ARG_PROFILE =
            DEV_MGR_SRV_HEADER_ID_START + 819;

    public static final int DEV_MGR_CONN_POLICY_MGR_GET_CONN_DEV_LIST_HFP_CONN_DEVICE =
            DEV_MGR_SRV_HEADER_ID_START + 820;

    public static final int DEV_MGR_CONN_POLICY_MGR_GET_PROJ_ACTIVE_DEVICES =
            DEV_MGR_SRV_HEADER_ID_START + 821;


    public static final int DEV_MGR_CONN_POLICY_MGR_PAIR_REQ_ACCEPT_CONFIRMATION =
            DEV_MGR_SRV_HEADER_ID_START + 823;

    public static final int DEV_MGR_CONN_POLICY_MGR_PERF_CHNG_PRF_ENB_STS_DEV_DATA =
            DEV_MGR_SRV_HEADER_ID_START + 824;

    public static final int DEV_MGR_CONN_POLICY_MGR_UPDATECOM_PH_STS_FALSE =
            DEV_MGR_SRV_HEADER_ID_START + 825;

    public static final int DEV_MGR_CONN_POLICY_MGR_DISABLE_PHONE_PROFILES_HFP_STS_FALSE =
            DEV_MGR_SRV_HEADER_ID_START + 826;

    public static final int DEV_MGR_CONN_POLICY_MGR_DISABLE_PHONE_PROFILES_A2DP_STS_FALSE =
            DEV_MGR_SRV_HEADER_ID_START + 827;


    public static final int DEV_MGR_CONN_POLICY_MGR_HANDLE_CON_PHONE_ENABLE_STATUS =
            DEV_MGR_SRV_HEADER_ID_START + 830;

    public static final int DEV_MGR_CONN_POLICY_MGR_HANDLE_CON_BTSA_ENABLE_STATUS =
            DEV_MGR_SRV_HEADER_ID_START + 831;

    public static final int DEV_MGR_CONN_POLICY_MGR_PERF_SET_GBL_DND_STATUS =
            DEV_MGR_SRV_HEADER_ID_START + 832;


    public static final int DEV_MGR_CONN_POLICY_MGR_PERFSETAUTORPLYMSGOPTSTS_MSG_OPT =
            DEV_MGR_SRV_HEADER_ID_START + 838;


    public static final int DEV_MGR_CONN_POLICY_MGR_UPDSUPRTDPROFS_HFP_EN_STS =
            DEV_MGR_SRV_HEADER_ID_START + 840;

    public static final int DEV_MGR_CONN_POLICY_MGR_UPDSUPRTDPROFS_HFP_EN_STSFRMDB =
            DEV_MGR_SRV_HEADER_ID_START + 841;

    public static final int DEV_MGR_CONN_POLICY_MGR_UPDSUPRTDPROFS_A2DP_EN_STS =
            DEV_MGR_SRV_HEADER_ID_START + 842;

    public static final int DEV_MGR_CONN_POLICY_MGR_UPDSUPRTDPROF_A2DP_EN_STSFRMDB =
            DEV_MGR_SRV_HEADER_ID_START + 843;

    public static final int DEV_MGR_CONN_POLICY_MGR_UPDATE_SUPPRTD_PROFILES_SIZE =
            DEV_MGR_SRV_HEADER_ID_START + 844;

    public static final int DEV_MGR_CONN_POLICY_MGR_REP_HFP_CONN_DEVICE_DEVID_TO_DISCONN =
            DEV_MGR_SRV_HEADER_ID_START + 845;

    public static final int DEV_MGR_CONN_POLICY_MGR_REP_HFP_CONN_DEVICE_DEVID_TO_CONNECT =
            DEV_MGR_SRV_HEADER_ID_START + 846;

    public static final int DEV_MGR_CONN_POLICY_MGR_REP_A2DP_CONN_DEVICE_DEVID_TO_DISCONN =
            DEV_MGR_SRV_HEADER_ID_START + 847;

    public static final int DEV_MGR_CONN_POLICY_MGR_REP_A2DP_CONN_DEVICE_DEVID_TO_CONN =
            DEV_MGR_SRV_HEADER_ID_START + 848;


    public static final int CONNECTION_POLICY_MANAGER_CHECK_MAX_DEVICE_COUNT_REACHED =
            DEV_MGR_SRV_HEADER_ID_START + 851;


    public static final int DEV_MGR_CONN_POLICY_MGR_CHCKADDPROJDEVTODB_DEVICE_INFO =
            DEV_MGR_SRV_HEADER_ID_START + 854;

    public static final int DEV_MGR_CONN_POLICY_MGR_CHCKADDPROJDEVTODB_DEVICE_ADDRESS =
            DEV_MGR_SRV_HEADER_ID_START + 855;

    public static final int DEV_MGR_CONN_POLICY_MGR_CHCKADDPROJDEVTODB_CONN_TYPE =
            DEV_MGR_SRV_HEADER_ID_START + 856;

    public static final int DEV_MGR_SRVC_ONSTARTCMD_ESM_BINDER_FAILED =
            DEV_MGR_SRV_HEADER_ID_START + 857;

    public static final int DEV_MGR_SRVC_DISPLAY_APK_VERSION =
            DEV_MGR_SRV_HEADER_ID_START + 858;

    public static final int DEV_MGR_SRVC_DISPLAY_APK_VERSION_PKG_NOT_FOUND_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 859;

    public static final int DEV_MGR_SRVC_DEV_PWR_SRVC_MGR_ON_APP_START_INVOKED =
            DEV_MGR_SRV_HEADER_ID_START + 860;

    public static final int DEV_MGR_SRVC_DEV_PWR_SRVC_MGR_ON_APP_RESTART_INVOKED =
            DEV_MGR_SRV_HEADER_ID_START + 861;

    public static final int DEV_MGR_SRVC_DEV_PWR_SRVC_MGR_ON_APP_STOP_INVOKED =
            DEV_MGR_SRV_HEADER_ID_START + 862;

    public static final int DEV_MGR_SRVC_DEV_PWR_SRVC_MGR_ON_APP_RESUME_INVOKED =
            DEV_MGR_SRV_HEADER_ID_START + 863;

    public static final int CPM_DEVICE_HFP_DEV_ID_NOT_EQUAL =
            DEV_MGR_SRV_HEADER_ID_START + 864;

    public static final int CPM_AUTO_CONNECT_HFP_PROFILE =
            DEV_MGR_SRV_HEADER_ID_START + 865;

    public static final int CPM_DEVICE_ID_A2DP_DEV_ID_NOT_EQUAL =
            DEV_MGR_SRV_HEADER_ID_START + 866;

    public static final int CPM_AUTO_CONNECT_A2DP_PROFILE =
            DEV_MGR_SRV_HEADER_ID_START + 867;


    public static final int DEV_MGR_SRV_CON_MGR_NOTIF_ACT_PRJ_MODE_CAP_CHANGED_DEVICE_ID =
            DEV_MGR_SRV_HEADER_ID_START + 870;


    /**
     * Variable to represent  onCallTransferPopupWaitPressed profile
     */
    public static final int CONNECTION_POLICY_MANAGER_ON_CALL_TRANSFER_POPUP_WAIT_PROFILE_DEVICE_ID =
            DEV_MGR_SRV_HEADER_ID_START + 875;


    /**
     * Variable to represent connected devices of HFP from BluetoothHeadsetClient service.
     */
    public static final int DEV_MGR_SRV_HFP_CONNECTION_MANAGER_CONNECTED_DEVICES_SERVICE =
            DEV_MGR_SRV_HEADER_ID_START + 877;

    /**
     * Variable to represent connected devices of HFP from map
     */
    public static final int DEV_MGR_SRV_HFP_CONNECTION_MANAGER_CONNECTED_DEVICES_MAP =
            DEV_MGR_SRV_HEADER_ID_START + 878;

    /**
     * Variable to represent connected devices of PBAP from BluetoothHeadsetClient service.
     */
    public static final int DEV_MGR_SRV_PBAP_CONNECTION_MANAGER_CONNECTED_DEVICES_SERVICE =
            DEV_MGR_SRV_HEADER_ID_START + 879;

    /**
     * Variable to represent connected devices of PBAP from map
     */
    public static final int DEV_MGR_SRV_PBAP_CONNECTION_MANAGER_CONNECTED_DEVICES_MAP =
            DEV_MGR_SRV_HEADER_ID_START + 880;

    /**
     * Variable to represent connected devices of A2DP from BluetoothHeadsetClient service.
     */
    public static final int DEV_MGR_SRV_A2DP_CONNECTION_MANAGER_CONNECTED_DEVICES_SERVICE =
            DEV_MGR_SRV_HEADER_ID_START + 881;

    /**
     * Variable to represent connected devices of A2DP from map
     */
    public static final int DEV_MGR_SRV_A2DP_CONNECTION_MANAGER_CONNECTED_DEVICES_MAP =
            DEV_MGR_SRV_HEADER_ID_START + 882;

    /**
     * Variable to represent connected devices of AVRCP from BluetoothHeadsetClient service.
     */
    public static final int DEV_MGR_SRV_AVRCP_CONNECTION_MANAGER_CONNECTED_DEVICES_SERVICE =
            DEV_MGR_SRV_HEADER_ID_START + 883;

    /**
     * Variable to represent connected devices of AVRCP from map
     */
    public static final int DEV_MGR_SRV_AVRCP_CONNECTION_MANAGER_CONNECTED_DEVICES_MAP =
            DEV_MGR_SRV_HEADER_ID_START + 884;


    public static final int CONNECTION_POLICY_MANAGER_LAST_PAIRING_FAILED_STATUS =
            DEV_MGR_SRV_HEADER_ID_START + 886;

    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_GET_DISCONNECTION_COOUNT_FROM_DB_COUNT_ARRAY =
            DEV_MGR_SRV_HEADER_ID_START + 887;

    public static final int DEV_MGR_SRV_CONNECTION_MANAGER_CMS_NOTIFY_USB_ATTACH_CAP
            = DEV_MGR_SRV_HEADER_ID_START + 889;

    public static final int DEV_MGR_SRV_CONNECTION_MANAGER_CHANGED_DEVICE_LIST
            = DEV_MGR_SRV_HEADER_ID_START + 890;

    public static final int DEV_MGR_SRV_CONNECTION_MANAGER_CHANGED_DEVICE_LIST_MERGED_TO
            = DEV_MGR_SRV_HEADER_ID_START + 891;

    public static final int DEV_MGR_SRV_CONNECTION_MANAGER_CHANGED_DEVICE_LIST_MERGED_FROM
            = DEV_MGR_SRV_HEADER_ID_START + 892;

    public static final int DEV_MGR_SRV_CONNECTION_MANAGER_CHANGED_DEVICE_STATUS
            = DEV_MGR_SRV_HEADER_ID_START + 893;

    public static final int DEV_MGR_SRV_CONNECTION_MANAGER_CHANGED_DEVICE_STATUS_CAP
            = DEV_MGR_SRV_HEADER_ID_START + 894;

    public static final int DEV_MGR_SRV_CONNECTION_MANAGER_CHANGED_DEVICE_STATUS_ACT_CAP
            = DEV_MGR_SRV_HEADER_ID_START + 895;

    public static final int DEV_MGR_SRV_CONNECTION_MANAGER_REQUEST_PROJECTION
            = DEV_MGR_SRV_HEADER_ID_START + 896;

    public static final int DEV_MGR_SRV_CONNECTION_MANAGER_ADD_BT_DEVICE
            = DEV_MGR_SRV_HEADER_ID_START + 897;

    public static final int CM_REQUEST_FORCE_CAPABILITY_UPDATE_DONE
            = DEV_MGR_SRV_HEADER_ID_START + 898;

    public static final int DEV_MGR_SRV_CONNECTION_MANAGER_HANDLE_PROJECTION_START_PROJECTION_DISABLED
            = DEV_MGR_SRV_HEADER_ID_START + 899;

    public static final int DEV_MGR_SRV_CONNECTION_MANAGER_PREPARE_TRANSFER_POPUP
            = DEV_MGR_SRV_HEADER_ID_START + 900;

    public static final int DEV_MGR_SRV_CONNECTION_MANAGER_PREPARE_UNAVAILABLE_POPUP
            = DEV_MGR_SRV_HEADER_ID_START + 901;

    public static final int DEV_MGR_SRV_CONNECTION_MANAGER_PREPARE_USB_DETACH_POPUP
            = DEV_MGR_SRV_HEADER_ID_START + 902;

    public static final int DEV_MGR_SRV_CONNECTION_MANAGER_NOTIFY_PAIRING_REQUEST
            = DEV_MGR_SRV_HEADER_ID_START + 903;

    public static final int DEV_MGR_SRV_CONNECTION_MANAGER_HANDLE_ADD_DEVICE_TO_DB
            = DEV_MGR_SRV_HEADER_ID_START + 904;

    public static final int DEV_MGR_SRV_CONNECTION_MANAGER_HANDLE_ADD_DEVICE_UPDATE_BT_ADDRESS
            = DEV_MGR_SRV_HEADER_ID_START + 905;

    public static final int DEV_MGR_SRV_CONNECTION_MANAGER_HANDLE_ADD_DEVICE_DEVICE_NEW
            = DEV_MGR_SRV_HEADER_ID_START + 906;

    public static final int DEV_MGR_SRV_CONNECTION_MANAGER_REMOVE_DEVICE_FROM_CMS
            = DEV_MGR_SRV_HEADER_ID_START + 907;

    /**
     * Variable to represent performChangeProfileConnectionState function type.
     */
    public static final int CONNECTION_POLICY_MANAGER_PERFORM_CHANGE_PROFILE_CONNECTION_STATE_ARG_FUNC_TYPE_FUNC_STATE =
            DEV_MGR_SRV_HEADER_ID_START + 908;

    /**
     * Variable to represent changeProjectionProfileStatus  functionType.
     */
    public static final int CONNECTION_POLICY_MANAGER_CHANGE_PROJECTION_PROFILE_STATUS_FN_TYPE_FN_STATE =
            DEV_MGR_SRV_HEADER_ID_START + 909;


    public static final int CONNECTION_MANAGER_SERVICE_CALL_BACK_ON_FINISH_STATUS
            = DEV_MGR_SRV_HEADER_ID_START + 911;

    public static final int STOP_PROJECT_AND_REMOVE_CALL_BACK_ON_FINISH_STATUS
            = DEV_MGR_SRV_HEADER_ID_START + 914;

    public static final int STOP_PROJECT_AND_REMOVE_CALL_BACK_ON_FINISH_OPERATION
            = DEV_MGR_SRV_HEADER_ID_START + 916;

    public static final int STOP_PROJECT_AND_REMOVE_CALL_BACK_ON_FINISH_CONNECTION_MANAGER_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 917;

    public static final int CONNECTION_MANAGER_SERVICE_CALL_BACK_AUTO_CONNECTION_ON_FINISH_STATUS
            = DEV_MGR_SRV_HEADER_ID_START + 918;

    public static final int CONNECTION_MANAGER_SERVICE_CALL_BACK_AUTO_CONNECTION_ON_FINISH_CONNECTION_MANAGER_IS_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 920;

    public static final int SET_PROJECTION_REQUEST_ONGOING_DEVICE_CONNECTION_MANAGER_ID
            = DEV_MGR_SRV_HEADER_ID_START + 921;

    public static final int SET_PROJECTION_REQUEST_ONGOING_DEVICE_PROJECTION_ONGOING_DEVICES
            = DEV_MGR_SRV_HEADER_ID_START + 922;

    public static final int UNSET_PROJECTION_REQUEST_ONGOING_DEVICE_CONNECTION_MANAGER_ID
            = DEV_MGR_SRV_HEADER_ID_START + 923;

    public static final int UNSET_PROJECTION_REQUEST_ONGOING_DEVICE_PROJECTION_ONGOING_DEVICES
            = DEV_MGR_SRV_HEADER_ID_START + 924;

    /**
     * Variable to represent extended service manger info
     */
    public static final int DEV_MGR_SRV_REGISTER_TO_EXT_SRV_MGR
            = DEV_MGR_SRV_HEADER_ID_START + 925;

    /**
     * Variable to represent DeviceManager onCreate info
     */
    public static final int DEV_MGR_SRV_ON_CREATE
            = DEV_MGR_SRV_HEADER_ID_START + 926;

    /**
     * Variable to represent DeviceManager on start command info
     */
    public static final int DEV_MGR_SRV_ON_START_COMMAND
            = DEV_MGR_SRV_HEADER_ID_START + 927;

    /**
     * Variable to represent ConnectionManager Status
     */
    public static final int CONNECTION_POLICY_MANAGER_CHECK_USB_CONNECTION_STATUS_LAST_MODE_NOT_READY
            = DEV_MGR_SRV_HEADER_ID_START + 930;

    /**
     * Variable to represent changedDeviceStatus() method call
     */
    public static final int CONNECTION_POLICY_MANAGER_CHECK_FOR_DEVICE_FROM_CMS_CALL_CHANGED_STATUS
            = DEV_MGR_SRV_HEADER_ID_START + 931;

    /**
     * Variable to represent ConnectionManager Id
     */
    public static final int CONNECTION_POLICY_MANAGER_CHECK_FOR_DEVICE_FROM_CMS_CONNECTION_MANAGER_ID
            = DEV_MGR_SRV_HEADER_ID_START + 932;

    /**
     * Variable to represent Ipod Capability
     */
    public static final int CONNECTION_POLICY_MANAGER_CHECK_FOR_DEVICE_FROM_CMS_FOUND_IPOD_CAPABILITY
            = DEV_MGR_SRV_HEADER_ID_START + 933;

    /**
     * Variable to represent Device Info
     */
    public static final int CONNECTION_POLICY_MANAGER_CHECK_FOR_DEVICE_FROM_CMS_DEVICE_INFO
            = DEV_MGR_SRV_HEADER_ID_START + 934;

    /**
     * Variable to represent ConnectionManager Info
     */
    public static final int CONNECTION_POLICY_MANAGER_CHECK_FOR_DEVICE_FROM_CMS_CONNECTION_MANAGER_IS_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 935;

    /**
     * Variable to represent ConnectionManager Id
     */
    public static final int CONNECTION_POLICY_MANAGER_REQUEST_PROJECTION_FIRST_DEVICE_CONNECTION_MANAGER_ID
            = DEV_MGR_SRV_HEADER_ID_START + 937;

    /**
     * Variable to represent Port information
     */
    public static final int CONNECTION_POLICY_MANAGER_REQUEST_PROJECTION_FIRST_PORT_NUMBER
            = DEV_MGR_SRV_HEADER_ID_START + 939;

    /**
     * Variable to represent Auto connect Bt devices info
     */
    public static final int CONNECTION_POLICY_MANAGER_REQUEST_PROJECTION_FIRST_AUTO_CONNECT_BT_DEVICES
            = DEV_MGR_SRV_HEADER_ID_START + 940;

    /**
     * Variable to represent Auto connect Bt devices info
     */
    public static final int CONNECTION_POLICY_MGR_REQUEST_PROJECTION_FIRST_NO_PROJECTION_PROFILE_ENABLE
            = DEV_MGR_SRV_HEADER_ID_START + 941;
    /**
     * Variable to represent Device Data
     */
    public static final int CONNECTION_POLICY_MANAGER_REQUEST_PROJECTION_FIRST_DEVICE_DATA_IS_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 942;

    /**
     * Variable to represent DeviceInformation
     */
    public static final int CONNECTION_POLICY_MANAGER_REQUEST_PROJECTION_FIRST_DEVICE_INFO_IS_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 943;

    /**
     * Variable to represent Device Data and ConnectionManager info
     */
    public static final int CONNECTION_POLICY_MANAGER_REQUEST_PROJECTION_FIRST_CONNECTION_MANAGER_OR_INFO_IS_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 944;

    /**
     * Variable to represent personal account manager info
     */
    public static final int CONNECTION_POLICY_MANAGER_CHECK_LAST_PROJECTION_ACTIVE_PERSONAL_ACCOUNT_MANAGER
            = DEV_MGR_SRV_HEADER_ID_START + 946;


    public static final int CPM_DEVICE_PAIR_STATUS = DEV_MGR_SRV_HEADER_ID_START + 948;

    public static final int BT_PROFILE_QUEUE_HANDLER_GET_USER_REQUEST
            = DEV_MGR_SRV_HEADER_ID_START + 949;
    public static final int BT_PROFILE_QUEUE_HANDLER_IS_USER_REQUEST
            = DEV_MGR_SRV_HEADER_ID_START + 950;
    public static final int CONNECTION_POLICY_MANAGER_CHECK_AND_NOTIFY_TECHNICAL_ERROR_STATUS
            =
            DEV_MGR_SRV_HEADER_ID_START + 951;
    public static final int CONNECTION_POLICY_MANAGER_CHECK_AND_NOTIFY_TECHNICAL_ERROR_DEVICE_ID
            = DEV_MGR_SRV_HEADER_ID_START + 952;
    public static final int CPM_CHECK_AND_NOTIFY_TECHNICAL_ERROR_CURRENT_REQUEST_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 953;
    public static final int CONNECTION_POLICY_MANAGER_SET_PREVIOUS_DATA_STATUS
            = DEV_MGR_SRV_HEADER_ID_START + 954;
    public static final int CONNECTION_POLICY_MANAGER_SET_PREVIOUS_DATA_PROFILE
            = DEV_MGR_SRV_HEADER_ID_START + 955;
    public static final int CONNECTION_POLICY_MANAGER_SET_PREVIOUS_DATA_DEVICE_ID
            = DEV_MGR_SRV_HEADER_ID_START + 956;
    public static final int CONNECTION_POLICY_MANAGER_SEND_TECHNICAL_ERROR_POPUP
            = DEV_MGR_SRV_HEADER_ID_START + 957;
    public static final int CONNECTION_POLICY_MANAGER_SEND_PREVIOUS_CONNECTION_LOST
            = DEV_MGR_SRV_HEADER_ID_START + 958;
    public static final int CONNECTION_POLICY_MANAGER_NOTIFY_CONNECTION_STATUS
            = DEV_MGR_SRV_HEADER_ID_START + 959;
    public static final int CONNECTION_POLICY_MANAGER_NOTIFY_CONNECTION_DEVICE_ID
            = DEV_MGR_SRV_HEADER_ID_START + 960;
    public static final int CONNECTION_POLICY_IS_ANY_OTHER_PROFILE_ACTIVE
            = DEV_MGR_SRV_HEADER_ID_START + 961;
    public static final int DEV_MGR_SRV_ON_START_COMMAND_EXCEPTION
            = DEV_MGR_SRV_HEADER_ID_START + 962;
    public static final int CPM_PERFORM_CHANGE_PROFILE_CONNECTION_STATE_IS_MANUAL_CHANGE =
            DEV_MGR_SRV_HEADER_ID_START + 963;
    public static final int DEV_MGR_SRV_CONNECTION_POLICY_MANAGER_DND_STATUS
            = DEV_MGR_SRV_HEADER_ID_START + 964;

    /**
     * Variable to represent reset disconnection count
     */
    public static final int DEV_MGR_SRV_CONNECTION_POLICY_MANAGER_RESET_DISCONNECTION_COUNT
            = DEV_MGR_SRV_HEADER_ID_START + 965;

    /**
     * Variable to represent Ignition IDs during ACL disconnect
     */
    public static final int DEV_MGR_SRV_CONNECTION_POLICY_MANAGER_ACL_DISCONNECT_IGN_ID
            = DEV_MGR_SRV_HEADER_ID_START + 966;

    /**
     * Variable to represent disconnection counter during ACL disconnect
     */
    public static final int DEV_MGR_SRV_CONNECTION_POLICY_MANAGER_ACL_DISCONNECT_IGN_COUNTER
            = DEV_MGR_SRV_HEADER_ID_START + 967;

    /**
     * Log id for DEVICE_MANAGER_SERVICE_NO_RECEIVER_FOUND
     */
    public static final int DVC_MNGR_SERVICE_NO_RECEIVER_FOUND = DEV_MGR_SRV_HEADER_ID_START
            + 968;

    /**
     * Log id for DEVICE MANAGER_SERVICE  global dnd status
     */
    public static final int CONNECTION_POLICY_MANAGER_DEVICE_GLOBAL_DND_STATUS =
            DEV_MGR_SRV_HEADER_ID_START + 969;

    /**
     * Log id for DEVICE_MANAGER_SERVICE  projection active status.
     */
    public static final int CONNECTION_POLICY_MANAGER_DEVICE_PROJECTION_ACTIVE_STATUS
            = DEV_MGR_SRV_HEADER_ID_START + 970;

    public static final int CONNECTION_POLICY_MANAGER_UPDATE_BT_ADDRESS
            = DEV_MGR_SRV_HEADER_ID_START + 971;

    public static final int CONNECTION_POLICY_MANAGER_UPDATE_BT_ADDRESS_MAP_BEFORE_UPDATING
            = DEV_MGR_SRV_HEADER_ID_START + 972;

    public static final int CONNECTION_POLICY_MANAGER_UPDATE_BT_ADDRESS_MAP_AFTER_UPDATING
            = DEV_MGR_SRV_HEADER_ID_START + 973;

    public static final int CONNECTION_POLICY_MANAGER_UPDATE_BT_ADDRESS_DEVICE
            = DEV_MGR_SRV_HEADER_ID_START + 974;

    public static final int CONNECTION_POLICY_MANAGER_UPDATE_BT_ADDRESS_DEVICE_NOT_FOUND
            = DEV_MGR_SRV_HEADER_ID_START + 975;

    public static final int CONNECTION_POLICY_MANAGER_UPDATE_BT_ADDRESS_SAME_DEVICE
            = DEV_MGR_SRV_HEADER_ID_START + 976;

    public static final int PHONE_SERVICE_EVENT_LISTENER
            = DEV_MGR_SRV_HEADER_ID_START + 977;

    public static final int DEVICE_STATUS_MANAGER_NOTIFY_DEVICE_DETAILS_CHANGED
            = DEV_MGR_SRV_HEADER_ID_START + 978;

    public static final int DEVICE_STATUS_MANAGER_GET_DEVICE_DETAILS
            = DEV_MGR_SRV_HEADER_ID_START + 979;

    public static final int DEVICE_STATUS_MANAGER_GET_CONNECTED_DEVICE_DETAILS
            = DEV_MGR_SRV_HEADER_ID_START + 980;

    public static final int DEV_MGR_SRV_INIT_DEVICE_POWER_MGR
            = DEV_MGR_SRV_HEADER_ID_START + 981;

    public static final int DEV_MGR_SRV_DM_CONNECTION_MANAGER_SHOW_MIRROR_HMI
            = DEV_MGR_SRV_HEADER_ID_START + 982;

    public static final int DEV_MGR_SRV_ON_BIND
            = DEV_MGR_SRV_HEADER_ID_START + 983;

    public static final int DEV_MGR_SRV_ON_DESTROY
            = DEV_MGR_SRV_HEADER_ID_START + 984;

    public static final int DEV_MGR_SRV_BROADCAST_RECEIVER_ON_RECEIVE
            = DEV_MGR_SRV_HEADER_ID_START + 985;

    public static final int DEV_MGR_SRV_CONNECTION_MANAGER_UPDATE_ADD_DEVICE_BUTTON
            = DEV_MGR_SRV_HEADER_ID_START + 986;

    public static final int
            CONNECTION_POLICY_MANAGER_BROADCAST_DEVICE_CONNECTION_CALLBACKS_BROADCAST_DETAILS
            = DEV_MGR_SRV_HEADER_ID_START + 987;

    public static final int CONNECTION_POLICY_MANAGER_BROADCAST_DEVICE_CONNECTION_NOTIFICATION_TYPE
            = DEV_MGR_SRV_HEADER_ID_START + 988;

    public static final int CONNECTION_POLICY_MANAGER_BROADCAST_DEVICE_CONNECTION_CALLBACKS_UNHANDLED
            = DEV_MGR_SRV_HEADER_ID_START + 989;

    public static final int CONNECTION_POLICY_MANAGER_BROADCAST_DEVICE_CONNECTION_CALLBACKS_REMOTE_EXCEPTION
            = DEV_MGR_SRV_HEADER_ID_START + 990;

    public static final int CONNECTION_POLICY_MANAGER_BROADCAST_DEVICE_CONNECTION_CALL_BACKS
            = DEV_MGR_SRV_HEADER_ID_START + 991;

    public static final int CONNECTION_POLICY_MANAGER_REGISTER_DEVICE_CONNECTION_CALLBACKS
            = DEV_MGR_SRV_HEADER_ID_START + 992;

    public static final int CONNECTION_POLICY_MANAGER_UNREGISTER_DEVICE_CONNECTION_CALLBACKS
            = DEV_MGR_SRV_HEADER_ID_START + 993;
    /**
     * Variable to represent QUEUE handler device id profile name and other details
     */
    public static final int BT_PROFILE_QUEUE_HANDLER_DEVICE_ID_PROFILE_NAME_DETAILS =
            DEV_MGR_SRV_HEADER_ID_START + 994;

    /**
     * Variable to represent processProfileFromMap is projection auto connection.
     */
    public static final int CPM_PROCESS_PROFILE_FROM_MAP_IS_PROJECTION_AUTO =
            DEV_MGR_SRV_HEADER_ID_START + 997;

    /**
     * Variable to represent processProfileFromMap profileType.
     */
    public static final int CPM_PROCESS_PROFILE_FROM_MAP_CONNECTION_REQUEST_TYPE =
            DEV_MGR_SRV_HEADER_ID_START + 998;
    /**
     * Variable to represent profileInfo.
     */
    public static final int DEV_MGR_SRV_CONNECTION_MANAGER_IS_PROJECTION_ENABLED_PROFILE =
            DEV_MGR_SRV_HEADER_ID_START + 999;


    public static final int BT_REFLECTION_HANDLER_UNPAIR_CONNECTION_MANAGER_CALLBACK_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1000;
    public static final int CONNECTION_POLICY_MANAGER_REMOVE_BOND_STATUS
            = DEV_MGR_SRV_HEADER_ID_START + 1001;

    public static final int CONNECTION_POLICY_MANAGER_CHECK_FOR_DEVICE_FROM_CMS_FOUND_MTP_CAPABILITY
            = DEV_MGR_SRV_HEADER_ID_START + 1002;
    /**
     * Variable to represent disconnection device counter.
     */
    public static final int DEV_MGR_DEVICE_INFO_GET_TOTAL_NUM_DISCONNECTIONS_ARRAY =
            DEV_MGR_SRV_HEADER_ID_START + 1003;

    public static final int DEV_MGR_SRV_HFP_CONNECTION_MANAGER_ONRECEIVE_INTENT_NULL =
            DEV_MGR_SRV_HEADER_ID_START + 1004;

    public static final int CONNECTION_POLICY_MANAGER_NOTIFY_CMS_HASHMAP_NULL =
            DEV_MGR_SRV_HEADER_ID_START + 1005;

    public static final int DEV_MGR_SRV_HFP_CONNECTION_MANAGER_ONRECEIVE_ACTION_NULL =
            DEV_MGR_SRV_HEADER_ID_START + 1006;

    public static final int DEV_MGR_SRV_CONNECTION_MANAGER_CAPABALITIES_FROM_CMS =
            DEV_MGR_SRV_HEADER_ID_START + 1007;

    public static final int DEV_MGR_SRV_CONNECTION_MANAGER_REQUEST_PROJECTION_CAPABLITIES_IS_NULL =
            DEV_MGR_SRV_HEADER_ID_START + 1008;

    public static final int ILLEGAL_ARGUMENT_EXCEPTION = DEV_MGR_SRV_HEADER_ID_START + 1009;
    public static final int DEV_MGR_SRV_CONNECTION_MANAGER_CHECK_FOR_MTP_DEVICE_ID
            = DEV_MGR_SRV_HEADER_ID_START + 1010;
    /**
     * Constant to represent capability information
     */
    public static final int CMG_GET_PROFILE_CONN_TYPE_CAPABILITY
            = DEV_MGR_SRV_HEADER_ID_START + 1011;

    public static final int BT_PROFILE_QUEUE_HANDLER_REMOVE_ALL_ITEMS_FROM_QUEUE =
            DEV_MGR_SRV_HEADER_ID_START + 1012;

    public static final int CONN_PLCY_MNGR_CLR_DEVID_FROM_MAP = DEV_MGR_SRV_HEADER_ID_START + 1013;

    public static final int CONNECTION_POLICY_MANAGER_CHECK_AND_NOTIFY_TECHNICAL_ERROR_PROFILE
            = DEV_MGR_SRV_HEADER_ID_START + 1017;
    public static final int CONNECTION_MANAGER_CHECK_HFP_DISCONNECT_TIMER_DEVICE
            = DEV_MGR_SRV_HEADER_ID_START + 1018;
    public static final int CONNECTION_POLICY_MANAGER_TIMER_DISCONNECT_HFP
            = DEV_MGR_SRV_HEADER_ID_START + 1019;
    public static final int CONNECTION_POLICY_MANAGER_UPDATE_BT_ADDRESS_DEVICE_ID
            = DEV_MGR_SRV_HEADER_ID_START + 1020;
    public static final int CONNECTION_POLICY_MANAGER_ADD_DISCONNECT_HFP_TO_QUEUE
            = DEV_MGR_SRV_HEADER_ID_START + 1021;
    public static final int CONNECTION_POLICY_MANAGER_ON_BT_CAP_CHANGED
            = DEV_MGR_SRV_HEADER_ID_START + 1023;

    public static final int CONNECTION_POLICY_MANAGER_CHECK_USB_CONNECTION_STATUS_PROJECTION_DEVICE_INFO_LIST
            = DEV_MGR_SRV_HEADER_ID_START + 1025;
    public static final int CONNECTION_MANAGER_HFP_DISCONNECT_TIMER_TASK_RUN
            = DEV_MGR_SRV_HEADER_ID_START + 1026;
    public static final int CONNECTION_MANAGER_START_HFP_DISCONNECT_TIMER
            = DEV_MGR_SRV_HEADER_ID_START + 1027;
    public static final int CONNECTION_MANAGER_CHECK_HFP_DISCONNECT_TIMER_DIFFERENT_DEVICE_HFP_DISCONNECTING
            = DEV_MGR_SRV_HEADER_ID_START + 1028;
    public static final int CONNECTION_MANAGER_CHECK_HFP_DISCONNECT_TIMER_SAME_DEVICE_HFP_NOT_DISCONNECTING
            = DEV_MGR_SRV_HEADER_ID_START + 1029;
    /**
     * Constant to denote bt profile queue handler.
     *
     */
    public static final int BT_PROFILE_QUEUE_HANDLER_CONCATE_DEVICE_ID
            = DEV_MGR_SRV_HEADER_ID_START + 1030;
    public static final int CONNECTION_MANAGER_CHECK_HFP_DISCONNECT_TIMER_NOT_PROJECTION_START
            = DEV_MGR_SRV_HEADER_ID_START + 1031;
    public static final int CONNECTION_POLICY_MANAGER_CHECK_LAST_PROJECTION_ACTIVE_PROFILE_NAME
            = DEV_MGR_SRV_HEADER_ID_START + 1032;

    public static final int BT_PROFILE_QUEUE_HANDLER_GET_IS_LAST_MODE_REQUEST
            = DEV_MGR_SRV_HEADER_ID_START + 1035;

    public static final int BT_PROFILE_QUEUE_HANDLER_GET_LAST_ACTIVE_CAPABILITY
            = DEV_MGR_SRV_HEADER_ID_START + 1036;

    public static final int CONNECTION_POLICY_MANAGER_CHK_BT_STATUS_PROFILE_QUEUE_HANDLER_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1041;

    /**
     * Constant to represent disconnection on AutoConnection.
     */
    public static final int CONNECTION_POLICY_MANAGER_PROFILE_TYPE_NAME =
            DEV_MGR_SRV_HEADER_ID_START + 1043;

    public static final int CONNECTION_POLICY_MANAGER_PROFILE_ID =
            DEV_MGR_SRV_HEADER_ID_START + 1044;

    public static final int CONNECTION_POLICY_MANAGER_CHK_BT_STATUS_PROFILE_QUEUE_DEVICE_ID_NULL =
            DEV_MGR_SRV_HEADER_ID_START + 1045;

    public static final int CONNECTION_POLICY_MANAGER_CHK_BT_DISCNT_DEVICE_ID =
            DEV_MGR_SRV_HEADER_ID_START + 1046;

    public static final int CONNECTION_POLICY_MANAGER_REMOVE_DEVICE_FROM_LIST_MAP_DEVICE_ADDRESS
            = DEV_MGR_SRV_HEADER_ID_START + 1047;

    public static final int CONNECTION_POLICY_MANAGER_GET_PERSONAL_ACCOUNT_DEVICE_DATA_EXCEPTION
            = DEV_MGR_SRV_HEADER_ID_START + 1050;
    public static final int CONNECTION_POLICY_MANAGER_VALIDATE_FAVOURITE_DATA_FAVOURITE_LIST_SIZE
            = DEV_MGR_SRV_HEADER_ID_START + 1051;
    public static final int CONNECTION_POLICY_MANAGER_IS_DEVICE_PROFILE_ENABLED_DEVICE_ID
            = DEV_MGR_SRV_HEADER_ID_START + 1052;
    public static final int CONNECTION_POLICY_MANAGER_IS_DEVICE_PROFILE_ENABLED_PROFILE_TYPE
            = DEV_MGR_SRV_HEADER_ID_START + 1053;
    public static final int CONNECTION_POLICY_MANAGER_PROCESS_PENDING_ITEMS_DEVICE_ID
            = DEV_MGR_SRV_HEADER_ID_START + 1054;

    public static final int DEV_MGR_SRV_DEVICE_POWER_MANAGER_EHICLE_POWER_OBJECT_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1057;
    public static final int DEV_MGR_SRV_DEVICE_POWER_MANAGER_VEHICLE_POWER_SERVICE_MGR_OR_LISTENER_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1058;
    public static final int DEV_MGR_SRV_DEVICE_POWER_MANAGER_STOP_PROCESS_COMPLETED_VECHICLE_SERVICE_MGR_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1059;

    public static final int DEV_MGR_SRV_DEVICE_POWER_MANAGER_NOTIFY_START_COMPLETED_VECHICLE_SERVICE_MGR_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1060;


    public static final int CONNECTION_POLICY_MANANGER_ON_RECIEVE_ENTRY
            = DEV_MGR_SRV_HEADER_ID_START + 1061;

    public static final int CONNECTION_POLICY_MANANGER_ON_RECIEVE_INTENT_OR_CONTEXT_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1062;

    public static final int CONNECTION_POLICY_MANAGER_REMOVE_DEVICE_FROM_LIST_MAP_DEVICE_ADDRESS_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1063;

    public static final int CONNECTION_POLICY_MANAGER_UPDATED_HFP_PROFILE_MAP_HFP_STATUS
            = DEV_MGR_SRV_HEADER_ID_START + 1064;

    public static final int CONNECTION_POLICY_MANAGER_UPDATED_HFP_PROFILE_MAP_DEVICE_DATA_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1065;


    public static final int CONNECTION_POLICY_MANAGER_INITIALIZE_DEVICE_MANAGER_ENTRY
            = DEV_MGR_SRV_HEADER_ID_START + 1072;

    public static final int CONNECTION_POLICY_MANAGER_INSERT_DISCONNECTION_DEVICE_MGR_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1073;

    public static final int CONNECTION_POLICY_MANAGER_INITIALIZE_ON_EXT_SERVICE_ENTRY
            = DEV_MGR_SRV_HEADER_ID_START + 1074;

    public static final int CONNECTION_POLICY_MANAGER_INITIALIZE_ON_EXT_SERVICE_BT_ADAPTER_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1075;

    public static final int CONNECTION_POLICY_MANAGER_AUTO_CONNECT_DEVICE_DEVICE_DATA_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1076;

    public static final int CONNECTION_POLICY_MANAGER_INITIALIZE_PAIRED_DEVICE_LIST_BT_DEVICE_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1077;

    public static final int CONNECTION_POLICY_MANAGER_INITIALIZE_PAIRED_DEVICE_LIST_BLUETOOTH_DEVICE_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1078;

    public static final int CONNECTION_POLICY_MANAGER_GET_DEVICE_INFO_FROM_DB_DEVICE_DATA_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1079;


    public static final int DEV_MGR_SRV_CHECK_AND_NOTIFY_CONNECTION_LOST_DEVICE_DATA_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1083;

    public static final int CONNECTION_POLICY_MANAGER_SEND_PREVIOUS_CONNECTION_LOST_POPUP_CONTEXT_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1084;

    public static final int CONNECTION_POLICY_MANAGER_DEVICE_START_IS_DEVICE_IN_DB_PAIRED_LIST_EMPTY
            = DEV_MGR_SRV_HEADER_ID_START + 1086;

    public static final int CONNECTION_POLICY_MANAGER_DEVICE_START_ACTION_DEVICE_FOUND_BT_DEVICE_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1087;


    public static final int CONNECTION_POLICY_MANAGER_DEVICE_START_ADD_DEVICE_TO_DB_DEVICE_INFO_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1090;

    public static final int CONNECTION_POLICY_MANAGER_START_ON_PROJECTION_PROFILE_STATUS_CHANGED_DEVICE_DATA_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1091;

    public static final int CONNECTION_POLICY_MANAGER_START_ON_PROJECTION_PROFILE_STATUS_CHANGED_BT_DEVICE_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1092;

    public static final int CONNECTION_POLICY_MANAGER_VALIDATE_CONNECTION_CHANGE_ADROID_AUTO_CONNECTION_MGR_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1093;

    public static final int CONNECTION_POLICY_MANAGER_VALIDATE_CONNECTION_CHANGE_CAR_PLAY_CONNECTION_MGR_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1094;

    public static final int CONNECTION_POLICY_MANAGER_VALIDATE_CONNECTION_CHANGE_CAR_LIFE_CONNECTION_MGR_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1095;

    public static final int CONNECTION_POLICY_MANAGER_PROCESS_PROFILE_PROFILE_TYPE_AVRCP_DEVICE_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1096;

    public static final int CONNECTION_POLICY_MANAGER_PROCESS_PROFILE_PROFILE_TYPE_A2DP_BT_DEVICE_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1097;

    public static final int CONNECTION_POLICY_MANAGER_PROCESS_PROFILE_PROFILE_TYPE_MAP_BT_DEVICE_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1098;

    public static final int CONN_POLICY_MGR_PROCESS_PROJECTION_PROFILE_TYPE_DEVICE_DATA_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1099;

    public static final int CONNECTION_POLICY_MANAGER_PROCESS_PROJECTION_PROFILE_TYPE_CONN_MGR_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1100;

    public static final int CONNECTION_POLICY_MANAGER_REQUEST_PROJECTION_AUTO_CONNT_DEVICE_DATA_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1111;

    public static final int CONNECTION_POLICY_MANAGER_PROCESS_PROFILE_PROFILE_TYPE_PBAP_BT_DEVICE_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1112;

    public static final int CONNECTION_POLICY_MANAGER_PROCESS_PROFILE_PROFILE_TYPE_HFP_BT_DEVICE_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1113;

    public static final int CPM_HANDLE_PROJECTION_CONNECTIONS_DEVICE_DATA_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1114;

    public static final int CONNECTION_POLICY_MANAGER_CHANGE_PROFILE_STATUS_NULL_DEVICE
            = DEV_MGR_SRV_HEADER_ID_START + 1115;

    public static final int CONNECTION_POLICY_MANAGER_CHANGE_STOP_ACTIVE_PROJECTION_NULL_DEVICE_DATA
            = DEV_MGR_SRV_HEADER_ID_START + 1116;

    public static final int CONNECTION_POLICY_MANAGER_CHANGE_MEDIA_PROFILE_STATUS_DEVICE_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1117;


    public static final int CONNECTION_POLICY_MANAGER_HANDLE_BROADCAST_HASP_MAP_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1120;

    public static final int CONNECTION_POLICY_MANAGER_BROADCAST_CALLBACKS_DEVICE_DATA_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1121;

    public static final int CONNECTION_POLICY_MANAGER_BROADCAST_CALLBACKS_IS_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1122;


    public static final int CONNECTION_POLICY_MANAGER_BROADCAST_INTENT_ACTION_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1126;

    public static final int CONNECTION_POLICY_MANAGER_BROADCAST_INTENT_IS_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1127;

    public static final int CONNECTION_POLICY_MANAGER_UPDATE_PAIR_SUCESSFUL_STATUS_BT_DEVICE_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1128;

    public static final int CONNECTION_POLICY_MANAGER_HANDLE_BT_ADAPTER_ACTION_CHANGES_INTENT_IS_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1129;

    public static final int CONNECTION_POLICY_MANAGER_STOP_ACTIVE_PROJECTION_DEVICE_DATA_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1130;

    public static final int CONNECTION_POLICY_MANAGER_SET_BT_INFO_BT_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1131;


    public static final int CONNECTION_POLICY_MANAGER_ON_CALL_TRANSFER_POPUP_WAIT_PRESSED_PS_INTERFACE_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1133;

    public static final int CONNECTION_POLICY_MANAGER_ON_PROJECTION_SWITCH_POPUP_YES_PRESSED_CONN_MGR_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1134;

    public static final int DEV_MGR_SRV_CONNECTION_POLICY_MANAGER_DND_STATUS_DEVICE_DATA_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1135;


    public static final int CONNECTION_POLICY_MANAGER_IS_PROJECTION_ACTIVE_CONN_MGR_IS_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1137;

    public static final int DEV_MGR_CONN_POLICY_MGR_GET_DEV_BY_CONN_TYPE_DEVICE_DATA_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1138;

    public static final int DEV_MGR_CONN_POLICY_MGR_GET_DEV_BY_CONN_TYPE_PAIRED_DEVICE_LIST_MAP_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1139;

    public static final int DEV_MGR_CONN_POLICY_MGR_GET_DEV_BY_CONN_TYPE_CONN_MGR_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1140;

    public static final int DEV_MGR_CONN_POLICY_MGR_NOTIFY_PROJECTION_DEVICE_CHANGED_ADD_OR_REMOVE_DEVICE_DATA_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1141;

    public static final int DEV_MGR_CONN_POLICY_MGR_UPDATEACTPROJCAPB_PROFILE_MAP_IS_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1142;

    public static final int DEV_MGR_CONN_POLICY_MGR_UPDATEACTPROJCAPB_ACTIVE_CAPABILITIES_NULL_OR_EMPTY
            = DEV_MGR_SRV_HEADER_ID_START + 1143;

    public static final int DEV_MGR_CONN_POLICY_MGR_UPDATEACTPROJCAPB_DEVICE_DATA_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1144;

    public static final int DEV_MGR_CONN_POLICY_MGR_GETDEVDATAFROMDEVLISTMAP_DEVICE_DATA_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1145;

    public static final int DEV_MGR_CONN_POLICY_MGR_GETDEVDATAFROMDEVLISTMAP_BT_DEVICE_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1146;

    public static final int DEV_MGR_CONN_POLICY_MGR_PERFORM_SET_CARM_DEVICE_DATA_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1147;

    public static final int DEV_MGR_CONN_POLICY_MGR_PERFORM_SET_CARM_DEVICE_ID_OR_SPAIRED_DEVICE_LIST_EMPTY
            = DEV_MGR_SRV_HEADER_ID_START + 1148;

    public static final int DEV_MGR_CONN_POLICY_MGR_PERFORM_SET_DEVICE_FAVOURITE_DEVICE_LIST_MANANGER_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1149;

    public static final int DEV_MGR_CONN_POLICY_MGR_GET_SORTED_DEVICE_LIST_DEVICE_LIST_MANANGER_IS_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1150;

    public static final int DEV_MGR_CONN_POLICY_MGR_GET_TOTAL_NUM_DISCONNECTIONS_ARRAY_IS_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1151;

    public static final int DEV_MGR_CONN_POLICY_MGR_GET_TOTAL_NUM_DISCONNECTIONS_DEVICE_LIST_MGR_IS_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1152;

    public static final int CONNECTION_POLICY_MANAGER_BROADCAST_RECIVER_CONN_MGR_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1153;


    public static final int CONN_POLICY_MGR_ADD_DEVICE_TO_DEVICE_LIST_DEVICE_DATA_IS_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1155;

    public static final int CONN_POLICY_MGR_GET_HFP_CONN_STATUS_DEVICE_DATA_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1156;

    public static final int CONN_POLICY_MGR_GET_CONN_STATUS_DEVICE_DATA_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1157;

    public static final int CONN_POLICY_MGR_NOTIF_SORTED_LIST_CHNGED_SORTED_DEVICE_LIST_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1158;

    public static final int DEV_MGR_CONN_POLICY_MGR_HANDLE_HFP_STATE_CHNGE_DEVICE_NAME_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1159;

    public static final int DEV_MGR_CONN_POLICY_MGR_HANDLE_HFP_STATE_CHNGE_BT_DEVICE_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1160;

    public static final int CONN_POLICY_MGR_HANDL_PROJ_STATE_CHANGE_BT_DEVICE_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1161;

    public static final int CONN_POLICY_MGR_HANDL_PROJ_STATE_CHANGE_DEVICE_INFO_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1162;

    public static final int CONN_POLICY_MGR_HANDL_PROJ_STATE_CHANGE_DEVICE_DATA_OR_CONN_MGR_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1163;

    public static final int CONN_POLICY_MGR_HANDLE_A2DP_STATE_CHNGE_DEV_NAME_IS_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1164;

    public static final int CONN_POLICY_MGR_HANDLE_A2DP_STATE_CHNGE_BT_DEVICE_IS_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1165;

    public static final int DEV_MGR_CONN_POLICY_MGR_HNDLE_AVRCP_STATE_CHNGE_BT_DEVICE_IS_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1166;

    public static final int CONNECTION_POLICY_MANAGER_UPDATE_ACTIVE_PHONE_DEVICE_IS_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1167;

    public static final int CONN_POLICY_MGR_HANDLE_HFP_STATE_CHANGE_DEVICE_IS_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1168;

    public static final int DEV_MGR_CONN_POLICY_MGR_HANDLE_MAP_STAT_CHANGED_DEVICE_IS_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1169;

    public static final int DEV_MGR_CONN_POLICY_MGR_UPDATEPROFSTS_DEVICE_DATA_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1170;


    public static final int CONN_POLICY_MGR_REMOVE_CONN_STATUS_FROM_ALL_PROFILES_HFP_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1172;

    public static final int CONN_POLICY_MGR_REMOVE_CONN_STATUS_FROM_ALL_PROFILES_PBAP_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1173;

    public static final int CONN_POLICY_MGR_REMOVE_CONN_STATUS_FROM_ALL_PROFILES_MAP_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1174;

    public static final int CONN_POLICY_MGR_REMOVE_CONN_STATUS_FROM_ALL_PROFILES_A2DP_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1175;

    public static final int CONN_POLICY_MGR_REMOVE_CONN_STATUS_FROM_ALL_PROFILES_AVRCP_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1176;

    public static final int CONN_POLICY_MGR_ACTION_STATE_BOND_NONE_DEVICE_DATA_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1177;


    public static final int CONN_POLICY_MGR_GET_PROJECTION_OPERATION_CONN_MGR_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1179;

    public static final int CONN_POLICY_MGR_DELETE_DEVICE_DEVICE_IS_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1180;

    public static final int DEV_MGR_CONN_POLICY_MGR_PAIR_DEVICE_MDEVICE_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1181;

    public static final int DEV_MGR_CONN_POLICY_MGR_PAIR_DEVICE_DEVICE_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1182;

    public static final int DEV_MGR_CONN_POLICY_MGR_PAIR_DEVICE_INTENT_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1183;

    public static final int CONN_POLICY_MGR_DELETE_DEVICE_AND_NOTIFY_DEVICE_ID_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1184;


    public static final int DEV_MGR_CONN_POLICY_MGR_GET_CONN_DEV_DETAILS_DEVICE_DATA_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1186;

    public static final int DEV_MGR_CONN_POLICY_MGR_GET_CONN_DEV_LIST_DEVICE_IS_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1187;

    public static final int DEV_MGR_CONN_POLICY_MGR_GET_PROJ_ACTIVE_DEVICES_CONN_MGR_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1188;

    public static final int DEV_MGR_CONN_POLICY_MGR_PAIR_REQ_ACCEPT_DEVICE_IS_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1189;

    public static final int DEV_MGR_CONN_POLICY_MGR_PERF_CHNG_PRF_ENB_STS_DEV_DATA_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1190;


    public static final int CONN_POLICY_MGR_PERFORM_CHANGE_DEVICE_CONN_STATUS_DEVICE_ID_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1192;

    public static final int CONN_POLICY_MGR_PERFORM_REQUEST_PBAP_CONNECTION_DEVICE_DATA_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1193;

    public static final int CONN_POLICY_MGR_PROCESS_UNPAIR_REQUEST_BT_DEVICE_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1194;

    public static final int CONN_POLICY_MGR_PROCESS_UNPAIR_REQUEST_DEVICE_DATA_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1195;

    public static final int CONN_POLICY_MGR_UPDATE_PROFILE_ENABLE_STATUS_DEVICE_ID_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1196;


    public static final int CONN_POLICY_MGR_HANDLE_CONNECT_PHONE_DEVICE_DATA_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1200;

    public static final int DEV_MGR_CONN_POLICY_MGR_HANDLE_CON_BTSA_DEVICE_DATA_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1201;

    public static final int DEV_MGR_CONN_POLICY_MGR_HANDLE_CON_PROJECTION_PROFILES_DEVICE_DATA_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1202;

    public static final int DEV_MGR_CONN_POLICY_MGR_PERFORM_SET_DND_STATUS_DEVICE_DATA_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1203;

    public static final int
            DEV_MGR_CONN_POLICY_MGR_PERFORM_SET_DND_STATUS_DEVICE_DATA_LIST_EMPTY_OR_DEVICE_ID_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1204;

    public static final int CONN_POLICY_MGR_PERFORM_SET_AUTO_REPLY_STATUS_DEVICE_DATA_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1205;

    public static final int
            CONN_POLICY_MGR_PERFORM_SET_AUTO_REPLY_STATUS_PAIRED_DEVICE_LIST_MAP_EMPTY_OR_DEVICE_ID_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1206;

    public static final int CONN_POLICY_MGR_PERFORM_SET_AUTO_REPLY_TYPE_DEVICE_DATA_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1207;

    public static final int
            CONN_POLICY_MGR_PERFORM_SET_AUTO_REPLY_TYPE_PAIRED_DEVICE_LIST_MAP_EMPTY_OR_DEVICE_ID_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1208;

    public static final int CONN_POLICY_MGR_PERFSETAUTORPLYMSGOPTSTS_DEVICE_DATA_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1209;

    public static final int CONN_POLICY_MGR_PERFSETAUTORPLYMSGOPTSTS_PAIRED_LIST_MAP_EMPTY_OR_DEVICE_ID_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1210;

    public static final int CONN_POLICY_MGR_SET_PAIRED_DEVICES_DND_STATUS_DEVICE_DATA_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1211;

    public static final int CONN_POLICY_MGR_SET_PAIRED_DEVICES_DND_STATUS_PAIRED_DEVICE_LIST_MAP_EMPTY
            = DEV_MGR_SRV_HEADER_ID_START + 1212;

    public static final int CONN_POLICY_MGR_BROADCAST_PROJECTION_STATUS_TO_HMI_CONTEXT_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1213;

    public static final int CONN_POLICY_MGR_GET_SUPPORTING_PROFILES_BT_DEVICE_IS_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1214;

    public static final int DEV_MGR_CONN_POLICY_MGR_UPDATE_SUPPRTD_PROFILES_LIST_EMPTY
            = DEV_MGR_SRV_HEADER_ID_START + 1215;

    public static final int DEV_MGR_CONN_POLICY_MGR_UPDATE_SUPPRTD_PROFILES_DEVICE_DATA_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1216;

    public static final int DEV_MGR_CONN_POLICY_MGR_REP_HFP_CONN_DEVICE_DEVID_TO_CONNECT_IS_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1217;

    public static final int DEV_MGR_CONN_POLICY_MGR_REP_HFP_CONN_DEVICE_DEVID_TO_DISCONNECT_IS_EMPTY
            = DEV_MGR_SRV_HEADER_ID_START + 1218;

    public static final int DEV_MGR_CONN_POLICY_MGR_REP_A2DP_CONN_DEVICE_DEVID_TO_DISCONNECT_NULL_OR_EMPTY
            = DEV_MGR_SRV_HEADER_ID_START + 1219;

    public static final int DEV_MGR_CONN_POLICY_MGR_REP_A2DP_CONN_DEVICE_DEVID_TO_CONNECT_NULL_OR_EMPTY
            = DEV_MGR_SRV_HEADER_ID_START + 1220;

    public static final int CONNECTION_POLICY_MANAGER_UPDATE_BT_ADDRESS_DEVICE_LIST_MGR_IS_EMPTY
            = DEV_MGR_SRV_HEADER_ID_START + 1221;

    public static final int DEV_MGR_CONN_POLICY_MGR_CHCKADDPROJDEVTODB_ACTIVE_CP_NULL_OR_EMPTY
            = DEV_MGR_SRV_HEADER_ID_START + 1222;

    public static final int DEV_MGR_CONN_POLICY_MGR_CHCKADDPROJDEVTODB_ACTIVE_CAPABILITIES_NULL_OR_EMPTY
            = DEV_MGR_SRV_HEADER_ID_START + 1223;

    public static final int DEV_MGR_CONN_POLICY_MGR_CHCKADDPROJDEVTODB_DEVICE_INFO_OR_DEVICE_ADDRESS_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1224;

    public static final int CONNECTION_POLICY_MANAGER_GET_BLUETOOTH_ADDRESS_DEVICE_INFO_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1226;

    public static final int CONNECTION_POLICY_MANAGER_CHANGE_PROFILE_STATUS_FUNCTION_STATE
            = DEV_MGR_SRV_HEADER_ID_START + 1227;

    public static final int CONNECTION_POLICY_MANAGER_SET_AUTO_DOWNLOAD_STATUS
            = DEV_MGR_SRV_HEADER_ID_START + 1228;

    public static final int DEV_MGR_SRV_CONNECTION_POLICY_MANAGER_IS_ANY_PROJECTION_ACTIVE =
            DEV_MGR_SRV_HEADER_ID_START + 1230;

    public static final int CONNECTION_MANAGER_ON_APP_STATUS_FALSE
            = DEV_MGR_SRV_HEADER_ID_START + 1231;

    public static final int DEV_MGR_SRVC_CPM_ON_APP_STATUS =
            DEV_MGR_SRV_HEADER_ID_START + 1233;


    /**
     * Constant to represent Excluded list status
     */
    public static final int CONNECTION_POLICY_MANAGER_CLEAR_EXCLUDED_LIST =
            DEV_MGR_SRV_HEADER_ID_START + 1234;

    public static final int CONNECTION_POLICY_MANAGER_CLEAR_EXCLUDED_LIST_EMPTY =
            DEV_MGR_SRV_HEADER_ID_START + 1235;

    public static final int DMS_ISM_SERVICE_CONNECTED =
            DEV_MGR_SRV_HEADER_ID_START + 1236;

    public static final int DISM_ON_SYSTEM_STATE_CHANGE =
            DEV_MGR_SRV_HEADER_ID_START + 1237;

    public static final int DMS_ISM_SERVICE_DISCONNECTED =
            DEV_MGR_SRV_HEADER_ID_START + 1238;

    public static final int DMS_ISM_REMOTE_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 1239;

    public static final int DMS_ISM_BIND_SERVICE_SUCCESS =
            DEV_MGR_SRV_HEADER_ID_START + 1240;

    public static final int DMS_ISM_BIND_SERVICE_FAILED =
            DEV_MGR_SRV_HEADER_ID_START + 1241;

    public static final int DMS_ISM_CURRENT_SYSTEM_STATE =
            DEV_MGR_SRV_HEADER_ID_START + 1242;

    public static final int DMS_ISM_IS_SYSTEM_SLEEP_STANDBY =
            DEV_MGR_SRV_HEADER_ID_START + 1243;

    public static final int CONNECTION_POLICY_MANAGER_ADD_PROJECTION_TO_QUEUE =
            DEV_MGR_SRV_HEADER_ID_START + 1244;

    public static final int CONNECTION_POLICY_MANAGER_CHECK_PENDING_USER_PROJECTION_REQUEST =
            DEV_MGR_SRV_HEADER_ID_START + 1245;

    public static final int CONNECTION_POLICY_MANAGER_REQUEST_PROJECTION_BY_USER =
            DEV_MGR_SRV_HEADER_ID_START + 1246;

    public static final int CONNECTION_POLICY_MANAGER_START_PROJECTION_WITH_ID =
            DEV_MGR_SRV_HEADER_ID_START + 1247;

    public static final int CONNECTION_POLICY_MANAGER_CHANGE_PROFILE_ENABLE_STATUS_DEVICE =
            DEV_MGR_SRV_HEADER_ID_START + 1248;

    public static final int CONNECTION_POLICY_MANAGER_CHANGE_PROFILE_ENABLE_STATUS =
            DEV_MGR_SRV_HEADER_ID_START + 1249;

    public static final int CONNECTION_POLICY_MANAGER_ACCEPT_PAIRING_REQUEST =
            DEV_MGR_SRV_HEADER_ID_START + 1250;

    public static final int CPM_ADD_PROJECTION_TO_QUEUE_PROJECTION_BLOCKED_WHILE_SYSTEM_SLEEP_STANDBY =
            DEV_MGR_SRV_HEADER_ID_START + 1252;

    public static final int CPM_ADD_CP_TO_QUEUE_PROJECTION_BLOCKED_WHILE_SYSTEM_SLEEP_STANDBY =
            DEV_MGR_SRV_HEADER_ID_START + 1253;

    public static final int CPM_START_PROJECTION_WITH_ID_PROJECTION_BLOCKED_WHILE_SYSTEM_SLEEP_STANDBY =
            DEV_MGR_SRV_HEADER_ID_START + 1254;

    public static final int DMS_ISM_INITIAL_SYSTEM_STATE =
            DEV_MGR_SRV_HEADER_ID_START + 1255;

    public static final int DISM_SHOULD_START_LAST_MODE =
            DEV_MGR_SRV_HEADER_ID_START + 1259;

    public static final int BT_PROFILE_QUEUE_HANDLER_CLEAR_CONNECTION_PROGRESS_DEVICE_ID =
            DEV_MGR_SRV_HEADER_ID_START + 1260;

    public static final int BT_PROFILE_QUEUE_HANDLER_CLEAR_CONNECTION_PROGRESS_CONNECTION_MANAGER_ID =
            DEV_MGR_SRV_HEADER_ID_START + 1261;

    public static final int BT_PROFILE_QUEUE_HANDLER_CLEAR_CONNECTION_PROGRESS_MCONNECTIONPROGRESS =
            DEV_MGR_SRV_HEADER_ID_START + 1262;

    public static final int CONNECTION_POLICY_MANAGER_INITIALIZE_PAIRED_DEVICE_LIST_NO_SETTINGS_TABLE_VALUE
            = DEV_MGR_SRV_HEADER_ID_START + 1263;

    public static final int CONNECTION_POLICY_MANAGER_GET_IS_SETTINGS_TABLE_HAS_VALUE_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1264;

    public static final int CONNECTION_POLICY_MANAGER_GET_IS_SETTINGS_TABLE_HAS_VALUE
            = DEV_MGR_SRV_HEADER_ID_START + 1265;

    public static final int CONNECTION_POLICY_MANAGER_GET_IS_SETTINGS_TABLE_HAS_VALUE_DEVICE_ID
            = DEV_MGR_SRV_HEADER_ID_START + 1266;

    public static final int CONNECTION_POLICY_MANAGER_AUTO_CONNECT_BT_DEVICES_RECONNECTION_LIST_SIZE =
            DEV_MGR_SRV_HEADER_ID_START + 1267;

    public static final int CONNECTION_POLICY_MANAGER_AUTO_CONNECT_BT_DEVICES_EXCLUDED_LIST =
            DEV_MGR_SRV_HEADER_ID_START + 1268;

    /**
     * Constant to represent on App stop status.
     */
    public static final int CONNECTION_POLICY_MANAGER_NOTIFY_ON_APP_STOP
            = DEV_MGR_SRV_HEADER_ID_START + 1269;

    public static final int DMS_ISM_ON_SEND_ON_APP_STOP_STATUS
            = DEV_MGR_SRV_HEADER_ID_START + 1270;

    public static final int CONNECTION_POLICY_MANAGER_IS_STOP_PROJECTION_REQUEST_ACTION =
            DEV_MGR_SRV_HEADER_ID_START + 1271;


    public static final int CONNECTION_POLICY_MANAGER_LAST_ACTIVE_CAPABILITY
            = DEV_MGR_SRV_HEADER_ID_START + 1273;

    public static final int CONNECTION_POLICY_MANAGER_LAST_ACTIVE_PROJECTION_DEVICE
            = DEV_MGR_SRV_HEADER_ID_START + 1274;

    public static final int CPM_DEVICE_CHECK_DEVICE_IN_FW_BONDED =
            DEV_MGR_SRV_HEADER_ID_START + 1275;

    public static final int DEV_MGR_SRV_PBAP_CONNECTION_MANAGER_SERVICE_DISCONNECTED =
            DEV_MGR_SRV_HEADER_ID_START + 1276;

    public static final int DEV_MGR_SRV_HFP_CONNECTION_MANAGER_SERVICE_DISCONNECTED =
            DEV_MGR_SRV_HEADER_ID_START + 1277;

    public static final int DEV_MGR_SRV_MAP_CONNECTION_MANAGER_SERVICE_DISCONNECTED =
            DEV_MGR_SRV_HEADER_ID_START + 1278;

    public static final int DEV_MGR_SRV_A2DP_CONNECTION_MANAGER_SERVICE_DISCONNECTED =
            DEV_MGR_SRV_HEADER_ID_START + 1279;

    public static final int DEV_MGR_SRV_AVRCP_CONNECTION_MANAGER_SERVICE_DISCONNECTED =
            DEV_MGR_SRV_HEADER_ID_START + 1280;

    public static final int CONNECTION_MANAGER_SERVICE_CALL_BACK_ON_FINISH_IGNORED_MTP =
            DEV_MGR_SRV_HEADER_ID_START + 1282;

    public static final int CONNECTION_POLICY_MANAGER_CHECK_LAST_PROJECTION_ACTIVE_PROJECTION_NOT_FOUND
            = DEV_MGR_SRV_HEADER_ID_START + 1283;

    public static final int CONNECTION_POLICY_MANAGER_UPDATE_DEVICE_NAME_DEVICE
            = DEV_MGR_SRV_HEADER_ID_START + 1286;

    public static final int CONNECTION_POLICY_MANAGER_UPDATE_DEVICE_NAME
            = DEV_MGR_SRV_HEADER_ID_START + 1287;

    public static final int CONNECTION_POLICY_MANAGER_UPDATE_BT_ADDRESS_DEVICE_ADDED
            = DEV_MGR_SRV_HEADER_ID_START + 1288;

    public static final int CONNECTION_POLICY_MANAGER_UPDATE_BT_ADDRESS_DEVICE_REMOVED
            = DEV_MGR_SRV_HEADER_ID_START + 1289;

    public static final int CONNECTION_POLICY_MANAGER_SET_LAST_ACTIVE_STATE_CAPABILITY
            = DEV_MGR_SRV_HEADER_ID_START + 1290;

    public static final int CONNECTION_POLICY_MANAGER_SET_LAST_ACTIVE_STATE
            = DEV_MGR_SRV_HEADER_ID_START + 1291;

    public static final int CONNECTION_POLICY_MANAGER_SET_LAST_ACTIVE_STATE_DEVICE
            = DEV_MGR_SRV_HEADER_ID_START + 1292;

    public static final int CONNECTION_POLICY_MANAGER_ADD_CONNECT_HFP_TO_QUEUE
            = DEV_MGR_SRV_HEADER_ID_START + 1294;

    public static final int CONNECTION_POLICY_MANAGER_REMOVE_LEAST_USED_DEVICE
            = DEV_MGR_SRV_HEADER_ID_START + 1295;

    public static final int CONNECTION_POLICY_MANAGER_CHANGE_PROFILE_CONNECTION_STATE_DEVICE
            = DEV_MGR_SRV_HEADER_ID_START + 1296;

    public static final int CONNECTION_POLICY_MANAGER_CHANGE_PROFILE_CONNECTION_STATE
            = DEV_MGR_SRV_HEADER_ID_START + 1297;
    public static final int CONNECTION_POLICY_MANAGER_DEVICE_ON_A2DP_PROXY_OBTAINED
            = DEV_MGR_SRV_HEADER_ID_START + 1301;
    public static final int CONNECTION_POLICY_MANAGER_DEVICE_ON_PBAP_PROXY_OBTAINED
            = DEV_MGR_SRV_HEADER_ID_START + 1302;
    public static final int CONNECTION_POLICY_MANAGER_DEVICE_ON_HFP_PROXY_OBTAINED
            = DEV_MGR_SRV_HEADER_ID_START + 1303;
    public static final int CPM_IS_ALL_PROXY_OBTND_VALUE
            = DEV_MGR_SRV_HEADER_ID_START + 1304;

    public static final int CONNECTION_POLICY_MANAGER_PROCESS_PROJECTION_PROFILE_TYPES
            = DEV_MGR_SRV_HEADER_ID_START + 1305;

    public static final int CONNECTION_POLICY_MANAGER_PROCESS_PROJECTION_PROFILE_TYPES_REQ
            = DEV_MGR_SRV_HEADER_ID_START + 1306;

    public static final int CONNECTION_POLICY_MANAGER_PROCESS_PROJECTION_PROFILE_TYPES_DEVICE
            = DEV_MGR_SRV_HEADER_ID_START + 1307;

    public static final int CONNECTION_POLICY_MANAGER_CHANGE_DEVICE_CONNECTION_STATUS_DEVICE
            = DEV_MGR_SRV_HEADER_ID_START + 1308;

    public static final int CONNECTION_POLICY_MANAGER_CHANGE_DEVICE_CONNECTION_STATUS
            = DEV_MGR_SRV_HEADER_ID_START + 1309;

    public static final int CONNECTION_POLICY_MANAGER_DELETE_DEVICE_AND_NOTIFY
            = DEV_MGR_SRV_HEADER_ID_START + 1310;

    public static final int CONNECTION_POLICY_MANAGER_GET_LAST_CONNECTION_TYPE
            = DEV_MGR_SRV_HEADER_ID_START + 1311;

    public static final int CONNECTION_POLICY_MANAGER_REMOVE_DEVICE_FROM_DB
            = DEV_MGR_SRV_HEADER_ID_START + 1312;

    public static final int CONNECTION_POLICY_MANAGER_NOTIFY_DELETION
            = DEV_MGR_SRV_HEADER_ID_START + 1314;

    public static final int CPM_NOTIF_PERS_ACC_CHANGED_STATUS = DEV_MGR_SRV_HEADER_ID_START + 1315;
    public static final int CONNECTION_POLICY_MANAGER_AUTO_CONNECT_REQUEST_ON_PROXY_OBTAIN_CALL_CHECK_USB
            = DEV_MGR_SRV_HEADER_ID_START + 1317;

    public static final int DM_CM_IS_WIRED_OPREATION
            = DEV_MGR_SRV_HEADER_ID_START + 1320;

    public static final int DM_CM_IS_PROJECTION_DEVICE_ACTIVE_DEVICE_ID
            = DEV_MGR_SRV_HEADER_ID_START + 1321;

    public static final int DM_CM_IS_PROJECTION_DEVICE_ACTIVE
            = DEV_MGR_SRV_HEADER_ID_START + 1322;

    public static final int DEV_MGR_SRV_CM_HANDLE_PROJECTION_ALREADY_ACTIVE_FOR_SAME_DEVICE
            = DEV_MGR_SRV_HEADER_ID_START + 1323;

    public static final int DM_CM_IS_WIRED_OPREATION_TYPE
            = DEV_MGR_SRV_HEADER_ID_START + 1324;

    public static final int CONNECTION_POLICY_MANAGER_PERFORM_STOP_PROJECTION
            = DEV_MGR_SRV_HEADER_ID_START + 1325;
    public static final int CPM_CLEAR_CONN_PROGRESS_DEV_ID
            = DEV_MGR_SRV_HEADER_ID_START + 1326;
    public static final int CPM_CLEAR_CONN_PROGRESS_CONN_MNGR_ID
            = DEV_MGR_SRV_HEADER_ID_START + 1327;
    public static final int CPM_GET_USER_CLICKED_PROJECTION_STATUS
            = DEV_MGR_SRV_HEADER_ID_START + 1328;

    public static final int CONNECTION_POLICY_MANAGER_IS_PROJECTION_ACTIVE
            = DEV_MGR_SRV_HEADER_ID_START + 1329;

    public static final int CONNECTION_POLICY_MANAGER_IS_PROJECTION_ACTIVE_DEVICE
            = DEV_MGR_SRV_HEADER_ID_START + 1330;

    public static final int CONNECTION_POLICY_MANAGER_BROADCAST_PROJECTION_STATUS
            = DEV_MGR_SRV_HEADER_ID_START + 1331;

    public static final int CPM_ON_PROJECTION_MODE_ACT_CAP_CHANGE_CAP
            = DEV_MGR_SRV_HEADER_ID_START + 1332;

    public static final int CONNECTION_POLICY_MANAGER_CHECK_DEVICE_BT_SUPPORT
            = DEV_MGR_SRV_HEADER_ID_START + 1333;

    public static final int CONNECTION_POLICY_MANAGER_CHECK_DEVICE_BT_SUPPORT_DEVICE
            = DEV_MGR_SRV_HEADER_ID_START + 1334;

    public static final int CONNECTION_POLICY_MANAGER_PROCESS_UNPAIR_REQUEST
            = DEV_MGR_SRV_HEADER_ID_START + 1335;

    public static final int CONNECTION_POLICY_MANAGER_REMOVE_BT_SUPPORTING_PROFILES
            = DEV_MGR_SRV_HEADER_ID_START + 1336;

    public static final int CONNECTION_POLICY_MANAGER_IS_USB_PROJECTION_SUPPORTED
            = DEV_MGR_SRV_HEADER_ID_START + 1337;

    public static final int CONNECTION_POLICY_MANAGER_DISCONNECT_AND_REMOVE_DEVICE_FROM_CMS
            = DEV_MGR_SRV_HEADER_ID_START + 1338;

    public static final int CONNECTION_POLICY_MANAGER_IS_USB_PROJECTION_SUPPORTED_DEVICE
            = DEV_MGR_SRV_HEADER_ID_START + 1339;

    public static final int CONNECTION_POLICY_MANAGER_IS_DEVICE_ANDROID_FW =
            DEV_MGR_SRV_HEADER_ID_START + 1340;

    public static final int CONNECTION_POLICY_MANAGER_SET_LAST_CONNECTED_PHONE_LIST_NULL =
            DEV_MGR_SRV_HEADER_ID_START + 1341;


    public static final int DEV_MGR_SRV_ON_START_COMMAND_HANDLER =
            DEV_MGR_SRV_HEADER_ID_START + 1343;

    public static final int DEVICE_DB_UPGRADED_TO_VERSION_TWO = DEV_MGR_SRV_HEADER_ID_START + 1344;

    public static final int DEVICE_INFO_HANDLER_CURSOR_NULL = DEV_MGR_SRV_HEADER_ID_START + 1345;

    public static final int DEV_INFO_DEVICE_LIST_LISTENER_NULL = DEV_MGR_SRV_HEADER_ID_START + 1346;

    public static final int DEVICE_LIST_CALL_BACKS_IS_NULL = DEV_MGR_SRV_HEADER_ID_START + 1347;

    public static final int CONNECTION_POLICY_MANGER_BT_STATUS_OFF = DEV_MGR_SRV_HEADER_ID_START
            + 1348;

    public static final int DEVICE_INFO_DB_ON_UPGRADED_VERSION = DEV_MGR_SRV_HEADER_ID_START
            + 1349;

    public static final int CONNECTION_POLICY_MANAGER_DEVICE_NOT_ADDED_TO_LIST =
            DEV_MGR_SRV_HEADER_ID_START + 1350;


    public static final int CONNECTION_MANAGER_REQUEST_PROJECTION_DIRECTLY_CHARGE_ONLY =
            DEV_MGR_SRV_HEADER_ID_START + 1352;

    public static final int CONNECTION_MANAGER_CHECK_DEVICE_HAS_CAPABILITY =
            DEV_MGR_SRV_HEADER_ID_START + 1353;

    public static final int CONNECTION_MANAGER_CHECK_DEVICE_HAS_CAPABILITIES =
            DEV_MGR_SRV_HEADER_ID_START + 1354;

    public static final int CONNECTION_MANAGER_REQUEST_PROJECTION_BY_TYPE_NO_CAP_OR_DISABLED =
            DEV_MGR_SRV_HEADER_ID_START + 1355;

    public static final int CONNECTION_MANAGER_REQUEST_PROJECTION_BY_TYPE =
            DEV_MGR_SRV_HEADER_ID_START + 1356;

    public static final int CONNECTION_POLICY_MANAGER_NOTIFY_PAIRING_SUCCESS_STATUS_DEVICE =
            DEV_MGR_SRV_HEADER_ID_START + 1357;

    public static final int CONNECTION_MANAGER_REQUEST_CLICKED_WIFI_START_PROJECTION_OPERATION =
            DEV_MGR_SRV_HEADER_ID_START + 1358;

    public static final int CONNECTION_MANAGER_REQUEST_CLICKED_WIFI_START_PROJECTION_USB_DEVICE =
            DEV_MGR_SRV_HEADER_ID_START + 1359;

    public static final int CONNECTION_MANAGER_REQUEST_CLICKED_WIFI_START_PROJECTION_HFP_FOUND =
            DEV_MGR_SRV_HEADER_ID_START + 1360;

    public static final int CONNECTION_MANAGER_REQUEST_CLICKED_WIFI_START_PROJECTION_CAPABILITIES =
            DEV_MGR_SRV_HEADER_ID_START + 1361;

    public static final int CONNECTION_MANAGER_REQUEST_CLICKED_WIFI_START_PROJECTION =
            DEV_MGR_SRV_HEADER_ID_START + 1362;

    public static final int CONNECTION_MANAGER_IS_WIRED_PROJECTION =
            DEV_MGR_SRV_HEADER_ID_START + 1363;

    public static final int CONNECTION_POLICY_MANAGER_ON_PROJ_PROF_STATUS_CHANGED_NOT_DISCONNECT_PROJ =
            DEV_MGR_SRV_HEADER_ID_START + 1364;

    public static final int CONNECTION_POLICY_MANAGER_GET_ACTIVE_CAP =
            DEV_MGR_SRV_HEADER_ID_START + 1365;

    public static final int CONNECTION_POLICY_MANAGER_GET_ACTIVE_CAP_DEVICE =
            DEV_MGR_SRV_HEADER_ID_START + 1366;
    public static final int CONNECTION_POLICY_MANAGER_CHK_LAST_MODE_CONN_MNGR_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1369;
    public static final int CONNECTION_POLICY_MANAGER_AUTO_CONNECT_BT_DEVICES_IS_AUTO_CONNECTION_NEEDED
            = DEV_MGR_SRV_HEADER_ID_START + 1370;
    public static final int CPM_AUTO_CONNECT_BT_DEVICES_UNWANTED_AUTO_CONNECTION
            = DEV_MGR_SRV_HEADER_ID_START + 1371;
    public static final int DMS_CPM_ENABLE_SCAN_MODE_STATUS
            = DEV_MGR_SRV_HEADER_ID_START + 1373;
    public static final int DMS_CPM_ENABLE_SCAN_MODE_AVOID_AUTO_CONN
            = DEV_MGR_SRV_HEADER_ID_START + 1374;
    public static final int DMS_CPM_ENABLE_SCAN_DISCOVERY_POPUP_STATUS
            = DEV_MGR_SRV_HEADER_ID_START + 1375;
    public static final int DMS_CPM_ENABLE_SCAN_MODE_SCAN_MODE_NONE_OR_POPUP
            = DEV_MGR_SRV_HEADER_ID_START + 1376;
    public static final int DMS_CPM_ENABLE_SCAN_MODE_CALL
            = DEV_MGR_SRV_HEADER_ID_START + 1377;
    public static final int DM_SRV_BIND_ESM_SRV_MNGR
            = DEV_MGR_SRV_HEADER_ID_START + 1378;
    public static final int DM_SRV_BIND_ESM_SRV_MNGR_SRV_CONNECTED
            = DEV_MGR_SRV_HEADER_ID_START + 1379;
    public static final int DM_SRV_BIND_ESM_SRV_MNGR_SRV_DISCONNECTED
            = DEV_MGR_SRV_HEADER_ID_START + 1380;

    public static final int CONNECTION_MANGER_IS_REQUEST_CONN_MANAGER_ID =
            DEV_MGR_SRV_HEADER_ID_START + 1381;
    public static final int CONNECTION_MANGER_IS_REQUEST_ONGOING_ON_OTHER_DEVICE =
            DEV_MGR_SRV_HEADER_ID_START + 1382;

    public static final int HUL_TOP_ACTIVITY_PACKAGE_NAME
            = DEV_MGR_SRV_HEADER_ID_START + 1384;
    public static final int HUL_IS_PROJECTION_SCREEN_SHOWING
            = DEV_MGR_SRV_HEADER_ID_START + 1385;
    public static final int HUL_REGISTER_TASK_LISTENER_FAILED
            = DEV_MGR_SRV_HEADER_ID_START + 1386;
    public static final int HUL_TOP_ACTIVITY = DEV_MGR_SRV_HEADER_ID_START + 1387;
    public static final int CPM_SWITCH_POPUP_NO_PRESSED = DEV_MGR_SRV_HEADER_ID_START + 1388;
    public static final int CM_GET_DMM_SHOW_STATUS = DEV_MGR_SRV_HEADER_ID_START + 1389;

    public static final int DEVICE_INFO_HANDLER_LAST_PAIRING_CURSOR_NULL =
            DEV_MGR_SRV_HEADER_ID_START + 1390;

    public static final int DEVICE_INFO_HANDLER_DISCONN_COUNT_CURSOR_NULL =
            DEV_MGR_SRV_HEADER_ID_START + 1391;
    public static final int DEVICE_INFO_HANDLER_MAX_IGNITION_CURSOR_NULL =
            DEV_MGR_SRV_HEADER_ID_START + 1392;
    public static final int DEVICE_INFO_HANDLER_USB_SERIAL_CURSOR_NULL =
            DEV_MGR_SRV_HEADER_ID_START + 1393;
    public static final int DEVICE_INFO_HANDLER_UNIQUE_ID_CURSOR_NULL =
            DEV_MGR_SRV_HEADER_ID_START + 1394;
    public static final int DEVICE_INFO_HANDLER_DEVICE_FAV_IN_CURSOR_NULL =
            DEV_MGR_SRV_HEADER_ID_START + 1395;
    public static final int DEVICE_INFO_HANDLER_CHECK_DEVICE_IN_DB_CURSOR_NULL =
            DEV_MGR_SRV_HEADER_ID_START + 1396;
    public static final int DEVICE_INFO_HANDLER_GET_DEVICE_LIST_CURSOR_NULL =
            DEV_MGR_SRV_HEADER_ID_START + 1397;
    public static final int DEVICE_INFO_HANDLER_CHECK_FAV_CURSOR_NULL =
            DEV_MGR_SRV_HEADER_ID_START + 1398;
    public static final int DEVICE_INFO_HANDLER_GET_SETTINGS_CURSOR_NULL =
            DEV_MGR_SRV_HEADER_ID_START + 1399;
    public static final int DEVICE_INFO_HANDLER_CONN_PROFILES_CURSOR_NULL =
            DEV_MGR_SRV_HEADER_ID_START + 1400;
    public static final int DEVICE_INFO_HANDLER_GET_SUPPORT_PROFILES_CURSOR_NULL =
            DEV_MGR_SRV_HEADER_ID_START + 1401;
    public static final int DEVICE_INFO_HANDLER_GET_PROFILE_ENABLE_CURSOR_NULL =
            DEV_MGR_SRV_HEADER_ID_START + 1402;

    public static final int CONNECTION_POLICY_MANAGER_GET_BT_ON_STATUS =
            DEV_MGR_SRV_HEADER_ID_START + 1403;

    public static final int CONNECTION_POLICY_MANAGER_STOP_AUTO_CONNECTION_AFTER_VALIDATION =
            DEV_MGR_SRV_HEADER_ID_START + 1404;

    public static final int BT_PROFILE_QUEUE_HANDLER_CLEAR_CONNECTION_PROGRESS =
            DEV_MGR_SRV_HEADER_ID_START + 1407;

    public static final int DISM_IS_FULL_STATE_TIMER_EXPIRED =
            DEV_MGR_SRV_HEADER_ID_START + 1409;

    public static final int DISM_SYSTEM_FULL_STATE_TIMER_EXPIRED =
            DEV_MGR_SRV_HEADER_ID_START + 1410;

    public static final int DISM_SYSTEM_FULL_STATE_TIMER_RUNNABLE =
            DEV_MGR_SRV_HEADER_ID_START + 1411;

    public static final int DISM_PREVIOUS_STATE =
            DEV_MGR_SRV_HEADER_ID_START + 1412;

    public static final int CONNECTION_POLICY_MANAGER_IS_IGNITION_STATUS_ON =
            DEV_MGR_SRV_HEADER_ID_START + 1413;

    public static final int DISM_IS_LAST_MODE_ALREADY_TRIGGERED =
            DEV_MGR_SRV_HEADER_ID_START + 1414;

    public static final int DISM_SET_LAST_MODE_TRIGGER_STATUS =
            DEV_MGR_SRV_HEADER_ID_START + 1415;

    public static final int DISM_CLEAR_LAST_MODE_TRIGGER_STATUS =
            DEV_MGR_SRV_HEADER_ID_START + 1416;

    public static final int CONNECTION_MANGER_CLEAR_PROJECTION_REQUESTED_LIST =
            DEV_MGR_SRV_HEADER_ID_START + 1417;

    public static final int CPM_FETCH_UUIDS_WITH_SDP =
            DEV_MGR_SRV_HEADER_ID_START + 1419;

    public static final int CONNECTION_POLICY_MANAGER_CHECK_USB_CONNECTION_STATUS_DISM_NOT_READY =
            DEV_MGR_SRV_HEADER_ID_START + 1420;

    public static final int CPM_STOP_ACTIVE_PROJECTION =
            DEV_MGR_SRV_HEADER_ID_START + 1421;

    public static final int CPM_INITIALIZE_PAIRED_DEVICE_LIST_BONDED_DEVICES_SIZE =
            DEV_MGR_SRV_HEADER_ID_START + 1422;

    public static final int CONNECTION_POLICY_MANGER_IS_TIMER_EXPIRED =
            DEV_MGR_SRV_HEADER_ID_START + 1423;

    public static final int CONNECTION_MANGER_CHECK_PENDING_WIRED_PROJECTION =
            DEV_MGR_SRV_HEADER_ID_START + 1424;

    public static final int CONNECTION_MANGER_PROCESS_PENDING_WIRED_PROJECTION =
            DEV_MGR_SRV_HEADER_ID_START + 1425;

    public static final int CONNECTION_POLICY_MANGER_PENDING_WIRED_INFO_CLEARED =
            DEV_MGR_SRV_HEADER_ID_START + 1426;

    public static final int CPM_INTERMEDIATE_PROCESS_DEVICE =
            DEV_MGR_SRV_HEADER_ID_START + 1427;

    public static final int CPM_INTERMEDIATE_PROCESS_CONNECTION_MAP =
            DEV_MGR_SRV_HEADER_ID_START + 1428;

    public static final int CM_CHECK_UNKNOWN_DEVICE_CAPABILITY =
            DEV_MGR_SRV_HEADER_ID_START + 1429;

    public static final int CM_CAPABILITY_CHANGE_FOR_UNKNOWN_DEVICE =
            DEV_MGR_SRV_HEADER_ID_START + 1430;


    public static final int USER_CLICKED_PROJECTION =
            DEV_MGR_SRV_HEADER_ID_START + 1440;

    public static final int CPM_CHANGE_CHARGE_ONLY_MODE_DEVICE =
            DEV_MGR_SRV_HEADER_ID_START + 1441;

    public static final int CPM_CHANGE_CHARGE_ONLY_MODE =
            DEV_MGR_SRV_HEADER_ID_START + 1442;

    public static final int CPM_PROJ_SWITCH_POPUP_YES_IS_STOP_PROJ_REQUIRED =
            DEV_MGR_SRV_HEADER_ID_START + 1443;

    public static final int CPM_SHOW_OR_HIDE_PROJ_DM_CON_MNGR_NULL =
            DEV_MGR_SRV_HEADER_ID_START + 1445;
    public static final int CPM_IS_PROJ_ON_TOP_STATUS =
            DEV_MGR_SRV_HEADER_ID_START + 1446;
    public static final int CPM_SHOW_OR_HIDE_PROJ_SWITCHED_TO_PROJ =
            DEV_MGR_SRV_HEADER_ID_START + 1447;
    public static final int CPM_SHOW_OR_HIDE_PROJ_SWITCHED_TO_NATIVE =
            DEV_MGR_SRV_HEADER_ID_START + 1448;

    public static final int CM_CANCEL_PROJECTION_REQUEST
            = DEV_MGR_SRV_HEADER_ID_START + 1449;
    public static final int BT_PROFILE_QUEUE_HANDLER_REMOVE_PROJECTION_FROM_QUEUE
            = DEV_MGR_SRV_HEADER_ID_START + 1450;
    public static final int BT_PROFILE_QUEUE_HANDLER_IS_CANCEL_REQUIRED
            = DEV_MGR_SRV_HEADER_ID_START + 1451;
    public static final int BT_PROFILE_QUEUE_HANDLER_IS_CANCEL_REQUIRED_DEVICEID
            = DEV_MGR_SRV_HEADER_ID_START + 1453;
    public static final int BT_PROFILE_QUEUE_HANDLER_PROCESS_CANCEL_PROJECT_REQUEST
            = DEV_MGR_SRV_HEADER_ID_START + 1455;
    public static final int BT_PROFILE_QUEUE_HANDLER_NUMBER_FORMAT_EXCEPTION
            = DEV_MGR_SRV_HEADER_ID_START + 1456;
    public static final int CM_CANCEL_PROJECTION_CMSMANAGER_NULL_OBJECT
            = DEV_MGR_SRV_HEADER_ID_START + 1457;
    public static final int CONNECTION_POLICY_MANAGER_UPDATE_BT_ADDRESS_UPDATED_CM_ID =
            DEV_MGR_SRV_HEADER_ID_START + 1458;
    public static final int CM_NO_PRJN_RQST_ONGOING = DEV_MGR_SRV_HEADER_ID_START + 1461;
    public static final int BT_Q_HANDLR_IS_ANY_PROJECTION_ONGOING_SIZE
            = DEV_MGR_SRV_HEADER_ID_START + 1462;
    public static final int BT_Q_HANDLR_IS_ANY_PROJECTION_ONGOING_STATUS
            = DEV_MGR_SRV_HEADER_ID_START + 1463;

    public static final int DLM_SET_CONNECTION_MANAGER_ID =
            DEV_MGR_SRV_HEADER_ID_START + 1464;

    public static final int DLM_SET_CONNECTION_MANAGER_ID_DEVICE =
            DEV_MGR_SRV_HEADER_ID_START + 1465;

    public static final int USER_CLICKED_PROJECTION_TYPE =
            DEV_MGR_SRV_HEADER_ID_START + 1466;

    public static final int CPM_IS_WIFI_AA_SUPPORTED =
            DEV_MGR_SRV_HEADER_ID_START + 1467;

    public static final int CONNECTION_POLICY_MANGER_HFP_DISCONNECTION_CHECKING =
            DEV_MGR_SRV_HEADER_ID_START + 1468;

    public static final int CONNECTION_POLICY_MANGER_HFP_DISCONNECTION_CALLED =
            DEV_MGR_SRV_HEADER_ID_START + 1469;


    public static final int CPM_REQUEST_PROJECTION_LAST_MODE =
            DEV_MGR_SRV_HEADER_ID_START + 1470;

    public static final int CPM_IS_PROJECTION_ENABLED =
            DEV_MGR_SRV_HEADER_ID_START + 1471;

    public static final int CM_REQUEST_PROJECTION_IGNORE_ENABLE_STATUS_NO_CAP =
            DEV_MGR_SRV_HEADER_ID_START + 1472;


    public static final int CM_GET_PRJN_ACTV_WRD_CMS_MNGR_NULL =
            DEV_MGR_SRV_HEADER_ID_START + 1473;
    public static final int CM_GET_PRJN_ACTV_WRD_CMS_MNGR_NO_CAPABILITY
            = DEV_MGR_SRV_HEADER_ID_START + 1474;
    public static final int CM_GET_PRJN_ACTV_WRD_CMS_MNGR_PROFILE
            = DEV_MGR_SRV_HEADER_ID_START + 1475;
    public static final int CM_GET_PRJN_ACTV_WRD_CMS_MNGR_DEV_ID
            = DEV_MGR_SRV_HEADER_ID_START + 1476;

    public static final int CONNECTION_POLICY_MANAGER_FORCE_UPDATE_CAPABILITIES
            = DEV_MGR_SRV_HEADER_ID_START + 1481;
    public static final int CONNECTION_POLICY_MANAGER_FORCE_UPDATE_CAPABILITIES_REQUESTED
            = DEV_MGR_SRV_HEADER_ID_START + 1482;
    public static final int CONNECTION_POLICY_MANAGER_FORCE_UPDATE_CAPABILITIES_DEVICE_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1483;
    public static final int CONNECTION_POLICY_MANAGER_FORCE_UPDATE_CAPABILITIES_CM_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1485;
    public static final int CONNECTION_POLICY_MANAGER_FORCE_UPDATE_CAPABILITIES_DEVICE_DATA_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1486;
    public static final int CONNECTION_POLICY_MANAGER_FORCE_UPDATE_CAPABILITIES_IAP2_NOT_SUPPORTED
            = DEV_MGR_SRV_HEADER_ID_START + 1487;
    public static final int BT_PROFILE_QUEUE_HANDLER_IS_PROJECTION_PROCESSING =
            DEV_MGR_SRV_HEADER_ID_START + 1489;
    public static final int CPM_GET_OWN_PHONE_NUMBER_DEVICE_ID_NULL =
            DEV_MGR_SRV_HEADER_ID_START + 1490;

    public static final int CPM_GET_OWN_PHONE_NUMBER_DEVICE_DATA_NULL =
            DEV_MGR_SRV_HEADER_ID_START + 1491;

    public static final int CPM_GET_OWN_PHONE_NUMBER =
            DEV_MGR_SRV_HEADER_ID_START + 1492;

    public static final int DEV_MGR_SRV_DEVICE_STATUS_MANAGER_CONNECTED_DEVICE_SUBSCRIBER_INFO =
            DEV_MGR_SRV_HEADER_ID_START + 1493;

    public static final int CONNECTION_POLICY_MANAGER_SET_PREVIOUS_DISCONNECTED_DEVICE_ID =
            DEV_MGR_SRV_HEADER_ID_START + 1494;

    public static final int CONNECTION_POLICY_MANAGER_SET_PREVIOUS_DISCONNECT_STATUS =
            DEV_MGR_SRV_HEADER_ID_START + 1495;

    public static final int CONNECTION_POLICY_MANAGER_SET_PREVIOUS_DISCONNECT_PROFILE =
            DEV_MGR_SRV_HEADER_ID_START + 1496;
    public static final int CONNECTION_POLICY_MANAGER_CLEAR_LAST_HFP_DISCONNECTED_DATA =
            DEV_MGR_SRV_HEADER_ID_START + 1497;
    public static final int CONNECTION_POLICY_MANAGER_SET_LAST_HFP_DISCONNECTED_DATA =
            DEV_MGR_SRV_HEADER_ID_START + 1498;
    public static final int CONNECTION_POLICY_MANAGER_IS_HFP_CONNECTED_TO_HU_DEVICE_ID =
            DEV_MGR_SRV_HEADER_ID_START + 1499;
    public static final int CONNECTION_POLICY_MANAGER_IS_HFP_CONNECTED_TO_HU =
            DEV_MGR_SRV_HEADER_ID_START + 1500;

    public static final int DMS_DEVICE_INFO_DB_HANDLER_GET_LARGEST_ACTIVE_TIME_SQL_EXCEPTION
            = DEV_MGR_SRV_HEADER_ID_START + 1501;
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_GET_LARGEST_ACTIVE_TIME_VALUE
            = DEV_MGR_SRV_HEADER_ID_START + 1502;
    public static final int DMS_DEVICE_INFO_DB_HANDLER_SET_LARGEST_ACTIVE_TIME_DEFAULT_FINAL
            = DEV_MGR_SRV_HEADER_ID_START + 1504;
    public static final int DMS_DEVICE_INFO_DB_HANDLER_SET_LARGEST_ACTIVE_TIME_DEVICE
            = DEV_MGR_SRV_HEADER_ID_START + 1505;
    public static final int DMS_DI_DB_HANDLER_RESET_ACTIVE_TIME_AFFECTED_ROWS_ENTER
            = DEV_MGR_SRV_HEADER_ID_START + 1506;
    public static final int DMS_DEVICE_INFO_DB_HANDLER_RESET_ACTIVE_TIME_AFFECTED_ROWS
            = DEV_MGR_SRV_HEADER_ID_START + 1507;
    public static final int DMS_CPM_UPDATE_BT_ADDRESS_ACTIVE_PROFILE_TYPE
            = DEV_MGR_SRV_HEADER_ID_START + 1508;
    public static final int DMS_DEVICE_INFO_DB_HANDLER_SET_LARGEST_ACTIVE_TIME_STAMP
            = DEV_MGR_SRV_HEADER_ID_START + 1509;
    public static final int DMS_CPM_SET_ACTIVE_PROJECTION_STATE_DEVICE_DATA
            = DEV_MGR_SRV_HEADER_ID_START + 1510;
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_GET_LARGEST_ACTIVE_TIME
            = DEV_MGR_SRV_HEADER_ID_START + 1511;
    public static final int CM_IS_ANY_PROJECTION_RQST_ONGOING
            = DEV_MGR_SRV_HEADER_ID_START + 1512;
    public static final int BT_PROFILE_QUEUE_HANDLER_UPDATE_CONNECTION_PROGRESS =
            DEV_MGR_SRV_HEADER_ID_START + 1513;

    public static final int DEV_MGR_SRV_CON_MGR_IS_USB_CONNECTED_DEVICE_STATUS
            = DEV_MGR_SRV_HEADER_ID_START + 1519;

    public static final int CON_POLICY_MNGR_HANDLE_PBAP_CONNECT =
            DEV_MGR_SRV_HEADER_ID_START + 1521;
    public static final int CON_POLICY_MNGR_AUTO_DOWNLOAD_STATE =
            DEV_MGR_SRV_HEADER_ID_START + 1522;
    public static final int CON_POLICY_MNGR_DOWNLOAD_STATE = DEV_MGR_SRV_HEADER_ID_START + 1523;
    public static final int CON_POLICY_MNGR_HANDLE_PBAP_CONNECT_DEVICE_ID_NULL =
            DEV_MGR_SRV_HEADER_ID_START + 1524;

    public static final int CONNECTION_POLICY_MANAGER_REMOVE_LEAST_USED_DEVICE_DEVICE_DATA
            = DEV_MGR_SRV_HEADER_ID_START + 1526;
    public static final int CPM_PROJECTION_REQUEST_ONGOING_STATUS
            = DEV_MGR_SRV_HEADER_ID_START + 1527;
    public static final int CPM_PROJECTION_REQUEST_ONGOING_DEVICEID
            = DEV_MGR_SRV_HEADER_ID_START + 1528;
    public static final int CPM_GET_ACTIVE_PROJ_PROFILE
            = DEV_MGR_SRV_HEADER_ID_START + 1529;
    public static final int CPM_IS_IN_USB_LIST
            = DEV_MGR_SRV_HEADER_ID_START + 1532;
    public static final int CPM_CHK_LST_MODE_CAPABILITIES
            = DEV_MGR_SRV_HEADER_ID_START + 1533;
    public static final int CONNECTION_MANAGER_IS_PROJECTION_STOP
            = DEV_MGR_SRV_HEADER_ID_START + 1534;

    public static final int CPM_REQUEST_PROJECTION_LAST_MODE_DEVICE_NOT_IN_CMS
            = DEV_MGR_SRV_HEADER_ID_START + 1535;

    public static final int BPQH_START_TIMER
            = DEV_MGR_SRV_HEADER_ID_START + 1536;

    public static final int CPM_REQUEST_PROJECTION_LAST_MODE_DEVICE
            = DEV_MGR_SRV_HEADER_ID_START + 1537;

    public static final int CPM_CHECK_LAST_PROJECTION_ACTIVE_CHARGE_ONLY_OR_DEVICE_NOT_IN_CMS
            = DEV_MGR_SRV_HEADER_ID_START + 1538;

    public static final int CPM_CHECK_LAST_PROJECTION_ACTIVE_DEVICE_NOT_FOUND_IN_DM_DB
            = DEV_MGR_SRV_HEADER_ID_START + 1539;

    public static final int CPM_CHECK_LAST_PROJECTION_ACTIVE_DEVICE_FOUND_IN_DM_DB
            = DEV_MGR_SRV_HEADER_ID_START + 1540;


    public static final int BPQH_CLEAR_CONNECTION_PROGRESS_VALUE_CONN_PROGRESS_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1542;

    public static final int BPQH_CLEAR_CONNECTION_PROGRESS_VALUE_DIFF_DEVICE
            = DEV_MGR_SRV_HEADER_ID_START + 1543;

    public static final int CM_IS_NEW_CAP_FOUND_OR_NEW_DEVICE
            = DEV_MGR_SRV_HEADER_ID_START + 1544;

    public static final int CPM_UPDATE_PROJECTION_CAPABILITIES_UPDATED
            = DEV_MGR_SRV_HEADER_ID_START + 1545;

    public static final int CPM_UPDATE_PROJECTION_CAPABILITIES
            = DEV_MGR_SRV_HEADER_ID_START + 1546;

    public static final int CPM_UPDATE_PROJECTION_CAPABILITIES_DEVICE_ID
            = DEV_MGR_SRV_HEADER_ID_START + 1547;

    public static final int CPM_UPDATE_PROJECTION_CAPABILITIES_DEVICE
            = DEV_MGR_SRV_HEADER_ID_START + 1548;

    public static final int CPM_NOTIFY_PROJECTION_CAP_CHANGE
            = DEV_MGR_SRV_HEADER_ID_START + 1549;

    public static final int CM_NEW_CAPABILITY_OR_NEW_DEVICE_ID
            = DEV_MGR_SRV_HEADER_ID_START + 1550;

    public static final int CM_NEW_CAPABILITY_OR_NEW_DEVICE_TYPE
            = DEV_MGR_SRV_HEADER_ID_START + 1551;

    public static final int CM_NEW_CAPABILITY_OR_NEW_DEVICE_CAPABLITIES
            = DEV_MGR_SRV_HEADER_ID_START + 1552;

    public static final int CM_NEW_CAPABILITY_OR_NEW_DEVICE_NEW_CAPABLITIES
            = DEV_MGR_SRV_HEADER_ID_START + 1553;

    public static final int CM_NEW_CAPABILITY_OR_NEW_DEVICE_CMS_CAP_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1554;

    public static final int CM_NEW_CAPABILITY_OR_NEW_DEVICE_PROJ_LIST_EMPTY
            = DEV_MGR_SRV_HEADER_ID_START + 1555;

    public static final int CM_NEW_CAPABILITY_OR_NEW_DEVICE_PROJ_CAP_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1556;

    public static final int CM_NEW_CAPABILITY_OR_NEW_DEVICE_DEVICE_DATA_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1557;

    public static final int CM_NEW_CAPABILITY_OR_NEW_DEVICE_NEW_CAP_FOUND
            = DEV_MGR_SRV_HEADER_ID_START + 1558;

    public static final int CM_NEW_CAPABILITY_OR_NEW_DEVICE_DEV_INFO_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1559;

    public static final int CPM_CHK_AND_CLR_LAST_DATA_STATUS = DEV_MGR_SRV_HEADER_ID_START + 1560;

    public static final int DEV_MGR_SRV_CHECK_DEVICEID_IN_DB_DEVICEID
            = DEV_MGR_SRV_HEADER_ID_START + 1561;


    public static final int DEVICE_INFO_HANDLER_CHECK_DEVICE_IN_DB_COUNT_LESS
            = DEV_MGR_SRV_HEADER_ID_START + 1562;


    public static final int CONNECTION_POLICY_MANAGER_DEVICE_START_IS_DEVICE_IN_DB_ADDRESS
            = DEV_MGR_SRV_HEADER_ID_START + 1563;


    public static final int CONNECTION_POLICY_MANAGER_DEV_START_IS_DEVICE_IN_DB_DEV_DATA_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1564;

    public static final int DEV_MGR_SRV_CHECK_CONNECTION_MANAGER_ID_IN_DB_DEVICEID
            = DEV_MGR_SRV_HEADER_ID_START + 1565;

    public static final int DEVICE_INFO_HANDLER_CHECK_CONNECTION_MANAGER_ID_IN_DB_COUNT_LESS
            = DEV_MGR_SRV_HEADER_ID_START + 1566;

    public static final int DEVICE_INFO_HANDLER_CHECK_CONNECTION_MANAGER_ID_IN_DB_CURSOR_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1567;

    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_CHECK_CONNECTION_MANAGER_ID_ID_IN_DB_SQL_EXCEPTION
            = DEV_MGR_SRV_HEADER_ID_START + 1568;

    public static final int DEVICE_INFO_HANDLER_CHECK_CONNECTION_MANAGER_ID_IN_DB_CURSOR_IS_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1569;

    public static final int DEV_MGR_SRV_CHECK_CM_ID_DB_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1570;

    public static final int DEV_MGR_SRV_CHECK_CONNECTION_MANAGER_ID_IN_DB_STATUS
            = DEV_MGR_SRV_HEADER_ID_START + 1571;

    public static final int DMS_DEVICE_INFO_DB_HANDLER_GET_ACTIVE_STATE_COUNT_DEFAULT
            = DEV_MGR_SRV_HEADER_ID_START + 1572;

    public static final int DMS_DEVICE_INFO_DB_HANDLER_GET_ACTIVE_STATE_COUNT_DEFAULT_FINAL
            = DEV_MGR_SRV_HEADER_ID_START + 1573;

    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_GET_SORTED_DEVICE_LIST
            = DEV_MGR_SRV_HEADER_ID_START + 1574;

    public static final int DEV_MGR_SRV_DI_DB_HANDLER_AFFECTED_ROW_NUM_RESET_CONNECTED_PROFILES
            = DEV_MGR_SRV_HEADER_ID_START + 1575;

    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_RESET_CONN_PROF_SQL_EXCEPTION
            = DEV_MGR_SRV_HEADER_ID_START + 1576;

    public static final int DEV_MGR_SRV_DI_DB_HANDLER_GET_SORTED_DEVICE_LIST_DEVICE
            = DEV_MGR_SRV_HEADER_ID_START + 1577;

    public static final int CPM_PERFORM_CHANGE_PROFILE_ENABLE_STATUS_UPDATED
            = DEV_MGR_SRV_HEADER_ID_START + 1578;


    public static final int CPM_START_AUTO_CONNECTION_TIMER_STARTED
            = DEV_MGR_SRV_HEADER_ID_START + 1580;


    public static final int CPM_UPDATE_PROFILE_ENABLE_STATUS
            = DEV_MGR_SRV_HEADER_ID_START + 1583;

    public static final int CPM_PERFORM_CHANGE_PROFILE_ENABLE_STATUS_DEVICE
            = DEV_MGR_SRV_HEADER_ID_START + 1584;

    public static final int CPM_PERFORM_CHANGE_PROFILE_ENABLE_STATUS
            = DEV_MGR_SRV_HEADER_ID_START + 1585;

    public static final int CPM_HANDLE_START_PROJECTION_WITH_ID
            = DEV_MGR_SRV_HEADER_ID_START + 1586;

    public static final int CPM_NOTIFY_CALLBACKS_NULL_DATA
            = DEV_MGR_SRV_HEADER_ID_START + 1587;

    public static final int CONNECTION_POLICY_MANAGER_DEVICE_ID_BEFORE_MERGE
            = DEV_MGR_SRV_HEADER_ID_START + 1595;
    public static final int CONNECTION_POLICY_MANAGER_MERGED_DEVICE_ID
            = DEV_MGR_SRV_HEADER_ID_START + 1596;
    public static final int CONNECTION_POLICY_MANAGER_MERGED_PROFILE_MAP
            = DEV_MGR_SRV_HEADER_ID_START + 1597;

    public static final int CONNECTION_POLICY_MANAGER_UPDATE_BT_ADDRESS_ACTIVE_CAP
            = DEV_MGR_SRV_HEADER_ID_START + 1601;
    public static final int CPM_UPDATE_BT_ADDRESS_PROJECTION_MAP_BEFORE
            = DEV_MGR_SRV_HEADER_ID_START + 1602;
    public static final int CPM_UPDATE_BT_ADDRESS_INVALID_PROFILE
            = DEV_MGR_SRV_HEADER_ID_START + 1603;
    public static final int CPM_UPDATE_BT_ADDRESS_PROJECTION_MAP_AFTER
            = DEV_MGR_SRV_HEADER_ID_START + 1604;
    public static final int CONNECTION_POLICY_MANAGER_UPDATE_BT_ADDRESS_DEVICE_INFO_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1605;
    public static final int CONNECTION_POLICY_MANAGER_UPDATE_BT_ADDRESS_CAP_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1606;

    public static final int CPM_INITIALIZE_PAIRED_DEVICE_LIST_MISSING_DEVICE_FROM_DB =
            DEV_MGR_SRV_HEADER_ID_START + 1607;

    public static final int CPM_INITIALIZE_PAIRED_DEVICE_LIST_DEVICE_DB_SUPPORTING_PROFILE =
            DEV_MGR_SRV_HEADER_ID_START + 1608;

    public static final int CPM_INITIALIZE_PAIRED_DEVICE_LIST_DEVICE_ADAPTOR_SUPPORTING_PROFILE =
            DEV_MGR_SRV_HEADER_ID_START + 1609;
    public static final int CONNECTION_POLICY_MANAGER_UPDATE_BT_ADDRESS_REMOVE_DND_STATUS
            = DEV_MGR_SRV_HEADER_ID_START + 1610;

    public static final int CM_REQUEST_FORCE_CAPABILITY_UPDATE_WIFI_CAP_FOUND
            = DEV_MGR_SRV_HEADER_ID_START + 1611;

    public static final int CM_REQUEST_FORCE_CAPABILITY_UPDATE_NULL_CAP
            = DEV_MGR_SRV_HEADER_ID_START + 1612;

    public static final int CM_REQUEST_FORCE_CAPABILITY_UPDATE_NULL_DEVICE
            = DEV_MGR_SRV_HEADER_ID_START + 1613;

    public static final int CM_REQUEST_FORCE_CAPABILITY_UPDATE_CMS_MANAGER_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1614;
    public static final int DMS_DI_DB_HANDLER_GET_CONNECTED_PROFILES
            = DEV_MGR_SRV_HEADER_ID_START + 1615;
    public static final int CM_CLR_CONN_PROGRESS_TRIGGERED = DEV_MGR_SRV_HEADER_ID_START + 1616;
    public static final int CPM_IS_ANY_PROJECTION_ACTIVE = DEV_MGR_SRV_HEADER_ID_START + 1617;

    public static final int BT_PROFILE_QUEUE_HANDLER_PROCED_TO_PROJECTION = DEV_MGR_SRV_HEADER_ID_START + 1618;
    public static final int BT_PROFILE_QUEUE_HANDLER_PROCED_TO_PROJECTION_NEW_CONNECTION_PROGRESS
            = DEV_MGR_SRV_HEADER_ID_START + 1619;

    public static final int CPM_CANCEL_TIMER_DEVICE_ID = DEV_MGR_SRV_HEADER_ID_START + 1620;
    public static final int CPM_CANCEL_TIMER_PROFILE_PROCESSING = DEV_MGR_SRV_HEADER_ID_START + 1621;
    public static final int CPM_CANCEL_TIMER_DEVICE_ID_PROCESSING = DEV_MGR_SRV_HEADER_ID_START + 1622;
    public static final int CPM_CANCEL_TIMER_NOT_TRIGGERED = DEV_MGR_SRV_HEADER_ID_START + 1623;
    public static final int CPM_CANCEL_TIMER_CONN_PROGRESS_NULL = DEV_MGR_SRV_HEADER_ID_START + 1624;
    public static final int BT_PROFILE_Q_HANDLER_CANCEL_TIMER = DEV_MGR_SRV_HEADER_ID_START + 1625;
    public static final int BT_PROFILE_Q_HANDLER_NO_TIMER = DEV_MGR_SRV_HEADER_ID_START + 1626;
    public static final int CPM_CANCEL_TIMER_PROFILE = DEV_MGR_SRV_HEADER_ID_START + 1627;

    public static final int CPM_DELETE_DEVICE_AND_NOTIFY_LAST_REMOVED_ID_CLEARED
            = DEV_MGR_SRV_HEADER_ID_START + 1630;

    public static final int CPM_IS_BT_PROFILES_SUPPORTED
            = DEV_MGR_SRV_HEADER_ID_START + 1632;
    public static final int CONNECTION_POLICY_MANAGER_START_ON_PROJECTION_PROFILE_STATUS_CHARGE_ONLY_MODE
            = DEV_MGR_SRV_HEADER_ID_START + 1633;

    public static final int AOSP_LIST_SYNC_REMOVE_DEVICE
            = DEV_MGR_SRV_HEADER_ID_START + 1634;
    public static final int AOSP_LIST_SYNC_REMOVE_DEVICE_ID
            = DEV_MGR_SRV_HEADER_ID_START + 1635;
    public static final int AOSP_LIST_SYNC_CONNECTION_MANAGER_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1636;
    public static final int PP_PROJECTION_SCREEN_SHOWING = DEV_MGR_SRV_HEADER_ID_START + 1637;

    public static final int CPM_CLR_CONN_PROGRESS_TRIGGERED = DEV_MGR_SRV_HEADER_ID_START + 1638;

    public static final int BT_PROFILE_QUEUE_HANDLER_PROCED_TO_PROJECTION_NO_DSCTN_NEEDED
            = DEV_MGR_SRV_HEADER_ID_START + 1639;
    public static final int BT_PROFILE_QUEUE_HANDLER_PROCED_TO_PROJECTION_DSCTN_NEEDED
            = DEV_MGR_SRV_HEADER_ID_START + 1640;
    public static final int CPM_DEVICE_DATA_IS_NULL = DEV_MGR_SRV_HEADER_ID_START + 1641;
    public static final int CONNECTION_MANAGER_IS_IPOD_REQUIRED_CAPABILITIES =
            DEV_MGR_SRV_HEADER_ID_START + 1643;

    public static final int CPM_SWITCH_POPUP_CLICK
            = DEV_MGR_SRV_HEADER_ID_START + 1645;

    public static final int DCM_NOTIFY_SWITCH_POPUP_ACTION
            = DEV_MGR_SRV_HEADER_ID_START + 1646;

    public static final int DCM_NOTIFY_SWITCH_POPUP_ACTION_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1647;

    public static final int CPM_SWITCH_POPUP_CLICK_INVALID_TYPE
            = DEV_MGR_SRV_HEADER_ID_START + 1648;

    public static final int CONNECTION_MANAGER_CHECK_IS_PROJECTION_REQUEST_ONGOING
            = DEV_MGR_SRV_HEADER_ID_START + 1650;

    public static final int DEV_MGR_CONN_POLICY_MGR_CHECK_UPDATE_PBAP_STATUS_HFP_COUNT
            = DEV_MGR_SRV_HEADER_ID_START + 1653;

    public static final int DEV_MGR_CPM_CHECK_UPDATE_PBAP_STATUS_DEVICE
            = DEV_MGR_SRV_HEADER_ID_START + 1654;

    public static final int BT_PROFILE_QUEUE_HANDLER_PROCEED_PROJECTION_STATUS
            = DEV_MGR_SRV_HEADER_ID_START + 1655;

    public static final int BT_PROFILE_QUEUE_HANDLER_PROCEED_PROJECTION_STATUS_NEW_CONNECTION_PROGRESS
            = DEV_MGR_SRV_HEADER_ID_START + 1656;

    public static final int CPM_ON_WIFI_TURNED_ON
            = DEV_MGR_SRV_HEADER_ID_START + 1657;

    public static final int CPM_ON_WIFI_TURNED_ON_NOT_TARGET_DEVICE_OR_TIMER_NOT_RUNNING
            = DEV_MGR_SRV_HEADER_ID_START + 1658;

    public static final int CPM_ON_WIFI_TURNED_ON_AUTO_CONNECTION_RESUMED
            = DEV_MGR_SRV_HEADER_ID_START + 1659;

    public static final int CPM_ON_WIFI_TURNED_ON_AUTO_CONNECTION_NOT_RESUMED
            = DEV_MGR_SRV_HEADER_ID_START + 1660;

    public static final int CM_REQ_FORCE_CAP_UPDATE_CALL_CHANGED_STATUS =
            DEV_MGR_SRV_HEADER_ID_START + 1661;

    public static final int CONNECTION_POLICY_MANAGER_SHOW_DEVICE_UNAVAILABLE_POPUP =
            DEV_MGR_SRV_HEADER_ID_START + 1662;

    public static final int CONNECTION_POLICY_MANAGER_ACL_DISCONNECTED_ON =
            DEV_MGR_SRV_HEADER_ID_START + 1663;

    public static final int DEV_MGR_CONN_POLICY_MGR_IS_MAX_HFP_CONNECTED_EXCLUDED_DEVICEID =
            DEV_MGR_SRV_HEADER_ID_START + 1664;

    public static final int DEV_MGR_CONN_POLICY_MGR_IS_MAX_HFP_CONNECTED_EXCLUDED =
            DEV_MGR_SRV_HEADER_ID_START + 1665;

    public static final int DEV_MGR_CONN_POLICY_MGR_IS_MAX_BTSA_CONNECTED_EXCLUDED_DEVICEID =
            DEV_MGR_SRV_HEADER_ID_START + 1666;

    public static final int DEV_MGR_CONN_POLICY_MGR_IS_MAX_BTSA_CONNECTED_EXCLUDED =
            DEV_MGR_SRV_HEADER_ID_START + 1667;

    public static final int DEV_MGR_SRV_DEVICE_START_ON_BTSA_STATUS_CHANGED_DISCONN_STATUS =
            DEV_MGR_SRV_HEADER_ID_START + 1668;

    public static final int DEV_MGR_CONN_POLICY_MGR_REJECT_CONNECTION_DEVICEID =
            DEV_MGR_SRV_HEADER_ID_START + 1669;

    public static final int DEV_MGR_CONN_POLICY_MGR_REJECT_CONNECTION_PROFILE =
            DEV_MGR_SRV_HEADER_ID_START + 1670;

    public static final int DEV_MGR_SRV_CACHED_CONTACT_REMOTE_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 1671;

    public static final int DEV_MGR_CONN_POLICY_MGR_HANDLE_HFP_STATE_CACHE_STATUS =
            DEV_MGR_SRV_HEADER_ID_START + 1672;

    public static final int DEV_MGR_PHONE_SERVICE_INTERFACE_CACHE_STATUS =
            DEV_MGR_SRV_HEADER_ID_START + 1673;

    public static final int CONNECTION_POLICY_MANAGER_IS_USER_REQUEST
            = DEV_MGR_SRV_HEADER_ID_START + 1674;

    public static final int CPM_HANDLE_DEVICE_ACTION_CHANGES_ACT_UUID_IS_BONDING
            = DEV_MGR_SRV_HEADER_ID_START + 1675;

    public static final int DEV_MGR_CALLBACK_EVENT_HANDLER_HANDLE_MESSAGE_TYPE =
            DEV_MGR_SRV_HEADER_ID_START + 1681;

    public static final int BP_CANCEL_TIMER
            = DEV_MGR_SRV_HEADER_ID_START + 1682;

    public static final int BP_CANCEL_TIMER_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1683;

    //E Call log ids

    public static final int DM_ISM_E_CALL_STATUS_CHANGED = DEV_MGR_SRV_HEADER_ID_START + 1684;
    public static final int BP_E_CALL_DISCONNECT_PROJECTION = DEV_MGR_SRV_HEADER_ID_START
            + 1685;
    public static final int DM_TBM_UN_REGISTER_CALL_LISTENER_EXCEPTION = DEV_MGR_SRV_HEADER_ID_START
            + 1686;
    public static final int DM_ISM_A_CALL_STATUS_CHANGED = DEV_MGR_SRV_HEADER_ID_START + 1687;
    public static final int DM_ISM_SUBSCRIBE_CALL_LISTENER_EXCEPTION = DEV_MGR_SRV_HEADER_ID_START
            + 1688;
    public static final int CPM_HANDLE_TBM_CALL_STATUS_CHANGED = DEV_MGR_SRV_HEADER_ID_START + 1689;
    public static final int CPM_ENABLE_HFP_PROFILE = DEV_MGR_SRV_HEADER_ID_START + 1690;
    public static final int CPM_GET_TBM_CALL_STATUS_CHANGED = DEV_MGR_SRV_HEADER_ID_START + 1691;
    public static final int CPM_SET_TBM_CALL_STATUS_CHANGED = DEV_MGR_SRV_HEADER_ID_START + 1692;
    public static final int CPM_HANDLE_TBM_CALL_STARTED_DISCONNECT = DEV_MGR_SRV_HEADER_ID_START
            + 1693;
    public static final int DM_TBM_BINDING_SUCCESSFUL = DEV_MGR_SRV_HEADER_ID_START + 1694;
    public static final int DM_TBM_BINDING_UN_SUCCESSFUL = DEV_MGR_SRV_HEADER_ID_START + 1695;
    public static final int DM_TBM_FCA_CALL_STATE_CHANGED = DEV_MGR_SRV_HEADER_ID_START + 1696;
    public static final int DM_TBM_FCA_CALL_STATE_CHANGED_UNHANDLED = DEV_MGR_SRV_HEADER_ID_START
            + 1697;
    public static final int DM_TBM_REGISTRATION_UN_SUCCESSFUL = DEV_MGR_SRV_HEADER_ID_START
            + 1698;
    public static final int DM_TBM_REGISTRATION_SUCCESSFUL = DEV_MGR_SRV_HEADER_ID_START
            + 1699;
    public static final int BP_CLEAR_LAST_ACTIVE_PROJECTION_DETAILS = DEV_MGR_SRV_HEADER_ID_START
            + 1700;
    public static final int DM_TBM_SERVICE_EXCEPTION = DEV_MGR_SRV_HEADER_ID_START + 1702;
    public static final int DM_TBM_GET_E_CALL_STATUS = DEV_MGR_SRV_HEADER_ID_START + 1703;
    public static final int DM_TBM_GET_E_CALL_TYPE = DEV_MGR_SRV_HEADER_ID_START + 1704;
    public static final int DM_TBM_REGISTER_CALL_LISTENER_EXCEPTION = DEV_MGR_SRV_HEADER_ID_START
            + 1705;
    public static final int CONNECTION_POLICY_MANAGER_SHOW_FUNCTION_NOT_AVAILABLE =
            DEV_MGR_SRV_HEADER_ID_START + 1706;
    public static final int CONNECTION_POLICY_MANAGER_BROADCAST_TBM_CALLBACKS_NOTIFICATION_TYPE =
            DEV_MGR_SRV_HEADER_ID_START + 1707;
    public static final int CONNECTION_POLICY_MANAGER_BROADCAST_TBM_CALLBACKS_UNHANDLED =
            DEV_MGR_SRV_HEADER_ID_START + 1708;
    public static final int CONNECTION_POLICY_MANAGER_BROADCAST_TBM_CALLBACKS_REMOTE_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 1709;
    public static final int DM_ISM_GET_E_CALL_STATUS = DEV_MGR_SRV_HEADER_ID_START + 1711;
    public static final int DEVICE_SERVICE_SHOW_FUNCTION_NOT_AVAILABLE =
            DEV_MGR_SRV_HEADER_ID_START + 1712;

    public static final int DMS_IMP_GET_E_CALL_STATUS = DEV_MGR_SRV_HEADER_ID_START + 1713;

    public static final int DEV_MGR_SRV_FW_SRV_CRASH_RCVD_BUNDLE_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1714;
    public static final int DEV_MGR_SRV_CPM_SET_DISCOVERY_MODE_STATUS
            = DEV_MGR_SRV_HEADER_ID_START + 1716;

    public static final int DM_BP_DISCOVERY_MODE_HANDLER_NOT_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1717;
    public static final int DM_BP_DISCOVERY_MODE_HANDLER_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1718;
    public static final int DM_BP_DISCOVERY_MODE_HANDLER_NULL_MODE_FALSE
            = DEV_MGR_SRV_HEADER_ID_START + 1719;
    public static final int DM_BP_DISCOVERY_MODE_TIMEOUT_IS_DISCOVERY
            = DEV_MGR_SRV_HEADER_ID_START + 1720;
    public static final int DM_BP_DISCOVERY_MODE_TIMEOUT_IS_DISCOVERY_CURRENT_STATUS
            = DEV_MGR_SRV_HEADER_ID_START + 1721;
    public static final int DM_BP_DISCOVERY_MODE
            = DEV_MGR_SRV_HEADER_ID_START + 1722;

    public static final int DEV_MGR_SRV_FW_SRV_CRASH_RCVD_INTENT_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1723;

    public static final int DEV_MGR_SRV_FW_SRV_CRASH_RCVD_INTENT_EXTRA
            = DEV_MGR_SRV_HEADER_ID_START + 1724;

    public static final int CONNECTION_POLICY_MANAGER_DEVICE_DISCONNECTION_COUNT_FINAL
            = DEV_MGR_SRV_HEADER_ID_START + 1725;
    public static final int DEV_MGR_CONN_POLICY_MGR_PROFILE_TYPE
            = DEV_MGR_SRV_HEADER_ID_START + 1727;
    public static final int DEV_MGR_CONN_POLICY_MGR_IS_PROJECTION_ACTIVE
            = DEV_MGR_SRV_HEADER_ID_START + 1728;
    public static final int CPM_IS_DEVICE_PRESENT_IN_HFP_MAP_STATUS
            = DEV_MGR_SRV_HEADER_ID_START + 1729;
    public static final int BT_PROFILE_QUEUE_HANDLER_IS_SAME_PROFILE_IN_QUEUE_STATUS
            = DEV_MGR_SRV_HEADER_ID_START + 1730;
    public static final int BT_PROFILE_QUEUE_HANDLER_CHECK_IS_AUTO_CONNECTION
            = DEV_MGR_SRV_HEADER_ID_START + 1731;
    public static final int CPM_IS_DEVICE_NOT_REMOVED_FROM_HFP_MAP
            = DEV_MGR_SRV_HEADER_ID_START + 1732;
    public static final int CPM_IS_DEVICE_NOT_ADDED_TO_HFP_MAP
            = DEV_MGR_SRV_HEADER_ID_START + 1733;
    public static final int DEV_MGR_SRV_HFP_CONNECTION_MANAGER_HFP_DISCONNECTION_STATUS
            = DEV_MGR_SRV_HEADER_ID_START + 1734;

    public static final int CONNECTION_MANAGER_IS_CARLIFE_CAPABILITY_FOUND
            = DEV_MGR_SRV_HEADER_ID_START + 1735;
    public static final int CONNECTION_MANAGER_IS_CARLIFE_CONNECTED_DEVICE
            = DEV_MGR_SRV_HEADER_ID_START + 1736;
    public static final int CONNECTION_POLICY_MANAGER_IS_CARLIFE_ACTIVE
            = DEV_MGR_SRV_HEADER_ID_START + 1737;
    public static final int CONNECTION_POLICY_MANAGER_IS_PREVIOUS_CALL_STATUS
            = DEV_MGR_SRV_HEADER_ID_START + 1738;
    public static final int CONNECTION_POLICY_MANAGER_IS_CARLIFE_ACTIVE_DEVICE_ID
            = DEV_MGR_SRV_HEADER_ID_START + 1739;
    public static final int CONNECTION_POLICY_MANAGER_CARLIFE_SCREEN_HIDE_STATUS
            = DEV_MGR_SRV_HEADER_ID_START + 1740;
    public static final int CONNECTION_POLICY_MANAGER_TAB_SWITCH_STATUS
            = DEV_MGR_SRV_HEADER_ID_START + 1741;
    public static final int CONNECTION_POLICY_MANAGER_CHANGE_PROFILE_STATUS_ACTIVE_PROJECTION_PROFILE
            = DEV_MGR_SRV_HEADER_ID_START + 1742;
    public static final int EP_CARLIFE_REQ_PROJECTION_STATUS_TO_HMI
            = DEV_MGR_SRV_HEADER_ID_START + 1744;
    public static final int DEV_MGR_SRV_USB_CON_LIST_SIZE
            = DEV_MGR_SRV_HEADER_ID_START + 1745;
    public static final int DEV_MGR_SRV_CARLIFE_CON_LIST_SIZE
            = DEV_MGR_SRV_HEADER_ID_START + 1746;
    public static final int DEV_MGR_SRV_CARLIFE_CON_DEV_LIST
            = DEV_MGR_SRV_HEADER_ID_START + 1747;

    public static final int EP_NOTIFY_GLOBAL_DND_STATUS_CHANGED
            = DEV_MGR_SRV_HEADER_ID_START + 1748;
    public static final int EP_NOTIFY_GLOBAL_DND_STATUS = DEV_MGR_SRV_HEADER_ID_START + 1749;

    public static final int DMS_CPM_PHONE_PROFILE_STATUS_CHANGE_HFP_CONNECTED
            = DEV_MGR_SRV_HEADER_ID_START + 1750;

    public static final int PP_GET_LAST_ACTIVE_PROJECTION
            = DEV_MGR_SRV_HEADER_ID_START + 1751;
    public static final int PP_UPDATE_LAST_ACTIVE_PROJECTION
            = DEV_MGR_SRV_HEADER_ID_START + 1752;
    public static final int PP_SET_LAST_ACTIVE_PROJECTION_DEVICE
            = DEV_MGR_SRV_HEADER_ID_START + 1759;

    public static final int CPM_CHECK_AND_NOTIFY_TECHNICAL_ERROR_CURRENT_ISREQUESTPENDING
            = DEV_MGR_SRV_HEADER_ID_START + 1762;

    public static final int CPM_FAV_STATUS = DEV_MGR_SRV_HEADER_ID_START + 1763;
    public static final int CONNECTION_POLICY_MANAGER_CARPLAY_NOT_ACTIVE = DEV_MGR_SRV_HEADER_ID_START + 1764;

    public static final int DCM_NOTIFY_CHANGE_FAVORITE_ACTION_NULL = DEV_MGR_SRV_HEADER_ID_START + 1765;

    public static final int DEV_MGR_SRV_SIRI_VENDOR_COMMAND = DEV_MGR_SRV_HEADER_ID_START + 1766;
    public static final int DEV_MGR_SRV_SIRI_VENDOR_COMMAND_EXCEPTION = DEV_MGR_SRV_HEADER_ID_START + 1767;
    public static final int DEV_MGR_SRV_SIRI_VENDOR_EVENT_CODE = DEV_MGR_SRV_HEADER_ID_START + 1768;
    public static final int DEV_MGR_SRV_SIRI_VENDOR_EVENT_RESPONSE = DEV_MGR_SRV_HEADER_ID_START + 1769;
    public static final int DEV_MGR_SRV_SDP_ILLEGALACCES_EXCEPTION = DEV_MGR_SRV_HEADER_ID_START + 1770;
    public static final int DEV_MGR_SRV_SDP_INVOCATION_EXCEPTION = DEV_MGR_SRV_HEADER_ID_START + 1771;
    public static final int DEV_MGR_SRV_SDP_METHOD_EXCEPTION = DEV_MGR_SRV_HEADER_ID_START + 1772;
    public static final int DEV_MGR_SRV_SIRI_INITIALIZATION_STATUS = DEV_MGR_SRV_HEADER_ID_START + 1775;


    public static final int CM_SWITCH_NOTIFICATION_TRIGGERED
            = DEV_MGR_SRV_HEADER_ID_START + 1777;
    public static final int CM_WIFI_MODE_VALUE
            = DEV_MGR_SRV_HEADER_ID_START + 1780;
    public static final int CONNECTION_POLICY_MANAGER_IS_WIRELESS_CP_ACTIVE
            = DEV_MGR_SRV_HEADER_ID_START + 1781;
    public static final int CONNECTION_POLICY_MANAGER_IS_WIRELESS_CP_ACTIVE_WIFI_MODE_STATUS
            = DEV_MGR_SRV_HEADER_ID_START + 1782;

    public static final int DMSI_STOP_ACTIVE_PROJECTION
            = DEV_MGR_SRV_HEADER_ID_START + 1783;
    public static final int BRH_UN_PAIR_DEVICE_REMOVE_BOND
            = DEV_MGR_SRV_HEADER_ID_START + 1784;
    public static final int DMS_CPM_PHONE_BOOK_DOWN_STATUS
            = DEV_MGR_SRV_HEADER_ID_START + 1785;
    public static final int DMS_CPM_PHONE_BOOK_DOWN_VALIDITY_DEVICE
            = DEV_MGR_SRV_HEADER_ID_START + 1786;
    public static final int DMS_CPM_PHONE_BOOK_DOWN_VALIDITY_MARKET_AREA
            = DEV_MGR_SRV_HEADER_ID_START + 1787;
    public static final int DMS_CPM_PHONE_BOOK_DOWN_VALIDITY_CACHE
            = DEV_MGR_SRV_HEADER_ID_START + 1788;

    public static final int DEV_MGR_CONN_POLICY_MGR_IS_2_4GHZ_CP_ACTIVE
            = DEV_MGR_SRV_HEADER_ID_START + 1793;
    public static final int DEV_MGR_CONN_POLICY_MGR_IS_2_4GHZ_CP_ACTIVE_PROCESS_PENDING
            = DEV_MGR_SRV_HEADER_ID_START + 1794;
    public static final int CONNECTION_MANAGER_SERVICE_CALL_BACK_CLICKED_PROJECTION_ON_FINISH_OPERATION
            = DEV_MGR_SRV_HEADER_ID_START + 1795;
    public static final int CPM_AUTO_CONNECT_ELIGIBILITY_STATUS
            = DEV_MGR_SRV_HEADER_ID_START + 1796;

    public static final int CPM_IS_PRJN_ONGOING_DEVICE_ID = DEV_MGR_SRV_HEADER_ID_START + 1797;
    public static final int CPM_IS_PRJN_ONGOING_CONN_MNGR_ID = DEV_MGR_SRV_HEADER_ID_START + 1798;
    public static final int CPM_IS_PRJN_ONGOING_FOR_DEV_STATUS = DEV_MGR_SRV_HEADER_ID_START + 1799;
    public static final int BP_IS_PROJECTION_AUTO_CONN_FOR_SAME_DEV_ID
            = DEV_MGR_SRV_HEADER_ID_START + 1800;
    public static final int BP_IS_PROJECTION_AUTO_CONN_FOR_SAME_PROFILE
            = DEV_MGR_SRV_HEADER_ID_START + 1801;
    public static final int BP_IS_PROJECTION_AUTO_CONN_FOR_SAME_HFP_STATUS
            = DEV_MGR_SRV_HEADER_ID_START + 1802;
    public static final int BP_IS_PROJECTION_AUTO_CONN_FOR_SAME_STATUS
            = DEV_MGR_SRV_HEADER_ID_START + 1803;
    public static final int PP_HANDLE_PROJECTION_DISCONNECTION
            = DEV_MGR_SRV_HEADER_ID_START + 1804;
    public static final int PP_HANDLE_PROJECTION_DISCONNECTION_LAST_CAP
            = DEV_MGR_SRV_HEADER_ID_START + 1805;
    public static final int PP_HANDLE_PROJECTION_DISCONNECTION_ERROR_CODE
            = DEV_MGR_SRV_HEADER_ID_START + 1806;
    public static final int PP_HANDLE_PROJECTION_DISCONNECTION_LINK_STATUS
            = DEV_MGR_SRV_HEADER_ID_START + 1807;
    public static final int PP_HANDLE_PROJECTION_DISCONNECTION_NOT_HANDLED
            = DEV_MGR_SRV_HEADER_ID_START + 1808;
    public static final int PP_HANDLE_PROJECTION_DISCONNECTION_NULL_DEVICE_INFO
            = DEV_MGR_SRV_HEADER_ID_START + 1809;
    public static final int PP_HANDLE_PROJECTION_DISCONNECTION_NULL_DEVICE_DATA
            = DEV_MGR_SRV_HEADER_ID_START + 1810;
    public static final int PP_HANDLE_PROJECTION_DISCONNECTION_AUTO_CON_DISABLED
            = DEV_MGR_SRV_HEADER_ID_START + 1811;
    public static final int DEV_MGR_SRV_SDP_VENDOR_ID = DEV_MGR_SRV_HEADER_ID_START + 1812;
    public static final int DEV_MGR_SRV_SIRI_CMD1_XAPL = DEV_MGR_SRV_HEADER_ID_START + 1813;
    public static final int DEV_MGR_SRV_SIRI_CMD2_APL = DEV_MGR_SRV_HEADER_ID_START + 1814;
    public static final int DEV_MGR_SRV_SIRI_CMD3_ENABLE = DEV_MGR_SRV_HEADER_ID_START + 1815;
    public static final int DEV_MGR_SRV_DEVICE_LIST_MANAGER_INSERT_DEVICE_INFO_DATA_SUCCESS =
            DEV_MGR_SRV_HEADER_ID_START + 1816;
    public static final int DEV_MGR_SRV_DEVICE_LIST_MANAGER_INSERT_DEVICE_INFO_FAILURE =
            DEV_MGR_SRV_HEADER_ID_START + 1817;
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_INSERT_DEVICE_INFO_SQL_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 1818;
    public static final int PP_HANDLE_PROJECTION_DISCONNECTION_AUTO_CONN_ENABLED
            = DEV_MGR_SRV_HEADER_ID_START + 1821;
    public static final int PP_IS_PROJECTION_STOPPED_BY_DM
            = DEV_MGR_SRV_HEADER_ID_START + 1822;
    public static final int CPM_ADD_TO_EXCLUDED_LIST
            = DEV_MGR_SRV_HEADER_ID_START + 1823;
    public static final int BRH_CANCEL_BOND_PROCESS
            = DEV_MGR_SRV_HEADER_ID_START + 1825;
    public static final int DMSI_HANDLE_DEVICE_ACTION_CHANGES_DEVICE
            = DEV_MGR_SRV_HEADER_ID_START + 1826;
    public static final int DMSI_HANDLE_DEVICE_ACTION_CHANGES
            = DEV_MGR_SRV_HEADER_ID_START + 1827;
    public static final int DEV_MGR_SRV_CON_MGR_USB_PORT_TYPE
            = DEV_MGR_SRV_HEADER_ID_START + 1828;
    public static final int DEV_MGR_SRV_NNOTIFY_SIRI_DATA
            = DEV_MGR_SRV_HEADER_ID_START + 1829;
    public static final int CHCK_LST_PRJN_DEV_ID = DEV_MGR_SRV_HEADER_ID_START + 1830;
    public static final int CHCK_LST_PRJN_CONN_MNGR_ID = DEV_MGR_SRV_HEADER_ID_START + 1831;
    public static final int CHCK_LST_PRJN_CONN_LAST_PRJN_DEV = DEV_MGR_SRV_HEADER_ID_START + 1832;
    public static final int CHCK_LST_PRJN_CONN_MNGR_DEVICE_DATA_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1833;
    public static final int CPM_LAST_PROJECTION_VALUE_RESET = DEV_MGR_SRV_HEADER_ID_START + 1834;
    public static final int CPM_GET_LAST_ACTIVE_PRJECTION = DEV_MGR_SRV_HEADER_ID_START + 1835;
    public static final int CONNECTION_POLICY_MANAGER_DEVICE_START_ACTION_DEVICE_FOUND_DEVICE_TYPE
            = DEV_MGR_SRV_HEADER_ID_START + 1839;
    public static final int CONNECTION_POLICY_MANAGER_DEVICE_LOW_ENERGY_DEVICE
            = DEV_MGR_SRV_HEADER_ID_START + 1840;
    public static final int DEV_MGR_SRV_CHECK_IPHONE_STATUS_DB
            = DEV_MGR_SRV_HEADER_ID_START + 1841;
    public static final int DEV_MGR_SRV_INSERT_IPHONE_STATUS
            = DEV_MGR_SRV_HEADER_ID_START + 1842;
    public static final int DEV_MGR_SRV_SIRI_INSERT_DEVICEID
            = DEV_MGR_SRV_HEADER_ID_START + 1843;
    public static final int CONNECTION_POLICY_MANAGER_UPDATE_IPHONE_STATUS_DEVICEDATA_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1844;
    public static final int CONNECTION_POLICY_MANAGER_BLUETOOTH_CALL_BACK_MANAGER_NOT_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1850;
    public static final int CONNECTION_POLICY_MANAGER_DEVICE_ON_PROFILE_STATUS_CHANGED_DISCONN_STATUS
            = DEV_MGR_SRV_HEADER_ID_START + 1851;
    public static final int DEV_MGR_SRV_DEVICE_START_ON_PROFILE_STATUS_CHANGED_DISCONNECTION_STATUS
            = DEV_MGR_SRV_HEADER_ID_START + 1852;
    public static final int BT_PROXY_PERFORM_DISCONNECT_DEVICE_ID
            = DEV_MGR_SRV_HEADER_ID_START + 1853;
    public static final int BT_PROXY_PERFORM_DISCONNECT_PROFILE_ID
            = DEV_MGR_SRV_HEADER_ID_START + 1854;
    public static final int TBM_CONTEXT_IS_NULL = DEV_MGR_SRV_HEADER_ID_START + 1855;
    public static final int TBM_BIND_CONTEXT_IS_NULL = DEV_MGR_SRV_HEADER_ID_START + 1856;

    public static final int ON_PHONE_PROFILE_STATUS_DIS_STATUS
            = DEV_MGR_SRV_HEADER_ID_START + 1857;

    public static final int ON_PHONE_PROFILE_DIS_STATUS
            = DEV_MGR_SRV_HEADER_ID_START + 1858;

    public static final int PHONE_STATUS_CHANGE_DIV_ID
            = DEV_MGR_SRV_HEADER_ID_START + 1859;

    public static final int PHONE_PROFILE_STATUS_NOT_CONNECTED
            = DEV_MGR_SRV_HEADER_ID_START + 1860;

    public static final int PHONE_PROFILE_STATUS_DISCONNECTED
            = DEV_MGR_SRV_HEADER_ID_START + 1861;

    public static final int PHONE_STATUS_CHANGED_DEVICE_DATA_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1862;

    public static final int DEV_MGR_CONN_POLICY_MGR_UPDATEPROFSTS_DEVICE_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1863;

    public static final int HFP_CONN_STATE_CHANGE
            = DEV_MGR_SRV_HEADER_ID_START + 1864;

    public static final int PROFILE_STATUS_PROFILE
            = DEV_MGR_SRV_HEADER_ID_START + 1865;

    public static final int UPDATE_MAP_PROFILE
            = DEV_MGR_SRV_HEADER_ID_START + 1866;

    public static final int UPDATE_MAP_DEVICE_DATA
            = DEV_MGR_SRV_HEADER_ID_START + 1867;

    public static final int NOTIFY_DEVICE_DATA
            = DEV_MGR_SRV_HEADER_ID_START + 1868;

    public static final int HFP_CONN_STATE_DEVICE
            = DEV_MGR_SRV_HEADER_ID_START + 1869;

    public static final int CONNECTION_POLICY_MANAGER_BROADCAST_CALLBACKS_DEVICE_DATA
            = DEV_MGR_SRV_HEADER_ID_START + 1871;

    public static final int ON_PHONE_PROFILE_STATUS_HFP_CONN_INVALID
            = DEV_MGR_SRV_HEADER_ID_START + 1872;

    public static final int ON_PHONE_PROFILE_STATUS
            = DEV_MGR_SRV_HEADER_ID_START + 1873;

    public static final int BPQH_PBAP_DISCONNECTION_DEV_ID = DEV_MGR_SRV_HEADER_ID_START + 1875;
    public static final int BP_FORCE_DISCONNECT_DEVICE_ID = DEV_MGR_SRV_HEADER_ID_START + 1877;
    public static final int BP_FORCE_DISCONNECT_PROFILE = DEV_MGR_SRV_HEADER_ID_START + 1878;
    public static final int BP_CANCEL_BOND_DEVICE = DEV_MGR_SRV_HEADER_ID_START + 1879;
    public static final int BP_CANCEL_BOND_DEVICE_ID = DEV_MGR_SRV_HEADER_ID_START + 1880;
    public static final int BP_CANCEL_BOND_DEVICE_NULL = DEV_MGR_SRV_HEADER_ID_START + 1881;
    public static final int BP_CANCEL_BOND_DEVICE_EMPTY = DEV_MGR_SRV_HEADER_ID_START + 1882;
    public static final int CONNECTION_POLICY_MANAGER_CURRENT_CAPABILITY
            = DEV_MGR_SRV_HEADER_ID_START + 1883;
    public static final int CONNECTION_POLICY_MANAGER_CURRENT_CAPABILITY_SET
            = DEV_MGR_SRV_HEADER_ID_START + 1884;
    public static final int CPM_HANDLE_BLUETOOTH_ADAPTER_CHANGES_CONNECTION_MANAGER_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 1885;
    public static final int PP_PROJ_ACTIVE_DIV_ID
            = DEV_MGR_SRV_HEADER_ID_START + 1886;

    public static final int DEV_MGR_SRV_PERSONAL_ACCOUNT_MANAGER_GET_FAVORITE_LIST =
            DEV_MGR_SRV_HEADER_ID_START + 1887;
    public static final int DEV_MGR_SRV_PERSONAL_ACCOUNT_MANAGER_SET_FAVORITE_LIST =
            DEV_MGR_SRV_HEADER_ID_START + 1888;

    public static final int PBAPCM_UPPCS_BLUETOOTH_PROFILE_NULL = DEV_MGR_SRV_HEADER_ID_START + 1889;
    public static final int PBAPCM_ICD_CONNECTED_DEVICES_NULL = DEV_MGR_SRV_HEADER_ID_START + 1890;
    public static final int PBAPCM_ICD_MBLUETOOTH_PROFILE_NULL = DEV_MGR_SRV_HEADER_ID_START + 1891;
    public static final int PBAPCM_HPCSC_BLUETOOTH_DEVICE_NULL = DEV_MGR_SRV_HEADER_ID_START + 1892;
    public static final int CWL_OCE_MCONNECTION_POLICY_MANAGER_NULL = DEV_MGR_SRV_HEADER_ID_START + 1893;
    public static final int BP_DPP_DEVICE_DATA_NULL = DEV_MGR_SRV_HEADER_ID_START + 1894;

    public static final int BP_CAUPS_MPBAP_STATUS_NEED_TO_UPDATE_NULL = DEV_MGR_SRV_HEADER_ID_START + 1896;
    public static final int BMC_MBLUETOOTH_NULL = DEV_MGR_SRV_HEADER_ID_START + 1897;
    public static final int BMC_MBLUETOOTH = DEV_MGR_SRV_HEADER_ID_START + 1898;
    public static final int HFP_CM_UPDATE_HPCS_CONNECTED_DEVICES_NULL = DEV_MGR_SRV_HEADER_ID_START + 1899;
    public static final int HFP_CM_UPDATE_HPCS_MBLUETOOTH_PROFILE_NULL = DEV_MGR_SRV_HEADER_ID_START + 1900;
    public static final int HFP_CM_GCDD_DEVICE_DETAILS_NULL = DEV_MGR_SRV_HEADER_ID_START + 1901;
    public static final int HFP_CM_GET_AS_MHFP_PROFILE_PROXY_OR_DEVICE_NULL = DEV_MGR_SRV_HEADER_ID_START + 1902;
    public static final int A2DP_CONNECTED_MAP_DEVICE_IDS = DEV_MGR_SRV_HEADER_ID_START + 1903;

    public static final int HFP_CM_CA_MHFP_PROFILE_PROXY_OR_DEVICE_NULL = DEV_MGR_SRV_HEADER_ID_START + 1905;
    public static final int HFP_CM_GET_CAGE_MHFP_PROFILE_PROXY_NULL_OR_DVC_NULL  = DEV_MGR_SRV_HEADER_ID_START + 1906;
    public static final int HFP_CM_DA_MHFP_PROFILE_PROXY_NULL_OR_DVC_NULL  = DEV_MGR_SRV_HEADER_ID_START + 1907;
    public static final int HFP_CM_H_HFP_CSC_HFP_DEVICE_NULL = DEV_MGR_SRV_HEADER_ID_START + 1908;

    public static final int HFP_CM_UCDM_DEVICE_NULL = DEV_MGR_SRV_HEADER_ID_START + 1910;
    public static final int HFP_CM_ICDL_CONNECTED_DEVICES_NULL = DEV_MGR_SRV_HEADER_ID_START + 1911;
    public static final int HFP_CM_ICDL_MBLUETOOTH_PROFILE_NULL = DEV_MGR_SRV_HEADER_ID_START + 1912;
    public static final int HFP_CM_NDDC_MDEVICE_STATUS_MANAGER_NULL = DEV_MGR_SRV_HEADER_ID_START + 1913;
    public static final int HFP_CM_NAEC_MDEVICE_STATUS_MANAGER_NULL = DEV_MGR_SRV_HEADER_ID_START + 1914;
    public static final int HFP_CM_HM_HFP_CONNECTION_MANAGER_NULL = DEV_MGR_SRV_HEADER_ID_START + 1915;
    public static final int DM_CM_BS_MCONTEXT_NULL = DEV_MGR_SRV_HEADER_ID_START + 1916;
    public static final int DM_CM_SMH_MDEVICE_MIRROR_MANAGER_NULL = DEV_MGR_SRV_HEADER_ID_START + 1917;
    public static final int M_CM_SM_DEVICE_OR_NUMBER_OR_MESSAGE_NULL = DEV_MGR_SRV_HEADER_ID_START + 1918;
    public static final int M_CM_SM_INTENT_NULL = DEV_MGR_SRV_HEADER_ID_START + 1919;
    public static final int M_CM_ICDL_CONNECTED_DEVICES_NULL = DEV_MGR_SRV_HEADER_ID_START + 1920;
    public static final int M_CM_ICDL_MBLUETOOTH_PROFILE_NULL = DEV_MGR_SRV_HEADER_ID_START + 1921;
    public static final int M_CM_NPSC_DEVICE_NULL = DEV_MGR_SRV_HEADER_ID_START + 1922;
    public static final int M_CM_DIB_BLUETOOTH_DEVICE = DEV_MGR_SRV_HEADER_ID_START + 1923;
    public static final int M_CM_SMFM_PENDING_MESSAGE_LIST_NULL = DEV_MGR_SRV_HEADER_ID_START + 1924;
    public static final int M_CM_SMFM_DEVICE_NULL = DEV_MGR_SRV_HEADER_ID_START + 1925;
    public static final int M_CM_RPMFM_DEVICE_NULL = DEV_MGR_SRV_HEADER_ID_START + 1926;
    public static final int M_CM_EDIFL_BUNDLE_EXTRAS_NULL = DEV_MGR_SRV_HEADER_ID_START + 1927;
    public static final int M_CM_EDIFL_INTENT_NULL = DEV_MGR_SRV_HEADER_ID_START + 1928;
    public static final int M_CM_HM_INSTANCE_NULL = DEV_MGR_SRV_HEADER_ID_START + 1929;
    public static final int M_CM_OR_INTENT_NULL = DEV_MGR_SRV_HEADER_ID_START + 1930;
    public static final int CMEH_HM_CONNECTION_MANAGER_INSTANCE_NULL = DEV_MGR_SRV_HEADER_ID_START + 1931;
    public static final int CM_RTC_CMS_BINDER_NULL = DEV_MGR_SRV_HEADER_ID_START + 1932;
    public static final int CM_N_USB_DA_DEVICE_INFO_NULL = DEV_MGR_SRV_HEADER_ID_START + 1933;
    public static final int CM_N_USB_DA_MCMS_MANAGER_NULL = DEV_MGR_SRV_HEADER_ID_START + 1934;
    public static final int CM_IPEON_DEVICE_DATA_NULL = DEV_MGR_SRV_HEADER_ID_START + 1935;
    public static final int CM_RPD_DEVICE_INFO_NULL = DEV_MGR_SRV_HEADER_ID_START + 1936;
    public static final int CM_CFI_CAPABILITIES_NULL = DEV_MGR_SRV_HEADER_ID_START + 1937;
    public static final int CM_CFI_DEVICE_INFORMATION_NULL = DEV_MGR_SRV_HEADER_ID_START + 1938;
    public static final int CM_HPS_DEVICE_INFO_NULL = DEV_MGR_SRV_HEADER_ID_START + 1939;
    public static final int CM_CIMCO_CAPABILITY_NULL = DEV_MGR_SRV_HEADER_ID_START + 1940;
    public static final int CM_CIMCO_DEVICE_INFORMATION_NULL = DEV_MGR_SRV_HEADER_ID_START + 1941;
    public static final int CM_IMS_CAPABILITY_NULL = DEV_MGR_SRV_HEADER_ID_START + 1942;
    public static final int CM_IMS_DEVICE_INFORMATION_NULL = DEV_MGR_SRV_HEADER_ID_START + 1943;
    public static final int CM_GAC_ACTIVE_CALL_DATA_NULL = DEV_MGR_SRV_HEADER_ID_START + 1944;
    public static final int CM_GCFC_DEVICE_INFORMATION_NULL = DEV_MGR_SRV_HEADER_ID_START + 1945;
    public static final int CM_GCFC_MCONNECTION_MANAGER_NULL = DEV_MGR_SRV_HEADER_ID_START + 1946;
    public static final int CM_NPR_MCMS_MANAGER_MAC_PASS_KEY_NULL = DEV_MGR_SRV_HEADER_ID_START + 1947;
    public static final int CM_NAPMCC_ACTV_CAPABILITIES_NULL = DEV_MGR_SRV_HEADER_ID_START + 1948;
    public static final int CM_NAPMCC_DEVICE_INFO_NULL = DEV_MGR_SRV_HEADER_ID_START + 1949;
    public static final int CM_NAPMCC_MCMS_MANAGER_NULL = DEV_MGR_SRV_HEADER_ID_START + 1950;
    public static final int CM_NH_HASHMAP_VALUE_NULL = DEV_MGR_SRV_HEADER_ID_START + 1951;
    public static final int CM_HADITD_DEVICE_INFORMATION_NULL = DEV_MGR_SRV_HEADER_ID_START + 1952;
    public static final int CM_GCT_MCMS_MANAGER_DEVICE_INFO_NULL = DEV_MGR_SRV_HEADER_ID_START + 1953;
    public static final int CM_GUCD_MCMS_MANAGER_NULL = DEV_MGR_SRV_HEADER_ID_START + 1954;
    public static final int CM_GWD_MCONNECTION_MANAGEMENT_SRVC_MNGR_NULL = DEV_MGR_SRV_HEADER_ID_START + 1955;
    public static final int CM_IUCD_DEVICE_INFO_NULL = DEV_MGR_SRV_HEADER_ID_START + 1956;
    public static final int CM_GDIK_DEVICE_INFO_NULL = DEV_MGR_SRV_HEADER_ID_START + 1957;
    public static final int CM_GDI_MCMS_MANAGER_NULL = DEV_MGR_SRV_HEADER_ID_START + 1958;
    public static final int CM_RDFCML_MCMS_MANAGER_NULL = DEV_MGR_SRV_HEADER_ID_START + 1959;
    public static final int CM_RP_DEVINFO_NULL = DEV_MGR_SRV_HEADER_ID_START + 1960;
    public static final int CM_RP_MCMS_MANAGER_NULL = DEV_MGR_SRV_HEADER_ID_START + 1961;
    public static final int CM_NDP_BLUETOOTH_MCMS_MNGR_NULL = DEV_MGR_SRV_HEADER_ID_START + 1962;
    public static final int CM_II2S_BLUETOOTH_DEVICE_NULL = DEV_MGR_SRV_HEADER_ID_START + 1963;
    public static final int CM_GPS_DEVICE_INFORMATION_NULL = DEV_MGR_SRV_HEADER_ID_START + 1964;
    public static final int CM_GPS_MCMS_MANAGER_NULL = DEV_MGR_SRV_HEADER_ID_START + 1965;
    public static final int CM_GCSOAA_DEVICE_INFORMATION_NULL = DEV_MGR_SRV_HEADER_ID_START + 1966;
    public static final int CM_GCSOCP_DEVICE_INFORMATION_NULL = DEV_MGR_SRV_HEADER_ID_START + 1967;
    public static final int CM_GCSOCL_DEVICE_INFORMATION_NULL = DEV_MGR_SRV_HEADER_ID_START + 1968;
    public static final int CM_GAPL_DEVICE_LIST_NULL = DEV_MGR_SRV_HEADER_ID_START + 1969;
    public static final int CM_GAPLFMIS_DEVICE_LIST_NULL = DEV_MGR_SRV_HEADER_ID_START + 1970;
    public static final int CM_GDBQ_MCMS_MANAGER_NULL = DEV_MGR_SRV_HEADER_ID_START + 1971;
    public static final int CM_GUDBI_MCMS_MANAGER_NULL = DEV_MGR_SRV_HEADER_ID_START + 1972;
    public static final int DIDH_GI_INSTANCE = DEV_MGR_SRV_HEADER_ID_START + 1973;
    public static final int DIDH_UFD_DEVICE_ID_NULL = DEV_MGR_SRV_HEADER_ID_START + 1974;
    public static final int DIDH_RDAT_CURSOR_NULL_OR_EMPTY = DEV_MGR_SRV_HEADER_ID_START + 1975;
    public static final int DIDH_RDAT_CURSOR_NULL = DEV_MGR_SRV_HEADER_ID_START + 1976;
    public static final int DIDH_NDH_HASHMAP_VALUE_NULL = DEV_MGR_SRV_HEADER_ID_START + 1977;
    public static final int DIDH_GADLID_CURSOR_NULL = DEV_MGR_SRV_HEADER_ID_START + 1978;
    public static final int DIDH_GLAT_CURSOR_NULL_OR_EMPTY = DEV_MGR_SRV_HEADER_ID_START + 1979;
    public static final int DIDH_GLAT_CURSOR_NULL = DEV_MGR_SRV_HEADER_ID_START + 1980;
    public static final int A2DCM_RUN_MDEVICE_CONNECTION_LISTENER_NULL = DEV_MGR_SRV_HEADER_ID_START + 1981;
    public static final int A2DCM_UA2PCS_CONNECTED_DEVICES_NULL = DEV_MGR_SRV_HEADER_ID_START + 1982;
    public static final int A2DCM_UA2PCS_MBLUETOOTH_PROFILE_NULL = DEV_MGR_SRV_HEADER_ID_START + 1983;
    public static final int A2DCM_CONNECT_DEVICE_NULL = DEV_MGR_SRV_HEADER_ID_START + 1984;
    public static final int A2DCM_HA2CSC_DEVICE_NULL = DEV_MGR_SRV_HEADER_ID_START + 1985;
    public static final int A2DCM_UCDM_DEVICE_NULL = DEV_MGR_SRV_HEADER_ID_START + 1986;
    public static final int A2DCM_ICDL_MDEVICE_CONNECTION_LISTENER_NULL = DEV_MGR_SRV_HEADER_ID_START + 1987;
    public static final int A2DCM_ICDL_CONNECTED_DEVICES_NULL = DEV_MGR_SRV_HEADER_ID_START + 1988;
    public static final int A2DCM_ICDL_MBLUETOOTH_PROFILE_NULL = DEV_MGR_SRV_HEADER_ID_START + 1989;
    public static final int A2DCM_HM_A2DP_CONNECTION_MNGR_INSTANCE_NULL = DEV_MGR_SRV_HEADER_ID_START + 1990;
    public static final int A2DCM_OR_EVENT_ACTION_NULL = DEV_MGR_SRV_HEADER_ID_START + 1991;
    public static final int ACM_UAPCS_CONNECTED_DEVICES_NULL = DEV_MGR_SRV_HEADER_ID_START + 1992;
    public static final int ACM_UAPCS_MBLUETOOTH_PROFILE_NULL = DEV_MGR_SRV_HEADER_ID_START + 1993;
    public static final int ACM_UCDM_DEVICE_NULL = DEV_MGR_SRV_HEADER_ID_START + 1994;
    public static final int ACM_ICDL_CONNECTED_DEVICES_NULL_OR_EMPTY = DEV_MGR_SRV_HEADER_ID_START + 1995;
    public static final int ACM_ICDL_MBLUETOOTH_PROFILE_NULL = DEV_MGR_SRV_HEADER_ID_START + 1996;
    public static final int ACM_HM_AVRCP_CMI_INSTANCE_NULL = DEV_MGR_SRV_HEADER_ID_START + 1997;
    public static final int DSM_NDDC_INTENT_NULL = DEV_MGR_SRV_HEADER_ID_START + 1998;
    public static final int DSM_NAEC_DEVICE_DETAILS_NULL = DEV_MGR_SRV_HEADER_ID_START + 1999;
    public static final int DSM_GDD_DEVICE_NULL = DEV_MGR_SRV_HEADER_ID_START + 2000;
    public static final int RDFSM_DEVICE_NULL = DEV_MGR_SRV_HEADER_ID_START + 2001;
    public static final int BAC_SPTC_MAVRCP_CONTROLLER_SEND_AVRCP = DEV_MGR_SRV_HEADER_ID_START + 2002;
    public static final int BAC_GC_MAVRCP_CONTROLLER_OBJECT_NULL = DEV_MGR_SRV_HEADER_ID_START + 2003;
    public static final int BAC_FAAPI_MAVRCP_OBJECT_NULL = DEV_MGR_SRV_HEADER_ID_START + 2004;
    public static final int DMDEH_HM_INSTANCE_NULL = DEV_MGR_SRV_HEADER_ID_START + 2005;
    public static final int PAM_CONTEXT_NULL = DEV_MGR_SRV_HEADER_ID_START + 2006;
    public static final int PAM_GPADD_FAVDATA_VALUE_NULL = DEV_MGR_SRV_HEADER_ID_START + 2007;
    public static final int PAM_GPADD_GET_PERSONAL_ACCOUNT_CURSOR_NULL = DEV_MGR_SRV_HEADER_ID_START + 2008;
    public static final int PAM_GPADD_CONTENT_RESOLVER_NULL = DEV_MGR_SRV_HEADER_ID_START + 2009;
    public static final int PAM_SPADD_CONTENT_RESOLVER_NULL = DEV_MGR_SRV_HEADER_ID_START + 2010;
    public static final int PAM_PJD_FAVORITE_DATA_NULL = DEV_MGR_SRV_HEADER_ID_START + 2011;
    public static final int CMEH_HM_TYPE_UNHANDLED_MESSAGE = DEV_MGR_SRV_HEADER_ID_START + 2012;
    public static final int CM_UDN_DEVICE_NAME_NULL_OR_EMPTY = DEV_MGR_SRV_HEADER_ID_START + 2013;
    public static final int CM_UDN_DEVICE_INFO_NULL = DEV_MGR_SRV_HEADER_ID_START + 2014;
    public static final int DLM_GSDL_MDEVICE_HANDLER_NULL = DEV_MGR_SRV_HEADER_ID_START + 2015;
    public static final int DLM_NSLC_MDEVICE_CONNECTION_STATUS_NULL = DEV_MGR_SRV_HEADER_ID_START + 2016;
    public static final int DLM_AD_MDEVICE_INFO_DB_HANDLER_OR_DEVICE_DATA_NULL = DEV_MGR_SRV_HEADER_ID_START + 2017;
    public static final int DLM_CDIID_MDEVICE_INFO_DB_HANDLER_NULL = DEV_MGR_SRV_HEADER_ID_START + 2018;
    public static final int DLM_GADL_MDEVICE_INFO_DB_HANDLER_NULL = DEV_MGR_SRV_HEADER_ID_START + 2019;
    public static final int DLM_RD_DEVICE_INFO_DB_HANDLER_NULL = DEV_MGR_SRV_HEADER_ID_START + 2020;
    public static final int DLM_SSP_MDEVICE_INFO_DB_HANDLER_NULL = DEV_MGR_SRV_HEADER_ID_START + 2021;
    public static final int DLM_GSP_MDEVICE_INFO_DB_HANDLER_NULL = DEV_MGR_SRV_HEADER_ID_START + 2022;
    public static final int DLM_RDF_DEVICE_INFO_DB_HANDLER_INSTANCE_NULL = DEV_MGR_SRV_HEADER_ID_START + 2023;
    public static final int DLM_SDARS_MDEVICE_INFO_DB_HANDLER_NULL = DEV_MGR_SRV_HEADER_ID_START + 2024;
    public static final int DLM_VARFI_DEVICE_INFO_DB_HANDLER_VALUE_NULL = DEV_MGR_SRV_HEADER_ID_START + 2025;
    public static final int DLM_SMPS_CONNECTED_DEVICE_LIST_NULL = DEV_MGR_SRV_HEADER_ID_START + 2026;
    public static final int DLM_CDIF_MDEVICE_INFO_DB_HANDLER_NULL = DEV_MGR_SRV_HEADER_ID_START + 2027;
    public static final int DLM_GUIFF_MDEVICE_INFO_DB_HANDLER_NULL = DEV_MGR_SRV_HEADER_ID_START + 2028;
    public static final int DLM_GDIFFI_MDEVICE_INFO_DB_HANDLER_NULL = DEV_MGR_SRV_HEADER_ID_START + 2029;
    public static final int DLM_GDWAC_CALL_DATA_LIST_NULL = DEV_MGR_SRV_HEADER_ID_START + 2030;
    public static final int DLM_FDLC_CONNECTION_POLICY_MANAGER_NULL = DEV_MGR_SRV_HEADER_ID_START + 2031;
    public static final int DLM_SDARMO_MDEVICE_INFO_DB_HANDLER_NULL = DEV_MGR_SRV_HEADER_ID_START + 2032;
    public static final int DLM_SDCARM_MDEVICE_INFO_DB_HANDLER_NULL = DEV_MGR_SRV_HEADER_ID_START + 2033;
    public static final int DLM_SDARO_MDEVICE_INFO_DB_HANDLER_NULL = DEV_MGR_SRV_HEADER_ID_START + 2034;
    public static final int DLM_SLAS_MDEVICE_INFO_DB_HANDLER_NULL = DEV_MGR_SRV_HEADER_ID_START + 2035;
    public static final int DLM_GADS_MDEVICE_INFO_DB_HANDLER_NULL = DEV_MGR_SRV_HEADER_ID_START + 2036;
    public static final int DLM_GFL_DEVICE_INFO_DB_HANDLER_NULL = DEV_MGR_SRV_HEADER_ID_START + 2037;
    public static final int DLM_GPES_MDEVICE_INFO_DB_HANDLER_NULL = DEV_MGR_SRV_HEADER_ID_START + 2038;
    public static final int DLM_GCP_MDEVICE_INFO_DB_HANDLER_NULL = DEV_MGR_SRV_HEADER_ID_START + 2039;
    public static final int DLM_AS_MDEVICE_INFO_DB_HANDLER_NULL = DEV_MGR_SRV_HEADER_ID_START + 2040;
    public static final int DLM_ADC_MDEVICE_INFO_DB_HANDLER_NULL = DEV_MGR_SRV_HEADER_ID_START + 2041;
    public static final int DLM_UDC_MDEVICE_INFO_DB_HANDLER_NULL = DEV_MGR_SRV_HEADER_ID_START + 2042;
    public static final int DLM_GMII_MDEVICE_INFO_DB_HANDLER_NULL = DEV_MGR_SRV_HEADER_ID_START + 2043;
    public static final int DLM_GDCFD_MDEVICE_INFO_DB_HANDLER_NULL = DEV_MGR_SRV_HEADER_ID_START + 2044;
    public static final int DLM_GGS_MDEVICE_INFO_DB_HANDLER_NULL = DEV_MGR_SRV_HEADER_ID_START + 2045;
    public static final int DLM_ALPS_MDEVICE_INFO_DB_HANDLER_NULL = DEV_MGR_SRV_HEADER_ID_START + 2046;
    public static final int DLM_GLPS_MDEVICE_INFO_DB_HANDLER_NULL = DEV_MGR_SRV_HEADER_ID_START + 2047;
    public static final int DLM_GDIFUSN_MDEVICE_INFO_DB_HANDLER_NULL = DEV_MGR_SRV_HEADER_ID_START + 2048;
    public static final int PP_APTQ_DEVICE_DATA_NULL = DEV_MGR_SRV_HEADER_ID_START + 2049;
    public static final int PP_APTQ_CPM_DEVICE_DATA_NULL = DEV_MGR_SRV_HEADER_ID_START + 2050;
    public static final int PP_CPURR_MUSER_RQSTD_PRJCTN_GET_DEVICE_DATA_NULL = DEV_MGR_SRV_HEADER_ID_START + 2051;
    public static final int PP_CPURR_MUSER_RQSTD_PRJCTN_NULL = DEV_MGR_SRV_HEADER_ID_START + 2052;
    public static final int PP_ASCPTQ_DEVICE_DATA_NULL = DEV_MGR_SRV_HEADER_ID_START + 2053;
    public static final int DMS_RTESM_ESM_BINDER_NULL = DEV_MGR_SRV_HEADER_ID_START + 2054;
    public static final int DMS_RTESM_INTENT_NULL = DEV_MGR_SRV_HEADER_ID_START + 2055;
    public static final int DMS_OAS_MDMS_INTERFACE_IMPL_NULL = DEV_MGR_SRV_HEADER_ID_START + 2056;
    public static final int DMS_OAR_MDMS_INTERFACE_IMPL_NULL = DEV_MGR_SRV_HEADER_ID_START + 2057;

    public static final int DMS_OARE_MCONNECTION_POLICY_MANAGER_NULL = DEV_MGR_SRV_HEADER_ID_START + 2059;
    public static final int HOSCH_INTENT_NULL = DEV_MGR_SRV_HEADER_ID_START + 2060;
    public static final int HOSCH_DEVICE_MANAGER_DATA_NULL = DEV_MGR_SRV_HEADER_ID_START + 2061;
    public static final int DISM_CONSTRUCTOR_CONTEXT_NULL = DEV_MGR_SRV_HEADER_ID_START + 2062;
    public static final int DISM_BIS_CONTEXT_NULL = DEV_MGR_SRV_HEADER_ID_START + 2063;
    public static final int DISM_STSSL_MINFTNMNT_STATE_MNGR_SRVC_OR_SYSTM_STATE_LISTNR_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 2064;
    public static final int DISM_USTSSL_MINFTNMNT_STATE_MNGR_SRVC_OR_SYSTM_STATE_LISTNR_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 2065;
    public static final int DISM_OSC_MSYSTEM_STATE_LISTNR_NULL = DEV_MGR_SRV_HEADER_ID_START + 2066;
    public static final int DISM_OSC_MINFOTAINMENT_STATE_MNGR_SRVC_NULL = DEV_MGR_SRV_HEADER_ID_START + 2067;
    public static final int DISM_OSC_SERVICE_NULL = DEV_MGR_SRV_HEADER_ID_START + 2068;
    public static final int DISM_UBS_MSERVICE_CNNCTN_OR_MCONTEXT_NULL = DEV_MGR_SRV_HEADER_ID_START + 2069;
    public static final int DISM_GECS_MSERVICE_CNNCTN_OR_MCONTEXT_NULL = DEV_MGR_SRV_HEADER_ID_START + 2070;
    public static final int BPQH_GDI_DEVICE_ID_PROFILE_NAME_NULL = DEV_MGR_SRV_HEADER_ID_START + 2071;
    public static final int BPQH_GDI_DEVICE_ID_ARRAY_NULL = DEV_MGR_SRV_HEADER_ID_START + 2072;
    public static final int BPQH_GPN_DEVICE_ID_PROFILE_NAME_NULL = DEV_MGR_SRV_HEADER_ID_START + 2073;
    public static final int BPQH_GPN_PROFILE_NAME_ARRAY_NULL = DEV_MGR_SRV_HEADER_ID_START + 2074;
    public static final int BPQH_GDIPNC_DEVICE_ID_PROFILE_NAME_NULL = DEV_MGR_SRV_HEADER_ID_START + 2075;
    public static final int BPQH_GDIPNC_PROFILE_NAME_ARRAY_NULL = DEV_MGR_SRV_HEADER_ID_START + 2076;
    public static final int BPQH_GCRT_DEVICE_ID_PROFILE_NAME_NULL = DEV_MGR_SRV_HEADER_ID_START + 2077;
    public static final int BPQH_GCRT_PROFILE_NAME_ARRAY_NULL = DEV_MGR_SRV_HEADER_ID_START + 2078;
    public static final int BPQH_GIPAC_DEVICE_ID_PROFILE_NAME_NULL = DEV_MGR_SRV_HEADER_ID_START + 2079;
    public static final int BPQH_GIPAC_PROFILE_NAME_ARRAY_NULL = DEV_MGR_SRV_HEADER_ID_START + 2080;
    public static final int BPQH_GILMR_DEVICE_ID_PROFILE_NAME_NULL = DEV_MGR_SRV_HEADER_ID_START + 2081;
    public static final int BPQH_GILMR_PROFILE_NAME_ARRAY_NULL = DEV_MGR_SRV_HEADER_ID_START + 2082;
    public static final int BPQH_GLAC_DEVICE_ID_PROFILE_NAME_NULL = DEV_MGR_SRV_HEADER_ID_START + 2083;
    public static final int BPQH_GLAC_PROFILE_NAME_ARRAY_NULL = DEV_MGR_SRV_HEADER_ID_START + 2084;
    public static final int BPQH_GIUR_DEVICE_ID_PROFILE_NAME_NULL = DEV_MGR_SRV_HEADER_ID_START + 2085;
    public static final int BPQH_GIUR_PROFILE_NAME_ARRAY_NULL = DEV_MGR_SRV_HEADER_ID_START + 2086;
    public static final int BPQH_GIUR_USER_REQUEST_NULL = DEV_MGR_SRV_HEADER_ID_START + 2087;
    public static final int BPQH_VASAC_MDEVICE_CONNECTION_LISTNR_NULL = DEV_MGR_SRV_HEADER_ID_START + 2088;
    public static final int BPQH_PPIFQ_MPENDING_ITEMS_MAP_EMPTY = DEV_MGR_SRV_HEADER_ID_START + 2089;
    public static final int BPQH_DAA2D_DEVICE_DATA_NULL = DEV_MGR_SRV_HEADER_ID_START + 2090;
    public static final int BPQH_DAA2D_A2DP_CONNECTED_LIST_NULL = DEV_MGR_SRV_HEADER_ID_START + 2091;
    public static final int UD_CD_SUSER_DB_INSTANCE_ALREADY_NULL_LEAVE_IT = DEV_MGR_SRV_HEADER_ID_START + 2092;
    public static final int CPM_RPLM_DEVICE_ID_NULL = DEV_MGR_SRV_HEADER_ID_START + 2093;
    public static final int CPM_RPLM_MCONNECTION_MANAGER_NULL = DEV_MGR_SRV_HEADER_ID_START + 2094;

    public static final int CPM_SPARCB_OF_DEVICE_DATA = DEV_MGR_SRV_HEADER_ID_START + 2097;
    public static final int DMCBEH_HM_CONNECTION_POLICY_MANAGER_NULL = DEV_MGR_SRV_HEADER_ID_START + 2098;
    public static final int PSI_GCCL_MPHONE_SERVICE_NULL = DEV_MGR_SRV_HEADER_ID_START + 2099;
    public static final int PSI_GMT_MPHONE_SERVICE_NULL = DEV_MGR_SRV_HEADER_ID_START + 2100;
    public static final int PSEH_HM_PHONE_CALLBACK_MNGR_MODEL_INSTANCE_NULL = DEV_MGR_SRV_HEADER_ID_START + 2101;
    public static final int PBAPCM_HM_PBAP_CONNECTION_MANAGER_INSTANCE_NULL = DEV_MGR_SRV_HEADER_ID_START + 2102;
    public static final int DLM_SPES_MDEVICE_INFO_DB_HANDLER_NULL = DEV_MGR_SRV_HEADER_ID_START + 2103;
    public static final int DLM_FDLC_FAVORITE_LIST_NULL_OR_EMPTY = DEV_MGR_SRV_HEADER_ID_START + 2104;
    public static final int CM_OF_INVALID_OPERATION = DEV_MGR_SRV_HEADER_ID_START + 2105;
    public static final int PBAPCM_CONNECT_CONNECTION_STATUS_NULL = DEV_MGR_SRV_HEADER_ID_START + 2106;
    public static final int PBAPCM_UPPCS_CONNECTED_DEVICES_NULL = DEV_MGR_SRV_HEADER_ID_START + 2107;

    public static final int DEV_MGR_SRV_DEVICE_START_ON_PROFILE_STATUS_CHANGED_IS_APPLE =
            DEV_MGR_SRV_HEADER_ID_START + 2108;
    public static final int HFP_CM_GCDD_MDEVICE_STATUS_MANAGER_NULL = DEV_MGR_SRV_HEADER_ID_START + 2109;

    public static final int PP_HANDLE_PROJECTION_DISCONNECTION_WIFI_AA_SUPPORT =
            DEV_MGR_SRV_HEADER_ID_START + 2110;

    public static final int CPM_ADD_USB_TO_DB_GLOBAL_DND_STATUS
            = DEV_MGR_SRV_HEADER_ID_START + 2111;

    public static final int CPM_REMOVE_LEAST_USED_DEVICE
            = DEV_MGR_SRV_HEADER_ID_START + 2112;

    public static final int EP_SEND_MAX_PAIRED_DEVICE_POPUP
            = DEV_MGR_SRV_HEADER_ID_START + 2113;

    public static final int EP_LEAST_USED_DEVICE_NAME
            = DEV_MGR_SRV_HEADER_ID_START + 2114;

    public static final int EP_NEWLY_ADDED_DEVICE_ID
            = DEV_MGR_SRV_HEADER_ID_START + 2117;

    public static final int CPM_PERFORM_CLICK_NO_MAX_PAIRED_DEV_ID_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 2119;

    public static final int CPM_PERFORM_ACTION_CLICK_YES_MAX_PAIRED_DEV_NAME
            = DEV_MGR_SRV_HEADER_ID_START + 2120;

    public static final int CPM_PERFORM_ACTION_CLICK_YES_MAX_PAIRED_DEV_ID_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 2123;

    public static final int CPM_PERFORM_CLICK_YES_MAX_PAIRED_DEV_ID_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 2124;

    public static final int CPM_PERFORM_IS_ACTION_UUID_RECEIVED
            = DEV_MGR_SRV_HEADER_ID_START + 2125;

    public static final int CPM_PERFORM_ACTION_CLICK_YES_MAX_PAIRED
            = DEV_MGR_SRV_HEADER_ID_START + 2126;

    public static final int CPM_PERFORM_CLICK_YES_MAX_PAIRED_IS_WIRED
            = DEV_MGR_SRV_HEADER_ID_START + 2127;

    public static final int CPM_PERFORM_CLICK_YES_MAX_PAIRED_DEV_ID
            = DEV_MGR_SRV_HEADER_ID_START + 2128;

    public static final int CPM_PERFORM_CLICK_NO_MAX_PAIRED_IS_WIRED
            = DEV_MGR_SRV_HEADER_ID_START + 2129;

    public static final int CPM_PERFORM_ACTION_CLICK_NO_MAX_PAIRED
            = DEV_MGR_SRV_HEADER_ID_START + 2130;

    public static final int CPM_PERFORM_ACTION_CLICK_NO_MAX_PAIRED_DEV_ID
            = DEV_MGR_SRV_HEADER_ID_START + 2131;

    public static final int CPM_PERFORM_ACTION_CLICK_NO_MAX_PAIRED_DEV_ID_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 2132;

    public static final int CPM_CHECK_IF_MAX_PAIRED_DEV_ADDRESS
            = DEV_MGR_SRV_HEADER_ID_START + 2133;

    public static final int CM_REMOVE_LEAST_USED_DEVICE
            = DEV_MGR_SRV_HEADER_ID_START + 2134;

    public static final int CPM_SDPDIPRECORD_IS_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 2135;

    public static final int DEV_MGR_SRV_PHONE_STATUS
            = DEV_MGR_SRV_HEADER_ID_START + 2136;

    public static final int DMS_PBAP_CONN_MGR_REQ_MAP_SET
            = DEV_MGR_SRV_HEADER_ID_START + 2137;

    public static final int DMS_PBAP_CONN_MGR_CHK_PBAP_CONN_INVALID
            = DEV_MGR_SRV_HEADER_ID_START + 2138;

    public static final int DMS_CPM_PHONE_BOOK_DOWN_VALIDITY_DEVICE_ID_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 2139;

    public static final int DEV_MGR_SRV_CHECK_HFP_AFTER_DISCONNECTION_FINAL_STATUS
            = DEV_MGR_SRV_HEADER_ID_START + 2142;

    public static final int DEV_MGR_SRV_CHECK_A2DP_AFTER_DISCONNECTION_PREV_A2DP
            = DEV_MGR_SRV_HEADER_ID_START + 2143;

    public static final int DEV_MGR_SRV_CHECK_A2DP_AFTER_DISCONNECTION_FINAL_STATUS
            = DEV_MGR_SRV_HEADER_ID_START + 2145;

    public static final int CONNECTION_POLICY_MANAGER_BOTH_PROFILE_DISCONNECTED
            = DEV_MGR_SRV_HEADER_ID_START + 2146;

    public static final int DEV_MGR_SRV_CHECK_HFP_AFTER_DISCONNECTION_HFP_STATUS
            = DEV_MGR_SRV_HEADER_ID_START + 2147;

    public static final int CONNECTION_POLICY_MANAGER_LAST_DISCONNECTED_HFP_DATA
            = DEV_MGR_SRV_HEADER_ID_START + 2148;

    public static final int CONNECTION_POLICY_MANAGER_DEVICEDATA_A2DP_PREVIOUS_CHECK
            = DEV_MGR_SRV_HEADER_ID_START + 2149;

    public static final int CONNECTION_POLICY_MANAGER_CHECK_CURRENT_DEVICE_ID
            = DEV_MGR_SRV_HEADER_ID_START + 2150;

    public static final int CONNECTION_POLICY_MANAGER_CHECK_PREVIOUS_DEVICE_ID
            = DEV_MGR_SRV_HEADER_ID_START + 2151;

    public static final int CONNECTION_POLICY_MANAGER_CHECK_IS_USER_REQ
            = DEV_MGR_SRV_HEADER_ID_START + 2152;

    public static final int CONNECTION_POLICY_MANAGER_CHECK_PAIREDLIST
            = DEV_MGR_SRV_HEADER_ID_START + 2154;

    public static final int CONN_POLICY_MGR_A2DP_PREV_CONNECTION_DEVICE_DATA_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 2155;

    public static final int DEV_MGR_SRV_CHECK_AND_NOTIFY_CONNECTION_LOST_BOTH
            = DEV_MGR_SRV_HEADER_ID_START + 2157;

    public static final int PAM_SET_LAST_ACTIVE_STATE =
            DEV_MGR_SRV_HEADER_ID_START + 2158;

    public static final int PAM_SET_LAST_ACTIVE_STATE_CAPABILITY =
            DEV_MGR_SRV_HEADER_ID_START + 2159;

    public static final int CPM_IS_PROJECTION_ACTIVE_IN_OTHER_DEVICE =
            DEV_MGR_SRV_HEADER_ID_START + 2160;

    public static final int TIMER_EXPIRED_AND_SWITCHED_TO_NATIVE
            = DEV_MGR_SRV_HEADER_ID_START + 2161;
    public static final int BROADCAST_SEND_TO_HMI = DEV_MGR_SRV_HEADER_ID_START + 2162;
    public static final int CPM_CALL_LIST_SIZE = DEV_MGR_SRV_HEADER_ID_START + 2163;
    public static final int CPM_CALL_STATUS = DEV_MGR_SRV_HEADER_ID_START + 2164;
    public static final int CPM_CALL_DISCONNECTION_CAUSE = DEV_MGR_SRV_HEADER_ID_START + 2165;
    public static final int CPM_SHOW_CL_SCREEN = DEV_MGR_SRV_HEADER_ID_START + 2166;
    public static final int CPM_IS_MULTI_CALL = DEV_MGR_SRV_HEADER_ID_START + 2167;

    public static final int CPM_IGNORE_STATUS = DEV_MGR_SRV_HEADER_ID_START + 2170;
    public static final int CPM_NO_NEED_TO_CLOSE_CL = DEV_MGR_SRV_HEADER_ID_START + 2171;
    public static final int CPM_PREV_STATE_DIAL_OR_HOLD_ACTIV = DEV_MGR_SRV_HEADER_ID_START + 2172;
    public static final int CPM_PREV_STATE_TRUE = DEV_MGR_SRV_HEADER_ID_START + 2173;
    public static final int CPM_UNWANTED_TERMINATE = DEV_MGR_SRV_HEADER_ID_START + 2174;
    public static final int CPM_OTHER_CALL_STATE = DEV_MGR_SRV_HEADER_ID_START + 2175;
    public static final int BP_IS_CONN_REQ_STATUS = DEV_MGR_SRV_HEADER_ID_START + 2176;
    public static final int BP_IS_CONN_REQ_BT_DEV_ID = DEV_MGR_SRV_HEADER_ID_START + 2177;
    public static final int CPM_CANCEL_BOND_FOR_UNWNTD_SSP_REQST
            = DEV_MGR_SRV_HEADER_ID_START + 2178;

    public static final int CM_CL_REQST_PRJN = DEV_MGR_SRV_HEADER_ID_START + 2179;
    public static final int CM_DEV_NOT_CONNECTED = DEV_MGR_SRV_HEADER_ID_START + 2180;
    public static final int PAM_CLEAR_LAST_ACTIVE_STATE = DEV_MGR_SRV_HEADER_ID_START + 2181;

    public static final int DEV_MGR_SRV_PS_CONNNECTED
            = DEV_MGR_SRV_HEADER_ID_START + 2182;
    public static final int DEV_MGR_SRV_PS_DISCONNNECTED
            = DEV_MGR_SRV_HEADER_ID_START + 2183;
    public static final int PS_INTERFACE_PHONE_SERVICE_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 2184;
    public static final int DEV_MGR_SRV_SIRI_STATUS = DEV_MGR_SRV_HEADER_ID_START + 2185;
    public static final int DEV_MGR_SRV_SIRI_INIT_SDP = DEV_MGR_SRV_HEADER_ID_START + 2186;
    public static final int DEV_SIRI_ALLREADY_INIT = DEV_MGR_SRV_HEADER_ID_START + 2187;
    public static final int CPM_SCAN_MODE = DEV_MGR_SRV_HEADER_ID_START + 2188;
    public static final int CPM_USER_RQST = DEV_MGR_SRV_HEADER_ID_START + 2189;
    public static final int CPM_DELETE_DEVICE = DEV_MGR_SRV_HEADER_ID_START + 2190;
    public static final int CPM_DELETE_DEVICE_FRM_STOP_PAIRING = DEV_MGR_SRV_HEADER_ID_START + 2191;
    public static final int CPM_STOP_BT_PAIRING_STATUS = DEV_MGR_SRV_HEADER_ID_START + 2192;
    public static final int CPM_DELETE_DEVICE_CALLED_FRM_BONDED_STATE
            = DEV_MGR_SRV_HEADER_ID_START + 2193;
    public static final int CPM_DELETE_DEVICE_FRM_UNPAIR = DEV_MGR_SRV_HEADER_ID_START + 2194;

    public static final int CPM_STOP_BT_PAIRING = DEV_MGR_SRV_HEADER_ID_START + 2196;
    public static final int EP_CL_CONNECTING_SHOWING = DEV_MGR_SRV_HEADER_ID_START + 2197;
    public static final int BP_IS_CONN_REQ_DEV_ID = DEV_MGR_SRV_HEADER_ID_START + 2198;
    public static final int BP_IS_CONN_REQ_USER_REQUESTED = DEV_MGR_SRV_HEADER_ID_START + 2199;
    public static final int CPM_SET_SCRN_TRSTN_STATUS = DEV_MGR_SRV_HEADER_ID_START + 2200;
    public static final int PP_IS_PHONE_SCRN_SHOWING = DEV_MGR_SRV_HEADER_ID_START + 2201;
    public static final int PP_TAB_SWITCHED = DEV_MGR_SRV_HEADER_ID_START + 2202;
    public static final int DSPL_CALL_SCRN_STATUS = DEV_MGR_SRV_HEADER_ID_START + 2203;
    public static final int HUL_IS_PHONE_SCRN_SHWING = DEV_MGR_SRV_HEADER_ID_START + 2204;
    public static final int CPM_IS_MULTI_TERMINATE = DEV_MGR_SRV_HEADER_ID_START + 2205;
    public static final int CPM_GET_SCRN_TRSTN_STATUS = DEV_MGR_SRV_HEADER_ID_START + 2206;
    public static final int DMS_EVEVNT_PRODUCER_NOTIFY_ACTIVE_CALL_IN_PROGRESS
            = DEV_MGR_SRV_HEADER_ID_START + 2207;

    public static final int DMS_BLUETOOTH_PROXY_EVENT_PRODUCER_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 2208;

    public static final int DMS_BLUETOOTH_PROXY_EVENT_CNNPOLICY_MGR_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 2209;

    public static final int DMS_BLUETOOTH_PROXY_DISSCONNECT_ALL_PROFILES
            = DEV_MGR_SRV_HEADER_ID_START + 2210;

    public static final int DMS_BLUETOOTH_PROXY_CALL_DATA_LIST_SIZE
            = DEV_MGR_SRV_HEADER_ID_START + 2211;

    public static final int PROJECTION_PROXY_CONN_MGR_NULL = DEV_MGR_SRV_HEADER_ID_START + 2212;

    public static final int CM_CL_REQUEST_COUNT = DEV_MGR_SRV_HEADER_ID_START + 2213;

    public static final int EP_SND_CNCTG_STATUS_TO_HMI_TRGRD = DEV_MGR_SRV_HEADER_ID_START + 2214;

    public static final int CPM_DISABLE_OTHER_PROJECTION_PROFILE = DEV_MGR_SRV_HEADER_ID_START + 2216;
    public static final int CPM_START_AUTO_CONNECTION_TIMER_ALREADY_RUNNING = DEV_MGR_SRV_HEADER_ID_START + 2217;
    public static final int CPM_CANCEL_AUTO_CONNECTION_TIMER = DEV_MGR_SRV_HEADER_ID_START + 2218;
    public static final int CPM_START_AUTO_CONNECTION_TIMER_RUN = DEV_MGR_SRV_HEADER_ID_START + 2219;

    public static final int DU_IS_CONNECTED = DEV_MGR_SRV_HEADER_ID_START + 2221;

    public static final int CPM_UPDATE_PROJECTION_CAPABILITIES_PROFILE_TYPE
            = DEV_MGR_SRV_HEADER_ID_START + 2222;

    public static final int CONNECTION_POLICY_MANAGER_IS_DEVICE_PROFILE_ENABLED_PROFILE_STATUS =
            DEV_MGR_SRV_HEADER_ID_START + 2224;
    public static final int DEV_MGR_SRV_HFP_CONNECTION_MANAGER_HFP_PROFILE_DISCONNECT =
            DEV_MGR_SRV_HEADER_ID_START + 2225;
    public static final int DEV_MGR_SRV_USB_CAP = DEV_MGR_SRV_HEADER_ID_START + 2228;
    public static final int DEV_MGR_SRV_DEV_DATA_NULL = DEV_MGR_SRV_HEADER_ID_START + 2229;
    public static final int DEV_MGR_SRV_NO_CARLIFE_CAP = DEV_MGR_SRV_HEADER_ID_START + 2230;
    public static final int DEV_MGR_SRV_USB_CAP_NULL = DEV_MGR_SRV_HEADER_ID_START + 2231;

    public static final int DM_TBM_E_CALL_STATE_CHANGED_UNHANDLED
            = DEV_MGR_SRV_HEADER_ID_START + 2232;
    public static final int DM_TBM_ASSIST_CALL_STATE_CHANGED_UNHANDLED
            = DEV_MGR_SRV_HEADER_ID_START + 2233;
    public static final int CM_CLICKED_CALL_BACK_CREATED =
            DEV_MGR_SRV_HEADER_ID_START + 2234;
    public static final int CPM_DEV_DATA_NULL =
            DEV_MGR_SRV_HEADER_ID_START + 2235;
    public static final int CPM_PROFILE_NAME =
            DEV_MGR_SRV_HEADER_ID_START + 2236;

    public static final int CPM_CANCEL_NOT_REQUESTED =
            DEV_MGR_SRV_HEADER_ID_START + 2238;

    public static final int BP_IS_PBAP_REQ_FRM_DM_MGR_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 2239;
    public static final int BP_IS_PBAP_REQ_FRM_DM
            = DEV_MGR_SRV_HEADER_ID_START + 2240;
    public static final int DEV_MGR_CONN_POLICY_MGR_CHK_DISCONNECT_CALLED
            = DEV_MGR_SRV_HEADER_ID_START + 2241;
    public static final int DEV_MGR_CONN_POLICY_MGR_CHK_DCNT_PBAP_EMEA_NOT_MET
            = DEV_MGR_SRV_HEADER_ID_START + 2242;

    public static final int DISM_IS_FULL_STATE_TIMER_REQUIRED
            = DEV_MGR_SRV_HEADER_ID_START + 2243;
    public static final int DISM_IS_FULL_STATE_TIMER_NEEDED
            = DEV_MGR_SRV_HEADER_ID_START + 2244;
    public static final int BT_Q_HANDLER_REMOVE_ALL_CONNECT_FROM_QUEUE
            = DEV_MGR_SRV_HEADER_ID_START + 2245;
    public static final int CPM_PERFORM_RESET_AUTO_CONNECTION
            = DEV_MGR_SRV_HEADER_ID_START + 2246;

    public static final int CM_SET_FORCE_CAP_UPDATING_DEVICE = DEV_MGR_SRV_HEADER_ID_START + 2247;

    public static final int CM_IS_FORCE_CAP_UPDATING = DEV_MGR_SRV_HEADER_ID_START + 2248;

    public static final int CPM_DELETE_DEVICE_BLOCKED_FORCE_CAP_UPDATE_ONGOING
            = DEV_MGR_SRV_HEADER_ID_START + 2249;

    public static final int RUN_AND_CLEAR_FORCE_CAP_UPDATE_TIMER
            = DEV_MGR_SRV_HEADER_ID_START + 2250;

    public static final int FORCE_CAP_UPDATE_TIMER_TASK_RUN_NO_DELETE
            = DEV_MGR_SRV_HEADER_ID_START + 2251;

    public static final int FORCE_CAP_UPDATE_TIMER_TASK_RUN_DELETE
            = DEV_MGR_SRV_HEADER_ID_START + 2252;

    public static final int FORCE_CAP_UPDATE_TIMER_TASK_RUN
            = DEV_MGR_SRV_HEADER_ID_START + 2253;

    public static final int FORCE_CAP_UPDATE_TIMER_TASK_SET_DELETE_DEVICE
            = DEV_MGR_SRV_HEADER_ID_START + 2254;

    public static final int CM_SET_FORCE_CAP_UPDATING_DEVICE_TIMER_STARTED
            = DEV_MGR_SRV_HEADER_ID_START + 2255;

    public static final int CM_NOTIFY_REQUEST_CAPABILITIES_UPDATE_DONE
            = DEV_MGR_SRV_HEADER_ID_START + 2256;

    public static final int CPM_GET_CONNECTION_MANAGER_ID_NULL_DEVICE
            = DEV_MGR_SRV_HEADER_ID_START + 2257;

    public static final int CM_SET_DEVICE_TO_DELETE_NO_TIMER
            = DEV_MGR_SRV_HEADER_ID_START + 2258;

    public static final int CM_RUN_AND_CLEAR_FORCE_CAP_UPDATE_TIMER_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 2259;

    public static final int CM_RUN_AND_CLEAR_FORCE_CAP_UPDATE_TIMER_TASK_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 2260;

    public static final int FORCE_CAP_UPDATE_TIMER_TASK_SET_DELETE_DEVICE_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 2261;

    public static final int CPM_CHECK_AND_FORCE_DISCONNECT_BT_PROFILES_NULL_DEVICE
            = DEV_MGR_SRV_HEADER_ID_START + 2262;

    public static final int CPM_GET_CONNECTION_MANAGER_ID = DEV_MGR_SRV_HEADER_ID_START + 2263;

    public static final int CPM_PROJECTION_REQUEST_ONGOING_FOR_ANY_DEVICE
            = DEV_MGR_SRV_HEADER_ID_START + 2264;
    public static final int CPM_PROJECTION_REQUEST_ONGOING_FOR_ANY_DEVICE_STATUS
            = DEV_MGR_SRV_HEADER_ID_START + 2265;
    public static final int CPM_PROJECTION_REQUEST_ONGOING_CAR_LIFE
            = DEV_MGR_SRV_HEADER_ID_START + 2266;
    public static final int CPM_PROJECTION_ACTIVE_CAR_LIFE
            = DEV_MGR_SRV_HEADER_ID_START + 2267;
    public static final int EP_BONDED_DEVICE_ID = DEV_MGR_SRV_HEADER_ID_START + 2268;
    public static final int CPM_IS_OTHER_PRJN_ACTIVE = DEV_MGR_SRV_HEADER_ID_START + 2269;


    public static final int DEV_MGR_CONN_POLICY_MGR_DISABLE_PHONE_PROFILES_HFP_STATUS
            = DEV_MGR_SRV_HEADER_ID_START + 2270;
    public static final int DEV_MGR_CONN_POLICY_MGR_DISABLE_PHONE_PROFILES_A2DP_STATUS
            = DEV_MGR_SRV_HEADER_ID_START + 2271;

    public static final int A2DP_CONN_MGR_REMOVE_DEVICE
            = DEV_MGR_SRV_HEADER_ID_START + 2272;
    public static final int A2DP_CONN_MGR_UPDATE_CONNECTED_DEVICE_MAP
            = DEV_MGR_SRV_HEADER_ID_START + 2273;

    public static final int BP_IS_BTSA_CONNECTED
            = DEV_MGR_SRV_HEADER_ID_START + 2274;

    public static final int AVRCP_CONNECTED_MAP_DEVICE_IDS
            = DEV_MGR_SRV_HEADER_ID_START + 2275;

    public static final int CPM_AVRCP_CONNECTED_DEVICE_NAME
            = DEV_MGR_SRV_HEADER_ID_START + 2276;

    public static final int CPM_AVRCP_CONNECTION_LOST_POPUP_TRIGGERED
            = DEV_MGR_SRV_HEADER_ID_START + 2277;

    public static final int PCD_SET_A2DP_DEV_ID
            = DEV_MGR_SRV_HEADER_ID_START + 2278;

    public static final int PCD_SET_A2DP_CONNECT_STATUS
            = DEV_MGR_SRV_HEADER_ID_START + 2279;

    public static final int DMS_BLUETOOTH_PROXY_GET_ECALL_STATUS
            = DEV_MGR_SRV_HEADER_ID_START + 2280;

    public static final int DMS_TBS_CALL_STATE
            = DEV_MGR_SRV_HEADER_ID_START + 2281;

    public static final int BPQH_START_TIMER_ALREADY_RUNNING
            = DEV_MGR_SRV_HEADER_ID_START + 2282;
    public static final int GSCD_SOS_STATUS = DEV_MGR_SRV_HEADER_ID_START + 2283;
    public static final int DEV_MGR_SRV_DEVICE_SOS_TYPE_REMOTE_EXCEPTION = DEV_MGR_SRV_HEADER_ID_START + 2284;
    public static final int PSI_GSCD_MPHONE_SERVICE_NULL = DEV_MGR_SRV_HEADER_ID_START + 2285;

    public static final int HFP_CM_REM_DEV_STS_MGR_NULL = DEV_MGR_SRV_HEADER_ID_START + 2287;
    public static final int DEV_MGR_SRV_DEVICE_STATUS_MANAGER_REMOVE_DEVICE_STATUS_MAP
            = DEV_MGR_SRV_HEADER_ID_START + 2288;

    public static final int CPM_CP_FAILURE
            = DEV_MGR_SRV_HEADER_ID_START + 2289;
    public static final int DEV_MGR_SRV_PORT_TYPE =
            DEV_MGR_SRV_HEADER_ID_START + 2290;
    public static final int CPM_ON_CALL_BACK_EXCEPTION =
            DEV_MGR_SRV_HEADER_ID_START + 2291;

    public static final int BT_PROFILE_QUEUE_HANDLER_PROFILE_TYPE
            = DEV_MGR_SRV_HEADER_ID_START + 2292;

    public static final int BP_IS_DEVICE_ONLY_SUPPORT_PROJECTION = DEV_MGR_SRV_HEADER_ID_START + 2293;
    public static final int BP_IS_PRJN_ONLY_SUPPORT_DEV_DATA = DEV_MGR_SRV_HEADER_ID_START + 2294;

    public static final int EP_BROADCAST_CALLBACKS_NULL = DEV_MGR_SRV_HEADER_ID_START + 2295;

    public static final int CPM_SET_MAX_DEVICE_COUNT = DEV_MGR_SRV_HEADER_ID_START + 2296;
    public static final int CPM_GET_MAX_DEVICE_COUNT = DEV_MGR_SRV_HEADER_ID_START + 2297;
    public static final int DU_SET_MAX_DEVICE_COUNT = DEV_MGR_SRV_HEADER_ID_START + 2298;
    public static final int DMS_CPM_PHONE_BOOK_DOWN_VALIDITY_DEV_ID_CLEARED = DEV_MGR_SRV_HEADER_ID_START + 2299;
    public static final int CPM_RMV_DEV_FRM_AUTO_CNCTN_DATA = DEV_MGR_SRV_HEADER_ID_START + 2301;
    public static final int CPM_RMV_DEV_FRM_AUTO_CNCTN_DATA_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 2302;

    public static final int DU_LAST_PROJECTION_CAP = DEV_MGR_SRV_HEADER_ID_START + 2303;
    public static final int DU_PROJECTION_PROFILE_TYPE = DEV_MGR_SRV_HEADER_ID_START + 2304;
    public static final int DU_LAST_PROJECTION_PROFILE_TYPE = DEV_MGR_SRV_HEADER_ID_START + 2305;

    public static final int DEV_MGR_SRV_HCM_UCDM_DEVICE_ID = DEV_MGR_SRV_HEADER_ID_START + 2306;

    public static final int DEV_MGR_SRV_HCM_UCDM_COUNT = DEV_MGR_SRV_HEADER_ID_START + 2307;

    public static final int DEV_MGR_SRV_HCM_UCDM_HFP_CMAP_DEV_IDS = DEV_MGR_SRV_HEADER_ID_START + 2308;

    public static final int HFP_CONN_MGR_REMOVE_DEVICE = DEV_MGR_SRV_HEADER_ID_START + 2309;

    public static final int CPM_CONNECT_PBAP = DEV_MGR_SRV_HEADER_ID_START + 2310;

    public static final int CM_PAIRING_TIMER_STARTED = DEV_MGR_SRV_HEADER_ID_START + 2312;
    public static final int CM_PAIRING_TIMER_EXECUTED = DEV_MGR_SRV_HEADER_ID_START + 2313;
    public static final int BPQH_PMSC_CANCEL_TIMER_CALLED = DEV_MGR_SRV_HEADER_ID_START + 2314;
    public static final int BPQH_START_TIMER_CONN_PROGRESS = DEV_MGR_SRV_HEADER_ID_START + 2315;
    public static final int BT_PROFILE_QUEUE_HANDLER_CANCEL_PROJECT_REQUEST = DEV_MGR_SRV_HEADER_ID_START + 2316;
    public static final int CPM_CHK_DCNT_IS_REQ_FRM_DM =
            DEV_MGR_SRV_HEADER_ID_START + 2318;
    public static final int BT_PROFILE_QUEUE_IS_SAME_REQUEST_PENDING_FROM_DM =
            DEV_MGR_SRV_HEADER_ID_START + 2319;
    public static final int DEV_SRV_IMPL_CALLING_ID = DEV_MGR_SRV_HEADER_ID_START + 2320;
    public static final int CM_UPDATE_PRJN_STATUS = DEV_MGR_SRV_HEADER_ID_START + 2321;
    public static final int CM_UPDATE_PRJN_TYPE = DEV_MGR_SRV_HEADER_ID_START + 2322;
    public static final int CM_UPDATE_PRJN_STOP_OPRN = DEV_MGR_SRV_HEADER_ID_START + 2323;
    public static final int CM_UPDATE_PRJN_DEV_DATA_NULL = DEV_MGR_SRV_HEADER_ID_START + 2324;
    public static final int PP_GET_PRJN_OPRTN =  DEV_MGR_SRV_HEADER_ID_START + 2325;
    public static final int PP_GET_ACTIVE_PRJN = DEV_MGR_SRV_HEADER_ID_START + 2326;
    public static final int BP_DPP_DEV_ID = DEV_MGR_SRV_HEADER_ID_START + 2327;
    public static final int BP_DPP_PROFILE_TYPE = DEV_MGR_SRV_HEADER_ID_START + 2328;
    public static final int BP_DPP_IS_FROM_SETTINGS = DEV_MGR_SRV_HEADER_ID_START + 2329;
    public static final int A2DP_CONN_MGR_REMOVE_DEV_BT_ADDRESS = DEV_MGR_SRV_HEADER_ID_START + 2330;
    public static final int A2DP_CONN_MGR_UPDATE_CONNECTED_DEVICE_MAP_CONN_STATE
            = DEV_MGR_SRV_HEADER_ID_START + 2331;
    public static final int DMS_DEVICE_INFO_DB_HANDLER_SET_LAST_ACTIVE_TIME_DEFAULT_COUNT
            = DEV_MGR_SRV_HEADER_ID_START + 2332;
    public static final int CPM_UPDATE_COM_DEVICE = DEV_MGR_SRV_HEADER_ID_START + 2333;
    public static final int CPM_PROJECTION_PROFILE = DEV_MGR_SRV_HEADER_ID_START + 2337;
    public static final int BP_SET_PAIRING_PRGRSS = DEV_MGR_SRV_HEADER_ID_START + 2338;
    public static final int BP_GET_PAIRING_PRGRSS = DEV_MGR_SRV_HEADER_ID_START + 2339;



    public static final int CPM_LAST_NOTIFIED_DEVICE_DATA = DEV_MGR_SRV_HEADER_ID_START + 2340;
    public static final int CPM_DEVICE_DATA = DEV_MGR_SRV_HEADER_ID_START + 2341;
    public static final int CPM_DEVICE_DATA_IS_CHANGED = DEV_MGR_SRV_HEADER_ID_START + 2342;

    public static final int CPM_CHECK_PROJECTION_AND_PROCESS_UNPAIR_REQUEST = DEV_MGR_SRV_HEADER_ID_START + 2343;

    public static final int CPM_SET_LAST_REMOVED_DEVICE_ID = DEV_MGR_SRV_HEADER_ID_START + 2344;

    public static final int CPM_DELETE_DEVICE_AND_NOTIFY_BLOCKED_PROJECTION_ACTIVE = DEV_MGR_SRV_HEADER_ID_START + 2345;

    public static final int BPHQ_PROCEEDING_PRJN = DEV_MGR_SRV_HEADER_ID_START + 2346;
    public static final int BPHQ_INVALID_CASE = DEV_MGR_SRV_HEADER_ID_START + 2347;
    public static final int BPHQ_INVALID_CASE_NEW_PRGRSS = DEV_MGR_SRV_HEADER_ID_START + 2348;

    public static final int CM_IGNORE_CL_RETRY = DEV_MGR_SRV_HEADER_ID_START + 2349;
    public static final int CM_CL_RETRY = DEV_MGR_SRV_HEADER_ID_START + 2350;


    public static final int CPM_SYSTEM_TIME_CHANGE_ONRECEIVE_ACTION
            = DEV_MGR_SRV_HEADER_ID_START + 2351;

    public static final int CPM_SYSTEM_TIME_CHANGE_EVENT_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 2352;

    public static final int CPM_SYSTEM_TIME_CHANGE_CONTEXT_INTENT_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 2353;

    public static final int CPM_NOTIFY_SYSTEM_TIME_CHANGED_TIMER_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 2355;

    public static final int CPM_NOTIFY_SYSTEM_TIME_CHANGED_AUTO_TIMER_RESET
            = DEV_MGR_SRV_HEADER_ID_START + 2356;

    public static final int CMSL_CHANGED_DEVICE_STATUS
            = DEV_MGR_SRV_HEADER_ID_START + 2357;
    public static final int CM_RTC_CMS_BINDER_STATUS = DEV_MGR_SRV_HEADER_ID_START + 2358;
    public static final int CM_FIVE_TIMES_REBIND_TRIED_OR_SUCCESS = DEV_MGR_SRV_HEADER_ID_START + 2359;
    public static final int CM_CMS_BIND_SUCCESS = DEV_MGR_SRV_HEADER_ID_START + 2360;

    public static final int BP_DISCOVERY_TIMEOUT_BT_ADAPTER_NULL = DEV_MGR_SRV_HEADER_ID_START + 2361;

    public static final int CM_IS_IAP2_SUPPORTED
            = DEV_MGR_SRV_HEADER_ID_START + 2362;

    public static final int CM_REQUEST_FORCE_CAPABILITIES_UPDATE
            = DEV_MGR_SRV_HEADER_ID_START + 2363;

    public static final int CM_REQUEST_FORCE_CAPABILITY_UPDATE_CURRENT
            = DEV_MGR_SRV_HEADER_ID_START + 2364;
    public static final int CM_PORT_TYPE = DEV_MGR_SRV_HEADER_ID_START + 2365;

    public static final int EP_BROADCAST_CALLBACKS_BONDED_DEVICE_ID
            = DEV_MGR_SRV_HEADER_ID_START + 2366;
    public static final int CPM_BONDSTATE_BONDBONDED_DEVICEID
            = DEV_MGR_SRV_HEADER_ID_START + 2367;
    public static final int CPM_IS_BTSA_SUPPORTED = DEV_MGR_SRV_HEADER_ID_START + 2368;
    public static final int CPM_PAIRED_DEVICE_SIZE = DEV_MGR_SRV_HEADER_ID_START + 2369;
    public static final int CM_SUCCESS_TIMER_CANCELLED = DEV_MGR_SRV_HEADER_ID_START + 2370;
    public static final int CM_SUCCESS_TIMER_NOT_CANCELLED = DEV_MGR_SRV_HEADER_ID_START + 2371;
    public static final int CM_SUCCESS_TIMER_DEV_DATA_NULL = DEV_MGR_SRV_HEADER_ID_START + 2372;

    public static final int BP_CHECK_AND_CONNECT_HFP_AFTER_PAIRING = DEV_MGR_SRV_HEADER_ID_START + 2373;
    public static final int BP_CHECK_AND_CONNECT_HFP_AFTER_PAIRING_PARAMS = DEV_MGR_SRV_HEADER_ID_START + 2374;

    public static final int BP_SET_CURRENT_BONDING_DEVICE = DEV_MGR_SRV_HEADER_ID_START + 2375;

    public static final int BP_UNSET_CURRENT_BONDING_DEVICE = DEV_MGR_SRV_HEADER_ID_START + 2376;

    public static final int DEV_MGR_SRV_HFP_CONNECTION_MANAGER_HFP_PROFILE_CONNECT = DEV_MGR_SRV_HEADER_ID_START + 2377;
    public static final int DM_BP_IS_CTS_ON_TOP = DEV_MGR_SRV_HEADER_ID_START + 2378;
    public static final int BP_PAIRING_HANDLING = DEV_MGR_SRV_HEADER_ID_START + 2379;
    public static final int BP_PAIRING_TASK_NULL = DEV_MGR_SRV_HEADER_ID_START + 2380;
    public static final int BP_PAIRING_CTS_ON_TOP_CONTEXT_NULL = DEV_MGR_SRV_HEADER_ID_START + 2381;
    public static final int CPM_PROJECTION_MODE_ACT_CAP_CHANGE_DEVICE_MERGED = DEV_MGR_SRV_HEADER_ID_START + 2382;

    public static final int PP_USER_REQUESTED_PROJECTION_NULL = DEV_MGR_SRV_HEADER_ID_START + 2383;
    public static final int PP_CL_SWITCH_BROADCAST_SEND_ACTION = DEV_MGR_SRV_HEADER_ID_START + 2384;
    public static final int DEV_MGR_SRV_CONNECTION_MANAGER_CL_SWITCH_INTENT_SEND = DEV_MGR_SRV_HEADER_ID_START + 2385;
    public static final int CONNECTION_MANAGER_REQUEST_PROJECTION_BY_TYPE_CL_SWITCH_INTENT_SEND
            = DEV_MGR_SRV_HEADER_ID_START + 2386;
    public static final int CONNECTION_MANAGER_PROJECTION_ON_FINISH_STATUS_CL_SWITCH_INTENT_SEND
            = DEV_MGR_SRV_HEADER_ID_START + 2387;
    public static final int PP_USER_REQUESTED_PROJECTION_PROFILE
            = DEV_MGR_SRV_HEADER_ID_START + 2388;
    public static final int CM_CALL_BACK_CLICKED_PROJECTION_ON_FINISH_CL_SWITCH_INTENT_SEND
            = DEV_MGR_SRV_HEADER_ID_START + 2389;
    public static final int PP_SEND_SWITCH_INTENT_TO_DMM_CONTEXT_NULL = DEV_MGR_SRV_HEADER_ID_START + 2390;

    public static final int CPM_DEV_ID_NOT_IN_LIST_BUT_IN_DB = DEV_MGR_SRV_HEADER_ID_START + 2391;
    public static final int DMS_BLUETOOTH_PROXY_ACTIVE_PROJ_LIST_EMPTY = DEV_MGR_SRV_HEADER_ID_START + 2392;
    public static final int BP_E_CALL_DISCONNECT_PROJECTION_AND_STORE = DEV_MGR_SRV_HEADER_ID_START + 2393;
    public static final int DMS_BLUETOOTH_PROXY_HFP_NOT_EMPTY = DEV_MGR_SRV_HEADER_ID_START + 2394;
    public static final int DMS_BLUETOOTH_PROXY_DEVICE_DATA_NULL = DEV_MGR_SRV_HEADER_ID_START + 2395;
    public static final int BT_LAST_ACTIVE_PROJECTION_STATUS = DEV_MGR_SRV_HEADER_ID_START + 2396;
    public static final int BT_DPAS_DEVICE_DATA_DETAILS = DEV_MGR_SRV_HEADER_ID_START + 2397;
    public static final int BTP_NO_AUTOCONNECTION_FOR_CARLIFE = DEV_MGR_SRV_HEADER_ID_START + 2398;
    public static final int BT_DPAS_PROJECTION_PROFILE_TYPE = DEV_MGR_SRV_HEADER_ID_START + 2399;
    public static final int BT_DPAS_LAST_PROJ_CONN_MANGR_ID = DEV_MGR_SRV_HEADER_ID_START + 2400;

    public static final int DMSI_SWITCH_TO_HFP = DEV_MGR_SRV_HEADER_ID_START + 2401;
    public static final int SWITCH_TO_HFP = DEV_MGR_SRV_HEADER_ID_START + 2402;
    public static final int SWITCH_TO_HFP_NULL_DEVICE = DEV_MGR_SRV_HEADER_ID_START + 2403;

    public static final int DMSI_GET_SUPPORTED_PROFILE_LIST = DEV_MGR_SRV_HEADER_ID_START + 2404;
    public static final int DMSI_GET_SUPPORTED_PROFILE_LIST_NULL_DEVICE = DEV_MGR_SRV_HEADER_ID_START + 2405;
    public static final int DCM_NOTIFY_BT_SUPPORT = DEV_MGR_SRV_HEADER_ID_START + 2406;
    public static final int PP_NOTIFY_BT_SUPPORT_TO_DMM = DEV_MGR_SRV_HEADER_ID_START + 2407;
    public static final int PP_NOTIFY_BT_SUPPORT_TO_DMM_INVALID = DEV_MGR_SRV_HEADER_ID_START + 2408;
    public static final int DCM_NOTIFY_BT_SUPPORT_TO_DMM = DEV_MGR_SRV_HEADER_ID_START + 2409;
    public static final int DCM_NOTIFY_BT_SUPPORT_INVALID = DEV_MGR_SRV_HEADER_ID_START + 2410;

    public static final int CPM_HANDLE_ACTION_BOND_STATE_CHANGED = DEV_MGR_SRV_HEADER_ID_START + 2411;
    public static final int CPM_HANDLE_ACTION_BOND_STATE_CHANGED_M_IS_BONDING_CLEARED
            = DEV_MGR_SRV_HEADER_ID_START + 2412;

    public static final int CPM_PERFORM_RESET_AUTO_CONNECTION_IGNORED
            = DEV_MGR_SRV_HEADER_ID_START + 2413;


    public static final int DEV_MGR_CONN_POLICY_MGR_IS_BT_ON_IN_FW_ADAPTER_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 2416;
    public static final int CPM_SEND_CALLSTATE_TO_DMM
            = DEV_MGR_SRV_HEADER_ID_START + 2417;
    public static final int PP_DMCONNECTION_MANAGER_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 2418;
    public static final int PP_NOTIFY_CALL_STATE_TO_DMM
            = DEV_MGR_SRV_HEADER_ID_START + 2419;
    public static final int DCM_NOTIFY_CALL_STATE_TO_DMM
            = DEV_MGR_SRV_HEADER_ID_START + 2420;
    public static final int DCM_NOTIFY_CALL_STATE_DMM_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 2421;
    public static final int DMSI_NOTIFYCALLSTATE_TO_DMM
            = DEV_MGR_SRV_HEADER_ID_START + 2422;
    public static final int A2DP_CM_DISCONNECT
            = DEV_MGR_SRV_HEADER_ID_START + 2423;
    public static final int A2DP_CM_CONNECT
            = DEV_MGR_SRV_HEADER_ID_START + 2424;

    public static final int DEV_MGR_SRV_ON_APP_STOP_EXCEPTION
            = DEV_MGR_SRV_HEADER_ID_START + 2427;
    public static final int CONNECTION_POLICY_MANAGER_ON_APP_EXCPETION
            = DEV_MGR_SRV_HEADER_ID_START + 2428;
    public static final int CPM_DEVICE_INFOTAINMENT_STATE_MGR_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 2429;
    public static final int PSI_CONN_STATUS_DEV_ID = DEV_MGR_SRV_HEADER_ID_START + 2430;
    public static final int PS_DEVICEDATA_NULL_OR_STATUS_NOT_SUCCESS
            = DEV_MGR_SRV_HEADER_ID_START + 2431;
    public static final int  CPM_NOTIFY_PAIRING_STATUS
            = DEV_MGR_SRV_HEADER_ID_START + 2432;
    public static final int CPM_NOTIFY_PAIRING_STATUS_NOT_SUCCESS
            = DEV_MGR_SRV_HEADER_ID_START + 2433;
    public static final int DEV_MGR_CONN_POLICY_MGR_UPDAT_GLOBAL_DND
            = DEV_MGR_SRV_HEADER_ID_START + 2434;
    public static final int CPM_DEL_PENDG_ITEMS = DEV_MGR_SRV_HEADER_ID_START + 2435;
    public static final int CONNECTION_MANAGER_IS_AA_PROJECTION_REQUEST_ONGOING
            = DEV_MGR_SRV_HEADER_ID_START + 2436;
    public static final int CPM_CHECK_AUTO_CONNECTION_ELIGIBILITY
            = DEV_MGR_SRV_HEADER_ID_START + 2437;
    public static final int BTPQH_IS_PENDING_QUEUE_ITEMS = DEV_MGR_SRV_HEADER_ID_START + 2438;
    public static final int BPQH_CLEAR_CONNECTION_PROGRESS = DEV_MGR_SRV_HEADER_ID_START + 2439;
    public static final int BP_GET_PROFILE_PROXY_CALLED = DEV_MGR_SRV_HEADER_ID_START + 2440;
    public static final int BP_CLOSE_PROFILE_PROXY_CALLED = DEV_MGR_SRV_HEADER_ID_START + 2441;
    public static final int DEV_MGR_SRV_A2DP_CONNECTION_MANAGER_PROFILE_PROXY_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 2442;
    public static final int DEV_MGR_SRV_AVRCP_CONNECTION_MANAGER_PROFILE_PROXY_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 2443;
    public static final int DEV_MGR_SRV_PBAP_CONNECTION_MANAGER_PROFILE_PROXY_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 2444;
    public static final int DEV_MGR_SRV_HFP_CONNECTION_MANAGER_PROFILE_PROXY_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 2445;
    public static final int DEV_MGR_SRV_MAP_CONNECTION_MANAGER_PROFILE_PROXY_NULL
            = DEV_MGR_SRV_HEADER_ID_START + 2446;
    public static final int DU_BT_ADAPTER_NULL = DEV_MGR_SRV_HEADER_ID_START + 2447;
    public static final int CPM_PAIRING_PROGRESS = DEV_MGR_SRV_HEADER_ID_START + 2448;


    //Gen3 Log Ids
    public static final int CPM_STOP_FINISH_CALLBACK = GEN3_HEADER_ID_START + 1;
    public static final int CPM_DISCONN_CP_NEEDED = GEN3_HEADER_ID_START + 2;
    public static final int CPM_DISCONNECTION_CONN_PROGRESS = GEN3_HEADER_ID_START + 3;
    public static final int CPM_DISCONNECTION_DEV_ID_CONN_PROGRESS = GEN3_HEADER_ID_START + 4;
    public static final int CPM_DISCONNECTION_PROFILE_CONN_PROGRESS = GEN3_HEADER_ID_START + 5;
    public static final int CPM_PLATFORM_RQSTD_PROFILE_DISCONNECTION = GEN3_HEADER_ID_START + 6;
    public static final int CPM_DM_RQSTD_PROFILE_DISCONNECTION = GEN3_HEADER_ID_START + 7;
    public static final int CPM_PLATFORM_RQSTD_DISCONNECTION = GEN3_HEADER_ID_START + 8;
    public static final int CPM_HNDLE_AVRCP_PLATFORM_RQSTD = GEN3_HEADER_ID_START + 9;
    public static final int DEV_MGR_SRV_HCM_HFP_STATE_DEVICE_NAME = GEN3_HEADER_ID_START + 10;
    public static final int CPM_ON_USB_DEVICE_DETACHED_NULL_DEVICE
            = GEN3_HEADER_ID_START + 11;
    public static final int DU_IS_WIRED_AA_CP_AVAILABLE
            = GEN3_HEADER_ID_START + 12;
    public static final int CPM_RMV_FIRST_ITEM = GEN3_HEADER_ID_START + 13;
    public static final int CONNECTION_POLICY_MANAGER_BT_ADAPTER_STATUS =
            GEN3_HEADER_ID_START + 14;
    public static final int DMSI_START_WIFI_AA_FROM_MD = GEN3_HEADER_ID_START + 15;
    public static final int CPM_START_WIFI_AA_FROM_MD = GEN3_HEADER_ID_START + 16;
    public static final int CPM_START_WIFI_AA_FROM_MD_DEVICE_DATA_NULL = GEN3_HEADER_ID_START + 17;
    public static final int CPM_START_WIFI_AA_FROM_MD_REJECTED = GEN3_HEADER_ID_START + 18;
    public static final int CPM_GET_IS_PROJECTION_REQUEST_FROM_MD = GEN3_HEADER_ID_START + 19;
    public static final int CPM_SET_IS_PROJECTION_REQUEST_FROM_MD = GEN3_HEADER_ID_START + 20;
    public static final int CPM_START_WIFI_AA_FROM_MD_PROJECTION_BLOCKED_WHILE_SYSTEM_SLEEP_STANDBY
            = GEN3_HEADER_ID_START + 21;
    public static final int CPM_START_WIFI_AA_FROM_MD_CONDITIONS
            = GEN3_HEADER_ID_START + 22;
    public static final int PP_IS_CURRENTLY_WIRED_CAPABLE
            = GEN3_HEADER_ID_START + 23;
    public static final int CPM_CMSC_ON_FINISH_NULL_DEVICE
            = GEN3_HEADER_ID_START + 24;
    public static final int CPM_CHECK_LAST_PROJECTION_ACTIVE
            = GEN3_HEADER_ID_START + 25;
    public static final int DU_IS_PROFILE_ENABLED
            = GEN3_HEADER_ID_START + 26;
    public static final int DU_HAS_CAPABILITY
            = GEN3_HEADER_ID_START + 27;
    public static final int CPM_CHECK_AND_CONTINUE_LAST_MODE
            = GEN3_HEADER_ID_START + 28;
    public static final int CPM_CHECK_TO_WAIT_FOR_FORCE_CAP_UPDATE
            = GEN3_HEADER_ID_START + 29;
    public static final int PP_SET_LAST_MODE_WAITING_DEVICE
            = GEN3_HEADER_ID_START + 30;
    public static final int PP_GET_LAST_MODE_WAITING_DEVICE
            = GEN3_HEADER_ID_START + 31;
    public static final int CPM_CHECK_AND_DISCONNECT_DISABLED_BT_PROFILE
            = GEN3_HEADER_ID_START + 32;
    public static final int CPM_INITIALIZE_PAIRED_DEVICE_LIST_CAP_IS_LOST
            = GEN3_HEADER_ID_START + 33;
    public static final int CPM_INITIALIZE_PAIRED_DEVICE_LIST_CAP_UPDATED_IN_DB
            = GEN3_HEADER_ID_START + 34;
    public static final int BP_CK_CNTN_LOST_HFP = GEN3_HEADER_ID_START + 35;
    public static final int BP_CK_CNTN_LOST_A2DP = GEN3_HEADER_ID_START + 36;
    public static final int BP_CHK_PENDING_ON_DISCONNECTION = GEN3_HEADER_ID_START + 37;
    public static final int BT_PROFILE_Q_IS_CNTN_PSBLE = GEN3_HEADER_ID_START + 38;
    public static final int BT_PROFILE_QUEUE_IS_RQST_PENDING = GEN3_HEADER_ID_START + 39;
    public static final int CPM_CHANGE_CHARGE_ONLY_MODE_ENTRY =
            GEN3_HEADER_ID_START + 40;
    public static final int BP_IS_MAX_CONNECTED = GEN3_HEADER_ID_START + 41;
    public static final int CPM_SET_SHOULD_LAUNCH_PROJECTION
            = GEN3_HEADER_ID_START + 42;
    public static final int CM_SET_EXTRA_DATA_TO_CMS
            = GEN3_HEADER_ID_START + 43;
    public static final int CPM_BONDSTATE_BONDBONDED_ONGOING_REQUEST
            = GEN3_HEADER_ID_START + 44;
    public static final int CPM_IS_TEMP_DEVICE
            = GEN3_HEADER_ID_START + 45;
    public static final int CPM_REMOVE_DEVICE
            = GEN3_HEADER_ID_START + 46;
    public static final int CM_REMOVE_TEMP_DEVICE
            = GEN3_HEADER_ID_START + 47;
    public static final int BP_CLEAR_HFP_CONN_MAP_ON_BT_OFF
            = GEN3_HEADER_ID_START + 48;
    public static final int DEV_MGR_SRVC_CONNECTING_TO_VEHICLE_CONFIG
            = GEN3_HEADER_ID_START + 49;
    public static final int DEV_MGR_SRVC_COULD_NOT_CONNECT_TO_VEHICLE_CONFIG
            = GEN3_HEADER_ID_START + 50;
    public static final int DEV_MGR_SRVC_CONNECTED_TO_VEHICLE_CONFIG = GEN3_HEADER_ID_START + 51;
    public static final int EP_BROADCAST_CALLBACKS_HU_NAME = GEN3_HEADER_ID_START + 52;
    public static final int BP_HU_SERIAL_NUMBER = GEN3_HEADER_ID_START + 53;
    public static final int BP_HU_NAME_CONTAINS_SN_SIX_DIGITS = GEN3_HEADER_ID_START + 54;
    public static final int EP_HU_NAME = GEN3_HEADER_ID_START + 55;
    public static final int BP_HU_NAME_AOSP = GEN3_HEADER_ID_START + 56;
    public static final int BP_HU_UPDATED_NAME = GEN3_HEADER_ID_START + 57;
    public static final int BP_HU_SERIAL_NUMBER_ERROR_STATUS = GEN3_HEADER_ID_START + 58;
    public static final int BP_HU_SERIAL_NUMBER_NOT_AVAILABLE = GEN3_HEADER_ID_START + 59;
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_GET_HU_NAME = GEN3_HEADER_ID_START + 60;
    public static final int DEVICE_INFO_HANDLER_HU_NAME_CURSOR_NULL = GEN3_HEADER_ID_START + 61;
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_GET_HU_NAME_SQL_EXCEPTION = GEN3_HEADER_ID_START + 62;
    public static final int DEV_MGR_SRV_DEVICE_LIST_MANAGER_GET_HU_NAME = GEN3_HEADER_ID_START + 63;
    public static final int DLM_GHN_MDEVICE_INFO_DB_HANDLER_NULL = GEN3_HEADER_ID_START + 64;
    public static final int DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_HU_NAME_INSERTED = GEN3_HEADER_ID_START + 65;
    public static final int DIDH_SET_HU_NAME_SQL_EXCEPTION = GEN3_HEADER_ID_START + 66;
    public static final int CM_IS_ANDROID_AUTO_SUPPORTED = GEN3_HEADER_ID_START + 67;
    public static final int CPM_IS_PROFILE_SUPPORTED = GEN3_HEADER_ID_START + 68;
    public static final int CPM_ON_BT_CAP_CHANGED_NULL = GEN3_HEADER_ID_START + 69;
    public static final int CPM_MENUBAR_PCKG_NAME_BIND_STATUS = GEN3_HEADER_ID_START + 70;
    public static final int EP_SET_MENUBAR_HIGHLIGHT_PCKG_NAME = GEN3_HEADER_ID_START + 71;
    public static final int CPM_SET_DM_BIND_STATUS = GEN3_HEADER_ID_START + 72;
    public static final int EP_BROADCAST_MBH_CONTEXT_NULL = GEN3_HEADER_ID_START + 73;
    public static final int ECALL_NOT_ACTIVE = GEN3_HEADER_ID_START + 74;
    public static final int BPQH_HANDLE_PROFILE_REQUESTS_IN_QUEUE = GEN3_HEADER_ID_START + 75;
    public static final int BPQH_HANDLE_A2DP_DISCONNECTION_DEV_ID = GEN3_HEADER_ID_START + 76;
    public static final int BP_IS_LAST_DISCONNECTED_HFP_DATA_NULL = GEN3_HEADER_ID_START + 77;
    public static final int DEV_MGR_SRV_HCM_HFP_STATE_DEVICE_ADDRESS = GEN3_HEADER_ID_START + 78;
    public static final int  SIRI_DEVICE_DATA_NULL = GEN3_HEADER_ID_START + 79;
    public static final int SIRI_DEVICE_ID_NULL = GEN3_HEADER_ID_START + 80;
    public static final int SIRI_DEVICE_IS_NULL = GEN3_HEADER_ID_START + 81;
    public static final int BP_UPDATE_SUPPORT_PROFILES = GEN3_HEADER_ID_START + 82;
    public static final int BP_IS_SUPPORT_PROFILES_UPDATED = GEN3_HEADER_ID_START + 83;
    public static final int CPM_NOTIFY_PROJECTION_STATE_CHANGE
            = GEN3_HEADER_ID_START + 84;
    public static final int CPM_NOTIFY_PROJECTION_STATE_NOT_CHANGE
            = GEN3_HEADER_ID_START + 85;
    public static final int CPM_PROFILE_MAP_NO_PROFILE_KEY
            = GEN3_HEADER_ID_START + 86;
    public static final int CPM_LAST_DISCONNECTED_HFP_DATA_NOT_NULL
            = GEN3_HEADER_ID_START + 87;
    public static final int CPM_LAST_DISCONNECTED_HFP_DATA_NULL
            = GEN3_HEADER_ID_START + 88;
    public static final int DMCBEH_HM_UNHANDLED_MESSAGE = GEN3_HEADER_ID_START + 89;
    public static final int DEV_MGR_SRV_HOSCH_HASHMAP_NULL = GEN3_HEADER_ID_START + 90;
    public static final int BPQH_PMSC_PROFILE_NAME = GEN3_HEADER_ID_START + 91;
    public static final int BPQH_PMSC_A2DP_AVRCP_STATUS = GEN3_HEADER_ID_START + 92;
    public static final int BPQH_BTSA_VARIABLES_CLEARED = GEN3_HEADER_ID_START + 93;
    public static final int HPRC_ECALL_NOT_ACTIVE = GEN3_HEADER_ID_START + 94;
    public static final int HPRC_ECALL_STATUS = GEN3_HEADER_ID_START + 95;
    public static final int EP_GLOBAL_DND_UPON_PER_DEVICE = GEN3_HEADER_ID_START + 96;
    public static final int CPM_PER_DEVICE_DND_SET_DEVICE = GEN3_HEADER_ID_START + 97;
    public static final int BTPQH_PROCESS_MAP_STATUS_CHANGE_CONN_PROGRESS = GEN3_HEADER_ID_START + 98;
    public static final int CPM_PROJECTION_CONNECTION_STATUS_DEVICE_DATA = GEN3_HEADER_ID_START + 99;
    public static final int CPM_PROJECTION_CONNECTION_STATUS = GEN3_HEADER_ID_START + 100;

    //Gen4 Log Ids
    public static final int LMT_CANCEL_TIMER =
            GEN4_HEADER_ID_START + 4;
    public static final int DISM_IS_LAST_MODE_DEV_CAP_RECEIVED =
            GEN4_HEADER_ID_START + 6;
    public static final int DEV_MGR_SRV_CONNECTION_MANAGER_IS_LAST_MODE_DEVICE
            = GEN4_HEADER_ID_START + 7;
    public static final int CONNECTION_POLICY_MANAGER_IS_SYSTEM_SLEEP_STANDBY
            = GEN4_HEADER_ID_START + 8;
    public static final int LMT_LAST_MODE_TIMER_FUNCTION
            = GEN4_HEADER_ID_START + 9;
    public static final int DMS_LAST_MODE_TIMER_NULL
            = GEN4_HEADER_ID_START + 10;
    public static final int LMT_RESET_LAST_MODE
            = GEN4_HEADER_ID_START + 11;
    public static final int CPM_DEVICE_ID
            = GEN4_HEADER_ID_START + 12;
    public static final int CPM_CONNECTION_MANAGER_DEVICE_ID
            = GEN4_HEADER_ID_START + 13;
    public static final int DEV_MGR_SRV_CONNECTION_MANAGER_IS_SLEEP_STANDBY
            = GEN4_HEADER_ID_START + 14;
    public static final int DEV_MGR_SRV_CONNECTION_MANAGER_IS_LAST_MODE_STATUS_FALSE
            = GEN4_HEADER_ID_START + 15;
    public static final int DEV_MGR_SRV_CONNECTION_MANAGER_IS_E_CALL_PROGRESS
            = GEN4_HEADER_ID_START + 16;
    public static final int DEV_MGR_SRV_CONNECTION_MANAGER_REQUEST_PROJECTION_DIRECTLY
            = GEN4_HEADER_ID_START + 17;
    public static final int CONNECTION_POLICY_MANAGER_LAST_MODE_TIMER_NOT_EXPIRED
            = GEN4_HEADER_ID_START + 20;
    public static final int DISM_CONNECTION_POLICY_MANAGER_NULL
            = GEN4_HEADER_ID_START + 21;
    public static final int DISM_CHECK_USB_CONNECTION
            = GEN4_HEADER_ID_START + 26;
    public static final int DISM_START_LAST_MODE_TIMER
            = GEN4_HEADER_ID_START + 27;
    public static final int DISM_LMT_NOT_NEEDED
            = GEN4_HEADER_ID_START + 28;
    public static final int DMS_LAST_MODE_TIMER_RUNNABLE
            = GEN4_HEADER_ID_START + 32;
    public static final int DISM_LAST_MODE_TIMER_EXPIRED
            = GEN4_HEADER_ID_START + 33;
    public static final int DMS_LAST_MODE_SLEEP_STANDBY
            = GEN4_HEADER_ID_START + 34;
    public static final int DMS_LAST_MODE_TIMER_HANDLER_NULL
            = GEN4_HEADER_ID_START + 35;

    public static final int CONNECTION_POLICY_MANAGER_AUTO_CONNECT_CP
            = GEN4_HEADER_ID_START + 36;
    public static final int PP_EP_DEVICE_DATA
            = GEN4_HEADER_ID_START + 37;
    public static final int CPM_LOCATION_MODE_ENABLED = GEN4_HEADER_ID_START + 38;
    public static final int CPM_LOCATION_MODE_DISABLED = GEN4_HEADER_ID_START + 39;
    public static final int CPM_FORCE_UPDATE_CAPABILITY_FOR_LAST_MODE_CP_PAM_NULL
            = GEN4_HEADER_ID_START + 40;
    public static final int CPM_FORCE_UPDATE_CAPABILITY_FOR_LAST_MODE_CP_LAST_MODE_TIMER_NOT_EXPIRED
            = GEN4_HEADER_ID_START + 41;
    public static final int CPM_FORCE_UPDATE_CAPABILITY_FOR_LAST_MODE_CP_MAP_ACTIVE_DEVICE
            = GEN4_HEADER_ID_START + 42;
    public static final int CPM_FORCE_UPDATE_CAPABILITY_FOR_LAST_MODE_CP_LAST_MODE_NOT_READY
            = GEN4_HEADER_ID_START + 43;
    public static final int CPM_CHECK_USB_CONNECTION_STATUS_DISM_OR_LAST_MODE_NOT_READY
            = GEN4_HEADER_ID_START + 44;
    public static final int CPM_CHECK_USB_CONNECTION_STATUS_LAST_ACTIVE_DEVICE_MAP_NULL_OR_EMPTY
            = GEN4_HEADER_ID_START + 45;
    public static final int DEV_MGR_SRV_CONNECTION_MANAGER_CALLBACK_NULL = GEN4_HEADER_ID_START + 46;
    public static final int DEV_MGR_SRV_CONNECTION_MANAGER_PROFILE_AA = GEN4_HEADER_ID_START + 47;
    public static final int DEV_MGR_SRV_CONNECTION_MANAGER_PROFILE_NOT_AA = GEN4_HEADER_ID_START + 48;
    public static final int CPM_IS_HFP_OR_A2DP_AUTO_CONNECTION = GEN4_HEADER_ID_START + 49;
    public static final int CM_RESET_PROJECTION_EXTRA_VALUE
            = GEN4_HEADER_ID_START + 50;
    public static final int PP_HANDLE_PROJECTION_DISCONNECTION_ERROR_PING_TIMEOUT
            = GEN4_HEADER_ID_START + 51;
    public static final int CM_CREATED_REQUEST_REASON
            = GEN4_HEADER_ID_START + 52;
    public static final int CM_REQUEST_REASON_MAP_KEY_NOT_FOUND
            = GEN4_HEADER_ID_START + 53;
    public static final int EP_NOTIFY_ALEXA_ON_ACTIVE_PHONE_CHANGE = GEN4_HEADER_ID_START + 54;
    public static final int EP_NOTIFY_ALEXA_ON_ACTIVE_PHONE_CHANGE_CONTEXT_NULL = GEN4_HEADER_ID_START + 55;
    public static final int CPM_LOCATION_MODE_NOT_ENABLED = GEN4_HEADER_ID_START + 56;
    public static final int CPM_TURN_ON_LOCATION_MODE = GEN4_HEADER_ID_START + 57;
    public static final int PCM_HPS_NOTIFY_PB_SIZE_PATH = GEN4_HEADER_ID_START + 58;
    public static final int PCM_HPS_NOTIFY_PB_SIZE_DEVICE_ID = GEN4_HEADER_ID_START + 59;
    public static final int PCM_HPS_NOTIFY_PB_SIZE_DEVICE_NULL = GEN4_HEADER_ID_START + 60;
    public static final int DU_IS_TYPE2_TEMP_DEVICE = GEN4_HEADER_ID_START + 61;
    public static final int CPM_NOTIFY_DELETION_TYPE2_DEVICE_ID = GEN4_HEADER_ID_START + 62;
    public static final int CPM_NOTIFY_DELETION_TYPE2_DEVICE_DATA_NULL = GEN4_HEADER_ID_START + 63;
    public static final int CM_WIRED_CARPLAY_CONNECTED_MAX_DEVICE_CASE = GEN4_HEADER_ID_START + 64;
    public static final int CPM_CP_WIRED_PROJECTION_REQUESTED = GEN4_HEADER_ID_START + 65;
    public static final int CPM_DEVICE_IS_NOT_TEMP = GEN4_HEADER_ID_START + 66;
    public static final int CPM_START_OOB_PAIRING = GEN4_HEADER_ID_START + 67;
    public static final int PP_MAX_DEVICE_PAIRED = GEN4_HEADER_ID_START + 68;
    public static final int PP_TYPE2_DEVICE_INFO_NULL = GEN4_HEADER_ID_START + 69;
    public static final int PP_START_OOB_PAIRING_CALLBACK = GEN4_HEADER_ID_START + 70;
    public static final int PP_START_OOB_PAIRING_CALLBACK_EXCEPTION = GEN4_HEADER_ID_START + 71;
    public static final int CPM_NOTIFY_DELETION_PERM_DEVICE = GEN4_HEADER_ID_START + 72;
    public static final int CPM_NOTIFY_DELETION_TEMP_DEVICE = GEN4_HEADER_ID_START + 73;
    public static final int CM_GET_CP_PROJECTION_REQUEST_MAX_DEVICE = GEN4_HEADER_ID_START + 74;
    public static final int CM_SET_CP_PROJECTION_REQUEST_MAX_DEVICE = GEN4_HEADER_ID_START + 75;
    public static final int CPM_WIRED_CARPLAY_PROJECTION_MAX_DEVICE_FALSE = GEN4_HEADER_ID_START + 76;
    public static final int CM_IS_NOT_WIFI_AA = GEN4_HEADER_ID_START + 77;
    public static final int CPM_WIFI_AA_ADDITIONAL_PARAMETERS_NOT_ADDED = GEN4_HEADER_ID_START + 78;
    public static final int CPM_SERVICE_CALL_BACK_ON_FINISH_STATUS_NOT_WIFI_AA = GEN4_HEADER_ID_START + 79;
    public static final int CPM_DEVICE_DATA_NULL = GEN4_HEADER_ID_START + 80;
    public static final int PP_START_OOB_PAIRING_CALLBACK_NULL = GEN4_HEADER_ID_START + 81;
    public static final int CM_LEAST_USED_DEVICE_DATA_NULL = GEN4_HEADER_ID_START + 82;
    public static final int CPM_PROJECTION_CONNECTION_STATE = GEN4_HEADER_ID_START + 83;
    public static final int CPM_REMOVE_TYPE2_DEVICE = GEN4_HEADER_ID_START + 84;
    public static final int CPM_TYPE2_DEVICE_ADDED = GEN4_HEADER_ID_START + 85;
    public static final int CPM_IS_CP_PROJECTION_REQUESTED = GEN4_HEADER_ID_START + 86;
    public static final int CM_SHOW_MAX_DEVICE_POPUP = GEN4_HEADER_ID_START + 87;
    public static final int PP_CONN_MGR_IS_NULL = GEN4_HEADER_ID_START + 88;
    public static final int PP_MAX_DEVICE_PAIRED_POPUP_SHOWN = GEN4_HEADER_ID_START + 89;
    public static final int PP_START_OOB_PAIRING = GEN4_HEADER_ID_START + 90;
    public static final int CPM_CHECK_IF_MAX_PAIRED = GEN4_HEADER_ID_START + 91;
    public static final int PP_IS_IPOD_DEVICE_ID = GEN4_HEADER_ID_START + 92;
    public static final int PP_IS_IPOD_DEVICE = GEN4_HEADER_ID_START + 93;
    public static final int CM_IPOD_PROJECTION = GEN4_HEADER_ID_START + 94;
    public static final int CPM_UPDATE_BT_ADDRESS_DEVICE_DATA = GEN4_HEADER_ID_START + 95;
    public static final int PP_IS_IPOD_DEVICE_CAPABILITIES = GEN4_HEADER_ID_START + 96;
    public static final int PP_NOT_IS_IPOD_DEVICE_INFO = GEN4_HEADER_ID_START + 97;
    public static final int PP_IS_IPOD_DEVICE_INFO_NULL = GEN4_HEADER_ID_START + 98;
    public static final int PP_IS_IPOD_DEVICE_INFO = GEN4_HEADER_ID_START + 99;
    public static final int CPM_IS_IPOD = GEN4_HEADER_ID_START + 100;
    public static final int PP_IS_MAX_PAIRED_TRUE = GEN4_HEADER_ID_START + 101;
    public static final int PP_PAIRED_LIST_MAP_NULL = GEN4_HEADER_ID_START + 102;
    public static final int BP_CP_REQUESTED_FLAG_FALSE = GEN4_HEADER_ID_START + 103;
    public static final int BP_DEV_LIST_MAP_DEV_DATA_NULL = GEN4_HEADER_ID_START + 104;
    public static final int BP_DEV_NOT_IN_DEV_LIST_MAP = GEN4_HEADER_ID_START + 105;
    public static final int BP_CP_REQUESTED_FLAG = GEN4_HEADER_ID_START + 106;
    public static final int BP_DEV_LIST_MAP_NULL = GEN4_HEADER_ID_START + 107;
    public static final int CPM_PAIRED_LIST_MAP_NOT_NULL = GEN4_HEADER_ID_START + 108;
    public static final int CPM_PAIRED_LIST_MAP_DEV_DATA_NULL = GEN4_HEADER_ID_START + 109;
    public static final int CPM_PAIRED_DEVICE_LIST_MAP_EMPTY = GEN4_HEADER_ID_START + 110;
    public static final int CPM_NOT_MAX_CASE = GEN4_HEADER_ID_START + 111;
    public static final int CPM_NOTIFY_DELETION_TYPE2_DEVICE_DATA = GEN4_HEADER_ID_START + 112;
    public static final int CPM_STOP_PROJECTION_REQUEST_ONGOING_ON_CONNECTION_MANAGER_ID = GEN4_HEADER_ID_START + 113;
    public static final int PP_CP_REQUEST_FLAG = GEN4_HEADER_ID_START + 114;
    public static final int PP_CP_REQUEST_FLAG_TRUE = GEN4_HEADER_ID_START + 115;
    public static final int PP_CM_CP_REQUEST_FLAG = GEN4_HEADER_ID_START + 116;
    public static final int CM_REMOVE_DEVICE = GEN4_HEADER_ID_START + 117;
    public static final int CM_DEVICE_DATA_NULL = GEN4_HEADER_ID_START + 118;
    public static final int CPM_CAPABILITIES_VALUE = GEN4_HEADER_ID_START + 119;
    public static final int CPM_DEVICE_INFORMATION_NULL = GEN4_HEADER_ID_START + 120;
    public static final int BP_BONDING_TIMER_BT_DEVICE_NULL = GEN4_HEADER_ID_START + 121;
    public static final int BP_HU_NAME_CONTAINS_SERIAL_NUMBER = GEN4_HEADER_ID_START + 122;
    public static final int BP_HU_NAME_TO_HMI = GEN4_HEADER_ID_START + 123;
    public static final int BP_ADAPTER_NAME_AND_DM_HU_NAME_NOT_EQUAL = GEN4_HEADER_ID_START + 124;
    public static final int BP_HU_NAME_TIMER_CANCELLED = GEN4_HEADER_ID_START + 125;
    public static final int BP_HU_NAME_TIMER_NULL = GEN4_HEADER_ID_START + 126;
    public static final int CPM_SYSTEM_TIME_CHANGED_HU_NAME_TIMER_NULL = GEN4_HEADER_ID_START + 127;
    public static final int CPM_ENABLE_SCAN_MODE_STATUS = GEN4_HEADER_ID_START + 128;
    public static final int DEV_MGR_CONN_POLICY_MGR_CHK_DCNT_PROFILE_PARAMS = GEN4_HEADER_ID_START + 129;
    public static final int DU_LAST_ACTIVE_CAPABILITY_IS_NULL = GEN4_HEADER_ID_START + 130;
    public static final int BT_PROFILE_QUEUE_HANDLER_PENDING_ACTION_LIST_NULL = GEN4_HEADER_ID_START + 131;
    public static final int BT_CONNECTION_MAP_IS_NULL = GEN4_HEADER_ID_START + 132;
    public static final int CPM_BLUETOOTH_DEVICE_IS_NULL = GEN4_HEADER_ID_START + 133;
    public static final int BP_START_AUTHENTICATION_TIMER = GEN4_HEADER_ID_START + 134;
    public static final int BP_NOTIFY_HMI_FROM_TIMER = GEN4_HEADER_ID_START + 135;
    public static final int CPM_REMOVE_BOND_STATUS_DEVICE_IN_ANDROID_FW = GEN4_HEADER_ID_START + 136;
    public static final int CPM_REMOVE_BOND_STATUS_DEVICE_NOT_IN_ANDROID_FW = GEN4_HEADER_ID_START + 137;
    public static final int CPM_PROJECTION_BLOCKED_IN_SYSTEM_SLEEP = GEN4_HEADER_ID_START + 138;
    public static final int CPM_START_AUTO_CONNECTION_FOR_BT = GEN4_HEADER_ID_START + 139;
    public static final int CPM_START_AUTO_CONNECTION_FOR_BTSA = GEN4_HEADER_ID_START + 140;
    public static final int CM_REQUEST_PROJECTION_ONFINISH = GEN4_HEADER_ID_START + 141;
    public static final int CM_REQUEST_PROJECTION_CALL_BACK_NULL = GEN4_HEADER_ID_START + 142;
    public static final int CM_INVALID_OPERATION = GEN4_HEADER_ID_START + 143;
    public static final int CM_CARLIFE_CLOSE_TRIGGERED = GEN4_HEADER_ID_START + 144;
    public static final int BTSA_CONNECT_CALLED_FOR_SAME_DEVICE = GEN4_HEADER_ID_START + 145;
    public static final int BTSA_CONNECT_CALLED_FOR_DIFFERENT_DEVICE = GEN4_HEADER_ID_START + 146;
    public static final int CLASS_CAST_EXCEPTION_OCCURRED = GEN4_HEADER_ID_START + 147;
    public static final int BPQH_SET_USER_REQ_REAUTHENTICATE_DEVICE = GEN4_HEADER_ID_START + 148;
    public static final int BPQH_CHECK_IF_DELETION_REQUIRED = GEN4_HEADER_ID_START + 149;
    public static final int BPQH_CHECK_IF_DELETION_IS_REQUIRED = GEN4_HEADER_ID_START + 150;
    public static final int CPM_USER_REQ_HFP_A2DP_DEVICE_ID_NULL = GEN4_HEADER_ID_START + 151;
    public static final int BPQH_GET_USER_INTERACTED_HFP_A2DP_DEVICE = GEN4_HEADER_ID_START + 152;
    public static final int CPM_USER_REQ_PROJECTION_DEVICE_ID_NULL = GEN4_HEADER_ID_START + 153;
    public static final int CM_REQ_PROJECTION_CONNECTION_PROGRESS = GEN4_HEADER_ID_START + 154;
    public static final int CM_REQ_PROJECTION_IS_PROJECTION_AUTOCONNECTION = GEN4_HEADER_ID_START + 155;
    public static final int CM_REQ_PROJECTION_DEV_DATA_NULL = GEN4_HEADER_ID_START + 156;
    public static final int BP_REAUTHENTICATION_TIMEOUT = GEN4_HEADER_ID_START + 157;
    public static final int BP_REAUTHENTICATION_TIMER_NULL = GEN4_HEADER_ID_START + 158;
    public static final int BP_REAUTH_TIMEOUT_DEV_DETAILS = GEN4_HEADER_ID_START + 159;
    public static final int BP_REAUTH_TIMEOUT_INTENT = GEN4_HEADER_ID_START + 160;
    public static final int BP_REAUTHENTICATION_DEV_DETAILS_NULL = GEN4_HEADER_ID_START + 161;

    public static final int BPQH_HFP_OR_A2DP_REMOVED_FROM_QUEUE = GEN4_HEADER_ID_START + 162;
    public static final int BPQH_HANDLE_HFP_A2DP_REQUESTS_IN_QUEUE = GEN4_HEADER_ID_START + 163;
    public static final int BPQH_HANDLE_HFP_A2DP_REQUESTS_IN_QUEUE_CONNECTED = GEN4_HEADER_ID_START + 164;
    public static final int BPQH_HANDLE_HFP_A2DP_REQUESTS_QUEUE_SIZE = GEN4_HEADER_ID_START + 165;
    public static final int BPQH_HANDLE_HFP_A2DP_REQUESTS_DEVICE_ID_NULL = GEN4_HEADER_ID_START + 166;
    public static final int CPM_PROXYOBTAIN_IS_LASTMODE_ALREADY_TRIGGERED = GEN4_HEADER_ID_START + 167;
    public static final int BP_TIMER_FOR_FETCH_UUID_STARTED = GEN4_HEADER_ID_START + 168;
    public static final int BP_BONDED_TIMER_FINISHED = GEN4_HEADER_ID_START + 169;
    public static final int BP_TIMER_FOR_FETCH_UUID_STARTED_DEVICE_NULL = GEN4_HEADER_ID_START + 170;
    public static final int BP_TIMER_FOR_FETCH_UUID_FINISHED_DEVICE_NULL = GEN4_HEADER_ID_START + 171;
    public static final int BP_TIMER_FOR_FETCH_UUID_STARTED_CANCELLED = GEN4_HEADER_ID_START + 172;
    public static final int BP_BONDED_UUID_TIMER_NULL = GEN4_HEADER_ID_START + 173;

    public static final int CPM_PROJECTION_MODE_ACT_CAP_CHANGE_DEVDATA_NULL = GEN4_HEADER_ID_START + 174;

    public static final int BP_PAIRING_SUCCESS_DEVICE_NULL  = GEN4_HEADER_ID_START + 175;
    public static final int CPM_PAIRING_SUCCESS_TIMER_FINISHED = GEN4_HEADER_ID_START + 176;
    public static final int CPM_PAIRING_SUCCESS_TIMER_FINISHED_UUID_ALREADY_RECEIVED
            = GEN4_HEADER_ID_START + 177;
    public static final int BP_PAIRING_SUCCESS_TIMER_NULL
            = GEN4_HEADER_ID_START + 178;
    public static final int BP_PAIRING_SUCCESS_TIMER_STARTED
            = GEN4_HEADER_ID_START + 179;
    public static final int BP_PAIRING_SUCCESS_TIMER_CANCELLED
            = GEN4_HEADER_ID_START + 180;
    public static final int CPM_NOTIFY_PAIRING_STATUS_DEVICE_DATA_NULL
            = GEN4_HEADER_ID_START + 181;
    public static final int CPM_BOND_BONDED_ACTION_UUID
            = GEN4_HEADER_ID_START + 182;
    public static final int BP_PAIRING_SUCCESS_TIMEOUT
            = GEN4_HEADER_ID_START + 183;
    public static final int CPM_GET_DND_STATUS_DEVICEDATA_NULL = GEN4_HEADER_ID_START + 184;
    public static final int CPM_GET_DND_STATUS_DND_STATUS = GEN4_HEADER_ID_START + 185;
    public static final int CPM_GET_DEVICEDATA_FROM_ID_DEV_ID = GEN4_HEADER_ID_START + 186;
    public static final int CPM_GET_DEVICEDATA_FROM_ID_DEV_DATA = GEN4_HEADER_ID_START + 187;
    public static final int BP_UUID_ARRAY_EMPTY = GEN4_HEADER_ID_START + 188;
    public static final int BP_IS_UUID_PRESENT = GEN4_HEADER_ID_START + 189;

    public static final int CMS_CALL_BACK_PROJECTION_FAILED
            = GEN4_HEADER_ID_START + 190;
    public static final int CMS_CALL_BACK_LAST_MODE_PROJECTION_NOT_AVAILABLE
            = GEN4_HEADER_ID_START + 191;
    public static final int PERSONAL_ACCOUNT_MANAGER_NULL
            = GEN4_HEADER_ID_START + 192;
    public static final int CPM_CALL_BACK_IS_PROJECTION_LAST_ACTIVE
            = GEN4_HEADER_ID_START + 193;
    public static final int PSI_CALL_WAIT_LISTENER_REMOVED
            = GEN4_HEADER_ID_START + 194;
    public static final int DEV_MGR_SRV_DPM_IS_DMM_SERVICE_STARTED_EXCEPTION
            = GEN4_HEADER_ID_START + 195;
    public static final int DEV_MGR_SRV_DPM_IS_DMM_SERVICE_STARTED_VECHICLE_SERVICE_MGR_NULL
            = GEN4_HEADER_ID_START + 196;
    public static final int DEV_MGR_SRV_DPM_IS_DMM_SERVICE_STARTED
            = GEN4_HEADER_ID_START + 197;
    public static final int DCM_PM_NULL = GEN4_HEADER_ID_START + 198;
    public static final int DCM_DMM_SERVICE_NOT_STARTED = GEN4_HEADER_ID_START + 199;
    public static final int DCM_START_DMM_CONNECTION_TIMER = GEN4_HEADER_ID_START + 200;
    public static final int DCM_DMM_CONNECTION_TIMER_EXPIRED = GEN4_HEADER_ID_START + 201;
    public static final int DM_DMM_HANDLER_NULL = GEN4_HEADER_ID_START + 202;
    public static final int CPM_HANDLE_REQUEST_PROJECTION_CALLBACK_CAP
            = GEN4_HEADER_ID_START + 203;
    public static final int CPM_HANDLE_REQUEST_PROJECTION_CALLBACK_CAP_NULL
            = GEN4_HEADER_ID_START + 204;
    public static final int CPM_HANDLE_REQUEST_PROJECTION_CALLBACK_CM_NULL
            = GEN4_HEADER_ID_START + 205;

    public static final int CPM_CONNECTION_MANAGER_NULL
            = GEN4_HEADER_ID_START + 206;
    public static final int PP_UPC_CM_NULL
            = GEN4_HEADER_ID_START + 207;
    public static final int CPM_ADD_DEVICE_CONNECTION_MANAGER_NULL
            = GEN4_HEADER_ID_START + 208;
    public static final int DEV_MGR_SRV_HANDLE_A2DP_CONNECTION_DISCONNECTION_STATUS
            = GEN4_HEADER_ID_START + 209;
    public static final int PP_UPDATE_SUPPORTING_PROFILES_DEVICE_INFO_NULL
            = GEN4_HEADER_ID_START + 210;
    public static final int PP_UPDATE_SUPPORTING_PROFILES
            = GEN4_HEADER_ID_START + 211;
    public static final int PP_UPDATE_SUPPORTING_PROFILES_CAPABILITIES
            = GEN4_HEADER_ID_START + 212;
    public static final int PP_UPDATE_SUPPORTING_PROFILES_AFRER_UPDATE
            = GEN4_HEADER_ID_START + 213;
    public static final int PP_UPDATE_SUPPORTING_PROFILES_CAPABILITIES_NULL_OR_EMPTY
            = GEN4_HEADER_ID_START + 214;
    public static final int CPM_SYSTEM_TIME_CHANGED_QUEUE_PROCESS_TIMER_NULL
            = GEN4_HEADER_ID_START + 215;
    public static final int CPM_HANDLE_REQUEST_PROJECTION_CALLBACK_PROJECTION_CAP
            = GEN4_HEADER_ID_START + 216;

    public static final int CM_BIND_CMS_REGISTER_LISTER = GEN4_HEADER_ID_START + 217;
    public static final int CM_BIND_CMS_SERVICE = GEN4_HEADER_ID_START + 218;

    public static final int DM_AIMPL_START_HANDLE_PROJECTION_TIMER = GEN4_HEADER_ID_START + 219;
    public static final int DM_AIMPL_START_HANDLE_PROJECTION_TIMER_CANCELLED = GEN4_HEADER_ID_START + 220;
    public static final int DM_AIMPL_START_HANDLE_PROJECTION_TIMER_NULL = GEN4_HEADER_ID_START + 221;
    public static final int DM_AIMPL_HANDLE_PROJECTION_TIMER_EXPIRED = GEN4_HEADER_ID_START + 222;
    public static final int DM_AIMPL_IS_PROJECTION_ALREADY_HANDLED_ENTRY = GEN4_HEADER_ID_START + 223;
    public static final int DM_AIMPL_IS_PROJECTION_ALREADY_HANDLED = GEN4_HEADER_ID_START + 224;
    public static final int DMS_IMPL_PROJECTION_ALREADY_HANDLED = GEN4_HEADER_ID_START + 225;
    public static final int DM_AIMPL_RESET_HANDLE_PROJECTION_VARIABLES = GEN4_HEADER_ID_START + 226;
    public static final int DM_AIMPL_SET_PROJECTION_EVENT_RECEIVED = GEN4_HEADER_ID_START + 227;
    public static final int DMSI_ENFORCE_PERMISSION_EXCEPTION = GEN4_HEADER_ID_START + 228;
    public static final int EP_ENFORCE_PERSONAL_INFO_CONTEXT_NULL = GEN4_HEADER_ID_START + 229;
    public static final int PSU_CALL_INFO = GEN4_HEADER_ID_START + 230;


    /**
     * @brief Constructor for DeviceManagerServiceLogIds.
     */
    private DeviceManagerServiceLogIds() {
        // Empty constructor to hide the implicit public one(SonarQube).
    }
}
