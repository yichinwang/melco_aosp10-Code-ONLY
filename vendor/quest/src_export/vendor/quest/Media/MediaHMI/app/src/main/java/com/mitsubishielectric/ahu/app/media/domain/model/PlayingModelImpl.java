/**
 * @file        PlayingModelImpl.java
 * @brief       This file contains the playing model implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.domain.model;

import static com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants.XM_TAG;

import android.os.Bundle;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.IPlayingPresenter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief   Implementation for PlayingModelImpl class.
 *          PlayingModelImpl contains the implementations required for Media Playing Model.
 */
public class PlayingModelImpl extends MediaBaseModelImpl implements IPlayingModel {

    /**
     * String to store the trace tag string.
     */
    private static final String TAG = MediaConstants.TAG;
    /**
     * Variable to store object of IPlayingPresenter
     */
    private  IPlayingPresenter mPlayingPresenter;

    /**
     * @brief PlayingModelImpl constructor
     * @param playingPresenter : object of IPlayingPresenter
     */
    public PlayingModelImpl(IPlayingPresenter playingPresenter) {
        mPlayingPresenter = playingPresenter;
        //Initialize media base model class
        initBaseModel(mPlayingPresenter);

        //Register the events to be observed
        TraceLog.log(Log.INFO, TAG, "Events add start");
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_DEVICE_CONNECT);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SOURCE_STATE_CHANGE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_TRACK_CHANGE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_CHANGE_WAVE_BAND);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_INDEXING_STATUS);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_FILE_ERROR);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SXM_SCREEN_NAVIGATION_EVENT);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_PLAYING_LIST_CHANGED);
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
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_DEVICE_CONNECT:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_DEVICE_CONNECT");
                mPlayingPresenter.onNotifyDeviceConnection((DeviceConnectionInfo) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_TRACK_CHANGE:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_TRACK_CHANGE");
                mPlayingPresenter.onNotifyTrackChange((TrackInfo) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SOURCE_STATE_CHANGE:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_SOURCE_STATE_CHANGE");
                mPlayingPresenter.onNotifySourceStateChange((SourceStateInfo) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_CHANGE_WAVE_BAND:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_CHANGE_WAVE_BAND");
                mPlayingPresenter.onWaveBandChanged((SourceStateInfo) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_INDEXING_STATUS:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_INDEXING_STATUS");
                mPlayingPresenter.onNotifyIndexingStatus((MediaIndexingStatus) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_FILE_ERROR:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_FILE_ERROR");
                mPlayingPresenter.onNotifyFileError((int) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SXM_SCREEN_NAVIGATION_EVENT :
                TraceLog.log(Log.INFO, XM_TAG,
                        "Received siriusxm AIDL_NOTIFY_SXM_SCREEN_NAVIGATION_EVENT inside playing model");
                Bundle bundle = ((Bundle) data);
                if (bundle != null) {
                    String screen = bundle.getString(SiriusXmConstants.BUNDLE_SCREEN_NAME_SXM);
                    mPlayingPresenter.sxmScreenNavigationEvent(screen);
                }
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_PLAYING_LIST_CHANGED:
                TraceLog.log(Log.INFO, TAG, "AIDL_NOTIFY_PLAYING_LIST_CHANGED");
                mPlayingPresenter.notifyCurrentPlayListChanged();
                break;
            default:
                TraceLog.log(Log.ERROR, TAG, "Event not handled");
                super.notifyEvent(event, data);
                break;
        }
        TraceLog.exitLog();
    }


    /**
     * @brief  Method to get the preset button press status.
     * @return boolean : Variable to set preset button press status.
     */
    @Override
    public boolean getPresetButtonPressStatus() {
        return getRadioHmiServiceInterface().getPresetButtonPressStatus();
    }

    /**
     * @brief Method to set the preset button press status.
     * @param presetButtonPressStatus : variable to set preset button press status.
     */
    @Override
    public void setPresetButtonPressStatus(boolean presetButtonPressStatus) {
        getRadioHmiData().setPresetButtonPressStatus(presetButtonPressStatus);
        getRadioHmiServiceInterface().setPresetButtonPressStatus(presetButtonPressStatus);
    }

    /**
     * @brief  Method to handle preset advance selection.
     * @param  presetIndex : Preset index of the item.
     * @param  stationIdInfo : Object of StationIdInfo.
     */
    @Override
    public int tunePreset(int presetIndex, StationIdInfo stationIdInfo) {
        return getRadioHmiServiceInterface().tunePreset(presetIndex, stationIdInfo);
    }

    /**
     * @brief Method to set highlighted index of preset.
     * @param index : Current highlighted index.
     */
    @Override
    public void setHighlightedIndex(int index) {
        getRadioHmiData().setHighlightedIndex(index);
        getRadioHmiServiceInterface().setPresetHighlightIndex(index);
    }

    /**
     * @brief Method to set highlighted index of preset.
     * @param screenSize : current screen size.
     */
    @Override
    public int[] getRecentSource(int screenSize) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getMediaHmiServiceInterface().getRecentSources(screenSize);
    }

    /**
     * @brief Function to invoke projection.
     */
    @Override
    public void showProjection() {
        TraceLog.entryLog();
        MediaHmiServiceInterface mediaHmiServiceInterface = getMediaHmiServiceInterface();
        if (mediaHmiServiceInterface != null) {
            mediaHmiServiceInterface.showProjection();
        } else {
            TraceLog.log(Log.WARN, TAG,
                    "PlayingModelImpl showProjection MediaHmiServiceInterface instance is null");
        }
        TraceLog.exitLog();
    }
}
