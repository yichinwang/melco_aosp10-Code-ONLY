/**
 * @file GwLinCI2StatusGettingRequest.java
 * @brief This class inherits the functionality of AbstractCommand class and is used to generate
 *     command to get GwLinCI2Status.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author Sreelakshmi Aravindan
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VCpuCommands;

/**
 * @brief This class inherits the functionality of AbstractCommand class and is used to generate
 *     command related to GwLinCI2StatusGettingRequest.
 */
public class GwLinCI2StatusGettingRequest extends AbstractCommand {
    /**
     * @param in : Parcel type
     * @brief Parameterized constructor
     */
    public GwLinCI2StatusGettingRequest(Parcel in) {
        super(in);
    }

    /**
     * @brief Parameterized constructor
     */
    public GwLinCI2StatusGettingRequest() {
        entryLog();
        super.setCmd(VCpuCommands.CMD_VFUNC);
        super.setSubCmd(VCpuCommands.SUBCMD_GW_LIN_C_I2_STATUS_GETTING_REQUEST);
        exitLog();
    }
}
