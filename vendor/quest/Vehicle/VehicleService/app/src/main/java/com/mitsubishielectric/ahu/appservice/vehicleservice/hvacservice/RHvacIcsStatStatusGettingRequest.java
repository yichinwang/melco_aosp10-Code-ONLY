/**
 * @file RHvacIcsStatStatusGettingRequest.java
 * @brief This class represents the structure for R_Hvac_Ics_Stat status getting request.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author Resmi T M
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VCpuCommands;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

public class RHvacIcsStatStatusGettingRequest extends AbstractCommand {

    /**
     * @brief Default constructor to initialize variables to default value.
     */
    public RHvacIcsStatStatusGettingRequest() {
        TraceLog.entryLog();
        super.setCmd(VCpuCommands.CMD_VFUNC);
        super.setSubCmd(VCpuCommands.SUBCMD_R_HVAC_ICS_STATUS_GET_REQUEST);
        TraceLog.exitLog();
    }
}
