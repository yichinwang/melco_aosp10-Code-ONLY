/**
 * @file      OutSideRtcSetRequest.java
 * @brief     This class inherits the functionality of AbstractCommand class and is used to
 *            generate command related to Out side Rtc set request.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Sarita
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.timeandatecommand;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cpucom.VCpuCommands;

/**
 * @brief This class inherits the functionality of AbstractCommand class and is used to
 *        generate command related to Out side Rtc set request.
 */
public class OutSideRtcSetRequest extends AbstractCommand {


    /**
     * @brief Default constructor
     */
    public OutSideRtcSetRequest() {

        entryLog();
        super.setCmd(VCpuCommands.CMD_TIME_DATE);
        super.setSubCmd(VCpuCommands.SUBCMD_OUTSIDE_RTC_SET_REQUEST);
        exitLog();
    }

    /**
     * @brief Parameterized constructor
     */
    public OutSideRtcSetRequest(TimeAndDate timeAndDate) {

        entryLog();
        super.setCmd(VCpuCommands.CMD_TIME_DATE);
        super.setSubCmd(VCpuCommands.SUBCMD_OUTSIDE_RTC_SET_REQUEST);
        super.setData(fillData(timeAndDate));
        exitLog();
    }

    /**
     * @brief Method to fill the data.
     * @param timeAndDate : time and date request.
     * @return byte[] : byte array
     */
    public byte[] fillData(TimeAndDate timeAndDate) {

        entryLog();
        byte yearLow = (byte) (timeAndDate.getYear() & 0xFF);
        byte yearhigh = (byte) (timeAndDate.getYear() >> 8);

        byte[] request = new byte[]{
            yearhigh,
            yearLow,
            timeAndDate.getMonth(),
            timeAndDate.getDay(),
            timeAndDate.getHour(),
            timeAndDate.getMinute(),
            timeAndDate.getState(),
        };
        exitLog();
        return request;

    }

}
