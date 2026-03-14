/**
 * @file      StatusTbmRequestWL.java
 * @brief     This class inherits the functionality of AbstractCommand class and is used to
 *            generate command related to setting status change request.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Elakiya R
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cpucom.VCpuCommands;

/**
 * @brief This class inherits the functionality of AbstractCommand class and is used to generate
 *          command related to setting status change request.
 */
public class StatusTbmRequestWl extends AbstractCommand {


    /**
     * @brief Parameterized constructor
     * @param in : Parcel type
     */
    protected StatusTbmRequestWl(Parcel in) {
        super(in);
    }

    /**
     * @brief  Default constructor
     */
    public StatusTbmRequestWl() {
        entryLog();
        super.setCmd(VCpuCommands.CMD_STATUS_TBM_REQUEST);
        super.setSubCmd(VCpuCommands.SUBCMD_STATUS_TBM_RESPONSE_WL);
        exitLog();
    }

}
