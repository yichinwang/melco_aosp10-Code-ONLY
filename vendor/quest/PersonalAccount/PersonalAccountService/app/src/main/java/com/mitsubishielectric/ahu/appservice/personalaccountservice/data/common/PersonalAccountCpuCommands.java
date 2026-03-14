/**
 * @file        PersonalAccountCpuCommands.java
 * @brief       This PersonalAccountCpuCommands class is defines cpu command values.
 * @copyright   COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Jesto Paul.
 */

package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common;

public class PersonalAccountCpuCommands {

    public static final int CMD_MEMORY_SEAT_CMD = 0x97;
    public static final int CMD_MEMORY_SEAT_DRIVER = 0x01;
    public static final int CMD_MEMORY_SEAT_PASSENGER = 0x02;
    public static final int SUB_CMD_MEMORY_SEAT_RECALL_DRIVER_DATA_REQUEST = 0x03;
    public static final int SUB_CMD_MEMORY_SEAT_RECALL_DRIVER_DATA_RESPONSE = 0x81;
    public static final int CMD_PERSONAL_ACCOUNT_DATA_CHANGE_REQ = 0x97;
    public static final int SUB_CMD_PERSONAL_ACCOUNT_DATA_CHANGE_REQUEST = 0x04;
    public static final int SUB_CMD_PERSONAL_ACCOUNT_DATA_CHANGE_RESPONSE = 0x84;
    public static final int SUB_CMD_PERSONAL_ACCOUNT_PROFILE_MANAGEMENT_REQUEST = 0x05;
    public static final int CMD_PERSONAL_ACCOUNT_DATA_CHANGE_REQ_WL = 0xB5;
    public static final int SUB_CMD_PERSONAL_ACCOUNT_DATA_CHANGE_RESPONSE_WL = 0xA8;
    public static final int CMD_BATTERY_RESET = 0x97;
    public static final int SUB_CMD_BATTERY_RESET_REQUEST = 0x00;
    public static final int SUB_CMD_BATTERY_RESET_RESPONSE = 0x80;
    public static final int BATTERY_RESET = 0x01;
    public static final int BATTERY_NOT_RESET = 0x00;



    private PersonalAccountCpuCommands() {
    }
}
