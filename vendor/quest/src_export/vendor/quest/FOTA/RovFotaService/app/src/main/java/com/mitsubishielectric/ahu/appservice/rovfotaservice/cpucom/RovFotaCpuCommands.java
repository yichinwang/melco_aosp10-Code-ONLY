/**
 * @file RovFotaCpuCommands.java
 * @brief This class contains the list of CPU Commands and Sub Commands.
 * @copyright COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Ebin Joy
 */

package com.mitsubishielectric.ahu.appservice.rovfotaservice.cpucom;

/**
 * @brief This class contains the list of CPU Commands and Sub Commands.
 */
public final class RovFotaCpuCommands {

    /**
     * Constant for the command ROV Fota
     */
    public static final int CMD_ROV_UPDATE_STATUS_REQUEST = 0x41;

    /**
     * Constant for the sub command for checkin ROV update is available
     */
    public static final int SUBCMD_ROV_UPDATE_STATUS_REQUEST = 0x01;

    /**
     * Constant for the sub command  ROV update status notification request result
     */
    public static final int SUBCMD_ROV_FOTA_UPDATE_STATUS_NOTIFICATION_REQUEST_RESULT = 0x81;

    /**
     * Constant for the sub command  ROV install action update notification
     */
    public static final int SUBCMD_ROV_UPDATE_INSTALL_ACCEPTANCE_ACTION_NOTIFICATION = 0x02;

    /**
     * Constant for the sub command  ROV schedule install action update notification
     */
    public static final int SUBCMD_ROV_UPDATE_SCHEDULE_INSTALL_ACTION_NOTIFICATION = 0x03;


    /**
     * Constant for the Door status command ROV Fota
     */
    public static final int CMD_DOOR_STATUS_REQUEST = 0xF9;

    /**
     * Constant for the sub command  door status request
     */
    public static final int SUBCMD_DOOR_STATUS_REQUEST = 0x0C;

    /**
     * Constant for the sub command  door status notification
     */
    public static final int SUBCMD_DOOR_STATUS_NOTIFICATION = 0x8C;


    /**
     * Constant for the tbm status command ROV Fota
     */
    public static final int CMD_TBM_STATUS_REQUEST = 0x40;

    /**
     * Constant for the sub command  tbm status request
     */
    public static final int SUBCMD_TBM_STATUS_REQUEST = 0x01;

    /**
     * Constant for the sub command  tbm schedule
     */
    public static final int SUBCMD_TBM_STATUS_SCHEDULE_FD_2_NOTIFICATION = 0x82;

    /**
     * @brief Default Constructor
     */
    private RovFotaCpuCommands() {
        //Empty Constructor
    }
}
