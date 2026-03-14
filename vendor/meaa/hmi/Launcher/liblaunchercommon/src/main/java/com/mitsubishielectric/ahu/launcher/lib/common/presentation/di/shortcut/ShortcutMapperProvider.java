/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.shortcut;

import com.mitsubishielectric.ahu.launcher.lib.common.data.shortcut.ShortcutMapper;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderWeakReference;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com) on 26.06.20
 */
public class ShortcutMapperProvider extends ProviderWeakReference<ShortcutMapper> {
    @Override
    protected ShortcutMapper create() {
        return new ShortcutMapper();
    }
}
