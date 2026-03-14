/**
 * @file IRadioPresetManagerModel.java
 * @brief This file contains the radio preset manager list model methods
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Sridharan N
 */

package com.mitsubishielectric.ahu.app.media.domain.model.radio;

import android.content.Context;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiChannelData;
import com.mitsubishielectric.ahu.app.media.domain.model.IMediaBaseModel;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmPresetContent;

import java.util.List;

/**
 * @brief This interface is for
 *        {@link IRadioPresetManagerModel}.
 */
public interface IRadioPresetManagerModel extends IMediaBaseModel {

    /**
     * @brief Get the preset items from service.
     * @return List : Preset info list.
     */
    List<PresetInfo> getPresetList();

    /**
     * @brief call to store preset on preset button long press.
     * @param  index : Preset index.
     * @param  stationInfo : StationInfo object.
     * @param  stationIcon : Display image.
     * @return int : Returns the Store preset call status.
     */
    int storePreset(int index, StationInfo stationInfo, String stationIcon);

    /**
     * @brief Method to remove item from sqlite db.
     * @param  presetIndex : Item position.
     * @return int : Returns the deletePreset call status.
     */
    int deletePreset(int presetIndex);

    /**
     * @brief method to handle short press of preset button.
     * @param  presetIndex : Preset index where station should be stored.
     * @param  stationIdInfo : Object of StationIdInfo.
     * @return int : Returns the tunePreset call status.
     */
    int tunePreset(int presetIndex, StationIdInfo stationIdInfo);

    /**
     * @brief Method to set highlighted index of preset.
     * @param index : Current highlighted index.
     */
    void setHighlightedIndex(int index);

    /**
     * @brief Method to get highlighted preset index.
     * @return int : Index of highlighted preset.
     */
    int getHighLightedIndex();

    /**
     * @brief This is method to store the preset items visible count.
     * @param visibleItemCount : Preset items visible count.
     */
    void setVisibleItemCount(int visibleItemCount);

    /**
     * @brief This method is called for get the preset visible items count.
     * @return int : Preset items visible count.
     */
    int getVisibleItemCount(Context context);

    /**
     * @brief  Method used for getting the market Type.
     * @return int: Returns the type of market.
     */
    int getMarketArea();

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
     * @brief Method to set the lowest preset index status.
     * @param presetBrowseButtonPressStatus : Variable to set preset browse list press status.
     */
    void setLowestIndexPreset(boolean presetBrowseButtonPressStatus);


    /**
     * @brief Method to get the lowest preset index status.
     * @return boolean : Variable to get preset browse list press status.
     */
    boolean getLowestIndexPreset();

    /**
     * @brief  This method is called to play confirmation tone.
     * @param  toneType : Type of tone to be played.
     */
    void playConfirmationTone(int toneType);

    /**
     * @brief This is method to store the preset items touched position.
     * @param position : Preset item touch position.
     */
    void setTouchedPresetItemPosition(int position);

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
     * @brief  Method used for getting the market Type.
     * @return int: Returns the type of market.
     */
    int getMarketType();

    /**
     * @brief  This method is called to get channel availability.
     * @param  channelNumber : Channel number for checking availability.
     * @return Boolean : Channel available or not.
     */
    boolean getChannelAvailabilability(long channelNumber);

    /**
     * @brief  This method is called to delete the Sirius preset.
     * @param  presetIndex : deleted preset number.
     * @return int : returns the deletePreset call status.
     */
    int deleteSiriusPreset(int presetIndex);

    /**
     * @brief  This method is called for checking list containing siriusxm channel or not.
     * @return boolean : Return status.
     */
    boolean isContainSxmChannel();

    /**
     * @brief  Method to tune channel.
     * @param  presetKey : Siriusxm Preset key.
     * @param  presetUnavailable : SXM preset is available or not.
     * @return int : Tune status.
     */
    int tunePresetWithKey(int presetKey, boolean presetUnavailable);

    /**
     * @brief Method to set the preset button press status.
     * @param presetButtonPressStatus : variable to set preset button press status.
     */
    void setPresetButtonPressStatus(boolean presetButtonPressStatus);

    /**
     * @brief  Method to get siriusxm no data popup status.
     * @return boolean : Status of siriusxm no data popup.
     */
    boolean getNoDataModalStatus();

    /**
     * @brief  Method to set the preset fallback status.
     * @return boolean : Status of the stored preset.
     */
    boolean getPresetFallbackStatus();

    /**
     * @brief Method to get siriusxm block explicit popup status.
     * @return boolean : Status of siriusxm block explicit popup.
     */
    boolean getBlockExplicitPopupStatus();

    /**
     * @brief  Method used to fetch the siriusxmHmi ChannelData.
     * @return SiriusxmHmiChannelData : Object of SiriusxmHmiChannelData.
     */
    SiriusxmHmiChannelData getChannelContent();

    /**
     * @brief  Call to store preset on preset button long press.
     * @param  index : preset index.
     * @param  presetContent : SiriusxmPresetContent object.
     * @return int : Store preset call status.
     */
    int storeMixedPreset(int index, SiriusxmPresetContent presetContent);

    /**
     * @brief  Method to get currently playing SiriusXm channel number.
     * @return long : Channel Number.
     */
    long getCurrentSxmChannel();

    /**
     * @brief This method is called to set preset list to Hmi data.
     * @param presetList : Preset list.
     */
    void setPresetListToHmiData(List<PresetInfo> presetList);

    /**
     * @brief Method to set the preset stored status.
     * @param storedStatus : Preset store status.
     */
    void setPresetStoredStatus(boolean storedStatus);

    /**
     * @brief  Method to get the preset stored status.
     * @return boolean : Returns the stored status.
     */
    boolean getPresetStoredStatus();
}
