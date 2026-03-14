/**
 * @file        TripStatusChangeRequest.java
 * @brief       This class inherits the functionality of AbstractCommand class and is used to
 *              generate command related to trip status change request.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author      Jayadev
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.command;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceLogId;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VCpuCommands;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

/**
 * @brief  This class inherits the functionality of AbstractCommand class and is used to generate
 *         command related to trip status change request.
 */
public class TripStatusChangeRequest extends AbstractCommand {

    /**
     * Variable contains reference of LogUtility.
     */
    private LogUtility mLoggerInstance;

    /**
     * @brief Parameterized constructor
     * @param in : Parcel type
     */
    protected TripStatusChangeRequest(Parcel in) {
        super(in);
    }

    /**
     * @brief Parameterized constructor
     * @param tripId : Trip id.
     */
    public TripStatusChangeRequest(int tripId) {
        entryLog();
        super.setCmd(VCpuCommands.CMD_VFUNC);
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);

        if (tripId == VsmServiceInterfaceConstants.TripId.CURRENT_TRIP_ID) {
            super.setSubCmd(VCpuCommands.SUBCMD_TRIP_A_B_STATUS_CHANGE_REQUEST);
        } else if (tripId == VsmServiceInterfaceConstants.TripId.TRIP_A_ID) {
            super.setSubCmd(VCpuCommands.SUBCMD_TRIP_A_STATUS_CHANGE_REQUEST);
        } else if (tripId == VsmServiceInterfaceConstants.TripId.TRIP_B_ID) {
            super.setSubCmd(VCpuCommands.SUBCMD_TRIP_B_STATUS_CHANGE_REQUEST);
        } else {
            mLoggerInstance.warn(VehicleServiceLogId
                    .VEHICLE_SERVICE_INVALID_TRIP_ID_ON_STATUS_CHANGE, tripId);
        }
        exitLog();
    }
}
