/**
 * @file RadioMetadataModelImpl.java
 * @brief This file contains the metadata model implementation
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
import com.mitsubishielectric.ahu.app.media.domain.model.MediaBaseModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.IRadioMetadataPresenter;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AnnouncementSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.EpgInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 * @brief Implementation for RadioMetadataModelImpl class.
 *        RadioMetadataModelImpl contains the implementations required Metadata Model.
 */
public class RadioMetadataModelImpl extends MediaBaseModelImpl implements IRadioMetadataModel {

    /**
     * String to store name of tag.
     */
    private static final String TAG = MediaConstants.RADIO_TAG;

    /**
     * Variable to store object of IRadioMetadataPresenter.
     */
    IRadioMetadataPresenter mRadioMetadataPresenter;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * @brief RadioMetadataModelImpl constructor.
     * @param radioMetadataPresenter : object of IRadioMetadataPresenter.
     */
    public RadioMetadataModelImpl(IRadioMetadataPresenter radioMetadataPresenter) {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mRadioMetadataPresenter = radioMetadataPresenter;
        // Initialize media base model class
        initBaseModel(mRadioMetadataPresenter);
        // Register hmi events here
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_METADATA);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_STATION_CHANGE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_SCAN_CONTINUE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_COMPLETE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_SCAN_COMPLETE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_SEEK_COMPLETE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_AUDIO_STATE_CHANGED);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_FAILED_STATION_FETCHING);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_STATION_LOGO_CHANGE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_ALBUM_ART_CHANGE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_REQUEST_ALBUM_ART);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_UPDATE_TA_ICON);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_ANNOUNCEMENT_DISABLED);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_EPG_LIST_UPDATE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_TIME_FORMAT_CHANGE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_AF_STATUS_CHANGED);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SLIDE_SHOW_DISPLAY_TYPE);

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
        TraceLog.log(Log.INFO, TAG, "hmiEvent: " + event);
        mLogUtility.info(MediaHmiLogIds.RADIO_METADATA_MODEL_HMI_EVENT, event);
        StationInfo stationInfo = null;
        switch (event) {
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_METADATA:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_RADIO_METADATA");
                mRadioMetadataPresenter.onMetaDataChanged((MetaInfo) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_STATION_CHANGE:
                stationInfo = (StationInfo) data;
                getRadioHmiData().setSeekProgress(getSeekProgress());
                getRadioHmiData().setFastSeekProgress(getFastSeekProgress());
                if (stationInfo != null) {
                    getRadioHmiData().setReceptionStatus(stationInfo.getReception());
                    TraceLog.log(Log.INFO, TAG, "stationInfo : " + stationInfo.toString());
                    mLogUtility.info(DabHmiLogIds.DAB_STATION_INFO_DAB_LINKING, stationInfo.isDabLink());
                    mLogUtility.info(DabHmiLogIds.DAB_STATION_INFO_FM_LINKING, stationInfo.isFmLink());
                    mRadioMetadataPresenter.onCurrentStationChanged(stationInfo);
                    getRadioHmiData().setRadioStationInfo(stationInfo);
                }
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_SCAN_CONTINUE:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_TUNE_SCAN_CONTINUE");
                stationInfo = (StationInfo) data;
                getRadioHmiData().setRadioStationInfo(stationInfo);
                mRadioMetadataPresenter.onTuneScanContinue(stationInfo);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_COMPLETE:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_TUNE_COMPLETE");
                mRadioMetadataPresenter.onTuneComplete((StationInfo) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_SCAN_COMPLETE:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_TUNE_SCAN_COMPLETE");
                Bundle bundle = (Bundle) data;
                StationInfo stationInfoData = bundle.getParcelable(MediaConstants.BUNDLE_STATION_INFO);
                mRadioMetadataPresenter.onTuneScanComplete(stationInfoData);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_SEEK_COMPLETE:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_RADIO_SEEK_COMPLETE");
                Bundle bundleData = (Bundle) data;
                int seekCompleteStatus = bundleData.getInt(MediaConstants.BUNDLE_RESULT);
                StationInfo stationInfoObj = bundleData.getParcelable(MediaConstants.BUNDLE_STATION_INFO);
                mRadioMetadataPresenter.onSeekComplete(seekCompleteStatus, stationInfoObj);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_AUDIO_STATE_CHANGED:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_AUDIO_STATE_CHANGED");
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
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_FAILED_STATION_FETCHING:
                StationInfo statinInfoObj = (StationInfo) data;
                TraceLog.log(Log.INFO, TAG,
                        "Received AIDL_NOTIFY_FAILED_STATION_FETCHING : stationInfo" + statinInfoObj.toString());
                mRadioMetadataPresenter.onFailedServiceFollowing(statinInfoObj);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_STATION_LOGO_CHANGE:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_STATION_LOGO_CHANGE");
                mRadioMetadataPresenter.onStationLogoChanged((StationInfo) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_ALBUM_ART_CHANGE:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_ALBUM_ART_CHANGE");
                mRadioMetadataPresenter.onAlbumArtChanged((MetaInfo) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_REQUEST_ALBUM_ART:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_REQUEST_ALBUM_ART");
                Bundle metadataBundle = (Bundle) data;
                int tunerResult = metadataBundle.getInt(MediaConstants.BUNDLE_TUNER_RESULT);
                MetaInfo metaInfo = metadataBundle.getParcelable(MediaConstants.BUNDLE_META_INFO);
                mRadioMetadataPresenter.onRequestAlbumArt(tunerResult, metaInfo);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_UPDATE_TA_ICON:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_UPDATE_TA_ICON");
                mRadioMetadataPresenter.onUpdateTaIcon((boolean) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_ANNOUNCEMENT_DISABLED:
                List<AnnouncementSettingInfo> announcementSettingInfoList = (List<AnnouncementSettingInfo>) data;
                TraceLog.log(Log.INFO, TAG, "AIDL_NOTIFY_ANNOUNCEMENT_DISABLED" + announcementSettingInfoList);
                if (announcementSettingInfoList != null
                        && !announcementSettingInfoList.contains(RadioConstants.AnnouncementType.TYPE_RDS_TRAFFIC)) {
                    getRadioHmiData().setTaStatus(false);
                    mRadioMetadataPresenter.onUpdateTaIcon(false);
                }
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_EPG_LIST_UPDATE:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_EPG_LIST_UPDATE");
                Bundle epgBundle = (Bundle) data;
                int reason = epgBundle.getInt(MediaConstants.BUNDLE_EPG_REASON);
                StationIdInfo serviceId = epgBundle.getParcelable(MediaConstants.BUNDLE_SERVICE_ID);
                List<EpgInfo> epgs = epgBundle.getParcelableArrayList(MediaConstants.BUNDLE_EPG_LIST);
                mRadioMetadataPresenter.onCurrentEpgChanged(reason, serviceId, epgs);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_TIME_FORMAT_CHANGE:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_TIME_FORMAT_CHANGE");
                mRadioMetadataPresenter.onTimeFormatChanged((int) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_AF_STATUS_CHANGED:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_AF_STATUS_CHANGED");
                mRadioMetadataPresenter.notifyAfStatusChange((int) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SLIDE_SHOW_DISPLAY_TYPE:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_SLIDE_SHOW_DISPLAY_TYPE");
                mRadioMetadataPresenter.onDisplayImageTypeChanged((int) data);
                break;

            default:
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Event not handled");
                super.notifyEvent(event, data);
                break;

        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for get current station Information for radio.
     * @return StationInfo : current station info.
     */
    @Override
    public StationInfo getCurrentStationInfo() {
        return getRadioHmiServiceInterface().getCurrentStationInfo();
    }

    /**
     * @brief Method for get current metadata Information for radio.
     * @return StationInfo : current metadata info.
     */
    @Override
    public MetaInfo getCurrentMetadata() {
        return getRadioHmiServiceInterface().getCurrentMetadata();
    }

    /**
     * @brief  Method to get the fast seek progress.
     * @return boolean : status of the fast seek.
     */
    @Override
    public boolean getFastSeekProgress() {
        return getRadioHmiServiceInterface().getFastSeekProgressStatus();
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
     * @brief Method used to get the announcement type.
     * @return List : Returns the list of announcement types.
     */
    @Override
    public List<AnnouncementSettingInfo> getAnnouncementType() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getRadioHmiServiceInterface().getAnnouncementType();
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
     * @brief  Method to get the reception status.
     * @return int : Status of the reception.
     */
    @Override
    public int getReceptionStatus() {
        TraceLog.entryLog();
        int receptionStatus = MediaConstants.INVALID_POSITION;
        if (getRadioHmiData() != null) {
            receptionStatus = getRadioHmiData().getReceptionStatus();
            mLogUtility.info(DabHmiLogIds.ANTENNA_RECEPTION_STATUS, receptionStatus);
            TraceLog.log(Log.INFO, MediaConstants.TAG, "status " + receptionStatus);
        } else {
            TraceLog.log(Log.INFO, TAG, "getRadioStationInfo is null");
        }
        TraceLog.exitLog();
        return receptionStatus;
    }

    /**
     * @brief Method used to get linking data to fm/am
     * @return list : linking data.
     */
    @Override
    public List<String> getRadioLinkingData() {
        return getRadioHmiData().getRadioLinkingData();
    }

    /**
     * @brief Method used to set linking data to fm/am.
     * @param radioLinkingData : Linking data
     */
    @Override
    public void setRadioLinkingData(List<String> radioLinkingData) {
        getRadioHmiData().setRadioLinkingData(radioLinkingData);
    }

    /**
     * @brief  Method to get the tuned preset station name.
     * @return String : Returns station name of tuned preset.
     */
    @Override
    public String getTunedPresetStationName() {
        return getRadioHmiServiceInterface().getTunedPresetStationName();
    }

    /**
     * @brief  Method to get the tuned preset station short name.
     * @return String : Returns station name of tuned preset.
     */
    @Override
    public String getTunedPresetStationShortName() {
        return getRadioHmiServiceInterface().getTunedPresetStationShortName();
    }

    /**
     * @brief  Method to get status of station tuned.
     * @return boolean : Station tuned status.
     */
    @Override
    public boolean getStationTunedStatus() {
        return getRadioHmiData().getStationTunedStatus();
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
     * @brief  Method to request AlbumArt.
     * @param  albumArtId : AlbumArt id.
     */
    @Override
    public void requestAlbumArt(int albumArtId) {
        getRadioHmiServiceInterface().requestAlbumArt(albumArtId);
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
     * @brief This method is called to get the current station EPG info
     * @return List : EPG info
     */
    @Override
    public List<EpgInfo> getCurrentStationEpgList() {
        return getRadioHmiServiceInterface().getCurrentStationEpgList();
    }

    /**
     * @brief Method to get the current time format.
     * @return int : current time format.
     */
    @Override
    public int getCurrentTimeFormat() {
        return getRadioHmiServiceInterface().getCurrentTimeFormat();
    }

    /**
     * @brief  Method used for getting the market area.
     * @return int: Returns the area of market.
     */
    @Override
    public int getMarketArea() {
        TraceLog.entryLog();
        int marketArea = getRadioHmiData().getMarketArea();
        if (marketArea == MediaConstants.ITEM_INVALID) {
            marketArea = getRadioHmiServiceInterface().getMarketArea();
            getRadioHmiData().setMarketArea(marketArea);
        }
        TraceLog.exitLog();
        return marketArea;
    }

    /**
     * @brief  Alternative Frequency.HMI acquires Alternative Frequency setting.
     * @return int : Returns an integer value related to AF setting(ON/OFF).
     */
    public int getAfStatus() {
        return getRadioHmiServiceInterface().getAfStatus();
    }

    /**
     * @brief   Method to get the SlideShow display type getting
     * @return  int : SlideShow settings value.
     */
    public int  getDisplayImageType() {
        return getRadioHmiServiceInterface().getDisplayImageType();
    }

}
