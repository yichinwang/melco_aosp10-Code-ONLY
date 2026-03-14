/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.util;

import java.io.PrintWriter;
import java.io.StringWriter;

import com.mitsubishielectric.ahu.appservice.ota.rb.OtaLog;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaWifiRBUpdateLog;

public class Log {

    private Log() {}

    public static void d(String tag, String msg) {
        OtaLog.d(OtaWifiRBUpdateLog.LogID.RBClient, tag + ": " + msg);
    }

    public static void d(String tag, String msg, Throwable tr) {
        OtaLog.d(OtaWifiRBUpdateLog.LogID.RBClient, tag + ": " + msg + tr.toString());
    }

    public static void v(String tag, String msg) {
        OtaLog.v(OtaWifiRBUpdateLog.LogID.RBClient, tag + ": " + msg);
    }

    public static void v(String tag, String msg, Throwable tr) {
        OtaLog.v(OtaWifiRBUpdateLog.LogID.RBClient, tag + ": " + msg + tr.toString());
    }

    public static void i(String tag, String msg) {
        OtaLog.i(OtaWifiRBUpdateLog.LogID.RBClient, tag + ": " + msg);
    }

    public static void i(String tag, String msg, Throwable tr) {
        OtaLog.i(OtaWifiRBUpdateLog.LogID.RBClient, tag + ": " + msg + tr.toString());
    }

    public static void w(String tag, String msg) {
        OtaLog.w(OtaWifiRBUpdateLog.LogID.RBClient, tag + ": " + msg);
    }

    public static void w(String tag, String msg, Throwable tr) {
        OtaLog.w(OtaWifiRBUpdateLog.LogID.RBClient, tag + ": " + msg + tr.toString());
    }

    public static void e(String tag, String msg) {
        // Redirect error logs as warnings to avoid triggering snapshot
        // aquisition
        w("( E ) " + tag, msg);
    }

    public static void e(String tag, String msg, Throwable tr) {
        // Redirect error logs as warnings to avoid triggering snapshot
        // aquisition
        w("( E ) " + tag, msg, tr);
    }

    public static String getStackTraceString(Throwable tr) {
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        tr.printStackTrace(pw);
        return sw.toString();
    }
}
