/**
 * @file      MixedPresetModelImpl.java
 * @brief     This file contains the mixed preset model implementation
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Lasitha M
 */

package com.mitsubishielectric.ahu.app.media.domain.model.radio;

import android.content.Context;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Parcelable;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.DabHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiChannelData;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaBaseModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.IMixedPresetPresenter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.ChannelContent;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelData;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.DownloadingImageStatus;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetadataInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmPresetContent;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmPresetInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief Implementation for MixedPresetModelImpl class.
 */
public class MixedPresetModelImpl extends MediaBaseModelImpl implements IMixedPresetModel {

    /**
     * String to store name of tag.
     */
    private static final String TAG = MediaConstants.RADIO_TAG;

    /**
     * Variable to store object of IMixedPresetPresenter.
     */
    private IMixedPresetPresenter mMixedPresetPresenter;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * List of preset
     */
    private List<PresetInfo> mPresetInfoList = new ArrayList<>();

    /**
     * List to store all preset for SXM.
     */
    private List<PresetInfo> mSxmAllPresetInfoList = new ArrayList<>();

    /**
     * Boolean to keep status of whether block explicit switch event is triggered of not.
     */
    private boolean mIsBlockExplicitCalled;

    /**
     * @brief Constructor for MixedPresetModelImpl.
     * @param mixedPresetPresenter : object of IMixedPresetPresenter.
     */
    public MixedPresetModelImpl(IMixedPresetPresenter mixedPresetPresenter) {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mMixedPresetPresenter = mixedPresetPresenter;
        // Initialize media base model class
        initBaseModel(mMixedPresetPresenter);
        // Register hmi events here
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_PRESET_CHANGE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_STATION_CHANGE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_COMPLETE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_CHANGE_WAVE_BAND);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_SEEK_COMPLETE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_SCAN_COMPLETE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_PRESET_ACCOUNT_CHANGED);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_PRESET_SXM_CHANGED);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_PRESET_GAME_EVENT_INFO);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_METADATA);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_CHANNEL_CHANGE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SOURCE_STATE_CHANGE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_REQUEST);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_ANTENNA_STATE_CHANGE_EVENT);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_AUDIO_AVAILABILITY);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_SIGNAL_STATE_CHANGE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SXM_LOGO_CHANGE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SXM_SCREEN_NAVIGATION_EVENT);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_UPDATE_LOWEST_PRESET);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_FAMILY_SAFE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_IMAGE_UPDATE_STATE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_PROFILE_SWITCH);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get preset list based on visible item count.
     * @param  visibleItemCount : Preset items visible count.
     * @return List : list of PresetInfo.
     */
    @Override
    public List<PresetInfo> getPresetListVisibleItems(int visibleItemCount) {
        // This list is to play next preset channel which is not visible in preset bank.
        mSxmAllPresetInfoList = getRadioHmiServiceInterface().getPresetList();
        mPresetInfoList = getRadioHmiServiceInterface().getPresetListVisibleItems(visibleItemCount);
        return ((List) ((ArrayList) mPresetInfoList).clone());
    }

    /**
     * @brief  call to store preset on preset button long press.
     * @param  index : preset index.
     * @param  stationInfo : StationInfo object.
     * @param  image : display image.
     * @return int : Store preset call status.
     */
    @Override
    public int storePreset(int index, StationInfo stationInfo, String image) {
        return getRadioHmiServiceInterface().storePreset(index, stationInfo, image);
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
     * @brief  Method to handle short press of preset button.
     * @param  presetIndex : preset index where station should be stored.
     * @param  stationIdInfo : Object of StationIdInfo.
     * @return int : return tune preset status.
     */
    @Override
    public int tunePreset(int presetIndex, StationIdInfo stationIdInfo) {
        TraceLog.entryLog();
        SourceStateInfo sourceState = getCurrentSourceState();
        int status = getRadioHmiServiceInterface().tunePreset(presetIndex, stationIdInfo);
        if (sourceState != null) {
            int currentSource = sourceState.getSourceType();
            if (currentSource != stationIdInfo.getBand()) {
                getMediaHmiServiceInterface().switchSource(stationIdInfo.getBand());
            }
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  Method to get the preset button press status.
     * @return boolean : presetButtonPressStatus : variable to set preset button press status.
     */
    @Override
    public boolean getPresetButtonPressStatus() {
        return getRadioHmiServiceInterface().getPresetButtonPressStatus();
    }

    /**
     * @brief  Method to get the preset recycler view state.
     * @return Parcelable : variable to set preset button press status.
     */
    @Override
    public Parcelable getRecyclerViewState() {
        return getRadioHmiData().getRecyclerViewState();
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
     * @brief Method to set the preset recycler view state.
     * @param recyclerViewState : variable to set preset button press status.
     */
    @Override
    public void setRecyclerViewState(Parcelable recyclerViewState) {
        getRadioHmiData().setRecyclerViewState(recyclerViewState);
    }

    /**
     * @brief Method to set scroll position to db.
     * @param scrollPos : current scroll position.
     * @param isLeft : left scrolling status.
     * @param isRight : right scrolling status.
     */
    @Override
    public void setScrollPosition(int scrollPos, boolean isLeft, boolean isRight) {
        getRadioHmiData().setScrollPosition(scrollPos, isLeft, isRight);
    }

    /**
     * @brief  Method to get scroll position.
     * @return int : scroll position.
     */
    @Override
    public int getScrollPosition() {
        return getRadioHmiData().getScrollPosition();
    }

    /**
     * @brief  Method to get left side scroll status.
     * @return boolean : left scroll status.
     */
    @Override
    public boolean getScrollLeftStatus() {
        return getRadioHmiData().getScrollLeftStatus();
    }

    /**
     * @brief  Method to get right side scroll status.
     * @return boolean : right scroll status.
     */
    @Override
    public boolean getScrollRightStatus() {
        return getRadioHmiData().getScrollRightStatus();
    }

    /**
     * @brief  Method for get current station information.
     * @return StationInfo : current station info.
     */
    @Override
    public StationInfo getRadioStationInfo() {
        return getRadioHmiServiceInterface().getCurrentStationInfo();
    }

    /**
     * @brief  Method used to fetch the siriusxmHmi ChannelData.
     * @return siriusxmHmi ChannelData : Object of SiriusxmHmiChannelData.
     */
    @Override
    public SiriusxmHmiChannelData getChannelContent() {
        TraceLog.entryLog();
        ChannelInfo channelInfo = getSiriusxmHmiServiceInterface().getCurrentChannelInfo();
        MetadataInfo metadataInfo = getSiriusxmHmiServiceInterface().getCurrentMetaData();
        SiriusxmHmiChannelData content = new SiriusxmHmiChannelData();
        String keys = "";
        if (channelInfo != null) {
            content.setContentType(channelInfo.getChannelType());
            content.setChannelLogo(channelInfo.getChannelLogoUri());
            content.setChannelName(channelInfo.getShortName());
            content.setChannelNum(channelInfo.getChannelNumber());
            content.setWsId(channelInfo.getsId());
            content.setMature(channelInfo.isMature());
            keys = "Sid for channel " + channelInfo.getsId();
            if (channelInfo.getChannelType() == SiriusxmConstants.ChannelType.LIVE
                    && metadataInfo != null) {
                content.setChannelDescription(channelInfo.getChannelDescription());
                content.setArtist(metadataInfo.getArtistName());
            } else if (channelInfo.getChannelType() == SiriusxmConstants.ChannelType.SPORTS
                    && metadataInfo != null) {
                content.setHomeTeamLogo(metadataInfo.getHomeLogo());
                content.setAwayTeamLogo(metadataInfo.getVisitorLogo());
                content.setHomeTeamName(metadataInfo.getHomeTeamName());
                content.setHomeTeamNickName(metadataInfo.getHomeTeamNickName());
                content.setAwayTeamName(metadataInfo.getAwayTeamName());
                content.setAwayTeamNickName(metadataInfo.getAwayTeamNickName());
                content.setAwayTeamAbvn(metadataInfo.getAwayTeamAbvn());
                content.setHomeTeamAbvn(metadataInfo.getHomeTeamAbvn());
                content.setAwayTeamId(metadataInfo.getAwayTeamId());
                content.setHomeTeamId(metadataInfo.getHomeTeamId());
                content.setAwayTeamLeague(metadataInfo.getAwayLeagueId());
                content.setHomeTeamLeague(metadataInfo.getHomeLeagueId());
                content.setAwayTeamKey(metadataInfo.getAwayKey());
                content.setHomeTeamKey(metadataInfo.getHomeKey());
                keys = "AwayTeam key is : " + metadataInfo.getAwayKey()
                        + "Hometeam key is " + metadataInfo.getHomeKey();
                mLogUtility.info(SiriusxmHmiLogIds.SXM_PRESET_CONTENT, keys);
            } else {
                mLogUtility.info(DabHmiLogIds.DAB_ELSE_CASE_LOG_CONSTANT,
                        "getChannelType not valid");
            }
            TraceLog.log(Log.INFO, TAG, keys);
        }
        TraceLog.exitLog();
        return content;
    }

    /**
     * @brief  Method to get fast seek scroll status.
     * @return boolean : Status of fast seek scroll.
     */
    @Override
    public boolean getFastSeekScrollStatus() {
        return getRadioHmiData().getFastSeekScrollStatus();
    }

    /**
     * @brief This method is called for store the preset items visible count.
     * @param visibleItemCount : Preset items visible count.
     */
    @Override
    public void setVisibleItemCount(int visibleItemCount) {
        getRadioHmiData().setVisibleItemCount(visibleItemCount);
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
     * @brief Method to handle notification from service.
     * @param event : hmi event id.
     * @param data : hmi event data.
     */
    @Override
    public void notifyEvent(int event, Object data) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MIXED_PRESET_MODEL_HMI_EVENT, event);
        TraceLog.log(Log.INFO, TAG, "hmi event: " + event);
        switch (event) {
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_PRESET_CHANGE:
                TraceLog.log(Log.INFO, TAG, "Event AIDL_NOTIFY_RADIO_PRESET_CHANGE received");
                List<PresetInfo> presetInfoList = getPresetList();
                setPresetListToHmiData(presetInfoList);
                mMixedPresetPresenter.onPresetChanged((int) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_STATION_CHANGE:
                TraceLog.log(Log.INFO, TAG, "Event AIDL_NOTIFY_STATION_CHANGE received");
                mMixedPresetPresenter.onCurrentStationChanged((StationInfo) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_COMPLETE:
                TraceLog.log(Log.INFO, TAG, "Event AIDL_NOTIFY_TUNE_COMPLETE received");
                mMixedPresetPresenter.onTuneComplete((StationInfo) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_CHANGE_WAVE_BAND:
                TraceLog.log(Log.INFO, TAG, "Event AIDL_NOTIFY_CHANGE_WAVE_BAND received");
                mMixedPresetPresenter.onWaveBandChanged((SourceStateInfo) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_SEEK_COMPLETE:
                TraceLog.log(Log.INFO, TAG, "Event AIDL_NOTIFY_RADIO_SEEK_COMPLETE received");
                Bundle bundle = (Bundle) data;
                int seekCompleteStatus = bundle.getInt(MediaConstants.BUNDLE_RESULT);
                StationInfo stationInfo = bundle.getParcelable(MediaConstants.BUNDLE_STATION_INFO);
                mMixedPresetPresenter.onSeekComplete(seekCompleteStatus, stationInfo);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_SCAN_COMPLETE:
                TraceLog.log(Log.INFO, TAG, "Event AIDL_NOTIFY_TUNE_SCAN_COMPLETE received");
                Bundle bundleScanTune = (Bundle) data;
                int resultStatus = bundleScanTune.getInt(MediaConstants.BUNDLE_RESULT);
                StationInfo stationInfoObj = bundleScanTune.getParcelable(MediaConstants
                        .BUNDLE_STATION_INFO);
                mMixedPresetPresenter.onTuneScanComplete(resultStatus, stationInfoObj);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_PRESET_ACCOUNT_CHANGED:
                TraceLog.log(Log.INFO, TAG, "Event AIDL_NOTIFY_PRESET_ACCOUNT_CHANGED received");
                mMixedPresetPresenter.onPresetAccountChanged((int) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_PRESET_SXM_CHANGED:
                TraceLog.log(Log.INFO, TAG, "Event AIDL_NOTIFY_PRESET_SXM_CHANGED received"
                        + mIsBlockExplicitCalled);
                mMixedPresetPresenter.onNotifySiriusxmPresetList(SiriusXmConstants
                        .SiriusxmPresetFunctionType.RELOAD_PRESET_LIST, mIsBlockExplicitCalled);
                mIsBlockExplicitCalled = false;
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_METADATA:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_SIRIUSXM_METADATA");
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_CHANNEL_CHANGE:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_SIRIUSXM_CHANNEL_CHANGE");
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SOURCE_STATE_CHANGE:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_SOURCE_STATE_CHANGE");
                mMixedPresetPresenter.onNotifySourceStateChange((SourceStateInfo) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_REQUEST:
                boolean isNeriticTuning = ((Bundle) data)
                        .getBoolean(SiriusXmConstants.BUNDLE_SXM_ISNERITIC_TUNING);
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG,
                        "Received siriusxm AIDL_NOTIFY_TUNE_REQUEST isNeriticTuning:"
                                + isNeriticTuning);
                mLogUtility.info(SiriusxmHmiLogIds.SXM_MIXED_PRESET_ITEM_TUNE_REQUEST_EVENT);
                if (isNeriticTuning) {
                    getRadioHmiServiceInterface().setFindLowestHighlightIndexStatus(true);
                    getRadioHmiServiceInterface().setHardKeyPressStatus(false);
                    setPresetButtonPressStatus(false);
                }
                mMixedPresetPresenter.setIsTunepreset(true);
                ChannelData channelData = getSiriusxmHmiServiceInterface().getLoadingStateInfo();
                onTuneRequest(channelData);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_AUDIO_AVAILABILITY:
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG,
                        "Received siriusxm AIDL_NOTIFY_AUDIO_AVAILABILITY");
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_SIGNAL_STATE_CHANGE:
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG,
                        "Received siriusxm AIDL_NOTIFY_SIRIUSXM_SIGNAL_STATE_CHANGE");
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_ANTENNA_STATE_CHANGE_EVENT:
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG,
                        "Received siriusxm AIDL_NOTIFY_ANTENNA_STATE_CHANGE_EVENT");
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SXM_LOGO_CHANGE:
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG,
                        "Received siriusxm AIDL_NOTIFY_SXM_LOGO_CHANGE");
                int logoItemType = (int) data;
                if (logoItemType == SiriusxmConstants.LogoItem.LIVE_CHANNEL
                        || logoItemType == SiriusxmConstants.LogoItem.SPORTS_TEAM) {
                    mMixedPresetPresenter.onNotifySiriusxmPresetList(SiriusXmConstants
                            .SiriusxmPresetFunctionType.RELOAD_PRESET_LIST, mIsBlockExplicitCalled);
                }
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SXM_SCREEN_NAVIGATION_EVENT :
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG,
                        "Received siriusxm AIDL_NOTIFY_SXM_SCREEN_NAVIGATION_EVENT mixed preset");
                Bundle bundleValue = ((Bundle) data);
                if (bundleValue != null) {
                    String screen = bundleValue.getString(SiriusXmConstants.BUNDLE_SCREEN_NAME_SXM);
                    mMixedPresetPresenter.sxmScreenNavigationEvent(screen);
                    if (screen != null
                            && screen.equalsIgnoreCase(SiriusxmConstants.Screen.NOW_PLAYING)) {
                        getRadioHmiServiceInterface().setFindLowestHighlightIndexStatus(true);
                    }
                }
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_PRESET_GAME_EVENT_INFO :
                TraceLog.log(Log.INFO,  SiriusXmConstants.XM_TAG,
                        "Received siriusxm AIDL_NOTIFY_PRESET_GAME_EVENT_INFO inside sxm mixed preset model");
                SiriusxmPresetInfo siriusxmPresetInfo = (SiriusxmPresetInfo) data;
                mMixedPresetPresenter.onNotifyPresetGameEventInfo(siriusxmPresetInfo);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_UPDATE_LOWEST_PRESET :
                TraceLog.log(Log.INFO,  SiriusXmConstants.XM_TAG,
                        "Received siriusxm AIDL_NOTIFY_UPDATE_LOWEST_PRESET inside sxm mixed preset model");
                mMixedPresetPresenter.onNotifyUpdateLowestIndexPreset();
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_FAMILY_SAFE:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_FAMILY_SAFE");
                // Fix for CACDF-62545
                mIsBlockExplicitCalled = true;
                setLowestIndexPreset(true);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_IMAGE_UPDATE_STATE:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_SIRIUSXM_IMAGE_UPDATE_STATE");
                DownloadingImageStatus downloadingImageStatus = (DownloadingImageStatus) data;
                int imageState = downloadingImageStatus.getState();
                if (imageState == SiriusxmConstants.ImageState.READY) {
                    TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG, "image update state is ready");
                    mMixedPresetPresenter.onNotifyImageUpdateState();
                } else {
                    mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "image update state is not ready" + imageState);
                }
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_PROFILE_SWITCH:
                setLowestIndexPreset(true);
                mMixedPresetPresenter.onPresetChanged((int) data);
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "AIDL_NOTIFY_PROFILE_SWITCH" + data);
                break;

            default:
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Event not handled");
                super.notifyEvent(event, data);
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to be called for Tune Request Event.
     * @param channelData : Channel Data.
     */
    public void onTuneRequest(ChannelData channelData) {
        if (channelData != null) {
            AsyncTask.execute(() -> {
                long channelNumber = channelData.getChannelNumber();
                TraceLog.log(Log.INFO, TAG, "Preset TUNE_REQUEST: Channel no: "
                        + channelNumber);
                getSiriusxmHmiData().setChannelNumber(channelNumber);
                if (getCurrentSourceState().getSourceType() == Constants.SourceType
                        .SIRIUS_XM) {
                    mMixedPresetPresenter.onNotifySiriusxmPresetList(SiriusXmConstants
                            .SiriusxmPresetFunctionType.REFRESH_ADAPTER, mIsBlockExplicitCalled);
                } else {
                    TraceLog.log(Log.INFO, TAG, "Preset channel: Current source is not "
                            + "siriusxm");
                }
            });
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Channel data is null");
        }
    }

    /**
     * @brief Method to set highlighted index of preset.
     * @param index : Current highlighted index.
     */
    @Override
    public void setHighlightedIndex(int index) {
        TraceLog.entryLog();
        if (mLogUtility != null) {
            mLogUtility.info(MediaHmiLogIds.MIXED_PRESET_MODEL_HIGHLIGHTED_INDEX, index);
        }
        getRadioHmiData().setHighlightedIndex(index);
        getRadioHmiServiceInterface().setPresetHighlightIndex(index);
        getSiriusxmHmiServiceInterface().setCurrentHighlightedIndex(index);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get highlighted preset index.
     * @return int : Index of highlighted preset.
     */
    @Override
    public int getHighLightedIndex() {
        return getRadioHmiServiceInterface().getPresetHighlightIndex();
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
     * @brief  Method to get the lowest preset index status.
     * @return boolean : Variable to get preset browse list press status.
     */
    @Override
    public boolean getLowestIndexPreset() {
        return getRadioHmiServiceInterface().getFindLowestHighlightIndexStatus();
    }

    /**
     * @brief Method to set the mixed preset bank position.
     * @param position : Current preset position.
     * @param bandType : Radio waveband type.
     */
    @Override
    public void setPresetBankPosition(int position, int bandType) {
        getRadioHmiData().setPresetBankPosition(position, bandType);
        mLogUtility.info(MediaHmiLogIds.MIXED_PRESET_MODEL_PRESET_BANK_POS,
                new Integer[]{position, bandType});
    }

    /**
     * @brief  Method to get the mixed preset previous bank position.
     * @param  bandType : Radio waveband type.
     * @return int : Previous mixed preset position.
     */
    @Override
    public int getPresetBankPosition(int bandType) {
        return getRadioHmiData().getPresetBankPosition(bandType);
    }

    /**
     * @brief  Method to get current radio waveband type.
     * @return int : Radio waveband type.
     */
    public int getCurrentWaveBandType() {
        return getRadioHmiServiceInterface().getCurrentBand();
    }

    /**
     * @brief  This method is called to cancel the station seek. When this method is called
     *         seeking will be cancelled and the station at the start of the seek will be tuned.
     * @return int : returns the cancelSeek status.
     */
    @Override
    public int cancelSeek() {
        return getRadioHmiServiceInterface().cancelSeek();
    }

    /**
     * @brief  This method is called to stop the station seek. When this method is called
     *         seeking will be cancelled and the last detected station will be tuned.
     * @return int : returns the stopSeek status.
     */
    @Override
    public int stopSeek() {
        return getRadioHmiServiceInterface().stopSeek();
    }

    /**
     * @brief  Method to get the seek progress.
     * @return boolean : returns the status of the seek.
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
     * @brief Method to cancel fast seek.
     */
    @Override
    public void cancelTuneScan() {
        getRadioHmiServiceInterface().cancelTuneScan();
    }

    /**
     * @brief   Method to get the preset bank status ie, enabled or disabled.
     * @return  boolean : Status of the preset bank.
     */
    @Override
    public boolean getEnablePresetBank() {
        return getRadioHmiData().getEnablePresetBank();
    }

    /**
     * @brief Method to stop fast seek.
     */
    @Override
    public void stopTuneScan() {
        getRadioHmiServiceInterface().stopTuneScan();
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
     * @brief  This is method to get the preset items touched position.
     * @return int : Preset items touch position.
     */
    @Override
    public int getTouchedPresetItemPosition() {
        return getRadioHmiData().getTouchedPresetItemPosition();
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
     * @brief  Method to get status while item select from browse.
     * @return  boolean : status of browse select.
     */
    @Override
    public boolean getStationSelectFromBrowse() {
        return getRadioHmiData().getStationSelectFromBrowse();
    }

    /**
     * @brief Method to set status while item select from browse.
     * @param stationSelectStatus : status of browse select.
     */
    @Override
    public void setStationSelectFromBrowse(boolean stationSelectStatus) {
        getRadioHmiData().setStationSelectFromBrowse(stationSelectStatus);
    }

    /**
     * @brief Method to set the source which is selected.
     * @param source : Source of the selected item in preset/favorite.
     */
    @Override
    public void setSelectedSource(int source) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MIXED_PRESET_MODEL_SELECTED_SOURCE, source);
        getRadioHmiData().setSelectedSource(source);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set true for find the band change status.
     * @param bandChange : band change status.
     */
    @Override
    public void setBandChangeStatus(boolean bandChange) {
        getRadioHmiServiceInterface().setBandChangeStatus(bandChange);
    }

    /**
     * @brief Method to find the band change status.
     * @return boolean : band change status.
     */
    @Override
    public boolean getBandChangeStatus() {
        return getRadioHmiServiceInterface().getBandChangeStatus();
    }

    /**
     * @brief Method used for getting the market Type.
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
     * @brief  Method to tune channel.
     * @param  presetKey : Siriusxm Preset key.
     * @param  presetUnavailable : SXM preset is available or not.
     * @return int : Tune status.
     */
    @Override
    public int tunePresetWithKey(int presetKey, boolean presetUnavailable) {
        TraceLog.entryLog();
        int status = SiriusxmConstants.TunerResult.RESULT_FAIL;
        SourceStateInfo sourceState = getCurrentSourceState();
        TraceLog.log(Log.INFO, TAG, "presetUnavailable" + presetUnavailable);
        mLogUtility.info(SiriusxmHmiLogIds.SXM_GAME_MODAL, "presetUnavailable" + presetUnavailable);
        if (sourceState != null) {
            int currentSource = sourceState.getSourceType();
            if (presetKey <= mSxmAllPresetInfoList.size() && presetKey > MediaConstants.CONST_ZERO) {
                ChannelContent channelContent = mSxmAllPresetInfoList
                        .get(presetKey - MediaConstants.CONST_ONE).getChannelContent();
                if (channelContent != null) {
                    TraceLog.log(Log.INFO, TAG, "current source: " + currentSource
                            + ", channelContent: " + channelContent.toString());
                    mLogUtility.info(SiriusxmHmiLogIds.MIXED_PRESET_TUNE_PRESET_WITH_KEY,
                            "current source: " + currentSource + ", channelContent: " + channelContent.toString());
                    if (getSiriusxmHmiData().getChannelNumber() != channelContent.getChannelNum()) {
                        mLogUtility.info(SiriusxmHmiLogIds.MIXED_PRESET_TUNE_PRESET_WITH_KEY_NOT_CHNUM,
                                (int) channelContent.getChannelNum());
                        if (currentSource != Constants.SourceType.SIRIUS_XM && !presetUnavailable) {
                            getMediaHmiServiceInterface().switchSource(Constants.SourceType.SIRIUS_XM);
                        }
                        status = getSiriusxmHmiServiceInterface().tunePresetWithKey(presetKey);
                        mMixedPresetPresenter.onNotifySiriusxmPresetList(SiriusXmConstants
                                .SiriusxmPresetFunctionType.HIGHLIGHT_STATION, mIsBlockExplicitCalled);
                    } else if (getSiriusxmHmiData().getChannelNumber() == channelContent.getChannelNum()) {
                        mLogUtility.info(SiriusxmHmiLogIds.MIXED_PRESET_TUNE_PRESET_WITH_KEY_CHNUM,
                                (int) channelContent.getChannelNum());
                        try {
                            getSiriusxmHmiServiceInterface().cancelTimeTracker();
                        } catch (RemoteException e) {
                            TraceLog.exceptionLog("cancelTimeTracker : ", e);
                        }
                        if (currentSource != Constants.SourceType.SIRIUS_XM && !presetUnavailable) {
                            getMediaHmiServiceInterface().switchSource(Constants.SourceType.SIRIUS_XM);
                        }
                        if (presetUnavailable) {
                            status = getSiriusxmHmiServiceInterface().tunePresetWithKey(presetKey);
                        } else {
                            status = SiriusxmConstants.TunerResult.RESULT_SUCCESS;
                        }
                        mMixedPresetPresenter.onNotifySiriusxmPresetList(SiriusXmConstants
                                .SiriusxmPresetFunctionType.HIGHLIGHT_STATION, mIsBlockExplicitCalled);
                    } else {
                        mLogUtility.info(DabHmiLogIds.DAB_ELSE_CASE_LOG_CONSTANT,
                                "getChannelNumber not valid");
                    }
                } else {
                    TraceLog.log(Log.INFO, TAG, "Channel content is null");
                }
            }
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  This method is called for checking list containing siriusxm channel or not.
     * @return boolean : Return status.
     */
    private boolean isContainSxmChannel() {
        TraceLog.entryLog();
        boolean status = false;
        if (mPresetInfoList != null) {
            for (PresetInfo presetList : mPresetInfoList) {
                if (presetList.getSourceType() == SiriusxmConstants.PRESET_SOURCE_SIRIUS) {
                    status = true;
                    break;
                }
            }
        }
        TraceLog.exitLog();
        return status;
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
        return getSiriusxmHmiServiceInterface().addSportsTeamAlertState(teamId, leagueId, state);
    }

    /**
     * @brief  Method to get all sports team alerts.
     * @return int : Api call status.
     */
    @Override
    public int getSportsAlerts() {
        return getSiriusxmHmiServiceInterface().getSportsAlerts();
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
    public long getLoadingStateInfoChannel() {
        TraceLog.entryLog();
        ChannelData channelData = getSiriusxmHmiServiceInterface().getLoadingStateInfo();
        long channelNumber;
        if (channelData != null) {
            channelNumber = channelData.getChannelNumber();
        } else {
            channelNumber = getSiriusxmHmiData().getChannelNumber();
        }
        TraceLog.exitLog();
        return channelNumber;
    }

    /**
     * @brief  Method to get home team channel number.
     * @return long : Channel number.
     */
    public long getHomeTeamChannel() {
        return getSiriusxmHmiData().getHomeTeamChannel();
    }

    /**
     * @brief  Method to get away team channel number.
     * @return long : Channel number.
     */
    public long getAwayTeamChannel() {
        return getSiriusxmHmiData().getAwayTeamChannel();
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
     * @brief  Method to get the reception status.
     * @return int : Status of the reception.
     */
    @Override
    public int getReceptionStatus() {
        TraceLog.entryLog();
        int recepionStatus = MediaConstants.INVALID_POSITION;
        // Fix for CACDF-26985.
        if (getRadioHmiData().getRadioStationInfo() != null) {
            recepionStatus = getRadioHmiData().getRadioStationInfo().getReception();
        } else {
            TraceLog.log(Log.INFO, TAG, "getRadioStationInfo is null");
        }
        TraceLog.exitLog();
        return recepionStatus;
    }

    /**
     * @brief  Method to get Siriusxm preset list.
     */
    @Override
    public void getSiriusxmPreset() {
        TraceLog.entryLog();
        getSiriusxmHmiServiceInterface().getSiriusxmPreset();
        TraceLog.exitLog();
    }

    /**
     * @brief  Method for get current StationInfo Information for radio.
     * @return StationInfo : current StationInfo.
     */
    @Override
    public StationInfo getCurrentStationInfo() {
        return getRadioHmiServiceInterface().getCurrentStationInfo();
    }

    /**
     * @brief  Get the preset list from service.
     * @return List : preset info list.
     */
    @Override
    public List<PresetInfo> getPresetList() {
        return getRadioHmiData().getPresetList();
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
     * @brief Method to get status of hard key press. Used to not set lowest index as true
     *        on source change when hard key pressed from widget.
     * @return boolean: Returns true if hard key is pressed.
     */
    @Override
    public boolean getHardKeyPressStatus() {
        return getRadioHmiServiceInterface().getHardKeyPressStatus();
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

    /**
     * @brief  This method is used to get the  next source type.
     * @return int : Next source type.
     */
    @Override
    public int getNextSourceType() {
        return getRadioHmiServiceInterface().getNextSourceType();
    }

}
