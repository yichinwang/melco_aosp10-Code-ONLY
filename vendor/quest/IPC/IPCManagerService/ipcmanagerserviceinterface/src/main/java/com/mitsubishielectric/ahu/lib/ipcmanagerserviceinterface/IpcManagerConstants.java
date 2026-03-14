/**
 * @file       IpcManagerConstants.java
 * @brief      IpcServiceInterfaceConstants  contains constance value for IPC Service manager.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Devaraju B S
 */

package com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface;

import androidx.annotation.IntDef;
import androidx.annotation.StringDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * @brief IpcManagerConstants class contains the constant data.
 */
public final class IpcManagerConstants {

    /**
     * Constant to denote invalid int value.
     */
    public static final int INVALID_VALUE = -1;

    /**
     * Constant to check default setting value.
     */
    public static final int DEFAULT_SETTING_VALUE = 0;

    /**
     * Constant for initial value.
     */
    public static final int INITIAL_VALUE = 0;


    /**
     * Constant for Index ZERO.
     */
    public static final int ZERO_INDEX = 0;

    /**
     * Constant for Index FIRST.
     */
    public static final int FIRST_INDEX = 1;

    /**
     * Constant for Index SECOND.
     */
    public static final int SECOND_INDEX = 2;

    /**
     * Constant for Index THIRD.
     */
    public static final int THIRD_INDEX = 3;

    /**
     * Constant for default int value.
     */
    public static final int DEFAULT_INT_VALUE = 0;

    /**
     * Constant to hold the value of ack timeout
     */
    public static final int ACK_TIMEOUT = 1500;
    /**
     * Constant to hold the value of ack timeout
     */
    public static final int ACK_TIMEOUT_MX_BEV = 10000;


    /**
     * Constant to hold the value of ack timeout
     */
    public static final int CYCLIC_TIMEOUT = 1000;

    /**
     * Constant for LSB position of Total Odometer.
     */
    public static final byte RESET_TRIP_BYTE = 0x1;

    /**
     * Constant for default value.
     */
    public static final byte DEFAULT_VALUE = 0;

    /**
     * Constant for initial value one.
     */
    public static final int INITIAL_VALUE_ONE = 1;

    /**
     * Constant for zero point one value.
     */
    public static final int ZERO_POINT_ONE_VALUE = 10;

    /**
     * Constant for zero point zero one value.
     */
    public static final int ZERO_POINT_ZERO_ONE_VALUE = 100;

    /**
     * Constant for initial value two.
     */
    public static final int INITIAL_VALUE_TWO = 2;

    /**
     * Constant for initial value three.
     */
    public static final int INITIAL_VALUE_THREE = 3;

    /**
     * Constant for initial value four.
     */
    public static final int INITIAL_VALUE_FOUR = 4;

    /**
     * Constant for default byte value FF.
     */
    public static final byte DEFAULT_BYTE_VALUE_FF = (byte) 0xFF;

    /**
     * Constant for SNA byte value 1F for IPC_VEHICLE_SETUP2
     */
    public static final byte DEFAULT_BYTE_VALUE_SNA = (byte) 0x1F;

    /**
     * Constant for Max number of Ipc receipt
     */
    public static final int MAX_IPC_RECEIPT = 4;

    /**
     * Constant for FL_HS_CMD Position
     */
    public static final int FL_HS_CMD_POSITION = 28;

    /**
     * Constant for FR_HS_CMD Position
     */
    public static final int FR_HS_CMD_POSITION = 29;

    /**
     * Constant for HSW_CMD Position
     */
    public static final int HSW_CMD_POSITION = 30;

    /**
     * Constant for CALL_ACTION WL Position
     */
    public static final int CALL_ACTION_POSITION = 10;

    /**
     * Constant for CALL_REQUEST WL Position
     */
    public static final int CALL_REQUEST_POSITION = 11;

    /**
     * Constant for CLEAR_PERSONAL_DATA WL Position
     */
    public static final int CLEAR_PERSONAL_DATA_POSITION = 12;

    /**
     * Constant for FL_HS_CMD WL Position
     */
    public static final int FL_HS_CMD_POSITION_WL = 23;

    /**
     * Constant for FL_VS_CMD WL Position
     */
    public static final int FL_VS_CMD_POSITION_WL = 24;

    /**
     * Constant for FR_HS_CMD WL Position
     */
    public static final int FR_HS_CMD_POSITION_WL = 26;

    /**
     * Constant for FR_VS_CMD WL Position
     */
    public static final int FR_VS_CMD_POSITION_WL = 27;

    /**
     * Constant for FL_HS_CMD WL Position
     */
    public static final int HSW_CMD_POSITION_WL = 39;

    /**
     * Constant for RESET_RESTORE_APPS WL Position
     */
    public static final int RESET_RESTORE_APPS = 64;

    /**
     * Constant for RETSORE_DEFAULT_SETTING WL Position
     */
    public static final int RESTORE_DEFAULT_SETTING = 65;

    /**
     * Constant for WIFI_POSITION WL Position
     */
    public static final int WIFI_POSITION = 91;

    /**
     * Constant for FL_VS_CMD_POSITION Position
     */
    public static final int FL_VS_CMD_POSITION = 15;

    /**
     * Constant for FL_VS_CMD_POSITION Position
     */
    public static final int FR_VS_CMD_POSITION = 16;

    /**
     * Constant for PRIVACY_MODE WL Position
     */
    public static final int PRIVACY_MODE = 57;

    /**
     * Constant for DYNAMIC_GRID_POSITION Position
     */
    public static final int DYNAMIC_GRID_POSITION = 25;

    /**
     * Constant for PHONE_REPETITION Position
     */
    public static final int PHONE_REPETITION = 31;

    /**
     * Constant for Language Position
     */
    public static final int LANGUAGE_POSITION = 20;

    /**
     * Constant for EPB_MaintenanceMode_Req Position
     */
    public static final int EPB_MAINTENANCEMODE_REQ = 22;

    /**
     * Constant to hold the value of ack timeout for SendOnlySignal
     */
    public static final int ACK_TIMEOUT_SEND_ONLY_SIGNAL = 2000;

    /**
     * Constant to hold list data kind
     */
    public static final int LIST_DATA_KIND = 9000;

    /**
     * Constant to hold list data kind
     */
    public static final int VEHICLE_521_MODEL_YEAR = 22;

    /**
     * Constant to hold list data kind
     */
    public static final int MY25_MODEL_YEAR = 25;

    /**
     * Constant to hold list data kind
     */
    public static final int VEHICLE_LINE_CONFIGURATION = 88;

    /**
     * Constant for Non_Reception_Signal Position of IPC_VEHICLE_SETUP2
     */
    public static final int NON_RECEPTIONAL_SIGNAL_IPC2 = 12;

    /**
     * Constant for EPB_Maintenance_Fdbk Position of IPC_VEHICLE_SETUP2
     */
    public static final int EPB_MAINTENANCEMODE_FDBK = 6;

    /**
     * Constant for DRL Position
     */
    public static final int DRLENABLE_POSITION = 6;

    /**
     * Constant for DRL WL Position
     */
    public static final int DRLENABLE_WL_POSITION = 16;

    /**
     * Constant for value Zero for DRLENABLE ON.
     */
    public static final int DRLENABLE_ON = 0;

    /**
     * Constant for value One for DRLENABLE OFF.
     */
    public static final int DRLENABLE_OFF = 1;

    /**
     * Constant for FOA_ALERT_SETTINGS DT25 Position
     */
    public static final int FOA_ALERT_SETTINGS = 93;

    /**
     * Constant for AUTO_TRAILER_LIGHT_CHECK DT25 Position
     */
    public static final int AUTO_TRAILER_LIGHT_CHECK = 98;

    /**
     * Constant for TRAILER_DETECTION_BLIND_SPOT DT25 Position
     */
    public static final int TRAILER_DETECTION_BLIND_SPOT = 106;

    /**
     * Constant for SPAAK DT25 Position
     */
    public static final int SPAAK = 95;

    /**
     * Size of Array
     */
    public static final int SIZE_OF_ARRAY = 98;

    /**
     * Constant for EC_MIRROR_STATUS WL/DT25 Position
     */
    public static final int EC_MIRROR_STATUS = 20;


