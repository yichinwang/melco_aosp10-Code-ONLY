/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.view.common.di.widget;

import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.interactor.GetDisabledWidgetTypesInteractor;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderWeakReference;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.widget.WidgetTypeRepositoryProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.page.GetAppPagesInteractorProvider;

/**
 * Created by Pavlo Martovskyi (pavlo.martovskyi@globallogic.com)
 */
public class GetDisabledWidgetTypesInteractorProvider extends ProviderWeakReference<GetDisabledWidgetTypesInteractor> {

    private final GetAppPagesInteractorProvider mGetAppPagesInteractorProvider;
    private final WidgetTypeRepositoryProvider mWidgetTypeRepositoryProvider;

    public GetDisabledWidgetTypesInteractorProvider(
            final GetAppPagesInteractorProvider getAppPagesInteractorProvider,
            final WidgetTypeRepositoryProvider widgetTypeRepositoryProvider) {
        mGetAppPagesInteractorProvider = getAppPagesInteractorProvider;
        mWidgetTypeRepositoryProvider = widgetTypeRepositoryProvider;
    }

    @Override
    public GetDisabledWidgetTypesInteractor create() {
        return new GetDisabledWidgetTypesInteractor(
                mWidgetTypeRepositoryProvider.get(),
                mGetAppPagesInteractorProvider.get());
    }
}