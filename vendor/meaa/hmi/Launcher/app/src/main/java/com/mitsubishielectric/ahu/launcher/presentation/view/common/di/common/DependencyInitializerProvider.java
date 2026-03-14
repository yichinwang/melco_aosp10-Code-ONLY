/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.view.common.di.common;

import android.content.Context;

import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderWeakReference;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common.LauncherServiceProxyProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common.PlatformServicesManagerProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.page.HomePagesHolderProvider;
import com.mitsubishielectric.ahu.launcher.presentation.model.DependencyInitializer;
import com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.di.ShortcutUpdatesListenerWrapperProvider;

/**
 * Created by Tamara Sivtsova <tamara.sivtsova@globallogic.com>
 */
public class DependencyInitializerProvider extends ProviderWeakReference<DependencyInitializer> {

    private final Context mContext;
    private final PlatformServicesManagerProvider mPlatformServicesManagerProvider;
    private final LauncherServiceProxyProvider mLauncherServiceProxyProvider;
    private final ShortcutUpdatesListenerWrapperProvider mShortcutUpdatesListenerWrapperProvider;
    private final HomePagesHolderProvider mHomePagesHolderProvider;

    public DependencyInitializerProvider(Context context,
                                         PlatformServicesManagerProvider platformServicesManagerProvider,
                                         LauncherServiceProxyProvider launcherServiceProxyProvider,
                                         ShortcutUpdatesListenerWrapperProvider shortcutUpdatesListenerWrapperProvider,
                                         HomePagesHolderProvider homePagesHolderProvider) {
        mContext = context;
        mPlatformServicesManagerProvider = platformServicesManagerProvider;
        mLauncherServiceProxyProvider = launcherServiceProxyProvider;
        mShortcutUpdatesListenerWrapperProvider = shortcutUpdatesListenerWrapperProvider;
        mHomePagesHolderProvider = homePagesHolderProvider;
    }

    @Override
    protected DependencyInitializer create() {
        return new DependencyInitializer(mContext, mPlatformServicesManagerProvider.get(),
                mLauncherServiceProxyProvider.get(), mShortcutUpdatesListenerWrapperProvider.get(),
                mHomePagesHolderProvider.get());
    }
}
