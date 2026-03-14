/**
 * @file RHvacIcsStatStatusNotification.java
 * @brief This class inherits the functionality of AbstractCommand class and is used to
 *     generate command related to Ft_Hvac_Ics_stat status change notification.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *     ALL RIGHTS RESERVED.
 * @author Resmi T M
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VCpuCommands;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

public class RHvacIcsStatStatusNotification extends AbstractCommand {
    /**
     * @param in : Parcel type
     * @brief Parameterized constructor
     */
    protected RHvacIcsStatStatusNotification(Parcel in) {
        super(in);
    }

    /**
     * @brief Parameterized constructor
     */
    public RHvacIcsStatStatusNotification() {
        TraceLog.entryLog();
        super.setCmd(VCpuCommands.CMD_VFUNC);
        super.setSubCmd(VCpuCommands.SUBCMD_R_HVAC_ICS_STATUS_NOTIFICATION);
        TraceLog.exitLog();
    }
}
