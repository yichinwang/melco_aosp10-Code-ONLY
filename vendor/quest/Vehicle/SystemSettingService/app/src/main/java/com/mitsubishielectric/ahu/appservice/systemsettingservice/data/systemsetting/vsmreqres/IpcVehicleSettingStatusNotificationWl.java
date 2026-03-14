/**
 * @file      IpcVehicleSettingStatusNotificationWl.java
 * @brief     This class inherits the functionality of AbstractCommand class and is used to
 *            generate command related to setting status change notification.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Devaraju B S
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cpucom.VCpuCommands;


/**
 * @brief This class inherits the functionality of AbstractCommand class and is used to generate
 *         command related to setting status change notification.
 */

public class IpcVehicleSettingStatusNotificationWl extends AbstractCommand {

    /**
     * @brief Parameterized constructor
     * @param in : Parcel type
     */
    protected IpcVehicleSettingStatusNotificationWl(Parcel in) {
        super(in);
    }


    /**
     * @brief Parameterized constructor
     */
    public IpcVehicleSettingStatusNotificationWl() {

        entryLog();
        super.setCmd(VCpuCommands.CMD_VFUNC);
        super.setSubCmd(VCpuCommands.SUBCMD_IPC_VEHICLE_SETTING_STATUS_NOTIFICATION_WL);
        exitLog();
    }


}
