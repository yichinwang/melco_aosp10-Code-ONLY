/**
 * @file GwC17StatusNotification.java
 * @brief This class inherits the functionality of AbstractCommand class and is used to
 *     *              generate command related to GwC17 Status change Notification.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author Anandhu Vijayan
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VCpuCommands;

/**
 * @brief This class inherits the functionality of AbstractCommand class and is used to generate
 *         command related to GwC17StatusNotification.
 */
public class GwC17StatusNotification extends AbstractCommand {
    /**
     * @brief Parameterized constructor
     * @param in : Parcel type
     */
    public GwC17StatusNotification(Parcel in) {
        super(in);
    }

    /**
     * @brief Parameterized constructor
     */
    public GwC17StatusNotification() {
        entryLog();
        super.setCmd(VCpuCommands.CMD_VFUNC);
        super.setSubCmd(VCpuCommands.SUB_CMD_GW_C_I7_STATUS_NOTIFICATION);
        exitLog();
    }

}

