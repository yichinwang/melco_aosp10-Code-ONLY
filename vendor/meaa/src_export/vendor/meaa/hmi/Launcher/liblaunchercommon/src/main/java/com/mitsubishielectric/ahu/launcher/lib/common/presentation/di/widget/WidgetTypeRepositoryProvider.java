/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.widget;

import com.mitsubishielectric.ahu.launcher.lib.common.data.widget.WidgetTypeRepository;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderWeakReference;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.widget.AppWidgetTypeRepositoryProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.widget.SystemWidgetTypeRepositoryProvider;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class WidgetTypeRepositoryProvider extends ProviderWeakReference<WidgetTypeRepository> {
    private final AppWidgetTypeRepositoryProvider mAppWidgetTypeRepositoryProvider;
    private final SystemWidgetTypeRepositoryProvider mSystemWidgetTypeRepositoryProvider;

    public WidgetTypeRepositoryProvider(AppWidgetTypeRepositoryProvider appWidgetTypeRepositoryProvider,
                                        SystemWidgetTypeRepositoryProvider systemWidgetTypeRepositoryProvider) {
        mAppWidgetTypeRepositoryProvider = appWidgetTypeRepositoryProvider;
        mSystemWidgetTypeRepositoryProvider = systemWidgetTypeRepositoryProvider;
    }

    @Override
    protected WidgetTypeRepository create() {
        return new WidgetTypeRepository(mAppWidgetTypeRepositoryProvider.get(),
                mSystemWidgetTypeRepositoryProvider.get());
    }
}
