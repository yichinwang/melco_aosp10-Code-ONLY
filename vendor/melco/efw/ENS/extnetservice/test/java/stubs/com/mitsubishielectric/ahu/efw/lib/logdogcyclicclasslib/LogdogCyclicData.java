package com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib;

import java.util.HashSet;
import java.util.Set;

public class LogdogCyclicData {

    private Set<String> mData = new HashSet<>();

    public LogdogCyclicData(int logId) {}

    public void make() {}

    public void put(int length, String str) {
        mData.add(str.substring(0, length));
    }

    public void put(Object n) {
        mData.add(String.valueOf(n));
    }

    public Set<String> getStoredData() {
        return mData;
    }
}
