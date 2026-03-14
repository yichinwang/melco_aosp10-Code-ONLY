/**
 * @file      TbmFotaCpuCommands.java
 * @brief     This class contains the list of CPU Commands and Sub Commands.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Sreejith S
 */

package com.mitsubishielectric.ahu.appservice.tbmfotaservice.cpucom;

/**
 * @brief This class contains the list of CPU Commands and Sub Commands.
 */
public final class TbmFotaCpuCommands {


    /**
     * Constant for the command TBM Fota
     */
    public static final int CMD_TBM_UPDATE_STATUS_REQUEST = 0x40;

    /**
     * Constant for the sub command for checkin TBM update is available
     */
    public static final int SUBCMD_TBM_UPDATE_STATUS_REQUEST = 0x07;


    /**
     * Constant for the sub command  TBM update status request result
     */
    public static final int SUBCMD_TBM_FOTA_UPDATE_STATUS_REQUEST_RESULT = 0x87;

    /**
     * Constant for the sub command  TBM action update notification
     */
    public static final int SUBCMD_TBM_FOTA_ACTION_UPDATE_NOTIFICATION = 0x08;

    /**
     * @brief Default Constructor
     */
    private TbmFotaCpuCommands() {
        //Empty Constructor
    }
}
