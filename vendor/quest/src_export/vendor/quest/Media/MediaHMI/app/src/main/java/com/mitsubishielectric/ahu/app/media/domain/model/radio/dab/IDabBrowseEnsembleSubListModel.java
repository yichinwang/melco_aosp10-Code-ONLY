
/**
 * @file        IDabBrowseEnsembleSubListModel.java
 * @brief       Interface for Ensemble Sub List model
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Roshan K
 */

package com.mitsubishielectric.ahu.app.media.domain.model.radio.dab;

import com.mitsubishielectric.ahu.app.media.domain.model.IMediaBaseModel;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.EnsembleInfo;

import java.util.List;

/**
 * @brief This interface is for
 *        {@link DabBrowseEnsembleSubListModeImpl}.
 */
public interface IDabBrowseEnsembleSubListModel  extends IMediaBaseModel {

    /**
     * @brief  Method used for requesting station list.
     * @param  band     : Band Id.
     * @param  index    : index.
     * @param  size     : size.
     */
    void requestGetStationList(int band, int index, int size, int sortMode);

    /**
     * @brief  Method to set the station list of selected ensemble.
     * @param  band        : Band Id.
     * @param  ensembles   : Ensemble List.
     * @return Int         : Response value.
     */
    int setFilteredStationListByEnsemble(int band, List<EnsembleInfo> ensembles);

    /**
     * @brief Method to get the selected ensemble
     * @return : mEnsembleInfoList
     */
    List<EnsembleInfo> getEnsembleSubList();

}
