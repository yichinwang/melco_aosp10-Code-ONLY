/**
 * @file        IMixedPresetPresenter.java
 * @brief       This file contains the mixed preset radio presenter interface methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Lasitha M
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.radio;

import android.content.Context;
import android.os.Parcelable;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiChannelData;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.IMediaBasePresenter;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmPresetInfo;

import java.util.List;


/**
 * @brief This interface is for
 *        {@link MixedPresetPresenterImpl}.
 */
public interface IMixedPresetPresenter extends IMediaBasePresenter {

    /**
     * @brief  Method to get preset list based on visible item count.
     * @param  visibleItemCount : Number of item should be show in Now Playing.
     * @return List : List of PresetInfo.
     */
    List<PresetInfo> getPresetListVisibleItems(int visibleItemCount);

    /**
     * @brief  Call to store preset on preset button long press.
     * @param  index : preset index.
     * @param  stationInfo : StationInfo object.
     * @param  image : display image.
     * @return int : Store preset call status.
     */
    int storePreset(int index, StationInfo stationInfo, String image);

    /**
     * @brief  Call to store preset on preset button long press.
     * @param  index : preset index.
     * @param  presetContent : SiriusxmPresetContent object.
     * @return int : Store preset call status.
     */
    int storeMixedPreset(int index, Object presetContent);

    /**
     * @brief  Method to handle short press of preset button.
     * @param  presetIndex : preset index where station should be stored.
     * @param  stationIdInfo : Object of StationIdInfo.
     * @return int : return tune preset status.
     */
    int tunePreset(int presetIndex, StationIdInfo stationIdInfo);

    /**
     * @brief  Method to get current station info for radio.
     * @return StationInfo : object of StationInfo class.
     */
    @Override
    StationInfo getRadioStationInfo();

    /**
     * @brief  Method used to fetch the siriusxmHmi ChannelData.
     * @return siriusxmHmi ChannelData : Object of SiriusxmHmiChannelData.
     */
    @Override
    SiriusxmHmiChannelData getChannelContent();

    /**
     * @brief  Method to get the preset button press status.
     * @return boolean : variable to set preset button press status.
     */
    boolean getPresetButtonPressStatus();

    /**
     * @brief  Method to get the preset recycler view state.
     * @return Parcelable : variable to set preset recycler view state.
     */
    Parcelable getRecyclerViewState();

    /**
     * @brief Method to set the preset button press status.
     * @param presetButtonPressStatus : variable to set preset button press status.
     */
    void setPresetButtonPressStatus(boolean presetButtonPressStatus);

    /**
     * @brief Method to set the preset recycler view state.
     * @param recyclerViewState : variable to set preset recycler view state.
     */
    void setRecyclerViewState(Parcelable recyclerViewState);

    /**
     * @brief Method to set scroll position to db.
     * @param scrollPos  : current scroll position.
     * @param isLeft : left scrolling status.
     * @param isRight : right scrolling status.
     */
    void setScrollPosition(int scrollPos, boolean isLeft, boolean isRight);

    /**
     * @brief  Method to get scroll position.
     * @return int : scroll position.
     */
    int getScrollPosition();

    /**
     * @brief  Method to get left side scroll status.
     * @return boolean : left scroll status.
     */
    boolean getScrollLeftStatus();

    /**
     * @brief  Method to get right side scroll status.
     * @return boolean : right scroll status.
     */
    boolean getScrollRightStatus();

    /**
     * @brief Method to notify station change.
     * @param stationInfo : Station info
     */
    void onCurrentStationChanged(StationInfo stationInfo);

    /**
     * @brief Method to notify the preset changes
     * @param presetStatus : status for preset change
     */
    void onPresetChanged(int presetStatus);

    /**
     * @brief Method for notify tune complete
     * @param stationInfo : Object of StationInfo class
     */
    void onTuneComplete(StationInfo stationInfo);

    /**
     * @brief  Method to get fast seek scroll status.
     * @return boolean : Status of fast seek scroll.
     */
    boolean getFastSeekScrollStatus();

