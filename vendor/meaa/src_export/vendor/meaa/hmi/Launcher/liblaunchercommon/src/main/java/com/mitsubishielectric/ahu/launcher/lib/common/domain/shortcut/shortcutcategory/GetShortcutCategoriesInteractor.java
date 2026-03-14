/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.shortcutcategory;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.lib.common.data.shortcut.shortcutcategory.ShortcutCategoryRepository;

import java.util.List;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class GetShortcutCategoriesInteractor {
    private static final String TAG = GetShortcutCategoriesInteractor.class.getSimpleName();
    private final ShortcutCategoryRepository mShortcutCategoryRepository;
    private final AvailableCategoriesFilter mAvailableCategoriesFilter;

    public GetShortcutCategoriesInteractor(ShortcutCategoryRepository shortcutCategoryRepository,
                                           AvailableCategoriesFilter availableCategoriesFilter) {
        mShortcutCategoryRepository = shortcutCategoryRepository;
        mAvailableCategoriesFilter = availableCategoriesFilter;
    }

    public List<ShortcutCategory> getShortcutCategories() {
        GLog.d(TAG, "getShortcutCategories()");
        List<ShortcutCategory> shortcutCategories = mShortcutCategoryRepository
                .loadShortcutCategories();
        GLog.d(TAG, "getShortcutCategories(); shortcutCategories = " + shortcutCategories);
        List<ShortcutCategory> filteredCategories = mAvailableCategoriesFilter
                .filter(shortcutCategories);
        GLog.d(TAG, "getShortcutCategories(); filteredCategories = " + filteredCategories);
        return filteredCategories;
    }
}
