/**
 * @file IRadioBrowseScanModel.java
 * @brief This file contains the radio browse scan model methods
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Sridharan N
 */

package com.mitsubishielectric.ahu.app.media.domain.model.radio;

import com.mitsubishielectric.ahu.app.media.domain.model.IMediaBaseModel;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;

import java.util.List;


/**
 * @brief This interface is for
 *        {@link IRadioBrowseScanModel}.
 */
public interface IRadioBrowseScanModel extends IMediaBaseModel {

    /**
     * @brief Method to get the station list.
     * @param  sortMode : Sort mode of station list
     * @return request status.
     */
    int requestScanStationList(int sortMode);

    /**
     * @brief Get the preset items from service.
     * @return List : Preset info list.
     */
    List<PresetInfo> getPresetList();

    /**
     * @brief Method to cancel the request which we pass to get scan list.
     * @return int : cancel request status.
     */
    int cancelRequestScanStationList();

    /**
     * @brief  This method is called to tune to a station.
     * @param  stationIdInfo : Instance of StationIdInfo for tuning.
     * @return int : Tune station call status.
     */
    int tuneService(StationIdInfo stationIdInfo);


    /**
     * @brief Method to set highlighted index of preset.
     * @param index : Current highlighted index.
     */
    void setHighlightedIndex(int index);

    /**
     * @brief Method to request the state of audio ie,Mute On or Mute Off.
     * @return int : Mute state either mute on or mute off.
     */
    int requestRadioMuteState();

    /**
     * @brief Method to changing the audio mute state.
     * @param state : Mute state either mute on or mute off.
     */
    void changeRadioMute(int state);

    /**
     * @brief  This method is called to request the station list.
     * @param  band : Band name.
     * @param  index : Start index of the list item
     * @param  size : Total list item count required
     * @param  sortMode : Sort mode of station list
     */
    void requestGetStationList(int band, int index, int size, int sortMode);

    /**
     * @brief Method to set the lowest preset index status.
     * @param presetButtonPressStatus : Variable to set preset browse list press status.
     */
    void setLowestIndexPreset(boolean presetButtonPressStatus);

    /**
     * @brief Method to set status while item select from browse.
     * @param stationSelectStatus : status of browse select.
     */
    void setStationSelectFromBrowse(boolean stationSelectStatus);

    /**
     * @brief Method to set the source which is selected.
     * @param source : Source of the selected item in preset/favorite.
     */
    void setSelectedSource(int source);

    /**
     * @brief Method to filter station list.
     * @param bandDab  : Radio band.
     * @return int     : Response value.
     */
    int clearFilteredStationList(int bandDab);

    /**
     * @brief Method called for getting updated station list.
     */
    void onRefreshListButtonPressed();

    /**
     * @brief  Method to get the reception status.
     * @return int : Status of the reception.
     */
    int getReceptionStatus();

}