    /**
     * @brief Method to set highlighted index of preset.
     * @param index : Current highlighted index.
     */
    void setHighlightedIndex(int index);

    /**
     * @brief  Method to get highlighted preset index.
     * @return int : Index of highlighted preset.
     */
    int getHighLightedIndex();

    /**
     * @brief  This is method to get the preset items visible count.
     * @return int : Preset items visible count.
     */
    int getVisibleItemCount(Context context);

    /**
     * @brief Method to set the lowest preset index status.
     * @param presetBrowseButtonPressStatus : Variable to set preset browse list press status.
     */
    void setLowestIndexPreset(boolean presetBrowseButtonPressStatus);


    /**
     * @brief  Method to get the lowest preset index status.
     * @return boolean : Variable to get preset browse list press status.
     */
    boolean getLowestIndexPreset();

    /**
     * @brief  Method to set the mixed preset bank position.
     * @param position : Current preset position.
     * @param bandType : Radio waveband type.
     */
    void setPresetBankPosition(int position, int bandType);

    /**
     * @brief  Method to get the mixed preset previous bank position.
     * @param  bandType : Radio waveband type.
     * @return int : Previous mixed preset position.
     */
    int getPresetBankPosition(int bandType);

    /**
     * @brief  Method to get current radio waveband type.
     * @return int : Radio waveband type.
     */
    int getCurrentWaveBandType();

    /**
     * @brief  This method is called to cancel the station seek. When this method is called
     *         seeking will be cancelled and the station at the start of the seek will be tuned.
     * @return int: returns the cancelSeek status.
     */
    int cancelSeek();

    /**
     * @brief  This method is called to stop the station seek. When this method is called
     *         seeking will be cancelled and the last detected station will be tuned.
     * @return int: returns the stopSeek status.
     */
    int stopSeek();


    /**
     * @brief  Method to get the seek progress.
     * @return boolean : status of the seek.
     */
    boolean getSeekProgress();

    /**
     * @brief Method to set the seek progress.
     * @param  seekProgress : status of the seek.
     */
    void setSeekProgress(boolean seekProgress);

    /**
     * @brief This callback is notified when seek is completed or cancelled.
     * @param result : seek status success or cancelled.
     * @param stationInfo : object of StationInfo.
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
     * @brief Method to cancel fast seek.
     */
    void cancelTuneScan();

    /**
     * @brief  Method to get the preset bank status ie, enabled or disabled.
     * @return boolean : Status of the preset bank.
     */
    boolean getEnablePresetBank();

    /**
     * @brief  Method to set the preset bank as enabled or disabled.
     * @param  presetStatus : Status of the preset bank.
     */
    void setEnablePresetBank(boolean presetStatus);

    /**
     * @brief Method to stop fast seek.
     */
    void stopTuneScan();

    /**
     * @brief  This is method to get the preset items touched position.
     * @return int : Preset items touch position.
     */
    int getTouchedPresetItemPosition();

    /**
     * @brief This is method to store the preset items touched position.
     * @param position : Preset item touch position.
     */
    void setTouchedPresetItemPosition(int position);

    /**
     * @brief Method to get status while item select from browse.
     * @return boolean : status of browse select.
     */
    boolean getStationSelectFromBrowse();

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
     * @brief This callback is notified when the fast seek is cancelled or completed.
     * @param result : Status of the fast seek.
     * @param stationInfo : Object of StationInfo.
     */
    void onTuneScanComplete(int result, StationInfo stationInfo);

    /**
     * @brief Method to notify wave band change.
     * @param sourceStateInfo : source state info.
     */
    void onWaveBandChanged(SourceStateInfo sourceStateInfo);

    /**
     * @brief Method to set true for find the band change status.
     * @param bandChange : band change status.
     */
    void setBandChangeStatus(boolean bandChange);

    /**
     * @brief Method to find the band change status.
     * @return boolean : band change status.
     */
    boolean getBandChangeStatus();

    /**
     * @brief  Method used for getting the market Type.
     * @return int: Returns the type of market.
     */
    int getMarketArea();

