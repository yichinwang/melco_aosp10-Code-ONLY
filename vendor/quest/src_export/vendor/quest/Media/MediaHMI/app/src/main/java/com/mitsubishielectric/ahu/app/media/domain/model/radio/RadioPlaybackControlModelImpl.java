/**
 * @file RadioPlaybackControlModelImpl.java
 * @brief This file contains the playback control model implementation
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Lasitha M
 */

package com.mitsubishielectric.ahu.app.media.domain.model.radio;

import android.os.Bundle;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.DabHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaBaseModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.IRadioPlaybackControlPresenter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief Implementation for RadioPlaybackControlModelImpl class.
 *        It contains the implementations required playback control Model.
 */
public class RadioPlaybackControlModelImpl extends MediaBaseModelImpl
        implements IRadioPlaybackControlModel {

    /**
     * String to store name of tag.
     */
    private static final String TAG = MediaConstants.RADIO_TAG;

    /**
     * Variable to store object of IRadioPlaybackControlPresenter.
     */
    private IRadioPlaybackControlPresenter mRadioPlaybackControlPresenter;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * List instance to save station list
     */
    private List<StationInfo> mStationList;

    /**
     * Integer instance to save current station index
     */
    private int mCurrentIndex = MediaConstants.CONST_ZERO;

    /**
     * @brief Constructor for PlaybackControlModelImpl.
     * @param playbackControlPresenter : object of IRadioPlaybackControlPresenter.
     */
    public RadioPlaybackControlModelImpl(IRadioPlaybackControlPresenter playbackControlPresenter) {
        TraceLog.entryLog();
        mRadioPlaybackControlPresenter = playbackControlPresenter;
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mStationList = new ArrayList<>();
        // Initialize media base model class
        initBaseModel(mRadioPlaybackControlPresenter);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_STATION_CHANGE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_COMPLETE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_SEEK_COMPLETE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_SCAN_CONTINUE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_SCAN_COMPLETE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_CHANGE_WAVE_BAND);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_REQUEST_SCAN_STATION_LIST);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_UPDATE_STATION_LIST);
        TraceLog.exitLog();
    }

    // For direct tune implementation

    /**
     * @brief Method to handle notification from service.
     * @param event : hmi event id.
     * @param data : hmi event data.
     */
    @Override
    public void notifyEvent(int event, Object data) {
        TraceLog.entryLog();
        TraceLog.log(Log.DEBUG, TAG, "hmi event: " + event);
        StationInfo stationInfo;
        mLogUtility.info(MediaHmiLogIds.RADIO_PLAYBACK_CONTROL_MODEL_HMI_EVENT, event);
        switch (event) {
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_STATION_CHANGE:
                mRadioPlaybackControlPresenter.onCurrentStationChanged((StationInfo) data);
                updateCurrentStationIndex((StationInfo) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_COMPLETE:
                mRadioPlaybackControlPresenter.onTuneComplete((StationInfo) data);
                getRadioHmiData().setRadioStationInfo((StationInfo) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_SCAN_CONTINUE:
                stationInfo = (StationInfo) data;
                getRadioHmiData().setRadioStationInfo(stationInfo);
                mRadioPlaybackControlPresenter.onTuneScanContinue(stationInfo);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_SCAN_COMPLETE:
                Bundle bundle1 = (Bundle) data;
                int resultStatus = bundle1.getInt(MediaConstants.BUNDLE_RESULT);
                StationInfo stationInfoObj = bundle1.getParcelable(MediaConstants
                        .BUNDLE_STATION_INFO);
                mRadioPlaybackControlPresenter.onTuneScanComplete(resultStatus, stationInfoObj);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_SEEK_COMPLETE:
                Bundle bundle = (Bundle) data;
                int result = bundle.getInt(MediaConstants.BUNDLE_RESULT);
                stationInfo = bundle.getParcelable(MediaConstants.BUNDLE_STATION_INFO);
                mRadioPlaybackControlPresenter.onSeekComplete(result, stationInfo);
                if (result == RadioConstants.SeekResult.SEEK_RESULT_CANCEL) {
                    getRadioHmiData().setRadioStationInfo(stationInfo);
                }
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_REQUEST_SCAN_STATION_LIST:
                if (data != null) {
                    mStationList.clear();
                    mStationList.addAll((List<StationInfo>) data);
                    TraceLog.log(Log.INFO, MediaConstants.TAG,
                            "Received AIDL_NOTIFY_REQUEST_SCAN_STATION_LIST : Station list size = "
                                    + mStationList.size());
                }
                updateCurrentStationIndex(mRadioPlaybackControlPresenter.getCurrentStationInfo());
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_CHANGE_WAVE_BAND:
                TraceLog.log(Log.DEBUG, TAG, "Received AIDL_NOTIFY_CHANGE_WAVE_BAND");
                setSeekProgress(false);
                mRadioPlaybackControlPresenter.onWaveBandChanged((SourceStateInfo) data);
                int sourceType = getCurrentSourceState().getSourceType();
                if (sourceType == Constants.SourceType.DAB) {
                    requestGetStationList(sourceType, RadioConstants.DEFAULT_VALUE,
                            RadioConstants.DEFAULT_VALUE);
                }
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_UPDATE_STATION_LIST:
                if (data != null) {
                    int listSize = (int) data;
                    TraceLog.log(Log.INFO, MediaConstants.TAG,
                            "Received AIDL_NOTIFY_UPDATE_STATION_LIST : List size = " + listSize);
                    if (listSize != MediaConstants.CONST_ZERO) {
                        int startIndex = 0;
                        SourceStateInfo currentSourceState = getCurrentSourceState();
                        requestGetStationList(currentSourceState.getSourceType(), startIndex, listSize);
                    }
                }
                break;

            default:
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Event Unhandled");
                super.notifyEvent(event, data);
                break;

        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to request radio seek.
     * @param  direction : seek next/previous station.
     * @param  mode : seek mode pi or frequency.
     * @return int : status of seek api.
     */
    @Override
    public int seek(int direction, int mode) {
        mLogUtility.info(MediaHmiLogIds.RADIO_PLAYBACK_CONTROL_MODEL_SEEK_PARAMS, new Integer[]{direction, mode});
        return getRadioHmiServiceInterface().seek(direction, mode);
    }

    /**
     * @brief Method to request radio fast seek.
     * @param direction : seek next/previous station.
     * @param mode : seek mode.
     * @param isDirectTune : Identify whether tune scan from direct tune or not.
     */
    @Override
    public void tuneScan(int direction, int mode, boolean isDirectTune) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_PLAYBACK_CONTROL_MODEL_TUNE_SCAN_PARAMS, new Integer[]{direction, mode});
        getRadioHmiServiceInterface().tuneScan(direction, mode, isDirectTune);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set fast seek scroll status.
     * @param scrollStatus : fast seek scroll status.
     */
    @Override
    public void setFastSeekScrollStatus(boolean scrollStatus) {
        getRadioHmiData().setFastSeekScrollStatus(scrollStatus);
    }

    /**
     * @brief Method to get fast seek scroll status.
     * @return boolean : Status of fast seek scroll.
     */
    @Override
    public boolean getFastSeekScrollStatus() {
        return getRadioHmiData().getFastSeekScrollStatus();
    }

    /**
     * @brief  Method used for getting the seek progress status.
     * @return boolean: Status of seek progress.
     */
    @Override
    public boolean getSeekProgressStatus() {
        return getRadioHmiServiceInterface().getSeekProgressStatus();
    }

    /**
     * @brief  Method used for getting the fast seek progress status.
     * @return boolean: Status of fast seek progress.
     */
    @Override
    public boolean getFastSeekProgressStatus() {
        return getRadioHmiServiceInterface().getFastSeekProgressStatus();
    }

    /**
     * @brief Method to cancel fast seek.
     */
    @Override
    public void cancelTuneScan() {
        TraceLog.entryLog();
        getRadioHmiServiceInterface().cancelTuneScan();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to stop fast seek
     */
    @Override
    public void stopTuneScan() {
        TraceLog.entryLog();
        getRadioHmiServiceInterface().stopTuneScan();
        TraceLog.exitLog();
    }

    /**
     * @brief Method for get current radio stationInfo.
     * @return StationInfo : radio station info.
     */
    @Override
    public StationInfo getRadioStationInfo() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getRadioHmiServiceInterface().getCurrentStationInfo();
    }


    /**
     * @brief Method for get current StationInfo Information for radio.
     * @return StationInfo : current StationInfo.
     */
    @Override
    public StationInfo getCurrentStationInfo() {
        return getRadioHmiServiceInterface().getCurrentStationInfo();
    }

    /**
     * @brief Method to get next valid frequency on step.
     * @param direction : seek next/previous station.
     * @param mode : seek mode either through frequency  or PI.
     * @param startFrequencyKhz : starting frequency from which step need to be start.
     * @param stepSize : value of rotary for next/previous directions
     */
    @Override
    public void step(int direction, int mode, int startFrequencyKhz, int stepSize) {
        mLogUtility.info(MediaHmiLogIds.RADIO_PLAYBACK_CONTROL_MODEL_STEP_PARAMS,
                new Integer[]{direction, mode, startFrequencyKhz, stepSize});
        getRadioHmiServiceInterface().step(direction, mode, startFrequencyKhz, stepSize);
    }

    /**
     * @brief Method for tune new frequency.
     * @param band : radio band.
     * @param frequency : frequency.
     */
    @Override
    public void tuneFrequency(int band, int frequency) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_PLAYBACK_CONTROL_MODEL_TUNE_FREQ_PARAMS, new Integer[]{band, frequency});
        getRadioHmiServiceInterface().tuneFrequency(band, frequency);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the lowest preset index status.
     * @param presetButtonPressStatus : Variable to set preset browse list press status.
     */
    @Override
    public void setLowestIndexPreset(boolean presetButtonPressStatus) {
        getRadioHmiData().setLowestIndexPreset(presetButtonPressStatus);
        getRadioHmiServiceInterface().setFindLowestHighlightIndexStatus(presetButtonPressStatus);
    }

    /**
     * @brief This is method to store the preset items touched position.
     * @param position : Preset item touch position.
     */
    @Override
    public void setTouchedPresetItemPosition(int position) {
        getRadioHmiData().setTouchedPresetItemPosition(position);
    }

    /**
     * @brief Method to get the lowest preset index status.
     * @return boolean : Variable to set preset browse list press status.
     */
    @Override
    public boolean getLowestIndexPreset() {
        return getRadioHmiServiceInterface().getFindLowestHighlightIndexStatus();
    }

    /**
     * @brief  This method is called to play confirmation tone.
     * @param  toneType : Type of tone to be played.
     */
    @Override
    public void playConfirmationTone(int toneType) {
        mLogUtility.info(MediaHmiLogIds.RADIO_PLAYBACK_CONTROL_MODEL_CONFIRMATION_TONE, toneType);
        getRadioHmiServiceInterface().playConfirmationTone(toneType);
    }

    /**
     * @brief Method to set the preset button press status.
     * @param presetButtonPressStatus : Variable to set preset button press status.
     */
    @Override
    public void setPresetButtonPressStatus(boolean presetButtonPressStatus) {
        getRadioHmiData().setPresetButtonPressStatus(presetButtonPressStatus);
        getRadioHmiServiceInterface().setPresetButtonPressStatus(presetButtonPressStatus);
    }

    /**
     * @brief  This method is called to cancel the station seek. When this method is called
     *          seeking will be cancelled and the station at the start of the seek will be tuned.
     * @return int : returns the cancelSeek status.
     */
    @Override
    public int cancelSeek() {
        return getRadioHmiServiceInterface().cancelSeek();
    }

    /**
     * @brief  This method is called to stop the station seek. When this method is called
     *          seeking will be cancelled and the last detected station will be tuned.
     * @return int : returns the stopSeek status.
     */
    @Override
    public int stopSeek() {
        return getRadioHmiServiceInterface().stopSeek();
    }

    /**
     * @brief  Method to get the seek progress.
     * @return boolean : status of the seek.
     */
    @Override
    public boolean getSeekProgress() {
        return getRadioHmiServiceInterface().getSeekProgressStatus();
    }

    /**
     * @brief  Method to set the seek progress.
     * @param  seekProgress : status of the seek progress.
     */
    @Override
    public void setSeekProgress(boolean seekProgress) {
        getRadioHmiData().setSeekProgress(seekProgress);
    }

    /**
     * @brief  Method to get the seek progress.
     * @return boolean : status of the fast seek.
     */
    @Override
    public boolean getFastSeekProgress() {
        return getRadioHmiServiceInterface().getFastSeekProgressStatus();
    }

    /**
     * @brief  Method to set the seek progress.
     * @param  fastSeekProgress : status of the fast seek progress.
     */
    @Override
    public void setFastSeekProgress(boolean fastSeekProgress) {
        getRadioHmiData().setFastSeekProgress(fastSeekProgress);
    }

    /**
     * @brief  Method to set the preset bank as enabled or disabled.
     * @param  presetStatus : Status of the preset bank.
     */
    @Override
    public void setEnablePresetBank(boolean presetStatus) {
        getRadioHmiData().setEnablePresetBank(presetStatus);
    }

    /**
     * @brief Method to set cancel fast seek.
     * @param cancelSeek : status of the fast seek (complete or not).
     */
    @Override
    public void setCancelSeek(boolean cancelSeek) {
        getRadioHmiData().setCancelSeek(cancelSeek);
    }

    /**
     * @brief  Method to get status of cancel fast seek.
     * @return boolean : status of the cancel fast seek.
     */
    @Override
    public boolean getCancelSeek() {
        return getRadioHmiData().getCancelSeek();
    }

    /**
     * @brief get the preset list from service.
     * @return List : preset info list.
     */
    @Override
    public List<PresetInfo> getPresetList() {
        return getRadioHmiData().getPresetList();
    }

    /**
     * @brief Method to set highlighted index of preset.
     * @param index : Current highlighted index.
     */
    @Override
    public void setHighlightedIndex(int index) {
        getRadioHmiData().setHighlightedIndex(index);
        getRadioHmiServiceInterface().setPresetHighlightIndex(index);
    }

    /**
     * @brief  Method used to get current station index
     * @return int : Current station index
     */
    @Override
    public int getCurrentStationIndex() {
        return mCurrentIndex;
    }

    /**
     * @brief Method to filter station list.
     * @param band  : Radio band.
     * @return int  : Response value.
     */
    @Override
    public int clearFilteredStationList(int band) {
        return getRadioHmiServiceInterface().clearFilteredStationList(band);
    }

    /**
     * @brief  Method used to update current station index
     * @param  stationInfo : Current station info
     */
    private void updateCurrentStationIndex(StationInfo stationInfo) {
        TraceLog.entryLog();
        if (stationInfo != null && !getSeekProgress() && !getFastSeekProgress()) {
            int index = 0;
            for (StationInfo station : mStationList) {
                if (stationInfo.getId() != null && station != null && station.getId() != null
                        && station.getId().getLogicalid() == stationInfo.getId().getLogicalid()
                        && station.getId().getPhysicalid() == stationInfo.getId().getPhysicalid()) {
                    mCurrentIndex = index;
                    break;
                }
                index++;
            }
            TraceLog.log(Log.INFO, TAG, "Current station index = " + mCurrentIndex);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called to request the station list.
     * @param  band  : Band name.
     * @param  index : Start index of the list item
     * @param  size  : Total list item count required
     */
    private void requestGetStationList(int band, int index, int size) {
        TraceLog.entryLog();
        StationInfo stationInfo = mRadioPlaybackControlPresenter.getRadioStationInfo();
        int sortMode = RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY;
        if (stationInfo.getBandMode() == RadioConstants.Band.BAND_AM) {
            sortMode = MediaUtils.getAmStationSortTypeLastMode();
        } else if (stationInfo.getBandMode() == RadioConstants.Band.BAND_FM) {
            sortMode = MediaUtils.getFmStationSortTypeLastMode();
        } else {
            TraceLog.log(Log.INFO, TAG, "Not a radio source");
        }
        getRadioHmiServiceInterface().requestGetStationList(band, index, size, sortMode);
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
        return getRadioHmiServiceInterface().skipStation(direction, startPosition, skipSize);
    }

    /**
     * @brief  Method used for getting region configuration.
     * @return int: Returns the type of region configured
     */
    @Override
    public int getRegion() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_PLAYBACK_CONTROL_MODEL_GET_REGION,
                getRadioHmiServiceInterface().getRegion());
        return getRadioHmiServiceInterface().getRegion();
    }

    /**
     * @brief  Alternative Frequency.HMI acquires Alternative Frequency setting.
     * @return int : Returns an integer value realted to AF setting(ON/OFF).
     */
    public int getAfStatus() {
        return getRadioHmiServiceInterface().getAfStatus();
    }

    /**
     * @brief This method is to set alternative frequency type
     * @param afStatus : Integer value representing alternative frequency type (ON/OFF)
     * @return int: Returns an integer value related to AF setting(ON/OFF)
     */
    public int setAfType(int afStatus) {
        return getRadioHmiServiceInterface().setAfType(afStatus);
    }

    @Override
    public int getDabCurrentStationPosition() {
        return getRadioHmiServiceInterface().getDabCurrentStationPosition();
    }

    /**
     * @brief  Method to get alternative stations for the current broadcasting station
     * @return MetaInfo: Returns the alternative metaInfo for the current broadcasting station.
     */
    @Override
    public MetaInfo getLinkMetadataInfo() {
        return getRadioHmiServiceInterface().getLinkMetadataInfo();
    }

    /**
     * @brief  Method to get the active button action.
     * @return int : Returns the active button action value.
     */
    @Override
    public int getActiveButtonAction() {
        return getRadioHmiServiceInterface().getActiveButtonAction();
    }

    /**
     * Method to show KeySense Entertainment Mute Popup.
     */
    @Override
    public void showKeySenseEntertainmentMutePopup() {
        mLogUtility.info(DabHmiLogIds.RADIO_KEYSENSE_STATUS_IN_PLAY_BACK);
        getMediaHmiServiceInterface().showKeySenseEntertainmentMutePopup();
    }
}
