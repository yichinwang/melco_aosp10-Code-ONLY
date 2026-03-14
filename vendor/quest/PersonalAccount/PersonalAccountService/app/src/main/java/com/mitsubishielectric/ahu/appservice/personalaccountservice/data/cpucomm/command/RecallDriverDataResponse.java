/**
 * @file        RecallDriverDataResponse.java
 * @brief       This RecallDriverDataResponse class is defines commands for driver memory seat response.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Jesto Paul.
 */

package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.cpucomm.command;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountCpuCommands;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.cpucomm.AbstractCommand;


/**
 * @brief This class inherits the functionality of AbstractCommand class and is used to generate
 * @brief command related to Recall Driver Data Response .
 */
public class RecallDriverDataResponse extends AbstractCommand {

    /**
     * @param in : Parcel type
     * @brief Parameterized constructor
     */
    public RecallDriverDataResponse(Parcel in) {
        super(in);
    }

    /**
     * @brief Parameterized constructor
     */
    public RecallDriverDataResponse() {
        super.setCmd(PersonalAccountCpuCommands.CMD_MEMORY_SEAT_CMD);
        super.setSubCmd(PersonalAccountCpuCommands.SUB_CMD_MEMORY_SEAT_RECALL_DRIVER_DATA_RESPONSE);
    }

}
