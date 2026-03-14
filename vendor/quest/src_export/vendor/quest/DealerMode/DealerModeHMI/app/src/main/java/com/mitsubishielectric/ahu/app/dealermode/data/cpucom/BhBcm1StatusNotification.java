/**
 * @file       BhBcm1StatusNotification.java
 * @brief      This class inherits the functionality of AbstractCommand class and is used to
 *             generate command related to BhBcm1 status change notification.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author     Jayadev Sirurmath
 */

package com.mitsubishielectric.ahu.app.dealermode.data.cpucom;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Parcel;

import com.mitsubishielectric.ahu.app.dealermode.data.constant.CpuCommandConstants;


/**
 * @brief This class inherits the functionality of AbstractCommand class and is used to generate
 *         command related to BhBcm1 status change notification.
 */
public class BhBcm1StatusNotification extends AbstractCommand {
    /**
     * @brief Parameterized constructor
     * @param in : Parcel type
     */
    protected BhBcm1StatusNotification(Parcel in) {
        super(in);
    }

    /**
     * @brief constructor
     */
    public BhBcm1StatusNotification() {

        entryLog();
        super.setCmd(CpuCommandConstants.CMD_SYSTEM_SETTING);
        super.setSubCmd(CpuCommandConstants.SUBCMD_BH_BCM1_STATUS_NOTIFICATION);
        exitLog();
    }
}
