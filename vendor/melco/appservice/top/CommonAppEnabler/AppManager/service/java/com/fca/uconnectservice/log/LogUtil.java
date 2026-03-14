/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.log;

import static android.content.pm.PackageInstaller.STATUS_FAILURE;
import static android.content.pm.PackageInstaller.STATUS_FAILURE_ABORTED;
import static android.content.pm.PackageInstaller.STATUS_FAILURE_BLOCKED;
import static android.content.pm.PackageInstaller.STATUS_FAILURE_CONFLICT;
import static android.content.pm.PackageInstaller.STATUS_FAILURE_INCOMPATIBLE;
import static android.content.pm.PackageInstaller.STATUS_FAILURE_INVALID;
import static android.content.pm.PackageInstaller.STATUS_FAILURE_STORAGE;
import static android.content.pm.PackageInstaller.STATUS_PENDING_USER_ACTION;
import static android.content.pm.PackageInstaller.STATUS_SUCCESS;

import static com.fca.uconnect.appmanager.AppManager.STATE_INSTALL_FAILED;
import static com.fca.uconnect.appmanager.AppManager.STATE_INSTALL_FINISHED;
import static com.fca.uconnect.appmanager.AppManager.STATE_INSTALL_STARTED;
import static com.fca.uconnect.appmanager.AppManager.STATE_UNINSTALL_FAILED;
import static com.fca.uconnect.appmanager.AppManager.STATE_UNINSTALL_FINISHED;
import static com.fca.uconnect.appmanager.AppManager.STATE_UNINSTALL_STARTED;
import static com.fca.uconnect.appmanager.AppManager.STATE_UNKNOWN;
import static com.fca.uconnectservice.log.AppManagerInstallerLog.LOG_ID_IC_FAILED_LID_128;
import static com.fca.uconnectservice.log.AppManagerInstallerLog.LOG_ID_IC_FAILED_LID_256;
import static com.fca.uconnectservice.log.AppManagerInstallerLog.LOG_ID_IC_FAILED_LID_32;
import static com.fca.uconnectservice.log.AppManagerInstallerLog.LOG_ID_IC_FAILED_LID_512;
import static com.fca.uconnectservice.log.AppManagerInstallerLog.LOG_ID_IC_FAILED_LID_64;
import static com.fca.uconnectservice.log.Const.DELIMITER_COLON;
import static com.fca.uconnectservice.log.Const.TAG_SIZE_128_CHARS;
import static com.fca.uconnectservice.log.Const.TAG_SIZE_256_CHARS;
import static com.fca.uconnectservice.log.Const.TAG_SIZE_32_CHARS;
import static com.fca.uconnectservice.log.Const.TAG_SIZE_64_CHARS;

import android.annotation.NonNull;
import android.annotation.Nullable;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.util.Objects;
import java.util.Set;

public class LogUtil {

