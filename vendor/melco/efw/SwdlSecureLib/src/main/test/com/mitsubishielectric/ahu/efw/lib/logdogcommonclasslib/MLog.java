/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib;

import java.util.Map;

public class MLog {
    public static final void i(int functionID, int logID, Object... args) {}

    public static final void e(int functionID, int logID, Object... args) {}

    public static final void w(int functionID, int logID, Object... args) {}

    public static final void d(int functionID, int logID, Object... args) {}

    public static final void terminate(int var0) {}

    public static final void initialize(int var0, Map<Integer, String> var1) {}
}
