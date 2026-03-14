/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.view.androidshortcuts.di;

import android.content.Context;
import android.content.pm.LauncherApps;

import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderWeakReference;

/**
 * Created by Taras Butkevych (taras.butkevych@globallogic.com) on 05.05.2021
 */

public class LaunchAppProvider extends ProviderWeakReference<LauncherApps> {
    private final Context mContext;

    public LaunchAppProvider(Context context) {
        mContext = context;
    }

    @Override
    protected LauncherApps create() {
        return (LauncherApps) mContext.getSystemService(Context.LAUNCHER_APPS_SERVICE);
    }
}
