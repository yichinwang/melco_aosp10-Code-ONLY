/**
 * @file      RadioBandManager.java
 * @brief     This class is for Radio RadioBandManager which is implement all the interfaces available
 *            in Radio Framework for different radio features.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sridharan N
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data.radiobandmanager;

import android.util.Log;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioCommon;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.ISourceBase;
import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceDabLogIds;
import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceLogIds;
import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.stub.RadioFrameworkInterface;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.DabManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.IpcRadioServiceManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioAudioManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioCommonInfo;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioObjectConverter;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.SourceNotifications;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AmSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AnnouncementSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DabSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.FmSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetList;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;


/**
 * @brief This is Radio AM/FM band class which interact with Radio Framework for AM/FM functions.
 */
public class RadioBandManager implements ISourceBase {

    /**
     * Static variable for keeping the instance of RadioBandManager.
     */
    private static RadioBandManager sRadioBandManager;

    /**
     * Constant for logging variable of mFastSeekProgress .
     */
    private static final String LOG_CONSTANT_FAST_SEEK_PROGRESS = "mFastSeekProgress";

    /**
     * Constant for logging variable of direction .
     */
    private static final String LOG_CONSTANT_DIRECTION = "direction: ";


    /**
     * Member variable for keeping the instance of SourceNotifications.
     */
    private SourceNotifications mSourceNotifications;

    /**
     * Member variable for keeping the station info details.
     */
    private StationInfo mStationInfo;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Member variable for keeping the instance of RadioFrameworkInterface.
     */
    private RadioFrameworkInterface mRadioFrameWorkInterface;

    /**
     * Member for keeping the instances of the ScheduledFuture for fast seek.
     */
    private ScheduledFuture<?> mScheduledFuture;

    /**
     * Member for keeping the frequency traversal times.
     */
    private int mBandTraversalTimes;

    /**
     * Member for keeping the seek direction.
     */
    private int mSeekDirection;

    /**
     * Member for keeping the fast seek frequency.
     */
    private int mFastSeekFrequency;

    /**
     * Member for keeping the tuned frequency.
     */
    private int mTunedFrequency;

    /**
     * Member for keeping the fast seek progressing status.
     */
    private boolean mFastSeekProgress;

    /**
     * Member for keeping the fast seek operation cancel.
     */
    private boolean mFastSeekCanceled;

    /**
     * Member for keeping the scheduledExecutorService for fastseek.
     */
    private ScheduledExecutorService mScheduledExecutorService;

    /**
     * Member for keeping the region.
     */
    private int mRegion;

    /**
     * Member variable for keeping the station details.
     */
    private List<StationInfo> mStationInfoList;

    /**
     * Member variable for keeping the status whether tune scan from direct tune or not.
     */
    private boolean mIsDirectTune = false;

