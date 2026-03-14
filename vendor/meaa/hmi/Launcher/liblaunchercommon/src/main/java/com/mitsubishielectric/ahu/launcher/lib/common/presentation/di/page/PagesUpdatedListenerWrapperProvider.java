/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.page;

import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderNewInstance;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common.MainThreadExecutorProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.page.PagesUpdatedListenerWrapper;

/**
 * Created by Tamara Sivtsova <tamara.sivtsova@globallogic.com>
 */
public class PagesUpdatedListenerWrapperProvider
        extends ProviderNewInstance<PagesUpdatedListenerWrapper> {

    private final MainThreadExecutorProvider mMainThreadExecutorProvider;

    public PagesUpdatedListenerWrapperProvider(
            MainThreadExecutorProvider mainThreadExecutorProvider) {
        mMainThreadExecutorProvider = mainThreadExecutorProvider;
    }

    @Override
    protected PagesUpdatedListenerWrapper create() {
        return new PagesUpdatedListenerWrapper(mMainThreadExecutorProvider.get());
    }
}
