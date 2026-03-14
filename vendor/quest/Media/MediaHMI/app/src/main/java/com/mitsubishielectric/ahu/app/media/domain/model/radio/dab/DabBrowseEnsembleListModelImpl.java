/**
 * @file       DabBrowseEnsembleListModelImpl.java
 * @brief      This file contains the Ensemble List model implementation
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Roshan K
 */

package com.mitsubishielectric.ahu.app.media.domain.model.radio.dab;

import com.mitsubishielectric.ahu.app.media.domain.model.MediaBaseModelImpl;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.EnsembleInfo;

import java.util.List;

/**
 * @brief Implementation for DabBrowseGenreListModelImpl class.
 *        It contains the implementations required Genre List Model.
 */
public class DabBrowseEnsembleListModelImpl extends MediaBaseModelImpl
        implements IDabBrowseEnsembleListModel {

    /**
     * @brief Method to get Ensemble list from service.
     * @return List     : Ensemble list.
     */
    @Override
    public List<EnsembleInfo> getEnsembleList() {
        return getRadioHmiServiceInterface().getEnsembleList();
    }

    /**
     * @brief  Getting Ensemble of genre.
     * @param  band        : Band Id.
     * @param  ensembles   : Ensemble.
     * @return Int         : Response value.
     */
    @Override
    public int setFilteredStationListByEnsemble(int band, List<EnsembleInfo> ensembles) {
        getRadioHmiData().setEnsembleSubList(ensembles);
        return getRadioHmiServiceInterface().setFilteredStationListByEnsemble(band, ensembles);
    }
}