/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.service;

import android.content.res.Configuration;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.service.shortcut.ShortcutViewsUpdateHandler;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class ConfigChangeHandler {
    private static final String TAG = ConfigChangeHandler.class.getSimpleName();
    private final ShortcutViewsUpdateHandler mShortcutViewsUpdateHandler;

    public ConfigChangeHandler(ShortcutViewsUpdateHandler shortcutViewsUpdateHandler) {
        GLog.d(TAG, "ConfigChangeHandler()");
        mShortcutViewsUpdateHandler = shortcutViewsUpdateHandler;
    }

    public void onConfigurationChanged(Configuration newConfig) {
        GLog.d(TAG, "onConfigurationChanged(); newConfig = " + newConfig);
        mShortcutViewsUpdateHandler.onThemeChanged();
    }
}
