
/**
 * @file        IDabBrowseEnsembleSubListView.java
 * @brief       This file contains the Ensemble Sub List Dab View interface methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Roshan K
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.dab;

import com.mitsubishielectric.ahu.app.media.presentation.view.IMediaBaseView;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.EnsembleInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;

import java.util.List;

/**
 * @brief This interface is for
 *        {@link DabEnsambleSubListFragment}.
 */
public interface IDabBrowseEnsembleSubListView extends IMediaBaseView {

    /**
     * @brief Get response from service about station list completion.
     * @param stationListScanStatus    : Station list scan status value.
     */
    void onNotifyRequestStationListComplete(int stationListScanStatus);

    /**
     * @brief Get the Station list from service.
     * @param stationInfoList    : Station list.
     */
    void onNotifyRequestStationList(List<StationInfo> stationInfoList);

    /**
     * @brief Method to notify the current station change
     * @param stationInfo : Object of StationInfo
     */
    void onCurrentStationChanged(StationInfo stationInfo);

    /**
     * @brief  Getting Ensemble of genre.
     * @param  band        : Band Id.
     * @param  ensembles   : Ensemble list.
     * @return Int         : Response value.
     */
    int setFilteredStationListByEnsemble(int band, List<EnsembleInfo> ensembles);
}