    /**
     * @brief This is method to store the preset items visible count.
     * @param visibleItemCount : Preset items visible count.
     */
    void setVisibleItemCount(int visibleItemCount);

    /**
     * @brief  This method is called to get channel availability.
     * @param  channelNumber : Channel number for checking availability.
     * @return Boolean : Channel available or not.
     */
    boolean getChannelAvailabilability(long channelNumber);

    /**
     * @brief This callback is notified when preset account information is updated.
     * @param index : Updated Preset number.
     */
    void onPresetAccountChanged(int index);

    /**
     * @brief  Method to tune channel.
     * @param  presetKey : Siriusxm Preset key.
     * @param  presetUnavailable : SXM preset is available or not.
     * @return int : Tune status.
     */
    int tunePresetWithKey(int presetKey, boolean presetUnavailable);

    /**
     * @brief Method to notify the sxm preset list
     * @param functionType : Preset function type.
     * @param isBlockExplicitCalled : Is from block explicit event or not.
     */
    void onNotifySiriusxmPresetList(int functionType, boolean isBlockExplicitCalled);

    /**
     * @brief Method to notify the sxm game event
     * @param siriusxmPresetInfo : preset info
     */
    void onNotifyPresetGameEventInfo(SiriusxmPresetInfo siriusxmPresetInfo);

    /**
     * @brief  This method is called to add sport team to alerts.
     * @param  teamId   : Team id of the sports team.
     * @param  leagueId : League id of the sports team.
     * @param  state    : Notification disable or enable state.
     * @return Integer  : Status of the api call will be returned.
     */
    int addSportsTeamAlertState(int teamId, int leagueId, boolean state);

    /**
     * @brief  Method to get all sports team alerts.
     * @return int : Api call status.
     */
    int getSportsAlerts();

    /**
     * @brief  Method to get currently playing SiriusXm channel number.
     * @return long : Channel Number.
     */
    long getCurrentSxmChannel();

    /**
     * @brief  Method to get siriusxm no data popup status.
     * @return boolean : Status of siriusxm no data popup.
     */
    boolean getNoDataModalStatus();

    /**
     * @brief Method to set the siriusxm tune preset flag to true.
     * @param isTunePreset : True or false.
     */
    void setIsTunepreset(boolean isTunePreset);

    /**
     * @brief  Method to get home team channel number.
     * @return long : Channel number.
     */
    long getHomeTeamChannel();

    /**
     * @brief  Method to get away team channel number.
     * @return long : Channel number.
     */
    long getAwayTeamChannel();

    /**
     * @brief  Method to set the preset fallback status.
     * @return boolean : Status of the stored preset.
     */
    boolean getPresetFallbackStatus();


    /**
     * @brief Method to navigate sxm screens while notification click.
     * @param screen : Screen name of sxm.
     */
    void sxmScreenNavigationEvent(String screen);

    /**
     * @brief Method to get siriusxm block explicit popup status.
     * @return boolean : Status of siriusxm block explicit popup.
     */
    boolean getBlockExplicitPopupStatus();

    /**
     * @brief  Method to get the reception status.
     * @return int : Status of the reception.
     */
    int getReceptionStatus();

    /**
     * @brief  Method to get Siriusxm preset list.
     */
    void getSiriusxmPreset();

    /**
     * @brief  Method to get current station info for radio.
     * @return StationInfo : object of StationInfo.
     */
    StationInfo getCurrentStationInfo();

    /**
     * @brief Get the preset items from service.
     * @return List : Preset info list.
     */
    List<PresetInfo> getPresetList();

    /**
     * @brief  Method to get currently playing SiriusXm channel number.
     * @return long : Channel Number.
     */
    long getLoadingStateInfoChannel();

    /**
     * @brief This method is called to notify to set lowest preset index
     *         in widget after Tune scroll (Hardkey).
     */
    void onNotifyUpdateLowestIndexPreset();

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
     * @brief  Method to get image update state ready.
     */
    void onNotifyImageUpdateState();

    /**
     * @brief  This method is used to get the next source type.
     * @return int : Next source type.
     */
    int getNextSourceType();

}
