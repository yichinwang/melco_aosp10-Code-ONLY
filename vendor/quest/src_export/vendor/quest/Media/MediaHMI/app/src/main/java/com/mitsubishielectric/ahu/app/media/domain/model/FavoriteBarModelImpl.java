/**
 * @file        FavoriteBarModelImpl.java
 * @brief       This file contains the favorite bar model implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Kiran
 */

package com.mitsubishielectric.ahu.app.media.domain.model;

import android.os.Bundle;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.keysense.MediaKeySenseManager;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.IFavoriteBarPresenter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Implementation for FavoriteBarModelImpl class.
 *        FavoriteBarModelImpl contains the implementations required for favorite bar Model.
 */
public class FavoriteBarModelImpl extends MediaBaseModelImpl implements IFavoriteBarModel {

    /**
     * String to store the trace tag string.
     */
    private static final String TAG = MediaConstants.TAG;
    /**
     * variable to store object of IFavoriteBarPresenter
     */
    private IFavoriteBarPresenter mFavoriteBarPresenter;

    /**
     * @brief FavoriteBarModelImpl constructor
     * @param favoriteBarPresenter : object of IFavoriteBarPresenter
     */
    public FavoriteBarModelImpl(IFavoriteBarPresenter favoriteBarPresenter) {
        mFavoriteBarPresenter = favoriteBarPresenter;
        //Initialize media base model class
        initBaseModel(mFavoriteBarPresenter);

        //Register the events to be observed
        TraceLog.log(Log.INFO, TAG, "Events add start");
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SOURCE_STATE_CHANGE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_FAVORITE_CHANGE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_CHANGE_WAVE_BAND);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_DEVICE_CONNECT);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_SEEK_COMPLETE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_COMPLETE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_SCAN_COMPLETE);
        TraceLog.log(Log.INFO, TAG, "Events add complete");
    }

    /**
     * @brief Method to handle notification from service
     * @param event : service event id
     * @param data : service event data
     */
    @Override
    public void notifyEvent(int event, Object data) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "event:" + event);
        switch (event) {
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SOURCE_STATE_CHANGE:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_SOURCE_STATE_CHANGE");
                mFavoriteBarPresenter.onNotifySourceStateChange((SourceStateInfo) data);
                SourceStateInfo sourceStateInfo = (SourceStateInfo) data;
                getRadioHmiData().setSelectedSource(sourceStateInfo.getSourceType());
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_FAVORITE_CHANGE:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_FAVORITE_CHANGE");
                mFavoriteBarPresenter.onNotifyFavoriteChange((int[]) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_CHANGE_WAVE_BAND:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_CHANGE_WAVE_BAND");
                mFavoriteBarPresenter.onWaveBandChanged((SourceStateInfo) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_DEVICE_CONNECT:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_DEVICE_CONNECT");
                mFavoriteBarPresenter.onNotifyDeviceConnection((DeviceConnectionInfo) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_SEEK_COMPLETE:
                Bundle bundle = (Bundle) data;
                int result = bundle.getInt(MediaConstants.BUNDLE_RESULT);
                StationInfo stationInfo = bundle.getParcelable(MediaConstants.BUNDLE_STATION_INFO);
                mFavoriteBarPresenter.onSeekComplete(result, stationInfo);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_COMPLETE:
                mFavoriteBarPresenter.onTuneComplete((StationInfo) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_SCAN_COMPLETE:
                Bundle bundle1 = (Bundle) data;
                int resultStatus = bundle1.getInt(MediaConstants.BUNDLE_RESULT);
                StationInfo stationInfoObj = bundle1.getParcelable(MediaConstants
                        .BUNDLE_STATION_INFO);
                mFavoriteBarPresenter.onTuneScanComplete(resultStatus, stationInfoObj);
                break;

            default:
                TraceLog.log(Log.ERROR, TAG, "Event not handled");
                super.notifyEvent(event, data);
                break;

        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to change radio/media source.
     * @param sourceType : Represent type of source
     */
    @Override
    public void switchSource(int sourceType) {
        TraceLog.entryLog();
        if (MediaKeySenseManager.getInstance().getKeySenseEntertainmentMuteStatus()
                != MediaConstants.KeySenseMuteStatus.MUTE_ON) {
            getMediaHmiServiceInterface().switchSource(sourceType);
        } else {
            MediaKeySenseManager.getInstance().showKeySenseEntertainmentMutePopup();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get fast seek scroll status.
     * @return boolean : Status of fast seek scroll.
     */
    @Override
    public boolean getFastSeekScrollStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getRadioHmiServiceInterface().getFastSeekProgressStatus();
    }

    /**
     * @brief Method to set fast seek scroll status.
     * @param scrollStatus : fast seek scroll status.
     */
    @Override
    public void setFastSeekScrollStatus(boolean scrollStatus) {
        getRadioHmiData().setFastSeekScrollStatus(scrollStatus);
    }

    /**
     * @brief  This method is called to stop the station seek. When this method is called
     *          seeking will be cancelled and the last detected station will be tuned.
     * @return int : returns the stopSeek status.
     */
    @Override
    public int stopSeek() {
        return getRadioHmiServiceInterface().stopSeek();
    }

    /**
     * @brief  Method to get the seek progress.
     * @return boolean : status of the seek.
     */
    @Override
    public boolean getSeekProgress() {
        return getRadioHmiServiceInterface().getSeekProgressStatus();
    }

    /**
     * @brief  Method to set the seek progress.
     * @param  seekProgress : status of the seek.
     */
    @Override
    public void setSeekProgress(boolean seekProgress) {
        getRadioHmiData().setSeekProgress(seekProgress);
    }

    /**
     * @brief Method to request stop fast seek.
     */
    @Override
    public void stopTuneScan() {
        TraceLog.entryLog();
        getRadioHmiServiceInterface().stopTuneScan();
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called to cancel the station seek. When this method is called
     *         seeking will be cancelled and the station at the start of the seek will be tuned.
     * @return int : returns the cancelSeek status.
     */
    @Override
    public int cancelSeek() {
        return getRadioHmiServiceInterface().cancelSeek();
    }

    /**
     * @brief This is method to store the preset items touched position.
     * @param position : Preset item touch position.
     */
    @Override
    public void setTouchedPresetItemPosition(int position) {
        getRadioHmiData().setTouchedPresetItemPosition(position);
    }

    /**
     * @brief Method to set the preset browse list press status.
     * @param presetButtonPressStatus : Variable to set preset browse list press status.
     */
    @Override
    public void setLowestIndexPreset(boolean presetButtonPressStatus) {
        getRadioHmiData().setLowestIndexPreset(presetButtonPressStatus);
        getRadioHmiServiceInterface().setFindLowestHighlightIndexStatus(presetButtonPressStatus);
    }

    /**
     * @brief Method to get the selected source.
     * @return int : Source of the selected item in preset/favorite.
     */
    @Override
    public int getSelectedSource() {
        return getRadioHmiData().getSelectedSource();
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
     * @brief Method to cancel fast seek.
     */
    @Override
    public void cancelTuneScan() {
        getRadioHmiServiceInterface().cancelTuneScan();
    }

    /**
     * @brief Method to show projection.
     */
    @Override
    public void showProjection() {
        getMediaHmiServiceInterface().showProjection();
    }

    /**
     * @brief Method to get A2DP Connection status.
     * @param sourceType : Source type for which connection status to be fetched.
     */
    @Override
    public int getA2dpConnectionStatus(int sourceType) {
        return getMediaHmiServiceInterface().getA2dpConnectionStatus(sourceType);
    }
}
