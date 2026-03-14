/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.data.shortcut.shortcutcategory;

import android.appwidget.AppWidgetProviderInfo;
import android.content.Context;
import android.content.pm.PackageManager;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.lib.common.data.common.ProviderCommon;
import com.mitsubishielectric.ahu.launcher.lib.common.data.shortcut.shortcutcategory.vehiclecategory.VehicleExcludedCategories;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.shortcutcategory.DefinedShortcutCategory;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.shortcutcategory.ShortcutCategory;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class ShortcutCategoryRepository {
    private static final String TAG = ShortcutCategoryRepository.class.getSimpleName();
    private static final String SHORTCUT_PROVIDER_CONTENT_TYPE_VALUE = "shortcut";
    private final Context mContext;
    private final ProviderCommon mProviderCommon;
    private final VehicleExcludedCategoriesFactory mExcludedCategoriesFactory;
    private final CategoriesLabelResolver mCategoriesLabelResolver;

    public ShortcutCategoryRepository(Context context, ProviderCommon providerCommon,
                                      VehicleExcludedCategoriesFactory excludedCategoriesFactory,
                                      CategoriesLabelResolver categoriesLabelResolver) {
        mContext = context;
        mProviderCommon = providerCommon;
        mExcludedCategoriesFactory = excludedCategoriesFactory;
        mCategoriesLabelResolver = categoriesLabelResolver;
    }

    public List<ShortcutCategory> loadShortcutCategories() {
        GLog.d(TAG, "loadShortcutCategories()");
        // TODO factory must be moved to domain
        VehicleExcludedCategories vehicleExcludedCategories =
                mExcludedCategoriesFactory.createVehicleExcludedCategories();
        EnumSet<DefinedShortcutCategory> excludedCategories = vehicleExcludedCategories
                .getExcludedCategories();
        return mProviderCommon.getProvidersByContentType(SHORTCUT_PROVIDER_CONTENT_TYPE_VALUE)
                .stream()
                .filter(providerInfo -> {
                    boolean shouldBeIncluded = true;
                    String providerName =
                            mProviderCommon.getProviderName(providerInfo);
                    Optional<DefinedShortcutCategory> optionalCategory =
                            Arrays.stream(DefinedShortcutCategory.values())
                                    .filter(definedShortcutCategory ->
                                            definedShortcutCategory.getCategoryName()
                                                    .equals(providerName))
                                    .findFirst();
                    if (optionalCategory.isPresent()) {
                        DefinedShortcutCategory category = optionalCategory.get();
                        shouldBeIncluded = !excludedCategories.contains(category);
                    }
                    GLog.d(TAG, "loadShortcutCategories(); category name = " + providerName + ";" +
                            " included = " + shouldBeIncluded);
                    return shouldBeIncluded;
                })
                .map(this::mapToShortcutCategory)
                .collect(Collectors.toList());
    }

    private ShortcutCategory mapToShortcutCategory(AppWidgetProviderInfo providerInfo) {
        Drawable icon = null;
        try {
            String packageName = providerInfo.provider.getPackageName();
            Resources resources = mContext.getPackageManager().getResourcesForApplication(packageName);
            icon = resources.getDrawable(providerInfo.icon, mContext.getTheme());
        } catch (PackageManager.NameNotFoundException e) {
            GLog.d(TAG, "mapToShortcutCategory(): " + e.getMessage());
        }
        String categoryName = mProviderCommon.getProviderName(providerInfo);
        String label = mCategoriesLabelResolver.resolveLabel(providerInfo, categoryName);
        return new ShortcutCategory(icon, label, categoryName, providerInfo.provider);
    }
}
