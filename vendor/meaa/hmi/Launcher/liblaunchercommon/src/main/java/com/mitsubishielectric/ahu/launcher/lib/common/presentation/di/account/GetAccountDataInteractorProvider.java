/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.account;

import com.mitsubishielectric.ahu.launcher.lib.common.domain.account.interactor.GetAccountDataInteractor;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderWeakReference;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common.OperationsQueueProvider;

/**
 * Created by Tamara Sivtsova <tamara.sivtsova@globallogic.com>
 */
public class GetAccountDataInteractorProvider extends
        ProviderWeakReference<GetAccountDataInteractor> {

    private final AccountRepositoryProvider mAccountRepositoryProvider;
    private final OperationsQueueProvider mOperationsQueueProvider;

    public GetAccountDataInteractorProvider(AccountRepositoryProvider accountRepositoryProvider,
                                            OperationsQueueProvider operationsQueueProvider) {
        mAccountRepositoryProvider = accountRepositoryProvider;
        mOperationsQueueProvider = operationsQueueProvider;
    }

    @Override
    protected GetAccountDataInteractor create() {
        return new GetAccountDataInteractor(mAccountRepositoryProvider.get(),
                mOperationsQueueProvider.get());
    }
}
