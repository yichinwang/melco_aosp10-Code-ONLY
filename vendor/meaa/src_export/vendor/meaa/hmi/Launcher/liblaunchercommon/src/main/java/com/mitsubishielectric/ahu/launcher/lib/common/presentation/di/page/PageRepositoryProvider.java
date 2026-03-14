/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.page;

import com.mitsubishielectric.ahu.launcher.lib.common.data.page.PageRepositoryImpl;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.PageRepository;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.account.AccountManagerProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.account.GetAccountDataInteractorProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.account.SaveAccountDataInteractorProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderWeakReference;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com) on 08.04.20
 */
public class PageRepositoryProvider extends ProviderWeakReference<PageRepository> {

    private final GetAccountDataInteractorProvider mGetAccountDataInteractorProvider;
    private final SaveAccountDataInteractorProvider mSaveAccountDataInteractorProvider;
    private final AccountManagerProvider mAccountManagerProvider;

    public PageRepositoryProvider(GetAccountDataInteractorProvider getAccountDataInteractorProvider,
                                  SaveAccountDataInteractorProvider saveAccountDataInteractorProvider,
                                  AccountManagerProvider accountManagerProvider) {
        mGetAccountDataInteractorProvider = getAccountDataInteractorProvider;
        mSaveAccountDataInteractorProvider = saveAccountDataInteractorProvider;
        mAccountManagerProvider = accountManagerProvider;
    }

    @Override
    protected PageRepository create() {
        return new PageRepositoryImpl(mGetAccountDataInteractorProvider.get(),
                mSaveAccountDataInteractorProvider.get(), mAccountManagerProvider.get());
    }
}
