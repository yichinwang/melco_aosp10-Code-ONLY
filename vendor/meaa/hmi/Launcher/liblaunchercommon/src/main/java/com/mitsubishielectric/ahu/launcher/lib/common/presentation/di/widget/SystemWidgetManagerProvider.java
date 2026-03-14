/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.widget;

import android.appwidget.AppWidgetManager;

import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.SystemWidgetManager;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderWeakReference;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common.LauncherServiceProxyProvider;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class SystemWidgetManagerProvider extends ProviderWeakReference<SystemWidgetManager> {
    private final AppWidgetManager mAppWidgetManager;
    private final LauncherServiceProxyProvider mLauncherServiceProxyProvider;

    public SystemWidgetManagerProvider(AppWidgetManager appWidgetManager,
                                       LauncherServiceProxyProvider launcherServiceProxyProvider) {
        mAppWidgetManager = appWidgetManager;
        mLauncherServiceProxyProvider = launcherServiceProxyProvider;
    }

    @Override
    protected SystemWidgetManager create() {
        return new SystemWidgetManager(mAppWidgetManager, mLauncherServiceProxyProvider.get());
    }
}
