/**
 * @file RovUpdateScheduledInstallActionNotification.java
 * @brief This class inherits AbstractCommand class for generating
 * the rov scheduled update status request command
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
 * @brief This class used for sending RovUpdate install schedule status notification actions to VCPU.
 */
public class RovUpdateScheduledInstallActionNotification extends AbstractCommand {
    /**
     * @param in : Parcel type
     * @brief Constructor method of class RovUpdateInstallAcceptanceActionNotification with Parcel parameter.
     */
    protected RovUpdateScheduledInstallActionNotification(Parcel in) {
        super(in);
    }


    /**
     * @param scheduledTimeMsb - Update - scheduled time's MSB.
     * @param scheduledTimeLsb - Update - scheduled time's LSB.
     * @brief Constructor method of class RovUpdateScheduledInstallActionNotification with int parameter.
     */
    public RovUpdateScheduledInstallActionNotification(int scheduledTimeMsb, int scheduledTimeLsb) {

        TraceLog.entryLog();
        super.setCmd(RovFotaCpuCommands.CMD_ROV_UPDATE_STATUS_REQUEST);
        super.setSubCmd(RovFotaCpuCommands.SUBCMD_ROV_UPDATE_SCHEDULE_INSTALL_ACTION_NOTIFICATION);
        super.setData(new byte[]{(byte) scheduledTimeMsb, (byte) scheduledTimeLsb});
        TraceLog.exitLog();
    }
}
