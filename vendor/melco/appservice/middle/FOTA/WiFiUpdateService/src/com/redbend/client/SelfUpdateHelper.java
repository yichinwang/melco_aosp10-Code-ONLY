/*
 *******************************************************************************
 *
 * SelfUpdateHelper.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

package com.redbend.client;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.SystemClock;
import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

public class SelfUpdateHelper {
    private Context ctx;

    private static final String LOG_TAG = "SelfUpdateHelper";
    private static final String SELF_UPDATE_CONFIG_PATH_DEFAULT = "/data/data/com.redbend.client/files";
    private static final String SELF_UPDATE_STATUS_FOLDER_NAME = "self-update-cache";
    private static final String SELF_UPDATE_STATUS_FILE_NAME = "status";
    private static final String SELF_UPDATE_STATUS_VERSION_KEY = "version";

    public static final int REPORT_RESULT_SUCCESS = 1;
    public static final int REPORT_RESULT_FAILED = -1;
    public static final int CONTINUE_UPDATE = 0;

    private static final int SELF_UPDATE_DELAY_START_TIME = 1000 * 30;

    private String m_selfUpdateStatusFilePath;

    public SelfUpdateHelper(Context ctx) {
        this.ctx = ctx;
        m_selfUpdateStatusFilePath = SELF_UPDATE_CONFIG_PATH_DEFAULT + File.separator + SELF_UPDATE_STATUS_FOLDER_NAME;
    }

    //return REPORT_RESULT_SUCCESS, REPORT_RESULT_FAILED or CONTINUE_UPDATE
    public int handleSelfUpdate() {
        try {
            String cachedVer = getSelfUpdateCacheVersion();

            //no cache, first self update
            if (cachedVer == null) {
                String verName = getSelfVersionName();
                if (verName == null) {
                    Log.d(LOG_TAG, "get self version name exception, report self update failed");
                    return REPORT_RESULT_FAILED;
                }
                setSelfUpdateCacheVersion(verName);
                Log.d(LOG_TAG, "first time self update");
                return CONTINUE_UPDATE;
            }

            //this should not occur
            if (cachedVer.isEmpty()) {
                Log.e(LOG_TAG, "cached version is empty, report self update failed");
                return REPORT_RESULT_FAILED;
            }

            //self update start again
            Log.d(LOG_TAG, "app started again for self update");
            boolean isSuccess = isSelfUpdateSuccess();
            deleteSelfUpdateCacheFolder();
            if (isSuccess) {
                Log.d(LOG_TAG, "self update success");
                return REPORT_RESULT_SUCCESS;
            } else {
                Log.d(LOG_TAG, "self update failed");
                return REPORT_RESULT_FAILED;
            }
        } catch (Exception e) {
            e.printStackTrace();
            Log.e(LOG_TAG, "anyway once exception occurs, send failed report");
            deleteSelfUpdateCacheFolder();
            return REPORT_RESULT_FAILED;
        }
    }

    public boolean setAlarmForSelfStart() {
        Log.d(LOG_TAG, "setAlarmForSelfStart begin");

        boolean isAlarmSet = true;
        try {

            Intent intent = new Intent(ctx, SelfStartReceiver.class);

            intent.addFlags(Intent.FLAG_INCLUDE_STOPPED_PACKAGES);
            intent.setAction(SelfStartReceiver.ACTION_SELF_START);
            PendingIntent pendingIntent = PendingIntent.getBroadcast(ctx, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT);

            AlarmManager alarmManager = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
            alarmManager.cancel(pendingIntent);
            alarmManager.set(AlarmManager.ELAPSED_REALTIME_WAKEUP, SystemClock.elapsedRealtime() + SELF_UPDATE_DELAY_START_TIME, pendingIntent);
        } catch (Exception e) {
            isAlarmSet = false;
            Log.e(LOG_TAG, "setAlarmForSelfStart exception");
            e.printStackTrace();
        }

        Log.d(LOG_TAG, "setAlarmForSelfStart end");
        return isAlarmSet;
    }

    public boolean isSelfUpdate(String apkFile) {
        String pkgName = getPackageName(apkFile);
        if (pkgName != null && pkgName.equals(ctx.getPackageName())) {
            return true;
        }
        return false;
    }

    private boolean isSelfUpdateSuccess() {
        String currentVer = getSelfVersionName();
        String propVer = null;
        try {
            propVer = getSelfUpdateCacheVersion();
        } catch (Exception e) {
            Log.e(LOG_TAG, "isSelfUpdateSuccess, exception to get cached version");
            e.printStackTrace();
        }
        if (currentVer != null && propVer != null && !currentVer.equals(propVer)) {
            Log.d(LOG_TAG, "isSelfUpdateSuccess return true");
            return true;
        }
        return false;
    }

    private String getSelfVersionName() {
        PackageInfo packageInfo = null;
        try {
            packageInfo = ctx.getPackageManager().getPackageInfo(ctx.getPackageName(), 0);
            if (packageInfo != null) {
                return packageInfo.versionName;
            }
        } catch (PackageManager.NameNotFoundException e) {
            Log.e(LOG_TAG, "can not get self version name");
            e.printStackTrace();
        }
        return null;
    }

    private String getPackageName(String apkFile) {
        String packageName = null;
        PackageInfo packageInfo = ctx.getPackageManager().getPackageArchiveInfo(apkFile, PackageManager.GET_ACTIVITIES);
        if (packageInfo != null) {
            ApplicationInfo appInfo = packageInfo.applicationInfo;
            if (appInfo != null) {
                packageName = appInfo.packageName;
                Log.d(LOG_TAG, "get package name: " + packageName);
            } else {
                Log.e(LOG_TAG, "can not get application info");
            }
        } else {
            Log.e(LOG_TAG, "can not get package info");
        }
        return packageName;
    }

    private void setSelfUpdateCacheVersion(String versionName) throws IOException {
        //create folder if not exists
        File configFolder = new File(m_selfUpdateStatusFilePath);
        if (!configFolder.exists()) {
            configFolder.mkdirs();
            Log.d(LOG_TAG, "self update status folder is created.");
        }
        Properties properties = new Properties();
        properties.setProperty(SELF_UPDATE_STATUS_VERSION_KEY, versionName);
        boolean bError = false;
        try (FileOutputStream fos = new FileOutputStream(new File(m_selfUpdateStatusFilePath, SELF_UPDATE_STATUS_FILE_NAME))) {
            properties.store(fos, null);
        } catch (IOException e) {
            bError = true;
        }
        if (bError) {
            Log.e(LOG_TAG, "status file accessing exception");
            throw new NullPointerException("status file accessing exception");
        }
    }

    private String getSelfUpdateCacheVersion() throws IOException {
        File statusFile = new File(m_selfUpdateStatusFilePath, SELF_UPDATE_STATUS_FILE_NAME);
        if (!statusFile.exists()) {
            Log.d(LOG_TAG, "status file not exists to read");
            return null;
        }
        String version = "";
        try (FileInputStream fis = new FileInputStream(new File(m_selfUpdateStatusFilePath, SELF_UPDATE_STATUS_FILE_NAME))) {
            Properties properties = new Properties();
            properties.load(fis);
            version = properties.getProperty(SELF_UPDATE_STATUS_VERSION_KEY);
            Log.d(LOG_TAG, "got version: " + version);
        } catch (IOException e) {
            Log.e(LOG_TAG, "status file accessing exception");
            throw new NullPointerException("status file accessing exception");
        }
        return version;
    }

    public void deleteSelfUpdateCacheFolder() {
        File statusFolder = new File(m_selfUpdateStatusFilePath);
        if (!statusFolder.exists()) {
            Log.d(LOG_TAG, "status file not exists to delete");
            return;
        }
        deleteDirectory(statusFolder);
    }

    private void deleteDirectory(File dir) {
        for (File file : dir.listFiles()) {
            if (file.isDirectory()) {
                deleteDirectory(file);
            }
            file.delete();
        }
    }

}
