/**
 * @file        IRadioWidgetNowPlayModel.java
 * @brief       This file contains the radio widget now play model methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sridharan N
 */

package com.mitsubishielectric.ahu.app.media.domain.model.radio.widgets;

import android.content.Context;

import com.mitsubishielectric.ahu.app.media.domain.model.IMediaBaseModel;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AmSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.FmSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;

import java.util.List;

/**
 * @brief This interface is for
 *        {@link IRadioWidgetNowPlayModel}.
 */
public interface IRadioWidgetNowPlayModel extends IMediaBaseModel {

    /**
     * @brief  Method to get current metadata info for radio.
     * @return MetaInfo : object of MetaInfo class.
     */
    MetaInfo getCurrentMetadata();

    /**
     * @brief  Method to get current station info for radio.
     * @return StationInfo : object of StationInfo class.
     */
    StationInfo getCurrentStationInfo();

    /**
     * @brief Method to get next valid frequency on step.
     * @param direction         : step next/previous station.
     * @param mode              : seek mode either through frequency  or PI.
     * @param startFrequencyKhz : starting frequency from which step need to be start.
     * @param stepSize          : value of rotary for next/previous directions
     */
    void step(int direction, int mode, int startFrequencyKhz, int stepSize);

    /**
     * @brief Method to tune to new frequency.
     * @param band      : radio band.
     * @param frequency : frequency.
     */
    void tuneFrequency(int band, int frequency);

    /**
     * @brief Default method to request radio seek.
     * @param direction : seek next/previous station.
     * @param mode : seek mode.
     * @param isDirectTune : Identify whether tune scan from direct tune or not.
     */
    void tuneScan(int direction, int mode, boolean isDirectTune);

    /**
     * @brief Method to cancel fast seek.
     */
    void cancelTuneScan();

    /**
     * @brief  Default method to request radio seek
     * @param  direction : seek next/previous station
     * @param  mode      : seek mode pi or frequency
     * @return int       : status of seek api.
     */
    int seek(int direction, int mode);

    /**
     * @brief Method to stop fast seek.
     */
    void stopTuneScan();

    /**
     * @brief Method to set fast seek scroll status.
     * @param scrollStatus : fast seek scroll status.
     */
    void setFastSeekScrollStatus(boolean scrollStatus);

    /**
     * @brief Method to handle short press of preset button.
     * @param presetIndex : preset index where station should be stored.
     * @param stationIdInfo : Object of StationIdInfo.
     */
    int tunePreset(int presetIndex, StationIdInfo stationIdInfo);

    /**
     * @brief Method to set the lowest preset index status.
     * @param presetButtonPressStatus : Variable to set preset browse list press status.
     */
    void setLowestIndexPreset(boolean presetButtonPressStatus);

    /**
     * @brief  Method to get the lowest preset index status.
     * @return boolean : Variable to set preset browse list press status.
     */
    boolean getLowestIndexPreset();

    /**
     * @brief  This method is called to play confirmation tone.
     * @param  toneType : Type of tone to be played.
     */
    void playConfirmationTone(int toneType);

    /**
     * @brief Method to set the preset button press status.
     * @param presetButtonPressStatus : Variable to set preset button press status.
     */
    void setPresetButtonPressStatus(boolean presetButtonPressStatus);

    /**
     * @brief  Method to get the preset button press status.
     * @return boolean : Returns preset button press status.
     */
    boolean getPresetButtonPressStatus();

    /**
     * @brief  This method is called to cancel the station seek. When this method is called
     *          seeking will be cancelled and the station at the start of the seek will be tuned.
     * @return int : returns the cancelSeek status.
     */
    int cancelSeek();

    /**
     * @brief  This method is called to stop the station seek. When this method is called
     *          seeking will be cancelled and the last detected station will be tuned.
     * @return int : returns the stopSeek status.
     */
    int stopSeek();

    /**
     * @brief  Method to get the seek progress.
     * @return boolean : status of the seek.
     */
    boolean getSeekProgress();

    /**
     * @brief  Method to set the seek progress.
     * @param  seekProgress : status of the seek progress.
     */
    void setSeekProgress(boolean seekProgress);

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
     * @brief  Method to set the preset bank as enabled or disabled.
     * @param  presetStatus : Status of the preset bank.
     */
    void setEnablePresetBank(boolean presetStatus);

