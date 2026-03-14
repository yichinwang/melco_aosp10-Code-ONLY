/**
 * @file      OutSideRtcGetResponse.java
 * @brief     This class inherits the functionality of AbstractCommand class and is used to
 *            generate command related to Telematic Time And Date Response Notification.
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
 * @brief This class inherits the functionality of AbstractCommand class and is used to
 *             generate command related to Telematic Time And Date Response Notification.
 */
public class TelematicTimeDateStatusNotification extends AbstractCommand {

    /**
     * @brief Default constructor
     */
    public TelematicTimeDateStatusNotification() {

        entryLog();
        super.setCmd(VCpuCommands.CMD_SYSTEM_SETTING);
        super.setSubCmd(VCpuCommands.SUBCMD_DATE_TIME_STATUS_NOTIFICATION);
        exitLog();
    }
}
