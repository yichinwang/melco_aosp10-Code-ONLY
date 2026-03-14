/**
 * @file      OutSideRtcGetResponse.java
 * @brief     This class inherits the functionality of AbstractCommand class and is used to
 *            generate command related to Outside Rtc get Response.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Sarita
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.timeandatecommand;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cpucom.VCpuCommands;

/**
 *  @brief This class inherits the functionality of AbstractCommand class and is used to generate command
 *          related to Outside Rtc get Response.
 */
public class OutSideRtcGetResponse extends AbstractCommand {

    /**
     * @brief Default constructor
     */
    public OutSideRtcGetResponse() {

        entryLog();
        super.setCmd(VCpuCommands.CMD_TIME_DATE);
        super.setSubCmd(VCpuCommands.SUBCMD_OUTSIDE_RTC_GET_RESPONSE);
        exitLog();
    }
}
