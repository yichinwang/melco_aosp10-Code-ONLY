/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.service.di.lastmode;

import android.content.Context;

import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderStrongReference;
import com.mitsubishielectric.ahu.launcher.service.di.account.AccountChangeNotifierProvider;
import com.mitsubishielectric.ahu.launcher.service.lastmode.LastMode;

/**
 * Created by Volodymyr Maifet (volodymyr.maifet@globallogic.com)
 */
public class LastModeProvider extends ProviderStrongReference<LastMode> {
    private final Context mContext;
    private final AccountChangeNotifierProvider mAccountChangeNotifierProvider;

    public LastModeProvider(Context context, AccountChangeNotifierProvider accountChangeNotifierProvider) {
        mContext = context;
        mAccountChangeNotifierProvider = accountChangeNotifierProvider;
    }

    @Override
    protected LastMode create() {
        return new LastMode(mContext, mAccountChangeNotifierProvider.get());
    }
}
