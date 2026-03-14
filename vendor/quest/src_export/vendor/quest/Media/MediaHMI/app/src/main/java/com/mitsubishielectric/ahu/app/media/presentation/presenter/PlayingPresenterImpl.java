/**
 * @file        PlayingPresenterImpl.java
 * @brief       This file contains the playing presenter implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter;

import com.mitsubishielectric.ahu.app.media.domain.model.IPlayingModel;
import com.mitsubishielectric.ahu.app.media.domain.model.PlayingModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.IPlayingView;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief   Implementation of PlayingPresenterImpl class.
 *          PlayingPresenterImpl class contain implementation required for Media Playing Presenter.
 */
public class PlayingPresenterImpl extends MediaBasePresenterImpl implements IPlayingPresenter {

    /**
     * Variable store object of IPlayingView.
     */
    private IPlayingView mPlayingView;
    /**
     * Variable store object of IPlayingModel.
     */
    private IPlayingModel mPlayingModel;

    /**
     * @brief PlayingPresenterImpl constructor.
     * @param playingView : Object of IPlayingView.
     */
    public PlayingPresenterImpl(IPlayingView playingView) {
        mPlayingView = playingView;
        mPlayingModel = new PlayingModelImpl(this);
        //Initialize media base presenter class
        initBasePresenter(mPlayingView, mPlayingModel);
    }

    /**
     * @brief Method to notify device connection status.
     * @param deviceConnectionInfo : Device connection info.
     */
    @Override
    public void onNotifyDeviceConnection(DeviceConnectionInfo deviceConnectionInfo) {
        TraceLog.entryLog();
        mPlayingView.onNotifyDeviceConnection(deviceConnectionInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief Callback method to notify source change.
     * @param sourceStateInfo : Current source state.
     */
    @Override
    public void onNotifySourceStateChange(SourceStateInfo sourceStateInfo) {
        TraceLog.entryLog();
        mPlayingView.onNotifySourceStateChange(sourceStateInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief Callback method to notify file error.
     * @param errorType : Type of error.
     */
    @Override
    public void onNotifyFileError(int errorType) {
        TraceLog.entryLog();
        mPlayingView.onNotifyFileError(errorType);
        TraceLog.exitLog();
    }

    /**
     * @brief Callback method to notify track change.
     * @param trackInfo : Current track info.
     */
    @Override
    public void onNotifyTrackChange(TrackInfo trackInfo) {
        TraceLog.entryLog();
        mPlayingView.onNotifyTrackChange(trackInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify Radio wave band change status.
     * @param sourceStateInfo : Object of SourceStateInfo.
     */
    @Override
    public void onWaveBandChanged(SourceStateInfo sourceStateInfo) {
        TraceLog.entryLog();
        mPlayingView.onWaveBandChanged(sourceStateInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify indexing status.
     * @param indexingStatus : Object of MediaIndexingStatus.
     */
    @Override
    public void onNotifyIndexingStatus(MediaIndexingStatus indexingStatus) {
        mPlayingView.onNotifyIndexingStatus(indexingStatus);
    }

    /**
     * @brief  Method to get the preset button press status.
     * @return boolean: Variable to set preset button press status.
     */
    @Override
    public boolean getPresetButtonPressStatus() {
        return mPlayingModel.getPresetButtonPressStatus();
    }

    /**
     * @brief Method to set the preset button press status.
     * @param presetButtonPressStatus : Variable to set preset button press status.
     */
    @Override
    public void setPresetButtonPressStatus(boolean presetButtonPressStatus) {
        mPlayingModel.setPresetButtonPressStatus(presetButtonPressStatus);
    }

    /**
     * @brief  Method to handle preset advance selection.
     * @param  presetIndex : Preset index of the item.
     * @param  stationIdInfo : Object of StationIdInfo.
     */
    @Override
    public int tunePreset(int presetIndex, StationIdInfo stationIdInfo) {
        return mPlayingModel.tunePreset(presetIndex, stationIdInfo);
    }

    @Override
    public int getErrorStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mPlayingModel.getErrorStatus();
    }

    /**
     * @brief Method to get recent sources.
     * @param screenSize : Screen size.
     */
    @Override
    public int[] getRecentSources(int screenSize) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mPlayingModel.getRecentSource(screenSize);
    }

    /**
     * @brief Method to set highlighted index of preset.
     * @param index : Current highlighted index.
     */
    @Override
    public void setHighlightedIndex(int index) {
        mPlayingModel.setHighlightedIndex(index);
    }

    /**
     * @brief Method to navigate sxm screens while notification click.
     * @param screen : Screen name of sxm.
     */
    @Override
    public void sxmScreenNavigationEvent(String screen) {
        mPlayingView.sxmScreenNavigationEvent(screen);
    }

    /**
     * @brief Method to notify when current playlist changed.
     */
    @Override
    public void notifyCurrentPlayListChanged() {
        mPlayingView.notifyCurrentPlayListChanged();
    }

    /**
     * @brief Function to invoke projection.
     */
    @Override
    public void showProjection() {
        mPlayingModel.showProjection();
    }
}
