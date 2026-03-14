/**
 * @file        IPlayingModel.java
 * @brief       This file contains the playing model methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.domain.model;

import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;

/**
 * @brief   This interface is for
 *          {@link com.mitsubishielectric.ahu.app.media.domain.model.PlayingModelImpl}
 */
public interface IPlayingModel extends IMediaBaseModel {

    /**
     * @brief  Method to get the preset button press status.
     * @return boolean: Variable to set preset button press status.
     */
    boolean getPresetButtonPressStatus();

    /**
     * @brief Method to set the preset button press status.
     * @param presetButtonPressStatus : Variable to set preset button press status.
     */
    void setPresetButtonPressStatus(boolean presetButtonPressStatus);

    /**
     * @brief Method to handle short press of preset button.
     * @param presetIndex : preset index where station should be stored.
     * @param stationIdInfo : Object of StationIdInfo.
     */
    int tunePreset(int presetIndex, StationIdInfo stationIdInfo);

    /**
     * @brief Method to set highlighted index of preset.
     * @param index : Current highlighted index.
     */
    void setHighlightedIndex(int index);

    /**
     * @brief Method to et the recent source list.
     * @param screenSize : current screen size.
     */
    int[] getRecentSource(int screenSize);

    /**
     * Function to invoke projection.
     */
    void showProjection();
}
