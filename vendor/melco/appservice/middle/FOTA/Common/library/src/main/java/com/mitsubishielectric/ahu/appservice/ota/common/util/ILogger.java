/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.util;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.util.List;
import java.util.Map;

public interface ILogger {
    void initialize(int functionID, List<MLog.LogFormat> logMessageFormats);
    void terminate(int functionID);
    void e(int functionID, int logID, Object... args);
    void w(int functionID, int logID, Object... args);
    void i(int functionID, int logID, Object... args);
    void d(int functionID, int logID, Object... args);
    void v(int functionID, int logID, Object... args);
}
