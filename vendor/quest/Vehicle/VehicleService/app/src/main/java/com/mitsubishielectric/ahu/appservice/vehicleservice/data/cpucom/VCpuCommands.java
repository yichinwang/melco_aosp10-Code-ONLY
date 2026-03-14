/**
 * @file      VCpuCommands.java
 * @brief     This class contains the list of CPU Commands and Sub Commands.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Jayadev
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom;

/**
 * @brief This class contains the list of CPU Commands and Sub Commands.
 */
public final class VCpuCommands {

    /**
     * Constant for the command VFunc Personal Settings.
     */
    public static final int CMD_VFUNC = 0xB5;

    /**
     * Constant for the command VFunc Info Settings.
     */
    public static final int CMD_VEHICLE_INFO_FUNC = 0xF9;

    /**
     * Constant for the command system settings
     */
    public static final int CMD_SYSTEM_SETTING = 0x85;

    /**
     * Constant for the command BSM A1 settings
     */
    public static final int CMD_BSM_A1_SETTING = 0xB5;

    /**
     * Constant for the command CBC_CFG1 settings
     */
    public static final int CMD_CBC_CFG1_SETTING = 0xB5;

    /**
     * Constant for the command CBC_I1 settings
     */
    public static final int CMD_CBC_I1_SETTING = 0xB5;

    /**
     * Constant for the command CBC_I1 settings
     */
    public static final int CMD_CBC_I6_SETTING = 0xB5;

    /**
     * Constant for the command CSWM_A1 settings
     */
    public static final int CMD_CSWM_A1_SETTING = 0xB5;

    /**
     * Constant for the command BATTERY_RESET
     */
    public static final int CMD_BATTERY_RESET = 0xB5;

    /**
     * Constant for the command BATTERY RESET REQUEST
     */
    public static final int SUB_CMD_BATTERY_RESET_REQUEST = 0x4F;

    /**
     * Constant for the command BATTERY RESETRESPONSE
     */
    public static final int SUB_CMD_BATTERY_RESET_RESPONSE = 0xCF;

    /**
     * Constant for the sub command  battery reset
     */
    public static final int BATTERY_RESET = 0x01;

    /**
     * Constant for the sub command  battery not reset
     */
    public static final int BATTERY_NOT_RESET = 0x00;

    /**
     * Constant for the command CBC vehicle setting
     */
    public static final int CMD_CBC_VEHICLE_SETTING = 0xB5;

    /**
     * Constant for the command CBC vehicle setting status getting request
     */
    public static final int SUBCMD_CBC_VEHICLE_GETTING_REQUEST = 0x4E;

    /**
     * Constant for the command CBC vehicle setting status notification
     */
    public static final int SUBCMD_CBC_VEHICLE_STATUS_NOTIFICATION = 0xCE;

    /**
     * Constant for the command DCM_D_MSG settings
     */
    public static final int CMD_DCM_D_MSG_SETTING = 0xB5;

    /**
     * Constant for the command AMB_TEMP_DISP settings
     */
    public static final int CMD_AMB_TEMP_DISP_SETTING = 0xB5;

    /**
     * Constant for the command TGW_A1 settings
     */
    public static final int CMD_TGW_A1_SETTING = 0xB5;

    /**
     * Constant for the command FSM_A1 settings
     */
    public static final int CMD_FSM_A1_SETTING = 0xB5;

    /**
     * Constant for the command FSM_A1 response
     */
    public static final int SUBCMD_FSM_A1_RESPONSE = 0xCA;

    /**
     * Constant for the command FSM_A1 request
     */
    public static final int SUBCMD_FSM_A1_REQ = 0x4A;

    /**
     * Constant for the command time and date
     */
    public static final int CMD_TIME_DATE = 0xA2;

    /**
     * Constant for the sub command Trip outside RTC get request
     */
    public static final int SUBCMD_OUTSIDE_RTC_GET_REQUEST = 0x00;