    /**
     * @brief Service info for service connection.
     */
    @StringDef({
            ServiceInfo.PACKAGE_NAME,
            ServiceInfo.CLASS_NAME
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface ServiceInfo {
        String PACKAGE_NAME = "com.mitsubishielectric.ahu.appservice.ipcmanagerservice";
        String CLASS_NAME = "com.mitsubishielectric.ahu.appservice.ipcmanagerservice.IpcManagerService";
    }

    /**
     * @brief Direction data for Compass features
     */
    @StringDef({
            Direction.NORTH,
            Direction.NORTH_EAST,
            Direction.EAST,
            Direction.SOUTH_EAST,
            Direction.SOUTH,
            Direction.SOUTH_WEST,
            Direction.WEST,
            Direction.NORTH_WEST
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface Direction {
        String NORTH = "N";
        String NORTH_EAST = "NE";
        String EAST = "E";
        String SOUTH_EAST = "SE";
        String SOUTH = "S";
        String SOUTH_WEST = "SW";
        String WEST = "W";
        String NORTH_WEST = "NW";
    }

    /**
     * @brief Direction data for Compass features for vehicle line Bev500
     */
    @StringDef({
            BevDirection.NORTH,
            BevDirection.NORTH_EAST,
            BevDirection.EAST,
            BevDirection.SOUTH_EAST,
            BevDirection.SOUTH,
            BevDirection.SOUTH_WEST,
            BevDirection.WEST,
            BevDirection.NORTH_WEST,
            BevDirection.SNA
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface BevDirection {
        String NORTH = "N";
        String NORTH_EAST = "NE";
        String EAST = "E";
        String SOUTH_EAST = "SE";
        String SOUTH = "S";
        String SOUTH_WEST = "SW";
        String WEST = "W";
        String NORTH_WEST = "NW";
        String SNA = "SNA";
    }

    /**
     * @brief Direction data for Compass features for vehicle line G.Cherokee
     */
    @StringDef({
            GcherokeeDirection.CMP_N,
            GcherokeeDirection.CMP_N_E,
            GcherokeeDirection.CMP_E,
            GcherokeeDirection.CMP_S_E,
            GcherokeeDirection.CMP_S,
            GcherokeeDirection.CMP_S_W,
            GcherokeeDirection.CMP_W,
            GcherokeeDirection.CMP_N_W,
            GcherokeeDirection.NONE,
            GcherokeeDirection.SNA
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface GcherokeeDirection {
        String CMP_N = "N";
        String CMP_N_E = "NE";
        String CMP_E = "E";
        String CMP_S_E = "SE";
        String CMP_S = "S";
        String CMP_S_W = "SW";
        String CMP_W = "W";
        String CMP_N_W = "NW";
        String NONE = "NONE";
        String SNA = "SNA";
    }

    /**
     * @brief Info code for navigation features
     */
    @IntDef({
            NavigationInfoCode.CLEAR_NAVIGATION,
            NavigationInfoCode.NAVIGATION
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface NavigationInfoCode {
        int CLEAR_NAVIGATION = 0;
        int NAVIGATION = 1;
    }

    @Retention(RetentionPolicy.SOURCE)
    public @interface NavigationTbtUnit {
        int NO_UNITS = 0;
        int MILE = 1;
        int FEET = 2;
        int KM = 3;
        int METER = 4;
        int YARD = 5;
    }

    /**
     * @brief Info code for Media features
     */
    @IntDef({
            MediaInfoCode.CLEAR_AUDIO,
            MediaInfoCode.SEEKING,
            MediaInfoCode.FM,
            MediaInfoCode.AM,
            MediaInfoCode.USB1,
            MediaInfoCode.USB2,
            MediaInfoCode.BLUETOOTH,
            MediaInfoCode.IPOD,
            MediaInfoCode.AUX,
            MediaInfoCode.OTHER,
            MediaInfoCode.ANDROID_AUTO,
            MediaInfoCode.CAR_PLAY,
            MediaInfoCode.DAB,
            MediaInfoCode.SAT,
            MediaInfoCode.APPS,
            MediaInfoCode.BAIDU_CAR_LIFE,
            MediaInfoCode.POWER_OFF,
            MediaInfoCode.MUTE,
            MediaInfoCode.LOCKED_RADIO,
            MediaInfoCode.AUDIO_OFF,
            MediaInfoCode.UNKNOWN_SOURCE,
            MediaInfoCode.USB3
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface MediaInfoCode {
        int CLEAR_AUDIO = 0;
        int SEEKING = 1;
        int FM = 2;
        int AM = 3;
        int USB1 = 4;
        int USB2 = 5;
        int BLUETOOTH = 6;
        int IPOD = 7;
        int AUX = 8;
        int OTHER = 9;
        int ANDROID_AUTO = 10;
        int CAR_PLAY = 11;
        int DAB = 12;
        int SAT = 13;
        int APPS = 14;
        int BAIDU_CAR_LIFE = 15;
        int POWER_OFF = 16;
        int MUTE = 17;
        int LOCKED_RADIO = 18;
        int HU_LOCKED = 18;
        int AUDIO_OFF = 19;
        int UNKNOWN_SOURCE = 20;
        int USB3 = 22;
        int SDCARD = 23;
        int AMAZON_ALEXA = 23;
    }

    /**
     * @brief PictogramId for TurnByTurn
     */
    @IntDef({
            TurnByTurnPictogramId.NAV_NOT_ACT,
            TurnByTurnPictogramId.FOUR_WAY_GO_LEFT,
            TurnByTurnPictogramId.FOUR_WAY_GO_RIGHT,
            TurnByTurnPictogramId.SLIGHT_LEFT,
            TurnByTurnPictogramId.SLIGHT_RIGHT,
            TurnByTurnPictogramId.SHARP_LEFT,
            TurnByTurnPictogramId.SHARP_RIGHT,
            TurnByTurnPictogramId.KEEP_LEFT_AT_FORK,
            TurnByTurnPictogramId.KEEP_RIGHT_AT_FORK,
            TurnByTurnPictogramId.PROCEED_STRAIGHT,
            TurnByTurnPictogramId.U_TURN_LEFT,
            TurnByTurnPictogramId.EXIT_SLIGHT_LEFT,
            TurnByTurnPictogramId.EXIT_SLIGHT_RIGHT,
            TurnByTurnPictogramId.EXIT_JUNCTION_LEFT_GO_STRAIGHT,
            TurnByTurnPictogramId.EXIT_JUNCTION_RIGHT_GO_STRAIGHT,
            TurnByTurnPictogramId.APPROACHING_DESTINATION,
            TurnByTurnPictogramId.OFF_ROUTE_RECALCULATING,
            TurnByTurnPictogramId.OFF_ROUTE,
            TurnByTurnPictogramId.PROCEED_TO_ROUTE,
            TurnByTurnPictogramId.ROUND_ABOUT_N,
            TurnByTurnPictogramId.ROUND_ABOUT_S,
            TurnByTurnPictogramId.ROUND_ABOUT_E,
            TurnByTurnPictogramId.ROUND_ABOUT_W,
            TurnByTurnPictogramId.ROUND_ABOUT_NE,
            TurnByTurnPictogramId.ROUND_ABOUT_NW,
            TurnByTurnPictogramId.ROUND_ABOUT_SE,
            TurnByTurnPictogramId.ROUND_ABOUT_SW,
            TurnByTurnPictogramId.REACHED_DESTINATION,
            TurnByTurnPictogramId.U_TURN_RIGHT,
            TurnByTurnPictogramId.EXIT_NON_SPECIFIC,
            TurnByTurnPictogramId.FOUR_WAY_DIAGONAL_NE_GO_SLIGHT_RIGHT,
            TurnByTurnPictogramId.FOUR_WAY_DIAGONAL_NW_GO_SHARP_LEFT,
            TurnByTurnPictogramId.FOUR_WAY_DIAGONAL_NE_GO_SHARP_RIGHT,
            TurnByTurnPictogramId.FOUR_WAY_DIAGONAL_GO_SLIGHT_LEFT,
            TurnByTurnPictogramId.FOUR_WAY_DIAGONAL_NE_GO_STRAIGHT,
            TurnByTurnPictogramId.FOUR_WAY_DIAGONAL_NW_GO_STRAIGHT,
            TurnByTurnPictogramId.ROUND_ABOUT_N_RHD,
            TurnByTurnPictogramId.ROUND_ABOUT_S_RHD,
            TurnByTurnPictogramId.ROUND_ABOUT_E_RHD,
            TurnByTurnPictogramId.ROUND_ABOUT_W_RHD,
            TurnByTurnPictogramId.ROUND_ABOUT_NE_RHD,
            TurnByTurnPictogramId.ROUND_ABOUT_NW_RHD,
            TurnByTurnPictogramId.ROUND_ABOUT_SE_RHD,
            TurnByTurnPictogramId.ROUND_ABOUT_SW_RHD,
            TurnByTurnPictogramId.REVERSE_FORK_GO_STRAIGHT,
            TurnByTurnPictogramId.REVERSE_FORK_GO_SHARP_RIGHT,
            TurnByTurnPictogramId.REVERSE_FORK_GO_SHARP_LEFT,
            TurnByTurnPictogramId.T_JUNCTION_LEFT_GO_STRAIGHT,
            TurnByTurnPictogramId.T_JUNCTION_RIGHT_GO_STRAIGHT,
            TurnByTurnPictogramId.T_JUNCTION_RIGHT_GO_RIGHT,
            TurnByTurnPictogramId.T_JUNCTION_LEFT_GO_LEFT,
            TurnByTurnPictogramId.MICHIGAN_LEFT,
            TurnByTurnPictogramId.ONE_WAY_DO_NOT_ENTER,
            TurnByTurnPictogramId.THREE_WAY_FORK_GO_SLIGHT_RIGHT,
            TurnByTurnPictogramId.THREE_WAY_FORK_GO_STRAIGHT,
            TurnByTurnPictogramId.THREE_WAY_FORK_GO_SLIGHT_LEFT,
            TurnByTurnPictogramId.FOUR_WAY_INTERSECTION_GO_STRAIGHT,
            TurnByTurnPictogramId.RIGHT_ON_SERVICE_DRIVE,
            TurnByTurnPictogramId.HIWAY_SPLIT_GO_LEFT,
            TurnByTurnPictogramId.HIWAY_SPLIT_GO_RIGHT,
            TurnByTurnPictogramId.T_JUNCTION_GO_LEFT,
            TurnByTurnPictogramId.T_JUNCTION_GO_RIGHT,
            TurnByTurnPictogramId.TURN_LEFT_2,
            TurnByTurnPictogramId.TURN_LEFT_3,
            TurnByTurnPictogramId.TURN_RIGHT_2,
            TurnByTurnPictogramId.TURN_RIGHT_3,
            TurnByTurnPictogramId.DEPART,
            TurnByTurnPictogramId.TAKE_FERRY,
            TurnByTurnPictogramId.TAKE_CAR_TRAIN,
            TurnByTurnPictogramId.RESTRICTED_AREA,
            TurnByTurnPictogramId.TOLL_GATE,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface TurnByTurnPictogramId {
        int NAV_NOT_ACT = 0;
        int FOUR_WAY_GO_LEFT = 1;
        int FOUR_WAY_GO_RIGHT = 2;
        int SLIGHT_LEFT = 3;
        int SLIGHT_RIGHT = 4;
        int SHARP_LEFT = 5;
        int SHARP_RIGHT = 6;
        int KEEP_LEFT_AT_FORK = 7;
        int KEEP_RIGHT_AT_FORK = 8;
        int PROCEED_STRAIGHT = 9;
        int U_TURN_LEFT = 10;
        int EXIT_SLIGHT_LEFT = 11;
        int EXIT_SLIGHT_RIGHT = 12;
        int EXIT_JUNCTION_LEFT_GO_STRAIGHT = 13;
        int EXIT_JUNCTION_RIGHT_GO_STRAIGHT = 14;
        int APPROACHING_DESTINATION = 15;
        int OFF_ROUTE_RECALCULATING = 16;
        int OFF_ROUTE = 17;
        int PROCEED_TO_ROUTE = 18;
        int ROUND_ABOUT_N = 19;
        int ROUND_ABOUT_S = 20;
        int ROUND_ABOUT_E = 21;
        int ROUND_ABOUT_W = 22;
        int ROUND_ABOUT_NE = 23;
        int ROUND_ABOUT_NW = 24;
        int ROUND_ABOUT_SE = 25;
        int ROUND_ABOUT_SW = 26;
        int REACHED_DESTINATION = 27;
        int U_TURN_RIGHT = 28;
        int EXIT_NON_SPECIFIC = 29;
        int FOUR_WAY_DIAGONAL_NE_GO_SLIGHT_RIGHT = 30;
        int FOUR_WAY_DIAGONAL_NW_GO_SHARP_LEFT = 31;
        int FOUR_WAY_DIAGONAL_NE_GO_SHARP_RIGHT = 32;
        int FOUR_WAY_DIAGONAL_GO_SLIGHT_LEFT = 33;
        int FOUR_WAY_DIAGONAL_NE_GO_STRAIGHT = 34;
        int FOUR_WAY_DIAGONAL_NW_GO_STRAIGHT = 35;
        int ROUND_ABOUT_N_RHD = 36;
        int ROUND_ABOUT_S_RHD = 37;
        int ROUND_ABOUT_E_RHD = 38;
        int ROUND_ABOUT_W_RHD = 39;
        int ROUND_ABOUT_NE_RHD = 40;
        int ROUND_ABOUT_NW_RHD = 41;
        int ROUND_ABOUT_SE_RHD = 42;
        int ROUND_ABOUT_SW_RHD = 43;
        int REVERSE_FORK_GO_STRAIGHT = 44;
        int REVERSE_FORK_GO_SHARP_RIGHT = 45;
        int REVERSE_FORK_GO_SHARP_LEFT = 46;
        int T_JUNCTION_LEFT_GO_STRAIGHT = 47;
        int T_JUNCTION_RIGHT_GO_STRAIGHT = 48;
        int T_JUNCTION_RIGHT_GO_RIGHT = 49;
        int T_JUNCTION_LEFT_GO_LEFT = 50;
        int MICHIGAN_LEFT = 51;
        int ONE_WAY_DO_NOT_ENTER = 52;
        int THREE_WAY_FORK_GO_SLIGHT_RIGHT = 53;
        int THREE_WAY_FORK_GO_STRAIGHT = 54;
        int THREE_WAY_FORK_GO_SLIGHT_LEFT = 55;
        int FOUR_WAY_INTERSECTION_GO_STRAIGHT = 56;
        int RIGHT_ON_SERVICE_DRIVE = 57;
        int HIWAY_SPLIT_GO_LEFT = 58;
        int HIWAY_SPLIT_GO_RIGHT = 59;
        int T_JUNCTION_GO_LEFT = 60;
        int T_JUNCTION_GO_RIGHT = 61;
        int TURN_LEFT_2 = 62;
        int TURN_LEFT_3 = 63;
        int TURN_RIGHT_2 = 64;
        int TURN_RIGHT_3 = 65;
        int DEPART = 66;
        int TAKE_FERRY = 67;
        int TAKE_CAR_TRAIN = 68;
        int RESTRICTED_AREA = 69;
        int TOLL_GATE = 70;

    }

    /**
     * @brief Info code for Phone features
     */
    @IntDef({
            PhoneInfoCode.CLEAR_PHONE,
            PhoneInfoCode.PHONE_READY,
            PhoneInfoCode.PHONE_DISCONNECTED,
            PhoneInfoCode.INCOMING_CALL,
            PhoneInfoCode.OUTGOING_CALL,
            PhoneInfoCode.ACTIVE_CALL,
            PhoneInfoCode.CALL_HELD,
            PhoneInfoCode.CALL_ENDED,
            PhoneInfoCode.DOUBLE_CALL_FIRST_ACTIVE_SECOND_INCOMING,
            PhoneInfoCode.DOUBLE_CALL_FIRST_OUTGOING_SECOND_HELD,
            PhoneInfoCode.DOUBLE_CALL_FIRST_ACTIVE_SECOND_HELD,
            PhoneInfoCode.DOUBLE_CALL_FIRST_INCOMING_SECOND_HELD,
            PhoneInfoCode.DOUBLE_CALL_FIRST_ACTIVE_SECOND_ENDED,
            PhoneInfoCode.DOUBLE_CALL_FIRST_INCOMING_SECOND_OUTGOING,
            PhoneInfoCode.OTHER,
            PhoneInfoCode.PHONE_STATUS
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface PhoneInfoCode {

        int CLEAR_PHONE = 0;
        int PHONE_READY = 1;
        int PHONE_DISCONNECTED = 2;
        int INCOMING_CALL = 3;
        int OUTGOING_CALL = 4;
        int ACTIVE_CALL = 5;
        int CALL_HELD = 6;
        int CALL_ENDED = 7;
        int DOUBLE_CALL_FIRST_ACTIVE_SECOND_INCOMING = 8;
        int DOUBLE_CALL_FIRST_OUTGOING_SECOND_HELD = 9;
        int DOUBLE_CALL_FIRST_ACTIVE_SECOND_HELD = 10;
        int DOUBLE_CALL_FIRST_INCOMING_SECOND_HELD = 11;
        int DOUBLE_CALL_FIRST_ACTIVE_SECOND_ENDED = 12;
        int DOUBLE_CALL_FIRST_INCOMING_SECOND_OUTGOING = 13;
        int OTHER = 14;
        int PHONE_STATUS = 20;
    }

    /**
     * @brief Info code for Phone Browser features
     */
    @IntDef({
            PhoneBrowsingInfoCode.CLEAR_BROWSING,
            PhoneBrowsingInfoCode.FULL_LIST_LAST_CALL,
            PhoneBrowsingInfoCode.UPDATE_ROW_LAST_CALL,
            PhoneBrowsingInfoCode.LAST_MULTI_FRAME_LAST_CALL,
            PhoneBrowsingInfoCode.INFORMATION_NOT_AVAILABLE,
            PhoneBrowsingInfoCode.EMPTY_CALL_LIST,
            PhoneBrowsingInfoCode.SHOW_BROWSING,
            PhoneBrowsingInfoCode.EXIT_BROWSING,
            PhoneBrowsingInfoCode.OTHER,
            PhoneBrowsingInfoCode.FULL_LIST_FAVOURITE,
            PhoneBrowsingInfoCode.UPDATE_ROW_FAVOURITE,
            PhoneBrowsingInfoCode.LAST_MULTIFRAME_FAVOURITE,
            PhoneBrowsingInfoCode.EMPTY_FAVOURITE_LIST
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface PhoneBrowsingInfoCode {
        int CLEAR_BROWSING = 0;
        int FULL_LIST_LAST_CALL = 1;
        int UPDATE_ROW_LAST_CALL = 2;
        int LAST_MULTI_FRAME_LAST_CALL = 3;
        int INFORMATION_NOT_AVAILABLE = 4;
        int EMPTY_CALL_LIST = 5;
        int SHOW_BROWSING = 6;
        int EXIT_BROWSING = 7;
        int OTHER = 8;
        int FULL_LIST_FAVOURITE = 9;
        int UPDATE_ROW_FAVOURITE = 10;
        int LAST_MULTIFRAME_FAVOURITE = 11;
        int EMPTY_FAVOURITE_LIST = 12;
    }

    /**
     * @brief Info code for Phone Browser call status.
     */
    @IntDef({
            PhoneBrowsingCallListType.INCOMING_CALL,
            PhoneBrowsingCallListType.MISSED_CALL,
            PhoneBrowsingCallListType.OUT_GOING_CALL,
            PhoneBrowsingCallListType.FAVOURITE_CONTACT
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface PhoneBrowsingCallListType {
        int INCOMING_CALL = 0;
        int MISSED_CALL = 1;
        int OUT_GOING_CALL = 2;
        int FAVOURITE_CONTACT = 3;
    }

    /**
     * @brief Info code for Phone for vehicle line G.Cherokee.
     */
    @IntDef({
            PhoneInfoCodeForCherokee.NO_TEXT,
            PhoneInfoCodeForCherokee.INCOMING_CALL,
            PhoneInfoCodeForCherokee.CALL_ACTIVE_OR_CALLING,
            PhoneInfoCodeForCherokee.PHONE_NAME,
            PhoneInfoCodeForCherokee.CONTACT_NAME_OR_PHONE_NUMBER,
            PhoneInfoCodeForCherokee.SECOND_PHONE_INCOMING_CALL,
            PhoneInfoCodeForCherokee.INCOMING_CALL_ON_CARPLAY,
            PhoneInfoCodeForCherokee.CALL_ACTIVE_OR_CALLING_ON_CARPLAY
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface PhoneInfoCodeForCherokee {
        int NO_TEXT = 15;
        int INCOMING_CALL = 3;
        int CALL_ACTIVE_OR_CALLING = 16;
        int PHONE_NAME = 17;
        int CONTACT_NAME_OR_PHONE_NUMBER = 18;
        int SECOND_PHONE_INCOMING_CALL = 19;
        int INCOMING_CALL_ON_CARPLAY = 4;
        int CALL_ACTIVE_OR_CALLING_ON_CARPLAY = 20;
    }

    /**
     * @brief Info code for Phone Browser call status.
     */
    @IntDef({
            PhoneStatusNetworkId.NONE,
            PhoneStatusNetworkId.H,
            PhoneStatusNetworkId.G_3,
            PhoneStatusNetworkId.G_3_5,
            PhoneStatusNetworkId.G_4,
            PhoneStatusNetworkId.G_4_5,
            PhoneStatusNetworkId.G_5,
            PhoneStatusNetworkId.SNA
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface PhoneStatusNetworkId {
        int NONE = 0;
        int H = 1;
        int G_3 = 2;
        int G_3_5 = 3;
        int G_4 = 4;
        int G_4_5 = 5;
        int G_5 = 6;
        int SNA = 7;
    }

    /**
     * @brief Info code for Phone Browser call status.
     */
    @IntDef({
            PhoneStatusFavourite.NO,
            PhoneStatusFavourite.YES,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface PhoneStatusFavourite {
        int NO = 0;
        int YES = 1;
    }

    /**
     * @brief Info code for PhonePopupSetting.
     */
    @IntDef({
            PhonePopupSetting.NOT_ACTIVE,
            PhonePopupSetting.ACTIVE,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface PhonePopupSetting {
        int NOT_ACTIVE = 0;
        int ACTIVE = 1;
    }

    /**
     * @brief Private constructor
     */
    private IpcManagerConstants() {
    }



    /**
     * @brief Ids for Telematics settings
     */
    @IntDef({
            Kind.SETTINGS_SNA,
            Kind.UNITS,
            Kind.UNITS_DISTANCE,
            Kind.UNITS_TEMPERATURE,
            Kind.UNITS_SPEED,
            Kind.UNITS_PRESSURE,

            Kind.UNITS_FUEL_CONSUMPTION,
            Kind.LIGHTS,
            Kind.LIGHT_CORNERING_LIGHTS,
            Kind.LIGHT_HEADLIGHT_SENSITIVITY,
            Kind.LIGHT_HEADLIGHT_OFF_DELAY,
            Kind.LIGHT_GREETING_LIGHTS,
            Kind.SAFETY_NEW_SPEED_ZONE_INDICATION,
            Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT,
            Kind.SAFETY_PADDLE_SHIFTERS,
            Kind.LIGHT_AUTO_DIM_HIGH_BEAMS,
            Kind.LIGHT_DAYTIME_RUNNING_LIGHTS,
            Kind.LIGHT_INTERIOR_AMBIENT_LIGHTING,
            Kind.LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH,
            Kind.LIGHT_HEADLIGHTS_WITH_WIPERS,

            Kind.LIGHT_HEADLIGHT_DIP,
            Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK,

            Kind.MIRRORS,
            Kind.MIRROR_RAIN_SENSOR,
            Kind.MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE,
            Kind.DOORS_AND_LOCK,
            Kind.DOORS_SOUND_HORN_WITH_LOCK,
            Kind.DOORS_AUTO_UNLOCK_ON_EXIT,
            Kind.DOORS_AUTO_DOOR_LOCKS,
            Kind.DOORS_FLASH_LIGHTS_WITH_LOCK,

            Kind.DOORS_SOUND_HORN_WITH_REMOTE_START,
            Kind.DOORS_PASSIVE_ENTRY,
            Kind.DOORS_REMOTE_DOOR_UNLOCK,
            Kind.DOORS_HANDS_FREE_POWER_LIFT_GATE,
            Kind.DOORS_POWER_LIFT_GATE_ALERT,
            Kind.SUSPENSION_AUTO_ENTRY_OR_EXIT_SUSPENSION,
            Kind.SUSPENSION_DISPLAY_SUSPENSION_MESSAGES,
            Kind.SUSPENSION_TIRE_JACK_MODE,
            Kind.SUSPENSION_AUXILIARY_MODE,

            Kind.KEY_OFF_OPTIONS_WINDOWS_WITH_KEY_FOB,
            Kind.SAFETY_AND_ASSISTANCE,
            Kind.SAFETY_BLIND_SPOT_ALERT,
            Kind.SAFETY_LANE_SENSE_STRENGTH,
            Kind.SAFETY_LANE_SENSE_WARNING,
            Kind.SAFETY_CHIME_VOLUME,
            Kind.SAFETY_TRAFFIC_SIGN_ASSIST,
            Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING,
            Kind.SAFETY_HILL_START_ASSIST,
            Kind.FORWARD_COLLISION_WARNING,
            Kind.FORWARD_COLLISION_SENSITIVITY,
            Kind.LANGUAGE,
            Kind.DISPLAY_UNITS,
            Kind.READY_TO_DRIVE_POP_UP,
            Kind.CLOCK_AND_DATE,
            Kind.BRAKES,
            Kind.BRAKES_HOLD_N_GO,
            Kind.BRAKES_AUTO_PARK_BRAKE,
            Kind.RESET_RESTORE_APPS,
            Kind.RESET_RESTORE_SETTINGS_TO_DEFAULT,
            Kind.TIME_FORMAT_12_24,
            Kind.SDW_SETTING,
            Kind.SDW_CHIME_VOLUME,
            Kind.DISPLAY_PHONE_REPETITION,

            Kind.RESET_TRIP_A,
            Kind.RESET_TRIP_B,


            Kind.RADIO_OFF_WITH_DOOR,

            Kind.PAM_ALERT_MODE,
            Kind.PAM_ALERT_FRONT_VOLUME,
            Kind.PAM_ALERT_REAR_VOLUME,
            Kind.CAMERA,

            Kind.DROWSY_DRIVER_ALERT,
            Kind.DOORS_SOUND_HORN_WITH_LOCK_UNLOCK,
            Kind.CAMERA_DYNAMIC_GRID,
            Kind.AUTO_ON_COMFORT,

            Kind.PROXI_COUNTRY_CODE,
            Kind.PROXI_MARKET_AREA,

            Kind.TSR_ENABLE,
            Kind.EPB_MAINTENANCE_MODE,
            Kind.UNITS_EV_CONSUMPTION,
            Kind.POWER_LEVEL,
            Kind.PROFILE_NUMBER,
            Kind.PROFILE_SAVE_RECALL,
            Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT,
            Kind.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH,
            Kind.MIRROR_AUTO_FOLD,
            Kind.DISPLAY_AUTOSHOW_OFF_ROAD,
            Kind.BACKUP_CAMERA_DELAY,
            Kind.CALL_ACTION,
            Kind.CALL_REQUEST,
            Kind.CLEAR_PERSONAL_DATA,
            Kind.EASY_EXIT_D,
            Kind.EC_MIRROR_STATUS,
            Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY,
            Kind.FL_HS_TLM,
            Kind.FL_VS_TLM,
            Kind.FR_HS_TLM,
            Kind.FR_VS_TLM,
            Kind.FORWARD_CAMERA_GUIDELINES,
            Kind.HP_UNITS,
            Kind.HSW_TLM,
            Kind.HWA_WHL_VIB,
            Kind.LIGHT_INTERIOR_ACCENT_LIGHTING,
            Kind.MOTORIZED_BELT,
            Kind.NAVIGATION_REPETITION,
            Kind.NIGHT_VISION,
            Kind.PED_EM_BREAK_WARN_ACT,
            Kind.PRIVACY_MODE,
            Kind.PROXIMITY_WU,
            Kind.RKE_MEMORY_LINK_ENABLE,
            Kind.STEER_FEEL,
            Kind.STEER_DIRECT_LIGHTS,
            Kind.SVC_DELAY,
            Kind.SVC_GUIDELINES,
            Kind.THEFT_ALARM_NOTIFICATION,
            Kind.THIRD_ROW_POWER_LKT,
            Kind.TIRE_FILL_ALERT,
            Kind.TORQUE_UNIT,
            Kind.TRAIL_NAME,
            Kind.VIRTUAL_WALL,
            Kind.WIFI,
            Kind.AUDIO_REPETITION,
            Kind.EPB_MAINTENANCE_FDBK,
            Kind.ACTIVE_PARK_MODE,
            Kind.ACTIVE_PARK_PROX_CHIME,
            Kind.BACK_LIGHT_LEVEL,
            Kind.LIGHT_GREETING_LIGHTS_LEVEL,
            Kind.SAFETY_TRAFFIC_SIGN_INFORMATION,
            Kind.HEATED_SEAT_FL_STATUS,
            Kind.HEATED_SEAT_FR_STATUS,
            Kind.VENTED_SEAT_FL_STATUS,
            Kind.VENTED_SEAT_FR_STATUS,
            Kind.HEATED_STEERING_WHEEL_STATUS,
            Kind.E_SAVE,
            Kind.SETTING_ERR_POPUP,
            Kind.PASSIVE_ENTRY_SELECTION,

            Kind.SPAAK,
            Kind.PWRLEV,
            Kind.IPCPROGRAMMED,
            Kind.PARK_SENSE_SIGNAL_VIEW,
            Kind.TIME_AND_DATE,
            Kind.SELECTABLE_TIRE_FILL_ALERT,
            Kind.TSI_OFFSET_KPH,
            Kind.TSI_OFFSET_MPH,
            Kind.FOA_ALERT_TYPE,
            Kind.E_CHARGE_SOC_RANGE,
            Kind.YEAR1,
            Kind.YEAR2,
            Kind.YEAR3,
            Kind.YEAR4,
            Kind.MONTH1,
            Kind.MONTH2,
            Kind.DAY1,
            Kind.DAY2,
            Kind.HOUR1,
            Kind.HOUR2,
            Kind.MINUTE1,
            Kind.MINUTE2,
            Kind.STFA_FT_ALERT_PRESS,
            Kind.STFA_RR_ALERT_PRESS,

            Kind.TRAILER_LIGHT_CHECK,
            Kind.POWER_SIDE_STEP,
            Kind.STATIC_GRID,
            Kind.SUSP_FLASH_LIGHT_LOW,
            Kind.SUSP_SOUND_HORN_LOW,
            Kind.TRAILER_BRAKE_TYPE,
            Kind.TRAILER_NAME,
            Kind.TRAILER_NUMBER,
            Kind.REAR_GUIDANCE_LGT_WITH_CARGO_LGT,
            Kind.EPB_SERVICE_MODE,
            Kind.TURN_SIGNAL_VIEW,
            Kind.FUEL_SAVER_DISP,
            Kind.SUSP_DFLT_RIDE_HGHT,
            Kind.POWER_TAILGATE,
            Kind.REAR_GUIDANCE_LIGHT,

            Kind.AUX_ONE_TYPE,
            Kind.AUX_ONE_POWER_SOURCE,
            Kind.AUX_ONE_RECALL_LAST_STATE,
            Kind.AUX_TWO_TYPE,
            Kind.AUX_TWO_POWER_SOURCE,
            Kind.AUX_TWO_RECALL_LAST_STATE,
            Kind.AUX_THREE_TYPE,
            Kind.AUX_THREE_POWER_SOURCE,
            Kind.AUX_THREE_RECALL_LAST_STATE,
            Kind.AUX_FOUR_TYPE,
            Kind.AUX_FOUR_POWER_SOURCE,
            Kind.AUX_FOUR_RECALL_LAST_STATE,
            Kind.AUX_FIVE_TYPE,
            Kind.AUX_FIVE_POWER_SOURCE,
            Kind.AUX_FIVE_RECALL_LAST_STATE,
            Kind.AUX_SIX_TYPE,
            Kind.AUX_SIX_POWER_SOURCE,
            Kind.AUX_SIX_RECALL_LAST_STATE,
            Kind.BED_LOWERING_MODE,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface Kind {
        int SETTINGS_SNA = -1;
        int UNITS = 1;
        int UNITS_DISTANCE = 2;
        int UNITS_TEMPERATURE = 3;
        int UNITS_SPEED = 4;
        int UNITS_PRESSURE = 5;
        int UNITS_FUEL_CONSUMPTION = 7;
        int LIGHTS = 9;
        int LIGHT_CORNERING_LIGHTS = 10;
        int LIGHT_HEADLIGHT_SENSITIVITY = 11;
        int LIGHT_HEADLIGHT_OFF_DELAY = 12;
        int LIGHT_GREETING_LIGHTS = 13;
        int LIGHT_AUTO_DIM_HIGH_BEAMS = 14;
        int LIGHT_DAYTIME_RUNNING_LIGHTS = 15;
        int LIGHT_INTERIOR_AMBIENT_LIGHTING = 16;
        int LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH = 17;
        int LIGHT_HEADLIGHTS_WITH_WIPERS = 18;
        int LIGHT_HEADLIGHT_DIP = 20;
        int LIGHT_FLASH_LIGHTS_WITH_LOCK = 21;
        int MIRRORS = 24;
        int MIRROR_RAIN_SENSOR = 25;
        int MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE = 26;
        int DOORS_AND_LOCK = 29;
        int DOORS_SOUND_HORN_WITH_LOCK = 30;
        int DOORS_AUTO_UNLOCK_ON_EXIT = 31;
        int DOORS_AUTO_DOOR_LOCKS = 32;
        int DOORS_FLASH_LIGHTS_WITH_LOCK = 33;
        int DOORS_SOUND_HORN_WITH_REMOTE_START = 34;
        int DOORS_PASSIVE_ENTRY = 35;
        int DOORS_REMOTE_DOOR_UNLOCK = 36;
        int DOORS_POWER_LIFT_GATE_ALERT = 40;
        int DOORS_HANDS_FREE_POWER_LIFT_GATE = 43;
        int SUSPENSION_AUTO_ENTRY_OR_EXIT_SUSPENSION = 48;
        int SUSPENSION_DISPLAY_SUSPENSION_MESSAGES = 49;
        int SUSPENSION_TIRE_JACK_MODE = 51;
        int SUSPENSION_AUXILIARY_MODE = 52;
        int KEY_OFF_OPTIONS_WINDOWS_WITH_KEY_FOB = 62;
        int SAFETY_AND_ASSISTANCE = 67;
        int SAFETY_BLIND_SPOT_ALERT = 69;
        int SAFETY_LANE_SENSE_STRENGTH = 70;
        int SAFETY_LANE_SENSE_WARNING = 71;
        int SAFETY_CHIME_VOLUME = 72;
        int SAFETY_TRAFFIC_SIGN_ASSIST = 74;
        int SAFETY_TRAFFIC_SIGN_ASSIST_WARNING = 75;
        int SAFETY_NEW_SPEED_ZONE_INDICATION = 76;
        int SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT = 79;
        int SAFETY_PADDLE_SHIFTERS = 81;
        int SAFETY_HILL_START_ASSIST = 83;
        int FORWARD_COLLISION_WARNING = 97;
        int FORWARD_COLLISION_SENSITIVITY = 98;
        int LANGUAGE = 100;
        int DISPLAY_UNITS = 106;
        int READY_TO_DRIVE_POP_UP = 112;
        int CLOCK_AND_DATE = 123;
        int BRAKES = 142;
        int BRAKES_HOLD_N_GO = 143;
        int BRAKES_AUTO_PARK_BRAKE = 144;
        int RESET_RESTORE_APPS = 155;
        int RESET_RESTORE_SETTINGS_TO_DEFAULT = 156;
        int TIME_FORMAT_12_24 = 160;
        int SDW_SETTING = 161;
        int SDW_CHIME_VOLUME = 162;
        int DISPLAY_PHONE_REPETITION = 171;
        int RESET_TRIP_A = 174;
        int RESET_TRIP_B = 175;
        int RADIO_OFF_WITH_DOOR = 194;
        int PAM_ALERT_MODE = 210;
        int PAM_ALERT_FRONT_VOLUME = 211;
        int PAM_ALERT_REAR_VOLUME = 212;
        int CAMERA = 215;
        int DROWSY_DRIVER_ALERT = 226;
        int DOORS_SOUND_HORN_WITH_LOCK_UNLOCK = 229;
        int CAMERA_DYNAMIC_GRID = 230;
        int AUTO_ON_COMFORT = 290;
        int PROXI_COUNTRY_CODE = 914;
        int PROXI_MARKET_AREA = 933;

        int SAFETY_INTELLIGENT_SPEED_LIMITER = 1206;
        int TSR_ENABLE = 1311;
        int EPB_MAINTENANCE_MODE = 1312;
        int UNITS_EV_CONSUMPTION = 1313;
        int POWER_LEVEL = 1314;
        int PROFILE_NUMBER = 1315;
        int PROFILE_SAVE_RECALL = 1316;
        int ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT = 146;
        int ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH = 148;
        int MIRROR_AUTO_FOLD = 27;
        int DISPLAY_AUTOSHOW_OFF_ROAD = 1378;
        int BACKUP_CAMERA_DELAY = 1321;
        int CALL_ACTION = 1322;
        int CALL_REQUEST = 1323;
        int CLEAR_PERSONAL_DATA = 1324;
        int EASY_EXIT_D = 1325;
        int EC_MIRROR_STATUS = 1326;
        int KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY = 57;
        int FL_HS_TLM = 1328;
        int FL_VS_TLM = 1329;
        int FR_HS_TLM = 1330;
        int FR_VS_TLM = 1331;
        int FORWARD_CAMERA_GUIDELINES = 1332;
        int HP_UNITS = 1333;
        int HSW_TLM = 1334;
        int HWA_WHL_VIB = 233;
        int LIGHT_INTERIOR_ACCENT_LIGHTING = 1337;
        int MOTORIZED_BELT = 1338;
        int NAVIGATION_REPETITION = 1339;
        int NIGHT_VISION = 1340;
        int PED_EM_BREAK_WARN_ACT = 1341;
        int PRIVACY_MODE = 150;
        int PROXIMITY_WU = 1344;
        int RKE_MEMORY_LINK_ENABLE = 1347;
        int STEER_FEEL = 1348;
        int STEER_DIRECT_LIGHTS = 1349;
        int SVC_DELAY = 1350;
        int SVC_GUIDELINES = 1351;
        int THEFT_ALARM_NOTIFICATION = 1352;
        int THIRD_ROW_POWER_LKT = 1353;
        int TIRE_FILL_ALERT = 1354;
        int TORQUE_UNIT = 1355;
        int TRAIL_NAME = 1356;
        int VIRTUAL_WALL = 1358;
        int WIFI = 1359;
        int AUDIO_REPETITION = 1360;
        int EPB_MAINTENANCE_FDBK = 1370;

        int ACTIVE_PARK_MODE = 1371;
        int ACTIVE_PARK_PROX_CHIME = 1372;
        int BACK_LIGHT_LEVEL = 1373;
        int LIGHT_GREETING_LIGHTS_LEVEL = 1374;
        int TELEMATICSETUPACK = 1379;

        int E_CHARGE_SOC_RANGE = 1411;
        int SAFETY_TRAFFIC_SIGN_INFORMATION = 1418;
        int E_SAVE = 1419;

        int TSI_OFFSET_MPH = 1461;
        int TSI_OFFSET_KPH = 1462;
        int FOA_ALERT_TYPE = 1463;
        int SELECTABLE_TIRE_FILL_ALERT = 1464;
        int TIME_AND_DATE = 2604;

        int HEATED_SEAT_FL_STATUS = 2028;
        int HEATED_SEAT_FR_STATUS = 2029;
        int VENTED_SEAT_FL_STATUS = 2030;
        int VENTED_SEAT_FR_STATUS = 2031;
        int HEATED_STEERING_WHEEL_STATUS = 2032;
        int SETTING_ERR_POPUP = 2047;

        int PASSIVE_ENTRY_SELECTION = 2060;

        int SPAAK = 2066;
        int PWRLEV = 2067;
        int IPCPROGRAMMED = 2068;
        int PARK_SENSE_SIGNAL_VIEW = 2070;


        int TRAILER_LIGHT_CHECK = 1490;
        int POWER_SIDE_STEP = 82;
        int STATIC_GRID = 2103;
        int SUSP_FLASH_LIGHT_LOW = 47;
        int SUSP_SOUND_HORN_LOW = 46;
        int TRAILER_BRAKE_TYPE = 3010;
        int TRAILER_NAME = 3009;
        int TRAILER_NUMBER = 3008;
        int REAR_GUIDANCE_LGT_WITH_CARGO_LGT = 23;
        int EPB_SERVICE_MODE = 1546;
        int TURN_SIGNAL_VIEW = 2113;
        int FUEL_SAVER_DISP = 110;
        int SUSP_DFLT_RIDE_HGHT = 1489;
        int POWER_TAILGATE = 1547;
        int REAR_GUIDANCE_LIGHT = 2117;

        int AUX_ONE_TYPE = 1493;
        int AUX_ONE_POWER_SOURCE = 1494;
        int AUX_ONE_RECALL_LAST_STATE = 1495;

        int AUX_TWO_TYPE = 1497;
        int AUX_TWO_POWER_SOURCE = 1498;
        int AUX_TWO_RECALL_LAST_STATE = 1499;

        int AUX_THREE_TYPE = 1531;
        int AUX_THREE_POWER_SOURCE = 1532;
        int AUX_THREE_RECALL_LAST_STATE = 1533;

        int AUX_FOUR_TYPE = 1535;
        int AUX_FOUR_POWER_SOURCE = 1536;
        int AUX_FOUR_RECALL_LAST_STATE = 1537;

        int AUX_FIVE_TYPE = 1539;
        int AUX_FIVE_POWER_SOURCE = 1540;
        int AUX_FIVE_RECALL_LAST_STATE = 1541;

        int AUX_SIX_TYPE = 1543;
        int AUX_SIX_POWER_SOURCE = 1544;
        int AUX_SIX_RECALL_LAST_STATE = 1545;

        //Kind values to store only in mPropertyValue map
        int YEAR1 = 4000;
        int YEAR2 = 4001;
        int YEAR3 = 4002;
        int YEAR4 = 4003;
        int MONTH1 = 4004;
        int MONTH2 = 4005;
        int DAY1 = 4006;
        int DAY2 = 4007;
        int HOUR1 = 4008;
        int HOUR2 = 4009;
        int MINUTE1 = 4010;
        int MINUTE2 = 4011;
        int STFA_FT_ALERT_PRESS = 4012;
        int STFA_RR_ALERT_PRESS = 4013;

        int BED_LOWERING_MODE= 3096;


    }

    /**
     * All  unit constants will be added here.
     */

    @IntDef({
            Units.INVALID,
            Units.DISTANCE_MI,
            Units.DISTANCE_KM,
            Units.TEMPERATURE_CELSIUS,
            Units.TEMPERATURE_FAHRENHEIT,
            Units.PRESSURE_PSI,
            Units.PRESSURE_KPA,
            Units.PRESSURE_BAR,
            Units.FUEL_MPG_US,
            Units.FUEL_MPG_UK,
            Units.FUEL_LITRE_PER_HUNDRED_KM,
            Units.FUEL_KM_PER_LITRE,
            Units.KPH,
            Units.MPH,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface Units {

        int INVALID = -1;
        int DISTANCE_MI = 3;
        int DISTANCE_KM = 4;
        int TEMPERATURE_CELSIUS = 5;
        int TEMPERATURE_FAHRENHEIT = 6;
        int PRESSURE_PSI = 7;
        int PRESSURE_KPA = 8;
        int PRESSURE_BAR = 9;
        int FUEL_MPG_US = 10;
        int FUEL_MPG_UK = 11;
        int FUEL_LITRE_PER_HUNDRED_KM = 12;
        int FUEL_KM_PER_LITRE = 13;
        int KPH = 145;
        int MPH = 146;
    }


    /**
     * All Display Units unit constants will be added here.
     */
    @IntDef({
            DisplayUntisUnit.US,
            DisplayUntisUnit.METRIC,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface DisplayUntisUnit {

        int US = 113;
        int METRIC = 114;
        int IMPERIAL = 123;
        int STANDARD = 124;
        int CUSTOM = 125;
        int METRIC_A = 126;
        int METRIC_B = 129;
    }



    /**
     * Id for Language.
     */
    @IntDef({
            LanguageId.ITALIAN,
            LanguageId.DEUTSCH,
            LanguageId.ENGLISH,
            LanguageId.ESPANOL,
            LanguageId.FRANCAIS,
            LanguageId.PORTUGUES,
            LanguageId.POLISH,
            LanguageId.DUTCH,
            LanguageId.BRAZILIAN,
            LanguageId.TURKISH,
            LanguageId.MEXICAN,
            LanguageId.ENGLISH_US,
            LanguageId.CANADIAN,
            LanguageId.RUSSIAN,
            LanguageId.CHINESE,
            LanguageId.JAPANESE,
            LanguageId.KOREAN,
            LanguageId.ARABIC,
            LanguageId.CZECH,
            LanguageId.SLOVAKIAN,
            LanguageId.HUNGARIAN,
            LanguageId.HINDI
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface LanguageId {
        int ITALIAN = 1500;
        int DEUTSCH = 1501;
        int ENGLISH = 1502;
        int ESPANOL = 1503;
        int FRANCAIS = 1504;
        int PORTUGUES = 1505;
        int POLISH = 1506;
        int DUTCH = 1507;
        int BRAZILIAN = 1508;
        int TURKISH = 1509;
        int MEXICAN = 1510;
        int ENGLISH_US = 1511;
        int CANADIAN = 1512;
        int RUSSIAN = 1513;
        int CHINESE = 1514;
        int JAPANESE = 1515;
        int KOREAN = 1516;
        int ARABIC = 1517;
        int CZECH = 1518;
        int SLOVAKIAN = 1519;
        int HUNGARIAN = 1520;
        int HINDI = 1521;
    }


    /*
     * Id for Hour Mode.
     */
    @IntDef({
            HourModeId.HOUR_24,
            HourModeId.HOUR_12
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface HourModeId {
        int HOUR_24 = 1;
        int HOUR_12 = 0;
    }



    /**
     * Constants for RequestType.
     */
    @IntDef({

            RequestType.TELEMATIC_REQ_1,
            RequestType.TELEMATIC_REQ_2,
            RequestType.TELEMATIC_REQ_3,
            RequestType.TELEMATIC_REQ_4,
            RequestType.TELEMATIC_FD_1,


    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface RequestType {
        int TELEMATIC_REQ_1 = 1;
        int TELEMATIC_REQ_2 = 2;
        int TELEMATIC_REQ_3 = 3;
        int TELEMATIC_REQ_4 = 4;
        int TELEMATIC_FD_1 = 5;
    }


    /**
     * Constants for Ipc CpuCom Kind
     */
    @IntDef({
            IpcCpuComKindConstants.IPC_VEHICLE_SETTING_STATUS,
            IpcCpuComKindConstants.IPC_VEHICLE_SETTING2_STATUS,
            IpcCpuComKindConstants.IPC_VEHICLE_SETTING_STATUS_WL,
            IpcCpuComKindConstants.IPC_VEHICLE_SETTING3_STATUS,
            IpcCpuComKindConstants.IPC_VEHICLE_SETTING4_STATUS,
            IpcCpuComKindConstants.IPC_VEHICLE_SETTING2_STATUS_WL23,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface IpcCpuComKindConstants {
        int IPC_VEHICLE_SETTING_STATUS = 1;
        int IPC_VEHICLE_SETTING2_STATUS = 2;
        int IPC_VEHICLE_SETTING_STATUS_WL = 3;
        int IPC_VEHICLE_SETTING3_STATUS = 4;
        int IPC_VEHICLE_SETTING4_STATUS = 5;
        int IPC_VEHICLE_SETTING2_STATUS_WL23 = 6;

    }

    /**
     * Constants for setting1 index values
     */
    @IntDef({
            IpcVehicleSettingIndex.AMBIENT_LIGHTING,
            IpcVehicleSettingIndex.AUTO_HIGH_BEAMS,
            IpcVehicleSettingIndex.BSD_ENABLE,
            IpcVehicleSettingIndex.UNITS_FUEL_CONSUMPTION,
            IpcVehicleSettingIndex.LIGHT_CORNERING_LIGHTS,
            IpcVehicleSettingIndex.UNITS_DISTANCE,
            IpcVehicleSettingIndex.LIGHT_DAYTIME_RUNNING_LIGHTS,
            IpcVehicleSettingIndex.LIGHT_HEADLIGHT_SENSITIVITY,
            IpcVehicleSettingIndex.LIGHT_GREETING_LIGHTS,
            IpcVehicleSettingIndex.DOORS_PASSIVE_ENTRY,
            IpcVehicleSettingIndex.MIRROR_RAIN_SENSOR,
            IpcVehicleSettingIndex.DOORS_REMOTE_DOOR_UNLOCK,
            IpcVehicleSettingIndex.SDW_SETTING,
            IpcVehicleSettingIndex.SDW_CHIME_VOLUME,
            IpcVehicleSettingIndex.DOORS_SOUND_HORN_WITH_LOCK,
            IpcVehicleSettingIndex.DOORS_SOUND_HORN_WITH_REMOTE_START,
            IpcVehicleSettingIndex.SPEED_LOCK_DOOR_ENABLE,
            IpcVehicleSettingIndex.UNITS_TEMPERATURE,
            IpcVehicleSettingIndex.LANGUAGE,
            IpcVehicleSettingIndex.HOUR_MODE,
            IpcVehicleSettingIndex.PAM_ALERT_MODE,
            IpcVehicleSettingIndex.PAM_ALERT_FRONT_VOLUME,
            IpcVehicleSettingIndex.PAM_ALERT_REAR_VOLUME,
            IpcVehicleSettingIndex.PHONE_REPETITION,
            IpcVehicleSettingIndex.AUDIO_REPETITION,
            IpcVehicleSettingIndex.GREETING_LIGHTS_LEVEL,
            IpcVehicleSettingIndex.BRAKES_AUTO_PARK_BRAKE,
            IpcVehicleSettingIndex.NAVIGATION_REPETITION,
            IpcVehicleSettingIndex.TELEMATIC_SETUP_ACK,
            IpcVehicleSettingIndex.AUTO_FOLDING,
            IpcVehicleSettingIndex.DYNAMIC_GRID,
            IpcVehicleSettingIndex.NON_RECEPTION_SIGNAL
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface IpcVehicleSettingIndex {
        int AMBIENT_LIGHTING = 0;
        int AUTO_HIGH_BEAMS = 1;
        int BSD_ENABLE = 2;
        int UNITS_FUEL_CONSUMPTION = 3;
        int LIGHT_CORNERING_LIGHTS = 4;
        int UNITS_DISTANCE = 5;
        int LIGHT_DAYTIME_RUNNING_LIGHTS = 6;
        int LIGHT_HEADLIGHT_SENSITIVITY = 7;
        int LIGHT_GREETING_LIGHTS = 8;
        int DOORS_PASSIVE_ENTRY = 9;
        int MIRROR_RAIN_SENSOR = 10;
        int DOORS_REMOTE_DOOR_UNLOCK = 11;
        int SDW_SETTING = 12;
        int SDW_CHIME_VOLUME = 13;
        int DOORS_SOUND_HORN_WITH_LOCK = 14;
        int DOORS_SOUND_HORN_WITH_REMOTE_START = 15;
        int SPEED_LOCK_DOOR_ENABLE = 16;
        int UNITS_TEMPERATURE = 17;
        int LANGUAGE = 18;
        int HOUR_MODE = 19;
        int PAM_ALERT_MODE = 20;
        int PAM_ALERT_FRONT_VOLUME = 21;
        int PAM_ALERT_REAR_VOLUME = 22;
        int PHONE_REPETITION = 23;
        int AUDIO_REPETITION = 24;
        int GREETING_LIGHTS_LEVEL = 25;
        int BRAKES_AUTO_PARK_BRAKE = 26;
        int NAVIGATION_REPETITION = 27;
        int TELEMATIC_SETUP_ACK = 28;
        int AUTO_FOLDING = 29;
        int DYNAMIC_GRID = 30;
        int NON_RECEPTION_SIGNAL = 31;
    }

    /**
     * Constants for setting2 index values
     */
    @IntDef({
            IpcVehicleSettingIndex2.DOORS_AUTO_UNLOCK_ON_EXIT,
            IpcVehicleSettingIndex2.DOORS_FLASH_LIGHTS_WITH_LOCK,
            IpcVehicleSettingIndex2.LIGHT_HEADLIGHT_OFF_DELAY,
            IpcVehicleSettingIndex2.LDW_INTENSITY,
            IpcVehicleSettingIndex2.LDW_SENSIBILITY,
            IpcVehicleSettingIndex2.UNITS_PRESSURE,
            IpcVehicleSettingIndex2.EPB_MAINTENANCE_FDBK,
            IpcVehicleSettingIndex2.FSFCW_PLUS_SETTING,
            IpcVehicleSettingIndex2.FSFCW_PLUS_ACTIVATION_MODE,
            IpcVehicleSettingIndex2.REM_ST_NRM_ST_ENABLE,
            IpcVehicleSettingIndex2.TSR_ENABLE,
            IpcVehicleSettingIndex2.EPB_MAINTENANCE_MODE,
            IpcVehicleSettingIndex2.NON_RECEPTION_SINGNAL,
            IpcVehicleSettingIndex2.UNITS_EV_CONSUMPTION,
            IpcVehicleSettingIndex2.PERSONAL_PROFILE_ACK,
            IpcVehicleSettingIndex2.POWER_LEVEL,
            IpcVehicleSettingIndex2.BACKUP_CAM_DELAY,
            IpcVehicleSettingIndex2.E_SAVE,
            IpcVehicleSettingIndex2.PED_EM_BRK_WARN_ACT,
            IpcVehicleSettingIndex2.RKE_MEMORY_LINK_ENABLE,
            IpcVehicleSettingIndex2.HANDS_FREE_LIFT_GATE,
            IpcVehicleSettingIndex2.TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT,
            IpcVehicleSettingIndex2.RAIN_SENSOR_SENSIBILITY,
            IpcVehicleSettingIndex2.PASSIVE_ENTRY_SELECTION,

    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface IpcVehicleSettingIndex2 {
        int DOORS_AUTO_UNLOCK_ON_EXIT = 0;
        int DOORS_FLASH_LIGHTS_WITH_LOCK = 1;
        int LIGHT_HEADLIGHT_OFF_DELAY = 2;
        int LDW_INTENSITY = 3;
        int LDW_SENSIBILITY = 4;
        int UNITS_PRESSURE = 5;
        int EPB_MAINTENANCE_FDBK = 6;
        int FSFCW_PLUS_SETTING = 7;
        int FSFCW_PLUS_ACTIVATION_MODE = 8;
        int REM_ST_NRM_ST_ENABLE = 9;
        int TSR_ENABLE = 10;
        int EPB_MAINTENANCE_MODE = 11;
        int NON_RECEPTION_SINGNAL = 12;
        int UNITS_EV_CONSUMPTION = 13;
        int PERSONAL_PROFILE_ACK = 14;
        int POWER_LEVEL = 15;
        int BACKUP_CAM_DELAY = 16;
        int E_SAVE = 17;
        int PED_EM_BRK_WARN_ACT = 18;
        int RKE_MEMORY_LINK_ENABLE = 19;
        int HANDS_FREE_LIFT_GATE = 20;
        int TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT = 21;
        int RAIN_SENSOR_SENSIBILITY = 22;
        int PASSIVE_ENTRY_SELECTION = 23;
    }

    /**
     * Constants for IPC Receipt Value
     */
    @IntDef({
            IpcVehicleSettingWlIndex.ACT_LANE_MGT,
            IpcVehicleSettingWlIndex.ACT_LANE_MGT_STRENGTH,

            IpcVehicleSettingWlIndex.AMBIENT_LIGHT_ING_LEVEL,
            IpcVehicleSettingWlIndex.AUTO_FOLD_MIRR,
            IpcVehicleSettingWlIndex.AUTO_HIGH_BEAM_ENABLE,
            IpcVehicleSettingWlIndex.AUTO_PARK_BRAKE,
            IpcVehicleSettingWlIndex.AUTOSHOW_OFF_RD,
            IpcVehicleSettingWlIndex.AUTO_UNLOCK_DOOR_EXIT,

            IpcVehicleSettingWlIndex.BACKUP_CAM_DELAY,
            IpcVehicleSettingWlIndex.BSD_ENABLE,
            IpcVehicleSettingWlIndex.CONSUM_UNIT,
            IpcVehicleSettingWlIndex.CORNERING_ENABLE,
            IpcVehicleSettingWlIndex.DIST_UNIT,
            IpcVehicleSettingWlIndex.DRL_ENABLE,
            IpcVehicleSettingWlIndex.DROWSY_DRIVER_ALERT,
            IpcVehicleSettingWlIndex.DYNAMIC_GRID,
            IpcVehicleSettingWlIndex.EASY_EXIT_D,
            IpcVehicleSettingWlIndex.ENG_OFF_PWR_DELAY,
            IpcVehicleSettingWlIndex.EPB_MAINTENANCE_MODE,
            IpcVehicleSettingWlIndex.FLASH_LIGHT_W_LOCK,
            IpcVehicleSettingWlIndex.FSFCW_PLUS_ACTIVATION_MODE,
            IpcVehicleSettingWlIndex.FSFCW_PLUS_SETTING,
            IpcVehicleSettingWlIndex.FWRD_CAM_GUIDELINES,
            IpcVehicleSettingWlIndex.GREETING_LIGHTS_ENABLE,
            IpcVehicleSettingWlIndex.HANDSFREE_LIFTGATE,
            IpcVehicleSettingWlIndex.HEADLIGHT_DIP,
            IpcVehicleSettingWlIndex.HEADLIGHTS_OFF_DELAY,
            IpcVehicleSettingWlIndex.HEADLIGHT_WIPERS,
            IpcVehicleSettingWlIndex.HILL_START_ASSIST,
            IpcVehicleSettingWlIndex.HOUR_MODE,
            IpcVehicleSettingWlIndex.HP_UNIT,
            IpcVehicleSettingWlIndex.HIGHWAY_ASSIST_STEERING_WHEELVIBRATION,
            IpcVehicleSettingWlIndex.ILLUMINATED_APPROACH,
            IpcVehicleSettingWlIndex.ILLUMINATEDAPPROACH,
            IpcVehicleSettingWlIndex.INT_ACCENT_LGHT,
            IpcVehicleSettingWlIndex.IPCPROGRAMMED,
            IpcVehicleSettingWlIndex.LANGUAGESELECTION,
            IpcVehicleSettingWlIndex.LDW_INTENSITY,
            IpcVehicleSettingWlIndex.LDW_SENSIBILITY,
            IpcVehicleSettingWlIndex.MOTORIZED_BELT,
            IpcVehicleSettingWlIndex.NAVIGATION_REPETITION,
            IpcVehicleSettingWlIndex.NEW_SPD_ZONE_IND,
            IpcVehicleSettingWlIndex.NIGHT_VISION,
            IpcVehicleSettingWlIndex.PADDLE_SHIFTER,
            IpcVehicleSettingWlIndex.PAM_CHIME_VOLUME_FRONT,
            IpcVehicleSettingWlIndex.PAM_CHIME_VOLUME_REAR,
            IpcVehicleSettingWlIndex.PASSIVE_ENTRY,
            IpcVehicleSettingWlIndex.PED_EM_BRK_WARN_ACT,
            IpcVehicleSettingWlIndex.PHONE_REPETITION,
            IpcVehicleSettingWlIndex.PL_GALERT,
            IpcVehicleSettingWlIndex.PROXIMITY_WU,
            IpcVehicleSettingWlIndex.RAINSENSOR_LEVEL,
            IpcVehicleSettingWlIndex.RDY_TO_DRIVE,
            IpcVehicleSettingWlIndex.REAR_BRK_ASST,
            IpcVehicleSettingWlIndex.REMOTE_DOOR_UNLOCK,
            IpcVehicleSettingWlIndex.REM_STN_RML_ST_ENBL,
            IpcVehicleSettingWlIndex.RKE_MEMORYLINK_ENABLE,
            IpcVehicleSettingWlIndex.SDW,
            IpcVehicleSettingWlIndex.SOUND_HORN_LOCK,
            IpcVehicleSettingWlIndex.SOUND_HORN_REMOTE_START,
            IpcVehicleSettingWlIndex.SPEED_UNIT,
            IpcVehicleSettingWlIndex.SPEED_LOCK_DOOR_ENABLE,
            IpcVehicleSettingWlIndex.STEER_DIRECT_LGHTS,
            IpcVehicleSettingWlIndex.STEER_FEEL,
            IpcVehicleSettingWlIndex.SUSP_AUTO_ENT_EXT,
            IpcVehicleSettingWlIndex.SUSP_AUX_MODE,
            IpcVehicleSettingWlIndex.SUSP_DISP_MESSAGE,
            IpcVehicleSettingWlIndex.SUSP_TIRE_JACK,
            IpcVehicleSettingWlIndex.SVC_DELAY,
            IpcVehicleSettingWlIndex.SVC_GUIDELINES,
            IpcVehicleSettingWlIndex.TELEMATICSETUPACK,
            IpcVehicleSettingWlIndex.TEMP_UNIT,
            IpcVehicleSettingWlIndex.THIRD_ROW_PWR_LKT,
            IpcVehicleSettingWlIndex.TILT_MIRR_REV,
            IpcVehicleSettingWlIndex.TIRE_FILL_ALERT,
            IpcVehicleSettingWlIndex.TORQUE_UNIT,
            IpcVehicleSettingWlIndex.TRAFFIC_SIGN_INFO,
            IpcVehicleSettingWlIndex.TRAFFIC_SIGN_WARN,
            IpcVehicleSettingWlIndex.TYREPRESS_UNIT,
            IpcVehicleSettingWlIndex.VIRTUAL_WALL,
            IpcVehicleSettingWlIndex.WINDOWS_WITH_FOB,
            IpcVehicleSettingWlIndex.ECHARGE_SOC,
            IpcVehicleSettingWlIndex.ESAVE,
            IpcVehicleSettingWlIndex.PWRLEV,
            IpcVehicleSettingWlIndex.SPAAK,
            IpcVehicleSettingWlIndex.ACTIVE_PARK_MODE,
            IpcVehicleSettingWlIndex.ACTIVE_PARK_PROX_CHIME,
            IpcVehicleSettingWlIndex.POWER_SIDE_STEP,
            IpcVehicleSettingWlIndex.STATIC_GRID,
            IpcVehicleSettingWlIndex.SUSP_FLSH_LGHT_LOW,
            IpcVehicleSettingWlIndex.SUSP_SOUND_HRN_LOW,
            IpcVehicleSettingWlIndex.TRAILER_BRK_TYPE,
            IpcVehicleSettingWlIndex.TRAILER_NAME,
            IpcVehicleSettingWlIndex.TRAILER_NUM,
            IpcVehicleSettingWlIndex.TRAILER_DETECTION_BLIND_SPOT,

    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface IpcVehicleSettingWlIndex {
        int ACT_LANE_MGT = 0;
        int ACT_LANE_MGT_STRENGTH = 1;

        int AMBIENT_LIGHT_ING_LEVEL = 4;
        int AUTO_FOLD_MIRR = 5;
        int AUTO_HIGH_BEAM_ENABLE = 6;
        int AUTO_PARK_BRAKE = 7;
        int AUTOSHOW_OFF_RD = 8;
        int AUTO_UNLOCK_DOOR_EXIT = 9;

        int BACKUP_CAM_DELAY = 11;
        int BSD_ENABLE = 12;
        int CONSUM_UNIT = 13;
        int CORNERING_ENABLE = 14;
        int DIST_UNIT = 15;
        int DRL_ENABLE = 16;
        int DROWSY_DRIVER_ALERT = 17;
        int DYNAMIC_GRID = 18;
        int EASY_EXIT_D = 19;
        int ENG_OFF_PWR_DELAY = 20;
        int EPB_MAINTENANCE_MODE = 21;
        int FLASH_LIGHT_W_LOCK = 22;
        int FSFCW_PLUS_ACTIVATION_MODE = 23;
        int FSFCW_PLUS_SETTING = 24;
        int FWRD_CAM_GUIDELINES = 25;
        int GREETING_LIGHTS_ENABLE = 26;
        int HANDSFREE_LIFTGATE = 27;
        int HEADLIGHT_DIP = 28;
        int HEADLIGHTS_OFF_DELAY = 29;
        int HEADLIGHT_WIPERS = 30;
        int HILL_START_ASSIST = 31;
        int HOUR_MODE = 32;
        int HP_UNIT = 33;
        int HIGHWAY_ASSIST_STEERING_WHEELVIBRATION = 34;
        int ILLUMINATED_APPROACH = 35;
        int ILLUMINATEDAPPROACH = 36;
        int INT_ACCENT_LGHT = 37;
        int IPCPROGRAMMED = 38;
        int LANGUAGESELECTION = 39;
        int LDW_INTENSITY = 40;
        int LDW_SENSIBILITY = 41;
        int MOTORIZED_BELT = 42;
        int NAVIGATION_REPETITION = 43;
        int NEW_SPD_ZONE_IND = 44;
        int NIGHT_VISION = 45;
        int PADDLE_SHIFTER = 46;
        int PAM_CHIME_VOLUME_FRONT = 47;
        int PAM_CHIME_VOLUME_REAR = 48;
        int PASSIVE_ENTRY = 49;
        int PED_EM_BRK_WARN_ACT = 50;
        int PHONE_REPETITION = 51;
        int PL_GALERT = 52;
        int PROXIMITY_WU = 53;
        int RAINSENSOR_LEVEL = 54;
        int RDY_TO_DRIVE = 55;
        int REAR_BRK_ASST = 56;
        int REMOTE_DOOR_UNLOCK = 57;
        int REM_STN_RML_ST_ENBL = 58;
        int RKE_MEMORYLINK_ENABLE = 59;
        int SDW = 60;
        int SOUND_HORN_LOCK = 61;
        int SOUND_HORN_REMOTE_START = 62;
        int SPEED_UNIT = 63;
        int SPEED_LOCK_DOOR_ENABLE = 64;
        int STEER_DIRECT_LGHTS = 65;
        int STEER_FEEL = 66;
        int SUSP_AUTO_ENT_EXT = 67;
        int SUSP_AUX_MODE = 68;
        int SUSP_DISP_MESSAGE = 69;
        int SUSP_TIRE_JACK = 70;
        int SVC_DELAY = 71;
        int SVC_GUIDELINES = 72;
        int TELEMATICSETUPACK = 73;
        int TEMP_UNIT = 74;
        int THIRD_ROW_PWR_LKT = 75;
        int TILT_MIRR_REV = 76;
        int TIRE_FILL_ALERT = 77;
        int TORQUE_UNIT = 78;
        int TRAFFIC_SIGN_INFO = 79;
        int TRAFFIC_SIGN_WARN = 80;
        int TYREPRESS_UNIT = 81;
        int VIRTUAL_WALL = 82;
        int WINDOWS_WITH_FOB = 83;
        int ECHARGE_SOC = 84;
        int ESAVE = 85;
        int PWRLEV = 86;
        int SPAAK = 87;
        int ACTIVE_PARK_MODE = 88;
        int ACTIVE_PARK_PROX_CHIME = 89;
        int POWER_SIDE_STEP = 90;
        int STATIC_GRID = 91;
        int SUSP_FLSH_LGHT_LOW = 92;
        int SUSP_SOUND_HRN_LOW = 93;
        int TRAILER_BRK_TYPE = 94;
        int TRAILER_NAME = 95;
        int TRAILER_NUM = 96;
        int TRAILER_DETECTION_BLIND_SPOT = 97;
    }



    /**
     * Constants for IPC Receipt Value
     */
    @IntDef({
            IpcReceiptValue.RECEIPT,
            IpcReceiptValue.NOT_RECEIPT,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface IpcReceiptValue {

        int RECEIPT = 0;
        int NOT_RECEIPT = 1;
    }


    public @interface VehiclePwrNotifyConstants {
        int APP_START = 0;
        int APP_RESTART = 1;
        int APP_STOP = 2;
        int APP_RESUME = 4;
    }

    /**
     * @brief Info code for Phone Browser call status.
     */
    @IntDef({
            DisplayInfoFocus.ROW1,
            DisplayInfoFocus.ROW2,
            DisplayInfoFocus.ROW3,
            DisplayInfoFocus.ROW4,
            DisplayInfoFocus.ROW5,
            DisplayInfoFocus.ROW6,
            DisplayInfoFocus.ROW7,
            DisplayInfoFocus.ROW8,
            DisplayInfoFocus.ROW9,
            DisplayInfoFocus.ROW10
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface DisplayInfoFocus {
        int ROW1 = 0;
        int ROW2 = 1;
        int ROW3 = 2;
        int ROW4 = 3;
        int ROW5 = 4;
        int ROW6 = 5;
        int ROW7 = 6;
        int ROW8 = 7;
        int ROW9 = 8;
        int ROW10 = 9;
    }

    /**
     * @brief Info code for Phone Browser call status.
     */
    @IntDef({
            DisplayInfoList.LAST_CALL,
            DisplayInfoList.FAVOURITE,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface DisplayInfoList {
        int LAST_CALL = 2;
        int FAVOURITE = 4;
    }

    /**
     * @brief Info code for Phone Browser call status.
     */
    @IntDef({
            SelectedPhoneId.ZERO,
            SelectedPhoneId.ONE,
            SelectedPhoneId.TWO,
            SelectedPhoneId.THREE,
            SelectedPhoneId.FOUR,
            SelectedPhoneId.FIVE,
            SelectedPhoneId.SIX,
            SelectedPhoneId.SEVEN
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SelectedPhoneId {
        int ZERO = 0;
        int ONE = 1;
        int TWO = 2;
        int THREE = 3;
        int FOUR = 4;
        int FIVE = 5;
        int SIX = 6;
        int SEVEN = 7;
    }

    /**
     * @brief Info code for Phone Browser call status.
     */
    @IntDef({
            DisplayInfoStatusOk.NOT_ACTIVE,
            DisplayInfoStatusOk.ACTIVE,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface DisplayInfoStatusOk {
        int NOT_ACTIVE = 0;
        int ACTIVE = 1;
    }

    /**
     * Constants for Comfort Seat Feature Values
     */
    @IntDef({
            ComfortSeatFeatureValues.FLHSTLM,
            ComfortSeatFeatureValues.FLVSTLM,
            ComfortSeatFeatureValues.FRHSTLM,
            ComfortSeatFeatureValues.FRVSTLM,
            ComfortSeatFeatureValues.HSWTLM,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface ComfortSeatFeatureValues {
        int FLHSTLM = 0;
        int FLVSTLM = 1;
        int FRHSTLM = 2;
        int FRVSTLM = 3;
        int HSWTLM = 4;

    }

    /**
     * Constants for Personal Account data Values
     */
    @IntDef({
            PersonalAccData.PROFILE_NUMBER,
            PersonalAccData.PROFILE_SAVE_RECALL,
            PersonalAccData.CLEAR_PERSONAL_DATA,
            PersonalAccData.RETSORE_DEFAULT_SETTING,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface PersonalAccData {
        int PROFILE_NUMBER = 0;
        int PROFILE_SAVE_RECALL = 1;
        int CLEAR_PERSONAL_DATA = 2;
        int RETSORE_DEFAULT_SETTING = 3;


    }


    /**
     * Constants for setting3 index values
     */
    @IntDef({
            IpcVehicleSettingIndex3.DOORS_SOUND_HORN_WITH_LOCK_UNLOCK,
            IpcVehicleSettingIndex3.UNITS_SPEED,
            IpcVehicleSettingIndex3.DROWSY_DRIVER_ALERT,
            IpcVehicleSettingIndex3.AUTO_HOLD,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface IpcVehicleSettingIndex3 {
        int DOORS_SOUND_HORN_WITH_LOCK_UNLOCK = 0;
        int UNITS_SPEED = 1;
        int DROWSY_DRIVER_ALERT = 2;
        int AUTO_HOLD = 3;
        int ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT = 4;
        int ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH = 5;
        int DROWSY_DRIVER_ALERT_1 = 6;
        int HWA_WHL_VIB = 7;
        int SVC_DELAY = 8;
        int SVC_GUIDELINES = 9;
        int SAFETY_TRAFFIC_SIGN_INFORMATION = 10;
    }


    /**
     * Constants for IPC Receipt Value
     */
    @IntDef({
            TelematicAck.NO_ACK_REQUIRED,
            TelematicAck.ACK_KO,
            TelematicAck.ACK_OK,
            TelematicAck.DEFAULT,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface TelematicAck {

        int NO_ACK_REQUIRED = 0;
        int ACK_KO = 1;
        int ACK_OK = 3;
        int DEFAULT = (byte) 0xFF;
    }

    /*
     * Id for Settings4 data position.
     */
    @IntDef({
            Settings4DataPosition.TRAFFIC_SIGN_WARN,
            Settings4DataPosition.SIGN_CAPTURE_MODE,
            Settings4DataPosition.NEW_SPEED_ZONE,
            Settings4DataPosition.E_CHARGE_SOC_RANGE,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface Settings4DataPosition {
        int TRAFFIC_SIGN_WARN = 0;
        int SIGN_CAPTURE_MODE = 1;
        int NEW_SPEED_ZONE = 2;
        int E_CHARGE_SOC_RANGE = 3;
    }


    /**
     * Constants for Request result
     */
    @IntDef({
            IpcRequestResult.INVALID,
            IpcRequestResult.INITIAL_UPDATE,
            IpcRequestResult.UI_UPDATE,
            IpcRequestResult.SUCCESS,
            IpcRequestResult.FAILURE,
            IpcRequestResult.REJECTION,

    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface IpcRequestResult {
        int INVALID = -1;
        int INITIAL_UPDATE = 1;
        int UI_UPDATE = 2;
        int SUCCESS = 3;
        int FAILURE = 4;
        int REJECTION = 5;

    }

    /**
     * Constants for setting2 index values for DT25 of TELEMATIC_FD_1
     */
    @IntDef({
            DT25Telematics.YEAR1,
            DT25Telematics.YEAR2,
            DT25Telematics.YEAR3,
            DT25Telematics.YEAR4,
            DT25Telematics.MONTH1,
            DT25Telematics.MONTH2,
            DT25Telematics.DAY1,
            DT25Telematics.DAY2,
            DT25Telematics.HOUR1,
            DT25Telematics.HOUR2,
            DT25Telematics.MINUTE1,
            DT25Telematics.MINUTE2,

    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface DT25Telematics {
        int YEAR1 = 0;
        int YEAR2 = 1;
        int YEAR3 = 2;
        int YEAR4 = 3;
        int MONTH1 = 4;
        int MONTH2 = 5;
        int DAY1 = 6;
        int DAY2 = 7;
        int HOUR1 = 8;
        int HOUR2 = 9;
        int MINUTE1 = 10;
        int MINUTE2 = 11;
    }

    /**
     * Constants for setting2 index values for DT25
     */
    @IntDef({
            IpcVehicleSettingWL23Index.FOA_ALERT_TYPE,
            IpcVehicleSettingWL23Index.PARKSENSESIGNALVIEW,
            IpcVehicleSettingWL23Index.TSI_OFFSET_KPH,
            IpcVehicleSettingWL23Index.TSI_OFFSET_MPH,
            IpcVehicleSettingWL23Index.TRAILER_LIGHT_CHECK,
            IpcVehicleSettingWL23Index.AUX1_PWRMD,
            IpcVehicleSettingWL23Index.AUX2_PWRMD,
            IpcVehicleSettingWL23Index.AUX3_PWRMD,
            IpcVehicleSettingWL23Index.AUX4_PWRMD,
            IpcVehicleSettingWL23Index.AUX5_PWRMD,
            IpcVehicleSettingWL23Index.AUX6_PWRMD,
            IpcVehicleSettingWL23Index.AUX1_TYPE,
            IpcVehicleSettingWL23Index.AUX2_TYPE,
            IpcVehicleSettingWL23Index.AUX3_TYPE,
            IpcVehicleSettingWL23Index.AUX4_TYPE,
            IpcVehicleSettingWL23Index.AUX5_TYPE,
            IpcVehicleSettingWL23Index.AUX6_TYPE,
            IpcVehicleSettingWL23Index.AUX1_HLENBL,
            IpcVehicleSettingWL23Index.AUX2_HLENBL,
            IpcVehicleSettingWL23Index.AUX3_HLENBL,
            IpcVehicleSettingWL23Index.AUX4_HLENBL,
            IpcVehicleSettingWL23Index.AUX5_HLENBL,
            IpcVehicleSettingWL23Index.AUX6_HLENBL,
            IpcVehicleSettingWL23Index.REAR_G_LGT_WITH_CARGO_LIGHTS,
            IpcVehicleSettingWL23Index.EPB_SERVICE_MODE,
            IpcVehicleSettingWL23Index.TURNSIGNALVIEW,
            IpcVehicleSettingWL23Index.FUEL_SAVER_DISPLAY,
            IpcVehicleSettingWL23Index.DEFAULT_RIDE_HEIGHT,
            IpcVehicleSettingWL23Index.POWER_TALIGATE_ENABLE,
            IpcVehicleSettingWL23Index.REAR_GUIDANCE_LIGHT_STATUS,
            IpcVehicleSettingWL23Index.BED_LOWERING_MODE


    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface IpcVehicleSettingWL23Index {
        int FOA_ALERT_TYPE = 0;
        int PARKSENSESIGNALVIEW = 1;
        int TSI_OFFSET_KPH = 2;
        int TSI_OFFSET_MPH = 3;
        int TRAILER_LIGHT_CHECK = 4;
        int AUX1_PWRMD = 5;
        int AUX2_PWRMD = 6;
        int AUX3_PWRMD = 7;
        int AUX4_PWRMD = 8;
        int AUX5_PWRMD = 9;
        int AUX6_PWRMD = 10;
        int AUX1_TYPE = 11;
        int AUX2_TYPE = 12;
        int AUX3_TYPE = 13;
        int AUX4_TYPE = 14;
        int AUX5_TYPE = 15;
        int AUX6_TYPE = 16;
        int AUX1_HLENBL = 17;
        int AUX2_HLENBL = 18;
        int AUX3_HLENBL = 19;
        int AUX4_HLENBL = 20;
        int AUX5_HLENBL = 21;
        int AUX6_HLENBL = 22;
        int REAR_G_LGT_WITH_CARGO_LIGHTS = 23;
        int EPB_SERVICE_MODE = 24;
        int TURNSIGNALVIEW = 25;
        int FUEL_SAVER_DISPLAY = 26;
        int DEFAULT_RIDE_HEIGHT = 27;
        int POWER_TALIGATE_ENABLE = 28;
        int REAR_GUIDANCE_LIGHT_STATUS = 29;

        int BED_LOWERING_MODE = 30;
    }

}
