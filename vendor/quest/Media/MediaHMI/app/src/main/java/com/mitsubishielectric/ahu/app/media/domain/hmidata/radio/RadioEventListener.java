/**
 * @file      RadioEventListener.java
 * @brief     This file contains the radio service event listener implementation
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Jasla MP
 */

package com.mitsubishielectric.ahu.app.media.domain.hmidata.radio;

import static com.mitsubishielectric.ahu.app.media.domain.hmidata.media.IMediaServiceRequests.TAG;

import android.os.Bundle;
import android.os.Message;
import android.os.Parcelable;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.DabHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceEventHandler;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.EpgInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioServiceCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief Implementation for RadioEventListener class.
 *        RadioEventListener contains the implementations for listening the events from Service
 *        for radio.
 */
public class RadioEventListener extends IRadioServiceCallback.Stub {

    /**
     * Variable to store object of ServiceEventHandler.
     */
    private ServiceEventHandler mServiceEventHandler;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * @brief RadioEventListener constructor.
     * @param serviceEventHandler : Object of ServiceEventHandler.
     */
    public RadioEventListener(ServiceEventHandler serviceEventHandler) {
        mServiceEventHandler = serviceEventHandler;
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
    }

    /**
     * @brief Callback from radio service to notify radio band is changed.
     * @param stationInfo : StationInfo object.
     * @exception RemoteException : remote exception.
     */
    @Override
    public void onWaveBandChanged(StationInfo stationInfo) throws RemoteException {
        TraceLog.entryLog();
        if (stationInfo != null) {
            mLogUtility.info(MediaHmiLogIds.RADIO_EVENT_LISTENER_WAVE_BAND_CHANGED, stationInfo.toString());
            TraceLog.log(Log.INFO, MediaConstants.RADIO_TAG, "band  : " + stationInfo.toString());
            SourceStateInfo sourceStateInfo = new SourceStateInfo(stationInfo.getBandMode());
            Message msg = mServiceEventHandler.obtainMessage(
                    MediaConstants.ServiceEvent.AIDL_NOTIFY_CHANGE_WAVE_BAND,
                    sourceStateInfo
            );
            mServiceEventHandler.sendMessage(msg);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Callback from radio service to notify station change and it contains metadata.
     * @param stationInfo : Instance of StationInfo which contains the station details.
     * @exception RemoteException : Remote exception.
     */
    @Override
    public void onCurrentStationChanged(StationInfo stationInfo) throws RemoteException {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_EVENT_LISTENER_CURRENT_STATION_CHANGED, stationInfo.toString());

        Message msg = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_STATION_CHANGE, stationInfo);
        mServiceEventHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief Callback from radio service to send radio metadata.
     * @param metaInfo : Instance of MetaInfo which contains the station metadata.
     * @exception RemoteException : Remote exception.
     */
    @Override
    public void onMetaDataChanged(MetaInfo metaInfo) throws RemoteException {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_EVENT_LISTENER_META_DATA_CHANGED, metaInfo.toString());

        Message msg = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_METADATA, metaInfo);
        mServiceEventHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief Callback from radio service to notify seek is completed.
     * @param result : Seek status success or cancelled.
     * @param stationInfo : Current station information.
     * @exception RemoteException : Remote exception.
     */
    @Override
    public void onSeekComplete(int result, StationInfo stationInfo) throws RemoteException {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_EVENT_LISTENER_ON_SEEK_COMPLETE, result);

