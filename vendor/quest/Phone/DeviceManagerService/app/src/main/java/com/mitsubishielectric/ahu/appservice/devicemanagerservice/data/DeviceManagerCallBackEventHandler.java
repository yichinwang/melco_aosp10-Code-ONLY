/**
 * @file        DeviceManagerCallBackEventHandler.java
 * @brief       This file contains implementation of DeviceManagerCallBackEventHandler class
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      M Ganesh
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data;

import android.os.Handler;
import android.os.Message;
import android.util.Log;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.ref.WeakReference;
import java.util.HashMap;

/**
 * @brief Handler class to handle events from service
 *
 */
public class DeviceManagerCallBackEventHandler extends Handler {

    /**
     * Instance of LogUtility
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.DEV_MGR_SRV_FUNCTION_ID);

    /**
     * Variable to store weak reference of ConnectionPolicyManager object
     */
    private final WeakReference<DeviceManagerServiceImpl> mDmsInterfaceImpl;

    /**
     * @brief Constructor of class DeviceManagerCallBackEventHandler
     * @param dmsInterfaceImpl : object of DeviceManagerServiceImpl
     */
    public DeviceManagerCallBackEventHandler(DeviceManagerServiceImpl dmsInterfaceImpl) {
        mDmsInterfaceImpl = new WeakReference<>(dmsInterfaceImpl);
    }

    /**
     * @brief Method is invoked when handler send message.
     * @param msg : Message
     */
    @Override
    public void handleMessage(Message msg) {
        TraceLog.entryLog();
        DeviceManagerServiceImpl dmsInterfaceImpl = mDmsInterfaceImpl.get();

        if (dmsInterfaceImpl == null) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "connectionPolicyManager instance is null");
            sLogUtility.warn(DeviceManagerServiceLogIds.DMCBEH_HM_CONNECTION_POLICY_MANAGER_NULL);
            return;
        }

        int type = msg.what;
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "type = " + type);
        sLogUtility.info(
                DeviceManagerServiceLogIds.DEV_MGR_CALLBACK_EVENT_HANDLER_HANDLE_MESSAGE_TYPE,
                type, "type " + type);
        HashMap hashMap = (HashMap) msg.obj;
        switch (type) {
            case DeviceServiceConstants.CallbackState.PHONE_BROADCAST_CALLBACK:
            case DeviceServiceConstants.CallbackState.MEDIA_BROADCAST_CALLBACK:
            case DeviceServiceConstants.CallbackState.DEVICE_CONNECTION_CALLBACK:
            case DeviceServiceConstants.CallbackState.VEHICLE_BROADCAST_CALLBACK:
            case DeviceServiceConstants.CallbackState.DEVICE_ACTION_CHANGED_CALLBACK:
            case DeviceServiceConstants.CallbackState.START_PROJECTION_WITH_ID_CALLBACK:
            case DeviceServiceConstants.CallbackState.CHANGE_PROFILE_ENABLE_STATUS_CALLBACK:
            case DeviceServiceConstants.CallbackState.START_PROJECTION_CALLBACK:
            case DeviceServiceConstants.CallbackState.RESET_AUTO_CONNECTION_CALLBACK:
            case DeviceServiceConstants.CallbackState.CHANGE_PROFILE_CONNECTION_STATUS_CALLBACK:
            case DeviceServiceConstants.CallbackState.DEVICE_CONNECTION_STATUS_CHANGE_CALLBACK:
            case DeviceServiceConstants.CallbackState.SET_CUSTOM_AUTOREPLY_MESSAGE_CALLBACK:
            case DeviceServiceConstants.CallbackState.SET_DEVICE_FAVORITE_CALLBACK:
            case DeviceServiceConstants.CallbackState.REPLACE_DEVICE_CALLBACK:
            case DeviceServiceConstants.CallbackState.SET_ACTIVE_PHONE_CALLBACK:
            case DeviceServiceConstants.CallbackState.DISCONNECT_DEVICE_CALLBACK:
            case DeviceServiceConstants.CallbackState.SET_MULTIPHONE_SUPPORT_CALLBACK:
            case DeviceServiceConstants.CallbackState.SET_AUTOCONNECTION_FROM_QUE_CALLBACK:
            case DeviceServiceConstants.CallbackState.CHANGE_COM_CALLBACK:
            case DeviceServiceConstants.CallbackState.CHANGE_DEV_CONN_STATUS_CALLBACK:
            case DeviceServiceConstants.CallbackState.REQUEST_PBAP_CONN_CHANGE_CALLBACK:
            case DeviceServiceConstants.CallbackState.SET_DND_STATUS_CALLBACK:
            case DeviceServiceConstants.CallbackState.SET_AUTOREPLY_STATUS_CALLBACK:
            case DeviceServiceConstants.CallbackState.SET_AUTOREPLY_TYPE_CALLBACK:
            case DeviceServiceConstants.CallbackState.SET_AUTOREPLY_MSG_OPTION_CALLBACK:
            case DeviceServiceConstants.CallbackState.SET_GLOBAL_DND_CALLBACK:
            case DeviceServiceConstants.CallbackState.TBM_DEVICE_MANAGER_CALLBACK:
                dmsInterfaceImpl.notifyCallbacks(type, hashMap);
                break;

            default:
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Unhandled message");
                sLogUtility.warn(DeviceManagerServiceLogIds.DMCBEH_HM_UNHANDLED_MESSAGE);

                break;
        }

        TraceLog.exitLog();
    }

}
