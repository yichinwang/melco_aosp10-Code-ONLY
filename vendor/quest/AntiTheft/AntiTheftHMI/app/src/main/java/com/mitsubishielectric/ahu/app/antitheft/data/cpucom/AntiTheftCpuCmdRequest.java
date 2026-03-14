/**
 * @file        AntiTheftCpuCmdRequest.java
 * @brief       This class provides commands to Request for Anthitheft.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Praveen
 */

package com.mitsubishielectric.ahu.app.antitheft.data.cpucom;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Parcel;

/**
 * @brief This class provides commands to Request for Anthitheft.
 */
public class AntiTheftCpuCmdRequest extends AbstractCommand {

    /**
     * @brief Parameterized constructor
     * @param in : Parcel type
     */
    protected AntiTheftCpuCmdRequest(Parcel in) {
        super(in);
    }

    /**
     * @brief Default constructor
     */
    public AntiTheftCpuCmdRequest() {
        entryLog();
        super.setCmd(AntiTheftCpuCommands.CMD_ANTI);
        super.setSubCmd(AntiTheftCpuCommands.SUBCMD_REQ);
        exitLog();
    }

}