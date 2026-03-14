package com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib;

public class LogdogCyclic {

    public static final int TST_RETMODE_TRUE = 1;
    public static final int TST_RETMODE_FALSE = 2;
    public static final int TST_RETMODE_EXCEPTION = 3;
    static int m_retmode = TST_RETMODE_TRUE;

    public LogdogCyclic(int _param) {
    }

    public static void setRetMode(int value) {
        m_retmode = value;
    }

    public static LogdogCyclic getInstance(int _param) {
        if (m_retmode == TST_RETMODE_TRUE) {
            return new LogdogCyclic(1);
        }
        return null;
    }

    public void write(LogdogCyclicData _in, int in) {
    }

    public void initialize() {
    }

}