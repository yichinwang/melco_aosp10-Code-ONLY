package com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib;

public class FixedLogdogCyclic {

    private static final FixedLogdogCyclic INSTANCE = new FixedLogdogCyclic();

    private LogdogCyclicData mLastWrittenData;
    private int mLastUsedLogLevel;

    public static FixedLogdogCyclic getInstance(int fuctionId) {
        return INSTANCE;
    }

    public void initialize() {}

    public void terminate() {}

    public void write(LogdogCyclicData logData, int logLvl) {
        mLastWrittenData = logData;
        mLastUsedLogLevel = logLvl;
    }

    public int getLastUsedLogLevel() {
        return mLastUsedLogLevel;
    }

    public LogdogCyclicData getLastWrittenData() {
        return mLastWrittenData;
    }

    public void clearLastData() {
        mLastUsedLogLevel = -1;
        mLastWrittenData = null;
    }
}
