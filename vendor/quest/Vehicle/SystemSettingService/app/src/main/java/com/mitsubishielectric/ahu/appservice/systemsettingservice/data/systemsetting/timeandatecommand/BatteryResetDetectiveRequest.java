/**
 * @file       BatteryResetDetectiveRequest.java
 * @brief      This class inherits the functionality of AbstractCommand class and is used to generate
 *             command related to Battery Reset Detective Request.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED.
 * @author     Jayadev Sirurmath
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.timeandatecommand;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cpucom.VCpuCommands;

/**
 * @brief This class inherits the functionality of AbstractCommand class and is used to generate
 *        command related to Battery Reset Detective Request.
 */
public class BatteryResetDetectiveRequest extends AbstractCommand {

    /**
     * @brief Parameterized constructor
     */
    public BatteryResetDetectiveRequest() {

        entryLog();
        super.setCmd(VCpuCommands.CMD_VFUNC_SERVICE);
        super.setSubCmd(VCpuCommands.SUBCMD_BATTERY_RESET_REQUEST);
        exitLog();
    }

}
