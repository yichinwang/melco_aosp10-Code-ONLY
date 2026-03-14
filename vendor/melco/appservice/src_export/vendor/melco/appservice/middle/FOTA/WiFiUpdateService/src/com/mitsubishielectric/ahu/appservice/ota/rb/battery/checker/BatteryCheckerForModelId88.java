/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.battery.checker;

import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaLog;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaWifiRBUpdateLog;
import com.mitsubishielectric.ahu.appservice.ota.rb.battery.BatteryState;
import com.mitsubishielectric.ahu.appservice.ota.rb.battery.BatteryStateHandler;
import com.mitsubishielectric.ahu.efw.lib.common.Error;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;

/**
 *  Battery checker for 521 model
 */
public class BatteryCheckerForModelId88 implements IBatteryChecker {
    final private int minLevel = 0;
    final private int maxLevel = 100;
    final private int batteryLevelSNA = 127;
    final private int sensorAccuracyZero = 0;
    final private int sensorAccuracySNA = 3;
    // batteryThreshold - minimal percentage of battery charge that allows the update to start
    final private int batteryThreshold = 65;

    private BatteryStateHandler mBatteryStateHandler;
    private BatteryState mLastSavedBatteryState;

    public BatteryCheckerForModelId88() {
        mBatteryStateHandler = new BatteryStateHandler();
    }

    @Override
    public boolean isBatteryCheckSupported(boolean isToCheckSavedBatteryState) {
        boolean isBatteryCheckSupported = false;
        if (MelcoPL.isStopAndStartPresent()) {
            int batteryLevel = getBatteryState(isToCheckSavedBatteryState).getBatteryLevel();
            isBatteryCheckSupported = batteryLevel != batteryLevelSNA
                    && batteryLevel >= minLevel
                    && batteryLevel <= maxLevel;
        }
        return isBatteryCheckSupported;
    }

    @Override
    public boolean isBatteryLevelGood(boolean isToCheckSavedBatteryState) {
        int batteryLevelPercent = getBatteryState(isToCheckSavedBatteryState).getBatteryLevel();
        OtaLog.d(OtaWifiRBUpdateLog.LogID.WIFI_GENERAL, "Battery level is: " + batteryLevelPercent + "%");
        return batteryLevelPercent > batteryThreshold;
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