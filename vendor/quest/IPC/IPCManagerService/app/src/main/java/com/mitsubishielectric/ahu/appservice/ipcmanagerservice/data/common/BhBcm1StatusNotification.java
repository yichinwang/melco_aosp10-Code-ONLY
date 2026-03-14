/**
 * @file       BhBcm1StatusNotification.java
 * @brief      This class inherits the functionality of AbstractCommand class and is used to
 *             generate command related to BhBcm1 status change notification.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author     Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.VCpuCommands;

/**
 * @brief This class inherits the functionality of AbstractCommand class and is used to generate
 *         command related to BhBcm1 status change notification.
 */
public class BhBcm1StatusNotification extends AbstractCommand {

    /**
     * @brief Parameterized constructor.
     * @param in : Parcel type.
     */
    protected BhBcm1StatusNotification(Parcel in) {
        super(in);
    }

    /**
     * @brief Default constructor.
     */
    public BhBcm1StatusNotification() {

        entryLog();
        super.setCmd(VCpuCommands.CMD_BH_BCM1_STATUS_NOTIFICATION);
        super.setSubCmd(VCpuCommands.SUBCMD_BH_BCM1_STATUS_NOTIFICATION);
        exitLog();
    }
}
