/**
 * @file       ComfortEnableActRequest.java
 * @brief      This class inherits the functionality of AbstractCommand class and is used to
 *             generate command related to comfort enable act request.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.navigation;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.VCpuCommands;

/**
 * @brief This class inherits the functionality of AbstractCommand class and is used to generate
 *        command related to comfort enable act request.
 */
public class ComfortEnableActRequest extends AbstractCommand {
    /**
     * @brief Parameterized constructor.
     * @param in : Parcel type.
     */
    protected ComfortEnableActRequest(Parcel in) {
        super(in);
    }

    /**
     * @brief Default constructor.
     */
    public ComfortEnableActRequest() {
        entryLog();
        super.setCmd(VCpuCommands.CMD_NAVIGATION_FUNC);
        super.setSubCmd(VCpuCommands.SUBCMD_COMFORT_ENABLE_REQ);
        exitLog();
    }
}
