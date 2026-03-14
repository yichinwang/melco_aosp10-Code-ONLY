/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.di;

import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderNewInstance;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common.MainThreadExecutorProvider;
import com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.common.ShortcutUpdatesListenerWrapper;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class ShortcutUpdatesListenerWrapperProvider
        extends ProviderNewInstance<ShortcutUpdatesListenerWrapper> {
    private final MainThreadExecutorProvider mMainThreadExecutorProvider;

    public ShortcutUpdatesListenerWrapperProvider(
            MainThreadExecutorProvider mainThreadExecutorProvider) {
        mMainThreadExecutorProvider = mainThreadExecutorProvider;
    }

    @Override
    protected ShortcutUpdatesListenerWrapper create() {
        return new ShortcutUpdatesListenerWrapper(mMainThreadExecutorProvider.get());
    }
}
