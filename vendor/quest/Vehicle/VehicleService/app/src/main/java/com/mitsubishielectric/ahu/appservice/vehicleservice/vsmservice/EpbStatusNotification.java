/**
 * @file      EpbStatusNotification.java
 * @brief     This class inherits the functionality of AbstractCommand class and is used to
 *            generate command related to EPB status change notification.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Suresh Kispotta.
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VCpuCommands;

/**
 * @brief This class inherits the functionality of AbstractCommand class and is used to generate
 *         command related to EPB status change notification.
 */
public class EpbStatusNotification extends AbstractCommand {
    /**
     * @brief Parameterized constructor
     * @param in : Parcel type
     */
    protected EpbStatusNotification(Parcel in) {
        super(in);
    }

    /**
     * @brief Parameterized constructor
     */
    public EpbStatusNotification() {

        entryLog();
        super.setCmd(VCpuCommands.CMD_VFUNC);
        super.setSubCmd(VCpuCommands.EPB_MAINTENANCE_MODE_REQUEST_SUB_COMMAND);
        exitLog();
    }
}
