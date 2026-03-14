/**
 * @file       RfhubA2StatusGettingRequest.java
 * @brief      This class inherits the functionality of AbstractCommand class and is used to generate
 *             command to get RFHUB_A2 status Setting.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author     Swarna
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VCpuCommands;

/**
 * @brief This class inherits the functionality of AbstractCommand class and is used to generate
 *         command related to RFHUB_A2 Status request.
 */
public class RfhubA2StatusGettingRequest extends AbstractCommand {

    /**
     * @brief Parameterized constructor
     * @param in : Parcel type
     */
    public RfhubA2StatusGettingRequest(Parcel in) {
        super(in);
    }

    /**
     * @brief Parameterized constructor
     */
    public RfhubA2StatusGettingRequest() {
        entryLog();
        super.setCmd(VCpuCommands.CMD_VFUNC);
        super.setSubCmd(VCpuCommands.SUBCMD_RFHUB_A2_STATUS_GETTING_REQ);
        exitLog();
    }

}