/**
 * @file        IRadioMetadataPresenter.java
 * @brief       This file contains the metadata presenter interface methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Lasitha M
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.radio;

import com.mitsubishielectric.ahu.app.media.presentation.presenter.IMediaBasePresenter;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AnnouncementSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.EpgInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;

import java.util.List;

/**
 * @brief This interface is for
 *        {@link RadioMetadataPresenterImpl}.
 */
public interface IRadioMetadataPresenter extends IMediaBasePresenter {

    /**
     * @brief  Method to get current station info for radio.
     * @return StationInfo : object of StationInfo.
     */
    StationInfo getCurrentStationInfo();

    /**
     * @brief  Method to get current metadata info for radio.
     * @return MetaInfo : object of MetaInfo.
     */
    MetaInfo getCurrentMetadata();

    /**
     * @brief Method to notify Radio meta data.
     * @param metadataInfo : Object of MetaInfo class.
     */
    void onMetaDataChanged(MetaInfo metadataInfo);

    /**
     * @brief Method to notify station change.
     * @param stationInfo : Object of StationInfo class.
     */
    void onCurrentStationChanged(StationInfo stationInfo);

    /**
     * @brief This method is notified when a receivable station is detected during Scan.
     * @param stationInfo : Object of StationInfo class.
     */
    void onTuneScanContinue(StationInfo stationInfo);

    /**
     * @brief This method is notified when tuning is completed.
     * @param stationInfo : Object of StationInfo class.
     */
    void onTuneComplete(StationInfo stationInfo);

    /**
     * @brief This method is notified when seek is completed or cancelled.
     * @param stationInfo : Object of StationInfo class.
     */
    void onTuneScanComplete(StationInfo stationInfo);

    /**
     * @brief This callback is notified when seek is completed or cancelled.
     * @param result : seek status success or cancelled.
     * @param stationInfo : object of StationInfo.
     */
    void onSeekComplete(int result, StationInfo stationInfo);

    /**
     * @brief  Method to get the fast seek progress.
     * @return boolean : status of the fast seek.
     */
    boolean getFastSeekProgress();

    /**
     * @brief  Method to get the seek progress.
     * @return boolean : status of the seek.
     */
    boolean getSeekProgress();

    /**
     * @brief This method is notified failed station from service.
     * @param statinInfoObj : Object of StationInfo class.
     */
    void onFailedServiceFollowing(StationInfo statinInfoObj);

    /**
     * @brief This callback is notified when station logo changed.
     * @param stationInfo : Current station information
     */
    void onStationLogoChanged(StationInfo stationInfo);

    /**
     * @brief This callback is notified when album art changed.
     * @param metaInfo : Current metadata information
     */
    void onAlbumArtChanged(MetaInfo metaInfo);

    /**
     * @brief This callback is notified in response of requestAlbumArt api.
     * @param tunerResult : Tuner result value
     * @param metaInfo    : Current metadata information
     */
    void onRequestAlbumArt(int tunerResult, MetaInfo metaInfo);

    /**
     * @brief  Method used to get the announcement type.
     * @return List: Returns the list of announcement types.
     */
    List<AnnouncementSettingInfo> getAnnouncementType();

    /**
     * @brief Get the preset items from service.
     * @return List : Preset info list.
     */
    List<PresetInfo> getPresetList();

    /**
     * @brief  Method to get the reception status.
     * @return int : Status of the reception.
     */
    int getReceptionStatus();

    /**
     * @brief Method used to get linking data to fm/am
     * @return list : linking data.
     */
    List<String> getRadioLinkingData();

    /**
     * @brief Method used to set linking data to fm/am.
     * @param radioLinkingData : Linking data
     */
    void setRadioLinkingData(List<String> radioLinkingData);

    /**
     * @brief This method is used to update TA icon.
     * @param taStatus : Status of TA.
     */
    void onUpdateTaIcon(boolean taStatus);

    /**
     * @brief Method to get the tuned preset station name.
     * @return String : Returns station name of tuned preset.
     */
    String getTunedPresetStationName();

    /**
     * @brief Method to get the tuned preset station short name.
     * @return String : Returns station short name of tuned preset.
     */
    String getTunedPresetStationShortName();

    /**
     * @brief  Method to get status of station tuned.
     * @return boolean : Station tuned status.
     */
    boolean getStationTunedStatus();

    /**
     * @brief  Method to set status of station tuned.
     * @param  stationTunedStatus : Station tuned status.
     */
    void setStationTunedStatus(boolean stationTunedStatus);

    /**
     * @brief  Method to request AlbumArt.
     * @param  albumArtId : AlbumArt id.
     */
    void requestAlbumArt(int albumArtId);

    /**
     * @brief  Method used for getting the market area.
     * @return int: Returns the area of market.
     */
    int getMarketArea();

    /**
     * @brief  Method to get alternative stations for the current broadcasting station
     * @return MetaInfo: Returns the alternative metaInfo for the current broadcasting station.
     */
    MetaInfo getLinkMetadataInfo();

    /**
     * @brief This method is called to get the current station EPG info
     * @return List : EPG info
     */
    List<EpgInfo> getCurrentStationEpgList();

    /**
     * @brief This callback is notified when EPG change updated.
     * @param reason : Reason for EPG update
     * @param serviceId : Station id of notified EPG
     * @param epgs : Updated EPG list
     */
    void onCurrentEpgChanged(int reason, StationIdInfo serviceId, List<EpgInfo> epgs);

    /**
     * @brief This method is to notify time format change.
     * @param timeFormat : updated time format.
     */
    void onTimeFormatChanged(int timeFormat);

    /**
     * @brief Method to get the current time format.
     * @return int : current time format.
     */
    int getCurrentTimeFormat();

    /**
     * @brief  Alternative Frequency.HMI acquires Alternative Frequency setting.
     * @return int : Returns an integer value realted to AF setting(ON/OFF).
     */
    int getAfStatus();

    /**
     * @brief  Alternative Frequency.notifies the AF status change
     * @param  afStatus : integer value related to AF status(ON/OFF)
     */
    void notifyAfStatusChange(int afStatus);

    /**
     * @brief   Method to get the SlideShow display type getting
     * @return  int : Returns an integer value related to Slide show settings
     */
    int getDisplayImageType();

    /**
     * @param type : Display type of Slideshow
     * @brief This callback is notified when Slide Show settings get changed.
     */
    void onDisplayImageTypeChanged(int type);

}
