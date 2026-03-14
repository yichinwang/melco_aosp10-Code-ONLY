/**
 * @file       CbcI4StatusRequest.java
 * @brief      This class inherits the functionality of AbstractCommand class and is used to generate
 *             command to get CBC_I4 status Setting.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author     Swarna
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cpucom.VCpuCommands;

public class CbcI4StatusRequest extends AbstractCommand {

    /**
     * @brief Parameterized constructor
     * @param in : Parcel type
     */
    protected CbcI4StatusRequest(Parcel in) {
        super(in);
    }

    /**
     * @brief Default constructor
     */
    public CbcI4StatusRequest() {
        entryLog();
        super.setCmd(VCpuCommands.CMD_SYSTEM_SETTING);
        super.setSubCmd(VCpuCommands.SUBCMD_CBC_I4_STATUS_GETTING_REQUEST);
        exitLog();
    }

}