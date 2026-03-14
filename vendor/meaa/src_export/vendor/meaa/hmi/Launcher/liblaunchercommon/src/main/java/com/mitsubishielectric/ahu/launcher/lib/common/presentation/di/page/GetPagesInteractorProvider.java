/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.page;

import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.interactor.GetPagesInteractor;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderWeakReference;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common.OperationsQueueProvider;

/**
 * Created by Stepan Tarasenko (stepan.tarasenko@globallogic.com)
 */
public class GetPagesInteractorProvider extends ProviderWeakReference<GetPagesInteractor> {
    private final PageRepositoryProvider mPageRepositoryProvider;
    private final OperationsQueueProvider mOperationsQueueProvider;

    public GetPagesInteractorProvider(PageRepositoryProvider pageRepositoryProvider,
                                      OperationsQueueProvider operationsQueueProvider) {
        mPageRepositoryProvider = pageRepositoryProvider;
        mOperationsQueueProvider = operationsQueueProvider;
    }

    @Override
    protected GetPagesInteractor create() {
        return new GetPagesInteractor(mPageRepositoryProvider.get(),
                mOperationsQueueProvider.get());
    }
}
