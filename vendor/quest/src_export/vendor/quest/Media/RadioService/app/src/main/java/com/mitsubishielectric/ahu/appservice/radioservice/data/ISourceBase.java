/**
 * @file      ISourceBase.java
 * @brief     This is the class which contains all the interfaces which is available
 *            in Radio Framework for different radio features.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Neethu O M
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data;

import com.mitsubishielectric.ahu.lib.radioserviceinterface.AmSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AnnouncementSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.FmSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetList;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;

import java.util.List;

/**
 * @brief Interfaces for the Radio AM and FM bands
 */
public interface ISourceBase {

    /**
     * @brief  This method is for switch the radio band to FM or AM.
     * @param  band : The band to which the radio switched.
     */
    void changeWaveBand(int band);

    /**
     * @brief  This method is called for getting the current radio band.
     * @return int : return the current band.
     */
    int getCurrentBand();

    /**
     * @brief  This method is called to seek the next/prev available stations.
     * @param  direction : direction to which the seek wil be performed either next or previous.
     * @param  mode : seek mode normal or PiCode.
     * @return int : returns the seek call status.
     */
    int seek(int direction, int mode);

    /**
     * @brief  This method is called for getting the current station details.
     * @return StationInfo: return the current station info.
     */
    StationInfo getCurrentStationInfo();

    /**
     * @brief  This method is called for getting the current station metadata.
     * @return MetaInfo: return the current station meta info.
     */
    MetaInfo getCurrentMetaData();

    /**
     * @brief  This method is called to step through the stations irrespective of the station
     *         can be played or no reception.
     * @param  direction : direction to which the seek wil be performed either next or previous
     * @param  mode : seek mode either through frequency  or PI.
     * @param  startFrequencyKhz : starting frequency from which step need to be start, if HMI screen
     *         not available  then frequency will set as RadioService.FREQUENCY_MODE_CURRENT
     * @param  stepSize : value of rotary for next/previous directions
     * @return int : returns the step call status.
     */
    int step(int direction, int mode, int startFrequencyKhz, int stepSize);

    /**
     * @brief  This method is called to tune a frequency.
     * @param  band : Radio band name.
     * @param  frequency : Frequency to which the station to be tuned.
     * @return int : Returns the tune call status.
     */
    int tuneFrequency(int band, int frequency);

    /**
     * @brief  This method is called to tune to a station.
     * @param  stationIdInfo : Instance of stationIdInfo for tuning.
     * @return int : Returns the tuneService call status.
     */
    int tuneService(StationIdInfo stationIdInfo);

    /**
     * @brief  This method is called request the station list scan.
     * @return int : Returns the requestScanStationList call status.
     */
    int requestScanStationList();

    /**
     * @brief  This method is called cancel the station list scan request.
     * @return int : Returns the cancelRequestScanStationList call status.
     */
    int cancelRequestScanStationList();

    /**
     * @brief  This method is called to tune to a preset.
     * @param  presetList : Preset list which need to be tuned.
     * @param  stationIdInfo : Object of StationIdInfo.
     * @return int : Returns the tunePreset call status.
     */
    int tunePreset(PresetList presetList, StationIdInfo stationIdInfo);

    /**
     * @brief  This method is called to fast seek through the band frequency range.
     * @param  direction : Direction to which the seek wil be performed either next or previous.
     * @param  mode : Scan mode either through frequency or PI.
     * @param  isDirectTune : Identify whether tune scan from direct tune or not.
     * @return int : Returns the scan call status.
     */
    int tuneScan(int direction, int mode, boolean isDirectTune);

    /**
     * @brief  This method is called to cancel the station fast seek.
     *         When this method is called fast seek will be cancelled and
     *         the station at the start of the fast seek will be tuned.
     * @return int : Returns the cancel scan status.
     */
    int cancelTuneScan();

    /**
     * @brief  This method is called to stop the station fast seek.
     *         When this method is called fast seek will be stopped and
     *         the last detected station will be tuned.
     * @return int : Returns the stop scan status.
     */
    int stopTuneScan();

    /**
     * @brief  This method is called to request the station list.
     * @param  band : Band name.
     * @param  index : Start index of the list item.
     * @param  size : Total list item count required.
     * @param  sortMode : sort mode of station list.
     */
    void requestGetStationList(int band, int index, int size, int sortMode);

    /**
     * @brief  This method is called to cancel the station seek. When this method is called
     *         seeking will be cancelled and the station at the start of the seek will be tuned.
     * @return int : returns the cancelSeek status.
     */
    int cancelSeek();

    /**
     * @brief  This method is called to stop the station seek. When this method is called
     *         seeking will be cancelled and the last detected station will be tuned.
     * @return int : returns the stopSeek status.
     */
    int stopSeek();

    /**
     * @brief  This method is called to get AM setting information.
     * @return AmSettingInfo : returns AM setting information.
     */
    AmSettingInfo getAmSettingInfo();

    /**
     * @brief  This method is called to get FM setting information.
     * @return FmSettingInfo : returns FM setting information.
     */
    FmSettingInfo getFmSettingInfo();

    /**
     * @brief  This method is to set alternative frequency type
     * @param  afType : Integer value representing alternative frequency type (ON/OFF)
     * @return int: Returns an integer value related to AF setting(ON/OFF)
     */
    int setAf(int afType);

    /**
     * @brief  Method used to get the service link type.
     * @return int: Returns the service link type(ON/OFF).
     */
    int getServiceFollowing();

    /**
     * @brief  Method used to set service following type.
     * @param  serviceFollowingType  : Integer value representing the service link type (ON/OFF).
     * @return int: Returns the service link type.
     */
    int setServiceFollowing(int serviceFollowingType);

    /**
     * @brief  Method used to set announcement type.
     * @param  types  : List of announcement setting info.
     * @return int: Returns the integer value representing the announcement type.
     */
    int setAnnouncementType(List<AnnouncementSettingInfo> types);

    /**
     * @brief  Method used to get the announcement type.
     * @return List: Returns the list of announcement setting info.
     */
    List<AnnouncementSettingInfo> getAnnouncementType();

    /**
     * @brief Request for cancel the current announcement.
     */
    void cancelCurrentAnnouncement();

    /**
     * @brief Request for cancel the selected announcement.
     * @param stationId : stationId information.
     * @param type : announcement type.
     */
    void cancelAnnouncement(StationIdInfo stationId, int type);

    /**
     * @brief Request for disable the current announcement.
     * @param type : announcement type.
     */
    void disableAnnouncement(int type);

    /**
     * @brief Request for play the selected announcement.
     * @param stationId : stationId information.
     * @param type : announcement type.
     */
    void tuneAnnouncement(StationIdInfo stationId, int type);

    /**
     * @brief  Method used to set phaseDiversityType.
     * @param  phaseDiversityType  : Integer value representing the phaseDiversityType type (ON/OFF/AUTO).
     * @return int: Returns the status.
     */
    int setPhaseDiversity(int phaseDiversityType);
}
