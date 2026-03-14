/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.lib.commonappdrawer.controllers;

import com.mitsubishielectric.ahu.lib.commonappdrawer.R1LApplication;

import java.util.List;
import java.util.Map;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */

public class ShortcutItemsIteratorController implements SelectableItemsIterator {
    private final List<R1LApplication> mData;
    private final Map<Integer, String> mShortcutIdToAppUniqueName;

    public ShortcutItemsIteratorController(List data, Map<Integer,
            String> shortcutIdToAppUniqueName) {
        mData = data;
        mShortcutIdToAppUniqueName = shortcutIdToAppUniqueName;
    }

    @Override
    public int getNextIndex(int currentIndex) {
        if (isOutOfBounds(currentIndex)) {
            currentIndex = ItemIteratorController.UNDEFINED;
        }

        int newIndex = currentIndex + 1;
        if (isOutOfBounds(currentIndex)) {
            newIndex = 0;
        }
        while (!isValid(newIndex)) {
            newIndex++;
            if (isOutOfBounds(newIndex)) {
                return currentIndex;
            }
        }
        return newIndex;
    }

    @Override
    public int getPreviousIndex(int currentIndex) {
        if (isOutOfBounds(currentIndex)) {
            return getNextIndex(currentIndex);
        }

        int newIndex = currentIndex - 1;
        while (!isValid(newIndex)) {
            newIndex--;
            if (isOutOfBounds(newIndex)) {
                return currentIndex;
            }
        }
        return newIndex;
    }

    private boolean isOutOfBounds(int index) {
        return index < 0 || index >= mData.size();
    }

    private boolean isValid(int index) {
        if (mData == null || isOutOfBounds(index)) return false;
        R1LApplication app = mData.get(index);
        return app != null && !mShortcutIdToAppUniqueName.containsValue(app.getUniqueName());
    }
}
