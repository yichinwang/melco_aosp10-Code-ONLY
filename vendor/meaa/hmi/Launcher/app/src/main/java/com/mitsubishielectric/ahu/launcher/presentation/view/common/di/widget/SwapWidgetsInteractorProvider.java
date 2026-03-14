/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.view.common.di.widget;

import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.interactor.SwapWidgetsInteractor;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderWeakReference;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common.OperationsQueueProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.page.GetAppPagesInteractorProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.page.PageUtilProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.page.SavePagesInteractorProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.widget.SystemWidgetManagerProvider;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class SwapWidgetsInteractorProvider extends ProviderWeakReference<SwapWidgetsInteractor> {
    private final GetAppPagesInteractorProvider mGetAppPagesInteractorProvider;
    private final SavePagesInteractorProvider mSavePagesInteractorProvider;
    private final OperationsQueueProvider mOperationsQueueProvider;
    private final SystemWidgetManagerProvider mSystemWidgetManagerProvider;
    private final PageUtilProvider mPageUtilProvider;

    public SwapWidgetsInteractorProvider(GetAppPagesInteractorProvider getAppPagesInteractorProvider,
                                         SavePagesInteractorProvider savePagesInteractorProvider,
                                         OperationsQueueProvider operationsQueueProvider,
                                         SystemWidgetManagerProvider systemWidgetManagerProvider,
                                         PageUtilProvider pageUtilProvider) {
        mGetAppPagesInteractorProvider = getAppPagesInteractorProvider;
        mSavePagesInteractorProvider = savePagesInteractorProvider;
        mOperationsQueueProvider = operationsQueueProvider;
        mSystemWidgetManagerProvider = systemWidgetManagerProvider;
        mPageUtilProvider = pageUtilProvider;
    }

    @Override
    protected SwapWidgetsInteractor create() {
        return new SwapWidgetsInteractor(mGetAppPagesInteractorProvider.get(),
                mSavePagesInteractorProvider.get(),
                mOperationsQueueProvider.get(),
                mSystemWidgetManagerProvider.get(),
                mPageUtilProvider.get());
    }
}
