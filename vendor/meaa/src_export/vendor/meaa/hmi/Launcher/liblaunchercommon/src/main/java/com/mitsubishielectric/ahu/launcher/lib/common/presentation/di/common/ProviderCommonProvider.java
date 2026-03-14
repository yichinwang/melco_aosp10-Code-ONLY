/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common;

import android.appwidget.AppWidgetManager;
import android.content.Context;

import com.mitsubishielectric.ahu.launcher.lib.common.data.common.ProviderCommon;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderWeakReference;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class ProviderCommonProvider extends ProviderWeakReference<ProviderCommon> {
    private final Context mContext;
    private final AppWidgetManager mAppWidgetManager;

    public ProviderCommonProvider(Context context, AppWidgetManager appWidgetManager) {
        mContext = context;
        mAppWidgetManager = appWidgetManager;
    }

    @Override
    protected ProviderCommon create() {
        return new ProviderCommon(mContext, mAppWidgetManager);
    }
}
