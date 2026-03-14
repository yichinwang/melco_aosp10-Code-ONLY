/**
 * @file        BrowsePresenterImpl.java
 * @brief       This file contains the browse presenter implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter;

import com.mitsubishielectric.ahu.app.media.domain.model.BrowseModelImpl;
import com.mitsubishielectric.ahu.app.media.domain.model.IBrowseModel;
import com.mitsubishielectric.ahu.app.media.presentation.view.IBrowseView;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief   Implementation of browse presenter class.
 *          BrowsePresenterImpl class contain implementation for browse presenter class.
 */
public class BrowsePresenterImpl extends MediaBasePresenterImpl implements IBrowsePresenter {

    /**
     * variable store object of IBrowseView
     */
    private IBrowseView mBrowseView;
    /**
     * variable store object of IBrowseModel
     */
    private IBrowseModel mBrowseModel;

    /**
     * @brief BrowsePresenterImpl constructor
     * @param browseView : object of IBrowseView
     */
    public BrowsePresenterImpl(IBrowseView browseView) {
        mBrowseView = browseView;
        mBrowseModel = new BrowseModelImpl(this);
        initBasePresenter(mBrowseView, mBrowseModel);
    }

    /**
     * @brief Method to notify source change
     * @param sourceStateInfo : current source state
     */
    @Override
    public void onNotifySourceStateChange(SourceStateInfo sourceStateInfo) {
        TraceLog.entryLog();
        mBrowseView.onNotifySourceStateChange(sourceStateInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify indexing status.
     * @param indexingStatus : indexing status.
     */
    @Override
    public void onNotifyIndexingStatus(MediaIndexingStatus indexingStatus) {
        TraceLog.entryLog();
        mBrowseView.onNotifyIndexingStatus(indexingStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify device connect status
     * @param deviceConnectionInfo : device connection info
     */
    @Override
    public void onNotifyDeviceConnection(DeviceConnectionInfo deviceConnectionInfo) {
        TraceLog.entryLog();
        mBrowseView.onNotifyDeviceConnection(deviceConnectionInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify Radio wave band change status.
     * @param sourceStateInfo : Object of SourceStateInfo.
     */
    @Override
    public void onWaveBandChanged(SourceStateInfo sourceStateInfo) {
        TraceLog.entryLog();
        mBrowseView.onWaveBandChanged(sourceStateInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get source indexing status
     * @return IndexingStatus: indexing status
     */
    @Override
    public MediaIndexingStatus getIndexingStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mBrowseModel.getIndexingStatus();
    }

    /**
     * @brief  This method is called to play confirmation tone.
     * @param  toneType : Type of tone to be played.
     */
    @Override
    public void playConfirmationTone(int toneType) {
        TraceLog.entryLog();
        mBrowseModel.playConfirmationTone(toneType);
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called to stop the station seek. When this method is called
     *          seeking will be cancelled and the last detected station will be tuned.
     * @return int : returns the stopSeek status.
     */
    @Override
    public int stopSeek() {
        return mBrowseModel.stopSeek();
    }

    /**
     * @brief  Method to get the seek progress.
     * @return boolean : status of the seek.
     */
    @Override
    public boolean getSeekProgress() {
        return mBrowseModel.getSeekProgress();
    }

    /**
     * @brief  Method to get the seek progress.
     * @return boolean : status of the fast seek.
     */
    @Override
    public boolean getFastSeekProgress() {
        return mBrowseModel.getFastSeekProgress();
    }

    /**
     * @brief Method to request stop fast seek.
     */
    @Override
    public void stopTuneScan() {
        TraceLog.entryLog();
        mBrowseModel.stopTuneScan();
        TraceLog.exitLog();
    }

    /**
     * Notify load initial browse screen
     */
    @Override
    public void notifyLoadInitialBrowseScreen() {
        TraceLog.entryLog();
        mBrowseView.notifyLoadInitialBrowseScreen();
        TraceLog.exitLog();
    }

}
