/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.view.common.di.common;

import android.content.Context;

import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderStrongReference;
import com.mitsubishielectric.ahu.launcher.presentation.view.common.lastpage.LastPageHelper;

/**
 * Created by Volodymyr Maifet volodymyr.maifet@globallogic.com>
 */
public class LastPageHelperProvider extends ProviderStrongReference<LastPageHelper> {
    private final Context mContext;

    public LastPageHelperProvider(Context context) {
        mContext = context;
    }

    @Override
    protected LastPageHelper create() {
        return new LastPageHelper(mContext);
    }
}
