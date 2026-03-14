/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.account;

import android.content.Context;

import com.mitsubishielectric.ahu.launcher.lib.common.data.account.AccountStorage;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderStrongReference;

/**
 * Created by Tamara Sivtsova <tamara.sivtsova@globallogic.com>
 */
public class AccountStorageProvider extends ProviderStrongReference<AccountStorage> {

    private final Context mContext;

    public AccountStorageProvider(final Context context) {
        mContext = context;
    }

    @Override
    protected AccountStorage create() {
        return new AccountStorage(mContext);
    }
}
