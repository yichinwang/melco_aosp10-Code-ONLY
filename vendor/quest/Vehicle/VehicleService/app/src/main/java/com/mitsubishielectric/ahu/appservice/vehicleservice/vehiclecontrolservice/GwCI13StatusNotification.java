/**
 * @file      GwCI13StatusNotification.java
 * @brief     This class inherits the functionality of AbstractCommand class and is used to
 *            generate command related to GW_C_I_13 status change notification.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Swarna
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VCpuCommands;

/**
 * @brief This class inherits the functionality of AbstractCommand class and is used to generate
 *         command related to GW_C_I_13 status change notification.
 */
public class GwCI13StatusNotification extends AbstractCommand {

    /**
     * @param in : Parcel type
     * @brief Parameterized constructor
     */
    protected GwCI13StatusNotification(Parcel in) {
        super(in);
    }

    /**
     * @brief Parameterized constructor
     */
    public GwCI13StatusNotification() {
        entryLog();
        super.setCmd(VCpuCommands.CMD_VFUNC);
        super.setSubCmd(VCpuCommands.SUB_CMD_GW_C_I_13_STATUS_NOTIFICATION);
        exitLog();
    }
}