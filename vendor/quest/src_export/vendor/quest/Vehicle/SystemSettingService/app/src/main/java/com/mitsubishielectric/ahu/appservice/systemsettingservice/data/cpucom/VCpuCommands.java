/**
 * @file      VCpuCommands.java
 * @brief     This class contains the list of CPU Commands and Sub Commands.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Jayadev
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cpucom;

/**
 * @brief This class contains the list of CPU Commands and Sub Commands.
 */
public final class VCpuCommands {

    /**
     * Constant for the command VFunc Personal Settings.
     */
    public static final int CMD_VFUNC = 0xB5;

    /**
     * Constant for the command system settings
     */
    public static final int CMD_SYSTEM_SETTING = 0x85;

    /**
     * Constant for the command vehicle info
     */
    public static final int CMD_VEHICLE_INFO = 0xF9;

    /**
     * Constant for the command time and date
     */
    public static final int CMD_TIME_DATE = 0xA2;

    /**
     * Constant for the VFunc Service settings
     */
    public static final int CMD_VFUNC_SERVICE = 0x97;


    /**
     * Constant for the VFunc Service settings
     */
    public static final int CMD_VFUNC_THEME = 0x97;

    /**
     * Constant for the sub command Telematic vehicle setting request
     */
    public static final int SUBCMD_THEME_VEHICLE_SETTING_REQ = 0x06;

    /**
     * Constant for the sub command Telematic vehicle setting request
     */
    public static final int SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ = 0x00;

    /**
     * Constant for the sub command Telematic vehicle setting response
     */
    public static final int SUBCMD_TELEMATIC_SETUP_RESPONSE = 0x82;

    /**
     * Constant for the sub command  ipc vehicle setting status notification
     */
    public static final int SUBCMD_IPC_VEHICLE_SETTING_STATUS_NOTIFICATION = 0x81;

    /**
     * Constant for the sub command  ipc vehicle setting status getting request
     */
    public static final int SUBCMD_IPC_VEHICLE_SETTING_STATUS_GETTING_REQ = 0x02;

    /**
     * Constant for the sub command Telematic vehicle setting response
     */
    public static final int SUBCMD_TELEMATICS_SETUP_RESPONSE = 0x82;

    /**
     * Constant for the sub command Telematic vehicle setting request
     */
    public static final int SUBCMD_TELEMATICS_VEHICLE_SETTING2_REQ = 0x01;

    /**
     * Constant for the sub command  ipc vehicle setting2 status notification
     */
    public static final int SUBCMD_IPC_VEHICLE_SETTING2_STATUS_NOTIFICATION = 0x83;

    /**
     * Constant for the sub command  bh_bcm1 status getting request
     */
    public static final int SUBCMD_BH_BCM1_STATUS_GETTING_REQ = 0x07;

    /**
     * Constant for the sub command  bh_bcm1 status getting notification
     */
    public static final int SUBCMD_BH_BCM1_STATUS_NOTIFICATION = 0x87;

    /**
     * Constant for the sub command  bh_bcm2 status getting request
     */
    public static final int SUBCMD_BH_BCM2_STATUS_GETTING_REQ = 0x08;

    /**
     * Constant for the sub command  bh_bcm2 status getting notification
     */
    public static final int SUBCMD_BH_BCM2_STATUS_NOTIFICATION = 0x88;
    /**
     * Constant for the sub command  ipc vehicle setting2 status getting request
     */
    public static final int SUB_CMD_IPC_VEHICLE_SETTING2_STATUS_GETTING_REQ = 0x03;

    /**
     * Constant for the sub command Trip A status change request
     */
    public static final int SUBCMD_TRIP_A_STATUS_CHANGE_REQUEST = 0x04;

    /**
     * Constant for the sub command Trip A status change notification
     */
    public static final int SUBCMD_TRIP_A_STATUS_CHANGE_NOTIFICATION = 0x84;

    /**
     * Constant for the sub command Trip A reset response
     */
    public static final int SUBCMD_TRIP_A_RESET_RESPONSE = 0x85;

