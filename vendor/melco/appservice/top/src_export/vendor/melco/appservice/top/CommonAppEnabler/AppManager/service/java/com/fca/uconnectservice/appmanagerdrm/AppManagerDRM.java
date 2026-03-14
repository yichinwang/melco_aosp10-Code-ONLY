/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.appmanagerdrm;

import static com.fca.uconnectservice.log.Const.DELIMITER_ARROW_RIGHT;
import static com.fca.uconnectservice.log.Const.DELIMITER_NOT_EQUAL;

import android.content.Context;

import com.fca.uconnect.appmanager.AppManager;
import com.fca.uconnectservice.AppManagerSAM;
import com.fca.uconnectservice.FcaSecureTime;
import com.fca.uconnectservice.Utils;
import com.fca.uconnectservice.certprovider.AppManagerCertVerifier;
import com.fca.uconnectservice.log.AppManagerDrmLog;
import com.fca.uconnectservice.log.Const;
import com.fca.uconnectservice.packagemanagerapi.PackageManagerApi;
import com.fca.uconnectservice.saver.RestoreApplicationSaver;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.jar.JarFile;
import java.util.LinkedHashSet;

/**
 * DRM
 */
public final class AppManagerDRM {
    protected static final String DRM_FILE_NAME = "drm.properties";
    private final String DRM_TMP_FILE_NAME = "drm.properties.tmp";
    private final String DRM_BACKUP_FILE_NAME = "drm.backup";

    private final String DEFAULT_DRM_JAR_FILE_NAME = "/vendor/app_package/drm.jar";

    private final String DRM_REGISTRATION_STAGE_NOT_REGISTERED = "NOT_REGISTERED";
    private final String DRM_REGISTRATION_STAGE_BASIC_STAGE_1 = "BASIC_STAGE_1";
    private final String DRM_REGISTRATION_STAGE_FULL_STAGE_2 = "FULL_STAGE_2";
    private final String DRM_REGISTRATION_STAGE_COMPLETED_STAGE_3 = "COMPLETED_STAGE_3";
    private final Context mContext;
    private static DRMProperties sDrmProperties = null;

    /**
     * Constructor
     *
     * @param context Service context
     */
    public AppManagerDRM(Context context) {
        mContext = context;
    }

    /**
     * Get DRMProperties
     *
     * @return DRMProperties or null
     */
    public synchronized DRMProperties getDRMProperties() {
        if (sDrmProperties == null) {
            //restore from local drm.properties
            if (!getDRMPropertiesFromFile(DRM_FILE_NAME)) {
                //restore from backup drm
                if (!getDRMPropertiesFromFile(DRM_BACKUP_FILE_NAME)) {
                    //restore from drm.jar
                    MLog.i(AppManagerDrmLog.FUNC_ID,
                            AppManagerDrmLog.LOG_ID_DRM_RESTORE_DRMPROPERTIES_JAR);
                    deleteDRMProperties();
                    recoveryDefaultDRMProperties();
                } else {
                    copyFile(DRM_BACKUP_FILE_NAME, DRM_FILE_NAME);
                }
            }
        }
        return sDrmProperties;
    }

    private boolean getDRMPropertiesFromFile(String fileName) {
        boolean result = false;
        int countLocalRead = 0;
        DRMProperties props = null;
        while (props == null && countLocalRead < 3) {
            String rawDrmProperties = getDRMPropertiesRaw(fileName);
            String rawDrmHash = Utils.getStringHash(rawDrmProperties);
            String savedDrmHash = new RestoreApplicationSaver(mContext).loadDrmPropertiesHash();
            if (rawDrmHash.equals(savedDrmHash)) {
                //NOTE: use different DDR buffer for each trying
                props = DRMProperties.create(rawDrmProperties);
            } else {
                MLog.w(AppManagerDrmLog.FUNC_ID,
                        AppManagerDrmLog.LOG_ID_DRM_PROPS_HASH_MISMATCH,
                        rawDrmHash + DELIMITER_NOT_EQUAL + savedDrmHash);
            }
            if (props != null) {
                sDrmProperties = props;
                result = true;
            }
            countLocalRead++;
        }

        MLog.i(AppManagerDrmLog.FUNC_ID,
                AppManagerDrmLog.LOG_ID_DRM_RESTORE_DRMPROPERTIES, result ? 1 : 0, fileName);
        return result;
    }

