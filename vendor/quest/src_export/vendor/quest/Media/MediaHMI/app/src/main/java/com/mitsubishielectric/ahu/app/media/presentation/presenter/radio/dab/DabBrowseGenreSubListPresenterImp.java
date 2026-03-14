
/**
 * @file        DabBrowseGenreSubListPresenterImp.java
 * @brief       This file contains the Genre Sub List presenter implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Roshan k
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.dab;

import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;

import com.mitsubishielectric.ahu.app.media.common.utilities.DabHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.model.radio.dab.DabBrowseGenreSubListModelImpl;
import com.mitsubishielectric.ahu.app.media.domain.model.radio.dab.IDabBrowseGenreSubListModel;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.MediaBasePresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.dab.DabGenreChildManagerFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.dab.IDabBrowseGenreSubListView;
import com.mitsubishielectric.ahu.app.media.presentation.view.dab.adapters.DabGenreChildManagerListAdapter;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PtyInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief Implementation of DabBrowseGenreSubListPresenterImp class.
 *        This class contain implementation for Genre Sub List.
 */
public class DabBrowseGenreSubListPresenterImp extends MediaBasePresenterImpl
        implements IDabBrowseGenreSubListPresenter {

    /**
     * Variable to store Constant value 0.
     */
    private static final int CONSTANT_START_INDEX = 0;

    /**
     * Variable to store object of IDabBrowseGenreSubListModel.
     */
    private IDabBrowseGenreSubListModel mDabBrowseGenreSubListModel;

    /**
     * Variable to store object of IDabBrowseGenreSubListModel.
     */
    private IDabBrowseGenreSubListView mDabBrowseGenreSubListView;

    /**
     * LogUtility Instance.
     */
    private LogUtility mLogUtility;

    /**
     * @brief DabBrowseGenreSubListPresenterImp constructor.
     * @param dabBrowseGenreSubListView : Object of IDabBrowseGenreSubListView.
     */
    public DabBrowseGenreSubListPresenterImp(IDabBrowseGenreSubListView dabBrowseGenreSubListView) {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mDabBrowseGenreSubListView = dabBrowseGenreSubListView;
        mDabBrowseGenreSubListModel = new DabBrowseGenreSubListModelImpl(this);
        initBasePresenter(mDabBrowseGenreSubListView, mDabBrowseGenreSubListModel);

    }

    /**
     * @brief Get the Station list size from service.
     * @param listSize : List size.
     */
    @Override
    public void onUpdateStationList(int listSize) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "listSize" + listSize);
        int sortMode = RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY;
        mDabBrowseGenreSubListModel.requestGetStationList(RadioConstants.Band.BAND_DAB,
                CONSTANT_START_INDEX, listSize, sortMode);
        TraceLog.exitLog();
    }

    /**
     * @brief Get the Station list from service.
     * @param stationInfoList : Station info list.
     */
    @Override
    public void onNotifyRequestStationList(List<StationInfo> stationInfoList) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "stationInfoList" + stationInfoList.toString());
        mDabBrowseGenreSubListView.onNotifyRequestStationLst(stationInfoList);
        TraceLog.exitLog();
    }

    /**
     * @brief Get response from service about station list completion.
     * @param stationListScanStatus : Station list status value.
     */
    @Override
    public void onNotifyRequestStationListComplete(int stationListScanStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "stationListScanStatus" + stationListScanStatus);
        mDabBrowseGenreSubListView.onNotifyRequestStationLstComplete(stationListScanStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update Station List.
     * @param stationInfoArrayList          :Station array list.
     * @param stationInfoList               :Station list to update.
     * @param adapter                       :Adapter Object.
     * @param linearLayoutDabContainer      :Container Object.
     * @param dabGenreSubListFragment       :Fragment Object.
     * @param station                       :station details.
     */
    @Override
    public ArrayList<StationInfo> updateStationList(ArrayList<StationInfo> stationInfoArrayList,
                                                    List<StationInfo> stationInfoList,
                                                    DabGenreChildManagerListAdapter adapter,
                                                    LinearLayout linearLayoutDabContainer,
                                                    DabGenreChildManagerFragment dabGenreSubListFragment,
                                                    StationInfo station) {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.DAB_GENRE_SUB_LIST_UPDATE_LIST);
        if (!stationInfoArrayList.isEmpty()) {
            stationInfoArrayList.clear();
        }
        if (stationInfoList != null) {
            if (stationInfoList.isEmpty()) {
                linearLayoutDabContainer.setVisibility(View.GONE);
            } else {
                linearLayoutDabContainer.setVisibility(View.VISIBLE);
                stationInfoArrayList.addAll(stationInfoList);
                mLogUtility.info(DabHmiLogIds.DAB_GENRE_LIST_ALL, stationInfoArrayList.size());
            }
            if (adapter != null) {
                adapter.notifyDataSetChanged();
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "stationList");
            if (dabGenreSubListFragment.getFragmentManager() != null) {
                dabGenreSubListFragment.getFragmentManager().popBackStack();
            }
        }
        TraceLog.exitLog();
        return stationInfoArrayList;
    }

    /**
     * @brief Method to check if current playing station is in station scan list and
     *        set highlighted index in DabGenreChildManagerListAdapter to that position.
     * @param stationInfo           : Object of stationInfo class.
     * @param adapter               :Adapter object.
     * @param stationInfoArrayList  :Station list.
     */
    @Override
    public void setPlayingStationIndex(StationInfo stationInfo, DabGenreChildManagerListAdapter adapter,
                                       ArrayList<StationInfo> stationInfoArrayList) {
        TraceLog.entryLog();
        if (adapter != null) {
            TraceLog.log(Log.INFO, TAG, "setPlayingStationIndex stationInfo :" + stationInfo);
            mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_SCAN_FRAGMENT_PLAYING_FREQ);
            adapter.setCurrentStationInfo(stationInfo);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "adapter");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief To notify station change.
     * @param stationInfo : object of StationInfo class.
     */
    @Override
    public void onCurrentStationChanged(StationInfo stationInfo) {
        TraceLog.entryLog();
        mDabBrowseGenreSubListView.onCurrentStationChanged(stationInfo);
        TraceLog.exitLog();
    }


    /**
     * @brief  Method to set the station list of selected genre.
     * @param  band        : Band Id.
     * @param  ptyList     : Genre List.
     * @return Int         : Response value.
     */
    @Override
    public int setFilteredStationListByPty(int band, List<PtyInfo> ptyList) {
        return mDabBrowseGenreSubListModel.setFilteredStationListByPty(band, ptyList);
    }

    /**
     * @brief Method to get the selected ensemble
     * @return : PtyInfo List
     */
    @Override
    public List<PtyInfo> getPtyListForGenre() {
        return mDabBrowseGenreSubListModel.getPtyListForStationList();
    }
}