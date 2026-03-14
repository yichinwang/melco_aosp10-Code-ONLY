/**
 * @file        InteractionStatusRequest.java
 * @brief       This class inherits the functionality of AbstractCommand class and is used to
 *              generate command to request Settings Interaction Status.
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
 *        generate command to request Settings Interaction Status.
 */
public class InteractionStatusRequest extends AbstractCommand {


    /**
     * @brief Parameterized constructor
     * @param in : Parcel type
     */
    protected InteractionStatusRequest(Parcel in) {
        super(in);
    }

    /**
     * @brief Default constructor
     */
    public InteractionStatusRequest() {
        entryLog();
        super.setCmd(VCpuCommands.CMD_INTERACTION_STATUS);
        super.setSubCmd(VCpuCommands.SUBCMD_INTERACTION_STATUS_REQUEST);
        exitLog();
    }

}
