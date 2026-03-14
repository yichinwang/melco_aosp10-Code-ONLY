/**
 * @file        PhoneServiceEventHandler.java
 * @brief       This file contains implementation of PhoneServiceEventHandler class
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Nimitha
 */

package com.mitsubishielectric.ahu.app.phone.domain.hmidata;

import android.os.Handler;
import android.os.Message;
import android.util.Log;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.domain.model.CallDetailsModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.PhoneCallbackManagerModel;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.List;

/**
 * @brief Handler class to handle events from service
 *
 */
public class PhoneServiceEventHandler extends Handler {

    /**
     * instance of Cyclic Log
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * Variable to store weak reference of PhoneCallbackManagerModel object
     */
    private final WeakReference<PhoneCallbackManagerModel> mPhoneCallbackManagerModel;

    /**
     * @brief Constructor of class PhoneServiceEventHandler
     * @param phoneCallbackManagerModel : object of PhoneCallbackManagerModel
     */
    public PhoneServiceEventHandler(PhoneCallbackManagerModel phoneCallbackManagerModel) {
        mPhoneCallbackManagerModel = new WeakReference<>(phoneCallbackManagerModel);

    }

    /**
     * @brief Method is invoked when handler send message.
     * @param msg : Message
     */
    @Override
    public void handleMessage(Message msg) {
        TraceLog.entryLog();
        PhoneCallbackManagerModel phoneCallbackManagerModel = mPhoneCallbackManagerModel.get();

        if (phoneCallbackManagerModel == null) {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "phoneCallbackManagerModel instance "
                    + "is null");
            sLogUtility.warn(PhoneHmiLogIds.PSEH_HM_PHN_CALLBACK_MNGR_MDL_INSTANCE_NULL);
            return;
        }

