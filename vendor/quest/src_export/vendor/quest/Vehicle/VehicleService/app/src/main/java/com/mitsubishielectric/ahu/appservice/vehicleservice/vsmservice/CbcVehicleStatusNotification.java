/**
 * @file CbcVehicleStatusNotification.java
 * @brief This class inherits the functionality of AbstractCommand class and is used to
 *     generate command related to CBC vehicle setting status notification.
 * @copyright COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *     ALL RIGHTS RESERVED
 * @author Vivek V T
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VCpuCommands;

public class CbcVehicleStatusNotification extends AbstractCommand {

    /**
     * @brief Parameterized constructor
     * @param in : Parcel type
     */
    protected CbcVehicleStatusNotification(Parcel in) {
        super(in);
    }

    /**
     * @brief Default constructor
     */
    public CbcVehicleStatusNotification() {
        entryLog();
        super.setCmd(VCpuCommands.CMD_CBC_VEHICLE_SETTING);
        super.setSubCmd(VCpuCommands.SUBCMD_CBC_VEHICLE_STATUS_NOTIFICATION);
        exitLog();
    }

}
