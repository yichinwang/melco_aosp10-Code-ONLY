/**
 * @file        ManualDisplayModeBrightnessSetRequestCommand.java
 * @brief       This class inherits the functionality of AbstractCommand class and is used to
 *              generate command related to Manual Display Mode Brightness Set Request.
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
 *        command related to Manual Display Mode Brightness Set Request.
 */
public class ManualDisplayModeBrightnessSetRequestCommand extends AbstractCommand {

    /**
     * @brief Parameterized constructor
     * @param in : Parcel type
     */
    protected ManualDisplayModeBrightnessSetRequestCommand(Parcel in) {
        super(in);
    }

    /**
     * @brief constructor
     */
    public ManualDisplayModeBrightnessSetRequestCommand(byte[] data) {
        entryLog();
        super.setCmd(VCpuCommands.CMD_SYSTEM_SETTING);
        super.setSubCmd(VCpuCommands.SUBCMD_MANUAL_DISPLAY_BRIGHTNESS_SET_REQUEST);
        super.setData(data);
        exitLog();
    }

}
