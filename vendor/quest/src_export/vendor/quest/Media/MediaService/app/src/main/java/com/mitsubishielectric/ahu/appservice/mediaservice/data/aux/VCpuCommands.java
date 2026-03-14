/**
 * @file            VCpuCommands.java
 * @brief           This class contains the list of CPU Commands and Sub Commands.
 * @copyright       COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *                  ALL RIGHTS RESERVED
 * @author          Abdul Haleem A
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.aux;

public class VCpuCommands {

    /**
     * Constant for the command AUX Personal Settings.
     */
    public static final int CMD_AUX = 0x95;

    /**
     * Constant for the sub command AUX detection info request.
     */
    public static final int SUBCMD_AUX_DETECTION_INFO_REQ = 0x1D;

    /**
     * Constant for the sub command AUX detection info response.
     */
    public static final int SUBCMD_AUX_DETECTION_INFO_RESPONSE = 0x9D;

    /**
     * Constant for the sub command AUX detection info notification.
     */
    public static final int SUBCMD_AUX_DETECTION_INFO_NOTIFICATION = 0x9C;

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
