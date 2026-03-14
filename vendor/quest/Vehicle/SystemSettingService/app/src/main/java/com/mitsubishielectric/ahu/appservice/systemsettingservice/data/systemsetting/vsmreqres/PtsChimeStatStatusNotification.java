/**
 * @file       CbcI4StatusRequest.java
 * @brief      This class inherits the functionality of AbstractCommand class and is used to generate
 *             command to get CBC_I4 status Setting.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author     Aswathi
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cpucom.VCpuCommands;
/**
 * @brief This class inherits the functionality of AbstractCommand class and is used to generate
 *         command related to GwC12StatusNotification.
 */

public class PtsChimeStatStatusNotification extends AbstractCommand {
    /**
     * @brief Parameterized constructor
     * @param in : Parcel type
     */
    public PtsChimeStatStatusNotification(Parcel in) {
        super(in);
    }
    /**
     * @brief Parameterized constructor
     */

    public PtsChimeStatStatusNotification() {
        entryLog();
        super.setCmd(VCpuCommands.CMD_VFUNC);
        super.setSubCmd(VCpuCommands.SUB_CMD_PTS_CHIME_STAT_STATUS_NOTIFICATION);
        exitLog();
    }
}
