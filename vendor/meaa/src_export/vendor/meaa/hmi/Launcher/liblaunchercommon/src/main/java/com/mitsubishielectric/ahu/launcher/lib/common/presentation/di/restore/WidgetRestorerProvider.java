/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.restore;

import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderWeakReference;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common.LauncherServiceProxyProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.restore.WidgetRestorer;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class WidgetRestorerProvider extends ProviderWeakReference<WidgetRestorer> {
    private final LauncherServiceProxyProvider mLauncherServiceProxyProvider;

    public WidgetRestorerProvider(LauncherServiceProxyProvider launcherServiceProxyProvider) {
        mLauncherServiceProxyProvider = launcherServiceProxyProvider;
    }

    @Override
    protected WidgetRestorer create() {
        return new WidgetRestorer(mLauncherServiceProxyProvider.get());
    }
}
