/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.di;

import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderNewInstance;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common.MainThreadExecutorProvider;
import com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.chooseshortcut.TBMAppsStatusUpdatedListenerWrapper;

/**
 * Created by Yelyzaveta Arkhypska (yelyzaveta.arkhypska@globallogic.com)
 */

public class TBMAppsStatusUpdatedListenerWrapperProvider
        extends ProviderNewInstance<TBMAppsStatusUpdatedListenerWrapper> {
    private final MainThreadExecutorProvider mMainThreadExecutorProvider;

    public TBMAppsStatusUpdatedListenerWrapperProvider(
            MainThreadExecutorProvider mainThreadExecutorProvider) {
        mMainThreadExecutorProvider = mainThreadExecutorProvider;
    }

    @Override
    protected TBMAppsStatusUpdatedListenerWrapper create() {
        return new TBMAppsStatusUpdatedListenerWrapper(mMainThreadExecutorProvider.get());
    }
}
