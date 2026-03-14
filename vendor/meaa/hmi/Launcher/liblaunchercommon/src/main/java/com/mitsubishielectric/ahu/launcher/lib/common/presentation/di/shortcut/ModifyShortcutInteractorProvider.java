/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.shortcut;

import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.interactor.ModifyShortcutInteractor;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderWeakReference;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common.OperationsQueueProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.page.GetPagesInteractorProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.page.InitPagesInteractorProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.page.PageMapperProvider;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class ModifyShortcutInteractorProvider extends
        ProviderWeakReference<ModifyShortcutInteractor> {
    private final GetPagesInteractorProvider mGetPagesInteractorProvider;
    private final InitPagesInteractorProvider mInitPagesInteractorProvider;
    private final ShortcutUtilProvider mShortcutUtilProvider;
    private final OperationsQueueProvider mOperationsQueueProvider;
    private final PageMapperProvider mPageMapperProvider;

    public ModifyShortcutInteractorProvider(GetPagesInteractorProvider getPagesInteractorProvider,
                                            InitPagesInteractorProvider initPagesInteractorProvider,
                                            ShortcutUtilProvider shortcutUtilProvider,
                                            OperationsQueueProvider operationsQueueProvider,
                                            PageMapperProvider pageMapperProvider) {
        mGetPagesInteractorProvider = getPagesInteractorProvider;
        mInitPagesInteractorProvider = initPagesInteractorProvider;
        mShortcutUtilProvider = shortcutUtilProvider;
        mOperationsQueueProvider = operationsQueueProvider;
        mPageMapperProvider = pageMapperProvider;
    }

    @Override
    protected ModifyShortcutInteractor create() {
        return new ModifyShortcutInteractor(mGetPagesInteractorProvider.get(),
                mInitPagesInteractorProvider.get(), mShortcutUtilProvider.get(),
                mOperationsQueueProvider.get(), mPageMapperProvider.get());
    }
}
