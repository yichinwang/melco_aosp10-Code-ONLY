/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.battery;

/**
 * BatteryState class represents battery properties.
 */
public class BatteryState {
    private final int mBatteryLevel;
    private final int mBatterySensorAccuracy;

    public BatteryState(int batteryLevel, int batterySensorAccuracy) {
        mBatteryLevel = batteryLevel;
        mBatterySensorAccuracy = batterySensorAccuracy;
    }

    public BatteryState(BatteryState batteryState) {
        mBatteryLevel = batteryState.getBatteryLevel();
        mBatterySensorAccuracy = batteryState.getBatterySensorAccuracy();
    }

    public int getBatteryLevel() {
        return mBatteryLevel;
    }

    public int getBatterySensorAccuracy() {
        return mBatterySensorAccuracy;
    }
}
