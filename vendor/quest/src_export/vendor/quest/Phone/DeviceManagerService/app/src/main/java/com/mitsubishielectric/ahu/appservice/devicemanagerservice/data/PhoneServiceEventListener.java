/**
 * @file        PhoneServiceEventListener.java
 * @brief       This file contains the phone service event listener implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Alen John Abraham
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.INotifyHMI;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;
import java.util.List;

/**
 * @brief Implementation for PhoneServiceEventListener class. PhoneServiceEventListener contains
 *          the implementations for listening the events from Service.
 */
public class PhoneServiceEventListener extends INotifyHMI.Stub {

    /**
     * Variable to store object of PhoneServiceEventHandler
     */
    private final PhoneServiceEventHandler mPhoneServiceEventHandler;

    /**
     * Object declaration for logdog log
     */
    private LogUtility mLogUtility;

    /**
     * @brief PhoneServiceEventListener constructor
     * @param phoneServiceEventHandler : object of PhoneServiceEventHandler
     */
    PhoneServiceEventListener(PhoneServiceEventHandler phoneServiceEventHandler) {
        mPhoneServiceEventHandler = phoneServiceEventHandler;
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.DEV_MGR_SRV_FUNCTION_ID);
    }

    /**
     * @brief Overridden function called when call status is changed
     * @param callDataList : Contains call data list
     */
    @Override
    public void notifyCallStatusChanged(List<CallData> callDataList) {
        TraceLog.entryLog();
        if (callDataList != null) {
            mLogUtility.info(DeviceManagerServiceLogIds.PHONE_SERVICE_EVENT_LISTENER,
                    "notifyCallStatusChanged callDataList : " + callDataList.toString());
        }
        HashMap<String, List<CallData>> hashMap = new HashMap<>();
        hashMap.put(DeviceServiceConstants.KEY_CALL_STATUS_DATA, callDataList);
        mPhoneServiceEventHandler.sendMessage(mPhoneServiceEventHandler.obtainMessage(
                DeviceServiceConstants.TYPE_CALL_STATUS, hashMap));
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function called when call status notification called after app restarted
     */
    @Override
    public void notifyCallStatusAppRestarted(List<CallData> callList) throws RemoteException {
        //Do nothing
    }

    /**
     * @brief Overridden function called when call duration is changed
     * @param callId :  Contains the active call Id
     * @param duration : Contains the call duration
     */
    @Override
    public void notifyCallDurationChanged(int callId, long duration) {
        TraceLog.entryLog();

        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function called when call mute is changed
     */
    @Override
    public void notifyMuteStatusChanged() {
        TraceLog.entryLog();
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

        TraceLog.exitLog();

    }

    /**
     * @brief Method for notifying search finished status.
     * @param deviceId : Represents the device id.
     * @param searchText : Represents the search text.
     * @param searchResultCount : Represents the search result count.
     * @param searchType : Represents the search type.
     *                    1 for keypad search and 2 for keyboard search.
     */
    @Override
    public void notifySearchFinished(String deviceId, String searchText, int searchResultCount,
                                     int searchType) {
        TraceLog.entryLog();
        TraceLog.exitLog();

    }

    /**
     * @brief Method to notify Driver Distraction eRestiction state changed
     * @param judgementType : Driver Distraction judgement Type.
     * @param restrictionState : Represents the restriction state.
     */
    @Override
    public void notifyERestrictionStateChanged(int judgementType, int restrictionState) {
        TraceLog.entryLog();

        TraceLog.exitLog();
    }

    /**
     * @brief Function to get the listener of tune knob scrolling right.
     * @param     stepSize : Rotated step size of tune knob.
     * @exception RemoteException : thrown when binder remote-invocation fails.
     */
    @Override
    public void notifyTuneKnobScrollRight(int stepSize) throws RemoteException {
        TraceLog.entryLog();

        TraceLog.exitLog();
    }

    /**
     * @brief Function to get the listener of tune knob scrolling left.
     * @param     stepSize : Rotated step size of tune knob.
     * @exception RemoteException : thrown when binder remote-invocation fails.
     */
    @Override
    public void notifyTuneKnobScrollLeft(int stepSize) throws RemoteException {
        TraceLog.entryLog();

        TraceLog.exitLog();
    }

    /**
     * @brief Function to get the listener of tune knob browse enter press.
     * @exception RemoteException : thrown when binder remote-invocation fails.
     */
    @Override
    public void notifyTuneKnobBrowseEnter() throws RemoteException {
        TraceLog.entryLog();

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
        TraceLog.exitLog();
    }


    /**
     * @brief This callback is notified when recent list count is zero.
     * @param deviceId : Represents the device id.
     */
    @Override
    public void notifyZeroRecentList(String deviceId) {
        TraceLog.entryLog();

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

        TraceLog.exitLog();
    }

    /**
     * @brief This interface used to notify the missed call notification status.
     * @param value : represents the status of missed call notification
     * @throws RemoteException : represents RemoteException.
     */
    @Override
    public void notifyMissedCallsMessageStatus(boolean value) throws RemoteException {
        //do nothing.
    }

    /**
     * @brief method to notify recent list change
     */
    @Override
    public void notifyCpRecentListChanged() throws RemoteException {

    }

    /**
     * @brief method to notify favorite list change
     */
    @Override
    public void notifyCpFavoriteListChanged() throws RemoteException {

    }

    /**
     * @brief method to notify screen off status change.
     */
    @Override
    public void notifyScreenOffStatus(int screenOffStatus) throws RemoteException {
        //Do nothing.
    }

    /**
     * @param micMuteState : mic mute state.
     * @brief Overridden function called when call mute is changed
     */

    @Override
    public void notifyMicMuteStatusChanged(int micMuteState) {
        //Do nothing.
    }

    /**
     * @brief This interface used to notify the market type change.
     * @param marketType : represents the market type.
     */

    @Override
    public void notifyMarketTypeChanged(int marketType) throws RemoteException {
        // do nothing.
    }


}
