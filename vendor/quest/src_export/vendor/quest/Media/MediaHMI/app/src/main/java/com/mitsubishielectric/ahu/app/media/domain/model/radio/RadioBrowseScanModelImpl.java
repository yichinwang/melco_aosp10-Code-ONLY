/**
 * @file RadioBrowseScanModelImpl.java
 * @brief This file contains the radio browse scan model implementation
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Sridharan N
 */

package com.mitsubishielectric.ahu.app.media.domain.model.radio;

import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaBaseModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.IRadioBrowseScanPresenter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;


/**
 * @brief Implementation for RadioBrowseScanModelImpl class.
 *        RadioBrowseScanModelImpl contains the implementations required radio browse scan model.
 */
public class RadioBrowseScanModelImpl extends MediaBaseModelImpl
        implements IRadioBrowseScanModel {

    /**
     * String to store name of tag.
     */
    private static final String TAG = MediaConstants.RADIO_TAG;

    /**
     * variable to store object of IRadioBrowseScanPresenter.
     */
    private IRadioBrowseScanPresenter mIradioBrowseScanPresenter;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * @brief RadioBrowseScanModelImpl constructor.
     * @param radioBrowseScanPresenter : object of IRadioBrowseScanPresenter.
     */
    public RadioBrowseScanModelImpl(IRadioBrowseScanPresenter radioBrowseScanPresenter) {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mIradioBrowseScanPresenter = radioBrowseScanPresenter;
        initBaseModel(mIradioBrowseScanPresenter);
        // Register hmi events here
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SCAN_PROGRESS);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SCAN_COMPLETE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_REQUEST_SCAN_STATION_LIST_COMPLETE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_STATION_CHANGE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_REQUEST_SCAN_STATION_LIST);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_CHANGE_WAVE_BAND);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_UPDATE_STATION_LIST);
        observeEvent(MediaConstants.ServiceEvent
                .AIDL_NOTIFY_REQUEST_SCAN_STATION_LIST_COMPLETE_RESULT);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_DEVICE_CONNECT);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_AUDIO_STATE_CHANGED);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_CANCEL_STATION_SCAN);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle notification from service.
     * @param event : hmi event id.
     * @param data : hmi event data.
     */
    @Override
    public void notifyEvent(int event, Object data) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_SCAN_MODEL_HMI_EVENT, event);
        switch (event) {
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_STATION_CHANGE:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_STATION_CHANGE");
                if (!getRadioHmiData().getSeekProgress() && !getRadioHmiData().getFastseekProgress()) {
                    mIradioBrowseScanPresenter.onCurrentStationChanged((StationInfo) data);
                }
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SCAN_PROGRESS:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_SCAN_PROGRESS");
                mIradioBrowseScanPresenter.onNotifyScanProgress((int) data);
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SCAN_COMPLETE:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_SCAN_COMPLETE");
                mIradioBrowseScanPresenter.onNotifyScanComplete((int) data);
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_REQUEST_SCAN_STATION_LIST_COMPLETE:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_REQUEST_SCAN_STATION_LIST_COMPLETE");
                mIradioBrowseScanPresenter.onNotifyRequestStationListComplete((int) data);
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_REQUEST_SCAN_STATION_LIST:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_REQUEST_SCAN_STATION_LIST");
                mIradioBrowseScanPresenter.onNotifyRequestStationList((List<StationInfo>) data);
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_CHANGE_WAVE_BAND:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_CHANGE_WAVE_BAND");
                mIradioBrowseScanPresenter.onWaveBandChanged((SourceStateInfo) data);
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_REQUEST_SCAN_STATION_LIST_COMPLETE_RESULT:
                TraceLog.log(Log.INFO, TAG, "Received SCAN_STATION_LIST_COMPLETE_RESULT");
                mIradioBrowseScanPresenter.onRequestScanStationListComplete(0, (int) data);
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_UPDATE_STATION_LIST:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_UPDATE_STATION_LIST");
                mIradioBrowseScanPresenter.onUpdateStationList((int) data);
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_DEVICE_CONNECT:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_DEVICE_CONNECT");
                DeviceConnectionInfo deviceConnectionInfo = (DeviceConnectionInfo) data;
                if (deviceConnectionInfo == null) {
                    mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "deviceConnectionInfo");
                    break;
                }
                int connectionStatus = deviceConnectionInfo.getConnectionStatus();
                int connectedSourceId = deviceConnectionInfo.getSourceType();
                // Cancel station list scan if new device is connected while auto play mode is on.
                if (connectionStatus == Constants.ConnectionStatus.CONNECTED
                        && (connectedSourceId == Constants.SourceType.USB1
                        || connectedSourceId == Constants.SourceType.USB2
                        || connectedSourceId == Constants.SourceType.AUX)) {
                    if (getMediaHmiSettingsServiceInterface()
                            .getAutoPlaySettings() == Constants.AutoPlayStatus.AUTO_PLAY_ON) {
                        mIradioBrowseScanPresenter.onRequestScanStationListCancel();
                    }
                }
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_CANCEL_STATION_SCAN:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_CANCEL_STATION_SCAN");
                mIradioBrowseScanPresenter.onRequestScanStationListCancel();
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_AUDIO_STATE_CHANGED:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_AUDIO_STATE_CHANGED");
                int audioState = (int) data;
                TraceLog.log(Log.INFO, TAG, "audioState: " + audioState);
                break;

            default:
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Event not handled");
                super.notifyEvent(event, data);
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called request the station list scan.
     * @param  sortMode : Sort mode of station list
     * @return int : returns the requestScanStationList call status.
     */
    @Override
    public int requestScanStationList(int sortMode) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getRadioHmiServiceInterface().requestScanStationList(sortMode);
    }

    /**
     * @brief get the preset list from service.
     * @return List : preset info list.
     */
    @Override
    public List<PresetInfo> getPresetList() {
        return getRadioHmiData().getPresetList();
    }

    /**
     * @brief Method to cancel the request which we pass to get scan list.
     * @return int : return status.
     */
    @Override
    public int cancelRequestScanStationList() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getRadioHmiServiceInterface().cancelRequestScanStationList();
    }

    /**
     * @brief  This method is called to tune to a station.
     * @param  stationIdInfo : Instance of StationIdInfo for tuning.
     * @return int : Tune station call status.
     */
    @Override
    public int tuneService(StationIdInfo stationIdInfo) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getRadioHmiServiceInterface().tuneService(stationIdInfo);
    }

    /**
     * @brief Method to request the state of audio ie,Mute On or Mute Off.
     * @return int : Mute state either mute on or mute off.
     */
    @Override
    public int requestRadioMuteState() {
        return getRadioHmiServiceInterface().requestRadioMuteState();
    }

    /**
     * @brief Method to changing the audio mute state.
     * @param state : Mute state either mute on or mute off.
     */
    @Override
    public void changeRadioMute(int state) {
        TraceLog.entryLog();
        getRadioHmiServiceInterface().changeRadioMute(state);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set highlighted index of preset.
     * @param index : Current highlighted index.
     */
    @Override
    public void setHighlightedIndex(int index) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_SCAN_MODEL_HIGHLIGHTED_INDEX, index);
        getRadioHmiData().setHighlightedIndex(index);
        getRadioHmiServiceInterface().setPresetHighlightIndex(index);
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called to request the station list.
     * @param  band : Band name.
     * @param  index : Start index of the list item
     * @param  size : Total list item count required
     * @param  sortMode : Sort mode of station list
     */
    @Override
    public void requestGetStationList(int band, int index, int size, int sortMode) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_SCAN_MODEL_GET_STATION_LIST,
                new Integer[]{band, index, size});
        getRadioHmiServiceInterface().requestGetStationList(band, index, size, sortMode);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the lowest preset index status.
     * @param presetButtonPressStatus : Variable to set preset browse list press status.
     */
    @Override
    public void setLowestIndexPreset(boolean presetButtonPressStatus) {
        TraceLog.entryLog();
        getRadioHmiData().setLowestIndexPreset(presetButtonPressStatus);
        getRadioHmiServiceInterface().setFindLowestHighlightIndexStatus(presetButtonPressStatus);
        getRadioHmiData().setTouchedPresetItemPosition(MediaConstants.INVALID_POSITION);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set status while item select from browse.
     * @param stationSelectStatus : status of browse select.
     */
    @Override
    public void setStationSelectFromBrowse(boolean stationSelectStatus) {
        getRadioHmiData().setStationSelectFromBrowse(stationSelectStatus);
    }

    /**
     * @brief Method to set the source which is selected.
     * @param source : Source of the selected item in preset/favorite.
     */
    @Override
    public void setSelectedSource(int source) {
        TraceLog.entryLog();
        getRadioHmiData().setSelectedSource(source);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to filter station list.
     * @param bandDab  : Radio band.
     * @return int     : Response value.
     */
    @Override
    public int clearFilteredStationList(int bandDab) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_SCAN_MODEL_GET_STATION_LIST,
                new Integer[]{bandDab});
        int response = getRadioHmiServiceInterface().clearFilteredStationList(bandDab);
        TraceLog.exitLog();
        return response;
    }

    /**
     * @brief Method  called for getting updated station list.
     */
    public void onRefreshListButtonPressed() {
        getRadioHmiServiceInterface().onRefreshButtonPressed();
    }

    /**
     * @brief  Method to get the reception status.
     * @return int : Status of the reception.
     */
    @Override
    public int getReceptionStatus() {
        return getRadioHmiData().getRadioStationInfo().getReception();
    }

}
