/**
 * @file        IRadioPresetManagerView.java
 * @brief       This file contains the BrowseView methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sridharan N
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.radio;

import com.mitsubishielectric.ahu.app.media.presentation.view.IBrowseView;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;

/**
 * @brief This interface is for
 *        {@link IRadioPresetManagerView}.
 */
public interface IRadioPresetManagerView extends IBrowseView {

    /**
     * @brief Default function to notify station change.
     * @param stationInfo : Object of StationInfo
     */
    default void onCurrentStationChanged(StationInfo stationInfo) {
    }

    /**
     * @brief Method to notify the preset changes
     * @param presetStatus : Status of tune preset
     */
    void onPresetChanged(int presetStatus);

    /**
     * @brief Method for notify tune complete
     * @param stationInfo : Object of StationInfo class
     */
    @Override
    void onTuneComplete(StationInfo stationInfo);

    /**
     * @brief Method to set selected preset index.
     * @param index : Current index position.
     */
    void setHighlightedIndex(int index);

    /**
     * @brief Method to get selected preset index
     * @return int : Index of selected preset.
     */
    int getHighLightedIndex();

    /**
     * @brief Method to notify the siriusxm preset list change.
     */
    default void onNotifySiriusxmPresetListChange() {

    }

    /**
     * @brief Method to reload preset list adapter.
     */
    default void reloadPresetadapter() {
    }

    /**
     * @brief Method to refresh preset adapter with updated list.
     */
    default void reloadPresetList() {

    }

    /**
     * @brief Method to navigate sxm screens while notification click.
     * @param screen : Screen name of sxm.
     */
    default void sxmScreenNavigationEvent(String screen) {

    }

    /**
     * @brief Method to refresh the preset content when tuning a new channel.
     */
    default void refreshPresetContents() {

    }
}
