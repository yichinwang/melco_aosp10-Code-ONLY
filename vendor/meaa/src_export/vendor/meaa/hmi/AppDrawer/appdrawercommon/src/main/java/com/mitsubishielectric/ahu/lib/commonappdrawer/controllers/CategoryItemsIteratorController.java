/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.lib.commonappdrawer.controllers;

import com.mitsubishielectric.ahu.lib.commonappdrawer.R1LApplication;

import java.util.List;

/**
 * Created by Taras Butkevych (taras.butkevych@globallogic.com) on 03.05.23.
 */

public class CategoryItemsIteratorController implements SelectableItemsIterator {
    private final List<R1LApplication> mData;

    public CategoryItemsIteratorController(List data) {
        mData = data;
    }

    @Override
    public int getNextIndex(int currentIndex) {
        if (isOutOfBounds(currentIndex)) {
            currentIndex = ItemIteratorController.UNDEFINED;
        }
        int newIndex = currentIndex + 1;
        return isOutOfBounds(newIndex) ? currentIndex : newIndex;
    }

    @Override
    public int getPreviousIndex(int currentIndex) {
        if (isOutOfBounds(currentIndex)) {
            return getNextIndex(currentIndex);
        }
        int newIndex = currentIndex - 1;
        return isOutOfBounds(newIndex) ? currentIndex : newIndex;
    }

    private boolean isOutOfBounds(int index) {
        return index < 0 || index >= mData.size();
    }
}
