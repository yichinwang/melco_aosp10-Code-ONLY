/**
 * @file       StatusCcan3GettingRequest.java
 * @brief      This class inherits the functionality of AbstractCommand class and is used to generate
 *             command related to Status CCAN3 Status getting request.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED.
 * @author     Nagarjuna
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.command;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VCpuCommands;

/**
 * @brief This class inherits the functionality of AbstractCommand class and is used to generate
 *         command related to Status CCAN3 status getting request.
 */
public class StatusCcan3GettingRequest extends AbstractCommand {

    /**
     * @brief Parameterized constructor
     * @param in : Parcel type
     */
    public StatusCcan3GettingRequest(Parcel in) {
        super(in);
    }

    /**
     * @brief Parameterized constructor
     */
    public StatusCcan3GettingRequest() {

        entryLog();
        super.setCmd(VCpuCommands.CMD_VFUNC);
        super.setSubCmd(VCpuCommands.SUBCMD_STATUS_CCAN3_STATUS_GETTING_REQ);
        exitLog();
    }

}
