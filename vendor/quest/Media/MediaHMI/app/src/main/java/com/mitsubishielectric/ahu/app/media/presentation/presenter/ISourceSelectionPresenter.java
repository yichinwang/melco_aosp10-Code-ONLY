/**
 * @file        ISourceSelectionPresenter.java
 * @brief       This file contains the source selection presenter interface methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter;

import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;

/**
 * @brief   This interface is for
 * {@link com.mitsubishielectric.ahu.app.media.presentation.presenter.SourceSelectionPresenterImpl}
 */
public interface ISourceSelectionPresenter extends IMediaBasePresenter {
    /**
     * Method to request source switch
     */
    void switchSource(int sourceType);

    /**
     * @brief Method to request the source order
     */
    int[] getSourceOrder();

    /**
     * @brief Method to set the source order.
     */
    void updateSourceOrder(int[] sourceOrder);

    /**
     * @brief Method to get the favorite items.
     */
    int[] getFavoriteBarContent();

    /**
     * @brief Update the favorite bar sources.
     */
    void updateFavoriteBarSources(int[] favBarSources);

    /**
     * @brief Method to notify wave band change.
     * @param sourceStateInfo : source state info.
     */
    void onWaveBandChanged(SourceStateInfo sourceStateInfo);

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
     * @brief  This method is called to cancel the station seek. When this method is called
     *         seeking will be cancelled and the station at the start of the seek will be tuned.
     * @return int : returns the cancelSeek status.
     */
    int cancelSeek();

    /**
     * @brief  Method to get the seek progress.
     * @return boolean : status of the fast seek.
     */
    boolean getFastSeekProgress();

    /**
     * @brief  Method to set the seek progress.
     * @param  fastSeekProgress : status of the fast seek progress.
     */
    void setFastSeekProgress(boolean fastSeekProgress);

    /**
     * @brief Method to cancel fast seek.
     */
    void cancelTuneScan();

    /**
     * @brief Method to stop fast seek.
     */
    void stopTuneScan();

    /**
     * @brief  This method is called to stop the station seek. When this method is called
     *         seeking will be cancelled and the last detected station will be tuned.
     * @return int : returns the stopSeek status.
     */
    int stopSeek();

    /**
     * Method to request skip
     */
    void skip(int direction, int skipCount);

    /**
     * @brief Method to get A2DP Connection status.
     * @param sourceType : Source type for which connection status to be fetched.
     */
    int getA2dpConnectionStatus(int sourceType);

    /**
     * Function to invoke projection.
     */
    void showProjection();

    /**
     * @brief Method to get previous source state
     * @return SourceStateInfo : source state info
     */
    SourceStateInfo getPreviousSourceInfo();

    /**
     * Method to show KeySense Entertainment Mute Popup.
     */
    void showKeySenseEntertainmentMutePopup();
}
