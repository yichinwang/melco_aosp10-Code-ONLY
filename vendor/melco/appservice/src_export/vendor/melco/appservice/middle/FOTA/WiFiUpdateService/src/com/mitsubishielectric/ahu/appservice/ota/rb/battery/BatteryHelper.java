/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.battery;

import com.mitsubishielectric.ahu.appservice.ota.rb.battery.checker.BatteryCheckerFactory;
import com.mitsubishielectric.ahu.appservice.ota.rb.battery.checker.IBatteryChecker;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaLog;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaWifiRBUpdateLog;

public class BatteryHelper {
    private IBatteryChecker mBatteryChecker;

    public BatteryHelper() {
        mBatteryChecker = new BatteryCheckerFactory().getBatteryChecker();
    }

    public boolean isBatteryCheckSupported(boolean isToCheckSavedBatteryState){
        boolean isBatteryCheckSupported = mBatteryChecker.isBatteryCheckSupported(isToCheckSavedBatteryState);
        OtaLog.d(OtaWifiRBUpdateLog.LogID.WIFI_GENERAL, "BatteryHelper: isBatteryCheckSupported: " + isBatteryCheckSupported);
        return isBatteryCheckSupported;
    }

    public boolean isBatteryLevelGood(boolean isToCheckSavedBatteryState) {
        boolean isBatteryLevelGood = mBatteryChecker.isBatteryLevelGood(isToCheckSavedBatteryState);
        OtaLog.d(OtaWifiRBUpdateLog.LogID.WIFI_GENERAL, "BatteryHelper: isBatteryLevelGood: " + isBatteryLevelGood);
        return isBatteryLevelGood;
    }

    public void resetSavedBatteryState() {
        OtaLog.d(OtaWifiRBUpdateLog.LogID.WIFI_GENERAL, "BatteryHelper: reset saved battery state");
        mBatteryChecker.clearSavedState();
        mBatteryChecker.getBatteryState(false);
    }
}
