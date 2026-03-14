/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.di;

import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.shortcutcategory.GetShortcutCategoriesInteractor;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderWeakReference;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.shortcut.ShortcutCategoryRepositoryProvider;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class GetShortcutCategoriesInteractorProvider extends
        ProviderWeakReference<GetShortcutCategoriesInteractor> {
    private final ShortcutCategoryRepositoryProvider mRepositoryProvider;
    private final AvailableCategoriesFilterProvider mAvailableCategoriesFilterProvider;

    public GetShortcutCategoriesInteractorProvider(
            ShortcutCategoryRepositoryProvider repositoryProvider,
            AvailableCategoriesFilterProvider availableCategoriesFilterProvider) {
        mRepositoryProvider = repositoryProvider;
        mAvailableCategoriesFilterProvider = availableCategoriesFilterProvider;
    }

    @Override
    protected GetShortcutCategoriesInteractor create() {
        return new GetShortcutCategoriesInteractor(mRepositoryProvider.get(),
                mAvailableCategoriesFilterProvider.get());
    }
}
