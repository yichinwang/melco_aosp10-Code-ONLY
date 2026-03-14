/**
 * @file       IgnitionStatusRequest.java
 * @brief      This class inherits the functionality of AbstractCommand class and is used to
 *             generate command related to ignition status change request.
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
 *        command related to ignition status change request.
 */
public class IgnitionStatusRequest extends AbstractCommand {
    /**
     * @brief Parameterized constructor.
     * @param in : Parcel type.
     */
    protected IgnitionStatusRequest(Parcel in) {
        super(in);
    }

    /**
     * @brief Default constructor.
     */
    public IgnitionStatusRequest() {
        entryLog();
        super.setCmd(VCpuCommands.CMD_BH_BCM1_STATUS_NOTIFICATION);
        super.setSubCmd(VCpuCommands.SUBCMD_IGN_STATUS_REQUEST_CHEROKEE);
        exitLog();
    }
}
