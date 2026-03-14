/**
 * @file      IpcVehicleSetting4StatusGettingRequest.java
 * @brief     This class inherits the functionality of AbstractCommand class and is used to
 *            generate command related to IPC vehicle setting4 status getting request.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Suvindas E
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VCpuCommands;

/**
 * @brief This class inherits the functionality of AbstractCommand class and is used to
 *        generate command related to IPC vehicle setting4 status getting request.
 */
public class IpcVehicleSetting4StatusGettingRequest extends AbstractCommand {

    /**
     * @brief Parameterized Constructor
     * @param in : Parcel type
     * @brief Parameterized constructor
     */
    protected IpcVehicleSetting4StatusGettingRequest(Parcel in) {
        super(in);
    }

    /**
     * @brief Constructor
     */
    public IpcVehicleSetting4StatusGettingRequest() {
        entryLog();
        super.setCmd(VCpuCommands.CMD_VFUNC);
        super.setSubCmd(VCpuCommands.SUB_CMD_IPC_VEHICLE_SETTING4_STATUS_GETTING_REQ);
        exitLog();
    }
}
