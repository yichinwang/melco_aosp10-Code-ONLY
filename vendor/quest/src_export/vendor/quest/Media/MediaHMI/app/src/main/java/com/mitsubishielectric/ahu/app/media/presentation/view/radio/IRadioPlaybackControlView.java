/**
 * @file      IRadioPlaybackControlView.java
 * @brief     This file contains the radio playback control view interface methods
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Lasitha M
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.radio;

import com.mitsubishielectric.ahu.app.media.presentation.view.IMediaBaseView;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;

/**
 * @brief This interface is for
 *        {@link RadioPlaybackControlFragment}.
 */
public interface IRadioPlaybackControlView extends IMediaBaseView {

    /**
     * @brief Method is used to notify radio station change.
     * @param stationInfo : Object of StationInfo class.
     */
    default void onCurrentStationChanged(StationInfo stationInfo) {
        //default method used to notify radio station change.
    }

    /**
     * @brief This callback is notified when seek is completed or cancelled.
     * @param result      : Seek status success or cancelled.
     * @param stationInfo : Object of StationInfo.
     */
    @Override
    default void onSeekComplete(int result, StationInfo stationInfo) {
        //default method to notify when seek is completed or cancelled
    }

    /**
     * @brief This callback is notified when the fast seek is cancelled or completed.
     * @param result      : status of the fast seek.
     * @param stationInfo : object of StationInfo.
     */
    default void onTuneScanComplete(int result, StationInfo stationInfo) {
        //default method to notify when the fast seek is cancelled or completed.
    }

    /**
     * @brief Method to notify wave band change.
     * @param sourceStateInfo : source state info.
     */
    default void onWaveBandChanged(SourceStateInfo sourceStateInfo) {
        //default method to notify when audio event changed
    }

    /**
     * @brief This callback is notified when the audio paused or resumed.
     * @param audioState : Audio state pause or resume.
     */
    default void onAudioStateChanged(int audioState) {
        //default method to notify when audio event changed
    }
}
