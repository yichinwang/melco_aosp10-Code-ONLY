/**
 * @file      TbmUpdateStatusNotification.java
 * @brief     This class inherits AbstractCommand class for generating
 *            TBM update request commands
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
 * @brief This class used for sending TbmUpdateStatus request to VCPU.
 */
public class TbmUpdateStatusRequest extends AbstractCommand {
    /**
     * @brief Constructor method of class TbmUpdateStatusRequest with Parcel parameter.
     *
     * @param in : Parcel type
     */
    protected TbmUpdateStatusRequest(Parcel in) {
        super(in);
    }


    /**
     * @brief  Constructor used to setup Command and SubCommand for tbm update request
     */
    public TbmUpdateStatusRequest() {

        TraceLog.entryLog();
        super.setCmd(TbmFotaCpuCommands.CMD_TBM_UPDATE_STATUS_REQUEST);
        super.setSubCmd(TbmFotaCpuCommands.SUBCMD_TBM_UPDATE_STATUS_REQUEST);
        TraceLog.exitLog();
    }
}
