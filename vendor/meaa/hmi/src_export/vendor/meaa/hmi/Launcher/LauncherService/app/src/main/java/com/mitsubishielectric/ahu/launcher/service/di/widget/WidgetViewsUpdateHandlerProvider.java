/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.service.di.widget;

import android.appwidget.AppWidgetManager;
import android.content.Context;

import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderStrongReference;
import com.mitsubishielectric.ahu.launcher.service.di.meaawidget.MeaaWidgetHostProvider;
import com.mitsubishielectric.ahu.launcher.service.widget.SystemWidgetViewsUpdateHandler;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class WidgetViewsUpdateHandlerProvider
        extends ProviderStrongReference<SystemWidgetViewsUpdateHandler> {
    private final MeaaWidgetHostProvider mAppWidgetHostProvider;
    private final AppWidgetManager mAppWidgetManager;
    private final Context mContext;

    public WidgetViewsUpdateHandlerProvider(MeaaWidgetHostProvider appWidgetHostProvider,
                                            AppWidgetManager appWidgetManager, Context context) {
        mAppWidgetHostProvider = appWidgetHostProvider;
        mAppWidgetManager = appWidgetManager;
        mContext = context;
    }

    @Override
    protected SystemWidgetViewsUpdateHandler create() {
        return new SystemWidgetViewsUpdateHandler(mAppWidgetHostProvider.get(), mAppWidgetManager,
                mContext);
    }
}
