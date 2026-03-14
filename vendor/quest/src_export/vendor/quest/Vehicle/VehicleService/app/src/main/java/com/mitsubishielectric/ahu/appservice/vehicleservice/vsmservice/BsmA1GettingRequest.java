/**
 * @file       BsmA1GettingRequest.java
 * @brief      This class inherits the functionality of AbstractCommand class and is used to
 *             generate command related to BsmA1 status change request.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED.
 * @author     Jyothi
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VCpuCommands;

/**
 * @brief This class inherits the functionality of AbstractCommand class and is used to generate
 *         command related to BsmA1 GuideLine request.
 */
public class BsmA1GettingRequest extends  AbstractCommand {

    /**
     * @param in : Parcel type
     * @brief Parameterized constructor
     */
    protected BsmA1GettingRequest(Parcel in) {
        super(in);
    }

    /**
     * @brief Parameterized constructor
     */
    public BsmA1GettingRequest() {

        entryLog();
        super.setCmd(VCpuCommands.CMD_BSM_A1_SETTING);
        super.setSubCmd(VCpuCommands.SUBCMD_BSM_A1_GETTING_REQ);
        exitLog();
    }
}
