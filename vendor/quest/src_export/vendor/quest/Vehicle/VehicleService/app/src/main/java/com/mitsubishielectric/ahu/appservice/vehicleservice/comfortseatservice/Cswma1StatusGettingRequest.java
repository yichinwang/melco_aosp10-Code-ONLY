/**
 * @file Cswma1StatusGettingRequest.java
 * @brief This class is the structure for Cswma1 Status getting Request.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *     ALL RIGHTS RESERVED.
 * @author Dhanya T
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VCpuCommands;

/**
 * @brief This class represents the Getting request for Cswma1.
 */

public class Cswma1StatusGettingRequest extends AbstractCommand {

    /**
     * @brief Parameterized constructor
     * @param in : Parcel type
     */
    public Cswma1StatusGettingRequest(Parcel in) {
        super(in);
    }

    /**
     * @brief Default constructor to initialize the get request.
     */
    public Cswma1StatusGettingRequest() {
        entryLog();
        super.setCmd(VCpuCommands.CMD_VFUNC);
        super.setSubCmd(VCpuCommands.SUBCMD_CSWM_A1_GETTING_REQ);
        exitLog();
    }

}
