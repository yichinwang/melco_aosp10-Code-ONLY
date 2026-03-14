/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.service.di.page;

import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderWeakReference;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.page.InitPagesInteractorProvider;
import com.mitsubishielectric.ahu.launcher.service.account.PagesProcessor;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.page.GetBrandPagesInteractorProvider;

/**
 * Created by Tamara Sivtsova <tamara.sivtsova@globallogic.com>
 */
public class PagesProcessorProvider extends ProviderWeakReference<PagesProcessor> {

    private final DefaultPagesProviderFactoryProvider mDefaultPagesProviderFactoryProvider;
    private final InitPagesInteractorProvider mInitPagesInteractorProvider;
    private final AvailablePageLayoutTypesFilterProvider mAvailablePageLayoutTypesFilterProvider;
    private final GetBrandPagesInteractorProvider mGetBrandPagesInteractorProvider;

    public PagesProcessorProvider(DefaultPagesProviderFactoryProvider defaultPagesProviderFactoryProvider,
                                  InitPagesInteractorProvider initPagesInteractorProvider,
                                  AvailablePageLayoutTypesFilterProvider availablePageLayoutTypesFilterProvider,
                                  GetBrandPagesInteractorProvider getBrandPagesInteractorProvider
    ) {
        mDefaultPagesProviderFactoryProvider = defaultPagesProviderFactoryProvider;
        mInitPagesInteractorProvider = initPagesInteractorProvider;
        mAvailablePageLayoutTypesFilterProvider = availablePageLayoutTypesFilterProvider;
        mGetBrandPagesInteractorProvider = getBrandPagesInteractorProvider;
    }

    @Override
    protected PagesProcessor create() {
        return new PagesProcessor(mDefaultPagesProviderFactoryProvider.get(),
                mInitPagesInteractorProvider.get(),
                mAvailablePageLayoutTypesFilterProvider.get(),
                mGetBrandPagesInteractorProvider.get());
    }
}