    /**
     * @brief This is the default constructor for RadioBandManager.
     */
    private RadioBandManager() {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID);
        mRadioFrameWorkInterface = RadioFrameworkInterface.getInstance();
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to return object for this singleton class.
     * @return RadioBandManager : single instance of RadioBandManager.
     */
    public static synchronized RadioBandManager getInstance() {
        TraceLog.entryLog();
        if (sRadioBandManager == null) {
            synchronized (RadioBandManager.class) {
                if (sRadioBandManager == null) {
                    sRadioBandManager = new RadioBandManager();
                }
            }
        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG, "RadioBandManager instance is not null");
        }
        TraceLog.exitLog();
        return sRadioBandManager;
    }

    /**
     * @brief This method is called for switching the radio band.
     * @param band : radio band mode need to switch.
     */
    @Override
    public void changeWaveBand(int band) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceLogIds.RADIO_MANAGER_CHANGE_WAVE_BAND, band);
        TraceLog.log(Log.INFO, RadioConstants.TAG, "band : " + band);
        if (!RadioAudioManager.getRadioAudioManagerInstance().isAnnouncementOngoing()) {
            // Setting announcement status as false
            RadioCommonInfo.getInstance().setAnnouncementStatus(false);
        } else {
            mLogUtility.info(RadioServiceLogIds.ANNOUNCEMENT_ONGOING_BAND_CHANGE);
            TraceLog.log(Log.INFO, RadioConstants.TAG, "Announcement ongoing during band change");
        }
        if (RadioCommonInfo.getInstance().getFastSeekProgress()) {
            cancelTuneScan();
        } else if (RadioCommonInfo.getInstance().getSeekProgress()) {
            cancelSeek();
        } else {
            mLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG, "Seek not performed");
        }
        mRadioFrameWorkInterface.setBand(band);
        TraceLog.log(Log.INFO, RadioConstants.TAG, LOG_CONSTANT_FAST_SEEK_PROGRESS + mFastSeekProgress);
        if (mFastSeekProgress) {
            killTimer();
        }
        boolean radioActive;
        if (band == RadioConstants.Band.BAND_FM || band == RadioConstants.Band.BAND_AM) {
            radioActive = true;
        } else {
            radioActive = false;
            TraceLog.log(Log.INFO, RadioConstants.TAG, "radioActive is set to false");
        }
        mSourceNotifications.onRadioActiveChanged(radioActive);
        updateStationList(band);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the station list in radio service during band change.
     * @param band : Current active band.
     */
    private void updateStationList(int band) {
        TraceLog.entryLog();
        if ((band == RadioConstants.Band.BAND_FM) && (RadioServiceManager.getRadioServiceManagerInstance()
                .getFm2Presence() == RadioConstants.fm2Proxy.FM2_PROXY_PRESENT)) {
            int sortMode = RadioCommon.SORT_MODE_FREQUENCY;
            int region = RadioCommonInfo.getInstance()
                    .getRegionFromProxiCountryCode();
            if (region == RadioConstants.Region.REGION_VENDOR_EUROPE
                    || region == RadioConstants.Region.REGION_VENDOR_AUSTRALIA
                    || ((region == RadioConstants.Region.REGION_VENDOR_ROW)
                    && (mRadioFrameWorkInterface.getDabPresence() == RadioConstants.ONE_VALUE))) {
                sortMode = RadioCommon.SORT_MODE_SERVICENAME;
            }
            //getStationList call will fetch list from framework and update the radio service list.
            mRadioFrameWorkInterface.getStationList(band, sortMode,
                    RadioConstants.SORT_ORDER.SORT_ORDER_ASCENDING, false);
        } else if (band == RadioConstants.Band.BAND_DAB) {
            boolean combineStatus = mRadioFrameWorkInterface.isCombine(band);
            mLogUtility.info(RadioServiceDabLogIds.FETCH_LIST_SOURCE_CHANGE, combineStatus);
            List<RadioManager.ProgramInfo> dabStationList =
                    mRadioFrameWorkInterface.getStationListFromFramework(band, RadioCommon.SORT_MODE_SERVICENAME,
                            RadioConstants.SORT_ORDER.SORT_ORDER_ASCENDING, combineStatus);
            //update the list in service.
            DabManager.getInstance().setStationList(dabStationList);
        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG, "Not FM2 tuner or Dab tuner");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called to get the radio wave band
     * @return int : band ID.
     */
    @Override
    public int getCurrentBand() {
        return RadioCommonInfo.getInstance().getSourceType();
    }

    /**
     * @brief  This method is called to seek the next/prev available stations.
     * @param  direction : direction to which the seek wil be performed either next or previous.
     * @param  mode : seek mode normal or PiCode.
     * @return int : returns the seek call status.
     */
    @Override
    public int seek(int direction, int mode) {
        TraceLog.entryLog();
        int result = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        if (RadioCommonInfo.getInstance().getSeekProgress()) {
            cancelSeek();
        } else {
            StationInfo stationInfo = RadioCommonInfo.getInstance().getCurrentStationInfo();
            if (stationInfo != null) {
                int startFrequency = RadioConstants.ZERO_VALUE;
                if (stationInfo.isDabLink()) {
                    RadioManager.ProgramInfo programInfo = RadioFrameworkInterface
                            .getInstance().getLinkProgramInformation();
                    if (programInfo != null) {
                        startFrequency = programInfo.getFrequency();
                        TraceLog.log(Log.INFO, RadioConstants.TAG, LOG_CONSTANT_DIRECTION + startFrequency
                                + " SOURCE " + stationInfo.getBandMode());
                    } else {
                        mLogUtility.info(RadioServiceLogIds.SEEK_DURING_ANNOUNCEMENT,
                                RadioConstants.ZERO_VALUE);
                    }
                } else {
                    startFrequency = stationInfo.getFrequency();
                    TraceLog.log(Log.INFO, RadioConstants.TAG, LOG_CONSTANT_DIRECTION + startFrequency
                            + " SOURCE " + stationInfo.getBandMode());
                }
                mLogUtility.info(RadioServiceLogIds.SEEK_FREQUENCY_DURING_ANNOUNCEMENT,
                        startFrequency);
                mLogUtility.info(RadioServiceLogIds.RADIO_BAND_MANAGER_SEEK, new Integer[]{direction, mode});
                TraceLog.log(Log.INFO, RadioConstants.TAG, LOG_CONSTANT_DIRECTION + direction + " mode: " + mode
                        + " startFrequency: " + startFrequency);
                TraceLog.log(Log.INFO, RadioConstants.TAG, LOG_CONSTANT_FAST_SEEK_PROGRESS + mFastSeekProgress);
                TraceLog.log(Log.INFO, RadioConstants.TAG, "mFastSeekCanceled" + mFastSeekCanceled);
                if (mFastSeekProgress) {
                    // update tuned station details when the fast seek ends
                    updateTunedStationInfo();
                } else {
                    if (RadioCommonInfo.getInstance().getAnnouncementStatus()) {
                        TraceLog.log(Log.INFO, RadioConstants.TAG, "seek during Announcement ongoing sourceType: "
                                + RadioCommonInfo.getInstance().getSourceType());
                        mLogUtility.info(RadioServiceLogIds.SEEK_DURING_ANNOUNCEMENT,
                                RadioCommonInfo.getInstance().getSourceType());
                        RadioServiceManager.getRadioServiceManagerInstance()
                                .announcementBandChange(RadioCommonInfo.getInstance().getSourceType());
                        RadioCommonInfo.getInstance().setActionDuringAnnouncement(RadioConstants.INTERFACE_ID.SEEK);
                        RadioCommonInfo.getInstance().setActionParamsDuringAnnouncement(new int[]{direction, mode});
                    } else {
                        RadioCommonInfo.getInstance().setSeekProgress(true);
                        // Disable volume
                        RadioAudioManager.getRadioAudioManagerInstance().disableVolumeChange();
                        mRadioFrameWorkInterface.seek(direction, false, startFrequency);
                    }
                }
                // For passing information to IPC
                IpcRadioServiceManager.getInstance().notifyAudioStatustoIpc();
                result = RadioConstants.TunerResult.TUNER_RESULT_SUCCESS;
            }
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief  This method is called for getting the current station details.
     * @return StationInfo : return the current station info.
     */
    @Override
    public StationInfo getCurrentStationInfo() {
        return RadioCommonInfo.getInstance().getCurrentStationInfo();
    }

    /**
     * @brief  This method is called for getting the current station metadata details.
     * @return MetaInfo : return the current station metadata.
     */
    @Override
    public MetaInfo getCurrentMetaData() {
        return RadioCommonInfo.getInstance().getCurrentMetaData();
    }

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
    @Override
    public int step(int direction, int mode, int startFrequencyKhz, int stepSize) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceLogIds.RADIO_BAND_MANAGER_STEP,
                new Integer[]{direction, mode, startFrequencyKhz, stepSize});
        TraceLog.log(Log.INFO, RadioConstants.TAG, LOG_CONSTANT_DIRECTION + direction + " mode: "
                + mode + " startFrequencyKhz: " + startFrequencyKhz + " stepSize :" + stepSize);
        TraceLog.log(Log.INFO, RadioConstants.TAG, LOG_CONSTANT_FAST_SEEK_PROGRESS + mFastSeekProgress);
        if (mFastSeekProgress) {
            // Enable volume
            RadioAudioManager.getRadioAudioManagerInstance().enableVolumeChange();
            // kill the timer
            killTimer();
            // reset the values
            mBandTraversalTimes = RadioConstants.DEFAULT_VALUE;
            mFastSeekProgress = false;
        }
        int result = RadioConstants.INVALID_VALUE;
        if (RadioCommonInfo.getInstance().getAnnouncementStatus()) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, "step during Announcement ongoing sourceType: "
                    + RadioCommonInfo.getInstance().getSourceType());
            mLogUtility.info(RadioServiceLogIds.STEP_DURING_ANNOUNCEMENT,
                    RadioCommonInfo.getInstance().getSourceType());
            RadioServiceManager.getRadioServiceManagerInstance()
                    .announcementBandChange(RadioCommonInfo.getInstance().getSourceType());
            RadioCommonInfo.getInstance().setActionDuringAnnouncement(RadioConstants.INTERFACE_ID.STEP);
            RadioCommonInfo.getInstance()
                    .setActionParamsDuringAnnouncement(new int[]{direction, mode, startFrequencyKhz, stepSize});
        } else {
            result = mRadioFrameWorkInterface.step(direction, false, startFrequencyKhz,
                    stepSize);
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief  This method is called to tune a frequency.
     * @param  band : radio band name.
     * @param  frequency : frequency to which the station to be tuned.
     * @return int : returns the tune call status.
     */
    @Override
    public int tuneFrequency(int band, int frequency) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceLogIds.RADIO_BAND_MANAGER_TUNE_FREQUENCY,
                new Integer[]{band, frequency});
        TraceLog.log(Log.INFO, RadioConstants.TAG, "band: " + band + " frequency: "
                + frequency);
        TraceLog.log(Log.INFO, RadioConstants.TAG, LOG_CONSTANT_FAST_SEEK_PROGRESS + mFastSeekProgress);
        if (mFastSeekProgress) {
            // Enable volume
            RadioAudioManager.getRadioAudioManagerInstance().enableVolumeChange();
            killTimer();
            // reset the values
            mBandTraversalTimes = RadioConstants.DEFAULT_VALUE;
            mFastSeekProgress = false;
        }
        TraceLog.exitLog();
        return mRadioFrameWorkInterface.tune(band, frequency,
                RadioConstants.MuteType.MUTE_TYPE_AUDIO_MUTE_OFF);
    }

    /**
     * @brief  This method is called to tune to a station.
     * @param  stationIdInfo : Instance of StationIdInfo for tuning.
     * @return int : Returns the tuneService call status.
     */
    @Override
    public int tuneService(StationIdInfo stationIdInfo) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceLogIds.RADIO_BAND_MANAGER_TUNE_SERVICE, stationIdInfo.getBand());
        TraceLog.log(Log.INFO, RadioConstants.TAG, "stationIdInfo: " + stationIdInfo);
        RadioCommonInfo.getInstance().setTunedPresetStationName(null);
        RadioCommonInfo.getInstance().setTunedPresetStationShortName(null);
        return mRadioFrameWorkInterface.tune(stationIdInfo,
                RadioConstants.MuteType.MUTE_TYPE_AUDIO_MUTE_OFF);
    }

    /**
     * @brief  This method is called request the station list scan.
     * @return int : returns the requestScanStationList call status.
     */
    @Override
    public int requestScanStationList() {
        TraceLog.entryLog();
        // Disable volume
        RadioCommonInfo.getInstance().setRefreshListStatus(true);
        RadioAudioManager.getRadioAudioManagerInstance().disableVolumeChange();
        int band = RadioConstants.INVALID_VALUE;
        if (RadioCommonInfo.getInstance() != null) {
            band = RadioCommonInfo.getInstance().getSourceType();
        }
        TraceLog.log(Log.INFO, RadioConstants.TAG, "band value" + band);
        int result = RadioConstants.INVALID_VALUE;
        if (RadioCommonInfo.getInstance().getAnnouncementStatus()) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, "scan during Announcement ongoing sourceType: "
                    + RadioCommonInfo.getInstance().getSourceType());
            mLogUtility.info(RadioServiceLogIds.SCAN_DURING_ANNOUNCEMENT,
                    RadioCommonInfo.getInstance().getSourceType());
            RadioServiceManager.getRadioServiceManagerInstance()
                    .announcementBandChange(RadioCommonInfo.getInstance().getSourceType());
            RadioCommonInfo.getInstance().setActionDuringAnnouncement(RadioConstants.INTERFACE_ID.SCAN);
        } else {
            result = mRadioFrameWorkInterface.scan(band,
                    RadioConstants.TunerScanType.TUNER_SCAN_TYPE_FORETUNER);
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief  This method is called cancel the station list scan request.
     * @return int : returns the cancelRequestScanStationList call status.
     */
    @Override
    public int cancelRequestScanStationList() {
        TraceLog.entryLog();
        // Enable volume
        RadioCommonInfo.getInstance().setRefreshListStatus(false);
        RadioAudioManager.getRadioAudioManagerInstance().enableVolumeChange();
        TraceLog.exitLog();
        return mRadioFrameWorkInterface.cancelScan(RadioConstants.CancelType.CANCEL_TYPE_CANCEL);
    }

    /**
     * @brief  Method to tune station on preset button press or preset manager list item press.
     * @param  presetList : preset list which need to be tuned.
     * @param  stationIdInfo : Object of StationIdInfo.
     * @return int : returns the tunePreset call status.
     */
    @Override
    public int tunePreset(PresetList presetList, StationIdInfo stationIdInfo) {
        TraceLog.entryLog();
        int tuneStatus = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        RadioCommonInfo.getInstance().setFindLowestHighlightIndexStatus(false);
        if (presetList != null) {
            if (stationIdInfo != null && (stationIdInfo.getLogicalid() != RadioConstants.INVALID_VALUE
                    && stationIdInfo.getPhysicalid() != RadioConstants.INVALID_VALUE)) {
                mLogUtility.info(RadioServiceLogIds.RADIO_BAND_MANAGER_TUNE_PRESET,
                        stationIdInfo.getBand());
                TraceLog.log(Log.INFO, RadioConstants.TAG, "stationIdInfo: "
                        + stationIdInfo.toString());
                tuneStatus = mRadioFrameWorkInterface.tune(stationIdInfo,
                        RadioConstants.MuteType.MUTE_TYPE_AUDIO_MUTE_OFF);
            } else if (presetList.getBand() != RadioConstants.INVALID_VALUE
                    && presetList.getFrequency() != RadioConstants.INVALID_VALUE) {
                mLogUtility.info(RadioServiceLogIds.RADIO_BAND_MANAGER_TUNE_PRESET,
                        presetList.getFrequency());
                TraceLog.log(Log.INFO, RadioConstants.TAG, "getFrequency: "
                        + presetList.getFrequency());
                tuneStatus = mRadioFrameWorkInterface.tune(presetList.getBand(),
                        presetList.getFrequency(), RadioConstants.MuteType.MUTE_TYPE_AUDIO_MUTE_OFF);
            } else {
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "In else case,invalid value");
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "presetList");
        }
        TraceLog.exitLog();
        return tuneStatus;
    }

    /**
     * @brief  This method is called to fast seek through the band frequency range.
     * @param  direction : direction to which the seek wil be performed either next or previous.
     * @param  mode : scan mode either through frequency or PI.
     * @param  isDirectTune : Identify whether tune scan from direct tune or not.
     * @return int : returns the scan call status.
     */
    @Override
    public int tuneScan(int direction, int mode, boolean isDirectTune) {
        TraceLog.entryLog();
        mIsDirectTune = isDirectTune;
        TraceLog.log(Log.INFO, RadioConstants.TAG, "isDirectTune" + isDirectTune);
        mLogUtility.info(RadioServiceLogIds.RADIO_BAND_MANAGER_TUNE_SCAN,
                new Integer[]{direction, mode});
        int mCountryCode;
        // Disable volume
        RadioAudioManager.getRadioAudioManagerInstance().disableVolumeChange();
        mCountryCode = RadioCommonInfo.getInstance().getCountryCode();
        mRegion = RadioCommonInfo.getInstance().getRegionFromProxiCountryCode();
        TraceLog.log(Log.INFO, RadioConstants.TAG, "CountryCode : " + mCountryCode
                + "Region : " + mRegion);

        int result = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        if (RadioCommonInfo.getInstance().getFastSeekProgress()) {
            cancelTuneScan();
        } else {
            if (RadioCommonInfo.getInstance().getAnnouncementStatus()) {
                TraceLog.log(Log.INFO, RadioConstants.TAG, "fast seek during Announcement ongoing sourceType: "
                        + RadioCommonInfo.getInstance().getSourceType());
                mLogUtility.info(RadioServiceLogIds.TUNE_SCAN_DURING_ANNOUNCEMENT,
                        RadioCommonInfo.getInstance().getSourceType());
                RadioServiceManager.getRadioServiceManagerInstance()
                        .announcementBandChange(RadioCommonInfo.getInstance().getSourceType());
                RadioCommonInfo.getInstance().setActionDuringAnnouncement(RadioConstants.INTERFACE_ID.TUNE_SCAN);
                RadioCommonInfo.getInstance().setActionParamsDuringAnnouncement(new int[]{direction, mode});
            } else {
                StationInfo stationInfo;
                StationIdInfo stationIdInfo;
                boolean isServiceLink = RadioCommonInfo.getInstance().isServiceLink();
                if (isServiceLink) {
                    RadioManager.ProgramInfo programInfo
                            = RadioFrameworkInterface.getInstance().getLinkProgramInformation();
                    stationInfo  = RadioObjectConverter.getInstance().convertToStationInfo(programInfo);
                } else {
                    stationInfo = RadioCommonInfo.getInstance().getCurrentStationInfo();
                }
                if (stationInfo != null) {
                    stationIdInfo = stationInfo.getId();
                    if (stationIdInfo != null) {
                        result = mRadioFrameWorkInterface.tune(stationIdInfo,
                                RadioConstants.MuteType.MUTE_TYPE_AUDIO_MUTE_ON);
                    } else {
                        mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "stationIdInfo");
                        result = mRadioFrameWorkInterface.tune(stationInfo.getBandMode(),
                                stationInfo.getFrequency(), RadioConstants
                                        .MuteType.MUTE_TYPE_AUDIO_MUTE_ON);
                    }

                } else {
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "stationInfo is null");
                }
                mLogUtility.info(RadioServiceLogIds.RADIO_BAND_MANAGER_TUNE_SCAN_RESULT, result);
                TraceLog.log(Log.INFO, RadioConstants.TAG, RadioConstants.TAG_RESULT + result);
                mSeekDirection = direction;
                // If the tune result is success, starts a timer of delay 200ms
                // HMI will update with station frequency step wise until the user holds the seek button
                // or after passing through the entire band two times
                if (result == RadioConstants.TunerResult.TUNER_RESULT_SUCCESS) {
                    // fast seek progress set as true
                    mFastSeekProgress = true;
                    mFastSeekCanceled = false;
                    int band = RadioConstants.INVALID_VALUE;
                    if (isServiceLink) {
                        RadioManager.ProgramInfo programInfo
                                = RadioFrameworkInterface.getInstance().getLinkProgramInformation();
                        mStationInfo = RadioObjectConverter.getInstance().convertToStationInfo(programInfo);
                    } else {
                        mStationInfo = RadioCommonInfo.getInstance().getCurrentStationInfo();
                    }
                    if (mStationInfo != null) {
                        band = mStationInfo.getBandMode();
                        mTunedFrequency = mStationInfo.getFrequency();
                    } else {
                        mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "mStationinfo is null");
                    }

                    mFastSeekFrequency = mTunedFrequency;
                    int frequency = mTunedFrequency;

                    // If the current tuned frequency is within the band frequency range then only the fast
                    // seek will start
                    switch (band) {
                        case RadioConstants.Band.BAND_AM:
                            if (mFastSeekFrequency >= RadioCommonInfo.getInstance()
                                    .getAmSettingInfo().getLowerFrequency()
                                    && mFastSeekFrequency <= RadioCommonInfo.getInstance()
                                    .getAmSettingInfo().getUpperFrequency()) {
                                startTimer(band);
                            }
                            break;
                        case RadioConstants.Band.BAND_FM:
                            //If frequency is even number, we should start fast seek from odd number.
                            if ((frequency / RadioConstants.FM_STEP_SIZE) % 2 == 0
                                    && mFastSeekFrequency < RadioCommonInfo.getInstance()
                                    .getFmSettingInfo().getUpperFrequency()
                                    && (mRegion == RadioConstants.Region.REGION_VENDOR_SOUTH_AMERICA)) {
                                mFastSeekFrequency = mFastSeekFrequency
                                        + RadioCommonInfo.getInstance().getFmSettingInfo().getStep();
                            }
                            //Start timer for doing fast seek.
                            if (mFastSeekFrequency >= RadioCommonInfo.getInstance()
                                    .getFmSettingInfo().getLowerFrequency()
                                    && mFastSeekFrequency <= RadioCommonInfo.getInstance()
                                    .getFmSettingInfo().getUpperFrequency()) {
                                startTimer(band);
                            }
                            break;
                        default:
                            mLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG,
                                    "Fast seek not started, tuned frequency is invalid");
                            break;
                    }
                } else {
                    mLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG, "Tune result failed");
                }
                // For passing information to IPC
                IpcRadioServiceManager.getInstance().notifyAudioStatustoIpc();
            }
        }
        return result;
    }

    /**
     * @brief  This method is called to cancel the station fast seek.
     *          when this method is called fast seek will be cancelled and
     *          the station at the start of the fast seek will be tuned.
     * @return int: returns the cancel scan status.
     */
    @Override
    public int cancelTuneScan() {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceLogIds.RADIO_BAND_MANAGER_CANCEL_TUNE_SCAN);
        killTimer();
        // Disabling swc long press.
        RadioCommonInfo.getInstance().setSwcFastSeekStatus(false);
        //Cancels fast seek
        RadioCommonInfo.getInstance().setActiveButtonAction(RadioConstants
                .ActiveButtonAction.NO_ACTION);
        // Enable volume
        RadioAudioManager.getRadioAudioManagerInstance().enableVolumeChange();
        // reset the values
        mBandTraversalTimes = RadioConstants.DEFAULT_VALUE;
        mFastSeekProgress = false;
        // Updating status of fast seek.
        RadioCommonInfo.getInstance().setFastSeekProgress(false);
        StationInfo stationInfo = RadioCommonInfo.getInstance().getCurrentStationInfo();
        int band = stationInfo.getBandMode();
        int result = mRadioFrameWorkInterface.tune(band, mTunedFrequency, RadioConstants.MuteType
                .MUTE_TYPE_AUDIO_MUTE_OFF);
        if (result == RadioConstants.TunerResult.TUNER_RESULT_SUCCESS) {
            StationInfo stationInfos = RadioCommonInfo.getInstance().getCurrentStationInfo();
            mSourceNotifications.onTuneScanComplete(RadioConstants.TuneScanResult.TUNESCAN_RESULT_CANCEL,
                    stationInfos);
        }
        TraceLog.log(Log.INFO, RadioConstants.TAG, RadioConstants.TAG_RESULT + result);
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief  This method is called to stop the station fast seek. When this method is called
     *          fast seek will be cancelled and the last detected station will be tuned.
     * @return int : returns the stop scan status.
     */
    @Override
    public int stopTuneScan() {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceLogIds.RADIO_BAND_MANAGER_STOP_TUNE_SCAN);
        killTimer();
        // Enable volume
        RadioAudioManager.getRadioAudioManagerInstance().enableVolumeChange();
        // reset the values
        mBandTraversalTimes = RadioConstants.DEFAULT_VALUE;
        mFastSeekProgress = false;
        // Updating status of fast seek.
        RadioCommonInfo.getInstance().setFastSeekProgress(false);
        //Stops fast seek.
        RadioCommonInfo.getInstance().setActiveButtonAction(RadioConstants
                .ActiveButtonAction.NO_ACTION);
        StationInfo stationInfo = RadioCommonInfo.getInstance().getCurrentStationInfo();
        int band = stationInfo.getBandMode();
        int result = mRadioFrameWorkInterface.tune(band, mFastSeekFrequency, RadioConstants
                .MuteType.MUTE_TYPE_AUDIO_MUTE_OFF);
        if (result == RadioConstants.TunerResult.TUNER_RESULT_SUCCESS) {
            StationInfo stationInfos = RadioCommonInfo.getInstance().getCurrentStationInfo();
            mSourceNotifications.onTuneScanComplete(RadioConstants.TuneScanResult.TUNESCAN_RESULT_STOP,
                    stationInfos);
        }
        TraceLog.log(Log.INFO, RadioConstants.TAG, RadioConstants.TAG_RESULT + result);
        return result;
    }

    /**
     * @brief This method is called to request the station list.
     * @param band  : Band name.
     * @param index : Start index of the list item.
     * @param size : Total list item count required.
     * @param sortMode : Total list item count required.
     */
    @Override
    public void requestGetStationList(int band, int index, int size, int sortMode) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceLogIds.RADIO_BAND_MANAGER_REQUEST_GET_STATION_LIST,
                new Integer[]{band, index, size, sortMode});
        TraceLog.log(Log.INFO, RadioConstants.TAG, "band " + band);
        RadioCommonInfo.getInstance().setSortMode(sortMode);
        mStationInfoList = new ArrayList<>();
        if (band == RadioConstants.Band.BAND_DAB) {
            mStationInfoList.addAll(DabManager.getInstance().getStationInfoList());
            TraceLog.log(Log.INFO, RadioConstants.TAG,
                    "mStationInfoList.size " + mStationInfoList.size());
        } else if ((band == RadioConstants.Band.BAND_FM) || (band == RadioConstants.Band.BAND_AM)) {
            // Sort list
            int region = RadioCommonInfo.getInstance().getRegionFromProxiCountryCode();
            mLogUtility.info(RadioServiceDabLogIds.RSM_FW_LISNER_GET_STATION_LIST_SK, region);
            if (region == RadioConstants.Region.REGION_VENDOR_SOUTH_KOREA) {
                RadioFrameworkInterface.getInstance().getStationList(band,
                        sortMode, RadioConstants.SORT_ORDER.SORT_ORDER_ASCENDING, true);
            }
            mStationInfoList.addAll(RadioCommonInfo.getInstance().getStationList());
        } else {
            mLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG, "Invalid band");
        }
        RadioCommonInfo.getInstance().setSortMode(RadioConstants.DEFAULT_INT);
        mLogUtility.info(RadioServiceDabLogIds.REQUEST_STATION_LIST_SIZE, mStationInfoList.size());
        if (mStationInfoList.size() > RadioConstants.MAX_LIST_SIZE_TO_TRANSACT) {
            splitListAndNotify(mStationInfoList, index);
        } else {
            mSourceNotifications.onNotifyRequestStationList(index, mStationInfoList);
        }
        mSourceNotifications.onRequestStationListComplete(
                RadioConstants.RequestResult.REQUEST_RESULT_COMPLETE);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to split the total list and notify to HMI.
     * @param stationInfoList : List to notify hmi.
     * @param index : Start index of the list item.
     */
    private void splitListAndNotify(List<StationInfo> stationInfoList, int index) {
        TraceLog.entryLog();
        boolean mUpdate = true;
        int startIndex = RadioConstants.ZERO_VALUE;
        int maxListSize = RadioConstants.MAX_LIST_SIZE_TO_TRANSACT;
        int remListSize = stationInfoList.size();
        do {
            int itemCount = Math.min(maxListSize, remListSize);
            int endIndex = startIndex + itemCount;
            mSourceNotifications.onNotifyRequestStationList(index,
                    stationInfoList.subList(startIndex, endIndex));
            startIndex = endIndex;
            remListSize = remListSize - maxListSize;
            if (remListSize <= RadioConstants.ZERO_VALUE) {
                mUpdate = false;
            }
        } while (mUpdate);
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called to cancel the station seek. When this method is called
     *          seeking will be cancelled and the station at the start of the seek will be tuned.
     * @return int: returns the cancelSeek status.
     */
    @Override
    public int cancelSeek() {
        // Enable volume
        RadioAudioManager.getRadioAudioManagerInstance().enableVolumeChange();
        // Updating status of seek.
        RadioCommonInfo.getInstance().setSeekProgress(false);
        return mRadioFrameWorkInterface
                .cancelSeek(RadioConstants.CancelType.CANCEL_TYPE_CANCEL);
    }

    /**
     * @brief  This method is called to stop the station seek. When this method is called
     *          seeking will be cancelled and the last detected station will be tuned.
     * @return int: returns the stopSeek status.
     */
    @Override
    public int stopSeek() {
        // Enable volume
        RadioAudioManager.getRadioAudioManagerInstance().enableVolumeChange();
        // Updating status of seek.
        RadioCommonInfo.getInstance().setSeekProgress(false);
        return mRadioFrameWorkInterface
                .cancelSeek(RadioConstants.CancelType.CANCEL_TYPE_STOP);
    }

    @Override
    public AmSettingInfo getAmSettingInfo() {
        return RadioCommonInfo.getInstance().getAmSettingInfo();
    }

    @Override
    public FmSettingInfo getFmSettingInfo() {
        return RadioCommonInfo.getInstance().getFmSettingInfo();
    }

    /**
     * @brief This method used for cancel the current announcement.
     */
    @Override
    public void cancelCurrentAnnouncement() {
        TraceLog.entryLog();
        if (mRadioFrameWorkInterface != null) {
            mRadioFrameWorkInterface.cancelCurrentAnnouncement();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method used for cancel the selected announcement.
     * @param stationId : stationId information.
     * @param type : announcement type.
     */
    @Override
    public void cancelAnnouncement(StationIdInfo stationId, int type) {
        TraceLog.entryLog();
        if (mRadioFrameWorkInterface != null) {
            mRadioFrameWorkInterface.cancelAnnouncement(stationId, type);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method used for disable the announcement.
     * @param type : announcement type.
     */
    @Override
    public void disableAnnouncement(int type) {
        TraceLog.entryLog();
        if (mRadioFrameWorkInterface != null) {
            mRadioFrameWorkInterface.disableAnnouncement(type);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for playing selected announcement.
     * @param stationId : stationId information.
     * @param type : announcement type.
     */
    @Override
    public void tuneAnnouncement(StationIdInfo stationId, int type) {
        TraceLog.entryLog();
        if (mRadioFrameWorkInterface != null) {
            mRadioFrameWorkInterface.tuneAnnouncement(stationId, type);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to update station details of tuned station.
     */
    private void updateTunedStationInfo() {
        TraceLog.entryLog();
        // kill the timer
        killTimer();
        // Updating status of seek.
        RadioCommonInfo.getInstance().setSeekProgress(true);
        mLogUtility.info(RadioServiceLogIds.RADIO_BAND_MANAGER_UPDATE_TUNED_STATION_INFO,
                new Integer[]{mSeekDirection, mFastSeekFrequency});
        TraceLog.log(Log.INFO, RadioConstants.TAG, "mSeekDirection : " + mSeekDirection
                + " mFastSeekFrequency : " + mFastSeekFrequency);
        int status = mRadioFrameWorkInterface.seek(mSeekDirection, false, mFastSeekFrequency);
        TraceLog.log(Log.INFO, RadioConstants.TAG, " Seek status: "
                + status);

        // reset the values
        mBandTraversalTimes = RadioConstants.DEFAULT_VALUE;
        mFastSeekProgress = false;
        mFastSeekCanceled = true;
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to stop the timer when user releases long press or
     *          after passing through the entire band two times.
     */
    private synchronized void killTimer() {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceLogIds.RADIO_BAND_MANAGER_KILL_TIMER);
        int band;
        boolean isServiceLink = RadioCommonInfo.getInstance().isServiceLink();
        if (isServiceLink) {
            RadioManager.ProgramInfo programInfo
                    = RadioFrameworkInterface.getInstance().getLinkProgramInformation();
            band = programInfo.getBand();
        } else {
            band  = RadioCommonInfo.getInstance().getBandMode();
        }
        int delay = RadioConstants.ZERO_VALUE;
        if (band == RadioConstants.Band.BAND_AM) {
            delay = RadioConstants.FAST_SEEK_STATION_UPDATE_DELAY_AM;
        } else if (band == RadioConstants.Band.BAND_FM) {
            if (mRegion == RadioConstants.Region.REGION_VENDOR_SOUTH_AMERICA
                    || mRegion == RadioConstants.Region.REGION_VENDOR_NORTH_AMERICA) {
                delay = RadioConstants.FAST_SEEK_STATION_UPDATE_DELAY_FM * 2;
            } else {
                delay = RadioConstants.FAST_SEEK_STATION_UPDATE_DELAY_FM;
            }
        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG, "Invalid band type");
        }
        if (mScheduledFuture != null && !mScheduledFuture.isCancelled()
                && mScheduledExecutorService != null) {
            boolean status = mScheduledFuture.cancel(true);
            mScheduledExecutorService.shutdown();
            try {
                if (!mScheduledExecutorService.awaitTermination(delay, TimeUnit.MILLISECONDS)) {
                    mScheduledExecutorService.shutdownNow();
                    if (!mScheduledExecutorService.awaitTermination(delay, TimeUnit.MILLISECONDS)) {
                        mLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG,
                                "Shedule_Executor did not terminate");
                    }
                }
            } catch (InterruptedException ie) {
                mLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG, "Error occurred: " + ie.getMessage());
                mScheduledExecutorService.shutdownNow();
                Thread.currentThread().interrupt();
            }
            TraceLog.log(Log.INFO, RadioConstants.TAG,
                    "killtimer mScheduledFuture.cancel status : " + status);
        }
        // Updating status of fast seek.
        RadioCommonInfo.getInstance().setFastSeekProgress(false);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to start timer while the user long press on the seek button.
     * @param band : band from where fastseek going to start
     */
    private void startTimer(final int band) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceLogIds.RADIO_BAND_MANAGER_START_TIMER);
        // Updating status of fast seek.
        RadioCommonInfo.getInstance().setFastSeekProgress(true);
        int delay = RadioConstants.ZERO_VALUE;
        if (band == RadioConstants.Band.BAND_AM) {
            delay = RadioConstants.FAST_SEEK_STATION_UPDATE_DELAY_AM;
        } else if (band == RadioConstants.Band.BAND_FM) {
            if (mRegion == RadioConstants.Region.REGION_VENDOR_SOUTH_AMERICA
                    || mRegion == RadioConstants.Region.REGION_VENDOR_NORTH_AMERICA) {
                delay = RadioConstants.FAST_SEEK_STATION_UPDATE_DELAY_FM * 2;
            } else {
                delay = RadioConstants.FAST_SEEK_STATION_UPDATE_DELAY_FM;
            }
        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG, "Invalid band type");
        }
        mLogUtility.info(RadioServiceLogIds.RADIO_BAND_MANAGER_START_TIMER_BEFORE_SHEDULE,
                new Integer[]{delay, band});
        try {
            mScheduledExecutorService
                    = Executors.newScheduledThreadPool(RadioConstants.DEFAULT_ONE);
            mScheduledFuture = mScheduledExecutorService.scheduleWithFixedDelay(new Runnable() {
                @Override
                public void run() {
                    updateFastSeekStationInfo(band);
                }
            }, delay, delay, TimeUnit.MILLISECONDS);
        } catch (IllegalArgumentException | NullPointerException | RejectedExecutionException e) {
            TraceLog.log(Log.ERROR, RadioConstants.TAG, e.getMessage());
            mLogUtility.info(RadioServiceLogIds.TUNER_START_TIMER_EXCEPTION, e.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to update station details while long press on seek button.
     * @param band : band from where fastseek going to start
     */
    private void updateFastSeekStationInfo(int band) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceLogIds.RADIO_BAND_MANAGER_UPDATE_FAST_SEEK_STATION_INFO,
                new Integer[]{band, mSeekDirection});
        mLogUtility.info(RadioServiceLogIds.IPC_RADIO_SRV_AM_FMMNGR_FAST_SEEK_CANCEL, mFastSeekCanceled);
        TraceLog.log(Log.INFO, RadioConstants.TAG, "mSeekDirection : " + mSeekDirection
                + " band : " + band);
        TraceLog.log(Log.INFO, RadioConstants.TAG, "mFastSeekCanceled" + mFastSeekCanceled);
        // Check whether the fast seek performed for the entire band two times
        if (mBandTraversalTimes < RadioConstants.BAND_TRAVERSAL_TIMES
                && !mFastSeekCanceled) {
            // fast seek progress set as true
            mFastSeekProgress = true;
            mFastSeekCanceled = false;
            switch (band) {
                case RadioConstants.Band.BAND_AM:
                    updateAmFastSeekFrequency();
                    break;
                case RadioConstants.Band.BAND_FM:
                    TraceLog.log(Log.INFO, RadioConstants.TAG, "mFastSeekFrequency : before " + mFastSeekFrequency);
                    if (mFastSeekFrequency == RadioCommonInfo.getInstance().getFmSettingInfo().getLowerFrequency()) {
                        //If frequency is even number, we should start fast seek from odd number.
                        if ((mFastSeekFrequency / RadioConstants.FM_STEP_SIZE) % 2 == 0
                                && mFastSeekFrequency < RadioCommonInfo.getInstance()
                                .getFmSettingInfo().getLowerFrequency()) {
                            mFastSeekFrequency = mFastSeekFrequency
                                    - RadioCommonInfo.getInstance().getFmSettingInfo().getStep();
                        }
                    }
                    TraceLog.log(Log.INFO, RadioConstants.TAG, "mFastSeekFrequency : after " + mFastSeekFrequency);
                    updateFmFastSeekFrequency();
                    break;
                default:
                    mLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG,
                            "Fast seek not started, tuned band is invalid");
                    break;
            }

            // Increment the band traversal time if fast seek frequency equals to tuned frequency
            if (mFastSeekFrequency == mTunedFrequency) {
                mBandTraversalTimes++;
            }
            TraceLog.log(Log.INFO, RadioConstants.TAG, " mBandTraversalTimes : " + mBandTraversalTimes);
            mStationInfo = new StationInfo();
            mStationInfo.setBandMode(band);
            mStationInfo.setFrequency(mFastSeekFrequency);
            RadioCommonInfo.getInstance().setCurrentStationInfo(mStationInfo);
            mSourceNotifications.onTuneScanContinue(mStationInfo);

        } else {
            killTimer();
            // Enable volume
            RadioAudioManager.getRadioAudioManagerInstance().enableVolumeChange();

            // reset the values
            mBandTraversalTimes = RadioConstants.DEFAULT_VALUE;
            mFastSeekProgress = false;

            int tuneStatus = mRadioFrameWorkInterface.tune(band, mTunedFrequency, RadioConstants
                    .MuteType.MUTE_TYPE_AUDIO_MUTE_OFF);
            TraceLog.log(Log.INFO, RadioConstants.TAG, " After complete two cycle fast seek tuneStatus : "
                    + tuneStatus);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief This method is called to update station details while long press on seek button.
     */
    private synchronized int updateAmFastSeekFrequency() {
        TraceLog.entryLog();
        if (mSeekDirection == RadioConstants.Direction.DIRECTION_UP) {

            // If the fast seek frequency is less than the band upper frequency,
            // step size add to the fast seek frequency. Otherwise fast seek frequency
            // set as band lower frequency
            if (mFastSeekFrequency >= RadioCommonInfo.getInstance().getAmSettingInfo().getUpperFrequency()) {
                mFastSeekFrequency = RadioCommonInfo.getInstance().getAmSettingInfo().getLowerFrequency();
            } else {
                mFastSeekFrequency = mFastSeekFrequency
                        + RadioCommonInfo.getInstance().getAmSettingInfo().getStepScan();
            }
        } else {

            // If the fast seek frequency is greater than the band lower frequency,
            // step size subtract from the fast seek frequency. Otherwise fast seek frequency
            // set as band upper frequency
            if (mFastSeekFrequency <= RadioCommonInfo.getInstance().getAmSettingInfo().getLowerFrequency()) {
                mFastSeekFrequency = RadioCommonInfo.getInstance().getAmSettingInfo().getUpperFrequency();
            } else {
                mFastSeekFrequency = mFastSeekFrequency
                        - RadioCommonInfo.getInstance().getAmSettingInfo().getStepScan();
            }
        }
        TraceLog.exitLog();
        return mFastSeekFrequency;
    }

    /**
     * @brief This method is called to update station details while long press on seek button.
     */
    private synchronized int updateFmFastSeekFrequency() {
        TraceLog.entryLog();
        if (mSeekDirection == RadioConstants.Direction.DIRECTION_UP) {

            // If the fast seek frequency is less than the band upper frequency,
            // step size add to the fast seek frequency. Otherwise fast seek frequency
            // set as band lower frequency
            if (mFastSeekFrequency + RadioCommonInfo.getInstance().getFmSettingInfo().getStepScan()
                    > RadioCommonInfo.getInstance().getFmSettingInfo().getUpperFrequency()) {
                mFastSeekFrequency = RadioCommonInfo.getInstance().getFmSettingInfo().getLowerFrequency();
            } else {
                if (mIsDirectTune) {
                    mFastSeekFrequency = mFastSeekFrequency
                            + RadioCommonInfo.getInstance().getFmSettingInfo().getStep();
                } else {
                    mFastSeekFrequency = mFastSeekFrequency
                            + RadioCommonInfo.getInstance().getFmSettingInfo().getStepScan();
                }
            }
        } else {

            // If the fast seek frequency is greater than the band lower frequency,
            // step size subtract from the fast seek frequency. Otherwise fast seek frequency
            // set as band upper frequency
            if (mFastSeekFrequency <= RadioCommonInfo.getInstance().getFmSettingInfo().getLowerFrequency()) {
                mFastSeekFrequency = RadioCommonInfo.getInstance().getFmSettingInfo().getUpperFrequency();
            } else {
                if (mIsDirectTune) {
                    mFastSeekFrequency = mFastSeekFrequency
                            - RadioCommonInfo.getInstance().getFmSettingInfo().getStep();
                } else {
                    mFastSeekFrequency = mFastSeekFrequency
                            - RadioCommonInfo.getInstance().getFmSettingInfo().getStepScan();
                }
            }
        }
        TraceLog.exitLog();
        return mFastSeekFrequency;
    }

    /**
     * @brief  This method is called to set sourceNotifications
     * @param  sourceNotifications : instance of SourceNotifications
     */
    public void setSourceNotifications(SourceNotifications sourceNotifications) {
        mSourceNotifications = sourceNotifications;
    }

    /**
     * @brief  Method used for skip next/previous station.
     * @param  direction : direction to which the seek wil be performed either next or previous
     * @param  startPosition : position of current playings station
     * @param  skipSize : value of rotary for next/previous directions
     * @return int : skip station status.
     */
    public int skipStation(int direction, int startPosition, int skipSize) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceLogIds.RADIO_BAND_MANAGER_SKIP_STATION,
                new Integer[]{direction, startPosition, skipSize});
        int result = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief  This method is to set alternative frequency type
     * @param  afType : Integer value representing alternative frequency type (ON/OFF)
     * @return int: Returns an integer value related to AF setting(ON/OFF)
     */
    @Override
    public int setAf(int afType) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mRadioFrameWorkInterface.setAf(afType);
    }

    /**
     * @brief  Method used to get the service link type.
     * @return int: Returns the service link type(ON/OFF).
     */
    @Override
    public int getServiceFollowing() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mRadioFrameWorkInterface.getServiceFollowing();
    }

    /**
     * @brief  Method used to set service following type.
     * @param  serviceFollowingType  : Integer value representing the service link type (ON/OFF).
     * @return int: Returns the service link type.
     */
    @Override
    public int setServiceFollowing(int serviceFollowingType) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mRadioFrameWorkInterface.setServiceFollowing(serviceFollowingType);
    }

    /**
     * @brief  Method used to set announcement type.
     * @param  types  : List of announcement setting info.
     * @return int: Returns the integer value representing the announcement type.
     */
    @Override
    public int setAnnouncementType(List<AnnouncementSettingInfo> types) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mRadioFrameWorkInterface.setAnnouncementType(types);
    }

    /**
     * @brief  Method used to get the announcement type.
     * @return List: Returns the list of announcement setting info.
     */
    @Override
    public List<AnnouncementSettingInfo> getAnnouncementType() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mRadioFrameWorkInterface.getAnnouncementType();
    }

    /**
     * @brief  Method used for requesting album art.
     * @param  id : Album art id of current station
     */
    public void requestAlbumArt(int id) {
        TraceLog.entryLog();
        mRadioFrameWorkInterface.requestAlbumArt(id);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method used for setPhaseDiversity.
     * @param  phaseDiversityType : phaseDiversityType type
     */
    @Override
    public int setPhaseDiversity(int phaseDiversityType) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mRadioFrameWorkInterface.setPhaseDiversity(phaseDiversityType);
    }

    /**
     * @brief  Method to check tuner initialization status
     * @return Tuner initialization status
     */
    public boolean isTunerInitialized() {
        TraceLog.exitLog();
        TraceLog.exitLog();
        return mRadioFrameWorkInterface.isTunerInitialized();
    }

    /**
     * @brief  Method to get DabSettingInfo
     * @return DabSettingInfo: DabSettingInfo
     */
    public DabSettingInfo getDabSettingInfo() {
        return RadioCommonInfo.getInstance().getDabSettingInfo();
    }

    /**
     * @brief This method will call to show key sense popup.
     * @param keySenseStatus : Variable which indicate seat belt is buckled while driving.
     */
    public void notifyKeySensePopupStatus(int keySenseStatus) {
        mSourceNotifications.notifyKeySensePopupStatus(keySenseStatus);
    }

}
