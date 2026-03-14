/**
 * @file      VCpuCommands.java
 * @brief     This class contains the list of CPU Commands and Sub Commands.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom;

/**
 * @brief This class contains the list of CPU Commands and Sub Commands.
 */
public final class VCpuCommands {

    /**
     * Constant for the command Navigation Function.
     */
    public static final int CMD_NAVIGATION_FUNC = 0xB3;

    /**
     * Constant for the sub command Telematic navigation request
     */
    public static final int SUBCMD_TELEMATICS_NAVIGATION_REQ = 0x80;

    /**
     * Constant for the sub command Telematic navigation info notification
     */
    public static final int SUBCMD_TELEMATICS_NAVIGATION_INFO_NOT = 0x84;

    /**
     * Constant for the sub command Telematic navigation info request
     */
    public static final int SUBCMD_TELEMATICS_NAVIGATION_INFO_REQ = 0x85;

    /**
     * Constant for the sub command for comfort enable act request
     */
    public static final int SUBCMD_COMFORT_ENABLE_REQ = 0x01;

    /**
     * Constant for the sub command for comfort enable act request
     */
    public static final int SUBCMD_COMFORT_ENABLE_NOTIFICATION = 0x81;

    /**
     * Constant for the sub command for telimatic navigation request for vehicle lien G.Cherokee
     */
    public static final int SUBCMD_TELEMATICS_NAVIGATION_REQ_CHEROKEE = 0x82;

    /**
     * Constant for the command Telematic info message request.
     */
    public static final int CMD_TELEMATICS_MESSAGE = 0x64;

    /**
     * Constant for the sub command Telematic info message request.
     */
    public static final int SUBCMD_CMD_TELEMATICS_MESSAGE_REQ = 0x01;

    /**
     * Constant for the sub command display info request.
     */
    public static final int SUBCMD_CMD_DISPLAY_INFO_REQ = 0x05;

    /**
     * Constant for the sub command Telematic info message request.
     */
    public static final int SUBCMD_CMD_TELEMATICS_MESSAGE_REQ_FOR_CHEROKEE = 0x83;

    /**
     * Constant for the sub command Telematic info message request.
     */
    public static final int SUBCMD_CMD_TELEMATICS_INFO_CODE_REQ = 0x82;

    /**
     * Constant for the sub command Telematic info message response.
     */
    public static final int SUBCMD_CMD_TELEMATICS_MESSAGE_RES = 0x81;

    /**
     * Constant for the sub command Telematic info message notification.
     */
    public static final int SUBCMD_CMD_PHONE_DETAILS_MESSAGE_NOTIFICATION = 0x85;

    /**
     * Constant for the sub command Display info message response.
     */
    public static final int SUBCMD_CMD_TELEMATIC_RESPONSE_FOR_MX = 0x86;

    /**
     * Constant for the sub command Display info message response.
     */
    public static final int SUBCMD_CMD_TBT_RESPONSE = 0x86;

    /**
     * Constant for the sub command Telematic info message request.
     */
    public static final int SUBCMD_CMD_TELEMATICS_CLUSTER_BUTTON = 0x87;

    /**
     * Constant for the sub command Telematic info message request.
     */
    public static final int SUBCMD_CMD_TELEMATICS_PHONE_POPUP_SETTING = 0x89;

    /**
     * Constant for the sub command Telematic call status message request.
     */
    public static final int SUBCMD_CMD_TELEMATICS_CALL_STATUS = 0x8A;


    /**
     * Constant for the sub command  bh_bcm1 status getting notification.
     */
    public static final int CMD_BH_BCM1_STATUS_NOTIFICATION = 0x85;

    /**
     * Constant for the sub command  bh_bcm2 status getting notification.
     */
    public static final int CMD_BH_BCM2_STATUS_NOTIFICATION = 0x85;

    /**
     * Constant for the sub command  bh_bcm1 status request.
     */
    public static final int SUBCMD_BH_BCM1_STATUS_REQUEST = 0x00;

    /**
     * Constant for the sub command  bh_bcm1 status getting notification.
     */
    public static final int SUBCMD_BH_BCM1_STATUS_NOTIFICATION = 0x80;

    /**
     * Constant for the sub command  bh_bcm2 request getting notification.
     */
    public static final int SUBCMD_BH_BCM2_REQUEST_NOTIFICATION = 0x08;

    /**
     * Constant for the sub command  bh_bcm2 status getting notification.
     */
    public static final int SUBCMD_BH_BCM2_STATUS_NOTIFICATION = 0x88;

