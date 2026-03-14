/**
 * @file        PhoneServiceEventListener.java
 * @brief       This file contains the phone service event listener implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Nimitha
 */

package com.mitsubishielectric.ahu.app.phone.domain.hmidata;

import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.model.PhoneData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.INotifyHMI;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;
import java.util.List;

/**
 * @brief   Implementation for PhoneServiceEventListener class. PhoneServiceEventListener contains
 *          the implementations for listening the events from Service.
 */
public class PhoneServiceEventListener extends INotifyHMI.Stub {

    /**
     * Variable to store object of PhoneServiceEventHandler
     */
    private final PhoneServiceEventHandler mPhoneServiceEventHandler;

    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * @brief PhoneServiceEventListener constructor
     * @param phoneServiceEventHandler : object of PhoneServiceEventHandler
     */
    PhoneServiceEventListener(PhoneServiceEventHandler phoneServiceEventHandler) {
        mPhoneServiceEventHandler = phoneServiceEventHandler;
    }

    /**
     * @brief Overridden function called when call status is changed
     * @param callDataList : Contains call data list
     */
    @Override
    public void notifyCallStatusChanged(List<CallData> callDataList) {
        TraceLog.entryLog();
        if (callDataList != null) {
            mLogerInstance.info(PhoneHmiLogIds.PH_PSEL_CALL_STATUS_CHANGED, callDataList.size());
        }
        HashMap<String, List<CallData>> hashMap = new HashMap<>();
        hashMap.put(PhoneHmiConstants.KEY_CALL_STATUS_DATA, callDataList);
        mPhoneServiceEventHandler.sendMessage(mPhoneServiceEventHandler.obtainMessage(
                PhoneHmiConstants.TYPE_CALL_STATUS, hashMap));
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function called when app restarted.
     * @param callDataList : Contains call data list
     */
    @Override
    public void notifyCallStatusAppRestarted(List<CallData> callDataList) {
        TraceLog.entryLog();
        if (callDataList != null) {
            mLogerInstance.info(PhoneHmiLogIds
                    .PH_NOTIFY_CALL_STATUS_CHANGED_APP_RESTART_CALLLIST_SIZE, callDataList.size());
        } else {
            mLogerInstance.warn(PhoneHmiLogIds.PH_NOTIFY_CALL_STATUS_CHANGED_APP_RESTART_CALLLIST_NULL);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "PSEL notifyCallStatusAppRestarted callDataList null");
        }
        HashMap<String, List<CallData>> hashMap = new HashMap<>();
        hashMap.put(PhoneHmiConstants.KEY_CALL_STATUS_DATA, callDataList);
        mPhoneServiceEventHandler.sendMessage(mPhoneServiceEventHandler.obtainMessage(
                PhoneHmiConstants.TYPE_CALL_STATUS_APP_RESTART, hashMap));
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function called when call duration is changed
     * @param callId :  Contains the active call Id
     * @param duration : Contains the call duration
     */
    @Override
    public void notifyCallDurationChanged(int callId, long duration) {
        TraceLog.entryLog();
        mLogerInstance.info(PhoneHmiLogIds.PH_PSEL_CALL_DURATION_CHANGED_CALL_ID, callId);
        mLogerInstance.info(PhoneHmiLogIds.PH_PSEL_CALL_DURATION_CHANGED_DURATION,
                "" + duration);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "duration " + duration);
        HashMap<String, PhoneData> hashMap = new HashMap<>();
        PhoneData phoneData = new PhoneData();
        phoneData.setCallDurationDetails(callId, duration);
        hashMap.put(PhoneHmiConstants.KEY_CALL_DURATION_DATA, phoneData);
        mPhoneServiceEventHandler.sendMessage(mPhoneServiceEventHandler.obtainMessage(
                PhoneHmiConstants.TYPE_CALL_DURATION, hashMap));
        TraceLog.exitLog();
    }

    @Override
    public void notifyMuteStatusChanged() throws RemoteException {
        //do nothing
    }