    public void cleanDrmProps() {
        sDrmProperties = null;
    }

    public static final int LAUNCH_APPLICATION = 1;
    public static final int NOT_LAUNCH_APPLICATION = 2;
    public static final int DRM_NO_RECORDS = 3;

    public int isAppAutoStart(String packageName) {
        // Check if DRM properties exists
        DRMProperties props = getDRMProperties();
        if (props != null) {
            DRMProperties.GrantInfo info = props.appsDRMGrantInfo(packageName);
            if (info != null) {
                // check if 2-nd bit of appLauncherMask is 1
                if ((info.appLauncherMask & (1L << 2)) != 0) {
                    return LAUNCH_APPLICATION;
                }
                else {
                    return NOT_LAUNCH_APPLICATION;
                }
            }
        }
        return DRM_NO_RECORDS;
    }

    /**
     * Get appStartSequence of packages
     *
     * @return LinkedHashSet of packages ordered by launching position
     */
    public LinkedHashSet<String> getAppStartSequence() {
        LinkedHashSet<String> appStartSequence = new LinkedHashSet<String>();
        DRMProperties props = getDRMProperties();
        if (props != null) {
            appStartSequence = props.launchingSequence();
        }
        return appStartSequence;
    }

    /**
     * Check private storage for file drm.properties
     *
     * @return true if DRM file pressent in internal storage
     */
    public boolean isDRMPropertiesExist() {
        final File DRMFile = mContext.getFileStreamPath(DRM_FILE_NAME);
        return DRMFile.exists();
    }

    /**
     * Delete file drm.properties from private storage
     */
    public void deleteDRMProperties() {
        final File DRMFile = mContext.getFileStreamPath(DRM_FILE_NAME);
        final File DRMBackUpFile = mContext.getFileStreamPath(DRM_BACKUP_FILE_NAME);
        if (DRMFile.exists()) {
            DRMFile.delete();
            DRMProperties.clearStartSequence();
            cleanDrmProps();
        }
        if (DRMBackUpFile.exists()) {
            DRMBackUpFile.delete();
        }
        MLog.i(AppManagerDrmLog.FUNC_ID, AppManagerDrmLog.LOG_ID_DRM_DELETE_DRMFILE);
    }

    /**
     * Recovery DRM properties from Pre-download partition
     *
     * @return true if success recovered DRM properties
     */
    public boolean recoveryDefaultDRMProperties() {
        MLog.i(AppManagerDrmLog.FUNC_ID, AppManagerDrmLog.LOG_ID_DRM_RECOVERY_DEFAULT_DRMFILE);
        return (AppManager.ERROR_NONE == processNewDRMProperties(new File(DEFAULT_DRM_JAR_FILE_NAME)));
    }

