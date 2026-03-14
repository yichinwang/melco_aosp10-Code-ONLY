/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.page;

import com.mitsubishielectric.ahu.launcher.lib.common.data.page.PageMapper;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderWeakReference;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.shortcut.ShortcutMapperProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.widget.WidgetFactoryProvider;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com) on 26.06.20
 */
public class PageMapperProvider extends ProviderWeakReference<PageMapper> {

    private PageFactoryProvider mPageFactoryProvider;
    private WidgetFactoryProvider mWidgetFactoryProvider;
    private ShortcutMapperProvider mShortcutMapperProvider;

    public PageMapperProvider(final PageFactoryProvider pageFactoryProvider,
                              final WidgetFactoryProvider widgetFactoryProvider,
                              final ShortcutMapperProvider shortcutMapperProvider) {
        mPageFactoryProvider = pageFactoryProvider;
        mWidgetFactoryProvider = widgetFactoryProvider;
        mShortcutMapperProvider = shortcutMapperProvider;
    }

    @Override
    protected PageMapper create() {
        return new PageMapper(mShortcutMapperProvider.get(),
                mPageFactoryProvider.get(),
                mWidgetFactoryProvider.get());
    }
}
