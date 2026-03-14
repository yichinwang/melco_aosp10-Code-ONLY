/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.domain.brandpage;

import android.content.Context;
import android.database.Cursor;
import android.net.Uri;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com)
 */
public class AvailableAppsRepository {

    private static final String TAG = AvailableAppsRepository.class.getSimpleName();

    private static final String URI_AVAILABLE_APPS = "content://com.mitsubishielectric.ahu.appdrawer.Apps/availableApps";
    private static final int GET_INSTALLED_APPS_MAX_ATTEMPTS = 60;
    private static final int GET_INSTALLED_APPS_NEXT_ATTEMPT_DELAY_MS = 1000;

    private final Context mContext;

    public AvailableAppsRepository(final Context context) {
        mContext = context;
    }

    // TODO: 6/1/21 Make async with CompletableFuture
    public List<String> getInstalledAppsNames() {
        GLog.d(TAG, "getInstalledAppsNames() START");
        List<String> installedApps = getInstalledAppsNamesFromContentProvider();
        int currentAttempt = 0;
        while (installedApps.isEmpty()) {
            GLog.d(TAG, "getInstalledAppsNames() attempt = " + currentAttempt);
            installedApps = getInstalledAppsNamesFromContentProvider();
            if (!installedApps.isEmpty() || currentAttempt > GET_INSTALLED_APPS_MAX_ATTEMPTS) {
                break;
            }

            currentAttempt++;
            try {
                String logString = String.format(Locale.US,
                        "getInstalledAppsNames() is empty, sleeping %sms",
                        GET_INSTALLED_APPS_NEXT_ATTEMPT_DELAY_MS);
                GLog.d(TAG, logString);
                Thread.sleep(GET_INSTALLED_APPS_NEXT_ATTEMPT_DELAY_MS);
            } catch (InterruptedException e) {
                GLog.d(TAG, e.getMessage());
                Thread.currentThread().interrupt();
            }
        }
        return installedApps;
    }

    private List<String> getInstalledAppsNamesFromContentProvider() {
        List<String> installedApps = new ArrayList<>();
        try (Cursor cursor = mContext.getContentResolver().query(Uri.parse(URI_AVAILABLE_APPS), null, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    String application = cursor.getString(0);
                    installedApps.add(application);
                } while (cursor.moveToNext());
            }
        }

        GLog.d(TAG, "getInstalledAppsNamesFromContentProvider() " + installedApps.toString());
        return installedApps;
    }
}
