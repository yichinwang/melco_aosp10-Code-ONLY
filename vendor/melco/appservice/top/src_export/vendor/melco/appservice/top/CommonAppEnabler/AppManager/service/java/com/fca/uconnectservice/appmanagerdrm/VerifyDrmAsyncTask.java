/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.appmanagerdrm;

import com.fca.uconnect.appmanager.AppManager;
import com.fca.uconnectservice.AppManagerService;
import com.fca.uconnectservice.Utils;
import com.fca.uconnectservice.log.AppManagerDrmLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Messenger;

public final class VerifyDrmAsyncTask extends AsyncTask<Void, Void, Answer> {

    private final int mRequestCode;
    private final String mPackageName;
    private final Messenger mCallback;

    public VerifyDrmAsyncTask(int requestCode, String packageName, Messenger callback) {
        mRequestCode = requestCode;
        mPackageName = packageName;
        mCallback = callback;
    }

    @Override
    protected Answer doInBackground(Void... voids) {
        MLog.i(AppManagerDrmLog.FUNC_ID,
                AppManagerDrmLog.LOG_ID_DRM_VERIFY_INTENT, mRequestCode);
        int errno = new AppManagerDRM(AppManagerService.getContext()).
                checkDRM(mPackageName);

        return new Answer(AppManager.ERROR_NONE == errno ?
                AppManager.RESULT_OK : AppManager.RESULT_NOK, errno);
    }

    @Override
    protected void onPostExecute(Answer result) {
        MLog.i(AppManagerDrmLog.FUNC_ID,
                AppManagerDrmLog.LOG_ID_DRM_VERIFY_ANSWER);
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