    /**
     * Constant for the sub command Trip B status change request
     */
    public static final int SUBCMD_TRIP_B_STATUS_CHANGE_REQUEST = 0x06;

    /**
     * Constant for the sub command Trip B status change notification
     */
    public static final int SUBCMD_TRIP_B_STATUS_CHANGE_NOTIFICATION = 0x86;

    /**
     * Constant for the sub command Trip B reset response
     */
    public static final int SUBCMD_TRIP_B_RESET_RESPONSE = 0x87;

    /**
     * Constant for the sub command Trip A_B status change request
     */
    public static final int SUBCMD_TRIP_A_B_STATUS_CHANGE_REQUEST = 0x08;

    /**
     * Constant for the sub command Trip A_B status change notification
     */
    public static final int SUBCMD_TRIP_A_B_STATUS_CHANGE_NOTIFICATION = 0x88;

    /**
     * Constant for the sub command Trip outside RTC get request
     */
    public static final int SUBCMD_OUTSIDE_RTC_GET_REQUEST = 0x00;

    /**
     * Constant for the sub command outside RTC get response notification
     */
    public static final int SUBCMD_OUTSIDE_RTC_GET_RESPONSE = 0x80;

    /**
     * Constant for the sub command outside RTC set request
     */
    public static final int SUBCMD_OUTSIDE_RTC_SET_REQUEST = 0x01;

    /**
     * Constant for the sub command Outside RTC Set Response notification
     */
    public static final int SUBCMD_OUTSIDE_RTC_SET_RESPONSE = 0x82;

    /**
     * Constant for the sub command Telematic date time status change notification
     */
    public static final int SUBCMD_TELEMATIC_TIME_DATE_NOTIFICATION = 0x83;

    /**
     * Constant for the sub command Telematic fd1 notification
     */
    public static final int SUBCMD_TELEMATIC_FD1_NOTIFICATION = 0x84;

    /**
     * Constant for the sub command PNet Time & Date notification
     */
    public static final int SUBCMD_PNET_TIME_DATE_NOTIFICATION = 0x85;

    /**
     * Constant for the sub command Date time status change notification
     */
    public static final int SUBCMD_DATE_TIME_STATUS_NOTIFICATION = 0x89;

    /**
     * Constant for the sub command Display mode get request
     */
    public static final int SUBCMD_DISPLAY_MODE_GET_REQUEST = 0x13;

    /**
     * Constant for the sub command Display mode get response
     */
    public static final int SUBCMD_DISPLAY_MODE_GET_RESPONSE = 0x93;

    /**
     * Constant for the sub command Display mode set request
     */
    public static final int SUBCMD_DISPLAY_MODE_SET_REQUEST = 0x14;

    /**
     * Constant for the sub command Display mode set request
     */
    public static final int SUBCMD_MANUAL_DISPLAY_BRIGHTNESS_SET_REQUEST = 0x15;

    /**
     * Constant for the sub command Interaction Status Request
     */
    public static final int SUBCMD_INTERACTION_STATUS_REQUEST = 0x00;

    /**
     * Constant for the sub command Interaction Status Change Notification
     */
    public static final int SUBCMD_INTERACTION_STATUS_CHANGE_NOTIFICATION = 0x80;

    /**
     * Constant for the sub command Main Status Change Notification
     */
    public static final int SUBCMD_MAIN_STATUS_CHANGE_NOTIFICATION = 0x8F;

    /**
     * Constant for the command Interaction Status Request
     */
    public static final int CMD_INTERACTION_STATUS = 0x85;

    /**
     * Constant for the sub command day night get request
     */
    public static final int SUBCMD_DAY_NIGHT_MODE_GET_REQUEST = 0x05;

    /**
     * Constant for the sub command day night mode Change Notification
     */
    public static final int SUBCMD_DAY_NIGHT_MODE_CHANGE_NOTIFICATION = 0x85;

    /**
     * Constant for the sub command ipc time request
     */
    public static final int SUBCMD_IPC_TIME_REQUEST = 0x09;

