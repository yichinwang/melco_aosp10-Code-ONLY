/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.configprovider;

import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;

/**
 * This class is responsible for initialization and store link to ConfigProvider
 */
public class ConfigInteraction {

    private final ConfigProvider mConfigProvider;

    public ConfigInteraction(VehicleConfigManager vehicleConfigManager) {
        VehicleConfigReaderAdapter vcAdapter = new VehicleConfigReaderAdapter(vehicleConfigManager);
        mConfigProvider = new ConfigProvider(vcAdapter);
    }

    public IArchitectureProvider getArchitectureProvider() {
        return getConfigProvider();
    }

    public ITBMConfigurationProvider getTbmConfigurationProvider() {
        return getConfigProvider();
    }

    public IMarketAreaProvider getMarketAreaProvider() {
        return getConfigProvider();
    }

    public IVehicleModelProvider getVehicleModelProvider() {
        return getConfigProvider();
    }

    public IECallButtonVariantProvider getECallButtonVariantProvider() {
        return getConfigProvider();
    }

    private ConfigProvider getConfigProvider() {
        return mConfigProvider;
    }
}
