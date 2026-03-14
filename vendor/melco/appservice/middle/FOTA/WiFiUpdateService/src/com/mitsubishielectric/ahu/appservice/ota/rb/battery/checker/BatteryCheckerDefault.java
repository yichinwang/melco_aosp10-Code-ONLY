/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.battery.checker;

import com.mitsubishielectric.ahu.appservice.ota.rb.battery.BatteryState;

public class BatteryCheckerDefault implements IBatteryChecker {
    @Override
    public BatteryState getBatteryState(boolean isToCheckSavedBatteryState) {
        return null;
    }

    @Override
    public void clearSavedState() {
    }
}
