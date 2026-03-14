/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.appmanagerinstaller;

import static com.fca.uconnectservice.log.LogUtil.installerStateToString;
import static com.fca.uconnectservice.log.LogUtil.installerStatusToString;

import com.fca.uconnect.appmanager.AppManager;
import com.fca.uconnectservice.Utils;
import com.fca.uconnectservice.log.AppManagerInstallerLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import android.annotation.NonNull;
import android.content.pm.PackageInstaller;
import android.os.Bundle;
import android.os.Messenger;
import android.util.SparseArray;

/**
 * The add-on for AppManagerInstaller
 * <p>
 * AnsweringMachine communicate with client of AppManager as callback. The class
 * uses android.os.Messenger from received intent for answering.
 */
public final class AnsweringMachine {

    /**
     * Callback object from intent
     */
    private final Messenger mClientCallback;

    /**
     * Code is got from received intent
     */
    private final int mRequestCode;

    /**
     * Count of apk which is needed to install
     */
    private final int mApkCount;

    /**
     * Current index of apk which is being installed now
     */
    private int mCurrentApkIndex;

    /**
     * The progress of action.<p>
     * [0] indicates the overall progress, [1] indicates
     * the current package installing progress
     */
    private float[] mCurrentProgress = {0.0f, 0.0f};

    /**
     * The Map as SessionId and PackageName of installed aplication
     */
    private SparseArray<String> mSessions = new SparseArray<>();

    public AnsweringMachine (@NonNull Messenger clientCallback, int requestCode, int apkCount) {
        mClientCallback = clientCallback;
        mRequestCode = requestCode;
        mApkCount = apkCount;
        mCurrentApkIndex = 0;
    }

    /**
     * Add session of PackageInstaller to track progress
     * @param sessionId of PackageInstaller
     * @param packageName of apk which is being installed on this sessionId
     */
    public void addSession (int sessionId, String packageName) {
        mSessions.append(sessionId, packageName);
        MLog.i(AppManagerInstallerLog.FUNC_ID,
                AppManagerInstallerLog.LOG_ID_SESSION_ADDED, sessionId);
    }

    /**
     * Construct message to client of AppManager about session progress.<p>
     * Use this message only when installation is complete
     * @param sessionId completed session of PackageInstaller
     * @param state of session. It maybe:
     * {@link com.fca.uconnect.appmanager.AppManager#STATE_INSTALL_FINISHED},
     * {@link com.fca.uconnect.appmanager.AppManager#STATE_INSTALL_FAILED},
     * {@link com.fca.uconnect.appmanager.AppManager#STATE_UNINSTALL_FINISHED} or
     * {@link com.fca.uconnect.appmanager.AppManager#STATE_UNINSTALL_FAILED}
     * @param result result of session
     * error code if any during install/uninstall
     * the result codes maybe:
     * {@link android.content.pm.PackageInstaller#STATUS_SUCCESS} (0)
     * {@link android.content.pm.PackageInstaller#STATUS_FAILURE} (1)
     * {@link android.content.pm.PackageInstaller#STATUS_FAILURE_BLOCKED} (2)
     * {@link android.content.pm.PackageInstaller#STATUS_FAILURE_ABORTED} (3)
     * {@link android.content.pm.PackageInstaller#STATUS_FAILURE_INVALID} (4)
     * {@link android.content.pm.PackageInstaller#STATUS_FAILURE_CONFLICT} (5)
     * {@link android.content.pm.PackageInstaller#STATUS_FAILURE_STORAGE} (6)
     * {@link android.content.pm.PackageInstaller#STATUS_FAILURE_INCOMPATIBLE} (7)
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
     * {@link com.fca.uconnect.appmanager.AppManager#ERROR_INSTALL_CONDITION}
     * {@link com.fca.uconnect.appmanager.AppManager#ERROR_INTENT_FAILURE}
     */
    public void onSessionComplete(int sessionId, int state, int result) {
        mCurrentApkIndex++;
        switch (result){
            case PackageInstaller.STATUS_SUCCESS:
                MLog.i(AppManagerInstallerLog.FUNC_ID,
                        AppManagerInstallerLog.LOG_ID_SESSION_SUCCESS, sessionId);
                sendMessage(sessionId, 1.0f, state, AppManager.RESULT_OK, result);
                break;
            case PackageInstaller.STATUS_FAILURE:
            case PackageInstaller.STATUS_FAILURE_BLOCKED:
            case PackageInstaller.STATUS_FAILURE_ABORTED:
            case PackageInstaller.STATUS_FAILURE_INVALID:
            case PackageInstaller.STATUS_FAILURE_CONFLICT:
            case PackageInstaller.STATUS_FAILURE_STORAGE:
            case PackageInstaller.STATUS_FAILURE_INCOMPATIBLE:
            case AppManager.ERROR_NO_APPS_LISTED:
            case AppManager.ERROR_SIGNATURE:
            case AppManager.ERROR_NO_DRM:
            case AppManager.ERROR_DRM_GRANTLIST:
            case AppManager.ERROR_DRM_EXPIRY:
            case AppManager.ERROR_VEH_NOT_REGISTERED:
            case AppManager.ERROR_NO_ACTIVE_SUBSCRIPTION:
            case AppManager.ERROR_PARSE_FILE:
            case AppManager.ERROR_APK_NOT_FOUND:
            case AppManager.ERROR_APK_NOT_SIGNED:
            case AppManager.ERROR_FILESIZE:
            case AppManager.ERROR_IO:
            case AppManager.ERROR_INSTALL_CONDITION:
            case AppManager.ERROR_INTENT_FAILURE:
                MLog.i(AppManagerInstallerLog.FUNC_ID,
                        AppManagerInstallerLog.LOG_ID_SESSION_UNSUCCESS,
                        sessionId, installerStatusToString(result));
                sendMessage(sessionId, 1.0f, state, AppManager.RESULT_NOK, result);
                break;
            default:
                MLog.i(AppManagerInstallerLog.FUNC_ID,
                        AppManagerInstallerLog.LOG_ID_SESSION_UNSUCCESS,
                        sessionId, installerStatusToString(result));
                sendMessage(sessionId, 1.0f, AppManager.STATE_UNKNOWN, AppManager.RESULT_UNKNOWN, result);
        }
    }

