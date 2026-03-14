/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.data.shortcut.shortcutcategory;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.common.vehicleconfig.VCConstants;
import com.mitsubishielectric.ahu.launcher.lib.common.data.shortcut.shortcutcategory.vehiclecategory.BevExcludedCategories;
import com.mitsubishielectric.ahu.launcher.lib.common.data.shortcut.shortcutcategory.vehiclecategory.MxExcludedCategories;
import com.mitsubishielectric.ahu.launcher.lib.common.data.shortcut.shortcutcategory.vehiclecategory.PnetExcludedCategories;
import com.mitsubishielectric.ahu.launcher.lib.common.data.shortcut.shortcutcategory.vehiclecategory.RenegadeExcludedCategories;
import com.mitsubishielectric.ahu.launcher.lib.common.data.shortcut.shortcutcategory.vehiclecategory.ToroExcludedCategories;
import com.mitsubishielectric.ahu.launcher.lib.common.data.shortcut.shortcutcategory.vehiclecategory.ToroMcaExcludedCategories;
import com.mitsubishielectric.ahu.launcher.lib.common.data.shortcut.shortcutcategory.vehiclecategory.VehicleExcludedCategories;
import com.mitsubishielectric.ahu.launcher.lib.common.data.shortcut.shortcutcategory.vehiclecategory.WlExcludedCategories;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.config.ConfigManager;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */
// TODO move to domain
public class VehicleExcludedCategoriesFactory {
    private static final String TAG = VehicleExcludedCategoriesFactory.class.getSimpleName();
    private final ConfigManager mConfigManager;

    public VehicleExcludedCategoriesFactory(ConfigManager configManager) {
        mConfigManager = configManager;
    }

    public VehicleExcludedCategories createVehicleExcludedCategories() {
        GLog.d(TAG, "createVehicleExcludedCategories()");

        String vehicleLineModel = mConfigManager.getVehicleModel();

        VehicleExcludedCategories excludedCategories = mapModelToExcludeCategories(vehicleLineModel);
        GLog.d(TAG,
                "chosen vehicle categories = " + excludedCategories.getClass().getSimpleName());
        return excludedCategories;
    }

    private VehicleExcludedCategories mapModelToExcludeCategories(String model) {

        switch (model) {
            case VCConstants.VehicleModel.F500BEV:
                return new BevExcludedCategories();
            case VCConstants.VehicleModel.WL:
                return new WlExcludedCategories();
            case VCConstants.VehicleModel.COMPASS:
                return new MxExcludedCategories();
            case VCConstants.VehicleModel.RENEGADE:
                return new RenegadeExcludedCategories();
            case VCConstants.VehicleModel.TOROMCA:
                return new ToroMcaExcludedCategories();
            case VCConstants.VehicleModel.DT:
            case VCConstants.VehicleModel.DJ_D2:
            case VCConstants.VehicleModel.DS:
            case VCConstants.VehicleModel.RU:
                return new PnetExcludedCategories();
            case VCConstants.VehicleModel.TORO:
            case VCConstants.VehicleModel.TIPO:
            case VCConstants.VehicleModel.DUCATO:
            default:
                return new ToroExcludedCategories();

        }
    }
}