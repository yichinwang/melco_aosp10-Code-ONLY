/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.service.di.shortcut;

import android.appwidget.AppWidgetManager;
import android.content.Context;

import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderStrongReference;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.shortcut.ModifyShortcutInteractorProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.shortcut.ShortcutModeManagerProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.shortcut.ShortcutResourceCleanerProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.shortcut.ShortcutsCommonProvider;
import com.mitsubishielectric.ahu.launcher.service.di.meaawidget.MeaaWidgetHostProvider;
import com.mitsubishielectric.ahu.launcher.service.shortcut.ShortcutViewsUpdateHandler;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class ShortcutViewsUpdateHandlerProvider
        extends ProviderStrongReference<ShortcutViewsUpdateHandler> {
    private final MeaaWidgetHostProvider mAppWidgetHostProvider;
    private final AppWidgetManager mAppWidgetManager;
    private final Context mContext;
    private final ShortcutResourceCleanerProvider mResourceCleanerProvider;
    private final ModifyShortcutInteractorProvider mModifyShortcutInteractorProvider;
    private final ShortcutModeManagerProvider mShortcutModeManagerProvider;
    private final ShortcutsCommonProvider mShortcutsCommonProvider;

    public ShortcutViewsUpdateHandlerProvider(MeaaWidgetHostProvider appWidgetHostProvider,
                                              AppWidgetManager appWidgetManager, Context context,
                                              ShortcutResourceCleanerProvider resourceCleanerProvider,
                                              ModifyShortcutInteractorProvider shortcutInteractorProvider,
                                              ShortcutModeManagerProvider shortcutModeManagerProvider,
                                              ShortcutsCommonProvider shortcutsCommonProvider) {
        mAppWidgetHostProvider = appWidgetHostProvider;
        mAppWidgetManager = appWidgetManager;
        mContext = context;
        mResourceCleanerProvider = resourceCleanerProvider;
        mModifyShortcutInteractorProvider = shortcutInteractorProvider;
        mShortcutModeManagerProvider = shortcutModeManagerProvider;
        mShortcutsCommonProvider = shortcutsCommonProvider;
    }

    @Override
    protected ShortcutViewsUpdateHandler create() {
        return new ShortcutViewsUpdateHandler(mAppWidgetHostProvider.get(), mAppWidgetManager,
                mContext, mResourceCleanerProvider.get(), mModifyShortcutInteractorProvider.get(),
                mShortcutModeManagerProvider.get(), mShortcutsCommonProvider.get());
    }
}
