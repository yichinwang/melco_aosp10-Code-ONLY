/**
 * @file        IPassengerCommand.java
 * @brief       This IPassengerCommand class is defines Passenger command and sub commands.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Jesto.
 */

package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.cpucomm;

import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountCpuCommands;



public class IPassengerCommand extends AbstractCommand {
    /**
     * @brief Parameterized constructor
     */
    public IPassengerCommand() {
        super.setCmd(PersonalAccountCpuCommands.CMD_MEMORY_SEAT_CMD);
        super.setSubCmd(PersonalAccountCpuCommands.CMD_MEMORY_SEAT_PASSENGER);
    }

}

