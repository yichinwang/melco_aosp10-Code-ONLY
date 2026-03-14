/**
 * @file       ClusterDisplayInfoNotificationResponse.java
 * @brief      This class inherits the functionality of AbstractCommand class and is used to
 *             generate command related to clustr display response.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.VCpuCommands;

/**
 * @brief This class inherits the functionality of AbstractCommand class and is used to generate
 *        command related to clustr display response for MX vehicle.
 */
public class ClusterDisplayInfoNotificationResponse extends AbstractCommand {
    /**
     * @brief Parameterized constructor.
     * @param in : Parcel type.
     */
    protected ClusterDisplayInfoNotificationResponse(Parcel in) {
        super(in);
    }

    /**
     * @brief Default constructor.
     */
    public ClusterDisplayInfoNotificationResponse() {
        entryLog();
        super.setCmd(VCpuCommands.CMD_TELEMATICS_MESSAGE);
        super.setSubCmd(VCpuCommands.SUBCMD_CMD_TELEMATIC_RESPONSE_FOR_MX);
        exitLog();
    }
}
