/**
 * @file        ServiceEventHandler.java
 * @brief       This file contains implementation of ServiceEventHandler class
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.domain.hmidata;

import android.os.Handler;
import android.os.Message;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.ref.WeakReference;

/**
 * @brief   Implementation for ServiceEventHandler class.
 *          ServiceEventHandler contains the implementations for event handlers to communicate
 *          with Service.
 */
public class ServiceEventHandler extends Handler {
    /**
     * String to store the trace tag string.
     */
    private static final String TAG = MediaConstants.TAG;
    /**
     * Variable to store week reference of ServiceEventManager object
     */
    private WeakReference<ServiceEventManager> mServiceEventManager;

    /**
     * @brief Constructor of class ServiceEventHandler
     * @param serviceEventManager : object of ServiceEventManager
     */
    ServiceEventHandler(ServiceEventManager serviceEventManager) {
        mServiceEventManager = new WeakReference<>(serviceEventManager);
    }

    /**
     * @brief Message handler method
     * @param msg : object of Message
     */
    @Override
    public void handleMessage(Message msg) {
        super.handleMessage(msg);

        ServiceEventManager instance = mServiceEventManager.get();
        if (instance != null) {
            instance.notifyEvent(msg.what, msg.obj);
        } else {
            TraceLog.log(Log.ERROR, TAG, "ServiceEventManager is null");
        }
    }
}
