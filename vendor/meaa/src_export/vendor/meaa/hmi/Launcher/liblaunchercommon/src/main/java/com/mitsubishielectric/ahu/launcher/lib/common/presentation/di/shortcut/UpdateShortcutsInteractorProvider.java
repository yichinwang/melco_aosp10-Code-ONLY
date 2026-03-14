/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.shortcut;

import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.interactor.UpdateShortcutsInteractor;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderWeakReference;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common.OperationsQueueProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.page.GetAppPagesInteractorProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.page.SavePagesInteractorProvider;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class UpdateShortcutsInteractorProvider extends
        ProviderWeakReference<UpdateShortcutsInteractor> {
    private final GetAppPagesInteractorProvider mGetAppPagesInteractorProvider;
    private final SavePagesInteractorProvider mSavePagesInteractorProvider;
    private final ShortcutRepositoryProvider mShortcutRepositoryProvider;
    private final OperationsQueueProvider mOperationsQueueProvider;

    public UpdateShortcutsInteractorProvider(GetAppPagesInteractorProvider getAppPagesInteractorProvider,
                                             SavePagesInteractorProvider savePagesInteractorProvider,
                                             ShortcutRepositoryProvider shortcutRepositoryProvider,
                                             OperationsQueueProvider operationsQueueProvider) {
        mGetAppPagesInteractorProvider = getAppPagesInteractorProvider;
        mSavePagesInteractorProvider = savePagesInteractorProvider;
        mShortcutRepositoryProvider = shortcutRepositoryProvider;
        mOperationsQueueProvider = operationsQueueProvider;
    }

    @Override
    protected UpdateShortcutsInteractor create() {
        return new UpdateShortcutsInteractor(mGetAppPagesInteractorProvider.get(),
                mSavePagesInteractorProvider.get(), mShortcutRepositoryProvider.get(),
                mOperationsQueueProvider.get());
    }
}
