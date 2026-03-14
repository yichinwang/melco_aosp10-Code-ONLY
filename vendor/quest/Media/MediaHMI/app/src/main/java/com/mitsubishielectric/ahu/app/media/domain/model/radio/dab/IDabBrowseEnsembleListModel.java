
/**
 * @file        IDabBrowseEnsembleListModel.java
 * @brief       Interface for Ensemble List model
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
 *        {@link DabBrowseEnsembleListModelImpl}.
 */
public interface IDabBrowseEnsembleListModel extends IMediaBaseModel {

    /**
     * @brief Get the Ensemble items from service.
     * @return List : Ensemble list.
     */
    List<EnsembleInfo> getEnsembleList();

    /**
     * @brief  Getting Ensemble of genre.
     * @param  band        : Band Id.
     * @param  ensembles   : Ensemble List.
     * @return Int         : Response value.
     */
    int setFilteredStationListByEnsemble(int band, List<EnsembleInfo> ensembles);
}
