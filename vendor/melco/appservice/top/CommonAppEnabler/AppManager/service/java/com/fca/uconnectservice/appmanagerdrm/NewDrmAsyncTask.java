/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.appmanagerdrm;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

import com.fca.uconnect.appmanager.AppManager;
import com.fca.uconnectservice.AppManagerService;
import com.fca.uconnectservice.Utils;
import com.fca.uconnectservice.launcher.Launcher;
import com.fca.uconnectservice.log.AppManagerDrmLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Messenger;

/**
 * DRM data updating
 */
public final class NewDrmAsyncTask extends AsyncTask<Void, Void, Answer> {

    private final String DRM_JAR_FILE_NAME = "drm.jar";

    private final int mRequestCode;
    private final Messenger mCallback;
    private final Uri mNewDRMUri;
    private final Context mContext;

    public NewDrmAsyncTask(int requestCode, Messenger callback, Uri uri) {
        mRequestCode = requestCode;
        mCallback = callback;
        mNewDRMUri = uri;
        mContext = AppManagerService.getContext();
    }

    @Override
    protected Answer doInBackground(Void... voids) {
        MLog.i(AppManagerDrmLog.FUNC_ID,
                AppManagerDrmLog.LOG_ID_DRM_NEW_INTENT, mRequestCode);
        if (mNewDRMUri == null) {
            MLog.w(AppManagerDrmLog.FUNC_ID,
                    AppManagerDrmLog.LOG_ID_DRM_NEW_BAD_ARG);
            return new Answer(AppManager.RESULT_NOK,
                    AppManager.ERROR_NO_DRM);
        }

        int errno = AppManager.ERROR_NONE;
        try {
            // Copy JAR
            try (InputStream in = mContext.getContentResolver().openInputStream(mNewDRMUri);
                FileOutputStream out = mContext.openFileOutput(DRM_JAR_FILE_NAME, Context.MODE_PRIVATE)) {
                int n;
                byte[] buffer = new byte[16384];
                while ((n = in.read(buffer)) >= 0) {
                    out.write(buffer, 0, n);
                }
            } catch (Throwable e) {
                MLog.w(AppManagerDrmLog.FUNC_ID,
                        AppManagerDrmLog.LOG_ID_DRM_NEW_COPY_FAILED);
                return new Answer(AppManager.RESULT_NOK,
                        AppManager.ERROR_NO_DRM);
            }

            errno = new AppManagerDRM(mContext).
                    processNewDRMProperties(mContext.getFileStreamPath(DRM_JAR_FILE_NAME));
        } finally {
            final File DRMJarFile = mContext.getFileStreamPath(DRM_JAR_FILE_NAME);
            if (DRMJarFile.exists() && !DRMJarFile.delete()) {
                MLog.w(AppManagerDrmLog.FUNC_ID, AppManagerDrmLog.LOG_ID_DRM_NEW_JAR_NOT_DELETED);
            }
        }

        if (AppManager.ERROR_NONE == errno) {
            new Launcher().launchDelayedApps();
        }
        return new Answer(AppManager.ERROR_NONE == errno ?
                AppManager.RESULT_OK : AppManager.RESULT_NOK, errno);
    }

    @Override
    protected void onPostExecute(Answer result) {
        MLog.i(AppManagerDrmLog.FUNC_ID,
                AppManagerDrmLog.LOG_ID_DRM_NEW_ANSWER);
        /// NOTE: send answer from main thread with looper
        if (result != null && mCallback != null) {
            if (result.getData() != null) {
                Bundle data = new Bundle();
                data.putString(Intent.EXTRA_TEXT, result.getData());
                Utils.sendMessage(mCallback, data, mRequestCode,
                        result.getResult(), result.getErrorCode(), Utils.CREATE_HANDLER);
            } else {
                Utils.sendMessage(mCallback, null, mRequestCode,
                        result.getResult(), result.getErrorCode(), Utils.CREATE_HANDLER);
            }
        }
    }
}
