/**
 * @file      TelematicsVehicleSettingRequest.java
 * @brief     This class inherits the functionality of AbstractCommand class and is used to
 *            generate command related to setting status change request.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Abhilash
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cpucom.VCpuCommands;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres.constant.VsmServiceConstants;

/**
 * @brief This class inherits the functionality of AbstractCommand class and is used to generate
 *          command related to setting status change request.
 */
public class TelematicsVehicleSettingRequest extends AbstractCommand {


    /**
     * @brief Parameterized constructor
     * @param in : Parcel type
     */
    protected TelematicsVehicleSettingRequest(Parcel in) {
        super(in);
    }

    /**
     * @brief  Default constructor
     */
    public TelematicsVehicleSettingRequest() {
        entryLog();
        super.setCmd(VCpuCommands.CMD_VFUNC);
        super.setSubCmd(VCpuCommands.SUBCMD_IPC_VEHICLE_SETTING_STATUS_GETTING_REQ);
        super.setData(new byte[VsmServiceConstants.DEFAULT_VALUE]);
        exitLog();
    }

}
