/**
 * @file        DabManager.java
 * @brief       This class is for handle DAB station list filtering and related functions
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Eldhose Kurien
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data.utils;

import android.util.Log;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioStandard;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioTuner;
import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceDabLogIds;
import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceLogIds;
import com.mitsubishielectric.ahu.appservice.radioservice.data.stub.RadioFrameworkInterface;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.EnsembleInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PtyInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;


/**
 * @brief This class is for handle DAB station list filtering and related functions
 */
public class DabManager {

    /**
     * Variable to store Null Value string
     */
    private static final String  LOG_CONSTANT_NULL_VALUE = "Null value exception";

    /**
     * Static variable for keeping the instance of DabManager.
     */
    private static DabManager sDabManager;

    /**
     * Variable to store dab stations list
     */
    private List<StationInfo> mDabStationList;

    /**
     * Variable to store RadioFrameworkInterface instance
     */
    private RadioFrameworkInterface mRadioFrameworkInterface;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility =
            LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID);

    /**
     * Variable to store RadioTuner instance
     */
    private RadioTuner mRadioTuner;

    /**
     * Variable to store SourceNotifications instance
     */
    private SourceNotifications mSourceNotifications;

    /**
     * Variable to store filtered station list
     */
    private List<RadioManager.ProgramInfo> mBrowseSublist;

    /**
     * Variable to store dab stationList.
     */
    private List<StationInfo> mStationInfoList = new ArrayList<>();

    /**
     * Variable to store dab genre list.
     */
    private List<PtyInfo> mDabGenreList = new ArrayList<>();

    /**
     * Variable to store dab ensemble list.
     */
    private List<EnsembleInfo> mDabEnsembleList = new ArrayList<>();

    /**
     * @brief  Method to return object for this singleton class.
     * @return DabManager : single instance of DabManager.
     */
    public static synchronized DabManager getInstance() {
        TraceLog.entryLog();
        if (sDabManager == null) {
            synchronized (DabManager.class) {
                if (sDabManager == null) {
                    sDabManager = new DabManager();
                }
            }
        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG, "DabManager instance is not null");
        }
        TraceLog.exitLog();
        return sDabManager;
    }

    /**
     * @brief Method to set dab stations list.
     * @param dabStationList : dab stations list
     */
    public void setStationList(List<RadioManager.ProgramInfo> dabStationList) {
        TraceLog.entryLog();
        mDabStationList = new ArrayList<>(convertListForHmi(dabStationList));
        TraceLog.log(Log.INFO, RadioConstants.TAG, "Dab station list size "
                +  mDabStationList.size());
        mLogUtility.info(RadioServiceDabLogIds.DAB_STATION_LIST_SIZE,
                "setStationList: dab station list size " + mDabStationList.size());
        TraceLog.exitLog();
    }

    /**
     * @brief  Method used for skip next/previous station.
     * @param  direction : direction to which the seek wil be performed either next or previous
     * @param  startPosition : position of current playings station
     * @param  skipSize : value of rotary for next / previous directions
     * @return int : skip station status.
     */
    public int skipStation(int direction, int startPosition, int skipSize) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceLogIds.RADIO_SRV_SKIP_STATION_PARAMS,
                new Integer[]{direction, startPosition, skipSize});
        int result = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        int positionToSkip = RadioConstants.INVALID_VALUE;
        if (mDabStationList != null) {
            mLogUtility.info(RadioServiceDabLogIds.DAB_STATION_LIST_SIZE,
                    "dab station list size " + mDabStationList.size());
            TraceLog.log(Log.INFO, RadioConstants.TAG, "Station size " + mDabStationList.size());
            TraceLog.log(Log.INFO, RadioConstants.TAG, "Direction " + direction);
            TraceLog.log(Log.INFO, RadioConstants.TAG, "startPosition " + startPosition);
            TraceLog.log(Log.INFO, RadioConstants.TAG, "skipSize " + skipSize);
            if (direction == RadioConstants.Direction.DIRECTION_UP) {
                positionToSkip = startPosition + skipSize;
                if (positionToSkip >= mDabStationList.size()) {
                    positionToSkip = RadioConstants.ZERO_VALUE;
                }
            } else if (direction == RadioConstants.Direction.DIRECTION_DOWN) {
                positionToSkip = startPosition - skipSize;
                if (positionToSkip < RadioConstants.ZERO_VALUE) {
                    positionToSkip = mDabStationList.size() + positionToSkip;
                }
            } else {
                mLogUtility.info(RadioServiceDabLogIds.DAB_STATION_LIST_NULL,
                        "dab station list size is null");
            }
        } else {
            mLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG, "mDabStationList is null");
        }
        TraceLog.log(Log.INFO, RadioConstants.TAG, "positionToSkip " + positionToSkip);
        RadioCommonInfo.getInstance().setTunedPresetStationName(null);
        RadioCommonInfo.getInstance().setTunedPresetStationShortName(null);
        if (positionToSkip > RadioConstants.INVALID_VALUE && (mDabStationList != null)
                && !mDabStationList.isEmpty()) {
            if (mDabStationList.size() > positionToSkip) {
                StationIdInfo stationIdInfo = getStationInfo(positionToSkip);
                TraceLog.log(Log.INFO, RadioConstants.TAG, "stationIdInfo " + stationIdInfo.toString());
                result = mRadioFrameworkInterface.tune(stationIdInfo,
                        RadioConstants.MuteType.MUTE_TYPE_AUDIO_MUTE_OFF);
            } else {
                StationIdInfo stationIdInfo
                        = getStationInfo(mDabStationList.size() - RadioConstants.ONE_VALUE);
                TraceLog.log(Log.INFO, RadioConstants.TAG, "stationIdInfo " + stationIdInfo.toString());
                result = mRadioFrameworkInterface.tune(stationIdInfo,
                        RadioConstants.MuteType.MUTE_TYPE_AUDIO_MUTE_OFF);
            }
        }
        TraceLog.log(Log.INFO, RadioConstants.TAG, "result " + result);
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief Method to set RadioFrameworkInterface instance
     * @param radioFrameWorkInstance : RadioFrameworkInterface instance
     */
    public void setRadioFrameworkInterfaceInstance(RadioFrameworkInterface radioFrameWorkInstance) {
        TraceLog.entryLog();
        mRadioFrameworkInterface = radioFrameWorkInstance;
        TraceLog.entryLog();
    }

    /**
     * @brief Method to set RadioTuner instance
     * @param radioTuner : RadioTuner instance
     */
    public void setRadioTunerInstance(RadioTuner radioTuner) {
        mRadioTuner = radioTuner;
    }

    /**
     * @brief Method to set SourceNotifications instance
     * @param sourceNotifications : SourceNotifications instance
     */
    public void setSourceNotificationInstance(SourceNotifications sourceNotifications) {
        mSourceNotifications = sourceNotifications;
    }

    /**
     * @brief  Method used for getting ensemble list.
     * @return List : ensemble list.
     */
    public List<EnsembleInfo> getEnsembleList() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return new ArrayList<>(mDabEnsembleList);
    }

    /**
     * @brief  Method used to get the genre list.
     * @return List : genre list.
     */
    public List<PtyInfo> getGenreList() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return new ArrayList<>(mDabGenreList);
    }

    /**
     * @brief  Method for getting the sublist of genre.
     * @param  band : current active radio band
     * @param  ptyCode : genre list id
     * @param  sortMode : List sorting mode. sorting can be based on frequency,pty code, service id
                          and service name.
     * @param  orderMode : List sorting order,the order are ascending and descending.
     * @return int : genre sublist return status.
     */
    public int setFilteredStationListByPty(int band, int ptyCode, int sortMode, int orderMode) {
        TraceLog.entryLog();
        int status = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        mBrowseSublist = null;
        if (mRadioTuner != null) {
            List<RadioManager.ProgramInfo> genreSubList
                    = mRadioTuner.getStationListOnFilterByPty(band, ptyCode, sortMode,
                    orderMode, false);
            if (genreSubList != null) {
                mLogUtility.info(RadioServiceLogIds.DAB_MANAGER_GENRE_SUB_LIST_SIZE,
                        genreSubList.size());
                mBrowseSublist = mRadioFrameworkInterface.sortStationList(genreSubList, band,
                        sortMode, orderMode, mRadioFrameworkInterface.isCombine(band));
                TraceLog.log(Log.INFO, RadioConstants.TAG, "mBrowseSublist" + mBrowseSublist.size());
                mLogUtility.info(RadioServiceLogIds.DAB_MANAGER_GENRE_LIST_SIZE, mBrowseSublist.size());
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "genreSubList is null");
            }
        }
        if (mBrowseSublist != null && mSourceNotifications != null) {
            status = RadioConstants.TunerResult.TUNER_RESULT_SUCCESS;
            mStationInfoList.clear();
            mStationInfoList.addAll(convertListForHmi(mBrowseSublist));
            mSourceNotifications.onUpdateStationList(mBrowseSublist.size());
            TraceLog.log(Log.INFO, RadioConstants.TAG, "genreSublist.size() " + mBrowseSublist.size());
            for (RadioManager.ProgramInfo info : mBrowseSublist) {
                TraceLog.log(Log.INFO, RadioConstants.TAG, "genre sublist " + info.toString());
            }
        }
        TraceLog.exitLog();
        TraceLog.log(Log.INFO, RadioConstants.TAG, "status " + status);
        return status;
    }

    /**
     * @brief  Method for getting the sublist of ensemble.
     * @param  band : current active radio band
     * @param  ensembleId : ensemble list id
     * @param  sortMode : List sorting mode. sorting can be based on frequency,pty code, service id
                          and service name.
     * @param  orderMode : List sorting order,the order are ascending and descending.
     * @return int : ensemble sublist return status.
     */
    public int setFilteredStationListByEnsemble(int band, int ensembleId, int sortMode, int orderMode) {
        TraceLog.entryLog();
        int status = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        mBrowseSublist = null;
        if (mRadioTuner != null) {
            List<RadioManager.ProgramInfo> ensembleSubList
                    =  mRadioTuner.getStationListOnFilterByEnsemble(band, ensembleId, sortMode,
                    orderMode, false);
            if (ensembleSubList != null) {
                mLogUtility.info(RadioServiceLogIds.DAB_MANAGER_ENSEMBLE_SUB_LIST_SIZE,
                        ensembleSubList.size());
                mBrowseSublist = mRadioFrameworkInterface.sortStationList(ensembleSubList,
                        band, sortMode, orderMode, mRadioFrameworkInterface.isCombine(band));
                TraceLog.log(Log.INFO, RadioConstants.TAG, "mBrowseSublist" + mBrowseSublist.size());
                mLogUtility.info(RadioServiceLogIds.DAB_MANAGER_ENSEMBLE_LIST_SIZE, mBrowseSublist.size());
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "ensembleSubList is null");
            }
        }
        if (mBrowseSublist != null && mSourceNotifications != null) {
            status = RadioConstants.TunerResult.TUNER_RESULT_SUCCESS;
            mStationInfoList.clear();
            mStationInfoList.addAll(convertListForHmi(mBrowseSublist));
            mSourceNotifications.onUpdateStationList(mBrowseSublist.size());
            TraceLog.log(Log.INFO, RadioConstants.TAG, "ensembleSublist.size() " + mBrowseSublist.size());
        }
        TraceLog.log(Log.INFO, RadioConstants.TAG, "status " + status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method to find station info to skip from the HMI input
     * @param positionToSkip : list index of station to skip
     * @return StationIdInfo : skip station details
     */
    private StationIdInfo getStationInfo(int positionToSkip) {
        TraceLog.entryLog();
        StationIdInfo stationIdInfo = new StationIdInfo();
        if (positionToSkip >= RadioConstants.ZERO_VALUE && positionToSkip < mDabStationList.size()) {
            stationIdInfo = mDabStationList.get(positionToSkip).getId();
        }
        TraceLog.exitLog();
        return stationIdInfo;
    }

    /**
     * @brief Method to convert RadioManager.ProgramInfo list to StationInfo list
     * @param mStationList : Dab station list
     * @return StationInfo list : Dab station list
     */
    private List<StationInfo> convertListForHmi(List<RadioManager.ProgramInfo> mStationList) {
        TraceLog.entryLog();
        ArrayList<StationInfo> stationInfoList = new ArrayList<>();
        if (mStationList != null) {
            for (RadioManager.ProgramInfo programInfo : mStationList) {
                StationInfo stationInfo = RadioObjectConverter.getInstance().convertToStationInfo(programInfo);
                stationInfoList.add(stationInfo);
            }
        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG, "mBrowseSublist is null");
        }
        TraceLog.exitLog();
        return stationInfoList;
    }

    /**
     * Method to get Dab station list
     * @return StationInfo list : StationInfo list model of Dab stations
     */
    public List<StationInfo> getStationInfoList() {
        TraceLog.entryLog();
        if (mStationInfoList != null && !mStationInfoList.isEmpty()) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, "mStationInfoList size " + mStationInfoList.size());
        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG, "mStationInfoList is empty");
        }
        TraceLog.exitLog();
        return new ArrayList<>(mStationInfoList);
    }

    /**
     * @brief Method to get Dab All station list
     * @return StationInfo list : Dab All station list
     */
    public List<StationInfo> getDabStationInfoList() {
        return new ArrayList<>(mDabStationList);
    }

    /**
     * @brief Method to clear DAB genre/ensemble filter
     * @param  band : current active radio band
     * @return int : DAB station list clear filter status.
     */
    public int clearFilteredStationList(int band) {
        if (mDabStationList != null && mStationInfoList != null
                && mSourceNotifications != null) {
            mStationInfoList.clear();
            mStationInfoList.addAll(mDabStationList);
            mSourceNotifications.onUpdateStationList(mStationInfoList.size());
        }
        return RadioConstants.TunerResult.TUNER_RESULT_SUCCESS;
    }

    /**
     * @brief Method to create genre list.
     * @param listFw : Station list acquired from framework when combine status is false.
     */
    public void createGenreList(List<RadioManager.ProgramInfo> listFw) {
        TraceLog.entryLog();
        mDabGenreList.clear();
        if (listFw != null && !listFw.isEmpty()) {
            mLogUtility.info(RadioServiceDabLogIds.DAB_MANAGER_FW_LIST_SIZE_TO_CREATE_GENRE,
                    listFw.size());
            for (int index = RadioConstants.ZERO_VALUE; index < listFw.size(); index++) {
                PtyInfo ptyInfo = new PtyInfo();
                ptyInfo.setCode(listFw.get(index).getPtyCode());
                ptyInfo.setGenre(listFw.get(index).getGenre(RadioStandard.PTY_TYPE_DAB));
                boolean isDuplicate = false;
                for (PtyInfo info : mDabGenreList) {
                    if (info.getCode() == ptyInfo.getCode()) {
                        isDuplicate = true;
                        break;
                    }
                }
                if (!isDuplicate && ptyInfo.getGenre() != RadioConstants.ZERO_VALUE) {
                    mDabGenreList.add(ptyInfo);
                }
            }
            mLogUtility.info(RadioServiceDabLogIds.DAB_GENRE_LIST_SIZE,
                    mDabGenreList.size());
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "listFw");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to create ensemble list.
     * @param listFw : Station list acquired from framework when combine status is false.
     */
    public void createEnsembleList(List<RadioManager.ProgramInfo> listFw) {
        TraceLog.entryLog();
        mDabEnsembleList.clear();
        if (listFw != null && !listFw.isEmpty()) {
            mLogUtility.info(RadioServiceDabLogIds.DAB_MANAGER_FW_LIST_SIZE_TO_CREATE_ENSEMBLE,
                    listFw.size());
            for (int index = RadioConstants.ZERO_VALUE; index < listFw.size(); index++) {
                EnsembleInfo ensembleInfo = new EnsembleInfo();
                ensembleInfo.setId(listFw.get(index).getEnsembleId());
                ensembleInfo.setShortName(listFw.get(index).getEnsemblShorteName());
                ensembleInfo.setName(listFw.get(index).getEnsembleName());
                boolean isDuplicate = false;
                for (EnsembleInfo info : mDabEnsembleList) {
                    if (info.getId() == ensembleInfo.getId()) {
                        isDuplicate = true;
                        break;
                    }
                }
                if (!isDuplicate) {
                    mDabEnsembleList.add(ensembleInfo);
                }
            }
            mLogUtility.info(RadioServiceDabLogIds.DAB_MANAGER_ENSEMBLE_LIST_SIZE,
                    mDabEnsembleList.size());
            Collections.sort(mDabEnsembleList, new Comparator<EnsembleInfo>() {
                @Override
                public int compare(EnsembleInfo ensembleInfo, EnsembleInfo ensembleInfoNext) {
                    int mSortResult = RadioConstants.INVALID_VALUE;
                    if (ensembleInfo != null && ensembleInfo.getName() != null
                            && ensembleInfoNext != null && ensembleInfoNext.getName() != null) {
                        mSortResult = ensembleInfo.getName().compareTo(ensembleInfoNext.getName());
                    }
                    return mSortResult;
                }
            });
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "listFw");
        }
        TraceLog.exitLog();
    }
}
