/**
 * @file RovUpdateStatusRequest.java
 * @brief This class inherits AbstractCommand class for generating
 * the rov update status request command
 * @copyright COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Ebin Joy
 */

package com.mitsubishielectric.ahu.appservice.rovfotaservice.command;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.rovfotaservice.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.cpucom.RovFotaCpuCommands;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief This class used for sending TbmUpdateStatus request to VCPU.
 */
public class RovUpdateStatusRequest extends AbstractCommand {
    /**
     * @param in : Parcel type
     * @brief Constructor method of class RovUpdateStatusRequest with Parcel parameter.
     */
    protected RovUpdateStatusRequest(Parcel in) {
        super(in);
    }


    /**
     * @brief Constructor used to setup Command and SubCommand for rov update request
     */
    public RovUpdateStatusRequest() {

        TraceLog.entryLog();
        super.setCmd(RovFotaCpuCommands.CMD_ROV_UPDATE_STATUS_REQUEST);
        super.setSubCmd(RovFotaCpuCommands.SUBCMD_ROV_UPDATE_STATUS_REQUEST);
        TraceLog.exitLog();
    }
}