    /**
     * Constant for the sub command ignition status request.
     */
    public static final int SUBCMD_IGN_STATUS_REQUEST_CHEROKEE = 0x18;

    /**
     * Constant for the sub command  ignition status getting notification for navigation request.
     */
    public static final int SUBCMD_IGN_STATUS_NOTIFICATION_NAVIGATION = 0x98;

    /**
     * Constant for the sub command Telematic info message request.
     */
    public static final int SUBCMD_CMD_PHONE_DETAILS_MESSAGE_REQUEST = 0x84;

    /**
     * Constant for the sub command Telematic info message notification.
     */
    public static final int SUBCMD_CMD_META_DATA_INFO_NOTIFICATION = 0x88;

    /**
     * Constant for the command Telematics request.
     */
    public static final int CMD_TELEMATICS_REQUEST = 0xB5;

    /**
     * Constant for the sub command Telematic setting request
     */
    public static final int SUBCMD_TELEMATICS_SETTING_REQ = 0x00;

    /**
     * Constant for the sub command Telematic setting request
     */
    public static final int SUBCMD_TELEMATICS_SETTING2_REQ = 0x01;


    /**
     * Constant for the sub command  ipc setting2 status getting request
     */
    public static final int SUB_CMD_IPC_SETTING2_STATUS_GETTING_REQ = 0x03;

    /**
     * Constant for the sub command  ipc vehicle status getting request
     */
    public static final int SUBCMD_IPC_VEHICLE_STATUS_GETTING_REQ = 0x02;

    /**
     * Constant for the command Telematics request.
     */
    public static final int SUBCMD_TELEMATICS_SETTING_REQ_WL = 0x27;

    /**
     * Constant for the sub command  ipc vehicle setting status notification.
     */
    public static final int SUBCMD_IPC_VEHICLE_SETTING_STATUS_NOTIFICATION = 0x81;

    /**
     * Constant for the sub command  ipc vehicle setting2 status notification
     */
    public static final int SUBCMD_IPC_VEHICLE_SETTING2_STATUS_NOTIFICATION = 0x83;

    /**
     * Constant for the sub command  ipc vehicle setting status notification for WL .
     */
    public static final int SUBCMD_IPC_VEHICLE_SETTING_STATUS_NOTIFICATION_WL = 0xA7;

    /**
     * Constant for the command Telematics request.
     */
    public static final int SUBCMD_TELEMATIC_FD_1 = 0xE0;

    /**
     * Constant for the sub command  Ipc vehicle setting3 status notification
     */
    public static final int SUB_CMD_IPC_VEHICLE_SETTING3_STATUS_GETTING_REQ = 0x12;

    /**
     * Constant for the sub command  telematic vehicle setting3 status request
     */
    public static final int SUB_CMD_TELEMATIC_VEHICLE_SETTING3_REQ = 0x11;

    /**
     * Constant for the sub command  ipc vehicle setting3 status notification
     */
    public static final int SUBCMD_IPC_VEHICLE_SETTING3_STATUS_NOTIFICATION = 0x91;

    /**
     * Constant for the sub command  telematic vehicle setting4 status request
     */
    public static final int SUB_CMD_TELEMATIC_VEHICLE_SETTING4_REQ = 0x25;

    /**
     * Constant for the sub command  Ipc vehicle setting4 status notification
     */
    public static final int SUB_CMD_IPC_VEHICLE_SETTING4_STATUS_NOTIFICATION = 0xA0;

    /**
     * Constant for the sub command  Ipc vehicle setting4 status notification
     */
    public static final int SUB_CMD_IPC_VEHICLE_SETTING4_STATUS_GETTING_REQ = 0x26;

    /**
     * Constant for the sub command  Ipc vehicle setting2 status notification DT25
     */
    public static final int SUB_CMD_IPC_VEHICLE_SETTING2_STATUS_NOTIFICATION_DT25 = 0xD5;


    /**
     * Constant for the sub command  IPC vehicle setting 2 status getting request for DT25.
     */
    public static final int SUB_CMD_IPC_SETTING2_STATUS_GETTING_REQ_DT25 = 0x55;


    /**
     * Member variable for keeping the instance of MediaAudioManager
     */
    private static VCpuCommands sCpuCommands;

    /**
     * @brief Default Constructor
     */
    private VCpuCommands() {

    }

    /**
     * @brief Method to return object for singleton class
     * @return Class object
     */
    public static VCpuCommands getInstance() {
        synchronized (VCpuCommands.class) {
            if (sCpuCommands == null) {
                sCpuCommands = new VCpuCommands();
            }
        }
        return sCpuCommands;
    }


}
