/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.account;

import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderNewInstance;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common.BackgroundThreadExecutorProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.OnAccountInitializedListenerWrapper;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class OnAccountInitializedListenerWrapperProvider
        extends ProviderNewInstance<OnAccountInitializedListenerWrapper> {
    private final BackgroundThreadExecutorProvider mBackgroundThreadExecutorProvider;

    public OnAccountInitializedListenerWrapperProvider(
            BackgroundThreadExecutorProvider backgroundThreadExecutorProvider) {
        mBackgroundThreadExecutorProvider = backgroundThreadExecutorProvider;
    }

    @Override
    protected OnAccountInitializedListenerWrapper create() {
        return new OnAccountInitializedListenerWrapper(mBackgroundThreadExecutorProvider.get());
    }
}
