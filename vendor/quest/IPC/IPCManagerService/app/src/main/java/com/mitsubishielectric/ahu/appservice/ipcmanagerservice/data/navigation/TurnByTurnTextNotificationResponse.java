/**
 * @file       TurnByTurnTextNotificationResponse.java
 * @brief      This class inherits the functionality of AbstractCommand class and is used to
 *             generate command related to turn by turn text notification response.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED.
 * @author     Fayaz Nizar
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.navigation;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.VCpuCommands;


/**
 * @brief This class inherits the functionality of AbstractCommand class and is used to generate
 *        command related to comfort enable act notification.
 */
public class TurnByTurnTextNotificationResponse extends AbstractCommand {
    /**
     * @brief Parameterized constructor.
     * @param in : Parcel type.
     */
    protected TurnByTurnTextNotificationResponse(Parcel in) {
        super(in);
    }

    /**
     * @brief Default constructor.
     */
    public TurnByTurnTextNotificationResponse() {

        entryLog();
        super.setCmd(VCpuCommands.CMD_NAVIGATION_FUNC);
        super.setSubCmd(VCpuCommands.SUBCMD_CMD_TBT_RESPONSE);
        exitLog();
    }
}
