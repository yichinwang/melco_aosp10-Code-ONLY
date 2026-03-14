/**
 * @file        PlaybackControlModelImpl.java
 * @brief       This file contains the playback control model implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.domain.model.media;

import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaProgress;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaBaseModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.media.IPlaybackControlPresenter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.controller.ControllerList;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Implementation for PlaybackControlModelImpl class.
 *        PlaybackControlModelImpl contains the implementations required for Playback
 *        Control Model.
 */
public class PlaybackControlModelImpl extends MediaBaseModelImpl implements IPlaybackControlModel {

    /**
     * String to store the trace tag string.
     */
    private static final String TAG = MediaConstants.TAG;
    /**
     * Variable to store object of IPlaybackControlPresenter
     */
    private IPlaybackControlPresenter mPlaybackControlPresenter;

    /**
     * @brief Constructor for PlaybackControlModelImpl
     * @param playbackControlPresenter : object of IPlaybackControlPresenter
     */
    public PlaybackControlModelImpl(IPlaybackControlPresenter playbackControlPresenter) {
        mPlaybackControlPresenter = playbackControlPresenter;
        //Initialize media base model class
        initBaseModel(mPlaybackControlPresenter);

        //Register the events to be observed
        TraceLog.log(Log.DEBUG, TAG, "Events add start");
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_PLAY_STATUS);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SEEK_CHANGE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_DEVICE_CONNECT);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_TRACK_CHANGE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SHUFFLE_STATUS);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_REPEAT_STATUS);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_INDEXING_STATUS);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_FILE_ERROR);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SOURCE_STATE_CHANGE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_CONTROLLER_CHANGED);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_THUMB_DOWN_STATE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_THUMB_UP_STATE);
        TraceLog.log(Log.DEBUG, TAG, "Events add complete");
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
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_PLAY_STATUS:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_PLAY_STATUS");
                mPlaybackControlPresenter.onNotifyPlayStatus((int) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SEEK_CHANGE:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_SEEK_CHANGE");
                mPlaybackControlPresenter.onNotifyProgressUpdate((MediaProgress) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_DEVICE_CONNECT:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_DEVICE_CONNECT");
                mPlaybackControlPresenter.onNotifyDeviceConnection((DeviceConnectionInfo) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SHUFFLE_STATUS:
                mPlaybackControlPresenter.onNotifyShuffleStatus((int) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_REPEAT_STATUS:
                mPlaybackControlPresenter.onNotifyRepeatStatus((int) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_TRACK_CHANGE:
                mPlaybackControlPresenter.onNotifyTrackChange((TrackInfo) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_INDEXING_STATUS:
                mPlaybackControlPresenter.onNotifyIndexingStatus((MediaIndexingStatus) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_FILE_ERROR:
                mPlaybackControlPresenter.onNotifyFileError((int) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SOURCE_STATE_CHANGE:
                mPlaybackControlPresenter.onNotifySourceStateChange((SourceStateInfo) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_CONTROLLER_CHANGED:
                mPlaybackControlPresenter.onNotifyControllerChanged((ControllerList) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_THUMB_DOWN_STATE:
                mPlaybackControlPresenter.onNotifyThumbDownChanged((boolean) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_THUMB_UP_STATE:
                mPlaybackControlPresenter.onNotifyThumbUpChanged((boolean) data);
                break;

            default:
                TraceLog.log(Log.ERROR, TAG, "Event not handled");
                super.notifyEvent(event, data);
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for get current metadata Information
     * @return TrackInfo : current metadata info
     */
    @Override
    public TrackInfo getCurrentTrackInfo() {
        return getMediaHmiData().getCurrentTrackData();
    }

    /**
     * @brief Method for get current media progress
     * @return MediaProgress : currentMediaProgress
     */
    @Override
    public MediaProgress getCurrentMediaProgress() {
        return getMediaHmiData().getCurrentProgress();
    }

    /**
     * @brief Method for get shuffle status
     * @return int : shuffle status
     */
    @Override
    public int getShuffleStatus() {
        return getMediaHmiData().getShuffleStatus();
    }

    /**
     * @brief Method for get repeat status
     * @return int : repeat status
     */
    @Override
    public int getRepeatStatus() {
        return getMediaHmiData().getRepeatStatus();
    }

    /**
     * @brief Method for get current file error status
     * @return int : file error type
     */
    @Override
    public int getErrorStatus() {
        return getMediaHmiData().getErrorData();
    }

    /**
     * @brief Method for get indexing status
     * @return IndexingStatus : indexing status
     */
    @Override
    public MediaIndexingStatus getIndexingStatus() {
        return getMediaHmiData().getIndexingStatus();
    }

    /**
     * @brief Method for get thumb up state
     * @return boolean : thumb up state
     */
    @Override
    public boolean getThumbUpState() {
        return getMediaHmiData().getThumbUpState();
    }

    /**
     * @brief Method for get thumb down state
     * @return boolean : thumb down state
     */
    @Override
    public boolean getThumbDownState() {
        return getMediaHmiData().getThumbDownState();
    }

    /**
     * @brief Method for get controller list
     * @return boolean : controllerList
     */
    @Override
    public ControllerList getControllerList() {
        return getMediaHmiData().getControllerList();
    }
}
