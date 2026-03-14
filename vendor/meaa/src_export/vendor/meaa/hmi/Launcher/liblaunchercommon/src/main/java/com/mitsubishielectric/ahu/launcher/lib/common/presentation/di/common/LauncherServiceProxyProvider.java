/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common;

import android.content.Context;

import com.mitsubishielectric.ahu.launcher.lib.common.domain.common.LauncherServiceProxy;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderStrongReference;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class LauncherServiceProxyProvider extends ProviderStrongReference<LauncherServiceProxy> {
    private final Context mContext;

    public LauncherServiceProxyProvider(Context context) {
        mContext = context;
    }

    @Override
    protected LauncherServiceProxy create() {
        return new LauncherServiceProxy(mContext);
    }
}
