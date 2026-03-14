/**
 * @file      TbmUpdateStatusNotification.java
 * @brief     This class inherits AbstractCommand class for generating the status notification command
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Sreejith S
 */

package com.mitsubishielectric.ahu.appservice.tbmfotaservice.command;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.tbmfotaservice.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.tbmfotaservice.cpucom.TbmFotaCpuCommands;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief This class used for subscribing TbmUpdateStatus notifications from VCPU.
 */
public class TbmUpdateStatusNotification extends AbstractCommand {

    /**
     * @brief Constructor method of class TbmUpdateStatusNotification with Parcel parameter.
     *
     * @param in : Parcel type
     */
    public TbmUpdateStatusNotification(Parcel in) {
        super(in);
    }

    /**
     * @brief constructor used to get notification for tbm update status result
     */
    public TbmUpdateStatusNotification() {

        TraceLog.entryLog();
        super.setCmd(TbmFotaCpuCommands.CMD_TBM_UPDATE_STATUS_REQUEST);
        super.setSubCmd(TbmFotaCpuCommands.SUBCMD_TBM_FOTA_UPDATE_STATUS_REQUEST_RESULT);
        TraceLog.exitLog();
    }

}
