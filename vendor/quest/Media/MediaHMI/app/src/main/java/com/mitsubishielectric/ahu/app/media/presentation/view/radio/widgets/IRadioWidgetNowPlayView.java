/**
 * @file        IRadioWidgetNowPlayView.java
 * @brief       This file contains the radio widget now play view methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *               ALL RIGHTS RESERVED
 * @author      Sridharan N
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.radio.widgets;

import com.mitsubishielectric.ahu.app.media.presentation.view.IMediaBaseView;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmPresetInfo;

/**
 * @brief This interface is for
 *        {@link IRadioWidgetNowPlayView}.
 */
public interface IRadioWidgetNowPlayView extends IMediaBaseView {

    /**
     * @brief Method is used to notify radio station change.
     * @param stationInfo : Object of StationInfo class.
     */
    default void onCurrentStationChanged(StationInfo stationInfo) {
        //default method used to notify radio station change.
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
    void onWaveBandChanged(SourceStateInfo sourceStateInfo);

    /**
     * @brief This callback is notified when the audio paused or resumed.
     * @param audioState : Audio state pause or resume.
     */
    default void onAudioStateChanged(int audioState) {
        //default method to notify when audio event changed
    }

    /**
     * @brief Method to load metadata.
     * @param metadataInfo : Object of MetaInfo class.
     */
    default void onMetaDataChanged(MetaInfo metadataInfo) {
        //default method to load metadata.
    }

    /**
     * @brief Method to notify preset is changed.
     * @param presetStatus : preset status.
     */
    void onPresetChanged(int presetStatus);

    /**
     * @brief  Method to get image update state ready.
     */
    void onNotifyImageUpdateState();

    /**
     * @brief Method to notify the sxm game event.
     * @param presetInfo : The game event info.
     */
    default void onNotifyPresetGameEventInfo(SiriusxmPresetInfo presetInfo) {

    }
}