    /**
     * Constant for the sub command outside RTC get response notification
     */
    public static final int SUBCMD_OUTSIDE_RTC_GET_RESPONSE = 0x80;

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
     * Constant for the sub command vehicle speed info
     */
    public static final int SUBCMD_VEHICLE_SPEED_NOTIFICATION = 0x80;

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
     * Constant for the sub command BSM_A1 getting request
     */
    public static final int SUBCMD_BSM_A1_GETTING_REQ = 0x34;

    /**
     * Constant for the sub command TGW_A1 getting request
     */
    public static final int SUBCMD_TGW_A1_GETTING_REQ = 0x31;

    /**
     * Constant for the sub command BSM_A1 status notification
     */
    public static final int SUBCMD_BSM_A1_STATUS_NOTIFICATION = 0xB4;

    /**
     * Constant for the sub command AMB_TEMP_DISP status notification
     */
    public static final int SUBCMD_AMB_TEMP_DISP_STATUS_NOTIFICATION = 0xC3;


    /**
     * Constant for the sub command CBC_CFG1 getting request
     */
    public static final int SUBCMD_CBC_CFG1_GETTING_REQ = 0x35;

    /**
     * Constant for the sub command CBC_I1 getting request
     */
    public static final int SUBCMD_CBC_I1_GETTING_REQ = 0x36;

    /**
     * Constant for the sub command CBC_I1 getting request
     */
    public static final int SUBCMD_CBC_I6_GETTING_REQ = 0x56;

    /**
     * Constant for the sub command CSWM_A1 getting request
     */
    public static final int SUBCMD_CSWM_A1_GETTING_REQ = 0x37;

    /**
     * Constant for the sub command DCM_D_MSG getting request
     */
    public static final int SUBCMD_DCM_D_MSG_GETTING_REQ = 0x38;

    /**
     * Constant for the sub command AMB_TEMP_DISP getting request
     */
    public static final int SUBCMD_AMB_TEMP_DISP_GETTING_REQ = 0x43;

    /**
     * Constant for the sub command CBC_CFG1 status notification
     */
    public static final int SUBCMD_CBC_CFG1_STATUS_NOTIFICATION = 0xB5;

    /**
     * Constant for the sub command CBC_I1 status notification
     */
    public static final int SUBCMD_CBC_I1_STATUS_NOTIFICATION = 0xB6;

    /**
     * Constant for the sub command CBC_I6 status notification
     */
    public static final int SUBCMD_CBC_I6_STATUS_NOTIFICATION = 0xD6;

    /**
     * Constant for the sub command CSWM_A1 status notification
     */
    public static final int SUBCMD_CSWM_A1_STATUS_NOTIFICATION = 0xB7;

    /**
     * Constant for the sub command DCM_D_MSG status notification
     */
    public static final int SUBCMD_DCM_D_MSG_STATUS_NOTIFICATION = 0xB8;

    /**
     * Constant for the sub command  ipc vehicle setting2 status getting request
     */
    public static final int SUB_CMD_IPC_VEHICLE_SETTING2_STATUS_GETTING_REQ = 0x03;

    /**
     * Constant for the sub command  telematic vehicle setting3 status request
     */
    public static final int SUB_CMD_TELEMATIC_VEHICLE_SETTING3_REQ = 0x11;

    /**
     * Constant for the sub command  telematic vehicle setting4 status request
     */
    public static final int SUB_CMD_TELEMATIC_VEHICLE_SETTING4_REQ = 0x25;

    /**
     * Constant for the sub command  Ipc vehicle setting3 status getting request
     */
    public static final int SUB_CMD_IPC_VEHICLE_SETTING3_STATUS_GETTING_REQ = 0x12;

    /**
     * Constant for the sub command  Ipc vehicle setting4 status getting request
     */
    public static final int SUB_CMD_IPC_VEHICLE_SETTING4_STATUS_GETTING_REQ = 0x26;

    /**
     * Constant for the sub command  Ipc vehicle setting3 status notification
     */
    public static final int SUB_CMD_IPC_VEHICLE_SETTING3_STATUS_NOTIFICATION = 0x91;

