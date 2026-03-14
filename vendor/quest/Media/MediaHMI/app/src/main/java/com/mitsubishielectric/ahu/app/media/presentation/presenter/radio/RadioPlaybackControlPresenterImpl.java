/**
 * @file        RadioPlaybackControlPresenterImpl.java
 * @brief       This file contains the playback control radio presenter implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Lasitha M
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.radio;

import com.mitsubishielectric.ahu.app.media.domain.model.radio.IRadioPlaybackControlModel;
import com.mitsubishielectric.ahu.app.media.domain.model.radio.RadioPlaybackControlModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.MediaBasePresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.IRadioPlaybackControlView;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 * @brief Implementation of RadioPlaybackControlPresenter class.
 *        This class contain implementation for radio playback controls.
 */
public class RadioPlaybackControlPresenterImpl extends MediaBasePresenterImpl
        implements IRadioPlaybackControlPresenter {

    /**
     * variable store object of IRadioPlaybackControlView.
     */
    private IRadioPlaybackControlView mRadioPlaybackControlView;

    /**
     * variable store object of IRadioPlaybackControlModel.
     */
    private IRadioPlaybackControlModel mRadioPlaybackControlModel;

    /**
     * @brief PlaybackControlPresenterImpl constructor.
     * @param playbackControlView : object of IPlaybackControlView.
     */
    public RadioPlaybackControlPresenterImpl(IRadioPlaybackControlView playbackControlView) {
        TraceLog.entryLog();
        mRadioPlaybackControlView = playbackControlView;
        mRadioPlaybackControlModel = new RadioPlaybackControlModelImpl(this);
        // Initialize media base presenter class
        initBasePresenter(mRadioPlaybackControlView, mRadioPlaybackControlModel);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method used to get current station index
     * @return int : Current station index
     */
    @Override
    public int getCurrentStationIndex() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mRadioPlaybackControlModel.getCurrentStationIndex();
    }

    /**
     * @brief Method to filter station list.
     * @param band  : Radio band.
     * @return int  : Response value.
     */
    @Override
    public int clearFilteredStationList(int band) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mRadioPlaybackControlModel.clearFilteredStationList(band);
    }

    /**
     * @brief  Method to request radio seek.
     * @param  direction : seek next/previous station.
     * @param  mode : seek mode pi or frequency.
     * @return int : status of seek api.
     */
    @Override
    public int seek(int direction, int mode) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mRadioPlaybackControlModel.seek(direction, mode);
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
        mRadioPlaybackControlModel.tuneScan(direction, mode, isDirectTune);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to request cancel fast seek.
     */
    @Override
    public void cancelTuneScan() {
        TraceLog.entryLog();
        mRadioPlaybackControlModel.cancelTuneScan();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to request stop fast seek.
     */
    @Override
    public void stopTuneScan() {
        TraceLog.entryLog();
        mRadioPlaybackControlModel.stopTuneScan();
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get the radio station info.
     * @return StationInfo : radio station info.
     */
    @Override
    public StationInfo getRadioStationInfo() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mRadioPlaybackControlModel.getRadioStationInfo();
    }

    /**
     * @brief  Method to set fast seek scroll status.
     * @param scrollStatus : fast seek scroll status.
     */
    @Override
    public void setFastSeekScrollStatus(boolean scrollStatus) {
        TraceLog.entryLog();
        mRadioPlaybackControlModel.setFastSeekScrollStatus(scrollStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get fast seek scroll status.
     * @return boolean : Status of fast seek scroll.
     */
    @Override
    public boolean getFastSeekScrollStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mRadioPlaybackControlModel.getFastSeekScrollStatus();
    }

    /**
     * @brief  To get the current station info.
     * @return StationInfo : current radio station info.
     */
    @Override
    public StationInfo getCurrentStationInfo() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mRadioPlaybackControlModel.getCurrentStationInfo();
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
        TraceLog.entryLog();
        mRadioPlaybackControlModel.step(direction, mode, startFrequencyKhz, stepSize);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to tune to new frequency.
     * @param band : radio band.
     * @param frequency : frequency.
     */
    @Override
    public void tuneFrequency(int band, int frequency) {
        TraceLog.entryLog();
        mRadioPlaybackControlModel.tuneFrequency(band, frequency);
        TraceLog.exitLog();
    }

    /**
     * @brief To notify station change.
     * @param stationInfo : Object of StationInfo class.
     */
    @Override
    public void onCurrentStationChanged(StationInfo stationInfo) {
        TraceLog.entryLog();
        mRadioPlaybackControlView.onCurrentStationChanged(stationInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify tune complete status.
     * @param stationInfo : Object of StationInfo class.
     */
    @Override
    public void onTuneComplete(StationInfo stationInfo) {
        TraceLog.entryLog();
        mRadioPlaybackControlView.onTuneComplete(stationInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify tune scan continue status.
     * @param stationInfo : Object of StationInfo class.
     */
    @Override
    public void onTuneScanContinue(StationInfo stationInfo) {
        TraceLog.entryLog();
        mRadioPlaybackControlView.onTuneScanContinue(stationInfo);
        TraceLog.exitLog();

    }

    /**
     * @brief Method to set the lowest preset index status.
     * @param presetButtonPressStatus : Variable to set preset browse list press status.
     */
    @Override
    public void setLowestIndexPreset(boolean presetButtonPressStatus) {
        TraceLog.entryLog();
        mRadioPlaybackControlModel.setLowestIndexPreset(presetButtonPressStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief This is method to store the preset items touched position.
     * @param position : Preset item touch position.
     */
    @Override
    public void setTouchedPresetItemPosition(int position) {
        TraceLog.entryLog();
        mRadioPlaybackControlModel.setTouchedPresetItemPosition(position);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get the lowest preset index status.
     * @return boolean : Variable to set preset browse list press status.
     */
    @Override
    public boolean getLowestIndexPreset() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mRadioPlaybackControlModel.getLowestIndexPreset();
    }

    /**
     * @brief  This method is called to play confirmation tone.
     * @param  toneType : Type of tone to be played.
     */
    @Override
    public void playConfirmationTone(int toneType) {
        TraceLog.entryLog();
        mRadioPlaybackControlModel.playConfirmationTone(toneType);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the preset button press status.
     * @param presetButtonPressStatus : Variable to set preset button press status.
     */
    @Override
    public void setPresetButtonPressStatus(boolean presetButtonPressStatus) {
        TraceLog.entryLog();
        mRadioPlaybackControlModel.setPresetButtonPressStatus(presetButtonPressStatus);
        TraceLog.exitLog();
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
        return mRadioPlaybackControlModel.cancelSeek();
    }

    /**
     * @brief  This method is called to stop the station seek. When this method is called
     *          seeking will be cancelled and the last detected station will be tuned.
     * @return int : returns the stopSeek status.
     */
    @Override
    public int stopSeek() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mRadioPlaybackControlModel.stopSeek();
    }

    /**
     * @brief  Method to get the seek progress.
     * @return boolean : status of the seek.
     */
    @Override
    public boolean getSeekProgress() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mRadioPlaybackControlModel.getSeekProgress();
    }

    /**
     * @brief  Method to set the seek progress.
     * @param  seekProgress : status of the seek.
     */
    @Override
    public void setSeekProgress(boolean seekProgress) {
        TraceLog.entryLog();
        mRadioPlaybackControlModel.setSeekProgress(seekProgress);
        TraceLog.exitLog();
    }

    /**
     * @brief This callback is notified when seek is completed or cancelled.
     * @param result : seek status success or cancelled.
     * @param stationInfo : object of StationInfo.
     */
    @Override
    public void onSeekComplete(int result, StationInfo stationInfo) {
        TraceLog.entryLog();
        mRadioPlaybackControlView.onSeekComplete(result, stationInfo);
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
        return mRadioPlaybackControlModel.getFastSeekProgress();
    }

    /**
     * @brief  Method to set the seek progress.
     * @param  fastSeekProgress : status of the fast seek.
     */
    @Override
    public void setFastSeekProgress(boolean fastSeekProgress) {
        TraceLog.entryLog();
        mRadioPlaybackControlModel.setFastSeekProgress(fastSeekProgress);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to set the preset bank as enabled or disabled.
     * @param  presetStatus : Status of the preset bank.
     */
    @Override
    public void setEnablePresetBank(boolean presetStatus) {
        TraceLog.entryLog();
        mRadioPlaybackControlModel.setEnablePresetBank(presetStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief This callback is notified when the fast seek is cancelled or completed.
     * @param result : status of the fast seek.
     * @param stationInfo : object of StationInfo.
     */
    @Override
    public void onTuneScanComplete(int result, StationInfo stationInfo) {
        TraceLog.entryLog();
        mRadioPlaybackControlView.onTuneScanComplete(result, stationInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set cancel fast seek.
     * @param cancelSeek : status of the fast seek (complete or not).
     */
    @Override
    public void setCancelSeek(boolean cancelSeek) {
        TraceLog.entryLog();
        mRadioPlaybackControlModel.setCancelSeek(cancelSeek);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get status of cancel fast seek.
     * @return boolean : status of the cancel fast seek.
     */
    @Override
    public boolean getCancelSeek() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mRadioPlaybackControlModel.getCancelSeek();
    }

    /**
     * @brief  Get the preset list from service.
     * @return List : preset info list.
     */
    @Override
    public List<PresetInfo> getPresetList() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return this.mRadioPlaybackControlModel.getPresetList();
    }

    /**
     * @brief Method to set highlighted index of preset.
     * @param index : Current highlighted index.
     */
    @Override
    public void setHighlightedIndex(int index) {
        TraceLog.entryLog();
        mRadioPlaybackControlModel.setHighlightedIndex(index);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get selected preset index
     * @return int : Index of selected preset.
     */
    @Override
    public int getHighLightedIndex() {
        return 0;
    }

    /**
     * @brief  Method used for getting the seek progress status.
     * @return boolean: Status of seek progress.
     */
    @Override
    public boolean getSeekProgressStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mRadioPlaybackControlModel.getSeekProgressStatus();
    }

    /**
     * @brief  Method used for getting the fast seek progress status.
     * @return boolean: Status of fast seek progress.
     */
    @Override
    public boolean getFastSeekProgressStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mRadioPlaybackControlModel.getFastSeekProgressStatus();
    }

    /**
     * @brief Method to notify when the radio band changed.
     * @param sourceStateInfo : Current source information.
     */
    @Override
    public void onWaveBandChanged(SourceStateInfo sourceStateInfo) {
        TraceLog.entryLog();
        mRadioPlaybackControlView.onWaveBandChanged(sourceStateInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method used for skip next/previous station.
     * @param  direction     : Direction to which the seek wil be performed either next or previous
     * @param  startPosition : Position of current playings station
     * @param  skipSize      : Value of rotary for next/previous directions
     * @return int           : Skip station status.
     */
    @Override
    public int skipStation(int direction, int startPosition, int skipSize) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mRadioPlaybackControlModel.skipStation(direction, startPosition, skipSize);
    }

    /**
     * @brief  Method used for getting the region configuration.
     * @return int: Returns the region configured.
     */
    @Override
    public int getRegion() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mRadioPlaybackControlModel.getRegion();
    }

    /**
     * @brief  Alternative Frequency.HMI acquires Alternative Frequency setting.
     * @return int : Returns an integer value realted to AF setting(ON/OFF).
     */
    @Override
    public int getAfStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mRadioPlaybackControlModel.getAfStatus();
    }

    /**
     * @brief This method is to set alternative frequency type
     * @param afStatus : Integer value representing alternative frequency type (ON/OFF)
     * @return int: Returns an integer value related to AF setting(ON/OFF)
     */
    @Override
    public int setAfType(int afStatus) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mRadioPlaybackControlModel.setAfType(afStatus);
    }

    /**
     * @brief  Method used to get current dab station index
     * @return int: Returns the current postion of station in DAB all station list
     */
    public int getDabCurrentStationPosition() {
        return mRadioPlaybackControlModel.getDabCurrentStationPosition();
    }

    /**
     * @brief  Method to get alternative stations for the current broadcasting station
     * @return MetaInfo: Returns the alternative metaInfo for the current broadcasting station.
     */
    @Override
    public MetaInfo getLinkMetadataInfo() {
        return mRadioPlaybackControlModel.getLinkMetadataInfo();
    }

    /**
     * @brief Method to release resources of RadioPlaybackControlPresenterImpl.
     */
    @Override
    public void releaseModelResource() {
        TraceLog.entryLog();
        if (mRadioPlaybackControlModel != null) {
            mRadioPlaybackControlModel = null;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get the active button action.
     * @return int : Returns the active button action value.
     */
    @Override
    public int getActiveButtonAction() {
        return mRadioPlaybackControlModel.getActiveButtonAction();
    }

    /**
     * Method to show KeySense Entertainment Mute Popup.
     */
    @Override
    public void showKeySenseEntertainmentMutePopup() {
        mRadioPlaybackControlModel.showKeySenseEntertainmentMutePopup();
    }

}
