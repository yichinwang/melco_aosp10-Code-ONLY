/**
 * @file        RadioWidgetNowPlayPresenterImpl.java
 * @brief       This file contains the radio widget now play presenter implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sridharan N
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.widgets;

import android.content.Context;

import com.mitsubishielectric.ahu.app.media.domain.model.radio.widgets.IRadioWidgetNowPlayModel;
import com.mitsubishielectric.ahu.app.media.domain.model.radio.widgets.RadioWidgetNowPlayModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.MediaBasePresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.widgets.IRadioWidgetNowPlayView;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AmSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.FmSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmPresetInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 * @brief Implementation for RadioWidgetNowPlayPresenterImpl class.
 *        RadioWidgetNowPlayPresenterImpl contains the implementations required
 *        widget now play presenter.
 */
public class RadioWidgetNowPlayPresenterImpl extends MediaBasePresenterImpl
        implements IRadioWidgetNowPlayPresenter {

    /**
     * variable store object of IRadioWidgetNowPlayView.
     */
    private IRadioWidgetNowPlayView mRadioWidgetNowPlayView;

    /**
     * variable store object of IRadioWidgetNowPlayModel.
     */
    private IRadioWidgetNowPlayModel mRadioWidgetNowPlayModel;

    /**
     * @brief RadioWidgetNowPlayPresenterImpl constructor.
     * @param radioWidgetNowPlayView : object of IRadioWidgetNowPlayView.
     */
    public RadioWidgetNowPlayPresenterImpl(IRadioWidgetNowPlayView radioWidgetNowPlayView) {
        if (mRadioWidgetNowPlayView == null) {
            mRadioWidgetNowPlayView = radioWidgetNowPlayView;
        }
        mRadioWidgetNowPlayModel = new RadioWidgetNowPlayModelImpl(this);
        // Initialize media base presenter class
        initBasePresenter(mRadioWidgetNowPlayView, mRadioWidgetNowPlayModel);
    }


    /**
     * @brief  Method to request radio seek.
     * @param  direction : seek next/previous station.
     * @param  mode : seek mode pi or frequency.
     * @return int : status of seek api.
     */
    @Override
    public int seek(int direction, int mode) {
        return mRadioWidgetNowPlayModel.seek(direction, mode);
    }

    /**
     * @brief Method to reuest radio fast seek.
     * @param direction : seek next/previous station.
     * @param mode : seek mode pi or frequency.
     * @param isDirectTune : Identify whether tune scan from direct tune or not.
     */
    @Override
    public void tuneScan(int direction, int mode, boolean isDirectTune) {
        TraceLog.entryLog();
        mRadioWidgetNowPlayModel.tuneScan(direction, mode, isDirectTune);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to request cancel fast seek.
     */
    @Override
    public void cancelTuneScan() {
        TraceLog.entryLog();
        mRadioWidgetNowPlayModel.cancelTuneScan();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to request stop fast seek.
     */
    @Override
    public void stopTuneScan() {
        TraceLog.entryLog();
        mRadioWidgetNowPlayModel.stopTuneScan();
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get the radio station info.
     * @return StationInfo : radio station info.
     */
    @Override
    public StationInfo getRadioStationInfo() {
        return mRadioWidgetNowPlayModel.getRadioStationInfo();
    }

    /**
     * @brief Method to set fast seek scroll status.
     * @param scrollStatus : fast seek scroll status.
     */
    @Override
    public void setFastSeekScrollStatus(boolean scrollStatus) {
        mRadioWidgetNowPlayModel.setFastSeekScrollStatus(scrollStatus);
    }

    /**
     * @brief  Method to get fast seek scroll status.
     * @return boolean : Status of fast seek scroll.
     */
    @Override
    public boolean getFastSeekScrollStatus() {
        return mRadioWidgetNowPlayModel.getFastSeekScrollStatus();
    }

    /**
     * @brief Method to handle short press of preset button.
     * @param presetIndex : preset index where station should be stored.
     * @param stationIdInfo : Object of StationIdInfo.
     * @return int : return tune preset status.
     */
    @Override
    public int tunePreset(int presetIndex, StationIdInfo stationIdInfo) {
        return mRadioWidgetNowPlayModel.tunePreset(presetIndex, stationIdInfo);
    }

    /**
     * @brief  To get the current station info.
     * @return StationInfo : current radio station info.
     */
    @Override
    public StationInfo getCurrentStationInfo() {
        return mRadioWidgetNowPlayModel.getCurrentStationInfo();
    }

    /**
     * @brief Method to get next valid frequency on step.
     * @param direction : step next/previous station.
     * @param mode : seek mode either through frequency  or PI.
     * @param startFrequencyKhz : starting frequency from which step need to be start.
     * @param stepSize : value of rotary for next/previous directions
     */
    @Override
    public void step(int direction, int mode, int startFrequencyKhz, int stepSize) {
        mRadioWidgetNowPlayModel.step(direction, mode, startFrequencyKhz, stepSize);
    }

    /**
     * @brief Method to tune to new frequency.
     * @param band : radio band.
     * @param frequency : frequency.
     */
    @Override
    public void tuneFrequency(int band, int frequency) {
        mRadioWidgetNowPlayModel.tuneFrequency(band, frequency);
    }

    /**
     * @brief To notify station change.
     * @param stationInfo : Object of StationInfo class.
     */
    @Override
    public void onCurrentStationChanged(StationInfo stationInfo) {
        TraceLog.entryLog();
        mRadioWidgetNowPlayView.onCurrentStationChanged(stationInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify tune complete status.
     * @param stationInfo : Object of StationInfo class.
     */
    @Override
    public void onTuneComplete(StationInfo stationInfo) {
        TraceLog.entryLog();
        mRadioWidgetNowPlayView.onTuneComplete(stationInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify tune scan continue status.
     * @param stationInfo : Object of StationInfo class.
     */
    @Override
    public void onTuneScanContinue(StationInfo stationInfo) {
        TraceLog.entryLog();
        mRadioWidgetNowPlayView.onTuneScanContinue(stationInfo);
        TraceLog.exitLog();

    }

    /**
     * @brief Method to set the lowest preset index status.
     * @param presetButtonPressStatus : Variable to set preset browse list press status.
     */
    @Override
    public void setLowestIndexPreset(boolean presetButtonPressStatus) {
        mRadioWidgetNowPlayModel.setLowestIndexPreset(presetButtonPressStatus);
    }

    /**
     * @brief This is method to store the preset items touched position.
     * @param position : Preset item touch position.
     */
    @Override
    public void setTouchedPresetItemPosition(int position) {
        mRadioWidgetNowPlayModel.setTouchedPresetItemPosition(position);
    }

    /**
     * @brief  Method to get the lowest preset index status.
     * @return boolean : Variable to set preset browse list press status.
     */
    @Override
    public boolean getLowestIndexPreset() {
        return mRadioWidgetNowPlayModel.getLowestIndexPreset();
    }

    /**
     * @brief  This method is called to play confirmation tone.
     * @param  toneType : Type of tone to be played.
     */
    @Override
    public void playConfirmationTone(int toneType) {
        mRadioWidgetNowPlayModel.playConfirmationTone(toneType);
    }

    /**
     * @brief Method to set the preset button press status.
     * @param presetButtonPressStatus : Variable to set preset button press status.
     */
    @Override
    public void setPresetButtonPressStatus(boolean presetButtonPressStatus) {
        mRadioWidgetNowPlayModel.setPresetButtonPressStatus(presetButtonPressStatus);
    }

    /**
     * @brief  Method to get the preset button press status.
     * @return boolean : Returns preset button press status.
     */
    @Override
    public boolean getPresetButtonPressStatus() {
        return mRadioWidgetNowPlayModel.getPresetButtonPressStatus();
    }

    /**
     * @brief  This method is called to cancel the station seek. When this method is called
     *         seeking will be cancelled and the station at the start of the seek will be tuned.
     * @return int: returns the cancelSeek status.
     */
    @Override
    public int cancelSeek() {
        return mRadioWidgetNowPlayModel.cancelSeek();
    }

    /**
     * @brief  This method is called to stop the station seek. When this method is called
     *          seeking will be cancelled and the last detected station will be tuned.
     * @return int : returns the stopSeek status.
     */
    @Override
    public int stopSeek() {
        return mRadioWidgetNowPlayModel.stopSeek();
    }

    /**
     * @brief  Method to get the seek progress.
     * @return boolean : status of the seek.
     */
    @Override
    public boolean getSeekProgress() {
        return mRadioWidgetNowPlayModel.getSeekProgress();
    }

    /**
     * @brief  Method to set the seek progress.
     * @param  seekProgress : status of the seek.
     */
    @Override
    public void setSeekProgress(boolean seekProgress) {
        mRadioWidgetNowPlayModel.setSeekProgress(seekProgress);
    }

    /**
     * @brief This callback is notified when seek is completed or cancelled.
     * @param result : seek status success or cancelled.
     * @param stationInfo : object of StationInfo.
     */
    @Override
    public void onSeekComplete(int result, StationInfo stationInfo) {
        mRadioWidgetNowPlayView.onSeekComplete(result, stationInfo);
    }

    /**
     * @brief  Method to get the seek progress.
     * @return boolean : status of the fast seek.
     */
    @Override
    public boolean getFastSeekProgress() {
        return mRadioWidgetNowPlayModel.getFastSeekProgress();
    }

    /**
     * @brief  Method to set the seek progress.
     * @param  fastSeekProgress : status of the fast seek.
     */
    @Override
    public void setFastSeekProgress(boolean fastSeekProgress) {
        mRadioWidgetNowPlayModel.setFastSeekProgress(fastSeekProgress);
    }

    /**
     * @brief  Method to set the preset bank as enabled or disabled.
     * @param  presetStatus : Status of the preset bank.
     */
    @Override
    public void setEnablePresetBank(boolean presetStatus) {
        mRadioWidgetNowPlayModel.setEnablePresetBank(presetStatus);
    }

    /**
     * @brief This callback is notified when the fast seek is cancelled or completed.
     * @param result : status of the fast seek.
     * @param stationInfo : object of StationInfo.
     */
    @Override
    public void onTuneScanComplete(int result, StationInfo stationInfo) {
        mRadioWidgetNowPlayView.onTuneScanComplete(result, stationInfo);
    }

    /**
     * @brief Method to set cancel fast seek.
     * @param cancelSeek : status of the fast seek (complete or not).
     */
    @Override
    public void setCancelSeek(boolean cancelSeek) {
        mRadioWidgetNowPlayModel.setCancelSeek(cancelSeek);
    }

    /**
     * @brief  Method to get status of cancel fast seek.
     * @return boolean : status of the cancel fast seek.
     */
    @Override
    public boolean getCancelSeek() {
        return mRadioWidgetNowPlayModel.getCancelSeek();
    }

    /**
     * @brief  Get the preset list from service.
     * @return List : preset info list.
     */
    @Override
    public List<PresetInfo> getPresetList() {
        return this.mRadioWidgetNowPlayModel.getPresetList();
    }

    /**
     * @brief Method to set highlighted index of preset.
     * @param index : Current highlighted index.
     */
    @Override
    public void setHighlightedIndex(int index) {
        mRadioWidgetNowPlayModel.setHighlightedIndex(index);
    }

    /**
     * @brief  Method to get selected preset index
     * @return int : Index of selected preset.
     */
    @Override
    public int getHighLightedIndex() {
        return mRadioWidgetNowPlayModel.getHighLightedIndex();
    }

    /**
     * @brief  Method used for getting the seek progress status.
     * @return boolean: Status of seek progress.
     */
    @Override
    public boolean getSeekProgressStatus() {
        return mRadioWidgetNowPlayModel.getSeekProgressStatus();
    }

    /**
     * @brief  Method used for getting the fast seek progress status.
     * @return boolean: Status of fast seek progress.
     */
    @Override
    public boolean getFastSeekProgressStatus() {
        return mRadioWidgetNowPlayModel.getFastSeekProgressStatus();
    }

    /**
     * @brief Method to notify when the radio band changed.
     * @param sourceStateInfo : Current source information.
     */
    @Override
    public void onWaveBandChanged(SourceStateInfo sourceStateInfo) {
        TraceLog.entryLog();
        mRadioWidgetNowPlayView.onWaveBandChanged(sourceStateInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get current radio meta data.
     * @return MetaInfo : MetaInfo object.
     */
    @Override
    public MetaInfo getCurrentMetadata() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mRadioWidgetNowPlayModel.getCurrentMetadata();
    }

    /**
     * @brief Callback method to notify radio metadata.
     * @param metadataInfo : metadata info.
     */
    @Override
    public void onMetaDataChanged(MetaInfo metadataInfo) {
        TraceLog.entryLog();
        mRadioWidgetNowPlayView.onMetaDataChanged(metadataInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called for get the preset items visible count.
     * @return int : Preset items visible count.
     */
    @Override
    public int getVisibleItemCount(Context context) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mRadioWidgetNowPlayModel.getVisibleItemCount(context);
    }

    /**
     * @brief  Method used for getting the market Type.
     * @return int: Returns the type of market.
     */
    @Override
    public int getMarketArea() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mRadioWidgetNowPlayModel.getMarketArea();
    }

    /**
     * @brief  Method to get preset list based on visible item count.
     * @param  visibleItemCount : Number of item should be show in NP.
     * @return List : list of PresetInfo.
     */
    @Override
    public List<PresetInfo> getPresetListVisibleItems(int visibleItemCount) {
        return mRadioWidgetNowPlayModel.getPresetListVisibleItems(visibleItemCount);
    }

    /**
     * @brief  Call to store preset on preset button long press.
     * @param  index : preset index.
     * @param  presetContent : SiriusxmPresetContent object.
     * @return int : Store preset call status.
     */
    @Override
    public int storeMixedPreset(int index, Object presetContent) {
        return mRadioWidgetNowPlayModel.storeMixedPreset(index, presetContent);
    }

    /**
     * @brief Callback method to notify preset change.
     * @param presetStatus : preset status from radio service.
     */
    @Override
    public void onPresetChanged(int presetStatus) {
        mRadioWidgetNowPlayView.onPresetChanged(presetStatus);
    }

    /**
     * @brief  Method to tune channel.
     * @param  presetKey : Siriusxm Preset key.
     * @param  presetUnavailable : SXM preset is available or not.
     * @return int : Tune status.
     */
    @Override
    public int tunePresetWithKey(int presetKey, boolean presetUnavailable) {
        return mRadioWidgetNowPlayModel.tunePresetWithKey(presetKey, presetUnavailable);
    }

    /**
     * @brief This method is called to set preset list to Hmi data.
     * @param presetList : Preset list.
     */
    @Override
    public void setPresetListToHmiData(List<PresetInfo> presetList) {
        mRadioWidgetNowPlayModel.setPresetListToHmiData(presetList);
    }

    /**
     * @brief This method is called to get preset list from Hmi data.
     * @return presetList : Preset list.
     */
    @Override
    public List<PresetInfo> getPresetListFromHmiData() {
        return mRadioWidgetNowPlayModel.getPresetListFromHmiData();
    }

    /**
     * @brief  Method to set true if hard key is pressed.
     * @param isHardKeyPressed : Boolean to set true if hard key is pressed.
     */
    @Override
    public void setHardKeyPressStatus(boolean isHardKeyPressed) {
        mRadioWidgetNowPlayModel.setHardKeyPressStatus(isHardKeyPressed);
    }

    /**
     * @brief  Method to get status of hard key press.
     * @return boolean: Returns true if hard key is pressed.
     */
    @Override
    public boolean getHardKeyPressStatus() {
        return mRadioWidgetNowPlayModel.getHardKeyPressStatus();
    }

    /**
     * @brief  Method to get image update state ready.
     */
    @Override
    public void onNotifyImageUpdateState() {
        mRadioWidgetNowPlayView.onNotifyImageUpdateState();
    }

    /**
     * @brief Method to get siriusxm block explicit popup status.
     * @return boolean : Status of siriusxm block explicit popup.
     */
    public boolean getBlockExplicitPopupStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mRadioWidgetNowPlayModel.getBlockExplicitPopupStatus();
    }

    /**
     * @brief Method to release resources of RadioWidgetNowPlayPresenterImpl.
     */
    @Override
    public void releaseModelResource() {
        TraceLog.entryLog();
        if (mRadioWidgetNowPlayModel != null) {
            mRadioWidgetNowPlayModel = null;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is used to get the next source type.
     * @return int : Next switched source type.
     */
    @Override
    public int getNextSourceType() {
        return mRadioWidgetNowPlayModel.getNextSourceType();
    }

    /**
     * @brief  Method to get siriusxm game event.
     * @param  siriusxmPresetInfo : The game event info.
     */
    @Override
    public void onNotifyPresetGameEventInfo(SiriusxmPresetInfo siriusxmPresetInfo) {
        TraceLog.entryLog();
        mRadioWidgetNowPlayView.onNotifyPresetGameEventInfo(siriusxmPresetInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get the active button action.
     * @return int : Returns the active button action value.
     */
    @Override
    public int getActiveButtonAction() {
        return mRadioWidgetNowPlayModel.getActiveButtonAction();
    }

    /**
     * @brief  This method is called to get AM setting information.
     * @return AmSettingInfo : returns AM setting information.
     */
    @Override
    public AmSettingInfo getAmSettingInfo() {
        return mRadioWidgetNowPlayModel.getAmSettingInfo();
    }

    /**
     * @brief  This method is called to get FM setting information.
     * @return FmSettingInfo : returns FM setting information.
     */
    @Override
    public FmSettingInfo getFmSettingInfo() {
        return mRadioWidgetNowPlayModel.getFmSettingInfo();
    }

    /**
     * @brief  Method to get alternative stations for the current broadcasting station
     * @return MetaInfo: Returns the alternative metaInfo for the current broadcasting station.
     */
    @Override
    public MetaInfo getLinkMetadataInfo() {
        return mRadioWidgetNowPlayModel.getLinkMetadataInfo();
    }

    /**
     * Method to show KeySense Entertainment Mute Popup.
     */
    @Override
    public void showKeySenseEntertainmentMutePopup() {
        mRadioWidgetNowPlayModel.showKeySenseEntertainmentMutePopup();
    }

}