    /**
     * Constant for the sub command  Ipc vehicle setting4 status notification
     */
    public static final int SUB_CMD_IPC_VEHICLE_SETTING4_STATUS_NOTIFICATION = 0xA0;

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
     * Constant for the sub command Trip B status change notification
     */
    public static final int SUBCMD_CHRYSLER_FUEL_STATUS_CHANGE_NOTIFICATION = 0x10;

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
     * Constant for the sub command  Fuel status change notification
     */
    public static final int SUBCMD_FUEL_STATUS_CHANGE_NOTIFICATION = 000;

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

    /*
     * Constant for the command Interaction Status Request
     */
    public static final int CMD_INTERACTION_STATUS = 0x85;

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
     * Constant for the sub command Climate set request
     */
    public static final int SUBCMD_TELEMATICS_CLIMATE_SETTING_REQ = 0x13;

    /**
     * Constant for the sub command radio b7 set request
     */
    public static final int SUBCMD_TELEMATICS_RADIO_B7_SETTING_REQ = 0x18;

    /**
     * Constant for the sub command Climate1 Status Notification
     */
    public static final int SUBCMD_TELEMATICS_CLIMATE1_STATUS_NOTIFICATION = 0x92;

    /**
     * Constant for the sub command Climate2 Status Notification
     */
    public static final int SUBCMD_TELEMATICS_CLIMATE2_STATUS_NOTIFICATION = 0x93;

    /**
     * Constant for the sub command Climate3 Status Notification
     */
    public static final int SUBCMD_TELEMATICS_CLIMATE3_STATUS_NOTIFICATION = 0x94;

    /**
     * Constant for the sub command Climate8 Status Notification
     */
    public static final int SUBCMD_TELEMATICS_CLIMATE8_STATUS_NOTIFICATION = 0x95;

    /**
     * Constant for the sub command Bcm Fd10 status get request
     */
    public static final int SUBCMD_BCM_FD10_GET_REQUEST = 0x19;

    /**
     * Constant for the sub command Bcm Fd10 status notification
     */
    public static final int SUBCMD_BCM_FD10_STATUS_NOTIFICATION = 0x96;

    /**
     * Constant for the sub command Climate1 Status Get Request
     */
    public static final int SUBCMD_CLIMATE1_STATUS_GET_REQUEST = 0x14;

    /**
     * Constant for the sub command Climate2 Status Get Request
     */
    public static final int SUBCMD_CLIMATE2_STATUS_GET_REQUEST = 0x15;

    /**
     * Constant for the sub command Climate3 Status Get Request
     */
    public static final int SUBCMD_CLIMATE3_STATUS_GET_REQUEST = 0x16;

    /**
     * Constant for the sub command Climate8 Status Get Request
     */
    public static final int SUBCMD_CLIMATE8_STATUS_GET_REQUEST = 0x17;

    /**
     * Constant for the sub command Status CSWM Status Get Request
     */
    public static final int STATUS_CSWM_GETTING_REQUEST = 0x1C;

    /**
     * Constant for the sub command Status CSWM Status Notification
     */
    public static final int STATUS_CSWM_STATUS_NOTIFICATION = 0x99;

    /**
     * Constant for the sub command bcm_fd10 status getting request
     */
    public static final int SUBCMD_BCM_FD10_STATUS_GETTING_REQ = 0x19;

    /**
     * Constant for the sub command status ccan3 status getting request
     */
    public static final int SUBCMD_STATUS_CCAN3_STATUS_GETTING_REQ = 0x1A;

    /**
     * Constant for the sub command status ccan3 status notification.
     */
    public static final int SUBCMD_STATUS_CCAN3_STATUS_NOTIFICATION = 0x97;

    /**
     * Constant for the sub command bybrid_powertrain1 status getting request
     */
    public static final int SUBCMD_HYBRID_POWERTRAIN1_STATUS_GETTING_REQ = 0x1B;

    /**
     * Constant for the sub command bybrid_powertrain1 status notification.
     */
    public static final int SUBCMD_HYBRID_POWERTRAIN1_STATUS_NOTIFICATION = 0x98;

    /**
     * Constant for the sub command Body Control 3 Status Get Request
     */
    public static final int SUBCMD_BODY_CNTRL3_STATUS_GET_REQUEST = 0x1D;

    /**
     * Constant for the sub command Body Control 3 Status Notification
     */
    public static final int SUBCMD_TELEMATICS_BODY_CNTRL3_STATUS_NOTIFICATION = 0x9A;