    /**
     * Process new DRM (JAR) file
     *
     * @param DRMJarFile DRM properties(JAR) file.
     * @return AppManager.ERROR_NONE if success, or other if failed.
     */
    public int processNewDRMProperties(File DRMJarFile) {
        // Check if DRM properties(JAR) exists
        cleanDrmProps();
        if (!DRMJarFile.exists()) {
            MLog.w(AppManagerDrmLog.FUNC_ID,
                    AppManagerDrmLog.LOG_ID_DRM_PROCESS_NEW_DRMFILE_NOT_FOUND);
            return AppManager.ERROR_NO_DRM;
        }

        AppManagerCertVerifier certVerifier = new AppManagerCertVerifier();
        final boolean samStatus = AppManagerSAM.getInstance().getSamState();

        //check certificate of drm only if SAM is disabled
        if (!samStatus) {
            if (!certVerifier.isCertificateValid(DRMJarFile)) {
                MLog.w(AppManagerDrmLog.FUNC_ID,
                        AppManagerDrmLog.LOG_ID_DRM_PROCESS_NEW_DRMFILE_NOT_SIGNED);
                return AppManager.ERROR_SIGNATURE;
            }
        }

        // Extract DRM properties from JAR

        try (JarFile DRMJar = new JarFile(DRMJarFile, false)) {
            try (InputStream in = DRMJar.getInputStream(DRMJar.getJarEntry(DRM_FILE_NAME));
                 FileOutputStream out = mContext.openFileOutput(DRM_TMP_FILE_NAME, Context.MODE_PRIVATE)) {
                int n;
                byte[] buffer = new byte[16384];
                while ((n = in.read(buffer)) >= 0) {
                    out.write(buffer, 0, n);
                }
            } catch (Throwable e) {
                MLog.w(AppManagerDrmLog.FUNC_ID,
                        AppManagerDrmLog.LOG_ID_DRM_PROCESS_NEW_DRMFILE_ERROR);
                return AppManager.ERROR_NO_DRM;
            }

            final File DRMTmpFile = mContext.getFileStreamPath(DRM_TMP_FILE_NAME);
            String drmPropertiesRaw = Utils.getFileContentRaw(DRMTmpFile);
            DRMProperties props = DRMProperties.create(drmPropertiesRaw);
            if (props == null) {
                MLog.w(AppManagerDrmLog.FUNC_ID,
                        AppManagerDrmLog.LOG_ID_DRM_PROCESS_NEW_DRMFILE_NULL);
                return AppManager.ERROR_PARSE_FILE;
            }

            final File DRMFile = mContext.getFileStreamPath(DRM_FILE_NAME);
            String drmPropsHash = Utils.getStringHash(drmPropertiesRaw);
            MLog.i(AppManagerDrmLog.FUNC_ID,
                    AppManagerDrmLog.LOG_ID_DRM_PROPS_HASH_SAVED, drmPropsHash);
            if (DRMTmpFile.renameTo(DRMFile)) {
                //save drm.properties hash
                new RestoreApplicationSaver(mContext).
                        saveDrmPropertiesHash(drmPropsHash);
                if (!copyFile(DRM_FILE_NAME, DRM_BACKUP_FILE_NAME)) {
                    MLog.w(AppManagerDrmLog.FUNC_ID,
                            AppManagerDrmLog.LOG_ID_DRM_BACKUP_CREATE_ERROR);
                }
            } else {
                MLog.w(AppManagerDrmLog.FUNC_ID,
                        AppManagerDrmLog.LOG_ID_DRM_NOT_SAVED);
            }
            sDrmProperties = getDRMProperties();
        } catch (Throwable e) {
            MLog.w(AppManagerDrmLog.FUNC_ID,
                    AppManagerDrmLog.LOG_ID_DRM_PROCESS_NEW_DRMFILE_ERROR);
            return AppManager.ERROR_NO_DRM;
        } finally {
            final File DRMTmpFile = mContext.getFileStreamPath(DRM_TMP_FILE_NAME);
            if (DRMTmpFile.exists() && !DRMTmpFile.delete()) {
                MLog.w(AppManagerDrmLog.FUNC_ID, AppManagerDrmLog.LOG_ID_DRM_TEMP_FILE_NOT_DELETED);
            }
        }

        return AppManager.ERROR_NONE;
    }

    private boolean copyFile(String filePathFrom, String filePathTo){
        boolean result = false;
        try (FileInputStream in = mContext.openFileInput(filePathFrom);
                FileOutputStream out = mContext.openFileOutput(filePathTo, Context.MODE_PRIVATE)) {
            int n;
            byte[] buffer = new byte[16384];
            while ((n = in.read(buffer)) >= 0) {
                out.write(buffer, 0, n);
            }
            result = true;
            MLog.i(AppManagerDrmLog.FUNC_ID,
                    AppManagerDrmLog.LOG_ID_DRM_FILE_COPIED,
                    filePathFrom + DELIMITER_ARROW_RIGHT + filePathTo);
        } catch (Throwable e) {
            MLog.w(AppManagerDrmLog.FUNC_ID,
                    AppManagerDrmLog.LOG_ID_DRM_FILE_COPY_PROCESS_FAILED,
                    filePathFrom + DELIMITER_ARROW_RIGHT + filePathTo);
        }
        return result;
    }