    /**
     * Constant for the sub command battery reset get request
     */
    public static final int SUBCMD_BATTERY_RESET_REQUEST = 0x00;

    /**
     * Constant for the sub command  battery reset reply
     */
    public static final int SUBCMD_BATTERY_RESET_REPLY = 0x80;

    /**
     * Constant for the sub command  ipc vehicle setting status notification for WL .
     */
    public static final int SUBCMD_IPC_VEHICLE_SETTING_STATUS_NOTIFICATION_WL = 0xA7;

    /*
     * Constant for the command Telematic Service Setup
     */
    public static final int CMD_TELEMATIC_SERVICE_SETUP = 0x97;

    /**
     * Constant for the sub command  Service Setup request .
     */
    public static final int CMD_TELEMATIC_SERVICE_SETUP_REQUEST = 0x04;

    /**
     * Constant for the sub command  Service Setup Notification .
     */
    public static final int CMD_TELEMATIC_SERVICE_SETUP_NOTIFICATION = 0x84;

    /**
     * Constant for the sub command TBM Reset Notification .
     */
    public static final int CMD_TBM_RESET_NOTIFICATION = 0xA8;

    /**
     * Constant for the sub command IPC Date and time status notification for Compass
     */
    public static final int SUBCMD_COMPASS_IPC_DATE_TIME_NOTIFICATION = 0x19;

    /**
     * Constant for the Status Tbm request Command
     */
    public static final int CMD_STATUS_TBM_REQUEST = 0x40;

    /**
     * Constant for the Status Tbm request Sub Command
     */
    public static final int SUBCMD_STATUS_TBM_REQUEST = 0x01;

    /**
     * Constant for the Status Tbm request Sub Command
     */
    public static final int SUBCMD_STATUS_TBM_RESPONSE = 0x81;

    /**
     * Constant for the Status Tbm request Sub Command
     */
    public static final int SUBCMD_STATUS_TBM_RESPONSE_WL = 0x82;

    /**
     * Constant for the sub command CBC_I4 status getting request
     */
    public static final int SUBCMD_CBC_I4_STATUS_GETTING_REQUEST = 0x30;

    /**
     * Constant for the sub command CBC_I4 status Notification
     */
    public static final int SUBCMD_CBC_I4_STATUS_NOTIFICATION = 0xB0;
    /**
     * Constant for the sub command GW_C_I3 status notification
     */
    public static final int SUBCMD_GW_C_I3_STATUS_NOTIFICATION = 0xBB;

    /**
     * Constant for the sub command cfg rq setting status request
     */
    public static final int SUB_CMD_CFG_RQ_SETTING_REQ = 0x30;


    /**
     * Constant for the sub command GW_C_I2 status getting request.
     */
    public static final int SUB_CMD_GW_C_I2_GETTING_REQUEST = 0x3A;

    /**
     * Constant for the sub command GW_C_I2 Status Notification
     */
    public static final int SUB_CMD_GW_C_I2_STATUS_NOTIFICATION = 0xBA;

    /**
     * Constant for the sub command PTS_CHIME_STAT_STATUS_NOTIFICATION
     */
    public static final int SUB_CMD_PTS_CHIME_STAT_STATUS_NOTIFICATION = 0xC8;

    /**
     * Constant for the sub command SUB_CMD_PTS_CHIME_STAT_GETTING_REQUEST
     */
    public static final int SUB_CMD_PTS_CHIME_STAT_GETTING_REQUEST = 0x48;

    /**
     * Constant for the sub command GW_LIN_C_I5_STATUS getting request
     */
    public static final int SUBCMD_GW_LIN_C_I2_STATUS_GETTING_REQUEST = 0x3D;

    /**
     * Constant for the sub command GW_LIN_C_I5_STATUS notification
     */
    public static final int SUBCMD_GW_LIN_C_I2_STATUS_NOTIFICATION = 0xBD;

    /**
     *  * Constant for the sub command MarketArea notification request
     */
    public static final int SUBCMD_SWC_MARKET_CHANGE_NOTIFICATION = 0x9f;
}
