/**
 * @file       BhBcm2StatusGettingRequest.java
 * @brief      This class inherits the functionality of AbstractCommand class and is used to
 *             generate command related to Ignition status change request.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED.
 * @author     Sarita
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.timeandatecommand;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cpucom.VCpuCommands;

/**
 * @brief This class inherits the functionality of AbstractCommand class and is used to generate
 *         command related to External temperature request.
 */
public class BhBcm2StatusGettingRequest extends AbstractCommand {

    /**
     * @brief Parameterized constructor
     * @param in : Parcel type
     */
    protected BhBcm2StatusGettingRequest(Parcel in) {
        super(in);
    }

    /**
     * @brief Parameterized constructor
     */
    public BhBcm2StatusGettingRequest() {

        entryLog();
        super.setCmd(VCpuCommands.CMD_SYSTEM_SETTING);
        super.setSubCmd(VCpuCommands.SUBCMD_BH_BCM2_STATUS_GETTING_REQ);
        exitLog();
    }
}
