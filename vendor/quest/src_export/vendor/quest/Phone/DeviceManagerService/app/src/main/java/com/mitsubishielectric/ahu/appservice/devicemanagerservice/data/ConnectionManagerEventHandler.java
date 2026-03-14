/**
 * @file        ConnectionManagerEventHandler.java
 * @brief       This file contains implementation of ConnectionManagerEventHandler class
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      M Ganesh
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data;

import android.os.Handler;
import android.os.Message;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.ConnectionManager;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.ref.WeakReference;
import java.util.HashMap;

/**
 * @brief Handler class to handle the connection manager
 *
 */
public class ConnectionManagerEventHandler extends Handler {

    /**
     * Instance of LogUtility
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.DEV_MGR_SRV_FUNCTION_ID);
    /**
     * Variable to store weak reference of ConnectionManager object
     */
    private final WeakReference<ConnectionManager> mConnectionManager;

    /**
     * @brief Constructor of class ConnectionManagerEventHandler
     * @param connectionManager : object of ConnectionManager
     */
    public ConnectionManagerEventHandler(ConnectionManager connectionManager) {
        mConnectionManager = new WeakReference<>(connectionManager);
    }

    /**
     * @brief Method is invoked when handler send message.
     * @param msg : Message
     */
    @Override
    public void handleMessage(Message msg) {
        TraceLog.entryLog();
        ConnectionManager connectionManager = mConnectionManager.get();
        if (connectionManager == null) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "connectionManager instance is null");
            sLogUtility.warn(DeviceManagerServiceLogIds.CMEH_HM_CONNECTION_MANAGER_INSTANCE_NULL);
            return;
        }

        int type = msg.what;
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "type = " + type);
        HashMap hashMap = (HashMap) msg.obj;
        switch (type) {
            case DeviceServiceConstants.ConnectionManagerHandlerCallback.ADD_DEVICE_INFO_TO_DB:
            case DeviceServiceConstants.ConnectionManagerHandlerCallback.REQUEST_PROJECTION_FOR_IPOD:
            case DeviceServiceConstants.ConnectionManagerHandlerCallback.REQUEST_PROJECTION_WRAPPER:
            case DeviceServiceConstants.ConnectionManagerHandlerCallback.REQUEST_PROJECTION_FOR_MTP:
                connectionManager.notifyHandler(type, hashMap);
                break;

            case DeviceServiceConstants.ConnectionManagerHandlerCallback.CMS_ON_USB_ATTACH:
            case DeviceServiceConstants.ConnectionManagerHandlerCallback.CMS_ON_USB_DEATTACH:
            case DeviceServiceConstants.ConnectionManagerHandlerCallback.CMS_ON_REQUEST_CAPABILITIES_UPDATE:
            case DeviceServiceConstants.ConnectionManagerHandlerCallback.CMS_ON_REQUEST_CAPABILITIES_UPDATE_DONE:
            case DeviceServiceConstants.ConnectionManagerHandlerCallback.CMS_CHANGED_DEVICE_LIST:
            case DeviceServiceConstants.ConnectionManagerHandlerCallback.CMS_CHANGED_DEVICE_STATUS:
                connectionManager.notifyCmsHandler(type, hashMap);
                break;

            default:
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Unhandled message");
                sLogUtility.warn(DeviceManagerServiceLogIds.CMEH_HM_TYPE_UNHANDLED_MESSAGE);
                break;
        }

        TraceLog.exitLog();
    }

}