    public int checkDRM(String applicationId) {
        if (applicationId == null || applicationId.isEmpty()) {
            MLog.w(AppManagerDrmLog.FUNC_ID,
                    AppManagerDrmLog.LOG_ID_DRM_CHECK_EMPTY_PACKAGE_NAME);
            return AppManager.ERROR_APK_NOT_FOUND;
        }
        MLog.i(AppManagerDrmLog.FUNC_ID,
                AppManagerDrmLog.LOG_ID_DRM_CHECK_DRM, applicationId);

        if (!new PackageManagerApi().isPackageExist(applicationId)) {
            MLog.w(AppManagerDrmLog.FUNC_ID, AppManagerDrmLog.LOG_ID_DRM_CHECK_DRM_PKG_NOT_FOUND,
                    applicationId);

            /// NOTE: Package not installed
            /// TODO: AppManager.ERROR_PACKAGE_NOT_FOUND not found in interface
            return AppManager.ERROR_APK_NOT_FOUND;
        }

        // Check if DRM properties exists
        DRMProperties props = getDRMProperties();
        if (props == null) {
            MLog.w(AppManagerDrmLog.FUNC_ID,
                    AppManagerDrmLog.LOG_ID_DRM_CHECK_DRM_NOT_FOUND);
            return AppManager.ERROR_NO_DRM;
        }


        // Check if the Package is listed (EXTRA_PACKAGE_NAME)
        DRMProperties.GrantInfo info = props.appsDRMGrantInfo(applicationId);
        if (info == null) {
            MLog.w(AppManagerDrmLog.FUNC_ID,
                    AppManagerDrmLog.LOG_ID_DRM_CHECK_DRM_NOT_FOUND_IN_GRANDLIST);
            return AppManager.ERROR_DRM_GRANTLIST;
        }

        // Check registrationExempt

        ArrayList<String> registrationExemptAppIdentifier = props.registrationExemptAppIdentifier();
        if (!registrationExemptAppIdentifier.contains(applicationId)) {
            MLog.i(AppManagerDrmLog.FUNC_ID,
                    AppManagerDrmLog.LOG_ID_DRM_REGISTRATION_EXEMPT_NEED_VERIFICATION);

            // Check registration - check DRM stage

            String stage = props.registrationStage();
            switch (stage) {
            case DRM_REGISTRATION_STAGE_NOT_REGISTERED:
                MLog.i(AppManagerDrmLog.FUNC_ID,
                        AppManagerDrmLog.LOG_ID_DRM_REGISTRATION_STAGE_NOT_REGISTERED);
                return AppManager.ERROR_VEH_NOT_REGISTERED;
            case DRM_REGISTRATION_STAGE_BASIC_STAGE_1:
                MLog.i(AppManagerDrmLog.FUNC_ID,
                        AppManagerDrmLog.LOG_ID_DRM_REGISTRATION_STAGE_BASIC_STAGE_1);
                return AppManager.ERROR_VEH_NOT_REGISTERED;
            case DRM_REGISTRATION_STAGE_FULL_STAGE_2:
                MLog.i(AppManagerDrmLog.FUNC_ID,
                        AppManagerDrmLog.LOG_ID_DRM_REGISTRATION_STAGE_FULL_STAGE_2);
                return AppManager.ERROR_NO_ACTIVE_SUBSCRIPTION;
            case DRM_REGISTRATION_STAGE_COMPLETED_STAGE_3:
                MLog.i(AppManagerDrmLog.FUNC_ID,
                        AppManagerDrmLog.LOG_ID_DRM_REGISTRATION_STAGE_COMPLETED_STAGE_3);
                break;
            default:
                MLog.w(AppManagerDrmLog.FUNC_ID,
                        AppManagerDrmLog.LOG_ID_DRM_REGISTRATION_STAGE_INVALID_VALUE, stage);
                return AppManager.ERROR_PARSE_FILE;
            }
        } else {
            MLog.i(AppManagerDrmLog.FUNC_ID,
                    AppManagerDrmLog.LOG_ID_DRM_REGISTRATION_EXEMPT_SUCCESS);
        }

        // Get FcaSecureTime
        long secureTime = FcaSecureTime.getTimeMilli();

        // Check expiryTimeSpan
        if (info.expiryTimeSpanBegin != 0 && info.expiryTimeSpanBegin > secureTime) {
            MLog.i(AppManagerDrmLog.FUNC_ID,
                    AppManagerDrmLog.LOG_ID_DRM_CHECK_DRM_EXPIRY);
            return AppManager.ERROR_DRM_EXPIRY;
        }
        if (info.expiryTimeSpanEnd != 0 && info.expiryTimeSpanEnd <= secureTime) {
            MLog.i(AppManagerDrmLog.FUNC_ID,
                    AppManagerDrmLog.LOG_ID_DRM_CHECK_DRM_EXPIRY);
            return AppManager.ERROR_DRM_EXPIRY;
        }

        // Check expiryTs
        if (info.expiryTS != 0 && info.expiryTS <= secureTime) {
            MLog.i(AppManagerDrmLog.FUNC_ID,
                    AppManagerDrmLog.LOG_ID_DRM_CHECK_DRM_EXPIRY);
            return AppManager.ERROR_DRM_EXPIRY;
        }

        return AppManager.ERROR_NONE;
    }

