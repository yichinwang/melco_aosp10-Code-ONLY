/**
 * @file        IgnitionCpuCmdRequest.java
 * @brief       This class provides commands to request for getting the Ignition Status.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Susmita
 */

package com.mitsubishielectric.ahu.appservice.compassservice.data.cpucom;

import android.os.Parcel;

import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Provide commands to request for getting the Ignition Status.
 */
public class IgnitionCpuCmdRequest extends AbstractCommand {


    /**
     * @brief Parameterized constructor
     * @param in : Parcel type
     */
    protected IgnitionCpuCmdRequest(Parcel in) {
        super(in);
    }

    /**
     * @brief Default constructor
     */
    public IgnitionCpuCmdRequest() {
        TraceLog.entryLog();
        super.setCmd(CompassCpuCommands.CMD_IGN);
        super.setSubCmd(CompassCpuCommands.SUBCMD_IGN_STATUS_REQ);
        TraceLog.exitLog();
    }

}
