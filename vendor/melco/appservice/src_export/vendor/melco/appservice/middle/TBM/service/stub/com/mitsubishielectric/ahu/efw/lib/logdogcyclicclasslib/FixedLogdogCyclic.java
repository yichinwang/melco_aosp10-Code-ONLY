package com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib;

public class FixedLogdogCyclic {

    private static FixedLogdogCyclic sInstance;

    static {
        sInstance = new FixedLogdogCyclic();
    }

    public static FixedLogdogCyclic getInstance(int id) {
        return sInstance;
    }

    public boolean initialize() {
        return true;
    }

    public boolean write(LogdogCyclicData var1, int var2) {
        return true;
    }
}