    /**
     * Converts given int value to the corresponding constant name from the following list:
     * <p>
     * {@link android.content.pm.PackageInstaller#STATUS_PENDING_USER_ACTION}
     * {@link android.content.pm.PackageInstaller#STATUS_SUCCESS}
     * {@link android.content.pm.PackageInstaller#STATUS_FAILURE}
     * {@link android.content.pm.PackageInstaller#STATUS_FAILURE_BLOCKED}
     * {@link android.content.pm.PackageInstaller#STATUS_FAILURE_ABORTED}
     * {@link android.content.pm.PackageInstaller#STATUS_FAILURE_INVALID}
     * {@link android.content.pm.PackageInstaller#STATUS_FAILURE_CONFLICT}
     * {@link android.content.pm.PackageInstaller#STATUS_FAILURE_STORAGE}
     * {@link android.content.pm.PackageInstaller#STATUS_FAILURE_INCOMPATIBLE}
     * {@link com.fca.uconnect.appmanager.AppManager#ERROR_NO_APPS_LISTED}
     * {@link com.fca.uconnect.appmanager.AppManager#ERROR_SIGNATURE}
     * {@link com.fca.uconnect.appmanager.AppManager#ERROR_NO_DRM}
     * {@link com.fca.uconnect.appmanager.AppManager#ERROR_DRM_GRANTLIST}
     * {@link com.fca.uconnect.appmanager.AppManager#ERROR_DRM_EXPIRY}
     * {@link com.fca.uconnect.appmanager.AppManager#ERROR_VEH_NOT_REGISTERED}
     * {@link com.fca.uconnect.appmanager.AppManager#ERROR_NO_ACTIVE_SUBSCRIPTION}
     * {@link com.fca.uconnect.appmanager.AppManager#ERROR_PARSE_FILE}
     * {@link com.fca.uconnect.appmanager.AppManager#ERROR_APK_NOT_FOUND}
     * {@link com.fca.uconnect.appmanager.AppManager#ERROR_APK_NOT_SIGNED}
     * {@link com.fca.uconnect.appmanager.AppManager#ERROR_FILESIZE}
     * {@link com.fca.uconnect.appmanager.AppManager#ERROR_IO}
     * {@link com.fca.uconnect.appmanager.AppManager#ERROR_INTENT_FAILURE}
     * {@link com.fca.uconnect.appmanager.AppManager#ERROR_INSTALL_CONDITION}
     * <p>
     * If the given value does not correspond to any one from the list above,
     * the result of the following call is returned: Integer.toString(intValue).
     * @param intValue Value to be converted.
     * @return Constant name that corresponds to the given value or Integer.toString(intValue).
     */
    @NonNull
    public static String installerStatusToString(int intValue) {
        String result;
        switch (intValue) {
            case STATUS_PENDING_USER_ACTION:
                result = "STATUS_PENDING_USER_ACTION";
                break;
            case STATUS_SUCCESS:
                result = "STATUS_SUCCESS";
                break;
            case STATUS_FAILURE:
                result = "STATUS_FAILURE";
                break;
            case STATUS_FAILURE_BLOCKED:
                result = "STATUS_FAILURE_BLOCKED";
                break;
            case STATUS_FAILURE_ABORTED:
                result = "STATUS_FAILURE_ABORTED";
                break;
            case STATUS_FAILURE_INVALID:
                result = "STATUS_FAILURE_INVALID";
                break;
            case STATUS_FAILURE_CONFLICT:
                result = "STATUS_FAILURE_CONFLICT";
                break;
            case STATUS_FAILURE_STORAGE:
                result = "STATUS_FAILURE_STORAGE";
                break;
            case STATUS_FAILURE_INCOMPATIBLE:
                result = "STATUS_FAILURE_INCOMPATIBLE";
                break;
            case com.fca.uconnect.appmanager.AppManager.ERROR_NO_APPS_LISTED:
                result = "ERROR_NO_APPS_LISTED";
                break;
            case com.fca.uconnect.appmanager.AppManager.ERROR_SIGNATURE:
                result = "ERROR_SIGNATURE";
                break;
            case com.fca.uconnect.appmanager.AppManager.ERROR_NO_DRM:
                result = "ERROR_NO_DRM";
                break;
            case com.fca.uconnect.appmanager.AppManager.ERROR_DRM_GRANTLIST:
                result = "ERROR_DRM_GRANTLIST";
                break;
            case com.fca.uconnect.appmanager.AppManager.ERROR_DRM_EXPIRY:
                result = "ERROR_DRM_EXPIRY";
                break;
            case com.fca.uconnect.appmanager.AppManager.ERROR_VEH_NOT_REGISTERED:
                result = "ERROR_VEH_NOT_REGISTERED";
                break;
            case com.fca.uconnect.appmanager.AppManager.ERROR_NO_ACTIVE_SUBSCRIPTION:
                result = "ERROR_NO_ACTIVE_SUBSCRIPTION";
                break;
            case com.fca.uconnect.appmanager.AppManager.ERROR_PARSE_FILE:
                result = "ERROR_PARSE_FILE";
                break;
            case com.fca.uconnect.appmanager.AppManager.ERROR_APK_NOT_FOUND:
                result = "ERROR_APK_NOT_FOUND";
                break;
            case com.fca.uconnect.appmanager.AppManager.ERROR_APK_NOT_SIGNED:
                result = "ERROR_APK_NOT_SIGNED";
                break;
            case com.fca.uconnect.appmanager.AppManager.ERROR_FILESIZE:
                result = "ERROR_FILESIZE";
                break;
            case com.fca.uconnect.appmanager.AppManager.ERROR_IO:
                result = "ERROR_IO";
                break;
            case com.fca.uconnect.appmanager.AppManager.ERROR_INTENT_FAILURE:
                result = "ERROR_INTENT_FAILURE";
                break;
            case com.fca.uconnect.appmanager.AppManager.ERROR_INSTALL_CONDITION:
                result = "ERROR_INSTALL_CONDITION";
                break;
            default:
                result = Integer.toString(intValue);
        }
        return result;

    }

