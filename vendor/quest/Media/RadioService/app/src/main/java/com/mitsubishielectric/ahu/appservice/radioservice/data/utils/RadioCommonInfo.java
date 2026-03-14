/**
 * @file      RadioCommonInfo.java
 * @brief     This is the class which holds the common information required for all other classes.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Neethu O M
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data.utils;

import android.content.Context;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EPhoneCallState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ProgramSelector;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioAnnouncement;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioCommon;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.ProgramInfo;
import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceDabLogIds;
import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceLogIds;
import com.mitsubishielectric.ahu.appservice.radioservice.data.stub.RadioFrameworkInterface;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AmSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AnnouncementInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DabSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.EpgInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.FmSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioCalendar;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.VenderInfo;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;

/**
 * @brief This class contains common information required for all other classes.
 */
public class RadioCommonInfo {

    /**
     * Member variable for keeping the instance of epg off set interval.
     */
    private static int sOffSetInterval =  30;

    /**
     * Member variable for keeping the instance of RadioCommonInfo.
     */
    private static RadioCommonInfo sRadioCommonInfo;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Member variable for keeping SystemState getting from RadioInfotainmentStateManagerService.
     */
    private ESystemState mSystemState = ESystemState.UNKNOWN;

    /**
     * Member variable for keeping the station info.
     */
    private StationInfo mStationInfo;

    /**
     * Member variable for keeping the playing station service id.
     */
    private RadioManager.ServiceId mActiveServiceId;

    /**
     * Member variable for keeping the playing epg station service id.
     */
    private RadioManager.ServiceId mEpgServiceId;

    /**
     * Member variable for keeping the playing station service id.
     */
    private RadioManager.ServiceId mPsServiceId;

    /**
     * Member variable for keeping the playing station frequency.
     */
    private int mPsFrequency;

    /**
     * Member variable for keeping the playing station band.
     */
    private int mPsBand;

    /**
     * Member variable for keeping the metadata details.
     */
    private MetaInfo mMetaInfo;

    /**
     * Member variable for keeping the source type.
     */
    private int mSourceType = RadioConstants.Band.NONE;

    /**
     * Member variable for keeping the media hmi status.
     */
    private boolean mIsMediaHmiVisible;

    /**
     * Member variable for keeping the preset index.
     */
    private int mPresetIndex = -1;

    /**
     * Member variable for keeping the call active state.
     */
    private EPhoneCallState mPhoneCallActiveState = EPhoneCallState.NOT_ACTIVE;

    /**
     * Member variable for keeping the interface id.
     */
    private int mInterfaceId;

    /**
     * Member variable for keeping fm station details
     */
    private List<StationInfo> mFmStationInfoList = new ArrayList<>();

    /**
     * Member variable for keeping am station details
     */
    private List<StationInfo> mAmStationInfoList = new ArrayList<>();

    /**
     * Member variable for keeping fw station details
     */
    private List<ProgramInfo> mFwStationList = new ArrayList<>();

    /**
     * Member variable for keeping the status to identify the lowest index.
     */
    private boolean mIsLowestPresetItem;
    /**
     * Member variable for keeping the status to identify the band change status.
     */
    private boolean mBandChange;
    /**
     * Member variable flag for initRadioStartupSeq status
     */
    private boolean mInitRadioStartupSeq = true;

    /**
     * Member variable for keeping seek progress status.
     */
    private boolean mSeekProgress;

    /**
     * Member variable for keeping fast seek progress status.
     */
    private boolean mFastSeekProgress;

    /**
     * Member variable for keeping fast seek progress status.
     */
    private boolean mRefreshListStatus;

    /**
     * Member variable for keeping scan progress status.
     */
    private int mScanProgressOnGoing;

    /**
     * Member variable for keeping the PhaseDiversity status.
     */
    private int mPhaseDiversityStatus = RadioConstants.PhaseDiversityType.PHASEDIVERSITY_TYPE_AUTO;

    /**
     * Member variable for keeping the diag/eng mode.
     */
    private int mDiagEngMode = RadioConstants.DiagMode.DIAG_MODE_OFF;

    /**
     * Member variable for keeping the station info for diag/engineering mode.
     */
    private StationInfo mStationInfoForDiag;

    /**
     * Member variable for scan progress.
     */
    private int mScanProgress;

    /**
     * Member variable to keep preset highlight index.
     */
    private int mHighlightIndex = -1;

    /**
     * Member variable for keeping muteState.
     */
    private int mMuteState;

    /**
     * Member variable for  keeping service connection status.
     */
    private boolean mServiceConnectionStatus;

    /**
     * Member variable for keeping AmSettingInfo.
     */
    private AmSettingInfo mAmSettingInfo;

    /**
     * Member variable for  keeping FmSettingInfo.
     */
    private FmSettingInfo mFmSettingInfo;

    /**
     * Member variable for keeping announcement status.
     */
    private boolean mAnnouncementStatus;

    /**
     * Member variable for keeping announcement play status.
     */
    private int mAnnouncementPlayStatus = RadioConstants.INVALID_VALUE;

    /**
     * Member variable for keeping announcement type.
     */
    private int mAnnouncementType;

    /**
     * Member variable for keeping the market area.
     */
    private int mMarketArea = RadioConstants.INVALID_VALUE;

    /**
     * Member variable for keeping the country code.
     */
    private int mCountryCode = RadioConstants.INVALID_VALUE;

    /**
     * Member variable for keeping the Vehicle model String.
     */
    private String mVehicleModelString = Constants.VehicleModelString.UNKNOWN;

    /**
     * Member variable for keeping the radioservice context.
     */
    private Context mContext;

    /**
     * Member variable for keeping callActive status.
     */
    private boolean mCallActiveStatus;

    /**
     * Member variable for keeping the proxi audio repetition.
     */
    private int mAudioRepetition = RadioConstants.INVALID_VALUE;
    /**
     * Member variable to store DAB channel map for Europe region
     */
    private HashMap<Integer, String> mDabChannelMapEurope = new HashMap<>();

    /**
     * Member variable to store DAB channel map for ROW region
     */
    private HashMap<Integer, String> mDabChannelMapRow = new HashMap<>();

    /**
     * Member variable to store DAB channel map for Australia region
     */
    private HashMap<Integer, String> mDabChannelMapAustralia = new HashMap<>();

    /**
     * Member variable for  keeping DabSettingInfo.
     */
    private DabSettingInfo mDabSettingInfo;

    /**
     * Member variable for keeping action performed during announcement.
     */
    private int mActionDuringAnnouncement = RadioConstants.INVALID_VALUE;

    /**
     * Member variable for keeping action performed during announcement.
     */
    private int[] mActionParamsDuringAnnouncement;

    /**
     * Member variable for VenderInfo.
     */
    private VenderInfo mVenderInfo;

    /**
     * Member variable for keeping the long press enable status.
     */
    private boolean mSwcFastSeekStatus;

    /**
     * Member variable for keeping the profile switching status.
     */
    private boolean mProfileSwitchedStatus;

    /**
     * Member variable for keeping the instance of stationInfo for saving preset during announcement.
     */
    private StationInfo mActiveStationInfo;

    /**
     * Member variable for keeping the tuned preset station name.
     */
    private String mTunedPresetStationName;

    /**
     * Member variable for keeping the tuned preset station short name.
     */
    private String mTunedPresetStationShortName;

    /**
     * Variable used to store dab presence status
     */
    private boolean mDabPresence;

    /**
     * Variable used to store dab presence updated status
     * on connectToTunner().
     */
    private boolean mDabPresenceUpdateStatusCheck;

    /**
     * Variable used to store dab presence updated status
     * on connectToTunner().
     */
    private int mBandAmm;

    /**
     * Member variable for keeping the value of previous radio band.
     */
    private int mPreviousRadioBand = RadioConstants.INVALID_VALUE;


    /**
     * Variable to store value of radio personal account status.
     */
    private boolean mIsRadioPersonalAccountReady;

    /**
     * Member variable for keeping the last mode restore status.
     */
    private boolean mIsLastModeRestored = false;

    /**
     * Member variable for keeping the link status.
     */
    private boolean mLinkStatus = false;

    /**
     * Variable for keeping the time format.
     */
    private int mTimeFormat;

    /**
     * Member variable to check if hard key is pressed.
     */
    private boolean mIsHardKeyPressed = false;

    /**
     * Member variable for keeping EPG info.
     */
    private List<EpgInfo> mEpgList = new ArrayList<>();

    /**
     * Member variable to store the sort mode during requestScanStationList from HMI.
     */
    private int mSortMode = RadioConstants.DEFAULT_INT;

    /**
     * Member variable for keeping the current profile last station info.
     */
    private StationInfo mCurrentProfileStationInfo;

    /**
     * Member variable for identify the link status.
     */
    private boolean mIsLinkingEnabled;

    /**
     * Member variable for keeping the status of onAppStop
     */
    private boolean mIsOnAppStop = false;

    /**
     * Member variable to store the CAN Architecture value
     */
    private int mCanArchitecture = RadioConstants.DEFAULT_INT;

    /**
     * Member variable for keeping the next source.
     */
    private int mNextSource;

    /**
     * Member variable for keeping the current region.
     */
    private int mCurrentRegion;

    /**
     * Member variable for keeping the preset touch status.
     */
    private boolean mPresetTouchStatus;

    /**
     * Member variable for keeping the cluster display type value.
     */
    private int mClusterDisplayType;

    /**
     * Member variable for keeping the model year value.
     */
    private int mModelYear;

    /**
     * Member variable for keeping the preset count.
     */
    private int mPresetCount;

    /**
     * Member variable for keeping the active button action.
     */
    private int mActiveButtonAction;

    /**
     * Member variable for tuner init sequence ongoing status.
     */
    private boolean mTunerInitConnectStatus = false;

