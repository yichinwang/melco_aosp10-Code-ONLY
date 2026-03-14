/**
 * @file       BcmFd10StatusNotification.java
 * @brief      This class inherits the functionality of AbstractCommand class and is used to
 *             generate command related to EC Mirror Status.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author     Jayadev Sirurmath
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VCpuCommands;

/**
 * @brief This class inherits the functionality of AbstractCommand class and is used to
 *        generate command related to EC Mirror Status.
 */
public class TelematicVehicleSetupBh extends AbstractCommand {

    /**
     * @brief Parametrized Constructor
     * @param ecMirrorStatus : EC Mirror Status
     */
    public TelematicVehicleSetupBh(byte ecMirrorStatus) {
        entryLog();
        super.setCmd(VCpuCommands.CMD_VFUNC);
        super.setSubCmd(VCpuCommands.SUBCMD_TELEMATIC_VEHICLE_SETUP_BH_REQ);

        byte[] data = new byte[]{ecMirrorStatus};
        super.setData(data);
        exitLog();
    }

}
