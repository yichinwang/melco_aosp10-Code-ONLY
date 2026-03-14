
/**
 * @file       VehicleSpeedInfoStatusNotification.java
 * @brief      This class inherits the functionality of AbstractCommand class and is used to generate
 *             command to get Vehicle speed info setting.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author     Merlin
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VCpuCommands;

/**
 * @brief This class inherits the functionality of AbstractCommand class and is used to generate
 *         command to get Vehicle speed info setting.
 */
public class VehicleSpeedInfoStatusNotification extends AbstractCommand {

    /**
     * @brief Parameterized constructor
     * @param in : Parcel type
     */
    public VehicleSpeedInfoStatusNotification(Parcel in) {
        super(in);
    }

    /**
     * @brief Parameterized constructor
     */
    public VehicleSpeedInfoStatusNotification() {

        entryLog();
        super.setCmd(VCpuCommands.CMD_VEHICLE_INFO_FUNC);
        super.setSubCmd(VCpuCommands.SUBCMD_VEHICLE_SPEED_NOTIFICATION);
        exitLog();
    }

}
