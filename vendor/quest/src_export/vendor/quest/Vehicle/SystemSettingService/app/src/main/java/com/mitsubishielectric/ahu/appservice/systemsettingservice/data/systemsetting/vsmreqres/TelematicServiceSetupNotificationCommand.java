/**
 * @file        TelematicServiceSetupRequestCommand.java
 * @brief       This class inherits the functionality of AbstractCommand class and is used to
 *              generate command related to Geolocation Get Request.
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
 *        command related to Telematic Service setup Notification.
 */
public class TelematicServiceSetupNotificationCommand extends AbstractCommand {

    /**
     * @brief Parameterized constructor
     * @param in : Parcel type
     */
    protected TelematicServiceSetupNotificationCommand(Parcel in) {
        super(in);
    }

    /**
     * @brief constructor
     */
    public TelematicServiceSetupNotificationCommand() {
        entryLog();
        super.setCmd(VCpuCommands.CMD_TELEMATIC_SERVICE_SETUP);
        super.setSubCmd(VCpuCommands.CMD_TELEMATIC_SERVICE_SETUP_NOTIFICATION);
        exitLog();
    }
}