        Bundle bundle = new Bundle();
        bundle.putInt(MediaConstants.BUNDLE_RESULT, result);
        bundle.putParcelable(MediaConstants.BUNDLE_STATION_INFO, stationInfo);
        Message msg = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_SEEK_COMPLETE, bundle);
        mServiceEventHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief Callback from radio service to notify tune is completed.
     * @param stationInfo : Instance of StationInfo which contains the station details.
     * @exception RemoteException : Remote exception.
     */
    @Override
    public void onTuneComplete(StationInfo stationInfo) throws RemoteException {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_EVENT_LISTENER_ON_TUNE_COMPLETE, stationInfo.toString());

        Message msg = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_COMPLETE, stationInfo);
        mServiceEventHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief Callback from radio service to notify scan is completed.
     * @param result : Scan status success or cancelled.
     * @param stationInfo : Current station information.
     * @exception RemoteException : Remote exception.
     */
    @Override
    public void onTuneScanComplete(int result, StationInfo stationInfo) throws RemoteException {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_EVENT_LISTENER_ON_TUNE_SCAN_COMPLETE, result);
        Bundle bundle = new Bundle();
        bundle.putInt(MediaConstants.BUNDLE_RESULT, result);
        bundle.putParcelable(MediaConstants.BUNDLE_STATION_INFO, stationInfo);
        Message msg = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_SCAN_COMPLETE,
                bundle);
        mServiceEventHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is notified when a receivable station is detected during Scan
     * @param stationInfo : Current station information.
     * @exception RemoteException : Remote exception.
     */
    @Override
    public void onTuneScanContinue(StationInfo stationInfo) throws RemoteException {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_EVENT_LISTENER_TUNE_SCAN_CONTINUE, stationInfo.toString());

        Message msg = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_SCAN_CONTINUE, stationInfo);
        mServiceEventHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief Callback from radio service to notify to update station list.
     * @param listSize : New station list size.
     * @exception RemoteException : Remote exception.
     */
    @Override
    public void onUpdateStationList(int listSize) throws RemoteException {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_EVENT_LISTENER_STATION_LIST_SIZE, listSize);

        Message msg = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_UPDATE_STATION_LIST, listSize);
        mServiceEventHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief Callback from radio service to notify scan is in progress .
     * @param progress : Station list scan progress.
     * @exception RemoteException : remote exception.
     */
    @Override
    public void onNotifyScanProgress(int progress) throws RemoteException {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_EVENT_LISTENER_STATION_LIST_SCAN_PROGRESS, progress);

        Message msg = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_SCAN_PROGRESS, progress);
        mServiceEventHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief Callback from radio service to request station list is completed.
     * @param result : Station list scan status.
     * @exception RemoteException : remote exception.
     */
    @Override
    public void onRequestStationListComplete(int result) throws RemoteException {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_EVENT_LISTENER_STATION_LIST_COMPLETE, result);

        Message msg = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_REQUEST_SCAN_STATION_LIST_COMPLETE,
                result);
        mServiceEventHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief Callback from radio service to notify tuner initialize .
     * @exception RemoteException : remote exception.
     */
    @Override
    public void onTunerInitialize() throws RemoteException {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "on onTunerInitialize");
        StationInfo stationInfo = ServiceInterfaceManager.getInstance()
                .getRadioHmiServiceInterface().getCurrentStationInfo();
        if (stationInfo != null) {
            Message msg = mServiceEventHandler.obtainMessage(
                    MediaConstants.ServiceEvent.AIDL_NOTIFY_STATION_CHANGE, stationInfo);
            mServiceEventHandler.sendMessage(msg);
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "Stationinfo is null");
            TraceLog.log(Log.INFO, TAG, "Stationinfo is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Callback from radio service to notify preset changed.
     * @param band : radio band.
     * @param index : preset add/delete status.
     * @param presetInfo : Preset information.
     * @exception RemoteException : remote exception.
     */
    @Override
    public void onPresetChanged(int band, int index, PresetInfo presetInfo)
            throws RemoteException {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_EVENT_LISTENER_PRESET_CHANGED, new Integer[]{band, index});

        Message msg = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_PRESET_CHANGE, index);
        mServiceEventHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief Callback from radio service to notify request station list .
     * @param startIndex : start index of station list.
     * @param stationList : station list.
     * @exception RemoteException : remote exception.
     */
    @Override
    public void onNotifyRequestStationList(int startIndex,
                                           List<StationInfo> stationList) throws RemoteException {
        TraceLog.entryLog();
        if (stationList != null) {
            mLogUtility.info(MediaHmiLogIds.RADIO_EVENT_LISTENER_REQUEST_STATION_LIST,
                    stationList.size());
            TraceLog.log(Log.INFO, TAG, "onNotifyRequestStationList in DAB All List Fragment : "
                    + stationList.size());
        }
        Message msg = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_REQUEST_SCAN_STATION_LIST, stationList);
        mServiceEventHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief Callback from radio service to notify when no alternative station of current
     *        station is found for a certain period of time after tuning.
     * @exception RemoteException   : Remote exception.
     */
    @Override
    public void onFailedServiceFollowing() throws RemoteException {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "on onFailedServiceFollowing");
        TraceLog.exitLog();
    }

    /**
     * @brief Callback from radio service to notify station list scan complete.
     * @param result : station list request result.
     * @param listSize : station list size.
     * @exception RemoteException : remote exception.
     */
    @Override
    public void onRequestScanStationListComplete(int result, int listSize)
            throws RemoteException {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_EVENT_LISTENER_REQUEST_STATION_SCAN_COMPLETE,
                listSize);

        Message msg = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_REQUEST_SCAN_STATION_LIST_COMPLETE_RESULT,
                listSize);
        mServiceEventHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief Callback from radio service to notify update in station list item.
     * @param index : list number of the updated station.
     * @param stationInfo : current station information.
     * @exception RemoteException : remote exception.
     */
    @Override
    public void onUpdateStationListItem(int index, StationInfo stationInfo)
            throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get the listener object
     * @return current instance of RadioEventListener
     */
    public IRadioServiceCallback getRadioServiceListener() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return this;
    }

    /**
     * @brief  Callback from radio service to notify change in radio band.
     * @param  radioActive : Radio is active or not.
     * @throws RemoteException : remote exception.
     */
    @Override
    public void onRadioActiveChanged(boolean radioActive) throws RemoteException {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_EVENT_LISTENER_RADIO_ACTIVE_CHANGED, radioActive);

        Message msg = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_ACTIVE_CHANGED, radioActive);
        mServiceEventHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief This callback is notified when the audio paused or resumed.
     * @param audioState : Audio state pause or resume.
     */
    @Override
    public void onAudioStateChanged(int audioState) throws RemoteException {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_EVENT_LISTENER_AUDIO_STATE_CHANGED, audioState);

        Message msg = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_AUDIO_STATE_CHANGED, audioState);
        mServiceEventHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief This callback is notified when cancel radio station scan is called.
     */
    @Override
    public void onRequestScanStationListCancel() throws RemoteException {
        TraceLog.entryLog();
        Message msg = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_CANCEL_STATION_SCAN);
        mServiceEventHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief This callback is notified when Radio FW fails.
     */
    @Override
    public void onRadioDisconnected() throws RemoteException {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "on onRadioDisconnected");
        TraceLog.exitLog();
    }

    /**
     * @brief This callback is notified when phone call state change.
     * @param callState : Phone call state.
     */
    @Override
    public void onPhoneCallStateChanged(boolean callState) throws RemoteException {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_EVENT_LISTENER_PHONE_CALL_STATE_CHANGED, callState);
        Message msg = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_PHONE_CALL_STATE_CHANGE, callState);
        mServiceEventHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief This callback is notified when radio personal account ready.
     */
    @Override
    public void onRadioPersonalAccountReady() throws RemoteException {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "onRadioPersonalAccountReady");
        mLogUtility.info(MediaHmiLogIds.RADIO_EVENT_LISTENER_RADIO_PERSONAL_ACCOUNT_READY);
        Message msg = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_PERSONAL_ACCOUNT_READY);
        mServiceEventHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief This callback is notified when EPG change updated.
     * @param reason : Reason for EPG update
     * @param serviceId : Station id of notified EPG
     * @param epgs : Updated EPG list
     */
    @Override
    public void onCurrentEpgChanged(int reason, StationIdInfo serviceId, List<EpgInfo> epgs) throws RemoteException {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_EVENT_LISTENER_RADIO_EPG_UPDATE);
        Bundle bundle = new Bundle();
        bundle.putInt(MediaConstants.BUNDLE_EPG_REASON, reason);
        bundle.putParcelable(MediaConstants.BUNDLE_SERVICE_ID, serviceId);
        bundle.putParcelableArrayList(RadioConstants.BUNDLE_EPG_LIST, (ArrayList<? extends Parcelable>) epgs);
        Message msg = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_EPG_LIST_UPDATE, bundle);
        mServiceEventHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is to notify time format change.
     * @param timeFormat : updated time format.
     */
    @Override
    public void onTimeFormatChanged(int timeFormat) {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.RADIO_EVENT_LISTENER_TIME_FORMAT, timeFormat);
        Message msg = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_TIME_FORMAT_CHANGE, timeFormat);
        mServiceEventHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief This callback is notified when AF status changed.
     */
    @Override
    public void onAFStatusChanged(int afStatus) throws RemoteException {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "onAFStatusChanged" + afStatus);
        Message msg = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_AF_STATUS_CHANGED, afStatus);
        mServiceEventHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is to show keysense popup in radio
     * @param keySenseStatus : Keysense status.
     */
    @Override
    public void notifyKeySensePopupStatus(int keySenseStatus) {
        Message msg = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_KEYSENSE_POPUP, keySenseStatus);
        mServiceEventHandler.sendMessage(msg);
    }
}

