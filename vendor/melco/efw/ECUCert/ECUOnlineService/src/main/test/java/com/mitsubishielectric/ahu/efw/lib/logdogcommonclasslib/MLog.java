/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib;

import java.util.Map;

public class MLog {
    public static final void i(int functionID, int logID, Object... args) {}

    public static final void e(int functionID, int logID, Object... args) {}

    public static final void w(int functionID, int logID, Object... args) {}

    public static final void d(int functionID, int logID, Object... args) {}

    public static final void initialize(int functionID, Map<Integer, String> logMessageFormats) {}

    public static final void terminate(int functionID) {}
}
