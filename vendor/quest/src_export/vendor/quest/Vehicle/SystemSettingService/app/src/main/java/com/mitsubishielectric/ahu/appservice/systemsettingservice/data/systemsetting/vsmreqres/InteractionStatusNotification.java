/**
 * @file        InteractionStatusNotification.java
 * @brief       This class inherits the functionality of AbstractCommand class and is used to
 *              generate command related to Interaction Status change notification.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Vivek V T
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cpucom.VCpuCommands;

/**
 * @brief This class inherits the functionality of AbstractCommand class and is used to
 *        generate command related to Interaction Status change notification.
 */
public class InteractionStatusNotification extends AbstractCommand {

    /**
     * @brief Parameterized constructor
     * @param in : Parcel type
     */
    protected InteractionStatusNotification(Parcel in) {
        super(in);
    }

    /**
     * @brief Default constructor
     */
    public InteractionStatusNotification() {
        entryLog();
        super.setCmd(VCpuCommands.CMD_INTERACTION_STATUS);
        super.setSubCmd(VCpuCommands.SUBCMD_INTERACTION_STATUS_CHANGE_NOTIFICATION);
        exitLog();
    }
}
