/**
 * @file      TelematicNavigationRequestForDjD2Dt.java
 * @brief     This class inherits the functionality of AbstractCommand class and is used to
 *            generate command related to navigation status change request.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.navigation;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.VCpuCommands;

/**
 * @brief Class to format the given request data to the required format for Cpu-cum.
 */
public class TelematicNavigationRequestForDjD2Dt extends AbstractCommand {
    /**
     * @brief Parameterized constructor.
     * @param in : Parcel type.
     */
    protected TelematicNavigationRequestForDjD2Dt(Parcel in) {
        super(in);
    }

    /**
     * @brief Parameterized constructor
     */
    TelematicNavigationRequestForDjD2Dt(byte direction) {
        entryLog();
        super.setCmd(VCpuCommands.CMD_NAVIGATION_FUNC);
        super.setSubCmd(VCpuCommands.SUBCMD_TELEMATICS_NAVIGATION_REQ_CHEROKEE);
        super.setData(fillData(direction));
        exitLog();
    }

    /**
     * @brief Method to fill the data.
     * @param direction : telematic navigation request data.
     * @return byte[]:byte array
     */
    private byte[] fillData(byte direction) {

        entryLog();
        byte[] navigationData = new byte[]{direction, IpcServiceManagerConstants.BYTE_VALUE_ONE};
        exitLog();
        return navigationData;
    }
}
