/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.battery.checker;

import com.mitsubishielectric.ahu.appservice.ota.rb.battery.BatteryState;

public interface IBatteryChecker {
    int INVALID_BATTERY_LEVEL = -1;

    default boolean isBatteryCheckSupported(boolean isToCheckSavedBatteryState) {
        return false;
    }

    default boolean isBatteryLevelGood(boolean isToCheckSavedBatteryState) {
        return false;
    }

    default boolean isBatterySensorAccuracyGood(BatteryState state) {
        return false;
    }

    BatteryState getBatteryState(boolean isToCheckSavedBatteryState);

    void clearSavedState();
}