    /**
     * Send client of AppManager message with progress of session
     * @param sessionId current session
     * @param progress progress of operation. Maybe from 0.0 to 1.0
     */
    public void onProgressChanged(int sessionId, int state, double progress) {
        MLog.i(AppManagerInstallerLog.FUNC_ID, AppManagerInstallerLog.LOG_ID_SESSION_PROGRESS,
                sessionId, (float)progress, installerStateToString(state));

                sendMessage(sessionId, (float)progress, state, AppManager.RESULT_OK,
                AppManager.ERROR_NONE);
    }

    /**
     * Form a message and send it to client through {@link #mClientCallback}
     * @param sessionId current session
     * @param progress of operation. Send 1.0 if it comlete
     * @param status of operation. Status maybe:
     * {@link com.fca.uconnect.appmanager.AppManager#STATE_INSTALL_STARTED},
     * {@link com.fca.uconnect.appmanager.AppManager#STATE_INSTALL_FINISHED},
     * {@link com.fca.uconnect.appmanager.AppManager#STATE_INSTALL_FAILED},
     * {@link com.fca.uconnect.appmanager.AppManager#STATE_UNINSTALL_STARTED},
     * {@link com.fca.uconnect.appmanager.AppManager#STATE_UNINSTALL_FINISHED},
     * {@link com.fca.uconnect.appmanager.AppManager#STATE_UNINSTALL_FAILED} or
     * {@link com.fca.uconnect.appmanager.AppManager#STATE_UNKNOWN}
     * @param result of operation. Result maybe:
     * {@link com.fca.uconnect.appmanager.AppManager#RESULT_OK},
     * {@link com.fca.uconnect.appmanager.AppManager#RESULT_NOK},
     * {@link com.fca.uconnect.appmanager.AppManager#RESULT_UNKNOWN},
     * @param errorCode of operation. Send 0 if it is absent
     */
    private void sendMessage(int sessionId, float progress, int status, int result, int errorCode) {
        Bundle bundle = new Bundle();
        if (mApkCount == 0) {
            mCurrentProgress[0] = 0;
        } else {
            double currectProgress = (double)mCurrentApkIndex
                    / (double)mApkCount;
            mCurrentProgress[0] = (float)currectProgress;
        }
        mCurrentProgress[1] = progress;

        bundle.putInt(AppManager.EXTRA_STATE, status);
        bundle.putFloatArray(AppManager.EXTRA_PROGRESS,
                mCurrentProgress);
        bundle.putString(AppManager.EXTRA_PACKAGE_NAME,
                mSessions.get(sessionId));

        Utils.sendMessage(mClientCallback, bundle, mRequestCode,
                result, errorCode, Utils.CREATE_MESSAGE);
    }
}
