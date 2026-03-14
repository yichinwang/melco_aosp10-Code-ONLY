/**
 * @file        IgnitionCpuCmdNotification.java
 * @brief       This class is used to get Ignition Notification.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Susmita
 */

package com.mitsubishielectric.ahu.appservice.compassservice.data.cpucom;

import android.os.Parcel;

import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief This class is used to get Ignition Notification.
 */
public class IgnitionCpuCmdNotification extends AbstractCommand {

    /**
     * @brief Parameterized constructor
     * @param in : Parcel type
     */
    protected IgnitionCpuCmdNotification(Parcel in) {
        super(in);
    }

    /**
     * @brief Default constructor
     */
    public IgnitionCpuCmdNotification() {
        TraceLog.entryLog();

        super.setCmd(CompassCpuCommands.CMD_IGN);
        super.setSubCmd(CompassCpuCommands.SUBCMD_IGN_STATUS_NOTIFICATION);

        TraceLog.exitLog();
    }
}
