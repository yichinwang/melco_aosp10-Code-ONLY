/**
 * @file        SiriusxmPlaybackControlModelImpl.java
 * @brief       This file contains the playback control model implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Archana
 */

package com.mitsubishielectric.ahu.app.media.domain.model.siriusxm;

import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.keysense.MediaKeySenseManager;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaBaseModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.ISiriusxmPlaybackControlPresenter;

import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetadataInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.PlayHeadControl;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief Implementation for SiriusxmPlaybackControlModelImpl class.
 *        It contains the implementations required playback control Model.
 */
public class SiriusxmPlaybackControlModelImpl extends MediaBaseModelImpl
        implements ISiriusxmPlaybackControlModel {

    /**
     * Variable to store object of ISiriusxmPlaybackControlPresenter.
     */
    private ISiriusxmPlaybackControlPresenter mSiriusxmPlaybackControlPresenter;

    /**
     * List to store object of ChannelInfo.
     */
    private List<ChannelInfo> mChannelList = new ArrayList<>();

    /**
     * @brief Constructor for PlaybackControlModelImpl.
     * @param playbackControlPresenter : object of ISiriusxmPlaybackControlPresenter.
     */
    public SiriusxmPlaybackControlModelImpl(ISiriusxmPlaybackControlPresenter
                                                    playbackControlPresenter) {
        mSiriusxmPlaybackControlPresenter = playbackControlPresenter;
        // Initialize media base model class
        initBaseModel(mSiriusxmPlaybackControlPresenter);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_PLAY_STATE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_METADATA);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_PLAY_HEAD_CONTROL);
    }

    /**
     * @brief Method to request siriusxm seek function.
     * @param direction : seek direction NEXT/PREV.
     * @param mode : seek frequency mode.
     */
    @Override
    public void seek(int direction, int mode) {
        TraceLog.entryLog();
        getSiriusxmHmiServiceInterface().seek(direction, mode);
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called to play confirmation tone.
     * @param  toneType : Type of tone to be played.
     */
    @Override
    public void playConfirmationTone(int toneType) {
        TraceLog.entryLog();
        getSiriusxmHmiServiceInterface().playConfirmationTone(toneType);
        TraceLog.exitLog();

    }

    /**
     * @brief This method is called to play Sound effects.
     * @param toneType : Type of tone to be played.
     */
    @Override
    public void playSoundEffect(int toneType) {
        TraceLog.entryLog();
        getSiriusxmHmiServiceInterface().playSoundEffect(toneType);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get keySense value.
     * @return int : Returns keySense value.
     */
    @Override
    public int getKeySenseValue() {
        return MediaKeySenseManager.getInstance().getKeySenseEntertainmentMuteStatus();
    }

    /**
     * @brief This method is called to play alert tone.
     * @param toneType : Type of tone to be played.
     */
    @Override
    public void playAlert(int toneType) {
        TraceLog.entryLog();
        getSiriusxmHmiServiceInterface().playAlert(toneType);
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
        TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG, "hmi event: " + event);
        switch (event) {
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_PLAY_STATE:
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG, "Received siriusxm AIDL_NOTIFY_PLAY_STATE");
                mSiriusxmPlaybackControlPresenter.onNotifyPlayState((int) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_METADATA:
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG, "Received siriusxm AIDL_NOTIFY_SIRIUSXM_METADATA");
                mSiriusxmPlaybackControlPresenter.onNotifyMetaDataChange((MetadataInfo) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_PLAY_HEAD_CONTROL:
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG, "Received siriusxm AIDL_NOTIFY_PLAY_HEAD_CONTROL");
                mSiriusxmPlaybackControlPresenter.notifyPlayHeadControl((PlayHeadControl) data);
                break;

            default:
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG, "Event not handled : " + event);
                super.notifyEvent(event, data);
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called for request play state change.
     * @param  playState : Integer which should be PlayState.PLAY, PlayState.PAUSE.
     */
    @Override
    public int requestPlayState(int playState) {
        return getSiriusxmHmiServiceInterface().requestPlayState(playState);
    }

    /**
     * @brief  This method is called to get current play state saved in common info.
     * @return PlayState : The current play state integer.
     */
    @Override
    public int getCurrentPlayState() {
        return getSiriusxmHmiServiceInterface().getCurrentPlayState();
    }

    /**
     * @brief Method to set the playback controls pressed status to true or false.
     * @param pressedStatus : True or false.
     */
    @Override
    public void setPlaybackPressed(boolean pressedStatus) {
        getSiriusxmHmiData().setPlaybackPressed(pressedStatus);
    }

    /**
     * @brief  Method to get the current metadatainfo object.
     * @return MetadataInfo : Object of MetadataInfo class.
     */
    @Override
    public MetadataInfo getCurrentMetadataInfo() {
        return getSiriusxmHmiServiceInterface().getCurrentMetaData();
    }

    /**
     * @brief Method to get flag to identify whether NowPlayUpdateEvent is received from service.
     *        This flag is used to call getNewChannelIndex() API to change the channel before NowPlayUpdate is
     *        triggered in Linear tuner.
     * @return  boolean  : Returns Flag with true/false value.
     */
    @Override
    public boolean getNowPlayUpdateReceiveFlag() {
        return getSiriusxmHmiServiceInterface().getNowPlayUpdateReceiveFlag();
    }

    /**
     * @brief This method is to get current playing channel index from HmiData.
     * @return int : Returns current playing channel index.
     */
    @Override
    public int getCurrentChannelIndex() {
        return getSiriusxmHmiData().getCurrentChannelIndex();
    }

    /**
     * @brief This method is called to get channel index change if channel index = -1
     *        in Linear Tuner.-1 Occurs in case if channel list is null and not updated.
     * @return int : Return Channel index value.
     */
    @Override
    public int getCurrentChannelIndexFromEmma() {
        TraceLog.log(Log.INFO, TAG, "getCurrentChannelIndexFromEmma is called");
        return getSiriusxmHmiServiceInterface().getCurrentChannelIndex();
    }

    /**
     * @brief     Method to find nearest available channel index, in case of invalid channel number.
     * @param     seekDirection : Seek direction (next/previous).
     * @return    int : Channel index.
     * @exception NumberFormatException : Number format exception.
     */
    @Override
    public int nearChannelFinder(int seekDirection) {
        TraceLog.entryLog();
        mChannelList = getSiriusxmHmiData().getFilteredChannelList();
        String channelNumber = String.valueOf(getSiriusxmHmiData().getChannelNumber());
        if (mChannelList == null || mChannelList.isEmpty()) {
            TraceLog.log(Log.INFO, TAG, "Failed Getting Channel List");
            getSiriusxmHmiServiceInterface().intializeChannelInfoList();
            mChannelList = getSiriusxmHmiData().getChannelList();
        } else {
            TraceLog.log(Log.INFO, TAG, "Already have channel list");
        }

        TraceLog.log(Log.INFO, TAG, "Current channel number " + channelNumber);
        int channelIndex = MediaConstants.ITEM_INVALID;
        try {
            if (channelNumber != null && !channelNumber.isEmpty()) {
                long channelNum = Long.parseLong(channelNumber);
                boolean isFoundIndex = false;
                if (!mChannelList.isEmpty() && seekDirection == MediaConstants.CONST_NEXT_CHANNEL_MODE) {
                    // Seek next available channel in forward direction.
                    channelIndex = onSeekNextNearChannelFinder(channelNum, channelIndex, isFoundIndex);
                } else {
                    // Seek next available channel in backward direction.
                    channelIndex = onSeekPreviousNearChannelFinder(channelNum, channelIndex, isFoundIndex);
                }
            }
        } catch (NumberFormatException ex) {
            TraceLog.exceptionLog("On nearChannelFinder: ", ex);
        }
        TraceLog.exitLog();
        return channelIndex;
    }

    /**
     * @brief Method to find near channel when seek next .
     * @param channelNum : channel number
     * @param channelIndex : Index of channel
     * @param isFoundIndex : index of nearest channel
     * @return int : channel index
     */
    private int onSeekNextNearChannelFinder(long channelNum, int channelIndex, boolean isFoundIndex) {
        long lastChannelNumber = mChannelList.get(mChannelList.size()
                - MediaConstants.INDEX_ONE).getChannelNumber();
        int channelIndexNum = channelIndex;
        long nextChannelNum = MediaConstants.INVALID_POSITION;
        for (long index = channelNum; index <= lastChannelNumber && !isFoundIndex;
             index++) {
            for (ChannelInfo channelInfo : mChannelList) {
                nextChannelNum = channelInfo.getChannelNumber();
                if (channelInfo.getChannelNumber() == index) {
                    channelIndexNum = channelInfo.getChannelIndex();
                    isFoundIndex = true;
                    break;
                }
            }
        }
        if (nextChannelNum != channelNum) {
            channelIndexNum = channelIndexNum - MediaConstants.CONST_ONE;
        }
        return channelIndexNum;
    }

    /**
     * @brief Method to find near channel when seek previous .
     * @param channelNum : channel number
     * @param channelIndex : Index of channel
     * @param isFoundIndex : index of nearest channel
     * @return int : channel index
     */
    private int onSeekPreviousNearChannelFinder(long channelNum, int channelIndex, boolean isFoundIndex) {
        int channelIndexNum = channelIndex;
        long prevChannelNum = MediaConstants.INVALID_POSITION;
        for (long index = channelNum; index >= MediaConstants.INDEX_ZERO && !isFoundIndex; index--) {
            for (ChannelInfo channelInfo : mChannelList) {
                prevChannelNum = channelInfo.getChannelNumber();
                if (channelInfo.getChannelNumber() == index) {
                    channelIndexNum = channelInfo.getChannelIndex();
                    isFoundIndex = true;
                    break;
                }
            }
        }
        if (prevChannelNum != channelNum) {
            channelIndexNum = channelIndexNum + MediaConstants.CONST_ONE;
        }
        return channelIndexNum;
    }

    /**
     * @brief  Method for get current channel Information for siriusxm.
     * @return ChannelInfo : Currently playing channel info.
     */
    @Override
    public ChannelInfo getCurrentChannelInfo() {
        TraceLog.log(Log.INFO, TAG, "getCurrentChannelInfo is called");
        return getSiriusxmHmiServiceInterface().getCurrentChannelInfo();
    }
}
