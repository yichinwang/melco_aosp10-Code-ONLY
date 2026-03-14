/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.pppconservice;

public final class DebugLogger {

    private DebugLogger() {}

    public static void d(String tag, String msg) {}

    public static void i(String tag, String msg) {}

    public static void i(int logId, String tag, String msg) {}

    public static void e(int logId, String tag, Throwable e) {}
}