        int type = msg.what;
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "type = " + type);
        sLogUtility.info(PhoneHmiLogIds.PSEH_HM_TYPE, type);
        HashMap hashMap = (HashMap) msg.obj;
        switch (type) {
            case PhoneHmiConstants.TYPE_CALL_STATUS:
                updateDataOnCallStatusChange(hashMap);
                phoneCallbackManagerModel.notifyStatus(type, hashMap);
                startTimerOnCallListEmpty(hashMap);
                break;
            case PhoneHmiConstants.TYPE_CALL_STATUS_APP_RESTART:
                resetEndCallTimerOnCallStatusChange(hashMap);
                updateDataOnCallStatusChange(hashMap);
                phoneCallbackManagerModel.notifyStatus(PhoneHmiConstants.TYPE_CALL_STATUS, hashMap);
                break;
            case PhoneHmiConstants.TYPE_CALL_DURATION:
            case PhoneHmiConstants.TYPE_CALL_MUTE_STATUS:
            case PhoneHmiConstants.TYPE_SERVICE_BIND_STATUS:
            case PhoneHmiConstants.TYPE_CONTACTS_DATA_CHANGED:
            case PhoneHmiConstants.TYPE_RECENTS_DATA_CHANGED:
            case PhoneHmiConstants.TYPE_VOICE_RECOGNITION_STATUS_CHANGE:
            case PhoneHmiConstants.TYPE_SERVICE_FAVORITES_CHANGED:
            case PhoneHmiConstants.TYPE_SEARCH_FINISHED:
            case PhoneHmiConstants.TYPE_DD_STATUS_CHANGE:
            case PhoneHmiConstants.TYPE_FINISHED_BLUETOOTH_DEVICE_SEARCH:
            case PhoneHmiConstants.TYPE_FOUND_BLUETOOTH_DEVICE_SEARCH:
            case PhoneHmiConstants.TYPE_KNOB_SCROLL_LEFT:
            case PhoneHmiConstants.TYPE_KNOB_SCROLL_RIGHT:
            case PhoneHmiConstants.TYPE_KNOB_BROWSE_ENTER:
            case PhoneHmiConstants.TYPE_ZERO_RECENT_LIST:
            case PhoneHmiConstants.TYPE_PHONE_EMERGENCY_NUMBER:
            case PhoneHmiConstants.TYPE_MISSED_CALL_MESSAGE_STATUS:
            case PhoneHmiConstants.TYPE_MARKET_STATUS_CHANGE:
            case PhoneHmiConstants.TYPE_CP_RECENTS_CHANGED:
            case PhoneHmiConstants.TYPE_CP_FAVORITE_CHANGED:
            case PhoneHmiConstants.TYPE_SERVICE_REBIND_COMPLETE:
            case PhoneHmiConstants.TYPE_SCREEN_OFF_STATUS_CHANGE:
            case PhoneHmiConstants.TYPE_POWER_STATUS_CHANGED:
                phoneCallbackManagerModel.notifyStatus(type, hashMap);
                break;

            default:
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "PhoneServiceEventHandler:Unhandled message");
                break;
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update call data to model.
     * @param hashMap : Collection of object contains call status
     */
    private void updateDataOnCallStatusChange(HashMap hashMap) {
        TraceLog.entryLog();
        if (hashMap != null) {
            List<CallData> callDataList =
                    (List<CallData>) hashMap.get(PhoneHmiConstants.KEY_CALL_STATUS_DATA);
            if (callDataList != null) {
                CallDetailsModel.getInstance().updateCurrentCalls(callDataList);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "callDataList is null");
                sLogUtility.warn(PhoneHmiLogIds.PSEH_UDOCSC_CALL_DATA_LIST_NULL);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "hashMap is null");
            sLogUtility.warn(PhoneHmiLogIds.PSEH_UDOCSC_HASH_MAP_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update call data to model.
     * @param hashMap : Collection of object contains call status
     */
    private void resetEndCallTimerOnCallStatusChange(HashMap hashMap) {
        TraceLog.entryLog();
        if (hashMap != null) {
            List<CallData> callDataList =
                    (List<CallData>) hashMap.get(PhoneHmiConstants.KEY_CALL_STATUS_DATA);
            if (callDataList != null && callDataList.isEmpty()) {
                CallDetailsModel.getInstance().resetEndCallTimer();
                TraceLog.log(Log.INFO, PhoneHmiConstants
                        .TAG, "PSH resetEndCallTimerOnCallStatusChange callDataList  null");
                sLogUtility.info(PhoneHmiLogIds.PSEH_RESTENDCALL_TIMER_CALLDATALIST_NULL);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants
                        .TAG, "PSH resetEndCallTimerOnCallStatusChange callDataList is not null");
                sLogUtility.warn(PhoneHmiLogIds.PSEH_RESTENDCALL_TIMER_CALLDATALIST_NOT_NULL);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "hashMap is null");
            sLogUtility.warn(PhoneHmiLogIds.PSEH_RECTOCSC_HASH_MAP_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to start the timer for empty call.
     * @param hashMap : Collection of object contains call status
     */
    private void startTimerOnCallListEmpty(HashMap hashMap) {
        TraceLog.entryLog();
        if (hashMap != null) {
            List<CallData> callDataList =
                    (List<CallData>) hashMap.get(PhoneHmiConstants.KEY_CALL_STATUS_DATA);
            if (callDataList != null && callDataList.isEmpty()) {
                CallDetailsModel.getInstance().startEmptyCallTimer();
                TraceLog.log(Log.INFO, PhoneHmiConstants
                        .TAG, "PSH startTimerOnCallListEmpty callDataList empty");
                sLogUtility.info(PhoneHmiLogIds.PSEH_STOCLE_CALL_DATA_LIST_EMPTY);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants
                        .TAG, "PSH startTimerOnCallListEmpty callDataList is not empty");
                sLogUtility.warn(PhoneHmiLogIds.PSEH_STOCLE_CALL_DATA_LIST_NOT_EMPTY);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "hashMap is null");
            sLogUtility.warn(PhoneHmiLogIds.PSEH_STOCLE_HASHMAP_NULL);
        }
        TraceLog.exitLog();
    }

}
