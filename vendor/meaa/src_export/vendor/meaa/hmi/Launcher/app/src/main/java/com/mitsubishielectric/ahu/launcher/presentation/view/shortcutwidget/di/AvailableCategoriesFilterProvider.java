/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.di;

import com.mitsubishielectric.ahu.launcher.lib.common.domain.common.LauncherExtServiceManager;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.shortcutcategory.AvailableCategoriesFilter;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderWeakReference;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class AvailableCategoriesFilterProvider extends
        ProviderWeakReference<AvailableCategoriesFilter> {
    private final LauncherExtServiceManager mLauncherExtServiceManager;

    public AvailableCategoriesFilterProvider(LauncherExtServiceManager launcherExtServiceManager) {
        mLauncherExtServiceManager = launcherExtServiceManager;
    }

    @Override
    protected AvailableCategoriesFilter create() {
        return new AvailableCategoriesFilter(mLauncherExtServiceManager);
    }
}
