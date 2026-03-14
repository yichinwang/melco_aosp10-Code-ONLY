/**
 * @file        RestoreStatusListener.java.java
 * File used to handle IRestoreStatusCallback.
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils;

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
    private final AlexaAdapterLog mLogUtility;

    /**
     * Constructor for restore status.
     * @param callback : callback.
     */
    public RestoreStatusListener(AppRestoreManager.IRestoreCallback callback) {
        mCallback = callback;
        mLogUtility = AlexaAdapterLog.getLogInstance();
    }

    /**
     * Method which will restore the complete action.
     * @param status : status.
     */
    @Override
    public void restoreComplete(boolean status) {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_RESTORE_MANAGER_RESTORE_COMPLETE, status);
        mCallback.onAppManagerRestoreComplete(status);
    }
}
