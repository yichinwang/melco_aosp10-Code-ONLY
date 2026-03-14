/**
 * @file        IMixedPresetView.java
 * @brief       This file contains the Mixed preset view interface methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Lasitha M
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.radio;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.presentation.view.IMediaBaseView;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmPresetInfo;

/**
 * @brief This interface is for
 *        {@link MixedPresetFragment}.
 */
public interface IMixedPresetView extends IMediaBaseView {

    /**
     * @brief Method to notify preset is changed.
     * @param presetStatus : preset status.
     */
    default void onPresetChanged(int presetStatus) {

    }

    /**
     * @brief Method to notify current station change.
     * @param stationInfo : Object of StationInfo class.
     */
    default void onCurrentStationChanged(StationInfo stationInfo) {

    }

    /**
     * @brief Method to notify tune status is completed.
     * @param stationInfo : Object of StationInfo class.
     */
    @Override
    default void onTuneComplete(StationInfo stationInfo) {

    }

    /**
     * @brief Method to set selected preset index.
     * @param index : Current index position.
     */
    default void setHighlightedIndex(int index) {

    }

    /**
     * @brief Method to get selected preset index
     * @return int : Index of selected preset.
     */
    default int getHighLightedIndex() {
        return MediaConstants.INVALID_POSITION;
    }

    /**
     * @brief This callback is notified when seek is completed or cancelled.
     * @param result : seek status success or cancelled.
     * @param stationInfo : object of StationInfo.
     */
    @Override
    default void onSeekComplete(int result, StationInfo stationInfo) {

    }

    /**
     * @brief This callback is notified when the fast seek is cancelled or completed.
     * @param result : Status of the fast seek.
     * @param stationInfo : Object of StationInfo.
     */
    default void onTuneScanComplete(int result, StationInfo stationInfo) {

    }

    /**
     * @brief Method to notify wave band change.
     * @param sourceStateInfo : source state info.
     */
    default void onWaveBandChanged(SourceStateInfo sourceStateInfo) {

    }

    /**
     * @brief This callback is notified when preset account information is updated.
     * @param index : Updated Preset number.
     */
    default void onPresetAccountChanged(int index) {

    }

    /**
     * @brief  Method to get siriusxm preset.
     * @param functionType : Preset function type
     * @param isBlockExplicitCalled : Is from block explicit event or not.
     */
    default void onNotifySiriusxmPresetList(int functionType, boolean isBlockExplicitCalled) {

    }

    /**
     * @brief Method to notify the sxm game event
     * @param presetInfo : preset info
     */
    default void onNotifyPresetGameEventInfo(SiriusxmPresetInfo presetInfo) {

    }

    /**
     * @brief Method to set the siriusxm tune preset flag to true.
     * @param isTunePreset : True or false.
     */
    default void setIsTunepreset(boolean isTunePreset) {

    }

    /**
     * @brief  Method to set the preset fallback status.
     * @return boolean : Status of the stored preset.
     */
    default boolean getPresetFallbackStatus() {
        return false;
    }

    /**
     * @brief Method to navigate sxm screens while notification click.
     * @param screen : Screen name of sxm.
     */
    default void sxmScreenNavigationEvent(String screen) {

    }

    /**
     * @brief This method is called to notify to set lowest preset index
     *         in widget after Tune scroll (Hardkey).
     */
    default void onNotifyUpdateLowestIndexPreset() {

    }

    /**
     * @brief Method to get image update state ready.
     */
    default void onNotifyImageUpdateState() {

    }

}
