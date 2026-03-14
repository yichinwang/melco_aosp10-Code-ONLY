/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.service.di;

import android.appwidget.AppWidgetManager;

import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderStrongReference;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common.MainThreadExecutorProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.shortcut.ModifyShortcutInteractorProvider;
import com.mitsubishielectric.ahu.launcher.service.LauncherServiceInterface;
import com.mitsubishielectric.ahu.launcher.service.di.account.AccountChangeHandlerProvider;
import com.mitsubishielectric.ahu.launcher.service.di.lastmode.LastModeProvider;
import com.mitsubishielectric.ahu.launcher.service.di.meaawidget.MeaaWidgetHostProvider;
import com.mitsubishielectric.ahu.launcher.service.di.page.PagesUpdateHandlerProvider;
import com.mitsubishielectric.ahu.launcher.service.di.shortcut.ShortcutViewsUpdateHandlerProvider;
import com.mitsubishielectric.ahu.launcher.service.di.tbm.TBMAppsStatusUpdateHandlerProvider;
import com.mitsubishielectric.ahu.launcher.service.di.widget.WidgetViewsUpdateHandlerProvider;
import com.mitsubishielectric.ahu.launcher.service.lastmode.LastMode;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class LauncherServiceInterfaceProvider
        extends ProviderStrongReference<LauncherServiceInterface> {
    private final MeaaWidgetHostProvider mAppWidgetHostProvider;
    private final ShortcutViewsUpdateHandlerProvider mShortcutViewsUpdateHandlerProvider;
    private final AppWidgetManager mAppWidgetManager;
    private final TBMAppsStatusUpdateHandlerProvider mTBMAppsStatusUpdateHandlerProvider;
    private final AccountChangeHandlerProvider mAccountChangeHandlerProvider;
    private final MainThreadExecutorProvider mMainThreadExecutorProvider;
    private final WidgetViewsUpdateHandlerProvider mWidgetViewsUpdateHandlerProvider;
    private final PagesUpdateHandlerProvider mPagesUpdateHandlerProvider;
    private final LastModeProvider mLastModeProvider;
    private final ModifyShortcutInteractorProvider mModifyShortcutInteractorProvider;

    public LauncherServiceInterfaceProvider(MeaaWidgetHostProvider appWidgetHostProvider,
                                            ShortcutViewsUpdateHandlerProvider shortcutViewsUpdateHandlerProvider,
                                            TBMAppsStatusUpdateHandlerProvider tbmAppsStatusUpdateHandlerProvider,
                                            AppWidgetManager appWidgetManager,
                                            AccountChangeHandlerProvider accountChangeHandlerProvider,
                                            MainThreadExecutorProvider mainThreadExecutorProvider,
                                            WidgetViewsUpdateHandlerProvider widgetViewsUpdateHandlerProvider,
                                            PagesUpdateHandlerProvider pagesUpdateHandlerProvider,
                                            LastModeProvider lastModeProvider,
                                            ModifyShortcutInteractorProvider modifyShortcutInteractorProvider) {
        mAppWidgetHostProvider = appWidgetHostProvider;
        mShortcutViewsUpdateHandlerProvider = shortcutViewsUpdateHandlerProvider;
        mTBMAppsStatusUpdateHandlerProvider = tbmAppsStatusUpdateHandlerProvider;
        mAppWidgetManager = appWidgetManager;
        mAccountChangeHandlerProvider = accountChangeHandlerProvider;
        mMainThreadExecutorProvider = mainThreadExecutorProvider;
        mWidgetViewsUpdateHandlerProvider = widgetViewsUpdateHandlerProvider;
        mPagesUpdateHandlerProvider = pagesUpdateHandlerProvider;
        mLastModeProvider = lastModeProvider;
        mModifyShortcutInteractorProvider = modifyShortcutInteractorProvider;
    }

    @Override
    protected LauncherServiceInterface create() {
        return new LauncherServiceInterface(mAppWidgetHostProvider.get(),
                mShortcutViewsUpdateHandlerProvider.get(), mTBMAppsStatusUpdateHandlerProvider.get(),
                mAppWidgetManager, mAccountChangeHandlerProvider.get(),
                mMainThreadExecutorProvider.get(), mWidgetViewsUpdateHandlerProvider.get(),
                mPagesUpdateHandlerProvider.get(), mLastModeProvider.get(),
                mModifyShortcutInteractorProvider.get());
    }
}
