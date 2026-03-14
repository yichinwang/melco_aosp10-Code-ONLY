/**
 * @file      IRadioFrameworkInterface.java
 * @brief     This is the interface which contains all the interfaces which is available
 *            in Radio FrameWork for different radio features
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Neethu O M
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data.stub;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.TunerUseStatus;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AnnouncementSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DeviceReadData;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagAmSignalQuality;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagAntennaStatus;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagDabSignalQuality;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagFmSignalQuality;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagHistoricalData;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.EpgInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfoForDiag;

import java.util.List;

/**
 * @brief Interface of the Radio FrameWork for radio bands
 */
public interface IRadioFrameworkInterface {

    /**
     * @brief  This method is called to Radio Framework when the MelcoTuner is not needed to make
     *         hardware resources available to others.
     */
    void close();

    /**
     * @brief  This method is called to change the radio wave band.
     * @param  band : band name.
     * @return int : returns the status of set band.
     */
    int setBand(int band);

    /**
     * @brief  This method is called to tune a frequency.
     * @param  band radio band name.
     * @param  frequency : frequency to which the station to be tuned.
     * @param  muteType : mute type on/off.
     * @return int : returns the tune call status.
     */
    int tune(int band, int frequency, int muteType);

    /**
     * @brief  This method is called to tune a service id.
     * @param  stationIdInfo : stationIdInfo id for tuning.
     * @param  muteType : mute type on/off.
     * @return int : returns the tune call status.
     */
    int tune(StationIdInfo stationIdInfo, int muteType);

    /**
     * @brief  This method is called to tune a service id.
     * @param  serviceId : serviceId id for tuning.
     * @param  muteType : mute type on/off.
     * @return int : returns the tune call status.
     */
    int tune(RadioManager.ServiceId serviceId, int muteType);

    /**
     * @brief  This method is called to tune a program.
     * @param  selector : instance of MelcoProgramSelector.
     * @return int : returns the tune call status.
     */
    int tune(int selector);

    /**
     * @brief  This method is called to seek the next/prev available stations.
     * @param  direction : direction to which the seek wil be performed either next or previous.
     * @param  skipSubChannel : skip sub channels when the configuration currently selected.
     *         supports sub channel (e.g HD Radio). N/A otherwise.
     * @param  startFrequencyKhz : starting frequency for seeking.
     * @return int : returns the seek call status.
     */
    int seek(int direction, boolean skipSubChannel, int startFrequencyKhz);

    /**
     * @brief  This method is called to scan through the stations until the user stop the scanning.
     * @param  band : band name.
     * @param  tunerType : tuner type.
     * @return int : returns the scan call status.
     */
    int scan(int band, int tunerType);

    /**
     * @brief  This method is called to step through the stations irrespective of the station
     *         can be played or no reception.
     * @param  direction : direction to which the seek wil be performed either next or previous
     * @param  skipSubChannel : skip sub channels when the configuration currently selected
     *         supports sub channel (e.g HD Radio). N/A otherwise.
     * @param  startFrequencyKhz : starting frequency from which step need to be start
     * @param  stepSize : value of rotary for next/previous directions
     * @return int : returns the step call status.
     */
    int step(int direction, boolean skipSubChannel, int startFrequencyKhz, int stepSize);

    /**
     * @brief  This method is called to cancel the station seek and when this method is called
     *         seeking will be cancelled and the station at the start of the seek will be tuned.
     * @param  cancelType : Type of seek cancel, two types are:
     *         CANCEL_TYPE_CANCEL : station at the start of the seek will be tuned.
     *         CANCEL_TYPE_STOP : last detected station will be tuned.
     * @return int : returns the cancel seek status.
     */
    int cancelSeek(int cancelType);

    /**
     * @brief  This method is called to cancel the station scan and when this method is called
     *         scanning will be cancelled and the station tuned after scan cancel depends on the
     *         parameter passed.
     * @param  cancelType : Type of scan cancel, two types are:
     *         CANCEL_TYPE_CANCEL : station at the start of the scan will be tuned.
     *         CANCEL_TYPE_STO P: last detected station will be tuned.
     * @return int : returns the cancel seek status.
     */
    int cancelScan(int cancelType);

    /**
     * @brief  This method is called to get the station list.
     * @param  band : band name.
     * @param  sortMode : list sorting mode. Sorting can be based on frequency,pty code, service id
     *         and service name.
     * @param  orderMode : list sorting order,the order are ascending and descending.
     * @param  isSortOrderChanged : status of sort order change.
     * @return List : returns the program list.
     */
    List<StationInfo> getStationList(int band, int sortMode, int orderMode, boolean isSortOrderChanged);

