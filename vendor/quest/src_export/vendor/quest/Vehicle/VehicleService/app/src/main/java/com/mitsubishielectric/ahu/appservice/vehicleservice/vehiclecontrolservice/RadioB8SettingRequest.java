/**
 * @file      RadioB8SettingRequest.java
 * @brief     This class represents the structure for Radio B8 status setting request.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Merlin Thomas
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VCpuCommands;

/**
 * @brief This class represents the Getting request for Radio B8 setting status.
 */
public class RadioB8SettingRequest extends AbstractCommand {

    /**
     * @brief Parameterized constructor
     */
    public RadioB8SettingRequest(RadioB8Request radioB8Request) {

        entryLog();
        super.setCmd(VCpuCommands.CMD_VFUNC);
        super.setSubCmd(VCpuCommands.SUB_CMD_RADIO_B8_SETTING_REQ);
        super.setData(fillData(radioB8Request));
        exitLog();
    }

    /**
     * @brief Default constructor
     */
    public RadioB8SettingRequest() {
        entryLog();
        super.setCmd(VCpuCommands.CMD_VFUNC);
        super.setSubCmd(VCpuCommands.SUB_CMD_RADIO_B8_SETTING_REQ);
        exitLog();
    }


    /**
     * @brief Method to fill the data.
     * @return byte[] : byte array
     */
    private byte[] fillData(RadioB8Request radioB8Request) {
        entryLog();
        byte[] radioB8SettingData = new byte[]{
                radioB8Request.getStfaFtAlertPress(),
                radioB8Request.getStfaRrAlertPress(),
        };
        exitLog();
        return radioB8SettingData;
    }

}
