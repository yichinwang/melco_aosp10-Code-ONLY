/**
 * @file        RadioHmiData.java
 * @brief       This is the HMI data class to update values received from service for radio.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jasla MP
 */

package com.mitsubishielectric.ahu.app.media.domain.hmidata.radio;

import android.content.Context;
import android.os.Parcelable;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.EnsembleInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PtyInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;



/**
 * @brief   Implementation for RadioHmiData class.
 *          RadioHmiData contains the data values received from service for radio.
 */
public class RadioHmiData {

    /**
     * String to store the trace tag string.
     */
    private static final String TAG = MediaConstants.TAG;

    /**
     * Variable to store preset list with siriusxm content.
     */
    private static List<PresetInfo> sPresetListWithSiriusxm = new ArrayList<>();

    /**
     * Variable to store the current station info.
     */
    private StationInfo mStationInfo;

    /**
     * Variable to store preset button press status.
     */
    private boolean mPresetButtonPressStatus;

    /**
     * Variable to store fast seek scroll status.
     */
    private boolean mFastSeekScrollStatus;

    /**
     * Variable to store preset recycler view state.
     */
    private Parcelable mRecyclerViewState;

    /**
     * Variable to store preset scroll position.
     */
    private int mMixedPresetScrollPos;

    /**
     * Variable to store preset list item count.
     */
    private int mPresetListVisibleItemCount = MediaConstants.CONST_ZERO;


    /**
     * Variable to store preset left scroll status.
     */
    private boolean mMixedPresetLeftScroll;

    /**
     * Variable to store preset right scroll status.
     */
    private boolean mMixedPresetRightScroll;

    /**
     * Variable to store index of highlighted item.
     */
    private int mHighlightedIndex = -1;

    /**
     * Variable to store status of preset manager list click.
     */
    private boolean mPresetBrowsePressStatus;

    /**
     * Variable to store mixed preset bank position for Fm.
     */
    private int mMixedPresetFmBankPosition;

    /**
     * Variable to store mixed preset bank position for Am.
     */
    private int mMixedPresetAmBankPosition;

    /**
     * Variable to store mixed preset bank position for Dab.
     */
    private int mMixedPresetDabBankPosition;

    /**
     * Variable to store mixed preset bank position for Siriusxm.
     */
    private int mMixedPresetSxmBankPosition;

    /**
     * Variable to keep the touched item position of preset list.
     */
    private int mTouchedPresetItemPosition = MediaConstants.INVALID_POSITION;

    /**
     * Variable to store seek progress status.
     */
    private boolean mSeekProgress;

    /**
     * Variable to store fast seek progress status.
     */
    private boolean mFastSeekProgress;

    /**
     * Variable to store preset bank status ie, enable or disable.
     */
    private boolean mIsPresetBank;

    /**
     * Variable to store cancel fast seek status.
     */
    private boolean mCancelSeek;

    /**
     * Variable to store status which is select from browse.
     */
    private boolean mStationSelectFromBrowse;

    /**
     * Variable to store selected source from favorite/preset.
     */
    private int mSelectedSource;

    /**
     * Variable to store current market type.
     */
    private int mMarketType = MediaConstants.ITEM_INVALID;

    /**
     * Variable to store current market area.
     */
    private int mMarketArea = MediaConstants.ITEM_INVALID;

    /**
     * Variable to store current country code.
     */
    private int mCountryCode = MediaConstants.ITEM_INVALID;

    /**
     * List used to store linking data for fm/am
     */
    private List<String> mRadioLinkingData = new ArrayList<>();

    /**
     * Variable to store the station tuned status.
     */
    private boolean mStationTunedStatus;

    /**
     * Variable to store value of TA status.
     */
    private boolean mTaStatus;

    /**
     * Variable to store value of reception status.
     */
    private int mReceptionStatus;

    /**
     * Variable to store preset item stored status.
     */
    private boolean mPresetItemStored = false;

    /**
     * Variable to store EnsembleInfo List object.
     **/
    private List<EnsembleInfo> mEnsembleInfoList;
    /**
     * Variable to store ptyInfos List object.
     **/
    private List<PtyInfo> mPtyInfoList;

