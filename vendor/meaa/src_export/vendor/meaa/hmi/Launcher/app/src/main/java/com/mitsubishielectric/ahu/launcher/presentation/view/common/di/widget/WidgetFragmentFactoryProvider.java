/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.view.common.di.widget;

import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderWeakReference;
import com.mitsubishielectric.ahu.launcher.presentation.view.homepage.widget.WidgetFragmentFactory;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.widget.WidgetTypeRepositoryProvider;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class WidgetFragmentFactoryProvider extends ProviderWeakReference<WidgetFragmentFactory> {
    private final WidgetTypeRepositoryProvider mAppWidgetTypeRepositoryProvider;
    private final AppWidgetTypeDataResolverProvider mAppWidgetTypeDataResolverProvider;

    public WidgetFragmentFactoryProvider(WidgetTypeRepositoryProvider appWidgetTypeRepositoryProvider,
                                         AppWidgetTypeDataResolverProvider appWidgetTypeDataResolverProvider) {
        mAppWidgetTypeRepositoryProvider = appWidgetTypeRepositoryProvider;
        mAppWidgetTypeDataResolverProvider = appWidgetTypeDataResolverProvider;
    }

    @Override
    protected WidgetFragmentFactory create() {
        return new WidgetFragmentFactory(mAppWidgetTypeRepositoryProvider.get(),
                mAppWidgetTypeDataResolverProvider.get());
    }
}
