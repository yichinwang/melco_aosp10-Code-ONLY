/**
 * @file        MixedPresetPresenterImpl.java
 * @brief       This file contains the mixed preset presenter implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Lasitha M
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.radio;

import android.content.Context;
import android.os.Handler;
import android.os.Parcelable;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiChannelData;
import com.mitsubishielectric.ahu.app.media.domain.model.radio.IMixedPresetModel;
import com.mitsubishielectric.ahu.app.media.domain.model.radio.MixedPresetModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.MediaBasePresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.IMixedPresetView;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmPresetInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 * @brief Implementation for Mixed preset presenter class.
 *        It contains the implementations for Mixed preset buttons and their long and short press.
 */
public class MixedPresetPresenterImpl extends MediaBasePresenterImpl
        implements IMixedPresetPresenter {

    /**
     * variable store object of IMixedPresetView.
     */
    private IMixedPresetView mMixedPresetView;

    /**
     * variable store object of IMixedPresetModel.
     */
    private IMixedPresetModel mMixedPresetModel;

    /**
     * Variable store object of handler.
     */
    private Handler mUiHandler;


    /**
     * @brief MixedPresetPresenterImpl constructor.
     * @param mixedPresetView : object of IMixedPresetView.
     */
    public MixedPresetPresenterImpl(IMixedPresetView mixedPresetView) {
        TraceLog.entryLog();
        mMixedPresetView = mixedPresetView;
        mMixedPresetModel = new MixedPresetModelImpl(this);
        // Initialize media base presenter class
        initBasePresenter(mMixedPresetView, mMixedPresetModel);
        mUiHandler = new Handler();
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get preset list based on visible item count.
     * @param  visibleItemCount : Number of item should be show in NP.
     * @return List : list of PresetInfo.
     */
    @Override
    public List<PresetInfo> getPresetListVisibleItems(int visibleItemCount) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMixedPresetModel.getPresetListVisibleItems(visibleItemCount);
    }

    /**
     * @brief  Call to store preset on preset button long press.
     * @param  index : preset index.
     * @param  stationInfo : StationInfo object.
     * @param  image : display image.
     * @return int : Store preset call status.
     */
    @Override
    public int storePreset(int index, StationInfo stationInfo, String image) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMixedPresetModel.storePreset(index, stationInfo, image);
    }

    /**
     * @brief  Call to store preset on preset button long press.
     * @param  index : preset index.
     * @param  presetContent : SiriusxmPresetContent object.
     * @return int : Store preset call status.
     */
    @Override
    public int storeMixedPreset(int index, Object presetContent) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMixedPresetModel.storeMixedPreset(index, presetContent);
    }

    /**
     * @brief  This method is called for get the preset items visible count.
     * @return int : Preset items visible count.
     */
    @Override
    public int getVisibleItemCount(Context context) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMixedPresetModel.getVisibleItemCount(context);
    }

    /**
     * @brief Method to handle short press of preset button.
     * @param presetIndex : preset index where station should be stored.
     * @param stationIdInfo : Object of StationIdInfo.
     * @return int : return tune preset status.
     */
    @Override
    public int tunePreset(int presetIndex, StationIdInfo stationIdInfo) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMixedPresetModel.tunePreset(presetIndex, stationIdInfo);
    }

    /**
     * @brief  Method for get current station information.
     * @return StationInfo : current station info.
     */
    @Override
    public StationInfo getRadioStationInfo() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMixedPresetModel.getRadioStationInfo();
    }

    /**
     * @brief  Method used to fetch the siriusxmHmi ChannelData.
     * @return siriusxmHmi ChannelData : Object of SiriusxmHmiChannelData.
     */
    @Override
    public SiriusxmHmiChannelData getChannelContent() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMixedPresetModel.getChannelContent();
    }

    /**
     * @brief Callback method to notify radio station change.
     * @param stationInfo : object of StationInfo class.
     */
    @Override
    public void onCurrentStationChanged(StationInfo stationInfo) {
        TraceLog.entryLog();
        mMixedPresetView.onCurrentStationChanged(stationInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify Radio wave band change status
     * @param sourceStateInfo : object of SourceStateInfo
     */
    @Override
    public void onWaveBandChanged(SourceStateInfo sourceStateInfo) {
        TraceLog.entryLog();
        mMixedPresetView.onWaveBandChanged(sourceStateInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief Callback method to notify preset change.
     * @param presetStatus : preset status from radio service.
     */
    @Override
    public void onPresetChanged(int presetStatus) {
        TraceLog.entryLog();
        mMixedPresetView.onPresetChanged(presetStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Callback method to notify tune complete.
     * @param stationInfo : object of StationInfo class.
     */
    @Override
    public void onTuneComplete(StationInfo stationInfo) {
        TraceLog.entryLog();
        mMixedPresetView.onTuneComplete(stationInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get the preset button press status.
     * @return boolean : variable to set preset button press status.
     */
    @Override
    public boolean getPresetButtonPressStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMixedPresetModel.getPresetButtonPressStatus();
    }

    /**
     * @brief  Method to get the preset recycler view state.
     * @return Parcelable : variable to set preset button press status.
     */
    @Override
    public Parcelable getRecyclerViewState() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMixedPresetModel.getRecyclerViewState();
    }

    /**
     * @brief Method to set the preset button press status.
     * @param presetButtonPressStatus : variable to set preset button press status.
     */
    @Override
    public void setPresetButtonPressStatus(boolean presetButtonPressStatus) {
        TraceLog.entryLog();
        mMixedPresetModel.setPresetButtonPressStatus(presetButtonPressStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the preset recycler view state.
     * @param recyclerViewState : variable to set preset button press status.
     */
    @Override
    public void setRecyclerViewState(Parcelable recyclerViewState) {
        TraceLog.entryLog();
        mMixedPresetModel.setRecyclerViewState(recyclerViewState);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the scroll position to db.
     * @param scrollPos : current scroll position.
     * @param isLeft : left scrolling status.
     * @param isRight : right scrolling status.
     */
    @Override
    public void setScrollPosition(int scrollPos, boolean isLeft, boolean isRight) {
        TraceLog.entryLog();
        mMixedPresetModel.setScrollPosition(scrollPos, isLeft, isRight);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get scroll position.
     * @return int : scroll position.
     */
    @Override
    public int getScrollPosition() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMixedPresetModel.getScrollPosition();
    }

    /**
     * @brief  Method to get left side scroll status.
     * @return boolean : left scroll status.
     */
    @Override
    public boolean getScrollLeftStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMixedPresetModel.getScrollLeftStatus();
    }

    /**
     * @brief  Method to get right side scroll status.
     * @return boolean : right scroll status.
     */
    @Override
    public boolean getScrollRightStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMixedPresetModel.getScrollRightStatus();
    }

    /**
     * @brief  Method to get fast seek scroll status.
     * @return boolean : Status of fast seek scroll.
     */
    @Override
    public boolean getFastSeekScrollStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMixedPresetModel.getFastSeekScrollStatus();
    }

    /**
     * @brief Method to set the lowest preset index status.
     * @param index : Current highlighted index.
     */
    @Override
    public void setHighlightedIndex(int index) {
        TraceLog.entryLog();
        mMixedPresetModel.setHighlightedIndex(index);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get the lowest preset index status.
     * @return int : Index of highlighted preset.
     */
    @Override
    public int getHighLightedIndex() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMixedPresetModel.getHighLightedIndex();
    }

    /**
     * @brief Method to set the preset browse list press status.
     * @param presetButtonPressStatus : Variable to set preset browse list press status.
     */
    @Override
    public void setLowestIndexPreset(boolean presetButtonPressStatus) {
        TraceLog.entryLog();
        mMixedPresetModel.setLowestIndexPreset(presetButtonPressStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get the preset browse list press status.
     * @return boolean : Variable to get preset browse list press status.
     */
    @Override
    public boolean getLowestIndexPreset() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMixedPresetModel.getLowestIndexPreset();
    }

    /**
     * @brief Method to set the mixed preset bank position.
     * @param position : Current preset position.
     * @param bandType : Radio waveband type.
     */
    @Override
    public void setPresetBankPosition(int position, int bandType) {
        TraceLog.entryLog();
        mMixedPresetModel.setPresetBankPosition(position, bandType);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get the mixed preset previous bank position.
     * @param  bandType : Radio waveband type.
     * @return int : Previous mixed preset position.
     */
    @Override
    public int getPresetBankPosition(int bandType) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMixedPresetModel.getPresetBankPosition(bandType);
    }

    /**
     * @brief  Method to get current radio waveband type.
     * @return int : Radio waveband type.
     */
    public int getCurrentWaveBandType() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMixedPresetModel.getCurrentWaveBandType();
    }

    /**
     * @brief  This method is called to cancel the station seek. When this method is called
     *         seeking will be cancelled and the station at the start of the seek will be tuned.
     * @return int: returns the cancelSeek status.
     */
    @Override
    public int cancelSeek() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMixedPresetModel.cancelSeek();
    }

    /**
     * @brief  This method is called to stop the station seek. When this method is called
     *         seeking will be cancelled and the last detected station will be tuned.
     * @return int: returns the stopSeek status.
     */
    @Override
    public int stopSeek() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMixedPresetModel.stopSeek();
    }

    /**
     * @brief  Method to get the seek progress.
     * @return boolean : status of the seek.
     */
    @Override
    public boolean getSeekProgress() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMixedPresetModel.getSeekProgress();
    }


    /**
     * @brief  Method to set the seek progress.
     * @param  seekProgress : status of the seek.
     */
    @Override
    public void setSeekProgress(boolean seekProgress) {
        TraceLog.entryLog();
        mMixedPresetModel.setSeekProgress(seekProgress);
        TraceLog.exitLog();
    }

    /**
     * @brief This callback is notified when seek is completed or cancelled.
     * @param result : seek status success or cancelled.
     * @param stationInfo : object of StationInfo
     */
    @Override
    public void onSeekComplete(int result, StationInfo stationInfo) {
        TraceLog.entryLog();
        mMixedPresetView.onSeekComplete(result, stationInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get the seek progress.
     * @return boolean : status of the fast seek.
     */
    @Override
    public boolean getFastSeekProgress() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMixedPresetModel.getFastSeekProgress();
    }


    /**
     * @brief  Method to set the seek progress.
     * @param  fastSeekProgress : status of the fast seek.
     */
    @Override
    public void setFastSeekProgress(boolean fastSeekProgress) {
        TraceLog.entryLog();
        mMixedPresetModel.setFastSeekProgress(fastSeekProgress);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to cancel fast seek.
     */
    @Override
    public void cancelTuneScan() {
        TraceLog.entryLog();
        mMixedPresetModel.cancelTuneScan();
        TraceLog.exitLog();
    }

    /**
     * @brief   Method to get the preset bank status ie, enabled or disabled.
     * @return  boolean : Status of the preset bank.
     */
    @Override
    public boolean getEnablePresetBank() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMixedPresetModel.getEnablePresetBank();
    }

    /**
     * @brief  Method to set the preset bank as enabled or disabled.
     * @param  presetStatus : Status of the preset bank.
     */
    @Override
    public void setEnablePresetBank(boolean presetStatus) {
        TraceLog.entryLog();
        mMixedPresetModel.setEnablePresetBank(presetStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to stop fast seek.
     */
    @Override
    public void stopTuneScan() {
        TraceLog.entryLog();
        mMixedPresetModel.stopTuneScan();
        TraceLog.exitLog();
    }

    /**
     * @brief  This is method to get the preset items touched position.
     * @return int : Preset items touch position.
     */
    @Override
    public int getTouchedPresetItemPosition() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMixedPresetModel.getTouchedPresetItemPosition();
    }

    /**
     * @brief This is method to store the preset items touched position.
     * @param position : Preset item touch position.
     */
    @Override
    public void setTouchedPresetItemPosition(int position) {
        TraceLog.entryLog();
        mMixedPresetModel.setTouchedPresetItemPosition(position);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get status while item select from browse.
     * @return  boolean : status of browse select.
     */
    @Override
    public boolean getStationSelectFromBrowse() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMixedPresetModel.getStationSelectFromBrowse();
    }

    /**
     * @brief Method to set status while item select from browse.
     * @param stationSelectStatus : status of browse select.
     */
    @Override
    public void setStationSelectFromBrowse(boolean stationSelectStatus) {
        TraceLog.entryLog();
        mMixedPresetModel.setStationSelectFromBrowse(stationSelectStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the source which is selected.
     * @param source : Source of the selected item in preset/favorite.
     */
    @Override
    public void setSelectedSource(int source) {
        TraceLog.entryLog();
        mMixedPresetModel.setSelectedSource(source);
        TraceLog.exitLog();
    }

    /**
     * @brief This callback is notified when the fast seek is cancelled or completed.
     * @param result : Status of the fast seek.
     * @param stationInfo : Object of StationInfo.
     */
    @Override
    public void onTuneScanComplete(int result, StationInfo stationInfo) {
        TraceLog.entryLog();
        mMixedPresetView.onTuneScanComplete(result, stationInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set true for find the band change status.
     * @param bandChange : band change status.
     */
    @Override
    public void setBandChangeStatus(boolean bandChange) {
        TraceLog.entryLog();
        mMixedPresetModel.setBandChangeStatus(bandChange);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to find the band change status.
     * @return boolean : band change status.
     */
    @Override
    public boolean getBandChangeStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMixedPresetModel.getBandChangeStatus();
    }


    /**
     * @brief  Method used for getting the market Type.
     * @return int: Returns the type of market.
     */
    @Override
    public int getMarketArea() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMixedPresetModel.getMarketArea();
    }

    /**
     * @brief This is method to store the preset items visible count.
     * @param visibleItemCount : Preset items visible count.
     */
    @Override
    public void setVisibleItemCount(int visibleItemCount) {
        TraceLog.entryLog();
        mMixedPresetModel.setVisibleItemCount(visibleItemCount);
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called to get channel availability.
     * @param  channelNumber : Channel number for checking availability.
     * @return Boolean : Channel available or not.
     */
    @Override
    public boolean getChannelAvailabilability(long channelNumber) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMixedPresetModel.getChannelAvailabilability(channelNumber);
    }

    /**
     * @brief This callback is notified when preset account information is updated.
     * @param index : Updated Preset number.
     */
    @Override
    public void onPresetAccountChanged(int index) {
        TraceLog.entryLog();
        mMixedPresetView.onPresetAccountChanged(index);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to tune channel.
     * @param  presetKey : Siriusxm Preset key.
     * @param  presetUnavailable : SXM preset is available or not..
     * @return int : Tune status.
     */
    @Override
    public int tunePresetWithKey(int presetKey, boolean presetUnavailable) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMixedPresetModel.tunePresetWithKey(presetKey, presetUnavailable);
    }

    /**
     * @brief  Method to get siriusxm preset.
     * @param functionType : Preset function type
     * @param isBlockExplicitCalled : Is from block explicit event or not.
     */
    @Override
    public void onNotifySiriusxmPresetList(int functionType, boolean isBlockExplicitCalled) {
        TraceLog.entryLog();
        mUiHandler.post(() -> mMixedPresetView
                .onNotifySiriusxmPresetList(functionType, isBlockExplicitCalled));
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get siriusxm game event.
     * @param siriusxmPresetInfo : List of preset info list
     */
    @Override
    public void onNotifyPresetGameEventInfo(SiriusxmPresetInfo siriusxmPresetInfo) {
        TraceLog.entryLog();
        mMixedPresetView.onNotifyPresetGameEventInfo(siriusxmPresetInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called to add sport team to alerts.
     * @param  teamId   : Team id of the sports team.
     * @param  leagueId : League id of the sports team.
     * @param  state    : Notification disable or enable state.
     * @return Integer  : Status of the api call will be returned.
     */
    @Override
    public int addSportsTeamAlertState(int teamId, int leagueId, boolean state) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMixedPresetModel.addSportsTeamAlertState(teamId, leagueId, state);
    }

    /**
     * @brief  Method to get all sports team alerts.
     * @return int : Api call status.
     */
    @Override
    public int getSportsAlerts() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMixedPresetModel.getSportsAlerts();
    }

    /**
     * @brief  Method to get currently playing SiriusXm channel number.
     * @return long : Channel Number.
     */
    @Override
    public long getCurrentSxmChannel() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMixedPresetModel.getCurrentSxmChannel();
    }

    /**
     * @brief Method to notify source change.
     * @param sourceStateInfo : Current source state.
     */
    @Override
    public void onNotifySourceStateChange(SourceStateInfo sourceStateInfo) {
        TraceLog.entryLog();
        mMixedPresetView.onNotifySourceStateChange(sourceStateInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get siriusxm no data popup status.
     * @return boolean : Status of siriusxm no data popup.
     */
    @Override
    public boolean getNoDataModalStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMixedPresetModel.getNoDataModalStatus();
    }

    /**
     * @brief Method to set the siriusxm tune preset flag to true.
     * @param isTunePreset : True or false.
     */
    @Override
    public void setIsTunepreset(boolean isTunePreset) {
        TraceLog.entryLog();
        mMixedPresetView.setIsTunepreset(isTunePreset);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get home team channel number.
     * @return long : Channel number.
     */
    public long getHomeTeamChannel() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMixedPresetModel.getHomeTeamChannel();
    }

    /**
     * @brief  Method to get away team channel number.
     * @return long : Channel number.
     */
    public long getAwayTeamChannel() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMixedPresetModel.getAwayTeamChannel();
    }

    /**
     * @brief  Method to set the preset fallback status.
     * @return boolean : Status of the stored preset.
     */
    public boolean getPresetFallbackStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMixedPresetModel.getPresetFallbackStatus();
    }

    /**
     * @brief Method to navigate sxm screens while notification click.
     * @param screen : Screen name of sxm.
     */
    @Override
    public void sxmScreenNavigationEvent(String screen) {
        TraceLog.entryLog();
        mMixedPresetView.sxmScreenNavigationEvent(screen);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get siriusxm block explicit popup status.
     * @return boolean : Status of siriusxm block explicit popup.
     */
    public boolean getBlockExplicitPopupStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMixedPresetModel.getBlockExplicitPopupStatus();
    }

    /**
     * @brief  Method to get the reception status.
     * @return int : Status of the reception.
     */
    @Override
    public int getReceptionStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMixedPresetModel.getReceptionStatus();
    }

    /**
     * @brief  Method to get Siriusxm preset list.
     */
    @Override
    public void getSiriusxmPreset() {
        TraceLog.entryLog();
        mMixedPresetModel.getSiriusxmPreset();
        TraceLog.exitLog();
    }

    /**
     * @brief  To get the current station info.
     * @return StationInfo : current radio station info.
     */
    @Override
    public StationInfo getCurrentStationInfo() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMixedPresetModel.getCurrentStationInfo();
    }

    /**
     * @brief  Get the preset list from service.
     * @return List : preset info list.
     */
    @Override
    public List<PresetInfo> getPresetList() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMixedPresetModel.getPresetList();
    }

    /**
     * @brief  Method to get currently playing SiriusXm channel number.
     * @return long : Channel Number.
     */
    @Override
    public long getLoadingStateInfoChannel() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMixedPresetModel.getLoadingStateInfoChannel();
    }

    /**
     * @brief This method is called to notify to set lowest preset index
     *         in widget after Tune scroll (Hardkey).
     */
    @Override
    public void onNotifyUpdateLowestIndexPreset() {
        mMixedPresetView.onNotifyUpdateLowestIndexPreset();
    }

    /**
     * @brief This method is called to set preset list to Hmi data.
     * @param presetList : Preset list.
     */
    @Override
    public void setPresetListToHmiData(List<PresetInfo> presetList) {
        mMixedPresetModel.setPresetListToHmiData(presetList);
    }

    /**
     * @brief This method is called to get preset list from Hmi data.
     * @return presetList : Preset list.
     */
    @Override
    public List<PresetInfo> getPresetListFromHmiData() {
        return mMixedPresetModel.getPresetListFromHmiData();
    }

    /**
     * @brief  Method to set true if hard key is pressed.
     * @param isHardKeyPressed : Boolean to set true if hard key is pressed.
     */
    @Override
    public void setHardKeyPressStatus(boolean isHardKeyPressed) {
        mMixedPresetModel.setHardKeyPressStatus(isHardKeyPressed);
    }

    /**
     * @brief  Method to get status of hard key press. Used to not set lowest index as true
     *         on source change when hard key pressed from widget.
     * @return boolean: Returns true if hard key is pressed.
     */
    @Override
    public boolean getHardKeyPressStatus() {
        return mMixedPresetModel.getHardKeyPressStatus();
    }

    /**
     * @brief Method to set the preset stored status.
     * @param storedStatus : Preset store status.
     */
    @Override
    public void setPresetStoredStatus(boolean storedStatus) {
        mMixedPresetModel.setPresetStoredStatus(storedStatus);
    }

    /**
     * @brief  Method to get the preset stored status.
     * @return boolean : Returns the stored status.
     */
    @Override
    public boolean getPresetStoredStatus() {
        return mMixedPresetModel.getPresetStoredStatus();
    }

    /**
     * @brief  Method to get image update state ready.
     */
    @Override
    public void onNotifyImageUpdateState() {
        mMixedPresetView.onNotifyImageUpdateState();
    }

    /**
     * @brief  This method is used to get the next source type.
     * @return int : Next source type.
     */
    @Override
    public int getNextSourceType() {
        return mMixedPresetModel.getNextSourceType();
    }

}
