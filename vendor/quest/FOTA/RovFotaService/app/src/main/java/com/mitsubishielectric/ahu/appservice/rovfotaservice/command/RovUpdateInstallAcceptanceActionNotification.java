/**
 * @file RovUpdateInstallAcceptanceActionNotification.java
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
 * @brief This class used for sending RovUpdate install acceptance status notification actions to VCPU.
 */
public class RovUpdateInstallAcceptanceActionNotification extends AbstractCommand {
    /**
     * @param in : Parcel type
     * @brief Constructor method of class RovUpdateInstallAcceptanceActionNotification with Parcel parameter.
     */
    protected RovUpdateInstallAcceptanceActionNotification(Parcel in) {
        super(in);
    }


    /**
     * @param updateInstallAction - Update install acceptance action type.
     * @brief Constructor method of class RovUpdateInstallAcceptanceActionNotification with int parameter.
     */
    public RovUpdateInstallAcceptanceActionNotification(int updateInstallAction) {

        TraceLog.entryLog();
        super.setCmd(RovFotaCpuCommands.CMD_ROV_UPDATE_STATUS_REQUEST);
        super.setSubCmd(RovFotaCpuCommands.SUBCMD_ROV_UPDATE_INSTALL_ACCEPTANCE_ACTION_NOTIFICATION);
        super.setData(new byte[]{(byte) updateInstallAction});
        TraceLog.exitLog();
    }
}
