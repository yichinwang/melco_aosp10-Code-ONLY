package com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib;

public class LogdogCyclic {

    private static LogdogCyclic sInstance;

    static {
        sInstance = new LogdogCyclic();
    }

    public static LogdogCyclic getInstance(int id) {
        return sInstance;
    }

    public boolean initialize() {
        return true;
    }

    public boolean write(LogdogCyclicData var1, int var2) {
        return true;
    }
}
