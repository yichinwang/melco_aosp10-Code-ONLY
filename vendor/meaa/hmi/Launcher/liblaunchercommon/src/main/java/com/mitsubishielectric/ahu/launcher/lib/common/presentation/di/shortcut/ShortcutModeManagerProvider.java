/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.shortcut;

import android.appwidget.AppWidgetManager;

import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderWeakReference;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.shortcut.ShortcutModeManager;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class ShortcutModeManagerProvider extends ProviderWeakReference<ShortcutModeManager> {
    private final AppWidgetManager mAppWidgetManager;

    public ShortcutModeManagerProvider(AppWidgetManager appWidgetManager) {
        mAppWidgetManager = appWidgetManager;
    }

    @Override
    protected ShortcutModeManager create() {
        return new ShortcutModeManager(mAppWidgetManager);
    }
}
