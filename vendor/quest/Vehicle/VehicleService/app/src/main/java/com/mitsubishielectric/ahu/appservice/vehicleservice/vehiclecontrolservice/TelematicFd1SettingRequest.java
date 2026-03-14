/**
 * @file TelematicFd1SettingRequest.java
 * @brief This class is the structure for Telematic FD1 status setting request.
 * @copyright COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 *     ALL RIGHTS RESERVED.
 * @author Vivek V T
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VCpuCommands;

public class TelematicFd1SettingRequest extends AbstractCommand {

    /**
     * @brief Parameterized constructor
     */
    public TelematicFd1SettingRequest(TelematicFd1Request telematicFd1Request) {

        entryLog();
        super.setCmd(VCpuCommands.CMD_VFUNC);
        super.setSubCmd(VCpuCommands.SUB_CMD_TELEMATIC_FD1_SETTING_REQ);
        super.setData(fillData(telematicFd1Request));
        exitLog();
    }

    /**
     * @brief Default constructor
     */
    public TelematicFd1SettingRequest() {
        entryLog();
        super.setCmd(VCpuCommands.CMD_VFUNC);
        super.setSubCmd(VCpuCommands.SUB_CMD_TELEMATIC_FD1_SETTING_REQ);
        exitLog();
    }


    /**
     * @brief Method to fill the data.
     * @return byte[] : byte array
     */
    private byte[] fillData(TelematicFd1Request telematicFd1Request) {
        entryLog();
        byte[] telematicFd1SettingData = new byte[]{
            telematicFd1Request.getStfaFtAlertPress(),
            telematicFd1Request.getStfaRrAlertPress(),
        };
        exitLog();
        return telematicFd1SettingData;
    }
}
