/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib;

public class LogdogCyclicData {
    public LogdogCyclicData(int logId) {

    }

    public LogdogCyclicData put(int length) {
        return new LogdogCyclicData(0);
    }

    public LogdogCyclicData put(boolean a) {
        return new LogdogCyclicData(0);
    }

    public LogdogCyclicData make (){
        return new LogdogCyclicData(0);
    }
}
