/**
 * @file        TelematicServiceSetupRequestCommand.java
 * @brief       This class inherits the functionality of AbstractCommand class and is used to
 *              generate command related to Geolocation Get Request.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Magesh Gopal
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cpucom.VCpuCommands;

/**
 * @brief This class inherits the functionality of AbstractCommand class and is used to generate
 *        command related to Telamatic Service Setup Request.
 */

public class TelematicServiceSetupRequestCommand extends AbstractCommand {
    /**
     * @brief Parameterized constructor
     * @param in : Parcel type
     */
    protected TelematicServiceSetupRequestCommand(Parcel in) {
        super(in);
    }

    /**
     * @brief constructor
     */
    public TelematicServiceSetupRequestCommand() {
        entryLog();
        super.setCmd(VCpuCommands.CMD_TELEMATIC_SERVICE_SETUP);
        super.setSubCmd(VCpuCommands.CMD_TELEMATIC_SERVICE_SETUP_REQUEST);
        exitLog();
    }

    /**
     * @brief Parameterized constructor
     */
    public TelematicServiceSetupRequestCommand(TelematicServiceSetupRequestStructure
                                                telematicServiceSetupRequestStructure) {

        entryLog();
        super.setCmd(VCpuCommands.CMD_TELEMATIC_SERVICE_SETUP);
        super.setSubCmd(VCpuCommands.CMD_TELEMATIC_SERVICE_SETUP_REQUEST);
        super.setData(fillData(telematicServiceSetupRequestStructure));
        exitLog();
    }

    /**
     * @brief Method to fill the data.
     * @param privacyModeReq : telematic service setup request.
     * @return byte[] : byte array
     */
    private byte[] fillData(TelematicServiceSetupRequestStructure privacyModeReq) {

        entryLog();
        byte[] vehicleSettingData = new byte[] {
                privacyModeReq.getClearPersonalData(),
                privacyModeReq.getPrivacyMode(),
                privacyModeReq.getRestoreApp(),
                privacyModeReq.getRestoreDefaultSetting() };
        exitLog();
        return vehicleSettingData;
    }

}
