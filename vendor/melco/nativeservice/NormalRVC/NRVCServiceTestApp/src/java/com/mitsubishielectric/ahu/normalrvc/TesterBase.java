/* COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED */

package com.mitsubishielectric.ahu.normalrvc;

import android.app.Activity;
import android.util.Log;
import android.widget.TextView;

/**
 * Provides utility methods to its subclasses.
 */
public abstract class TesterBase {
    private Activity mActivity;

    // Logging-related:
    final String TAG;
    TextView mTextViewLogger = null;

    // IPC-related:
    INormalRVCService mNRVCDaemonBinder = null;

    //----------------------------------------------------------------------------------------------

    TesterBase(Activity activity, INormalRVCService remoteService, String baseTag, String subclassName) {
        mActivity = activity;
        TAG = baseTag + " | " + subclassName + " | ";
        mNRVCDaemonBinder = remoteService;
    }

    void setTextViewLogger(TextView logger) {
        mTextViewLogger = logger;
    }

    void setNRVCBinder(INormalRVCService remoteService) {
        mNRVCDaemonBinder = remoteService;
    }

    boolean checkBinder(String methodName) {
        if(mNRVCDaemonBinder == null) {
            Log.d(TAG, methodName + ": service not bound\n");
            if(mTextViewLogger != null)
                mTextViewLogger.append(methodName + ": service not bound\n");
            return false;
        }
        else
            return true;
    }

    void tryAppendLog(String methodName, String msg) {
        if(mTextViewLogger != null)
            mActivity.runOnUiThread(() -> { mTextViewLogger.append(methodName + ": " + msg + "\n"); });
    }
}
