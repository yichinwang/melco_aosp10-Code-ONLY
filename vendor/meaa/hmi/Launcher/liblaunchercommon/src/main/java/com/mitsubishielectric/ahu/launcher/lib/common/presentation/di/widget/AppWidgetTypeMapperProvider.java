/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.widget;

import android.content.Context;

import com.mitsubishielectric.ahu.launcher.lib.common.data.widget.widgettype.appwidgettype.AppWidgetTypeMapper;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderWeakReference;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class AppWidgetTypeMapperProvider extends ProviderWeakReference<AppWidgetTypeMapper> {
    private final Context mContext;

    public AppWidgetTypeMapperProvider(Context context) {
        mContext = context;
    }

    @Override
    protected AppWidgetTypeMapper create() {
        return new AppWidgetTypeMapper(mContext);
    }
}
