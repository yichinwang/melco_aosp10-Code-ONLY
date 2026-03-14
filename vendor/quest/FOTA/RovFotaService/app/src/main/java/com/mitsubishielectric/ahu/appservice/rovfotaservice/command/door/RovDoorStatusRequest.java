/**
 * @file RovDoorStatusRequest.java
 * @brief This class inherits AbstractCommand class for generating
 * the status request command
 * @copyright COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Ebin Joy
 */

package com.mitsubishielectric.ahu.appservice.rovfotaservice.command.door;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.rovfotaservice.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.cpucom.RovFotaCpuCommands;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief This class used for sending RovDoorStatus request to VCPU.
 */
public class RovDoorStatusRequest extends AbstractCommand {
    /**
     * @param in : Parcel type
     * @brief Constructor method of class RovDoorStatusRequest with Parcel parameter.
     */
    protected RovDoorStatusRequest(Parcel in) {
        super(in);
    }


    /**
     * @brief Constructor used to setup Command and SubCommand for rov update request
     */
    public RovDoorStatusRequest() {
        TraceLog.entryLog();
        super.setCmd(RovFotaCpuCommands.CMD_DOOR_STATUS_REQUEST);
        super.setSubCmd(RovFotaCpuCommands.SUBCMD_DOOR_STATUS_REQUEST);
        TraceLog.exitLog();
    }
}
