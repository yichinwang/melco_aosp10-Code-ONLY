/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.restore;

import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderWeakReference;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.shortcut.ShortcutRestorerProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.widget.WidgetFactoryProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.restore.PageRestorer;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class PageRestorerProvider extends ProviderWeakReference<PageRestorer> {
    private final WidgetRestorerProvider mWidgetRestorerProvider;
    private final WidgetFactoryProvider mWidgetFactoryProvider;
    private final ShortcutRestorerProvider mShortcutRestorerProvider;
    private final ItemSaverProvider mItemSaverProvider;

    public PageRestorerProvider(WidgetRestorerProvider widgetRestorerProvider,
                                WidgetFactoryProvider widgetFactoryProvider,
                                ShortcutRestorerProvider shortcutRestorerProvider,
                                ItemSaverProvider itemSaverProvider) {
        mWidgetRestorerProvider = widgetRestorerProvider;
        mWidgetFactoryProvider = widgetFactoryProvider;
        mShortcutRestorerProvider = shortcutRestorerProvider;
        mItemSaverProvider = itemSaverProvider;
    }

    @Override
    protected PageRestorer create() {
        return new PageRestorer(mWidgetRestorerProvider.get(), mWidgetFactoryProvider.get(),
                mShortcutRestorerProvider.get(), mItemSaverProvider.get());
    }
}
