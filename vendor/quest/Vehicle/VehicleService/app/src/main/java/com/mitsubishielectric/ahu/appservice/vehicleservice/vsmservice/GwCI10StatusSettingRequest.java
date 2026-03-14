/**
 * @file GwCI10StatusSettingRequest.java
 * @brief This class inherits the functionality of AbstractCommand class and is used to generate
 *     command to get GwCI10StatusGettingRequest.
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
 *         command related to GwCI10StatusGettingRequest.
 */
public class GwCI10StatusSettingRequest extends AbstractCommand {
    /**
     * @brief Parameterized constructor
     * @param in : Parcel type
     */
    public GwCI10StatusSettingRequest(Parcel in) {

        super(in);
    }

    /**
     * @brief Parameterized constructor
     */
    public GwCI10StatusSettingRequest() {
        entryLog();
        super.setCmd(VCpuCommands.CMD_VFUNC);
        super.setSubCmd(VCpuCommands.SUBCMD_GW_C_I_10_STATUS_SETTING_REQUEST);
        exitLog();
    }
}
