/**
 * @file        DisplayModeSetRequestCommand.java
 * @brief       This class inherits the functionality of AbstractCommand class and is used to
 *              generate command related to Display Mode Set Request.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jayadev
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cpucom.VCpuCommands;

/**
 * @brief This class inherits the functionality of AbstractCommand class and is used to generate
 *        command related to Display Mode Set Request.
 */
public class DisplayModeSetRequestCommand extends AbstractCommand {

    /**
     * @brief Parameterized constructor
     * @param in : Parcel type
     */
    protected DisplayModeSetRequestCommand(Parcel in) {
        super(in);
    }

    /**
     * @brief constructor
     */
    public DisplayModeSetRequestCommand(int value) {
        entryLog();
        super.setCmd(VCpuCommands.CMD_SYSTEM_SETTING);
        super.setSubCmd(VCpuCommands.SUBCMD_DISPLAY_MODE_SET_REQUEST);

        byte[] data = new byte[]{(byte) value};
        super.setData(data);

        exitLog();
    }

}
