/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.shortcut;

import android.appwidget.AppWidgetManager;

import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderWeakReference;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.shortcut.ShortcutsCommon;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */
public class ShortcutsCommonProvider extends ProviderWeakReference<ShortcutsCommon> {

    private final AppWidgetManager mAppWidgetManager;

    public ShortcutsCommonProvider(AppWidgetManager appWidgetManager) {
        mAppWidgetManager = appWidgetManager;
    }

    @Override
    protected ShortcutsCommon create() {
        return new ShortcutsCommon(mAppWidgetManager);
    }
}