    /**
     * Constant for the sub command Telematic FD1 setting status request
     */
    public static final int SUB_CMD_TELEMATIC_FD1_SETTING_REQ = 0x2B;

    /**
     * Constant for the sub command Radio S8 setting status request
     */
    public static final int SUB_CMD_RADIO_B8_SETTING_REQ = 0x24;

    /**
     * Constant for the sub command cfg rq setting status request
     */
    public static final int SUB_CMD_CFG_RQ_SETTING_REQ = 0x30;

    /**
     * Constant for the sub command Radio A4 setting status request
     */
    public static final int SUB_CMD_RADIO_A4_SETTING_REQ = 0x2F;

    /**
     * Constant for the sub command GW_B 1 Status Notification
     */
    public static final int SUB_CMD_GW_B_1_STATUS_NOTIFICATION = 0x9F;

    /**
     * Constant for the sub command GW_B 1 Status Notification
     */
    public static final int SUB_CMD_GW_B_4_STATUS_NOTIFICATION = 0x9E;

    /**
     * Constant for the sub command GW_B 1 status getting request
     */
    public static final int SUB_CMD_GW_B_1_GETTING_REQUEST = 0x23;

    /**
     * Constant for the sub command GW_B 4 status getting request
     */
    public static final int SUB_CMD_GW_B_4_GETTING_REQUEST = 0x22;

    /**
     * Instance for the sub command data of the Maintenance Epb feature.
     */
    public static final int EPB_MAINTENANCE_MODE_REQUEST_SUB_COMMAND = 0X9D;

    /**
     * Constant for the sub command data of the Epb status.
     */
    public static final int SUBCMD_EPB_STATUS_GETTING_REQ = 0X21;

    /**
     * Constant for the sub command data of the Telematic Vehicle Setup Bh.
     */
    public static final int SUBCMD_TELEMATIC_VEHICLE_SETUP_BH_REQ = 0X29;

    /**
     * Constant for the sub command of Trailer Length for Blind Spot Alert connection status Notification
     */
    public static final int SUBCMD_TRAILER_LENGTH_STATUS_NOTIFICATION = 0xA9;

    /**
     * Constant for the sub command Trailer Length for Blind Spot Alert connection status getting request
     */
    public static final int SUBCMD_TRAILER_LENGTH_STATUS_GETTING_REQUEST = 0x2A;

    /**
     * Constant for the sub command  MSM_A1 status getting request.
     */
    public static final int SUBCMD_MSM_A1_STATUS_GETTING_REQ = 0x40;

    /**
     * Constant for the sub command  MSM_A1 status notification.
     */
    public static final int SUBCMD_MSM_A1_STATUS_NOTIFICATION = 0xC0;

    /**
     * Constant for the sub command  PSSM_A1 status getting request.
     */
    public static final int SUBCMD_PSSM_A1_STATUS_GETTING_REQ = 0x41;

    /**
     * Constant for the sub command  PSSM_A1 status notification.
     */
    public static final int SUBCMD_PSSM_A1_STATUS_NOTIFICATION = 0xC1;

    /**
     * Constant for the sub command  RFHUB_A2 status getting request.
     */
    public static final int SUBCMD_RFHUB_A2_STATUS_GETTING_REQ = 0x42;

    /**
     * Constant for the sub command  RFHUB_A2 status notification.
     */
    public static final int SUBCMD_RFHUB_A2_STATUS_NOTIFICATION = 0xC2;

    /**
     * Constant for the sub command  Radio_A2 status setting request.
     */
    public static final int SUBCMD_RADIO_A2_STATUS_SETTING_REQUEST = 0x33;

    /**
     * Constant for the sub command  TPM_A6 status getting request.
     */
    public static final int SUBCMD_TPM_A6_STATUS_GETTING_REQ = 0x44;

    /**
     * Constant for the sub command  TPM_A6 status notification.
     */
    public static final int SUBCMD_TPM_A6_STATUS_NOTIFICATION = 0xC4;