    /**
     * @brief  Diag/EngineeringMode/DealerMode Start notification.
     * @param  diagMode : Mode type.
     * @return int : Returns status.
     */
    int startDiagEngineeringMode(int diagMode);

    /**
     * @brief  When endDiagEngineeringMode is called, a registered Callback is disabled.
     * @param  diagMode : Mode type.
     * @return int : Returns status.
     */
    int endDiagEngineeringMode(int diagMode);

    /**
     * @brief  Request to acquire Current Station.
     * @return StationInfoForDiag : Returns station information.
     */
    StationInfoForDiag requestGetCurrentStation();

    /**
     * @brief  Request to acquire AM signal Qualtiy.
     * @return List : Returns list of signal quality.
     */
    List<DiagAmSignalQuality> requestGetSignalQualityAm();

    /**
     * @brief  Request to acquire Antenna Status.
     * @return List : Returns list of antenna status.
     */
    List<DiagAntennaStatus> requestGetAntennaStatus();

    /**
     * @brief  Request to acquire FM signal Quality.
     * @return List : Returns list of signal quality.
     */
    List<DiagFmSignalQuality> requestGetSignalQualityFm();

    /**
     * @brief  Request to acquire DAB signal Quality.
     * @return List : Returns list of signal quality.
     */
    List<DiagDabSignalQuality> requestGetSignalQualityDab();

    /**
     * @brief  Alternative Frequency.HMI acquires Alternative Frequency setting.
     * @return int : Returns an integer value realted to AF setting(ON/OFF).
     */
    int getAf();

    /**
     * @brief  This method is to set alternative frequency type
     * @param  afType : Integer value representing alternative frequency type (ON/OFF)
     * @return int: Returns an integer value related to AF setting(ON/OFF)
     */
    int setAf(int afType);

    /**
     * @brief  Get Radio reception time.
     * @return int : Returns radio reception time or null.
     */
    List<DiagHistoricalData> requestGetRadioHistoricalData();

    /**
     * @brief  Frequency tuning request for Diag/Engineering mode.
     * @param  band : Wave band for tuning.
     * @param  tunerType : Tuner for tuning.
     * @param  frequency : frequency for tuning.
     * @return int : Returns status.
     */
    int requestTuneFrequency(int band, int tunerType, int frequency);

    /**
     * @brief  Step request for Diag/Engineering mode.
     * @param  band : Wave band.
     * @param  tunerType : Tuner for tuning.
     * @param  direction : Frequency for tuning.
     * @return int : Returns status.
     */
    int requestStep(int band, int tunerType, int direction);

    /**
     * @brief  Seek Request for Diag/Engineering mode.
     * @param  band : Wave band.
     * @param  tunerType : Tuner for tuning.
     * @param  direction : Seek direction.
     * @return int : Return status.
     */
    int requestSeek(int band, int tunerType, int direction);

    /**
     * @brief  Seek cancel for Diag/Engineering mode.
     * @return int : Returns result.
     */
    int requestCancelSeek();

    /**
     * @brief  Seek stop for Diag/Engineering mode.
     * @return int : Returns result.
     */
    int requestStopSeek();

    /**
     * @brief  Band Switching request for Diag/Engineering mode.
     * @param  band : Wave band.
     * @return int : Returns result.
     */
    int requestChangeBand(int band);

    /**
     * @brief  Request register Write of Tuner IC device for Diag/Engineering mode.
     * @param  length : Length of data to be written (maximum size 65535).
     * @param  writeData : Data to be written.
     * @return int : Returns result.
     */
    int requestWriteDevice(int length, String writeData);

    /**
     * @brief  Register Read request of Tuner IC device for Diag/Engineering mode.
     * @param  length : Length of data to be written (maximum size 65535).
     * @param  readAddress : Read Address.
     * @return DeviceReadData : Returns object of deviceReadData.
     */
    DeviceReadData requestReadDevice(int length, String readAddress);

    /**
     * @brief  Method used to get the service link type.
     * @return int: Returns the service link type.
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
     * @return List: Returns the list of announcement types.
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
     * @param  phaseDiversityType  : Integer value representing the phaseDiversityType  (ON/OFF/AUTO).
     * @return int: Returns the status.
     */
    int setPhaseDiversity(int phaseDiversityType);

    List<TunerUseStatus> getTunerUseState();

    /**
    * @brief This method is called to get the the Tuner status
    * @param  type : Vendor status type.
    * @return VendorStatus : Vendor status.
    */
    List<String> getVendorStatus(int type);

    /**
     * @brief  This method is called to get the current station EPG info
     * @return EpgInfo : EPG info
     */
    List<EpgInfo> getCurrentStationEpgList();
}

