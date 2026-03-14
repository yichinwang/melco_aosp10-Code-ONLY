/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.battery.checker;

import com.mitsubishielectric.ahu.appservice.ota.rb.OtaLog;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaWifiRBUpdateLog;
import com.mitsubishielectric.ahu.appservice.ota.rb.battery.BatteryState;
import com.mitsubishielectric.ahu.appservice.ota.rb.battery.BatteryStateHandler;

/**
 *  Battery checker for HDCC(DJ) model
 */
public class BatteryCheckerForModelId34 implements IBatteryChecker {
    final private int minLevel = 0;
    final private int maxLevel = 100;
    final private int batteryLevelSNA = 127;
    final private int sensorAccuracyZero = 0;
    final private int sensorAccuracySNA = 3;
    // batteryThreshold - minimal percentage of battery charge that allows the update to start
    final private int batteryThreshold = 65;

    private BatteryStateHandler mBatteryStateHandler;
    private BatteryState mLastSavedBatteryState;

    public BatteryCheckerForModelId34() {
        mBatteryStateHandler = new BatteryStateHandler();
    }

    @Override
    public boolean isBatteryCheckSupported(boolean isToCheckSavedBatteryState) {
        boolean isBatteryCheckSupported = false;
        isBatteryCheckSupported = getBatteryState(isToCheckSavedBatteryState).getBatteryLevel() != batteryLevelSNA;
        return isBatteryCheckSupported;
    }

    @Override
    public boolean isBatteryLevelGood(boolean isToCheckSavedBatteryState) {
        BatteryState batteryState = getBatteryState(isToCheckSavedBatteryState);
        boolean isBatterySensorAccuracyGood = isBatterySensorAccuracyGood(batteryState);
        int batteryLevelPercent = batteryState.getBatteryLevel();
        OtaLog.d(OtaWifiRBUpdateLog.LogID.WIFI_GENERAL, "Battery level is: " + batteryLevelPercent + "%");

        boolean isBatteryLevelGood = isBatterySensorAccuracyGood && batteryLevelPercent > batteryThreshold;

        return isBatteryLevelGood;
    }

    @Override
    public boolean isBatterySensorAccuracyGood(BatteryState state) {
        int batterySensorAccuracy = state.getBatterySensorAccuracy();
        return batterySensorAccuracy != sensorAccuracyZero && batterySensorAccuracy != sensorAccuracySNA;
    }

    @Override
    public BatteryState getBatteryState(boolean isToCheckSavedBatteryState) {
        BatteryState state = isToCheckSavedBatteryState ? mLastSavedBatteryState
                : mBatteryStateHandler.getCurrentState();
        if (state == null) {
            state = new BatteryState(batteryLevelSNA, sensorAccuracyZero);
        }
        if (state.getBatteryLevel() != batteryLevelSNA) {
            mLastSavedBatteryState = new BatteryState(state);
        }
        return state;
    }

    @Override
    public void clearSavedState() {
        mLastSavedBatteryState = null;
    }
}