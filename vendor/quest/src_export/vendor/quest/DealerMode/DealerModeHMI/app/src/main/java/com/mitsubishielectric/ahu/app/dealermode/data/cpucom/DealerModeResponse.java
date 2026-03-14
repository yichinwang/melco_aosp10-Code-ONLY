/**
 * @file       DealerModeResponse.java
 * @brief      DealerModeResponse class is the CpuCommand implementation of Dealer Mode response.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Jayadev Sirurmath
 */

package com.mitsubishielectric.ahu.app.dealermode.data.cpucom;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Parcel;

import com.mitsubishielectric.ahu.app.dealermode.data.constant.CpuCommandConstants;


/**
 * @brief DealerModeResponse class is the CpuCommand implementation of Dealer Mode response.
 */
public class DealerModeResponse extends AbstractCommand {

    /**
     * @brief Parameterized constructor
     * @param in : Parcel type
     */
    protected DealerModeResponse(Parcel in) {
        super(in);
    }

    /**
     * @brief Default constructor
     */
    public DealerModeResponse() {
        entryLog();
        super.setCmd(CpuCommandConstants.CMD_DEALER_MODE);
        super.setSubCmd(CpuCommandConstants.SUBCMD_DEALER_MODE_RESPONSE);
        exitLog();
    }

}
