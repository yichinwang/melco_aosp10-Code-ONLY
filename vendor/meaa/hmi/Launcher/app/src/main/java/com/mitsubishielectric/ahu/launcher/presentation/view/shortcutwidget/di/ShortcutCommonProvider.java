/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.di;

import android.appwidget.AppWidgetManager;
import android.content.Context;

import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderWeakReference;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common.LauncherServiceProxyProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.shortcut.ShortcutModeManagerProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.shortcut.UpdateShortcutsInteractorProvider;
import com.mitsubishielectric.ahu.launcher.presentation.view.androidshortcuts.di.AndroidShortcutHelperProvider;
import com.mitsubishielectric.ahu.launcher.presentation.view.androidshortcuts.di.AndroidShortcutReaderProvider;
import com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.common.ShortcutCommon;
import com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.di.ShortcutUpdatesListenerWrapperProvider;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class ShortcutCommonProvider extends ProviderWeakReference<ShortcutCommon> {
    private final Context mContext;
    private final UpdateShortcutsInteractorProvider mUpdateShortcutsInteractorProvider;
    private final GetShortcutsInteractorProvider mGetShortcutsInteractorProvider;
    private final AppWidgetManager mAppWidgetManager;
    private final LauncherServiceProxyProvider mLauncherServiceProxyProvider;
    private final AndroidShortcutReaderProvider mAndroidShortcutReaderProvider;
    private final AndroidShortcutHelperProvider mAndroidShortcutHelperProvider;
    private final ShortcutModeManagerProvider mShortcutModeManagerProvider;
    private final ShortcutUpdatesListenerWrapperProvider mShortcutUpdatesListenerWrapperProvider;

    public ShortcutCommonProvider(Context context,
                                  UpdateShortcutsInteractorProvider updateShortcutsInteractorProvider,
                                  GetShortcutsInteractorProvider getShortcutsInteractorProvider,
                                  AppWidgetManager appWidgetManager,
                                  LauncherServiceProxyProvider launcherServiceProxyProvider,
                                  AndroidShortcutReaderProvider androidShortcutReaderProvider,
                                  AndroidShortcutHelperProvider androidShortcutHelperProvider,
                                  ShortcutModeManagerProvider shortcutModeManagerProvider,
                                  ShortcutUpdatesListenerWrapperProvider shortcutUpdatesListenerWrapperProvider) {
        mContext = context;
        mUpdateShortcutsInteractorProvider = updateShortcutsInteractorProvider;
        mGetShortcutsInteractorProvider = getShortcutsInteractorProvider;
        mAppWidgetManager = appWidgetManager;
        mLauncherServiceProxyProvider = launcherServiceProxyProvider;
        mAndroidShortcutReaderProvider = androidShortcutReaderProvider;
        mAndroidShortcutHelperProvider = androidShortcutHelperProvider;
        mShortcutModeManagerProvider = shortcutModeManagerProvider;
        mShortcutUpdatesListenerWrapperProvider = shortcutUpdatesListenerWrapperProvider;
    }

    @Override
    protected ShortcutCommon create() {
        return new ShortcutCommon(mContext, mUpdateShortcutsInteractorProvider.get(),
                mGetShortcutsInteractorProvider.get(), mAppWidgetManager,
                mLauncherServiceProxyProvider.get(), mAndroidShortcutReaderProvider.get(),
                mAndroidShortcutHelperProvider.get(), mShortcutModeManagerProvider.get(),
                mShortcutUpdatesListenerWrapperProvider.get());
    }
}
