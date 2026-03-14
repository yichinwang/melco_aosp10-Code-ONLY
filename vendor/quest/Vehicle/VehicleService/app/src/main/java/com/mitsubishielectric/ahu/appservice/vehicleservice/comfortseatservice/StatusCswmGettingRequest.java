/**
 * @file      StatusCswmGettingRequest.java
 * @brief     This class represents the structure for Status CSWM getting request.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Nagarjuna
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VCpuCommands;

/**
 * @brief This class represents the Getting request for Status CSWM.
 */
public class StatusCswmGettingRequest extends AbstractCommand {

    /**
     * @brief Default constructor to initialize the get request.
     */
    public StatusCswmGettingRequest() {
        entryLog();
        super.setCmd(VCpuCommands.CMD_VFUNC);
        super.setSubCmd(VCpuCommands.STATUS_CSWM_GETTING_REQUEST);
        exitLog();
    }
}
