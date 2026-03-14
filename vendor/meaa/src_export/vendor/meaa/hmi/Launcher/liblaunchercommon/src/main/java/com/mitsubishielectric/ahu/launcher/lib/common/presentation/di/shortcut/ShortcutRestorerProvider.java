/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.shortcut;

import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderWeakReference;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common.LauncherServiceProxyProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.restore.ShortcutRestorer;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class ShortcutRestorerProvider extends ProviderWeakReference<ShortcutRestorer> {
    private final LauncherServiceProxyProvider mLauncherServiceProxyProvider;

    public ShortcutRestorerProvider(LauncherServiceProxyProvider launcherServiceProxyProvider) {
        mLauncherServiceProxyProvider = launcherServiceProxyProvider;
    }

    @Override
    protected ShortcutRestorer create() {
        return new ShortcutRestorer(mLauncherServiceProxyProvider.get());
    }
}
