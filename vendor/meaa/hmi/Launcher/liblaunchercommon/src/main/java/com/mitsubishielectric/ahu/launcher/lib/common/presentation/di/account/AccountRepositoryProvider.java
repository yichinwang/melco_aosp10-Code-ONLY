/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.account;

import com.mitsubishielectric.ahu.launcher.lib.common.data.account.AccountRepositoryImpl;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.account.AccountRepository;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderWeakReference;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.page.PageMapperProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.page.PageSourceProvider;

/**
 * Created by Tamara Sivtsova <tamara.sivtsova@globallogic.com>
 */
public class AccountRepositoryProvider extends ProviderWeakReference<AccountRepository> {
    private final AccountStorageProvider mAccountStorageProvider;
    private final PageMapperProvider mPageMapperProvider;
    private final PageSourceProvider mPageSourceProvider;

    public AccountRepositoryProvider(AccountStorageProvider accountStorageProvider,
                                     PageMapperProvider pageMapperProvider,
                                     PageSourceProvider pageSourceProvider) {
        mAccountStorageProvider = accountStorageProvider;
        mPageMapperProvider = pageMapperProvider;
        mPageSourceProvider = pageSourceProvider;
    }

    @Override
    protected AccountRepository create() {
        return new AccountRepositoryImpl(mAccountStorageProvider.get(),
                mPageMapperProvider.get(), mPageSourceProvider.get());
    }
}
