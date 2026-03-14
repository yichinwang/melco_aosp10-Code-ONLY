package com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.logdogcyclicclasslib;

public class LogdogCyclic {
    private static final LogdogCyclic INSTANCE = new LogdogCyclic();

    public static LogdogCyclic getInstance(int fileId) {
        return INSTANCE;
    }

    public void write(LogdogCyclicData data, int loglevel) {}

    public void initialize() {}

    public void terminate() {}
}
