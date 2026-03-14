/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common;

import android.content.Context;

import com.mitsubishielectric.ahu.launcher.lib.common.data.shortcut.shortcutcategory.CategoriesLabelResolver;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.common.LauncherExtServiceManager;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderWeakReference;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */
public class CategoriesLabelResolverProvider extends
        ProviderWeakReference<CategoriesLabelResolver> {
    private final Context mContext;
    private final LauncherExtServiceManager mLauncherExtServiceManager;

    public CategoriesLabelResolverProvider(Context context,
                                           LauncherExtServiceManager launcherExtServiceManager) {
        mContext = context;
        mLauncherExtServiceManager = launcherExtServiceManager;
    }

    @Override
    protected CategoriesLabelResolver create() {
        return new CategoriesLabelResolver(mContext, mLauncherExtServiceManager);
    }
}
