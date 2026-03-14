/**
 * @file       Gwc17GettingRequest.java
 * @brief      This class inherits the functionality of AbstractCommand class and is used to
 *             generate command related to Gwc17 status change request.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED.
 * @author     Anandhu Vijayan
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VCpuCommands;


/**
 * @brief This class inherits the functionality of AbstractCommand class and is used to generate
 *         command related to Gwc17 GuideLine request.
 */
public class Gwc17GettingRequest extends AbstractCommand {

    /**
     * @param in : Parcel type
     * @brief Parameterized constructor
     */
    protected Gwc17GettingRequest(Parcel in) {
        super(in);
    }

    /**
     * @brief Parameterized constructor
     */
    public Gwc17GettingRequest() {

        entryLog();
        super.setCmd(VCpuCommands.CMD_CSWM_A1_SETTING);
        super.setSubCmd(VCpuCommands.SUB_CMD_GW_C_I7_GETTING_REQUEST);
        exitLog();
    }
}
