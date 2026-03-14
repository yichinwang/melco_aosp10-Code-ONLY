/**
 * @file      Climate1StatusNotification.java
 * @brief     This class inherits the functionality of AbstractCommand class and is used to
 *            generate command related to climate1 status change notification.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Nagarjuna
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VCpuCommands;

/**
 * @brief This class inherits the functionality of AbstractCommand class and is used to generate
 *         command related to climate1 status change notification.
 */

public class StatusCswmNotification extends AbstractCommand {

    /**
     * @brief Parameterized constructor
     * @param in : Parcel type
     */
    protected StatusCswmNotification(Parcel in) {
        super(in);
    }

    /**
     * @brief Parameterized constructor
     */
    public StatusCswmNotification() {

        entryLog();
        super.setCmd(VCpuCommands.CMD_VFUNC);
        super.setSubCmd(VCpuCommands.STATUS_CSWM_STATUS_NOTIFICATION);
        exitLog();
    }
}
