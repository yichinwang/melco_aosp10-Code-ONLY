package com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VCpuCommands;

/**
 * @brief This class represents the Getting request for FSM_A1 status.
 */
public class FsmA1GettingRequest extends AbstractCommand {

    /**
     * @param in : Parcel type
     * @brief Parameterized constructor
     */
    protected FsmA1GettingRequest(Parcel in) {
        super(in);
    }

    /**
     * @brief Default constructor
     */
    public FsmA1GettingRequest() {
        entryLog();
        super.setCmd(VCpuCommands.CMD_FSM_A1_SETTING);
        super.setSubCmd(VCpuCommands.SUBCMD_FSM_A1_REQ);
        exitLog();
    }
}
