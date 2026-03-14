/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.data.shortcut.shortcutcategory;

import android.appwidget.AppWidgetProviderInfo;
import android.content.Context;
import android.content.res.Resources;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.common.vehicleconfig.VehicleConfig;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.shortcutcategory.DefinedShortcutCategory;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.common.LauncherExtServiceManager;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.IFeatureSetService;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */
public final class CategoriesLabelResolver {
    private static final String TAG = CategoriesLabelResolver.class.getSimpleName();
    private final Context mContext;
    private final LauncherExtServiceManager mLauncherExtServiceManager;

    public CategoriesLabelResolver(Context context,
                                   LauncherExtServiceManager launcherExtServiceManager) {
        mContext = context;
        mLauncherExtServiceManager = launcherExtServiceManager;
    }

    public String resolveLabel(AppWidgetProviderInfo providerInfo, String categoryName) {
        GLog.d(TAG, "resolveLabel(); categoryName = " + categoryName);
        String label = null;
        if (DefinedShortcutCategory.COMFORT.getCategoryName().equals(categoryName)) {
            IFeatureSetService featureSetService = mLauncherExtServiceManager.getFeatureSetService();
            Resources resources = mContext.getResources();
            if (!VehicleConfig.isHeatedSteeringWheelAvailable(featureSetService)) {
                label = resources.getString(hmi.common.resources.R.string.home_widget_seats);
                GLog.d(TAG, "resolveLabel(); comfort custom label");
            }
        }
        if (label == null) {
            label = providerInfo.loadLabel(mContext.getPackageManager());
        }
        GLog.d(TAG, "resolveLabel(); label = " + label);
        return label;
    }
}
