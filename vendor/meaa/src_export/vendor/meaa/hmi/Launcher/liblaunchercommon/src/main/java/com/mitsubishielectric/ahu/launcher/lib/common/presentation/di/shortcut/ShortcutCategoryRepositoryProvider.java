/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.shortcut;

import android.content.Context;

import com.mitsubishielectric.ahu.launcher.lib.common.data.shortcut.shortcutcategory.ShortcutCategoryRepository;
import com.mitsubishielectric.ahu.launcher.lib.common.data.shortcut.shortcutcategory.VehicleExcludedCategoriesFactory;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderWeakReference;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common.CategoriesLabelResolverProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common.ConfigManagerProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common.ProviderCommonProvider;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class ShortcutCategoryRepositoryProvider extends
        ProviderWeakReference<ShortcutCategoryRepository> {
    private final Context mContext;
    private final ProviderCommonProvider mProviderCommonProvider;
    private final ConfigManagerProvider mConfigManagerProvider;
    private final CategoriesLabelResolverProvider mCategoriesLabelResolverProvider;

    public ShortcutCategoryRepositoryProvider(Context context,
                                              ProviderCommonProvider providerCommonProvider,
                                              ConfigManagerProvider configManagerProvider,
                                              CategoriesLabelResolverProvider categoriesLabelResolverProvider) {
        mContext = context;
        mProviderCommonProvider = providerCommonProvider;
        mConfigManagerProvider = configManagerProvider;
        mCategoriesLabelResolverProvider = categoriesLabelResolverProvider;
    }

    @Override
    protected ShortcutCategoryRepository create() {
        VehicleExcludedCategoriesFactory excludedCategoriesFactory =
                new VehicleExcludedCategoriesFactory(mConfigManagerProvider.get());
        Context context = mContext.getApplicationContext();
        return new ShortcutCategoryRepository(context, mProviderCommonProvider.get(),
                excludedCategoriesFactory, mCategoriesLabelResolverProvider.get());
    }
}
