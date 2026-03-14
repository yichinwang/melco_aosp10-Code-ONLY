/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.view.common.di.widget;

import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderNewInstance;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common.MainThreadExecutorProvider;
import com.mitsubishielectric.ahu.launcher.presentation.view.systemwidget.SystemWidgetUpdatedListenerWrapper;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class SystemWidgetUpdatedListenerWrapperProvider
        extends ProviderNewInstance<SystemWidgetUpdatedListenerWrapper> {
    private final MainThreadExecutorProvider mMainThreadExecutorProvider;

    public SystemWidgetUpdatedListenerWrapperProvider(
            MainThreadExecutorProvider mainThreadExecutorProvider) {
        mMainThreadExecutorProvider = mainThreadExecutorProvider;
    }

    @Override
    protected SystemWidgetUpdatedListenerWrapper create() {
        return new SystemWidgetUpdatedListenerWrapper(mMainThreadExecutorProvider.get());
    }
}
