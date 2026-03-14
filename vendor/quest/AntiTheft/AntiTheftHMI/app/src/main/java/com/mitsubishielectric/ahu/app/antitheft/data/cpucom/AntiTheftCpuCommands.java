/**
 * @file      AntiTheftCpuCommands.java
 * @brief     This class contains the list of CPU Commands and Sub Commands.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Praveen
 */

package com.mitsubishielectric.ahu.app.antitheft.data.cpucom;

/**
 * @brief This class contains the list of CPU Commands and Sub Commands.
 */
public final class AntiTheftCpuCommands {

    public static final int CMD_ANTI = 0x61;
    public static final int SUBCMD_REQ = 0x00;
    public static final int SUBCMD_STATUS_NOTIFICATION = 0x80;
    public static final int SUBCMD_MANUALCODE_NOTIFICATION = 0x81;

    /**
     * @brief Default Constructor
     */
    private AntiTheftCpuCommands() {
    }
}
