/**
 * @file        VehicleInfoMessageGetRequestCommand.java
 * @brief       This class inherits the functionality of AbstractCommand class and is used to
 *              generate command related to Vehicle Info Message Get Request.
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
 *        command related to Vehicle Info Message Get Request.
 */
public class VehicleInfoMessageGetRequestCommand extends AbstractCommand {

    /**
     * @brief Parameterized constructor
     * @param in : Parcel type
     */
    protected VehicleInfoMessageGetRequestCommand(Parcel in) {
        super(in);
    }

    /**
     * @brief constructor
     */
    public VehicleInfoMessageGetRequestCommand() {
        entryLog();
        super.setCmd(VCpuCommands.CMD_VEHICLE_INFO);
        super.setSubCmd(VCpuCommands.SUBCMD_DAY_NIGHT_MODE_GET_REQUEST);
        exitLog();
    }
}
