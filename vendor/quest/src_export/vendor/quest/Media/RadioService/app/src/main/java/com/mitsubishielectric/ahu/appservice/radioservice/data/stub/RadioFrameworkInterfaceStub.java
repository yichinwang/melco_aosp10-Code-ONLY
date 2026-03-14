/**
 * @file      RadioFrameworkInterfaceStub.java
 * @brief     This is the stub class for Radio Tuner.
 *            This class is keeping to verify features using stub in future.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Neethu O M
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data.stub;

import android.util.Log;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AnnouncementSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DeviceReadData;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagAmSignalQuality;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagAntennaStatus;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagDabSignalQuality;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagFmSignalQuality;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagHistoricalData;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.EpgInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfoForDiag;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * @brief Stub implementation class for Radio Framework.
 */
public class RadioFrameworkInterfaceStub implements IRadioFrameworkInterface {


    /**
     * Member variable for keeping the instance of String Gothic.
     */
    private static final String CONSTANT_GOTHIC = "Gothic";

    /**
     * Member variable for keeping the instance of RadioFrameworkInterfaceStub.
     */
    private static RadioFrameworkInterfaceStub sRadioFrameWorkInstance;

    /**
     * Member variable for keeping the instance of IRadioFrameworkListener.
     */
    private IRadioFrameworkListener mRadioFrameworkListener;

    /**
     * Member variable for keeping the current radio band.
     */
    private int mRadioBand;

    /**
     * Member variable for keeping the instance of array list for keeping station details.
     */
    private final ArrayList<StationInfo> mStationList = new ArrayList<>();

