/**
 * @file       EngModeResponse.java
 * @brief      EngModeResponse class is the CpuCommand implementation of Engineering Mode response.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Jayadev Sirurmath
 */

package com.mitsubishielectric.ahu.app.engmode.data.cpucom;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Parcel;

import com.mitsubishielectric.ahu.app.engmode.data.constant.CpuCommandConstants;

/**
 * @brief EngModeResponse class is the CpuCommand implementation of Engineering Mode response.
 */
public class EngModeResponse extends AbstractCommand {

    /**
     * @brief Parameterized constructor
     * @param in : Parcel type
     */
    protected EngModeResponse(Parcel in) {
        super(in);
    }

    /**
     * @brief Default constructor
     */
    public EngModeResponse() {
        entryLog();
        super.setCmd(CpuCommandConstants.CMD_ENG_MODE);
        super.setSubCmd(CpuCommandConstants.SUBCMD_ENG_MODE_RESPONSE);
        exitLog();
    }

}
