/**
 * @file        CompassCpuCmdNotification.java
 * @brief       This class is used to get Compass Notification.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Mounika
 */

package com.mitsubishielectric.ahu.appservice.compassservice.data.cpucom;

import android.os.Parcel;

import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief This class is used to get Compass Notification.
 */
public class CompassCpuCmdNotification extends AbstractCommand {

    /**
     * @brief Parameterized constructor
     * @param in : Parcel type
     */
    protected CompassCpuCmdNotification(Parcel in) {
        super(in);
    }

    /**
     * @brief Default constructor
     */
    public CompassCpuCmdNotification() {
        TraceLog.entryLog();

        super.setCmd(CompassCpuCommands.CMD_COMP);
        super.setSubCmd(CompassCpuCommands.SUBCMD_STATUS_NOTIFICATION);

        TraceLog.exitLog();
    }
}
