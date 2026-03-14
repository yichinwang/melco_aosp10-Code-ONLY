/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.domain.widget;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProviderInfo;
import android.content.ComponentName;
import android.os.Bundle;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.common.LauncherServiceProxy;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.WidgetSize;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.ScreenDiagonal;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class SystemWidgetManager {
    private static final String TAG = SystemWidgetManager.class.getSimpleName();
    private static final String KEY_EXTRA_WIDGET_SIZE_TYPE = "extra_widget_size_type";
    private final AppWidgetManager mAppWidgetManager;
    private final LauncherServiceProxy mLauncherServiceProxy;

    public SystemWidgetManager(AppWidgetManager appWidgetManager,
                               LauncherServiceProxy launcherServiceProxy) {
        mAppWidgetManager = appWidgetManager;
        mLauncherServiceProxy = launcherServiceProxy;
    }

    public int bindWidget(ComponentName componentName, WidgetSize size) {
        GLog.d(TAG, "bindWidget(); componentName = " + componentName + ", size = " + size);
        Bundle bundle = createBundleWithSize(size);
        return mLauncherServiceProxy.allocateIdAndBindWidget(componentName, bundle);
    }

    private Bundle createBundleWithSize(WidgetSize size) {
        GLog.d(TAG, "createBundleWithSize(); size = " + size.toString());
        size.setWidgetPxSize(ScreenDiagonal.getInstance());
        Bundle bundle = new Bundle();
        String sizeString = sizeToString(size);
        bundle.putString(KEY_EXTRA_WIDGET_SIZE_TYPE, sizeString);
        bundle.putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, size.getMaxHeight());
        bundle.putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, size.getMaxWidth());
        bundle.putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, size.getMaxHeight());
        bundle.putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, size.getMaxWidth());
        bundle.putInt(AppWidgetManager.OPTION_APPWIDGET_HOST_CATEGORY,
                AppWidgetProviderInfo.WIDGET_CATEGORY_HOME_SCREEN);
        GLog.d(TAG, "bundle to send = " + bundle.toString());
        return bundle;
    }

    private String sizeToString(WidgetSize size) {
        return "h" + (int) (size.getHeight() * 100) + "w" + (int) (size.getWidth() * 100);
    }

    public void updateWidgetSize(int systemId, WidgetSize widgetSize) {
        GLog.d(TAG, "updateWidgetSize(); systemId = [" + systemId + "], widgetSize = " +
                "[" + widgetSize + "]");
        Bundle bundle = createBundleWithSize(widgetSize);
        mAppWidgetManager.updateAppWidgetOptions(systemId, bundle);
    }
}
