/**
 * @file RadioPresetManagerModelImpl.java
 * @brief This file contains the radio browse preset list model implementation
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Sridharan N
 */

package com.mitsubishielectric.ahu.app.media.domain.model.radio;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiChannelData;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaBaseModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.IRadioPresetManagerPresenter;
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
import java.util.List;


/**
 * @brief Implementation for RadioPresetManagerModelImpl class.
 *        It contains the implementations required radio preset manager model.
 */
public class RadioPresetManagerModelImpl extends MediaBaseModelImpl
        implements IRadioPresetManagerModel {

    /**
     * String to store name of tag.
     */
    private static final String TAG = MediaConstants.RADIO_TAG;

    /**
     * variable to store object of IRadioBrowseScanListPresenter.
     */
    private IRadioPresetManagerPresenter mIRadioBrowsePmListPresenter;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * List of preset.
     */
    private List<PresetInfo> mPresetInfoList = new ArrayList<>();

    /**
     * @brief RadioPresetManagerModelImpl constructor.
     * @param radioBrowsePmListPresenter : object of IRadioPresetManagerPresenter.
     */
    public RadioPresetManagerModelImpl(IRadioPresetManagerPresenter radioBrowsePmListPresenter) {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        this.mIRadioBrowsePmListPresenter = radioBrowsePmListPresenter;
        initBaseModel(mIRadioBrowsePmListPresenter);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_PRESET_CHANGE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_PRESET_DELETE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_STATION_CHANGE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_COMPLETE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_PRESET_LIST);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_PRESET_SXM_CHANGED);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_SEEK_COMPLETE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_ANTENNA_STATE_CHANGE_EVENT);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_AUDIO_AVAILABILITY);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_SIGNAL_STATE_CHANGE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_CHANNEL_LIST_CHANGE_EVENT);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SXM_SCREEN_NAVIGATION_EVENT);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_REQUEST);
        TraceLog.exitLog();
    }

    /**
     * @brief get the preset list from service.
     * @return List : preset info list.
     */
    @Override
    public List<PresetInfo> getPresetList() {
        mPresetInfoList = getRadioHmiServiceInterface().getPresetList();
        return ((List) ((ArrayList) mPresetInfoList).clone());
    }

    /**
     * @brief Method to store preset on preset button long press.
     * @param  presetIndex : preset index.
     * @param  stationInfo : StationInfo object.
     * @param  stationIcon : display image.
     * @return int : store preset call status.
     */
    @Override
    public int storePreset(int presetIndex, StationInfo stationInfo, String stationIcon) {
        TraceLog.entryLog();
        ChannelContent channelContent = new ChannelContent();
        channelContent.setContentType(MediaConstants.ITEM_INVALID);
        channelContent.setChannelNum(MediaConstants.ITEM_INVALID);
        channelContent.setWSID(MediaConstants.ITEM_INVALID);
        channelContent.setChannelLogo(MediaConstants.EMPTY_STRING);
        channelContent.setChannelName(MediaConstants.EMPTY_STRING);
        stationInfo.setSxmChannelContent(channelContent);
        stationInfo.setSourceType(RadioConstants.PRESET_SOURCE_RADIO);
        if (mPresetInfoList.get(presetIndex - MediaConstants.CONST_ONE)
                .getSourceType() == RadioConstants.PRESET_SOURCE_SIRIUS) {
            int status = getSiriusxmHmiServiceInterface().deletePreset(presetIndex);
            TraceLog.log(Log.INFO, TAG, "delete preset status sxm" + status);
        }
        TraceLog.exitLog();
        return getRadioHmiServiceInterface().storePreset(presetIndex,
                stationInfo, stationIcon);
    }

    /**
     * @brief This method is called to delete the preset.
     * @param  presetIndex : deleted preset number.
     * @return int : delete preset call status.
     */
    @Override
    public int deletePreset(int presetIndex) {
        return getRadioHmiServiceInterface().deletePreset(presetIndex);
    }

    /**
     * @brief  This method is called to delete the Sirius preset.
     * @param  presetIndex : deleted preset number.
     * @return int : returns the deletePreset call status.
     */
    @Override
    public int deleteSiriusPreset(int presetIndex) {
        return getSiriusxmHmiServiceInterface().deletePreset(presetIndex);
    }

    /**
     * @brief This method is called to tune to a preset.
     * @param  presetIndex : preset index.
     * @param  stationIdInfo : Object of StationIdInfo.
     * @return int : tune preset call status.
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
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "sourceState");
        }
        TraceLog.exitLog();
        getRadioHmiData().setPresetButtonPressStatus(true);
        getRadioHmiServiceInterface().setPresetButtonPressStatus(true);
        return getRadioHmiServiceInterface().tunePreset(presetIndex, stationIdInfo);
    }

    /**
     * @brief Method to request the state of audio ie,Mute On or Mute Off.
     * @return int : Mute state either mute on or mute off.
     */
    @Override
    public int requestRadioMuteState() {
        return getRadioHmiServiceInterface().requestRadioMuteState();
    }

    /**
     * @brief Method to changing the audio mute state.
     * @param state : Mute state either mute on or mute off.
     */
    @Override
    public void changeRadioMute(int state) {
        TraceLog.entryLog();
        getRadioHmiServiceInterface().changeRadioMute(state);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle notification from service.
     * @param event : service event id.
     * @param data : service event data.
     */
    @Override
    public void notifyEvent(int event, Object data) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_PRESET_MANAGER_MODEL_NOTIFY_EVENT, event);
        TraceLog.log(Log.INFO, TAG, "hmi event: " + event);
        switch (event) {
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_PRESET_CHANGE:
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_PRESET_DELETE:
                List<PresetInfo> presetInfoList = getPresetList();
                setPresetListToHmiData(presetInfoList);
                mIRadioBrowsePmListPresenter.onPresetChanged((int) data);
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_PRESET_SXM_CHANGED:
                mIRadioBrowsePmListPresenter.reloadPresetList();
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_STATION_CHANGE:
                if (!getRadioHmiData().getSeekProgress() && !getRadioHmiData().getFastseekProgress()) {
                    mIRadioBrowsePmListPresenter.onCurrentStationChanged((StationInfo) data);
                }
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_COMPLETE:
                mIRadioBrowsePmListPresenter.onTuneComplete((StationInfo) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_PRESET_LIST:
                TraceLog.log(Log.INFO, TAG, "Event AIDL_NOTIFY_SIRIUSXM_PRESET_LIST received");
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_SEEK_COMPLETE:
                Bundle bundle = (Bundle) data;
                int seekCompleteStatus = bundle.getInt(MediaConstants.BUNDLE_RESULT);
                StationInfo stationInfo = bundle.getParcelable(MediaConstants.BUNDLE_STATION_INFO);
                mIRadioBrowsePmListPresenter.onSeekComplete(seekCompleteStatus, stationInfo);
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

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_CHANNEL_LIST_CHANGE_EVENT:
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG,
                        "Received siriusxm AIDL_NOTIFY_CHANNEL_LIST_CHANGE_EVENT");
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SXM_SCREEN_NAVIGATION_EVENT :
                TraceLog.log(Log.INFO,  SiriusXmConstants.XM_TAG,
                        "Received siriusxm AIDL_NOTIFY_SXM_SCREEN_NAVIGATION_EVENT inside sxm mixed preset model");
                Bundle bundleValue = ((Bundle) data);
                if (bundleValue != null) {
                    String screen = bundleValue.getString(SiriusXmConstants.BUNDLE_SCREEN_NAME_SXM);
                    mIRadioBrowsePmListPresenter.sxmScreenNavigationEvent(screen);
                }
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_REQUEST:
                mIRadioBrowsePmListPresenter.refreshPresetContents();
                break;

            default:
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Event Unhandled");
                super.notifyEvent(event, data);
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set highlighted index of preset.
     * @param index : Current highlighted index.
     */
    @Override
    public void setHighlightedIndex(int index) {
        if (mLogUtility != null) {
            mLogUtility.info(MediaHmiLogIds.MIXED_PRESET_MODEL_HIGHLIGHTED_INDEX, index);
        }
        getRadioHmiData().setHighlightedIndex(index);
        getRadioHmiServiceInterface().setPresetHighlightIndex(index);
        getSiriusxmHmiServiceInterface().setCurrentHighlightedIndex(index);
    }

    /**
     * @brief Method to get highlighted preset index.
     * @return int : Index of highlighted preset.
     */
    @Override
    public int getHighLightedIndex() {
        int index = getRadioHmiServiceInterface().getPresetHighlightIndex();
        getRadioHmiData().setHighlightedIndex(index);
        return index;
    }

    /**
     * @brief This is method to store the preset items visible count.
     * @param visibleItemCount : Preset items visible count.
     */
    @Override
    public void setVisibleItemCount(int visibleItemCount) {
        getRadioHmiData().setVisibleItemCount(visibleItemCount);
        getRadioHmiServiceInterface().savePresetCount(visibleItemCount);

    }

    /**
     * @brief This is method to get the preset items visible count.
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
     * @brief Method to set the preset button press status.
     * @param presetButtonPressStatus : Variable to set preset browse list press status.
     */
    @Override
    public void setLowestIndexPreset(boolean presetButtonPressStatus) {
        getRadioHmiData().setLowestIndexPreset(presetButtonPressStatus);
        getRadioHmiServiceInterface().setFindLowestHighlightIndexStatus(presetButtonPressStatus);
    }

    /**
     * @brief Method to get the preset browse list press status.
     * @return boolean : Variable to get preset browse list press status.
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
        getRadioHmiServiceInterface().playConfirmationTone(toneType);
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
        getRadioHmiData().setSelectedSource(source);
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
        return getRadioHmiServiceInterface().getMarketType();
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
     * @brief  This method is called for checking list containing siriusxm channel or not.
     * @return boolean : Return status.
     */
    @Override
    public boolean isContainSxmChannel() {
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
        if (sourceState != null  && status == SiriusxmConstants.TunerResult.RESULT_SUCCESS) {
            int currentSource = sourceState.getSourceType();
            if (currentSource != Constants.SourceType.SIRIUS_XM && !presetUnavailable) {
                getMediaHmiServiceInterface().switchSource(Constants.SourceType.SIRIUS_XM);
            }
        }
        TraceLog.exitLog();
        return status;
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
     * @brief  Method to get siriusxm no data popup status.
     * @return boolean : Status of siriusxm no data popup.
     */
    @Override
    public boolean getNoDataModalStatus() {
        return getSiriusxmHmiData().getNoDataModalStatus();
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
     * @brief  Method used to fetch the siriusxmHmi ChannelData.
     * @return SiriusxmHmiChannelData : Object of SiriusxmHmiChannelData.
     */
    @Override
    public SiriusxmHmiChannelData getChannelContent() {
        ChannelInfo channelInfo = getSiriusxmHmiServiceInterface().getCurrentChannelInfo();
        MetadataInfo metadataInfo = getSiriusxmHmiServiceInterface().getCurrentMetaData();
        SiriusxmHmiChannelData content = new SiriusxmHmiChannelData();
        if (channelInfo != null) {
            content.setContentType(channelInfo.getChannelType());
            content.setChannelLogo(channelInfo.getChannelLogoUri());
            content.setChannelName(channelInfo.getShortName());
            content.setChannelNum(channelInfo.getChannelNumber());
            content.setWsId(channelInfo.getsId());
            content.setMature(channelInfo.isMature());
            if (metadataInfo != null) {
                if (channelInfo.getChannelType() == SiriusxmConstants.ChannelType.LIVE) {
                    content.setChannelDescription(channelInfo.getChannelDescription());
                    content.setArtist(metadataInfo.getArtistName());
                } else if (channelInfo.getChannelType() == SiriusxmConstants.ChannelType.SPORTS) {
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
                } else {
                    mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "getChannelType null");
                }
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "metaDataInfo null");
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "channelInfo null");
        }
        return content;
    }

    /**
     * @brief  Call to store preset on preset button long press.
     * @param  index : preset index.
     * @param  presetContent : SiriusxmPresetContent object.
     * @return int : Store preset call status.
     */
    @Override
    public int storeMixedPreset(int index, SiriusxmPresetContent presetContent) {
        int type = getCurrentSourceState().getSourceType();
        int status = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        if (Constants.SourceType.SIRIUS_XM == type) {
            status = getSiriusxmHmiServiceInterface().storePreset(index, presetContent
                    .getChannelContent());
            if (status == SiriusxmConstants.ApiResult.RESULT_SUCCESS) {
                ChannelContent channelContent = new ChannelContent();
                channelContent.setWSID(presetContent.getChannelContent().getWSID());
                channelContent.setChannelLogo(presetContent.getChannelContent().getChannelLogo());
                channelContent.setChannelName(presetContent.getChannelContent().getChannelName());
                channelContent.setChannelNum(presetContent.getChannelContent().getChannelNum());
                channelContent.setContentType(presetContent.getChannelContent().getContentType());
                channelContent.setChannelAvailability(presetContent.getChannelContent()
                        .getChannelAvailability());
                channelContent.setHomeTeamId(presetContent.getChannelContent().getHomeTeamId());
                channelContent.setHomeTeamLeague(presetContent.getChannelContent().getHomeTeamLeague());
                channelContent.setHomeTeamKey(presetContent.getChannelContent().getHomeTeamKey());
                channelContent.setIsMature(presetContent.getChannelContent().isMature()
                        && getSiriusxmHmiData().getBlockExplicitStatus());


                StationInfo stationInfo = new StationInfo();
                stationInfo.setSourceType(presetContent.getSourceType());
                stationInfo.setSxmChannelContent(channelContent);
                StationIdInfo stationIdInfo = new StationIdInfo();
                stationInfo.setId(stationIdInfo);
                getRadioHmiServiceInterface().storePreset(index, stationInfo, null);
            }
        }
        return status;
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
     * @brief This method is called to set preset list to Hmi data.
     * @param presetList : Preset list.
     */
    @Override
    public void setPresetListToHmiData(List<PresetInfo> presetList) {
        getRadioHmiData().setPresetList(presetList);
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
