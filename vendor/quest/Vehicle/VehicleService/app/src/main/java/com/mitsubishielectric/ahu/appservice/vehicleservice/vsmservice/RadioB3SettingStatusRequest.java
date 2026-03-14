/**
 * @file RadioB3SettingStatusRequest.java
 * @brief This class is the structure for RadioB3SettingStatusRequest status setting request.
 * @copyright COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 *     ALL RIGHTS RESERVED.
 * @author Elakiya R
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VCpuCommands;


/**
 * @brief This class inherits the functionality of AbstractCommand class and is used to generate
 *          command related to setting RadioB3SettingStatusRequest  status change request.
 */
public class RadioB3SettingStatusRequest extends AbstractCommand {
    /**
     * @brief Parameterized constructor
     */
    public RadioB3SettingStatusRequest(RadioB3Request radioB3Request) {
        entryLog();
        super.setCmd(VCpuCommands.CMD_VFUNC);
        super.setSubCmd(VCpuCommands.SUBCMD_RADIO_B3_STATUS_SETTING_REQUEST);
        super.setData(fillData(radioB3Request));
        exitLog();
    }

    /**
     * @brief Default constructor
     */
    public RadioB3SettingStatusRequest() {
        entryLog();
        super.setCmd(VCpuCommands.CMD_VFUNC);
        super.setSubCmd(VCpuCommands.SUBCMD_RADIO_B3_STATUS_SETTING_REQUEST);
        exitLog();
    }

    /**
     * @param radioB3Request : RadioB3 Status req object.
     * @brief Method to assign the request data.
     */
    public void assignRequestData(RadioB3Request radioB3Request) {
        entryLog();
        super.setData(fillData(radioB3Request));
        exitLog();
    }

    /**
     * @brief Method to fill the data.
     * @return byte[] : byte array
     */
    private byte[] fillData(RadioB3Request radioB3Request) {
        entryLog();
        byte[] radioB3RequestSettingData = new byte[]{radioB3Request.getThirdHeadRestReq()};
        exitLog();
        return radioB3RequestSettingData;
    }
}
