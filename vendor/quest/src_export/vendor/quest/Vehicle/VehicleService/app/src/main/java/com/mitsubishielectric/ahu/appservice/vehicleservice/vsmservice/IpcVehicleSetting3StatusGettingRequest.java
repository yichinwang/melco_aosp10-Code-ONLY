/**
 * @file      IpcVehicleSetting3StatusGettingRequest.java
 * @brief     This class inherits the functionality of AbstractCommand class and is used to
 *            generate command related to IPC vehicle setting3 status getting request.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Jayadev Sirurmath
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VCpuCommands;

/**
 * @brief This class inherits the functionality of AbstractCommand class and is used to
 *        generate command related to IPC vehicle setting3 status getting request.
 */
public class IpcVehicleSetting3StatusGettingRequest extends AbstractCommand {

    /**
     * @brief Parameterized Constructor
     * @param in : Parcel type
     * @brief Parameterized constructor
     */
    protected IpcVehicleSetting3StatusGettingRequest(Parcel in) {
        super(in);
    }

    /**
     * @brief Constructor
     */
    public IpcVehicleSetting3StatusGettingRequest() {
        entryLog();
        super.setCmd(VCpuCommands.CMD_VFUNC);
        super.setSubCmd(VCpuCommands.SUB_CMD_IPC_VEHICLE_SETTING3_STATUS_GETTING_REQ);
        exitLog();
    }
}
