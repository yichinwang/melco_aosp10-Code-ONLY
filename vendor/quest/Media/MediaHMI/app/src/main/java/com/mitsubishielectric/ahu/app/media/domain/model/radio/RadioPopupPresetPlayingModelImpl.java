/**
 * @file        RadioPopupPresetPlayingModelImpl.java.
 * @brief       This file contains the RadioPopupPresetPlayingModelImpl implementation.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Hemen.
 */

package com.mitsubishielectric.ahu.app.media.domain.model.radio;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiChannelData;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaBaseModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.IRadioPopupPresetPlayingPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.RadioPopupPresetPlayingPresenterImpl;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.ChannelContent;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetadataInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmPresetContent;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;

/**
 * @brief Implementation for RadioPopupPresetPlayingModelImpl class.
 *        It requests Preset Info List through RadioHmiServiceInterface Manager.
 *        It extends class  MediaBaseModelImpl
 *        also implements {@link IRadioPopupPresetPlayingModel} class.
 *        Upon receiving List from Service,
 *        Presenter interface is used to pass data to
 *        {@link RadioPopupPresetPlayingPresenterImpl} class.
 */
public class RadioPopupPresetPlayingModelImpl extends MediaBaseModelImpl
        implements IRadioPopupPresetPlayingModel {

    /**
     * Variable to store object of IRadioPopupPresetPlayingPresenter.
     */
    private IRadioPopupPresetPlayingPresenter mRadioPopupPresetPresenter;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store the preset list.
     */
    private ArrayList<PresetInfo> mPresetInfoList = new ArrayList<>();

    /**
     * @brief RadioPopupPresetPlayingModelImpl constructor.
     * @param radioPopupPresetPresenter : Instance of IRadioPopupPresetPlayingPresenter.
     */
    public RadioPopupPresetPlayingModelImpl(
            IRadioPopupPresetPlayingPresenter radioPopupPresetPresenter) {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mRadioPopupPresetPresenter = radioPopupPresetPresenter;
        initBaseModel(mRadioPopupPresetPresenter);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SOURCE_STATE_CHANGE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_SEEK_COMPLETE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_PRESET_CHANGE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_COMPLETE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_PRESET_SXM_CHANGED);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_REQUEST);
        TraceLog.exitLog();
    }

    /**
     * @brief Method for handling the service events
     * @param event : service event id
     * @param data : service event data
     */
    @Override
    public void notifyEvent(int event, Object data) {
        super.notifyEvent(event, data);
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_POPUP_PRESET_PLYING_MODEL_HMI_EVENT, event);
        switch (event) {
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SOURCE_STATE_CHANGE:
                TraceLog.log(Log.INFO, MediaConstants.RADIO_TAG, "Received AIDL_NOTIFY_SOURCE_STATE_CHANGE");
                SourceStateInfo sourceStateInfo = (SourceStateInfo) data;
                mRadioPopupPresetPresenter.onNotifySourceStateChange(sourceStateInfo);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_SEEK_COMPLETE:
                Bundle bundle = (Bundle) data;
                int seekCompleteStatus = bundle.getInt(MediaConstants.BUNDLE_RESULT);
                StationInfo stationInfo = bundle.getParcelable(MediaConstants.BUNDLE_STATION_INFO);
                mRadioPopupPresetPresenter.onSeekComplete(seekCompleteStatus, stationInfo);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_COMPLETE:
                mRadioPopupPresetPresenter.onTuneComplete((StationInfo) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_PRESET_CHANGE:
                TraceLog.log(Log.INFO, TAG, "Event AIDL_NOTIFY_RADIO_PRESET_CHANGE received");
                mRadioPopupPresetPresenter.onPresetChanged((int) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_PRESET_SXM_CHANGED:
                TraceLog.log(Log.INFO, TAG, "Event AIDL_NOTIFY_PRESET_SXM_CHANGED received");
                mRadioPopupPresetPresenter.refreshAllPresets();
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_REQUEST:
                TraceLog.log(Log.INFO, TAG, "Allpreset Event AIDL_NOTIFY_TUNE_REQUEST received");
                mRadioPopupPresetPresenter.notifyTuneRequest();
                break;

            default:
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Event Unhandled");
                super.notifyEvent(event, data);
                break;
        }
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
        return getSiriusxmHmiServiceInterface().getChannelAvailabilability(channelNumber);
    }

    /**
     * @brief Method to get PresetInfo list from Radio Hmi Service Interface.
     */
    @Override
    public void getPresetInfoList(Context context) {
        TraceLog.entryLog();
        int visibleCount;
        if (getRadioHmiServiceInterface().getPresetCount() > RadioConstants.ZERO_VALUE) {
            visibleCount = getRadioHmiServiceInterface().getPresetCount();
        } else {
            visibleCount = MediaUtils.getMixedPresetInitialItemCount(getMarketArea(), context);
        }
        mPresetInfoList = (ArrayList<PresetInfo>) getRadioHmiServiceInterface()
                .getPresetListVisibleItems(visibleCount);
        getRadioHmiServiceInterface().getCurrentStationInfo();
        if (mPresetInfoList == null) {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "presetInfoList");
            mRadioPopupPresetPresenter
                    .onNotifyGetPresetInfoListFailure(MediaConstants.MSG_RADIO_POPUP_PRESET_ERROR);
        } else {
            int listSize = mPresetInfoList.size();
            mLogUtility.info(MediaHmiLogIds.RADIO_POPUP_PLAYING_MODEL_PRESET_LIST_SIZE,
                    listSize);
            TraceLog.log(Log.INFO, MediaConstants.RADIO_TAG, "size : "
                    + listSize);
            if (!mPresetInfoList.isEmpty()) {
                mRadioPopupPresetPresenter.onNotifyGetPresetInfoListSuccess(
                        getPresetSubList(mPresetInfoList, context)
                );
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called to get the sublist for preset visible items.
     * @param  presetInfoList : The preset full list.
     * @param context : Instance of Context.
     * @return ArrayList      : Visible item preset.
     */
    private ArrayList<PresetInfo> getPresetSubList(ArrayList<PresetInfo> presetInfoList, Context context) {
        TraceLog.entryLog();
        ArrayList<PresetInfo> presetInfoArrayList;
        int visibleCount;
        if (getRadioHmiServiceInterface().getPresetCount() > RadioConstants.ZERO_VALUE) {
            visibleCount = getRadioHmiServiceInterface().getPresetCount();
        } else {
            visibleCount = MediaUtils.getMixedPresetInitialItemCount(getMarketArea(), context);
        }
        if (presetInfoList != null
                && !presetInfoList.isEmpty()
                && visibleCount <= presetInfoList.size()) {
            TraceLog.log(Log.INFO, MediaConstants.RADIO_TAG,
                    "getPresetSubList returning sublist, count : "
                            + visibleCount);
            presetInfoArrayList = new ArrayList<>(presetInfoList
                    .subList(0, visibleCount));
        } else {
            TraceLog.log(Log.INFO, MediaConstants.RADIO_TAG,
                    "getPresetSubList returning param itself, not expected");
            presetInfoArrayList = presetInfoList;
        }
        TraceLog.exitLog();
        return presetInfoArrayList;
    }

    /**
     * @brief  Method to handle short press of preset button.
     * @param  presetIndex : PresetInfo index.
     * @param  stationIdInfo : Object of StationIdInfo.
     */
    @Override
    public void tunePreset(int presetIndex, StationIdInfo stationIdInfo) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_POPUP_PLAYING_MODEL_TUNE_PRESET, presetIndex);
        TraceLog.log(Log.INFO, MediaConstants.RADIO_TAG, "tunePreset");
        SourceStateInfo sourceState = getCurrentSourceState();
        if (sourceState != null) {
            int currentSource = sourceState.getSourceType();
            if (currentSource != stationIdInfo.getBand()) {
                getMediaHmiServiceInterface().switchSource(stationIdInfo.getBand());
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "sourceState");
        }
        mRadioPopupPresetPresenter.onNotifyTuneStationStatus(getRadioHmiServiceInterface()
                .tunePreset(presetIndex, stationIdInfo));
        TraceLog.exitLog();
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
     * @brief Method to set the source which is selected.
     * @param source : Source of the selected item in preset/favorite.
     */
    @Override
    public void setSelectedSource(int source) {
        TraceLog.entryLog();
        getRadioHmiData().setSelectedSource(source);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set selected preset index.
     * @param index : Current index position.
     */
    @Override
    public void setHighlightedIndex(int index) {
        TraceLog.entryLog();
        getRadioHmiData().setHighlightedIndex(index);
        getRadioHmiServiceInterface().setPresetHighlightIndex(index);
        getSiriusxmHmiServiceInterface().setCurrentHighlightedIndex(index);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the preset button press status.
     * @param presetButtonPressStatus : variable to set preset button press status.
     */
    @Override
    public void setPresetButtonPressStatus(boolean presetButtonPressStatus) {
        getRadioHmiData().setPresetButtonPressStatus(presetButtonPressStatus);
        getRadioHmiServiceInterface().setPresetButtonPressStatus(presetButtonPressStatus);
    }

    /**
     * @brief  Method to get the lowest preset index status.
     * @return int : Index of highlighted preset.
     */
    @Override
    public int getHighLightedIndex() {
        return getRadioHmiServiceInterface().getPresetHighlightIndex();
    }

    /**
     * @brief  This is method to get the preset items touched position.
     * @return int : Preset items touch position.
     */
    @Override
    public int getTouchedPresetItemPosition() {
        return getRadioHmiData().getTouchedPresetItemPosition();
    }

    /**
     * @brief  Method to get current station
     * @return StationInfo : Object of StationInfo
     */
    @Override
    public StationInfo getRadioStationInfo() {
        return  getRadioHmiServiceInterface().getCurrentStationInfo();
    }

    /**
     * @brief  Method used for getting the market Type.
     * @return int: Returns the type of market.
     */
    @Override
    public int getMarketArea() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getRadioHmiServiceInterface().getMarketType();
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
        int status = getSiriusxmHmiServiceInterface().tunePresetWithKey(presetKey);
        SourceStateInfo sourceState = getCurrentSourceState();
        if (sourceState != null && status == SiriusxmConstants.TunerResult.RESULT_SUCCESS) {
            int currentSource = sourceState.getSourceType();
            if (!presetUnavailable) {
                mRadioPopupPresetPresenter.onNotifyTuneStationStatus(RadioConstants.TunerResult.TUNER_RESULT_SUCCESS);
            }
            if (currentSource != Constants.SourceType.SIRIUS_XM && !presetUnavailable) {
                getMediaHmiServiceInterface().switchSource(Constants.SourceType.SIRIUS_XM);
            }
        } else {
            if (!presetUnavailable) {
                mRadioPopupPresetPresenter.onNotifyTuneStationStatus(RadioConstants.TunerResult.TUNER_RESULT_FAILED);
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "sourceState");
            }
        }
        TraceLog.log(Log.INFO, MediaConstants.RADIO_TAG, "status" + status
                + " presetUnavailable:" + presetUnavailable);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  Method to get siriusxm no data popup status.
     * @return boolean : Status of siriusxm no data popup.
     */
    @Override
    public boolean getNoDataModalStatus() {
        return getSiriusxmHmiData().getNoDataModalStatus();
    }

    /**
     * @brief  Method to get currently playing SiriusXm channel number.
     * @return long : Channel Number.
     */
    @Override
    public long getCurrentSxmChannel() {
        return getSiriusxmHmiData().getChannelNumber();
    }

    /**
     * @brief  Method to get the current source state info.
     * @return SourceStateInfo : Object of SourceStateInfo.
     */
    @Override
    public SourceStateInfo getCurrentSource() {
        return getCurrentSourceState();
    }

    /**
     * @brief  Method to set the preset fallback status.
     * @return boolean : Status of the stored preset.
     */
    public boolean getPresetFallbackStatus() {
        return getSiriusxmHmiData().getPresetFallbackStatus();
    }

    /**
     * @brief Method to get siriusxm block explicit popup status.
     * @return boolean : Status of siriusxm block explicit popup.
     */
    public boolean getBlockExplicitPopupStatus() {
        return getSiriusxmHmiData().getBlockExplicitPopupStatus();
    }

    /**
     * @brief Method to set the visible item count.
     * @param count : Count to be set.
     */
    @Override
    public void setVisibleItemCount(int count) {
        getRadioHmiData().setVisibleItemCount(count);
        getRadioHmiServiceInterface().savePresetCount(count);
    }

    /**
     * @brief  Method to set status of station tuned.
     * @param  stationTunedStatus : Station tuned status.
     */
    @Override
    public void setStationTunedStatus(boolean stationTunedStatus) {
        getRadioHmiData().setStationTunedStatus(stationTunedStatus);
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
                    channelContent.setHomeTeamId(content.getChannelContent().getHomeTeamId());
                    channelContent.setHomeTeamLeague(content.getChannelContent().getHomeTeamLeague());
                    channelContent.setHomeTeamKey(content.getChannelContent().getHomeTeamKey());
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
                channelContent.setChannelName(MediaConstants.EMPTY_STRING);
                channelContent.setChannelLogo(MediaConstants.EMPTY_STRING);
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
     * @brief  Method used to fetch the siriusxmHmi ChannelData.
     * @return SiriusxmHmiChannelData : Object of SiriusxmHmiChannelData.
     */
    @Override
    public SiriusxmHmiChannelData getCurrentChannelInfo() {
        TraceLog.entryLog();
        ChannelInfo channelInfo = getSiriusxmHmiServiceInterface().getCurrentChannelInfo();
        MetadataInfo metadataInfo = getSiriusxmHmiServiceInterface().getCurrentMetaData();
        SiriusxmHmiChannelData channelData = new SiriusxmHmiChannelData();
        if (channelInfo != null) {
            channelData.setContentType(channelInfo.getChannelType());
            channelData.setChannelLogo(channelInfo.getChannelLogoUri());
            channelData.setChannelName(channelInfo.getShortName());
            channelData.setChannelNum(channelInfo.getChannelNumber());
            channelData.setWsId(channelInfo.getsId());
            channelData.setMature(channelInfo.isMature());
            if (channelInfo.getChannelType() == SiriusxmConstants.ChannelType.LIVE
                    && metadataInfo != null) {
                channelData.setChannelDescription(channelInfo.getChannelDescription());
                channelData.setArtist(metadataInfo.getArtistName());
            } else if (channelInfo.getChannelType() == SiriusxmConstants.ChannelType.SPORTS
                    && metadataInfo != null) {
                channelData.setHomeTeamLogo(metadataInfo.getHomeLogo());
                channelData.setAwayTeamLogo(metadataInfo.getVisitorLogo());
                channelData.setHomeTeamName(metadataInfo.getHomeTeamName());
                channelData.setHomeTeamNickName(metadataInfo.getHomeTeamNickName());
                channelData.setAwayTeamName(metadataInfo.getAwayTeamName());
                channelData.setAwayTeamNickName(metadataInfo.getAwayTeamNickName());
                channelData.setAwayTeamAbvn(metadataInfo.getAwayTeamAbvn());
                channelData.setHomeTeamAbvn(metadataInfo.getHomeTeamAbvn());
                channelData.setAwayTeamId(metadataInfo.getAwayTeamId());
                channelData.setHomeTeamId(metadataInfo.getHomeTeamId());
                channelData.setAwayTeamLeague(metadataInfo.getAwayLeagueId());
                channelData.setHomeTeamLeague(metadataInfo.getHomeLeagueId());
                channelData.setAwayTeamKey(metadataInfo.getAwayKey());
                channelData.setHomeTeamKey(metadataInfo.getHomeKey());
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Invalid channelType");
            }

        }
        return channelData;
    }

    /**
     * @brief Method to set the preset stored status.
     * @param storedStatus : Preset store status.
     */
    @Override
    public void setPresetStoredStatus(boolean storedStatus) {
        getRadioHmiData().setPresetStoredStatus(storedStatus);
    }

    /**
     * @brief  Method to get the preset stored status.
     * @return boolean : Returns the stored status.
     */
    @Override
    public boolean getPresetStoredStatus() {
        return getRadioHmiData().getPresetStoredStatus();
    }
}
