/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * CpuCommandToLogString create and send to {@link MLog} formatted string from {@link CpuCommand}
 * object
 */
public final class CpuCommandToLogString {

    /**
     * Create format string from {@link CpuCommand} object
     *
     * @param command
     * @return string format like: "[66:66] 22:{01,65,0f,1a,15,01,65,0f,1a,15,01,65,0f,1a,15,01,
     *     65,0f,1a,15,15,01,01,65,0f,1a,15}"
     */
    public static String toLogString(CpuCommand command) {
        String string = "[CpuCommand NULL]";

        if (null != command) {
            string = "[" + getCpuCommCmdHexNum(command) + "] " + getCpuCommDataMsg(command);
        }

        return string;
    }

    private static String getCpuCommCmdHexNum(CpuCommand command) {
        return String.format(Locale.ENGLISH, "%02x:%02x", command.cmd, command.subCmd);
    }

    private static String getCpuCommDataMsg(CpuCommand command) {
        String dataString = "0:{NULL}";

        if (null != command.data) {
            List<String> strData = new ArrayList<>();
            for (byte v : command.data) {
                strData.add(String.format(Locale.ENGLISH, "%02x", v));
            }

            dataString = command.data.length + ":{" + String.join(",", strData) + "}";
        }

        return dataString;
    }
}
