/**
 * @file IRadioMetadataModel.java
 * @brief This file contains the radio metadata model methods
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Lasitha M
 */

package com.mitsubishielectric.ahu.app.media.domain.model.radio;

import com.mitsubishielectric.ahu.app.media.domain.model.IMediaBaseModel;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AnnouncementSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.EpgInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;

import java.util.List;

/**
 * @brief This interface is for
 *        {@link RadioMetadataModelImpl}.
 */
public interface IRadioMetadataModel extends IMediaBaseModel {

    /**
     * @brief Method to get current station info for radio.
     * @return StationInfo : object of StationInfo class.
     */
    StationInfo getCurrentStationInfo();

    /**
     * @brief Method to get current metadata info for radio.
     * @return MetaInfo : object of MetaInfo class.
     */
    MetaInfo getCurrentMetadata();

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
     * @brief  Method to get the tuned preset station name.
     * @return String : Returns station name of tuned preset.
     */
    String getTunedPresetStationName();

    /**
     * @brief  Method to get the tuned preset station short name.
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
     * @brief Method to get the current time format.
     * @return int : current time format.
     */
    int getCurrentTimeFormat();


    /**
     * @brief Method used to get Alternative Frequency from service.
     * @return int : Returns an integer value related to AF setting(ON/OFF).
     */
    int getAfStatus();

    /**
     * @brief   Method to get the SlideShow display type getting
     * @return  int : SlideShow settings value.
     */
    int getDisplayImageType();

}
