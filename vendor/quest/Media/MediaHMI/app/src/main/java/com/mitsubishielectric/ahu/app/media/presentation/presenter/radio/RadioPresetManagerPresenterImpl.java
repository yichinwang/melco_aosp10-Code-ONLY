/**
 * @file        RadioPresetManagerPresenterImpl.java
 * @brief       This file contains IRadioPresetManagerPresenter implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sridharan N
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.radio;

import android.content.Context;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiChannelData;
import com.mitsubishielectric.ahu.app.media.domain.model.radio.IRadioPresetManagerModel;
import com.mitsubishielectric.ahu.app.media.domain.model.radio.RadioPresetManagerModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.MediaBasePresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.IRadioPresetManagerView;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmPresetContent;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 * @brief Implementation of Preset Manager class.
 *        This class contain implementation for radio preset manager presenter.
 */
public class RadioPresetManagerPresenterImpl extends MediaBasePresenterImpl
        implements IRadioPresetManagerPresenter {

    /**
     * variable to store object of IRadioPresetManagerView.
     */
    private IRadioPresetManagerView mIRadioBrowsePmListView;

    /**
     * variable to store object of IRadioPresetManagerModel.
     */
    private IRadioPresetManagerModel mIRadioBrowsePmListModel;

    /**
     * @brief RadioBrowseModelImpl constructor.
     * @param radioBrowsePmView : object of IRadioBrowsePMView.
     */
    public RadioPresetManagerPresenterImpl(IRadioPresetManagerView radioBrowsePmView) {
        TraceLog.entryLog();
        mIRadioBrowsePmListView = radioBrowsePmView;
        mIRadioBrowsePmListModel = new RadioPresetManagerModelImpl(this);
        initBasePresenter(mIRadioBrowsePmListView, mIRadioBrowsePmListModel);
        TraceLog.exitLog();
    }

    /**
     * @brief  Get the preset list from service.
     * @return List : preset info list.
     */
    @Override
    public List<PresetInfo> getPresetList() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return this.mIRadioBrowsePmListModel.getPresetList();
    }

    /**
     * @brief  Call to store preset on preset button long press.
     * @param  presetIndex : preset index.
     * @param  stationInfo : StationInfo object.
     * @param  stationIcon : display image.
     * @return int : returns the store preset call status.
     */
    @Override
    public int storePreset(int presetIndex, StationInfo stationInfo, String stationIcon) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mIRadioBrowsePmListModel.storePreset(presetIndex, stationInfo, stationIcon);
    }

    /**
     * @brief  This method is called to delete the preset.
     * @param  presetIndex : deleted preset number.
     * @return int : return the delete preset call status.
     */
    @Override
    public int deletePreset(int presetIndex) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mIRadioBrowsePmListModel.deletePreset(presetIndex);
    }

    /**
     * @brief  This method is called to delete the Sirius preset.
     * @param  presetIndex : deleted preset number.
     * @return int : returns the deletePreset call status.
     */
    @Override
    public int deleteSiriusPreset(int presetIndex) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mIRadioBrowsePmListModel.deleteSiriusPreset(presetIndex);
    }

    /**
     * @brief  Method to handle short press of preset button.
     * @param  presetIndex : preset index where station should be stored.
     * @param  stationIdInfo : preset index where station should be stored.
     * @return int : returns the tune preset call status.
     */
    @Override
    public int tunePreset(int presetIndex, StationIdInfo stationIdInfo) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mIRadioBrowsePmListModel.tunePreset(presetIndex, stationIdInfo);
    }

    /**
     * @brief Method will return status if preset is store.
     * @param presetStatus : status.
     */
    @Override
    public void onPresetChanged(int presetStatus) {
        TraceLog.entryLog();
        mIRadioBrowsePmListView.onPresetChanged(presetStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify the current station change.
     * @param stationInfo : object of StationInfo class.
     */
    @Override
    public void onCurrentStationChanged(StationInfo stationInfo) {
        TraceLog.entryLog();
        mIRadioBrowsePmListView.onCurrentStationChanged(stationInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify the tune complete.
     * @param stationInfo : object of StationInfo class.
     */
    @Override
    public void onTuneComplete(StationInfo stationInfo) {
        TraceLog.entryLog();
        mIRadioBrowsePmListView.onTuneComplete(stationInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set highlighted index of preset.
     * @param index : Current highlighted index.
     */
    @Override
    public void setHighlightedIndex(int index) {
        TraceLog.entryLog();
        mIRadioBrowsePmListModel.setHighlightedIndex(index);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get highlighted preset index.
     * @return int : Index of highlighted preset.
     */
    @Override
    public int getHighLightedIndex() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mIRadioBrowsePmListModel.getHighLightedIndex();
    }

    /**
     * @brief This is method to store the preset items visible count.
     * @param visibleItemCount : Preset items visible count.
     */
    @Override
    public void setVisibleItemCount(int visibleItemCount) {
        TraceLog.entryLog();
        mIRadioBrowsePmListModel.setVisibleItemCount(visibleItemCount);
        TraceLog.exitLog();
    }

    /**
     * @brief  This is method to get the preset items visible count.
     * @return int : Preset items visible count.
     */
    @Override
    public int getVisibleItemCount(Context context) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mIRadioBrowsePmListModel.getVisibleItemCount(context);
    }

    /**
     * @brief  Method used for getting the market Type.
     * @return int: Returns the type of market.
     */
    @Override
    public int getMarketArea() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mIRadioBrowsePmListModel.getMarketArea();
    }

    /**
     * @brief  Method to request the state of audio ie,Mute On or Mute Off.
     * @return int : Mute state either mute on or mute off.
     */
    @Override
    public int requestRadioMuteState() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mIRadioBrowsePmListModel.requestRadioMuteState();
    }

    /**
     * @brief Method to changing the audio mute state.
     * @param state : Mute state either mute on or mute off.
     */
    @Override
    public void changeRadioMute(int state) {
        TraceLog.entryLog();
        mIRadioBrowsePmListModel.changeRadioMute(state);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the preset browse list press status.
     * @param presetButtonPressStatus : Variable to set preset browse list press status.
     */
    @Override
    public void setLowestIndexPreset(boolean presetButtonPressStatus) {
        TraceLog.entryLog();
        mIRadioBrowsePmListModel.setLowestIndexPreset(presetButtonPressStatus);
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
        return mIRadioBrowsePmListModel.getLowestIndexPreset();
    }

    /**
     * @brief  Method to play confirmation tone.
     * @param  toneType : Type of tone to be played
     */
    @Override
    public void playConfirmationTone(int toneType) {
        TraceLog.entryLog();
        mIRadioBrowsePmListModel.playConfirmationTone(toneType);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set status while item select from browse.
     * @param stationSelectStatus : status of browse select.
     */
    @Override
    public void setStationSelectFromBrowse(boolean stationSelectStatus) {
        TraceLog.entryLog();
        mIRadioBrowsePmListModel.setStationSelectFromBrowse(stationSelectStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief This is method to store the preset items touched position.
     * @param position : Preset item touch position.
     */
    @Override
    public void setTouchedPresetItemPosition(int position) {
        TraceLog.entryLog();
        mIRadioBrowsePmListModel.setTouchedPresetItemPosition(position);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the source which is selected.
     * @param source : Source of the selected item in preset/favorite.
     */
    @Override
    public void setSelectedSource(int source) {
        TraceLog.entryLog();
        mIRadioBrowsePmListModel.setSelectedSource(source);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method used for getting the market Type.
     * @return int: Returns the type of market.
     */
    @Override
    public int getMarketType() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mIRadioBrowsePmListModel.getMarketType();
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
        return mIRadioBrowsePmListModel.getChannelAvailabilability(channelNumber);
    }

    /**
     * @brief  This method is called for checking list containing siriusxm channel or not.
     * @return boolean : Return status.
     */
    @Override
    public boolean isContainSxmChannel() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mIRadioBrowsePmListModel.isContainSxmChannel();
    }

    /**
     * @brief This callback is notified when seek is completed or cancelled.
     * @param result : seek status success or cancelled.
     * @param stationInfo : object of StationInfo
     */
    @Override
    public void onSeekComplete(int result, StationInfo stationInfo) {
        TraceLog.entryLog();
        mIRadioBrowsePmListView.onSeekComplete(result, stationInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to tune channel.
     * @param  presetKey : Siriusxm Preset key.
     * @param  presetUnavailable : Preset unavailable status.
     * @return int : Tune status.
     */
    @Override
    public int tunePresetWithKey(int presetKey, boolean presetUnavailable) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mIRadioBrowsePmListModel.tunePresetWithKey(presetKey, presetUnavailable);
    }

    /**
     * @brief Method to set the preset button press status.
     * @param presetButtonPressStatus : variable to set preset button press status.
     */
    @Override
    public void setPresetButtonPressStatus(boolean presetButtonPressStatus) {
        TraceLog.entryLog();
        mIRadioBrowsePmListModel.setPresetButtonPressStatus(presetButtonPressStatus);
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
        return mIRadioBrowsePmListModel.getNoDataModalStatus();
    }

    /**
     * @brief Method to reload preset list adapter.
     */
    @Override
    public void reloadPresetadapter() {
        TraceLog.entryLog();
        mIRadioBrowsePmListView.reloadPresetadapter();
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to set the preset fallback status.
     * @return boolean : Status of the stored preset.
     */
    public boolean getPresetFallbackStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mIRadioBrowsePmListModel.getPresetFallbackStatus();
    }

    /**
     * @brief Method to refresh preset adapter with updated list.
     */
    @Override
    public void reloadPresetList() {
        TraceLog.entryLog();
        mIRadioBrowsePmListView.reloadPresetList();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get siriusxm block explicit popup status.
     * @return boolean : Status of siriusxm block explicit popup.
     */
    public boolean getBlockExplicitPopupStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mIRadioBrowsePmListModel.getBlockExplicitPopupStatus();
    }

    /**
     * @brief Method to navigate sxm screens while notification click.
     * @param screen : Screen name of sxm.
     */
    @Override
    public void sxmScreenNavigationEvent(String screen) {
        TraceLog.entryLog();
        mIRadioBrowsePmListView.sxmScreenNavigationEvent(screen);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method used to fetch the siriusxmHmi ChannelData.
     * @return SiriusxmHmiChannelData : Object of SiriusxmHmiChannelData.
     */
    @Override
    public SiriusxmHmiChannelData getChannelContent() {
        return mIRadioBrowsePmListModel.getChannelContent();
    }

    /**
     * @brief  Call to store preset on preset button long press.
     * @param  index : preset index.
     * @param  presetContent : SiriusxmPresetContent object.
     * @return int : Store preset call status.
     */
    @Override
    public int storeMixedPreset(int index, SiriusxmPresetContent presetContent) {
        return mIRadioBrowsePmListModel.storeMixedPreset(index, presetContent);
    }

    /**
     * @brief  Method to get currently playing SiriusXm channel number.
     * @return long : Channel Number.
     */
    @Override
    public long getCurrentSxmChannel() {
        return mIRadioBrowsePmListModel.getCurrentSxmChannel();
    }

    /**
     * @brief Method to refresh the preset content when tuning a new channel.
     */
    @Override
    public void refreshPresetContents() {
        mIRadioBrowsePmListView.refreshPresetContents();
    }

    /**
     * @brief Method to set the preset stored status.
     * @param storedStatus : Preset store status.
     */
    @Override
    public void setPresetStoredStatus(boolean storedStatus) {
        mIRadioBrowsePmListModel.setPresetStoredStatus(storedStatus);
    }

    /**
     * @brief  Method to get the preset stored status.
     * @return boolean : Returns the stored status.
     */
    @Override
    public boolean getPresetStoredStatus() {
        return mIRadioBrowsePmListModel.getPresetStoredStatus();
    }
}
