/**
 * @file        RestoreStatusListener.java
 *              File used to handle IRestoreStatusCallback.
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sarath C G
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.utils;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;

import android.util.Log;

import com.mitsubishielectric.ahu.appservice.mediaservice.MediaServiceLogIds;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import com.fca.uconnectservice.IRestoreStatusCallback;

/**
 * Implementation for RestoreStatusListener.java class
 * This will update the callback when application restore is completed.
 */
public class RestoreStatusListener extends IRestoreStatusCallback.Stub {

    /**
     * Variable to store the appManager callback.
     */
    private final AppRestoreManager.IRestoreCallback mCallback;
    /**
     * Variable to store the instance of LogUtility.
     */
    private final LogUtility mLogUtility;

    /**
     * @brief Constructor for restore status.
     * @param callback : callback.
     */
    public RestoreStatusListener(AppRestoreManager.IRestoreCallback callback) {
        TraceLog.entryLog();
        mCallback = callback;
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
        TraceLog.exitLog();
    }

    /**
     * @brief Method which will restore the complete action.
     * @param status : status.
     */
    @Override
    public void restoreComplete(boolean status) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_RESTORE_STATUS_LISTENER, status);
        TraceLog.log(Log.INFO, TAG, "restoreComplete() called with: status = [" + status + "]");
        mCallback.onAppManagerRestoreComplete(status);
        TraceLog.exitLog();
    }
}