/**
 * @file      IRadioWidgetNowPlayPresenter.java
 * @brief     This file contains the radio widget now play presenter methods
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author    Sridharan N
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.widgets;

import android.content.Context;

import com.mitsubishielectric.ahu.app.media.presentation.presenter.IMediaBasePresenter;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AmSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.FmSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmPresetInfo;

import java.util.List;

/**
 * @brief This interface is for
 *        {@link IRadioWidgetNowPlayPresenter}.
 */
public interface IRadioWidgetNowPlayPresenter extends IMediaBasePresenter {

    /**
     * @brief  Method to request radio seek.
     * @param  direction : seek next/previous station.
     * @param  mode : seek mode pi or frequency.
     * @return int : status of seek api.
     */
    int seek(int direction, int mode);

    /**
     * @brief Method to request radio fast seek.
     * @param direction : seek next/previous station.
     * @param mode : seek mode pi or frequency.
     * @param isDirectTune : Identify whether tune scan from direct tune or not.
     */
    void tuneScan(int direction, int mode, boolean isDirectTune);

    /**
     * @brief Method to cancel fast seek.
     */
    void cancelTuneScan();

    /**
     * @brief Method to stop fast seek.
     */
    void stopTuneScan();

    /**
     * @brief  Method to set fast seek scroll status.
     * @param scrollStatus : fast seek scroll status.
     */
    void setFastSeekScrollStatus(boolean scrollStatus);

    /**
     * @brief Method to get next valid frequency on step.
     * @param direction : seek next/previous station.
     * @param mode : seek mode either through frequency  or PI.
     * @param startFrequencyKhz : starting frequency from which step need to be start.
     * @param stepSize : value of rotary for next/previous directions
     */
    void step(int direction, int mode, int startFrequencyKhz, int stepSize);

    /**
     * @brief Method to tune to new frequency.
     * @param band : radio band.
     * @param frequency : frequency.
     */
    void tuneFrequency(int band, int frequency);

    /**
     * @brief  Method to get current station info for radio.
     * @return StationInfo : object of StationInfo.
     */
    StationInfo getCurrentStationInfo();

    /**
     * @brief Method to handle short press of preset button.
     * @param presetIndex : preset index where station should be stored.
     * @param stationIdInfo : Object of StationIdInfo.
     */
    int tunePreset(int presetIndex, StationIdInfo stationIdInfo);

    /**
     * @brief Method to notify station change.
     * @param stationInfo : Object of StationInfo class.
     */
    void onCurrentStationChanged(StationInfo stationInfo);

    /**
     * @brief Method for notify tune complete.
     * @param stationInfo : Object of StationInfo class.
     */
    void onTuneComplete(StationInfo stationInfo);

    /**
     * @brief Method for notify tune scan continue for fast seek.
     * @param stationInfo : Object of StationInfo class.
     */
    void onTuneScanContinue(StationInfo stationInfo);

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
     * @param  seekProgress : status of the seek.
     */
    void setSeekProgress(boolean seekProgress);

    /**
     * @brief This callback is notified when seek is completed or cancelled.
     * @param result : seek status success or cancelled.
     * @param stationInfo : object of StationInfo
     */
    void onSeekComplete(int result, StationInfo stationInfo);

    /**
     * @brief  Method to get the seek progress.
     * @return boolean : status of the fast seek.
     */
    boolean getFastSeekProgress();

    /**
     * @brief  Method to set the seek progress.
     * @param  fastSeeeekProgress : status of the fastseek.
     */
    void setFastSeekProgress(boolean fastSeeeekProgress);

    /**
     * @brief  Method to set the preset bank as enabled or disabled.
     * @param  presetStatus : Status of the preset bank.
     */
    void setEnablePresetBank(boolean presetStatus);

    /**
     * @brief This callback is notified when the fast seek is cancelled or completed.
     * @param result : status of the fast seek.
     * @param stationInfo : object of StationInfo.
     */
    void onTuneScanComplete(int result, StationInfo stationInfo);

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
     * @brief Method to get selected preset index
     * @return int : Index of selected preset.
     */
    int getHighLightedIndex();

    /**
     * @brief Method to get fast seek scroll status.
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
     * @brief Method to notify wave band change.
     * @param sourceStateInfo : source state info.
     */
    void onWaveBandChanged(SourceStateInfo sourceStateInfo);

    /**
     * @brief  Method to get current metadata info for radio.
     * @return MetaInfo : object of MetaInfo.
     */
    MetaInfo getCurrentMetadata();

    /**
     * @brief Method to notify Radio meta data.
     * @param metadataInfo : Object of MetaInfo class.
     */
    void onMetaDataChanged(MetaInfo metadataInfo);

    /**
     * @brief  This is method to get the preset items visible count.
     * @return int : Preset items visible count.
     */
    int getVisibleItemCount(Context context);

    /**
     * @brief  Method used for getting the market Type.
     * @return int: Returns the type of market.
     */
    int getMarketArea();

    /**
     * @brief  Method to get preset list based on visible item count.
     * @param  visibleItemCount : Number of item should be show in Now Playing.
     * @return List : List of PresetInfo.
     */
    List<PresetInfo> getPresetListVisibleItems(int visibleItemCount);

    /**
     * @brief  Call to store preset on preset button long press.
     * @param  index : preset index.
     * @param  presetContent : SiriusxmPresetContent object.
     * @return int : Store preset call status.
     */
    int storeMixedPreset(int index, Object presetContent);

    /**
     * @brief Method to notify the preset changes.
     * @param presetStatus : status for preset change.
     */
    void onPresetChanged(int presetStatus);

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
     * @brief  Method to get image update state ready.
     */
    void onNotifyImageUpdateState();

    /**
     * @brief Method to get siriusxm block explicit popup status.
     * @return boolean : Status of siriusxm block explicit popup.
     */
    boolean getBlockExplicitPopupStatus();

    /**
     * @brief  Method to release resources of {@link RadioWidgetNowPlayPresenterImpl}
     */
    void releaseModelResource();

    /**
     * @brief  This method is used to get the next source type.
     * @return int : Next source type.
     */
    int getNextSourceType();

    /**
     * @brief Method to notify the sxm game event
     * @param siriusxmPresetInfo : The game event info.
     */
    void onNotifyPresetGameEventInfo(SiriusxmPresetInfo siriusxmPresetInfo);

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
