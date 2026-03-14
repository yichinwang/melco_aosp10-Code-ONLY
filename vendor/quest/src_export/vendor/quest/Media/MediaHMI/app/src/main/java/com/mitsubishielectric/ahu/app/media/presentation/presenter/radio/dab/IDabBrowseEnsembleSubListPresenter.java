
/**
 * @file        IDabBrowseEnsembleSubListPresenter.java
 * @brief       This file contains the Ensemble Sub List Dab presenter interface methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Roshan K
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.dab;

import android.widget.LinearLayout;

import com.mitsubishielectric.ahu.app.media.presentation.presenter.IMediaBasePresenter;
import com.mitsubishielectric.ahu.app.media.presentation.view.dab.DabEnsambleSubListFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.dab.adapters.DabEnsambleSubListAdapter;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.EnsembleInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief This interface is for
 *        {@link DabBrowseEnsembleSubListPresenterImp}.
 */
public interface IDabBrowseEnsembleSubListPresenter extends IMediaBasePresenter {
    /**
     * @brief Get the Station list size from service.
     * @param listSize : List size.
     */
    void onUpdateStationList(int listSize);

    /**
     * @brief Get the Station list from service.
     * @param data : station list.
     */
    void onNotifyRequestStationList(List<StationInfo> data);

    /**
     * @brief Get response about station list completion.
     * @param stationListScanStatus : Station list scan status value.
     */
    void onNotifyRequestStationListComplete(int stationListScanStatus);

    /**
     * @brief Method to update Station List.
     * @param stationInfoArrayList          :Station array list.
     * @param stationInfo                   :Station list to update.
     * @param adapter                       :Adapter Object.
     * @param linearLayoutDabContainer      :Container Object.
     * @param dabEnsambleSubListFragment    :Fragment Object.
     * @param station                       :station details.
     */
    ArrayList<StationInfo> updateStationList(ArrayList<StationInfo> stationInfoArrayList,
                                             List<StationInfo> stationInfo,
                                             DabEnsambleSubListAdapter adapter,
                                             LinearLayout linearLayoutDabContainer,
                                             DabEnsambleSubListFragment dabEnsambleSubListFragment,
                                             StationInfo station);

    /**
     * @brief Method to check if current playing station is in station scan list and
     *        set highlighted index in DabEnsambleListAdapter to that position.
     * @param stationInfo           : Object of stationInfo class.
     * @param adapter               :Adapter object.
     * @param stationInfoArrayList  :Station list.
     */
    void setPlayingStationIndex(StationInfo stationInfo, DabEnsambleSubListAdapter adapter,
                                ArrayList<StationInfo> stationInfoArrayList);

    /**
     * @brief Method to notify the current station change
     * @param stationInfo : station info
     */
    void onCurrentStationChanged(StationInfo stationInfo);

    /**
     * @brief  Method to set the station list of selected ensemble.
     * @param  band        : Band Id.
     * @param  ensembles   : Ensemble list.
     * @return Int         : Response value.
     */
    int setFilteredStationListByEnsemble(int band, List<EnsembleInfo> ensembles);

    /**
     * @brief   Method to get the selected ensemble
     * @return : mEnsembleInfoList
     */
    List<EnsembleInfo> getEnsembleSubList();

}