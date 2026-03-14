/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.appmanagerdrm;

import com.fca.uconnect.appmanager.AppManager;
import com.fca.uconnectservice.AppManagerService;
import com.fca.uconnectservice.Utils;
import com.fca.uconnectservice.log.AppManagerDrmLog;
import com.fca.uconnectservice.saver.RestoreApplicationSaver;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import android.content.Context;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Messenger;

/**
 * DRM data updating
 */
public final class GetDrmAsyncTask extends AsyncTask<Void, Void, Answer> {

    private final int mRequestCode;
    private final Messenger mCallback;
    private final String mPackageName;
    private final AppManagerDRM mDrm;
    private final Context mContext;

    public GetDrmAsyncTask(int requestCode, Messenger callback, String packageName) {
        mRequestCode = requestCode;
        mCallback = callback;
        mPackageName = packageName;
        mContext = AppManagerService.getContext();
        mDrm = new AppManagerDRM(mContext);
    }

    @Override
    protected Answer doInBackground(Void... voids) {
        MLog.i(AppManagerDrmLog.FUNC_ID,
                AppManagerDrmLog.LOG_ID_DRM_GET_INTENT, mRequestCode);
        // Check if All package request
        if (mPackageName == null) {
            final String DRMPropertiesRaw = mDrm.getDRMPropertiesRaw(
                    AppManagerDRM.DRM_FILE_NAME);
            final boolean hashEqual = new RestoreApplicationSaver(mContext).
                    loadDrmPropertiesHash().
                    equals(Utils.getStringHash(DRMPropertiesRaw));
            if (hashEqual) {
                MLog.i(AppManagerDrmLog.FUNC_ID,
                        AppManagerDrmLog.LOG_ID_DRM_GET_MULTIPLE);
                return new Answer(AppManager.RESULT_OK,
                        AppManager.ERROR_NONE, DRMPropertiesRaw);
            } else {
                MLog.w(AppManagerDrmLog.FUNC_ID,
                        AppManagerDrmLog.LOG_ID_DRM_GET_RESTORING);
                mDrm.cleanDrmProps();
                DRMProperties props = mDrm.getDRMProperties();
                if (props != null) {
                    return new Answer(AppManager.RESULT_OK, AppManager.ERROR_NONE,
                            mDrm.getDRMPropertiesRaw(AppManagerDRM.DRM_FILE_NAME));
                } else {
                    MLog.i(AppManagerDrmLog.FUNC_ID,
                            AppManagerDrmLog.LOG_ID_DRM_GET_NO_DRM);
                    return new Answer(AppManager.RESULT_NOK, AppManager.ERROR_NO_DRM);
                }
            }
        }

        // Check if DRM properties exists
        DRMProperties props = mDrm.getDRMProperties();
        if (props == null) {
            MLog.i(AppManagerDrmLog.FUNC_ID, AppManagerDrmLog.LOG_ID_DRM_GET_NO_DRM);
            return new Answer(AppManager.RESULT_NOK,
                    AppManager.ERROR_NO_DRM);
        }

        // Single package request
        MLog.i(AppManagerDrmLog.FUNC_ID, AppManagerDrmLog.LOG_ID_DRM_GET_SINGLE);
        DRMProperties.GrantInfo info = props.appsDRMGrantInfo(mPackageName);
        if (info == null) {
            MLog.i(AppManagerDrmLog.FUNC_ID, AppManagerDrmLog.LOG_ID_DRM_GET_NO_DRM);
            return new Answer(AppManager.RESULT_NOK,
                    AppManager.ERROR_NO_DRM);
        }

        // TODO: does single package need registration and registrationExempt fields?

        // String singlePackageAllFields = info.toJsonString() + System.lineSeparator() +
        // props.registrationToJsonString()+ System.lineSeparator() + props.registrationExemptToJsonString();

        String DRMPropertiestoJson = info.toJsonString();

        return new Answer(AppManager.RESULT_OK, AppManager.ERROR_NONE,
                DRMPropertiestoJson.substring(1, DRMPropertiestoJson.length() - 1));
    }

    @Override
    protected void onPostExecute(Answer result) {
        MLog.i(AppManagerDrmLog.FUNC_ID,
                AppManagerDrmLog.LOG_ID_DRM_GET_ANSWER);
        /// NOTE: send answer from main thread with looper
        if (result != null && mCallback != null) {
            if (result.getData() != null) {
                Bundle data = new Bundle();
                data.putString(Intent.EXTRA_TEXT, result.getData());
                Utils.sendMessage(mCallback, data, mRequestCode,
                        result.getResult(), result.getErrorCode(),
                        Utils.CREATE_HANDLER);
            } else {
                Utils.sendMessage(mCallback, null, mRequestCode,
                        result.getResult(), result.getErrorCode(),
                        Utils.CREATE_HANDLER);
            }
        }
    }
}
