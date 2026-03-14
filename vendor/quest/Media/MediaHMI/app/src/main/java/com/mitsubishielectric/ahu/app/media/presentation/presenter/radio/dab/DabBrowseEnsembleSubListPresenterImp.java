
/**
 * @file        DabBrowseEnsembleSubListPresenterImp.java
 * @brief       This file contains the Ensemble Sub List presenter implementation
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
import com.mitsubishielectric.ahu.app.media.domain.model.radio.dab.DabBrowseEnsembleSubListModeImpl;
import com.mitsubishielectric.ahu.app.media.domain.model.radio.dab.IDabBrowseEnsembleSubListModel;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.MediaBasePresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.dab.DabEnsambleSubListFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.dab.IDabBrowseEnsembleSubListView;
import com.mitsubishielectric.ahu.app.media.presentation.view.dab.adapters.DabEnsambleSubListAdapter;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.EnsembleInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief Implementation of DabBrowseEnsembleSubListPresenterImp class.
 *        This class contain implementation for Ensemble Sub List.
 */
public class DabBrowseEnsembleSubListPresenterImp extends MediaBasePresenterImpl
        implements IDabBrowseEnsembleSubListPresenter {
    /**
     * Variable to store Constant value 0.
     */
    private static final int CONSTANT_START_INDEX = 0;

    /**
     * Variable to store object of IDabBrowseEnsembleSubListModel.
     */
    private IDabBrowseEnsembleSubListModel mDabBrowseEnsembleSubListModel;

    /**
     * LogUtility Instance.
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store object of IDabBrowseEnsembleSubListView.
     */
    private IDabBrowseEnsembleSubListView mDabBrowseEnsembleSubListView;

    /**
     * @brief DabBrowseEnsembleSubListPresenterImp constructor.
     * @param dabBrowseEnsembleSubListView : Object of IDabBrowseEnsembleSubListView.
     */
    public DabBrowseEnsembleSubListPresenterImp(IDabBrowseEnsembleSubListView dabBrowseEnsembleSubListView) {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mDabBrowseEnsembleSubListView = dabBrowseEnsembleSubListView;
        mDabBrowseEnsembleSubListModel = new DabBrowseEnsembleSubListModeImpl(this);
        initBasePresenter(mDabBrowseEnsembleSubListView, mDabBrowseEnsembleSubListModel);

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
        mDabBrowseEnsembleSubListModel.requestGetStationList(
                RadioConstants.Band.BAND_DAB, CONSTANT_START_INDEX, listSize, sortMode);
        TraceLog.exitLog();
    }

    /**
     * @brief Get the Station list from service.
     * @param stationInfoList : Station list.
     */
    @Override
    public void onNotifyRequestStationList(List<StationInfo> stationInfoList) {
        //add station list
        mDabBrowseEnsembleSubListView.onNotifyRequestStationList(stationInfoList);
    }

    /**
     * @brief Get response from service about station list completion.
     * @param stationListScanStatus : Station list scan status value.
     */
    @Override
    public void onNotifyRequestStationListComplete(int stationListScanStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "onNotifyRequestStationListComplete Model stationListScanStatus"
                + stationListScanStatus);
        mDabBrowseEnsembleSubListView.onNotifyRequestStationListComplete(stationListScanStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update Station List.
     * @param stationInfoArrayList          :Station array list.
     * @param stationInfo                   :Station list to update.
     * @param adapter                       :Adapter Object.
     * @param linearLayoutDabContainer      :Container Object.
     * @param dabEnsambleSubListFragment    :Fragment Object.
     * @param station                       :station details.
     */
    @Override
    public ArrayList<StationInfo> updateStationList(ArrayList<StationInfo> stationInfoArrayList,
                                                    List<StationInfo> stationInfo,
                                                    DabEnsambleSubListAdapter adapter,
                                                    LinearLayout linearLayoutDabContainer,
                                                    DabEnsambleSubListFragment dabEnsambleSubListFragment,
                                                    StationInfo station) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "List to be updated updateStationList stationInfoArrayList Size :"
                + stationInfoArrayList.size());
        mLogUtility.info(DabHmiLogIds.DAB_ENSEMBLE_SUB_LIST_UPDATE_LIST);
        if (!stationInfoArrayList.isEmpty()) {
            stationInfoArrayList.clear();
        }
        if (stationInfo != null) {
            TraceLog.log(Log.INFO, TAG, "Partial List updateStationList stationInfo Size :" + stationInfo.size());

            if (stationInfo.isEmpty()) {
                linearLayoutDabContainer.setVisibility(View.GONE);
            } else {
                linearLayoutDabContainer.setVisibility(View.VISIBLE);
                stationInfoArrayList.addAll(stationInfo);
                mLogUtility.info(DabHmiLogIds.NOTIFY_ENSEMBLE_LIST_ALL, stationInfoArrayList.size());
            }
            if (adapter != null) {
                adapter.notifyDataSetChanged();
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "adapter");
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "stationList");
            if (dabEnsambleSubListFragment.getFragmentManager() != null) {
                dabEnsambleSubListFragment.getFragmentManager().popBackStack();
            }
        }
        TraceLog.exitLog();
        return stationInfoArrayList;
    }

    /**
     * @brief Method to check if current playing station is in station scan list and
     *        set highlighted index in DabEnsambleSubListAdapter to that position.
     * @param stationInfo           : Object of stationInfo class.
     * @param adapter               :Adapter object.
     * @param stationInfoArrayList  :Station list.
     */
    @Override
    public void setPlayingStationIndex(StationInfo stationInfo, DabEnsambleSubListAdapter adapter,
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
        mDabBrowseEnsembleSubListView.onCurrentStationChanged(stationInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to set the station list of selected ensemble.
     * @param  band        : Band Id.
     * @param  ensembles   : Ensemble List.
     * @return Int         : Response value.
     */
    @Override
    public int setFilteredStationListByEnsemble(int band, List<EnsembleInfo> ensembles) {
        return mDabBrowseEnsembleSubListModel.setFilteredStationListByEnsemble(band, ensembles);
    }

    /**
     * @brief Method to get the selected ensemble
     * @return : mEnsembleInfoList
     */
    @Override
    public List<EnsembleInfo> getEnsembleSubList() {
        return mDabBrowseEnsembleSubListModel.getEnsembleSubList();
    }
}
