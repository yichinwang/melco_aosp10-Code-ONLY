/**
 * @file      GwCI13StatusGettingRequest.java
 * @brief     This class inherits the functionality of AbstractCommand class and is used to
 *            generate command related to GW_C_I_13 status getting request.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Swarna
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VCpuCommands;

/**
 * @brief This class represents the Getting request for GW_C_I_13 status.
 */
public class GwCI13StatusGettingRequest extends AbstractCommand {

    /**
     * @brief Default constructor
     */
    public GwCI13StatusGettingRequest() {
        entryLog();
        super.setCmd(VCpuCommands.CMD_VFUNC);
        super.setSubCmd(VCpuCommands.SUB_CMD_GW_C_I_13_GETTING_REQUEST);
        exitLog();
    }
}