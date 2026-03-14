/**
 * @file        PhoneServiceManagerEventHandler.java
 * @brief       This file contains implementation of PhoneServiceManagerEventHandler class
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Nikhil Raj
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data;

import android.os.Handler;
import android.os.Message;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceLogIds;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.ref.WeakReference;
import java.util.HashMap;

/**
 * @brief Handler class to handle the phone service manager
 *
 */
public class PhoneServiceManagerEventHandler extends Handler {

    /**
     * instance of Cyclic Log
     */
    private static LogUtility sLogerInstance
            = LogUtility.getLogUtilityInstance(LogUtility.PHONE_SRV_FUNCTION_ID);

    /**
     * Variable to store weak reference of PhoneServiceManager object
     */

    private final WeakReference<PhoneServiceManager> mPhoneServiceManager;

    /**
     * @brief Constructor of class PhoneServiceManagerEventHandler
     * @param phoneServiceManager : object of PhoneServiceManager
     */
    public PhoneServiceManagerEventHandler(PhoneServiceManager phoneServiceManager) {
        mPhoneServiceManager = new WeakReference<>(phoneServiceManager);
    }

    /**
     * @brief Method is invoked when handler send message.
     * @param msg : Message
     */
    @Override
    public void handleMessage(Message msg) {
        TraceLog.entryLog();
        PhoneServiceManager phoneServiceManager = mPhoneServiceManager.get();
        if (phoneServiceManager == null) {
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                    "phoneServiceManager instance is null");
            sLogerInstance.warn(PhoneServiceLogIds.PSMEH_HM_PHN_SRVC_MNGR_INSTANCE_NULL);
            return;
        }
        int type = msg.what;
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "type = " + type);
        HashMap hashMap = (HashMap) msg.obj;
        switch (type) {
            case PhoneServiceConstants.PhoneServiceManagerHandlerCallback.BROADCAST_SET_EMERGENCY_NUMS:
            case PhoneServiceConstants.PhoneServiceManagerHandlerCallback.BROADCAST_RESET_EMERGENCY_NUMS:
            case PhoneServiceConstants.PhoneServiceManagerHandlerCallback.BROADCAST_REQUEST_SEARCH:
            case PhoneServiceConstants.PhoneServiceManagerHandlerCallback.BROADCAST_DELETE_CONTACT_DATA:
            case PhoneServiceConstants.PhoneServiceManagerHandlerCallback.BROADCAST_DELETE_RECENT_DATA:
            case PhoneServiceConstants.PhoneServiceManagerHandlerCallback.BROADCAST_PERFORM_USER_CONNECTION:
            case PhoneServiceConstants.PhoneServiceManagerHandlerCallback.BROADCAST_SET_USER_CONNECTED_DEVICES:
            case PhoneServiceConstants.PhoneServiceManagerHandlerCallback.BROADCAST_DISCONNECT_AUDIO:
            case PhoneServiceConstants.PhoneServiceManagerHandlerCallback.BROADCAST_CALLBACKS:
            case PhoneServiceConstants.PhoneServiceManagerHandlerCallback.BROADCAST_MEDIA_CALLBACKS:
            case PhoneServiceConstants.PhoneServiceManagerHandlerCallback.BROADCAST_VEHICLE_CALLBACKS:
            case PhoneServiceConstants.PhoneServiceManagerHandlerCallback.BROADCAST_CONNECT_AUDIO:
            case PhoneServiceConstants.PhoneServiceManagerHandlerCallback.BROADCAST_CALL_STATUS:
                phoneServiceManager.notifyPhoneServiceHandler(type, hashMap);
                break;
            default:
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                        "PhoneServiceManagerEventHandler:Unhandled message");
                sLogerInstance.info(PhoneServiceLogIds.PS_PSM_HANDLER_UNHANDLED_MESSAGE);
                break;
        }
    }
}