    /**
     * Constant for the sub command GW_C_I_13 status getting request.
     */
    public static final int SUB_CMD_GW_C_I_13_GETTING_REQUEST = 0x39;

    /**
     * Constant for the sub command GW_C_I_13 Status Notification
     */
    public static final int SUB_CMD_GW_C_I_13_STATUS_NOTIFICATION = 0xB9;

    /**
     * Constant for the sub command CBC_I1 Status Notification
     */
    public static final int SUB_CMD_CBC_I1_STATUS_NOTIFICATION = 0xB6;

    /**
     * Constant for the sub command GW_LIN_C_I5_STATUS getting request
     */
    public static final int SUBCMD_GW_LIN_C_I2_STATUS_GETTING_REQUEST = 0x3D;

    /**
     * Constant for the sub command GW_LIN_C_I5_STATUS notification
     */
    public static final int SUBCMD_GW_LIN_C_I2_STATUS_NOTIFICATION = 0xBD;

    /**
     * Constant for the sub command GW_LIN_C_I3_STATUS getting request
     */
    public static final int SUBCMD_GW_LIN_C_I3_STATUS_GETTING_REQUEST = 0x3E;

    /**
     * Constant for the sub command GW_LIN_C_I3_STATUS notification
     */
    public static final int SUBCMD_GW_LIN_C_I3_STATUS_NOTIFICATION = 0xBE;

    /**
     * Constant for the sub command GW_LIN_C_I4_STATUS getting request
     */
    public static final int SUBCMD_GW_LIN_C_I4_STATUS_GETTING_REQUEST = 0x4C;

    /**
     * Constant for the sub command GW_LIN_C_I4_STATUS notification
     */
    public static final int SUBCMD_GW_LIN_C_I4_STATUS_NOTIFICATION = 0xCC;

    /**
     * Constant for the sub command GW_LIN_C_I5_STATUS getting request
     */
    public static final int SUBCMD_GW_LIN_C_I5_STATUS_GETTING_REQUEST = 0x3F;

    /**
     * Constant for the sub command GW_LIN_C_I5_STATUS notification
     */
    public static final int SUBCMD_GW_LIN_C_I5_STATUS_NOTIFICATION = 0xBF;

    /**
     * Constant for the sub command GW_C_I_10_STATUS getting request
     */
    public static final int SUBCMD_GW_C_I_10_STATUS_SETTING_REQUEST = 0x32;

    /**
     * Constant for the sub command GW_C_I_10_STATUS notification
     */
    public static final int SUBCMD_GW_C_I_10_STATUS_NOTIFICATION = 0xB2;

    /**
     * Constant for the sub command GW_C1_STATUS getting request
     */
    public static final int SUBCMD_GW_C1_STATUS_GETTING_REQUEST = 0x2E;

    /**
     * Constant for the sub command GW_C1_STATUS notification
     */
    public static final int SUBCMD_GW_C1_STATUS_NOTIFICATION = 0xAE;

    /**
     * Constant for the sub command AMB_TEMP_DISP_STATUS getting request
     */
    public static final int SUBCMD_AMB_TEMP_DISP_STATUS_GETTING_REQUEST = 0x43;

    /**
     * Constant for the sub command GW_C_I2 status getting request.
     */
    public static final int SUB_CMD_GW_C_I2_GETTING_REQUEST = 0x3A;

    /**
     * Constant for the sub command GW_C_I2 Status Notification
     */
    public static final int SUB_CMD_GW_C_I2_STATUS_NOTIFICATION = 0xBA;

    /**
     * Constant for the sub command GW_C_I3 status getting request.
     */
    public static final int SUB_CMD_GW_C_I3_GETTING_REQUEST = 0x3B;

    /**
     * Constant for the sub command GW_C_I3 Status Notification
     */
    public static final int SUB_CMD_GW_C_I3_STATUS_NOTIFICATION = 0xBB;

    /**
     * Constant for the sub command GW_C_I9 status getting request.
     */
    public static final int SUB_CMD_GW_C_I9_GETTING_REQUEST = 0x49;

    /**
     * Constant for the sub command GW_C_I9 Status Notification
     */
    public static final int SUB_CMD_GW_C_I9_STATUS_NOTIFICATION = 0xC9;

