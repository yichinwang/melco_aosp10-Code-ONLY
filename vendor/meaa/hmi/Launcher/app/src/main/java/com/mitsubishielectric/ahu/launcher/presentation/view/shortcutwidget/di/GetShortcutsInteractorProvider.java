/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.di;

import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.interactor.GetShortcutsInteractor;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderWeakReference;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common.OperationsQueueProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.page.GetAppPagesInteractorProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.shortcut.ShortcutRepositoryProvider;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class GetShortcutsInteractorProvider extends
        ProviderWeakReference<GetShortcutsInteractor> {
    private final GetAppPagesInteractorProvider mGetAppPagesInteractorProvider;
    private final ShortcutRepositoryProvider mShortcutRepositoryProvider;
    private final OperationsQueueProvider mOperationsQueueProvider;

    public GetShortcutsInteractorProvider(GetAppPagesInteractorProvider getAppPagesInteractorProvider,
                                          ShortcutRepositoryProvider shortcutRepositoryProvider,
                                          OperationsQueueProvider operationsQueueProvider) {
        mGetAppPagesInteractorProvider = getAppPagesInteractorProvider;
        mShortcutRepositoryProvider = shortcutRepositoryProvider;
        mOperationsQueueProvider = operationsQueueProvider;
    }

    @Override
    protected GetShortcutsInteractor create() {
        return new GetShortcutsInteractor(mGetAppPagesInteractorProvider.get(),
                mShortcutRepositoryProvider.get(), mOperationsQueueProvider.get());
    }
}
