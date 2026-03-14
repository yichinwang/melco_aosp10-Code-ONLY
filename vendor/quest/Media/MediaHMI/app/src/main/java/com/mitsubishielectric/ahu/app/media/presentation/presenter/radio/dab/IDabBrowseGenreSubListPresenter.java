
/**
 * @file        IDabBrowseGenreSubListPresenter.java
 * @brief       This file contains the Genre Sub List Dab presenter interface methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Roshan K
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.dab;

import android.widget.LinearLayout;

import com.mitsubishielectric.ahu.app.media.presentation.presenter.IMediaBasePresenter;
import com.mitsubishielectric.ahu.app.media.presentation.view.dab.DabGenreChildManagerFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.dab.adapters.DabGenreChildManagerListAdapter;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PtyInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief This interface is for
 *        {@link DabBrowseGenreSubListPresenterImp}.
 */
public interface IDabBrowseGenreSubListPresenter extends IMediaBasePresenter {

    /**
     * @brief Get the Station list size from service.
     * @param listSize : List size.
     */
    void onUpdateStationList(int listSize);

    /**
     * @brief Get the Station list from service.
     * @param data : Station list.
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
     * @param stationInfoList               :Station list to update.
     * @param adapter                       :Adapter Object.
     * @param linearLayoutDabContainer      :Container Object.
     * @param dabGenreSubListFragment       :Fragment Object.
     * @param station                       :station details.
     */
    ArrayList<StationInfo> updateStationList(ArrayList<StationInfo> stationInfoArrayList,
                                             List<StationInfo> stationInfoList,
                                             DabGenreChildManagerListAdapter adapter,
                                             LinearLayout linearLayoutDabContainer,
                                             DabGenreChildManagerFragment dabGenreSubListFragment,
                                             StationInfo station);

    /**
     * @brief Method to check if current playing station is in station scan list and
     *        set highlighted index in DabGenreListAdapter to that position.
     * @param stationInfo           :Object of stationInfo class.
     * @param adapter               :Adapter object.
     * @param stationInfoArrayList  :Station list.
     */
    void setPlayingStationIndex(StationInfo stationInfo, DabGenreChildManagerListAdapter adapter,
                                ArrayList<StationInfo> stationInfoArrayList);

    /**
     * @brief Method to notify the current station change
     * @param stationInfo : station info
     */
    void onCurrentStationChanged(StationInfo stationInfo);


    /**
     * @brief  Method to set the station list of selected genre.
     * @param  band        : Band Id.
     * @param  ptyList     : Genre List.
     * @return Int         : Response value.
     */
    int setFilteredStationListByPty(int band, List<PtyInfo> ptyList);


    /**
     * @brief Method to get the selected genre
     * @return : mPtyInfosList
     */
    List<PtyInfo> getPtyListForGenre();

}