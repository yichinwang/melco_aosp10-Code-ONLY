/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.restore;

import android.content.Context;

import com.fca.uconnectservice.appmanagerdrm.AppManagerDRM;
import com.fca.uconnectservice.log.AppManagerServiceLog;
import com.fca.uconnectservice.AppManagerService;
import com.fca.uconnectservice.saver.RestoreApplicationSaver;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.io.File;
import java.util.ArrayList;

final class RestoreUtils {

    /**
     * The folder path where predownloaded apps are stored
     */
    private final static String PREDOWNLOADED_APPS_FOLDER_PATH = "/vendor/app_package";

    /**
     * The function check current status of DRM file.<p>
     * DRM property shall be updated when it doesn't exist or
     * if drm.jar is updated
     * @return true if drm.property was updated or was created
     */
    static boolean isDrmUpdated() {
        Context context = AppManagerService.getContext();
        //logging of saved drm.properties hash
        MLog.i(AppManagerServiceLog.FUNC_ID,
                AppManagerServiceLog.LOG_ID_RESTORE_SAVED_DRM_PROPS_HASH,
                new RestoreApplicationSaver(context).
                loadDrmPropertiesHash());
        AppManagerDRM drm = new AppManagerDRM(context);
        boolean result = false;

        if (!drm.isDRMPropertiesExist()) {
            drm.recoveryDefaultDRMProperties();
            saveDrmHash();
            result = true;
            MLog.i(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_RESTORE_DRM_RESETED);
        } else {
            // Check hash of jar file
            if (isDrmFileUpdated()) {
                MLog.i(AppManagerServiceLog.FUNC_ID,
                        AppManagerServiceLog.LOG_ID_RESTORE_ID_UPDATE_DRM);
                drm.deleteDRMProperties();
                drm.recoveryDefaultDRMProperties();
                saveDrmHash();
                result = true;
                MLog.i(AppManagerServiceLog.FUNC_ID,
                        AppManagerServiceLog.LOG_ID_RESTORE_DRM_RESETED);
            }
        }

        return result;
    }

    /**
     * Save hash as shared preference
     */
    private static void saveDrmHash() {
        Context context = AppManagerService.getContext();
        String drmHash = getDrmHash();
        if (!drmHash.equals("")) {
            new RestoreApplicationSaver(context).saveDrmHash(drmHash);
            MLog.i(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_RESTORE_DRM_HASH_UPDATED);
        } else {
            MLog.i(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_RESTORE_DRM_HASH_NOT_UPDATED);
        }
    }

    /**
     * Calculate DRM hash
     */
    private static String getDrmHash() {
        Context context = AppManagerService.getContext();
        return new AppManagerDRM(context).getDrmHash();
    }

    /**
     * The function check compare saved DRM hash and hash of drm.jar
     */
    private static boolean isDrmFileUpdated() {
        Context context = AppManagerService.getContext();
        String drmHash = getDrmHash();
        String drmSaved = new RestoreApplicationSaver(context).
                loadDrmHash();
        MLog.i(AppManagerServiceLog.FUNC_ID,
                AppManagerServiceLog.LOG_ID_RESTORE_DRM_HASH_ORIGINAL,
                        drmHash);
        MLog.i(AppManagerServiceLog.FUNC_ID,
                AppManagerServiceLog.LOG_ID_RESTORE_DRM_HASH_SAVED,
                        drmSaved);
        return !drmHash.equals(drmSaved);
    }

    /**
     * The function return all apk files from
     * folder path
     *
     * @param folder path to folder
     * @return File array of apk
     */
    static ArrayList<File> getApkFromFolder(final File folder) {
        ArrayList<File> files = new ArrayList<>();
        File[] filesArray = folder.listFiles();

        if (filesArray == null) {
            return null;
        }

        for (final File fileEntry : folder.listFiles()) {
            if (fileEntry.isDirectory()) {
                files.addAll(getApkFromFolder(fileEntry));
            } else {
                if (fileEntry.getName().endsWith(".apk")) {
                    files.add(fileEntry);
                }
            }
        }

        return files;
    }

    /**
     * The function return all apk files from
     * predownloaded folder path
     *
     * @return File array of apk
     */
    static ArrayList<File> getApkFromRepository() {
        return getApkFromFolder(new File(PREDOWNLOADED_APPS_FOLDER_PATH));
    }
}
