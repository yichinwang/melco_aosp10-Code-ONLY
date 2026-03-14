/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib;

public class LogdogCyclicData {
    public int m_logID;
    public LogdogCyclicData(int logId) {
        m_logID = logId;
    }

    public LogdogCyclicData put(int length, String msg) {
        return new LogdogCyclicData(0);
    }

    public LogdogCyclicData put(boolean state) {
        return new LogdogCyclicData(0);
    }

    public LogdogCyclicData make() {
        return new LogdogCyclicData(0);
    }

    public LogdogCyclicData put(int _flags) {
        return new LogdogCyclicData(0);
    }
}
