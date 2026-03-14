/**
 * @file        FavoriteBarPresenterImpl.java
 * @brief       This file contains the favorite bar presenter implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Kiran
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter;

import com.mitsubishielectric.ahu.app.media.domain.model.FavoriteBarModelImpl;
import com.mitsubishielectric.ahu.app.media.domain.model.IFavoriteBarModel;
import com.mitsubishielectric.ahu.app.media.presentation.view.IFavoriteBarView;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Implementation of FavoriteBarPresenter class.
 *        FavoriteBarPresenterImpl class contain implementation for Favorite Bar Presenter class.
 */
public class FavoriteBarPresenterImpl extends MediaBasePresenterImpl
        implements IFavoriteBarPresenter {

    /**
     * variable to store object of IFavoriteBarView
     */
    private IFavoriteBarView mFavoriteBarView;
    /**
     * variable to store object of IFavoriteBarModel
     */
    private IFavoriteBarModel mFavoriteBarModel;

    /**
     * @brief FavoriteBarPresenterImpl constructor
     * @param favoriteBarView : object of IFavoriteBarView
     */
    public FavoriteBarPresenterImpl(IFavoriteBarView favoriteBarView) {
        mFavoriteBarView = favoriteBarView;
        mFavoriteBarModel = new FavoriteBarModelImpl(this);
        //Initialize media base presenter class
        initBasePresenter(mFavoriteBarView, mFavoriteBarModel);
    }

    /**
     * @brief Method to switch the source
     * @param sourceType : source type
     */
    @Override
    public void switchSource(int sourceType) {
        TraceLog.entryLog();
        mFavoriteBarModel.switchSource(sourceType);
        TraceLog.exitLog();
    }

    /**
     * @brief Gets the favorite bar content.
     * @return int[]: Favorite sources order.
     */
    @Override
    public int[] getFavoriteBarContent() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mFavoriteBarModel.getFavoriteBarContent();
    }

    /**
     * @brief Method to notify source change
     * @param sourceStateInfo : current source state
     */
    @Override
    public void onNotifySourceStateChange(SourceStateInfo sourceStateInfo) {
        TraceLog.entryLog();
        mFavoriteBarView.onNotifySourceStateChange(sourceStateInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify favorite source change.
     * @param favoriteOrder : Favorite order.
     */
    @Override
    public void onNotifyFavoriteChange(int[] favoriteOrder) {
        TraceLog.entryLog();
        mFavoriteBarView.onNotifyFavoriteChange(favoriteOrder);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify Radio wave band change status
     * @param sourceStateInfo : object of SourceStateInfo
     */
    @Override
    public void onWaveBandChanged(SourceStateInfo sourceStateInfo) {
        TraceLog.entryLog();
        mFavoriteBarView.onWaveBandChanged(sourceStateInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify device connection info
     * @param deviceConnectInfo : object of DeviceConnectionInfo
     */
    @Override
    public void onNotifyDeviceConnection(DeviceConnectionInfo deviceConnectInfo) {
        TraceLog.entryLog();
        mFavoriteBarView.onNotifyDeviceConnection(deviceConnectInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get fast seek scroll status.
     * @return boolean: Status of fast seek scroll.
     */
    @Override
    public boolean getFastSeekScrollStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mFavoriteBarModel.getFastSeekScrollStatus();
    }

    /**
     * @brief Method to set fast seek scroll status.
     * @param scrollStatus : fast seek scroll status.
     */
    @Override
    public void setFastSeekScrollStatus(boolean scrollStatus) {
        mFavoriteBarModel.setFastSeekScrollStatus(scrollStatus);
    }

    /**
     * @brief This callback is notified when seek is completed or cancelled.
     * @param result : seek status success or cancelled.
     * @param stationInfo : object of StationInfo.
     */
    @Override
    public void onSeekComplete(int result, StationInfo stationInfo) {
        mFavoriteBarView.onSeekComplete(result, stationInfo);
    }


    /**
     * @brief  This method is called to stop the station seek. When this method is called
     *          seeking will be cancelled and the last detected station will be tuned.
     * @return int : returns the stopSeek status.
     */
    @Override
    public int stopSeek() {
        return mFavoriteBarModel.stopSeek();
    }

    /**
     * @brief  Method to get the seek progress.
     * @return boolean : status of the seek.
     */
    @Override
    public boolean getSeekProgress() {
        return mFavoriteBarModel.getSeekProgress();
    }

    /**
     * @brief  Method to set the seek progress.
     * @param  seekProgress : status of the seek.
     */
    @Override
    public void setSeekProgress(boolean seekProgress) {
        mFavoriteBarModel.setSeekProgress(seekProgress);
    }

    /**
     * @brief Callback method to notify tune complete.
     * @param stationInfo : object of StationInfo class.
     */
    @Override
    public void onTuneComplete(StationInfo stationInfo) {
        mFavoriteBarView.onTuneComplete(stationInfo);
    }

    /**
     * @brief Method to request stop fast seek.
     */
    @Override
    public void stopTuneScan() {
        TraceLog.entryLog();
        mFavoriteBarModel.stopTuneScan();
        TraceLog.exitLog();
    }

    /**
     * @brief This callback is notified when the fast seek is cancelled or completed.
     * @param result : status of the fast seek.
     * @param stationInfo : object of StationInfo.
     */
    @Override
    public void onTuneScanComplete(int result, StationInfo stationInfo) {
        mFavoriteBarView.onTuneScanComplete(result, stationInfo);
    }

    /**
     * @brief  This method is called to cancel the station seek. When this method is called
     *         seeking will be cancelled and the station at the start of the seek will be tuned.
     * @return int: returns the cancelSeek status.
     */
    @Override
    public int cancelSeek() {
        return mFavoriteBarModel.cancelSeek();
    }

    /**
     * @brief This is method to store the preset items touched position.
     * @param position : Preset item touch position.
     */
    @Override
    public void setTouchedPresetItemPosition(int position) {
        mFavoriteBarModel.setTouchedPresetItemPosition(position);
    }

    /**
     * @brief Method to set the preset browse list press status.
     * @param presetButtonPressStatus : Variable to set preset browse list press status.
     */
    @Override
    public void setLowestIndexPreset(boolean presetButtonPressStatus) {
        mFavoriteBarModel.setLowestIndexPreset(presetButtonPressStatus);
    }

    /**
     * @brief Method to get the selected source.
     * @return int : Source of the selected item in preset/favorite.
     */
    @Override
    public int getSelectedSource() {
        return mFavoriteBarModel.getSelectedSource();
    }

    /**
     * @brief Method to set the source which is selected.
     * @param source : Source of the selected item in preset/favorite.
     */
    @Override
    public void setSelectedSource(int source) {
        TraceLog.entryLog();
        mFavoriteBarModel.setSelectedSource(source);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to cancel fast seek.
     */
    @Override
    public void cancelTuneScan() {
        mFavoriteBarModel.cancelTuneScan();
    }

    /**
     * @def Method to show projection.
     */
    @Override
    public void showProjection() {
        mFavoriteBarModel.showProjection();
    }

    /**
     * @brief Method to get previous source state
     * @return SourceStateInfo : source state info
     */
    public SourceStateInfo getPreviousSourceInfo() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mFavoriteBarModel.getPreviousSourceInfo();
    }

    /**
     * @brief Method to get A2DP Connection status.
     * @param sourceType : Source type for which connection status to be fetched.
     */
    @Override
    public int getA2dpConnectionStatus(int sourceType) {
        return mFavoriteBarModel.getA2dpConnectionStatus(sourceType);
    }
}
