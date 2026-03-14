/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 *
 */
package com.android.systemui.service.statusbar.utils;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Bundle;

import com.android.systemui.R;
import com.android.systemui.service.statusbar.model.StatusBarShortcut;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import java.util.List;

/**
 * Created by Vladyslav Naminas (vladyslav.naminas@globallogic.com)
 */
public class DeviceManagerIntentHelper {
    private static final String TAG = DeviceManagerIntentHelper.class.getSimpleName();

    public static boolean isDeviceManagerShortcut(Context context, StatusBarShortcut statusBarShortcut) {
        return statusBarShortcut.getUniqueId().equalsIgnoreCase(context
                .getString(R.string.meaa_statusbar_shortcut_device_manager));
    }

    public static void sendBroadcast(Context context, Intent launchIntent) {
        Intent broadcastIntent = new Intent(context.getString(R.string.device_manager_package_name));
        PackageManager packageManager = context.getPackageManager();
        List<ResolveInfo> resolveInfoList = packageManager.queryBroadcastReceivers(broadcastIntent, 0);
        for (ResolveInfo resolveInfo : resolveInfoList) {
            ComponentName componentName = new ComponentName(resolveInfo.
                    activityInfo.applicationInfo.packageName, resolveInfo.activityInfo.name);
            broadcastIntent.setComponent(componentName);
            if (launchIntent != null) {
                broadcastIntent.putExtras(launchIntent);
            }
            GLog.d(TAG, "sendBroadcast for " + resolveInfo.activityInfo.name);
            context.sendBroadcast(broadcastIntent);
        }
    }

    public static Intent buildLaunchIntent(Context context, StatusBarShortcut statusBarShortcut) {
        GLog.d(TAG, "buildLaunchIntent");
        Intent launchIntent = context.getPackageManager().getLaunchIntentForPackage(
                statusBarShortcut.getPackageName());
        String bundleKey = context.getResources().getString(R.string.extra_device_manager_bundle_key);
        Bundle bundle = new Bundle();
        final String extras = statusBarShortcut.getExtra().getKey();
        final int value = statusBarShortcut.getExtra().getIntValue();
        bundle.putInt(extras, value);
        launchIntent.putExtra(bundleKey, bundle);

        return launchIntent;
    }
}
