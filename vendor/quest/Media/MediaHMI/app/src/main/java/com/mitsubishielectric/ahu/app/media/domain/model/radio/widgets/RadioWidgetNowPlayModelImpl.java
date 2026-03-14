/**
 * @file        RadioWidgetNowPlayModelImpl.java
 * @brief       This file contains the widget now play model implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sridharan N
 */

package com.mitsubishielectric.ahu.app.media.domain.model.radio.widgets;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.DabHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaBaseModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.widgets.IRadioWidgetNowPlayPresenter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AmSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.ChannelContent;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.FmSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelData;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.DownloadingImageStatus;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmPresetContent;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmPresetInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief Implementation for RadioWidgetNowPlayModelImpl class.
 *        RadioWidgetNowPlayModelImpl contains the implementations required widget now play Model.
 */
public class RadioWidgetNowPlayModelImpl extends MediaBaseModelImpl
        implements IRadioWidgetNowPlayModel {

    /**
     * String to store name of tag.
     */
    private static final String TAG = MediaConstants.RADIO_TAG;

    /**
     * Variable to store object of IRadioWidgetNowPlayPresenter.
     */
    private IRadioWidgetNowPlayPresenter mIRadioWidgetNowPlayPresenter;

    /**
     * List of preset
     */
    private List<PresetInfo> mPresetInfoList = new ArrayList<>();

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * @brief Constructor for RadioWidgetNowPlayModelImpl.
     * @param radioWidgetNowPlayPresenter : object of IRadioWidgetNowPlayPresenter.
     */
    public RadioWidgetNowPlayModelImpl(IRadioWidgetNowPlayPresenter radioWidgetNowPlayPresenter) {
        TraceLog.entryLog();
        mIRadioWidgetNowPlayPresenter = radioWidgetNowPlayPresenter;
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        // Initialize media base model class
        initBaseModel(mIRadioWidgetNowPlayPresenter);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_PRESET_CHANGE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_STATION_CHANGE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_COMPLETE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_SEEK_COMPLETE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_SCAN_CONTINUE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_SCAN_COMPLETE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_CHANGE_WAVE_BAND);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_METADATA);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_AUDIO_STATE_CHANGED);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_REQUEST);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_IMAGE_UPDATE_STATE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_PRESET_SXM_CHANGED);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_PRESET_GAME_EVENT_INFO);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle notification from service.
     * @param event : hmi event id.
     * @param data : hmi event data.
     */
    @Override
    public void notifyEvent(int event, Object data) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "hmi event: " + event);
        mLogUtility.info(MediaHmiLogIds.RADIO_PLAYBACK_CONTROL_MODEL_HMI_EVENT, event);
        switch (event) {
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_PRESET_SXM_CHANGED:
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_PRESET_CHANGE:
                TraceLog.log(Log.INFO, TAG, "Event AIDL_NOTIFY_RADIO_PRESET_CHANGE received");
                mIRadioWidgetNowPlayPresenter.onPresetChanged((int) data);
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_STATION_CHANGE:
                TraceLog.log(Log.INFO, TAG, "Event AIDL_NOTIFY_STATION_CHANGE received");
                mIRadioWidgetNowPlayPresenter.onCurrentStationChanged((StationInfo) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_COMPLETE:
                TraceLog.log(Log.INFO, TAG, "Event AIDL_NOTIFY_TUNE_COMPLETE received");
                mIRadioWidgetNowPlayPresenter.onTuneComplete((StationInfo) data);
                getRadioHmiData().setRadioStationInfo((StationInfo) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_SCAN_CONTINUE:
                TraceLog.log(Log.INFO, TAG, "Event AIDL_NOTIFY_TUNE_SCAN_CONTINUE received");
                mIRadioWidgetNowPlayPresenter.onTuneScanContinue((StationInfo) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_SCAN_COMPLETE:
                TraceLog.log(Log.INFO, TAG, "Event AIDL_NOTIFY_TUNE_SCAN_CONTINUE received");
                Bundle bundle1 = (Bundle) data;
                int resultStatus = bundle1.getInt(MediaConstants.BUNDLE_RESULT);
                StationInfo stationInfoObj = bundle1.getParcelable(MediaConstants
                        .BUNDLE_STATION_INFO);
                mIRadioWidgetNowPlayPresenter.onTuneScanComplete(resultStatus, stationInfoObj);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_SEEK_COMPLETE:
                TraceLog.log(Log.INFO, TAG, "Event AIDL_NOTIFY_RADIO_SEEK_COMPLETE received");
                Bundle bundle = (Bundle) data;
                int result = bundle.getInt(MediaConstants.BUNDLE_RESULT);
                StationInfo stationInfo = bundle.getParcelable(MediaConstants.BUNDLE_STATION_INFO);
                mIRadioWidgetNowPlayPresenter.onSeekComplete(result, stationInfo);
                if (result == RadioConstants.SeekResult.SEEK_RESULT_CANCEL) {
                    getRadioHmiData().setRadioStationInfo(stationInfo);
                }
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_CHANGE_WAVE_BAND:
                TraceLog.log(Log.INFO, TAG, "Event AIDL_NOTIFY_CHANGE_WAVE_BAND received");
                setSeekProgress(false);
                mIRadioWidgetNowPlayPresenter.onWaveBandChanged((SourceStateInfo) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_METADATA:
                TraceLog.log(Log.INFO, TAG, "Event AIDL_NOTIFY_RADIO_METADATA received");
                mIRadioWidgetNowPlayPresenter.onMetaDataChanged((MetaInfo) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_AUDIO_STATE_CHANGED:
                TraceLog.log(Log.INFO, TAG, "Event AIDL_NOTIFY_AUDIO_STATE_CHANGED received");
                int audioState = (int) data;
                if (audioState == RadioConstants.AudioState.AUDIO_STATUS_PAUSE) {
                    if (getRadioHmiData().getSeekProgress()) {
                        getRadioHmiServiceInterface().cancelSeek();
                        getRadioHmiData().setSeekProgress(false);
                    }
                    if (getRadioHmiData().getFastseekProgress()) {
                        getRadioHmiServiceInterface().cancelTuneScan();
                        getRadioHmiData().setCancelSeek(true);
                        getRadioHmiData().setFastSeekProgress(false);
                    }
                }
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_REQUEST:
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG,
                        "Received siriusxm AIDL_NOTIFY_TUNE_REQUEST");
                ChannelData channelData = getSiriusxmHmiServiceInterface().getLoadingStateInfo();
                if (channelData != null) {
                    getSiriusxmHmiData().setChannelNumber(channelData.getChannelNumber());
                }
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_IMAGE_UPDATE_STATE:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_SIRIUSXM_IMAGE_UPDATE_STATE");
                DownloadingImageStatus downloadingImageStatus = (DownloadingImageStatus) data;
                int imageState = downloadingImageStatus.getState();
                if (imageState == SiriusxmConstants.ImageState.READY) {
                    TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG, "image update state is ready");
                    mIRadioWidgetNowPlayPresenter.onNotifyImageUpdateState();
                } else {
                    mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "image update state is not ready" + imageState);
                }
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_PRESET_GAME_EVENT_INFO :
                TraceLog.log(Log.INFO,  SiriusXmConstants.XM_TAG,
                        "Received siriusxm AIDL_NOTIFY_PRESET_GAME_EVENT_INFO inside sxm radio widget model");
                SiriusxmPresetInfo siriusxmPresetInfo = (SiriusxmPresetInfo) data;
                mIRadioWidgetNowPlayPresenter.onNotifyPresetGameEventInfo(siriusxmPresetInfo);
                break;

            default:
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Event not handled");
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
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_PLAYBACK_CONTROL_MODEL_SEEK_PARAMS,
                new Integer[]{direction, mode});
        TraceLog.exitLog();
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
        mLogUtility.info(MediaHmiLogIds.RADIO_PLAYBACK_CONTROL_MODEL_TUNE_SCAN_PARAMS,
                new Integer[]{direction, mode});
        getRadioHmiServiceInterface().tuneScan(direction, mode, isDirectTune);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to handle short press of preset button.
     * @param  presetIndex : preset index where station should be stored.
     * @param  stationIdInfo : Object of StationIdInfo.
     * @return int : return tune preset status.
     */
    @Override
    public int tunePreset(int presetIndex, StationIdInfo stationIdInfo) {
        TraceLog.entryLog();
        SourceStateInfo sourceState = getCurrentSourceState();
        if (sourceState != null) {
            int currentSource = sourceState.getSourceType();
            if (currentSource != stationIdInfo.getBand()) {
                getMediaHmiServiceInterface().switchSource(stationIdInfo.getBand());
            }
        }
        TraceLog.exitLog();
        return getRadioHmiServiceInterface().tunePreset(presetIndex, stationIdInfo);
    }

    /**
     * @brief Method to set fast seek scroll status.
     * @param scrollStatus : fast seek scroll status.
     */
    @Override
    public void setFastSeekScrollStatus(boolean scrollStatus) {
        TraceLog.entryLog();
        getRadioHmiData().setFastSeekScrollStatus(scrollStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get fast seek scroll status.
     * @return boolean : Status of fast seek scroll.
     */
    @Override
    public boolean getFastSeekScrollStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getRadioHmiData().getFastSeekScrollStatus();
    }

    /**
     * @brief  Method used for getting the seek progress status.
     * @return boolean: Status of seek progress.
     */
    @Override
    public boolean getSeekProgressStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        TraceLog.log(Log.INFO, TAG, "In getSeekProgressStatus method");
        return getRadioHmiServiceInterface().getSeekProgressStatus();
    }

    /**
     * @brief  Method used for getting the fast seek progress status.
     * @return boolean: Status of fast seek progress.
     */
    @Override
    public boolean getFastSeekProgressStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        TraceLog.log(Log.INFO, TAG, "in getFastSeekProgressStatus method");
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
     * @brief  Method for get current radio stationInfo.
     * @return StationInfo : radio station info.
     */
    @Override
    public StationInfo getRadioStationInfo() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getRadioHmiServiceInterface().getCurrentStationInfo();
    }

    /**
     * @brief  Method for get current metadata Information for radio.
     * @return StationInfo : current metadata info.
     */
    @Override
    public MetaInfo getCurrentMetadata() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getRadioHmiServiceInterface().getCurrentMetadata();
    }

    /**
     * @brief  Method for get current StationInfo Information for radio.
     * @return StationInfo : current StationInfo.
     */
    @Override
    public StationInfo getCurrentStationInfo() {
        TraceLog.entryLog();
        TraceLog.exitLog();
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
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_PLAYBACK_CONTROL_MODEL_STEP_PARAMS,
                new Integer[]{direction, mode, startFrequencyKhz, stepSize});
        getRadioHmiServiceInterface().step(direction, mode, startFrequencyKhz, stepSize);
        TraceLog.exitLog();
    }

    /**
     * @brief Method for tune new frequency.
     * @param band : radio band.
     * @param frequency : frequency.
     */
    @Override
    public void tuneFrequency(int band, int frequency) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_PLAYBACK_CONTROL_MODEL_TUNE_FREQ_PARAMS,
                new Integer[]{band, frequency});
        getRadioHmiServiceInterface().tuneFrequency(band, frequency);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the lowest preset index status.
     * @param presetButtonPressStatus : Variable to set preset browse list press status.
     */
    @Override
    public void setLowestIndexPreset(boolean presetButtonPressStatus) {
        TraceLog.entryLog();
        getRadioHmiData().setLowestIndexPreset(presetButtonPressStatus);
        getRadioHmiServiceInterface().setFindLowestHighlightIndexStatus(presetButtonPressStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief This is method to store the preset items touched position.
     * @param position : Preset item touch position.
     */
    @Override
    public void setTouchedPresetItemPosition(int position) {
        TraceLog.entryLog();
        getRadioHmiData().setTouchedPresetItemPosition(position);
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
        return getRadioHmiServiceInterface().getFindLowestHighlightIndexStatus();
    }

    /**
     * @brief  This method is called to play confirmation tone.
     * @param  toneType : Type of tone to be played.
     */
    @Override
    public void playConfirmationTone(int toneType) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_PLAYBACK_CONTROL_MODEL_CONFIRMATION_TONE, toneType);
        getRadioHmiServiceInterface().playConfirmationTone(toneType);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the preset button press status.
     * @param presetButtonPressStatus : Variable to set preset button press status.
     */
    @Override
    public void setPresetButtonPressStatus(boolean presetButtonPressStatus) {
        TraceLog.entryLog();
        getRadioHmiData().setPresetButtonPressStatus(presetButtonPressStatus);
        getRadioHmiServiceInterface().setPresetButtonPressStatus(presetButtonPressStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get the preset button press status.
     * @return boolean : Returns preset button press status.
     */
    @Override
    public boolean getPresetButtonPressStatus() {
        return getRadioHmiServiceInterface().getPresetButtonPressStatus();
    }

    /**
     * @brief  This method is called to cancel the station seek. When this method is called
     *          seeking will be cancelled and the station at the start of the seek will be tuned.
     * @return int : returns the cancelSeek status.
     */
    @Override
    public int cancelSeek() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getRadioHmiServiceInterface().cancelSeek();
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
        return getRadioHmiServiceInterface().stopSeek();
    }

    /**
     * @brief  Method to get the seek progress.
     * @return boolean : status of the seek.
     */
    @Override
    public boolean getSeekProgress() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getRadioHmiServiceInterface().getSeekProgressStatus();
    }

    /**
     * @brief  Method to set the seek progress.
     * @param  seekProgress : status of the seek progress.
     */
    @Override
    public void setSeekProgress(boolean seekProgress) {
        TraceLog.entryLog();
        getRadioHmiData().setSeekProgress(seekProgress);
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
        TraceLog.log(Log.INFO, TAG, "in getFastSeekProgress method");
        return getRadioHmiServiceInterface().getFastSeekProgressStatus();
    }

    /**
     * @brief  Method to set the seek progress.
     * @param  fastSeekProgress : status of the fast seek progress.
     */
    @Override
    public void setFastSeekProgress(boolean fastSeekProgress) {
        TraceLog.entryLog();
        getRadioHmiData().setFastSeekProgress(fastSeekProgress);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to set the preset bank as enabled or disabled.
     * @param  presetStatus : Status of the preset bank.
     */
    @Override
    public void setEnablePresetBank(boolean presetStatus) {
        TraceLog.entryLog();
        getRadioHmiData().setEnablePresetBank(presetStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set cancel fast seek.
     * @param cancelSeek : status of the fast seek (complete or not).
     */
    @Override
    public void setCancelSeek(boolean cancelSeek) {
        TraceLog.entryLog();
        getRadioHmiData().setCancelSeek(cancelSeek);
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
        return getRadioHmiData().getCancelSeek();
    }

    /**
     * @brief  Get the preset list from service.
     * @return List : preset info list.
     */
    @Override
    public List<PresetInfo> getPresetList() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getRadioHmiData().getPresetList();
    }

    /**
     * @brief Method to set highlighted index of preset.
     * @param index : Current highlighted index.
     */
    @Override
    public void setHighlightedIndex(int index) {
        TraceLog.entryLog();
        getRadioHmiData().setHighlightedIndex(index);
        getRadioHmiServiceInterface().setPresetHighlightIndex(index);
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called for get the preset items visible count.
     * @return int : Preset items visible count.
     */
    @Override
    public int getVisibleItemCount(Context context) {
        int visibleCount;
        if (getRadioHmiServiceInterface().getPresetCount() > RadioConstants.ZERO_VALUE) {
            visibleCount = getRadioHmiServiceInterface().getPresetCount();
        } else {
            visibleCount = MediaUtils.getMixedPresetInitialItemCount(getMarketArea(), context);
        }
        return visibleCount;
    }

    /**
     * @brief  Method used for getting the market Type.
     * @return int: Returns the type of market.
     */
    @Override
    public int getMarketArea() {
        TraceLog.entryLog();
        int marketType = getRadioHmiData().getMarketType();
        if (marketType == MediaConstants.ITEM_INVALID) {
            marketType = getRadioHmiServiceInterface().getMarketType();
            getRadioHmiData().setMarketType(marketType);
        }
        TraceLog.exitLog();
        return marketType;
    }

    /**
     * @brief Method to get preset list based on visible item count.
     * @param  visibleItemCount : Preset items visible count.
     * @return List : list of PresetInfo.
     */
    @Override
    public List<PresetInfo> getPresetListVisibleItems(int visibleItemCount) {
        TraceLog.entryLog();
        mPresetInfoList = getRadioHmiServiceInterface().getPresetListVisibleItems(visibleItemCount);
        TraceLog.exitLog();
        return ((List) ((ArrayList) mPresetInfoList).clone());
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
        int type = getCurrentSourceState().getSourceType();
        int status = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        if (Constants.SourceType.SIRIUS_XM == type) {
            if (presetContent instanceof SiriusxmPresetContent) {
                SiriusxmPresetContent content = (SiriusxmPresetContent) presetContent;
                status = getSiriusxmHmiServiceInterface().storePreset(index, content.getChannelContent());
                if (status == SiriusxmConstants.ApiResult.RESULT_SUCCESS) {
                    ChannelContent channelContent = new ChannelContent();
                    channelContent.setWSID(content.getChannelContent().getWSID());
                    channelContent.setChannelLogo(content.getChannelContent().getChannelLogo());
                    channelContent.setChannelName(content.getChannelContent().getChannelName());
                    channelContent.setChannelNum(content.getChannelContent().getChannelNum());
                    channelContent.setContentType(content.getChannelContent().getContentType());
                    channelContent.setChannelAvailability(content.getChannelContent().getChannelAvailability());
                    channelContent.setIsMature(content.getChannelContent().isMature()
                            && getSiriusxmHmiData().getBlockExplicitStatus());

                    StationInfo stationInfo = new StationInfo();
                    stationInfo.setSourceType(content.getSourceType());
                    stationInfo.setSxmChannelContent(channelContent);
                    StationIdInfo stationIdInfo = new StationIdInfo();
                    stationInfo.setId(stationIdInfo);
                    getRadioHmiServiceInterface().storePreset(index, stationInfo, null);
                }
            }
        } else {
            if (presetContent instanceof StationInfo) {
                ChannelContent channelContent = new ChannelContent();
                channelContent.setChannelNum(RadioConstants.INVALID_VALUE);
                channelContent.setChannelName("");
                channelContent.setChannelLogo("");
                channelContent.setChannelAvailability(false);
                channelContent.setWSID(RadioConstants.INVALID_VALUE);
                StationInfo content = (StationInfo) presetContent;
                content.setSourceType(RadioConstants.PRESET_SOURCE_RADIO);
                content.setSxmChannelContent(channelContent);
                status = getRadioHmiServiceInterface().storePreset(index, content, null);
            }
            if (mPresetInfoList.get(index - MediaConstants.CONST_ONE).getChannelContent() != null) {
                int deleteStatus = getSiriusxmHmiServiceInterface().deletePreset(index);
                TraceLog.log(Log.INFO, TAG, "Siriusxm content removed from index : " + index
                        + " and status is : " + deleteStatus);
            }
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  Method to get highlighted preset index.
     * @return int : Index of highlighted preset.
     */
    @Override
    public int getHighLightedIndex() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getRadioHmiServiceInterface().getPresetHighlightIndex();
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
        mLogUtility.info(SiriusxmHmiLogIds.SXM_GAME_MODAL, "presetUnavailable" + presetUnavailable);
        int status = SiriusxmConstants.TunerResult.RESULT_FAIL;
        SourceStateInfo sourceState = getCurrentSourceState();
        if (sourceState != null) {
            int currentSource = sourceState.getSourceType();
            if (getSiriusxmHmiData().getChannelNumber() != mPresetInfoList.get(presetKey - MediaConstants.CONST_ONE)
                    .getChannelContent().getChannelNum() || currentSource != Constants.SourceType.SIRIUS_XM) {
                status = getSiriusxmHmiServiceInterface().tunePresetWithKey(presetKey);
                if (!presetUnavailable) {
                    getMediaHmiServiceInterface().switchSource(Constants.SourceType.SIRIUS_XM);
                }
            } else if (getSiriusxmHmiData().getChannelNumber() == mPresetInfoList
                    .get(presetKey - MediaConstants.CONST_ONE)
                    .getChannelContent().getChannelNum()) {
                status = SiriusxmConstants.TunerResult.RESULT_SUCCESS;
            } else {
                mLogUtility.info(DabHmiLogIds.DAB_ELSE_CASE_LOG_CONSTANT,
                        "Invalid Channel");
            }
        }
        TraceLog.log(Log.INFO, TAG, "Tune status : " + status
                + "presetUnavailable:" + presetUnavailable);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief This method is called to set preset list to Hmi data.
     * @param presetList : Preset list.
     */
    @Override
    public void setPresetListToHmiData(List<PresetInfo> presetList) {
        getRadioHmiData().setPresetList(presetList);
    }

    /**
     * @brief This method is called to get preset list from Hmi data.
     * @return presetList : Preset list.
     */
    @Override
    public List<PresetInfo> getPresetListFromHmiData() {
        return getRadioHmiData().getPresetList();
    }

    /**
     * @brief  Method to set true if hard key is pressed.
     * @param isHardKeyPressed : Boolean to set true if hard key is pressed.
     */
    @Override
    public void setHardKeyPressStatus(boolean isHardKeyPressed) {
        getRadioHmiServiceInterface().setHardKeyPressStatus(isHardKeyPressed);
    }

    /**
     * @brief  Method to get status of hard key press.
     * @return boolean: Returns true if hard key is pressed.
     */
    @Override
    public boolean getHardKeyPressStatus() {
        return getRadioHmiServiceInterface().getHardKeyPressStatus();
    }

    /**
     * @brief Method to get siriusxm block explicit popup status.
     * @return boolean : Status of siriusxm block explicit popup.
     */
    public boolean getBlockExplicitPopupStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getSiriusxmHmiData().getBlockExplicitPopupStatus();
    }

    /**
     * @brief  This method is used to get the next source type.
     * @return int : Next source type.
     */
    @Override
    public int getNextSourceType() {
        return getRadioHmiServiceInterface().getNextSourceType();
    }

    /**
     * @brief  Method to get the active button action.
     * @return int : Returns the active button action value.
     */
    @Override
    public int getActiveButtonAction() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getRadioHmiServiceInterface().getActiveButtonAction();
    }

    /**
     * @brief  This method is called to get AM setting information.
     * @return AmSettingInfo : returns AM setting information.
     */
    @Override
    public AmSettingInfo getAmSettingInfo() {
        return getRadioHmiServiceInterface().getAmSettingInfo();
    }

    /**
     * @brief  This method is called to get FM setting information.
     * @return FmSettingInfo : returns FM setting information.
     */
    @Override
    public FmSettingInfo getFmSettingInfo() {
        return getRadioHmiServiceInterface().getFmSettingInfo();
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
     * Method to show KeySense Entertainment Mute Popup.
     */
    @Override
    public void showKeySenseEntertainmentMutePopup() {
        getMediaHmiServiceInterface().showKeySenseEntertainmentMutePopup();
    }

}
