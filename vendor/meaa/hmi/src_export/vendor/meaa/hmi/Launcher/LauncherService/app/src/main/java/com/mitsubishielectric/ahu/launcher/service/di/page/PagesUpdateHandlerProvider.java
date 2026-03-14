/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.service.di.page;

import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderStrongReference;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common.MainThreadExecutorProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.page.GetPagesInteractorProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.page.InitPagesInteractorProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.page.PageMapperProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.page.PageRepositoryProvider;
import com.mitsubishielectric.ahu.launcher.service.page.PagesUpdateHandler;

/**
 * Created by Tamara Sivtsova <tamara.sivtsova@globallogic.com>
 */
public class PagesUpdateHandlerProvider extends ProviderStrongReference<PagesUpdateHandler> {
    private final PageRepositoryProvider mPageRepositoryProvider;
    private final InitPagesInteractorProvider mInitPagesInteractorProvider;
    private final GetPagesInteractorProvider mGetPagesInteractorProvider;
    private final PageMapperProvider mPageMapperProvider;
    private final MainThreadExecutorProvider mMainThreadExecutorProvider;

    public PagesUpdateHandlerProvider(PageRepositoryProvider pageRepositoryProvider,
                                      InitPagesInteractorProvider initPagesInteractorProvider,
                                      GetPagesInteractorProvider getPagesInteractorProvider,
                                      PageMapperProvider pageMapperProvider,
                                      MainThreadExecutorProvider mainThreadExecutorProvider) {
        mPageRepositoryProvider = pageRepositoryProvider;
        mInitPagesInteractorProvider = initPagesInteractorProvider;
        mGetPagesInteractorProvider = getPagesInteractorProvider;
        mPageMapperProvider = pageMapperProvider;
        mMainThreadExecutorProvider = mainThreadExecutorProvider;
    }

    @Override
    protected PagesUpdateHandler create() {
        return new PagesUpdateHandler(mPageRepositoryProvider.get(),
                mInitPagesInteractorProvider.get(), mGetPagesInteractorProvider.get(),
                mPageMapperProvider.get(), mMainThreadExecutorProvider.get());
    }
}
