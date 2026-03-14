/**
 * @file RovUpdateStatusNotification.java
 * @brief This class inherits AbstractCommand class for generating
 * the rov update status notification command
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
 * @brief This class used for subscribing RovUpdateStatus notifications from VCPU.
 */
public class RovUpdateStatusNotification extends AbstractCommand {

    /**
     * @param in : Parcel type
     * @brief Constructor method of class RovUpdateStatusNotification with Parcel parameter.
     */
    public RovUpdateStatusNotification(Parcel in) {
        super(in);
    }

    /**
     * @brief constructor used to get notification for rov update status result
     */
    public RovUpdateStatusNotification() {
        TraceLog.entryLog();
        super.setCmd(RovFotaCpuCommands.CMD_ROV_UPDATE_STATUS_REQUEST);
        super.setSubCmd(RovFotaCpuCommands.SUBCMD_ROV_FOTA_UPDATE_STATUS_NOTIFICATION_REQUEST_RESULT);
        TraceLog.exitLog();
    }

}
