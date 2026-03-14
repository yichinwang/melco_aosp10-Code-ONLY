/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.page;

import android.appwidget.AppWidgetHost;
import android.appwidget.AppWidgetManager;

import com.mitsubishielectric.ahu.launcher.lib.common.domain.brandpage.BrandPageCommon;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.brandpage.GetBrandPagesInteractor;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.brandpage.VehicleBrandPageParamsFactory;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderWeakReference;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common.AppWidgetHostProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common.OperationsQueueProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.shortcut.ShortcutCategoryRepositoryProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.widget.WidgetFactoryProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.widget.WidgetTypeRepositoryProvider;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */
public class GetBrandPagesInteractorProvider extends ProviderWeakReference<GetBrandPagesInteractor> {

    private final VehicleBrandPageParamsFactory mVehicleBrandPageParamsFactory;
    private final OperationsQueueProvider mOperationsQueueProvider;

    private final AvailableAppsRepositoryProvider mAvailableAppsRepositoryProvider;
    private final Installed2ndPartyBrandPageWidgetsFilterProvider mInstalled2ndPartyBrandPageWidgetsFilterProvider;
    private final ShortcutCategoryRepositoryProvider mCategoryRepositoryProvider;
    private final WidgetTypeRepositoryProvider mWidgetTypeRepositoryProvider;
    private final PageFactoryProvider mPageFactoryProvider;
    private final WidgetFactoryProvider mWidgetFactoryProvider;
    private final AppWidgetHostProvider<? extends AppWidgetHost> mAppWidgetHostProvider;
    private final AppWidgetManager mAppWidgetManager;


    public GetBrandPagesInteractorProvider(
            VehicleBrandPageParamsFactory vehicleBrandPageParamsFactory,
            OperationsQueueProvider operationsQueueProvider,
            Installed2ndPartyBrandPageWidgetsFilterProvider installed2ndPartyBrandPageWidgetsFilterProvider,
            AvailableAppsRepositoryProvider availableAppsRepositoryProvider,
            ShortcutCategoryRepositoryProvider categoryRepositoryProvider,
            WidgetTypeRepositoryProvider widgetTypeRepositoryProvider,
            PageFactoryProvider pageFactoryProvider,
            WidgetFactoryProvider widgetFactoryProvider,
            AppWidgetHostProvider<? extends AppWidgetHost> appWidgetHostProvider,
            AppWidgetManager appWidgetManager) {
        mVehicleBrandPageParamsFactory = vehicleBrandPageParamsFactory;
        mOperationsQueueProvider = operationsQueueProvider;
        mInstalled2ndPartyBrandPageWidgetsFilterProvider = installed2ndPartyBrandPageWidgetsFilterProvider;
        mAvailableAppsRepositoryProvider = availableAppsRepositoryProvider;
        mCategoryRepositoryProvider = categoryRepositoryProvider;
        mWidgetTypeRepositoryProvider = widgetTypeRepositoryProvider;
        mPageFactoryProvider = pageFactoryProvider;
        mWidgetFactoryProvider = widgetFactoryProvider;
        mAppWidgetHostProvider = appWidgetHostProvider;
        mAppWidgetManager = appWidgetManager;
    }

    @Override
    protected GetBrandPagesInteractor create() {
        BrandPageCommon brandPageCommon = new BrandPageCommon(
                mInstalled2ndPartyBrandPageWidgetsFilterProvider.get(), mAvailableAppsRepositoryProvider.get(),
                mCategoryRepositoryProvider.get(), mWidgetTypeRepositoryProvider.get(),
                mPageFactoryProvider.get(), mWidgetFactoryProvider.get(),
                mAppWidgetHostProvider.get(), mAppWidgetManager);
        return new GetBrandPagesInteractor(mVehicleBrandPageParamsFactory, brandPageCommon, mOperationsQueueProvider.get());
    }
}