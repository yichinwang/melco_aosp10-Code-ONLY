/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.account;

import com.mitsubishielectric.ahu.launcher.lib.common.domain.account.interactor.DeleteAccountDataInteractor;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderWeakReference;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common.OperationsQueueProvider;

/**
 * Created by Tamara Sivtsova <tamara.sivtsova@globallogic.com>
 */
public class DeleteAccountDataInteractorProvider extends
        ProviderWeakReference<DeleteAccountDataInteractor> {

    private final AccountRepositoryProvider mAccountRepositoryProvider;
    private final OperationsQueueProvider mOperationsQueueProvider;

    public DeleteAccountDataInteractorProvider(AccountRepositoryProvider accountRepositoryProvider,
                                               OperationsQueueProvider operationsQueueProvider) {
        mAccountRepositoryProvider = accountRepositoryProvider;
        mOperationsQueueProvider = operationsQueueProvider;
    }

    @Override
    protected DeleteAccountDataInteractor create() {
        return new DeleteAccountDataInteractor(mAccountRepositoryProvider.get(),
                mOperationsQueueProvider.get());
    }
}
