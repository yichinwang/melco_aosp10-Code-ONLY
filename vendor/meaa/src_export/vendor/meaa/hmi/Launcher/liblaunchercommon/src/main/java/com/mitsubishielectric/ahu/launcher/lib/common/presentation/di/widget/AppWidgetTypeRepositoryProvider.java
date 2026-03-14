/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.widget;

import com.mitsubishielectric.ahu.launcher.lib.common.data.widget.widgettype.appwidgettype.AppWidgetTypeRepository;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderWeakReference;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class AppWidgetTypeRepositoryProvider
        extends ProviderWeakReference<AppWidgetTypeRepository> {
    private final AppWidgetTypeMapperProvider mAppWidgetTypeMapperProvider;
    private final VehicleWidgetTypesFilterProvider mVehicleWidgetTypesFilterProvider;

    public AppWidgetTypeRepositoryProvider(AppWidgetTypeMapperProvider appWidgetTypeMapperProvider,
                                           VehicleWidgetTypesFilterProvider vehicleWidgetTypesFilterProvider) {
        mAppWidgetTypeMapperProvider = appWidgetTypeMapperProvider;
        mVehicleWidgetTypesFilterProvider = vehicleWidgetTypesFilterProvider;
    }

    @Override
    protected AppWidgetTypeRepository create() {
        return new AppWidgetTypeRepository(mAppWidgetTypeMapperProvider.get(), mVehicleWidgetTypesFilterProvider.get());
    }
}
