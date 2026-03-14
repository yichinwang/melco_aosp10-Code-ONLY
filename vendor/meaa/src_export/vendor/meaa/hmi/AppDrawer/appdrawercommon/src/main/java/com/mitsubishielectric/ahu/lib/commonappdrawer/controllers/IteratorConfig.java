/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.lib.commonappdrawer.controllers;

import java.util.List;
import java.util.Map;

/**
 * Created by Taras Butkevych (taras.butkevych@globallogic.com) on 03.05.23.
 */

public class IteratorConfig {
    public static final int sDefaultMaxItemCount = 1;
    private final SelectableItemsIterator mSelectableItemsIterator;
    private int mMaxItemInColumn;

    private IteratorConfig(SelectableItemsIterator selectableItemsIterator, int maxItemInColumn) {
        mSelectableItemsIterator = selectableItemsIterator;
        mMaxItemInColumn = maxItemInColumn;
    }

    public static IteratorConfig createDefaultIteratorConfig() {
        return new IteratorConfig(new DefaultItemsIteratorController(), sDefaultMaxItemCount);
    }

    public static IteratorConfig createCategoryIteratorConfig(List data) {
        return new IteratorConfig(new CategoryItemsIteratorController(data), sDefaultMaxItemCount);
    }

    public static IteratorConfig createCommonIteratorConfig(List data, FeatureStatus featureStatus,
                                                            int maxItemInColumn) {
        return new IteratorConfig(new SelectableItemsIteratorController(data, featureStatus),
                maxItemInColumn);
    }

    public static IteratorConfig createShortcutIteratorConfig(List data,
                                                              Map<Integer, String> shortcutIdToAppUniqueName,
                                                              int maxItemInColumn) {
        return new IteratorConfig(new ShortcutItemsIteratorController(data,
                shortcutIdToAppUniqueName), maxItemInColumn);
    }

    public SelectableItemsIterator getSelectableItemsIterator() {
        return mSelectableItemsIterator;
    }

    public int getMaxItemInColumn() {
        return mMaxItemInColumn;
    }
}
