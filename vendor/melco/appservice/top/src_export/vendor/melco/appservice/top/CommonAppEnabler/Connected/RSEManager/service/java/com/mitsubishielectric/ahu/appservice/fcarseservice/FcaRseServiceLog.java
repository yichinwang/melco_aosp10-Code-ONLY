/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcarseservice;

import java.util.Map;
import java.util.HashMap;

public final class FcaRseServiceLog {

    public static final int FUNC_ID = 1187;

    public static final int LOG_ID_ON_CREATE = 1;
    public static final int LOG_ID_ON_DESTROY = 2;
    public static final int LOG_ID_ON_START_COMMAND = 3;
    public static final int LOG_ID_ON_BIND = 4;
    public static final int LOG_ID_API_CALLED = 5;

    final static Map<Integer, String> logMessageFormats;
    static {
        logMessageFormats = new HashMap<Integer, String>();
        logMessageFormats.put(LOG_ID_ON_CREATE, "onCreate()\n");
        logMessageFormats.put(LOG_ID_ON_DESTROY, "onDestroy()\n");
        logMessageFormats.put(LOG_ID_ON_START_COMMAND, "onStartCommand(): flags: %x\n");
        logMessageFormats.put(LOG_ID_ON_BIND, "onBind()\n");
        logMessageFormats.put(LOG_ID_API_CALLED, "%s was called\n");
    }

    public static class MLog {

        public static final void initialize(int functionID,
                                            Map<Integer, String> logMessageFormats) {
            com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.initialize(functionID, logMessageFormats);
        }

        public static final void i(int functionID, int logID) {
            com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.i(functionID, logID);
        }
        public static final void i(int functionID, int logID, Object... args) {
            com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.i(functionID, logID, args);
        }

        public static void terminate(int funcId) {
            com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.terminate(funcId);
        }

    }
}