    /**
     * @brief Method to set cancel fast seek.
     * @param cancelSeek : status of the fast seek (complete or not).
     */
    void setCancelSeek(boolean cancelSeek);

    /**
     * @brief  Method to get status of cancel fast seek.
     * @return boolean : status of the cancel fast seek.
     */
    boolean getCancelSeek();

    /**
     * @brief This is method to store the preset items touched position.
     * @param position : Preset item touch position.
     */
    void setTouchedPresetItemPosition(int position);

    /**
     * @brief Get the preset items from service.
     * @return List : Preset info list.
     */
    List<PresetInfo> getPresetList();

    /**
     * @brief Method to set highlighted index of preset.
     * @param index : Current highlighted index.
     */
    void setHighlightedIndex(int index);

    /**
     * @brief  Method to get fast seek scroll status.
     * @return boolean : Status of fast seek scroll.
     */
    boolean getFastSeekScrollStatus();

    /**
     * @brief  Method used for getting the seek progress status.
     * @return boolean: Status of seek progress.
     */
    boolean getSeekProgressStatus();

    /**
     * @brief  Method used for getting the fast seek progress status.
     * @return boolean: Status of fast seek progress.
     */
    boolean getFastSeekProgressStatus();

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
     * @brief Method to get preset list based on visible item count.
     * @param  visibleItemCount : Preset items visible count.
     * @return List : list of PresetInfo.
     */
    List<PresetInfo> getPresetListVisibleItems(int visibleItemCount);

    /**
     * @brief  Call to store preset on preset button long press.
     * @param  index : Preset index.
     * @param  presetContent : SiriusxmPresetContent object.
     * @return int : Store preset call status.
     */
    int storeMixedPreset(int index, Object presetContent);

    /**
     * @brief Method to get highlighted preset index.
     * @return int : Index of highlighted preset.
     */
    int getHighLightedIndex();

    /**
     * @brief  Method to tune channel.
     * @param  presetKey : Siriusxm Preset key.
     * @param  presetUnavailable : SXM preset is available or not.
     * @return int : Tune status.
     */
    int tunePresetWithKey(int presetKey, boolean presetUnavailable);

    /**
     * @brief This method is called to set preset list to Hmi data.
     * @param presetList : Preset list.
     */
    void setPresetListToHmiData(List<PresetInfo> presetList);

    /**
     * @brief This method is called to get preset list from Hmi data.
     * @return presetList : Preset list.
     */
    List<PresetInfo> getPresetListFromHmiData();

    /**
     * @brief  Method to set true if hard key is pressed.
     * @param isHardKeyPressed : Boolean to set true if hard key is pressed.
     */
    void setHardKeyPressStatus(boolean isHardKeyPressed);

    /**
     * @brief  Method to get status of hard key press.
     * @return boolean: Returns true if hard key is pressed.
     */
    boolean getHardKeyPressStatus();

    /**
     * @brief Method to get siriusxm block explicit popup status.
     * @return boolean : Status of siriusxm block explicit popup.
     */
    boolean getBlockExplicitPopupStatus();

    /**
     * @brief  This method is used to get the next source type.
     * @return int : Next switched source type.
     */
    int getNextSourceType();

    /**
     * @brief  Method to get the active button action.
     * @return int : Returns the active button action value.
     */
    int getActiveButtonAction();

    /**
     * @brief  This method is called to get AM setting information.
     * @return AmSettingInfo : returns AM setting information.
     */
    AmSettingInfo getAmSettingInfo();

    /**
     * @brief  This method is called to get FM setting information.
     * @return FmSettingInfo : returns FM setting information.
     */
    FmSettingInfo getFmSettingInfo();

    /**
     * @brief  Method to get alternative stations for the current broadcasting station
     * @return MetaInfo: Returns the alternative metaInfo for the current broadcasting station.
     */
    MetaInfo getLinkMetadataInfo();

    /**
     * Method to show KeySense Entertainment Mute Popup.
     */
    void showKeySenseEntertainmentMutePopup();
}
