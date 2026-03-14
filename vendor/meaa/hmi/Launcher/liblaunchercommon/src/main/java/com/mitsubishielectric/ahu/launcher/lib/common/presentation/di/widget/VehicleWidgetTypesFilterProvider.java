/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.widget;

import com.mitsubishielectric.ahu.launcher.lib.common.data.widget.widgettype.appwidgettype.VehicleWidgetTypesFilter;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.common.LauncherExtServiceManager;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderWeakReference;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class VehicleWidgetTypesFilterProvider
        extends ProviderWeakReference<VehicleWidgetTypesFilter> {

    @Override
    protected VehicleWidgetTypesFilter create() {
        return new VehicleWidgetTypesFilter(LauncherExtServiceManager.getInstance());
    }
}
