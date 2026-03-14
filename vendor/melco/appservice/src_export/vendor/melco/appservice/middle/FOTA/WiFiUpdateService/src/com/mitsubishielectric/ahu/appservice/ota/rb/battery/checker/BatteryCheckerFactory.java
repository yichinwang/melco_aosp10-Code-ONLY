/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.battery.checker;

import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;

import java.util.HashMap;
import java.util.Map;

import static com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL.MODEL_521_ID;
import static com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL.MODEL_DS_ID;
import static com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL.MODEL_DT25_ID;
import static com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL.MODEL_DT_ID;
import static com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL.MODEL_HDDC_D2_ID;
import static com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL.MODEL_HDDC_DJ_ID;
import static com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL.MODEL_RU_ID;

public class BatteryCheckerFactory {
    private final Map<Integer, IBatteryChecker> BATTERY_CHECKERS_MAP = new HashMap<>();
    /**
     * Models that support $IBS status request
     */
    {
        BATTERY_CHECKERS_MAP.put(MODEL_DT_ID, new BatteryCheckerForModelId53());
        BATTERY_CHECKERS_MAP.put(MODEL_HDDC_D2_ID, new BatteryCheckerForModelId31());
        BATTERY_CHECKERS_MAP.put(MODEL_HDDC_DJ_ID, new BatteryCheckerForModelId34());
        BATTERY_CHECKERS_MAP.put(MODEL_DS_ID, new BatteryCheckerForModelId29());
        BATTERY_CHECKERS_MAP.put(MODEL_RU_ID, new BatteryCheckerForModelId45());
        BATTERY_CHECKERS_MAP.put(MODEL_521_ID, new BatteryCheckerForModelId88());
        BATTERY_CHECKERS_MAP.put(MODEL_DT25_ID, new BatteryCheckerForModelId124());
    }

    public IBatteryChecker getBatteryChecker() {
        int vehicleLineId = MelcoPL.getVehicleLineId();
        IBatteryChecker batteryChecker = BATTERY_CHECKERS_MAP.get(vehicleLineId);
        if (batteryChecker == null) {
            batteryChecker = new BatteryCheckerDefault();
        }
        return batteryChecker;
    }
}
