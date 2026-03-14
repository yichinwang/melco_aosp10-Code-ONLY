/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.service.di.page;

import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderWeakReference;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.page.PageFactoryProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.widget.CleanWidgetResourcesInteractorProvider;
import com.mitsubishielectric.ahu.launcher.service.availablepages.AvailablePageLayoutTypesFilter;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */
public class AvailablePageLayoutTypesFilterProvider extends
        ProviderWeakReference<AvailablePageLayoutTypesFilter> {
    private final PageFactoryProvider mPageFactoryProvider;
    private final CleanWidgetResourcesInteractorProvider mCleanWidgetResourcesInteractorProvider;

    public AvailablePageLayoutTypesFilterProvider(PageFactoryProvider pageFactoryProvider,
                                                  CleanWidgetResourcesInteractorProvider cleanWidgetResourcesInteractorProvider) {
        mPageFactoryProvider = pageFactoryProvider;
        mCleanWidgetResourcesInteractorProvider = cleanWidgetResourcesInteractorProvider;
    }

    @Override
    protected AvailablePageLayoutTypesFilter create() {
        return new AvailablePageLayoutTypesFilter(mPageFactoryProvider.get(),
                mCleanWidgetResourcesInteractorProvider.get());
    }
}
