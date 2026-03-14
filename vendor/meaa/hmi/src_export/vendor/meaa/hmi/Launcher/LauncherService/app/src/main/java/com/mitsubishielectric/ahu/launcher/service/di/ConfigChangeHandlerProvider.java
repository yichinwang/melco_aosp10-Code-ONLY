/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.service.di;

import android.content.Context;

import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderStrongReference;
import com.mitsubishielectric.ahu.launcher.service.ConfigChangeHandler;
import com.mitsubishielectric.ahu.launcher.service.di.shortcut.ShortcutViewsUpdateHandlerProvider;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */
public class ConfigChangeHandlerProvider extends ProviderStrongReference<ConfigChangeHandler> {
    private final ShortcutViewsUpdateHandlerProvider mShortcutViewsUpdateHandlerProvider;

    public ConfigChangeHandlerProvider(ShortcutViewsUpdateHandlerProvider shortcutViewsUpdateHandlerProvider) {
        mShortcutViewsUpdateHandlerProvider = shortcutViewsUpdateHandlerProvider;
    }

    @Override
    protected ConfigChangeHandler create() {
        return new ConfigChangeHandler(mShortcutViewsUpdateHandlerProvider.get());
    }
}
