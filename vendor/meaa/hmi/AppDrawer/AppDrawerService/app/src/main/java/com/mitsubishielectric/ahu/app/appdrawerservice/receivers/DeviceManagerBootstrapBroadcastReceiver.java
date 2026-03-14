/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.app.appdrawerservice.receivers;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.app.appdrawerservice.AppDrawerApplicationsManager;

import java.util.List;

import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.DEVICE_MANAGER_BOOTSTRAP_INTENT;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.DEVICE_MANAGER_SHORTCUT_BUNDLE_KEY;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.PACKAGE_APP_DRAWER;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.PACKAGE_LAUNCHER;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.PACKAGE_PHONE;

/**
 * Created by Yelyzaveta Arkhypska (yelyzaveta.arkhypska@globallogic.com)
 * <p>
 * This class is used to send broadcast each time DeviceManager is pushed.
 */
public final class DeviceManagerBootstrapBroadcastReceiver extends BroadcastReceiver {

    private static String TAG = DeviceManagerBootstrapBroadcastReceiver.class.getSimpleName();

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null || intent.getAction() == null) {
            GLog.d(TAG, "intent == null || intent.getAction() == null");
            return;
        }
        if (DEVICE_MANAGER_BOOTSTRAP_INTENT.equals(intent.getAction())) {
            Intent intentForBroadCast = new Intent();
            intentForBroadCast.setAction(PACKAGE_PHONE);
            intentForBroadCast.putExtras(intent);
            createExplicitFromImplicitIntent(context, intentForBroadCast);
            String packageName;
            if (intent.hasExtra(DEVICE_MANAGER_SHORTCUT_BUNDLE_KEY)) {
                packageName = PACKAGE_LAUNCHER;
            } else {
                packageName = PACKAGE_APP_DRAWER;
            }
            AppDrawerApplicationsManager.getInstance().startDeviceManager(packageName);
        }
    }

    private void createExplicitFromImplicitIntent(Context context,
                                                  Intent implicitIntent) {
        PackageManager pm = context.getPackageManager();
        List<ResolveInfo> resolveInfoList = pm.queryBroadcastReceivers(implicitIntent, 0);

        if (resolveInfoList == null || resolveInfoList.size() != 1) { // No receivers found }
            GLog.d(TAG, "createExplicitFromImplicitIntent, no receivers found ");
        } else {
            for (ResolveInfo resolveInfo : resolveInfoList) {
                Intent explicitIntent = new Intent();
                ComponentName componentName = new ComponentName(resolveInfo.
                        activityInfo.applicationInfo.packageName, resolveInfo.activityInfo.name);
                explicitIntent.setComponent(componentName);
                explicitIntent.putExtras(implicitIntent);
                GLog.d(TAG, "createExplicitFromImplicitIntent, send broadcast ");
                context.sendBroadcast(explicitIntent);
            }
        }
    }
}
