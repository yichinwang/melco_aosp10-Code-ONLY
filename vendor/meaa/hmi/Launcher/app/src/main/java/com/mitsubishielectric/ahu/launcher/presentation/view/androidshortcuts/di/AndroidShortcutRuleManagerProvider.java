/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.view.androidshortcuts.di;

import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderStrongReference;
import com.mitsubishielectric.ahu.launcher.presentation.view.androidshortcuts.rules.AllowOnePerWidgetDisabled;
import com.mitsubishielectric.ahu.launcher.presentation.view.androidshortcuts.rules.ShortcutRuleManager;
import com.mitsubishielectric.ahu.launcher.presentation.view.androidshortcuts.rules.AllowOnePerWidget;
import com.mitsubishielectric.ahu.launcher.presentation.view.androidshortcuts.rules.AndroidShortcutAddStrategy;
import com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.di.ShortcutCommonProvider;

/**
 * Created by Taras Butkevych (taras.butkevych@globallogic.com) on 05.22.2021
 */

public class AndroidShortcutRuleManagerProvider extends ProviderStrongReference<ShortcutRuleManager> {
    private final AndroidShortcutMapperProvider mAndroidShortcutMapperProvider;
    private final  ShortcutCommonProvider mShortcutCommonProvider;
    private final AndroidShortcutAddStrategy mAndroidShortcutAddStrategy =
            new AllowOnePerWidgetDisabled();

    public AndroidShortcutRuleManagerProvider(
            AndroidShortcutMapperProvider androidShortcutMapperProvider,
            ShortcutCommonProvider shortcutCommonProvider) {
        mAndroidShortcutMapperProvider = androidShortcutMapperProvider;
        mShortcutCommonProvider = shortcutCommonProvider;
    }

    @Override
    protected ShortcutRuleManager create() {
        return new ShortcutRuleManager(mAndroidShortcutAddStrategy,
                mAndroidShortcutMapperProvider.get(), mShortcutCommonProvider.get());
    }
}
