/**
 * @file        AntiTheftCpuCmdNotification.java
 * @brief       This class is used to get AntiTheft Notification.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Praveen
 */

package com.mitsubishielectric.ahu.app.antitheft.data.cpucom;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Parcel;


/**
 * @brief This class is used to get AntiTheft Notification.
 */
public class AntiTheftCpuCmdNotification extends AbstractCommand {

    /**
     * @brief Parameterized constructor
     * @param in : Parcel type
     */
    protected AntiTheftCpuCmdNotification(Parcel in) {
        super(in);
    }

    /**
     * @brief Default constructor
     */
    public AntiTheftCpuCmdNotification() {
        entryLog();

        super.setCmd(AntiTheftCpuCommands.CMD_ANTI);
        super.setSubCmd(AntiTheftCpuCommands.SUBCMD_STATUS_NOTIFICATION);

        exitLog();
    }

}