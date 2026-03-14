/**
 * @file       RestoreStatusListener.java
 * @brief      File used to handle IRestoreStatusCallback.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED.
 * @author     Anandhu Nair
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data;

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
     * Constructor for restore status.
     * @param callback : callback.
     */
    public RestoreStatusListener(AppRestoreManager.IRestoreCallback callback) {
        mCallback = callback;
    }

    /**
     * Method which will restore the complete action.
     * @param status : status.
     */
    @Override
    public void restoreComplete(boolean status) {
        if (mCallback != null) {
            mCallback.onAppManagerRestoreComplete(status);
        }
    }
}
