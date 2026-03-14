/**
 * @file      CompassCpuCommands.java
 * @brief     This class contains the list of CPU Commands and Sub Commands.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Mounika
 */

package com.mitsubishielectric.ahu.appservice.compassservice.data.cpucom;

/**
 * @brief This class contains the list of CPU Commands and Sub Commands.
 */
public class CompassCpuCommands {

    /**
     * Constant which store the compass vcpu response command value.
     */
    public static final int CMD_COMP = 0xB3;

    /**
     * Constant which store the compass vcpu response sub-command value.
     */
    public static final int SUBCMD_REQ = 0x03;

    /**
     * Constant which store the status notification sub-command value.
     */
    public static final int SUBCMD_STATUS_NOTIFICATION = 0x83;

    /**
     * Constant which store the Ignition command value.
     */
    public static final int CMD_IGN = 0x85;

    /**
     * Constant which store the Ignition status request sub-command value.
     */
    public static final int SUBCMD_IGN_STATUS_REQ = 0x00;

    /**
     * Constant which store the Ignition status notification ub-command value.
     */
    public static final int SUBCMD_IGN_STATUS_NOTIFICATION = 0x80;


    /**
     * @brief Default Constructor
     */
    private CompassCpuCommands() {
    }
}
