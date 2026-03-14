/**
 * @file        IFavoriteBarPresenter.java
 * @brief       This file contains the favorite bar presenter interface methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Kiran
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter;

import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;

/**
 * @brief This interface is for
 * {@link com.mitsubishielectric.ahu.app.media.presentation.presenter.FavoriteBarPresenterImpl}
 */
public interface IFavoriteBarPresenter extends IMediaBasePresenter {
    /**
     * Method to request source switch
     */
    void switchSource(int sourceType);

    /**
     * Method to request the source order.
     */
    int[] getFavoriteBarContent();

    /**
     * Method to notify wave band change.
     * @param sourceStateInfo : Object of SourceStateInfo
     */
    void onWaveBandChanged(SourceStateInfo sourceStateInfo);

    /**
     * @brief  Method to get fast seek scroll status.
     * @return boolean: Status of fast seek scroll.
     */
    boolean getFastSeekScrollStatus();

    /**
     * @brief Method to set fast seek scroll status.
     * @param scrollStatus : fast seek scroll status.
     */
    void setFastSeekScrollStatus(boolean scrollStatus);

    /**
     * @brief This callback is notified when seek is completed or cancelled.
     * @param result : seek status success or cancelled.
     * @param stationInfo : object of StationInfo.
     */
    void onSeekComplete(int result, StationInfo stationInfo);

    /**
     * @brief  This method is called to stop the station seek. When this method is called
     *          seeking will be cancelled and the last detected station will be tuned.
     * @return int : returns the stopSeek status.
     */
    int stopSeek();

    /**
     * @brief  Method to get the seek progress.
     * @return boolean : status of the seek.
     */
    boolean getSeekProgress();

    /**
     * @brief  Method to set the seek progress.
     * @param  seekProgress : status of the seek.
     */
    void setSeekProgress(boolean seekProgress);

    /**
     * @brief Method for notify tune complete
     * @param stationInfo : Object of StationInfo class
     */
    void onTuneComplete(StationInfo stationInfo);

    /**
     * @brief Method to stop fast seek.
     */
    void stopTuneScan();

    /**
     * @brief This callback is notified when the fast seek is cancelled or completed.
     * @param result : status of the fast seek.
     * @param stationInfo : object of StationInfo.
     */
    void onTuneScanComplete(int result, StationInfo stationInfo);

    /**
     * @brief  This method is called to cancel the station seek. When this method is called
     *         seeking will be cancelled and the station at the start of the seek will be tuned.
     * @return int : returns the cancelSeek status.
     */
    int cancelSeek();

    /**
     * @brief This is method to store the preset items touched position.
     * @param position : Preset item touch position.
     */
    void setTouchedPresetItemPosition(int position);

    /**
     * @brief Method to set the lowest preset index status.
     * @param presetBrowseButtonPressStatus : Variable to set preset browse list press status.
     */
    void setLowestIndexPreset(boolean presetBrowseButtonPressStatus);

    /**
     * @brief Method to get the selected source.
     * @return int : Source of the selected item in preset/favorite.
     */
    int getSelectedSource();

    /**
     * @brief Method to set the source which is selected.
     * @param source : Source of the selected item in preset/favorite.
     */
    void setSelectedSource(int source);

    /**
     * @brief Method to cancel fast seek.
     */
    void cancelTuneScan();

    /**
     * @brief method to show projection
     */
    void showProjection();

    /**
     * @brief Method to get previous source state
     * @return SourceStateInfo : source state info
     */
    SourceStateInfo getPreviousSourceInfo();

    /**
     * @brief Method to get A2DP Connection status.
     * @param sourceType : Source type for which connection status to be fetched.
     */
    int getA2dpConnectionStatus(int sourceType);
}
