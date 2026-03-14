/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.view.androidshortcuts.rules;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.presentation.view.androidshortcuts.AndroidShortcutCategory;
import com.mitsubishielectric.ahu.launcher.presentation.view.androidshortcuts.utils.AndroidShortcutCategoryMapper;
import com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.common.ShortcutCommon;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Created by Taras Butkevych (taras.butkevych@globallogic.com) on 05.22.2021
 */

public class ShortcutRuleManager {
    private final static String TAG = ShortcutRuleManager.class.getSimpleName();
    private final AndroidShortcutCategoryMapper mAndroidShortcutCategoryMapper;
    private final ShortcutCommon mShortcutCommon;
    private AndroidShortcutAddStrategy mAndroidShortcutAddStrategy;

    public ShortcutRuleManager(AndroidShortcutAddStrategy androidShortcutAddStrategy,
                               AndroidShortcutCategoryMapper androidShortcutCategoryMapper,
                               ShortcutCommon shortcutCommon) {
        mAndroidShortcutAddStrategy = androidShortcutAddStrategy;
        mAndroidShortcutCategoryMapper = androidShortcutCategoryMapper;
        mShortcutCommon = shortcutCommon;
    }

    public void setAndroidShortcutAddStrategy(
            AndroidShortcutAddStrategy androidShortcutAddStrategy) {
        mAndroidShortcutAddStrategy = androidShortcutAddStrategy;
    }

    public CompletableFuture<List<AndroidShortcutCategory>> getShortcutsForAdd(String widgetId) {
        return mShortcutCommon.getShortcuts(widgetId)
                .thenApply((shortcuts) -> {
                    GLog.d(TAG, "getShortcuts(); shortcuts = " + shortcuts);
                    return mAndroidShortcutAddStrategy.collectShortcuts(shortcuts,
                            mAndroidShortcutCategoryMapper.loadAndMapShortcutsCategory());
                });
    }

}
