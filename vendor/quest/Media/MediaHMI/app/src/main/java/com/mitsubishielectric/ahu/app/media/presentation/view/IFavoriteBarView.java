/**
 * @file        IFavoriteBarView.java
 * @brief       This file contains the Favorite Bar view interface methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Kiran
 */

package com.mitsubishielectric.ahu.app.media.presentation.view;

import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;

/**
 * @brief   This interface is for
 *          {@link com.mitsubishielectric.ahu.app.media.presentation.view.FavoriteBarFragment}
 */
public interface IFavoriteBarView extends IMediaBaseView {
    /**
     * @brief Method to notify wave band change.
     * @param sourceStateInfo : source state info.
     */
    void onWaveBandChanged(SourceStateInfo sourceStateInfo);

    /**
     * @brief This callback is notified when seek is completed or cancelled.
     * @param result : seek status success or cancelled.
     * @param stationInfo : object of StationInfo.
     */
    void onSeekComplete(int result, StationInfo stationInfo);

    /**
     * @brief Method to notify tune status is completed.
     * @param stationInfo : Object of StationInfo class.
     */
    void onTuneComplete(StationInfo stationInfo);

    /**
     * @brief This callback is notified when the fast seek is cancelled or completed.
     * @param result      : status of the fast seek.
     * @param stationInfo : object of StationInfo.
     */
    default void onTuneScanComplete(int result, StationInfo stationInfo) {
        //default method to notify when the fast seek is cancelled and stopped or completed.
    }

}
