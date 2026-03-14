/**
 * @file      Climate1StatusGettingRequest.java
 * @brief     This class represents the structure for Climate1 status getting request.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Nagarjuna
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VCpuCommands;

/**
 * @brief This class represents the Getting request for Climate1.
 */
public class Climate1StatusGettingRequest extends AbstractCommand {

    /**
     * @brief Default constructor to initialize the get request.
     */
    public Climate1StatusGettingRequest() {
        entryLog();
        super.setCmd(VCpuCommands.CMD_VFUNC);
        super.setSubCmd(VCpuCommands.SUBCMD_CLIMATE1_STATUS_GET_REQUEST);
        exitLog();
    }
}
