/**
 * @file       GwCI7StatNotification.java
 * @brief      This class inherits the functionality of AbstractCommand class and is used to
 *             generate command related to GW_C_I7 status change notification.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author     Dhanya T
 */


package com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.command;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VCpuCommands;

/**
 * @brief This class inherits the functionality of AbstractCommand class and is used to generate
 *         command related to GW_C_I7 status change notification.
 */
public class GwCI7StatNotification extends AbstractCommand {

    /**
     * @brief Parameterized constructor
     * @param in : Parcel type
     */
    protected GwCI7StatNotification(Parcel in) {
        super(in);
    }

    /**
     * @brief constructor
     */
    public GwCI7StatNotification() {

        entryLog();
        super.setCmd(VCpuCommands.CMD_VFUNC);
        super.setSubCmd(VCpuCommands.SUB_CMD_GW_C_I7_STATUS_NOTIFICATION);
        exitLog();
    }
}