    /**
     * Calculate drm.jar hash
     */
    public String getDrmHash() {
        return Utils.getFileHash(DEFAULT_DRM_JAR_FILE_NAME);
    }

    public ArrayList<String> getRstExemptAppList(){
        DRMProperties props = getDRMProperties();
        if (props == null) {
            MLog.w(AppManagerDrmLog.FUNC_ID,
                    AppManagerDrmLog.LOG_ID_DRM_CHECK_DRM_RSTEXEMPT_NOT_FOUND);
            return new ArrayList<String>();
        }
        return props.rstExemptAppIdentifier();
    }

    /**
     * Check if packageName is present in drm.grantList
     *
     * @return AppManager.ERROR_CODE
     */

    public int isPackageListedInDRM(String applicationId) {
        int result = AppManager.ERROR_NONE;

        if (applicationId == null || !new PackageManagerApi().isPackageExist(applicationId)) {
            MLog.i(AppManagerDrmLog.FUNC_ID,
                    AppManagerDrmLog.LOG_ID_DRM_CHECK_DRM_PKG_NOT_FOUND, applicationId);
            result = AppManager.ERROR_APK_NOT_FOUND;
        } else {
            // Check if DRM properties exists
            DRMProperties props = getDRMProperties();
            if (props == null) {
                MLog.w(AppManagerDrmLog.FUNC_ID,
                        AppManagerDrmLog.LOG_ID_DRM_CHECK_DRM_NOT_FOUND);
                result = AppManager.ERROR_NO_DRM;
            } else {
                // Check if the Package is listed
                DRMProperties.GrantInfo info = props.appsDRMGrantInfo(applicationId);
                if (info == null) {
                    result = AppManager.ERROR_DRM_GRANTLIST;
                }
            }
        }

        return result;
    }

    /**
     * Get drm.properties content from private storage
     *
     * @return drm.properties content or null
     */
    public String getDRMPropertiesRaw(String fileName) {
        MLog.i(AppManagerDrmLog.FUNC_ID,
                AppManagerDrmLog.LOG_ID_DRM_GET_RAW, fileName);
        final File DRMFile = mContext.getFileStreamPath(fileName);

        return Utils.getFileContentRaw(DRMFile);
    }
}
