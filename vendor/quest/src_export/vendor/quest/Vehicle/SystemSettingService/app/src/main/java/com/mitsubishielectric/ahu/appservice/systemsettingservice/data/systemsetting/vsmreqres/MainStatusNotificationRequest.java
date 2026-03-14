/**
 * @file        MainStatusNotificationRequest.java
 * @brief       This class inherits the functionality of AbstractCommand class and is used to
 *              generate command to request Settings Main Status.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Ramzi
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cpucom.VCpuCommands;

/**
 * @brief This class inherits the functionality of AbstractCommand class and is used to
 *        generate command to request Settings Main Status.
 */
public class MainStatusNotificationRequest extends AbstractCommand {

    /**
     * @brief Parameterized constructor
     * @param in : Parcel type
     */
    protected MainStatusNotificationRequest(Parcel in) {
        super(in);
    }

    /**
     * @brief Default constructor
     */
    public MainStatusNotificationRequest() {
        entryLog();
        super.setCmd(VCpuCommands.CMD_INTERACTION_STATUS);
        super.setSubCmd(VCpuCommands.SUBCMD_MAIN_STATUS_CHANGE_NOTIFICATION);
        exitLog();
    }

    /**
     * @brief Parameterized constructor
     * @param data : data in byte array
     */
    public MainStatusNotificationRequest(byte[] data) {
        entryLog();
        super.setCmd(VCpuCommands.CMD_INTERACTION_STATUS);
        super.setSubCmd(VCpuCommands.SUBCMD_MAIN_STATUS_CHANGE_NOTIFICATION);
        super.setData(data);
        exitLog();
    }
}
