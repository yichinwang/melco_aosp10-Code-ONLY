/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.page;

import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.interactor.GetAppPagesInteractor;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderWeakReference;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common.OperationsQueueProvider;

/**
 * Created by Tamara Sivtsova <tamara.sivtsova@globallogic.com>
 */
public class GetAppPagesInteractorProvider extends ProviderWeakReference<GetAppPagesInteractor> {
    private final HomePagesHolderProvider mHomePagesHolderProvider;
    private final OperationsQueueProvider mOperationsQueueProvider;

    public GetAppPagesInteractorProvider(HomePagesHolderProvider homePagesHolderProvider,
                                         OperationsQueueProvider operationsQueueProvider) {
        mHomePagesHolderProvider = homePagesHolderProvider;
        mOperationsQueueProvider = operationsQueueProvider;
    }

    @Override
    protected GetAppPagesInteractor create() {
        return new GetAppPagesInteractor(mHomePagesHolderProvider.get(),
                mOperationsQueueProvider.get());
    }
}
