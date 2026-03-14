/**
 * @file            VCpuCommands.java
 * @brief           This class contains the list of CPU Commands and Sub Commands.
 * @copyright       COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *                  ALL RIGHTS RESERVED
 * @author          Althaf Ahammed
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data;

public class VCpuCommands {

    /**
     * Constant for the command Radio.
     */
    public static final int CMD_RADIO = 0x95;

    /**
     * Constant for the sub command CAN mute getting request.
     */
    public static final int SUBCMD_CAN_MUTE_GET_REQ = 0x12;


    /**
     * Constant for the sub command CAN mute getting response.
     */
    public static final int SUBCMD_CAN_MUTE_GET_RESPONSE = 0x92;


    /**
     * Constant for the sub command CAN mute change notification.
     */
    public static final int SUBCMD_CAN_MUTE_CHANGE_NOTIFICATION = 0x93;


    /**
     * @brief private constructor for restricting other classes from creating object of this class
     */
    private VCpuCommands() {
    }
}