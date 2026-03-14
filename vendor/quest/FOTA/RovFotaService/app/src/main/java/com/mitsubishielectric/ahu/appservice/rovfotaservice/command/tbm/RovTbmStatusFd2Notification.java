/**
 * @file RovTbmStatusFd2Notification.java
 * @brief This class inherits AbstractCommand class for generating
 * the tbm status notification command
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
 * @brief This class used for subscribing tbm status notifications from VCPU.
 */
public class RovTbmStatusFd2Notification extends AbstractCommand {

    /**
     * @param in : Parcel type
     * @brief Constructor method of class RovTbmStatusFd2Notification with Parcel parameter.
     */
    public RovTbmStatusFd2Notification(Parcel in) {
        super(in);
    }

    /**
     * @brief constructor used to get notification for tbm status notification result
     */
    public RovTbmStatusFd2Notification() {
        TraceLog.entryLog();
        super.setCmd(RovFotaCpuCommands.CMD_TBM_STATUS_REQUEST);
        super.setSubCmd(RovFotaCpuCommands.SUBCMD_TBM_STATUS_SCHEDULE_FD_2_NOTIFICATION);
        TraceLog.exitLog();
    }
}