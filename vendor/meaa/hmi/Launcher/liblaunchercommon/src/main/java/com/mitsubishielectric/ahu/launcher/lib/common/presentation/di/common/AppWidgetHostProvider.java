/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common;

import android.appwidget.AppWidgetHost;
import android.content.Context;

import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderWeakReference;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class AppWidgetHostProvider<T> extends ProviderWeakReference<T> {
    protected static final int HOST_ID = 1024;
    protected Context mContext;

    public AppWidgetHostProvider(Context context) {
        mContext = context;
    }

    @Override
    protected T  create() {
        //noinspection unchecked
        return (T) new AppWidgetHost(mContext, HOST_ID);
    }
}