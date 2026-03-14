/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.page;

import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.interactor.InitPagesInteractor;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderWeakReference;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common.OperationsQueueProvider;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */
public class InitPagesInteractorProvider extends ProviderWeakReference<InitPagesInteractor> {
    private final PageRepositoryProvider mPageRepositoryProvider;
    private final OperationsQueueProvider mOperationsQueueProvider;

    public InitPagesInteractorProvider(PageRepositoryProvider pageRepositoryProvider,
                                       OperationsQueueProvider operationsQueueProvider) {
        mPageRepositoryProvider = pageRepositoryProvider;
        mOperationsQueueProvider = operationsQueueProvider;
    }

    @Override
    protected InitPagesInteractor create() {
        return new InitPagesInteractor(mPageRepositoryProvider.get(),
                mOperationsQueueProvider.get());
    }
}
