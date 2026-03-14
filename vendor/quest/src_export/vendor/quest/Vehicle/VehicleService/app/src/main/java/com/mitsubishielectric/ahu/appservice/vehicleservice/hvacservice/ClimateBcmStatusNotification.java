/**
 * @file ClimateBcmStatusNotification.java
 * @brief This class inherits the functionality of AbstractCommand class and is used to
 *     generate command related to climate BCM status change notification.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *     ALL RIGHTS RESERVED.
 * @author Vivek Mampilly
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VCpuCommands;

/**
 * @brief This class inherits the functionality of AbstractCommand class and is used to generate
 *         command related to climate BCM status change notification.
 */

public class ClimateBcmStatusNotification extends AbstractCommand {
    /**
     * @brief Parameterized constructor
     * @param in : Parcel type
     */
    protected ClimateBcmStatusNotification(Parcel in) {
        super(in);
    }


    /**
     * @brief Parameterized constructor
     */
    public ClimateBcmStatusNotification() {

        entryLog();
        super.setCmd(VCpuCommands.CMD_VFUNC);
        super.setSubCmd(VCpuCommands.SUBCMD_CLIMATE_BCM_STATUS_NOTIFICATION);
        exitLog();
    }


}
