/**
 * @file        TelematicTimeDateReqNotification.java
 * @brief       This class inherits the functionality of AbstractCommand class and is used to
 *              generate command related to Telematic tima and date notification.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sarita
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.timeandatecommand;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cpucom.VCpuCommands;


/**
 * @brief This class inherits the functionality of AbstractCommand class and is used to
 *         generate command related to Telematic tima and date notification.
 */
public class TelematicTimeDateReqNotification extends AbstractCommand {

    /**
     * @brief Parameterized constructor
     */
    public TelematicTimeDateReqNotification() {

        entryLog();
        super.setCmd(VCpuCommands.CMD_TIME_DATE);
        super.setSubCmd(VCpuCommands.SUBCMD_TELEMATIC_TIME_DATE_NOTIFICATION);
        exitLog();
    }

    /**
     * @brief Parameterized constructor
     */
    public TelematicTimeDateReqNotification(TimeAndDate timeAndDate) {

        entryLog();
        super.setCmd(VCpuCommands.CMD_TIME_DATE);
        super.setSubCmd(VCpuCommands.SUBCMD_TELEMATIC_TIME_DATE_NOTIFICATION);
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
        byte[] request = new byte[] {
                timeAndDate.getYear1(),
                timeAndDate.getYear2(),
                timeAndDate.getYear3(),
                timeAndDate.getYear4(),
                timeAndDate.getMonth1(),
                timeAndDate.getMonth2(),
                timeAndDate.getDay1(),
                timeAndDate.getDay2(),
                timeAndDate.getHour1(),
                timeAndDate.getHour2(),
                timeAndDate.getMinute1(),
                timeAndDate.getMinute2(),
        };


        exitLog();
        return request;

    }



}
