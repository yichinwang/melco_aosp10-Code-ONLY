/**
 * @file       GwCI7StatusGettingRequest.java
 * @brief      This class inherits the functionality of AbstractCommand class and is used to generate
 *             command related to Gw_C_I7 Status getting request.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED.
 * @author     Dhanya T
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.command;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VCpuCommands;

/**
 * @brief This class inherits the functionality of AbstractCommand class and is used to generate
 *         command related to Gw_C_I7 status getting request.
 */
public class GwCI7StatusGettingRequest extends AbstractCommand {

    /**
     * @brief Parameterized constructor
     * @param in : Parcel type
     */
    public GwCI7StatusGettingRequest(Parcel in) {
        super(in);
    }

    /**
     * @brief Parameterized constructor
     */
    public GwCI7StatusGettingRequest() {

        entryLog();
        super.setCmd(VCpuCommands.CMD_VFUNC);
        super.setSubCmd(VCpuCommands.SUB_CMD_GW_C_I7_GETTING_REQUEST);
        exitLog();
    }
}