    /**
     * Variable to store preset list to HMI data.
     */
    private List<PresetInfo> mPresetManagerInfoList = new ArrayList<>();

    /**
     * @brief Method to get the current station info for Radio.
     * @return StationInfo : Object of StationInfo.
     */
    public StationInfo getRadioStationInfo() {
        return mStationInfo;
    }

    /**
     * @brief Method to set the current station info for Radio.
     * @param stationInfo : Object of StationInfo.
     */
    public void setRadioStationInfo(StationInfo stationInfo) {
        mStationInfo = stationInfo;
    }

    /**
     * @brief  Method to set fast seek scroll status.
     * @param scrollStatus : Fast seek scroll status.
     */
    public void setFastSeekScrollStatus(boolean scrollStatus) {
        mFastSeekScrollStatus = scrollStatus;
    }

    /**
     * @brief  Method to get fast seek scroll status.
     * @return boolean : Status of fast seek scroll.
     */
    public boolean getFastSeekScrollStatus() {
        return mFastSeekScrollStatus;
    }

    /**
     * @brief Method to get the preset button press status.
     * @return boolean : Status of preset button press
     */
    public boolean getPresetButtonPressStatus() {
        return mPresetButtonPressStatus;
    }

    /**
     * @brief Method to set the lowest preset index status.
     * @param presetBrowsePressStatus : Variable to set seek/directtune button button press status.
     */
    public void setLowestIndexPreset(boolean presetBrowsePressStatus) {
        TraceLog.entryLog();
        synchronized (this) {
            mPresetBrowsePressStatus = presetBrowsePressStatus;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the preset button press status.
     * @param presetButtonPressStatus : Variable to set preset button press status.
     */
    public void setPresetButtonPressStatus(boolean presetButtonPressStatus) {
        TraceLog.entryLog();
        synchronized (this) {
            mPresetButtonPressStatus = presetButtonPressStatus;
        }
        TraceLog.exitLog();
    }


    /**
     * @brief  Method to get the lowest preset index status.
     * @return boolean : Status of preset browse list press.
     */
    public boolean getLowestIndexPreset() {
        return mPresetBrowsePressStatus;
    }

    /**
     * @brief Method to get the preset recycler view state.
     * @return Parcelable : State of mixed preset recyclerview.
     */
    public Parcelable getRecyclerViewState() {
        return mRecyclerViewState;
    }

    /**
     * @brief Method to set the preset recycler view state.
     * @param recyclerViewState : Variable to set recycler view state.
     */
    public void setRecyclerViewState(Parcelable recyclerViewState) {
        TraceLog.entryLog();
        synchronized (this) {
            mRecyclerViewState = recyclerViewState;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get mixed preset scroll position
     * @return int : Mixed preset scroll position
     */
    public int getScrollPosition() {
        return mMixedPresetScrollPos;
    }

    /**
     * @brief Method to get mixed preset left side scroll status
     * @return boolean : Left side scroll status of mixed preset
     */
    public boolean getScrollLeftStatus() {
        return mMixedPresetLeftScroll;
    }

    /**
     * @brief Method to get mixed preset right side scroll status
     * @return boolean : Right side scroll status of mixed preset
     */
    public boolean getScrollRightStatus() {
        return mMixedPresetRightScroll;
    }

    /**
     * @brief Method to set scroll position.
     * @param scrollPosition : position of scrollbar.
     * @param isLeft : Left scroll status is true or false.
     * @param isRight : Right scroll status is true or false.
     */
    public void setScrollPosition(int scrollPosition, boolean isLeft, boolean isRight) {
        TraceLog.entryLog();
        synchronized (this) {
            mMixedPresetScrollPos = scrollPosition;
            mMixedPresetLeftScroll = isLeft;
            mMixedPresetRightScroll = isRight;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the highlighted index from Mixed preset.
     * @return int : Current highlighted index.
     */
    public int getHighLightedIndex() {
        return mHighlightedIndex;
    }

    /**
     * @brief Method to set the index of highlighted item.
     * @param index : Index of the selected item in preset list.
     */
    public void setHighlightedIndex(int index) {
        TraceLog.entryLog();
        mHighlightedIndex = index;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the selected source.
     * @return int : Source of the selected item in preset/favorite.
     */
    public int getSelectedSource() {
        return mSelectedSource;
    }

    /**
     * @brief  Method to set the source which is selected.
     * @param source : Source of the selected item in preset/favorite.
     */
    public void setSelectedSource(int source) {
        TraceLog.entryLog();
        mSelectedSource = source;
        TraceLog.exitLog();
    }

    /**
     * @brief  This is method to get the preset items touched position.
     * @return int : Preset items touch position.
     */
    public int getTouchedPresetItemPosition() {
        return mTouchedPresetItemPosition;
    }

    /**
     * @brief This is method to store the preset items touched position.
     * @param position : Preset items touch position.
     */
    public void setTouchedPresetItemPosition(int position) {
        mTouchedPresetItemPosition = position;
    }

    /**
     * @brief  This is method to get the preset items visible count.
     * @return int : Preset items visible count.
     */
    public int getVisibleItemCount() {
        return mPresetListVisibleItemCount;
    }

    /**
     * @brief This is method to store the preset items visible count.
     * @param visibleItemCount : Preset items visible count.
     */
    public void setVisibleItemCount(int visibleItemCount) {
        this.mPresetListVisibleItemCount = visibleItemCount;
    }

    /**
     * @brief Method to set the mixed preset bank position.
     * @param position : Current preset position.
     * @param waveBandType : Radio waveband type.
     */
    public void setPresetBankPosition(int position, int waveBandType) {
        TraceLog.entryLog();
        if (waveBandType == Constants.SourceType.SIRIUS_XM) {
            mMixedPresetSxmBankPosition = position;
        } else if (waveBandType == RadioConstants.Band.BAND_FM) {
            mMixedPresetFmBankPosition = position;
        } else if (waveBandType == RadioConstants.Band.BAND_AM) {
            mMixedPresetAmBankPosition = position;
        } else if (waveBandType == RadioConstants.Band.BAND_DAB) {
            mMixedPresetDabBankPosition = position;
        } else {
            TraceLog.log(Log.INFO, TAG, "Wave band not defined");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get the mixed preset previous bank position.
     * @param  waveBandType : Radio waveband type.
     * @return int : Previous mixed preset position.
     */
    public int getPresetBankPosition(int waveBandType) {
        TraceLog.entryLog();
        int presetBankPosition = Constants.DEFAULT_INT_VALUE_ZERO;
        if (waveBandType == Constants.SourceType.SIRIUS_XM) {
            presetBankPosition = mMixedPresetSxmBankPosition;
        } else if (waveBandType == RadioConstants.Band.BAND_FM) {
            presetBankPosition = mMixedPresetFmBankPosition;
        } else if (waveBandType == RadioConstants.Band.BAND_AM) {
            presetBankPosition = mMixedPresetAmBankPosition;
        } else if (waveBandType == RadioConstants.Band.BAND_DAB) {
            presetBankPosition = mMixedPresetDabBankPosition;
        } else {
            TraceLog.log(Log.INFO, TAG, "Wave band not defined");
        }
        TraceLog.exitLog();
        return presetBankPosition;
    }

    /**
     * @brief  Method to get the seek progress.
     * @return boolean : status of the seek.
     */
    public boolean getSeekProgress() {
        return mSeekProgress;
    }

    /**
     * @brief  Method to set the seek progress status.
     * @param  seekProgress : status of the seek.
     */
    public void setSeekProgress(boolean seekProgress) {
        this.mSeekProgress = seekProgress;
    }

    /**
     * @brief Method to set fast seek progress.
     * @param fastSeekprogress : status of fast seek.
     */
    public void setFastSeekProgress(boolean fastSeekprogress) {
        mFastSeekProgress = fastSeekprogress;
    }

    /**
     * @brief Method to set fast seek progress.
     * @return  boolean : status of fast seek.
     */
    public boolean getFastseekProgress() {
        return mFastSeekProgress;
    }

    /**
     * @brief Method to set status while item select from browse.
     * @param stationSelectStatus : status of browse select.
     */
    public void setStationSelectFromBrowse(boolean stationSelectStatus) {
        mStationSelectFromBrowse = stationSelectStatus;
    }

    /**
     * @brief Method to get status while item select from browse.
     * @return  boolean : status of browse select.
     */
    public boolean getStationSelectFromBrowse() {
        return mStationSelectFromBrowse;
    }

    /**
     * @brief  Method to set the preset bank as enabled or disabled.
     * @param  presetStatus : Status of the preset bank.
     */
    public void setEnablePresetBank(boolean presetStatus) {
        mIsPresetBank = presetStatus;
    }

    /**
     * @brief   Method to get the preset bank status ie, enabled or disabled.
     * @return  boolean : Status of the preset bank.
     */
    public boolean getEnablePresetBank() {
        return mIsPresetBank;
    }

    /**
     * @brief Method to set the cancel fast seek status as enabled or disabled.
     * @param cancelSeek : status of the fast seek (complete or not).
     */
    public void setCancelSeek(boolean cancelSeek) {
        mCancelSeek = cancelSeek;
    }

    /**
     * @brief Method to get the cancel fast seek status ie, fast seek is cancelled or not.
     * @return boolean : status of the cancel fast seek.
     */
    public boolean getCancelSeek() {
        return mCancelSeek;
    }

    /**
     * @brief Method to set the initial visible count in mixed preset.
     * @param marketType : value determines the market type.
     * @param context : context object.
     */
    public void setInitialVisibleCount(int marketType, Context context) {
        TraceLog.entryLog();
        mPresetListVisibleItemCount = MediaUtils.getMixedPresetInitialItemCount(marketType, context);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the initial visible count in mixed preset.
     * @param mPresetCont : Preset count from profile.
     */
    public void setInitialVisibleCount(int mPresetCont) {
        TraceLog.entryLog();
        mPresetListVisibleItemCount = mPresetCont;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set preset list with siriusxm content.
     * @param presetListWithSiriusxm : List of PresetInfo.
     */
    public void setPresetListWithSiriusxm(List<PresetInfo> presetListWithSiriusxm) {
        sPresetListWithSiriusxm = new ArrayList<>();
        TraceLog.log(Log.INFO, TAG, "setPresetListWithSiriusxm mPresetInfoList size :");
        if (presetListWithSiriusxm != null) {
            sPresetListWithSiriusxm.addAll(presetListWithSiriusxm);
            TraceLog.log(Log.INFO, TAG, "setPresetListWithSiriusxm mPresetInfoList size :"
                    + presetListWithSiriusxm.size());
        }
    }

    /**
     * @brief  Method to get preset list with siriusxm content.
     * @return List : List of PresetInfo.
     */
    public List<PresetInfo> getPresetListWithSiriusxm() {
        // Sonarqube fix
        List<PresetInfo> mPresetListWithSiriusxm;
        if (sPresetListWithSiriusxm != null) {
            mPresetListWithSiriusxm = new ArrayList<>(sPresetListWithSiriusxm);
        } else {
            mPresetListWithSiriusxm = null;
        }
        return mPresetListWithSiriusxm;
    }

    /**
     * @brief  Method to set current market type.
     * @param  marketType : Market type value.
     */
    public void setMarketType(int marketType) {
        mMarketType = marketType;
    }

    /**
     * @brief  Method to get current market type.
     * @return int : Market type value.
     */
    public int getMarketType() {
        return mMarketType;
    }

    /**
     * @brief Method used to get linking data to fm/am
     * @return list : linking data.
     */
    public List<String> getRadioLinkingData() {
        return mRadioLinkingData != null
                ? ((List) ((ArrayList) mRadioLinkingData).clone()) : Collections.emptyList();
    }

    /**
     * @brief Method used to set linking data to fm/am
     */
    public void setRadioLinkingData(List<String> mRadioLinkingData) {
        TraceLog.entryLog();
        this.mRadioLinkingData.clear();
        this.mRadioLinkingData = ((List) ((ArrayList) mRadioLinkingData).clone());
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get status of station tuned.
     * @return boolean : Station tuned status.
     */
    public boolean getStationTunedStatus() {
        return mStationTunedStatus;
    }

    /**
     * @brief  Method to set status of station tuned.
     * @param  stationTunedStatus : Station tuned status.
     */
    public void setStationTunedStatus(boolean stationTunedStatus) {
        mStationTunedStatus = stationTunedStatus;
    }

    /**
     * @brief  Method to get status of TA.
     * @return boolean : Station tuned status.
     */
    public boolean getTaStatus() {
        return mTaStatus;
    }

    /**
     * @brief  Method to set status of TA.
     * @param  taStatus : TA status.
     */
    public void setTaStatus(boolean taStatus) {
        mTaStatus = taStatus;
    }

    /**
     * @brief Method to get reception status.
     * @return int : Reception status.
     */
    public int getReceptionStatus() {
        return mReceptionStatus;
    }

    /**
     * @brief Method to set the reception status.
     * @param receptionStatus : Reception status value.
     */
    public void setReceptionStatus(int receptionStatus) {
        mReceptionStatus = receptionStatus;
    }

    /**
     * @brief  Method to get preset list.
     * @return List : Preset list.
     */
    public List<PresetInfo> getPresetList() {
        return mPresetManagerInfoList != null
                ? ((List) ((ArrayList) mPresetManagerInfoList).clone()) : Collections.emptyList();
    }

    /**
     * @brief Method to set preset list.
     * @param presetInfo : Preset list.
     */
    public void setPresetList(List<PresetInfo> presetInfo) {
        if (presetInfo != null && !presetInfo.isEmpty()) {
            mPresetManagerInfoList = ((List) ((ArrayList) presetInfo).clone());
        }
    }

    /**
     * @brief  Method to set current market area.
     * @param  marketArea : Market area value.
     */
    public void setMarketArea(int marketArea) {
        mMarketArea = marketArea;
    }

    /**
     * @brief  Method to get current market area.
     * @return int : Market area value.
     */
    public int getMarketArea() {
        return mMarketArea;
    }

    /**
     * @brief Method to set current country code.
     * @param countryCode : country code.
     */
    public void setCountryCode(int countryCode) {
        mCountryCode = countryCode;
    }

    /**
     * @brief  Method to get current country code.
     * @return int : country code value.
     */
    public int getCountryCode() {
        return mCountryCode;
    }

    /**
     * @brief Method to set the preset stored status.
     * @param storedStatus : Preset store status.
     */
    public void setPresetStoredStatus(boolean storedStatus) {
        mPresetItemStored = storedStatus;
    }

    /**
     * @brief  Method to get the preset stored status.
     * @return boolean : Returns the stored status.
     */
    public boolean getPresetStoredStatus() {
        return mPresetItemStored;
    }

    /**
     * @brief Method to set the selected ensemble
     * @param ensembleSubList  : ensembleSubList
     */
    public void setEnsembleSubList(List<EnsembleInfo> ensembleSubList) {
        mEnsembleInfoList  = ((List) ((ArrayList) ensembleSubList).clone());
    }

    /**
     * @brief Method to get the selected ensemble
     * @return : mEnsembleInfoList
     */
    public List<EnsembleInfo> getEnsembleSubList() {
        return mEnsembleInfoList != null
                ? ((List) ((ArrayList) mEnsembleInfoList).clone()) : Collections.emptyList();
    }

    /**
     * @brief Method to set the selected  ptyList
     * @param ptyInfoList  : ptyInfoList
     */
    public void setPtyListForGenre(List<PtyInfo> ptyInfoList) {
        mPtyInfoList = ((List) ((ArrayList) ptyInfoList).clone());
    }

    /**
     * @brief Method to get the selected ensemble
     * @return : mPtyInfosList
     */
    public List<PtyInfo> getPtyListForGenre() {
        return mPtyInfoList != null
                ? ((List) ((ArrayList) mPtyInfoList).clone()) : Collections.emptyList();
    }


}
