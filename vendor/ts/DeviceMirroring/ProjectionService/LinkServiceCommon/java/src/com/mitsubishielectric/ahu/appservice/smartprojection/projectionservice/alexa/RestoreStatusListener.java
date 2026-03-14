/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    RestoreStatusListener.java
/// @brief    restoreComplete callback.
/// @details  restoreComplete callback.
/// @version 1.0
/// @author  qiang.guo
/// @date    2022-05-19
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2022-05-19             qiang.guo         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.alexa;

import com.fca.uconnectservice.IRestoreStatusCallback;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;

/**
 * Implementation for RestoreStatusListener.java class
 * This will update the callback when application restore is completed.
 */
public class RestoreStatusListener extends IRestoreStatusCallback.Stub {
    /**
     * TAG.
     */
    private static final String TAG = "RestoreStatusListener";

    /**
     * Variable to store the appManager callback.
     */
    private final AppRestoreManager.IRestoreCallback mCallback;

    /**
     * Constructor for restore status.
     *
     * @param callback : callback.
     */
    public RestoreStatusListener(AppRestoreManager.IRestoreCallback callback) {
        mCallback = callback;
    }

    /**
     * Method which will restore the complete action.
     *
     * @param status : status.
     */
    @Override
    public void restoreComplete(boolean status) {
        LogUtil.info(TAG, "restoreComplete +status:" + status);
        mCallback.onAppManagerRestoreComplete(status);
    }
}