    /**
     * Default constructor
     */
    private RadioCommonInfo() {
        setupChannelMap();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID);
    }

    /**
     * @brief  This method is called to get the RadioFrameworkListener instance.
     * @return RadioFrameworkListener : Returns the RadioFrameworkListener instance.
     */
    public static synchronized RadioCommonInfo getInstance() {
        TraceLog.entryLog();
        if (sRadioCommonInfo == null) {
            synchronized (RadioCommonInfo.class) {
                if (sRadioCommonInfo == null) {
                    sRadioCommonInfo = new RadioCommonInfo();
                }
            }
        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG, "RadioCommonInfo instance is not null");
        }
        TraceLog.exitLog();
        return sRadioCommonInfo;
    }

    /**
     * @brief  This method is called to get the current station details.
     * @return StationInfo : Return the current station info.
     */
    public StationInfo getCurrentStationInfo() {
        return mStationInfo;
    }

    /**
     * @brief This method is called to set the current station details.
     * @param stationInfo : Current station info.
     */
    public void setCurrentStationInfo(StationInfo stationInfo) {
        mLogUtility.info(RadioServiceDabLogIds
                .RADIO_SRV_CMNINFO_SET_STATION);
        mStationInfo = stationInfo;
        if (stationInfo != null && stationInfo.getId() != null && !getAnnouncementStatus()
                && !getSeekProgress() && !getFastSeekProgress()) {
            RadioManager.ServiceId serviceId  =
                    RadioObjectConverter.getInstance().convertToServiceIdInfo(stationInfo.getId());
            if (!RadioCommonInfo.getInstance().isSameStation(serviceId, getActiveServiceId())) {
                getEpgList().clear();
            }
            setActiveStationInfo(stationInfo);
            setActiveServiceId(serviceId, stationInfo.isServiceLink());
            setPsServiceId(serviceId);
            setPsFrequency(stationInfo.getFrequency());
            setPsBand(serviceId.getBand());
            RadioCommonInfo.getInstance().setLinkEnableStatus(stationInfo.isServiceLink());
        }
    }

    /**
     * @brief Method to set stationInfo for storing as preset during announcement.
     * @param stationInfo : Object of stationInfo.
     */
    public void setActiveStationInfo(StationInfo stationInfo) {
        mActiveStationInfo = stationInfo;
    }

    /**
     * @brief Method to get stationInfo for storing as preset during announcement.
     * @return StationInfo : Object of stationInfo.
     */
    public StationInfo getActiveStationInfo() {
        return mActiveStationInfo;
    }

    /**
     * @brief  This method is called to get the active station service id.
     * @return ServiceId : Return the active station service id.
     */
    public RadioManager.ServiceId getActiveServiceId() {
        return mActiveServiceId;
    }

    /**
     * @brief This method is called to set the active station service id.
     * @param activeServiceId : Active station service id.
     * @param linkStatus      : Linking status.
     */
    public void setActiveServiceId(RadioManager.ServiceId activeServiceId, boolean linkStatus) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.LINK_STATUS_SET_ACTIVE_SERVICE_ID, linkStatus);
        if (linkStatus) {
            ProgramInfo programInfo = RadioFrameworkInterface.getInstance().getLinkProgramInformation();
            if (programInfo != null) {
                activeServiceId = programInfo.getServiceId();
            } else {
                mLogUtility.warn(RadioServiceDabLogIds.SET_ACTIVE_ID_NULL_PROGRAM_INFO);
            }
        }
        mActiveServiceId = activeServiceId;
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called to get the Epg station service id.
     * @return ServiceId : Return the Epg station service id.
     */
    public RadioManager.ServiceId getEpgServiceId() {
        mLogUtility.info(RadioServiceDabLogIds
                .RADIO_SRV_CMNINFO_GET_STATION);
        if (mEpgServiceId == null) {
            mEpgServiceId = mActiveServiceId;
        }
        return mEpgServiceId;
    }

    /**
     * @brief This method is called to set the Epg station service id.
     * @param epgServiceId : Epg station service id.
     */
    public void setEpgServiceId(RadioManager.ServiceId epgServiceId) {
        mLogUtility.info(RadioServiceDabLogIds
                .RADIO_SRV_CMNINFO_SET_SRVID);
        mEpgServiceId = epgServiceId;
    }

    /**
     * @brief  This method is called to get the previous station service id.
     * @return ServiceId : Return the previous station service id.
     */
    public RadioManager.ServiceId getPsServiceId() {
        return mPsServiceId;
    }

    /**
     * @brief This method is called to set the previous station service id.
     * @param psServiceId : Previous station service id.
     */
    public void setPsServiceId(RadioManager.ServiceId psServiceId) {
        mPsServiceId = psServiceId;
    }

    /**
     * @brief  This method is called to get the previous station Frequency.
     * @return ServiceId : Return the previous station Frequency.
     */
    public int getPsFrequency() {
        return mPsFrequency;
    }

    /**
     * @brief This method is called to set the previous station Frequency.
     * @param psFrequency : Previous station Frequency.
     */
    public void setPsFrequency(int psFrequency) {
        mPsFrequency = psFrequency;
    }

    /**
     * @brief  This method is called to get the previous station Band.
     * @return ServiceId : Return the active station Band.
     */
    public int getPsBand() {
        return mPsBand;
    }

    /**
     * @brief This method is called to set the previous station Band.
     * @param psBand : Previous station Band.
     */
    public void setPsBand(int psBand) {
        mPsBand = psBand;
    }

    /**
     * @brief   This method is called to get the current station metadata details.
     * @return  MetaInfo : Return the current station metadata.
     */
    public MetaInfo getCurrentMetaData() {
        return mMetaInfo;
    }

    /**
     * @brief   This method is called to set the current station metadata details.
     * @param   metaInfo : Current station metadata.
     */
    public void setCurrentMetaData(MetaInfo metaInfo) {
        mMetaInfo = metaInfo;
    }

    /**
     * @brief   This method is called to get the current station metadata details.
     * @return  int : Return the interface id.
     */
    public int getFrameworkInterfaceId() {
        return mInterfaceId;
    }

    /**
     * @brief   This method is called to set an id for RadioFramework interface.
     * @param   interfaceId : Id for the interface called.
     */
    public void setFrameworkInterfaceId(int interfaceId) {
        mInterfaceId = interfaceId;
    }

    /**
     * @brief   This method is called to get the current station list.
     * @return  List : Returns the station list
     */
    public List<StationInfo> getStationList() {
        List<StationInfo> mStationInfoList = new ArrayList<>();
        if (mSourceType == RadioConstants.Band.BAND_AM) {
            mStationInfoList = mAmStationInfoList;
        } else if (mSourceType == RadioConstants.Band.BAND_FM) {
            mStationInfoList = mFmStationInfoList;
        } else {
            mLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG, "invalid band");
        }
        return mStationInfoList;
    }

    /**
     * @brief This method is called to set station lists.
     * @param stationList : Station list.
     * @param band : current station band.
     */
    public void setStationList(List<StationInfo> stationList, int band) {
        TraceLog.entryLog();
        if (stationList != null) {
            List<StationInfo> stationInfoList = new ArrayList<>(stationList);
            if (band == RadioConstants.Band.BAND_AM) {
                mAmStationInfoList = stationInfoList;
            } else if (band == RadioConstants.Band.BAND_FM) {
                mFmStationInfoList = stationInfoList;
            } else {
                mLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG, "invalid band");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief   This method is called to get the fw station list.
     * @return  List : Returns the fw station list
     */
    public List<ProgramInfo> getFwStationList() {
        return ((List) ((ArrayList) mFwStationList).clone());
    }

    /**
     * @brief This method is called to set fw station lists.
     * @param fwStationList : Fw station list.
     */
    public void setFwStationList(List<ProgramInfo> fwStationList) {
        mFwStationList = ((List) ((ArrayList) fwStationList).clone());
    }

    /**
     * @brief  This method is called to get the latest band value.
     * @return int : Radio band.
     */
    public int getBandMode() {
        int bandMode = RadioConstants.Band.NONE;
        if (mStationInfo != null) {
            bandMode = mStationInfo.getBandMode();
        }
        return bandMode;
    }

    /**
     * @brief  This method is called to get the linkinf status.
     * @return boolean : Link status.
     */
    public boolean isServiceLink() {
        boolean linkStatus = false;
        if (mStationInfo != null) {
            linkStatus = mStationInfo.isServiceLink();
        }
        return linkStatus;
    }


    /**
     * @brief  This method is called to get the current time format.
     * @return int : time format.
     */
    public int getTimeFormat() {
        mLogUtility.info(RadioServiceDabLogIds
                .RADIO_SRV_CMNINFO_GET_TIME_FRMT);
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mTimeFormat;
    }

    /**
     * @brief This method is called to set the time format from VH.
     * @param timeFormat : time format.
     */
    public void setTimeFormat(int timeFormat) {
        mLogUtility.info(RadioServiceDabLogIds
                .RADIO_SRV_CMNINFO_SET_TIME_FRMT);
        TraceLog.entryLog();
        mTimeFormat = timeFormat;
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called to get the seek progress status.
     * @return boolean : Status of seek.
     */
    public boolean getSeekProgress() {
        mLogUtility.info(RadioServiceLogIds.RADIO_COMMON_INFO_SEEK_PROGRESS, mSeekProgress);
        return mSeekProgress;
    }

    /**
     * @brief This method is called to set the seek progress status.
     * @param seekProgress : Status of seek.
     */
    public void setSeekProgress(boolean seekProgress) {
        this.mSeekProgress = seekProgress;
    }

    /**
     * @brief This method is called to set the current playing preset index.
     * @param presetIndex : Current playing preset index.
     */
    public void setPresetIndex(int presetIndex) {
        mPresetIndex = presetIndex;
    }

    /**
     * @brief  This method is called to get the current playing preset index.
     * @return int : Return the current playing preset index.
     */
    public int getPresetIndex() {
        return mPresetIndex;
    }

    /**
     * @brief This method is called to set the current source type.
     */
    public void setSourceType(int sourceType) {
        mSourceType = sourceType;
    }

    /**
     * @brief  This method is called to get the current source type.
     * @return int : Returns  the current source type.
     */
    public int getSourceType() {
        return mSourceType;
    }

    /**
     * @brief  Method is called to get stream type for AudioModeManager.
     * @return boolean : Stream type.
     */
    public boolean isRadioSource() {
        TraceLog.entryLog();
        boolean sourceType = false;

        if ((mSourceType == RadioConstants.Band.BAND_AM)
                || (mSourceType == RadioConstants.Band.BAND_FM)
                || (mSourceType == RadioConstants.Band.BAND_DAB)) {
            sourceType = true;
        }

        TraceLog.log(Log.DEBUG, RadioConstants.TAG, "source type: " + sourceType);
        TraceLog.exitLog();
        return sourceType;
    }

    /**
     * @brief This method is called to set the fast seek progress status.
     * @param fastSeekProgress : status of fast seek.
     */
    public void setFastSeekProgress(boolean fastSeekProgress) {
        mFastSeekProgress = fastSeekProgress;
    }

    /**
     * @brief  This method is called to get the fast seek progress status.
     * @return boolean : status of the fast seek.
     */
    public boolean getFastSeekProgress() {
        mLogUtility.info(RadioServiceLogIds.RADIO_COMMON_INFO_FAST_SEEK_PROGRESS, mFastSeekProgress);
        return mFastSeekProgress;
    }

    /**
     * @brief This method is called to get the mRefreshListStatus.
     * @return  boolean : status of mRefreshListStatus.
     */
    public boolean getRefreshListStatus() {
        return mRefreshListStatus;
    }

    /**
     * @brief This method is called to set the mRefreshListStatus status.
     * @param mRefreshListStatus : status of fast seek.
     */
    public void setRefreshListStatus(boolean mRefreshListStatus) {
        this.mRefreshListStatus = mRefreshListStatus;
    }

    /**
     * @brief This method is called to set the media hmi status.
     */
    public void setMediaHmiStatus(boolean isMediaHmiVisible) {
        mIsMediaHmiVisible = isMediaHmiVisible;
    }

    /**
     * @brief  Method is called to get media hmi status.
     * @return boolean : media hmi status.
     */
    public boolean isMediaHmiVisible() {
        return mIsMediaHmiVisible;
    }

    /**
     * @brief   This method is called to get the current station details.
     * @return  StationInfo : Return the current station info.
     */
    public StationInfo getStationInfoForDiag() {
        return mStationInfoForDiag;
    }

    /**
     * @brief   This method is called to set the current station details.
     * @param   stationInfoForDiag : Current station info.
     */
    public void setStationInfoForDiag(StationInfo stationInfoForDiag) {
        mStationInfoForDiag = stationInfoForDiag;
    }

    /**
     * @brief  Method to convert return values from radio framework to return values of radio service.
     * @param  frameworkValue : return value received from radio framework.
     * @return int : returns return value defined in radio service.
     */
    public int convertToRadioServiceReturnValue(int frameworkValue) {
        TraceLog.entryLog();
        int returnValue;
        switch (frameworkValue) {
            case RadioCommon.STATUS_OK:
                returnValue = RadioConstants.DiagRequestResult.DIAG_REQUEST_RESULT_SUCCESS;
                break;

            case RadioCommon.STATUS_ERROR:
                returnValue = RadioConstants.DiagRequestResult.DIAG_REQUEST_RESULT_FAILED;
                break;

            case RadioCommon.STATUS_PERMISSION_DENIED:
                returnValue = RadioConstants.DiagRequestResult.DIAG_REQUEST_RESULT_FAILED;
                break;

            case RadioCommon.STATUS_BAD_VALUE:
                returnValue = RadioConstants.DiagRequestResult.DIAG_REQUEST_RESULT_ERR_PARAM;
                break;

            case  RadioCommon.STATUS_DEAD_OBJECT:
                returnValue = RadioConstants.DiagRequestResult.DIAG_REQUEST_RESULT_FAILED;
                break;

            case RadioCommon.STATUS_INVALID_OPERATION:
                returnValue = RadioConstants.DiagRequestResult.DIAG_REQUEST_RESULT_FAILED;
                break;

            case RadioCommon.STATUS_TIMED_OUT:
                returnValue = RadioConstants.DiagRequestResult.DIAG_REQUEST_RESULT_FAILED;
                break;

            case  RadioCommon.STATUS_UNSUPPORTED:
                returnValue = RadioConstants.DiagRequestResult.DIAG_REQUEST_RESULT_ERR_NOTSUPPORT;
                break;

            default:
                returnValue = frameworkValue;
                break;
        }
        TraceLog.exitLog();
        return returnValue;
    }

    /**
     * @brief  Method to map the current region from FSS to Radio service.
     * @param  region : region from FSS.
     * @return int : mapped region.
     */
    public int mapCurrentRegion(int region) {
        TraceLog.entryLog();
        int returnValue;
        mLogUtility.info(RadioServiceLogIds.RADIO_SRV_FS_SRV_GET_FSS_REGION, region);
        switch (region) {
            case RadioConstants.FssRegion.REGION_FSS_EUROPE:
                returnValue = RadioConstants.Region.REGION_VENDOR_EUROPE;
                break;

            case RadioConstants.FssRegion.REGION_FSS_NORTH_AMERICA:
                returnValue = RadioConstants.Region.REGION_VENDOR_NORTH_AMERICA;
                break;

            case RadioConstants.FssRegion.REGION_FSS_SOUTH_AMERICA:
                returnValue = RadioConstants.Region.REGION_VENDOR_SOUTH_AMERICA;
                break;

            case RadioConstants.FssRegion.REGION_FSS_AUSTRALIA:
                returnValue = RadioConstants.Region.REGION_VENDOR_AUSTRALIA;
                break;

            case RadioConstants.FssRegion.REGION_FSS_ROW:
            case RadioConstants.FssRegion.REGION_FSS_UAE:
            case RadioConstants.FssRegion.REGION_FSS_SAUDI_ARABIA:
                returnValue = RadioConstants.Region.REGION_VENDOR_ROW;
                break;

            case RadioConstants.FssRegion.REGION_FSS_JAPAN:
                returnValue = RadioConstants.Region.REGION_VENDOR_JAPAN;
                break;

            case RadioConstants.FssRegion.REGION_FSS_CHINA:
                returnValue = RadioConstants.Region.REGION_VENDOR_CHINA;
                break;

            case RadioConstants.FssRegion.REGION_FSS_SOUTH_KOREA:
                returnValue = RadioConstants.Region.REGION_VENDOR_SOUTH_KOREA;
                break;

            case RadioConstants.FssRegion.REGION_FSS_BRAZIL:
                returnValue = RadioConstants.Region.REGION_VENDOR_BRAZIL;
                break;

            default:
                returnValue = RadioConstants.INVALID_VALUE;
                break;
        }
        mLogUtility.info(RadioServiceLogIds.RADIO_SRV_FS_SRV_GET_MAPPED_FSS_REGION, returnValue);
        TraceLog.exitLog();
        return returnValue;
    }

    /**
     * @brief  Method to return array containing kind constants radio service accessing from
     *         system setting service.
     * @return int[] : kind constants array.
     */
    public int[] radioSettingsKindConstants() {
        TraceLog.entryLog();
        int[] kindConstantArray = {SysInterfaceConstant.Kind.RADIO_TRAFFIC_ANNOUNCEMENT_REQ,
            SysInterfaceConstant.Kind.RADIO_DAB_ANNOUNCEMENT_REQ,
            SysInterfaceConstant.Kind.RADIO_ALTERNATIVE_FREQUENCY_REQ,
            SysInterfaceConstant.Kind.RADIO_REGIONAL_REQ,
            SysInterfaceConstant.Kind.RADIO_DAB_ALARM_REQ,
            SysInterfaceConstant.Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_REQ,
            SysInterfaceConstant.Kind.RADIO_DAB_FINANCIAL_REPORT_REQ,
            SysInterfaceConstant.Kind.RADIO_DAB_NEWS_FLASH_REQ,
            SysInterfaceConstant.Kind.RADIO_DAB_PROGRAM_INFORMATION_REQ,
            SysInterfaceConstant.Kind.RADIO_DAB_SPECIAL_EVENT_REQ,
            SysInterfaceConstant.Kind.RADIO_DAB_SPORT_REPORT_REQ,
            SysInterfaceConstant.Kind.RADIO_DAB_TRANSPORT_FLASH_REQ,
            SysInterfaceConstant.Kind.RADIO_DAB_WARNING_ANNOUNCEMENT_REQ,
            SysInterfaceConstant.Kind.RADIO_DAB_WEATHER_FLASH_REQ,
            SysInterfaceConstant.Kind.RADIO_DAB_ROAD_TRAFFIC_FLASH_REQ,
            SysInterfaceConstant.Kind.RADIO_DAB_SELECT_ALL_REQ,
            SysInterfaceConstant.Kind.RADIO_DAB_ANNOUNCEMENT_CATEGORIES,
            SysInterfaceConstant.Kind.RADIO_SET_UP,
            SysInterfaceConstant.Kind.SYSTEM_SETTING_SERVICE_READY,
            SysInterfaceConstant.Kind.RADIO_EMERGENCY_ALARM_REQ,
            SysInterfaceConstant.Kind.FORMAT_12_24,
            SysInterfaceConstant.Kind.RADIO_DAB_SLIDESHOW_REQ,
        };
        TraceLog.exitLog();
        return kindConstantArray;
    }

    /**
     * @brief  Method to get PhaseDiversity status.
     * @return int: returns the PhaseDiversity status.
     */
    public int getPhaseDiversityStatus() {
        return mPhaseDiversityStatus;
    }

    /**
     * @brief Method to set PhaseDiversity status.
     * @param status : PhaseDiversity status.
     */
    public void setPhaseDiversityStatus(int status) {
        mPhaseDiversityStatus = status;
    }

    /**
     * @brief  Method to get current mode.
     * @return int: returns the current Diag/Eng mode.
     */
    public int getDiagEngModeStatus() {
        return mDiagEngMode;
    }

    /**
     * @brief Method to set current mode.
     * @param mode : Diag/Eng mode.
     */
    public void setDiagEngModeStatus(int mode) {
        mDiagEngMode = mode;
    }

    /**
     * @brief  Method to get scan progress.
     * @return int : returns scan progress.
     */
    public int getScanProgress() {
        return mScanProgress;
    }

    /**
     * @brief Method to set scan progress.
     * @param scanProgress : scan progress in percentage.
     */
    public void setScanProgress(int scanProgress) {
        mScanProgress = scanProgress;
    }

    /**
     * @brief  Method to get the current preset index to highlight
     * @return int : Returns the current preset index
     */
    public int getPresetHighlightIndex() {
        return mHighlightIndex;
    }

    /**
     * @brief Method to set the current preset index to highlight
     * @param index : Preset index.
     */
    public void setPresetHighlightIndex(int index) {
        mHighlightIndex = index;
    }

    /**
     * @brief  Method to get Am settings information.
     * @return AmSettingInfo : returns Am settings information.
     */
    public AmSettingInfo getAmSettingInfo() {
        return mAmSettingInfo;
    }

    /**
     * @brief Method to set Am settings information.
     * @param amSettingInfo : instance of AmSettingsInfo.
     */
    public void setAmSettingInfo(AmSettingInfo amSettingInfo) {
        mAmSettingInfo = amSettingInfo;
    }

    /**
     * @brief  Method to get Fm setting information.
     * @return FmSettingInfo : returns Fm setting information.
     */
    public FmSettingInfo getFmSettingInfo() {
        return mFmSettingInfo;
    }

    /**
     * @brief Method to set fm settings information.
     * @param fmSettingInfo : instance of FmSettingsInfo.
     */
    public void setFmSettingInfo(FmSettingInfo fmSettingInfo) {
        mFmSettingInfo = fmSettingInfo;
    }

    /**
     * @brief  Method to get service connection status.
     * @return boolean : returns service connection status.
     */
    public boolean  getServiceConnectionStatus() {
        return mServiceConnectionStatus;
    }

    /**
     * @brief Method to set service connection status.
     * @param serviceConnectionStatus : service connection status.
     */
    public void setServiceConnectionStatus(boolean serviceConnectionStatus) {
        mServiceConnectionStatus = serviceConnectionStatus;
    }

    /**
     * @brief  Method to get announcement status.
     * @return boolean : returns announcement active status.
     */
    public boolean getAnnouncementStatus() {
        return mAnnouncementStatus;
    }

    /**
     * @brief Method to set announcement active status.
     * @param announcementStatus : announcement active status.
     */
    public void setAnnouncementStatus(boolean announcementStatus) {
        mAnnouncementStatus = announcementStatus;
    }

    /**
     * @brief  Method to get announcement play status.
     * @return int : returns announcement play status.
     */
    public int getAnnouncementPlayStatus() {
        return mAnnouncementPlayStatus;
    }

    /**
     * @brief Method to set announcement play status.
     * @param announcementPlayStatus : announcement play status.
     */
    public void setAnnouncementPlayStatus(int announcementPlayStatus) {
        mAnnouncementPlayStatus = announcementPlayStatus;
    }

    /**
     * @brief  Method to get announcement type.
     * @return int : returns announcement type.
     */
    public int getAnnouncementType() {
        return mAnnouncementType;
    }

    /**
     * @brief Method to set announcement type.
     * @param announcementType : announcement type.
     */
    public void setAnnouncementType(int announcementType) {
        mAnnouncementType = announcementType;
    }

    /**
     * @brief  Method to get region from country code.
     * @return int : Returns region.
     */
    public int getRegionFromProxiCountryCode() {
        TraceLog.entryLog();
        int region = getCurrentRegion();
        TraceLog.exitLog();
        return region;
    }

    /**
     * @brief  Method to get market area.
     * @return int : returns market area.
     */
    public int getMarketArea() {
        return mMarketArea;
    }

    /**
     * @brief Method to set market area.
     * @param marketArea : market area.
     */
    public void setMarketArea(int marketArea) {
        mMarketArea = marketArea;
    }

    /**
     * @brief  Method to get Vehicle model String.
     * @return String : return Vehicle model String.
     */
    public String getVehicleModelString() {
        return mVehicleModelString;
    }

    /**
     * @brief Method to set Vehicle model String.
     * @param vehicleModelString : Vehicle model String.
     */
    public void setVehicleModelString(String vehicleModelString) {
        mVehicleModelString = vehicleModelString;
    }

    /**
     * @brief  Method used to get RadioService Context
     * @return Context : context object
     */
    public Context getContext() {
        return mContext;
    }

    /**
     * @brief  Method used to set RadioService Context
     * @param context : context value
     */
    public void setContext(Context context) {
        mContext = context;
    }

    /**
     * @brief  Method to get country code.
     * @return int : returns country code.
     */
    public int getCountryCode() {
        return mCountryCode;
    }

    /**
     * @brief Method to set country code.
     * @param countryCode : country code.
     */
    public void setCountryCode(int countryCode) {
        mCountryCode = countryCode;
    }

    /**
     * @brief Method to get call active status
     * @return mCallActiveStatus : call active status
     */
    public boolean getCallStatus() {
        return mCallActiveStatus;
    }

    /**
     * @brief Method to set call active status
     * @param mCallActiveStatus : call status
     */
    public void setCallStatus(boolean mCallActiveStatus) {
        this.mCallActiveStatus = mCallActiveStatus;
    }

    /**
     * @brief Method to get mute status
     * @return mMuteState : mute state
     */
    public int getMuteState() {
        return mMuteState;
    }

    /**
     * @brief Method to set mute status
     * @param mMuteState : mute state
     */
    public void setMuteState(int mMuteState) {
        this.mMuteState = mMuteState;
    }

    /**
     * @brief Method to get the scanning progress status
     * @return int : status of scan progress
     */
    public int getScanProgressOnGoing() {
        return mScanProgressOnGoing;
    }

    /**
     * @brief Method to set the scan progress status
     * @param mScanProgressOnGoing : status of scan progress
     */
    public void setScanProgressOnGoing(int mScanProgressOnGoing) {
        this.mScanProgressOnGoing = mScanProgressOnGoing;
    }

    /**
     * @brief Method to set true for find the lowest preset index.
     * @param presetButtonPressStatus : preset item pressed status.
     */
    public void setFindLowestHighlightIndexStatus(boolean presetButtonPressStatus) {
        this.mIsLowestPresetItem =  presetButtonPressStatus;
    }

    /**
     * @brief Method to set true for find the band change status.
     * @param bandChange : band change status.
     */
    public void setBandChangeStatus(boolean bandChange) {
        this.mBandChange =  bandChange;
    }

    /**
     * @brief Method to find the band change status.
     * @return boolean : band change status.
     */
    public boolean getBandChangeStatus() {
        return mBandChange;
    }

    /**
     * @brief Method to set true for find the initRadioStartupSeq status.
     * @param initRadioStartupSeq : initRadioStartupSeq status.
     */
    public void setInitRadioStartupSeqStatus(boolean initRadioStartupSeq) {
        this.mInitRadioStartupSeq = initRadioStartupSeq;
    }

    /**
     * @return boolean : initRadioStartupSeq status.
     * @brief Method to find the initRadioStartupSeq status.
     */
    public boolean getInitRadioStartupSeqStatus() {
        return mInitRadioStartupSeq;
    }

    /**
     * @brief  Method to get true for find the lowest preset index.
     * @return boolean : preset item pressed status.
     */
    public boolean getFindLowestHighlightIndexStatus() {
        return mIsLowestPresetItem;
    }

    /*
     * @brief  Method to find the call status whether active or not.
     * @return EPhoneCallState : status of call.
     */
    public EPhoneCallState getPhoneCallActiveState() {
        return mPhoneCallActiveState;
    }

    /**
     * @brief Method to set the call status whether active or not.
     * @param phoneCallActiveState : status of call.
     */
    public void setPhoneCallActiveState(EPhoneCallState phoneCallActiveState) {
        this.mPhoneCallActiveState = phoneCallActiveState;
    }

    /**
     * @brief  Method to get announcement source id.
     * @param  announcementType : playing announcement type.
     * @param  serviceId : playing announcement service id.
     * @return int : announcement source id.
     */
    public int getAnnouncementId(int announcementType, RadioManager.ServiceId serviceId) {
        int announcementAudioSourceId;
        switch (announcementType) {
            case RadioAnnouncement.TYPE_RDS_PTY_ALARM:
                if (isSameStation(serviceId, getActiveServiceId())) {
                    announcementAudioSourceId = RadioConstants.AnnouncementIds
                            .AUDIOSOURCE_ID_ENT_TA_SELF_RDS_PTY_ALARM;
                } else {
                    announcementAudioSourceId = RadioConstants.AnnouncementIds
                            .AUDIOSOURCE_ID_ENT_TA_OTHER_RDS_PTY_ALARM;
                }
                break;

            case RadioAnnouncement.TYPE_RDS_TRAFFIC:
                if (isSameStation(serviceId, getActiveServiceId())) {
                    announcementAudioSourceId = RadioConstants.AnnouncementIds
                            .AUDIOSOURCE_ID_ENT_TA_SELF_RDS_TRAFFIC;
                } else {
                    announcementAudioSourceId = RadioConstants.AnnouncementIds
                            .AUDIOSOURCE_ID_ENT_TA_OTHER_RDS_TRAFFIC;
                }
                break;

            case RadioAnnouncement.TYPE_DAB_ALARM:
                if (isSameStation(serviceId, getActiveServiceId())) {
                    announcementAudioSourceId = RadioConstants.AnnouncementIds
                            .AUDIOSOURCE_ID_ENT_TA_SELF_DAB_ALARM;
                } else {
                    announcementAudioSourceId = RadioConstants.AnnouncementIds
                            .AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_ALARM;
                }
                break;

            case RadioAnnouncement.TYPE_DAB_ROAD_TRAFFIC_FLASH:
                if (isSameStation(serviceId, getActiveServiceId())) {
                    announcementAudioSourceId = RadioConstants.AnnouncementIds
                            .AUDIOSOURCE_ID_ENT_TA_SELF_DAB_ROAD_TRAFFIC_FLASH;
                } else {
                    announcementAudioSourceId = RadioConstants.AnnouncementIds
                            .AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_ROAD_TRAFFIC_FLASH;
                }
                break;

            case RadioAnnouncement.TYPE_DAB_TRANSPORT_FLASH:
                if (isSameStation(serviceId, getActiveServiceId())) {
                    announcementAudioSourceId = RadioConstants.AnnouncementIds
                            .AUDIOSOURCE_ID_ENT_TA_SELF_DAB_TRANSPORT_FLASH;
                } else {
                    announcementAudioSourceId = RadioConstants.AnnouncementIds
                            .AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_TRANSPORT_FLASH;
                }
                break;

            case RadioAnnouncement.TYPE_DAB_WARNING_AND_SERVICE:
                if (isSameStation(serviceId, getActiveServiceId())) {
                    announcementAudioSourceId = RadioConstants.AnnouncementIds
                            .AUDIOSOURCE_ID_ENT_TA_SELF_DAB_WARNING_AND_SERVICE;
                } else {
                    announcementAudioSourceId = RadioConstants.AnnouncementIds
                            .AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_WARNING_AND_SERVICE;
                }
                break;

            case RadioAnnouncement.TYPE_DAB_NEWS_FLASH:
                if (isSameStation(serviceId, getActiveServiceId())) {
                    announcementAudioSourceId = RadioConstants.AnnouncementIds
                            .AUDIOSOURCE_ID_ENT_TA_SELF_DAB_NEWS_FLASH;
                } else {
                    announcementAudioSourceId = RadioConstants.AnnouncementIds
                            .AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_NEWS_FLASH;
                }
                break;

            case RadioAnnouncement.TYPE_DAB_AREA_WEATHER_FLASH:
                if (isSameStation(serviceId, getActiveServiceId())) {
                    announcementAudioSourceId = RadioConstants.AnnouncementIds
                            .AUDIOSOURCE_ID_ENT_TA_SELF_DAB_AREA_WEATHER_FLASH;
                } else {
                    announcementAudioSourceId = RadioConstants.AnnouncementIds
                            .AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_AREA_WEATHER_FLASH;
                }
                break;

            case RadioAnnouncement.TYPE_DAB_EVENT_ANNOUNCEMENTS:
                if (isSameStation(serviceId, getActiveServiceId())) {
                    announcementAudioSourceId = RadioConstants.AnnouncementIds
                            .AUDIOSOURCE_ID_ENT_TA_SELF_DAB_EVENT_ANNOUNCEMENTS;
                } else {
                    announcementAudioSourceId = RadioConstants.AnnouncementIds
                            .AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_EVENT_ANNOUNCEMENTS;
                }
                break;

            case RadioAnnouncement.TYPE_DAB_SPECIAL_EVENT:
                if (isSameStation(serviceId, getActiveServiceId())) {
                    announcementAudioSourceId = RadioConstants.AnnouncementIds
                            .AUDIOSOURCE_ID_ENT_TA_SELF_DAB_SPECIAL_EVENT;
                } else {
                    announcementAudioSourceId = RadioConstants.AnnouncementIds
                            .AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_SPECIAL_EVENT;
                }
                break;

            case RadioAnnouncement.TYPE_DAB_PROGRAM_INFORMATION:
                if (isSameStation(serviceId, getActiveServiceId())) {
                    announcementAudioSourceId = RadioConstants.AnnouncementIds
                            .AUDIOSOURCE_ID_ENT_TA_SELF_DAB_PROGRAM_INFORMATION;
                } else {
                    announcementAudioSourceId = RadioConstants.AnnouncementIds
                            .AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_PROGRAM_INFORMATION;
                }
                break;

            case RadioAnnouncement.TYPE_DAB_SPORT_REPORT:
                if (isSameStation(serviceId, getActiveServiceId())) {
                    announcementAudioSourceId = RadioConstants.AnnouncementIds
                            .AUDIOSOURCE_ID_ENT_TA_SELF_DAB_SPORT_REPORT;
                } else {
                    announcementAudioSourceId = RadioConstants.AnnouncementIds
                            .AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_SPORT_REPORT;
                }
                break;

            case RadioAnnouncement.TYPE_DAB_FIANANCIAL_REPORT:
                if (isSameStation(serviceId, getActiveServiceId())) {
                    announcementAudioSourceId = RadioConstants.AnnouncementIds
                            .AUDIOSOURCE_ID_ENT_TA_SELF_DAB_FIANANCIAL_REPORT;
                } else {
                    announcementAudioSourceId = RadioConstants.AnnouncementIds
                            .AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_FIANANCIAL_REPORT;
                }
                break;

            default:
                if (isSameStation(serviceId, getActiveServiceId())) {
                    announcementAudioSourceId = RadioConstants.AnnouncementIds
                            .AUDIOSOURCE_ID_ENT_TA_SELF_RDS_PTY_ALARM;
                } else {
                    announcementAudioSourceId = RadioConstants.AnnouncementIds
                            .AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_ALARM;
                }
                break;
        }
        return announcementAudioSourceId;
    }

    /**
     * @brief  Method to identify the current station.
     * @param  newServiceId : request station service id.
     * @param  currentServiceId : playing station service id.
     * @return boolean : status of same station.
     */
    public boolean isSameStation(RadioManager.ServiceId newServiceId,
                                 RadioManager.ServiceId currentServiceId) {
        boolean isSameStation = false;
        if (newServiceId != null && currentServiceId != null) {
            if ((newServiceId.getPhysicalId() == currentServiceId.getPhysicalId())
                    && (newServiceId.getLogicalId() == currentServiceId.getLogicalId())
                    && (newServiceId.getBand() == currentServiceId.getBand())
                    && (RadioCommonInfo.getInstance().isRadioSource())) {
                isSameStation = true;
            }
            TraceLog.log(Log.INFO, RadioConstants.TAG,
                    "announcement phyId: " + newServiceId.getPhysicalId()
                    + " current phyId:" + currentServiceId.getPhysicalId()
                    + " announcement logId: " + newServiceId.getLogicalId()
                    + " current logId: " + currentServiceId.getLogicalId()
                    + " announcement band: " + newServiceId.getBand()
                    + " current band: " + currentServiceId.getBand()
                    + " isRadio: " + RadioCommonInfo.getInstance().isRadioSource()
                    + " isSamestation: " + isSameStation);
        } else {
            mLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG, "serviceId instance is null");
        }
        return isSameStation;
    }

    /**
     * @brief  Method to identify the announcement station.
     * @param  oldAnnouncement : Previously notified announcement.
     * @param  newAnnouncement : New notified announcement.
     * @return boolean : status of same announcement.
     */
    public boolean isSameAnnouncement(AnnouncementInfo oldAnnouncement, AnnouncementInfo newAnnouncement) {
        boolean isSameAnnouncement = false;
        if (oldAnnouncement != null && newAnnouncement != null) {
            StationIdInfo oldStationIdInfo = oldAnnouncement.getStationInfo().getId();
            StationIdInfo newStationIdInfo = newAnnouncement.getStationInfo().getId();
            if (oldAnnouncement.getType() == newAnnouncement.getType()
                    && (oldStationIdInfo.getPhysicalid() == newStationIdInfo.getPhysicalid())
                    && (oldStationIdInfo.getLogicalid() == newStationIdInfo.getLogicalid())
                    && (oldStationIdInfo.getBand() == newStationIdInfo.getBand())) {
                isSameAnnouncement = true;
            }
        } else {
            mLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG,
                    "oldAnnouncement and newAnnouncement instances is null");
        }
        return isSameAnnouncement;
    }

    /**
     * @brief  This method is called to store all announcements.
     * @param  collection : Collection of radio announcements.
     * @return list : Return AnnouncementInfo list.
     */
    public List<AnnouncementInfo> storeAnnouncements(Collection<RadioAnnouncement> collection) {
        TraceLog.entryLog();
        List<AnnouncementInfo> announcementList = new ArrayList<>();
        if (collection != null && collection.size() != RadioConstants.ZERO_VALUE) {
            for (RadioAnnouncement radioAnnouncement : collection) {
                ProgramSelector selector = radioAnnouncement.getSelector();
                AnnouncementInfo announcementInfo = new AnnouncementInfo();
                StationInfo stationInfo = new StationInfo();
                RadioManager.ServiceId serviceId = RadioManager.ServiceId.createSelectorServiceId(selector);
                stationInfo.setId(RadioObjectConverter.getInstance().convertToStationIdInfo(serviceId));
                announcementInfo.setStationInfo(stationInfo);
                announcementInfo.setType(radioAnnouncement.getType());
                announcementList.add(announcementInfo);
            }
        }
        TraceLog.exitLog();
        return announcementList;
    }

    /**
     * @brief  This method is called to check announcements are same priority or not.
     * @param  announcementInfoList : List of radio announcements.
     * @return boolean : Status of priority.
     */
    public boolean isDifferentPriorityAnnouncement(List<AnnouncementInfo> announcementInfoList) {
        TraceLog.entryLog();
        boolean isDifferentPriority = false;
        int firstAnnouncementType = announcementInfoList.get(RadioConstants.ZERO_VALUE).getType();
        int secondAnnouncementType = announcementInfoList.get(RadioConstants.ONE_VALUE).getType();
        if ((secondAnnouncementType == RadioAnnouncement.TYPE_DAB_ALARM
                || secondAnnouncementType == RadioAnnouncement.TYPE_RDS_PTY_ALARM)
                && (firstAnnouncementType != RadioAnnouncement.TYPE_DAB_ALARM
                && firstAnnouncementType != RadioAnnouncement.TYPE_RDS_PTY_ALARM)) {
            // Change announcement required here.
            isDifferentPriority = true;
        } else if ((firstAnnouncementType == RadioAnnouncement.TYPE_DAB_ALARM
                || firstAnnouncementType == RadioAnnouncement.TYPE_RDS_PTY_ALARM)
                && (secondAnnouncementType != RadioAnnouncement.TYPE_DAB_ALARM
                && secondAnnouncementType != RadioAnnouncement.TYPE_RDS_PTY_ALARM)) {
            // Change announcement required here.
            isDifferentPriority = true;
        } else {
            throw new IllegalStateException();
        }
        TraceLog.log(Log.INFO, RadioConstants.TAG, "isDifferentPriorityAnnouncement: " + isDifferentPriority);
        TraceLog.exitLog();
        return isDifferentPriority;
    }

    /**
     * @brief Method to get Audio Repetition value.
     * @return int : returns AudioRepetition present/absent.
     */
    public int getAudioRepetition() {
        return mAudioRepetition;
    }

    /**
     * @brief Method to set Audio Repetition value.
     * @param mAudioRepetition : AudioRepetition present/absent.
     */
    public void setAudioRepetition(int mAudioRepetition) {
        this.mAudioRepetition = mAudioRepetition;
    }

    /**
     * Method to return Region wise DAB channel values
     * @param regionCode : Region code
     * @return int: Channel map
     */
    public HashMap<Integer, String> getChannelMap(int regionCode) {
        HashMap<Integer, String> channelMap = new HashMap<>();
        if (regionCode == RadioConstants.Region.REGION_VENDOR_ROW) {
            channelMap = mDabChannelMapRow;
        } else if (regionCode == RadioConstants.Region.REGION_VENDOR_AUSTRALIA) {
            channelMap = mDabChannelMapAustralia;
        } else if (regionCode == RadioConstants.Region.REGION_VENDOR_EUROPE) {
            channelMap = mDabChannelMapEurope;
        } else {
            mLogUtility.info(RadioServiceLogIds.RADIO_OBJECT_REFERENCE_NOT_NULL, "Invalid regionCode");
        }
        return channelMap;
    }

    /**
     * Method to update hash map variables for DAB channel values
     */
    private void setupChannelMap() {
        //Update DAB channel map for Europe region
        mDabChannelMapEurope.put(RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_1,
                RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_1);
        mDabChannelMapEurope.put(RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_2,
                RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_2);
        mDabChannelMapEurope.put(RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_3,
                RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_3);
        mDabChannelMapEurope.put(RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_4,
                RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_4);
        mDabChannelMapEurope.put(RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_5,
                RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_5);
        mDabChannelMapEurope.put(RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_6,
                RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_6);
        mDabChannelMapEurope.put(RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_7,
                RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_7);
        mDabChannelMapEurope.put(RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_8,
                RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_8);
        mDabChannelMapEurope.put(RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_9,
                RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_9);
        mDabChannelMapEurope.put(RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_10,
                RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_10);
        mDabChannelMapEurope.put(RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_11,
                RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_11);
        mDabChannelMapEurope.put(RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_12,
                RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_12);
        mDabChannelMapEurope.put(RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_13,
                RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_13);
        mDabChannelMapEurope.put(RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_14,
                RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_14);
        mDabChannelMapEurope.put(RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_15,
                RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_15);
        mDabChannelMapEurope.put(RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_16,
                RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_16);
        mDabChannelMapEurope.put(RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_17,
                RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_17);
        mDabChannelMapEurope.put(RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_18,
                RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_18);
        mDabChannelMapEurope.put(RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_19,
                RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_19);
        mDabChannelMapEurope.put(RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_20,
                RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_20);
        mDabChannelMapEurope.put(RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_21,
                RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_21);
        mDabChannelMapEurope.put(RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_22,
                RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_22);
        mDabChannelMapEurope.put(RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_23,
                RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_23);
        mDabChannelMapEurope.put(RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_24,
                RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_24);
        mDabChannelMapEurope.put(RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_25,
                RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_25);
        mDabChannelMapEurope.put(RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_26,
                RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_26);
        mDabChannelMapEurope.put(RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_27,
                RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_27);
        mDabChannelMapEurope.put(RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_28,
                RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_28);
        mDabChannelMapEurope.put(RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_29,
                RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_29);
        mDabChannelMapEurope.put(RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_30,
                RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_30);
        mDabChannelMapEurope.put(RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_31,
                RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_31);
        mDabChannelMapEurope.put(RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_32,
                RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_32);
        mDabChannelMapEurope.put(RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_33,
                RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_33);
        mDabChannelMapEurope.put(RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_34,
                RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_34);
        mDabChannelMapEurope.put(RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_35,
                RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_35);
        mDabChannelMapEurope.put(RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_36,
                RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_36);
        mDabChannelMapEurope.put(RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_37,
                RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_37);
        mDabChannelMapEurope.put(RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_38,
                RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_38);
        mDabChannelMapEurope.put(RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_39,
                RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_39);
        mDabChannelMapEurope.put(RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_40,
                RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_40);
        mDabChannelMapEurope.put(RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_41,
                RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_41);

        //Update DAB channel map for ROW region
        mDabChannelMapRow.put(RadioConstants.DabChannelFrequency.ROW_CHANNEL_FREQUENCY_1,
                RadioConstants.DabChannelFrequencyLabel.ROW_CHANNEL_FREQUENCY_LABEL_1);
        mDabChannelMapRow.put(RadioConstants.DabChannelFrequency.ROW_CHANNEL_FREQUENCY_2,
                RadioConstants.DabChannelFrequencyLabel.ROW_CHANNEL_FREQUENCY_LABEL_2);
        mDabChannelMapRow.put(RadioConstants.DabChannelFrequency.ROW_CHANNEL_FREQUENCY_3,
                RadioConstants.DabChannelFrequencyLabel.ROW_CHANNEL_FREQUENCY_LABEL_3);
        mDabChannelMapRow.put(RadioConstants.DabChannelFrequency.ROW_CHANNEL_FREQUENCY_4,
                RadioConstants.DabChannelFrequencyLabel.ROW_CHANNEL_FREQUENCY_LABEL_4);
        mDabChannelMapRow.put(RadioConstants.DabChannelFrequency.ROW_CHANNEL_FREQUENCY_5,
                RadioConstants.DabChannelFrequencyLabel.ROW_CHANNEL_FREQUENCY_LABEL_5);
        mDabChannelMapRow.put(RadioConstants.DabChannelFrequency.ROW_CHANNEL_FREQUENCY_6,
                RadioConstants.DabChannelFrequencyLabel.ROW_CHANNEL_FREQUENCY_LABEL_6);
        mDabChannelMapRow.put(RadioConstants.DabChannelFrequency.ROW_CHANNEL_FREQUENCY_7,
                RadioConstants.DabChannelFrequencyLabel.ROW_CHANNEL_FREQUENCY_LABEL_7);
        mDabChannelMapRow.put(RadioConstants.DabChannelFrequency.ROW_CHANNEL_FREQUENCY_8,
                RadioConstants.DabChannelFrequencyLabel.ROW_CHANNEL_FREQUENCY_LABEL_8);
        mDabChannelMapRow.put(RadioConstants.DabChannelFrequency.ROW_CHANNEL_FREQUENCY_9,
                RadioConstants.DabChannelFrequencyLabel.ROW_CHANNEL_FREQUENCY_LABEL_9);
        mDabChannelMapRow.put(RadioConstants.DabChannelFrequency.ROW_CHANNEL_FREQUENCY_10,
                RadioConstants.DabChannelFrequencyLabel.ROW_CHANNEL_FREQUENCY_LABEL_10);
        mDabChannelMapRow.put(RadioConstants.DabChannelFrequency.ROW_CHANNEL_FREQUENCY_11,
                RadioConstants.DabChannelFrequencyLabel.ROW_CHANNEL_FREQUENCY_LABEL_11);
        mDabChannelMapRow.put(RadioConstants.DabChannelFrequency.ROW_CHANNEL_FREQUENCY_12,
                RadioConstants.DabChannelFrequencyLabel.ROW_CHANNEL_FREQUENCY_LABEL_12);
        mDabChannelMapRow.put(RadioConstants.DabChannelFrequency.ROW_CHANNEL_FREQUENCY_13,
                RadioConstants.DabChannelFrequencyLabel.ROW_CHANNEL_FREQUENCY_LABEL_13);
        mDabChannelMapRow.put(RadioConstants.DabChannelFrequency.ROW_CHANNEL_FREQUENCY_14,
                RadioConstants.DabChannelFrequencyLabel.ROW_CHANNEL_FREQUENCY_LABEL_14);
        mDabChannelMapRow.put(RadioConstants.DabChannelFrequency.ROW_CHANNEL_FREQUENCY_15,
                RadioConstants.DabChannelFrequencyLabel.ROW_CHANNEL_FREQUENCY_LABEL_15);
        mDabChannelMapRow.put(RadioConstants.DabChannelFrequency.ROW_CHANNEL_FREQUENCY_16,
                RadioConstants.DabChannelFrequencyLabel.ROW_CHANNEL_FREQUENCY_LABEL_16);
        mDabChannelMapRow.put(RadioConstants.DabChannelFrequency.ROW_CHANNEL_FREQUENCY_17,
                RadioConstants.DabChannelFrequencyLabel.ROW_CHANNEL_FREQUENCY_LABEL_17);
        mDabChannelMapRow.put(RadioConstants.DabChannelFrequency.ROW_CHANNEL_FREQUENCY_18,
                RadioConstants.DabChannelFrequencyLabel.ROW_CHANNEL_FREQUENCY_LABEL_18);
        mDabChannelMapRow.put(RadioConstants.DabChannelFrequency.ROW_CHANNEL_FREQUENCY_19,
                RadioConstants.DabChannelFrequencyLabel.ROW_CHANNEL_FREQUENCY_LABEL_19);
        mDabChannelMapRow.put(RadioConstants.DabChannelFrequency.ROW_CHANNEL_FREQUENCY_20,
                RadioConstants.DabChannelFrequencyLabel.ROW_CHANNEL_FREQUENCY_LABEL_20);
        mDabChannelMapRow.put(RadioConstants.DabChannelFrequency.ROW_CHANNEL_FREQUENCY_21,
                RadioConstants.DabChannelFrequencyLabel.ROW_CHANNEL_FREQUENCY_LABEL_21);

        //Update DAB channel map for Australia region
        mDabChannelMapAustralia.put(RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_1,
                RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_1);
        mDabChannelMapAustralia.put(RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_2,
                RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_2);
        mDabChannelMapAustralia.put(RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_3,
                RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_3);
        mDabChannelMapAustralia.put(RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_4,
                RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_4);
        mDabChannelMapAustralia.put(RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_5,
                RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_5);
        mDabChannelMapAustralia.put(RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_6,
                RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_6);
        mDabChannelMapAustralia.put(RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_7,
                RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_7);
        mDabChannelMapAustralia.put(RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_8,
                RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_8);
        mDabChannelMapAustralia.put(RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_9,
                RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_9);
        mDabChannelMapAustralia.put(RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_10,
                RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_10);
        mDabChannelMapAustralia.put(RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_11,
                RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_11);
        mDabChannelMapAustralia.put(RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_12,
                RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_12);
        mDabChannelMapAustralia.put(RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_13,
                RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_13);
        mDabChannelMapAustralia.put(RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_14,
                RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_14);
        mDabChannelMapAustralia.put(RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_15,
                RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_15);
        mDabChannelMapAustralia.put(RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_16,
                RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_16);
        mDabChannelMapAustralia.put(RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_17,
                RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_17);
        mDabChannelMapAustralia.put(RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_18,
                RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_18);
        mDabChannelMapAustralia.put(RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_19,
                RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_19);
        mDabChannelMapAustralia.put(RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_20,
                RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_20);
        mDabChannelMapAustralia.put(RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_21,
                RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_21);
        mDabChannelMapAustralia.put(RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_22,
                RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_22);
        mDabChannelMapAustralia.put(RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_23,
                RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_23);
        mDabChannelMapAustralia.put(RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_24,
                RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_24);
        mDabChannelMapAustralia.put(RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_25,
                RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_25);
        mDabChannelMapAustralia.put(RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_26,
                RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_26);
        mDabChannelMapAustralia.put(RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_27,
                RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_27);
        mDabChannelMapAustralia.put(RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_28,
                RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_28);
        mDabChannelMapAustralia.put(RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_29,
                RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_29);
        mDabChannelMapAustralia.put(RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_30,
                RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_30);
        mDabChannelMapAustralia.put(RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_31,
                RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_31);
        mDabChannelMapAustralia.put(RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_32,
                RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_32);
        mDabChannelMapAustralia.put(RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_33,
                RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_33);
        mDabChannelMapAustralia.put(RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_34,
                RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_34);
        mDabChannelMapAustralia.put(RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_35,
                RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_35);

    }

    /**
     * @brief  Method to get system state value.
     * @return ESystemState : System state.
     */
    public ESystemState getSystemState() {
        return mSystemState;
    }

    /**
     * @brief Method to set system state value
     * @param mSystemState : system state.
     */
    public void setSystemState(ESystemState mSystemState) {
        this.mSystemState = mSystemState;
    }

    /**
     * @brief Method to set DabSettingInfo
     * @return DabSettingInfo : DabSettingInfo details.
     */
    public DabSettingInfo getDabSettingInfo() {
        return mDabSettingInfo;
    }

    /**
     * @brief Method to set DabSettingInfo
     * @param mDabSettingInfo : DabSettingInfo.
     */
    public void setDabSettingInfo(DabSettingInfo mDabSettingInfo) {
        this.mDabSettingInfo = mDabSettingInfo;
    }

    /**
     * @brief  Method to get primary station info of secondary component station.
     * @param  secondaryStation : Secondary station info.
     * @return StationInfo : Primary station info.
     */
    public StationInfo getPrimaryComponentFromSecondaryStation(StationInfo secondaryStation) {
        StationInfo primaryStation = null;
        List<StationInfo> allStationInfoList = DabManager.getInstance().getDabStationInfoList();
        for (StationInfo stationInfo : allStationInfoList) {
            if (stationInfo.getId().getPhysicalid() == secondaryStation.getPrimaryId().getPhysicalid()
                    && stationInfo.getId().getLogicalid() == secondaryStation.getPrimaryId().getLogicalid()) {
                primaryStation = stationInfo;
                break;
            }
        }
        return primaryStation;
    }

    /**
     * @brief  Method to get action during announcement.
     * @return int : Action like seek,step etc.
     */
    public int getActionDuringAnnouncement() {
        return mActionDuringAnnouncement;
    }

    /**
     * @brief Method to set action during announcement.
     * @param actionDuringAnnouncement : Action.
     */
    public void setActionDuringAnnouncement(int actionDuringAnnouncement) {
        mActionDuringAnnouncement = actionDuringAnnouncement;
    }

    /**
     * @brief  Method to get action parameters during announcement
     * @return int[] : List of parameters.
     */
    public int[] getActionParamsDuringAnnouncement() {
        return mActionParamsDuringAnnouncement.clone();
    }

    /**
     * @brief Method to set action parameters during announcement
     * @param actionParamsDuringAnnouncement : Parameters.
     */
    public void setActionParamsDuringAnnouncement(int[] actionParamsDuringAnnouncement) {
        mActionParamsDuringAnnouncement = actionParamsDuringAnnouncement.clone();
    }

    /**
     * @brief  Method to get vendor info.
     * @return VenderInfo : Object of Vendor info.
     */
    public VenderInfo getVenderInfo() {
        return mVenderInfo;
    }

    /**
     * @brief Method to set Vendor info.
     * @param venderInfo : Object of Vendor info.
     */
    public void setVenderInfo(VenderInfo venderInfo) {
        mVenderInfo = venderInfo;
    }

    /**
     * @brief  Method to get SWC fast seek status.
     * @return boolean : Status of SWC fast seek button.
     */
    public boolean getSwcFastSeekStatus() {
        return mSwcFastSeekStatus;
    }

    /**
     * @brief Method to set SWC fast seek status.
     * @param swcFastSeekStatus : Status of SWC fast seek button.
     */
    public void setSwcFastSeekStatus(boolean swcFastSeekStatus) {
        mSwcFastSeekStatus = swcFastSeekStatus;
    }

    /**
     * @brief  Method to get profile switched status.
     * @return boolean : Status of profile switched status.
     */
    public boolean getProfileSwitchedStatus() {
        return mProfileSwitchedStatus;
    }

    /**
     * @brief Method to set profile switched status.
     * @param profileSwitchedStatus : Status of profile switched status.
     */
    public void setProfileSwitchedStatus(boolean profileSwitchedStatus) {
        mProfileSwitchedStatus = profileSwitchedStatus;
    }

    /**
     * @brief  Method used to update current station index
     * @param  stationInfo : Current station info
     * @param  type        : Type check
     */
    public int getCurrentStationIndex(StationInfo stationInfo, String type) {
        TraceLog.entryLog();
        int currentIndex = RadioConstants.ZERO_VALUE;
        if (stationInfo != null) {
            List<StationInfo> dabStationList = DabManager.getInstance().getDabStationInfoList();
            if (!dabStationList.isEmpty()) {
                currentIndex = getCurrentIndex(stationInfo);
                if (type.equals(RadioConstants.SEEK_UP)
                        && currentIndex == RadioConstants.INVALID_VALUE) {
                    currentIndex = dabStationList.size() - RadioConstants.ONE_VALUE;
                }
                TraceLog.log(Log.INFO, RadioConstants.TAG, "currentIndex: " + currentIndex);
            } else {
                TraceLog.log(Log.INFO, RadioConstants.TAG, "Stations are empty");
            }
        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG, "Station Info : NULL");
        }
        TraceLog.exitLog();
        return currentIndex;
    }

    /**
     * @brief  Method used to get current dab station index when soft seek is performed
     * @return int: Returns the current postion of station in DAB all station list
     */
    public int getDabCurrentStationPosition() {
        TraceLog.entryLog();
        int currentIndex = RadioConstants.ZERO_VALUE;
        StationInfo stationInfo = getCurrentStationInfo();
        if (stationInfo != null) {
            boolean isServiceLink =  stationInfo.isServiceLink();
            mLogUtility.info(RadioServiceDabLogIds.RADIO_COMMON_INFO_GET_DAB_CURRENT_STATION_POS_LINK_STATUS,
                    isServiceLink);
            if (isServiceLink) {
                RadioManager.ProgramInfo programInfo
                        = RadioFrameworkInterface.getInstance().getLinkProgramInformation();
                stationInfo  = RadioObjectConverter.getInstance().convertToStationInfo(programInfo);
            } else {
                TraceLog.log(Log.INFO, RadioConstants.TAG, "Not service link");
            }
            if (stationInfo != null) {
                currentIndex = getCurrentIndex(stationInfo);
            }
        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG, "Station Info : NULL");
        }
        TraceLog.exitLog();
        return currentIndex;
    }

    /**
     * @brief Method to get the previous radio band.
     * @return int : Previous band value.
     */
    public int getPreviousRadioBand() {
        return mPreviousRadioBand;
    }

    /**
     * @brief Method to set the previous radio band.
     * @param previousBand : Band value.
     */
    public void setPreviousRadioBand(int previousBand) {
        mPreviousRadioBand = previousBand;
    }

    /**
     * @brief Method to set the tuned preset station name.
     * @param stationName : Station name of preset tuned;
     */
    public void setTunedPresetStationName(String stationName) {
        mTunedPresetStationName = stationName;
    }

    /**
     * @brief Method to get the tuned preset station name.
     * @return String : Returns station name of tuned preset.
     */
    public String getTunedPresetStationName() {
        return mTunedPresetStationName;
    }

    /**
     * @brief Method to set the tuned preset station short name.
     * @param stationShortName : Station name of preset tuned;
     */
    public void setTunedPresetStationShortName(String stationShortName) {
        mTunedPresetStationShortName = stationShortName;
    }

    /**
     * @brief Method to get the tuned preset station short name.
     * @return String : Returns station short name of tuned preset.
     */
    public String getTunedPresetStationShortName() {
        return mTunedPresetStationShortName;
    }

    /**
     * @brief  Method used to get dab presence status
     * @return boolean : dab presence status
     */
    public boolean getDabPresence() {
        return mDabPresence;
    }

    /**
     * @brief  Method used to set dab presence status
     * @param mDabPresence : dab presence value
     */
    public void setDabPresence(boolean mDabPresence) {
        this.mDabPresence = mDabPresence;
    }

    /**
     * @brief  Method used to get dab presence updated status
     * @return boolean : dab presence status
     */
    public boolean getDabPresenceUpdateStatusCheck() {
        return mDabPresenceUpdateStatusCheck;
    }

    /**
     * @brief  Method used to set dab presence updated status
     * @param dabPresenceUpdateStatusCheck : dab presence value
     */
    public void setDabPresenceUpdateStatusCheck(boolean dabPresenceUpdateStatusCheck) {
        this.mDabPresenceUpdateStatusCheck = dabPresenceUpdateStatusCheck;
    }

    /**
     * @brief  Method to get status of radio personal account ready status.
     * @return boolean : Radio personal account status.
     */
    public boolean getRadioPersonalAccountStatus() {
        return mIsRadioPersonalAccountReady;
    }

    /**
     * @brief  Method to set status of radio personal account ready status.
     * @param  isRadioPersonalAccountReady : Radio personal account status.
     */
    public void setRadioPersonalAccountStatus(boolean isRadioPersonalAccountReady) {
        mIsRadioPersonalAccountReady = isRadioPersonalAccountReady;
    }

    /**
     * @brief Method to set the last mode restored status.
     * @param isLastModeRestored : Indicate the last mode restore status.
     */
    public void setIsLastModeRestored(boolean isLastModeRestored) {
        mIsLastModeRestored = isLastModeRestored;
    }

    /**
     * @brief  Method to get the last mode restored status.
     * @return boolean : Returns true if last mode is restored.
     */
    public boolean getIsLastModeRestored() {
        return mIsLastModeRestored;
    }

    /**
     * @brief Method to set the link status.
     * @param linkStatus : Value corresponding to link status.
     */
    public void setLinkStatus(boolean linkStatus) {
        mLinkStatus = linkStatus;
    }

    /**
     * @brief  Method to get the link status.
     * @return boolean : Returns the link status.
     */
    public boolean getLinkStatus() {
        return mLinkStatus;
    }

    /**
     * @brief Method to set the link enable status.
     * @param isLinkingEnabled : Value corresponding to link enable status.
     */
    public void setLinkEnableStatus(boolean isLinkingEnabled) {
        mIsLinkingEnabled = isLinkingEnabled;
    }

    /**
     * @brief  Method to get the link enable status.
     * @return boolean : Returns the link enable status.
     */
    public boolean getLinkEnableStatus() {
        return mIsLinkingEnabled;
    }

    /**
     * @brief  Method to know if current region supports FM ALARM
     * @return boolean : Returns true if current region support Fm
     */
    public boolean getIsFmSupportedRegion() {
        int region = RadioCommonInfo.getInstance()
                .getRegionFromProxiCountryCode();
        mLogUtility.info(RadioServiceDabLogIds.REGION_STATUS, "FM region " + region);
        return region != RadioConstants.Region.REGION_VENDOR_SOUTH_AMERICA
                && region != RadioConstants.Region.REGION_VENDOR_JAPAN
                && region != RadioConstants.Region.REGION_VENDOR_CHINA
                && region != RadioConstants.Region.REGION_VENDOR_SOUTH_KOREA
                && region != RadioConstants.Region.REGION_VENDOR_BRAZIL;
    }

    /**
     * @brief  Method to know if current region supports Radio setup
     * @return boolean : Returns true if current region support Radio setup
     */
    public boolean getIsRadioSetupSupported() {
        int region = RadioCommonInfo.getInstance()
                .getRegionFromProxiCountryCode();
        mLogUtility.info(RadioServiceDabLogIds.REGION_STATUS, " RadioSetup region " + region);
        boolean status;
        if (region == RadioConstants.Region.REGION_VENDOR_SOUTH_AMERICA
                || region == RadioConstants.Region.REGION_VENDOR_NORTH_AMERICA
                || ((region == RadioConstants.Region.REGION_VENDOR_ROW) && (!getDabPresence()
                && getDabPresenceUpdateStatusCheck()))
                || region == RadioConstants.Region.REGION_VENDOR_JAPAN
                || region == RadioConstants.Region.REGION_VENDOR_CHINA
                || region == RadioConstants.Region.REGION_VENDOR_SOUTH_KOREA
                || region == RadioConstants.Region.REGION_VENDOR_BRAZIL) {
            status = false;
        } else {
            status = true;
        }
        mLogUtility.info(RadioServiceDabLogIds.REGION_STATUS, " RadioSetup status "
                + status);
        return status;
    }

    /**
     * @brief Method to set true if hard key is pressed.
     * @param isHardKeyPressed : Hard key pressed status.
     */
    public void setHardKeyPressStatus(boolean isHardKeyPressed) {
        mIsHardKeyPressed =  isHardKeyPressed;
    }

    /**
     * @brief Method to check if hard key is pressed. If it returns true,
     *        then LowestIndex is not set to true.
     * @return boolean : Returns true if hard key is pressed.
     */
    public boolean getHardKeyPressStatus() {
        return mIsHardKeyPressed;
    }

    /**
     * @brief  This method is called to get the current station EPG list.
     * @return List : Returns the station EPG list
     */
    public List<EpgInfo> getEpgList() {
        return new ArrayList<>(mEpgList);
    }

    /**
     * @brief This method is called to set the current station EPG list.
     * @param epgInfoList : Station EPG list.
     */
    public void setEpgList(List<EpgInfo> epgInfoList) {
        TraceLog.entryLog();
        if (epgInfoList != null) {
            mEpgList = new ArrayList<>(epgInfoList);
        }
        mLogUtility.info(RadioServiceDabLogIds
                .RADIO_SRV_CMNINFO_SET_EPG_LIST, mEpgList.size());
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to convert EPG list.
     * @param epgInfo : EPG list received from FW.
     */
    public List<EpgInfo> convertEpgList(List<RadioManager.EpgInfo> epgInfo) {
        List<EpgInfo> epgList = new ArrayList<>();
        TraceLog.log(Log.INFO, RadioConstants.TAG, "convertEpgList epgInfos: " + epgInfo);
        if (epgInfo != null && !epgInfo.isEmpty()) {
            for (int position = RadioConstants.ZERO_VALUE; position < epgInfo.size(); position++) {
                RadioManager.EpgCalendar programStartTime = epgInfo.get(position).getStartTime();
                RadioCalendar startTime = setOffset(programStartTime);

                RadioManager.EpgCalendar programEndTime = epgInfo.get(position).getEndTime();
                RadioCalendar endTime = setOffset(programEndTime);

                EpgInfo info = new EpgInfo();
                info.setStartTime(startTime);
                info.setEndTime(endTime);
                info.setProgramName(epgInfo.get(position).getProgramMediumName());
                epgList.add(info);
            }
        }
        RadioCommonInfo.getInstance().getEpgList().clear();
        RadioCommonInfo.getInstance().setEpgList(epgList);
        mLogUtility.info(RadioServiceDabLogIds.RADIO_CNRT_EPG_LIST, epgList.size());
        return epgList;
    }

    /**
     * @brief  This method is called to set the offset time.
     * @param  time : Calender time
     * @return Calendar : EPG calender time
     */
    public RadioCalendar setOffset(RadioManager.EpgCalendar time) {
        Calendar calendar = Calendar.getInstance();
        calendar.set(time.getYear(), time.getMonth(), time.getDayOfMonth(),
                time.getHourOfDay(), time.getMinute(), time.getSecond());
        int minute = time.getLtoOffset() * sOffSetInterval;
        mLogUtility.info(RadioServiceDabLogIds.RADIO_SRV_CMNINFO_SET_OFFSET,
                time.getLtoSign());
        mLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG, "setOffset epgInfos: " + minute);
        if (time.getLtoSign() == RadioCommon.OFFSET_DIRECTION_PLUS) {
            // Add 30 minutes to the calendar time
            calendar.add(Calendar.MINUTE, minute);
        } else {
            // Subtract 30 minutes to the calendar time
            calendar.add(Calendar.MINUTE, -minute);
        }
        RadioCalendar finalTime = new RadioCalendar();
        finalTime.setDayOfMonth(calendar.get(Calendar.DAY_OF_MONTH));
        finalTime.setMonth(calendar.get(Calendar.MONTH));
        finalTime.setYear(calendar.get(Calendar.YEAR));
        finalTime.setHourOfDay(calendar.get(Calendar.HOUR_OF_DAY));
        finalTime.setMinute(calendar.get(Calendar.MINUTE));
        finalTime.setSecond(calendar.get(Calendar.SECOND));
        finalTime.setLtoSign(time.getLtoSign());
        finalTime.setLtoOffset(time.getLtoOffset());
        mLogUtility.info(RadioServiceDabLogIds.RADIO_INFO_HOUR, finalTime.toString());
        return finalTime;
    }

    /**
     * @brief Method to get sort mode.
     * @return int : sort mode value
     */
    public int getSortMode() {
        return mSortMode;
    }

    /**
     * @brief Method to set sort mode.
     * @param mSortMode : sort mode value
     */
    public void setSortMode(int mSortMode) {
        this.mSortMode = mSortMode;
    }

    /**
     * @brief  Method to get last station info of current profile.
     * @return StationInfo : Returns station info.
     */
    public StationInfo getCurrentProfileStationInfo() {
        return mCurrentProfileStationInfo;
    }

    /**
     * @Brief Method to set last station info from current profile.
     * @param currentProfileStationInfo : station info.
     */
    public void setCurrentProfileStationInfo(StationInfo currentProfileStationInfo) {
        mCurrentProfileStationInfo = currentProfileStationInfo;
    }

    /**
     * @brief  Method to get status of onAppStop
     * @return StationInfo : Returns status
     */
    public boolean getIsAppStop() {
        return mIsOnAppStop;
    }

    /**
     * @brief  Method to set status of onAppStop
     * @param  isOnAppStop : status value
     */
    public void setIsOnAppStop(boolean isOnAppStop) {
        this.mIsOnAppStop = isOnAppStop;
    }

    /**
     * @brief : Get the CAN architecture value
     * @return can architecture
     */
    public int getCanArchitecture() {
        return mCanArchitecture;
    }

    /**
     * @brief Set the CAN architecture value
     * @param mCanArchitecture : CAN Archii
     */
    public void setCanArchitecture(int mCanArchitecture) {
        this.mCanArchitecture = mCanArchitecture;
    }

    /**
     * @brief  Method used to get the next source.
     * @return int: Returns the next source.
     */
    public int getNextSource() {
        return mNextSource;
    }

    /**
     * @brief This method is called to set the next source.
     * @param sourceType : Next source type.
     */
    public void setNextSource(int sourceType) {
        mNextSource = sourceType;
    }

    /**
     * @brief  Method used to get the current region.
     * @return int: Returns the current region.
     */
    public int getCurrentRegion() {
        return mCurrentRegion;
    }

    /**
     * @brief This method is called to set the current region.
     * @param region : current region.
     */
    public void setCurrentRegion(int region) {
        mCurrentRegion = region;
    }

    /**
     * @brief This method is called to set the preset button pressed status.
     * @param status : preset button press status.
     */
    public void setPresetButtonPressStatus(boolean status) throws RemoteException {
        mPresetTouchStatus = status;
    }

    /**
     * @brief  Method used to get the preset button pressed status.
     * @return boolean: Returns the button press status.
     */
    public boolean getPresetButtonPressStatus() throws RemoteException {
        return mPresetTouchStatus;
    }

    /**
     * @brief  Method to validate gen3 base vehicle model.
     * @param  vehicleModelArray : Arrays of vehicle model strings.
     * @return boolean : Returns the validation status of gen3 base vehicle model.
     */
    public boolean isGen3BaseModel(String[] vehicleModelArray) {
        TraceLog.entryLog();
        boolean isGen3BaseModel = false;
        String vehicleModel = RadioCommonInfo.getInstance().getVehicleModelString();
        mLogUtility.info(RadioServiceLogIds.IPC_RADIO_SRV_MNGR_CURRENT_VEHICLE_MODEL, vehicleModel);
        if (Arrays.asList(vehicleModelArray).contains(vehicleModel) && !isVehicleDT25()) {
            isGen3BaseModel = true;
        } else {
            mLogUtility.info(RadioServiceLogIds.IPC_RADIO_SRV_MNGR_NOT_GEN3_BASE_MODEL);
        }
        TraceLog.exitLog();
        mLogUtility.info(RadioServiceLogIds.IPC_RADIO_SRV_MNGR_IS_GEN3_MODEL, isGen3BaseModel);
        return isGen3BaseModel;
    }

    /**
     * @brief  Method to validate gen5 vehicle model.
     * @return boolean : Returns the validation status of gen5 vehicle model.
     */
    public boolean isVehicleDT25() {
        boolean isVehicleDT25 = false;
        if (mVehicleModelString.equals(Constants.VehicleModelString.DT)
                && RadioCommonInfo.getInstance().getModelYear() >= RadioConstants.ModelYear.MY25) {
            isVehicleDT25 = true;
        }
        mLogUtility.info(RadioServiceLogIds.IPC_RADIO_SRV_MNGR_VEHICLE_ISDT25, isVehicleDT25);
        return  isVehicleDT25;
    }

    /**
     * @brief  This method is called to get the cluster display type value.
     * @return int : Returns the value corresponding to cluster display type.
     */
    public int getClusterDisplayType() {
        return mClusterDisplayType;
    }

    /**
     * @brief This method is called to set the cluster display type value from vehicle.
     * @param clusterDisplayType : Value of cluster display type.
     */
    public void setClusterDisplayType(int clusterDisplayType) {
        mClusterDisplayType = clusterDisplayType;
    }

    /**
     * @brief  This method is called to get the model year value.
     * @return int : Returns the model year.
     */
    public int getModelYear() {
        return mModelYear;
    }

    /**
     * @brief This method is called to set the model year value from vehicle.
     * @param modelYear : Value of the model year.
     */
    public void setModelYear(int modelYear) {
        mModelYear = modelYear;
    }

    /**
     * @brief This method is called to set the preset count.
     * @param presetCount : Value of the preset count.
     */
    public void setPresetCount(int presetCount) {
        mPresetCount = presetCount;
    }

    /**
     * @brief  This method is called to get the preset count.
     * @return int : Returns the preset count.
     */
    public int getPresetCount() {
        return mPresetCount;
    }

    /**
     * @brief  Method to check if the vehicle model is RenegadeMCA.
     * @return boolean : Returns true for RenegadeMCA vehicle model.
     */
    public boolean isRenegadeMca() {
        TraceLog.entryLog();
        boolean isRenegadeMca = false;
        if ((getVehicleModelString().equals(Constants.VehicleModelString.RENEGADE))
                && (getModelYear() >= RadioConstants.ModelYear.MY23)) {
            isRenegadeMca = true;
        } else {
            mLogUtility.info(RadioServiceLogIds.RADIO_VEHICLE_MODEL_STRING, getVehicleModelString());
            mLogUtility.info(RadioServiceLogIds.RADIO_RENEGADE_MODEL_YEAR, getModelYear());
        }
        TraceLog.exitLog();
        return isRenegadeMca;
    }

    /**
     * @brief  Method to check 363 or 376 with tft color display.
     * @return boolean : Returns true if 363 or 376 with tft color display.
     */
    public boolean is363Or376WithTftDisplay() {
        TraceLog.entryLog();
        boolean isTftDisplayVehicle = false;
        String vehicleModelString = getVehicleModelString();
        if ((vehicleModelString.equals(Constants.VehicleModelString.BUV)
                || vehicleModelString.equals(Constants.VehicleModelString.FASTBACK))
                && (getClusterDisplayType() == RadioConstants.ClusterDisplayType.TFT_COLOR_DISPLAY)) {
            isTftDisplayVehicle = true;
        } else {
            mLogUtility.info(RadioServiceLogIds.RADIO_NOT_TFT_DISPLAY_VEHICLE_TYPE, getClusterDisplayType());
        }
        TraceLog.exitLog();
        mLogUtility.info(RadioServiceLogIds.RADIO_TFT_DISPLAY_VEHICLE_TYPE, isTftDisplayVehicle);
        return isTftDisplayVehicle;
    }

    /**
     * @brief  Method to get the active button action.
     * @return int : Returns the active button action.
     */
    public int getActiveButtonAction() {
        mLogUtility.info(RadioServiceLogIds.RADIO_COMMON_INFO_GET_ACTIVE_BTN_ACTION, mActiveButtonAction);
        mLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG, "getActiveButtonAction " + mActiveButtonAction);
        return mActiveButtonAction;
    }

    /**
     * @brief Method to set the active button action.
     * @param activeButtonAction : Active button action value.
     */
    public void setActiveButtonAction(int activeButtonAction) {
        mLogUtility.info(RadioServiceLogIds.RADIO_COMMON_INFO_SET_ACTIVE_BTN_ACTION, activeButtonAction);
        mLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG, "setActiveButtonAction " + activeButtonAction);
        mActiveButtonAction = activeButtonAction;
    }

    /**
     * @brief  Method to get last band from AMM
     * @return int : Band value from AMM
     */
    public int getBandAmm() {
        return mBandAmm;
    }

    /**
     * @brief Method to set last band from AMM
     * @param bandAmm : Band value from AMM
     */
    public void setBandAmm(int bandAmm) {
        mLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG, "setActiveButtonAction " + bandAmm);
        mBandAmm = bandAmm;
    }


    /**
     * @brief Method to get current station index.
     * @return int : Current station index.
     */
    public int getCurrentIndex(StationInfo stationInfo) {
        int currentIndex = RadioConstants.ZERO_VALUE;
        mLogUtility.info(RadioServiceDabLogIds.DAB_STATION_LIST_INFO, stationInfo.toString());
        int index = RadioConstants.ZERO_VALUE;
        if (stationInfo.getId() != null) {
            mLogUtility.info(RadioServiceDabLogIds.CURRENT_STATION_LIST_INFO_DETAILS, "LogicalId "
                    + stationInfo.getId().getLogicalid()
                    + "PhyscicalId " + stationInfo.getId().getPhysicalid());
            List<StationInfo> dabStationList = DabManager.getInstance().getDabStationInfoList();
            if (!dabStationList.isEmpty()) {
                for (StationInfo dabStation : dabStationList) {
                    if (dabStation != null && dabStation.getId() != null) {
                        mLogUtility.info(RadioServiceDabLogIds.DAB_STATION_LIST_INFO_DETAILS, "LogicalId "
                                + dabStation.getId().getLogicalid()
                                + "PhyscicalId " + dabStation.getId().getPhysicalid());
                        if (dabStation.getId().getLogicalid() == stationInfo.getId().getLogicalid()
                                && dabStation.getId().getPhysicalid() == stationInfo.getId().getPhysicalid()) {
                            currentIndex = index;
                            break;
                        }
                        index++;
                    } else {
                        mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "dabStation.getId() is null");
                    }
                }
            } else {
                mLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG, "dabStationList is empty");
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "stationInfo.getId() is null");
        }
        mLogUtility.info(RadioServiceDabLogIds.RADIO_COMMON_INFO_GET_CURRENT_STATION_INDEX,
                currentIndex);
        return currentIndex;
    }

    /**
     * @brief  Method to get tuner init completion status.
     * @return int : Returns status.
     */
    public boolean isTunerInitConnectStatus() {
        return mTunerInitConnectStatus;
    }

    /**
     * @brief Method to set tuner init completion status.
     * @param tunerInitConnectStatus : status.
     */
    public void setTunerInitConnectStatus(boolean tunerInitConnectStatus) {
        mTunerInitConnectStatus = tunerInitConnectStatus;
    }
}
