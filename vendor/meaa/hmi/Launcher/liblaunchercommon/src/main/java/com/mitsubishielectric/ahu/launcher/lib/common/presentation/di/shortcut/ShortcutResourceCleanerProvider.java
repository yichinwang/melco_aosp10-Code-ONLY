/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.shortcut;

import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.ShortcutResourceCleaner;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderWeakReference;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common.LauncherServiceProxyProvider;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class ShortcutResourceCleanerProvider extends ProviderWeakReference<ShortcutResourceCleaner> {

    private final LauncherServiceProxyProvider mLauncherServiceProxyProvider;

    public ShortcutResourceCleanerProvider(LauncherServiceProxyProvider launcherServiceProxyProvider) {
        mLauncherServiceProxyProvider = launcherServiceProxyProvider;
    }

    @Override
    protected ShortcutResourceCleaner create() {
        return new ShortcutResourceCleaner(mLauncherServiceProxyProvider.get());
    }
}
