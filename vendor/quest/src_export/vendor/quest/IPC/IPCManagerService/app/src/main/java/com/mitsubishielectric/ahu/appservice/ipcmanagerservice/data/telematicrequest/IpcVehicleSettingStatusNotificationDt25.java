/**
 * @file      IpcVehicleSettingStatusNotificationDt25.java
 * @brief     This class inherits the functionality of AbstractCommand class and is used to
 *            generate command related to setting status change notification.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Akshay K B
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicrequest;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.VCpuCommands;


/**
 * @brief This class inherits the functionality of AbstractCommand class and is used to generate
 *         command related to setting status change notification.
 */
public class IpcVehicleSettingStatusNotificationDt25 extends AbstractCommand {
    /**
     * @brief Parameterized constructor
     * @param in : Parcel type
     */
    protected IpcVehicleSettingStatusNotificationDt25(Parcel in) {
        super(in);
    }


    /**
     * @brief Parameterized constructor
     */
    public IpcVehicleSettingStatusNotificationDt25() {
        entryLog();
        super.setCmd(VCpuCommands.CMD_TELEMATICS_REQUEST);
        super.setSubCmd(VCpuCommands.SUB_CMD_IPC_VEHICLE_SETTING2_STATUS_NOTIFICATION_DT25);
        exitLog();
    }


}

