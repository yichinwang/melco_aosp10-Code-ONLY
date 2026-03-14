/**
 * @file      TelematicsRadioB7SettingRequest.java
 * @brief     This class inherits the functionality of AbstractCommand class and is used to
 *            generate command related to setting status change request.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Nagarjuna
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VCpuCommands;

/**
 * @brief This class inherits the functionality of AbstractCommand class and is used to generate
 *          command related to setting status change request.
 */
public class TelematicsRadioB7SettingRequest extends AbstractCommand {

    /**
     * @brief Parameterized constructor
     */
    public TelematicsRadioB7SettingRequest() {

        entryLog();
        super.setCmd(VCpuCommands.CMD_VFUNC);
        super.setSubCmd(VCpuCommands.SUBCMD_TELEMATICS_RADIO_B7_SETTING_REQ);
        exitLog();
    }

    /**
     * @brief Method to assign the request data.
     * @param telematicsRaioB7Req : telematics radio b7 object.
     */
    public void assignRadioB7RequestData(TelematicsRadioB7Req telematicsRaioB7Req) {
        entryLog();
        super.setData(fillData(telematicsRaioB7Req));
        exitLog();
    }

    /**
     * @brief Method to fill the data related to Telematic radio b7.
     * @param telematicsRaioB7Req : telematics radio b7 req.
     * @return byte[] : byte array
     */
    private byte[] fillData(TelematicsRadioB7Req telematicsRaioB7Req) {

        entryLog();
        byte[] radiob7SettingData = new byte[]{

                telematicsRaioB7Req.getRearAuto(),
                telematicsRaioB7Req.getRearHvacSwRq(),
                telematicsRaioB7Req.getRearModePanel(),
                telematicsRaioB7Req.getRearModeFloor(),
                telematicsRaioB7Req.getRearLock(),
                telematicsRaioB7Req.getRearSync(),
        };

        exitLog();
        return radiob7SettingData;
    }

}
