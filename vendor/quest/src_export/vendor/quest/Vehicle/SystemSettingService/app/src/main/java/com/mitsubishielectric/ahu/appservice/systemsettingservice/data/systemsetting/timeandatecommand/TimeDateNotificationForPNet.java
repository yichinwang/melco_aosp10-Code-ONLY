/**
 * @file        TimeDateNotificationForPNet.java
 * @brief       This class inherits the functionality of AbstractCommand class and is used to
 *              generate command related to PNet Time and Date notification.
 * @copyright   COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Vivek V T
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.timeandatecommand;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.util.Log;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cpucom.VCpuCommands;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief This class inherits the functionality of AbstractCommand class and is used to
 *         generate command related to to PNet Time and Date notification.
 */
public class TimeDateNotificationForPNet extends AbstractCommand {

    /**
     * @brief Default constructor
     */
    public TimeDateNotificationForPNet() {

        entryLog();
        super.setCmd(VCpuCommands.CMD_TIME_DATE);
        super.setSubCmd(VCpuCommands.SUBCMD_PNET_TIME_DATE_NOTIFICATION);
        exitLog();
    }

    /**
     * @brief Parameterized constructor
     */
    public TimeDateNotificationForPNet(TimeAndDateForPNet timeAndDateForPNet) {

        entryLog();
        super.setCmd(VCpuCommands.CMD_TIME_DATE);
        super.setSubCmd(VCpuCommands.SUBCMD_PNET_TIME_DATE_NOTIFICATION);
        super.setData(fillData(timeAndDateForPNet));
        exitLog();

    }

    /**
     * @brief Method to fill the data.
     * @param timeAndDateForPNet : time and date request.
     * @return byte[] : byte array
     */
    public byte[] fillData(TimeAndDateForPNet timeAndDateForPNet) {

        entryLog();
        byte yearLow = (byte) (timeAndDateForPNet.getYear() & 0xFF);
        byte yearHigh = (byte) (timeAndDateForPNet.getYear() >> 8);

        TraceLog.log(Log.INFO, "DATETIME", "byte yearLow " + yearLow);
        TraceLog.log(Log.INFO, "DATETIME", "byte yearHigh " + yearHigh);

        byte[] request = new byte[]{
                timeAndDateForPNet.getHourMode(),
            yearHigh,
            yearLow,
                timeAndDateForPNet.getMonth(),
                timeAndDateForPNet.getDay(),
                timeAndDateForPNet.getHour(),
                timeAndDateForPNet.getMinute(),
                timeAndDateForPNet.getSecond(),
        };

        exitLog();
        return request;

    }
}
