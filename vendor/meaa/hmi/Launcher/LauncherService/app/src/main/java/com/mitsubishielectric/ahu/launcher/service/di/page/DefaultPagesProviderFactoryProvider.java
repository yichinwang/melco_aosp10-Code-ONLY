/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.service.di.page;

import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderWeakReference;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.page.PageFactoryProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.widget.AppWidgetTypeRepositoryProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.widget.WidgetFactoryProvider;
import com.mitsubishielectric.ahu.launcher.service.defaultpages.DefaultPagesProviderFactory;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class DefaultPagesProviderFactoryProvider extends ProviderWeakReference<DefaultPagesProviderFactory> {
    private final PageFactoryProvider mPageFactoryProvider;
    private final WidgetFactoryProvider mWidgetFactoryProvider;
    private final AppWidgetTypeRepositoryProvider mAppWidgetTypeRepositoryProvider;

    public DefaultPagesProviderFactoryProvider(PageFactoryProvider pageFactoryProvider,
                                               WidgetFactoryProvider widgetFactoryProvider,
                                               AppWidgetTypeRepositoryProvider appWidgetTypeRepositoryProvider) {
        mPageFactoryProvider = pageFactoryProvider;
        mWidgetFactoryProvider = widgetFactoryProvider;
        mAppWidgetTypeRepositoryProvider = appWidgetTypeRepositoryProvider;
    }

    @Override
    protected DefaultPagesProviderFactory create() {
        return new DefaultPagesProviderFactory(mPageFactoryProvider.get(),
                mWidgetFactoryProvider.get(),
                mAppWidgetTypeRepositoryProvider.get());
    }
}
