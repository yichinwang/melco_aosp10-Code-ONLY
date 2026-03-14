/**
 * @file        IPlayingPresenter.java
 * @brief       This file contains the playing presenter interface methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter;

import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;


/**
 * @brief   This interface is for
 *          {@link com.mitsubishielectric.ahu.app.media.presentation.presenter.PlayingPresenterImpl}
 */
public interface IPlayingPresenter extends IMediaBasePresenter {

    /**
     * @brief Method to notify wave band change.
     * @param sourceStateInfo : source state info.
     */
    void onWaveBandChanged(SourceStateInfo sourceStateInfo);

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
     * Method to get get file error status
     */
    int getErrorStatus();

    /**
     * Method to get list of recent sources.
     * @param screenSize : screen size.
     */
    int[] getRecentSources(int screenSize);

    /**
     * @brief Method to set highlighted index of preset.
     * @param index : Current highlighted index.
     */
    void setHighlightedIndex(int index);

    /**
     * @brief Method to navigate sxm screens while notification click.
     * @param screen : Screen name of sxm.
     */
    void sxmScreenNavigationEvent(String screen);

    /**
     * @brief Method to Notify when current track list changed.
     */
    void notifyCurrentPlayListChanged();

    /**
     * @brief Function to invoke projection.
     */
    void showProjection();
}
