/**
 * @file RovDoorStatusNotification.java
 * @brief This class inherits AbstractCommand class for generating
 * the door status notification command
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
 * @brief This class used for subscribing door status notifications from VCPU.
 */
public class RovDoorStatusNotification extends AbstractCommand {

    /**
     * @param in : Parcel type
     * @brief Constructor method of class RovDoorStatusNotification with Parcel parameter.
     */
    public RovDoorStatusNotification(Parcel in) {
        super(in);
    }

    /**
     * @brief constructor used to get notification for door status notification result
     */
    public RovDoorStatusNotification() {
        TraceLog.entryLog();
        super.setCmd(RovFotaCpuCommands.CMD_DOOR_STATUS_REQUEST);
        super.setSubCmd(RovFotaCpuCommands.SUBCMD_DOOR_STATUS_NOTIFICATION);
        TraceLog.exitLog();
    }

}
