/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.view.common.di.widget;

import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderWeakReference;
import com.mitsubishielectric.ahu.launcher.presentation.view.homepage.widget.AppWidgetTypeDataResolver;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class AppWidgetTypeDataResolverProvider
        extends ProviderWeakReference<AppWidgetTypeDataResolver> {

    @Override
    protected AppWidgetTypeDataResolver create() {
        return new AppWidgetTypeDataResolver();
    }
}
