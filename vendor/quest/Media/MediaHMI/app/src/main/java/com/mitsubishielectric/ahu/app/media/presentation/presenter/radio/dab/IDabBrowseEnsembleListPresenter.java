
/**
 * @file        IDabBrowseEnsembleListPresenter.java
 * @brief       This file contains the Ensemble List Dab presenter interface methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Roshan K
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.dab;

import com.mitsubishielectric.ahu.app.media.presentation.presenter.IMediaBasePresenter;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.EnsembleInfo;

import java.util.List;

/**
 * @brief This interface is for
 *        {@link DabBrowseEnsembleListPresenterImp}.
 */
public interface IDabBrowseEnsembleListPresenter extends IMediaBasePresenter {
    /**
     * @brief  Method used for get Ensemble List.
     * @return List     : Genre list.
     */
    List<EnsembleInfo> getEnsembleList();

    /**
     * @brief  Getting Ensemble of genre.
     * @param  band        : Band Id.
     * @param  ensembles   : Ensemble list.
     * @return Int         : Response value.
     */
    int setFilteredStationListByEnsemble(int band, List<EnsembleInfo> ensembles);




}