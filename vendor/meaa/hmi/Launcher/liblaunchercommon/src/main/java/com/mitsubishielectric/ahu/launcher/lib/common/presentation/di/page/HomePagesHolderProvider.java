/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.page;

import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.account.OnAccountInitializedListenerWrapperProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderStrongReference;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common.LauncherServiceProxyProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.page.HomePagesHolder;

/**
 * Created by Tamara Sivtsova <tamara.sivtsova@globallogic.com>
 */
public class HomePagesHolderProvider extends ProviderStrongReference<HomePagesHolder> {

    private final OnAccountInitializedListenerWrapperProvider mOnAccountInitializedListenerWrapperProvider;
    private final PagesUpdatedListenerWrapperProvider mPagesUpdatedListenerWrapperProvider;
    private final LauncherServiceProxyProvider mLauncherServiceProxyProvider;
    private final PageMapperProvider mPageMapperProvider;

    public HomePagesHolderProvider(OnAccountInitializedListenerWrapperProvider onAccountInitializedListenerWrapperProvider,
                                   PagesUpdatedListenerWrapperProvider pagesUpdatedListenerWrapperProvider,
                                   LauncherServiceProxyProvider launcherServiceProxyProvider,
                                   PageMapperProvider pageMapperProvider) {
        mOnAccountInitializedListenerWrapperProvider = onAccountInitializedListenerWrapperProvider;
        mPagesUpdatedListenerWrapperProvider = pagesUpdatedListenerWrapperProvider;
        mLauncherServiceProxyProvider = launcherServiceProxyProvider;
        mPageMapperProvider = pageMapperProvider;
    }

    @Override
    protected HomePagesHolder create() {
        return new HomePagesHolder(mLauncherServiceProxyProvider.get(),
                mOnAccountInitializedListenerWrapperProvider.get(),
                mPagesUpdatedListenerWrapperProvider.get(), mPageMapperProvider.get());
    }
}
