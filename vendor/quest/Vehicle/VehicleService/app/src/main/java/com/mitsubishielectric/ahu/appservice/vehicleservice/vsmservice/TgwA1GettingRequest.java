/**
 * @file       TgwA1GettingRequest.java
 * @brief      This class inherits the functionality of AbstractCommand class and is used to
 *             generate command related to TGW_A1 status change request.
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
 *         command related to TGW_A1 GuideLine request.
 */
public class TgwA1GettingRequest extends AbstractCommand {

    /**
     * @param in : Parcel type
     * @brief Parameterized constructor
     */
    protected TgwA1GettingRequest(Parcel in) {
        super(in);
    }

    /**
     * @brief Parameterized constructor
     */
    public TgwA1GettingRequest() {

        entryLog();
        super.setCmd(VCpuCommands.CMD_TGW_A1_SETTING);
        super.setSubCmd(VCpuCommands.SUBCMD_TGW_A1_GETTING_REQ);
        exitLog();
    }
}