    /**
     * @brief  This method is called to get the RadioFrameworkInterfaceStub instance.
     * @return RadioFrameworkInterfaceStub : returns the RadioFrameworkInterfaceStub instance.
     */
    public static synchronized RadioFrameworkInterfaceStub getInstance() {
        TraceLog.entryLog();
        if (sRadioFrameWorkInstance == null) {
            synchronized (RadioFrameworkInterfaceStub.class) {
                if (sRadioFrameWorkInstance == null) {
                    sRadioFrameWorkInstance = new RadioFrameworkInterfaceStub();
                }
            }
        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG, "RadioFrameworkInterfaceStub instance is not null");
        }
        TraceLog.exitLog();
        return sRadioFrameWorkInstance;
    }

    /**
     * @brief  This method is called to Radio Framework when the MelcoTuner is not needed to make
     *         hardware resources available to others.
     */
    @Override
    public void close() {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called to change the radio wave band.
     * @param  band : band name.
     * @return int : returns the status of set band.
     */
    @Override
    public int setBand(int band) {
        TraceLog.entryLog();
        mRadioBand = band;
        TraceLog.exitLog();
        return mRadioBand;
    }

    /**
     * @brief  This method is called to tune a frequency
     * @param  band : radio band name
     * @param  frequency : frequency to which the station to be tuned
     * @param  muteType : mute type on/off
     * @return int : returns the tune call status
     */
    @Override
    public int tune(int band, int frequency, int muteType) {
        TraceLog.entryLog();
        StationInfo stationInfo;
        MetaInfo metaInfo;
        if (band == RadioConstants.Band.BAND_FM) {
            stationInfo = new StationInfo();
            stationInfo.setBandMode(mRadioBand);
            stationInfo.setFrequency(frequency);
            stationInfo.setStationName("Entertainment");
            stationInfo.setStationShortName("FM Station Name");
            stationInfo.setGenreName("Flamenco");
            metaInfo = new MetaInfo("Title1", "Artist1", "Album1",
                    "Composer1", "Conductor1", "Band1", "Comment1",
                    "Composition1", "Movement1", "RadioText1", "Genre");

        } else {

            stationInfo = new StationInfo();
            stationInfo.setBandMode(mRadioBand);
            stationInfo.setFrequency(frequency);
            stationInfo.setStationName("News");
            stationInfo.setStationShortName("AM Station Name");
            stationInfo.setGenreName(CONSTANT_GOTHIC);
            metaInfo = new MetaInfo("Title2", "Artist2", "Album2",
                    "Composer2", "Conductor2", "Band2", "Comment2",
                    "Composition2", "Movement2", "RadioText2", "Genre");
        }
        TraceLog.exitLog();
        mRadioFrameworkListener.onCurrentProgramInfoChanged(stationInfo);
        mRadioFrameworkListener.onMetadataChanged(metaInfo);
        return RadioConstants.TunerResult.TUNER_RESULT_SUCCESS;
    }

    /**
     * @brief  This method is called to tune a service id.
     * @param  stationIdInfo : serviceId id for tuning.
     * @param  muteType : mute type on/off.
     * @return int : returns the tune call status.
     */
    @Override
    public int tune(StationIdInfo stationIdInfo, int muteType) {
        return 0;
    }

    /**
     * @brief  This method is called to tune a service id.
     * @param  serviceId : serviceId id for tuning.
     * @param  muteType : mute type on/off.
     * @return int : returns the tune call status.
     */
    @Override
    public int tune(RadioManager.ServiceId serviceId, int muteType) {
        return 0;
    }

    /**
     * @brief  This method is called to tune a service id.
     * @param  serviceId : service id for tuning.
     * @param  muteType : mute type on/off.
     * @return int : returns the tune call status.
     */
    public int tune(int serviceId, int muteType) {
        TraceLog.entryLog();
        StationInfo stationInfo;
        MetaInfo metaInfo;
        if (mRadioBand == RadioConstants.Band.BAND_FM) {
            stationInfo = new StationInfo();
            stationInfo.setBandMode(mRadioBand);
            stationInfo.setFrequency(serviceId);
            stationInfo.setStationName("Entertainment");
            stationInfo.setStationShortName("FM Station Name");
            stationInfo.setGenreName("Flamenco");
            metaInfo = new MetaInfo("Title1", "Artist1", "Album1",
                    "Composer1", "Conductor1", "Band1", "Comment1",
                    "Composition1", "Movement1", "RadioText1", "Genre");
        } else {
            stationInfo = new StationInfo();
            stationInfo.setBandMode(mRadioBand);
            stationInfo.setFrequency(serviceId);
            stationInfo.setStationName("News");
            stationInfo.setStationShortName("AM Station Name");
            stationInfo.setGenreName(CONSTANT_GOTHIC);
            metaInfo = new MetaInfo("Title2", "Artist2", "Album2",
                    "Composer2", "Conductor2", "Band2", "Comment2",
                    "Composition2", "Movement2", "RadioText2", "Genre");
        }
        TraceLog.exitLog();
        mRadioFrameworkListener.onCurrentProgramInfoChanged(stationInfo);
        mRadioFrameworkListener.onMetadataChanged(metaInfo);
        return RadioConstants.TunerResult.TUNER_RESULT_SUCCESS;
    }

    /**
     * @brief  This method is called to tune a program.
     * @param  selector : instance of MelcoProgramSelector.
     * @return int : returns the tune call status.
     */
    @Override
    public int tune(int selector) {
        return 0;
    }

    /**
     * @brief  This method is called to seek the next/prev available stations.
     * @param  direction : direction to which the seek wil be performed either next or previous.
     * @param  skipSubChannel : skip sub channels when the configuration currently selected
     *         supports sub channel (e.g HD Radio). N/A otherwise.
     * @param  startFrequencyKhz : starting frequency for seeking.
     * @return int : returns the seek call status.
     */
    @Override
    public int seek(int direction, boolean skipSubChannel, int startFrequencyKhz) {
        return 0;
    }

    /**
     * @brief  This method is called to scan through the stations until the user stop the scanning.
     * @param  band : radio band.
     * @param  tunerType : tuner scan type.
     * @return int : returns the scan call status.
     */
    @Override
    public int scan(int band, int tunerType) {
        mRadioFrameworkListener.onScanProgress(RadioConstants.SCAN_PROGRESS);
        return RadioConstants.TunerResult.TUNER_RESULT_SUCCESS;
    }

    /**
     * @brief This method is called to step through the stations irrespective of the station
     *         can be played or no reception
     * @param  direction : direction to which the seek wil be performed either next or previous
     * @param  skipSubChannel : skip sub channels when the configuration currently selected
     *                         supports sub channel (e.g HD Radio). N/A otherwise
     * @param  startFrequencyKhz : starting frequency for skipping
     * @param  stepSize : value of rotary for next/previous directions
     * @return int : returns the step call status
     */
    @Override
    public int step(int direction, boolean skipSubChannel, int startFrequencyKhz, int stepSize) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, RadioConstants.TAG, "direction: " + direction + " skipSubChannel: "
                + skipSubChannel + " startFrequencyKhz: " + startFrequencyKhz + " stepSize :" + stepSize);
        return  RadioConstants.TunerResult.TUNER_RESULT_SUCCESS;
    }

    /**
     * @brief  This method is called to cancel the station seek. When this method is called
     *         seeking will be cancelled and the station at the start of the seek will be tuned.
     * @param  cancelType : Type of seek cancel, two types are:
     *                     CANCEL_TYPE_CANCEL: station at the start of the seek will be tuned
     *                     CANCEL_TYPE_STOP: last detected station will be tuned.
     * @return int : returns the cancel seek status.
     */
    @Override
    public int cancelSeek(int cancelType) {
        return 0;
    }

    /**
     * @brief  This method is called to cancel the station scan and when this method is called
     *         scanning will be cancelled and the station tuned after scan cancel depends on the
     *         parameter passed.
     * @param  cancelType : Type of scan cancel, two types are:
     *         CANCEL_TYPE_CANCEL: station at the start of the scan will be tuned.
     *         CANCEL_TYPE_STOP: last detected station will be tuned.
     * @return int : returns the cancel scan status.
     */
    @Override
    public int cancelScan(int cancelType) {
        mRadioFrameworkListener.onError(RadioConstants.TunerResult.TUNER_RESULT_FAILED);
        return RadioConstants.TunerResult.TUNER_RESULT_SUCCESS;
    }

    /**
     * @brief  This method is called to get the station list
     * @param  band : band name
     * @param  sortMode : list sorting mode. sorting can be based on frequency,pty code, service id
     *         and service name
     * @param  orderMode : list sorting order,the order are ascending and descending
     * @param  isSortOrderChanged : status of sort order change.
     * @return List : returns the program list
     */
    @Override
    public List getStationList(int band, int sortMode, int orderMode, boolean isSortOrderChanged) {
        TraceLog.entryLog();
        mRadioFrameworkListener.onStationListUpdated();

        if (!mStationList.isEmpty()) {
            mStationList.clear();
        }
        if (band == RadioConstants.Band.BAND_AM) {

            StationInfo stationInfo = new StationInfo();
            stationInfo.setBandMode(RadioConstants.Band.BAND_AM);
            stationInfo.setFrequency(530);
            stationInfo.setStationName("News");
            stationInfo.setStationShortName("All India Radio");
            stationInfo.setGenreName(CONSTANT_GOTHIC);
            stationInfo.setSignalStrength(25);
            mStationList.add(stationInfo);

            StationInfo stationInfo1 = new StationInfo();
            stationInfo1.setBandMode(RadioConstants.Band.BAND_AM);
            stationInfo1.setFrequency(710);
            stationInfo1.setStationName("Weather");
            stationInfo1.setStationShortName("Raaga");
            stationInfo1.setGenreName("Ambient");
            stationInfo1.setSignalStrength(25);
            mStationList.add(stationInfo1);

            StationInfo stationInfo2 = new StationInfo();
            stationInfo2.setBandMode(RadioConstants.Band.BAND_AM);
            stationInfo2.setFrequency(920);
            stationInfo2.setStationName("Politics");
            stationInfo2.setStationShortName("LandScape");
            stationInfo2.setGenreName("Big Band");
            stationInfo2.setSignalStrength(25);
            mStationList.add(stationInfo2);

            StationInfo stationInfo3 = new StationInfo();
            stationInfo3.setBandMode(RadioConstants.Band.BAND_AM);
            stationInfo3.setFrequency(1300);
            stationInfo3.setStationName("History");
            stationInfo3.setStationShortName("Detroit");
            stationInfo3.setGenreName("BCaribbean");
            stationInfo3.setSignalStrength(25);
            mStationList.add(stationInfo3);

            StationInfo stationInfo4 = new StationInfo();
            stationInfo4.setBandMode(RadioConstants.Band.BAND_AM);
            stationInfo4.setFrequency(1710);
            stationInfo4.setStationName("Music");
            stationInfo4.setStationShortName("Wonderlaa");
            stationInfo4.setGenreName("Blues");
            stationInfo4.setSignalStrength(25);
            mStationList.add(stationInfo4);

        } else {

            StationInfo stationInfo = new StationInfo();
            stationInfo.setBandMode(RadioConstants.Band.BAND_FM);
            stationInfo.setFrequency(87900);
            stationInfo.setStationName("News");
            stationInfo.setStationShortName("Radio Mango");
            stationInfo.setGenreName("Western Swing");
            stationInfo.setSignalStrength(25);
            mStationList.add(stationInfo);

            StationInfo stationInfo4 = new StationInfo();
            stationInfo4.setBandMode(RadioConstants.Band.BAND_FM);
            stationInfo4.setFrequency(92700);
            stationInfo4.setStationName("News");
            stationInfo4.setStationShortName("Wave");
            stationInfo4.setGenreName("Fusion");
            stationInfo4.setSignalStrength(25);
            mStationList.add(stationInfo4);

            StationInfo stationInfo3 = new StationInfo();
            stationInfo3.setBandMode(RadioConstants.Band.BAND_FM);
            stationInfo3.setFrequency(93500);
            stationInfo3.setStationName("Weather");
            stationInfo3.setStationShortName("RED FM");
            stationInfo3.setGenreName("Synthpop");
            stationInfo3.setSignalStrength(25);
            mStationList.add(stationInfo3);

            StationInfo stationInfo2 = new StationInfo();
            stationInfo2.setBandMode(RadioConstants.Band.BAND_FM);
            stationInfo2.setFrequency(93500);
            stationInfo2.setStationName("Politics");
            stationInfo2.setStationShortName("CLUB FM");
            stationInfo2.setGenreName("Breakbeat");
            stationInfo2.setSignalStrength(25);
            mStationList.add(stationInfo2);

            StationInfo stationInfo1 = new StationInfo();
            stationInfo1.setBandMode(RadioConstants.Band.BAND_FM);
            stationInfo1.setFrequency(107900);
            stationInfo1.setStationName("News");
            stationInfo1.setStationShortName("Ananthapuri FM");
            stationInfo1.setGenreName("Electronica");
            stationInfo1.setSignalStrength(25);
            mStationList.add(stationInfo1);
        }
        mRadioFrameworkListener.onStationListUpdatedItem(mStationList);
        TraceLog.exitLog();
        return Collections.emptyList();
    }

    /**
     * @brief  Diag/EngineeringMode/DealerMode Start notification.
     * @param  diagMode : diag mode.
     * @return int : returns status.
     */
    @Override
    public int startDiagEngineeringMode(int diagMode) {
        return 0;
    }

    /**
     * @brief  When endDiagEngineeringMode is called, a registered Callback is disabled.
     * @param  diagMode : Mode type.
     * @return int : returns status.
     */
    @Override
    public int endDiagEngineeringMode(int diagMode) {
        return 0;
    }

    /**
     * @brief  Request to acquire Current Station. After receiving the request, a value acquired
     *         by IRadioServiceDiagCallback.onCurrentStation is notified.
     * @return StationInfoForDiag : returns stations info.
     */
    @Override
    public StationInfoForDiag requestGetCurrentStation() {
        return null;
    }

    /**
     * @brief  Request to acquire AM signal Qualtiy. After receiving a request, the value acquired
     *         by IRadioServiceDiagCallback.onSignalQualityAm is notified.
     * @return List : returns list of signal quality.
     */
    @Override
    public List<DiagAmSignalQuality> requestGetSignalQualityAm() {
        return Collections.emptyList();
    }

    /**
     * @brief  Request to acquire Antenna Status.After receiving the request, the value acquired
     *         by IRadioServiceDiagCallback.onAntennaStatus is notified.
     * @return List : returns list of antenna status.
     */
    @Override
    public List<DiagAntennaStatus> requestGetAntennaStatus() {
        return Collections.emptyList();
    }

    /**
     * @brief  Request to acquire FM signal Quality. After receiving a request, the value acquired
     *         by IRadioServiceDiagCallback.onSignalQualityFm is notified.
     * @return List : returns list of signal quality.
     */
    @Override
    public List<DiagFmSignalQuality> requestGetSignalQualityFm() {
        return Collections.emptyList();
    }

    /**
     * @brief  Request to acquire DAB signal Quality. After receiving a request, the value acquired
     *         by IRadioServiceDiagCallback.onSignalQualityDab is notified.
     * @return List : returns list of signal quality.
     */
    @Override
    public List<DiagDabSignalQuality> requestGetSignalQualityDab() {
        return Collections.emptyList();
    }

    /**
     * @brief  Alternative Frequency.HMI acquires Alternative Frequency setting.
     * @return int : Returns an integer value realted to AF setting(ON/OFF).
     */
    @Override
    public int getAf() {
        return 0;
    }

    /**
     * @brief  This method is to set alternative frequency type
     * @param  afType : Integer value representing alternative frequency type (ON/OFF)
     * @return int: Returns an integer value related to AF setting(ON/OFF)
     */
    @Override
    public int setAf(int afType) {
        return 0;
    }

    /**
     * @brief  Get Radio reception time.
     * @return int : Returns radio reception time or null.
     */
    @Override
    public List<DiagHistoricalData> requestGetRadioHistoricalData() {
        return Collections.emptyList();
    }

    /**
     * @brief  Frequency tuning request for Diag/Engineering mode.
     * @param  band : Wave band for tuning.
     * @param  tunerType : Tuner for tuning.
     * @param  frequency : frequency for tuning.
     * @return int : Returns status.
     */
    @Override
    public int requestTuneFrequency(int band, int tunerType, int frequency) {
        return 0;
    }

    /**
     * @brief  Step request for Diag/Engineering mode.
     * @param  band : Wave band.
     * @param  tunerType : Tuner for tuning.
     * @param  direction : Frequency for tuning.
     * @return int : Returns status.
     */
    @Override
    public int requestStep(int band, int tunerType, int direction) {
        return 0;
    }

    /**
     * @brief  Seek Request for Diag/Engineering mode.
     * @param  band : Wave band.
     * @param  tunerType : Tuner for tuning.
     * @param  direction : Seek direction.
     * @return int : Return status.
     */
    @Override
    public int requestSeek(int band, int tunerType, int direction) {
        return 0;
    }

    /**
     * @brief  Seek cancel for Diag/Engineering mode.
     * @return int : Returns result.
     */
    @Override
    public int requestCancelSeek() {
        return 0;
    }

    /**
     * @brief  Seek stop for Diag/Engineering mode.
     * @return int : Returns result.
     */
    @Override
    public int requestStopSeek() {
        return 0;
    }

    /**
     * @brief  Band Switching request for Diag/Engineering mode.
     * @param  band : Wave band.
     * @return int : Returns result.
     */
    @Override
    public int requestChangeBand(int band) {
        return 0;
    }

    /**
     * @brief  Request register Write of Tuner IC device for Diag/Engineering mode.
     * @param  length : Length of data to be written (maximum size 65535).
     * @param  writeData : Data to be written.
     * @return int :Returns result.
     */
    @Override
    public int requestWriteDevice(int length, String writeData) {
        return 0;
    }

    /**
     * @brief  Register Read request of Tuner IC device for Diag/Engineering mode.
     * @param  length : Length of data to be written (maximum size 65535).
     * @param  readAddress : Read Address.
     * @return DeviceReadData : Returns object of deviceReadData.
     */
    @Override
    public DeviceReadData requestReadDevice(int length, String readAddress) {
        return null;
    }

    /**
     * @brief Method used to get the service link type.
     * @return int: Returns the service link type(ON/OFF).
     */
    @Override
    public int getServiceFollowing() {
        return 0;
    }

    /**
     * @brief  Method used to set service following type.
     * @param  serviceFollowingType  : Integer value representing the service link type (ON/OFF).
     * @return int: Returns the service link type.
     */
    @Override
    public int setServiceFollowing(int serviceFollowingType) {
        return 0;
    }

    /**
     * @brief  Method used to set announcement type.
     * @param  types  : List of announcement setting info.
     * @return int: Returns the integer value representing the announcement type.
     */
    @Override
    public int setAnnouncementType(List<AnnouncementSettingInfo> types) {
        return 0;
    }

    /**
     * @brief  Method used to get the list announcement setting info .
     * @return List: Returns the list of announcement setting information.
     */
    @Override
    public List<AnnouncementSettingInfo> getAnnouncementType() {
        return Collections.emptyList();
    }

    /**
     * @brief This method used for cancel the current announcement.
     */
    @Override
    public void cancelCurrentAnnouncement() {
        // Add code for cancel the current announcement
    }

    /**
     * @brief This method used for cancel the selected announcement.
     * @param stationId : stationId information.
     * @param type : announcement type.
     */
    @Override
    public void cancelAnnouncement(StationIdInfo stationId, int type) {
        // Add code for Cancel the Announcement
    }

    /**
     * @brief This method used for disable the announcement.
     * @param type : announcement type.
     */
    @Override
    public void disableAnnouncement(int type) {
       //Add code to disable the announcement.
    }

    /**
     * @brief This method used for play the selected announcement.
     * @param stationId : stationId information.
     * @param type : announcement type.
     */
    @Override
    public void tuneAnnouncement(StationIdInfo stationId, int type) {
        //Add code to tuneAnnouncement the announcement.
    }

    /**
     * @brief This method used for set phaseDiversityType.
     * @param phaseDiversityType : phaseDiversityType information.
     * @return  status : status
     */
    @Override
    public int setPhaseDiversity(int phaseDiversityType) {
        return 0;
    }

    @Override
    public List<RadioManager.TunerUseStatus> getTunerUseState() {
        return Collections.emptyList();
    }

    @Override
    public List<String> getVendorStatus(int type) {
        return Collections.emptyList();
    }

    @Override
    public List<EpgInfo> getCurrentStationEpgList() {
        return Collections.emptyList();
    }
}

