/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.shortcut;

import com.mitsubishielectric.ahu.launcher.lib.common.data.shortcut.ShortcutRepositoryImpl;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.ShortcutRepository;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderWeakReference;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class ShortcutRepositoryProvider extends
        ProviderWeakReference<ShortcutRepository> {
    private final ShortcutUtilProvider mShortcutUtilProvider;

    public ShortcutRepositoryProvider(ShortcutUtilProvider shortcutUtilProvider) {
        mShortcutUtilProvider = shortcutUtilProvider;
    }

    @Override
    protected ShortcutRepository create() {
        return new ShortcutRepositoryImpl(mShortcutUtilProvider.get());
    }
}
