/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.presentation.shortcut;

import android.appwidget.AppWidgetManager;
import android.os.Bundle;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class ShortcutsCommon {
    private final AppWidgetManager mAppWidgetManager;

    public ShortcutsCommon(AppWidgetManager appWidgetManager) {
        mAppWidgetManager = appWidgetManager;
    }

    public boolean isShortcutUpdated(int id) {
        Bundle bundle = mAppWidgetManager.getAppWidgetOptions(id);
        return bundle.getBoolean(ShortcutModeManager.EXTRA_SHORTCUT_IS_UPDATED);
    }

    public boolean isShortcutInEditMode(int id) {
        Bundle bundle = mAppWidgetManager.getAppWidgetOptions(id);
        return bundle.getBoolean(ShortcutModeManager.EXTRA_SHORTCUT_EDIT_MODE);
    }
}
