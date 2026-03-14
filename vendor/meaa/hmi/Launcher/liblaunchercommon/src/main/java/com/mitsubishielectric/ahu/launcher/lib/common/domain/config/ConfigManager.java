/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.domain.config;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.common.vehicleconfig.VehicleConfig;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class ConfigManager {
    private static final String TAG = ConfigManager.class.getSimpleName();
    private final VehicleConfigManager mVehicleConfigManager;

    public ConfigManager(VehicleConfigManager vehicleConfigManager) {
        mVehicleConfigManager = vehicleConfigManager;
    }

    public int getVehicleBrand() {
        GLog.d(TAG, "getVehicleBrand()");
        int vehicleBrand = VehicleConfig.getVehicleBrand(mVehicleConfigManager);
        GLog.d(TAG, "vehicleBrand = " + vehicleBrand);
        return vehicleBrand;
    }

    public int getVehicleLine() {
        GLog.d(TAG, "getVehicleLine()");
        int vehicleLine = VehicleConfig.getVehicleLine(mVehicleConfigManager);
        GLog.d(TAG, "vehicleLine = " + vehicleLine);
        return vehicleLine;
    }

    public String getVehicleModel() {
        GLog.d(TAG, "getVehicleModel()");
        String vehicleModel = VehicleConfig.getVehicleModel(mVehicleConfigManager);
        GLog.d(TAG, "vehicleModel = " + vehicleModel);
        return vehicleModel;
    }

    public int getSrtVehiclePresent() {
        GLog.d(TAG, "getSrtVehiclePresent()");
        int srtVehiclePresent = VehicleConfig.getSrtVehiclePresent(mVehicleConfigManager);
        GLog.d(TAG, "srtVehiclePresent = " + srtVehiclePresent);
        return srtVehiclePresent;
    }

    public int getDriveModeFeaturePresent() {
        GLog.d(TAG, "getDriveModeFeaturePresent()");
        int driveModeFeaturePresent = VehicleConfig.getDriveModeFeaturePresent(mVehicleConfigManager);
        GLog.d(TAG, "driveModeFeaturePresent = " + driveModeFeaturePresent);
        return driveModeFeaturePresent;
    }

    public int getHybridType() {
        GLog.d(TAG, "getHybridType()");
        int hybridType = VehicleConfig.getHybridType(mVehicleConfigManager);
        GLog.d(TAG, "hybridType = " + hybridType);
        return hybridType;
    }

    public int getCanArch() {
        GLog.d(TAG, "getCanArch()");
        int canArch = VehicleConfig.getCANArchitecture(mVehicleConfigManager);
        GLog.d(TAG, "getCanArch = " + canArch);
        return canArch;
    }
}