    /**
     * Constant for the sub command GW_C_I7 status getting request.
     */
    public static final int SUB_CMD_GW_C_I7_GETTING_REQUEST = 0x3C;

    /**
     * Constant for the sub command GW_C_I7 Status Notification
     */
    public static final int SUB_CMD_GW_C_I7_STATUS_NOTIFICATION = 0xBC;

    /**
     * Constant for the sub command CBC_I4 status getting request
     */
    public static final int SUBCMD_CBC_I4_STATUS_GETTING_REQUEST = 0x30;

    /**
     * Constant for the sub command CBC_I4 status Notification
     */
    public static final int SUBCMD_CBC_I4_STATUS_NOTIFICATION = 0xB0;

    /**
     * Constant for the sub command TGW_A1 status setting request
     */
    public static final int SUBCMD_TGW_A1_STATUS_SETTING_REQUEST = 0x31;

    /**
     * Constant for the sub command TGW_HVAC_CTRL set request
     */
    public static final int SUBCMD_TGW_HVAC_CTRL_SETTING_REQ = 0x45;

    /**
     * Constant for the sub command Hvac_A1 Status Get Request
     */
    public static final int SUBCMD_HVAC_A1_STATUS_GET_REQUEST = 0x47;

    /**
     * Constant for the sub command Hvac_A1 Status Notification
     */
    public static final int SUBCMD_HVAC_A1_STATUS_NOTIFICATION = 0xC7;

    /**
     * Constant for the sub commmand FT_HVAC_ICS_STAT Status Getting Request
     */
    public static final int SUBCMD_FT_HVAC_ICS_STATUS_GET_REQUEST = 0x46;

    /**
     * Constant for the sub commmand FT_HVAC_ICS_STAT status notification
     */
    public static final int SUBCMD_FT_HVAC_ICS_STAT_STATUS_NOTIFICATION = 0xC6;

    /**
     * Constant for the sub commmand PLG_A1 status getting request
     */
    public static final int SUBCMD_PLG_A1_STATUS_GET_REQUEST = 0x4D;

    /**
     * Constant for the sub command PLG_A1 status notification
     */
    public static final int SUBCMD_PLG_A1_STATUS_NOTIFICATION = 0xCD;

    public static final int SUBCMD_R_HVAC_ICS_STATUS_GET_REQUEST = 0x4B;

    /**
     * Constant for the sub commmand R_HVAC_ICS_STAT status notification
     */
    public static final int SUBCMD_R_HVAC_ICS_STATUS_NOTIFICATION = 0xCB;

    /**
     * Constant for the sub command Climate3 Status Get Request
     */
    public static final int SUBCMD_CLIMATE_BCM_STATUS_GET_REQUEST = 0x50;

    /**
     * Constant for the sub command Climate3 Status Notification
     */
    public static final int SUBCMD_CLIMATE_BCM_STATUS_NOTIFICATION = 0xD0;

    /**
     * Constant for the sub command Trailer Length for Radio B3 status settings request
     */
    public static final int SUBCMD_RADIO_B3_STATUS_SETTING_REQUEST = 0x2D;

    /**
     * Constant for the sub command CBC_VTA status notification
     */
    public static final int SUBCMD_CBC_VTA_STATUS_NOTIFICATION = 0xD4;

    /**
     * Constant for the sub command CBC_VTA getting request
     */
    public static final int SUBCMD_CBC_VTA_GETTING_REQUEST = 0x54;

    /**
     * Constant for the sub command ADAS_FD_HMI status getting request.
     */
    public static final int SUBCMD_ADAS_FD_HMI_STATUS_GETTING_REQUEST = 0x59;

    /**
     * Constant for the sub command ADAS_FD_HMI status notification.
     */
    public static final int SUBCMD_ADAS_FD_HMI_STATUS_NOTIFICATION = 0xD9;


    /**
     * Constant for the sub command Telematic fd19 setting request
     */
    public static final int SUB_CMD_TELEMATIC_FD19_SETTING_REQ = 0x5D;

    /**
     * @brief Default Constructor
     */
    private VCpuCommands() {
        //Empty Constructor
    }
}