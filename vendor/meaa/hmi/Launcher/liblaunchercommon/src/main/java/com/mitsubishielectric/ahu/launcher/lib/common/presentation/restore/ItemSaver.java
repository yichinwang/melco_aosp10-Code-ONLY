/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.presentation.restore;

import android.appwidget.AppWidgetHost;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProviderInfo;
import android.os.Bundle;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/*
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class ItemSaver {
    private static final String TAG = ItemSaver.class.getSimpleName();
    private final AppWidgetManager mAppWidgetManager;
    private final AppWidgetHost mAppWidgetHost;

    public ItemSaver(AppWidgetManager appWidgetManager, AppWidgetHost appWidgetHost) {
        mAppWidgetManager = appWidgetManager;
        mAppWidgetHost = appWidgetHost;
    }

    public RestorableItem saveState(int id) throws SaveStateException {
        GLog.d(TAG, "saveState(); id = " + id);
        AppWidgetProviderInfo appWidgetProviderInfo = mAppWidgetManager.getAppWidgetInfo(id);
        if (appWidgetProviderInfo == null) {
            throw new SaveStateException("appWidgetProviderInfo is null");
        }

        RemoteViews remoteViews = null;
        try {
            //noinspection JavaReflectionMemberAccess
            Field contextOpPackageNameField = AppWidgetHost.class.getDeclaredField(
                    "mContextOpPackageName");
            contextOpPackageNameField.setAccessible(true);
            String contextOpPackageName = (String) contextOpPackageNameField.get(mAppWidgetHost);
            //noinspection JavaReflectionMemberAccess
            Field widgetServiceField = AppWidgetHost.class.getDeclaredField("sService");
            widgetServiceField.setAccessible(true);
            Object widgetService = widgetServiceField.get(null);
            Method getRemoteViewFromServiceMethod = widgetService.getClass().getDeclaredMethod(
                    "getAppWidgetViews", String.class, int.class);
            getRemoteViewFromServiceMethod.setAccessible(true);
            remoteViews = (RemoteViews) getRemoteViewFromServiceMethod.invoke(widgetService,
                    contextOpPackageName, id);
        } catch (IllegalAccessException | NoSuchFieldException | InvocationTargetException |
                NoSuchMethodException e) {
            GLog.d(TAG,
                    "An error has occurred while getting the remote view for the id: "
                            + id);
        }
        Bundle bundle = mAppWidgetManager.getAppWidgetOptions(id).deepCopy();
        return new RestorableItem(appWidgetProviderInfo.provider, remoteViews, bundle, id);
    }
}
