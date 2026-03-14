/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.restore;

import android.appwidget.AppWidgetHost;
import android.appwidget.AppWidgetManager;

import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderWeakReference;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common.AppWidgetHostProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.restore.ItemSaver;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class ItemSaverProvider extends ProviderWeakReference<ItemSaver> {
    private final AppWidgetHostProvider<? extends AppWidgetHost> mAppWidgetHostProvider;
    private final AppWidgetManager mAppWidgetManager;

    public ItemSaverProvider(AppWidgetManager appWidgetManager,
                             AppWidgetHostProvider<? extends AppWidgetHost> appWidgetHostProvider) {
        mAppWidgetHostProvider = appWidgetHostProvider;
        mAppWidgetManager = appWidgetManager;
    }

    @Override
    protected ItemSaver create() {
        return new ItemSaver(mAppWidgetManager, mAppWidgetHostProvider.get());
    }
}
