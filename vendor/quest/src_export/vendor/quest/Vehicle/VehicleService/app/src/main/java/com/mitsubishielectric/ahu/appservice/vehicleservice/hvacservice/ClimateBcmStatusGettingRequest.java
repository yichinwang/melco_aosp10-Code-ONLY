/**
 * @file      ClimateBcmStatusGettingRequest.java
 * @brief     This class represents the structure for Climate BCM status getting request.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Vivek Mampilly
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VCpuCommands;

/**
 * @brief This class represents the Getting request for Climate BCM.
 */
public class ClimateBcmStatusGettingRequest extends AbstractCommand {

    /**
     * @brief Default constructor to initialize the get request.
     */
    public ClimateBcmStatusGettingRequest() {
        entryLog();
        super.setCmd(VCpuCommands.CMD_VFUNC);
        super.setSubCmd(VCpuCommands.SUBCMD_CLIMATE_BCM_STATUS_GET_REQUEST);
        exitLog();
    }
}
