/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.widget;


import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.ShortcutResourceCleaner;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.WidgetResourceCleaner;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderWeakReference;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common.LauncherServiceProxyProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.shortcut.ShortcutResourceCleanerProvider;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class WidgetResourceCleanerProvider extends ProviderWeakReference<WidgetResourceCleaner> {
    private final ShortcutResourceCleanerProvider mShortcutResourceCleanerProvider;
    private final LauncherServiceProxyProvider mLauncherServiceProxyProvider;

    public WidgetResourceCleanerProvider(
            ShortcutResourceCleanerProvider shortcutResourceCleanerProvider,
            LauncherServiceProxyProvider launcherServiceProxyProvider) {
        mShortcutResourceCleanerProvider = shortcutResourceCleanerProvider;
        mLauncherServiceProxyProvider = launcherServiceProxyProvider;
    }

    @Override
    protected WidgetResourceCleaner create() {
        ShortcutResourceCleaner shortcutResourceCleaner = mShortcutResourceCleanerProvider.get();
        return new WidgetResourceCleaner(shortcutResourceCleaner,
                mLauncherServiceProxyProvider.get());
    }
}
