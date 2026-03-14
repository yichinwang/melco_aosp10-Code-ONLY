/**
 * @file      TbmFotaCpuCommands.java
 * @brief     This class contains the list of CPU Commands and Sub Commands.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Jeena Paulson
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.cansignal.cpucom;

/**
 * @brief This class contains the list of CPU Commands and Sub Commands.
 */
public final class CanSignalCpuCommands {

    /**
     * Constant for the command to VCPU
     */
    public static final int CMD_CAN_UPDATE_STATUS_REQUEST = 0x85;

    /**
     * Constant for the sub command  to VCPU
     */
    public static final int SUBCMD_CAN_UPDATE_REQUEST = 0x9A;

    /**
     * @brief Default Constructor
     */
    private CanSignalCpuCommands() {
        //Empty Constructor
    }
}
