/**
 * @file        CompassIpcDateTimeNotification.java
 * @brief       This class inherits the functionality of AbstractCommand class and is used to
 *              generate command related to IPC date and time notification for Compass.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jayadev
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.timeandatecommand;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceConstant;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cpucom.VCpuCommands;

/**
 * @brief This class inherits the functionality of AbstractCommand class and is used to
 *        generate command related to IPC date and time notification for Compass.
 */
public class CompassIpcDateTimeNotification extends AbstractCommand {

    /**
     * @brief Parameterized constructor
     */
    public CompassIpcDateTimeNotification(int[] gpsTime, TimeAndDate huTime) {
        entryLog();
        super.setCmd(VCpuCommands.CMD_SYSTEM_SETTING);
        super.setSubCmd(VCpuCommands.SUBCMD_COMPASS_IPC_DATE_TIME_NOTIFICATION);
        if (gpsTime != null && gpsTime.length == SystemSettingServiceConstant.GPS_TIME_LENGTH) {
            super.setData(fillData(gpsTime, huTime));
        }
        exitLog();
    }

    /**
     * @brief Method to fill the data.
     * @param gpsTime : GPS time.
     * @param huTime : HU time.
     * @return byte[] : byte array
     */
    public byte[] fillData(int[] gpsTime, TimeAndDate huTime) {
        entryLog();
        int[] time;
        if (gpsTime[SystemSettingServiceConstant.YEAR_INDEX] == Util.getDefaultYear()
                && gpsTime[SystemSettingServiceConstant.MONTH_INDEX] == SystemSettingServiceConstant.INITIAL_VALUE_ONE
                && gpsTime[SystemSettingServiceConstant.DATE_INDEX] == SystemSettingServiceConstant.DEFAULT_DAY
                && gpsTime[SystemSettingServiceConstant.HOUR_INDEX] == SystemSettingServiceConstant.DEFAULT_HOUR
                && gpsTime[SystemSettingServiceConstant.MINUTE_INDEX] == SystemSettingServiceConstant.DEFAULT_MINUTE
                && gpsTime[SystemSettingServiceConstant.SECONDS_INDEX]
                == SystemSettingServiceConstant.DEFAULT_INT_VALUE) {
            time = new int[] {SystemSettingServiceConstant.SNA, SystemSettingServiceConstant.SNA,
                SystemSettingServiceConstant.SNA, SystemSettingServiceConstant.SNA,
                SystemSettingServiceConstant.SNA, SystemSettingServiceConstant.SNA};
        } else {
            time = gpsTime;
        }
        byte[] timeDate = new byte[] {
            (byte) (time[SystemSettingServiceConstant.YEAR_INDEX] & 0xFF),
            (byte) (time[SystemSettingServiceConstant.YEAR_INDEX] >> 8),
            (byte) time[SystemSettingServiceConstant.MONTH_INDEX],
            (byte) time[SystemSettingServiceConstant.DATE_INDEX],
            (byte) time[SystemSettingServiceConstant.HOUR_INDEX],
            (byte) time[SystemSettingServiceConstant.MINUTE_INDEX],
            (byte) (time[SystemSettingServiceConstant.SECONDS_INDEX] & 0xFF),
            (byte) (time[SystemSettingServiceConstant.SECONDS_INDEX] >> 8),
            huTime.getDay1(), huTime.getDay2(), huTime.getHour1(), huTime.getHour2(),
            huTime.getMinute1(), huTime.getMinute2(), huTime.getMonth1(), huTime.getMonth2(),
            huTime.getYear1(), huTime.getYear2(), huTime.getYear3(), huTime.getYear4(),
        };
        exitLog();
        return timeDate;
    }
}
