/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.account;

import com.mitsubishielectric.ahu.launcher.lib.common.domain.account.interactor.SaveAccountDataInteractor;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderWeakReference;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common.OperationsQueueProvider;

/**
 * Created by Tamara Sivtsova <tamara.sivtsova@globallogic.com>
 */
public class SaveAccountDataInteractorProvider extends ProviderWeakReference<SaveAccountDataInteractor> {

    private final AccountRepositoryProvider mAccountRepositoryProvider;
    private final OperationsQueueProvider mOperationsQueueProvider;

    public SaveAccountDataInteractorProvider(AccountRepositoryProvider accountRepositoryProvider,
                                             OperationsQueueProvider operationsQueueProvider) {
        mAccountRepositoryProvider = accountRepositoryProvider;
        mOperationsQueueProvider = operationsQueueProvider;
    }

    @Override
    protected SaveAccountDataInteractor create() {
        return new SaveAccountDataInteractor(mAccountRepositoryProvider.get(),
                mOperationsQueueProvider.get());
    }
}
