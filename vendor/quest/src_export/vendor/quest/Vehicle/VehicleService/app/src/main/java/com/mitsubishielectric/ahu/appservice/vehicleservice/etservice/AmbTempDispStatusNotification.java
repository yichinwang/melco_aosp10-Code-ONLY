/**
 * @file       AmbTempDispStatusNotification.java
 * @brief  This class inherits the functionality of AbstractCommand class and is used to
 *              generate command related to AmbTempDispStatus change notification.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author     Sreelakshmi Aravindan
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.etservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VCpuCommands;


/**
 * @brief This class inherits the functionality of AbstractCommand class and is used to generate
 *         command related to AmbTempDispStatusGettingRequest.
 */
public class AmbTempDispStatusNotification extends AbstractCommand {

    /**
     * @brief Parameterized constructor
     * @param in : Parcel type
     */
    public AmbTempDispStatusNotification(Parcel in) {
        super(in);
    }

    /**
     * @brief Parameterized constructor
     */
    public AmbTempDispStatusNotification() {
        entryLog();
        super.setCmd(VCpuCommands.CMD_VFUNC);
        super.setSubCmd(VCpuCommands.SUBCMD_AMB_TEMP_DISP_STATUS_NOTIFICATION);
        exitLog();
    }


}
