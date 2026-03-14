/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.page;

import android.content.Context;

import com.mitsubishielectric.ahu.launcher.lib.common.domain.brandpage.AvailableAppsRepository;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderWeakReference;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com)
 */
public class AvailableAppsRepositoryProvider extends ProviderWeakReference<AvailableAppsRepository> {

    private final Context mContext;

    public AvailableAppsRepositoryProvider(final Context context) {
        mContext = context;
    }

    @Override
    protected AvailableAppsRepository create() {
        return new AvailableAppsRepository(mContext);
    }
}
