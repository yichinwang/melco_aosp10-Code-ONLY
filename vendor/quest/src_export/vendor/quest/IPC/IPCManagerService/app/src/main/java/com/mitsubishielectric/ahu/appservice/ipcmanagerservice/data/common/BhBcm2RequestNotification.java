package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.VCpuCommands;

public class BhBcm2RequestNotification extends AbstractCommand {

    /**
     * @brief Parameterized constructor.
     * @param in : Parcel type.
     */
    protected BhBcm2RequestNotification(Parcel in) {
        super(in);
    }

    /**
     * @brief Default constructor.
     */
    public BhBcm2RequestNotification() {
        entryLog();
        super.setCmd(VCpuCommands.CMD_BH_BCM2_STATUS_NOTIFICATION);
        super.setSubCmd(VCpuCommands.SUBCMD_BH_BCM2_REQUEST_NOTIFICATION);
        exitLog();
    }
}
