
/**
 * @file        RecallDriverDataRequest.java
 * @brief       This RecallDriverDataRequest class is set driver memory seat request.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Jesto.
 */

package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.cpucomm.command;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountCpuCommands;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.cpucomm.AbstractCommand;




/**
 * @brief This class inherits the functionality of AbstractCommand class and is used to generate
 * @brief command related to Recall Driver Data Request.
 */
public class RecallDriverDataRequest extends AbstractCommand {

    /**
     * @param in : Parcel type
     * @brief Parameterized constructor
     */
    public RecallDriverDataRequest(Parcel in) {
        super(in);
    }

    /**
     * @brief Parameterized constructor
     * @param seatPos : seat position
     */
    public RecallDriverDataRequest(int seatPos) {
        super.setCmd(PersonalAccountCpuCommands.CMD_MEMORY_SEAT_CMD);
        super.setSubCmd(PersonalAccountCpuCommands.SUB_CMD_MEMORY_SEAT_RECALL_DRIVER_DATA_REQUEST);
        byte[] seatData = new byte[1];
        switch (seatPos) {
            case 1 :
                seatData[0] = 0x01;
                break;
            case 2:
                seatData[0] = 0x02;
                break;

            default: seatData[0] = 0x00;
            break;
        }
        super.setData(seatData);
    }
}
