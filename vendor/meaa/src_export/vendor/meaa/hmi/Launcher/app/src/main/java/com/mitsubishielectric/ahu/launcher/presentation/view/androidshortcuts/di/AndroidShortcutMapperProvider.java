/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.view.androidshortcuts.di;

import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderStrongReference;
import com.mitsubishielectric.ahu.launcher.presentation.view.androidshortcuts.utils.AndroidShortcutCategoryMapper;
import com.mitsubishielectric.ahu.launcher.presentation.view.androidshortcuts.utils.AndroidShortcutCategoryMapperImpl;

/**
 * Created by Taras Butkevych (taras.butkevych@globallogic.com) on 05.22.2021
 */

public class AndroidShortcutMapperProvider extends ProviderStrongReference<AndroidShortcutCategoryMapper> {
    private final AndroidShortcutReaderProvider mAndroidShortcutsReader;
    private final AndroidShortcutHelperProvider mAndroidShortcutHelper;
    public AndroidShortcutMapperProvider(AndroidShortcutReaderProvider androidShortcutsReader,
                                         AndroidShortcutHelperProvider androidShortcutHelper) {
        mAndroidShortcutsReader = androidShortcutsReader;
        mAndroidShortcutHelper = androidShortcutHelper;
    }

    @Override
    protected AndroidShortcutCategoryMapper create() {
        return new AndroidShortcutCategoryMapperImpl(mAndroidShortcutsReader.get(),
                mAndroidShortcutHelper.get());
    }
}
