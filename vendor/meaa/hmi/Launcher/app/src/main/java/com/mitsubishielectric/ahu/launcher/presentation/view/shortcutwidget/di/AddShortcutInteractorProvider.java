/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.di;

import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.interactor.AddShortcutInteractor;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderWeakReference;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common.OperationsQueueProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.shortcut.UpdateShortcutsInteractorProvider;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class AddShortcutInteractorProvider extends
        ProviderWeakReference<AddShortcutInteractor> {
    private final GetShortcutsInteractorProvider mGetShortcutsInteractorProvider;
    private final UpdateShortcutsInteractorProvider mUpdateShortcutsInteractorProvider;
    private final OperationsQueueProvider mOperationsQueueProvider;

    public AddShortcutInteractorProvider(GetShortcutsInteractorProvider getShortcutsInteractorProvider,
                                         UpdateShortcutsInteractorProvider updateShortcutsInteractorProvider,
                                         OperationsQueueProvider operationsQueueProvider) {
        mGetShortcutsInteractorProvider = getShortcutsInteractorProvider;
        mUpdateShortcutsInteractorProvider = updateShortcutsInteractorProvider;
        mOperationsQueueProvider = operationsQueueProvider;
    }

    @Override
    protected AddShortcutInteractor create() {
        return new AddShortcutInteractor(mGetShortcutsInteractorProvider.get(),
                mUpdateShortcutsInteractorProvider.get(), mOperationsQueueProvider.get());
    }
}
