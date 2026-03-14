/**
 * @file        MetadataPresenterImpl.java
 * @brief       This file contains the metadata presenter implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.media;

import com.mitsubishielectric.ahu.app.media.domain.model.media.IMetadataModel;
import com.mitsubishielectric.ahu.app.media.domain.model.media.MetadataModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.MediaBasePresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.media.IMetadataView;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Implementation of Metadata Presenter class.
 *          MetadataPresenterImpl class contain implementation for Meta Data presenter class.
 */
public class MetadataPresenterImpl extends MediaBasePresenterImpl implements IMetadataPresenter {

    /**
     * variable store object of IMetadataView
     */
    private IMetadataView mMetadataView;
    /**
     * variable store object of IMetadataModel
     */
    private IMetadataModel mMetadataModel;

    /**
     * @brief MetadataPresenterImpl constructor
     * @param metadataView : object of IMetadataView
     */
    public MetadataPresenterImpl(IMetadataView metadataView) {
        mMetadataView = metadataView;
        mMetadataModel = new MetadataModelImpl(this);
        //Initialize media base presenter class
        initBasePresenter(mMetadataView, mMetadataModel);
    }

    /**
     * @brief Method to get current album art.
     * @return String: Album art path.
     */
    @Override
    public String getCurrentAlbumArt() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMetadataModel.getCurrentAlbumArtPath();
    }

    /**
     * @brief method to get current metadata
     * @return TrackInfo : track information
     */
    @Override
    public TrackInfo getCurrentTrackInfo() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMetadataModel.getCurrentTrackInfo();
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
        return mMetadataModel.getDeviceName(sourceType);
    }

    /**
     * @brief method to get file error status
     * @return int : error status
     */
    @Override
    public int getErrorStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMetadataModel.getErrorStatus();
    }

    /**
     * @brief Callback method to notify track change
     * @param trackInfo : track information
     */
    @Override
    public void onNotifyTrackChange(TrackInfo trackInfo) {
        TraceLog.entryLog();
        mMetadataView.onNotifyTrackChange(trackInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief method to notify indexing status
     * @param indexingStatus : status of indexing
     */
    @Override
    public void onNotifyIndexingStatus(MediaIndexingStatus indexingStatus) {
        TraceLog.entryLog();
        mMetadataView.onNotifyIndexingStatus(indexingStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify device connect status
     * @param deviceConnectionInfo : device connection info
     */
    @Override
    public void onNotifyDeviceConnection(DeviceConnectionInfo deviceConnectionInfo) {
        TraceLog.entryLog();
        mMetadataView.onNotifyDeviceConnection(deviceConnectionInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief Callback method to notify file error in current source
     * @param errorType : file error type
     */
    @Override
    public void onNotifyFileError(int errorType) {
        TraceLog.entryLog();
        mMetadataView.onNotifyFileError(errorType);
        TraceLog.exitLog();
    }

    /**
     * @brief Callback method to notify cover art path change
     * @param coverArtPath : cover art path
     */
    @Override
    public void onNotifyCoverArtPath(String coverArtPath) {
        TraceLog.entryLog();
        mMetadataView.onNotifyCoverArtPath(coverArtPath);
        TraceLog.exitLog();
    }

    /**
     * @brief Callback method to notify msp Logo path change
     * @param mspLogoPath : mspLogo path
     */
    @Override
    public void onNotifyMspLogoPath(String mspLogoPath) {
        TraceLog.entryLog();
        mMetadataView.onNotifyMspLogoPath(mspLogoPath);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get current msp logo.
     * @return getCurrentMspLogoPath
     */
    @Override
    public String getCurrentMspLogo() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMetadataModel.getCurrentMspLogoPath();
    }
}
