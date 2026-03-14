/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib;

public class LogdogCyclic {

    private static LogdogCyclic obj = null;

    public static LogdogCyclic getInstance(int param) {
        if (obj == null) {
            obj = new LogdogCyclic();
        }
        return obj;
    }

    public void initialize() {

    }

    public void write(LogdogCyclicData data, int logdogdConst) {

    }

    public void terminate() {

    }
}