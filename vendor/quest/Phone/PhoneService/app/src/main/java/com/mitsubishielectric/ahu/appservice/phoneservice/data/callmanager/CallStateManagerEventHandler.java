/**
 * @file        CallStateManagerEventHandler.java
 * @brief       This file contains implementation of CallStateManagerEventHandler class
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Nikhil Raj
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data.callmanager;

import android.os.Handler;
import android.os.Message;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceLogIds;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.ref.WeakReference;
import java.util.HashMap;

/**
 * @brief Handler class to handle the call state manager
 *
 */
public class CallStateManagerEventHandler extends Handler {

    /**
     * instance of Cyclic Log
     */
    private static LogUtility sLogerInstance
            = LogUtility.getLogUtilityInstance(LogUtility.PHONE_SRV_FUNCTION_ID);

    /**
     * Variable to store weak reference of CallStateManager object
     */
    private final WeakReference<CallStateManager> mCallStateManager;

    /**
     * @brief Constructor of class CallStateManagerEventHandler
     * @param callStateManager : object of CallStateManager
     */
    public CallStateManagerEventHandler(CallStateManager callStateManager) {
        mCallStateManager = new WeakReference<>(callStateManager);
    }

    /**
     * @brief Method is invoked when handler send message.
     * @param msg : Message
     */
    @Override
    public void handleMessage(Message msg) {
        TraceLog.entryLog();
        CallStateManager callStateManager = mCallStateManager.get();
        if (callStateManager == null) {
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                    "callStateManager instance is null");
            sLogerInstance.warn(PhoneServiceLogIds.CSMEH_HM_CALL_STATE_MNGR_INSTANCE_NULL);
            return;
        }

        int type = msg.what;
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "type = " + type);
        HashMap hashMap = (HashMap) msg.obj;
        switch (type) {
            case PhoneServiceConstants.CallStateManagerHandlerCallback.ON_CALL_DIAL:
            case PhoneServiceConstants.CallStateManagerHandlerCallback.ON_CALL_TERMINATE:
            case PhoneServiceConstants.CallStateManagerHandlerCallback.ON_ACCEPT_INCOMING_CALL:
            case PhoneServiceConstants.CallStateManagerHandlerCallback.ON_REJECT_INCOMING_CALL:
            case PhoneServiceConstants.CallStateManagerHandlerCallback.ON_CONFERENCE_CALL:
            case PhoneServiceConstants.CallStateManagerHandlerCallback.ON_HOLD_CALL:
            case PhoneServiceConstants.CallStateManagerHandlerCallback.ON_UNHOLD_CALL:
            case PhoneServiceConstants.CallStateManagerHandlerCallback.ON_CALL_ADDED:
            case PhoneServiceConstants.CallStateManagerHandlerCallback.ON_CALL_REMOVED:
            case PhoneServiceConstants.CallStateManagerHandlerCallback.ON_CALL_COUNTER_UPDATED:
                callStateManager.notifyCallStateHandler(type, hashMap);
                break;
            default:
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                        "CallStateManagerEventHandler:Unhandled message");
                sLogerInstance.info(PhoneServiceLogIds.PS_CSM_HANDLER_UNHANDLED_MESSAGE);
                break;
        }
        TraceLog.exitLog();
    }

}
