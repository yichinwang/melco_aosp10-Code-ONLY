/**
 * @file        IpcPhoneServiceManagerEventHandler.java
 * @brief       This file contains implementation of IpcPhoneServiceManagerEventHandler class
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
import java.util.concurrent.ConcurrentHashMap;

public class IpcPhoneServiceManagerEventHandler extends Handler {
    /**
     * instance of Cyclic Log
     */
    private static LogUtility sLogerInstance
            = LogUtility.getLogUtilityInstance(LogUtility.PHONE_SRV_FUNCTION_ID);

    /**
     * Variable to store weak reference of IpcPhoneServiceManager object
     */
    private final WeakReference<IpcPhoneServiceManager> mIpcPhoneServiceManager;

    /**
     * @brief Constructor of class IpcPhoneServiceManagerEventHandler
     * @param ipcPhoneServiceManager : object of IpcPhoneServiceManager
     */
    public IpcPhoneServiceManagerEventHandler(IpcPhoneServiceManager ipcPhoneServiceManager) {
        mIpcPhoneServiceManager = new WeakReference<>(ipcPhoneServiceManager);
    }


    /**
     * @brief Method is invoked when handler send message.
     * @param msg : Message
     */
    @Override
    public void handleMessage(Message msg) {
        TraceLog.entryLog();
        IpcPhoneServiceManager ipcPhoneServiceManager = mIpcPhoneServiceManager.get();
        if (ipcPhoneServiceManager == null) {
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                    "ipcPhoneServiceManager instance is null");
            sLogerInstance.warn(PhoneServiceLogIds.IPSMEH_IPC_PHONE_SERVICE_MANAGER_INSTANCE_NULL);
            return;
        }

        int type = msg.what;
        ConcurrentHashMap hashMap = (ConcurrentHashMap) msg.obj;
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "IpcPhoneServiceManagerEventHandler type = "
                + type +  " hashMap " + hashMap);
        switch (type) {
            case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_ON_CLEAR_PHONE:
            case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_ON_INCOMING_CALL:
            case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_ON_OUTGOING_CALL:
            case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_ON_ACTIVE_CALL:
            case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_ON_END_CALL:
            case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_ON_HOLD_CALL:
            case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_FIRST_ACTIVE_SECOND_INCOMING_CALL:
            case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_FIRST_ACTIVE_SECOND_ENDED_CALL:
            case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_FIRST_ACTIVE_SECOND_HELD_CALL:
            case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_FIRST_INCOMING_SECOND_HELD_CALL:
            case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_FIRST_INCOMING_SECOND_OUTGOING_CALL:
            case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_FIRST_OUTGOING_SECOND_HELD_CALL:
            case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_WL_OR_MX_INCOMING_CALL:
            case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_WL_OR_MX_CALL_ACTIVE:
            case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_WL_OR_MX_CALL_OUTGOING:
            case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_WL_OR_MX_NO_TEXT:
            case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_WL_OR_MX_MULTICALL_IGNORE:
            case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_WL_OR_MX_SECOND_PHONE_INCOMING_CALL:
            case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_WL_OR_MX_MULTIPHONE_IGNORE:
            case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_WL_OR_MX_MULTICALL_OUTGOING:
                ipcPhoneServiceManager.notifyIpcCallHandler(type, hashMap);
                break;
            case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_ON_CALL_STS_CLEAR_NOTIFICATION:
            case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_ON_CONN_STS_CLEAR_NOTIFICATION:
            case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_ON_PHONE_CONNECTED:
            case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_ON_PHONE_DISCONNECTED:
            case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_CLEAR_BROWSING:
            case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_BROWSING_EMPTY_CALL_LIST:
            case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_BROWSING_EMPTY_FAVORITE_LIST:
            case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_ON_DEVICE_DETAILS_CHANGED:
            case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_SHOW_BROWSING:
            case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_BROWSING_INFORMATION_NOT_AVAILABLE:
            case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_EXIT_BROWSING:
                ipcPhoneServiceManager.notifyIpcConnectionStatusHandler(type, hashMap);
                break;
            case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_BROWSING_FULL_LIST_LAST_CALL:
            case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_BROWSING_UPDATE_ROW_LAST_CALL:
            case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_BROWSING_LAST_MULTIFRAME_CALL:
                ipcPhoneServiceManager.notifyIpcBrowsingHandler(type, hashMap);
                break;
            case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_BROWSING_UPDATE_ROW_FAVORITE:
            case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_BROWSING_FULL_LIST_FAVORITE:
            case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_BROWSING_LAST_MULTIFRAME_FAVORITE:
                ipcPhoneServiceManager.notifyIpcFavoriteContactsHandler(type, hashMap);
                break;
            case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_DISPLAY_PHONE_POPUP_IN_CLUSTER:
                ipcPhoneServiceManager.notifyIpcPhonePopupHandler(type, hashMap);
                break;
            default:
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                        "IpcPhoneServiceManagerEventHandler:Unhandled message");
                sLogerInstance.info(PhoneServiceLogIds.PS_IPC_PSM_HANDLER_UNHANDLED_MESSAGE);
                break;
        }
        TraceLog.exitLog();
    }
}