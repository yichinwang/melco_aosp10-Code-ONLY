/**
 * @file       BcmFd10StatusNotification.java
 * @brief      This class inherits the functionality of AbstractCommand class and is used to
 *             generate command related to BcmFd10 status change notification.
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
 *         command related to BcmFd10 status change notification.
 */
public class BcmFd10StatusNotification extends AbstractCommand {
    /**
     * @brief Parameterized constructor
     * @param in : Parcel type
     */
    protected BcmFd10StatusNotification(Parcel in) {
        super(in);
    }

    /**
     * @brief constructor
     */
    public BcmFd10StatusNotification() {

        entryLog();
        super.setCmd(VCpuCommands.CMD_VFUNC);
        super.setSubCmd(VCpuCommands.SUBCMD_BCM_FD10_STATUS_NOTIFICATION);
        exitLog();
    }
}
