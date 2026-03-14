/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.chooseshortcut.adapter;

import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.shortcutcategory.DefinedShortcutCategory;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.shortcutcategory.ShortcutCategory;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

class ShortcutCategoriesSorter {
    private final List<ShortcutCategory> mShortcutCategories;

    ShortcutCategoriesSorter(List<ShortcutCategory> shortcutCategories) {
        mShortcutCategories = shortcutCategories;
    }

    List<ShortcutCategory> sortAndGet() {
        mShortcutCategories.sort(new ShortcutCategoriesComparator());
        return mShortcutCategories;
    }

    static class ShortcutCategoriesComparator implements Comparator<ShortcutCategory> {
        private final List<String> canonicalItemsOrder = Stream.of(
                DefinedShortcutCategory.CONTROLS.getCategoryName(),
                DefinedShortcutCategory.MAKE_A_CALL.getCategoryName(),
                DefinedShortcutCategory.MEDIA.getCategoryName(),
                DefinedShortcutCategory.COMFORT.getCategoryName(),
                DefinedShortcutCategory.APPS.getCategoryName(),
                DefinedShortcutCategory.NAVI.getCategoryName())
                .collect(Collectors.toList());

        @Override
        public int compare(ShortcutCategory o1, ShortcutCategory o2) {
            String value1 = o1.getName();
            String value2 = o2.getName();

            int result;
            int index1 = canonicalItemsOrder.contains(value1) ?
                    canonicalItemsOrder.indexOf(value1) : canonicalItemsOrder.size();
            int index2 = canonicalItemsOrder.contains(value2) ?
                    canonicalItemsOrder.indexOf(value2) : canonicalItemsOrder.size();
            result = Integer.compare(index1, index2);
            return result;
        }
    }
}