/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.account;

import com.mitsubishielectric.ahu.launcher.lib.common.data.account.AccountManagerImpl;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.account.AccountManager;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderWeakReference;

/**
 * Created by Tamara Sivtsova <tamara.sivtsova@globallogic.com>
 */
public class AccountManagerProvider extends ProviderWeakReference<AccountManager> {

    public AccountManagerProvider() {
    }

    @Override
    protected AccountManager create() {
        return new AccountManagerImpl();
    }
}
