/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.view.androidshortcuts.di;

import android.content.Context;

import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderStrongReference;
import com.mitsubishielectric.ahu.launcher.presentation.view.androidshortcuts.utils.AndroidShortcutHelper;
import com.mitsubishielectric.ahu.launcher.presentation.view.androidshortcuts.utils.AndroidShortcutHelperImpl;

/**
 * Created by Taras Butkevych (taras.butkevych@globallogic.com) on 05.05.2021
 */

public class AndroidShortcutHelperProvider extends ProviderStrongReference<AndroidShortcutHelper> {
    private final LaunchAppProvider mLaunchAppProvider;
    private final Context mContext;

    public AndroidShortcutHelperProvider(Context context, LaunchAppProvider launchAppProvider) {
        mContext = context;
        mLaunchAppProvider = launchAppProvider;
    }

    @Override
    protected AndroidShortcutHelper create() {
        return new AndroidShortcutHelperImpl(mContext, mLaunchAppProvider.get());
    }
}
