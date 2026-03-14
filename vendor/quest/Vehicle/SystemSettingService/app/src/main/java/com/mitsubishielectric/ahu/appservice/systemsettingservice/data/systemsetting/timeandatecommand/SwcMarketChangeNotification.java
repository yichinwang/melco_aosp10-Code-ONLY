/**
 * @file       SwcMarketChangeNotofication.java
 * @brief      This class inherits the functionality of AbstractCommand class and is used to generate
 *             command related to Market change notification for SWC.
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
 *        command related to Market change notification for SWC.
 */
public class SwcMarketChangeNotification extends AbstractCommand {
    /**
     * @brief  constructor
     */
    public SwcMarketChangeNotification() {

        entryLog();
        super.setCmd(VCpuCommands.CMD_SYSTEM_SETTING);
        super.setSubCmd(VCpuCommands.SUBCMD_SWC_MARKET_CHANGE_NOTIFICATION);
        exitLog();
    }

}