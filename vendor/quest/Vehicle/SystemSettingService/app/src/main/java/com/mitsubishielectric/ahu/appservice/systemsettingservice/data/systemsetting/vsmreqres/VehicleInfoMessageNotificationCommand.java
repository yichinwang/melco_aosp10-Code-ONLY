/**
 * @file        VehicleInfoMessageNotificationCommand.java
 * @brief       This class inherits the functionality of AbstractCommand class and is used to
 *              generate command related to Vehicle Info Message Notification.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Abhilash
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cpucom.VCpuCommands;

/**
 * @brief This class inherits the functionality of AbstractCommand class and is used to generate
 *        command related to Vehicle Info Message Notification.
 */
public class VehicleInfoMessageNotificationCommand extends AbstractCommand {
    /**
     * @brief Parameterized constructor
     * @param in : Parcel type
     */
    protected VehicleInfoMessageNotificationCommand(Parcel in) {
        super(in);
    }

    /**
     * @brief constructor
     */
    public VehicleInfoMessageNotificationCommand() {
        entryLog();
        super.setCmd(VCpuCommands.CMD_VEHICLE_INFO);
        super.setSubCmd(VCpuCommands.SUBCMD_DAY_NIGHT_MODE_CHANGE_NOTIFICATION);
        exitLog();
    }
}
