/*
 * @file      AsyncResult.java
 * @brief     This class is used as callback for async result handling.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth T S
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils;

import android.util.Log;

import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief This class is used as callback for async result handling.
 * @param <T> : Generic type.
 */
public interface AsyncResult<T> {

    /**
     * @brief This method should be invoked if the result is ready to be processed.
     *        Override this method to get success callback.
     * @param value : The generic typed Object.
     */
    default void success(T value) {

    }

    /**
     * @brief This method is used to success callback.
     *        Override this method to get success callback.
     * @param value : The generic typed Object.
     * @param data : The data to be returned upon callback.
     */
    default void success(T value, Object data) {

    }

    /**
     * @brief This method is used to notify success.
     * @param value : The generic typed Object.
     * @param data : The data to be returned upon callback.
     */
    default void notifySuccess(T value, Object data) {
        if (data == null) {
            success(value);
        } else {
            success(value, data);
        }
    }

    /**
     * @brief This method is called to show that the async result is failed.
     *        This should be handled when required.
     */
    default void failed() {
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                "AsyncResult failed()");
    }
}