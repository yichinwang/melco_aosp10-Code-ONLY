/**
 * @file        CpuCommandConstants.java
 * @brief       This class contains the list of CPU Commands and Sub Commands.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Jayadev
 */

package com.mitsubishielectric.ahu.app.dealermode.data.constant;

/**
 * @brief This class contains the list of CPU Commands and Sub Commands.
 */
public final class CpuCommandConstants {

    /**
     * Constant for the command Dealer Mode.
     */
    public static final int CMD_DEALER_MODE = 0xD3;

    /**
     * Constant for the sub command Dealer Mode request
     */
    public static final int SUBCMD_DEALER_MODE_REQ = 0x01;

    /**
     * Constant for the sub command Dealer Mode response
     */
    public static final int SUBCMD_DEALER_MODE_RESPONSE = 0x81;

    /**
     * Constant for the command system settings
     */
    public static final int CMD_SYSTEM_SETTING = 0x85;

    /**
     * Constant for the sub command  bh_bcm1 status getting request
     */
    public static final int SUBCMD_BH_BCM1_STATUS_GETTING_REQ = 0x07;

    /**
     * Constant for the sub command  bh_bcm1 status getting notification
     */
    public static final int SUBCMD_BH_BCM1_STATUS_NOTIFICATION = 0x87;

    /**
     * Constant for the sub command  bh_bcm1 status getting request
     */
    public static final int SUBCMD_IGN_STATUS_GETTING_REQ = 0x00;

    /**
     * Constant for the sub command  bh_bcm1 status getting notification
     */
    public static final int SUBCMD_IGN_STATUS_NOTIFICATION = 0x80;


    /**
     * @brief Default Constructor
     */
    private CpuCommandConstants() {
        //Empty Constructor
    }
}
