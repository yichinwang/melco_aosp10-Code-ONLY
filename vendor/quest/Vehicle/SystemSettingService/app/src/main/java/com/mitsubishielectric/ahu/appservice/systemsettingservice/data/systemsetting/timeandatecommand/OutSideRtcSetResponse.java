/**
 * @file      OutSideRtcGetResponse.java
 * @brief     This class inherits the functionality of AbstractCommand class and is used to
 *            generate command related to Outside Rtc set Response.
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
 *  This class inherits the functionality of AbstractCommand class and is used to
 *             generate command related to Outside Rtc set Response.
 */
public class OutSideRtcSetResponse extends AbstractCommand {

    /**
     * @brief Default constructor
     */
    public OutSideRtcSetResponse() {

        entryLog();
        super.setCmd(VCpuCommands.CMD_TIME_DATE);
        super.setSubCmd(VCpuCommands.SUBCMD_OUTSIDE_RTC_SET_RESPONSE);
        exitLog();
    }
}
