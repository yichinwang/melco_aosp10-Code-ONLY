/**
 * @file       DcmDMsgStatusNotification.java
 * @brief      This class inherits the functionality of AbstractCommand class and is used to
 *             generate command related to Dcm_D_Msg status change request.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED.
 * @author     Jyothi
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VCpuCommands;

/**
 * @brief This class inherits the functionality of AbstractCommand class and is used to generate
 *         command related to Dcm_D_Msg GuideLine request.
 */

public class DcmDMsgStatusNotification extends  AbstractCommand {
    /**
     * @brief Parameterized constructor
     * @param in : Parcel type
     */
    protected  DcmDMsgStatusNotification(Parcel in) {
        super(in);
    }

    /**
     * @brief constructor
     */
    public  DcmDMsgStatusNotification() {

        entryLog();
        super.setCmd(VCpuCommands.CMD_DCM_D_MSG_SETTING);
        super.setSubCmd(VCpuCommands.SUBCMD_DCM_D_MSG_STATUS_NOTIFICATION);
        exitLog();
    }
}
