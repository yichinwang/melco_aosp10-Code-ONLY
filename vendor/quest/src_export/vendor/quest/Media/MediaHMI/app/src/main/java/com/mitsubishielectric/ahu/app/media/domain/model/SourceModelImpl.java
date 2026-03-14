/**
 * @file        SourceModelImpl.java
 * @brief       This file contains the source model implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.domain.model;

import com.mitsubishielectric.ahu.app.media.presentation.presenter.ISourcePresenter;

/**
 * @brief Implementation for SourceModelImpl class.
 *        SourceModelImpl contains the implementations required for Source Model.
 */
public class SourceModelImpl extends MediaBaseModelImpl implements ISourceModel {

    /**
     * variable to store object of ISourcePresenter
     */
    private ISourcePresenter mSourcePresenter;

    /**
     * @brief SourceModelImpl constructor
     * @param sourcePresenter : object of ISourcePresenter
     */
    public SourceModelImpl(ISourcePresenter sourcePresenter) {
        mSourcePresenter = sourcePresenter;
        //Initialize media base model class
        initBaseModel(mSourcePresenter);
    }
}
