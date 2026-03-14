/**
 * @file        IRadioPopupPresetPlayingPresenter.java
 * @brief       This file contains  RadioPopupPresetPlaying presenter methods.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Hemen.
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.radio;

import android.content.Context;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiChannelData;
import com.mitsubishielectric.ahu.app.media.domain.model.radio.RadioPopupPresetPlayingModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.IMediaBasePresenter;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;

import java.util.ArrayList;

/**
 * @brief This interface is for {@link RadioPopupPresetPlayingPresenterImpl} class.
 */
public interface IRadioPopupPresetPlayingPresenter extends IMediaBasePresenter {

    /**
     * @brief Method to request presetInfo list.
     */
    void getPresetInfoList(Context context);

    /**
     * @brief Method to be invoked after getting PresetInfo List successfully.
     * @param presetInfos : PresetInfo List.
     */
    void onNotifyGetPresetInfoListSuccess(ArrayList<PresetInfo> presetInfos);

    /**
     * @brief Method to be invoked after getting PresetInfo List, on failed case.
     * @param errorMsg : Error message during failed getting channel list.
     */
    void onNotifyGetPresetInfoListFailure(String errorMsg);

    /**
     * @brief method to tune presetInfo.
     * @param  presetIndex : PresetInfo index .
     * @param  stationIdInfo : Object of StationIdInfo.
     */
    void tunePreset(int presetIndex, StationIdInfo stationIdInfo);

    /**
     * @brief  Method to notify status after tuning stationInfo.
     * @param  status : Tune status of the particular stationInfo.
     */
    void onNotifyTuneStationStatus(int status);

    /**
     * @brief This is method to store the preset items touched position.
     * @param position : Preset item touch position.
     */
    void setTouchedPresetItemPosition(int position);

    /**
     * @brief Method to set the source which is selected.
     * @param source : Source of the selected item in preset/favorite.
     */
    void setSelectedSource(int source);

    /**
     * @brief Method to set selected preset index.
     * @param index : Current index position.
     */
    void setHighlightedIndex(int index);

    /**
     * @brief  Method to release resources of {@link RadioPopupPresetPlayingModelImpl}
     */
    void releaseModelResource();

    /**
     * @brief Method to set the preset button press status.
     * @param presetButtonPressStatus : variable to set preset button press status.
     */
    void setPresetButtonPressStatus(boolean presetButtonPressStatus);

    /**
     * @brief Method to get highlighted preset index.
     * @return int : Index of highlighted preset.
     */
    int getHighLightedIndex();

    /**
     * @brief  This is method to get the preset items touched position.
     * @return int : Preset items touch position.
     */
    int getTouchedPresetItemPosition();

    /**
     * @brief  Method to get current station
     * @return StationInfo : Object of StationInfo
     */
    StationInfo getRadioStationInfo();

    /**
     * @brief  Method used for getting the market Type.
     * @return int: Returns the type of market.
     */
    int getMarketArea();

    /**
     * @brief  This method is called to get channel availability.
     * @param  channelNum : Channel number for checking availability.
     * @return Boolean : Channel available or not.
     */
    boolean getChannelAvailabilability(long channelNum);

    /**
     * @brief  Method to tune channel.
     * @param  presetKey : Siriusxm Preset key.
     * @param  presetUnavailable : SXM preset is available or not.
     * @return int : Tune status.
     */
    int tunePresetWithKey(int presetKey, boolean presetUnavailable);

    /**
     * @brief  Method to get siriusxm no data popup status.
     * @return boolean : Status of siriusxm no data popup.
     */
    boolean getNoDataModalStatus();

    /**
     * @brief  Method to get currently playing SiriusXm channel number.
     * @return long : Channel Number.
     */
    long getCurrentSxmChannel();

    /**
     * @brief  Method to get the current source state info.
     * @return SourceStateInfo : Object of SourceStateInfo.
     */
    SourceStateInfo getCurrentSource();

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
     * @brief Method to set the visible item count.
     * @param count : Count to be set.
     */
    void setVisibleItemCount(int count);

    /**
     * @brief  Method to set status of station tuned.
     * @param  stationTunedStatus : Station tuned status.
     */
    void setStationTunedStatus(boolean stationTunedStatus);

    /**
     * @brief  Method to store preset on preset button long press.
     * @param  index         : Preset index.
     * @param  presetContent : SiriusxmPresetContent object.
     * @return int           : Store preset call status.
     */
    int storeMixedPreset(int index, Object presetContent);

    /**
     * @brief Method to set the lowest preset index status.
     * @param presetButtonPressStatus : Variable to set preset browse list press status.
     */
    void setLowestIndexPreset(boolean presetButtonPressStatus);

    /**
     * @brief Method to notify the preset changes.
     * @param presetStatus : Status for preset change.
     */
    void onPresetChanged(int presetStatus);

    /**
     * @brief  Method used to fetch the siriusxmHmi ChannelData.
     * @return siriusxmHmi ChannelData : Object of SiriusxmHmiChannelData.
     */
    SiriusxmHmiChannelData getCurrentChannelInfo();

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

    /**
     * @brief This method is used to refresh the preset popup.
     */
    void refreshAllPresets();

    /**
     * @brief This method will notify SXM tune request event.
     */
    void notifyTuneRequest();
}
