/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.lib.commonappdrawer.controllers;

import com.mitsubishielectric.ahu.lib.commonappdrawer.R1LApplication;

import java.util.List;

import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.PACKAGE_NAME_TOGGLE_WILDCARD;

/**
 * Created by Taras Butkevych (taras.butkevych@globallogic.com) on 03.05.23.
 */

public class SelectableItemsIteratorController implements SelectableItemsIterator {
    private FeatureStatus mFeatureStatusProvider;
    private List<R1LApplication> mData;

    public SelectableItemsIteratorController(List<R1LApplication> data, FeatureStatus featureStatus) {
        mData = data;
        mFeatureStatusProvider = featureStatus;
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

    private boolean isValid(int index) {
        if (mData == null || isOutOfBounds(index)) return false;
        R1LApplication app = mData.get(index);
        return app != null && isEnabled(app);
    }

    private boolean isOutOfBounds(int index) {
        return index < 0 || index >= mData.size();
    }

    private boolean isEnabled(R1LApplication app) {
        boolean result;
        if ((app.isEnabled() && (app.isDisabledByOta() || app.isDisabledByAppManager()))
                || app.isDisabledByTBM() || app.isDisabledByAntiTheft()) {
            result = false;
        } else if (isToggleButton(app.getPackageName())) {
            result = mFeatureStatusProvider.isFeatureEnabled(app.getPackageName());
        } else {
            result = app.isEnabled();
        }

        if (app.isEnabled() && app.isDisabledByCarInMotion()) {
            result = false;
        }
        return result;
    }

    private boolean isToggleButton(String name) {
        return name.startsWith(PACKAGE_NAME_TOGGLE_WILDCARD);
    }
}
