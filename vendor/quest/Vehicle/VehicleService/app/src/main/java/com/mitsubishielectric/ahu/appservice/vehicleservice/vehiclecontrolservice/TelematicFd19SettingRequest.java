/**
 * @file      TelematicFd19SettingRequest.java
 * @brief     This class inherits the functionality of AbstractCommand class and is used to
 *            generate command related to telematic vehicle fd19 request.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Binet B
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VCpuCommands;


/**
 * @brief This class inherits the functionality of AbstractCommand class and is used to
 *        generate command related to telematic fd19 request.
 */
public class TelematicFd19SettingRequest extends AbstractCommand {

    /**
     * Default Constructor.
     */
    public TelematicFd19SettingRequest() {
        entryLog();
        super.setCmd(VCpuCommands.CMD_VFUNC);
        super.setSubCmd(VCpuCommands.SUB_CMD_TELEMATIC_FD19_SETTING_REQ);
        exitLog();
    }

    /**
     * @brief Parameterized constructor.
     */
    public TelematicFd19SettingRequest(TelematicFd19Request telematicFd19Request) {
        entryLog();
        super.setCmd(VCpuCommands.CMD_VFUNC);
        super.setSubCmd(VCpuCommands.SUB_CMD_TELEMATIC_FD19_SETTING_REQ);
        super.setData(fillData(telematicFd19Request));
        exitLog();
    }

    /**
     * @brief Method to fill the data.
     * @param telematicFd19Request : telematic fd19 request.
     * @return byte[] : byte array
     */
    private byte[] fillData(TelematicFd19Request telematicFd19Request) {
        entryLog();
        byte[] telematicFd19SettingData = new byte[]{telematicFd19Request.getBedLoweringStatus()};
        exitLog();
        return telematicFd19SettingData;
    }
}
