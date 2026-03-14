/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common;

import com.mitsubishielectric.ahu.launcher.lib.common.domain.config.ConfigManager;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderWeakReference;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class ConfigManagerProvider extends ProviderWeakReference<ConfigManager> {
    private final VehicleConfigManager mVehicleConfigManager;

    public ConfigManagerProvider(VehicleConfigManager vehicleConfigManager) {
        mVehicleConfigManager = vehicleConfigManager;
    }

    @Override
    protected ConfigManager create() {
        return new ConfigManager(mVehicleConfigManager);
    }
}
