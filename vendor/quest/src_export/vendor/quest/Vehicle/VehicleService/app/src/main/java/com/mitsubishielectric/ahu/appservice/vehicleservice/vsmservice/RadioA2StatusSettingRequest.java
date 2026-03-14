/**
 * @file      RadioA2StatusSettingRequest.java
 * @brief     This class is the structure for Radio A2 status setting request.
 * @copyright COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Swarna
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VCpuCommands;

/**
 * @brief This class inherits the functionality of AbstractCommand class and is used to generate
 *          command related to setting Radio_A2 status change request.
 */
public class RadioA2StatusSettingRequest extends AbstractCommand {

    /**
     * @brief Parameterized constructor
     */
    public RadioA2StatusSettingRequest(RadioA2Request radioA2Request) {
        entryLog();
        super.setCmd(VCpuCommands.CMD_VFUNC);
        super.setSubCmd(VCpuCommands.SUBCMD_RADIO_A2_STATUS_SETTING_REQUEST);
        super.setData(fillData(radioA2Request));
        exitLog();
    }


    /**
     * @brief Default constructor
     */
    public RadioA2StatusSettingRequest() {
        entryLog();
        super.setCmd(VCpuCommands.CMD_VFUNC);
        super.setSubCmd(VCpuCommands.SUBCMD_RADIO_A2_STATUS_SETTING_REQUEST);
        exitLog();
    }


    /**
     * @brief Method to fill the data.
     * @return byte[] : byte array
     */
    private byte[] fillData(RadioA2Request radioA2Request) {
        entryLog();
        byte[] radioA4SettingData = new byte[]{radioA2Request.getPowerSideStepReq()};
        exitLog();
        return radioA4SettingData;
    }
}