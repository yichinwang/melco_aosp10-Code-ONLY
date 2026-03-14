package com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VCpuCommands;

public class GwLinCI4StatusNotification extends AbstractCommand {
    /**
     * @param in : Parcel type
     * @brief Parameterized constructor
     */
    public GwLinCI4StatusNotification(Parcel in) {
        super(in);
    }

    /**
     * @brief Parameterized constructor
     */
    public GwLinCI4StatusNotification() {
        entryLog();
        super.setCmd(VCpuCommands.CMD_VFUNC);
        super.setSubCmd(VCpuCommands.SUBCMD_GW_LIN_C_I4_STATUS_NOTIFICATION);
        exitLog();
    }
}
