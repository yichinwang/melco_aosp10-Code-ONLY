/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.domain.brandpage;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.common.vehicleconfig.VCConstants;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.brandpage.vehiclepageparam.EvBrandPageParams;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.brandpage.vehiclepageparam.JeepBrandPageParams;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.brandpage.vehiclepageparam.NoBrandPageParams;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.brandpage.vehiclepageparam.RamBrandPageParams;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.brandpage.vehiclepageparam.RuBrandPageParams;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.brandpage.vehiclepageparam.SrtBrandPageParams;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.brandpage.vehiclepageparam.TrxBrandPageParams;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.brandpage.vehiclepageparam.VehicleBrandPageParams;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.config.ConfigManager;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */
public class VehicleBrandPageParamsFactory {

    private static final String TAG = VehicleBrandPageParamsFactory.class.getSimpleName();

    private final ConfigManager mConfigManager;

    public VehicleBrandPageParamsFactory(ConfigManager configManager) {
        mConfigManager = configManager;
    }

    // At the moment R1L support ONLY configurations that create ONLY RamBrandPageParams
    public VehicleBrandPageParams create() {
        GLog.d(TAG, "create()");

        VehicleBrandPageParams result;
        String vehicleModel = mConfigManager.getVehicleModel();
        int vehicleBrand = mConfigManager.getVehicleBrand();
        boolean isSrtPresent = mConfigManager.getSrtVehiclePresent() == VCConstants.SrtVehiclePresent.SET;
        boolean isDriveModePresent = mConfigManager.getSrtVehiclePresent() == VCConstants.DriveModePresent.SET;
        int hybridType = mConfigManager.getHybridType();

        if (vehicleModel.equals(VCConstants.VehicleModel.RU)) {
            result = new RuBrandPageParams();
        } else if (vehicleBrand == VCConstants.BrandConfigurationPNet.PNET_RAM ||
                vehicleBrand == VCConstants.BrandConfigurationPNet.PNET_CHRYSLER ||
                vehicleBrand == VCConstants.BrandConfiguration.RAM) {
            if (isSrtPresent) {
                result = new SrtBrandPageParams();
            } else {
                result = new RamBrandPageParams();
            }
        } else if (vehicleBrand == VCConstants.BrandConfigurationPNet.PNET_JEEP) {
            result = new JeepBrandPageParams();
        } else if (hybridType == VCConstants.HybridType.PHEV || hybridType == VCConstants.HybridType.BEV) {
            result = new EvBrandPageParams();
        } else if (isSrtPresent && isDriveModePresent && vehicleModel.equals(VCConstants.VehicleModel.DT)) {
            result = new TrxBrandPageParams();
        } else {
            result = new NoBrandPageParams();
        }

        GLog.d(TAG, "create(): " + result);
        return result;
    }
}
