/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.widget;

import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.interactor.CleanWidgetResourcesInteractor;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderWeakReference;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class CleanWidgetResourcesInteractorProvider extends
        ProviderWeakReference<CleanWidgetResourcesInteractor> {

    private final WidgetResourceCleanerProvider mWidgetResourceCleanerProvider;

    public CleanWidgetResourcesInteractorProvider(
            WidgetResourceCleanerProvider widgetResourceCleanerProvider) {
        mWidgetResourceCleanerProvider = widgetResourceCleanerProvider;
    }

    @Override
    protected CleanWidgetResourcesInteractor create() {
        return new CleanWidgetResourcesInteractor(mWidgetResourceCleanerProvider.get());
    }
}
