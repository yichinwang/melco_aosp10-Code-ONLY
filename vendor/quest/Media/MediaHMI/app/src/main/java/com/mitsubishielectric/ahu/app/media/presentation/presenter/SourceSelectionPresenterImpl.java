/**
 * @file        SourceSelectionPresenterImpl.java
 * @brief       This file contains the source selection presenter implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter;

import com.mitsubishielectric.ahu.app.media.domain.model.ISourceSelectionModel;
import com.mitsubishielectric.ahu.app.media.domain.model.SourceSelectionModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.ISourceSelectionView;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Implementation of Source  Selection Presenter class.SourceSelectionPresenterImpl class
 *        contain implementation for Source Selection Presenter class.
 */
public class SourceSelectionPresenterImpl extends MediaBasePresenterImpl
        implements ISourceSelectionPresenter {

    /**
     * variable to store object of ISourceSelectionView
     */
    private ISourceSelectionView mSourceSelectionView;
    /**
     * variable to store object of ISourceSelectionModel
     */
    private ISourceSelectionModel mSourceSelectionModel;

    /**
     * @brief SourceSelectionPresenterImpl constructor
     * @param sourceSelectionView : object of ISourceSelectionView
     */
    public SourceSelectionPresenterImpl(ISourceSelectionView sourceSelectionView) {
        mSourceSelectionView = sourceSelectionView;
        mSourceSelectionModel = new SourceSelectionModelImpl(this);
        //Initialize media base presenter class
        initBasePresenter(mSourceSelectionView, mSourceSelectionModel);
    }

    /**
     * @brief Method to switch the source
     * @param sourceType : source type
     */
    @Override
    public void switchSource(int sourceType) {
        TraceLog.entryLog();
        mSourceSelectionModel.switchSource(sourceType);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify source change
     * @param sourceStateInfo : current source state
     */
    @Override
    public void onNotifySourceStateChange(SourceStateInfo sourceStateInfo) {
        TraceLog.entryLog();
        mSourceSelectionView.onNotifySourceStateChange(sourceStateInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify usb connect status
     * @param deviceConnectionInfo : device connection info
     */
    @Override
    public void onNotifyDeviceConnection(DeviceConnectionInfo deviceConnectionInfo) {
        TraceLog.entryLog();
        mSourceSelectionView.onNotifyDeviceConnection(deviceConnectionInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify Radio wave band change status
     * @param sourceStateInfo : object of SourceStateInfo
     */
    @Override
    public void onWaveBandChanged(SourceStateInfo sourceStateInfo) {
        TraceLog.entryLog();
        mSourceSelectionView.onWaveBandChanged(sourceStateInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the source order in source bank.
     * @return int[]: Source order.
     */
    @Override
    public int[] getSourceOrder() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSourceSelectionModel.getSourceOrder();

    }

    /**
     * @brief Update the source order.
     * @param sourceOrder : Source Order.
     */
    @Override
    public void updateSourceOrder(int[] sourceOrder) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        mSourceSelectionModel.updateSourceOrder(sourceOrder);
    }

    /**
     * @brief Gets the favorite bar items.
     * @return int[]: Favorite bar source order.
     */
    @Override
    public int[] getFavoriteBarContent() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSourceSelectionModel.getFavoriteBarContent();
    }

    /**
     * @brief Update the favorite bar sources.
     * @param favBarSources : Favorite bar source order
     */
    @Override
    public void updateFavoriteBarSources(int[] favBarSources) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        mSourceSelectionModel.updateFavoriteBarSources(favBarSources);
    }

    /**
     * @brief  Method to get the seek progress.
     * @return boolean : status of the seek.
     */
    @Override
    public boolean getSeekProgress() {
        return mSourceSelectionModel.getSeekProgress();
    }


    /**
     * @brief  Method to set the seek progress.
     * @param  seekProgress : status of the seek.
     */
    @Override
    public void setSeekProgress(boolean seekProgress) {
        mSourceSelectionModel.setSeekProgress(seekProgress);
    }

    /**
     * @brief This method is called to cancel the station seek. When this method is called
     *         seeking will be cancelled and the station at the start of the seek will be tuned.
     * @return int : returns the cancelSeek status.
     */
    @Override
    public int cancelSeek() {
        return mSourceSelectionModel.cancelSeek();
    }

    /**
     * @brief Method to get the seek progress.
     * @return boolean : status of the fast seek.
     */
    @Override
    public boolean getFastSeekProgress() {
        return mSourceSelectionModel.getFastSeekProgress();
    }

    /**
     * @brief Method to set the seek progress.
     * @param  fastSeekProgress : status of the fast seek.
     */
    @Override
    public void setFastSeekProgress(boolean fastSeekProgress) {
        mSourceSelectionModel.setFastSeekProgress(fastSeekProgress);
    }

    /**
     * @brief Method to cancel fast seek.
     */
    @Override
    public void cancelTuneScan() {
        mSourceSelectionModel.cancelTuneScan();
    }

    /**
     * @brief Method to request stop fast seek.
     */
    @Override
    public void stopTuneScan() {
        mSourceSelectionModel.stopTuneScan();
    }

    /**
     * @brief  This method is called to stop the station seek. When this method is called
     *         seeking will be cancelled and the last detected station will be tuned.
     * @return int : returns the stopSeek status.
     */
    @Override
    public int stopSeek() {
        return mSourceSelectionModel.stopSeek();
    }

    /**
     * @brief Method to request skip
     * @param direction : skip direction(NEXT/PREV)
     * @param skipCount : skip count
     */
    @Override
    public void skip(int direction, int skipCount) {
        TraceLog.entryLog();
        mSourceSelectionModel.skip(direction, skipCount);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify the projection source activated status
     * @param activeStatus : projection source activated status
     */
    @Override
    public void notifyProjectionSourceActiveStatus(boolean activeStatus) {
        TraceLog.entryLog();
        mSourceSelectionView.notifyProjectionSourceActiveStatus(activeStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get A2DP Connection status.
     * @param sourceType : Source type for which connection status to be fetched.
     */
    @Override
    public int getA2dpConnectionStatus(int sourceType) {
        return mSourceSelectionModel.getA2dpConnectionStatus(sourceType);
    }

    /**
     * @brief Function to show projection
     */
    @Override
    public void showProjection() {
        TraceLog.entryLog();
        mSourceSelectionModel.showProjection();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get previous source state
     * @return SourceStateInfo : source state info
     */
    public SourceStateInfo getPreviousSourceInfo() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSourceSelectionModel.getPreviousSourceInfo();
    }

    /**
     * @brief Method to show KeySense Entertainment Mute Popup.
     */
    @Override
    public void showKeySenseEntertainmentMutePopup() {
        TraceLog.entryLog();
        mSourceSelectionModel.showKeySenseEntertainmentMutePopup();
        TraceLog.exitLog();
    }
}
