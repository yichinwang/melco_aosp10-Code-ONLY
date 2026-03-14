/**
 * @file PlaybackControlPresenterImpl.java
 * @brief This file contains the playback control presenter implementation
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Syamlal
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.media;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaProgress;
import com.mitsubishielectric.ahu.app.media.domain.model.media.IPlaybackControlModel;
import com.mitsubishielectric.ahu.app.media.domain.model.media.PlaybackControlModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.MediaBasePresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.media.IPlaybackControlView;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.SeekInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.controller.ControllerList;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Implementation of Playback Control Presenter class.
 *          PlaybackControlPresenterImpl class contain implementation for Playback Control
 *          Presenter class.
 */
public class PlaybackControlPresenterImpl extends MediaBasePresenterImpl
        implements IPlaybackControlPresenter {

    /**
     * variable store object of IPlaybackControlView
     */
    private IPlaybackControlView mPlaybackControlView;
    /**
     * variable store object of IPlaybackControlModel
     */
    private IPlaybackControlModel mPlaybackControlModel;

    /**
     * @brief PlaybackControlPresenterImpl constructor
     * @param playbackControlView : object of IPlaybackControlView
     */
    public PlaybackControlPresenterImpl(IPlaybackControlView playbackControlView) {
        mPlaybackControlView = playbackControlView;
        mPlaybackControlModel = new PlaybackControlModelImpl(this);
        //Initialize media base presenter class
        initBasePresenter(mPlaybackControlView, mPlaybackControlModel);
    }

    /**
     * @brief Method to request play track
     */
    @Override
    public void play() {
        TraceLog.entryLog();
        mPlaybackControlModel.play();
        TraceLog.exitLog();
    }

    /**
     * @breif Method to request play with touch action.
     * @param pressAction : touch action.
     */
    @Override
    public void playPressAction(int pressAction) {
        TraceLog.entryLog();
        mPlaybackControlModel.playPressAction(pressAction);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to request pause track
     */
    @Override
    public void pause() {
        TraceLog.entryLog();
        mPlaybackControlModel.pause();
        TraceLog.exitLog();
    }

    /**
     * @breif Method to request pause with touch action.
     * @param pressAction : touch action.
     */
    @Override
    public void pausePressAction(int pressAction) {
        TraceLog.entryLog();
        mPlaybackControlModel.pausePressAction(pressAction);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to request skip
     * @param direction : skip direction(NEXT/PREV)
     * @param skipCount : skip count
     */
    @Override
    public void skip(int direction, int skipCount) {
        TraceLog.entryLog();
        mPlaybackControlModel.skip(direction, skipCount);
        TraceLog.exitLog();
    }

    /**
     * Method to request forwardRewindSkip
     * direction : skip direction(REWIND/FORWARD)
     */
    @Override
    public void forwardRewindSkip(int direction) {
        TraceLog.entryLog();
        mPlaybackControlModel.forwardRewindSkip(direction);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to request next/fastforward with press status
     * @param pressAction : touch action
     */
    @Override
    public void nextPressAction(int pressAction) {
        TraceLog.entryLog();
        mPlaybackControlModel.nextPressAction(pressAction);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to request previous/fastrewind with press status
     * @param pressAction : touch action
     */
    @Override
    public void previousPressAction(int pressAction) {
        TraceLog.entryLog();
        mPlaybackControlModel.previousPressAction(pressAction);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set shuffle status
     * @param shuffleStatus : shuffleStatus[OFF/ON/NOT SUPPORTED]
     */
    @Override
    public void setShuffleStatus(int shuffleStatus) {
        TraceLog.entryLog();
        mPlaybackControlModel.setShuffleStatus(shuffleStatus);
        TraceLog.exitLog();
    }

    /**
     * @breif Method to set shuffle status with touch action.
     * @param shuffleStatus : shuffle status.
     * @param pressAction : touch action.
     */
    @Override
    public void setShuffleStatusPressAction(int shuffleStatus, int pressAction) {
        TraceLog.entryLog();
        mPlaybackControlModel.setShuffleStatusPressAction(shuffleStatus, pressAction);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set repeat status
     * @param repeatStatus : repeatStatus(OFF/SONG/ALL/NOT SUPPORTED)
     */
    @Override
    public void setRepeatStatus(int repeatStatus) {
        TraceLog.entryLog();
        mPlaybackControlModel.setRepeatStatus(repeatStatus);
        TraceLog.exitLog();
    }

    /**
     * @breif Method to set repeat status with touch action.
     * @param repeatStatus : repeat status.
     * @param pressAction : touch action.
     */
    @Override
    public void setRepeatStatusPressAction(int repeatStatus, int pressAction) {
        TraceLog.entryLog();
        mPlaybackControlModel.setRepeatStatusPressAction(repeatStatus, pressAction);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to request jump
     * @param seekTime : seek time
     */
    @Override
    public void jumpToPosition(int seekTime) {
        TraceLog.entryLog();
        mPlaybackControlModel.jumpToPosition(seekTime);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to request fast forward/rewind
     * @param seekInfo : contains seek status, seek direction
     */
    @Override
    public void seekMedia(SeekInfo seekInfo) {
        TraceLog.entryLog();
        mPlaybackControlModel.seekMedia(seekInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get shuffle status
     * @return shuffleStatus: shuffle status
     */
    @Override
    public int getShuffleStatus() {
        return mPlaybackControlModel.getShuffleStatus();
    }

    /**
     * @brief Method to get repeatStatus
     * @return repeatStatus: repeat Status
     */
    @Override
    public int getRepeatStatus() {
        return mPlaybackControlModel.getRepeatStatus();
    }

    /**
     * @brief Method to get indexingStatus
     * @return IndexingStatus: indexing Status
     */
    @Override
    public MediaIndexingStatus getIndexingStatus() {
        return mPlaybackControlModel.getIndexingStatus();
    }

    /**
     * @brief Method to get current track info
     * @return TrackInfo: Track info
     */
    @Override
    public TrackInfo getCurrentTrackInfo() {
        return mPlaybackControlModel.getCurrentTrackInfo();
    }

    /**
     * Method to show KeySense Entertainment Mute Popup.
     */
    @Override
    public void showKeySenseEntertainmentMutePopup() {
        TraceLog.entryLog();
        mPlaybackControlModel.showKeySenseEntertainmentMutePopup();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get media progress
     * @return MediaProgress: Media progress
     */
    @Override
    public MediaProgress getCurrentMediaProgress() {
        return mPlaybackControlModel.getCurrentMediaProgress();
    }

    /**
     * @brief Callback method to notify play status
     * @param playStatus : current play status
     */
    @Override
    public void onNotifyPlayStatus(int playStatus) {
        TraceLog.entryLog();
        mPlaybackControlView.onNotifyPlayStatus(playStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Callback method to notify controller list change
     * @param controllerList : current controller list
     */
    @Override
    public void onNotifyControllerChanged(ControllerList controllerList) {
        TraceLog.entryLog();
        mPlaybackControlView.onNotifyControllerChanged(controllerList);
        TraceLog.exitLog();
    }

    /**
     * @brief Callback method to notify thumbUp Change
     * @param thumbUpState : Thumb up status
     */
    @Override
    public void onNotifyThumbUpChanged(boolean thumbUpState) {
        TraceLog.entryLog();
        mPlaybackControlView.onNotifyThumbUpChanged(thumbUpState);
        TraceLog.exitLog();
    }

    /**
     * @brief Callback method to notify thumbDown Change
     * @param thumbDownState :thumb down status
     */
    @Override
    public void onNotifyThumbDownChanged(boolean thumbDownState) {
        TraceLog.entryLog();
        mPlaybackControlView.onNotifyThumbDownChanged(thumbDownState);
        TraceLog.exitLog();
    }

    /**
     * @brief Callback method to notify progress update
     * @param mediaProgress : current media progress
     */
    @Override
    public void onNotifyProgressUpdate(MediaProgress mediaProgress) {
        TraceLog.entryLog();
        mPlaybackControlView.onNotifyProgressUpdate(mediaProgress);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify device connection status
     * @param deviceConnectInfo : device connection info
     */
    @Override
    public void onNotifyDeviceConnection(DeviceConnectionInfo deviceConnectInfo) {
        TraceLog.entryLog();
        mPlaybackControlView.onNotifyDeviceConnection(deviceConnectInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief Callback method to notify track change
     * @param trackInfo : current track info
     */
    @Override
    public void onNotifyTrackChange(TrackInfo trackInfo) {
        TraceLog.entryLog();
        mPlaybackControlView.onNotifyTrackChange(trackInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify shuffle status
     * @param shuffleStatus : shuffle status
     */
    @Override
    public void onNotifyShuffleStatus(int shuffleStatus) {
        TraceLog.entryLog();
        mPlaybackControlView.onNotifyShuffleStatus(shuffleStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify repeat status
     * @param repeatStatus : repeat status
     */
    @Override
    public void onNotifyRepeatStatus(int repeatStatus) {
        TraceLog.entryLog();
        mPlaybackControlView.onNotifyRepeatStatus(repeatStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief method to get file error status
     * @return int : error status
     */
    @Override
    public int getErrorStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mPlaybackControlModel.getErrorStatus();
    }

    /**
     * @brief Method to notify indexing status
     * @param indexingStatus : indexing status
     */
    @Override
    public void onNotifyIndexingStatus(MediaIndexingStatus indexingStatus) {
        TraceLog.entryLog();
        mPlaybackControlView.onNotifyIndexingStatus(indexingStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify file error in current source
     * @param errorType : file error type
     */
    @Override
    public void onNotifyFileError(int errorType) {
        TraceLog.entryLog();
        mPlaybackControlView.onNotifyFileError(errorType);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify source state changes
     * @param sourceStateInfo : source state info
     */
    @Override
    public void onNotifySourceStateChange(SourceStateInfo sourceStateInfo) {
        TraceLog.entryLog();
        mPlaybackControlView.onNotifySourceStateChange(sourceStateInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set thumb up state
     * @param thumbUpState : thumbUpState(True/False)
     */
    @Override
    public void setThumbUpState(boolean thumbUpState) {
        TraceLog.entryLog();
        mPlaybackControlModel.setThumbUpState(thumbUpState);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set thumb down state
     * @param thumbDownState : thumbDownState(True/False)
     */
    @Override
    public void setThumbDownState(boolean thumbDownState) {
        TraceLog.entryLog();
        mPlaybackControlModel.setThumbDownState(thumbDownState);
        TraceLog.exitLog();
    }

    /**
     * @brief Method for get thumb up state
     * @return boolean : thumb up state
     */
    @Override
    public boolean getThumbUpState() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mPlaybackControlModel.getThumbUpState();
    }

    /**
     * @brief Method for get thumb down state
     * @return boolean : thumb down state
     */
    @Override
    public boolean getThumbDownState() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mPlaybackControlModel.getThumbDownState();
    }

    /**
     * @brief Method for get controller list
     * @return boolean : controllerList
     */
    @Override
    public ControllerList getControllerList() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mPlaybackControlModel.getControllerList();
    }

    /**
     * @brief Method to activate alexa session
     */
    @Override
    public void alexaButtonActivated() {
        TraceLog.entryLog();
        mPlaybackControlModel.alexaButtonActivated();
        TraceLog.exitLog();
    }
}
