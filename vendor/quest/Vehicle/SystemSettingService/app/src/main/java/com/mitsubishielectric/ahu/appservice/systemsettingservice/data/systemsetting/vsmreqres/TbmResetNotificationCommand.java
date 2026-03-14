/**
 * @file        TelematicServiceSetupRequestCommand.java
 * @brief       This class inherits the functionality of AbstractCommand class and is used to
 *              generate command related to TBM Reset Notification.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Magesh Gopal
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cpucom.VCpuCommands;




/**
 * @brief This class inherits the functionality of AbstractCommand class and is used to generate
 *        command related to TBM Reset Notification.
 */
public class TbmResetNotificationCommand extends AbstractCommand {

    /**
     * @brief Parameterized constructor
     * @param in : Parcel type
     */
    protected TbmResetNotificationCommand(Parcel in) {
        super(in);
    }

    /**
     * @brief constructor
     */
    public TbmResetNotificationCommand() {
        entryLog();
        super.setCmd(VCpuCommands.CMD_VFUNC);
        super.setSubCmd(VCpuCommands.CMD_TBM_RESET_NOTIFICATION);
        exitLog();
    }
}
