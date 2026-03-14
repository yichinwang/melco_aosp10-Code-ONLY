/**
 * @file      ActiveLineManagementStatusNotification.java
 * @brief     This class inherits the functionality of AbstractCommand class and is used to
 *            generate command related to ADAS_FD_HMI status change notification.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Binet B
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VCpuCommands;

/**
 * @brief This class inherits the functionality of AbstractCommand class and is used to generate
 *         command related to GW_B 1 status change notification.
 */
public class ActiveLaneManagementStatusNotification extends AbstractCommand {

    /**
     * @param in : Parcel type
     * @brief Parameterized constructor
     */
    protected ActiveLaneManagementStatusNotification(Parcel in) {
        super(in);
    }

    /**
     * @brief Parameterized constructor
     */
    public ActiveLaneManagementStatusNotification() {

        entryLog();
        super.setCmd(VCpuCommands.CMD_VFUNC);
        super.setSubCmd(VCpuCommands.SUBCMD_ADAS_FD_HMI_STATUS_NOTIFICATION);
        exitLog();
    }
}
