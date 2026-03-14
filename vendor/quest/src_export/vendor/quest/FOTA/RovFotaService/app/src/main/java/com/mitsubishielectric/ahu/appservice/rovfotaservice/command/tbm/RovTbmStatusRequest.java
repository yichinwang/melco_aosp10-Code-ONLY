/**
 * @file RovTbmStatusRequest.java
 * @brief This class inherits AbstractCommand class for generating
 * the tbm status request command
 * @copyright COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Ebin Joy
 */

package com.mitsubishielectric.ahu.appservice.rovfotaservice.command.tbm;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.rovfotaservice.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.cpucom.RovFotaCpuCommands;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief This class used for sending tbm status request to VCPU.
 */
public class RovTbmStatusRequest extends AbstractCommand {
    /**
     * @param in : Parcel type
     * @brief Constructor method of class RovTbmStatusRequest with Parcel parameter.
     */
    protected RovTbmStatusRequest(Parcel in) {
        super(in);
    }

    /**
     * @brief Constructor used to setup Command and SubCommand for tbm status request
     */
    public RovTbmStatusRequest() {
        TraceLog.entryLog();
        super.setCmd(RovFotaCpuCommands.CMD_TBM_STATUS_REQUEST);
        super.setSubCmd(RovFotaCpuCommands.SUBCMD_TBM_STATUS_REQUEST);
        TraceLog.exitLog();
    }
}
