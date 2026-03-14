/**
 * @file        AuxPlayingPresenterImpl.java
 * @brief       This file contains the aux playing presenter implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Archana VG
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.media;

import com.mitsubishielectric.ahu.app.media.domain.model.media.AuxPlayingModelImpl;
import com.mitsubishielectric.ahu.app.media.domain.model.media.IAuxPlayingModel;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.MediaBasePresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.media.IAuxPlayingView;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Implementation of Aux Playing Presenter class.
 *          AuxPlayingPresenterImpl class contain implementation for Aux playing presenter class.
 */
public class AuxPlayingPresenterImpl extends MediaBasePresenterImpl implements  IAuxPlayingPresenter {

    /**
     * variable store object of IAuxPlayingView
     */
    private IAuxPlayingView mAuxPlayingView;
    /**
     * variable store object of IAuxPlayingModel
     */
    private IAuxPlayingModel mAuxPlayingModel;

    /**
     * @brief AuxPlayingPresenterImpl constructor
     * @param auxPlayingView : object of IAuxPlayingView
     */
    public AuxPlayingPresenterImpl(IAuxPlayingView auxPlayingView) {
        mAuxPlayingView = auxPlayingView;
        mAuxPlayingModel = new AuxPlayingModelImpl(this);
        //Initialize media base presenter class
        initBasePresenter(mAuxPlayingView, mAuxPlayingModel);
    }

    /**
     * @brief  Method to get Device Name.
     * @param  sourceType : source type.
     * @return String : string value of the device name.
     */
    @Override
    public String getDeviceName(int sourceType) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mAuxPlayingModel.getDeviceName(sourceType);
    }

    /**
     * @brief Callback method to notify track change
     * @param trackInfo : track information
     */
    @Override
    public void onNotifyTrackChange(TrackInfo trackInfo) {
        TraceLog.entryLog();
        mAuxPlayingView.onNotifyTrackChange(trackInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief method to notify indexing status
     * @param indexingStatus : status of indexing
     */
    @Override
    public void onNotifyIndexingStatus(MediaIndexingStatus indexingStatus) {
        TraceLog.entryLog();
        mAuxPlayingView.onNotifyIndexingStatus(indexingStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify device connect status
     * @param deviceConnectionInfo : device connection info
     */
    @Override
    public void onNotifyDeviceConnection(DeviceConnectionInfo deviceConnectionInfo) {
        TraceLog.entryLog();
        mAuxPlayingView.onNotifyDeviceConnection(deviceConnectionInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief Callback method to notify file error in current source
     * @param errorType : file error type
     */
    @Override
    public void onNotifyFileError(int errorType) {
        TraceLog.entryLog();
        mAuxPlayingView.onNotifyFileError(errorType);
        TraceLog.exitLog();
    }

    /**
     * @brief Callback method to notify cover art path change
     * @param coverArtPath : cover art path
     */
    @Override
    public void onNotifyCoverArtPath(String coverArtPath) {
        TraceLog.entryLog();
        mAuxPlayingView.onNotifyCoverArtPath(coverArtPath);
        TraceLog.exitLog();
    }
}