    /**
     * @brief Overridden function called when call mute is changed
     * @param micMuteState : mic mute state.
     */
    @Override
    public void notifyMicMuteStatusChanged(int micMuteState) {
        TraceLog.entryLog();
        mLogerInstance.info(PhoneHmiLogIds.PH_PSEL_MUTE_STATUS_CHANGED);
        HashMap<String, Integer> hashMap = new HashMap<>();
        hashMap.put(PhoneHmiConstants.KEY_CALL_MUTE_DATA, micMuteState);
        mPhoneServiceEventHandler.sendMessage(mPhoneServiceEventHandler.obtainMessage(
                PhoneHmiConstants.TYPE_CALL_MUTE_STATUS, hashMap));
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for notifying contacts list changes.
     * @param deviceId : Contains active device Id.
     * @param contactsListSize : Size of the contacts list.
     */
    @Override
    public void notifyContactsListSizeChanged(String deviceId, int contactsListSize) {
        TraceLog.entryLog();
        mLogerInstance.info(PhoneHmiLogIds.PH_PSEL_CONTACT_LIST_SIZE_CHANGED_DEVICE_ID,
                deviceId);
        mLogerInstance.info(PhoneHmiLogIds.PH_PSEL_CONTACT_LIST_SIZE_CHANGED_SIZE,
                contactsListSize);
        HashMap<String, PhoneData> hashMap = new HashMap<>();
        PhoneData phoneData = new PhoneData();
        phoneData.setContactsListDetails(deviceId, contactsListSize);
        hashMap.put(PhoneHmiConstants.KEY_CONTACTS_DATA, phoneData);
        mPhoneServiceEventHandler.sendMessage(mPhoneServiceEventHandler.obtainMessage(
                PhoneHmiConstants.TYPE_CONTACTS_DATA_CHANGED, hashMap));
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for notifying recents list changes.
     * @param deviceId : Contains active device Id.
     * @param recentsListSize : Size of the recents list.
     */
    @Override
    public void notifyRecentsListSizeChanged(String deviceId, int recentsListSize) {
        TraceLog.entryLog();
        mLogerInstance.info(PhoneHmiLogIds.PH_PSEL_RECENTS_LIST_SIZE_CHANGED_DEVICE_ID,
                deviceId);
        mLogerInstance.info(PhoneHmiLogIds.PH_PSEL_RECENTS_LIST_SIZE_CHANGED_SIZE,
                recentsListSize);
        HashMap<String, PhoneData> hashMap = new HashMap<>();
        PhoneData phoneData = new PhoneData();
        phoneData.setRecentsListDetails(deviceId, recentsListSize);
        hashMap.put(PhoneHmiConstants.KEY_RECENTS_DATA, phoneData);
        mPhoneServiceEventHandler.sendMessage(mPhoneServiceEventHandler.obtainMessage(
                PhoneHmiConstants.TYPE_RECENTS_DATA_CHANGED, hashMap));
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden method received when Voice Recognition status is changed
     * @param vrStatus : Voice recognition status.1 if voice recognition starts else 0.
     * @throws RemoteException : To catch RemoteException
     */
    @Override
    public void notifyVoiceRecognitionStatusChange(int vrStatus) throws RemoteException {
        TraceLog.entryLog();
        mLogerInstance.info(PhoneHmiLogIds.PH_PSEL_VR_STATUS_CHANGED,
                vrStatus);
        HashMap<String, Integer> hashMap = new HashMap<>();
        hashMap.put(PhoneHmiConstants.KEY_VOICE_RECOGNITION_STATUS, vrStatus);
        mPhoneServiceEventHandler.sendMessage(mPhoneServiceEventHandler.obtainMessage(
                PhoneHmiConstants.TYPE_VOICE_RECOGNITION_STATUS_CHANGE, hashMap));
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify update in favorite contacts
     * @param deviceId : Device id of the connected phone.
     * @param favoritesList :  List of Favorite contacts
     */
    @Override
    public void notifyFavoriteUpdated(String deviceId, List<FavoriteContactData> favoritesList) {
        TraceLog.entryLog();
        mLogerInstance.info(PhoneHmiLogIds.PH_PSEL_NOTIFY_FAV_UPDATED_DEVICE_ID,
                deviceId);
        if (favoritesList == null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "List is null");
            mLogerInstance.warn(PhoneHmiLogIds.PSEL_NFV_FVRTS_LIST_NULL);
        } else {
            mLogerInstance.info(PhoneHmiLogIds.PH_PSEL_NOTIFY_FAV_UPDATED_LIST_SIZE,
                    favoritesList.size());
            HashMap<String, Object> hashMap = new HashMap<>();
            hashMap.put(PhoneHmiConstants.KEY_FAVORITE_LIST_DATA, favoritesList);
            hashMap.put(PhoneHmiConstants.KEY_DEVICE_ID, deviceId);
            mPhoneServiceEventHandler.sendMessage(mPhoneServiceEventHandler
                    .obtainMessage(PhoneHmiConstants.TYPE_SERVICE_FAVORITES_CHANGED, hashMap));
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method for notifying search finished status.
     * @param deviceId : Represents the device id.
     * @param searchText : Represents the search text.
     * @param searchResultCount : Represents the search result count.
     * @param searchType : Represents the search type.
     *                    1 for keypad search and 2 for keyboard search.
     * @throws RemoteException : To catch RemoteException
     */
    @Override
    public void notifySearchFinished(String deviceId, String searchText, int searchResultCount,
                                     int searchType) {
        TraceLog.entryLog();
        mLogerInstance.info(PhoneHmiLogIds.PH_PSEL_NOTIFY_SEARCH_FINISHED_DEVICE_ID,
                deviceId);
        mLogerInstance.info(PhoneHmiLogIds.PH_PSEL_NOTIFY_SEARCH_FINISHED,
                 new Integer[]{searchResultCount, searchType});
        PhoneUtilities.logPrivateData(PhoneHmiLogIds.PH_PSEL_PH_PSEL_NOTIFY_SEARCH_FINISHED_SEARCH_TEXT,
                searchText, Log.INFO);
        HashMap<String, PhoneData> hashMap = new HashMap<>();
        PhoneData phoneData = new PhoneData();
        phoneData.setSearchDetails(deviceId, searchText, searchResultCount, searchType);
        hashMap.put(PhoneHmiConstants.KEY_SEARCH_DATA, phoneData);
        mPhoneServiceEventHandler.sendMessage(mPhoneServiceEventHandler.obtainMessage(
                PhoneHmiConstants.TYPE_SEARCH_FINISHED, hashMap));
        TraceLog.exitLog();

    }

    /**
     * @brief Method to notify Driver Distraction eRestiction state changed
     * @param judgementType : Driver Distraction judgement Type.
     * @param restrictionState : Represents the restriction state.
     * @throws RemoteException : To catch RemoteException
     */
    @Override
    public void notifyERestrictionStateChanged(int judgementType, int restrictionState)
            throws RemoteException {
        TraceLog.entryLog();
        mLogerInstance.info(PhoneHmiLogIds.PH_PSEL_NOTIFY_DD_STATE_CHANGED,
                new Integer[]{judgementType, restrictionState});
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Restriction type : "
                + judgementType + " state " + restrictionState);
        HashMap<String, Integer> hashMap = new HashMap<>();
        hashMap.put(PhoneHmiConstants.KEY_DD_TYPE, judgementType);
        hashMap.put(PhoneHmiConstants.KEY_DD_STATUS, restrictionState);
        mPhoneServiceEventHandler.sendMessage(mPhoneServiceEventHandler.obtainMessage(
                PhoneHmiConstants.TYPE_DD_STATUS_CHANGE, hashMap));
        TraceLog.exitLog();
    }

    /**
     * @brief     Function to get the listener of tune knob scrolling right.
     * @param     stepSize : Rotated step size of tune knob.
     * @exception RemoteException : thrown when binder remote-invocation fails.
     */
    @Override
    public void notifyTuneKnobScrollRight(int stepSize) throws RemoteException {
        TraceLog.entryLog();
        mLogerInstance.info(PhoneHmiLogIds.PH_PSEL_NOTIFY_TUNE_KNOB_SCROLL_RIGHT,
                stepSize);
        HashMap<String, Integer> hashMap = new HashMap<>();
        hashMap.put(PhoneHmiConstants.KEY_KNOB_SCROLL_RIGHT, stepSize);
        mPhoneServiceEventHandler.sendMessage(mPhoneServiceEventHandler.obtainMessage(
                PhoneHmiConstants.TYPE_KNOB_SCROLL_RIGHT, hashMap));
        TraceLog.exitLog();
    }

    /**
     * @brief     Function to get the listener of tune knob scrolling left.
     * @param     stepSize : Rotated step size of tune knob.
     * @exception RemoteException : thrown when binder remote-invocation fails.
     */
    @Override
    public void notifyTuneKnobScrollLeft(int stepSize) throws RemoteException {
        TraceLog.entryLog();
        mLogerInstance.info(PhoneHmiLogIds.PH_PSEL_NOTIFY_TUNE_KNOB_SCROLL_LEFT,
                stepSize);
        HashMap<String, Integer> hashMap = new HashMap<>();
        hashMap.put(PhoneHmiConstants.KEY_KNOB_SCROLL_LEFT, stepSize);
        mPhoneServiceEventHandler.sendMessage(mPhoneServiceEventHandler.obtainMessage(
                PhoneHmiConstants.TYPE_KNOB_SCROLL_LEFT, hashMap));
        TraceLog.exitLog();
    }

    /**
     * @brief     Function to get the listener of tune knob browse enter press.
     * @exception RemoteException : thrown when binder remote-invocation fails.
     */
    @Override
    public void notifyTuneKnobBrowseEnter() throws RemoteException {
        TraceLog.entryLog();
        mLogerInstance.info(PhoneHmiLogIds.PH_PSEL_NOTIFY_TUNE_KNOB_BROWSE_ENTER);
        HashMap<String, Boolean> hashMap = new HashMap<>();
        hashMap.put(PhoneHmiConstants.KEY_KNOB_BROWSE_ENTER, true);
        mPhoneServiceEventHandler.sendMessage(mPhoneServiceEventHandler.obtainMessage(
                PhoneHmiConstants.TYPE_KNOB_BROWSE_ENTER, hashMap));
        TraceLog.exitLog();
    }

    /**
     * @brief This override method notifies any change in vehicle power state
     * @param powerState Power state
     * @throws RemoteException : thrown when binder remote-invocation fails.
     */
    @Override
    public void notifyVehiclePowerStatus(int powerState) throws RemoteException {
        TraceLog.entryLog();
        mLogerInstance.info(PhoneHmiLogIds.PH_PSEL_NOTIFY_VEHICLE_POWER_STATUS, powerState);
        HashMap<String, Integer> hashMap = new HashMap<>();
        hashMap.put(PhoneHmiConstants.KEY_POWER_STATE, powerState);
        mPhoneServiceEventHandler.sendMessage(mPhoneServiceEventHandler.obtainMessage(
                PhoneHmiConstants.TYPE_POWER_STATUS_CHANGED, hashMap));
        TraceLog.exitLog();
    }


    /**
     * @brief This callback is notified when recent list count is zero.
     * @param deviceId : Represents the device id.
     */
    @Override
    public void notifyZeroRecentList(String deviceId) {
        TraceLog.entryLog();
        mLogerInstance.info(PhoneHmiLogIds.PH_PSEL_NOTIFY_ZERO_RECENT_LIST, deviceId);
        HashMap<String, String> hashMap = new HashMap<>();
        hashMap.put(PhoneHmiConstants.KEY_DEVICE_ID, deviceId);
        mPhoneServiceEventHandler.sendMessage(mPhoneServiceEventHandler.obtainMessage(
                PhoneHmiConstants.TYPE_ZERO_RECENT_LIST, hashMap));
        TraceLog.exitLog();
    }

    /**
     * @brief This method is invoked when Emergency Data is changed
     * @param emergencyNumberData : represents emergencyNumberData.
     * @throws RemoteException : represents RemoteException.
     */
    @Override
    public void notifyEmergencyNumberChanged(List<String> emergencyNumberData) throws RemoteException {
        TraceLog.entryLog();
        if (emergencyNumberData != null) {
            mLogerInstance.info(PhoneHmiLogIds.PH_PSEL_NOTIFY_EMERGENCY_NUMBER_CHANGED,
                    emergencyNumberData.size());
        }
        HashMap<String, List<String>> hashMap = new HashMap<>();
        hashMap.put(PhoneHmiConstants.KEY_EMERGENCY_AND_TOW, emergencyNumberData);
        mPhoneServiceEventHandler.sendMessage(mPhoneServiceEventHandler.obtainMessage(
                PhoneHmiConstants.TYPE_PHONE_EMERGENCY_NUMBER, hashMap));
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to notify the missed call notification settings change.
     * @param value : represents the status of missed call notification
     * @throws RemoteException : throws RemoteException.
     */
    @Override
    public void notifyMissedCallsMessageStatus(boolean value) throws RemoteException {
        mLogerInstance.info(PhoneHmiLogIds.PH_PSEL_NOTIFY_MISSED_CALL_MESSAGE_STATUS, value);
        HashMap<String, Boolean> missedCallMessageHashMap = new HashMap<>();
        missedCallMessageHashMap.put(PhoneHmiConstants.KEY_MISSED_CALL_STATUS, value);
        mPhoneServiceEventHandler.sendMessage(mPhoneServiceEventHandler.obtainMessage(
                PhoneHmiConstants.TYPE_MISSED_CALL_MESSAGE_STATUS, missedCallMessageHashMap));
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to notify the market type change to HMI.
     * @param marketType : represents the market type.
     * @throws RemoteException : throws RemoteException.
     */
    @Override
    public void notifyMarketTypeChanged(int marketType) throws RemoteException {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "marketType :" + marketType);
        mLogerInstance.info(PhoneHmiLogIds.PH_PSEL_NOTIFY_MARKET_TYPE_CHANGED_MARKET_TYPE, marketType);
        HashMap<String, Integer> marketTypeHashMap = new HashMap<>();
        marketTypeHashMap.put(PhoneHmiConstants.KEY_MARKET_TYPE, marketType);
        mPhoneServiceEventHandler.sendMessage(mPhoneServiceEventHandler.obtainMessage(
                PhoneHmiConstants.TYPE_MARKET_STATUS_CHANGE, marketTypeHashMap));
    }

    /**
     * @brief Method to notify recent list change
     * @throws RemoteException : throws RemoteException.
     */
    @Override
    public void notifyCpRecentListChanged() throws RemoteException {
        TraceLog.entryLog();
        HashMap<String, String> hashMap = new HashMap<>();
        hashMap.put("notifyCpRecentListChanged", "notifyCpRecentListChanged");
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PSEL notifyCpRecentListChanged");
        mPhoneServiceEventHandler.sendMessage(mPhoneServiceEventHandler.obtainMessage(
                PhoneHmiConstants.TYPE_CP_RECENTS_CHANGED, hashMap));
        mLogerInstance.info(PhoneHmiLogIds.PSEL_NOTIFY_CP_RECENT_CHANGE);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify favorite list change
     * @throws RemoteException : throws RemoteException.
     */
    @Override
    public void notifyCpFavoriteListChanged() throws RemoteException {
        TraceLog.entryLog();
        HashMap<String, String> hashMap = new HashMap<>();
        hashMap.put("notifyCpFavoriteListChanged", "notifyCpFavoriteListChanged");
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PSEL notifyCpFavoriteListChanged");
        mPhoneServiceEventHandler.sendMessage(mPhoneServiceEventHandler.obtainMessage(
                PhoneHmiConstants.TYPE_CP_FAVORITE_CHANGED, hashMap));
        mLogerInstance.info(PhoneHmiLogIds.PSEL_NOTIFY_CP_FAVORITE_CHANGE);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify screen off status changed.
     * @param screenOffStatus : screen off status.
     */
    @Override
    public void notifyScreenOffStatus(int screenOffStatus) throws RemoteException {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "screenOffStatus :" + screenOffStatus);
        mLogerInstance.info(PhoneHmiLogIds.PSEL_NOTIFY_SCREEN_OFF_STATUS, screenOffStatus);
        HashMap<String, Integer> screenOffStatusHashMap = new HashMap<>();
        screenOffStatusHashMap.put(PhoneHmiConstants.KEY_SCREEN_OFF_STATUS, screenOffStatus);
        mPhoneServiceEventHandler.sendMessage(mPhoneServiceEventHandler.obtainMessage(
                PhoneHmiConstants.TYPE_SCREEN_OFF_STATUS_CHANGE, screenOffStatusHashMap));
        TraceLog.exitLog();
    }

}
