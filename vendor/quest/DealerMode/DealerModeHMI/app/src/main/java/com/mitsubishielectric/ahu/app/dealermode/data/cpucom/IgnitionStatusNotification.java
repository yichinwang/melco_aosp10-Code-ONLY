/**
 * @file       IgnitionStatusNotification.java
 * @brief      This class inherits the functionality of AbstractCommand class and is used to
 *             generate command related to Ignition status change notification.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author     Susmita Nayak
 */

package com.mitsubishielectric.ahu.app.dealermode.data.cpucom;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Parcel;

import com.mitsubishielectric.ahu.app.dealermode.data.constant.CpuCommandConstants;

/**
 * @brief This class inherits the functionality of AbstractCommand class and is used to generate
 *         command related to Ignition status change notification.
 */
public class IgnitionStatusNotification extends AbstractCommand {
    /**
     * @brief Parameterized constructor
     * @param in : Parcel type
     */
    protected IgnitionStatusNotification(Parcel in) {
        super(in);
    }

    /**
     * @brief constructor
     */
    public IgnitionStatusNotification() {

        entryLog();
        super.setCmd(CpuCommandConstants.CMD_SYSTEM_SETTING);
        super.setSubCmd(CpuCommandConstants.SUBCMD_IGN_STATUS_NOTIFICATION);
        exitLog();
    }
}
