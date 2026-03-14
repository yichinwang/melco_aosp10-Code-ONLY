/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.widget;

import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.interactor.InsertWidgetInteractor;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderWeakReference;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common.OperationsQueueProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.page.GetAppPagesInteractorProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.page.PageUtilProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.page.SavePagesInteractorProvider;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class InsertWidgetInteractorProvider extends ProviderWeakReference<InsertWidgetInteractor> {
    private final GetAppPagesInteractorProvider mGetAppPagesInteractorProvider;
    private final SavePagesInteractorProvider mSavePagesInteractorProvider;
    private final PageUtilProvider mPageUtilProvider;
    private final OperationsQueueProvider mOperationsQueueProvider;
    private final WidgetResourceCleanerProvider mWidgetResourceCleanerProvider;

    public InsertWidgetInteractorProvider(GetAppPagesInteractorProvider getAppPagesInteractorProvider,
                                          SavePagesInteractorProvider savePagesInteractorProvider,
                                          PageUtilProvider pageUtilProvider,
                                          OperationsQueueProvider operationsQueueProvider,
                                          WidgetResourceCleanerProvider resourceCleanerProvider) {
        mGetAppPagesInteractorProvider = getAppPagesInteractorProvider;
        mSavePagesInteractorProvider = savePagesInteractorProvider;
        mPageUtilProvider = pageUtilProvider;
        mOperationsQueueProvider = operationsQueueProvider;
        mWidgetResourceCleanerProvider = resourceCleanerProvider;
    }

    @Override
    protected InsertWidgetInteractor create() {
        return new InsertWidgetInteractor(mGetAppPagesInteractorProvider.get(),
                mSavePagesInteractorProvider.get(),
                mPageUtilProvider.get(),
                mOperationsQueueProvider.get(),
                mWidgetResourceCleanerProvider.get());
    }
}
