
/**
 * @file        IDriverCommand.java
 * @brief       This IPassengerCommand class is defines Driver command and sub commands.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Binil.
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.command;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VCpuCommands;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

public class BatteryResetResponseCommand extends AbstractCommand {
    /**
     * @brief Parameterized constructor
     */
    public BatteryResetResponseCommand() {
        TraceLog.entryLog();
        super.setCmd(VCpuCommands.CMD_BATTERY_RESET);
        super.setSubCmd(VCpuCommands.SUB_CMD_BATTERY_RESET_RESPONSE);
        TraceLog.exitLog();
    }

}
