/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.util;

import android.util.Log;

import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class LogcatLogger implements ILogger {
    private Map<Integer, String> mLogFormats = new HashMap<>();

    private String getTag(int functionId) {
        return String.valueOf(functionId);
    }

    private String getFormatedMessage(int logID, Object... args) {
        String foramt = mLogFormats.get(logID);
        if (foramt != null) {
            return MelcoPL.format(foramt, args);
        } else {
            return "NO FORMAT for logId: " + logID;
        }
    }

    @Override
    public void initialize(int functionID, List<MLog.LogFormat> logMessageFormats) {
        mLogFormats = logMessageFormats
                .stream()
                .collect(Collectors.toMap(MLog.LogFormat::getLogId, MLog.LogFormat::getLogMessage));
    }

    @Override
    public void terminate(int functionID) {}

    @Override
    public void e(int functionID, int logID, Object... args) {
        Log.e(getTag(functionID), getFormatedMessage(logID, args));
    }

    @Override
    public void w(int functionID, int logID, Object... args) {
        Log.w(getTag(functionID), getFormatedMessage(logID, args));
    }

    @Override
    public void i(int functionID, int logID, Object... args) {
        Log.i(getTag(functionID), getFormatedMessage(logID, args));
    }

    @Override
    public void d(int functionID, int logID, Object... args) {
        Log.w(getTag(functionID), getFormatedMessage(logID, args));
    }

    @Override
    public void v(int functionID, int logID, Object... args) {
        Log.v(getTag(functionID), getFormatedMessage(logID, args));
    }
}
