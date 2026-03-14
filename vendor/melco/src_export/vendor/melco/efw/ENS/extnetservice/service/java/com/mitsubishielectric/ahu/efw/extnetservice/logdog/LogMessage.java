package com.mitsubishielectric.ahu.efw.extnetservice.logdog;

import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData;

public class LogMessage {

    private LogdogCyclicData mLogDogCyclicData;
    private int mLogLevel;

    LogMessage(LogdogCyclicData logdogCyclicData, int logLevel) {
        mLogDogCyclicData = logdogCyclicData;
        mLogLevel = logLevel;
    }

    public LogdogCyclicData getLogDogCyclicData() {
        return mLogDogCyclicData;
    }

    public int getLogLevel() {
        return mLogLevel;
    }
}
