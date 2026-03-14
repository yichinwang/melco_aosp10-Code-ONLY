/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.service.di.account;

import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.account.GetAccountDataInteractorProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderWeakReference;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common.MainThreadExecutorProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.page.InitPagesInteractorProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.restore.PageRestorerProvider;
import com.mitsubishielectric.ahu.launcher.service.account.KeepCurrentDataResolver;

/**
 * Created by Stepan Tarasenko (stepan.tarasenko@globallogic.com) on 30.09.20
 */
public class KeepCurrentDataResolverProvider extends ProviderWeakReference<KeepCurrentDataResolver> {
    private final PageRestorerProvider mPageRestorerProvider;
    private final GetAccountDataInteractorProvider mGetAccountDataInteractorProvider;
    private final InitPagesInteractorProvider mInitPagesInteractorProvider;
    private final MainThreadExecutorProvider mMainThreadExecutorProvider;

    public KeepCurrentDataResolverProvider(PageRestorerProvider pageRestorerProvider,
                                           GetAccountDataInteractorProvider getAccountDataInteractorProvider,
                                           InitPagesInteractorProvider initPagesInteractorProvider,
                                           MainThreadExecutorProvider mainThreadExecutorProvider) {
        mPageRestorerProvider = pageRestorerProvider;
        mGetAccountDataInteractorProvider = getAccountDataInteractorProvider;
        mInitPagesInteractorProvider = initPagesInteractorProvider;
        mMainThreadExecutorProvider = mainThreadExecutorProvider;
    }

    @Override
    protected KeepCurrentDataResolver create() {
        return new KeepCurrentDataResolver(mPageRestorerProvider.get(),
                mGetAccountDataInteractorProvider.get(), mInitPagesInteractorProvider.get(),
                mMainThreadExecutorProvider.get());
    }
}
