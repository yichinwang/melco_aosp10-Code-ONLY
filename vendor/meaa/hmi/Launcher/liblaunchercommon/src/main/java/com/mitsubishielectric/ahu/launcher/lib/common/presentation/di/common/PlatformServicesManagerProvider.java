/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common;

import android.content.Context;

import com.mitsubishielectric.ahu.hmi.common.platformservices.PlatformServicesManager;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderWeakReference;

/**
 * Created by sergii.muzychuk@globallogic.com on 18.11.20.
 */
public class PlatformServicesManagerProvider extends ProviderWeakReference<PlatformServicesManager> {

    private final Context mContext;

    public PlatformServicesManagerProvider(Context context) {
        mContext = context;
    }

    @Override
    protected PlatformServicesManager create() {
        return new PlatformServicesManager(mContext);
    }
}
