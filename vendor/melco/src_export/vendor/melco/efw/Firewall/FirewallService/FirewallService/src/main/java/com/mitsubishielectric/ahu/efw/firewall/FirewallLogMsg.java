/* COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED */

package com.mitsubishielectric.ahu.efw.firewall;

import static com.mitsubishielectric.ahu.efw.lib.ifdef.Ifdef.DEBUG;
import static java.util.Arrays.asList;

import android.text.TextUtils;
import android.util.Log;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.MissingFormatArgumentException;
import java.util.Set;

class FirewallLogMsg {

    // According to the file Config/LogdogConfig/FunctionIDTable.h
    private static final int FIREWALL_SERVICE_FUNCTION_ID = 10081;
    private static final String FIREWALL_SERVICE_CSV_FILE_NAME = "SEC_FIREWALL_SERVICE.csv";
    private static final String FIREWALL_SERVICE_CSV_FOLDER = "../../../Config/LogdogFormat/";
    private static final String UNKNOWN_MESSAGE = "FIREWALL_SERVICE. Unknown message";

    private static final List<MLog.LogFormat> MESSAGES = new ArrayList<>();
    private static final Map<String, Integer> IDS_FOR_MESSAGES = new HashMap<>();

    private static final Set<String> LOG_LINES = new HashSet<>();

    static {
        LOG_LINES.add("FIREWALL_SERVICE. %s to be processed");
        LOG_LINES.add("FIREWALL_SERVICE. checkRulesetParams(), error: %s");
        LOG_LINES.add("FIREWALL_SERVICE. buildRule: %s");
        LOG_LINES.add("FIREWALL_SERVICE. buildFlushRule: %s");
        LOG_LINES.add("FIREWALL_SERVICE. Flush rules are only available for the ruleset: %s");

        LOG_LINES.add("FIREWALL_SERVICE. Nothing to be executed");
        LOG_LINES.add("FIREWALL_SERVICE. exception when write to socket, error: %s");
        LOG_LINES.add("FIREWALL_SERVICE. Executing command: %s");
        LOG_LINES.add("FIREWALL_SERVICE. Command failed to execute: %s");
        LOG_LINES.add("FIREWALL_SERVICE. Command success: %s");
        LOG_LINES.add("FIREWALL_SERVICE. Unknown result message: %s");
        LOG_LINES.add("FIREWALL_SERVICE. input length: %d");
        LOG_LINES.add("FIREWALL_SERVICE. Socket create, error: %s");
        LOG_LINES.add("FIREWALL_SERVICE. Closing OutStream error: %s");
        LOG_LINES.add("FIREWALL_SERVICE. Closing InStream error: %s");
        LOG_LINES.add("FIREWALL_SERVICE. Close socket, error: %s");

        LOG_LINES.add("FIREWALL_SERVICE. onAppStart()");
        LOG_LINES.add("FIREWALL_SERVICE. onAppStart() Error: %s");
        LOG_LINES.add("FIREWALL_SERVICE. onAppRestart()");
        LOG_LINES.add("FIREWALL_SERVICE. onAppRestart() Error: %s");
        LOG_LINES.add("FIREWALL_SERVICE. onAppStop()");
        LOG_LINES.add("FIREWALL_SERVICE. onAppStop() Error: %s");
        LOG_LINES.add("FIREWALL_SERVICE. onAppResume()");
        LOG_LINES.add("FIREWALL_SERVICE. onAppResume() Error: %s");
        LOG_LINES.add("FIREWALL_SERVICE. Service is not bindable");
        LOG_LINES.add("FIREWALL_SERVICE. Start logging");
        LOG_LINES.add("FIREWALL_SERVICE. onStartCommand() entry point");
        LOG_LINES.add("FIREWALL_SERVICE. Stop logging");
        LOG_LINES.add("FIREWALL_SERVICE. unpinRulesetImpl(), error: %s");
        LOG_LINES.add("FIREWALL_SERVICE. pinRulesetImpl(), error: %s");
        LOG_LINES.add("FIREWALL_SERVICE. to pin ruleset %s");
        LOG_LINES.add("FIREWALL_SERVICE. pinRuleset(), error: %s");
        LOG_LINES.add("FIREWALL_SERVICE. to unpin ruleset %s");
        LOG_LINES.add("FIREWALL_SERVICE. unpinRuleset(), error: %s");
        LOG_LINES.add("FIREWALL_SERVICE. No active rulesets");

        LOG_LINES.add(UNKNOWN_MESSAGE);
    }

    static {
        int logIdx = 1;
        for (String logLine : LOG_LINES) {
            List<MLog.DisplayType> displayTypesIntermediate = new ArrayList<>();
            List<MLog.DisplayType> displayTypes = null;
            int lastFound = 0;
            int curIndex = 0;

            while ((curIndex = logLine.indexOf('%', lastFound)) != -1) {
                if (logLine.charAt(curIndex + 1) == 's') {
                    displayTypesIntermediate.add(new MLog.DisplayTypeString(1024, "StringName"));
                }
                if (logLine.charAt(curIndex + 1) == 'd') {
                    displayTypesIntermediate.add(new MLog.DisplayTypeDecInt("IntName"));
                }
                lastFound = curIndex + 1;
            }
            // The intermediate array is needed because if this ArrayList is passed to Logdog
            // as it is, the latter gets an exception
            if (!displayTypesIntermediate.isEmpty()) {
                displayTypes = asList(displayTypesIntermediate.toArray(new MLog.DisplayType[0]));
            }
            MESSAGES.add(new MLog.LogFormat(logIdx, logLine, displayTypes));
            IDS_FOR_MESSAGES.put(logLine, logIdx);
            logIdx++;
        }
    }

    private FirewallLogMsg() {
        // Prevent constructor usage
    }

    private static int getLogId(String logMessage) {
        Integer retVal = IDS_FOR_MESSAGES.get(logMessage);
        if (retVal == null) retVal = IDS_FOR_MESSAGES.get(UNKNOWN_MESSAGE);
        return retVal;
    }

    static void init() {
        MLog.initialize(FIREWALL_SERVICE_FUNCTION_ID, MESSAGES);
    }

    static void terminate() {
        MLog.terminate(FIREWALL_SERVICE_FUNCTION_ID);
    }

    static void d(String logMessage, Object... args) {
        try {
            MLog.d(FIREWALL_SERVICE_FUNCTION_ID, getLogId(logMessage), args);
        } catch (MissingFormatArgumentException e) {
            if (DEBUG) {
                Log.d(
                        "FIREWALL_SERVICE",
                        "exception on message"
                                + (TextUtils.isEmpty(logMessage) ? "null" : logMessage)
                                + "e: "
                                + e.toString());
            }
        }
    }

    static void i(String logMessage, Object... args) {
        MLog.i(FIREWALL_SERVICE_FUNCTION_ID, getLogId(logMessage), args);
    }

    static void w(String logMessage, Object... args) {
        MLog.w(FIREWALL_SERVICE_FUNCTION_ID, getLogId(logMessage), args);
    }

    static void dump() {
        MLog.dumpToCsv(
                FIREWALL_SERVICE_FUNCTION_ID,
                FIREWALL_SERVICE_CSV_FOLDER + FIREWALL_SERVICE_CSV_FILE_NAME);
    }
}
