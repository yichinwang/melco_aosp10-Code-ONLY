/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.shortcutcategory;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.common.vehicleconfig.VehicleConfig;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.common.LauncherExtServiceManager;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.IFeatureSetService;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class AvailableCategoriesFilter {
    private static final String TAG = AvailableCategoriesFilter.class.getSimpleName();
    private final LauncherExtServiceManager mLauncherExtServiceManager;

    public AvailableCategoriesFilter(LauncherExtServiceManager launcherExtServiceManager) {
        mLauncherExtServiceManager = launcherExtServiceManager;
    }

    public List<ShortcutCategory> filter(List<ShortcutCategory> shortcutCategories) {
        GLog.d(TAG, "filter(); shortcutCategories = " + shortcutCategories);
        IFeatureSetService featureSetService = mLauncherExtServiceManager.getFeatureSetService();
        return shortcutCategories.stream()
                .filter(shortcutCategory -> isAvailable(shortcutCategory, featureSetService))
                .collect(Collectors.toList());
    }

    private boolean isAvailable(ShortcutCategory shortcutCategory,
                                IFeatureSetService featureSetService) {
        GLog.d(TAG, "isAvailable(); shortcutCategory = " + shortcutCategory
                + "; featureSetService = " + featureSetService);
        boolean isAvailable = true;
        String categoryName = shortcutCategory.getName();
        if (categoryName.equals(DefinedShortcutCategory.COMFORT.getCategoryName())) {
            isAvailable = VehicleConfig.isHeatedSteeringWheelAvailable(featureSetService);
            GLog.d(TAG, "isAvailable(); isHeatedSteeringWheelAvailable = " + isAvailable);
            if (!isAvailable) {
                isAvailable = VehicleConfig.isHeatedSeatsAvailable(featureSetService);
                GLog.d(TAG, "isAvailable(); isHeatedSeatsAvailable = " + isAvailable);
            }
            GLog.d(TAG, "isAvailable(); comfort category available = " + isAvailable);
        }
        if (categoryName.equals(DefinedShortcutCategory.NAVI.getCategoryName())) {
            isAvailable = VehicleConfig.isNaviAvailable(featureSetService);
        }
        if (categoryName.equals(DefinedShortcutCategory.CONTROLS.getCategoryName())) {
            isAvailable = VehicleConfig.isControlsCategoryAvailable(featureSetService);
        }
        return isAvailable;
    }
}
