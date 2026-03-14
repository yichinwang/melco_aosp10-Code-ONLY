/**
 * @file        DeviceManagerDbEventHandler.java
 * @brief       This file contains implementation of DeviceManagerDbEventHandler class
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      M Ganesh
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data;

import android.os.Handler;
import android.os.Message;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.DeviceInfoDbHandler;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.ref.WeakReference;
import java.util.HashMap;

/**
 * @brief Handler class to handle the database
 *
 */
public class DeviceManagerDbEventHandler extends Handler {

    /**
     * Instance of LogUtility
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.DEV_MGR_SRV_FUNCTION_ID);

    /**
     * Variable to store weak reference of ConnectionPolicyManager object
     */
    private final WeakReference<DeviceInfoDbHandler> mDeviceInfoDbHandler;

    /**
     * @brief Constructor of class DeviceManagerDbEventHandler
     * @param deviceInfoDbHandler : object of DeviceInfoDbHandler
     */
    public DeviceManagerDbEventHandler(DeviceInfoDbHandler deviceInfoDbHandler) {
        mDeviceInfoDbHandler = new WeakReference<>(deviceInfoDbHandler);
    }

    /**
     * @brief Method is invoked when handler send message.
     * @param msg : Message
     */
    @Override
    public void handleMessage(Message msg) {
        TraceLog.entryLog();
        DeviceInfoDbHandler deviceInfoDbHandler = mDeviceInfoDbHandler.get();

        if (deviceInfoDbHandler == null) {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                    "deviceInfoDbHandler instance is null");
            sLogUtility.warn(DeviceManagerServiceLogIds.DMDEH_HM_INSTANCE_NULL);
            return;
        }

        int type = msg.what;
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "type = " + type);
        HashMap hashMap = (HashMap) msg.obj;
        switch (type) {
            case DeviceServiceConstants.DbHandlerCallbackState.SET_SUPPORTED_PROFILES:
            case DeviceServiceConstants.DbHandlerCallbackState.SET_DND_AUTO_REPLY_STATUS:
            case DeviceServiceConstants.DbHandlerCallbackState.SET_DND_AUTO_REPLY_MESSAGE_OPTION:
            case DeviceServiceConstants.DbHandlerCallbackState.SET_DND_CUSTOM_AUTO_REPLY_MESSAGE:
            case DeviceServiceConstants.DbHandlerCallbackState.SET_DND_AUTO_REPLY_OPTION:
            case DeviceServiceConstants.DbHandlerCallbackState.SET_PROFILE_ENABLE_STATUS:
            case DeviceServiceConstants.DbHandlerCallbackState.SET_CONNECTION_MANAGER_DEVICE_ID:
                deviceInfoDbHandler.notifyDbHandler(type, hashMap);
                break;

            default:
                TraceLog.log(Log.WARN, DeviceServiceConstants.TAG,
                        "DeviceManagerDbEventHandler:Unhandled message");
                break;
        }

        TraceLog.exitLog();
    }

}
