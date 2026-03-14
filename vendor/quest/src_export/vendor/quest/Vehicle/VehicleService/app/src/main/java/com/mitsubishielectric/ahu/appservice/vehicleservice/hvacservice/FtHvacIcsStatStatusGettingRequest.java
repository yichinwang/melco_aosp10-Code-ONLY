/**
 * @file FtHvacIcsStatStatusGettingRequest.java
 * @brief This class represents the structure for Ft_Hvac_Ics_Stat status getting request.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author Dhanya T
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VCpuCommands;

/**
 * @brief This class represents the Getting request for Ft_Hvac_Ics_Stat.
 */
public class FtHvacIcsStatStatusGettingRequest extends AbstractCommand {
    /**
     * @brief Default constructor to initialize the get request.
     */
    public FtHvacIcsStatStatusGettingRequest() {
        entryLog();
        super.setCmd(VCpuCommands.CMD_VFUNC);
        super.setSubCmd(VCpuCommands.SUBCMD_FT_HVAC_ICS_STATUS_GET_REQUEST);
        exitLog();
    }
}
