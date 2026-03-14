/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.packagemanagerapi;

import java.io.File;

import com.fca.uconnectservice.AppManagerService;
import com.fca.uconnectservice.log.AppManagerServiceLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import android.annotation.Nullable;
import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;

public final class PackageManagerApi {

    private static final String SYSTEM_PRIV_PATH_START =
            "/system/priv-app/";

    private Context mContext;
    private PackageManager mPM;

    public PackageManagerApi() {
        mContext = AppManagerService.getContext();
        mPM = mContext.getPackageManager();
    }

    /**
     * The function gets from the apk file's manifest needed
     * meta data information
     * @param apkFile is the source of manifest file
     * @param metaName requred meta data block
     * @return null if the needed meta data block is not exist and
     * string value of this meta data block if this block exist
     */
    @Nullable
    public String getMetaDataFromApkFile(File apkFile, String metaName) {
        PackageInfo info = mPM.getPackageArchiveInfo(
                apkFile.getAbsolutePath(),
                PackageManager.GET_META_DATA);
        String result = null;
        Bundle metaDataBundle = info.applicationInfo.metaData;

        if (metaDataBundle != null) {
            Object metaData = metaDataBundle.get(metaName);
            if(metaData != null){
                result = metaData.toString();
            }
        }
        return result;
    }

    /**
     * This function gets all metadata entries from apk's manifest
     * as Bundle object.
     * @param apkFile is the source of manifest file.
     * @return metadata entries as Bundle object or null if there are
     * no metadata entries in the manifest.
     */
    @Nullable
    public Bundle getMetaDataFromApkFile(File apkFile) {
        PackageInfo info = mPM.getPackageArchiveInfo(
            apkFile.getAbsolutePath(),
            PackageManager.GET_META_DATA);
        return info.applicationInfo.metaData;
    }

    /**
     * Check if a package with the given name cannot be found on the system.
     * @param packageName
     * @return true if package present and it is not a system one.
     */
    public boolean isPackageExist(String packageName) {
        try {
            mPM.getPackageInfo(packageName, PackageManager.GET_META_DATA);
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }

        ApplicationInfo ai;
        try {
            ai = mPM.getApplicationInfo(packageName, 0);
        } catch (PackageManager.NameNotFoundException e) {
            // There is no app info for given packageName,
            // so we can't determine if app is system or not.
            // We will treat it as present and not a system.
            return true;
        }

        boolean sourceDirIsSystem =
                ai.sourceDir.startsWith(SYSTEM_PRIV_PATH_START);
        boolean appIsSystem =
                (ai.flags & ApplicationInfo.FLAG_SYSTEM) != 0;
        boolean appIsUpdatedSytem =
                (ai.flags & ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0;

        if (sourceDirIsSystem && appIsSystem && !appIsUpdatedSytem) {
            // The set of conditions indicate the app as system one.
            return false;
        } else {
            // All other combinations are treated as not a system app.
            return true;
        }
    }

    /**
     * The method gets path where installed apk is presents
     * @param packageName
     * @return null if application is not installed or the String value
     * to the folder where apk file is stored
     */
    @Nullable
    public String launchingApkPath(String packageName) {
        String apkPath = null;
        try {
            ApplicationInfo appInfo = mPM.getApplicationInfo(
                    packageName,
                    PackageManager.GET_META_DATA);
            apkPath = appInfo.sourceDir;
        }
        catch (PackageManager.NameNotFoundException e) {
            MLog.w(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_PMAPI_NAME_NOT_FOUND_EXCEPTION,
                            packageName);
        }
        return apkPath;
    }

    /**
     * Get package name from apk's manifest
     * @param apk file
     * @return name
     */
    @Nullable
    public String getPackageName(File apk) {
        String result = null;
        PackageInfo info =
                mPM.getPackageArchiveInfo(apk.getAbsolutePath(), 0);
        if (info == null) {
            MLog.i(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_PMAPI_NULLED_PACKAGE_INFO,
                    apk.getName());
        } else {
            result = info.packageName;
        }
        return result;
    }

    /**
     * Retrieve overall information about permissions whitch defined
     * in the manifest file
     * @param apkFilePath path to apk file
     * @return A PackageInfo object containing information about
     * the package archive's permissions. If the package could not be parsed,
     * returns null.
     */
    @Nullable
    public PackageInfo getPermissionOfApkFile(String apkFilePath) {
        return mPM.getPackageArchiveInfo(
                apkFilePath,
                PackageManager.GET_PERMISSIONS);
    }
}
