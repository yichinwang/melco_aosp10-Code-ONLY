/**
 * @file       StatusCcan3StatusNotification.java
 * @brief      This class inherits the functionality of AbstractCommand class and is used to
 *             generate command related to Status CCAN3 status change notification.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author     Nagarjuna
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.command;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VCpuCommands;

/**
 * @brief This class inherits the functionality of AbstractCommand class and is used to generate
 *         command related to Status CCAN3 status change notification.
 */
public class StatusCcan3StatusNotification extends AbstractCommand {
    /**
     * @brief Parameterized constructor
     * @param in : Parcel type
     */
    protected StatusCcan3StatusNotification(Parcel in) {
        super(in);
    }

    /**
     * @brief constructor
     */
    public StatusCcan3StatusNotification() {

        entryLog();
        super.setCmd(VCpuCommands.CMD_VFUNC);
        super.setSubCmd(VCpuCommands.SUBCMD_STATUS_CCAN3_STATUS_NOTIFICATION);
        exitLog();
    }
}
