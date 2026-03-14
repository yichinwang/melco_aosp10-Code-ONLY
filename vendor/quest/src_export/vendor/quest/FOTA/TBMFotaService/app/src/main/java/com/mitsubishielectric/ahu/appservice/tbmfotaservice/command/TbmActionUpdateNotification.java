/**
 * @file      TbmActionUpdateNotification.java
 * @brief     This class inherits AbstractCommand class for generating
 *            TBM update request commands
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Nidheesh
 */

package com.mitsubishielectric.ahu.appservice.tbmfotaservice.command;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.tbmfotaservice.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.tbmfotaservice.cpucom.TbmFotaCpuCommands;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief This class used for sending TbmUpdateStatus notification actions to VCPU.
 */
public class TbmActionUpdateNotification extends AbstractCommand {
    /**
     * @brief Constructor method of class TbmActionUpdateNotification with Parcel parameter.
     *
     * @param in : Parcel type
     */
    protected TbmActionUpdateNotification(Parcel in) {
        super(in);
    }


    /**
     * Constructor method of class TbmActionUpdateNotification with int parameter.
     *
     * @param updateAction - Update Action type.
     */
    public TbmActionUpdateNotification(int updateAction) {

        TraceLog.entryLog();
        super.setCmd(TbmFotaCpuCommands.CMD_TBM_UPDATE_STATUS_REQUEST);
        super.setSubCmd(TbmFotaCpuCommands.SUBCMD_TBM_FOTA_ACTION_UPDATE_NOTIFICATION);
        super.setData(new byte[]{(byte) updateAction});
        TraceLog.exitLog();
    }
}
