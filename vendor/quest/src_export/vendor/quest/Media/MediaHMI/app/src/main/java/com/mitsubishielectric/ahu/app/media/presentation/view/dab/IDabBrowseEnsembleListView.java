
/**
 * @file        IDabBrowseEnsembleListView.java
 * @brief       This file contains the Ensemble List view interface methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Roshan K
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.dab;

import com.mitsubishielectric.ahu.app.media.presentation.view.IMediaBaseView;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.EnsembleInfo;

import java.util.List;

/**
 * @brief This interface is for
 *        {@link DabEnsambleListFragment}.
 */
public interface IDabBrowseEnsembleListView extends IMediaBaseView {

    /**
     * @brief  Getting Ensemble of genre.
     * @param  band        : Band Id.
     * @param  ensembles   : Ensemble list.
     * @return Int         : Response value.
     */
    int setFilteredStationListByEnsemble(int band, List<EnsembleInfo> ensembles);
}
