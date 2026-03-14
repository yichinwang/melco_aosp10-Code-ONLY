/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.data.common;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProviderInfo;
import android.content.Context;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class ProviderCommon {
    private static final String LOG_TAG = ProviderCommon.class.getSimpleName();
    private static final String PROVIDER_CONTENT_TYPE_KEY = "content_type";
    private static final String SHORTCUT_PROVIDER_NAME_KEY = "name";
    private final Context mContext;
    private final AppWidgetManager mAppWidgetManager;

    public ProviderCommon(Context context, AppWidgetManager appWidgetManager) {
        mContext = context;
        mAppWidgetManager = appWidgetManager;
    }

    public List<AppWidgetProviderInfo> getProvidersByContentType(String contentType) {
        GLog.d(LOG_TAG, "getProvidersByContentType(); contentType = " + contentType);
        // TODO: 2/11/21 REFRESH. This is a dirty hack. Please find the root cause of mAppWidgetManager == null
        if (mAppWidgetManager == null) {
            return new ArrayList<>();
        }
        return mAppWidgetManager.getInstalledProviders().stream()
                .filter(providerInfo -> {
                    boolean result = false;
                    String value = getMetaDataValueByKey(providerInfo, PROVIDER_CONTENT_TYPE_KEY);
                    if (contentType.equals(value)) {
                        result = true;
                    }
                    return result;
                }).collect(Collectors.toList());
    }

    public List<AppWidgetProviderInfo> getProvidersByFilter(Predicate<AppWidgetProviderInfo> filter) {
        GLog.d(LOG_TAG, "getProvidersByFilter(); filter = " + filter);
        // TODO: 2/11/21 REFRESH. This is a dirty hack. Please find the root cause of mAppWidgetManager == null
        if (mAppWidgetManager == null) {
            return new ArrayList<>();
        }
        return mAppWidgetManager.getInstalledProviders().stream().filter(filter).collect(Collectors.toList());
    }

    public String getMetaDataValueByKey(AppWidgetProviderInfo providerInfo, String key) {
        Bundle metaData = getMetaData(providerInfo);
        String value = null;
        if (metaData != null) {
            value = metaData.getString(key);
        }
        GLog.d(LOG_TAG, "key = " + key + "; value = " + value);
        return value;
    }

    public Bundle getMetaData(AppWidgetProviderInfo providerInfo) {
        PackageManager packageManager = mContext.getPackageManager();
        ActivityInfo receiverInfo = null;
        try {
            receiverInfo = packageManager.getReceiverInfo(providerInfo.provider,
                    PackageManager.GET_META_DATA);
        } catch (PackageManager.NameNotFoundException e) {
            GLog.d(LOG_TAG, "Provider hasn't been found:" + providerInfo.provider);
        }
        GLog.d(LOG_TAG, "providerInfo = " + providerInfo.provider);
        if (receiverInfo != null) {
            return receiverInfo.metaData;
        }
        return null;
    }

    public String getProviderName(AppWidgetProviderInfo providerInfo) {
        return getMetaDataValueByKey(providerInfo, SHORTCUT_PROVIDER_NAME_KEY);
    }
}
