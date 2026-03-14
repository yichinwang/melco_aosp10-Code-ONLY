/**
 * @file        RadioPopupPresetPlayingPresenterImpl.java.
 * @brief       This file contains the Radio Popup Preset Playing Presenter implementation.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Hemen.
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.radio;

import android.content.Context;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiChannelData;
import com.mitsubishielectric.ahu.app.media.domain.model.radio.IRadioPopupPresetPlayingModel;
import com.mitsubishielectric.ahu.app.media.domain.model.radio.RadioPopupPresetPlayingModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.MediaBasePresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.IRadioPopupPresetPlayingView;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;

/**
 * @brief  Implementation of RadioPopupPresetPlayingPresenter.
 *         It extends class MediaBasePresenterImpl
 *         also implements IRadioPopupPresetPlayingPresenter class.
 */
public class RadioPopupPresetPlayingPresenterImpl extends MediaBasePresenterImpl
        implements IRadioPopupPresetPlayingPresenter {

    /**
     * Variable to store object of IRadioPopupPresetPlayingView.
     */
    private IRadioPopupPresetPlayingView mRadioPopupPresetPlayingView;

    /**
     * Variable to store object of IRadioPopupPresetPlayingModel.
     */
    private IRadioPopupPresetPlayingModel mRadioPopupPresetPlayingModel;

    /**
     * @brief RadioPopupPresetPlayingPresenterImpl constructor.
     * @param radioPopupPresetPlayingView : Instance of IRadioPopupPresetPlayingView.
     */
    public RadioPopupPresetPlayingPresenterImpl(
            IRadioPopupPresetPlayingView radioPopupPresetPlayingView) {
        TraceLog.entryLog();
        mRadioPopupPresetPlayingView = radioPopupPresetPlayingView;
        initModelImpl();
        initBasePresenter(mRadioPopupPresetPlayingView, mRadioPopupPresetPlayingModel);
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called to get channel availability.
     * @param  channelNum : Channel number for checking availability.
     * @return Boolean : Channel available or not.
     */
    @Override
    public boolean getChannelAvailabilability(long channelNum) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mRadioPopupPresetPlayingModel.getChannelAvailabilability(channelNum);
    }

    /**
     * @brief Method to request List from {@link RadioPopupPresetPlayingModelImpl}.
     */
    @Override
    public void getPresetInfoList(Context context) {
        TraceLog.entryLog();
        mRadioPopupPresetPlayingModel.getPresetInfoList(context);
        TraceLog.exitLog();
    }

    /**
     * @brief Callback method from RadioPopupPresetPlayingModelImp,
     * @param presetInfos : {@link PresetInfo} List.
     */
    @Override
    public void onNotifyGetPresetInfoListSuccess(ArrayList<PresetInfo> presetInfos) {
        TraceLog.entryLog();
        mRadioPopupPresetPlayingView.onNotifyGetPresetInfoListSuccess(presetInfos);
        TraceLog.exitLog();
    }

    /**
     * @brief Callback method from RadioPopupPresetPlayingModelImp,
     * @param errorMsg : Error message during failed getting PresetInfo list.
     */
    @Override
    public void onNotifyGetPresetInfoListFailure(String errorMsg) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, MediaConstants.RADIO_TAG, "onNotifyGetPresetInfoListFailure() " + errorMsg);
        mRadioPopupPresetPlayingView.onNotifyGetPresetListFailure(errorMsg);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to handle short press of preset button.
     * @param  presetIndex : PresetInfo index .
     * @param  stationIdInfo : Object of StationIdInfo.
     */
    @Override
    public void tunePreset(int presetIndex, StationIdInfo stationIdInfo) {
        TraceLog.entryLog();
        mRadioPopupPresetPlayingModel.tunePreset(presetIndex, stationIdInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to notify status after tuning stationInfo.
     * @param  status : Tune status of the particular stationInfo.
     */
    @Override
    public void onNotifyTuneStationStatus(int status) {
        TraceLog.entryLog();
        if (status == RadioConstants.TunerResult.TUNER_RESULT_SUCCESS) {
            mRadioPopupPresetPlayingView.onSuccessTuningPresetInfo(status);
        } else {
            TraceLog.log(Log.INFO, MediaConstants.RADIO_TAG, "Failed Getting Station List");
            mRadioPopupPresetPlayingView.onFailedTuningPresetInfo(status);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This is method to store the preset items touched position.
     * @param position : Preset item touch position.
     */
    @Override
    public void setTouchedPresetItemPosition(int position) {
        TraceLog.entryLog();
        mRadioPopupPresetPlayingModel.setTouchedPresetItemPosition(position);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the source which is selected.
     * @param source : Source of the selected item in preset/favorite.
     */
    @Override
    public void setSelectedSource(int source) {
        TraceLog.entryLog();
        mRadioPopupPresetPlayingModel.setSelectedSource(source);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set selected preset index.
     * @param index : Current index position.
     */
    @Override
    public void setHighlightedIndex(int index) {
        TraceLog.entryLog();
        mRadioPopupPresetPlayingModel.setHighlightedIndex(index);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to release resources of RadioPopupPresetPlayingModelImpl.
     */
    @Override
    public void releaseModelResource() {
        TraceLog.entryLog();
        if (mRadioPopupPresetPlayingModel != null) {
            mRadioPopupPresetPlayingModel = null;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Initialize the RadioPopupPresetPlayingModelImpl class.
     */
    private void initModelImpl() {
        TraceLog.entryLog();
        mRadioPopupPresetPlayingModel = new RadioPopupPresetPlayingModelImpl(this);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the preset button press status.
     * @param presetButtonPressStatus : variable to set preset button press status.
     */
    @Override
    public void setPresetButtonPressStatus(boolean presetButtonPressStatus) {
        TraceLog.entryLog();
        mRadioPopupPresetPlayingModel.setPresetButtonPressStatus(presetButtonPressStatus);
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
        return mRadioPopupPresetPlayingModel.getHighLightedIndex();
    }

    /**
     * @brief  This is method to get the preset items touched position.
     * @return int : Preset items touch position.
     */
    @Override
    public int getTouchedPresetItemPosition() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mRadioPopupPresetPlayingModel.getTouchedPresetItemPosition();
    }

    /**
     * @brief Method to notify source change
     * @param sourceStateInfo : current source state
     */
    @Override
    public void onNotifySourceStateChange(SourceStateInfo sourceStateInfo) {
        TraceLog.entryLog();
        mRadioPopupPresetPlayingView.onNotifySourceStateChange(sourceStateInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get current station info for radio.
     * @return StationInfo : object of StationInfo class.
     */
    @Override
    public StationInfo getRadioStationInfo() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mRadioPopupPresetPlayingModel.getRadioStationInfo();
    }

    /**
     * @brief  Method used for getting the market Type.
     * @return int: Returns the type of market.
     */
    @Override
    public int getMarketArea() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mRadioPopupPresetPlayingModel.getMarketArea();
    }

    /**
     * @brief This callback is notified when seek is completed or cancelled.
     * @param result : seek status success or cancelled.
     * @param stationInfo : object of StationInfo
     */
    @Override
    public void onSeekComplete(int result, StationInfo stationInfo) {
        TraceLog.entryLog();
        mRadioPopupPresetPlayingView.onSeekComplete(result, stationInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief Callback method to notify tune complete.
     * @param stationInfo : object of StationInfo class.
     */
    @Override
    public void onTuneComplete(StationInfo stationInfo) {
        mRadioPopupPresetPlayingView.onTuneComplete(stationInfo);
    }

    /**
     * @brief  Method to tune channel.
     * @param  presetKey : Siriusxm Preset key.
     * @param  presetUnavailable : SXM preset is available or not.
     * @return int : Tune status.
     */
    @Override
    public int tunePresetWithKey(int presetKey, boolean presetUnavailable) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mRadioPopupPresetPlayingModel.tunePresetWithKey(presetKey, presetUnavailable);
    }

    /**
     * @brief  Method to get siriusxm no data popup status.
     * @return boolean : Status of siriusxm no data popup.
     */
    @Override
    public boolean getNoDataModalStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mRadioPopupPresetPlayingModel.getNoDataModalStatus();
    }

    /**
     * @brief  Method to get currently playing SiriusXm channel number.
     * @return long : Channel Number.
     */
    @Override
    public long getCurrentSxmChannel() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mRadioPopupPresetPlayingModel.getCurrentSxmChannel();
    }

    /**
     * @brief  Method to get the current source state info.
     * @return SourceStateInfo : Object of SourceStateInfo.
     */
    @Override
    public SourceStateInfo getCurrentSource() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getCurrentSourceState();
    }

    /**
     * @brief  Method to set the preset fallback status.
     * @return boolean : Status of the stored preset.
     */
    public boolean getPresetFallbackStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mRadioPopupPresetPlayingModel.getPresetFallbackStatus();
    }

    /**
     * @brief Method to get siriusxm block explicit popup status.
     * @return boolean : Status of siriusxm block explicit popup.
     */
    public boolean getBlockExplicitPopupStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mRadioPopupPresetPlayingModel.getBlockExplicitPopupStatus();
    }

    /**
     * @brief Method to set the visible item count.
     * @param count : Count to be set.
     */
    @Override
    public void setVisibleItemCount(int count) {
        TraceLog.entryLog();
        mRadioPopupPresetPlayingModel.setVisibleItemCount(count);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to set status of station tuned.
     * @param  stationTunedStatus : Station tuned status.
     */
    @Override
    public void setStationTunedStatus(boolean stationTunedStatus) {
        TraceLog.entryLog();
        mRadioPopupPresetPlayingModel.setStationTunedStatus(stationTunedStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to store preset on preset button long press.
     * @param  index         : Preset index.
     * @param  presetContent : SiriusxmPresetContent object.
     * @return int           : Store preset call status.
     */
    @Override
    public int storeMixedPreset(int index, Object presetContent) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mRadioPopupPresetPlayingModel.storeMixedPreset(index, presetContent);
    }

    /**
     * @brief Method to set the preset browse list press status.
     * @param presetButtonPressStatus : Variable to set preset browse list press status.
     */
    @Override
    public void setLowestIndexPreset(boolean presetButtonPressStatus) {
        TraceLog.entryLog();
        mRadioPopupPresetPlayingModel.setLowestIndexPreset(presetButtonPressStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Callback method to notify preset change.
     * @param presetStatus : Status for preset change.
     */
    @Override
    public void onPresetChanged(int presetStatus) {
        TraceLog.entryLog();
        mRadioPopupPresetPlayingView.onPresetChanged(presetStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method used to fetch the siriusxmHmi ChannelData.
     * @return siriusxmHmi ChannelData : Object of SiriusxmHmiChannelData.
     */
    @Override
    public SiriusxmHmiChannelData getCurrentChannelInfo() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mRadioPopupPresetPlayingModel.getCurrentChannelInfo();
    }

    /**
     * @brief Method to set the preset stored status.
     * @param storedStatus : Preset store status.
     */
    @Override
    public void setPresetStoredStatus(boolean storedStatus) {
        mRadioPopupPresetPlayingModel.setPresetStoredStatus(storedStatus);
    }

    /**
     * @brief  Method to get the preset stored status.
     * @return boolean : Returns the stored status.
     */
    @Override
    public boolean getPresetStoredStatus() {
        return mRadioPopupPresetPlayingModel.getPresetStoredStatus();
    }

    /**
     * @brief This method is used to refresh the preset popup.
     */
    @Override
    public void refreshAllPresets() {
        mRadioPopupPresetPlayingView.onPresetChanged(MediaConstants.CONST_ZERO);
    }

    /**
     * @brief This method will notify SXM tune request event.
     */
    @Override
    public void notifyTuneRequest() {
        mRadioPopupPresetPlayingView.notifyTuneRequest();
    }
}
