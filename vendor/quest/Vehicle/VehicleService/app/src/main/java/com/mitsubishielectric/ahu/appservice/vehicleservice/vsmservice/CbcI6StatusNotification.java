/**
 * @file CbcI6StatusNotification.java
 * @brief This class inherits the functionality of AbstractCommand class and is used to
 *     generate command related to Cbc_I6 status change notification.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *     ALL RIGHTS RESERVED.
 * @author Aby
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VCpuCommands;


/**
 * @brief This class inherits the functionality of AbstractCommand class and is used to generate
 *         command related to Cbc_I6 status change notification.
 */
public class CbcI6StatusNotification extends AbstractCommand {


    /**
     * @brief Parameterized constructor
     * @param in : Parcel type
     */
    protected CbcI6StatusNotification(Parcel in) {
        super(in);
    }

    /**
     * @brief constructor
     */
    public CbcI6StatusNotification() {
        entryLog();
        super.setCmd(VCpuCommands.CMD_CBC_I6_SETTING);
        super.setSubCmd(VCpuCommands.SUBCMD_CBC_I6_STATUS_NOTIFICATION);
        exitLog();
    }
}
