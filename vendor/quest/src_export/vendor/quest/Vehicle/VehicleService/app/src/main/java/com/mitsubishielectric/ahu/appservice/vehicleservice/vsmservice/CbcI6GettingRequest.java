/**
 * @file CbcI6GettingRequest.java
 * @brief This class inherits the functionality of AbstractCommand class and is used to
 *     generate command related to Cbc_I6 status change request.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *     ALL RIGHTS RESERVED.
 * @author Aby
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VCpuCommands;



/**
 * @brief This class inherits the functionality of AbstractCommand class and is used to generate
 *         command related to Cbc_I6 GuideLine request.
 */

public class CbcI6GettingRequest extends AbstractCommand {

    /**
     * @param in : Parcel type
     * @brief Parameterized constructor
     */
    protected CbcI6GettingRequest(Parcel in) {
        super(in);
    }

    /**
     * @brief Parameterized constructor
     */
    public CbcI6GettingRequest() {
        entryLog();
        super.setCmd(VCpuCommands.CMD_CBC_I6_SETTING);
        super.setSubCmd(VCpuCommands.SUBCMD_CBC_I6_GETTING_REQ);
        exitLog();
    }
}
