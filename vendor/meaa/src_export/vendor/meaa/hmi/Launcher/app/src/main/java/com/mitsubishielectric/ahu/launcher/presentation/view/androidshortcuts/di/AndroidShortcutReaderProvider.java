/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.view.androidshortcuts.di;

import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderStrongReference;
import com.mitsubishielectric.ahu.launcher.presentation.view.androidshortcuts.reader.AndroidShortcutsReader;
import com.mitsubishielectric.ahu.launcher.presentation.view.androidshortcuts.reader.AndroidShortcutsReaderImpl;

/**
 * Created by Taras Butkevych (taras.butkevych@globallogic.com) on 05.05.2021
 */

public class AndroidShortcutReaderProvider extends ProviderStrongReference<AndroidShortcutsReader> {
    private final LaunchAppProvider mLaunchAppProvider;

    public AndroidShortcutReaderProvider(LaunchAppProvider launchAppProvider) {
        mLaunchAppProvider = launchAppProvider;
    }

    @Override
    protected AndroidShortcutsReader create() {
        return new AndroidShortcutsReaderImpl(mLaunchAppProvider.get());
    }
}