    /**
     * Converts given int value to the corresponding constant name from the following list:
     * {@link com.fca.uconnect.appmanager.AppManager#STATE_UNKNOWN}
     * {@link com.fca.uconnect.appmanager.AppManager#STATE_INSTALL_STARTED}
     * {@link com.fca.uconnect.appmanager.AppManager#STATE_INSTALL_FINISHED}
     * {@link com.fca.uconnect.appmanager.AppManager#STATE_INSTALL_FAILED}
     * {@link com.fca.uconnect.appmanager.AppManager#STATE_UNINSTALL_STARTED}
     * {@link com.fca.uconnect.appmanager.AppManager#STATE_UNINSTALL_FINISHED}
     * {@link com.fca.uconnect.appmanager.AppManager#STATE_UNINSTALL_FAILED}
     * @param intValue Value to be converted.
     * @return Constant name that corresponds to the given value or Integer.toString(intValue).
     */
    @NonNull
    public static String installerStateToString(int intValue) {
        String result;

        switch (intValue) {
            case STATE_UNKNOWN:
                result = "STATE_UNKNOWN";
                break;
            case STATE_INSTALL_STARTED:
                result = "STATE_INSTALL_STARTED";
                break;
            case STATE_INSTALL_FINISHED:
                result = "STATE_INSTALL_FINISHED";
                break;
            case STATE_INSTALL_FAILED:
                result = "STATE_INSTALL_FAILED";
                break;
            case STATE_UNINSTALL_STARTED:
                result = "STATE_UNINSTALL_STARTED";
                break;
            case STATE_UNINSTALL_FINISHED:
                result = "STATE_UNINSTALL_FINISHED";
                break;
            case STATE_UNINSTALL_FAILED:
                result = "STATE_UNINSTALL_FAILED";
                break;
            default:
                result = Integer.toString(intValue);
        }

        return result;
    }

    /**
     * Logs information about failed check of the single install condition.<li>
     * Format:
     * <li>for inverted condition: "!:lid_name:actual_lid_value:acceptable_values"
     * <li>for not inverted condition: "lid_name:actual_lid_value:acceptable_values"
     * Log id is choosen based on the size of the string to be logged. See:<li>
     * {@link com.fca.uconnectservice.log.AppManagerInstallerLog#LOG_ID_IC_FAILED_LID_32}
     * {@link com.fca.uconnectservice.log.AppManagerInstallerLog#LOG_ID_IC_FAILED_LID_64}
     * {@link com.fca.uconnectservice.log.AppManagerInstallerLog#LOG_ID_IC_FAILED_LID_128}
     * {@link com.fca.uconnectservice.log.AppManagerInstallerLog#LOG_ID_IC_FAILED_LID_256}
     * {@link com.fca.uconnectservice.log.AppManagerInstallerLog#LOG_ID_IC_FAILED_LID_512}
     * @param name Name of the condition (LID)
     * @param actualValue Current value of the LID in the system.
     * @param acceptableValues Set of acceptable values from the app's manifest.
     * @param isInverted Whether acceptable values are inverted.
     */
    public static void logFailedIcLidCheck(@Nullable String name, @Nullable Number actualValue,
            @Nullable Set<Number> acceptableValues, boolean isInverted) {
        String argument =
                (isInverted ? "!" + DELIMITER_COLON : "") +
                name + DELIMITER_COLON +
                actualValue + DELIMITER_COLON +
                Objects.toString(acceptableValues);

        int logId;
        int argumentLength = argument.length();
        if (argumentLength <= TAG_SIZE_32_CHARS) {
            logId = LOG_ID_IC_FAILED_LID_32;
        } else if (argumentLength <= TAG_SIZE_64_CHARS) {
            logId = LOG_ID_IC_FAILED_LID_64;
        } else if (argumentLength <= TAG_SIZE_128_CHARS) {
            logId = LOG_ID_IC_FAILED_LID_128;
        } else if (argumentLength <= TAG_SIZE_256_CHARS) {
            logId = LOG_ID_IC_FAILED_LID_256;
        } else {
            logId = LOG_ID_IC_FAILED_LID_512;
        }

        MLog.i(AppManagerInstallerLog.FUNC_ID, logId, argument);
    }

    /**
     * Logs long strings by splitting them to chunks. Uses the i log level.
     * @param funcId MLog function ID.
     * @param logId MLog log ID.
     * @param chunkSize Size of a single chunk to print.
     * @param str String to print.
     */
    public static void logLongString(int funcId, int logId, int chunkSize, @NonNull String str) {
        if (chunkSize <= 0) {
            // Avoid StringIndexOutOfBoundsException and inifinite loop
            MLog.w(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_AMCL_LOG_UTIL_INVALID_CHUNK_SIZE,
                    funcId, logId, chunkSize);
        } else {
            for (int start = 0; start < str.length(); start += chunkSize) {
                MLog.i(funcId, logId,
                        str.substring(start, Math.min(str.length(), start + chunkSize)));
            }
        }
    }

}
