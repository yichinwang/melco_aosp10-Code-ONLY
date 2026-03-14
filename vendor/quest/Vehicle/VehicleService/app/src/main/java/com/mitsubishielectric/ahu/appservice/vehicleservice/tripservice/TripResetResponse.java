/**
 * @file        TripResetResponse.java
 * @brief       This class inherits the functionality of AbstractCommand class and is used to
 *              generate command related to trip reset response.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jayadev
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.tripservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Parcel;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VCpuCommands;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

/**
 * @brief This class inherits the functionality of AbstractCommand class and is used to
 *        generate command related to trip reset response.
 */
public class TripResetResponse extends AbstractCommand {

    /**
     * @brief Parameterized constructor
     * @param in : Parcel type
     */
    protected TripResetResponse(Parcel in) {
        super(in);
    }

    /**
     * @brief Default constructor
     */
    public TripResetResponse(int tripId) {
        entryLog();
        super.setCmd(VCpuCommands.CMD_VFUNC);
        if (tripId == VsmServiceInterfaceConstants.TripId.TRIP_A_ID) {
            super.setSubCmd(VCpuCommands.SUBCMD_TRIP_A_RESET_RESPONSE);
        } else if (tripId == VsmServiceInterfaceConstants.TripId.TRIP_B_ID) {
            super.setSubCmd(VCpuCommands.SUBCMD_TRIP_B_RESET_RESPONSE);
        } else {
            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                    "TRIP RESPONSE, VALUE :" + tripId);
        }
        exitLog();
    }

}
