/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.di;

import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderNewInstance;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common.BackgroundThreadExecutorProvider;
import com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.common.ShortcutUpdatesTimeoutController;

/**
 * Created by Tamara Sivtsova <tamara.sivtsova@globallogic.com>
 */
public class ShortcutUpdatesTimeoutControllerProvider extends
        ProviderNewInstance<ShortcutUpdatesTimeoutController> {
    private final BackgroundThreadExecutorProvider mBackgroundThreadExecutorProvider;

    public ShortcutUpdatesTimeoutControllerProvider(BackgroundThreadExecutorProvider backgroundThreadExecutorProvider) {
        mBackgroundThreadExecutorProvider = backgroundThreadExecutorProvider;
    }

    @Override
    protected ShortcutUpdatesTimeoutController create() {
        return new ShortcutUpdatesTimeoutController(mBackgroundThreadExecutorProvider.get());
    }
}
