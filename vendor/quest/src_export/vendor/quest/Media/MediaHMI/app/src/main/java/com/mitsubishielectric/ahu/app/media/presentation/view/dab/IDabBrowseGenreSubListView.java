
/**
 * @file        IDabBrowseGenreSubListView.java
 * @brief       This file contains the Genre Sub List Dab View interface methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Roshan K
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.dab;

import com.mitsubishielectric.ahu.app.media.presentation.view.IMediaBaseView;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PtyInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;

import java.util.List;

/**
 * @brief This interface is for
 *        {@link DabGenreChildManagerFragment}.
 */
public interface IDabBrowseGenreSubListView extends IMediaBaseView {

    /**
     * @brief Get response from service about station list completion.
     * @param stationListScanStatus    : Station List scan status value.
     */
    void onNotifyRequestStationLstComplete(int stationListScanStatus);

    /**
     * @brief Get station list from radio service.
     * @param stationInfoList    : Genre info list.
     */
    void onNotifyRequestStationLst(List<StationInfo> stationInfoList);

    /**
     * @brief Method to notify the current station change
     * @param stationInfo : Object of StationInfo
     */
    void onCurrentStationChanged(StationInfo stationInfo);

    /**
     * @brief  Getting Ensemble of genre.
     * @param  band        : Band Id.
     * @param  ptyList     : Genre List.
     * @return Int         : Response value.
     */
    int setFilteredStationListByPty(int band, List<PtyInfo> ptyList);
}
