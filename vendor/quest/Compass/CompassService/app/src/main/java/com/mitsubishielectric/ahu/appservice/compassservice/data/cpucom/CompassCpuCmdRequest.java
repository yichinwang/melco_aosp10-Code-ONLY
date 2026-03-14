/**
 * @file        CompassCpuCmdRequest.java
 * @brief       This class provides commands to Request for Compass.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Mounika
 */

package com.mitsubishielectric.ahu.appservice.compassservice.data.cpucom;

import android.os.Parcel;

import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief This class provides commands to Request for Compass.
 */

public class CompassCpuCmdRequest extends AbstractCommand {


    /**
     * @brief Parameterized constructor
     * @param in : Parcel type
     */
    protected CompassCpuCmdRequest(Parcel in) {
        super(in);
    }

    /**
     * @brief Default constructor
     */
    public CompassCpuCmdRequest() {
        TraceLog.entryLog();
        super.setCmd(CompassCpuCommands.CMD_COMP);
        super.setSubCmd(CompassCpuCommands.SUBCMD_REQ);
        TraceLog.exitLog();
    }

}
