
/**
 * @file        IDriverCommand.java
 * @brief       This IPassengerCommand class is defines Driver command and sub commands.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Binil.
 */

package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.cpucomm;

import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountCpuCommands;

public class PersonalAccountBatteryResetResponseCommand extends AbstractCommand {
    /**
     * @brief Parameterized constructor
     */
    public PersonalAccountBatteryResetResponseCommand() {
        super.setCmd(PersonalAccountCpuCommands.CMD_BATTERY_RESET);
        super.setSubCmd(PersonalAccountCpuCommands.SUB_CMD_BATTERY_RESET_RESPONSE);
    }

}
