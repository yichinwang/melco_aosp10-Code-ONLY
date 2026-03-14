
/**
 * @file        DabBrowseEnsembleListPresenterImp.java
 * @brief       This file contains the Ensemble List presenter implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Roshan k
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.dab;

import com.mitsubishielectric.ahu.app.media.domain.model.radio.dab.DabBrowseEnsembleListModelImpl;
import com.mitsubishielectric.ahu.app.media.domain.model.radio.dab.IDabBrowseEnsembleListModel;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.MediaBasePresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.dab.IDabBrowseEnsembleListView;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.EnsembleInfo;

import java.util.List;

/**
 * @brief Implementation of DabBrowseEnsembleListPresenterImp class.
 *        This class contain implementation for Ensemble List.
 */
public class DabBrowseEnsembleListPresenterImp extends MediaBasePresenterImpl
        implements IDabBrowseEnsembleListPresenter {

    /**
     * Variable to store object of IDabBrowseEnsembleListModel.
     */
    private IDabBrowseEnsembleListModel mDabBrowseEnsembleListModel;

    /**
     * Variable to store object of IDabBrowseEnsembleListView.
     */
    private IDabBrowseEnsembleListView mDabBrowseEnsembleListView;

    /**
     * @brief constructor of DabBrowseEnsembleListPresenterImp.
     */
    public DabBrowseEnsembleListPresenterImp(IDabBrowseEnsembleListView iDabBrowseEnsembleListView) {
        mDabBrowseEnsembleListView = iDabBrowseEnsembleListView;
        mDabBrowseEnsembleListModel = new DabBrowseEnsembleListModelImpl();
        initBasePresenter(mDabBrowseEnsembleListView, mDabBrowseEnsembleListModel);
    }

    /**
     * @brief Method to get Ensemble list from service.
     * @return List     : Ensemble list.
     */
    @Override
    public List<EnsembleInfo> getEnsembleList() {
        return mDabBrowseEnsembleListModel.getEnsembleList();
    }

    /**
     * @brief  Getting Ensemble of genre.
     * @param  band        : Band Id.
     * @param  ensembles   : Ensemble List.
     * @return Int         : Response value.
     */
    @Override
    public int setFilteredStationListByEnsemble(int band, List<EnsembleInfo> ensembles) {
        return mDabBrowseEnsembleListModel.setFilteredStationListByEnsemble(band, ensembles);
    }
}
