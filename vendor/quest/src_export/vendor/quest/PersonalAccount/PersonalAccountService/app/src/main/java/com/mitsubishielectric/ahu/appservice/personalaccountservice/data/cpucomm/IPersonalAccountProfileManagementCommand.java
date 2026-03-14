
/**
 * @file        IDriverCommand.java
 * @brief       This IPassengerCommand class is defines Driver command and sub commands.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Jesto.
 */

package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.cpucomm;

import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountCpuCommands;

public class IPersonalAccountProfileManagementCommand extends AbstractCommand {
    /**
     * @brief Parameterized constructor
     */
    public IPersonalAccountProfileManagementCommand() {
        super.setCmd(PersonalAccountCpuCommands.CMD_PERSONAL_ACCOUNT_DATA_CHANGE_REQ);
        super.setSubCmd(PersonalAccountCpuCommands.SUB_CMD_PERSONAL_ACCOUNT_PROFILE_MANAGEMENT_REQUEST);
    }

}
